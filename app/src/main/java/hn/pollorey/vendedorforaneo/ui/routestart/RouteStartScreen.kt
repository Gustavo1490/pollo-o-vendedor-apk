package hn.pollorey.vendedorforaneo.ui.routestart

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import hn.pollorey.vendedorforaneo.core.network.ConnectivityMonitor
import hn.pollorey.vendedorforaneo.core.theme.PolloReyColors
import hn.pollorey.vendedorforaneo.core.ui.components.ConfirmDialog
import hn.pollorey.vendedorforaneo.core.ui.components.EmptyStateCard
import hn.pollorey.vendedorforaneo.core.ui.components.KpiTile
import hn.pollorey.vendedorforaneo.core.ui.components.NoticeBanner
import hn.pollorey.vendedorforaneo.core.ui.components.PrimaryActionButton
import hn.pollorey.vendedorforaneo.core.ui.components.RouteStatusChip
import hn.pollorey.vendedorforaneo.core.ui.components.SectionCard
import hn.pollorey.vendedorforaneo.core.utils.Formatters
import hn.pollorey.vendedorforaneo.data.local.entity.RouteEntity
import hn.pollorey.vendedorforaneo.data.local.entity.RouteLoadItemEntity
import hn.pollorey.vendedorforaneo.data.repository.RouteOperationsRepository
import hn.pollorey.vendedorforaneo.domain.model.CustomerRoute
import hn.pollorey.vendedorforaneo.domain.model.DomainCalculations
import hn.pollorey.vendedorforaneo.domain.model.RouteStatus
import hn.pollorey.vendedorforaneo.domain.model.SyncStatus
import hn.pollorey.vendedorforaneo.domain.model.WorkModality
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

