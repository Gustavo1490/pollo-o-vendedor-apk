package hn.pollorey.vendedorforaneo.data.repository

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import hn.pollorey.vendedorforaneo.core.network.ConnectivityMonitor
import hn.pollorey.vendedorforaneo.core.session.SecureSessionStore
import hn.pollorey.vendedorforaneo.core.utils.Formatters
import hn.pollorey.vendedorforaneo.data.local.PolloReyDatabase
import hn.pollorey.vendedorforaneo.data.local.entity.LoadRequestEntity
import hn.pollorey.vendedorforaneo.data.local.entity.ManagementTaskEntity
import hn.pollorey.vendedorforaneo.data.remote.ApiErrorParser
import hn.pollorey.vendedorforaneo.data.remote.MobileApiService
import hn.pollorey.vendedorforaneo.data.remote.dto.LoadRequestCreateBody
import hn.pollorey.vendedorforaneo.data.remote.dto.LoadRequestCreateItemDto
import hn.pollorey.vendedorforaneo.data.remote.dto.LoadRequestDto
import hn.pollorey.vendedorforaneo.data.remote.dto.LoadRequestLineDto
import hn.pollorey.vendedorforaneo.data.remote.dto.ManagementTaskDto
import hn.pollorey.vendedorforaneo.data.remote.dto.ManagementTaskLineDto
import hn.pollorey.vendedorforaneo.data.remote.dto.ManagementTaskStatusRequest
import hn.pollorey.vendedorforaneo.data.remote.dto.RequestWarehouseStockDto
import hn.pollorey.vendedorforaneo.domain.model.CustomerRoute
import hn.pollorey.vendedorforaneo.domain.model.LoadRequestStatus
import hn.pollorey.vendedorforaneo.domain.model.SyncStatus
import hn.pollorey.vendedorforaneo.domain.model.TaskStatus
import hn.pollorey.vendedorforaneo.domain.model.TransferRequestItem
import hn.pollorey.vendedorforaneo.domain.model.WorkModality
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.util.UUID

/**
 * Repositorio para el flujo operativo v1.1 de Depósito Olanchito:
 * - Solicitudes de carga de productos (GET/POST /api/mobile/v1/requests/)
 * - Encargos de gerencia (GET /api/mobile/v1/tasks/, POST /api/mobile/v1/tasks/<id>/status/)
 */
