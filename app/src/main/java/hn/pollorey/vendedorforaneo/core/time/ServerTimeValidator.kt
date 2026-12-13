package hn.pollorey.vendedorforaneo.core.time

import android.os.SystemClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs

/**
 * Valida la fecha y hora local del dispositivo contra el header HTTP `Date` del servidor Django.
 * Si la diferencia supera 15 minutos, marca el reloj como desajustado para bloquear la emisión
 * de nuevas facturas hasta que el vendedor active la fecha y hora automática en Android.
 */
class ServerTimeValidator {

    private val _isClockSkewed = MutableStateFlow(false)
    val isClockSkewed: StateFlow<Boolean> = _isClockSkewed.asStateFlow()

    @Volatile
    private var lastServerTimeMs: Long? = null

    @Volatile
    private var lastElapsedRealtimeMs: Long? = null

    fun onServerDateReceived(serverTimeMs: Long) {
        lastServerTimeMs = serverTimeMs
        lastElapsedRealtimeMs = SystemClock.elapsedRealtime()
        revalidate()
    }

    fun revalidate(): Boolean {
        val serverBase = lastServerTimeMs ?: return false
        val elapsedBase = lastElapsedRealtimeMs ?: return false
        val currentElapsed = SystemClock.elapsedRealtime()

        // Si el dispositivo se reinició desde la última respuesta del servidor, no bloquear falsamente.
        if (currentElapsed < elapsedBase) {
            lastServerTimeMs = null
            lastElapsedRealtimeMs = null
            _isClockSkewed.value = false
            return false
        }

        val estimatedServerNow = serverBase + (currentElapsed - elapsedBase)
        val diffMs = abs(System.currentTimeMillis() - estimatedServerNow)
        val skewed = diffMs > MAX_ALLOWED_DRIFT_MS
        _isClockSkewed.value = skewed
        return skewed
    }

    companion object {
        const val MAX_ALLOWED_DRIFT_MS = 15L * 60L * 1000L
        const val CLOCK_SKEW_MESSAGE =
            "La fecha u hora de tu teléfono está desajustada. Activa la hora automática para poder facturar."
    }
}
