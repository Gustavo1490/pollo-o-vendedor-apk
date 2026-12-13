package hn.pollorey.vendedorforaneo.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import hn.pollorey.vendedorforaneo.core.theme.PolloReyColors
import hn.pollorey.vendedorforaneo.core.utils.Formatters
import hn.pollorey.vendedorforaneo.data.local.dao.InvoiceWithItems
import hn.pollorey.vendedorforaneo.data.local.entity.LoadRequestEntity
import hn.pollorey.vendedorforaneo.data.local.entity.RouteEntity
import hn.pollorey.vendedorforaneo.data.local.entity.RouteLoadItemEntity
import hn.pollorey.vendedorforaneo.data.local.entity.SellerSessionEntity
import hn.pollorey.vendedorforaneo.domain.model.CustomerRoute
import hn.pollorey.vendedorforaneo.domain.model.PaymentMethod
import hn.pollorey.vendedorforaneo.domain.model.RouteStatus
import hn.pollorey.vendedorforaneo.domain.model.UnitOfMeasure
import hn.pollorey.vendedorforaneo.domain.model.WorkModality
import java.math.BigDecimal

enum class TrafficLightPhase {
    GRAY_NO_ROUTE,
    YELLOW_PENDING_APPROVAL,
    BLUE_APPROVED_PHYSICAL_CHECK,
    GREEN_ACTIVE_ROUTE,
    ORANGE_PENDING_SETTLEMENT
}

private data class TrafficLightPalette(
    val headerBg: Color,
    val cardBg: Color,
    val border: Color,
    val title: String,
    val icon: ImageVector
)

fun resolveTrafficLightPhase(
    routeStatus: RouteStatus,
    latestLoadRequest: LoadRequestEntity?
): TrafficLightPhase {
    return when (routeStatus) {
        RouteStatus.EN_RUTA -> TrafficLightPhase.GREEN_ACTIVE_ROUTE
        RouteStatus.REGRESO_PENDIENTE_SYNC,
        RouteStatus.REGRESO_PENDIENTE_CHEQUEO -> TrafficLightPhase.ORANGE_PENDING_SETTLEMENT
        RouteStatus.CARGA_APROBADA,
        RouteStatus.CHEQUEO_SALIDA_PENDIENTE,
        RouteStatus.CARGA_CONFIRMADA -> TrafficLightPhase.BLUE_APPROVED_PHYSICAL_CHECK
        RouteStatus.SOLICITUD_PENDIENTE -> TrafficLightPhase.YELLOW_PENDING_APPROVAL
        RouteStatus.SIN_CARGA,
        RouteStatus.FINALIZADA -> {
            when (latestLoadRequest?.statusCode?.lowercase()) {
                "pendiente_aprobacion" -> TrafficLightPhase.YELLOW_PENDING_APPROVAL
                "aprobada", "en_preparacion", "pendiente_chequeo_bodega", "lista_para_salida" ->
                    TrafficLightPhase.BLUE_APPROVED_PHYSICAL_CHECK
                else -> TrafficLightPhase.GRAY_NO_ROUTE
            }
        }
    }
}

