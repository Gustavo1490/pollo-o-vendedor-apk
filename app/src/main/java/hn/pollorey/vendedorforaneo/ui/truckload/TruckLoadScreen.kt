package hn.pollorey.vendedorforaneo.ui.truckload

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import hn.pollorey.vendedorforaneo.core.network.ConnectivityMonitor
import hn.pollorey.vendedorforaneo.core.theme.PolloReyColors
import hn.pollorey.vendedorforaneo.core.ui.components.EmptyStateCard
import hn.pollorey.vendedorforaneo.core.ui.components.NoticeBanner
import hn.pollorey.vendedorforaneo.core.ui.components.PrimaryActionButton
import hn.pollorey.vendedorforaneo.core.ui.components.RouteStatusChip
import hn.pollorey.vendedorforaneo.core.ui.components.SectionCard
import hn.pollorey.vendedorforaneo.core.utils.Formatters
import hn.pollorey.vendedorforaneo.data.local.entity.LoadRequestEntity
import hn.pollorey.vendedorforaneo.data.local.entity.RouteEntity
import hn.pollorey.vendedorforaneo.data.local.entity.RouteLoadItemEntity
import hn.pollorey.vendedorforaneo.data.local.entity.SellerSessionEntity
import hn.pollorey.vendedorforaneo.data.remote.dto.RequestWarehouseStockDto
import hn.pollorey.vendedorforaneo.data.repository.CatalogRepository
import hn.pollorey.vendedorforaneo.data.repository.RouteOperationsRepository
import hn.pollorey.vendedorforaneo.data.repository.WorkflowRepository
import hn.pollorey.vendedorforaneo.domain.model.CustomerRoute
import hn.pollorey.vendedorforaneo.domain.model.LoadRequestStatus
import hn.pollorey.vendedorforaneo.domain.model.RouteStatus
import hn.pollorey.vendedorforaneo.domain.model.TransferRequestItem
import hn.pollorey.vendedorforaneo.domain.model.UnitOfMeasure
import hn.pollorey.vendedorforaneo.domain.model.WorkModality
import hn.pollorey.vendedorforaneo.ui.products.SpecialProductRequestModal
import hn.pollorey.vendedorforaneo.ui.products.UnavailableProductRequestButton
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import java.math.BigDecimal

/**
 * Módulo "Solicitar productos" y seguimiento de aprobación de Gerencia + confirmación de Bodega.
 * Reemplaza la creación directa de inventario por el flujo oficial v1.1:
 * Solicitud (Android) -> Aprobación/Modificación (Gerencia) -> Chequeo de salida (Bodega) -> Inicio de ruta.
 */
