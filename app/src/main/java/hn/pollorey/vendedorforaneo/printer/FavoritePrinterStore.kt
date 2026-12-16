package hn.pollorey.vendedorforaneo.printer

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Persistencia ligera en SharedPreferences de la impresora Zebra favorita (nombre + MAC)
 * para reconexión automática al abrir la app o entrar a Facturación / Configurar Impresora.
 */
class FavoritePrinterStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _favoritePrinter = MutableStateFlow(readFavorite())
    val favoritePrinter: StateFlow<FavoritePrinter?> = _favoritePrinter.asStateFlow()

    fun getFavorite(): FavoritePrinter? = readFavorite()

    fun save(name: String, macAddress: String) {
        val cleanMac = macAddress.trim()
        if (cleanMac.isBlank()) return
        val cleanName = name.trim().ifBlank { "Zebra ZQ320" }
        prefs.edit()
            .putString(KEY_NAME, cleanName)
            .putString(KEY_MAC, cleanMac)
            .putLong(KEY_SAVED_AT, System.currentTimeMillis())
            .apply()
        _favoritePrinter.value = FavoritePrinter(name = cleanName, macAddress = cleanMac)
    }

    fun clear() {
        prefs.edit()
            .remove(KEY_NAME)
            .remove(KEY_MAC)
            .remove(KEY_SAVED_AT)
            .apply()
        _favoritePrinter.value = null
    }

    private fun readFavorite(): FavoritePrinter? {
        val mac = prefs.getString(KEY_MAC, null)?.trim().orEmpty()
        if (mac.isBlank()) return null
        val name = prefs.getString(KEY_NAME, null)?.trim().orEmpty().ifBlank { "Zebra ZQ320" }
        return FavoritePrinter(name = name, macAddress = mac)
    }

    companion object {
        private const val PREFS_NAME = "zebra_favorite_printer_prefs"
        private const val KEY_NAME = "favorite_name"
        private const val KEY_MAC = "favorite_mac"
        private const val KEY_SAVED_AT = "favorite_saved_at"
    }
}
