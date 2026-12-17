package hn.pollorey.vendedorforaneo.ui.printer

import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.BluetoothSearching
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import hn.pollorey.vendedorforaneo.core.theme.PolloReyColors
import hn.pollorey.vendedorforaneo.core.ui.components.NoticeBanner
import hn.pollorey.vendedorforaneo.core.ui.components.PrimaryActionButton
import hn.pollorey.vendedorforaneo.core.ui.components.SecondaryActionButton
import hn.pollorey.vendedorforaneo.core.ui.components.SectionCard
import hn.pollorey.vendedorforaneo.core.ui.components.ThermalPaperPreview
import hn.pollorey.vendedorforaneo.data.local.entity.PrinterConfigEntity
import hn.pollorey.vendedorforaneo.data.local.entity.SellerSessionEntity
import hn.pollorey.vendedorforaneo.data.repository.PrinterConfigRepository
import hn.pollorey.vendedorforaneo.domain.model.PrinterLanguage
import hn.pollorey.vendedorforaneo.printer.BluetoothPermissionHelper
import hn.pollorey.vendedorforaneo.printer.BluetoothPrinterDevice
import hn.pollorey.vendedorforaneo.printer.DeviceListMode
import hn.pollorey.vendedorforaneo.printer.PrinterConnectionState
import hn.pollorey.vendedorforaneo.printer.ReceiptLayoutEngine
import hn.pollorey.vendedorforaneo.printer.ZebraPrinterManager
import kotlinx.coroutines.launch

