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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import hn.pollorey.vendedorforaneo.BuildConfig
import hn.pollorey.vendedorforaneo.core.theme.PolloReyColors
import hn.pollorey.vendedorforaneo.core.ui.components.ConfirmDialog
import hn.pollorey.vendedorforaneo.core.ui.components.NoticeBanner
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
    showMoreOptions: Boolean = false,
    onOpenMoreOptions: () -> Unit = {},
    onDismissMoreOptions: () -> Unit = {},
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
    val phase = resolveTrafficLightPhase(status, latestLoadRequest)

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
        // Saludo compacto del vendedor y estado de ruta
        val routeLabel = currentRoute?.authorizedRoute?.takeIf { it.isNotBlank() }?.let {
            CustomerRoute.displayLabel(it)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Hola, ${session.sellerName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PolloReyColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        append(session.vehicleId)
                        if (routeLabel != null) append(" • $routeLabel")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = PolloReyColors.TextSecondary
                )
            }
            val (badgeText, badgeBg, badgeFg) = when (phase) {
                TrafficLightPhase.GREEN_ACTIVE_ROUTE -> Triple("En ruta activa", PolloReyColors.SuccessSoft, PolloReyColors.SuccessGreen)
                TrafficLightPhase.BLUE_APPROVED_PHYSICAL_CHECK -> Triple("Carga lista", PolloReyColors.InfoSoft, PolloReyColors.InfoBlue)
                TrafficLightPhase.YELLOW_PENDING_APPROVAL -> Triple("Esperando aprobación", PolloReyColors.AmberSoft, PolloReyColors.AmberDark)
                TrafficLightPhase.ORANGE_PENDING_SETTLEMENT -> Triple("Día cerrado", Color(0xFFFFEDD5), Color(0xFFEA580C))
                TrafficLightPhase.GRAY_NO_ROUTE -> Triple("Sin ruta activa", Color(0xFFE2E8F0), Color(0xFF475569))
            }
            Surface(
                color = badgeBg,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = badgeFg,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        // Resumen compacto (2 tarjetas lado a lado)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SummaryMetricCard(
                label = "Vendido hoy",
                value = Formatters.money(totalSold),
                subtitle = "${invoices.size} factura(s)",
                accentColor = PolloReyColors.SuccessGreen,
                onClick = onNavigateHistory,
                modifier = Modifier.weight(1f)
            )
            SummaryMetricCard(
                label = "Carga en camión",
                value = Formatters.money(remainingStockValue),
                subtitle = "${loadItems.size} producto(s)",
                accentColor = PolloReyColors.InfoBlue,
                onClick = onNavigateInventory,
                modifier = Modifier.weight(1f)
            )
        }

        // Acción Principal Única
        when (phase) {
            TrafficLightPhase.GREEN_ACTIVE_ROUTE -> {
                Button(
                    onClick = onNavigateBilling,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(62.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PolloReyColors.SuccessGreen,
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "+ NUEVA FACTURA",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            TrafficLightPhase.BLUE_APPROVED_PHYSICAL_CHECK -> {
                Button(
                    onClick = if (loadItems.isEmpty()) onNavigateTruckLoad else onNavigateRouteStart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PolloReyColors.InfoBlue,
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "REVISAR CARGA E INICIAR RUTA",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            TrafficLightPhase.YELLOW_PENDING_APPROVAL -> {
                Button(
                    onClick = {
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
                                loadRes.isSuccess -> "Estado actualizado." to false
                                reqRes.isSuccess -> "Solicitud actualizada." to false
                                else -> (loadRes.exceptionOrNull()?.message
                                    ?: reqRes.exceptionOrNull()?.message
                                    ?: "No se pudo actualizar.") to true
                            }
                        }
                    },
                    enabled = !isRefreshingStatus,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PolloReyColors.AmberSecondary,
                        contentColor = Color.White
                    )
                ) {
                    if (isRefreshingStatus) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isRefreshingStatus) "ACTUALIZANDO..." else "ACTUALIZAR ESTADO DE CARGA",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            TrafficLightPhase.ORANGE_PENDING_SETTLEMENT -> {
                Button(
                    onClick = onNavigateSettlement,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFEA580C),
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Default.Assessment, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "VER CIERRE DEL DÍA",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            TrafficLightPhase.GRAY_NO_ROUTE -> {
                Button(
                    onClick = onNavigateTruckLoad,
                    enabled = !hasMandatoryUpdate,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(62.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PolloReyColors.CrimsonPrimary,
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Default.LocalShipping, contentDescription = null, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (hasMandatoryUpdate) "ACTUALIZACIÓN REQUERIDA" else "PEDIR CARGA / INICIAR RUTA",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        // Banner de Encargos de Gerencia (solo si hay encargos activos > 0)
        if (activeTasksCount > 0) {
            Card(
                onClick = onNavigateTasks,
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PolloReyColors.AmberSoft),
                border = BorderStroke(1.dp, PolloReyColors.AmberSecondary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Assignment,
                            contentDescription = null,
                            tint = PolloReyColors.AmberDark
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Encargos de Gerencia ($activeTasksCount)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = PolloReyColors.AmberDark
                            )
                            Text(
                                text = "Toca para revisar tus encargos activos",
                                style = MaterialTheme.typography.bodySmall,
                                color = PolloReyColors.AmberDark
                            )
                        }
                    }
                    Text(
                        text = "VER",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = PolloReyColors.AmberDark
                    )
                }
            }
        }

        if (conflictCount > 0) {
            NoticeBanner(
                text = "Hay $conflictCount factura(s) con observación. Revisa en Facturas de Hoy.",
                isError = true
            )
        }

        if (feedbackBanner != null) {
            NoticeBanner(text = feedbackBanner!!.first, isError = feedbackBanner!!.second)
        }

        // Cuadrícula limpia de 4 botones grandes (2x2)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DashboardGridButton(
                title = "Mis Productos",
                subtitle = "${loadItems.size} en camión",
                icon = Icons.Default.Inventory2,
                accent = PolloReyColors.CrimsonPrimary,
                onClick = onNavigateInventory,
                modifier = Modifier.weight(1f)
            )
            DashboardGridButton(
                title = "Clientes",
                subtitle = "Favoritos y zonas",
                icon = Icons.Default.People,
                accent = PolloReyColors.InfoBlue,
                onClick = onNavigateCustomers,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DashboardGridButton(
                title = "Facturas de Hoy",
                subtitle = "${invoices.size} emitida(s)",
                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                accent = Color(0xFF6D28D9),
                onClick = onNavigateHistory,
                modifier = Modifier.weight(1f)
            )
            DashboardGridButton(
                title = "Cobrar Crédito",
                subtitle = "Abonos de clientes",
                icon = Icons.Default.Payments,
                accent = PolloReyColors.SuccessGreen,
                onClick = onNavigateCxc,
                modifier = Modifier.weight(1f)
            )
        }

        // Acceso compacto a opciones secundarias
        OutlinedButton(
            onClick = onOpenMoreOptions,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.MoreHoriz, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Más opciones (Cerrar día, Impresora, Catálogo)")
        }

        Text(
            text = "v${BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.bodySmall,
            color = PolloReyColors.TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp)
        )
    }

    if (showMoreOptions) {
        AlertDialog(
            onDismissRequest = onDismissMoreOptions,
            title = { Text("Más opciones") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MoreOptionRow(
                        title = "Cerrar Día / Liquidar",
                        subtitle = if (status == RouteStatus.EN_RUTA) "Finalizar ruta y cuadrar ventas" else "Ver cierre y liquidación",
                        icon = Icons.Default.Assessment,
                        accent = Color(0xFF0F766E),
                        onClick = {
                            onDismissMoreOptions()
                            onNavigateSettlement()
                        }
                    )
                    if (activeTasksCount == 0) {
                        MoreOptionRow(
                            title = "Encargos de Gerencia",
                            subtitle = "Sin encargos activos",
                            icon = Icons.AutoMirrored.Filled.Assignment,
                            accent = PolloReyColors.AmberDark,
                            onClick = {
                                onDismissMoreOptions()
                                onNavigateTasks()
                            }
                        )
                    }
                    MoreOptionRow(
                        title = "Catálogo General",
                        subtitle = "Lista completa de productos y precios",
                        icon = Icons.Default.Category,
                        accent = PolloReyColors.CrimsonPrimary,
                        onClick = {
                            onDismissMoreOptions()
                            onNavigateProducts()
                        }
                    )
                    MoreOptionRow(
                        title = "Configurar Impresora",
                        subtitle = when (printerState) {
                            is PrinterConnectionState.Connected -> "Conectada: ${printerState.deviceName}"
                            is PrinterConnectionState.Connecting -> "Conectando..."
                            is PrinterConnectionState.Printing -> printerState.message
                            is PrinterConnectionState.Error -> printerState.message
                            PrinterConnectionState.Disconnected -> "Conectar impresora Bluetooth"
                        },
                        icon = Icons.Default.Print,
                        accent = if (printerState is PrinterConnectionState.Connected) {
                            PolloReyColors.SuccessGreen
                        } else {
                            PolloReyColors.OfflineBarBg
                        },
                        onClick = {
                            onDismissMoreOptions()
                            onNavigatePrinter()
                        }
                    )
                    MoreOptionRow(
                        title = if (isSyncing) "Sincronizando..." else "Sincronizar ahora",
                        subtitle = if (pendingSyncCount > 0) "$pendingSyncCount pendiente(s) por enviar" else "Todo al día",
                        icon = Icons.Default.Sync,
                        accent = PolloReyColors.InfoBlue,
                        enabled = isOnline && !isSyncing,
                        onClick = {
                            onDismissMoreOptions()
                            scope.launch {
                                val res = syncManager.syncPendingOperations(includeCatalogRefresh = true)
                                feedbackBanner = if (res.isSuccess) {
                                    (res.getOrNull()?.message ?: "Sincronización completada.") to false
                                } else {
                                    (res.exceptionOrNull()?.message ?: "Error al sincronizar.") to true
                                }
                            }
                        }
                    )
                    HorizontalDivider()
                    OutlinedButton(
                        onClick = {
                            onDismissMoreOptions()
                            showLogoutDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Cerrar sesión")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDismissMoreOptions) {
                    Text("CERRAR")
                }
            }
        )
    }

    if (showLogoutDialog) {
        ConfirmDialog(
            title = "Cerrar sesión",
            message = "Se cerrará la sesión actual (las facturas e inventario guardados en el teléfono no se perderán). ¿Desea continuar?",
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
private fun SummaryMetricCard(
    label: String,
    value: String,
    subtitle: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = PolloReyColors.CardWhite),
        border = BorderStroke(1.dp, PolloReyColors.BorderSubtle)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = PolloReyColors.TextSecondary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = PolloReyColors.TextSecondary
            )
        }
    }
}

@Composable
private fun DashboardGridButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(112.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PolloReyColors.CardWhite),
        border = BorderStroke(1.dp, PolloReyColors.BorderSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                color = accent.copy(alpha = 0.14f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(22.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = PolloReyColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = PolloReyColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MoreOptionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(10.dp),
        color = if (enabled) PolloReyColors.SurfaceBackground else Color(0xFFECEAE4),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) accent else Color.Gray,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (enabled) PolloReyColors.TextPrimary else Color.Gray
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (enabled) PolloReyColors.TextSecondary else Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
