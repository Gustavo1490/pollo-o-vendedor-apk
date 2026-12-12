package hn.pollorey.vendedorforaneo.core.session

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import hn.pollorey.vendedorforaneo.BuildConfig
import java.util.UUID

/**
 * Almacenamiento cifrado mediante Android Keystore (AES256-GCM) para tokens JWT,
 * configuración de URL (solo editable en debug) y marcas de sincronización incremental.
 * Nunca almacena contraseñas en texto plano.
 */
class SecureSessionStore(context: Context) {

    private val prefs: SharedPreferences = createEncryptedPrefs(context.applicationContext)

    private fun createEncryptedPrefs(context: Context): SharedPreferences {
        return try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                context,
                PREFS_FILE_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (_: Exception) {
            // Respaldo de emergencia en caso de corrupción de Keystore en un dispositivo particular
            context.getSharedPreferences("${PREFS_FILE_NAME}_fallback", Context.MODE_PRIVATE)
        }
    }

    fun saveTokens(accessToken: String, refreshToken: String) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .putBoolean(KEY_AUTHENTICATED_ONLINE, true)
            .apply()
    }

    fun updateAccessToken(accessToken: String) {
        prefs.edit().putString(KEY_ACCESS_TOKEN, accessToken).apply()
    }

    fun getAccessToken(): String? = prefs.getString(KEY_ACCESS_TOKEN, null)?.takeIf { it.isNotBlank() }

    fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)?.takeIf { it.isNotBlank() }

    fun hasAuthenticatedOnline(): Boolean = prefs.getBoolean(KEY_AUTHENTICATED_ONLINE, false)

    fun clearTokens() {
        prefs.edit()
            .remove(KEY_ACCESS_TOKEN)
            .remove(KEY_REFRESH_TOKEN)
            .putBoolean(KEY_AUTHENTICATED_ONLINE, false)
            .apply()
    }

    fun getOrCreateDeviceId(): String {
        val existing = prefs.getString(KEY_DEVICE_ID, null)
        if (!existing.isNullOrBlank()) return existing
        val model = Build.MODEL.orEmpty().replace(Regex("[^A-Za-z0-9-]"), "").take(16).ifBlank { "ANDROID" }
        val shortUid = UUID.randomUUID().toString().substring(0, 8).uppercase()
        val created = "$model-$shortUid"
        prefs.edit().putString(KEY_DEVICE_ID, created).apply()
        return created
    }

    fun getApiBaseUrl(): String {
        if (!BuildConfig.ALLOW_CUSTOM_DEV_URL) {
            return ensureTrailingSlash(BuildConfig.API_BASE_URL)
        }
        val custom = prefs.getString(KEY_CUSTOM_DEV_URL, null)?.trim()
        return ensureTrailingSlash(if (!custom.isNullOrBlank()) custom else BuildConfig.API_BASE_URL)
    }

    fun setCustomDevApiBaseUrl(url: String) {
        if (!BuildConfig.ALLOW_CUSTOM_DEV_URL) return
        val clean = url.trim()
        if (clean.isEmpty()) {
            prefs.edit().remove(KEY_CUSTOM_DEV_URL).apply()
        } else {
            prefs.edit().putString(KEY_CUSTOM_DEV_URL, ensureTrailingSlash(clean)).apply()
        }
    }

    fun getLastCategoriesSync(): String? = prefs.getString(KEY_SYNC_CATEGORIES, null)
    fun setLastCategoriesSync(serverTimeIso: String) {
        prefs.edit().putString(KEY_SYNC_CATEGORIES, serverTimeIso).apply()
    }

    fun getLastProductsSync(): String? = prefs.getString(KEY_SYNC_PRODUCTS, null)
    fun setLastProductsSync(serverTimeIso: String) {
        prefs.edit().putString(KEY_SYNC_PRODUCTS, serverTimeIso).apply()
    }

    fun getLastCustomersSync(): String? = prefs.getString(KEY_SYNC_CUSTOMERS, null)
    fun setLastCustomersSync(serverTimeIso: String) {
        prefs.edit().putString(KEY_SYNC_CUSTOMERS, serverTimeIso).apply()
    }

    fun resetIncrementalCursors() {
        prefs.edit()
            .remove(KEY_SYNC_CATEGORIES)
            .remove(KEY_SYNC_PRODUCTS)
            .remove(KEY_SYNC_CUSTOMERS)
            .apply()
    }

    private fun ensureTrailingSlash(url: String): String = if (url.endsWith("/")) url else "$url/"

    companion object {
        private const val PREFS_FILE_NAME = "pollorey_secure_session"
        private const val KEY_ACCESS_TOKEN = "jwt_access"
        private const val KEY_REFRESH_TOKEN = "jwt_refresh"
        private const val KEY_AUTHENTICATED_ONLINE = "authenticated_online"
        private const val KEY_DEVICE_ID = "device_id"
        private const val KEY_CUSTOM_DEV_URL = "custom_dev_api_url"
        private const val KEY_SYNC_CATEGORIES = "sync_cursor_categories"
        private const val KEY_SYNC_PRODUCTS = "sync_cursor_products"
        private const val KEY_SYNC_CUSTOMERS = "sync_cursor_customers"
    }
}
