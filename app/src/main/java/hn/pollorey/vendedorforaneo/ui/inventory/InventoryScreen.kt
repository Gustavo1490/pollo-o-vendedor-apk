package hn.pollorey.vendedorforaneo.ui.inventory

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
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import hn.pollorey.vendedorforaneo.core.theme.PolloReyColors
import hn.pollorey.vendedorforaneo.core.ui.components.EmptyStateCard
import hn.pollorey.vendedorforaneo.core.ui.components.KpiTile
import hn.pollorey.vendedorforaneo.core.ui.components.NoticeBanner
import hn.pollorey.vendedorforaneo.core.ui.components.SectionCard
import hn.pollorey.vendedorforaneo.core.utils.Formatters
import hn.pollorey.vendedorforaneo.data.local.entity.InventoryMovementEntity
import hn.pollorey.vendedorforaneo.data.local.entity.RouteEntity
import hn.pollorey.vendedorforaneo.data.local.entity.RouteLoadItemEntity
import hn.pollorey.vendedorforaneo.data.repository.RouteOperationsRepository
import hn.pollorey.vendedorforaneo.domain.model.InventoryMovementType
import hn.pollorey.vendedorforaneo.domain.model.UnitOfMeasure
import kotlinx.coroutines.flow.flowOf
import java.math.BigDecimal

@Composable
fun InventoryScreen(
    currentRoute: RouteEntity?,
    routeRepository: RouteOperationsRepository
) {
    val loadItems by remember(currentRoute?.id) {
        if (currentRoute != null) routeRepository.observeLoadItems(currentRoute.id) else flowOf(emptyList())
    }.collectAsState(initial = emptyList<RouteLoadItemEntity>())

    val movements by remember(currentRoute?.id) {
        if (currentRoute != null) routeRepository.observeMovements(currentRoute.id) else flowOf(emptyList())
    }.collectAsState(initial = emptyList<InventoryMovementEntity>())

    var showMovements by remember { mutableStateOf(false) }

    if (currentRoute == null || loadItems.isEmpty()) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            EmptyStateCard(
                icon = Icons.Default.Inventory2,
                title = "Sin inventario en el vehículo",
                message = "Solicite y confirme una transferencia desde Bodega Central en Django para cargar el inventario del vehículo."
            )
        }
        return
    }

    val initialValue = remember(loadItems) {
        Formatters.scaleMoney(
            loadItems.fold(BigDecimal.ZERO) { acc, it -> acc.add(it.loadedQuantity.multiply(it.unitPriceSnapshot)) }
        )
    }
    val remainingValue = remember(loadItems) {
        Formatters.scaleMoney(
            loadItems.fold(BigDecimal.ZERO) { acc, it -> acc.add(it.remainingQuantity.multiply(it.unitPriceSnapshot)) }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NoticeBanner(
                text = "Inventario local del vehículo (${currentRoute.vehicleId}) • Carga Django #${currentRoute.remoteTransferId ?: "—"} • Recibida: ${Formatters.formatDateTime(currentRoute.loadConfirmedAt)}."
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KpiTile(
                    label = "Valor inicial",
                    value = Formatters.money(initialValue),
                    accentColor = PolloReyColors.TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                KpiTile(
                    label = "Valor disponible",
                    value = Formatters.money(remainingValue),
                    accentColor = PolloReyColors.SuccessGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !showMovements,
                    onClick = { showMovements = false },
                    label = { Text("Stock del vehículo (${loadItems.size})") }
                )
                FilterChip(
                    selected = showMovements,
                    onClick = { showMovements = true },
                    label = { Text("Movimientos (${movements.size})") }
                )
            }
        }

        if (!showMovements) {
            items(loadItems, key = { it.id }) { item ->
                val sold = Formatters.scaleQuantity(item.loadedQuantity.subtract(item.remainingQuantity))
                val ratio = if (item.loadedQuantity > BigDecimal.ZERO) {
                    (item.remainingQuantity.toFloat() / item.loadedQuantity.toFloat()).coerceIn(0f, 1f)
                } else 0f

                val stockColor = when {
                    item.remainingQuantity <= BigDecimal.ZERO -> PolloReyColors.ErrorRed
                    ratio <= 0.25f -> PolloReyColors.WarningAmber
                    else -> PolloReyColors.SuccessGreen
                }

                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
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
                                "Unidad: ${item.unitSnapshot.displayName} (${item.unitCodeSnapshot}) • ${Formatters.money(item.unitPriceSnapshot)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PolloReyColors.TextSecondary
                            )
                        }
                        Text(
                            text = Formatters.quantity(item.remainingQuantity, item.unitSnapshot),
                            style = MaterialTheme.typography.titleLarge,
                            color = stockColor,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { ratio },
                        color = stockColor,
                        trackColor = PolloReyColors.BorderSubtle,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Inicial: ${Formatters.quantity(item.loadedQuantity, item.unitSnapshot)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PolloReyColors.TextSecondary
                        )
                        Text(
                            "Vendido: ${Formatters.quantity(sold, item.unitSnapshot)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PolloReyColors.CrimsonPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (item.unitSnapshot == UnitOfMeasure.LIBRA) {
                        Text(
                            "Libras disponibles: ${Formatters.quantity(item.poundsAvailable, UnitOfMeasure.LIBRA)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = PolloReyColors.TextSecondary
                        )
                    }
                }
            }
        } else {
            items(movements, key = { it.id }) { mov ->
                val isSale = mov.movementType == InventoryMovementType.VENTA_SALIDA
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(mov.productNameSnapshot, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${mov.movementType.displayName} • ${mov.reference}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PolloReyColors.TextSecondary
                            )
                            Text(
                                Formatters.formatDateTime(mov.createdAt),
                                style = MaterialTheme.typography.labelMedium,
                                color = PolloReyColors.TextSecondary
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            val sign = if (mov.quantityDelta >= BigDecimal.ZERO) "+" else ""
                            Text(
                                text = "$sign${Formatters.quantity(mov.quantityDelta, mov.unitSnapshot)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isSale) PolloReyColors.ErrorRed else PolloReyColors.SuccessGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Saldo: ${Formatters.quantity(mov.stockAfter, mov.unitSnapshot)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = PolloReyColors.TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
