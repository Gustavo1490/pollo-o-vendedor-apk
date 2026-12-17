package hn.pollorey.vendedorforaneo.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import hn.pollorey.vendedorforaneo.AppContainer
import hn.pollorey.vendedorforaneo.core.theme.PolloReyColors
import hn.pollorey.vendedorforaneo.core.ui.components.ForceUpdateOverlay
import hn.pollorey.vendedorforaneo.core.ui.components.MandatoryUpdateBanner
import hn.pollorey.vendedorforaneo.core.ui.components.OfflineStatusBanner
import hn.pollorey.vendedorforaneo.core.ui.components.PrinterStatusIconBadge
import hn.pollorey.vendedorforaneo.domain.model.RouteStatus
import hn.pollorey.vendedorforaneo.printer.PrinterConnectionState
import hn.pollorey.vendedorforaneo.ui.billing.BillingScreen
import hn.pollorey.vendedorforaneo.ui.customers.CustomersScreen
import hn.pollorey.vendedorforaneo.ui.cxc.CxcCollectionScreen
import hn.pollorey.vendedorforaneo.ui.dashboard.DashboardScreen
import hn.pollorey.vendedorforaneo.ui.history.HistoryScreen
import hn.pollorey.vendedorforaneo.ui.inventory.InventoryScreen
import hn.pollorey.vendedorforaneo.ui.login.LoginScreen
import hn.pollorey.vendedorforaneo.ui.printer.PrinterConnectionBottomSheet
import hn.pollorey.vendedorforaneo.ui.printer.PrinterScreen
import hn.pollorey.vendedorforaneo.ui.products.ProductsScreen
import hn.pollorey.vendedorforaneo.ui.routestart.RouteStartScreen
import hn.pollorey.vendedorforaneo.ui.settlement.SettlementScreen
import hn.pollorey.vendedorforaneo.ui.tasks.ManagementTasksScreen
import hn.pollorey.vendedorforaneo.ui.truckload.TruckLoadScreen
import kotlinx.coroutines.launch

object Routes {
    const val DASHBOARD = "dashboard"
    const val PRODUCTS = "products"
    const val CUSTOMERS = "customers"
    const val TRUCK_LOAD = "truck_load"
    const val TASKS = "tasks"
    const val ROUTE_START = "route_start"
    const val BILLING = "billing"
    const val INVENTORY = "inventory"
    const val HISTORY = "history"
    const val SETTLEMENT = "settlement"
    const val PRINTER = "printer"
    const val CXC_COLLECTION = "cxc_collection"

