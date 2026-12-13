package hn.pollorey.vendedorforaneo.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import hn.pollorey.vendedorforaneo.BuildConfig
import hn.pollorey.vendedorforaneo.core.theme.PolloReyColors
import hn.pollorey.vendedorforaneo.core.ui.components.ConfirmDialog
import hn.pollorey.vendedorforaneo.core.ui.components.KpiTile
import hn.pollorey.vendedorforaneo.core.ui.components.NoticeBanner
import hn.pollorey.vendedorforaneo.core.ui.components.PrimaryActionButton
import hn.pollorey.vendedorforaneo.core.ui.components.RouteStatusChip
import hn.pollorey.vendedorforaneo.core.ui.components.SectionCard
import hn.pollorey.vendedorforaneo.core.utils.Formatters
import hn.pollorey.vendedorforaneo.data.local.dao.InvoiceWithItems
import hn.pollorey.vendedorforaneo.data.local.entity.RouteEntity
import hn.pollorey.vendedorforaneo.data.local.entity.RouteLoadItemEntity
import hn.pollorey.vendedorforaneo.data.local.entity.SellerSessionEntity
import hn.pollorey.vendedorforaneo.data.repository.RouteOperationsRepository
import hn.pollorey.vendedorforaneo.data.repository.SessionRepository
import hn.pollorey.vendedorforaneo.data.repository.WorkflowRepository
import hn.pollorey.vendedorforaneo.data.sync.SyncManager
import hn.pollorey.vendedorforaneo.domain.model.CustomerRoute
import hn.pollorey.vendedorforaneo.domain.model.RouteStatus
import hn.pollorey.vendedorforaneo.domain.model.WorkModality
import hn.pollorey.vendedorforaneo.printer.PrinterConnectionState
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import java.math.BigDecimal

