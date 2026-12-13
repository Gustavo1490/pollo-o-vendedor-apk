package hn.pollorey.vendedorforaneo.printer

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.IOException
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
    private var socket: BluetoothSocket? = null
    private var activeAddress: String? = null

    private fun bluetoothAdapter(): BluetoothAdapter? {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        return manager?.adapter
    }

    override fun isConnected(): Boolean = socket?.isConnected == true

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

                if (adapter.isDiscovering) {
                    runCatching { adapter.cancelDiscovery() }
                }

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
                        "No se pudo conectar con la Zebra ZQ320 ($macAddress). Verifique que esté encendida, vinculada y cerca del teléfono.",
                        e
                    )
                )
            } catch (e: Exception) {
                closeQuietly()
                Result.failure(IllegalStateException("No se pudo conectar con la impresora Bluetooth. Verifique que esté encendida y vinculada.", e))
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun openRfcommSocket(device: android.bluetooth.BluetoothDevice): BluetoothSocket {
        return try {
            val secure = device.createRfcommSocketToServiceRecord(SPP_UUID)
            secure.connect()
            secure
        } catch (secureError: IOException) {
            // Reintento con canal RFCOMM no seguro (común en algunas versiones de firmware Zebra / Android)
            try {
                val insecure = device.createInsecureRfcommSocketToServiceRecord(SPP_UUID)
                insecure.connect()
                insecure
            } catch (_: IOException) {
                throw secureError
            }
        }
    }

    override suspend fun sendBytes(payload: ByteArray): Result<Unit> = withContext(Dispatchers.IO) {
        mutex.withLock {
            val currentSocket = socket
            if (currentSocket == null || !currentSocket.isConnected) {
                return@withLock Result.failure(
                    IllegalStateException("La impresora Zebra ZQ320 no está conectada. Reconecte antes de imprimir.")
                )
            }
            try {
                val out = currentSocket.outputStream
                // Envío por bloques controlados para estabilidad en Bluetooth portátil
                var offset = 0
                val chunkSize = 1024
                while (offset < payload.size) {
                    val length = minOf(chunkSize, payload.size - offset)
                    out.write(payload, offset, length)
                    offset += length
                }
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
    }
}
