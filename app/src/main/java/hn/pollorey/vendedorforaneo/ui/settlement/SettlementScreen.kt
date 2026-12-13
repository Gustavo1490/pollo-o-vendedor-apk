package hn.pollorey.vendedorforaneo.ui.settlement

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import hn.pollorey.vendedorforaneo.core.network.ConnectivityMonitor
import hn.pollorey.vendedorforaneo.core.theme.PolloReyColors
import hn.pollorey.vendedorforaneo.core.ui.components.ConfirmDialog
import hn.pollorey.vendedorforaneo.core.ui.components.EmptyStateCard
import hn.pollorey.vendedorforaneo.core.ui.components.KpiTile
import hn.pollorey.vendedorforaneo.core.ui.components.NoticeBanner
import hn.pollorey.vendedorforaneo.core.ui.components.PrimaryActionButton
import hn.pollorey.vendedorforaneo.core.ui.components.RouteStatusChip
import hn.pollorey.vendedorforaneo.core.ui.components.SecondaryActionButton
import hn.pollorey.vendedorforaneo.core.ui.components.SectionCard
import hn.pollorey.vendedorforaneo.core.utils.Formatters
import hn.pollorey.vendedorforaneo.data.local.dao.InvoiceWithItems
import hn.pollorey.vendedorforaneo.data.local.entity.RouteEntity
import hn.pollorey.vendedorforaneo.data.local.entity.RouteLoadItemEntity
import hn.pollorey.vendedorforaneo.data.repository.RouteOperationsRepository
import hn.pollorey.vendedorforaneo.data.sync.SyncManager
import hn.pollorey.vendedorforaneo.data.sync.SyncWorkScheduler
import hn.pollorey.vendedorforaneo.domain.model.CashCountDeclaration
import hn.pollorey.vendedorforaneo.domain.model.CustomerRoute
import hn.pollorey.vendedorforaneo.domain.model.ReturnLineDeclaration
import hn.pollorey.vendedorforaneo.domain.model.RouteSettlementSummary
import hn.pollorey.vendedorforaneo.domain.model.RouteStatus
import hn.pollorey.vendedorforaneo.domain.model.SyncStatus
import hn.pollorey.vendedorforaneo.domain.model.WorkModality
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import java.math.BigDecimal