@Composable
fun DashboardScreen(
    session: SellerSessionEntity,
    currentRoute: RouteEntity?,
    printerState: PrinterConnectionState,
    isOnline: Boolean,
    isSyncing: Boolean,
    pendingSyncCount: Int,
    conflictCount: Int,
    hasMandatoryUpdate: Boolean = false,
    routeRepository: RouteOperationsRepository,
    workflowRepository: WorkflowRepository,
    sessionRepository: SessionRepository,
    syncManager: SyncManager,
    onNavigateProducts: () -> Unit,
    onNavigateCustomers: () -> Unit,
    onNavigateTruckLoad: () -> Unit,
    onNavigateTasks: () -> Unit,
    onNavigateRouteStart: () -> Unit,
    onNavigateBilling: () -> Unit,
    onNavigateInventory: () -> Unit,
    onNavigateHistory: () -> Unit,
    onNavigateSettlement: () -> Unit,
    onNavigatePrinter: () -> Unit,
    onNavigateCxc: () -> Unit,
    onLoggedOut: () -> Unit
) {
    val scope = rememberCoroutineScope()

    val loadItems by remember(currentRoute?.id) {
        if (currentRoute != null) routeRepository.observeLoadItems(currentRoute.id) else flowOf(emptyList())
    }.collectAsState(initial = emptyList<RouteLoadItemEntity>())

    val invoices by remember(currentRoute?.id) {
        if (currentRoute != null) routeRepository.observeInvoicesForRoute(currentRoute.id) else flowOf(emptyList())
    }.collectAsState(initial = emptyList<InvoiceWithItems>())

    val loadRequests by workflowRepository.observeLoadRequests().collectAsState(initial = emptyList())
    val activeRequestsCount by workflowRepository.observeActiveLoadRequestsCount().collectAsState(initial = 0)
    val activeTasksCount by workflowRepository.observeActiveTasksCount().collectAsState(initial = 0)
    val latestLoadRequest = remember(loadRequests) { loadRequests.firstOrNull() }

    var showLogoutDialog by remember { mutableStateOf(false) }
    var isRefreshingStatus by remember { mutableStateOf(false) }
    var feedbackBanner by remember { mutableStateOf<Pair<String, Boolean>?>(null) }

    LaunchedEffect(isOnline) {
        if (isOnline) {
            syncManager.syncPendingOperations(includeCatalogRefresh = true)
        }
    }

    val status = currentRoute?.status ?: RouteStatus.SIN_CARGA
    val totalSold = remember(invoices) {
        invoices.fold(BigDecimal.ZERO) { acc, item -> acc.add(item.invoice.total) }
    }
    val remainingStockValue = remember(loadItems) {
        loadItems.fold(BigDecimal.ZERO) { acc, item ->
            acc.add(item.remainingQuantity.multiply(item.unitPriceSnapshot))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Semáforo gigante de estado de ruta
        TrafficLightRouteCard(
            session = session,
            currentRoute = currentRoute,
            latestLoadRequest = latestLoadRequest,
            loadItems = loadItems,
            invoices = invoices,
            activeTasksCount = activeTasksCount,
            isRefreshingStatus = isRefreshingStatus,
            hasMandatoryUpdate = hasMandatoryUpdate,
            onRequestRouteLoad = onNavigateTruckLoad,
            onOpenTasks = onNavigateTasks,
            onRefreshStatus = {
                scope.launch {
                    isRefreshingStatus = true
                    feedbackBanner = null
                    val reqRes = workflowRepository.fetchLoadRequestsFromServer()
                    val loadRes = routeRepository.fetchCentralWarehouseAndVehicleLoad(
                        sellerName = session.sellerName,
                        vehicleLabel = session.vehicleId
                    )
                    isRefreshingStatus = false
                    feedbackBanner = when {
                        loadRes.isSuccess -> "Estado actualizado desde el servidor." to false
                        reqRes.isSuccess -> "Solicitudes actualizadas desde el servidor." to false
                        else -> (loadRes.exceptionOrNull()?.message
                            ?: reqRes.exceptionOrNull()?.message
                            ?: "No se pudo actualizar el estado.") to true
                    }
                }
            },
            onConfirmPhysicalCheck = onNavigateRouteStart,
            onNewSaleOrCollection = onNavigateBilling,
            onFinishRoute = onNavigateSettlement,
            onOpenSettlement = onNavigateSettlement
        )

        // Tarjeta de estado de sincronización Django
        SectionCard(
            title = "Sincronización con Django",
            subtitle = when {
                isSyncing -> "Enviando operaciones pendientes al servidor..."
                conflictCount > 0 -> "Hay $conflictCount operación(es) con conflicto para revisar en Historial."
                pendingSyncCount > 0 -> "$pendingSyncCount operación(es) pendiente(s) en cola local."
                isOnline -> "Conectado y al día con el sistema central."
                else -> "Trabajando sin conexión. Las ventas se enviarán al reconectar."
            }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    enabled = isOnline && !isSyncing,
                    onClick = {
                        scope.launch {
                            feedbackBanner = null
                            val res = syncManager.syncPendingOperations(includeCatalogRefresh = true)
                            feedbackBanner = if (res.isSuccess) {
                                (res.getOrNull()?.message ?: "Sincronización completada.") to false
                            } else {
                                (res.exceptionOrNull()?.message ?: "Error al sincronizar.") to true
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isSyncing) "Sincronizando..." else "Sincronizar ahora")
                }
            }
        }

        if (conflictCount > 0) {
            NoticeBanner(
                text = "Atención: existen $conflictCount conflicto(s) reportados por Django. Abra Historial de Facturas para revisar el motivo.",
                isError = true
            )
        }

        if (feedbackBanner != null) {
            NoticeBanner(text = feedbackBanner!!.first, isError = feedbackBanner!!.second)
        }

        // Indicadores rápidos
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            KpiTile(
                label = "Total vendido",
                value = Formatters.money(totalSold),
                accentColor = PolloReyColors.SuccessGreen,
                modifier = Modifier.weight(1f)
            )
            KpiTile(
                label = "Pend. Sync",
                value = "$pendingSyncCount",
                accentColor = if (pendingSyncCount > 0) PolloReyColors.WarningAmber else PolloReyColors.SuccessGreen,
                modifier = Modifier.weight(0.65f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            KpiTile(
                label = "Stock vehículo",
                value = Formatters.money(remainingStockValue),
                accentColor = PolloReyColors.InfoBlue,
                modifier = Modifier.weight(1f)
            )
            KpiTile(
                label = "Zebra ZQ320",
                value = if (printerState is PrinterConnectionState.Connected) "Conectada" else "Sin enlace",
                accentColor = if (printerState is PrinterConnectionState.Connected) PolloReyColors.SuccessGreen else PolloReyColors.WarningAmber,
                modifier = Modifier.weight(0.85f)
            )
        }

        Text(
            text = "Operación en Ruta",
            style = MaterialTheme.typography.titleMedium,
            color = PolloReyColors.TextPrimary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DashboardModuleCard(
                title = "Solicitar Productos",
                subtitle = when {
                    hasMandatoryUpdate -> "Actualización pendiente"
                    activeRequestsCount > 0 -> "$activeRequestsCount solicitud(es) activa(s)"
                    currentRoute?.remoteTransferId != null -> "Carga #${currentRoute.remoteTransferId}"
                    else -> "Pedir a Gerencia"
                },
                icon = Icons.Default.LocalShipping,
                accent = PolloReyColors.AmberSecondary,
                enabled = !hasMandatoryUpdate,
                onClick = onNavigateTruckLoad,
                modifier = Modifier.weight(1f)
            )
            DashboardModuleCard(
                title = "Encargos Gerencia",
                subtitle = if (activeTasksCount > 0) "$activeTasksCount pendiente(s)" else "Sin encargos activos",
                icon = Icons.AutoMirrored.Filled.Assignment,
                accent = Color(0xFFB45309),
                onClick = onNavigateTasks,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DashboardModuleCard(
                title = "Inicio Ruta",
                subtitle = if (status == RouteStatus.EN_RUTA) "Activa" else status.displayName,
                icon = Icons.Default.PlayArrow,
                accent = PolloReyColors.InfoBlue,
                onClick = onNavigateRouteStart,
                modifier = Modifier.weight(1f)
            )
            DashboardModuleCard(
                title = "Facturación",
                subtitle = if (status == RouteStatus.EN_RUTA) "Habilitada" else "Requiere ruta",
                icon = Icons.Default.PointOfSale,
                accent = PolloReyColors.SuccessGreen,
                enabled = status == RouteStatus.EN_RUTA,
                onClick = onNavigateBilling,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DashboardModuleCard(
                title = "Inventario",
                subtitle = "${loadItems.size} líneas",
                icon = Icons.Default.Inventory2,
                accent = PolloReyColors.CrimsonPrimary,
                onClick = onNavigateInventory,
                modifier = Modifier.weight(1f)
            )
            DashboardModuleCard(
                title = "Historial",
                subtitle = "${invoices.size} facturas",
                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                accent = Color(0xFF6D28D9),
                onClick = onNavigateHistory,
                modifier = Modifier.weight(1f)
            )
        }

        DashboardModuleCard(
            title = "Cobrar Saldo Pendiente (CxC)",
            subtitle = "Registrar abonos en efectivo o transferencia",
            icon = Icons.Default.Payments,
            accent = PolloReyColors.SuccessGreen,
            onClick = onNavigateCxc,
            modifier = Modifier.fillMaxWidth()
        )

        DashboardModuleCard(
            title = "Liquidación y Regreso de Ruta",
            subtitle = when (status) {
                RouteStatus.REGRESO_PENDIENTE_SYNC -> "Regreso pendiente de sincronización"
                RouteStatus.REGRESO_PENDIENTE_CHEQUEO -> "Pendiente de chequeo físico en Bodega"
                RouteStatus.EN_RUTA -> "Declarar inventario restante y finalizar ruta"
                else -> "Cuadre de jornada y ventas"
            },
            icon = Icons.Default.Assessment,
            accent = Color(0xFF0F766E),
            onClick = onNavigateSettlement,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Catálogos e Impresión",
            style = MaterialTheme.typography.titleMedium,
            color = PolloReyColors.TextPrimary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DashboardModuleCard(
                title = "Productos",
                subtitle = "Catálogo Django",
                icon = Icons.Default.Category,
                accent = PolloReyColors.CrimsonPrimary,
                onClick = onNavigateProducts,
                modifier = Modifier.weight(1f)
            )
            DashboardModuleCard(
                title = "Clientes",
                subtitle = "Zonas y rutas",
                icon = Icons.Default.People,
                accent = PolloReyColors.InfoBlue,
                onClick = onNavigateCustomers,
                modifier = Modifier.weight(1f)
            )
        }

        DashboardModuleCard(
            title = "Impresora Zebra ZQ320 (Bluetooth)",
            subtitle = when (printerState) {
                is PrinterConnectionState.Connected -> "Conectada: ${printerState.deviceName} (${printerState.macAddress})"
                is PrinterConnectionState.Error -> "Atención: ${printerState.message}"
                is PrinterConnectionState.Connecting -> "Conectando a ${printerState.deviceName}..."
                is PrinterConnectionState.Printing -> printerState.message
                PrinterConnectionState.Disconnected -> "Configurar impresora portátil 80 mm (funciona sin Internet)"
            },
            icon = Icons.Default.Print,
            accent = PolloReyColors.OfflineBarBg,
            onClick = onNavigatePrinter,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedButton(
            onClick = { showLogoutDialog = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Cerrar sesión")
        }

        Text(
            text = "Versión instalada: v${BuildConfig.VERSION_NAME} (código ${BuildConfig.VERSION_CODE})",
            style = MaterialTheme.typography.bodySmall,
            color = PolloReyColors.TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 8.dp)
        )

        Spacer(Modifier.height(10.dp))
    }

    if (showLogoutDialog) {
        ConfirmDialog(
            title = "Cerrar sesión",
            message = "Se cerrará la sesión y se borrarán los tokens JWT locales (las facturas e inventario guardados localmente en Room no se eliminarán). ¿Desea continuar?",
            confirmText = "Cerrar sesión",
            onDismiss = { showLogoutDialog = false },
            onConfirm = {
                showLogoutDialog = false
                scope.launch {
                    sessionRepository.logout()
                    onLoggedOut()
                }
            }
        )
    }
}

@Composable
private fun DashboardModuleCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Card(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (enabled) PolloReyColors.CardWhite else Color(0xFFECEAE4)
        ),
        border = BorderStroke(1.dp, PolloReyColors.BorderSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = if (enabled) 1.dp else 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = if (enabled) accent.copy(alpha = 0.14f) else Color.Gray.copy(alpha = 0.15f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) accent else Color.Gray,
                    modifier = Modifier
                        .padding(10.dp)
                        .size(24.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (enabled) PolloReyColors.TextPrimary else Color.Gray
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (enabled) PolloReyColors.TextSecondary else Color.Gray
                )
            }
        }
    }
}
