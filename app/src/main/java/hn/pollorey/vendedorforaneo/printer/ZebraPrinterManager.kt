package hn.pollorey.vendedorforaneo.printer

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import hn.pollorey.vendedorforaneo.data.local.dao.InvoiceWithItems
import hn.pollorey.vendedorforaneo.data.local.entity.PrinterConfigEntity
import hn.pollorey.vendedorforaneo.data.repository.PrinterConfigRepository
import hn.pollorey.vendedorforaneo.data.repository.RouteOperationsRepository
import hn.pollorey.vendedorforaneo.domain.fiscal.FiscalDocumentConfigProvider
import hn.pollorey.vendedorforaneo.domain.model.PrinterLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object BluetoothPermissionHelper {
    fun requiredPermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT
            )
        } else {
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }
    }

    fun hasAllPermissions(context: Context): Boolean {
        return requiredPermissions().all { perm ->
            ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
        }
    }
}

class ZebraPrinterManager(
    private val context: Context,
    private val configRepository: PrinterConfigRepository,
    private val routeRepository: RouteOperationsRepository,
    private val fiscalConfigProvider: FiscalDocumentConfigProvider
) {
    private val sppTransport: ZebraPrinterTransport = BluetoothSppTransport(context)
    private val linkOsTransport: ZebraPrinterTransport = LinkOsSdkTransport()

    val isLinkOsSdkInstalled: Boolean
        get() = LinkOsSdkTransport.isSdkAvailable()

    private val activeTransport: ZebraPrinterTransport
        get() = if (isLinkOsSdkInstalled) linkOsTransport else sppTransport

    private val _connectionState = MutableStateFlow<PrinterConnectionState>(PrinterConnectionState.Disconnected)
    val connectionState: StateFlow<PrinterConnectionState> = _connectionState.asStateFlow()

    private val _discoveredDevices = MutableStateFlow<List<BluetoothPrinterDevice>>(emptyList())
    val discoveredDevices: StateFlow<List<BluetoothPrinterDevice>> = _discoveredDevices.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private var discoveryReceiver: BroadcastReceiver? = null

    private fun bluetoothAdapter(): BluetoothAdapter? {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        return manager?.adapter
    }

    fun isBluetoothSupported(): Boolean = bluetoothAdapter() != null

    fun isBluetoothEnabled(): Boolean = bluetoothAdapter()?.isEnabled == true

    @SuppressLint("MissingPermission")
    fun refreshBondedDevices(): Result<List<BluetoothPrinterDevice>> {
        if (!BluetoothPermissionHelper.hasAllPermissions(context)) {
            return Result.failure(IllegalStateException("Otorgue los permisos de Bluetooth para buscar la impresora Zebra ZQ320."))
        }
        val adapter = bluetoothAdapter()
            ?: return Result.failure(IllegalStateException("Bluetooth no disponible en este equipo."))
        if (!adapter.isEnabled) {
            return Result.failure(IllegalStateException("Active el Bluetooth del teléfono para detectar impresoras."))
        }

        val bonded = adapter.bondedDevices.orEmpty().map { device ->
            device.toPrinterDevice(isBonded = true)
        }
        mergeDevices(bonded)
        return Result.success(_discoveredDevices.value)
    }

    @SuppressLint("MissingPermission")
    fun startDiscovery(): Result<Unit> {
        if (!BluetoothPermissionHelper.hasAllPermissions(context)) {
            return Result.failure(IllegalStateException("Permisos de Bluetooth requeridos para buscar dispositivos."))
        }
        val adapter = bluetoothAdapter()
            ?: return Result.failure(IllegalStateException("Bluetooth no disponible en este equipo."))
        if (!adapter.isEnabled) {
            return Result.failure(IllegalStateException("El Bluetooth está apagado. Actívelo e intente nuevamente."))
        }

        refreshBondedDevices()
        stopDiscovery()

        val receiver = object : BroadcastReceiver() {
            @SuppressLint("MissingPermission")
            override fun onReceive(ctx: Context?, intent: Intent?) {
                when (intent?.action) {
                    BluetoothDevice.ACTION_FOUND -> {
                        val device: BluetoothDevice? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                        } else {
                            @Suppress("DEPRECATION")
                            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                        }
                        if (device != null && !device.address.isNullOrBlank()) {
                            mergeDevices(listOf(device.toPrinterDevice(isBonded = device.bondState == BluetoothDevice.BOND_BONDED)))
                        }
                    }
                    BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                        _isScanning.value = false
                    }
                }
            }
        }
        discoveryReceiver = receiver
        val filter = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_FOUND)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            context.registerReceiver(receiver, filter)
        }

        if (adapter.isDiscovering) {
            adapter.cancelDiscovery()
        }
        val started = adapter.startDiscovery()
        _isScanning.value = started
        return if (started) Result.success(Unit) else Result.failure(
            IllegalStateException("No se pudo iniciar el escaneo Bluetooth.")
        )
    }

    @SuppressLint("MissingPermission")
    fun stopDiscovery() {
        runCatching {
            val adapter = bluetoothAdapter()
            if (adapter?.isDiscovering == true) {
                adapter.cancelDiscovery()
            }
        }
        discoveryReceiver?.let { receiver ->
            runCatching { context.unregisterReceiver(receiver) }
        }
        discoveryReceiver = null
        _isScanning.value = false
    }

    suspend fun connect(deviceName: String, macAddress: String): Result<Unit> {
        if (!BluetoothPermissionHelper.hasAllPermissions(context)) {
            val msg = "Permisos de Bluetooth no concedidos."
            _connectionState.value = PrinterConnectionState.Error(msg)
            return Result.failure(IllegalStateException(msg))
        }
        stopDiscovery()
        _connectionState.value = PrinterConnectionState.Connecting(deviceName.ifBlank { macAddress })

        val result = activeTransport.connect(macAddress)
        if (result.isSuccess) {
            val currentCfg = configRepository.getConfig()
            configRepository.saveConfig(
                currentCfg.copy(
                    deviceName = deviceName.ifBlank { "Zebra ZQ320" },
                    macAddress = macAddress,
                    lastConnectedAt = System.currentTimeMillis()
                )
            )
            _connectionState.value = PrinterConnectionState.Connected(
                deviceName = deviceName.ifBlank { "Zebra ZQ320" },
                macAddress = macAddress,
                driverName = activeTransport.driverName
            )
        } else {
            _connectionState.value = PrinterConnectionState.Error(
                result.exceptionOrNull()?.message ?: "Error al conectar con la impresora."
            )
        }
        return result
    }

    suspend fun disconnect() {
        activeTransport.disconnect()
        _connectionState.value = PrinterConnectionState.Disconnected
    }

    suspend fun setPrinterLanguage(language: PrinterLanguage) {
        val cfg = configRepository.getConfig()
        configRepository.saveConfig(cfg.copy(language = language))
    }

    suspend fun printTestPage(sellerName: String, vehicleId: String): Result<Unit> {
        val cfg = configRepository.getConfig()
        return try {
            val ensureConnected = ensurePrinterConnected(cfg)
            if (ensureConnected.isFailure) return ensureConnected

            _connectionState.value = PrinterConnectionState.Printing("Imprimiendo página de prueba...")
            val lines = ReceiptLayoutEngine.buildTestPageLines(
                sellerName = sellerName,
                vehicleId = vehicleId,
                driverName = activeTransport.driverName,
                language = cfg.language
            )
            val bytes = ReceiptLayoutEngine.buildPrinterPayload(lines, cfg.language)
            val result = activeTransport.sendBytes(bytes)
            restoreStateAfterPrint(cfg, result)
            result
        } catch (se: SecurityException) {
            val fail = Result.failure<Unit>(IllegalStateException("Faltan permisos de Bluetooth para imprimir.", se))
            restoreStateAfterPrint(cfg, fail)
            fail
        } catch (t: Throwable) {
            val fail = Result.failure<Unit>(IllegalStateException("No se pudo imprimir la página de prueba.", t))
            restoreStateAfterPrint(cfg, fail)
            fail
        }
    }

    /**
     * Imprime o reimprime una factura existente sin crear otra factura ni alterar inventario.
     */
    suspend fun printInvoice(
        invoiceWithItems: InvoiceWithItems,
        isReprint: Boolean
    ): Result<Unit> {
        val cfg = configRepository.getConfig()
        return try {
            val ensureConnected = ensurePrinterConnected(cfg)
            if (ensureConnected.isFailure) {
                routeRepository.recordPrintAttempt(invoiceWithItems.invoice.id, success = false)
                return ensureConnected
            }

            _connectionState.value = PrinterConnectionState.Printing(
                if (isReprint) "Reimprimiendo ${invoiceWithItems.invoice.documentNumber}..."
                else "Imprimiendo ${invoiceWithItems.invoice.documentNumber}..."
            )

            val lines = ReceiptLayoutEngine.buildInvoiceLines(
                invoiceWithItems = invoiceWithItems,
                fiscalConfig = fiscalConfigProvider.getConfig(),
                isReprint = isReprint
            )
            val payload = ReceiptLayoutEngine.buildPrinterPayload(lines, cfg.language)
            val sendResult = activeTransport.sendBytes(payload)

            routeRepository.recordPrintAttempt(
                invoiceId = invoiceWithItems.invoice.id,
                success = sendResult.isSuccess
            )
            restoreStateAfterPrint(cfg, sendResult)
            sendResult
        } catch (se: SecurityException) {
            routeRepository.recordPrintAttempt(invoiceWithItems.invoice.id, success = false)
            val fail = Result.failure<Unit>(IllegalStateException("Faltan permisos de Bluetooth para imprimir.", se))
            restoreStateAfterPrint(cfg, fail)
            fail
        } catch (t: Throwable) {
            routeRepository.recordPrintAttempt(invoiceWithItems.invoice.id, success = false)
            val fail = Result.failure<Unit>(IllegalStateException("No se pudo imprimir el comprobante. Puede reintentar o compartir por WhatsApp/PDF.", t))
            restoreStateAfterPrint(cfg, fail)
            fail
        }
    }

    /**
     * Imprime en impresora térmica Bluetooth usando ESC/POS estándar (sin dependencias externas).
     * Si no hay impresora configurada, intenta usar la primera impresora Bluetooth vinculada.
     */
    @SuppressLint("MissingPermission")
    suspend fun printEscPosReceipt(
        invoiceWithItems: InvoiceWithItems,
        isReprint: Boolean = false
    ): Result<String> {
        if (!BluetoothPermissionHelper.hasAllPermissions(context)) {
            return Result.failure(IllegalStateException("Otorgue los permisos de Bluetooth para imprimir."))
        }
        val adapter = bluetoothAdapter()
        if (adapter == null || !adapter.isEnabled) {
            return Result.failure(IllegalStateException("Active el Bluetooth del teléfono para imprimir."))
        }

        return try {
            val cfg = configRepository.getConfig()
            val bonded = runCatching { adapter.bondedDevices.orEmpty().toList() }.getOrDefault(emptyList())
            val targetMac = cfg.macAddress.takeIf { it.isNotBlank() }
                ?: bonded.firstOrNull { dev ->
                    val n = runCatching { dev.name }.getOrNull().orEmpty().uppercase()
                    n.contains("POS") || n.contains("PRINTER") || n.contains("MPT") || n.contains("RPP") || n.contains("ZQ") || n.contains("ZEBRA") || n.contains("XP-") || n.contains("BT")
                }?.address
                ?: bonded.firstOrNull()?.address

            if (targetMac.isNullOrBlank()) {
                return Result.failure(IllegalStateException("No hay impresora térmica Bluetooth vinculada en el teléfono."))
            }

            if (!sppTransport.isConnected()) {
                val conn = sppTransport.connect(targetMac)
                if (conn.isFailure) {
                    routeRepository.recordPrintAttempt(invoiceWithItems.invoice.id, success = false)
                    return Result.failure(conn.exceptionOrNull() ?: IllegalStateException("No se pudo conectar a la impresora Bluetooth."))
                }
            }

            val lines = ReceiptLayoutEngine.buildInvoiceLines(
                invoiceWithItems = invoiceWithItems,
                fiscalConfig = fiscalConfigProvider.getConfig(),
                isReprint = isReprint
            )
            val escPosBytes = ReceiptLayoutEngine.renderEscPos(lines)
            val sendRes = sppTransport.sendBytes(escPosBytes)
            routeRepository.recordPrintAttempt(invoiceWithItems.invoice.id, success = sendRes.isSuccess)
            sendRes.map { "Comprobante enviado a impresora térmica Bluetooth ($targetMac)." }
        } catch (se: SecurityException) {
            routeRepository.recordPrintAttempt(invoiceWithItems.invoice.id, success = false)
            Result.failure(IllegalStateException("Faltan permisos de Bluetooth para imprimir.", se))
        } catch (t: Throwable) {
            routeRepository.recordPrintAttempt(invoiceWithItems.invoice.id, success = false)
            Result.failure(IllegalStateException("No se pudo imprimir el comprobante. Puede reintentar o compartir por WhatsApp/PDF.", t))
        }
    }

    private suspend fun ensurePrinterConnected(cfg: PrinterConfigEntity): Result<Unit> {
        if (activeTransport.isConnected()) return Result.success(Unit)
        if (cfg.macAddress.isBlank()) {
            val msg = "No hay ninguna impresora Zebra ZQ320 seleccionada. Configure la impresora en el módulo Impresora."
            _connectionState.value = PrinterConnectionState.Error(msg)
            return Result.failure(IllegalStateException(msg))
        }
        return connect(cfg.deviceName.ifBlank { "Zebra ZQ320" }, cfg.macAddress)
    }

    private fun restoreStateAfterPrint(cfg: PrinterConfigEntity, result: Result<Unit>) {
        if (result.isSuccess && activeTransport.isConnected()) {
            _connectionState.value = PrinterConnectionState.Connected(
                deviceName = cfg.deviceName.ifBlank { "Zebra ZQ320" },
                macAddress = cfg.macAddress,
                driverName = activeTransport.driverName
            )
        } else {
            _connectionState.value = PrinterConnectionState.Error(
                result.exceptionOrNull()?.message ?: "Error al imprimir. Reintente sin crear otra factura."
            )
        }
    }

    @SuppressLint("MissingPermission")
    private fun BluetoothDevice.toPrinterDevice(isBonded: Boolean): BluetoothPrinterDevice {
        val devName = runCatching { name }.getOrNull().orEmpty().ifBlank { "Dispositivo Bluetooth" }
        val upper = devName.uppercase()
        val likelyZebra = upper.contains("ZQ320") ||
            upper.contains("ZEBRA") ||
            upper.contains("ZQ") ||
            upper.startsWith("XX")
        return BluetoothPrinterDevice(
            name = devName,
            macAddress = address,
            isBonded = isBonded,
            isLikelyZebra = likelyZebra
        )
    }

    private fun mergeDevices(incoming: List<BluetoothPrinterDevice>) {
        val byMac = linkedMapOf<String, BluetoothPrinterDevice>()
        for (existing in _discoveredDevices.value) {
            byMac[existing.macAddress] = existing
        }
        for (dev in incoming) {
            byMac[dev.macAddress] = dev
        }
        _discoveredDevices.value = byMac.values.sortedWith(
            compareByDescending<BluetoothPrinterDevice> { it.isLikelyZebra }
                .thenByDescending { it.isBonded }
                .thenBy { it.name.lowercase() }
        )
    }
}