@Composable
fun RouteStartScreen(
    currentRoute: RouteEntity?,
    routeRepository: RouteOperationsRepository,
    connectivityMonitor: ConnectivityMonitor,
    onGoToTruckLoad: () -> Unit,
    onGoToBilling: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val isOnline by connectivityMonitor.isOnline.collectAsState()
    val loadItems by remember(currentRoute?.id) {
        if (currentRoute != null) routeRepository.observeLoadItems(currentRoute.id) else flowOf(emptyList())
    }.collectAsState(initial = emptyList<RouteLoadItemEntity>())

    var showStartConfirm by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isStarting by remember { mutableStateOf(false) }

    if (currentRoute == null || currentRoute.remoteTransferId == null || loadItems.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            EmptyStateCard(
                icon = Icons.Default.LocalShipping,
                title = "Sin carga autorizada por Bodega",
                message = "No puedes iniciar una ruta hasta que tu solicitud de productos sea aprobada por Gerencia y despachada tras el chequeo físico de Bodega.",
                actionLabel = "IR A SOLICITAR PRODUCTOS",
                onAction = onGoToTruckLoad
            )
        }
        return
    }

    val summary = remember(loadItems) { DomainCalculations.summarizeLoad(loadItems) }
    val isTransferSynced = currentRoute.syncStatus == SyncStatus.SYNCED
    val routeLabel = if (currentRoute.authorizedRoute.isNotBlank()) {
        CustomerRoute.fromCode(currentRoute.authorizedRoute).displayName
    } else "Autorizada por Django"
    val modalityLabel = WorkModality.fromCode(currentRoute.workModality).displayName

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionCard(title = "Confirmación de Carga e Inicio de Ruta") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Vendedor: ${currentRoute.sellerName}", style = MaterialTheme.typography.titleMedium)
                        Text("Vehículo: ${currentRoute.vehicleId}", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "Carga Django #${currentRoute.remoteTransferId} • ${Formatters.formatIsoDate(currentRoute.workDate)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PolloReyColors.InfoBlue,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    RouteStatusChip(status = currentRoute.status)
                }

                Spacer(Modifier.height(10.dp))
                HorizontalDivider()
                Spacer(Modifier.height(10.dp))

                Text(
                    text = "Ruta autorizada (solo modificable en Django): $routeLabel",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = PolloReyColors.CrimsonDark
                )
                Text(
                    text = "Tipo de jornada: $modalityLabel",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Chequeo de salida por bodega: ${if (currentRoute.departureCheckApproved) "Confirmado" else "Pendiente"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (currentRoute.departureCheckApproved) PolloReyColors.SuccessGreen else PolloReyColors.WarningAmber,
                    fontWeight = FontWeight.SemiBold
                )
                if (currentRoute.startedAt != null) {
                    Text(
                        text = "Inicio de ruta: ${Formatters.formatDateTime(currentRoute.startedAt)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PolloReyColors.SuccessGreen
                    )
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KpiTile(
                        label = "Productos entregados",
                        value = "${summary.distinctProducts}",
                        accentColor = PolloReyColors.TextPrimary,
                        modifier = Modifier.weight(0.8f)
                    )
                    KpiTile(
                        label = "Valor inventario real",
                        value = Formatters.money(summary.estimatedValue),
                        accentColor = PolloReyColors.CrimsonPrimary,
                        modifier = Modifier.weight(1.2f)
                    )
                }
            }
        }

        if (errorMessage != null) {
            item { NoticeBanner(text = errorMessage!!, isError = true) }
        }

        item {
            Text(
                text = "Cantidades Definitivas Cargadas en el Vehículo (${loadItems.size})",
                style = MaterialTheme.typography.titleMedium
            )
        }

        items(loadItems, key = { it.id }) { item ->
            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "${item.productCodeSnapshot} - ${item.productNameSnapshot}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (item.categoryNameSnapshot.isNotBlank()) {
                            Text(
                                item.categoryNameSnapshot,
                                style = MaterialTheme.typography.labelMedium,
                                color = PolloReyColors.InfoBlue
                            )
                        }
                        Text(
                            "Precio: ${Formatters.money(item.unitPriceSnapshot)} / ${item.unitSnapshot.shortLabel}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PolloReyColors.TextSecondary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "Entregado: ${Formatters.quantity(item.loadedQuantity, item.unitSnapshot)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = PolloReyColors.CrimsonPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Disp: ${Formatters.quantity(item.remainingQuantity, item.unitSnapshot)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = PolloReyColors.SuccessGreen
                        )
                    }
                }
            }
        }

        item {
            when (currentRoute.status) {
                RouteStatus.CARGA_CONFIRMADA -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (!isOnline) {
                            NoticeBanner(
                                text = "Conéctate a Wi-Fi/Internet para confirmar recepción en Django e iniciar la ruta.",
                                isWarning = true
                            )
                        }
                        PrimaryActionButton(
                            text = if (isStarting) "CONFIRMANDO EN DJANGO..." else "INICIAR RUTA",
                            icon = Icons.Default.PlayArrow,
                            containerColor = PolloReyColors.SuccessGreen,
                            enabled = !isStarting && isOnline && isTransferSynced,
                            onClick = { showStartConfirm = true }
                        )
                    }
                }
                RouteStatus.EN_RUTA -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NoticeBanner(
                            text = "Ruta autorizada ($routeLabel) activa. Ya puedes facturar y trabajar offline."
                        )
                        PrimaryActionButton(
                            text = "IR A FACTURACIÓN EN RUTA",
                            icon = Icons.Default.PointOfSale,
                            containerColor = PolloReyColors.SuccessGreen,
                            onClick = onGoToBilling
                        )
                    }
                }
                RouteStatus.REGRESO_PENDIENTE_SYNC -> {
                    NoticeBanner(
                        text = "Regreso pendiente de sincronización con Django. No se permiten nuevas facturas en esta jornada.",
                        isWarning = true
                    )
                }
                RouteStatus.REGRESO_PENDIENTE_CHEQUEO -> {
                    NoticeBanner(
                        text = "Regreso recibido por Django. Pendiente de chequeo físico de bodega para cerrar la jornada.",
                        isWarning = true
                    )
                }
                RouteStatus.FINALIZADA -> {
                    NoticeBanner(text = "Jornada cerrada el ${Formatters.formatDateTime(currentRoute.finishedAt)}.")
                }
                else -> {
                    NoticeBanner(
                        text = "Estado actual: ${currentRoute.status.displayName}. El inicio de ruta se habilitará únicamente cuando Bodega autorice la salida.",
                        isWarning = true
                    )
                }
            }
        }
    }

    if (showStartConfirm) {
        ConfirmDialog(
            title = "Confirmar recepción e iniciar ruta",
            message = "Confirmas haber recibido las cantidades cargadas por Bodega para la ruta $routeLabel. Se registrará fecha y hora en Django. ¿Iniciar ruta ahora?",
            confirmText = "Iniciar ruta",
            onDismiss = { showStartConfirm = false },
            onConfirm = {
                showStartConfirm = false
                scope.launch {
                    isStarting = true
                    errorMessage = null
                    val res = routeRepository.confirmReceiptAndStartRoute(currentRoute.id)
                    isStarting = false
                    if (res.isSuccess) {
                        onGoToBilling()
                    } else {
                        errorMessage = res.exceptionOrNull()?.message ?: "No se pudo confirmar la carga en Django."
                    }
                }
            }
        )
    }
}
