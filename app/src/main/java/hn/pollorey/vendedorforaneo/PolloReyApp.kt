package hn.pollorey.vendedorforaneo

import android.app.Application
import hn.pollorey.vendedorforaneo.core.network.ConnectivityMonitor
import hn.pollorey.vendedorforaneo.core.network.ServerConfigManager
import hn.pollorey.vendedorforaneo.core.session.SecureSessionStore
import hn.pollorey.vendedorforaneo.core.time.ServerTimeValidator
import hn.pollorey.vendedorforaneo.core.update.AppUpdateManager
import hn.pollorey.vendedorforaneo.data.local.PolloReyDatabase
import hn.pollorey.vendedorforaneo.data.remote.NetworkClient
import hn.pollorey.vendedorforaneo.data.repository.CatalogRepository
import hn.pollorey.vendedorforaneo.data.repository.CustomerRepository
import hn.pollorey.vendedorforaneo.data.repository.CxcRepository
import hn.pollorey.vendedorforaneo.data.repository.PrinterConfigRepository
import hn.pollorey.vendedorforaneo.data.repository.RouteOperationsRepository
import hn.pollorey.vendedorforaneo.data.repository.SessionRepository
import hn.pollorey.vendedorforaneo.data.repository.WorkflowRepository
import hn.pollorey.vendedorforaneo.data.sync.SyncManager
import hn.pollorey.vendedorforaneo.data.sync.SyncWorkScheduler
import hn.pollorey.vendedorforaneo.domain.fiscal.DemoFiscalDocumentConfigProvider
import hn.pollorey.vendedorforaneo.domain.fiscal.FiscalDocumentConfigProvider
import hn.pollorey.vendedorforaneo.printer.ZebraPrinterManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AppContainer(application: Application) {
    private val containerScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _sessionExpiredMessage = MutableStateFlow<String?>(null)
    val sessionExpiredMessage: StateFlow<String?> = _sessionExpiredMessage.asStateFlow()

    fun clearSessionExpiredMessage() {
        _sessionExpiredMessage.value = null
    }

    val database: PolloReyDatabase = PolloReyDatabase.create(application)
    val sessionStore: SecureSessionStore = SecureSessionStore(application)
    val serverConfigManager: ServerConfigManager = ServerConfigManager(application)
    val serverTimeValidator: ServerTimeValidator = ServerTimeValidator()
    val connectivityMonitor: ConnectivityMonitor = ConnectivityMonitor(application)
    val networkClient: NetworkClient = NetworkClient(sessionStore, serverConfigManager, serverTimeValidator) {
        _sessionExpiredMessage.value = "Tu sesión expiró. Vuelve a ingresar con tu usuario."
        containerScope.launch {
            runCatching { database.sessionDao().logout() }
        }
    }
    val fiscalConfigProvider: FiscalDocumentConfigProvider = DemoFiscalDocumentConfigProvider()

    val sessionRepository: SessionRepository = SessionRepository(
        database = database,
        apiService = networkClient.apiService,
        sessionStore = sessionStore,
        connectivityMonitor = connectivityMonitor,
        gson = networkClient.gson
    )

    val catalogRepository: CatalogRepository = CatalogRepository(
        database = database,
        apiService = networkClient.apiService,
        sessionStore = sessionStore,
        connectivityMonitor = connectivityMonitor
    )

    val customerRepository: CustomerRepository = CustomerRepository(
        database = database,
        apiService = networkClient.apiService,
        sessionStore = sessionStore,
        connectivityMonitor = connectivityMonitor,
        gson = networkClient.gson
    )

    val printerConfigRepository: PrinterConfigRepository = PrinterConfigRepository(database)

    val routeRepository: RouteOperationsRepository = RouteOperationsRepository(
        database = database,
        apiService = networkClient.apiService,
        sessionStore = sessionStore,
        connectivityMonitor = connectivityMonitor,
        fiscalConfigProvider = fiscalConfigProvider,
        gson = networkClient.gson
    )

    val workflowRepository: WorkflowRepository = WorkflowRepository(
        database = database,
        apiService = networkClient.apiService,
        sessionStore = sessionStore,
        connectivityMonitor = connectivityMonitor,
        gson = networkClient.gson
    )

    val cxcRepository: CxcRepository = CxcRepository(
        database = database,
        apiService = networkClient.apiService,
        sessionStore = sessionStore,
        connectivityMonitor = connectivityMonitor
    )

    val syncManager: SyncManager = SyncManager(
        database = database,
        apiService = networkClient.apiService,
        sessionStore = sessionStore,
        connectivityMonitor = connectivityMonitor,
        customerRepository = customerRepository,
        catalogRepository = catalogRepository,
        routeRepository = routeRepository,
        workflowRepository = workflowRepository,
        cxcRepository = cxcRepository
    )

    val printerManager: ZebraPrinterManager = ZebraPrinterManager(
        context = application.applicationContext,
        configRepository = printerConfigRepository,
        routeRepository = routeRepository,
        fiscalConfigProvider = fiscalConfigProvider
    )

    val appUpdateManager: AppUpdateManager = AppUpdateManager(
        context = application.applicationContext,
        apiService = networkClient.apiService,
        connectivityMonitor = connectivityMonitor
    )
}

class PolloReyApp : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        SyncWorkScheduler.schedulePeriodicSync(this)
        appScope.launch {
            container.appUpdateManager.checkForUpdate()
        }

        // Al recuperar conectividad, disparar sincronización automática inmediata
        container.connectivityMonitor.setOnReconnectListener {
            SyncWorkScheduler.enqueueImmediateSync(this)
            appScope.launch {
                if (container.sessionStore.hasAuthenticatedOnline()) {
                    container.syncManager.syncPendingOperations(includeCatalogRefresh = false)
                }
            }
        }
    }
}
