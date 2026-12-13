package hn.pollorey.vendedorforaneo.core.network

import android.content.Context
import android.content.SharedPreferences
import hn.pollorey.vendedorforaneo.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ServerConfig(
    val isLocalMode: Boolean = false,
    val localIpUrl: String = ServerConfigManager.DEFAULT_LOCAL_URL
) {
    val activeRootUrl: String
        get() = if (BuildConfig.DEBUG && isLocalMode) localIpUrl else ServerConfigManager.PROD_URL
}

/**
 * Gestor persistente de entorno (Producción vs. Servidor Local Wi-Fi) para pruebas pre-producción.
 * En compilaciones release (BuildConfig.DEBUG == false) fuerza siempre producción e ignora cualquier IP local.
 */
class ServerConfigManager(context: Context) {

    private val prefs: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _config = MutableStateFlow(loadConfig())
    val config: StateFlow<ServerConfig> = _config.asStateFlow()

    fun isLocalMode(): Boolean = BuildConfig.DEBUG && _config.value.isLocalMode

    fun getLocalIpUrl(): String = _config.value.localIpUrl

    fun getActiveRootUrl(): String = if (BuildConfig.DEBUG) _config.value.activeRootUrl else PROD_URL

    fun getActiveApiBaseUrl(): String = "${getActiveRootUrl().trimEnd('/')}/api/mobile/v1/"

    fun saveConfig(isLocalMode: Boolean, localIpUrl: String) {
        if (!BuildConfig.DEBUG) {
            _config.value = ServerConfig(isLocalMode = false, localIpUrl = DEFAULT_LOCAL_URL)
            return
        }
        val cleanLocal = ensureTrailingSlash(localIpUrl.trim().ifBlank { DEFAULT_LOCAL_URL })
        prefs.edit()
            .putBoolean(KEY_IS_LOCAL_MODE, isLocalMode)
            .putString(KEY_LOCAL_IP_URL, cleanLocal)
            .apply()
        _config.value = ServerConfig(isLocalMode = isLocalMode, localIpUrl = cleanLocal)
    }

    private fun loadConfig(): ServerConfig {
        if (!BuildConfig.DEBUG) {
            return ServerConfig(isLocalMode = false, localIpUrl = DEFAULT_LOCAL_URL)
        }
        val isLocal = prefs.getBoolean(KEY_IS_LOCAL_MODE, false)
        val localUrl = ensureTrailingSlash(
            prefs.getString(KEY_LOCAL_IP_URL, DEFAULT_LOCAL_URL).orEmpty().ifBlank { DEFAULT_LOCAL_URL }
        )
        return ServerConfig(isLocalMode = isLocal, localIpUrl = localUrl)
    }

    private fun ensureTrailingSlash(url: String): String =
        if (url.endsWith("/")) url else "$url/"

    companion object {
        const val PROD_URL = "https://www.depositoolanchito.com/"
        const val DEFAULT_LOCAL_URL = "http://192.168.1.100:8000/"

        private const val PREFS_NAME = "pollorey_server_config_prefs"
        private const val KEY_IS_LOCAL_MODE = "is_local_mode"
        private const val KEY_LOCAL_IP_URL = "local_ip_url"
    }
}