    fun titleFor(route: String?): String = when (route) {
        DASHBOARD -> "Depósito Olanchito - Ruta"
        PRODUCTS -> "Catálogo General"
        CUSTOMERS -> "Clientes"
        TRUCK_LOAD -> "Pedir Carga / Iniciar Ruta"
        TASKS -> "Encargos de Gerencia"
        ROUTE_START -> "Revisar Carga"
        BILLING -> "Facturación en Ruta"
        INVENTORY -> "Mis Productos"
        HISTORY -> "Facturas de Hoy"
        SETTLEMENT -> "Cerrar Día / Liquidar"
        PRINTER -> "Configurar Impresora"
        CXC_COLLECTION -> "Cobrar Crédito / Abonos"
        else -> "Pollo Rey"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PolloReyRootApp(container: AppContainer) {
    val scope = rememberCoroutineScope()
    val session by container.sessionRepository.observeSession().collectAsState(initial = null)
    val currentRoute by container.routeRepository.observeLatestRoute().collectAsState(initial = null)
    val printerState by container.printerManager.connectionState.collectAsState()
    val printerSheetState by container.printerManager.connectionSheetState.collectAsState()
    val isBluetoothEnabled by container.printerManager.isBluetoothEnabledState.collectAsState()
    val isOnline by container.connectivityMonitor.isOnline.collectAsState()
    val isSyncing by container.syncManager.isSyncing.collectAsState()
    val pendingInvoices by container.routeRepository.observePendingInvoicesCount().collectAsState(initial = 0)
    val pendingCustomers by container.customerRepository.observePendingCount().collectAsState(initial = 0)
    val pendingTasksSync by container.workflowRepository.observePendingTasksSyncCount().collectAsState(initial = 0)
    val pendingFinishes by container.routeRepository.observePendingFinishCount().collectAsState(initial = 0)
    val pendingCxcPayments by container.database.cxcPaymentDao().observePendingCount().collectAsState(initial = 0)
    val conflictInvoices by container.routeRepository.observeConflictInvoicesCount().collectAsState(initial = 0)

    val totalPending = pendingInvoices + pendingCustomers + pendingTasksSync + pendingFinishes + pendingCxcPayments
    val loggedInSession = session?.takeIf { it.isLoggedIn }
    val sessionExpiredMessage by container.sessionExpiredMessage.collectAsState()
    val forceUpdateState by container.appUpdateManager.requiredUpdate.collectAsState()
    val isClockSkewed by container.serverTimeValidator.isClockSkewed.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    val hasPendingOfflineData = (totalPending + conflictInvoices) > 0
    val hasActiveRoute = currentRoute != null &&
        currentRoute!!.status != RouteStatus.SIN_CARGA &&
        currentRoute!!.status != RouteStatus.FINALIZADA
    val hasMandatoryUpdate = forceUpdateState != null
    val shouldBlockWithOverlay = hasMandatoryUpdate && !hasActiveRoute && !hasPendingOfflineData
    val showMandatoryUpdateBanner = hasMandatoryUpdate && (hasActiveRoute || hasPendingOfflineData)

    LaunchedEffect(Unit) {
        container.appUpdateManager.checkForUpdate()
    }

    LaunchedEffect(showMandatoryUpdateBanner, isOnline, loggedInSession) {
        if (showMandatoryUpdateBanner && isOnline && loggedInSession != null && container.sessionStore.hasAuthenticatedOnline()) {
            container.syncManager.syncPendingOperations(includeCatalogRefresh = false)
        }
    }

    DisposableEffect(lifecycleOwner, loggedInSession, isOnline) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                scope.launch {
                    container.serverTimeValidator.revalidate()
                    container.appUpdateManager.checkForUpdate()
                    if (loggedInSession != null && isOnline && container.sessionStore.hasAuthenticatedOnline()) {
                        container.syncManager.syncPendingOperations(includeCatalogRefresh = true)
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    if (shouldBlockWithOverlay) {
        ForceUpdateOverlay(state = forceUpdateState!!)
        return
    }

    if (loggedInSession == null) {
        LoginScreen(
            sessionRepository = container.sessionRepository,
            catalogRepository = container.catalogRepository,
            routeRepository = container.routeRepository,
            workflowRepository = container.workflowRepository,
            sessionStore = container.sessionStore,
            serverConfigManager = container.serverConfigManager,
            connectivityMonitor = container.connectivityMonitor,
            pendingCount = totalPending,
            externalErrorMessage = sessionExpiredMessage,
            mandatoryUpdateBannerState = if (showMandatoryUpdateBanner) forceUpdateState else null,
            onLoginSuccess = { container.clearSessionExpiredMessage() }
        )
        return
    }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination?.route
    val isTopLevel = currentDestination == Routes.DASHBOARD || currentDestination == null
    var showMoreOptionsSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val isPrinterConnected = printerState is PrinterConnectionState.Connected && isBluetoothEnabled

    val onPrinterIndicatorClick: () -> Unit = {
        if (!isPrinterConnected) {
            scope.launch {
                if (container.printerManager.hasFavoritePrinter()) {
                    container.printerManager.reconnectFavoriteFromIndicator()
                } else if (currentDestination != Routes.PRINTER) {
                    navController.navigate(Routes.PRINTER) {
                        launchSingleTop = true
                    }
                }
            }
        } else if (currentDestination != Routes.PRINTER) {
            navController.navigate(Routes.PRINTER) {
                launchSingleTop = true
            }
        }
    }

    LaunchedEffect(loggedInSession.username) {
        container.printerManager.autoConnectFavorite()
    }

    LaunchedEffect(container.printerManager) {
        container.printerManager.disconnectNotices.collect { notice ->
            snackbarHostState.showSnackbar(
                message = notice,
                duration = SnackbarDuration.Long
            )
        }
    }

    PrinterConnectionBottomSheet(
        state = printerSheetState,
        onRetry = { name, mac ->
            scope.launch {
                container.printerManager.connect(name, mac)
            }
        },
        onDismiss = {
            container.printerManager.dismissConnectionSheet()
        }
    )

    Scaffold(
        containerColor = PolloReyColors.SurfaceBackground,
        contentWindowInsets = WindowInsets.navigationBars,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Column {
                if (isTopLevel) {
                    Surface(
                        color = PolloReyColors.CrimsonPrimary,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = Routes.titleFor(Routes.DASHBOARD),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    onClick = {
                                        if (!isSyncing) {
                                            scope.launch {
                                                container.syncManager.syncPendingOperations(includeCatalogRefresh = false)
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = when {
                                        isSyncing -> Color(0xFF1D4ED8)
                                        isOnline -> Color(0xFF15803D)
                                        else -> Color(0xFFD97706)
                                    },
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = when {
                                                isSyncing -> Icons.Default.Sync
                                                isOnline -> Icons.Default.CloudDone
                                                else -> Icons.Default.CloudOff
                                            },
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = when {
                                                isSyncing -> "Sincronizando..."
                                                isOnline && totalPending > 0 -> "En línea • $totalPending pendientes"
                                                isOnline -> "En línea"
                                                totalPending > 0 -> "Sin internet • $totalPending pendientes"
                                                else -> "Sin internet"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                PrinterStatusIconBadge(
                                    isConnected = isPrinterConnected,
                                    onClick = onPrinterIndicatorClick
                                )
                                IconButton(onClick = { showMoreOptionsSheet = true }) {
                                    Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = "Más opciones",
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }
                    if (showMandatoryUpdateBanner && forceUpdateState != null) {
                        MandatoryUpdateBanner(state = forceUpdateState!!)
                    }
                } else {
                    OfflineStatusBanner(
                        routeStatus = currentRoute?.status,
                        printerState = printerState,
                        isOnline = isOnline,
                        isSyncing = isSyncing,
                        pendingCount = totalPending,
                        conflictCount = conflictInvoices,
                        onSyncClick = {
                            scope.launch {
                                container.syncManager.syncPendingOperations(includeCatalogRefresh = false)
                            }
                        },
                        onPrinterClick = null
                    )
                    if (showMandatoryUpdateBanner && forceUpdateState != null) {
                        MandatoryUpdateBanner(state = forceUpdateState!!)
                    }
                    TopAppBar(
                        windowInsets = WindowInsets(0, 0, 0, 0),
                        title = {
                            Text(
                                text = Routes.titleFor(currentDestination),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Volver",
                                    tint = Color.White
                                )
                            }
                        },
                        actions = {
                            PrinterStatusIconBadge(
                                isConnected = isPrinterConnected,
                                onClick = onPrinterIndicatorClick,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = PolloReyColors.CrimsonPrimary,
                            titleContentColor = Color.White
                        )
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.DASHBOARD,
            modifier = Modifier
                .fillMaxSize()
                .background(PolloReyColors.SurfaceBackground)
                .padding(padding)
        ) {
            composable(Routes.DASHBOARD) {
                DashboardScreen(
                    session = loggedInSession,
                    currentRoute = currentRoute,
                    printerState = printerState,
                    isOnline = isOnline,
                    isSyncing = isSyncing,
                    pendingSyncCount = totalPending,
                    conflictCount = conflictInvoices,
                    hasMandatoryUpdate = hasMandatoryUpdate,
                    routeRepository = container.routeRepository,
                    workflowRepository = container.workflowRepository,
                    sessionRepository = container.sessionRepository,
                    syncManager = container.syncManager,
                    onNavigateProducts = { navController.navigate(Routes.PRODUCTS) },
                    onNavigateCustomers = { navController.navigate(Routes.CUSTOMERS) },
                    onNavigateTruckLoad = { navController.navigate(Routes.TRUCK_LOAD) },
                    onNavigateTasks = { navController.navigate(Routes.TASKS) },
                    onNavigateRouteStart = { navController.navigate(Routes.ROUTE_START) },
                    onNavigateBilling = { navController.navigate(Routes.BILLING) },
                    onNavigateInventory = { navController.navigate(Routes.INVENTORY) },
                    onNavigateHistory = { navController.navigate(Routes.HISTORY) },
                    onNavigateSettlement = { navController.navigate(Routes.SETTLEMENT) },
                    onNavigatePrinter = { navController.navigate(Routes.PRINTER) },
                    onNavigateCxc = { navController.navigate(Routes.CXC_COLLECTION) },
                    showMoreOptions = showMoreOptionsSheet,
                    onOpenMoreOptions = { showMoreOptionsSheet = true },
                    onDismissMoreOptions = { showMoreOptionsSheet = false },
                    onLoggedOut = {}
                )
            }

            composable(Routes.PRODUCTS) {
                ProductsScreen(catalogRepository = container.catalogRepository)
            }

            composable(Routes.CUSTOMERS) {
                CustomersScreen(customerRepository = container.customerRepository)
            }

            composable(Routes.TRUCK_LOAD) {
                TruckLoadScreen(
                    session = loggedInSession,
                    currentRoute = currentRoute,
                    catalogRepository = container.catalogRepository,
                    routeRepository = container.routeRepository,
                    workflowRepository = container.workflowRepository,
                    connectivityMonitor = container.connectivityMonitor,
                    onLoadConfirmedNavigateRouteStart = {
                        navController.navigate(Routes.ROUTE_START) {
                            popUpTo(Routes.DASHBOARD)
                        }
                    }
                )
            }

            composable(Routes.TASKS) {
                ManagementTasksScreen(
                    workflowRepository = container.workflowRepository,
                    connectivityMonitor = container.connectivityMonitor
                )
            }

            composable(Routes.ROUTE_START) {
                RouteStartScreen(
                    currentRoute = currentRoute,
                    routeRepository = container.routeRepository,
                    connectivityMonitor = container.connectivityMonitor,
                    onGoToTruckLoad = { navController.navigate(Routes.TRUCK_LOAD) },
                    onGoToBilling = {
                        navController.navigate(Routes.BILLING) {
                            popUpTo(Routes.DASHBOARD)
                        }
                    }
                )
            }

            composable(Routes.BILLING) {
                BillingScreen(
                    currentRoute = currentRoute,
                    routeRepository = container.routeRepository,
                    customerRepository = container.customerRepository,
                    catalogRepository = container.catalogRepository,
                    fiscalConfigProvider = container.fiscalConfigProvider,
                    printerManager = container.printerManager,
                    syncManager = container.syncManager,
                    connectivityMonitor = container.connectivityMonitor,
                    isClockSkewed = isClockSkewed,
                    onRevalidateClock = { container.serverTimeValidator.revalidate() },
                    onGoToRouteStart = { navController.navigate(Routes.ROUTE_START) },
                    onGoToPrinterConfig = { navController.navigate(Routes.PRINTER) }
                )
            }

            composable(Routes.INVENTORY) {
                InventoryScreen(
                    currentRoute = currentRoute,
                    routeRepository = container.routeRepository
                )
            }

            composable(Routes.HISTORY) {
                HistoryScreen(
                    currentRoute = currentRoute,
                    routeRepository = container.routeRepository,
                    fiscalConfigProvider = container.fiscalConfigProvider,
                    printerManager = container.printerManager,
                    syncManager = container.syncManager,
                    onGoToPrinterConfig = { navController.navigate(Routes.PRINTER) }
                )
            }

            composable(Routes.SETTLEMENT) {
                SettlementScreen(
                    currentRoute = currentRoute,
                    routeRepository = container.routeRepository,
                    syncManager = container.syncManager,
                    connectivityMonitor = container.connectivityMonitor,
                    hasMandatoryUpdate = hasMandatoryUpdate,
                    onGoToTruckLoad = { navController.navigate(Routes.TRUCK_LOAD) }
                )
            }

            composable(Routes.PRINTER) {
                PrinterScreen(
                    session = loggedInSession,
                    printerManager = container.printerManager,
                    printerConfigRepository = container.printerConfigRepository
                )
            }

            composable(Routes.CXC_COLLECTION) {
                CxcCollectionScreen(
                    currentRoute = currentRoute,
                    customerRepository = container.customerRepository,
                    cxcRepository = container.cxcRepository,
                    syncManager = container.syncManager,
                    connectivityMonitor = container.connectivityMonitor
                )
            }
        }
    }
}