@Composable
fun TruckLoadScreen(
    session: SellerSessionEntity,
    currentRoute: RouteEntity?,
    catalogRepository: CatalogRepository,
    routeRepository: RouteOperationsRepository,
    workflowRepository: WorkflowRepository,
    connectivityMonitor: ConnectivityMonitor,
    onLoadConfirmedNavigateRouteStart: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val isOnline by connectivityMonitor.isOnline.collectAsState()
    val requests by workflowRepository.observeLoadRequests().collectAsState(initial = emptyList())
    val downloadedCatalog by catalogRepository.observeAllProducts().collectAsState(initial = emptyList())
    val existingLoadItems by remember(currentRoute?.id) {
        if (currentRoute != null) routeRepository.observeLoadItems(currentRoute.id) else flowOf(emptyList())
    }.collectAsState(initial = emptyList<RouteLoadItemEntity>())

    var selectedTab by remember { mutableStateOf(0) } // 0 = Solicitar productos, 1 = Mis solicitudes y carga confirmada
    var catalogStock by remember { mutableStateOf<List<RequestWarehouseStockDto>>(emptyList()) }
    var isRefreshing by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }

    var selectedRoute by remember { mutableStateOf(CustomerRoute.OLANCHITO) }
    var selectedModality by remember { mutableStateOf(WorkModality.RUTA_COMERCIAL) }
    var observations by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    val quantityInputs = remember { mutableStateMapOf<Long, String>() }

    var feedbackBanner by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    var showSpecialRequestModal by remember { mutableStateOf(false) }

    fun refreshAll() {
        scope.launch {
            isRefreshing = true
            feedbackBanner = null
            runCatching { catalogRepository.syncCatalogFromServer(forceFull = false) }
            val reqRes = workflowRepository.fetchLoadRequestsFromServer()
            routeRepository.fetchCentralWarehouseAndVehicleLoad(
                sellerName = session.sellerName,
                vehicleLabel = session.vehicleId
            )
            isRefreshing = false
            if (reqRes.isSuccess) {
                catalogStock = reqRes.getOrThrow()
            } else {
                feedbackBanner = (reqRes.exceptionOrNull()?.message ?: "No se pudieron consultar solicitudes.") to true
            }
        }
    }

    LaunchedEffect(isOnline) {
        if (isOnline) refreshAll()
    }

    val roomProductById = remember(downloadedCatalog) {
        downloadedCatalog.associateBy { it.remoteId ?: it.id }
    }
    val roomProductByCode = remember(downloadedCatalog) {
        downloadedCatalog.associateBy { it.code.trim().uppercase() }
    }

    val effectiveCatalog = remember(catalogStock, downloadedCatalog) {
        val byId = linkedMapOf<Long, RequestWarehouseStockDto>()
        for (item in catalogStock) {
            val stock = Formatters.parseDecimal(item.stockDisponible) ?: BigDecimal.ZERO
            if (stock > BigDecimal.ZERO) {
                byId[item.id] = item
            }
        }
        for (prod in downloadedCatalog) {
            if (prod.warehouseStock > BigDecimal.ZERO) {
                val remoteId = prod.remoteId ?: prod.id
                if (!byId.containsKey(remoteId)) {
                    byId[remoteId] = RequestWarehouseStockDto(
                        id = remoteId,
                        codigo = prod.code,
                        nombre = prod.name,
                        unidad = prod.unitOfMeasure.apiCode,
                        categoriaNombre = prod.categoryName,
                        stockDisponible = Formatters.apiDecimal3(prod.warehouseStock)
                    )
                }
            }
        }
        byId.values.toList()
    }

    val filteredCatalog = remember(effectiveCatalog, searchQuery) {
        val q = searchQuery.trim().lowercase()
        effectiveCatalog.filter {
            q.isEmpty() ||
                it.nombre.lowercase().contains(q) ||
                it.codigo.orEmpty().lowercase().contains(q) ||
                it.categoriaNombre.orEmpty().lowercase().contains(q)
        }
    }

    val selectedItems = remember(effectiveCatalog, quantityInputs.toMap()) {
        effectiveCatalog.mapNotNull { item ->
            val qty = Formatters.parseDecimal(quantityInputs[item.id])
            if (qty != null && qty > BigDecimal.ZERO) item to qty else null
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Vehículo: ${session.vehicleId}", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Vendedor: ${session.sellerName} • ${Formatters.formatIsoDate(Formatters.todayIso())}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PolloReyColors.TextSecondary
                        )
                    }
                    RouteStatusChip(status = currentRoute?.status ?: RouteStatus.SIN_CARGA)
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        label = { Text("Solicitar productos") }
                    )
                    FilterChip(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        label = { Text("Solicitudes (${requests.size})") }
                    )
                    Spacer(Modifier.weight(1f))
                    Button(
                        enabled = isOnline && !isRefreshing,
                        onClick = { refreshAll() }
                    ) {
                        Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        if (!isOnline) {
            item {
                NoticeBanner(
                    text = "Sin conexión: necesitas Wi-Fi/Internet para enviar solicitudes de productos o recibir la aprobación de gerencia y chequeo de bodega.",
                    isWarning = true
                )
            }
        }

        if (feedbackBanner != null) {
            item { NoticeBanner(text = feedbackBanner!!.first, isError = feedbackBanner!!.second) }
        }

        if (selectedTab == 0) {
            // FORMULARIO DE SOLICITUD DE PRODUCTOS
            item {
                SectionCard(
                    title = "Nueva Solicitud de Carga",
                    subtitle = "La solicitud se envía a Gerencia para aprobación y luego a Bodega para chequeo físico. No descuenta bodega al solicitar."
                ) {
                    Text("Ruta solicitada *", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CustomerRoute.entries.forEach { route ->
                            FilterChip(
                                selected = selectedRoute == route,
                                onClick = { selectedRoute = route },
                                label = { Text(route.displayName) }
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text("Tipo de jornada *", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(4.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        WorkModality.entries.forEach { mod ->
                            FilterChip(
                                selected = selectedModality == mod,
                                onClick = { selectedModality = mod },
                                label = { Text(mod.displayName) }
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = observations,
                        onValueChange = { observations = it },
                        label = { Text("Observaciones (opcional)") },
                        placeholder = { Text("Ej. Clientes especiales o notas para gerencia/bodega") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Buscar producto del catálogo central...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (filteredCatalog.isEmpty() && !isRefreshing) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.LocalShipping,
                        title = if (searchQuery.isBlank()) "Sin productos disponibles en bodega" else "Sin resultados en bodega",
                        message = if (searchQuery.isBlank()) {
                            "Conéctate a internet y presiona el botón de actualizar para consultar los productos disponibles en Bodega."
                        } else {
                            "No se encontraron productos con existencia en bodega para \"$searchQuery\"."
                        },
                        actionLabel = "CONSULTAR CATÁLOGO CENTRAL",
                        onAction = { refreshAll() }
                    )
                }
                item {
                    UnavailableProductRequestButton(
                        onClick = { showSpecialRequestModal = true }
                    )
                }
            } else {
                items(filteredCatalog, key = { it.id }) { prod ->
                    val unit = UnitOfMeasure.fromBackend(prod.unidad, null)
                    val avail = Formatters.parseDecimal(prod.stockDisponible) ?: BigDecimal.ZERO
                    val rawText = quantityInputs[prod.id].orEmpty()
                    val parsedQty = Formatters.parseDecimal(rawText)?.takeIf { it > BigDecimal.ZERO }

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
                                    if (!prod.codigo.isNullOrBlank()) {
                                        Surface(color = PolloReyColors.CrimsonSoft, shape = RoundedCornerShape(6.dp)) {
                                            Text(
                                                text = prod.codigo,
                                                color = PolloReyColors.CrimsonDark,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Surface(
                                        color = if (avail > BigDecimal.ZERO) PolloReyColors.SuccessSoft else Color(0xFFE5E7EB),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "Bodega: ${Formatters.quantity(avail, unit)}",
                                            color = if (avail > BigDecimal.ZERO) PolloReyColors.SuccessGreen else Color(0xFF4B5563),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                val roomProduct = roomProductById[prod.id]
                                    ?: prod.codigo?.trim()?.uppercase()?.let { roomProductByCode[it] }
                                Spacer(Modifier.height(4.dp))
                                Text(prod.nombre, style = MaterialTheme.typography.titleMedium)
                                val priceText = roomProduct?.let { "${Formatters.money(it.unitPrice)} / ${unit.displayName}" }
                                    ?: unit.displayName
                                Text(
                                    text = "${prod.categoriaNombre.orEmpty().ifBlank { "Catálogo" }} • $priceText",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PolloReyColors.TextSecondary
                                )
                                if (parsedQty != null && parsedQty > avail && avail >= BigDecimal.ZERO) {
                                    Text(
                                        text = "Supera existencia actual en bodega (${Formatters.quantity(avail, unit)})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = PolloReyColors.WarningAmber
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            OutlinedTextField(
                                value = rawText,
                                onValueChange = { raw ->
                                    val filtered = raw.filter { it.isDigit() || (unit.allowsDecimals && (it == '.' || it == ',')) }
                                    quantityInputs[prod.id] = filtered
                                    feedbackBanner = null
                                },
                                label = { Text(unit.shortLabel) },
                                placeholder = { Text("0") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = if (unit.allowsDecimals) KeyboardType.Decimal else KeyboardType.Number
                                ),
                                modifier = Modifier.width(100.dp)
                            )
                        }
                    }
                }

                item {
                    PrimaryActionButton(
                        text = if (isSubmitting) "ENVIANDO SOLICITUD..." else "ENVIAR SOLICITUD DE CARGA (${selectedItems.size})",
                        icon = Icons.AutoMirrored.Filled.Send,
                        containerColor = PolloReyColors.CrimsonPrimary,
                        enabled = !isSubmitting && isOnline && selectedItems.isNotEmpty(),
                        onClick = {
                            val invalidInt = selectedItems.firstOrNull { (prod, qty) ->
                                val u = UnitOfMeasure.fromBackend(prod.unidad, null)
                                !u.allowsDecimals && qty.stripTrailingZeros().scale() > 0
                            }
                            if (invalidInt != null) {
                                feedbackBanner = "${invalidInt.first.nombre} requiere cantidad entera (Unidad)." to true
                                return@PrimaryActionButton
                            }
                            scope.launch {
                                isSubmitting = true
                                feedbackBanner = null
                                val res = workflowRepository.submitLoadRequest(
                                    route = selectedRoute,
                                    modality = selectedModality,
                                    requestedDateIso = Formatters.todayIso(),
                                    observations = observations,
                                    items = selectedItems.map { (p, q) ->
                                        TransferRequestItem(remoteProductId = p.id, quantity = q)
                                    }
                                )
                                isSubmitting = false
                                if (res.isSuccess) {
                                    val created = res.getOrThrow()
                                    quantityInputs.clear()
                                    observations = ""
                                    selectedTab = 1
                                    feedbackBanner = "Solicitud ${created.code} enviada a Gerencia (${created.statusLabel})." to false
                                } else {
                                    feedbackBanner = (res.exceptionOrNull()?.message ?: "Error al enviar solicitud.") to true
                                }
                            }
                        }
                    )
                }
                item {
                    UnavailableProductRequestButton(
                        onClick = { showSpecialRequestModal = true }
                    )
                }
            }
        } else {
            // TAB 1: SOLICITUDES DEL VENDEDOR Y CARGA CONFIRMADA POR BODEGA
            if (existingLoadItems.isNotEmpty() && currentRoute != null) {
                item {
                    SectionCard(
                        title = "Carga Definitiva en Vehículo (Transferencia #${currentRoute.remoteTransferId ?: "—"})",
                        subtitle = "Ruta autorizada: ${CustomerRoute.fromCode(currentRoute.authorizedRoute).displayName} • ${WorkModality.fromCode(currentRoute.workModality).displayName}"
                    ) {
                        existingLoadItems.forEachIndexed { idx, line ->
                            if (idx > 0) HorizontalDivider(Modifier.padding(vertical = 6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${line.productCodeSnapshot} - ${line.productNameSnapshot}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "Cargado real: ${Formatters.quantity(line.loadedQuantity, line.unitSnapshot)} • Disponible: ${Formatters.quantity(line.remainingQuantity, line.unitSnapshot)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = PolloReyColors.SuccessGreen
                                    )
                                }
                                Text(Formatters.money(line.unitPriceSnapshot), fontWeight = FontWeight.Bold)
                            }
                        }
                        if (currentRoute.status == RouteStatus.CARGA_CONFIRMADA || currentRoute.status == RouteStatus.EN_RUTA) {
                            Spacer(Modifier.height(10.dp))
                            PrimaryActionButton(
                                text = if (currentRoute.status == RouteStatus.EN_RUTA) "IR A RUTA ACTIVA" else "CONFIRMAR RECEPCIÓN E INICIAR RUTA",
                                icon = Icons.Default.PlayArrow,
                                containerColor = PolloReyColors.SuccessGreen,
                                onClick = onLoadConfirmedNavigateRouteStart
                            )
                        }
                    }
                }
            }

            if (requests.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.LocalShipping,
                        title = "Sin solicitudes enviadas",
                        message = "Use la pestaña 'Solicitar productos' para solicitar su carga a Gerencia y Bodega."
                    )
                }
            } else {
                items(requests, key = { it.remoteId }) { req ->
                    LoadRequestCard(
                        request = req,
                        workflowRepository = workflowRepository,
                        onGoToStartRoute = onLoadConfirmedNavigateRouteStart
                    )
                }
            }
        }
    }

    if (showSpecialRequestModal) {
        SpecialProductRequestModal(
            catalogRepository = catalogRepository,
            initialSearchQuery = searchQuery,
            onDismiss = { showSpecialRequestModal = false },
            onCatalogRefreshed = { msg ->
                feedbackBanner = msg to false
                refreshAll()
            }
        )
    }
}

@Composable
private fun LoadRequestCard(
    request: LoadRequestEntity,
    workflowRepository: WorkflowRepository,
    onGoToStartRoute: () -> Unit
) {
    val lines = remember(request.linesJson) { workflowRepository.parseLoadRequestLines(request.linesJson) }
    val statusEnum = LoadRequestStatus.fromCode(request.statusCode)
    val (badgeBg, badgeFg) = when (statusEnum) {
        LoadRequestStatus.DESPACHADA, LoadRequestStatus.LISTA_PARA_SALIDA -> PolloReyColors.SuccessSoft to PolloReyColors.SuccessGreen
        LoadRequestStatus.APROBADA, LoadRequestStatus.EN_PREPARACION -> PolloReyColors.InfoSoft to PolloReyColors.InfoBlue
        LoadRequestStatus.RECHAZADA, LoadRequestStatus.CANCELADA -> PolloReyColors.ErrorSoft to PolloReyColors.ErrorRed
        else -> PolloReyColors.WarningSoft to PolloReyColors.WarningAmber
    }

    SectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${request.code} • ${Formatters.formatIsoDate(request.requestedDate)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = PolloReyColors.CrimsonPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Ruta solicitada: ${request.requestedRouteLabel} • ${request.workModalityLabel}",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (request.approvedRouteLabel.isNotBlank()) {
                    Text(
                        text = "Ruta aprobada: ${request.approvedRouteLabel}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PolloReyColors.InfoBlue,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(color = badgeBg, shape = RoundedCornerShape(6.dp)) {
                    Text(
                        text = request.statusLabel,
                        color = badgeFg,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                if (request.modifiedByManagement) {
                    Surface(color = PolloReyColors.AmberSoft, shape = RoundedCornerShape(6.dp)) {
                        Text(
                            text = "Modificada por gerencia",
                            color = PolloReyColors.AmberDark,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }

        if (request.managementInstructions.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            NoticeBanner(text = "Instrucciones de Gerencia: ${request.managementInstructions}", isWarning = true)
        }
        if (request.warehouseNotes.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text("Notas de Bodega: ${request.warehouseNotes}", style = MaterialTheme.typography.bodyMedium, color = PolloReyColors.TextSecondary)
        }

        if (lines.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(Modifier.height(6.dp))
            lines.forEach { line ->
                val unit = UnitOfMeasure.fromBackend(line.unidad, null)
                val sol = Formatters.parseDecimal(line.cantidadSolicitada) ?: BigDecimal.ZERO
                val apr = Formatters.parseDecimal(line.cantidadAprobada)
                val prep = Formatters.parseDecimal(line.cantidadPreparada)
                val changedByMgmt = apr != null && apr.compareTo(sol) != 0

                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Text(
                        text = "${line.productoCodigo.orEmpty().ifBlank { "" }} ${line.productoNombre}".trim(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Solic.: ${Formatters.quantity(sol, unit)}", style = MaterialTheme.typography.labelMedium, color = PolloReyColors.TextSecondary)
                        Text(
                            text = "Aprob.: ${apr?.let { Formatters.quantity(it, unit) } ?: "—"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (changedByMgmt) PolloReyColors.AmberDark else PolloReyColors.InfoBlue,
                            fontWeight = if (changedByMgmt) FontWeight.Bold else FontWeight.Medium
                        )
                        Text(
                            text = "Cargada: ${prep?.let { Formatters.quantity(it, unit) } ?: "—"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = PolloReyColors.SuccessGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (statusEnum == LoadRequestStatus.LISTA_PARA_SALIDA || statusEnum == LoadRequestStatus.DESPACHADA) {
            Spacer(Modifier.height(10.dp))
            PrimaryActionButton(
                text = "VER CARGA AUTORIZADA / INICIAR RUTA",
                icon = Icons.Default.PlayArrow,
                containerColor = PolloReyColors.SuccessGreen,
                onClick = onGoToStartRoute
            )
        }
    }
}
