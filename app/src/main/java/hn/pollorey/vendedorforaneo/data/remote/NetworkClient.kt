package hn.pollorey.vendedorforaneo.data.remote

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializer
import com.google.gson.JsonParseException
import com.google.gson.JsonParser
import hn.pollorey.vendedorforaneo.BuildConfig
import hn.pollorey.vendedorforaneo.core.network.ServerConfigManager
import hn.pollorey.vendedorforaneo.core.session.SecureSessionStore
import hn.pollorey.vendedorforaneo.core.time.ServerTimeValidator
import hn.pollorey.vendedorforaneo.data.remote.dto.GeneralProductDto
import hn.pollorey.vendedorforaneo.data.remote.dto.GeneralProductsResponse
import hn.pollorey.vendedorforaneo.data.remote.dto.ProductDto
import hn.pollorey.vendedorforaneo.data.remote.dto.ProductsResponse
import hn.pollorey.vendedorforaneo.data.remote.dto.RefreshRequest
import okhttp3.Authenticator
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.EOFException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLException

class NetworkClient(
    private val sessionStore: SecureSessionStore,
    private val serverConfigManager: ServerConfigManager,
    private val serverTimeValidator: ServerTimeValidator = ServerTimeValidator(),
    private val onSessionExpired: (() -> Unit)? = null
) {
    val gson: Gson = GsonBuilder()
        .registerTypeAdapter(
            ProductsResponse::class.java,
            JsonDeserializer { json, _, context ->
                when {
                    json.isJsonArray -> {
                        val list = json.asJsonArray.mapNotNull { elem ->
                            runCatching { context.deserialize<ProductDto>(elem, ProductDto::class.java) }.getOrNull()
                        }
                        ProductsResponse(count = list.size, incremental = false, serverTime = null, results = list)
                    }
                    json.isJsonObject -> {
                        val obj = json.asJsonObject
                        val arrayElem = listOf("results", "productos", "data")
                            .firstNotNullOfOrNull { key -> obj.get(key)?.takeIf { it.isJsonArray }?.asJsonArray }
                        val list = arrayElem?.mapNotNull { elem ->
                            runCatching { context.deserialize<ProductDto>(elem, ProductDto::class.java) }.getOrNull()
                        }.orEmpty()
                        val count = obj.get("count")?.takeIf { it.isJsonPrimitive }?.asInt ?: list.size
                        val incremental = obj.get("incremental")?.takeIf { it.isJsonPrimitive }?.asBoolean ?: false
                        val serverTime = obj.get("server_time")?.takeIf { it.isJsonPrimitive }?.asString
                        ProductsResponse(count = count, incremental = incremental, serverTime = serverTime, results = list)
                    }
                    else -> ProductsResponse()
                }
            }
        )
        .registerTypeAdapter(
            GeneralProductsResponse::class.java,
            JsonDeserializer { json, _, context ->
                when {
                    json.isJsonArray -> {
                        val list = json.asJsonArray.mapNotNull { elem ->
                            runCatching { context.deserialize<GeneralProductDto>(elem, GeneralProductDto::class.java) }.getOrNull()
                        }
                        GeneralProductsResponse(count = list.size, results = list)
                    }
                    json.isJsonObject -> {
                        val obj = json.asJsonObject
                        val arrayElem = listOf("results", "productos", "data")
                            .firstNotNullOfOrNull { key -> obj.get(key)?.takeIf { it.isJsonArray }?.asJsonArray }
                        val list = arrayElem?.mapNotNull { elem ->
                            runCatching { context.deserialize<GeneralProductDto>(elem, GeneralProductDto::class.java) }.getOrNull()
                        }.orEmpty()
                        val count = obj.get("count")?.takeIf { it.isJsonPrimitive }?.asInt ?: list.size
                        GeneralProductsResponse(count = count, results = list)
                    }
                    else -> GeneralProductsResponse()
                }
            }
        )
        .create()

    private val refreshLock = Any()

    /**
     * Reescribe dinámicamente scheme, host y port según ServerConfigManager (Producción vs. Local Wi-Fi),
     * manteniendo intactos el encodedPath y los queryParameters de cada Request.
     */
    private val dynamicBaseUrlInterceptor = Interceptor { chain ->
        val original = chain.request()
        val targetBase = serverConfigManager.getActiveRootUrl().toHttpUrlOrNull()

        if (targetBase != null && (
                original.url.scheme != targetBase.scheme ||
                    original.url.host != targetBase.host ||
                    original.url.port != targetBase.port
                )
        ) {
            val newUrl = original.url.newBuilder()
                .scheme(targetBase.scheme)
                .host(targetBase.host)
                .port(targetBase.port)
                .build()
            chain.proceed(original.newBuilder().url(newUrl).build())
        } else {
            chain.proceed(original)
        }
    }

    private val authHeaderInterceptor = Interceptor { chain ->
        val original = chain.request()
        val path = original.url.encodedPath
        val isPublicAuth = path.endsWith("/auth/login/") ||
            path.endsWith("/auth/refresh/") ||
            path.endsWith("/api/app-version/")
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
                sessionStore.clearTokens()
                onSessionExpired?.invoke()
                return null
            }
            val refreshToken = sessionStore.getRefreshToken()
            if (refreshToken.isNullOrBlank()) {
                sessionStore.clearTokens()
                onSessionExpired?.invoke()
                return null
            }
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
                    sessionStore.clearTokens()
                    onSessionExpired?.invoke()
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

    private val serverClockInterceptor = Interceptor { chain ->
        val response = chain.proceed(chain.request())
        val serverDate = response.headers.getDate("Date")
        if (serverDate != null) {
            serverTimeValidator.onServerDateReceived(serverDate.time)
        }
        response
    }

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        }
        OkHttpClient.Builder()
            .addInterceptor(dynamicBaseUrlInterceptor)
            .addInterceptor(authHeaderInterceptor)
            .addInterceptor(serverClockInterceptor)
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
    private val englishTechnicalMarkers = listOf(
        "exception", "unable to", "failed to", "java.", "javax.", "okhttp",
        "retrofit", "socket", "unexpected end", "end of input", "expected begin_object",
        "cleartext", "handshake", "eof", "broken pipe", "connection reset",
        "software caused connection abort", "network is unreachable"
    )

    fun translateServerMessage(raw: String?): String {
        val clean = raw?.trim().orEmpty()
        if (clean.isEmpty()) return "Error de comunicación con el servidor."
        val lower = clean.lowercase()
        return when {
            lower.contains("given token not valid") ||
                lower.contains("token is invalid or expired") ||
                lower.contains("token has expired") ||
                lower.contains("token_not_valid") ||
                lower.contains("authentication credentials were not provided") ||
                lower.contains("invalid token") ->
                "Tu sesión expiró. Vuelve a ingresar con tu usuario."

            lower.contains("no active account found") ||
                lower.contains("unable to log in with provided credentials") ||
                lower.contains("invalid credentials") ->
                "Usuario o contraseña incorrectos."

            lower.contains("user not found") ->
                "Usuario no encontrado en el sistema."

            lower.contains("permission denied") ||
                lower.contains("do not have permission") ->
                "Tu usuario no tiene permisos para esta operación."

            lower == "not found" || lower == "not found." ->
                "Recurso no encontrado en el servidor."

            lower == "bad request" || lower == "bad request." ->
                "Datos inválidos. Verifica la información e intenta de nuevo."

            lower.contains("internal server error") || lower == "server error" ->
                "Error interno en el servidor. Intenta de nuevo en unos momentos."

            lower.contains("unable to resolve host") ||
                lower.contains("failed to connect") ||
                lower.contains("connection refused") ||
                lower.contains("network is unreachable") ->
                "No hay conexión con el servidor. Verifica tus datos móviles o Wi-Fi."

            lower.contains("timeout") || lower.contains("timed out") ->
                "Tiempo de espera agotado por señal débil. Intenta de nuevo."

            lower.contains("json") && (lower.contains("parse") || lower.contains("syntax") || lower.contains("error")) ->
                "Respuesta inválida del servidor. Intenta nuevamente."

            englishTechnicalMarkers.any { lower.contains(it) } ->
                "Error de comunicación con el servidor. Intenta nuevamente."

            else -> clean
        }
    }

    fun parseHttpError(code: Int, rawBody: String?): String {
        if (!rawBody.isNullOrBlank()) {
            val extracted = runCatching {
                val elem = JsonParser.parseString(rawBody)
                if (elem.isJsonObject) {
                    val obj = elem.asJsonObject
                    val direct = listOf("detail", "message", "error")
                        .firstNotNullOfOrNull { key ->
                            obj.get(key)?.takeIf { it.isJsonPrimitive }?.asString?.takeIf { it.isNotBlank() }
                        }
                    if (direct != null) return@runCatching translateServerMessage(direct)

                    val fieldMessages = obj.entrySet().mapNotNull { (k, v) ->
                        when {
                            v.isJsonPrimitive -> "$k: ${translateServerMessage(v.asString)}"
                            v.isJsonArray && v.asJsonArray.size() > 0 -> "$k: ${translateServerMessage(v.asJsonArray[0].asString)}"
                            else -> null
                        }
                    }
                    if (fieldMessages.isNotEmpty()) return@runCatching fieldMessages.joinToString("\n")
                }
                null
            }.getOrNull()
            if (!extracted.isNullOrBlank()) return extracted
        }
        return when (code) {
            400 -> "Solicitud rechazada por validación del servidor (400)."
            401 -> "Tu sesión expiró. Vuelve a ingresar con tu usuario."
            403 -> "Tu usuario no tiene permisos para esta operación móvil (403)."
            404 -> "Recurso no encontrado en el servidor (404)."
            409 -> "Conflicto detectado por el servidor (409)."
            in 500..599 -> "Error interno en el servidor ($code). Intenta de nuevo en unos momentos."
            else -> "Error de comunicación HTTP ($code)."
        }
    }

    fun parseThrowable(t: Throwable, @Suppress("UNUSED_PARAMETER") apiBaseUrl: String): String {
        return when (t) {
            is ConnectException -> "No se pudo conectar con el servidor. Verifica tu señal de datos móviles o Wi-Fi."
            is SocketTimeoutException -> "Tiempo de espera agotado por señal débil. Intenta de nuevo."
            is UnknownHostException -> "Sin conexión a internet o no se puede ubicar el servidor. Revisa tus datos móviles."
            is SSLException -> "Error de conexión segura (SSL). Verifica la fecha y hora del teléfono."
            is JsonParseException, is JSONException, is EOFException -> "Respuesta inválida o incompleta del servidor. Intenta de nuevo."
            is IOException -> "Sin conexión estable con el servidor. La operación se guardará localmente si aplica."
            else -> {
                val msg = t.message?.trim()
                if (!msg.isNullOrBlank() && (t is IllegalStateException || t is IllegalArgumentException)) {
                    translateServerMessage(msg)
                } else {
                    "Error inesperado al comunicarse con el servidor."
                }
            }
        }
    }
}