@Composable
fun TrafficLightRouteCard(
    session: SellerSessionEntity,
    currentRoute: RouteEntity?,
    latestLoadRequest: LoadRequestEntity?,
    loadItems: List<RouteLoadItemEntity>,
    invoices: List<InvoiceWithItems>,
    activeTasksCount: Int,
    isRefreshingStatus: Boolean,
    hasMandatoryUpdate: Boolean = false,
    onRequestRouteLoad: () -> Unit,
    onOpenTasks: () -> Unit,
    onRefreshStatus: () -> Unit,
    onConfirmPhysicalCheck: () -> Unit,
    onNewSaleOrCollection: () -> Unit,
    onFinishRoute: () -> Unit,
    onOpenSettlement: () -> Unit
) {
    val routeStatus = currentRoute?.status ?: RouteStatus.SIN_CARGA
    val phase = resolveTrafficLightPhase(routeStatus, latestLoadRequest)

    val palette = when (phase) {
        TrafficLightPhase.GRAY_NO_ROUTE -> TrafficLightPalette(
            headerBg = Color(0xFF475569),
            cardBg = Color(0xFFF8FAFC),
            border = Color(0xFF94A3B8),
            title = "Sin Ruta Asignada",
            icon = Icons.Default.LocalShipping
        )
        TrafficLightPhase.YELLOW_PENDING_APPROVAL -> TrafficLightPalette(
            headerBg = Color(0xFFD97706),
            cardBg = Color(0xFFFFFBEB),
            border = Color(0xFFF59E0B),
            title = "Esperando Aprobación de Gerencia",
            icon = Icons.Default.HourglassTop
        )
        TrafficLightPhase.BLUE_APPROVED_PHYSICAL_CHECK -> TrafficLightPalette(
            headerBg = Color(0xFF1D4ED8),
            cardBg = Color(0xFFEFF6FF),
            border = Color(0xFF3B82F6),
            title = "Carga Aprobada — Pendiente Chequeo Físico",
            icon = Icons.Default.Inventory2
        )
        TrafficLightPhase.GREEN_ACTIVE_ROUTE -> TrafficLightPalette(
            headerBg = Color(0xFF15803D),
            cardBg = Color(0xFFF0FDF4),
            border = Color(0xFF22C55E),
            title = "EN RUTA ACTIVA",
            icon = Icons.Default.PointOfSale
        )
        TrafficLightPhase.ORANGE_PENDING_SETTLEMENT -> TrafficLightPalette(
            headerBg = Color(0xFFEA580C),
            cardBg = Color(0xFFFFF7ED),
            border = Color(0xFFF97316),
            title = "FIN DE RUTA — Pendiente Liquidación en Bodega",
            icon = Icons.Default.Lock
        )
    }

    val authorizedRouteLabel = currentRoute?.authorizedRoute?.takeIf { it.isNotBlank() }
        ?.let { CustomerRoute.fromCode(it).displayName }
    val modalityLabel = currentRoute?.workModality?.takeIf { it.isNotBlank() }
        ?.let { WorkModality.fromCode(it).displayName }

    var remainingUnits = BigDecimal.ZERO
    var remainingPounds = BigDecimal.ZERO
    for (item in loadItems) {
        when (item.unitSnapshot) {
            UnitOfMeasure.UNIDAD -> remainingUnits = remainingUnits.add(item.remainingQuantity)
            UnitOfMeasure.LIBRA -> remainingPounds = remainingPounds.add(item.remainingQuantity)
        }
    }

    var cashSales = BigDecimal.ZERO
    var transferSales = BigDecimal.ZERO
    var transferCount = 0
    var creditoSales = BigDecimal.ZERO
    for (inv in invoices) {
        when (inv.invoice.paymentMethod) {
            PaymentMethod.EFECTIVO -> cashSales = cashSales.add(inv.invoice.total)
            PaymentMethod.TRANSFERENCIA -> {
                transferSales = transferSales.add(inv.invoice.total)
                transferCount++
            }
            PaymentMethod.CREDITO -> creditoSales = creditoSales.add(inv.invoice.total)
        }
    }
    val contadoSales = cashSales.add(transferSales)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = palette.cardBg),
        border = BorderStroke(2.dp, palette.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Encabezado gigante del semáforo
            Surface(
                color = palette.headerBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = palette.icon,
                            contentDescription = palette.title,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = palette.title,
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${session.sellerName} • Camión: ${session.vehicleId}",
                            color = Color.White.copy(alpha = 0.92f),
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (authorizedRouteLabel != null) {
                            Text(
                                text = "Ruta: $authorizedRouteLabel${if (modalityLabel != null) " • $modalityLabel" else ""}",
                                color = Color.White.copy(alpha = 0.88f),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Contenido operativo según estado del semáforo
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (phase) {
                    TrafficLightPhase.GRAY_NO_ROUTE -> {
                        Text(
                            text = "No tienes una ruta activa para ${Formatters.formatIsoDate(session.workDate)}. Solicita tu carga de productos o revisa los encargos asignados.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PolloReyColors.TextPrimary
                        )
                        BigContrastButton(
                            text = if (hasMandatoryUpdate) "Actualización requerida" else "Solicitar Carga de Ruta",
                            icon = Icons.Default.LocalShipping,
                            containerColor = Color(0xFF334155),
                            enabled = !hasMandatoryUpdate,
                            onClick = onRequestRouteLoad
                        )
                        BigContrastOutlinedButton(
                            text = if (activeTasksCount > 0) "Encargos de Gerencia ($activeTasksCount)" else "Encargos de Gerencia",
                            icon = Icons.AutoMirrored.Filled.Assignment,
                            accentColor = Color(0xFF475569),
                            onClick = onOpenTasks
                        )
                        if (routeStatus == RouteStatus.FINALIZADA && currentRoute != null) {
                            BigContrastOutlinedButton(
                                text = "Ver Última Liquidación",
                                icon = Icons.Default.Assessment,
                                accentColor = Color(0xFF0F766E),
                                onClick = onOpenSettlement
                            )
                        }
                    }

                    TrafficLightPhase.YELLOW_PENDING_APPROVAL -> {
                        val reqRoute = latestLoadRequest?.requestedRouteLabel?.ifBlank {
                            latestLoadRequest.requestedRoute
                        } ?: authorizedRouteLabel ?: "Pendiente"
                        Text(
                            text = "Tu solicitud de carga está pendiente de autorización por Gerencia.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF78350F)
                        )
                        if (latestLoadRequest != null) {
                            Text(
                                text = "Solicitud ${latestLoadRequest.code} • Ruta: $reqRoute • ${latestLoadRequest.statusLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF92400E)
                            )
                        }
                        BigContrastButton(
                            text = if (isRefreshingStatus) "Actualizando estado..." else "Actualizar estado",
                            icon = Icons.Default.Refresh,
                            containerColor = Color(0xFFD97706),
                            enabled = !isRefreshingStatus,
                            isLoading = isRefreshingStatus,
                            onClick = onRefreshStatus
                        )
                        BigContrastOutlinedButton(
                            text = "Ver Detalle de Solicitud",
                            icon = Icons.Default.LocalShipping,
                            accentColor = Color(0xFFB45309),
                            onClick = onRequestRouteLoad
                        )
                    }

                    TrafficLightPhase.BLUE_APPROVED_PHYSICAL_CHECK -> {
                        Text(
                            text = "Carga asignada al camión. Verifica físicamente unidades, libras y lotes recibidos de Bodega antes de iniciar ruta:",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1E3A8A)
                        )

                        if (loadItems.isEmpty()) {
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Color(0xFFBFDBFE))
                            ) {
                                Text(
                                    text = "La solicitud fue aprobada. Presiona el botón inferior para descargar el detalle de productos y confirmar el chequeo físico.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF1E40AF),
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        } else {
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    loadItems.forEachIndexed { idx, item ->
                                        if (idx > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = item.productNameSnapshot,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = PolloReyColors.TextPrimary
                                                )
                                                Text(
                                                    text = "Cód: ${item.productCodeSnapshot} • Lote: ${item.lotCode.ifBlank { "S/L" }}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = PolloReyColors.TextSecondary
                                                )
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = Formatters.quantity(item.loadedQuantity, item.unitSnapshot),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF1D4ED8)
                                            )
                                        }
                                    }
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Total Unidades: ${Formatters.quantityNumber(remainingUnits)} u",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1E3A8A)
                                        )
                                        Text(
                                            text = "Total Libras: ${Formatters.quantityNumber(remainingPounds)} lb",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1E3A8A)
                                        )
                                    }
                                }
                            }
                        }

                        BigContrastButton(
                            text = if (loadItems.isEmpty()) "Ver Carga y Chequeo Físico" else "Confirmar Chequeo Físico e Iniciar Ruta",
                            icon = Icons.Default.CheckCircle,
                            containerColor = Color(0xFF1D4ED8),
                            onClick = if (loadItems.isEmpty()) onRequestRouteLoad else onConfirmPhysicalCheck
                        )
                    }

                    TrafficLightPhase.GREEN_ACTIVE_ROUTE -> {
                        // Panel operativo en tiempo real
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricBox(
                                label = "Stock Camión (Unid.)",
                                value = "${Formatters.quantityNumber(remainingUnits)} u",
                                accent = Color(0xFF15803D),
                                modifier = Modifier.weight(1f)
                            )
                            MetricBox(
                                label = "Stock Camión (Libras)",
                                value = "${Formatters.quantityNumber(remainingPounds)} lb",
                                accent = Color(0xFF15803D),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricBox(
                                label = "Vendido Contado (${invoices.size})",
                                value = Formatters.money(contadoSales),
                                accent = PolloReyColors.TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            MetricBox(
                                label = "Vendido Crédito",
                                value = Formatters.money(creditoSales),
                                accent = PolloReyColors.TextSecondary,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricBox(
                                label = "Efectivo en Mano",
                                value = Formatters.money(cashSales),
                                accent = Color(0xFF166534),
                                modifier = Modifier.weight(1f)
                            )
                            MetricBox(
                                label = "Vouchers / Transf. ($transferCount)",
                                value = Formatters.money(transferSales),
                                accent = Color(0xFF1D4ED8),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        BigContrastButton(
                            text = "Nueva Venta / Cobro",
                            icon = Icons.Default.PointOfSale,
                            containerColor = Color(0xFF15803D),
                            heightDp = 58,
                            onClick = onNewSaleOrCollection
                        )
                        BigContrastOutlinedButton(
                            text = "Finalizar Ruta",
                            icon = Icons.Default.Flag,
                            accentColor = Color(0xFF166534),
                            onClick = onFinishRoute
                        )
                    }

                    TrafficLightPhase.ORANGE_PENDING_SETTLEMENT -> {
                        Surface(
                            color = Color(0xFFFED7AA),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = Color(0xFF9A3412),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Nuevas ventas bloqueadas. Pendiente liquidación física y entrega en Bodega.",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF9A3412)
                                )
                            }
                        }

                        Text(
                            text = "Mercancía sobrante en camión",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF9A3412)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricBox(
                                label = "Unidades",
                                value = "${Formatters.quantityNumber(remainingUnits)} u",
                                accent = Color(0xFFEA580C),
                                modifier = Modifier.weight(1f)
                            )
                            MetricBox(
                                label = "Libras",
                                value = "${Formatters.quantityNumber(remainingPounds)} lb",
                                accent = Color(0xFFEA580C),
                                modifier = Modifier.weight(1f)
                            )
                            MetricBox(
                                label = "Cestas",
                                value = "0",
                                accent = Color(0xFFEA580C),
                                modifier = Modifier.weight(0.75f)
                            )
                        }

                        Text(
                            text = "Dinero y vouchers a entregar en caja",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF9A3412)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricBox(
                                label = "Efectivo a Entregar",
                                value = Formatters.money(cashSales),
                                accent = Color(0xFF15803D),
                                modifier = Modifier.weight(1f)
                            )
                            MetricBox(
                                label = "Vouchers ($transferCount)",
                                value = Formatters.money(transferSales),
                                accent = Color(0xFF1D4ED8),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        BigContrastButton(
                            text = "Ver Liquidación en Bodega",
                            icon = Icons.Default.Assessment,
                            containerColor = Color(0xFFEA580C),
                            onClick = onOpenSettlement
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = Color.White,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, PolloReyColors.BorderSubtle)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = PolloReyColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BigContrastButton(
    text: String,
    icon: ImageVector,
    containerColor: Color,
    onClick: () -> Unit,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    heightDp: Int = 54
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(heightDp.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = Color.White
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.dp,
                modifier = Modifier.size(20.dp)
            )
        } else {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = text,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun BigContrastOutlinedButton(
    text: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.5.dp, accentColor),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = accentColor
        )
    ) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
