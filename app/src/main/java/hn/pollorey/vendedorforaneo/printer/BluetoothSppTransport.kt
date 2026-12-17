package hn.pollorey.vendedorforaneo.printer

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.OutputStream
import java.util.UUID

/**
 * Transporte nativo Bluetooth Classic SPP (RFCOMM) compatible con Zebra ZQ320.
 * Utiliza el perfil estándar Serial Port Profile (UUID 00001101-0000-1000-8000-00805F9B34FB).
 */
class BluetoothSppTransport(
    private val context: Context
) : ZebraPrinterTransport {

    override val driverName: String = "Bluetooth Classic SPP (Zebra ZQ320)"

    private val mutex = Mutex()
    @Volatile
    private var socket: BluetoothSocket? = null
    @Volatile
    private var activeAddress: String? = null

    private fun bluetoothAdapter(): BluetoothAdapter? {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        return manager?.adapter
    }

    override fun isConnected(): Boolean =
        bluetoothAdapter()?.isEnabled == true && socket?.isConnected == true

    override fun connectedAddress(): String? = if (isConnected()) activeAddress else null

    @SuppressLint("MissingPermission")
    override suspend fun connect(macAddress: String): Result<Unit> = withContext(Dispatchers.IO) {
        mutex.withLock {
            try {
                if (socket?.isConnected == true && activeAddress.equals(macAddress, ignoreCase = true)) {
                    return@withLock Result.success(Unit)
                }
                closeQuietly()

                val adapter = bluetoothAdapter()
                    ?: return@withLock Result.failure(IllegalStateException("Este dispositivo no cuenta con adaptador Bluetooth."))

                if (!adapter.isEnabled) {
                    return@withLock Result.failure(IllegalStateException("El Bluetooth está apagado. Enciéndalo para conectar la Zebra ZQ320."))
                }

                // Cancelar descubrimiento siempre antes de abrir RFCOMM y liberar cualquier socket previo
                runCatching { adapter.cancelDiscovery() }
                closeQuietly()
                delay(200L)

                val device = adapter.getRemoteDevice(macAddress)
                val btSocket = openRfcommSocket(device)
                socket = btSocket
                activeAddress = macAddress
                Result.success(Unit)
            } catch (se: SecurityException) {
                closeQuietly()
                Result.failure(IllegalStateException("Faltan permisos de Bluetooth para conectar con la impresora.", se))
            } catch (e: IOException) {
                closeQuietly()
                Result.failure(
                    IllegalStateException(
                        "No se pudo conectar con la Zebra ZQ320 ($macAddress). Verifique que esté encendida y cerca del teléfono.",
                        e
                    )
                )
            } catch (e: Exception) {
                closeQuietly()
                Result.failure(IllegalStateException("No se pudo conectar con la impresora Bluetooth. Verifique que esté encendida y cerca del teléfono.", e))
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun openRfcommSocket(device: BluetoothDevice): BluetoothSocket {
        // 1) RFCOMM Insecure (no exige vínculo previo / compatible con ZQ320 "Cercana")
        var insecureSocket: BluetoothSocket? = null
        try {
            insecureSocket = device.createInsecureRfcommSocketToServiceRecord(SPP_UUID)
            insecureSocket.connect()
            return insecureSocket
        } catch (insecureError: IOException) {
            runCatching { insecureSocket?.close() }

            // 2) Fallback a RFCOMM Secure
            var secureSocket: BluetoothSocket? = null
            try {
                secureSocket = device.createRfcommSocketToServiceRecord(SPP_UUID)
                secureSocket.connect()
                return secureSocket
            } catch (secureError: IOException) {
                runCatching { secureSocket?.close() }

                // 3) Fallback por reflexión al canal RFCOMM 1
                var reflectionSocket: BluetoothSocket? = null
                try {
                    val method = device.javaClass.getMethod("createRfcommSocket", Int::class.javaPrimitiveType)
                    reflectionSocket = method.invoke(device, 1) as BluetoothSocket
                    reflectionSocket.connect()
                    return reflectionSocket
                } catch (reflectionError: Exception) {
                    runCatching { reflectionSocket?.close() }
                    throw IOException(
                        "Fallo en conexión SPP (insecure: ${insecureError.message}; secure: ${secureError.message}; rfcomm(1): ${reflectionError.message})",
                        insecureError
                    )
                }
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
            val currentSocket = socket
            if (currentSocket == null || !currentSocket.isConnected) {
                return@withLock Result.failure(
                    IllegalStateException("La impresora Zebra ZQ320 no está conectada. Reconecte antes de imprimir.")
                )
            }
            try {
                val out = currentSocket.outputStream
                if (prefix.isNotEmpty()) {
                    out.write(prefix)
                    out.flush()
                    if (pauseAfterPrefixMs > 0L) {
                        delay(pauseAfterPrefixMs)
                    }
                }
                writeInChunks(out, payload)
                out.flush()
                delay(250L)
                Result.success(Unit)
            } catch (se: SecurityException) {
                closeQuietly()
                Result.failure(IllegalStateException("Faltan permisos de Bluetooth para enviar datos a la impresora.", se))
            } catch (e: IOException) {
                closeQuietly()
                Result.failure(
                    IllegalStateException(
                        "Se perdió la conexión durante la impresión. Verifique que la impresora esté encendida y con papel, y reintente sin generar otra factura.",
                        e
                    )
                )
            } catch (e: Exception) {
                closeQuietly()
                Result.failure(IllegalStateException("No se pudo imprimir el comprobante. Puede reintentar o compartir por WhatsApp/PDF.", e))
            }
        }
    }

    private fun writeInChunks(out: OutputStream, data: ByteArray) {
        var offset = 0
        val chunkSize = 1024
        while (offset < data.size) {
            val length = minOf(chunkSize, data.size - offset)
            out.write(data, offset, length)
            offset += length
        }
    }

    override suspend fun queryStatus(): PrinterDiagnosticStatus {
        return if (isConnected()) {
            PrinterDiagnosticStatus(
                isReady = true,
                summary = "Conectada vía SPP (${activeAddress ?: "N/A"})",
                driverUsed = driverName
            )
        } else {
            PrinterDiagnosticStatus(
                isReady = false,
                summary = "Desconectada",
                driverUsed = driverName
            )
        }
    }

    override suspend fun verifyConnection(): Boolean = withContext(Dispatchers.IO) {
        if (mutex.isLocked) {
            return@withContext isConnected()
        }
        mutex.withLock {
            val adapter = bluetoothAdapter()
            val currentSocket = socket
            if (adapter == null || !adapter.isEnabled || currentSocket == null || !currentSocket.isConnected) {
                closeQuietly()
                return@withLock false
            }
            try {
                val input = currentSocket.inputStream
                val drainBuf = ByteArray(256)
                while (input.available() > 0) {
                    val read = input.read(drainBuf, 0, minOf(drainBuf.size, input.available()))
                    if (read <= 0) break
                }

                val out = currentSocket.outputStream
                out.write(HEARTBEAT_SGD_PROBE)
                out.flush()
                delay(150L)

                while (input.available() > 0) {
                    val read = input.read(drainBuf, 0, minOf(drainBuf.size, input.available()))
                    if (read <= 0) break
                }

                currentSocket.isConnected && adapter.isEnabled
            } catch (_: Exception) {
                closeQuietly()
                false
            }
        }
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
        runCatching { socket?.outputStream?.close() }
        runCatching { socket?.inputStream?.close() }
        runCatching { socket?.close() }
        socket = null
        activeAddress = null
    }

    companion object {
        private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
        private val HEARTBEAT_SGD_PROBE: ByteArray =
            "! U1 getvar \"device.friendly_name\"\r\n".toByteArray(Charsets.US_ASCII)
    }
}
