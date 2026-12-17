package hn.pollorey.vendedorforaneo.printer

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Adaptador listo para el SDK oficial Zebra Link-OS (ZSDK_ANDROID_API.jar).
 *
 * Cuando se agregue `app/libs/ZSDK_ANDROID_API.jar`, este transporte detectará
 * automáticamente la clase `com.zebra.sdk.comm.BluetoothConnection` y ejecutará
 * la conexión y envío a través del SDK oficial sin modificar el resto de la app.
 */
class LinkOsSdkTransport : ZebraPrinterTransport {

    override val driverName: String = "Zebra Link-OS SDK (ZSDK_ANDROID_API)"

    private val mutex = Mutex()
    private var sdkConnection: Any? = null
    private var activeAddress: String? = null

    override fun isConnected(): Boolean {
        val conn = sdkConnection ?: return false
        return runCatching {
            val isConnectedMethod = conn.javaClass.getMethod("isConnected")
            (isConnectedMethod.invoke(conn) as? Boolean) == true
        }.getOrDefault(false)
    }

    override fun connectedAddress(): String? = if (isConnected()) activeAddress else null

    override suspend fun connect(macAddress: String): Result<Unit> = withContext(Dispatchers.IO) {
        mutex.withLock {
            if (!isSdkAvailable()) {
                return@withLock Result.failure(
                    IllegalStateException(
                        "El archivo ZSDK_ANDROID_API.jar no está instalado en app/libs/. Se usará Bluetooth Classic SPP."
                    )
                )
            }
            try {
                closeQuietly()
                val clazz = Class.forName(BT_CONNECTION_CLASS)
                val ctor = clazz.getConstructor(String::class.java)
                val connection = ctor.newInstance(macAddress)
                clazz.getMethod("open").invoke(connection)
                sdkConnection = connection
                activeAddress = macAddress
                Result.success(Unit)
            } catch (se: SecurityException) {
                closeQuietly()
                Result.failure(IllegalStateException("Faltan permisos de Bluetooth para conectar con la impresora Zebra.", se))
            } catch (e: Exception) {
                closeQuietly()
                val causeMsg = (e.cause?.message ?: e.message).orEmpty().lowercase()
                val friendly = when {
                    causeMsg.contains("paper out") -> "La impresora Zebra está sin papel."
                    causeMsg.contains("head open") -> "La tapa de la impresora Zebra está abierta."
                    causeMsg.contains("could not connect") || causeMsg.contains("timeout") ->
                        "No se pudo conectar con la impresora Zebra. Verifique que esté encendida y cerca."
                    else -> "No se pudo conectar con la impresora Zebra. Verifique que esté encendida y vinculada."
                }
                Result.failure(IllegalStateException(friendly, e))
            }
        }
    }

    override suspend fun sendBytes(payload: ByteArray): Result<Unit> =
        sendWithPrefix(prefix = ByteArray(0), payload = payload, pauseAfterPrefixMs = 0L)

    override suspend fun sendWithPrefix(
        prefix: ByteArray,
        payload: ByteArray,
        pauseAfterPrefixMs: Long
    ): Result<Unit> = withContext(Dispatchers.IO) {
        mutex.withLock {
            val conn = sdkConnection
            if (conn == null || !isConnected()) {
                return@withLock Result.failure(
                    IllegalStateException("Conexión Link-OS cerrada. Reconecte la impresora Zebra ZQ320.")
                )
            }
            try {
                val writeMethod = conn.javaClass.getMethod("write", ByteArray::class.java)
                if (prefix.isNotEmpty()) {
                    writeMethod.invoke(conn, prefix)
                    if (pauseAfterPrefixMs > 0L) {
                        delay(pauseAfterPrefixMs)
                    }
                }
                writeMethod.invoke(conn, payload)
                Result.success(Unit)
            } catch (se: SecurityException) {
                closeQuietly()
                Result.failure(IllegalStateException("Faltan permisos de Bluetooth para imprimir en la impresora Zebra.", se))
            } catch (e: Exception) {
                closeQuietly()
                val causeMsg = (e.cause?.message ?: e.message).orEmpty().lowercase()
                val friendly = when {
                    causeMsg.contains("paper out") -> "La impresora Zebra está sin papel."
                    causeMsg.contains("head open") -> "La tapa de la impresora Zebra está abierta."
                    causeMsg.contains("broken pipe") || causeMsg.contains("connection") ->
                        "Se perdió la conexión con la impresora Zebra. Verifique y reintente."
                    else -> "No se pudo imprimir en la impresora Zebra. Puede reintentar o compartir por WhatsApp/PDF."
                }
                Result.failure(IllegalStateException(friendly, e))
            }
        }
    }

    override suspend fun queryStatus(): PrinterDiagnosticStatus {
        return if (!isSdkAvailable()) {
            PrinterDiagnosticStatus(
                isReady = false,
                summary = "SDK ZSDK_ANDROID_API.jar no presente",
                driverUsed = driverName
            )
        } else if (isConnected()) {
            PrinterDiagnosticStatus(
                isReady = true,
                summary = "Conectada vía Zebra Link-OS (${activeAddress ?: "N/A"})",
                driverUsed = driverName
            )
        } else {
            PrinterDiagnosticStatus(
                isReady = false,
                summary = "SDK disponible (desconectada)",
                driverUsed = driverName
            )
        }
    }

    override suspend fun verifyConnection(): Boolean {
        val connected = isConnected()
        if (!connected) {
            closeQuietly()
        }
        return connected
    }

    override fun forceCloseQuietly() {
        closeQuietly()
    }

    override suspend fun disconnect() = withContext(Dispatchers.IO) {
        mutex.withLock {
            closeQuietly()
        }
    }

    private fun closeQuietly() {
        val conn = sdkConnection
        if (conn != null) {
            runCatching { conn.javaClass.getMethod("close").invoke(conn) }
        }
        sdkConnection = null
        activeAddress = null
    }

    companion object {
        private const val BT_CONNECTION_CLASS = "com.zebra.sdk.comm.BluetoothConnection"

        fun isSdkAvailable(): Boolean {
            return runCatching {
                Class.forName(BT_CONNECTION_CLASS)
                true
            }.getOrDefault(false)
        }
    }
}
