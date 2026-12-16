package hn.pollorey.vendedorforaneo.data.sync

import hn.pollorey.vendedorforaneo.core.network.ConnectivityMonitor
import hn.pollorey.vendedorforaneo.core.session.SecureSessionStore
import hn.pollorey.vendedorforaneo.core.utils.Formatters
import hn.pollorey.vendedorforaneo.data.local.PolloReyDatabase
import hn.pollorey.vendedorforaneo.data.local.dao.InvoiceWithItems
import hn.pollorey.vendedorforaneo.data.local.entity.SyncLogEntity
import hn.pollorey.vendedorforaneo.data.remote.ApiErrorParser
import hn.pollorey.vendedorforaneo.data.remote.MobileApiService
import hn.pollorey.vendedorforaneo.data.remote.dto.InvoiceBatchRequest
import hn.pollorey.vendedorforaneo.data.remote.dto.InvoiceLineUploadRequest
import hn.pollorey.vendedorforaneo.data.remote.dto.InvoiceSyncResultDto
import hn.pollorey.vendedorforaneo.data.remote.dto.InvoiceUploadRequest
import hn.pollorey.vendedorforaneo.data.repository.CatalogRepository
import hn.pollorey.vendedorforaneo.data.repository.CustomerRepository
import hn.pollorey.vendedorforaneo.data.repository.CxcRepository
import hn.pollorey.vendedorforaneo.data.repository.RouteOperationsRepository
import hn.pollorey.vendedorforaneo.data.repository.WorkflowRepository
import hn.pollorey.vendedorforaneo.domain.model.SyncRunSummary
import hn.pollorey.vendedorforaneo.domain.model.SyncStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

/**
 * Orquestador central de sincronización offline/online contra Django (/api/mobile/v1/).
 * Orden estricto para integridad total:
 * 1) Clientes pendientes (mobile_uuid)
 * 2) Actualizaciones de encargos de gerencia pendientes
 * 3) Facturas pendientes en orden de secuencia_local (con su UUID original y bandera lleva_cai)
 * 4) Declaraciones de regreso de ruta pendientes (finish_uuid idempotente) — SIEMPRE después de facturas
 * 5) Opcionalmente refresca catálogos, solicitudes, encargos e inventario del vehículo
 */
