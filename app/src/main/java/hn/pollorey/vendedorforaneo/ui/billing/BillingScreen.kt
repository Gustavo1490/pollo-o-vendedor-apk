package hn.pollorey.vendedorforaneo.ui.billing

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import hn.pollorey.vendedorforaneo.core.network.ConnectivityMonitor
import hn.pollorey.vendedorforaneo.core.theme.PolloReyColors
import hn.pollorey.vendedorforaneo.core.time.ServerTimeValidator
import hn.pollorey.vendedorforaneo.core.ui.components.EmptyStateCard
import hn.pollorey.vendedorforaneo.core.ui.components.NoticeBanner
import hn.pollorey.vendedorforaneo.core.ui.components.PrimaryActionButton
import hn.pollorey.vendedorforaneo.core.ui.components.SecondaryActionButton
import hn.pollorey.vendedorforaneo.core.ui.components.SectionCard
import hn.pollorey.vendedorforaneo.core.utils.Formatters
import hn.pollorey.vendedorforaneo.data.local.dao.InvoiceWithItems
import hn.pollorey.vendedorforaneo.data.local.entity.CustomerEntity
import hn.pollorey.vendedorforaneo.data.local.entity.RouteEntity
import hn.pollorey.vendedorforaneo.data.local.entity.RouteLoadItemEntity
import hn.pollorey.vendedorforaneo.data.repository.CatalogRepository
import hn.pollorey.vendedorforaneo.data.repository.CustomerRepository
import hn.pollorey.vendedorforaneo.data.repository.RouteOperationsRepository
import hn.pollorey.vendedorforaneo.data.sync.SyncManager
import hn.pollorey.vendedorforaneo.data.sync.SyncWorkScheduler
import hn.pollorey.vendedorforaneo.domain.fiscal.FiscalDocumentConfigProvider
import hn.pollorey.vendedorforaneo.domain.model.CreateInvoiceRequest
import hn.pollorey.vendedorforaneo.domain.model.CustomerChipFilter
import hn.pollorey.vendedorforaneo.domain.model.CustomerOrganization
import hn.pollorey.vendedorforaneo.domain.model.CustomerZone
import hn.pollorey.vendedorforaneo.domain.model.DocumentType
import hn.pollorey.vendedorforaneo.domain.model.HonduranBanks
import hn.pollorey.vendedorforaneo.domain.model.InvoiceLineRequest
import hn.pollorey.vendedorforaneo.domain.model.PaymentMethod
import hn.pollorey.vendedorforaneo.domain.model.RouteStatus
import hn.pollorey.vendedorforaneo.domain.model.SyncStatus
import hn.pollorey.vendedorforaneo.domain.model.UnitOfMeasure
import hn.pollorey.vendedorforaneo.printer.PrinterConnectionState
import hn.pollorey.vendedorforaneo.printer.ZebraPrinterManager
import hn.pollorey.vendedorforaneo.ui.customers.CustomerFilterChipsRow
import hn.pollorey.vendedorforaneo.ui.customers.CustomerRegisterDialog
import hn.pollorey.vendedorforaneo.ui.customers.FavoriteStarButton
import hn.pollorey.vendedorforaneo.ui.customers.MisZonasListasDialog
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode

private enum class SaleStep {
    STEP1_CUSTOMER_DOC,
    STEP2_TRUCK_PRODUCTS,
    STEP3_PAYMENT,
    GENERATED_RECEIPT
}