@Composable
fun SettlementScreen(
    currentRoute: RouteEntity?,
    routeRepository: RouteOperationsRepository,
    syncManager: SyncManager,
    connectivityMonitor: ConnectivityMonitor,
    hasMandatoryUpdate: Boolean = false,
    onGoToTruckLoad: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isOnline by connectivityMonitor.isOnline.collectAsState()

    val invoices by remember(currentRoute?.id) {
        if (currentRoute != null) routeRepository.observeInvoicesForRoute(currentRoute.id) else flowOf(emptyList())
    }.collectAsState(initial = emptyList<InvoiceWithItems>())

    val loadItems by remember(currentRoute?.id) {
        if (currentRoute != null) routeRepository.observeLoadItems(currentRoute.id) else flowOf(emptyList())
    }.collectAsState(initial = emptyList<RouteLoadItemEntity>())

    var settlement by remember { mutableStateOf<RouteSettlementSummary?>(null) }
    var showFinalizeDialog by remember { mutableStateOf(false) }
    var isSubmittingFinish by remember { mutableStateOf(false) }
    var isSyncing by remember { mutableStateOf(false) }
    var isRefreshingStatus by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<Pair<String, Boolean>?>(null) }

    // Declaración de regreso editable por producto (clave = RouteLoadItemEntity.id)
    val declaredRemainingInputs = remember(currentRoute?.id) { mutableStateMapOf<Long, String>() }
    val damagedInputs = remember(currentRoute?.id) { mutableStateMapOf<Long, String>() }
    val lossInputs = remember(currentRoute?.id) { mutableStateMapOf<Long, String>() }
    var returnObservations by remember(currentRoute?.id) { mutableStateOf("") }

    // Conteo rápido de billetes en mano (L 500 a L 1 + monedas), vouchers/depósitos y cestas sobrantes
    val billCounts = remember(currentRoute?.id) { mutableStateMapOf<Int, String>() }
    var coinsInput by remember(currentRoute?.id) { mutableStateOf("") }
    var vouchersTotalInput by remember(currentRoute?.id) { mutableStateOf("") }
    var remainingCratesInput by remember(currentRoute?.id) { mutableStateOf("0") }

    LaunchedEffect(loadItems) {
        loadItems.forEach { item ->
            if (!declaredRemainingInputs.containsKey(item.id)) {
                declaredRemainingInputs[item.id] = Formatters.quantityNumber(item.remainingQuantity)
            }
            if (!damagedInputs.containsKey(item.id)) {
                damagedInputs[item.id] = "0"
            }
            if (!lossInputs.containsKey(item.id)) {
                lossInputs[item.id] = "0"
            }
        }
    }

    LaunchedEffect(currentRoute, invoices, loadItems) {
        settlement = if (currentRoute != null) routeRepository.calculateSettlement(currentRoute.id) else null
    }

    val summary = settlement
    if (currentRoute == null || summary == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            EmptyStateCard(
                icon = Icons.Default.Assessment,
                title = "Sin datos de liquidación",
                message = "Reciba una carga autorizada por Gerencia y Bodega e inicie ruta para visualizar la liquidación y declarar regreso."
            )
        }
        return
    }

    val pendingInvoices = invoices.count { it.invoice.syncStatus != SyncStatus.SYNCED }
    val authorizedRouteLabel = currentRoute.authorizedRoute.takeIf { it.isNotBlank() }
        ?.let { CustomerRoute.fromCode(it).displayName }
    val modalityLabel = WorkModality.fromCode(currentRoute.workModality).displayName

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionCard(title = "Liquidación y Regreso de Ruta") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(summary.sellerName, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Vehículo: ${summary.vehicleId} • ${Formatters.formatIsoDate(summary.workDate)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PolloReyColors.TextSecondary
                        )
                        Text(
                            "Carga Django #${currentRoute.remoteTransferId ?: "—"} • $modalityLabel",
                            style = MaterialTheme.typography.labelMedium,
                            color = PolloReyColors.InfoBlue
                        )
                        if (authorizedRouteLabel != null) {
                            Text(
                                "Ruta autorizada: $authorizedRouteLabel",
                                style = MaterialTheme.typography.labelMedium,
                                color = PolloReyColors.TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    RouteStatusChip(status = summary.status)
                }
                Spacer(Modifier.height(8.dp))
                Text("Carga confirmada: ${Formatters.formatDateTime(summary.loadConfirmedAt)}", style = MaterialTheme.typography.bodyMedium)
                Text("Inicio de ruta: ${Formatters.formatDateTime(summary.startedAt)}", style = MaterialTheme.typography.bodyMedium)
                if (currentRoute.returnDeclaredAt != null) {
                    Text(
                        "Regreso declarado: ${Formatters.formatDateTime(currentRoute.returnDeclaredAt)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PolloReyColors.AmberDark,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (summary.status == RouteStatus.FINALIZADA && summary.finishedAt != null) {
                    Text(
                        "Cierre de bodega: ${Formatters.formatDateTime(summary.finishedAt)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PolloReyColors.SuccessGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Banners críticos según estado de regreso v1.1
        if (summary.status == RouteStatus.REGRESO_PENDIENTE_SYNC) {
            item {
                NoticeBanner(
                    text = buildString {
                        append("REGRESO PENDIENTE DE SINCRONIZACIÓN: su declaración fue guardada localmente ")
                        append("(UUID: ${currentRoute.finishUuid.take(8)}…). ")
                        append("Django aún NO ha recibido el regreso. ")
                        if (pendingInvoices > 0) {
                            append("Primero se enviarán $pendingInvoices factura(s) pendiente(s) y luego el regreso. ")
                        }
                        if (currentRoute.returnSyncError.isNotBlank()) {
                            append("Detalle: ${currentRoute.returnSyncError}")
                        }
                    },
                    isWarning = currentRoute.returnSyncStatus != SyncStatus.ERROR,
                    isError = currentRoute.returnSyncStatus == SyncStatus.ERROR
                )
            }
            item {
                PrimaryActionButton(
                    text = if (isSyncing) "SINCRONIZANDO REGRESO..." else "ENVIAR REGRESO A DJANGO AHORA",
                    icon = Icons.Default.Sync,
                    containerColor = PolloReyColors.InfoBlue,
                    enabled = !isSyncing && isOnline,
                    onClick = {
                        scope.launch {
                            isSyncing = true
                            feedback = null
                            val res = syncManager.syncPendingOperations(includeCatalogRefresh = false)
                            isSyncing = false
                            settlement = routeRepository.calculateSettlement(currentRoute.id)
                            feedback = if (res.isSuccess) {
                                (res.getOrNull()?.message ?: "Sincronización ejecutada.") to false
                            } else {
                                (res.exceptionOrNull()?.message ?: "No se pudo enviar el regreso.") to true
                            }
                        }
                    }
                )
            }
        } else if (summary.status == RouteStatus.REGRESO_PENDIENTE_CHEQUEO) {
            item {
                NoticeBanner(
                    text = "REGRESO ENVIADO – PENDIENTE DE CHEQUEO DE BODEGA. " +
                        "El vehículo NO quedará disponible hasta que Bodega complete la inspección física y cierre la jornada en el sistema web.",
                    isWarning = true
                )
            }
            item {
                SecondaryActionButton(
                    text = if (isRefreshingStatus) "CONSULTANDO ESTADO EN DJANGO..." else "ACTUALIZAR ESTADO DESDE DJANGO",
                    icon = Icons.Default.Refresh,
                    enabled = !isRefreshingStatus && isOnline,
                    onClick = {
                        scope.launch {
                            isRefreshingStatus = true
                            feedback = null
                            val res = routeRepository.fetchCentralWarehouseAndVehicleLoad(
                                sellerName = currentRoute.sellerName,
                                vehicleLabel = currentRoute.vehicleId,
                                fechaIso = currentRoute.workDate
                            )
                            isRefreshingStatus = false
                            settlement = routeRepository.calculateSettlement(currentRoute.id)
                            feedback = if (res.isSuccess) {
                                "Estado actualizado desde Django." to false
                            } else {
                                (res.exceptionOrNull()?.message ?: "No se pudo consultar Django.") to true
                            }
                        }
                    }
                )
            }
        }

        if (pendingInvoices > 0 && summary.status == RouteStatus.EN_RUTA) {
            item {
                NoticeBanner(
                    text = "Tienes $pendingInvoices factura(s) pendientes de sincronizar. Al finalizar la ruta se enviarán primero las facturas y después el regreso.",
                    isWarning = true
                )
            }
            item {
                SecondaryActionButton(
                    text = if (isSyncing) "SINCRONIZANDO PENDIENTES..." else "SINCRONIZAR FACTURAS AHORA",
                    icon = Icons.Default.Sync,
                    enabled = !isSyncing && isOnline,
                    onClick = {
                        scope.launch {
                            isSyncing = true
                            feedback = null
                            val res = syncManager.syncPendingOperations(includeCatalogRefresh = false)
                            isSyncing = false
                            feedback = if (res.isSuccess) {
                                (res.getOrNull()?.message ?: "Sincronización completada.") to false
                            } else {
                                (res.exceptionOrNull()?.message ?: "Error al sincronizar.") to true
                            }
                        }
                    }
                )
            }
        }

        if (feedback != null) {
            item { NoticeBanner(text = feedback!!.first, isError = feedback!!.second) }
        }

        item {
            SectionCard(
                title = "Resumen de Ventas",
                subtitle = "Solo ventas de contado (Efectivo y Transferencia bancaria)."
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KpiTile(
                        label = "Total facturas",
                        value = "${summary.invoiceCount}",
                        accentColor = PolloReyColors.TextPrimary,
                        modifier = Modifier.weight(0.75f)
                    )
                    KpiTile(
                        label = "Total vendido",
                        value = Formatters.money(summary.totalSales),
                        accentColor = PolloReyColors.CrimsonPrimary,
                        modifier = Modifier.weight(1.25f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KpiTile(
                        label = "Efectivo (${summary.cashCount})",
                        value = Formatters.money(summary.cashSales),
                        accentColor = PolloReyColors.SuccessGreen,
                        modifier = Modifier.weight(1f)
                    )
                    KpiTile(
                        label = "Transferencia (${summary.transferCount})",
                        value = Formatters.money(summary.transferSales),
                        accentColor = PolloReyColors.InfoBlue,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(10.dp))
                HorizontalDivider()
                Spacer(Modifier.height(8.dp))
                SettlementLine("Inventario inicial estimado", Formatters.money(summary.initialInventoryValue))
                SettlementLine("Inventario restante estimado", Formatters.money(summary.remainingInventoryValue))
            }
        }

        item {
            Text(
                text = "Cuadre de Inventario del Vehículo (${summary.inventoryRows.size})",
                style = MaterialTheme.typography.titleMedium
            )
        }

        items(summary.inventoryRows, key = { it.productId }) { row ->
            val hasDiff = row.difference.compareTo(BigDecimal.ZERO) != 0
            SectionCard {
                Text("${row.productCode} - ${row.productName}", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Inicial", style = MaterialTheme.typography.labelMedium, color = PolloReyColors.TextSecondary)
                        Text(Formatters.quantity(row.initialQuantity, row.unit), fontWeight = FontWeight.SemiBold)
                    }
                    Column {
                        Text("Vendido", style = MaterialTheme.typography.labelMedium, color = PolloReyColors.TextSecondary)
                        Text(Formatters.quantity(row.soldQuantity, row.unit), color = PolloReyColors.CrimsonPrimary, fontWeight = FontWeight.SemiBold)
                    }
                    Column {
                        Text("Restante", style = MaterialTheme.typography.labelMedium, color = PolloReyColors.TextSecondary)
                        Text(Formatters.quantity(row.remainingQuantity, row.unit), color = PolloReyColors.SuccessGreen, fontWeight = FontWeight.SemiBold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Diferencia", style = MaterialTheme.typography.labelMedium, color = PolloReyColors.TextSecondary)
                        Text(
                            Formatters.quantity(row.difference, row.unit),
                            color = if (hasDiff) PolloReyColors.ErrorRed else PolloReyColors.SuccessGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Sección de Declaración de Regreso (solo cuando EN_RUTA)
        if (summary.status == RouteStatus.EN_RUTA) {
            item {
                val cashCount = CashCountDeclaration(
                    bills500 = billCounts[500]?.toIntOrNull() ?: 0,
                    bills200 = billCounts[200]?.toIntOrNull() ?: 0,
                    bills100 = billCounts[100]?.toIntOrNull() ?: 0,
                    bills50 = billCounts[50]?.toIntOrNull() ?: 0,
                    bills20 = billCounts[20]?.toIntOrNull() ?: 0,
                    bills10 = billCounts[10]?.toIntOrNull() ?: 0,
                    bills5 = billCounts[5]?.toIntOrNull() ?: 0,
                    bills2 = billCounts[2]?.toIntOrNull() ?: 0,
                    bills1 = billCounts[1]?.toIntOrNull() ?: 0,
                    coinsTotal = coinsInput.toBigDecimalOrNull() ?: BigDecimal.ZERO,
                    vouchersTotal = vouchersTotalInput.toBigDecimalOrNull() ?: BigDecimal.ZERO,
                    remainingCrates = remainingCratesInput.toIntOrNull() ?: 0
                )
                SectionCard(
                    title = "Conteo Rápido de Efectivo, Vouchers y Cestas",
                    subtitle = "Declare su efectivo en mano, depósitos/vouchers y cestas físicas antes de entregar en Bodega."
                ) {
                    val denominations = listOf(500, 200, 100, 50, 20, 10, 5, 2, 1)
                    denominations.chunked(3).forEach { rowDenoms ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowDenoms.forEach { denom ->
                                OutlinedTextField(
                                    value = billCounts[denom] ?: "",
                                    onValueChange = { raw ->
                                        billCounts[denom] = raw.filter { it.isDigit() }
                                    },
                                    label = { Text("L $denom") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = coinsInput,
                            onValueChange = { raw ->
                                coinsInput = raw.filter { it.isDigit() || it == '.' }
                            },
                            label = { Text("Monedas (L)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = vouchersTotalInput,
                            onValueChange = { raw ->
                                vouchersTotalInput = raw.filter { it.isDigit() || it == '.' }
                            },
                            label = { Text("Vouchers / Dep. (L)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = remainingCratesInput,
                        onValueChange = { raw ->
                            remainingCratesInput = raw.filter { it.isDigit() }
                        },
                        label = { Text("Cestas físicas sobrantes (cantidad)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    SettlementLine("Efectivo contado:", Formatters.money(cashCount.totalCashCounted))
                    SettlementLine("Efectivo esperado (ventas):", Formatters.money(summary.cashSales))
                    SettlementLine("Vouchers / depósitos:", Formatters.money(cashCount.vouchersTotal))
                }
            }

            item {
                SectionCard(
                    title = "Declaración de Regreso a Bodega",
                    subtitle = "Declare el inventario físico restante, dañados y pérdidas/mermas. Al confirmar, se bloqueará la facturación y se enviará a chequeo de Bodega."
                ) {
                    if (loadItems.isEmpty()) {
                        Text("Sin líneas cargadas en el vehículo.", color = PolloReyColors.TextSecondary)
                    } else {
                        loadItems.forEachIndexed { idx, item ->
                            if (idx > 0) HorizontalDivider(Modifier.padding(vertical = 10.dp))
                            Text(
                                text = "${item.productCodeSnapshot} - ${item.productNameSnapshot}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Esperado según ventas: ${Formatters.quantity(item.remainingQuantity, item.unitSnapshot)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = PolloReyColors.TextSecondary
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = declaredRemainingInputs[item.id] ?: "0",
                                    onValueChange = { raw ->
                                        declaredRemainingInputs[item.id] = raw.filter {
                                            it.isDigit() || (item.unitSnapshot.allowsDecimals && (it == '.' || it == ','))
                                        }
                                    },
                                    label = { Text("Restante (${item.unitSnapshot.shortLabel})") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = if (item.unitSnapshot.allowsDecimals) KeyboardType.Decimal else KeyboardType.Number
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = damagedInputs[item.id] ?: "0",
                                    onValueChange = { raw ->
                                        damagedInputs[item.id] = raw.filter {
                                            it.isDigit() || (item.unitSnapshot.allowsDecimals && (it == '.' || it == ','))
                                        }
                                    },
                                    label = { Text("Dañado") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = if (item.unitSnapshot.allowsDecimals) KeyboardType.Decimal else KeyboardType.Number
                                    ),
                                    modifier = Modifier.weight(0.8f)
                                )
                                OutlinedTextField(
                                    value = lossInputs[item.id] ?: "0",
                                    onValueChange = { raw ->
                                        lossInputs[item.id] = raw.filter {
                                            it.isDigit() || (item.unitSnapshot.allowsDecimals && (it == '.' || it == ','))
                                        }
                                    },
                                    label = { Text("Pérdida") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = if (item.unitSnapshot.allowsDecimals) KeyboardType.Decimal else KeyboardType.Number
                                    ),
                                    modifier = Modifier.weight(0.8f)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = returnObservations,
                        onValueChange = { returnObservations = it },
                        label = { Text("Observaciones del regreso (opcional)") },
                        placeholder = { Text("Novedades de ruta, sobrantes o mermas...") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            when (summary.status) {
                RouteStatus.EN_RUTA -> {
                    PrimaryActionButton(
                        text = if (isSubmittingFinish) "DECLARANDO REGRESO..." else "FINALIZAR RUTA",
                        icon = Icons.Default.CheckCircle,
                        containerColor = PolloReyColors.CrimsonPrimary,
                        enabled = !isSubmittingFinish,
                        onClick = { showFinalizeDialog = true }
                    )
                }
                RouteStatus.REGRESO_PENDIENTE_SYNC -> {
                    NoticeBanner(
                        text = "Facturación bloqueada. La sincronización automática enviará el regreso en cuanto recupere conexión con Django.",
                        isWarning = true
                    )
                }
                RouteStatus.REGRESO_PENDIENTE_CHEQUEO -> {
                    NoticeBanner(
                        text = "Esperando recepción y chequeo físico en Bodega. Una vez cerrado por Bodega podrá solicitar nueva carga."
                    )
                }
                RouteStatus.FINALIZADA -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NoticeBanner(
                            text = "Jornada cerrada correctamente. Ya puede solicitar una nueva carga para su próxima ruta."
                        )
                        SecondaryActionButton(
                            text = if (hasMandatoryUpdate) "Actualiza la app para solicitar nueva carga" else "Solicitar nueva carga de productos",
                            icon = Icons.Default.LocalShipping,
                            enabled = !hasMandatoryUpdate,
                            onClick = onGoToTruckLoad
                        )
                    }
                }
                else -> {
                    NoticeBanner(
                        text = "La ruta debe estar EN RUTA para poder declarar regreso y finalizarla.",
                        isWarning = true
                    )
                }
            }
        }
    }

    if (showFinalizeDialog) {
        ConfirmDialog(
            title = "Finalizar ruta y declarar regreso",
            message = buildString {
                append("Se bloqueará inmediatamente la facturación para esta jornada y se enviará su declaración de inventario restante a Django para chequeo físico de Bodega. ")
                if (!isOnline) {
                    append("Actualmente está SIN CONEXIÓN: se guardará como \"Regreso pendiente de sincronización\" y se enviará automáticamente al reconectar. ")
                }
                append("El vehículo NO quedará disponible hasta que Bodega complete el chequeo. ¿Desea continuar?")
            },
            confirmText = "Confirmar y Finalizar Ruta",
            onDismiss = { showFinalizeDialog = false },
            onConfirm = {
                showFinalizeDialog = false
                scope.launch {
                    isSubmittingFinish = true
                    feedback = null

                    val declarations = loadItems.mapNotNull { item ->
                        val remoteProdId = item.remoteProductId ?: return@mapNotNull null
                        val rem = Formatters.parseDecimal(declaredRemainingInputs[item.id].orEmpty())
                            ?: item.remainingQuantity
                        val dmg = Formatters.parseDecimal(damagedInputs[item.id].orEmpty())
                            ?: BigDecimal.ZERO
                        val loss = Formatters.parseDecimal(lossInputs[item.id].orEmpty())
                            ?: BigDecimal.ZERO
                        ReturnLineDeclaration(
                            remoteProductId = remoteProdId,
                            productCode = item.productCodeSnapshot,
                            productName = item.productNameSnapshot,
                            unit = item.unitSnapshot,
                            declaredRemaining = Formatters.scaleQuantity(rem.coerceAtLeast(BigDecimal.ZERO)),
                            damagedQuantity = Formatters.scaleQuantity(dmg.coerceAtLeast(BigDecimal.ZERO)),
                            lossQuantity = Formatters.scaleQuantity(loss.coerceAtLeast(BigDecimal.ZERO))
                        )
                    }

                    val cashCount = CashCountDeclaration(
                        bills500 = billCounts[500]?.toIntOrNull() ?: 0,
                        bills200 = billCounts[200]?.toIntOrNull() ?: 0,
                        bills100 = billCounts[100]?.toIntOrNull() ?: 0,
                        bills50 = billCounts[50]?.toIntOrNull() ?: 0,
                        bills20 = billCounts[20]?.toIntOrNull() ?: 0,
                        bills10 = billCounts[10]?.toIntOrNull() ?: 0,
                        bills5 = billCounts[5]?.toIntOrNull() ?: 0,
                        bills2 = billCounts[2]?.toIntOrNull() ?: 0,
                        bills1 = billCounts[1]?.toIntOrNull() ?: 0,
                        coinsTotal = coinsInput.toBigDecimalOrNull() ?: BigDecimal.ZERO,
                        vouchersTotal = vouchersTotalInput.toBigDecimalOrNull() ?: BigDecimal.ZERO,
                        remainingCrates = remainingCratesInput.toIntOrNull() ?: 0
                    )

                    val res = routeRepository.declareRouteFinish(
                        routeId = currentRoute.id,
                        declarations = declarations,
                        observations = returnObservations,
                        cashCount = cashCount
                    )
                    if (res.isSuccess) {
                        SyncWorkScheduler.enqueueImmediateSync(context)
                        if (isOnline) {
                            val syncRes = syncManager.syncPendingOperations(includeCatalogRefresh = false)
                            settlement = routeRepository.calculateSettlement(currentRoute.id)
                            feedback = if (syncRes.isSuccess) {
                                (syncRes.getOrNull()?.message ?: "Regreso enviado a Django. Pendiente de chequeo de bodega.") to false
                            } else {
                                (syncRes.exceptionOrNull()?.message ?: "Regreso guardado localmente; pendiente de sincronización.") to true
                            }
                        } else {
                            settlement = routeRepository.calculateSettlement(currentRoute.id)
                            feedback = "Regreso declarado localmente (pendiente de sincronización al recuperar conexión)." to false
                        }
                    } else {
                        feedback = (res.exceptionOrNull()?.message ?: "No se pudo declarar la finalización de ruta.") to true
                    }
                    isSubmittingFinish = false
                }
            }
        )
    }
}

@Composable
private fun SettlementLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = PolloReyColors.TextSecondary)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}
