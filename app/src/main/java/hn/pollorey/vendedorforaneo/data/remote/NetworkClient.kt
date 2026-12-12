package hn.pollorey.vendedorforaneo.data.remote

import com.google.gson.Gson
import com.google.gson.JsonParser
import hn.pollorey.vendedorforaneo.BuildConfig
import hn.pollorey.vendedorforaneo.core.session.SecureSessionStore
import hn.pollorey.vendedorforaneo.data.remote.dto.RefreshRequest
import okhttp3.Authenticator
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

class NetworkClient(
    private val sessionStore: SecureSessionStore
) {
    val gson: Gson = Gson()

    private val refreshLock = Any()

    /**
     * Permite cambiar la URL base en entorno de desarrollo sin modificar repositorios ni pantallas.
     */
    private val dynamicBaseUrlInterceptor = Interceptor { chain ->
        val original = chain.request()
        val configuredBase = sessionStore.getApiBaseUrl().toHttpUrlOrNull()
        val defaultBase = BuildConfig.API_BASE_URL.toHttpUrlOrNull()

        if (configuredBase != null && defaultBase != null && configuredBase != defaultBase) {
            val relativePath = original.url.encodedPath.removePrefix(defaultBase.encodedPath.trimEnd('/'))
            val basePrefix = configuredBase.encodedPath.trimEnd('/')
            val newUrl = original.url.newBuilder()
                .scheme(configuredBase.scheme)
                .host(configuredBase.host)
                .port(configuredBase.port)
                .encodedPath(basePrefix + relativePath)
                .build()
            chain.proceed(original.newBuilder().url(newUrl).build())
        } else {
            chain.proceed(original)
        }
    }

    private val authHeaderInterceptor = Interceptor { chain ->
        val original = chain.request()
        val path = original.url.encodedPath
        val isPublicAuth = path.endsWith("/auth/login/") || path.endsWith("/auth/refresh/")
        val builder = original.newBuilder()
            .header("Accept", "application/json")
        if (!isPublicAuth) {
            val token = sessionStore.getAccessToken()
            if (!token.isNullOrBlank()) {
                builder.header("Authorization", "Bearer $token")
            }
        }
        chain.proceed(builder.build())
    }

    private val bareClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(dynamicBaseUrlInterceptor)
            .connectTimeout(25, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    private val authService: MobileApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(bareClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(MobileApiService::class.java)
    }

    private val tokenAuthenticator = object : Authenticator {
        override fun authenticate(route: Route?, response: Response): Request? {
            val path = response.request.url.encodedPath
            if (path.endsWith("/auth/login/") || path.endsWith("/auth/refresh/")) {
                return null
            }
            if (responseCount(response) >= 2) {
                return null
            }
            val refreshToken = sessionStore.getRefreshToken() ?: return null
            val failedHeader = response.request.header("Authorization")

            synchronized(refreshLock) {
                val currentToken = sessionStore.getAccessToken()
                if (!currentToken.isNullOrBlank() && "Bearer $currentToken" != failedHeader) {
                    return response.request.newBuilder()
                        .header("Authorization", "Bearer $currentToken")
                        .build()
                }

                val refreshCall = runCatching {
                    authService.refreshTokenSync(RefreshRequest(refreshToken)).execute()
                }.getOrNull()

                val newAccess = if (refreshCall != null && refreshCall.isSuccessful) {
                    refreshCall.body()?.access
                } else {
                    null
                }

                return if (!newAccess.isNullOrBlank()) {
                    sessionStore.updateAccessToken(newAccess)
                    response.request.newBuilder()
                        .header("Authorization", "Bearer $newAccess")
                        .build()
                } else {
                    null
                }
            }
        }

        private fun responseCount(response: Response): Int {
            var count = 1
            var prior = response.priorResponse
            while (prior != null) {
                count++
                prior = prior.priorResponse
            }
            return count
        }
    }

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        }
        OkHttpClient.Builder()
            .addInterceptor(dynamicBaseUrlInterceptor)
            .addInterceptor(authHeaderInterceptor)
            .addInterceptor(logging)
            .authenticator(tokenAuthenticator)
            .connectTimeout(25, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    val apiService: MobileApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(MobileApiService::class.java)
    }
}

object ApiErrorParser {
    fun parseHttpError(code: Int, rawBody: String?): String {
        if (!rawBody.isNullOrBlank()) {
            runCatching {
                val elem = JsonParser.parseString(rawBody)
                if (elem.isJsonObject) {
                    val obj = elem.asJsonObject
                    val direct = listOf("detail", "message", "error")
                        .firstNotNullOfOrNull { key ->
                            obj.get(key)?.takeIf { it.isJsonPrimitive }?.asString?.takeIf { it.isNotBlank() }
                        }
                    if (direct != null) return direct

                    val fieldMessages = obj.entrySet().mapNotNull { (k, v) ->
                        when {
                            v.isJsonPrimitive -> "$k: ${v.asString}"
                            v.isJsonArray && v.asJsonArray.size() > 0 -> "$k: ${v.asJsonArray[0].asString}"
                            else -> null
                        }
                    }
                    if (fieldMessages.isNotEmpty()) return fieldMessages.joinToString("\n")
                }
            }
        }
        return when (code) {
            400 -> "Solicitud rechazada por validación del servidor (400)."
            401 -> "Sesión vencida o credenciales inválidas (401)."
            403 -> "Tu usuario no tiene permisos para esta operación móvil (403)."
            404 -> "Recurso no encontrado en el servidor (404)."
            409 -> "Conflicto detectado por el servidor (409)."
            in 500..599 -> "Error interno en el servidor Django ($code)."
            else -> "Error de comunicación HTTP ($code)."
        }
    }

    fun parseThrowable(t: Throwable, apiBaseUrl: String): String {
        return when (t) {
            is ConnectException -> "No se pudo conectar al servidor ($apiBaseUrl). Verifique que el teléfono y la Mac estén en la misma red Wi-Fi y Django corra en 0.0.0.0:8000."
            is SocketTimeoutException -> "Tiempo de espera agotado al contactar el servidor ($apiBaseUrl)."
            is UnknownHostException -> "No se pudo resolver la dirección del servidor ($apiBaseUrl)."
            is IOException -> "Sin conexión con el servidor: ${t.message ?: "error de red"}"
            else -> t.message ?: "Error inesperado al comunicarse con el servidor."
        }
    }
}