@Composable
fun BillingScreen(
    currentRoute: RouteEntity?,
    routeRepository: RouteOperationsRepository,
    customerRepository: CustomerRepository,
    catalogRepository: CatalogRepository,
    fiscalConfigProvider: FiscalDocumentConfigProvider,
    printerManager: ZebraPrinterManager,
    syncManager: SyncManager,
    connectivityMonitor: ConnectivityMonitor,
    isClockSkewed: Boolean = false,
    onRevalidateClock: () -> Boolean = { isClockSkewed },
    onGoToRouteStart: () -> Unit,
    onGoToPrinterConfig: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val fiscalConfig = remember { fiscalConfigProvider.getConfig() }
    val isOnline by connectivityMonitor.isOnline.collectAsState()
    val printerState by printerManager.connectionState.collectAsState()

    LaunchedEffect(Unit) {
        printerManager.autoConnectFavorite()
    }

    if (currentRoute == null || currentRoute.status != RouteStatus.EN_RUTA) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            EmptyStateCard(
                icon = Icons.Default.PointOfSale,
                title = "Facturación deshabilitada",
                message = when (currentRoute?.status) {
                    RouteStatus.SIN_CARGA, null -> "Debe solicitar productos para su camión, recibir aprobación de Gerencia y confirmación de Bodega antes de facturar."
                    RouteStatus.SOLICITUD_PENDIENTE -> "Su solicitud de productos está pendiente de aprobación por Gerencia."
                    RouteStatus.CARGA_APROBADA -> "Su carga fue aprobada por Gerencia y está en preparación en Bodega."
                    RouteStatus.CHEQUEO_SALIDA_PENDIENTE -> "Bodega aún debe completar el chequeo físico de salida antes de iniciar la ruta."
                    RouteStatus.CARGA_CONFIRMADA -> "La carga está lista para salir. Confirme la recepción e inicie la ruta para habilitar la facturación."
                    RouteStatus.REGRESO_PENDIENTE_SYNC -> "Ya declaró la finalización de esta ruta. La facturación quedó bloqueada mientras se sincroniza el regreso."
                    RouteStatus.REGRESO_PENDIENTE_CHEQUEO -> "La ruta está en regreso pendiente de chequeo físico de Bodega. No se permiten más facturas en esta jornada."
                    RouteStatus.FINALIZADA -> "La jornada actual ya fue cerrada por Bodega."
                    RouteStatus.EN_RUTA -> ""
                },
                actionLabel = "IR A INICIO DE RUTA",
                onAction = onGoToRouteStart
            )
        }
        return
    }

    val loadItems by remember(currentRoute.id) {
        routeRepository.observeLoadItems(currentRoute.id)
    }.collectAsState(initial = emptyList<RouteLoadItemEntity>())
    val availableTruckItems = remember(loadItems) {
        loadItems.filter { it.remainingQuantity > BigDecimal.ZERO }
    }
    val customers by customerRepository.observeAll().collectAsState(initial = emptyList())
    val zoneLists by customerRepository.observeZoneListsWithClientes().collectAsState(initial = emptyList())
    val purchaseTotals by customerRepository.observeCustomerPurchaseTotals().collectAsState(initial = emptyMap())
    val catalogProducts by catalogRepository.observeAllProducts().collectAsState(initial = emptyList())
    val specialPrices by catalogRepository.observeAllSpecialPrices().collectAsState(initial = emptyList())

    val pricingViewModel = remember { BillingPricingViewModel() }
    val manualUnitPrices by pricingViewModel.manualUnitPrices.collectAsState()

    var step by remember { mutableStateOf(SaleStep.STEP1_CUSTOMER_DOC) }

    // Paso 1: Cliente y Tipo de Documento
    var customerSearch by remember { mutableStateOf("") }
    var selectedCustomerFilter by remember { mutableStateOf<CustomerChipFilter>(CustomerChipFilter.All) }
    var isCounterSale by remember { mutableStateOf(true) }
    var selectedCustomer by remember { mutableStateOf<CustomerEntity?>(null) }
    var llevaCai by remember { mutableStateOf(false) }
    var showQuickCustomerDialog by remember { mutableStateOf(false) }
    var showManageListsDialog by remember { mutableStateOf(false) }

    // Paso 2: Productos del Camión + Precio Especial / Descuento Manual + ISV
    val cartQuantities = remember { mutableStateMapOf<Long, BigDecimal>() }
    var editingLoadItem by remember { mutableStateOf<RouteLoadItemEntity?>(null) }
    var editingPriceItem by remember { mutableStateOf<RouteLoadItemEntity?>(null) }
    var taxRatePercent by remember { mutableIntStateOf(0) } // 0, 15, o 18

    // Paso 3: Cobro y Comprobante
    var paymentMethod by remember { mutableStateOf(PaymentMethod.EFECTIVO) }
    var cashReceivedInput by remember { mutableStateOf("") }
    var selectedBank by remember { mutableStateOf(HonduranBanks.options.first()) }
    var paymentReference by remember { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    var generatedInvoiceId by remember { mutableStateOf<Long?>(null) }
    val generatedInvoice by remember(generatedInvoiceId) {
        if (generatedInvoiceId != null) routeRepository.observeInvoiceById(generatedInvoiceId!!) else flowOf(null)
    }.collectAsState(initial = null as InvoiceWithItems?)

    var isPrinting by remember { mutableStateOf(false) }
    var receiptFeedback by remember { mutableStateOf<Pair<String, Boolean>?>(null) }

    val productsByRemoteId = remember(catalogProducts) {
        catalogProducts.mapNotNull { p -> p.remoteId?.let { it to p } }.toMap()
    }
    val productsByCode = remember(catalogProducts) {
        catalogProducts.associateBy { it.code.trim().uppercase() }
    }
    val productsByLocalId = remember(catalogProducts) {
        catalogProducts.associateBy { it.id }
    }
    val specialPricesByKey = remember(specialPrices) {
        specialPrices.associateBy { it.clienteId to it.productoId }
    }

    val loadById = remember(loadItems) { loadItems.associateBy { it.id } }
    val pricingByLoadItemId = remember(
        loadItems,
        selectedCustomer,
        isCounterSale,
        productsByRemoteId,
        productsByCode,
        productsByLocalId,
        specialPricesByKey,
        manualUnitPrices
    ) {
        loadItems.associate { item ->
            item.id to BillingPricingEngine.resolveLinePricing(
                loadItem = item,
                customer = selectedCustomer,
                isCounterSale = isCounterSale,
                productsByRemoteId = productsByRemoteId,
                productsByCode = productsByCode,
                productsByLocalId = productsByLocalId,
                specialPricesByKey = specialPricesByKey,
                manualUnitPriceOverride = manualUnitPrices[item.id]
            )
        }
    }

    val cartLines = remember(cartQuantities.toMap(), loadById) {
        cartQuantities.entries.mapNotNull { (loadId, qty) ->
            val item = loadById[loadId]
            if (item != null && qty > BigDecimal.ZERO) item to qty else null
        }
    }

    val cartTotals = remember(cartLines, pricingByLoadItemId, taxRatePercent) {
        BillingPricingEngine.calculateCartTotals(
            cartLines = cartLines,
            pricingByLoadItemId = pricingByLoadItemId,
            taxRatePercent = taxRatePercent
        )
    }
    val grossSubtotal = cartTotals.grossNormalSubtotal
    val discountAmount = cartTotals.discountTotal
    val netSubtotal = cartTotals.netSubtotal
    val taxAmount = cartTotals.taxAmount
    val totalToCharge = cartTotals.totalToCharge

    val cashReceivedAmount = cashReceivedInput.toBigDecimalOrNull()?.let { Formatters.scaleMoney(it) } ?: BigDecimal.ZERO.setScale(2)
    val changeAmount = Formatters.scaleMoney(cashReceivedAmount.subtract(totalToCharge).coerceAtLeast(BigDecimal.ZERO))

    fun resetSaleFlow() {
        cartQuantities.clear()
        pricingViewModel.reset()
        editingPriceItem = null
        isCounterSale = true
        selectedCustomer = null
        customerSearch = ""
        selectedCustomerFilter = CustomerChipFilter.All
        llevaCai = false
        taxRatePercent = 0
        paymentMethod = PaymentMethod.EFECTIVO
        cashReceivedInput = ""
        selectedBank = HonduranBanks.options.first()
        paymentReference = ""
        errorMessage = null
        receiptFeedback = null
        generatedInvoiceId = null
        step = SaleStep.STEP1_CUSTOMER_DOC
    }

    val isCreditAuthorized = !isCounterSale && selectedCustomer != null && selectedCustomer!!.creditoAutorizado

    LaunchedEffect(isCreditAuthorized) {
        if (!isCreditAuthorized && paymentMethod == PaymentMethod.CREDITO) {
            paymentMethod = PaymentMethod.EFECTIVO
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (step != SaleStep.GENERATED_RECEIPT) {
            SaleStepIndicator(currentStep = step)
            if (isClockSkewed) {
                Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                    NoticeBanner(
                        text = ServerTimeValidator.CLOCK_SKEW_MESSAGE,
                        isError = true
                    )
                }
            }
        }

        when (step) {
            SaleStep.STEP1_CUSTOMER_DOC -> {
                val availableZones = remember(customers) {
                    customers.map { it.zone.trim() }
                        .filter { it.isNotEmpty() }
                        .distinct()
                        .sorted()
                }
                val listCustomerIdsByListId = remember(zoneLists) {
                    zoneLists.associate { it.lista.id to it.clientes.map { c -> c.id }.toSet() }
                }
                val favoritesCount = remember(customers) { customers.count { it.isFavorito } }
                val filteredCustomers = remember(
                    customers,
                    customerSearch,
                    selectedCustomerFilter,
                    listCustomerIdsByListId,
                    purchaseTotals
                ) {
                    CustomerOrganization.filterAndSort(
                        customers = customers,
                        query = customerSearch,
                        filter = selectedCustomerFilter,
                        listCustomerIdsByListId = listCustomerIdsByListId,
                        purchaseTotalsByCustomerId = purchaseTotals
                    )
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        SectionCard(
                            title = "Paso 1 — Cliente y Tipo de Documento",
                            subtitle = "Seleccione el cliente y si lleva Comprobante Interno o Factura Fiscal (CAI)."
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (!isCounterSale || selectedCustomer != null) {
                                        pricingViewModel.onCustomerChanged()
                                    }
                                    isCounterSale = true
                                    selectedCustomer = null
                                    errorMessage = null
                                },
                                modifier = Modifier.fillMaxWidth(),
                                border = BorderStroke(
                                    if (isCounterSale) 2.dp else 1.dp,
                                    if (isCounterSale) PolloReyColors.SuccessGreen else PolloReyColors.BorderSubtle
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (isCounterSale) PolloReyColors.SuccessGreen.copy(alpha = 0.1f) else Color.Transparent
                                )
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PolloReyColors.SuccessGreen)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "Consumidor Final — Contado (RTN 00000000000000)",
                                    fontWeight = FontWeight.Bold,
                                    color = PolloReyColors.TextPrimary
                                )
                            }

                            Spacer(Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = customerSearch,
                                    onValueChange = { customerSearch = it },
                                    label = { Text("Buscar por nombre, código o RTN") },
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { showQuickCustomerDialog = true }) {
                                    Icon(
                                        Icons.Default.PersonAdd,
                                        contentDescription = "Nuevo cliente",
                                        tint = PolloReyColors.CrimsonPrimary
                                    )
                                }
                            }

                            Spacer(Modifier.height(8.dp))

                            CustomerFilterChipsRow(
                                selectedFilter = selectedCustomerFilter,
                                onSelectFilter = { selectedCustomerFilter = it },
                                favoritesCount = favoritesCount,
                                zoneLists = zoneLists,
                                availableZones = availableZones,
                                onOpenManageLists = { showManageListsDialog = true }
                            )
                        }
                    }

                    item {
                        SectionCard(title = "Tipo de Documento") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = !llevaCai,
                                    onClick = { llevaCai = false },
                                    label = { Text("Comprobante Interno") },
                                    modifier = Modifier.weight(1f)
                                )
                                FilterChip(
                                    selected = llevaCai,
                                    onClick = { llevaCai = true },
                                    label = { Text("Factura Fiscal (CAI)") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (llevaCai) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "CAI: ${fiscalConfig.cai}\nRango ruta: ${fiscalConfig.authorizedRange} • Límite: ${fiscalConfig.emissionLimitDate}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PolloReyColors.TextSecondary
                                )
                                if (!isOnline) {
                                    Spacer(Modifier.height(4.dp))
                                    NoticeBanner(
                                        text = "Sin conexión: la Factura Fiscal (CAI) requiere internet para asignar correlativo. Use Comprobante Interno offline.",
                                        isError = true
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Clientes (${filteredCustomers.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = PolloReyColors.TextSecondary
                        )
                    }

                    items(filteredCustomers, key = { it.id }) { customer ->
                        val isSelected = !isCounterSale && selectedCustomer?.id == customer.id
                        val hasCxcDebt = customer.cxcBalance > BigDecimal.ZERO
                        val creditBlocked = !customer.creditoAutorizado

                        Card(
                            onClick = {
                                if (isCounterSale || selectedCustomer?.id != customer.id) {
                                    pricingViewModel.onCustomerChanged()
                                }
                                isCounterSale = false
                                selectedCustomer = customer
                                errorMessage = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) PolloReyColors.CrimsonPrimary.copy(alpha = 0.08f) else PolloReyColors.CardWhite
                            ),
                            border = BorderStroke(
                                if (isSelected) 2.dp else 1.dp,
                                if (isSelected) PolloReyColors.CrimsonPrimary else PolloReyColors.BorderSubtle
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = customer.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (customer.remoteCode.isNotBlank()) {
                                        Text(
                                            text = customer.remoteCode,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = PolloReyColors.TextSecondary
                                        )
                                    }
                                    FavoriteStarButton(
                                        isFavorite = customer.isFavorito,
                                        onClick = {
                                            scope.launch {
                                                val res = customerRepository.toggleFavorite(customer)
                                                res.onSuccess { (updated, _) ->
                                                    if (updated.favoritoSyncPending) {
                                                        SyncWorkScheduler.enqueueImmediateSync(context)
                                                    }
                                                }
                                            }
                                        },
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                                if (customer.identityOrRtn.isNotBlank() || customer.phone.isNotBlank()) {
                                    Text(
                                        text = buildString {
                                            if (customer.identityOrRtn.isNotBlank()) append("RTN: ${customer.identityOrRtn}")
                                            if (customer.phone.isNotBlank()) {
                                                if (isNotEmpty()) append(" • ")
                                                append("Tel: ${customer.phone}")
                                            }
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PolloReyColors.TextSecondary
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (hasCxcDebt) {
                                        CustomerBadge(
                                            text = "Saldo CxC: ${Formatters.money(customer.cxcBalance)}",
                                            bg = PolloReyColors.ErrorRed.copy(alpha = 0.14f),
                                            fg = PolloReyColors.ErrorRed
                                        )
                                    }
                                    if (creditBlocked) {
                                        CustomerBadge(
                                            text = "Solo Contado (Crédito bloqueado)",
                                            bg = PolloReyColors.WarningAmber.copy(alpha = 0.16f),
                                            fg = PolloReyColors.AmberDark
                                        )
                                    } else {
                                        CustomerBadge(
                                            text = "Límite: ${Formatters.money(customer.creditLimit)}",
                                            bg = PolloReyColors.SuccessGreen.copy(alpha = 0.14f),
                                            fg = PolloReyColors.SuccessGreen
                                        )
                                    }
                                    if (customer.discountPercent > BigDecimal.ZERO) {
                                        CustomerBadge(
                                            text = "Desc. ${customer.discountPercent.stripTrailingZeros().toPlainString()}%",
                                            bg = PolloReyColors.InfoBlue.copy(alpha = 0.14f),
                                            fg = PolloReyColors.InfoBlue
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Surface(
                    color = PolloReyColors.CardWhite,
                    shadowElevation = 6.dp
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        val customerSummary = if (isCounterSale) {
                            "Consumidor Final — Contado (RTN 00000000000000)"
                        } else {
                            selectedCustomer?.name ?: "Ningún cliente seleccionado"
                        }
                        Text(
                            text = "Cliente: $customerSummary • ${if (llevaCai) "Factura CAI" else "Comprobante Interno"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = PolloReyColors.TextSecondary
                        )
                        Spacer(Modifier.height(8.dp))
                        PrimaryActionButton(
                            text = "SIGUIENTE: PRODUCTOS DEL CAMIÓN",
                            icon = Icons.AutoMirrored.Filled.ArrowForward,
                            enabled = (isCounterSale || selectedCustomer != null) && (!llevaCai || isOnline),
                            onClick = {
                                errorMessage = null
                                step = SaleStep.STEP2_TRUCK_PRODUCTS
                            }
                        )
                    }
                }
            }

            SaleStep.STEP2_TRUCK_PRODUCTS -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        val specialPriceItemsCount = remember(availableTruckItems, pricingByLoadItemId) {
                            availableTruckItems.count { pricingByLoadItemId[it.id]?.specialPrice != null }
                        }
                        SectionCard(
                            title = "Paso 2 — Productos del Camión",
                            subtitle = "Solo se muestran artículos con existencia física en este vehículo."
                        ) {
                            if (specialPriceItemsCount > 0) {
                                NoticeBanner(
                                    text = "Este cliente tiene precio especial en $specialPriceItemsCount producto(s) del camión. Se carga automáticamente y puede ajustarse respetando el mínimo.",
                                    isError = false
                                )
                            }
                        }
                    }

                    if (availableTruckItems.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Default.PointOfSale,
                                title = "Sin stock disponible en el camión",
                                message = "No quedan unidades o libras disponibles para vender en esta carga."
                            )
                        }
                    } else {
                        items(availableTruckItems, key = { it.id }) { item ->
                            val currentQty = cartQuantities[item.id] ?: BigDecimal.ZERO
                            val stepDelta = if (item.unitSnapshot == UnitOfMeasure.LIBRA) BigDecimal("1.000") else BigDecimal.ONE
                            val pricing = pricingByLoadItemId[item.id] ?: BillingPricingEngine.resolveLinePricing(
                                loadItem = item,
                                customer = selectedCustomer,
                                isCounterSale = isCounterSale,
                                productsByRemoteId = productsByRemoteId,
                                productsByCode = productsByCode,
                                productsByLocalId = productsByLocalId,
                                specialPricesByKey = specialPricesByKey,
                                manualUnitPriceOverride = manualUnitPrices[item.id]
                            )

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (currentQty > BigDecimal.ZERO) PolloReyColors.SuccessGreen.copy(alpha = 0.06f) else PolloReyColors.CardWhite
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (currentQty > BigDecimal.ZERO) PolloReyColors.SuccessGreen else PolloReyColors.BorderSubtle
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${item.productCodeSnapshot} • ${item.productNameSnapshot}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = buildString {
                                                    append("Disp: ${Formatters.quantity(item.remainingQuantity, item.unitSnapshot)}")
                                                    if (item.lotCode.isNotBlank()) append(" • Lote: ${item.lotCode}")
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = PolloReyColors.InfoBlue,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = "${Formatters.money(pricing.appliedPrice)} / ${item.unitSnapshot.shortLabel}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = PolloReyColors.CrimsonPrimary
                                                )
                                                if (pricing.isSpecialPriceActive) {
                                                    CustomerBadge(
                                                        text = "Precio especial",
                                                        bg = PolloReyColors.InfoBlue.copy(alpha = 0.14f),
                                                        fg = PolloReyColors.InfoBlue
                                                    )
                                                } else if (pricing.isManuallyAdjusted) {
                                                    CustomerBadge(
                                                        text = "Precio ajustado",
                                                        bg = PolloReyColors.WarningAmber.copy(alpha = 0.18f),
                                                        fg = PolloReyColors.AmberDark
                                                    )
                                                }
                                            }
                                            Text(
                                                text = buildString {
                                                    append("Normal: ${Formatters.money(pricing.normalPrice)}")
                                                    if (pricing.minPrice > BigDecimal.ZERO) {
                                                        append(" • Mín: ${Formatters.money(pricing.minPrice)}")
                                                    }
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = PolloReyColors.TextSecondary
                                            )
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                enabled = currentQty > BigDecimal.ZERO,
                                                onClick = {
                                                    val next = currentQty.subtract(stepDelta)
                                                    if (next <= BigDecimal.ZERO) cartQuantities.remove(item.id)
                                                    else cartQuantities[item.id] = Formatters.scaleQuantity(next)
                                                }
                                            ) {
                                                Icon(Icons.Default.Remove, contentDescription = "Restar")
                                            }
                                            TextButton(onClick = { editingLoadItem = item }) {
                                                Text(
                                                    text = Formatters.quantityNumber(currentQty),
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            IconButton(
                                                enabled = currentQty < item.remainingQuantity,
                                                onClick = {
                                                    val next = currentQty.add(stepDelta).coerceAtMost(item.remainingQuantity)
                                                    cartQuantities[item.id] = Formatters.scaleQuantity(next)
                                                }
                                            ) {
                                                Icon(Icons.Default.Add, contentDescription = "Sumar")
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        TextButton(
                                            onClick = { editingPriceItem = item },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Edit,
                                                contentDescription = "Editar precio",
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = if (pricing.isManuallyAdjusted) "Cambiar precio / desc." else "Editar precio / desc.",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        if (currentQty > BigDecimal.ZERO) {
                                            val lineSub = Formatters.scaleMoney(currentQty.multiply(pricing.appliedPrice))
                                            Text(
                                                text = "Subt: ${Formatters.money(lineSub)}",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = PolloReyColors.TextPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        SectionCard(title = "Impuesto ISV y Resumen") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(0, 15, 18).forEach { rate ->
                                    FilterChip(
                                        selected = taxRatePercent == rate,
                                        onClick = { taxRatePercent = rate },
                                        label = { Text("ISV $rate%") },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            if (discountAmount > BigDecimal.ZERO) {
                                SummaryRow("Subtotal precio normal:", Formatters.money(grossSubtotal))
                                SummaryRow(
                                    "Descuento / Ahorro:",
                                    "-${Formatters.money(discountAmount)}",
                                    valueColor = PolloReyColors.SuccessGreen
                                )
                            }
                            SummaryRow("Subtotal neto:", Formatters.money(netSubtotal))
                            SummaryRow("ISV ($taxRatePercent%):", Formatters.money(taxAmount))
                            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                            SummaryRow(
                                "TOTAL A COBRAR:",
                                Formatters.money(totalToCharge),
                                bold = true,
                                valueColor = PolloReyColors.CrimsonPrimary
                            )
                        }
                    }
                }

                Surface(
                    color = PolloReyColors.CardWhite,
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { step = SaleStep.STEP1_CUSTOMER_DOC },
                            modifier = Modifier.weight(0.42f)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Cliente")
                        }
                        Button(
                            enabled = cartLines.isNotEmpty(),
                            onClick = {
                                errorMessage = null
                                step = SaleStep.STEP3_PAYMENT
                            },
                            modifier = Modifier.weight(0.58f)
                        ) {
                            Text("Cobrar ${Formatters.money(totalToCharge)}")
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                        }
                    }
                }
            }

            SaleStep.STEP3_PAYMENT -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionCard(
                            title = "Paso 3 — Cobro y Comprobante",
                            subtitle = "Total a cobrar: ${Formatters.money(totalToCharge)}"
                        ) {
                            if (!isCounterSale && selectedCustomer != null && !selectedCustomer!!.creditoAutorizado) {
                                NoticeBanner(
                                    text = "Crédito no autorizado por Gerencia",
                                    isError = false
                                )
                                Spacer(Modifier.height(8.dp))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = paymentMethod == PaymentMethod.EFECTIVO,
                                    onClick = { paymentMethod = PaymentMethod.EFECTIVO },
                                    leadingIcon = { Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                    label = { Text("Efectivo") },
                                    modifier = Modifier.weight(1f)
                                )
                                FilterChip(
                                    selected = paymentMethod == PaymentMethod.TRANSFERENCIA,
                                    onClick = { paymentMethod = PaymentMethod.TRANSFERENCIA },
                                    leadingIcon = { Icon(Icons.Default.AccountBalance, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                    label = { Text("Transfer.") },
                                    modifier = Modifier.weight(1f)
                                )
                                FilterChip(
                                    selected = paymentMethod == PaymentMethod.CREDITO,
                                    enabled = isCreditAuthorized,
                                    onClick = { paymentMethod = PaymentMethod.CREDITO },
                                    leadingIcon = { Icon(Icons.Default.CreditCard, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                    label = { Text("Crédito") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    if (paymentMethod == PaymentMethod.EFECTIVO) {
                        item {
                            SectionCard(title = "Billetes Rápidos y Vuelto") {
                                Text(
                                    "Toque para sumar billetes entregados por el cliente:",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PolloReyColors.TextSecondary
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(500, 200, 100, 50, 20).forEach { denom ->
                                        OutlinedButton(
                                            onClick = {
                                                val next = cashReceivedAmount.add(BigDecimal(denom))
                                                cashReceivedInput = Formatters.apiDecimal2(next)
                                            },
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("L$denom", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { cashReceivedInput = Formatters.apiDecimal2(totalToCharge) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Exacto (${Formatters.money(totalToCharge)})")
                                    }
                                    IconButton(onClick = { cashReceivedInput = "" }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Limpiar")
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = cashReceivedInput,
                                    onValueChange = { cashReceivedInput = it },
                                    label = { Text("Efectivo recibido (L)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(12.dp))

                                val isEnough = cashReceivedAmount >= totalToCharge
                                Surface(
                                    color = if (isEnough) PolloReyColors.SuccessGreen.copy(alpha = 0.12f) else PolloReyColors.ErrorRed.copy(alpha = 0.10f),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(
                                        1.5.dp,
                                        if (isEnough) PolloReyColors.SuccessGreen else PolloReyColors.ErrorRed
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = if (isEnough) "CAMBIO / VUELTO A ENTREGAR" else "MONTO INSUFICIENTE",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isEnough) PolloReyColors.SuccessGreen else PolloReyColors.ErrorRed
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = if (isEnough) Formatters.money(changeAmount) else "Faltan ${Formatters.money(totalToCharge.subtract(cashReceivedAmount))}",
                                            style = MaterialTheme.typography.headlineLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isEnough) PolloReyColors.SuccessGreen else PolloReyColors.ErrorRed
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        item {
                            SectionCard(title = "Datos de Transferencia / Voucher Bancario") {
                                Text(
                                    "Seleccione el banco:",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PolloReyColors.TextSecondary
                                )
                                Spacer(Modifier.height(6.dp))
                                HonduranBanks.options.chunked(2).forEach { rowBanks ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        rowBanks.forEach { bank ->
                                            FilterChip(
                                                selected = selectedBank == bank,
                                                onClick = { selectedBank = bank },
                                                label = { Text(bank, maxLines = 1) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = paymentReference,
                                    onValueChange = { paymentReference = it },
                                    label = { Text("Número de referencia / voucher *") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    if (errorMessage != null) {
                        item {
                            NoticeBanner(text = errorMessage!!, isError = true)
                        }
                    }
                }

                Surface(
                    color = PolloReyColors.CardWhite,
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            enabled = !isSubmitting,
                            onClick = { step = SaleStep.STEP2_TRUCK_PRODUCTS },
                            modifier = Modifier.weight(0.35f)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Atrás")
                        }
                        PrimaryActionButton(
                            text = if (isSubmitting) "EMITIENDO..." else "CONFIRMAR VENTA",
                            enabled = !isSubmitting && !isClockSkewed,
                            onClick = {
                                if (onRevalidateClock() || isClockSkewed) {
                                    errorMessage = ServerTimeValidator.CLOCK_SKEW_MESSAGE
                                    return@PrimaryActionButton
                                }
                                if (paymentMethod == PaymentMethod.CREDITO && !isCreditAuthorized) {
                                    errorMessage = "Crédito no autorizado por Gerencia"
                                    return@PrimaryActionButton
                                }
                                if (paymentMethod == PaymentMethod.EFECTIVO && cashReceivedAmount > BigDecimal.ZERO && cashReceivedAmount < totalToCharge) {
                                    errorMessage = "El efectivo recibido es menor al total a cobrar."
                                    return@PrimaryActionButton
                                }
                                if (paymentMethod == PaymentMethod.TRANSFERENCIA && paymentReference.isBlank()) {
                                    errorMessage = "Ingrese el número de referencia o voucher bancario."
                                    return@PrimaryActionButton
                                }
                                val priceFloorError = pricingViewModel.validateCartBeforeCheckout(cartLines, pricingByLoadItemId)
                                if (priceFloorError != null) {
                                    errorMessage = priceFloorError
                                    return@PrimaryActionButton
                                }
                                scope.launch {
                                    isSubmitting = true
                                    errorMessage = null
                                    try {
                                        val effectiveCash = if (paymentMethod == PaymentMethod.EFECTIVO) {
                                            if (cashReceivedAmount > BigDecimal.ZERO) cashReceivedAmount else totalToCharge
                                        } else BigDecimal.ZERO
                                        val effectiveChange = if (paymentMethod == PaymentMethod.EFECTIVO) {
                                            Formatters.scaleMoney(effectiveCash.subtract(totalToCharge).coerceAtLeast(BigDecimal.ZERO))
                                        } else BigDecimal.ZERO

                                        val req = CreateInvoiceRequest(
                                            routeId = currentRoute.id,
                                            customerId = if (isCounterSale) null else selectedCustomer?.id,
                                            remoteCustomerId = if (isCounterSale) null else selectedCustomer?.remoteId,
                                            customerMobileUuid = if (isCounterSale) "" else selectedCustomer?.mobileUuid.orEmpty(),
                                            customerName = if (isCounterSale) "CONSUMIDOR FINAL — CONTADO" else selectedCustomer?.name.orEmpty(),
                                            customerRtn = if (isCounterSale) "00000000000000" else selectedCustomer?.identityOrRtn.orEmpty(),
                                            isCounterSale = isCounterSale,
                                            llevaCai = llevaCai,
                                            documentType = if (llevaCai) DocumentType.FACTURA_CAI_DEMO else DocumentType.COMPROBANTE_INTERNO,
                                            paymentMethod = paymentMethod,
                                            paymentReference = if (paymentMethod == PaymentMethod.TRANSFERENCIA) paymentReference.trim() else "",
                                            bankName = if (paymentMethod == PaymentMethod.TRANSFERENCIA) selectedBank else "",
                                            discountPercent = BigDecimal.ZERO,
                                            taxRatePercent = taxRatePercent,
                                            cashReceived = effectiveCash,
                                            changeGiven = effectiveChange,
                                            items = cartLines.map { (loadItem, qty) ->
                                                val pricing = pricingByLoadItemId[loadItem.id]
                                                InvoiceLineRequest(
                                                    loadItemId = loadItem.id,
                                                    productId = loadItem.productId,
                                                    quantity = qty,
                                                    appliedUnitPrice = pricing?.appliedPrice ?: loadItem.unitPriceSnapshot,
                                                    baseUnitPrice = pricing?.normalPrice ?: loadItem.unitPriceSnapshot,
                                                    minUnitPrice = pricing?.minPrice ?: loadItem.minPriceSnapshot,
                                                    isSpecialPrice = pricing?.isSpecialPriceActive ?: false
                                                )
                                            }
                                        )
                                        val res = routeRepository.createInvoiceAtomic(req)
                                        if (res.isSuccess) {
                                            val created = res.getOrThrow()
                                            generatedInvoiceId = created.invoice.id
                                            step = SaleStep.GENERATED_RECEIPT
                                            if (!created.invoice.llevaCai && isOnline) {
                                                SyncWorkScheduler.enqueueImmediateSync(context)
                                                launch { syncManager.syncPendingOperations(includeCatalogRefresh = false) }
                                            }
                                        } else {
                                            errorMessage = res.exceptionOrNull()?.message ?: "No se pudo emitir la venta."
                                        }
                                    } catch (_: Throwable) {
                                        errorMessage = "No se pudo emitir la venta. Intente de nuevo."
                                    } finally {
                                        isSubmitting = false
                                    }
                                }
                            },
                            modifier = Modifier.weight(0.65f)
                        )
                    }
                }
            }

            SaleStep.GENERATED_RECEIPT -> {
                val doc = generatedInvoice
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (doc != null) {
                        val inv = doc.invoice
                        item {
                            val syncBannerText = when (inv.syncStatus) {
                                SyncStatus.SYNCED -> "Venta registrada y sincronizada (${inv.remoteInvoiceCode})."
                                SyncStatus.SYNCING -> "Venta guardada localmente. Sincronizando..."
                                SyncStatus.CONFLICT -> "Venta guardada con conflicto en servidor. Revise Historial."
                                SyncStatus.ERROR -> "Venta guardada localmente. Error al sincronizar."
                                else -> "Venta guardada localmente (se sincronizará automáticamente al recuperar conexión)."
                            }
                            NoticeBanner(
                                text = syncBannerText,
                                isError = inv.syncStatus == SyncStatus.ERROR || inv.syncStatus == SyncStatus.CONFLICT
                            )
                        }

                        item {
                            SectionCard(
                                title = if (inv.llevaCai) "Factura Fiscal CAI" else "Comprobante Interno Emitido",
                                subtitle = "No. ${inv.remoteInvoiceCode.ifBlank { inv.documentNumber }} • ${Formatters.formatDateTime(inv.issuedAt)}"
                            ) {
                                Text("Cliente: ${inv.customerNameSnapshot}", fontWeight = FontWeight.SemiBold)
                                if (inv.customerRtnSnapshot.isNotBlank()) {
                                    Text("RTN: ${inv.customerRtnSnapshot}", style = MaterialTheme.typography.bodySmall, color = PolloReyColors.TextSecondary)
                                }
                                Text(
                                    text = buildString {
                                        append("Pago: ${inv.paymentMethod.displayName}")
                                        if (inv.bankName.isNotBlank()) append(" (${inv.bankName})")
                                        if (inv.paymentReference.isNotBlank()) append(" • Ref: ${inv.paymentReference}")
                                    },
                                    style = MaterialTheme.typography.bodySmall
                                )
                                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                                doc.items.forEach { line ->
                                    val origLine = if (line.basePrice > BigDecimal.ZERO) {
                                        Formatters.scaleMoney(line.quantity.multiply(line.basePrice))
                                    } else {
                                        Formatters.scaleMoney(line.lineSubtotal.add(line.discount))
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${line.productCode} ${line.productName}", fontWeight = FontWeight.Medium)
                                            Text(
                                                "${Formatters.quantity(line.quantity, line.unitOfMeasure)} x ${Formatters.money(line.unitPrice)}" +
                                                    if (line.isSpecialPrice) " • Precio especial" else "",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = PolloReyColors.TextSecondary
                                            )
                                            if (line.discount > BigDecimal.ZERO) {
                                                Text(
                                                    "Precio normal: ${Formatters.money(origLine)} • Ahorro: -${Formatters.money(line.discount)}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = PolloReyColors.SuccessGreen
                                                )
                                            }
                                        }
                                        Text(
                                            Formatters.money(line.lineSubtotal),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                                if (inv.discountTotal > BigDecimal.ZERO) {
                                    val origTotal = Formatters.scaleMoney(inv.subtotal.add(inv.discountTotal))
                                    SummaryRow("Subtotal original:", Formatters.money(origTotal))
                                    SummaryRow("Descuento:", "-${Formatters.money(inv.discountTotal)}", valueColor = PolloReyColors.SuccessGreen)
                                }
                                SummaryRow("Subtotal neto:", Formatters.money(inv.subtotal))
                                SummaryRow("ISV (${inv.taxRatePercent}%):", Formatters.money(inv.taxAmount))
                                SummaryRow("TOTAL:", Formatters.money(inv.total), bold = true, valueColor = PolloReyColors.CrimsonPrimary)
                                if (inv.paymentMethod == PaymentMethod.EFECTIVO && inv.cashReceived > BigDecimal.ZERO) {
                                    Spacer(Modifier.height(4.dp))
                                    SummaryRow("Efectivo recibido:", Formatters.money(inv.cashReceived))
                                    SummaryRow("Cambio / Vuelto:", Formatters.money(inv.changeGiven), bold = true, valueColor = PolloReyColors.SuccessGreen)
                                }
                            }
                        }

                        if (receiptFeedback != null) {
                            item {
                                NoticeBanner(text = receiptFeedback!!.first, isError = receiptFeedback!!.second)
                            }
                        }

                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                PrimaryActionButton(
                                    text = "COMPARTIR POR WHATSAPP / PDF",
                                    icon = Icons.Default.Share,
                                    onClick = {
                                        val res = ReceiptPdfGenerator.generateAndSharePdf(context, doc, fiscalConfig)
                                        if (res.isFailure) {
                                            receiptFeedback = (res.exceptionOrNull()?.message ?: "No se pudo generar el PDF.") to true
                                        }
                                    }
                                )
                                SecondaryActionButton(
                                    text = if (isPrinting) "IMPRIMIENDO..." else "IMPRIMIR EN TÉRMICA BLUETOOTH",
                                    icon = Icons.Default.Print,
                                    enabled = !isPrinting,
                                    onClick = {
                                        scope.launch {
                                            isPrinting = true
                                            receiptFeedback = null
                                            try {
                                                val res = if (printerState is PrinterConnectionState.Connected) {
                                                    printerManager.printInvoice(doc, isReprint = false)
                                                        .map { "Comprobante impreso en Zebra ZQ320." }
                                                } else {
                                                    printerManager.printEscPosReceipt(doc, isReprint = false)
                                                }
                                                receiptFeedback = if (res.isSuccess) {
                                                    (res.getOrNull() ?: "Impresión completada.") to false
                                                } else {
                                                    (res.exceptionOrNull()?.message ?: "No se pudo imprimir. Puede reintentar o compartir por WhatsApp/PDF.") to true
                                                }
                                            } catch (_: Throwable) {
                                                receiptFeedback = "No se pudo imprimir. Puede reintentar o compartir por WhatsApp/PDF." to true
                                            } finally {
                                                isPrinting = false
                                            }
                                        }
                                    }
                                )
                                OutlinedButton(
                                    onClick = onGoToPrinterConfig,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Configurar impresora Bluetooth")
                                }
                                PrimaryActionButton(
                                    text = "NUEVA VENTA EN RUTA",
                                    onClick = { resetSaleFlow() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (editingLoadItem != null) {
        val target = editingLoadItem!!
        var qtyInput by remember(target.id) {
            mutableStateOf(Formatters.quantityNumber(cartQuantities[target.id] ?: BigDecimal.ZERO))
        }
        var qtyError by remember(target.id) { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { editingLoadItem = null },
            title = { Text(target.productNameSnapshot) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Disponible en camión: ${Formatters.quantity(target.remainingQuantity, target.unitSnapshot)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = PolloReyColors.InfoBlue
                    )
                    OutlinedTextField(
                        value = qtyInput,
                        onValueChange = {
                            qtyInput = it
                            qtyError = null
                        },
                        label = { Text("Cantidad (${target.unitSnapshot.shortLabel})") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = if (target.unitSnapshot.allowsDecimals) KeyboardType.Decimal else KeyboardType.Number
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (qtyError != null) {
                        Text(qtyError!!, color = PolloReyColors.ErrorRed, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = qtyInput.trim().toBigDecimalOrNull()
                        if (parsed == null || parsed < BigDecimal.ZERO) {
                            qtyError = "Ingrese una cantidad válida."
                            return@Button
                        }
                        if (!target.unitSnapshot.allowsDecimals && parsed.stripTrailingZeros().scale() > 0) {
                            qtyError = "Este producto requiere cantidad entera."
                            return@Button
                        }
                        if (parsed > target.remainingQuantity) {
                            qtyError = "No puede superar el stock del camión (${Formatters.quantity(target.remainingQuantity, target.unitSnapshot)})."
                            return@Button
                        }
                        if (parsed == BigDecimal.ZERO) {
                            cartQuantities.remove(target.id)
                        } else {
                            cartQuantities[target.id] = Formatters.scaleQuantity(parsed)
                        }
                        editingLoadItem = null
                    }
                ) { Text("Aplicar") }
            },
            dismissButton = {
                TextButton(onClick = { editingLoadItem = null }) { Text("Cancelar") }
            }
        )
    }

    if (editingPriceItem != null) {
        val target = editingPriceItem!!
        val pricing = pricingByLoadItemId[target.id] ?: BillingPricingEngine.resolveLinePricing(
            loadItem = target,
            customer = selectedCustomer,
            isCounterSale = isCounterSale,
            productsByRemoteId = productsByRemoteId,
            productsByCode = productsByCode,
            productsByLocalId = productsByLocalId,
            specialPricesByKey = specialPricesByKey,
            manualUnitPriceOverride = manualUnitPrices[target.id]
        )
        EditLinePriceDialog(
            productName = "${target.productCodeSnapshot} • ${target.productNameSnapshot}",
            unitLabel = target.unitSnapshot.shortLabel,
            pricing = pricing,
            onApplyUnitPrice = { candidatePrice ->
                pricingViewModel.applyManualUnitPrice(
                    loadItemId = target.id,
                    candidatePrice = candidatePrice,
                    minPrice = pricing.minPrice
                )
            },
            onApplyDiscount = { discountPerUnit ->
                pricingViewModel.applyManualDiscount(
                    loadItemId = target.id,
                    referencePrice = pricing.initialPrice,
                    discountPerUnit = discountPerUnit,
                    minPrice = pricing.minPrice
                )
            },
            onResetPrice = {
                pricingViewModel.clearManualPrice(target.id)
                editingPriceItem = null
            },
            onDismiss = {
                pricingViewModel.clearError()
                editingPriceItem = null
            }
        )
    }

    if (showQuickCustomerDialog) {
        CustomerRegisterDialog(
            onDismiss = { showQuickCustomerDialog = false },
            onSave = { name, phone, zone, route, address ->
                scope.launch {
                    val res = customerRepository.registerCustomer(name, phone, zone, route, address)
                    if (res.isSuccess) {
                        val created = res.getOrThrow().first
                        pricingViewModel.onCustomerChanged()
                        isCounterSale = false
                        selectedCustomer = created
                        showQuickCustomerDialog = false
                    } else {
                        errorMessage = res.exceptionOrNull()?.message
                        showQuickCustomerDialog = false
                    }
                }
            }
        )
    }

    if (showManageListsDialog) {
        MisZonasListasDialog(
            zoneLists = zoneLists,
            allCustomers = customers,
            onDismiss = { showManageListsDialog = false },
            onCreateList = { nombre, zonaCodigo, desc, initialIds ->
                scope.launch {
                    val res = customerRepository.createZoneList(nombre, zonaCodigo, desc, initialIds)
                    res.onSuccess { (saved, _) ->
                        if (saved.syncStatus != SyncStatus.SYNCED) {
                            SyncWorkScheduler.enqueueImmediateSync(context)
                        }
                    }.onFailure { err ->
                        errorMessage = err.message
                    }
                }
            },
            onUpdateList = { list, nombre, zonaCodigo, desc ->
                scope.launch {
                    val res = customerRepository.updateZoneList(list, nombre, zonaCodigo, desc)
                    res.onSuccess { (saved, _) ->
                        if (saved.syncStatus != SyncStatus.SYNCED) {
                            SyncWorkScheduler.enqueueImmediateSync(context)
                        }
                    }.onFailure { err ->
                        errorMessage = err.message
                    }
                }
            },
            onReplaceListCustomers = { listaId, customerIds ->
                scope.launch {
                    customerRepository.replaceCustomersInZoneList(listaId, customerIds).onSuccess {
                        SyncWorkScheduler.enqueueImmediateSync(context)
                    }
                }
            },
            onDeleteList = { list ->
                scope.launch {
                    customerRepository.deleteZoneList(list).onSuccess {
                        if (selectedCustomerFilter is CustomerChipFilter.ZoneList &&
                            (selectedCustomerFilter as CustomerChipFilter.ZoneList).listId == list.id
                        ) {
                            selectedCustomerFilter = CustomerChipFilter.All
                        }
                        SyncWorkScheduler.enqueueImmediateSync(context)
                    }
                }
            }
        )
    }
}

@Composable
private fun EditLinePriceDialog(
    productName: String,
    unitLabel: String,
    pricing: ResolvedLinePricing,
    onApplyUnitPrice: (BigDecimal) -> PriceValidationResult,
    onApplyDiscount: (BigDecimal) -> PriceValidationResult,
    onResetPrice: () -> Unit,
    onDismiss: () -> Unit
) {
    var useDiscountMode by remember(pricing.loadItemId) { mutableStateOf(false) }
    var unitPriceInput by remember(pricing.loadItemId, pricing.appliedPrice) {
        mutableStateOf(Formatters.apiDecimal2(pricing.appliedPrice))
    }
    var discountInput by remember(pricing.loadItemId, pricing.appliedPrice, pricing.initialPrice) {
        val currentDisc = pricing.initialPrice.subtract(pricing.appliedPrice).coerceAtLeast(BigDecimal.ZERO)
        mutableStateOf(if (currentDisc > BigDecimal.ZERO) Formatters.apiDecimal2(currentDisc) else "")
    }
    var submitError by remember(pricing.loadItemId) { mutableStateOf<String?>(null) }

    val liveValidation: PriceValidationResult? = remember(useDiscountMode, unitPriceInput, discountInput, pricing) {
        if (!useDiscountMode) {
            val parsed = Formatters.parseDecimal(unitPriceInput)
            if (parsed == null) null
            else BillingPricingEngine.validateUnitPrice(parsed, pricing.minPrice)
        } else {
            val parsed = if (discountInput.isBlank()) BigDecimal.ZERO else Formatters.parseDecimal(discountInput)
            if (parsed == null) null
            else BillingPricingEngine.validateManualDiscount(pricing.initialPrice, parsed, pricing.minPrice)
        }
    }

    val liveError = (liveValidation as? PriceValidationResult.Invalid)?.errorMessage ?: submitError
    val previewPrice = (liveValidation as? PriceValidationResult.Valid)?.validatedPrice
    val canConfirm = liveValidation is PriceValidationResult.Valid

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar precio / descuento", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = productName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Surface(
                    color = PolloReyColors.SurfaceBackground,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Precio normal: ${Formatters.money(pricing.normalPrice)} / $unitLabel",
                            style = MaterialTheme.typography.bodySmall,
                            color = PolloReyColors.TextPrimary
                        )
                        if (pricing.specialPrice != null) {
                            Text(
                                text = "Precio especial cliente: ${Formatters.money(pricing.specialPrice)} / $unitLabel",
                                style = MaterialTheme.typography.bodySmall,
                                color = PolloReyColors.InfoBlue,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (pricing.minPrice > BigDecimal.ZERO) {
                            Text(
                                text = "Precio mínimo permitido: ${Formatters.money(pricing.minPrice)} / $unitLabel",
                                style = MaterialTheme.typography.bodySmall,
                                color = PolloReyColors.AmberDark,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !useDiscountMode,
                        onClick = {
                            useDiscountMode = false
                            submitError = null
                        },
                        label = { Text("Precio unit.") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = useDiscountMode,
                        onClick = {
                            useDiscountMode = true
                            submitError = null
                        },
                        label = { Text("Desc. manual") },
                        modifier = Modifier.weight(1f)
                    )
                }

                if (!useDiscountMode) {
                    OutlinedTextField(
                        value = unitPriceInput,
                        onValueChange = {
                            unitPriceInput = it
                            submitError = null
                        },
                        label = { Text("Nuevo precio unitario (L)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        isError = liveError != null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    OutlinedTextField(
                        value = discountInput,
                        onValueChange = {
                            discountInput = it
                            submitError = null
                        },
                        label = { Text("Descuento por $unitLabel (L)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        isError = liveError != null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (previewPrice != null) {
                    Text(
                        text = "Precio a aplicar: ${Formatters.money(previewPrice)} / $unitLabel",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = PolloReyColors.SuccessGreen
                    )
                }

                if (liveError != null) {
                    Text(
                        text = liveError,
                        color = PolloReyColors.ErrorRed,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (pricing.isManuallyAdjusted) {
                    TextButton(
                        onClick = onResetPrice,
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            text = "Restablecer a ${Formatters.money(pricing.initialPrice)}",
                            color = PolloReyColors.InfoBlue
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = canConfirm,
                onClick = {
                    val result = if (!useDiscountMode) {
                        val parsed = Formatters.parseDecimal(unitPriceInput)
                        if (parsed == null) {
                            submitError = "Ingrese un precio válido."
                            return@Button
                        }
                        onApplyUnitPrice(parsed)
                    } else {
                        val parsed = if (discountInput.isBlank()) BigDecimal.ZERO else Formatters.parseDecimal(discountInput)
                        if (parsed == null) {
                            submitError = "Ingrese un descuento válido."
                            return@Button
                        }
                        onApplyDiscount(parsed)
                    }
                    when (result) {
                        is PriceValidationResult.Valid -> onDismiss()
                        is PriceValidationResult.Invalid -> submitError = result.errorMessage
                    }
                }
            ) {
                Text("Aplicar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun SaleStepIndicator(currentStep: SaleStep) {
    val items = listOf(
        SaleStep.STEP1_CUSTOMER_DOC to "1. Cliente",
        SaleStep.STEP2_TRUCK_PRODUCTS to "2. Camión",
        SaleStep.STEP3_PAYMENT to "3. Cobro"
    )
    Surface(color = PolloReyColors.CardWhite, shadowElevation = 2.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items.forEach { (step, label) ->
                val active = step == currentStep
                Surface(
                    color = if (active) PolloReyColors.CrimsonPrimary else PolloReyColors.SurfaceBackground,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) Color.White else PolloReyColors.TextSecondary,
                        modifier = Modifier.padding(vertical = 6.dp, horizontal = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomerBadge(text: String, bg: Color, fg: Color) {
    Surface(color = bg, shape = RoundedCornerShape(6.dp)) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    bold: Boolean = false,
    valueColor: Color = PolloReyColors.TextPrimary
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold,
            color = valueColor
        )
    }
}