class SyncManager(
    private val database: PolloReyDatabase,
    private val apiService: MobileApiService,
    private val sessionStore: SecureSessionStore,
    private val connectivityMonitor: ConnectivityMonitor,
    private val customerRepository: CustomerRepository,
    private val catalogRepository: CatalogRepository,
    private val routeRepository: RouteOperationsRepository,
    private val workflowRepository: WorkflowRepository,
    private val cxcRepository: CxcRepository
) {
    private val syncMutex = Mutex()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _lastSyncSummary = MutableStateFlow<SyncRunSummary?>(null)
    val lastSyncSummary: StateFlow<SyncRunSummary?> = _lastSyncSummary.asStateFlow()

    suspend fun syncPendingOperations(includeCatalogRefresh: Boolean = false): Result<SyncRunSummary> {
        if (!connectivityMonitor.refreshNow()) {
            return Result.failure(IllegalStateException("Sin conexión. Las operaciones permanecen en cola local."))
        }
        if (sessionStore.getAccessToken().isNullOrBlank()) {
            return Result.failure(IllegalStateException("Inicie sesión en línea para sincronizar con Django."))
        }

        return syncMutex.withLock {
            _isSyncing.value = true
            try {
                var customersSynced = 0
                var customersConflicts = 0
                var customersErrors = 0

                // PASO 1: Clientes nuevos pendientes
                val pendingCustomers = database.customerDao().getPendingSync()
                for (cust in pendingCustomers) {
                    val res = customerRepository.syncSingleCustomer(cust)
                    val updated = res.getOrNull()?.first
                    when (updated?.syncStatus) {
                        SyncStatus.SYNCED -> {
                            customersSynced++
                            log("CLIENTE", updated.mobileUuid, SyncStatus.SYNCED, "Cliente ${updated.name} sincronizado (${updated.remoteCode}).")
                        }
                        SyncStatus.CONFLICT -> {
                            customersConflicts++
                            log("CLIENTE", updated.mobileUuid, SyncStatus.CONFLICT, updated.syncError)
                        }
                        SyncStatus.ERROR -> {
                            customersErrors++
                            log("CLIENTE", updated.mobileUuid, SyncStatus.ERROR, updated.syncError)
                        }
                        else -> Unit
                    }
                }

                // PASO 1B: Favoritos y listas por zona editadas offline
                val pendingFavs = database.customerDao().getPendingFavoritoSync()
                for (favCust in pendingFavs) {
                    customerRepository.syncSingleFavorite(favCust)
                }
                val pendingLists = database.listaZonaDao().getPendingSync()
                for (zoneList in pendingLists) {
                    customerRepository.syncSingleZoneList(zoneList)
                }

                // PASO 2: Encargos de gerencia actualizados offline
                val (tasksSynced, _, tasksErrors) = workflowRepository.syncPendingTaskUpdates()

                // PASO 3: Facturas pendientes en lote ordenado por secuencia_local
                val pendingInvoices = database.invoiceDao().getPendingOrRetryableInvoices()
                var invSynced = 0
                var invAlready = 0
                var invConflicts = 0
                var invErrors = 0

                if (pendingInvoices.isNotEmpty()) {
                    val prepared = pendingInvoices.map { item ->
                        val inv = item.invoice
                        val uuid = inv.clientUuid.ifBlank { UUID.randomUUID().toString() }
                        database.invoiceDao().updateSyncState(
                            invoiceId = inv.id,
                            status = SyncStatus.SYNCING,
                            error = ""
                        )
                        buildUploadRequest(item, uuid) to item
                    }

                    val batchResponse = apiService.syncInvoicesBatch(
                        InvoiceBatchRequest(invoices = prepared.map { it.first })
                    )

                    if (!batchResponse.isSuccessful) {
                        val errBody = runCatching { batchResponse.errorBody()?.string() }.getOrNull()
                        val errMsg = ApiErrorParser.parseHttpError(batchResponse.code(), errBody)
                        for ((_, item) in prepared) {
                            database.invoiceDao().updateSyncState(
                                invoiceId = item.invoice.id,
                                status = SyncStatus.ERROR,
                                error = errMsg
                            )
                            invErrors++
                        }
                        log("LOTE_FACTURAS", "batch", SyncStatus.ERROR, errMsg)
                    } else {
                        val resultsByUuid = batchResponse.body()?.results
                            .orEmpty()
                            .associateBy { it.uuid.orEmpty() }

                        for ((req, item) in prepared) {
                            val res = resultsByUuid[req.uuid]
                            if (res == null) {
                                database.invoiceDao().updateSyncState(
                                    invoiceId = item.invoice.id,
                                    status = SyncStatus.PENDING,
                                    error = "Sin respuesta individual del servidor para UUID ${req.uuid}."
                                )
                                invErrors++
                                continue
                            }
                            applyInvoiceSyncResult(item, res).let { outcome ->
                                when (outcome) {
                                    "synced" -> invSynced++
                                    "already_synced" -> invAlready++
                                    "conflict" -> invConflicts++
                                    else -> invErrors++
                                }
                            }
                        }
                    }
                }

                // PASO 3.5: Abonos CxC pendientes
                var cxcSynced = 0
                var cxcErrors = 0
                val pendingCxc = database.cxcPaymentDao().getPendingSync()
                for (payment in pendingCxc) {
                    val res = cxcRepository.syncSinglePayment(payment)
                    if (res.isSuccess) {
                        cxcSynced++
                        log("ABONO_CXC", payment.clientUuid, SyncStatus.SYNCED, "Abono CxC de ${payment.customerNameSnapshot} sincronizado.")
                    } else {
                        cxcErrors++
                        log("ABONO_CXC", payment.clientUuid, SyncStatus.ERROR, res.exceptionOrNull()?.message ?: "Error al sincronizar abono CxC.")
                    }
                }

                // PASO 4: Declaraciones de regreso de ruta pendientes (SIEMPRE después de facturas)
                var finishesSynced = 0
                var finishesErrors = 0
                val pendingFinishes = database.routeDao().getRoutesWithPendingFinish()
                for (route in pendingFinishes) {
                    val finishRes = routeRepository.pushPendingRouteFinish(route.id)
                    if (finishRes.isSuccess) {
                        finishesSynced++
                        log("REGRESO", route.finishUuid, SyncStatus.SYNCED, finishRes.getOrNull()?.second ?: "Regreso recibido por Django.")
                    } else {
                        finishesErrors++
                        log("REGRESO", route.finishUuid, SyncStatus.ERROR, finishRes.exceptionOrNull()?.message ?: "Error al enviar regreso.")
                    }
                }

                // PASO 5: Refrescar estado oficial desde Django si se solicitó (no bloquea el resumen si falla por señal débil)
                if (includeCatalogRefresh) {
                    runCatching { catalogRepository.syncCatalogFromServer(forceFull = false) }
                    runCatching { workflowRepository.fetchLoadRequestsFromServer() }
                    runCatching { workflowRepository.fetchManagementTasksFromServer() }
                    val session = database.sessionDao().getSession()
                    if (session != null) {
                        runCatching {
                            routeRepository.fetchCentralWarehouseAndVehicleLoad(
                                sellerName = session.sellerName,
                                vehicleLabel = session.vehicleId
                            )
                        }
                    }
                }

                val summaryText = buildString {
                    append("Sincronización completada.")
                    if (invSynced + invAlready + invConflicts + invErrors > 0) {
                        append(" Facturas: ${invSynced + invAlready} OK")
                        if (invConflicts > 0) append(", $invConflicts conflicto(s)")
                        if (invErrors > 0) append(", $invErrors error(es)")
                    }
                    if (finishesSynced > 0 || finishesErrors > 0) {
                        append(" | Regresos: $finishesSynced enviado(s)")
                        if (finishesErrors > 0) append(", $finishesErrors pendiente(s)")
                    }
                    if (cxcSynced > 0 || cxcErrors > 0) {
                        append(" | Abonos CxC: $cxcSynced OK")
                        if (cxcErrors > 0) append(", $cxcErrors error(es)")
                    }
                    if (tasksSynced > 0 || tasksErrors > 0) {
                        append(" | Encargos: $tasksSynced OK")
                    }
                    if (customersSynced > 0 || customersConflicts > 0) {
                        append(" | Clientes: $customersSynced OK")
                    }
                }
                val summary = SyncRunSummary(
                    customersSynced = customersSynced,
                    customersConflicts = customersConflicts,
                    customersErrors = customersErrors,
                    tasksSynced = tasksSynced,
                    tasksErrors = tasksErrors,
                    invoicesSynced = invSynced,
                    invoicesAlreadySynced = invAlready,
                    invoicesConflicts = invConflicts,
                    invoicesErrors = invErrors,
                    finishesSynced = finishesSynced,
                    finishesErrors = finishesErrors,
                    cxcPaymentsSynced = cxcSynced,
                    cxcPaymentsErrors = cxcErrors,
                    message = summaryText
                )
                _lastSyncSummary.value = summary
                Result.success(summary)
            } catch (t: Throwable) {
                val msg = ApiErrorParser.parseThrowable(t, sessionStore.getApiBaseUrl())
                val all = database.invoiceDao().getPendingOrRetryableInvoices()
                for (inv in all) {
                    if (inv.invoice.syncStatus == SyncStatus.SYNCING) {
                        database.invoiceDao().updateSyncState(
                            invoiceId = inv.invoice.id,
                            status = SyncStatus.PENDING,
                            error = msg
                        )
                    }
                }
                log("SYNC", "network", SyncStatus.ERROR, msg)
                Result.failure(IllegalStateException(msg, t))
            } finally {
                _isSyncing.value = false
            }
        }
    }

    suspend fun retrySingleInvoice(invoiceId: Long): Result<String> {
        if (!connectivityMonitor.refreshNow()) {
            return Result.failure(IllegalStateException("Sin conexión a internet. Se reintentará al recuperar señal."))
        }
        return syncMutex.withLock {
            _isSyncing.value = true
            try {
                val item = database.invoiceDao().getInvoiceById(invoiceId)
                    ?: return@withLock Result.failure(IllegalArgumentException("Factura no encontrada."))
                if (item.invoice.syncStatus == SyncStatus.SYNCED) {
                    return@withLock Result.success("Esta factura ya fue sincronizada (${item.invoice.remoteInvoiceCode}).")
                }

                val localCustId = item.invoice.customerId
                if (localCustId != null && item.invoice.remoteCustomerId == null) {
                    val cust = database.customerDao().getById(localCustId)
                    if (cust != null && cust.syncStatus != SyncStatus.SYNCED) {
                        customerRepository.syncSingleCustomer(cust)
                    }
                }

                val refreshed = database.invoiceDao().getInvoiceById(invoiceId) ?: item
                val uuid = refreshed.invoice.clientUuid.ifBlank { UUID.randomUUID().toString() }
                database.invoiceDao().updateSyncState(invoiceId, SyncStatus.SYNCING, "")

                val req = buildUploadRequest(refreshed, uuid)
                val response = apiService.createInvoice(req)
                val body = response.body()
                if (body != null) {
                    applyInvoiceSyncResult(refreshed, body)
                    Result.success(body.message ?: "Estado actualizado: ${body.status}")
                } else {
                    val errBody = runCatching { response.errorBody()?.string() }.getOrNull()
                    val msg = ApiErrorParser.parseHttpError(response.code(), errBody)
                    val targetStatus = if (response.code() == 409) SyncStatus.CONFLICT else SyncStatus.ERROR
                    database.invoiceDao().updateSyncState(invoiceId, targetStatus, msg)
                    Result.failure(IllegalStateException(msg))
                }
            } catch (t: Throwable) {
                val msg = ApiErrorParser.parseThrowable(t, sessionStore.getApiBaseUrl())
                database.invoiceDao().updateSyncState(invoiceId, SyncStatus.PENDING, msg)
                Result.failure(IllegalStateException(msg, t))
            } finally {
                _isSyncing.value = false
            }
        }
    }

    private suspend fun buildUploadRequest(item: InvoiceWithItems, uuid: String): InvoiceUploadRequest {
        val inv = item.invoice
        val session = database.sessionDao().getSession()
        val localCust = inv.customerId?.let { database.customerDao().getById(it) }
        val resolvedRemoteCustId = inv.remoteCustomerId ?: localCust?.remoteId
        val resolvedCustUuid = inv.customerMobileUuid.ifBlank { localCust?.mobileUuid.orEmpty() }

        return InvoiceUploadRequest(
            uuid = uuid,
            vehiculoId = inv.remoteVehicleId ?: session?.remoteVehicleId?.takeIf { it > 0L },
            transferId = inv.remoteTransferId,
            clienteId = if (inv.isCounterSale) null else resolvedRemoteCustId,
            clienteMobileUuid = if (inv.isCounterSale) null else resolvedCustUuid.takeIf { it.isNotBlank() },
            emitidaLocalEn = inv.issuedAtIso.ifBlank { Formatters.nowIsoOffset() },
            secuenciaLocal = inv.localSequence.coerceAtLeast(1),
            dispositivoId = inv.deviceId.ifBlank { sessionStore.getOrCreateDeviceId() },
            llevaCai = inv.llevaCai,
            tipoDocumento = if (inv.llevaCai) "FACTURA" else "COMPROBANTE_INTERNO",
            formaPago = inv.paymentMethod.apiCode,
            referenciaPago = inv.paymentReference,
            banco = inv.bankName,
            descuentoTotal = Formatters.apiDecimal2(inv.discountTotal),
            tasaIsv = inv.taxRatePercent,
            isvTotal = Formatters.apiDecimal2(inv.taxAmount),
            efectivoRecibido = Formatters.apiDecimal2(inv.cashReceived),
            cambioEntregado = Formatters.apiDecimal2(inv.changeGiven),
            lineas = item.items.map { line ->
                InvoiceLineUploadRequest(
                    cargaLineaId = line.remoteCargaLineaId,
                    productoId = line.remoteProductId,
                    codigoProducto = line.productCode,
                    descripcion = line.productName,
                    categoria = line.categoryName,
                    unidadMedida = line.unitCode.ifBlank { line.unitOfMeasure.apiCode },
                    unidades = Formatters.apiDecimal3(line.units),
                    libras = Formatters.apiDecimal3(line.pounds),
                    cantidad = Formatters.apiDecimal3(line.quantity),
                    precioUnitario = Formatters.apiDecimal2(line.unitPrice),
                    precioBase = Formatters.apiDecimal2(
                        if (line.basePrice > java.math.BigDecimal.ZERO) line.basePrice else line.unitPrice
                    ),
                    esPrecioEspecial = line.isSpecialPrice,
                    descuento = Formatters.apiDecimal2(line.discount),
                    importe = Formatters.apiDecimal2(line.lineSubtotal)
                )
            }
        )
    }

    private suspend fun applyInvoiceSyncResult(
        item: InvoiceWithItems,
        res: InvoiceSyncResultDto
    ): String {
        val inv = item.invoice
        val now = System.currentTimeMillis()
        when (res.status.lowercase()) {
            "synced", "already_synced" -> {
                database.invoiceDao().updateSyncState(
                    invoiceId = inv.id,
                    status = SyncStatus.SYNCED,
                    error = "",
                    remoteId = res.facturaId,
                    remoteCode = res.codigo.orEmpty(),
                    syncedAt = now
                )
                log("FACTURA", inv.clientUuid, SyncStatus.SYNCED, res.message ?: "Sincronizada (${res.codigo}).")
            }
            "conflict" -> {
                val translated = res.message?.let { ApiErrorParser.translateServerMessage(it) }
                val msg = buildString {
                    append(translated ?: "Conflicto de sincronización en servidor.")
                    if (res.incidentId != null) append(" (Incidente #${res.incidentId})")
                }
                database.invoiceDao().updateSyncState(
                    invoiceId = inv.id,
                    status = SyncStatus.CONFLICT,
                    error = msg,
                    incidentId = res.incidentId
                )
                log("FACTURA", inv.clientUuid, SyncStatus.CONFLICT, msg)
            }
            else -> {
                val translated = res.message?.let { ApiErrorParser.translateServerMessage(it) }
                val reasonSuffix = res.reason?.let { " [${ApiErrorParser.translateServerMessage(it)}]" }.orEmpty()
                val msg = (translated ?: "Rechazada por el servidor.") + reasonSuffix
                database.invoiceDao().updateSyncState(
                    invoiceId = inv.id,
                    status = SyncStatus.ERROR,
                    error = msg
                )
                log("FACTURA", inv.clientUuid, SyncStatus.ERROR, msg)
            }
        }
        return res.status.lowercase()
    }

    private suspend fun log(entityType: String, uuid: String, status: SyncStatus, message: String) {
        runCatching {
            database.syncLogDao().insert(
                SyncLogEntity(
                    entityType = entityType,
                    entityUuid = uuid,
                    status = status,
                    message = message
                )
            )
        }
    }
}