class WorkflowRepository(
    private val database: PolloReyDatabase,
    private val apiService: MobileApiService,
    private val sessionStore: SecureSessionStore,
    private val connectivityMonitor: ConnectivityMonitor,
    private val gson: Gson
) {
    fun observeLoadRequests(): Flow<List<LoadRequestEntity>> = database.loadRequestDao().observeAll()

    fun observeActiveLoadRequestsCount(): Flow<Int> = database.loadRequestDao().observeActiveCount()

    fun observeManagementTasks(): Flow<List<ManagementTaskEntity>> = database.managementTaskDao().observeAll()

    fun observeActiveTasksCount(): Flow<Int> = database.managementTaskDao().observeActiveCount()

    fun observePendingTasksSyncCount(): Flow<Int> = database.managementTaskDao().observePendingSyncCount()

    fun parseLoadRequestLines(linesJson: String): List<LoadRequestLineDto> {
        return runCatching {
            val type = object : TypeToken<List<LoadRequestLineDto>>() {}.type
            gson.fromJson<List<LoadRequestLineDto>>(linesJson, type) ?: emptyList()
        }.getOrDefault(emptyList())
    }

    fun parseTaskLines(linesJson: String): List<ManagementTaskLineDto> {
        return runCatching {
            val type = object : TypeToken<List<ManagementTaskLineDto>>() {}.type
            gson.fromJson<List<ManagementTaskLineDto>>(linesJson, type) ?: emptyList()
        }.getOrDefault(emptyList())
    }

    suspend fun fetchLoadRequestsFromServer(): Result<List<RequestWarehouseStockDto>> {
        if (!connectivityMonitor.refreshNow()) {
            return Result.failure(IllegalStateException("Sin conexión. Mostrando solicitudes guardadas localmente."))
        }
        return try {
            val response = apiService.getLoadRequests()
            if (!response.isSuccessful) {
                val errBody = runCatching { response.errorBody()?.string() }.getOrNull()
                return Result.failure(IllegalStateException(ApiErrorParser.parseHttpError(response.code(), errBody)))
            }
            val body = response.body()
                ?: return Result.failure(IllegalStateException("Respuesta vacía al consultar solicitudes."))

            val entities = body.results.map { it.toEntity() }
            if (entities.isNotEmpty()) {
                database.loadRequestDao().upsertAll(entities)
            }
            Result.success(body.bodegaDisponible)
        } catch (t: Throwable) {
            Result.failure(IllegalStateException(ApiErrorParser.parseThrowable(t, sessionStore.getApiBaseUrl()), t))
        }
    }

    suspend fun submitLoadRequest(
        route: CustomerRoute,
        modality: WorkModality,
        requestedDateIso: String,
        observations: String,
        items: List<TransferRequestItem>
    ): Result<LoadRequestEntity> {
        val valid = items.filter { it.quantity > BigDecimal.ZERO }
        if (valid.isEmpty()) {
            return Result.failure(IllegalArgumentException("Seleccione al menos un producto del catálogo con cantidad mayor a cero."))
        }
        if (!connectivityMonitor.refreshNow()) {
            return Result.failure(IllegalStateException("Se requiere conexión con Django para enviar una solicitud de carga."))
        }

        return try {
            val body = LoadRequestCreateBody(
                mobileUuid = UUID.randomUUID().toString(),
                rutaSolicitada = route.apiCode,
                modalidadJornada = modality.apiCode,
                fechaSolicitada = requestedDateIso,
                observaciones = observations.trim(),
                items = valid.map {
                    LoadRequestCreateItemDto(
                        productoId = it.remoteProductId,
                        cantidad = Formatters.apiDecimal3(it.quantity)
                    )
                }
            )
            val response = apiService.createLoadRequest(body)
            if (!response.isSuccessful) {
                val errBody = runCatching { response.errorBody()?.string() }.getOrNull()
                return Result.failure(IllegalStateException(ApiErrorParser.parseHttpError(response.code(), errBody)))
            }
            val dto = response.body()?.request
                ?: return Result.failure(IllegalStateException("Django no devolvió la solicitud creada."))
            val entity = dto.toEntity()
            database.loadRequestDao().upsert(entity)
            Result.success(entity)
        } catch (t: Throwable) {
            Result.failure(IllegalStateException(ApiErrorParser.parseThrowable(t, sessionStore.getApiBaseUrl()), t))
        }
    }

    suspend fun fetchManagementTasksFromServer(): Result<Int> {
        if (!connectivityMonitor.refreshNow()) {
            return Result.failure(IllegalStateException("Sin conexión. Mostrando encargos guardados localmente."))
        }
        return try {
            val response = apiService.getManagementTasks()
            if (!response.isSuccessful) {
                val errBody = runCatching { response.errorBody()?.string() }.getOrNull()
                return Result.failure(IllegalStateException(ApiErrorParser.parseHttpError(response.code(), errBody)))
            }
            val body = response.body()
                ?: return Result.failure(IllegalStateException("Respuesta vacía al consultar encargos."))

            for (dto in body.results) {
                val local = database.managementTaskDao().getById(dto.id)
                // No sobrescribir silenciosamente un cambio de estado local pendiente de enviar
                if (local != null && local.pendingStatusSync) continue
                database.managementTaskDao().upsert(dto.toEntity())
            }
            Result.success(body.results.size)
        } catch (t: Throwable) {
            Result.failure(IllegalStateException(ApiErrorParser.parseThrowable(t, sessionStore.getApiBaseUrl()), t))
        }
    }

    suspend fun updateTaskStatus(
        taskId: Long,
        newStatus: TaskStatus,
        resultObservations: String
    ): Result<Pair<ManagementTaskEntity, String>> {
        if (newStatus == TaskStatus.CANCELADO) {
            return Result.failure(IllegalArgumentException("Solo Gerencia puede cancelar un encargo."))
        }
        val current = database.managementTaskDao().getById(taskId)
            ?: return Result.failure(IllegalArgumentException("Encargo no encontrado."))

        val updatedLocal = current.copy(
            statusCode = newStatus.apiCode,
            statusLabel = newStatus.displayName,
            sellerResult = resultObservations.trim().ifBlank { current.sellerResult },
            pendingStatusSync = true,
            syncStatus = SyncStatus.PENDING,
            syncError = "",
            updatedAt = System.currentTimeMillis()
        )
        database.managementTaskDao().upsert(updatedLocal)

        if (!connectivityMonitor.refreshNow() || sessionStore.getAccessToken().isNullOrBlank()) {
            return Result.success(
                updatedLocal to "Estado del encargo guardado localmente (pendiente de sincronización)."
            )
        }
        return pushSingleTaskStatus(updatedLocal)
    }

    suspend fun syncPendingTaskUpdates(): Triple<Int, Int, Int> {
        val pending = database.managementTaskDao().getPendingStatusUpdates()
        var synced = 0
        var errors = 0
        for (task in pending) {
            val res = pushSingleTaskStatus(task)
            val entity = res.getOrNull()?.first
            if (entity?.syncStatus == SyncStatus.SYNCED) synced++ else errors++
        }
        return Triple(synced, 0, errors)
    }

    private suspend fun pushSingleTaskStatus(task: ManagementTaskEntity): Result<Pair<ManagementTaskEntity, String>> {
        return try {
            val response = apiService.updateManagementTaskStatus(
                taskId = task.remoteId,
                request = ManagementTaskStatusRequest(
                    estado = task.statusCode,
                    resultado = task.sellerResult
                )
            )
            if (response.isSuccessful) {
                val dto = response.body()?.task
                val synced = dto?.toEntity() ?: task.copy(
                    pendingStatusSync = false,
                    syncStatus = SyncStatus.SYNCED,
                    syncError = ""
                )
                database.managementTaskDao().upsert(synced)
                Result.success(synced to "Encargo ${synced.code} actualizado en Django (${synced.statusLabel}).")
            } else {
                val errBody = runCatching { response.errorBody()?.string() }.getOrNull()
                val msg = ApiErrorParser.parseHttpError(response.code(), errBody)
                val errored = task.copy(
                    pendingStatusSync = false,
                    syncStatus = SyncStatus.ERROR,
                    syncError = msg
                )
                database.managementTaskDao().upsert(errored)
                Result.success(errored to "Rechazado por Django: $msg")
            }
        } catch (t: Throwable) {
            val msg = ApiErrorParser.parseThrowable(t, sessionStore.getApiBaseUrl())
            val pending = task.copy(
                pendingStatusSync = true,
                syncStatus = SyncStatus.PENDING,
                syncError = msg
            )
            database.managementTaskDao().upsert(pending)
            Result.success(pending to "Guardado localmente (pendiente de sincronización).")
        }
    }

    private fun LoadRequestDto.toEntity(): LoadRequestEntity {
        val qtyModified = lineas.any { line ->
            val sol = Formatters.parseDecimal(line.cantidadSolicitada)
            val apr = Formatters.parseDecimal(line.cantidadAprobada)
            sol != null && apr != null && sol.compareTo(apr) != 0
        }
        val routeModified = !rutaAprobada.isNullOrBlank() &&
            !rutaSolicitada.isNullOrBlank() &&
            !rutaAprobada.equals(rutaSolicitada, ignoreCase = true)

        val resolvedStatusLabel = statusLabelFallback(estado, estadoLabel)
        return LoadRequestEntity(
            remoteId = id,
            code = codigo.ifBlank { "SOL-$id" },
            mobileUuid = mobileUuid.orEmpty(),
            vehicleName = vehiculoNombre.orEmpty(),
            sellerName = vendedorNombre.orEmpty(),
            requestedRoute = rutaSolicitada.orEmpty(),
            requestedRouteLabel = rutaSolicitadaLabel?.takeIf { it.isNotBlank() }
                ?: CustomerRoute.fromCode(rutaSolicitada).displayName,
            approvedRoute = rutaAprobada.orEmpty(),
            approvedRouteLabel = rutaAprobadaLabel.orEmpty(),
            workModality = modalidadJornada.orEmpty(),
            workModalityLabel = modalidadLabel?.takeIf { it.isNotBlank() }
                ?: WorkModality.fromCode(modalidadJornada).displayName,
            requestedDate = fechaSolicitada,
            observations = observaciones.orEmpty(),
            statusCode = estado,
            statusLabel = resolvedStatusLabel,
            managementInstructions = instruccionesGerencia.orEmpty(),
            approvedByName = aprobadoPorNombre.orEmpty(),
            warehouseNotes = notasBodega.orEmpty(),
            remoteCargaId = cargaId,
            linesJson = gson.toJson(lineas),
            modifiedByManagement = qtyModified || routeModified,
            updatedAt = System.currentTimeMillis()
        )
    }

    private fun statusLabelFallback(code: String, rawLabel: String?): String {
        if (!rawLabel.isNullOrBlank()) return rawLabel
        return LoadRequestStatus.fromCode(code).displayName
    }

    private fun ManagementTaskDto.toEntity(): ManagementTaskEntity {
        return ManagementTaskEntity(
            remoteId = id,
            code = codigo.ifBlank { "ENC-$id" },
            subject = asunto,
            description = descripcion.orEmpty(),
            instructions = instrucciones.orEmpty(),
            observations = observaciones.orEmpty(),
            routeDestination = rutaDestino.orEmpty(),
            scheduledDate = fechaPrevista,
            vehicleName = vehiculoNombre.orEmpty(),
            assignedByName = asignadoPorNombre.orEmpty(),
            statusCode = estado,
            statusLabel = estadoLabel?.takeIf { it.isNotBlank() } ?: TaskStatus.fromCode(estado).displayName,
            sellerResult = resultadoVendedor.orEmpty(),
            linesJson = gson.toJson(lineas),
            pendingStatusSync = false,
            syncStatus = SyncStatus.SYNCED,
            syncError = "",
            updatedAt = System.currentTimeMillis()
        )
    }
}