@Composable
fun PrinterScreen(
    session: SellerSessionEntity,
    printerManager: ZebraPrinterManager,
    printerConfigRepository: PrinterConfigRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val connectionState by printerManager.connectionState.collectAsState()
    val favoritePrinter by printerManager.favoritePrinter.collectAsState()
    val devices by printerManager.discoveredDevices.collectAsState()
    val deviceListMode by printerManager.deviceListMode.collectAsState()
    val isScanning by printerManager.isScanning.collectAsState()
    val savedConfig by printerConfigRepository.observeConfig().collectAsState(initial = PrinterConfigEntity())

    var hasBtPermissions by remember { mutableStateOf(BluetoothPermissionHelper.hasAllPermissions(context)) }
    var statusBanner by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    var showEnableBluetoothDialog by remember { mutableStateOf(false) }
    var pendingBluetoothAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val enableBluetoothLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        if (printerManager.isBluetoothEnabled()) {
            showEnableBluetoothDialog = false
            statusBanner = null
            val action = pendingBluetoothAction
            pendingBluetoothAction = null
            action?.invoke()
        } else {
            printerManager.clearDiscoveredDevices()
            statusBanner = "Encienda el Bluetooth para continuar" to true
        }
    }

    fun requestEnableBluetooth() {
        try {
            enableBluetoothLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
        } catch (_: Exception) {
            runCatching {
                context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        hasBtPermissions = results.values.all { it }
        if (hasBtPermissions) {
            if (printerManager.isBluetoothEnabled()) {
                val res = printerManager.refreshBondedDevices()
                if (res.isFailure) {
                    statusBanner = (res.exceptionOrNull()?.message ?: "No se pudieron listar dispositivos.") to true
                }
            }
        } else {
            statusBanner = "Debe autorizar los permisos de Bluetooth para detectar y conectar la Zebra ZQ320." to true
        }
    }

    LaunchedEffect(hasBtPermissions) {
        if (hasBtPermissions && printerManager.isBluetoothEnabled()) {
            printerManager.refreshBondedDevices()
            printerManager.autoConnectFavorite()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            printerManager.stopDiscovery()
        }
    }

    val currentConfig = savedConfig ?: PrinterConfigEntity()
    val testPreview = remember(session, currentConfig.language, printerManager.isLinkOsSdkInstalled) {
        ReceiptLayoutEngine.renderPreviewText(
            ReceiptLayoutEngine.buildTestPageLines(
                sellerName = session.sellerName,
                vehicleId = session.vehicleId,
                driverName = if (printerManager.isLinkOsSdkInstalled) "Zebra Link-OS SDK" else "Bluetooth Classic SPP",
                language = currentConfig.language
            )
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionCard(
                title = "Estado de Impresora Zebra ZQ320",
                subtitle = "Rollo térmico 80 mm • Ancho imprimible real: 72 mm (576 dots a 203 dpi)"
            ) {
                val (stateLabel, stateColor) = when (val st = connectionState) {
                    PrinterConnectionState.Disconnected -> "Desconectada" to PolloReyColors.WarningAmber
                    is PrinterConnectionState.Connecting -> "Conectando a ${st.deviceName}..." to PolloReyColors.InfoBlue
                    is PrinterConnectionState.Connected -> "Conectada: ${st.deviceName} (${st.macAddress})" to PolloReyColors.SuccessGreen
                    is PrinterConnectionState.Printing -> st.message to PolloReyColors.InfoBlue
                    is PrinterConnectionState.Error -> "Error: ${st.message}" to PolloReyColors.ErrorRed
                }

                Text(
                    text = stateLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = stateColor,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (printerManager.isLinkOsSdkInstalled) {
                        "Driver activo: SDK Oficial Zebra Link-OS (ZSDK_ANDROID_API.jar)"
                    } else {
                        "Driver activo: Bluetooth Classic SPP (Zebra ZQ320) • Interfaz lista para ZSDK_ANDROID_API.jar"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = PolloReyColors.TextSecondary
                )
                val fav = favoritePrinter
                if (fav != null) {
                    Text(
                        text = "Impresora favorita: ${fav.name} (${fav.macAddress})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PolloReyColors.TextSecondary
                    )
                } else if (currentConfig.macAddress.isNotBlank()) {
                    Text(
                        text = "Impresora guardada: ${currentConfig.deviceName} (${currentConfig.macAddress})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PolloReyColors.TextSecondary
                    )
                }

                Spacer(Modifier.height(12.dp))

                PrimaryActionButton(
                    text = "IMPRIMIR PÁGINA DE PRUEBA",
                    icon = Icons.Default.Print,
                    containerColor = PolloReyColors.OfflineBarBg,
                    enabled = connectionState !is PrinterConnectionState.Printing && connectionState !is PrinterConnectionState.Connecting,
                    onClick = {
                        if (!hasBtPermissions) {
                            permissionLauncher.launch(BluetoothPermissionHelper.requiredPermissions())
                            return@PrimaryActionButton
                        }
                        scope.launch {
                            statusBanner = null
                            val res = printerManager.printTestPage(session.sellerName, session.vehicleId)
                            statusBanner = if (res.isSuccess) {
                                "Página de prueba enviada correctamente a la Zebra ZQ320." to false
                            } else {
                                (res.exceptionOrNull()?.message ?: "Error al imprimir página de prueba.") to true
                            }
                        }
                    }
                )

                if (connectionState is PrinterConnectionState.Connected) {
                    Spacer(Modifier.height(8.dp))
                    SecondaryActionButton(
                        text = "Desconectar impresora",
                        icon = Icons.Default.LinkOff,
                        onClick = {
                            scope.launch {
                                printerManager.disconnect()
                                statusBanner = "Impresora desconectada." to false
                            }
                        }
                    )
                }
            }
        }

        if (statusBanner != null) {
            item {
                NoticeBanner(text = statusBanner!!.first, isError = statusBanner!!.second)
            }
        }

        // Lenguaje de impresión
        item {
            SectionCard(
                title = "Lenguaje de Comandos Zebra",
                subtitle = "CPCL funciona de fábrica en recibos continuos ZQ320. Use ZPL solo si la impresora está configurada en modo ZPL."
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrinterLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = currentConfig.language == lang,
                            onClick = {
                                scope.launch { printerManager.setPrinterLanguage(lang) }
                            },
                            label = { Text(lang.name) }
                        )
                    }
                }
            }
        }

        // Búsqueda Bluetooth
        item {
            SectionCard(
                title = "Detectar Impresoras Bluetooth",
                subtitle = "Busque su Zebra ZQ320 y conéctese directamente por Bluetooth SPP sin requerir vínculo previo."
            ) {
                if (!hasBtPermissions) {
                    PrimaryActionButton(
                        text = "CONCEDER PERMISOS BLUETOOTH",
                        icon = Icons.Default.BluetoothSearching,
                        onClick = {
                            permissionLauncher.launch(BluetoothPermissionHelper.requiredPermissions())
                        }
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                statusBanner = null
                                if (!printerManager.isBluetoothEnabled()) {
                                    printerManager.stopDiscovery()
                                    printerManager.clearDiscoveredDevices()
                                    pendingBluetoothAction = {
                                        val res = printerManager.startDiscovery()
                                        if (res.isFailure) {
                                            statusBanner = (res.exceptionOrNull()?.message ?: "No se pudo escanear.") to true
                                        }
                                    }
                                    showEnableBluetoothDialog = true
                                    return@Button
                                }
                                val res = printerManager.startDiscovery()
                                if (res.isFailure) {
                                    statusBanner = (res.exceptionOrNull()?.message ?: "No se pudo escanear.") to true
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (isScanning) "Buscando..." else "Buscar dispositivos")
                        }
                        OutlinedButton(
                            onClick = {
                                statusBanner = null
                                if (!printerManager.isBluetoothEnabled()) {
                                    printerManager.stopDiscovery()
                                    printerManager.clearDiscoveredDevices()
                                    pendingBluetoothAction = {
                                        val res = printerManager.refreshBondedDevices()
                                        if (res.isFailure) {
                                            statusBanner = (res.exceptionOrNull()?.message ?: "No se pudieron cargar vinculados.") to true
                                        } else if (res.getOrNull().isNullOrEmpty()) {
                                            statusBanner = "No hay dispositivos Bluetooth vinculados en este teléfono." to false
                                        }
                                    }
                                    showEnableBluetoothDialog = true
                                    return@OutlinedButton
                                }
                                val res = printerManager.refreshBondedDevices()
                                if (res.isFailure) {
                                    statusBanner = (res.exceptionOrNull()?.message ?: "No se pudieron cargar vinculados.") to true
                                } else if (res.getOrNull().isNullOrEmpty()) {
                                    statusBanner = "No hay dispositivos Bluetooth vinculados en este teléfono." to false
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Ver vinculados")
                        }
                    }
                }
            }
        }

        if (devices.isNotEmpty()) {
            item {
                val listTitle = when (deviceListMode) {
                    DeviceListMode.BONDED_ONLY -> "Dispositivos vinculados (${devices.size})"
                    DeviceListMode.DISCOVERED -> "Dispositivos encontrados (${devices.size})"
                }
                Text(listTitle, style = MaterialTheme.typography.titleMedium)
            }
            items(devices, key = { it.macAddress }) { device ->
                PrinterDeviceCard(
                    device = device,
                    isConnected = (connectionState as? PrinterConnectionState.Connected)?.macAddress.equals(device.macAddress, ignoreCase = true),
                    onConnect = {
                        scope.launch {
                            statusBanner = null
                            val res = printerManager.connect(device.name, device.macAddress)
                            statusBanner = if (res.isSuccess) {
                                "Conectada a ${device.name}." to false
                            } else {
                                (res.exceptionOrNull()?.message ?: "No se pudo conectar.") to true
                            }
                        }
                    }
                )
            }
        }

        item {
            SectionCard(
                title = "Vista Previa de Página de Prueba (80 mm)",
                subtitle = "Regla de calibración para verificar 72 mm / 576 dots imprimibles."
            ) {
                ThermalPaperPreview(previewText = testPreview)
            }
        }
    }

    if (showEnableBluetoothDialog) {
        AlertDialog(
            onDismissRequest = {
                showEnableBluetoothDialog = false
                pendingBluetoothAction = null
            },
            title = { Text("Bluetooth apagado", fontWeight = FontWeight.Bold) },
            text = { Text("Encienda el Bluetooth para continuar") },
            confirmButton = {
                Button(
                    onClick = {
                        showEnableBluetoothDialog = false
                        requestEnableBluetooth()
                    }
                ) {
                    Text("Activar Bluetooth")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showEnableBluetoothDialog = false
                        pendingBluetoothAction = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun PrinterDeviceCard(
    device: BluetoothPrinterDevice,
    isConnected: Boolean,
    onConnect: () -> Unit
) {
    SectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(device.name, style = MaterialTheme.typography.titleMedium)
                    if (device.isLikelyZebra) {
                        Surface(color = PolloReyColors.SuccessSoft, shape = RoundedCornerShape(6.dp)) {
                            Text(
                                text = "ZEBRA",
                                color = PolloReyColors.SuccessGreen,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "${device.macAddress} • ${if (device.isBonded) "Vinculada" else "Cercana"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PolloReyColors.TextSecondary
                )
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onConnect,
                enabled = !isConnected
            ) {
                Text(if (isConnected) "Conectada" else "Conectar")
            }
        }
    }
}
