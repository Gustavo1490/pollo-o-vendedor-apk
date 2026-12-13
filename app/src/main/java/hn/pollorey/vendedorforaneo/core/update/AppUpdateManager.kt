package hn.pollorey.vendedorforaneo.core.update

import android.content.Context
import android.content.SharedPreferences
import hn.pollorey.vendedorforaneo.BuildConfig
import hn.pollorey.vendedorforaneo.core.network.ConnectivityMonitor
import hn.pollorey.vendedorforaneo.data.remote.MobileApiService
import hn.pollorey.vendedorforaneo.data.remote.dto.AppVersionResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

data class AppVersionState(
    val minVersionCode: Int,
    val latestVersionName: String,
    val downloadUrl: String,
    val updateMessage: String,
    val forceUpdate: Boolean
) {
    fun requiresBlockingUpdate(currentVersionCode: Int = BuildConfig.VERSION_CODE): Boolean {
        return forceUpdate && currentVersionCode < minVersionCode
    }
}

/**
 * Gestiona la verificación de versión obligatoria (Force Update) contra GET /api/app-version/.
 * Persiste los últimos parámetros recibidos en SharedPreferences para operar sin bloquear
 * cuando el vendedor está sin señal en carretera.
 */
class AppUpdateManager(
    context: Context,
    private val apiService: MobileApiService,
    private val connectivityMonitor: ConnectivityMonitor
) {
    private val prefs: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _requiredUpdate = MutableStateFlow<AppVersionState?>(evaluateLocalPolicy())
    val requiredUpdate: StateFlow<AppVersionState?> = _requiredUpdate.asStateFlow()

    suspend fun checkForUpdate() {
        withContext(Dispatchers.IO) {
            if (!connectivityMonitor.refreshNow()) {
                _requiredUpdate.value = evaluateLocalPolicy()
                return@withContext
            }

            runCatching {
                val response = apiService.getAppVersion()
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        saveRemotePolicy(body)
                    }
                }
            }
            // Si hay error de red o servidor, no bloquea la app: usa solo el último valor guardado localmente.
            _requiredUpdate.value = evaluateLocalPolicy()
        }
    }

    private fun saveRemotePolicy(body: AppVersionResponse) {
        prefs.edit()
            .putInt(KEY_MIN_VERSION_CODE, body.minVersionCode)
            .putString(KEY_LATEST_VERSION_NAME, body.latestVersionName.trim())
            .putString(KEY_DOWNLOAD_URL, body.downloadUrl.trim())
            .putString(KEY_UPDATE_MESSAGE, body.updateMessage.trim())
            .putBoolean(KEY_FORCE_UPDATE, body.forceUpdate)
            .apply()
    }

    private fun evaluateLocalPolicy(): AppVersionState? {
        val minCode = prefs.getInt(KEY_MIN_VERSION_CODE, 0)
        val forceUpdate = prefs.getBoolean(KEY_FORCE_UPDATE, false)
        if (!forceUpdate || BuildConfig.VERSION_CODE >= minCode) {
            return null
        }
        return AppVersionState(
            minVersionCode = minCode,
            latestVersionName = prefs.getString(KEY_LATEST_VERSION_NAME, "").orEmpty(),
            downloadUrl = prefs.getString(KEY_DOWNLOAD_URL, "").orEmpty(),
            updateMessage = prefs.getString(KEY_UPDATE_MESSAGE, "").orEmpty(),
            forceUpdate = true
        )
    }

    companion object {
        private const val PREFS_NAME = "pollorey_app_update_prefs"
        private const val KEY_MIN_VERSION_CODE = "min_version_code"
        private const val KEY_LATEST_VERSION_NAME = "latest_version_name"
        private const val KEY_DOWNLOAD_URL = "download_url"
        private const val KEY_UPDATE_MESSAGE = "update_message"
        private const val KEY_FORCE_UPDATE = "force_update"
    }
}
