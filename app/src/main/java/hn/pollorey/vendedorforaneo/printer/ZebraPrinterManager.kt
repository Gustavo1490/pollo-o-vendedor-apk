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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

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
    private val connectionMutex = Mutex()
    private val favoriteStore = FavoritePrinterStore(context)
    private val managerScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var heartbeatJob: Job? = null

    val isLinkOsSdkInstalled: Boolean
        get() = LinkOsSdkTransport.isSdkAvailable()

    private val activeTransport: ZebraPrinterTransport
        get() = if (isLinkOsSdkInstalled) linkOsTransport else sppTransport

    private val _connectionState = MutableStateFlow<PrinterConnectionState>(PrinterConnectionState.Disconnected)
    val connectionState: StateFlow<PrinterConnectionState> = _connectionState.asStateFlow()

    val favoritePrinter: StateFlow<FavoritePrinter?> = favoriteStore.favoritePrinter

    private val _connectionSheetState = MutableStateFlow<PrinterConnectionSheetState>(PrinterConnectionSheetState.Hidden)
    val connectionSheetState: StateFlow<PrinterConnectionSheetState> = _connectionSheetState.asStateFlow()

    private var lastAutoConnectAttemptAtMs: Long = 0L
    private var lastAutoConnectMac: String? = null

    private val _discoveredDevices = MutableStateFlow<List<BluetoothPrinterDevice>>(emptyList())
    val discoveredDevices: StateFlow<List<BluetoothPrinterDevice>> = _discoveredDevices.asStateFlow()

    private val _deviceListMode = MutableStateFlow(DeviceListMode.BONDED_ONLY)
    val deviceListMode: StateFlow<DeviceListMode> = _deviceListMode.asStateFlow()

    private val _isBluetoothEnabled = MutableStateFlow(isBluetoothEnabled())
    val isBluetoothEnabledState: StateFlow<Boolean> = _isBluetoothEnabled.asStateFlow()

    private val _disconnectNotices = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val disconnectNotices: SharedFlow<String> = _disconnectNotices.asSharedFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private var discoveryReceiver: BroadcastReceiver? = null
    private var bluetoothStateReceiver: BroadcastReceiver? = null

    init {
        registerBluetoothStateReceiver()
    }

    @SuppressLint("MissingPermission")
    private fun registerBluetoothStateReceiver() {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                when (intent?.action) {
                    BluetoothAdapter.ACTION_STATE_CHANGED -> {
                        val state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)
                        _isBluetoothEnabled.value = (state == BluetoothAdapter.STATE_ON)
                        if (state == BluetoothAdapter.STATE_OFF || state == BluetoothAdapter.STATE_TURNING_OFF) {
                            stopDiscovery()
                            _discoveredDevices.value = emptyList()
                            val wasActive = _connectionState.value is PrinterConnectionState.Connected ||
                                _connectionState.value is PrinterConnectionState.Printing ||
                                activeTransport.isConnected()
                            activeTransport.forceCloseQuietly()
                            managerScope.launch {
                                handleConnectionLost(showNotice = wasActive)
                            }
                        }
                    }

                    BluetoothDevice.ACTION_ACL_DISCONNECTED -> {
                        val device: BluetoothDevice? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                        } else {
                            @Suppress("DEPRECATION")
                            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                        }
                        val mac = device?.address ?: return
                        val connectedMac = activeTransport.connectedAddress()
                            ?: (_connectionState.value as? PrinterConnectionState.Connected)?.macAddress
                            ?: if (_connectionState.value is PrinterConnectionState.Printing) {
                                favoriteStore.getFavorite()?.macAddress
                            } else {
                                null
                            }
                        if (connectedMac != null && connectedMac.equals(mac, ignoreCase = true)) {
                            activeTransport.forceCloseQuietly()
                            managerScope.launch {
                                handleConnectionLost(showNotice = true)
                            }
                        }
                    }
                }
            }
        }
        bluetoothStateReceiver = receiver
        val filter = IntentFilter().apply {
            addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
            addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            context.registerReceiver(receiver, filter)
        }
    }

    private fun startHeartbeat() {
        heartbeatJob?.cancel()
        heartbeatJob = managerScope.launch {
            while (isActive) {
                delay(HEARTBEAT_INTERVAL_MS)
                when (_connectionState.value) {
                    is PrinterConnectionState.Printing,
                    is PrinterConnectionState.Connecting -> continue
                    is PrinterConnectionState.Connected -> Unit
                    else -> break
                }
                if (!isBluetoothEnabled()) {
                    handleConnectionLost(showNotice = true)
                    break
                }
                val stillAlive = activeTransport.verifyConnection()
                if (!stillAlive) {
                    handleConnectionLost(showNotice = true)
                    break
                }
            }
        }
    }

    private fun stopHeartbeat() {
        heartbeatJob?.cancel()
        heartbeatJob = null
    }

    private suspend fun handleConnectionLost(showNotice: Boolean) {
        stopHeartbeat()
        activeTransport.forceCloseQuietly()
        activeTransport.disconnect()
        _connectionState.value = PrinterConnectionState.Disconnected
        val currentSheet = _connectionSheetState.value
        if (currentSheet is PrinterConnectionSheetState.Connected || currentSheet is PrinterConnectionSheetState.Connecting) {
            _connectionSheetState.value = PrinterConnectionSheetState.Hidden
        }
        if (showNotice) {
            _disconnectNotices.tryEmit("Impresora sin conexión")
        }
    }

    private fun bluetoothAdapter(): BluetoothAdapter? {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        return manager?.adapter
    }

    fun isBluetoothSupported(): Boolean = bluetoothAdapter() != null

    fun isBluetoothEnabled(): Boolean = bluetoothAdapter()?.isEnabled == true

    fun isConnected(): Boolean = activeTransport.isConnected()

    fun dismissConnectionSheet() {
        _connectionSheetState.value = PrinterConnectionSheetState.Hidden
    }

    fun clearDiscoveredDevices() {
        _discoveredDevices.value = emptyList()
    }

    @SuppressLint("MissingPermission")
    fun refreshBondedDevices(): Result<List<BluetoothPrinterDevice>> {
        stopDiscovery()
        _deviceListMode.value = DeviceListMode.BONDED_ONLY
        if (!BluetoothPermissionHelper.hasAllPermissions(context)) {
            _discoveredDevices.value = emptyList()
            return Result.failure(IllegalStateException("Otorgue los permisos de Bluetooth para buscar la impresora Zebra ZQ320."))
        }
        val adapter = bluetoothAdapter()
        if (adapter == null) {
            _isBluetoothEnabled.value = false
            _discoveredDevices.value = emptyList()
            return Result.failure(IllegalStateException("Bluetooth no disponible en este equipo."))
        }
        _isBluetoothEnabled.value = adapter.isEnabled
        if (!adapter.isEnabled) {
            _discoveredDevices.value = emptyList()
            return Result.failure(IllegalStateException("Encienda el Bluetooth para continuar"))
        }

        val sortedBonded = adapter.bondedDevices.orEmpty()
            .map { device -> device.toPrinterDevice(isBonded = true) }
            .sortedWith(
                compareByDescending<BluetoothPrinterDevice> { it.isLikelyZebra }
                    .thenBy { it.name.lowercase() }
            )
        _discoveredDevices.value = sortedBonded
        return Result.success(sortedBonded)
    }

    @SuppressLint("MissingPermission")
    fun startDiscovery(): Result<Unit> {
        if (!BluetoothPermissionHelper.hasAllPermissions(context)) {
            stopDiscovery()
            _discoveredDevices.value = emptyList()
            return Result.failure(IllegalStateException("Permisos de Bluetooth requeridos para buscar dispositivos."))
        }
        val adapter = bluetoothAdapter()
        if (adapter == null) {
            _isBluetoothEnabled.value = false
            stopDiscovery()
            _discoveredDevices.value = emptyList()
            return Result.failure(IllegalStateException("Bluetooth no disponible en este equipo."))
        }
        _isBluetoothEnabled.value = adapter.isEnabled
        if (!adapter.isEnabled) {
            stopDiscovery()
            _discoveredDevices.value = emptyList()
            return Result.failure(IllegalStateException("Encienda el Bluetooth para continuar"))
        }

        stopDiscovery()
        _deviceListMode.value = DeviceListMode.DISCOVERED
        _discoveredDevices.value = emptyList()
        val bonded = adapter.bondedDevices.orEmpty().map { device ->
            device.toPrinterDevice(isBonded = true)
        }
        mergeDevices(bonded)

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

    suspend fun connect(deviceName: String, macAddress: String): Result<Unit> =
        connectionMutex.withLock {
            connectLocked(deviceName = deviceName, macAddress = macAddress, forceReconnect = false)
        }

    /**
     * Intenta reconectar automáticamente una sola vez a la impresora favorita guardada
     * si el Bluetooth está activo y con permisos concedidos. Protegido por [connectionMutex].
     */
    suspend fun autoConnectFavorite(): Result<Unit> {
        if (!BluetoothPermissionHelper.hasAllPermissions(context) || !isBluetoothEnabled()) {
            return Result.failure(IllegalStateException("Bluetooth apagado o sin permisos para reconexión automática."))
        }
        if (connectionMutex.isLocked) {
            return Result.success(Unit)
        }
        return connectionMutex.withLock {
            val fav = favoriteStore.getFavorite() ?: run {
                val cfg = configRepository.getConfig()
                if (cfg.macAddress.isNotBlank()) {
                    val migrated = FavoritePrinter(
                        name = cfg.deviceName.ifBlank { "Zebra ZQ320" },
                        macAddress = cfg.macAddress
                    )
                    favoriteStore.save(migrated.name, migrated.macAddress)
                    migrated
                } else {
                    null
                }
            } ?: return@withLock Result.failure(IllegalStateException("No hay impresora favorita guardada."))

            if (activeTransport.isConnected() &&
                activeTransport.connectedAddress().equals(fav.macAddress, ignoreCase = true)
            ) {
                _connectionState.value = PrinterConnectionState.Connected(
                    deviceName = fav.name,
                    macAddress = fav.macAddress,
                    driverName = activeTransport.driverName
                )
                startHeartbeat()
                return@withLock Result.success(Unit)
            }

            val now = System.currentTimeMillis()
            if (lastAutoConnectMac.equals(fav.macAddress, ignoreCase = true) &&
                (now - lastAutoConnectAttemptAtMs) < AUTO_CONNECT_DEBOUNCE_MS
            ) {
                return@withLock Result.success(Unit)
            }
            lastAutoConnectMac = fav.macAddress
            lastAutoConnectAttemptAtMs = now

            connectLocked(deviceName = fav.name, macAddress = fav.macAddress, forceReconnect = false)
        }
    }

    suspend fun hasFavoritePrinter(): Boolean {
        if (favoriteStore.getFavorite() != null) return true
        return configRepository.getConfig().macAddress.isNotBlank()
    }

    suspend fun reconnectFavoriteFromIndicator(): Result<Unit> {
        return connectionMutex.withLock {
            val fav = favoriteStore.getFavorite() ?: run {
                val cfg = configRepository.getConfig()
                if (cfg.macAddress.isNotBlank()) {
                    val migrated = FavoritePrinter(
                        name = cfg.deviceName.ifBlank { "Zebra ZQ320" },
                        macAddress = cfg.macAddress
                    )
                    favoriteStore.save(migrated.name, migrated.macAddress)
                    migrated
                } else {
                    null
                }
            } ?: return@withLock Result.failure(IllegalStateException("No hay impresora favorita guardada."))

            connectLocked(deviceName = fav.name, macAddress = fav.macAddress, forceReconnect = true)
        }
    }

    private suspend fun connectLocked(
        deviceName: String,
        macAddress: String,
        forceReconnect: Boolean
    ): Result<Unit> {
        val resolvedName = deviceName.ifBlank { "Zebra ZQ320" }
        if (!BluetoothPermissionHelper.hasAllPermissions(context)) {
            stopHeartbeat()
            val msg = "Permisos de Bluetooth no concedidos."
            _connectionState.value = PrinterConnectionState.Error(msg)
            _connectionSheetState.value = PrinterConnectionSheetState.Error(
                deviceName = resolvedName,
                macAddress = macAddress,
                detailMessage = msg
            )
            return Result.failure(IllegalStateException(msg))
        }
        if (!isBluetoothEnabled()) {
            stopHeartbeat()
            val msg = "El Bluetooth está apagado. Enciéndalo para conectar la Zebra ZQ320."
            _connectionState.value = PrinterConnectionState.Error(msg)
            _connectionSheetState.value = PrinterConnectionSheetState.Error(
                deviceName = resolvedName,
                macAddress = macAddress,
                detailMessage = msg
            )
            return Result.failure(IllegalStateException(msg))
        }

        stopDiscovery()
        _connectionState.value = PrinterConnectionState.Connecting(resolvedName)
        _connectionSheetState.value = PrinterConnectionSheetState.Connecting(
            deviceName = resolvedName,
            macAddress = macAddress
        )

        if (forceReconnect) {
            activeTransport.disconnect()
        }

        val result = activeTransport.connect(macAddress)
        if (result.isSuccess) {
            favoriteStore.save(resolvedName, macAddress)
            val currentCfg = configRepository.getConfig()
            configRepository.saveConfig(
                currentCfg.copy(
                    deviceName = resolvedName,
                    macAddress = macAddress,
                    lastConnectedAt = System.currentTimeMillis()
                )
            )
            _connectionState.value = PrinterConnectionState.Connected(
                deviceName = resolvedName,
                macAddress = macAddress,
                driverName = activeTransport.driverName
            )
            _connectionSheetState.value = PrinterConnectionSheetState.Connected(
                deviceName = resolvedName,
                macAddress = macAddress
            )
            startHeartbeat()
        } else {
            stopHeartbeat()
            val errMsg = result.exceptionOrNull()?.message ?: "Error al conectar con la impresora."
            _connectionState.value = PrinterConnectionState.Error(errMsg)
            _connectionSheetState.value = PrinterConnectionSheetState.Error(
                deviceName = resolvedName,
                macAddress = macAddress,
                detailMessage = errMsg
            )
        }
        return result
    }

    suspend fun disconnect() {
        connectionMutex.withLock {
            stopHeartbeat()
            activeTransport.disconnect()
            _connectionState.value = PrinterConnectionState.Disconnected
            _connectionSheetState.value = PrinterConnectionSheetState.Hidden
        }
    }

    suspend fun setPrinterLanguage(language: PrinterLanguage) {
        val cfg = configRepository.getConfig()
        configRepository.saveConfig(cfg.copy(language = language))
    }

    suspend fun printTestPage(sellerName: String, vehicleId: String): Result<Unit> {
        val cfg = configRepository.getConfig()
        return try {
            val lines = ReceiptLayoutEngine.buildTestPageLines(
                sellerName = sellerName,
                vehicleId = vehicleId,
                driverName = activeTransport.driverName,
                language = cfg.language
            )
            val result = sendLinesWithAutoReconnect(
                cfg = cfg,
                lines = lines,
                printingMessage = "Imprimiendo página de prueba..."
            )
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
            val lines = ReceiptLayoutEngine.buildInvoiceLines(
                invoiceWithItems = invoiceWithItems,
                fiscalConfig = fiscalConfigProvider.getConfig(),
                isReprint = isReprint
            )
            val printingMsg = if (isReprint) {
                "Reimprimiendo ${invoiceWithItems.invoice.documentNumber}..."
            } else {
                "Imprimiendo ${invoiceWithItems.invoice.documentNumber}..."
            }
            val sendResult = sendLinesWithAutoReconnect(
                cfg = cfg,
                lines = lines,
                printingMessage = printingMsg
            )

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

    private suspend fun sendLinesWithAutoReconnect(
        cfg: PrinterConfigEntity,
        lines: List<ReceiptLayoutEngine.TicketLine>,
        printingMessage: String
    ): Result<Unit> {
        val fav = favoriteStore.getFavorite()
        val targetMac = cfg.macAddress.ifBlank { fav?.macAddress.orEmpty() }
        val targetName = cfg.deviceName.ifBlank { fav?.name ?: "Zebra ZQ320" }
        if (targetMac.isBlank()) {
            val msg = "No hay ninguna impresora Zebra ZQ320 seleccionada. Configure la impresora en el módulo Impresora."
            _connectionState.value = PrinterConnectionState.Error(msg)
            return Result.failure(IllegalStateException(msg))
        }

        if (!activeTransport.isConnected() ||
            !activeTransport.connectedAddress().equals(targetMac, ignoreCase = true)
        ) {
            val conn = connectionMutex.withLock {
                connectLocked(deviceName = targetName, macAddress = targetMac, forceReconnect = false)
            }
            if (conn.isFailure) return conn
        }

        _connectionState.value = PrinterConnectionState.Printing(printingMessage)
        val firstAttempt = dispatchPayload(lines, cfg.language)
        if (firstAttempt.isSuccess) return firstAttempt

        // Si el socket se desconectó (ej. impresora en reposo), reconectar automáticamente y reintentar una vez
        val reconnect = connectionMutex.withLock {
            connectLocked(deviceName = targetName, macAddress = targetMac, forceReconnect = true)
        }
        if (reconnect.isFailure) return firstAttempt

        _connectionState.value = PrinterConnectionState.Printing(printingMessage)
        return dispatchPayload(lines, cfg.language)
    }

    private suspend fun dispatchPayload(
        lines: List<ReceiptLayoutEngine.TicketLine>,
        language: PrinterLanguage
    ): Result<Unit> {
        return when (language) {
            PrinterLanguage.CPCL -> activeTransport.sendWithPrefix(
                prefix = ReceiptLayoutEngine.buildCpclJournalSetvarBytes(),
                payload = ReceiptLayoutEngine.buildCpclDocumentBytes(lines),
                pauseAfterPrefixMs = 150L
            )
            PrinterLanguage.ZPL -> activeTransport.sendBytes(
                ReceiptLayoutEngine.buildPrinterPayload(lines, PrinterLanguage.ZPL)
            )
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
            var sendRes = sppTransport.sendBytes(escPosBytes)
            if (sendRes.isFailure) {
                sppTransport.disconnect()
                val reconn = sppTransport.connect(targetMac)
                if (reconn.isSuccess) {
                    sendRes = sppTransport.sendBytes(escPosBytes)
                }
            }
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

    private fun restoreStateAfterPrint(cfg: PrinterConfigEntity, result: Result<Unit>) {
        val fav = favoriteStore.getFavorite()
        val devName = cfg.deviceName.ifBlank { fav?.name ?: "Zebra ZQ320" }
        val devMac = cfg.macAddress.ifBlank { fav?.macAddress.orEmpty() }
        if (result.isSuccess && activeTransport.isConnected()) {
            _connectionState.value = PrinterConnectionState.Connected(
                deviceName = devName,
                macAddress = devMac,
                driverName = activeTransport.driverName
            )
            startHeartbeat()
        } else {
            stopHeartbeat()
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

    companion object {
        private const val AUTO_CONNECT_DEBOUNCE_MS = 3_000L
        private const val HEARTBEAT_INTERVAL_MS = 12_000L
    }
}
