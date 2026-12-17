package hn.pollorey.vendedorforaneo.printer

enum class DeviceListMode {
    DISCOVERED,
    BONDED_ONLY
}

data class BluetoothPrinterDevice(
    val name: String,
    val macAddress: String,
    val isBonded: Boolean,
    val isLikelyZebra: Boolean
)

data class PrinterDiagnosticStatus(
    val isReady: Boolean,
    val summary: String,
    val driverUsed: String
)

sealed interface PrinterConnectionState {
    data object Disconnected : PrinterConnectionState
    data class Connecting(val deviceName: String) : PrinterConnectionState
    data class Connected(
        val deviceName: String,
        val macAddress: String,
        val driverName: String
    ) : PrinterConnectionState
    data class Printing(val message: String) : PrinterConnectionState
    data class Error(val message: String) : PrinterConnectionState
}

data class FavoritePrinter(
    val name: String,
    val macAddress: String
)

sealed interface PrinterConnectionSheetState {
    data object Hidden : PrinterConnectionSheetState
    data class Connecting(val deviceName: String, val macAddress: String) : PrinterConnectionSheetState
    data class Connected(val deviceName: String, val macAddress: String) : PrinterConnectionSheetState
    data class Error(
        val deviceName: String,
        val macAddress: String,
        val detailMessage: String
    ) : PrinterConnectionSheetState
}

/**
 * Contrato de transporte desacoplado para impresoras Zebra ZQ320.
 * Permite usar el driver Bluetooth Classic SPP nativo hoy y cambiar
 * de forma transparente al SDK oficial Zebra Link-OS (ZSDK_ANDROID_API.jar).
 */
interface ZebraPrinterTransport {
    val driverName: String
    fun isConnected(): Boolean
    fun connectedAddress(): String?
    suspend fun connect(macAddress: String): Result<Unit>
    suspend fun sendBytes(payload: ByteArray): Result<Unit>
    suspend fun sendWithPrefix(
        prefix: ByteArray,
        payload: ByteArray,
        pauseAfterPrefixMs: Long = 150L
    ): Result<Unit> = sendBytes(prefix + payload)
    suspend fun queryStatus(): PrinterDiagnosticStatus
    suspend fun verifyConnection(): Boolean = isConnected()
    fun forceCloseQuietly() {}
    suspend fun disconnect()
}
