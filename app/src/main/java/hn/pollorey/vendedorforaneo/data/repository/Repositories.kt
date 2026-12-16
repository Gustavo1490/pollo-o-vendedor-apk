package hn.pollorey.vendedorforaneo.data.repository

import androidx.room.withTransaction
import com.google.gson.Gson
import hn.pollorey.vendedorforaneo.core.network.ConnectivityMonitor
import hn.pollorey.vendedorforaneo.core.session.SecureSessionStore
import hn.pollorey.vendedorforaneo.core.utils.Formatters
import hn.pollorey.vendedorforaneo.data.local.PolloReyDatabase
import hn.pollorey.vendedorforaneo.data.local.dao.InvoiceWithItems
import hn.pollorey.vendedorforaneo.data.local.dao.ListaZonaWithClientes
import hn.pollorey.vendedorforaneo.data.local.entity.CategoryEntity
import hn.pollorey.vendedorforaneo.data.local.entity.CustomerEntity
import hn.pollorey.vendedorforaneo.data.local.entity.CxcPaymentEntity
import hn.pollorey.vendedorforaneo.data.local.entity.InventoryMovementEntity
import hn.pollorey.vendedorforaneo.data.local.entity.InvoiceEntity
import hn.pollorey.vendedorforaneo.data.local.entity.InvoiceItemEntity
import hn.pollorey.vendedorforaneo.data.local.entity.ListaZonaClienteCrossRef
import hn.pollorey.vendedorforaneo.data.local.entity.ListaZonaEntity
import hn.pollorey.vendedorforaneo.data.local.entity.PrecioEspecialClienteEntity
import hn.pollorey.vendedorforaneo.data.local.entity.PrinterConfigEntity
import hn.pollorey.vendedorforaneo.data.local.entity.ProductEntity
import hn.pollorey.vendedorforaneo.data.local.entity.RouteEntity
import hn.pollorey.vendedorforaneo.data.local.entity.RouteLoadItemEntity
import hn.pollorey.vendedorforaneo.data.local.entity.SellerSessionEntity
import hn.pollorey.vendedorforaneo.data.local.entity.SpecialProductRequestEntity
import hn.pollorey.vendedorforaneo.data.remote.ApiErrorParser
import hn.pollorey.vendedorforaneo.data.remote.MobileApiService
import hn.pollorey.vendedorforaneo.data.remote.dto.CashCountDeclarationDto
import hn.pollorey.vendedorforaneo.data.remote.dto.CustomerCreateRequest
import hn.pollorey.vendedorforaneo.data.remote.dto.CustomerCreateResponse
import hn.pollorey.vendedorforaneo.data.remote.dto.CustomerDto
import hn.pollorey.vendedorforaneo.data.remote.dto.CustomerFavoriteToggleRequest
import hn.pollorey.vendedorforaneo.data.remote.dto.ListaZonaDto
import hn.pollorey.vendedorforaneo.data.remote.dto.ListaZonaUpsertRequest
import hn.pollorey.vendedorforaneo.data.remote.dto.CxcPaymentUploadRequest
import hn.pollorey.vendedorforaneo.data.remote.dto.FinishRouteRequest
import hn.pollorey.vendedorforaneo.data.remote.dto.GeneralProductDto
import hn.pollorey.vendedorforaneo.data.remote.dto.InvoiceLineUploadRequest
import hn.pollorey.vendedorforaneo.data.remote.dto.InvoiceUploadRequest
import hn.pollorey.vendedorforaneo.data.remote.dto.LoginRequest
import hn.pollorey.vendedorforaneo.data.remote.dto.ReturnItemQuantityDto
import hn.pollorey.vendedorforaneo.data.remote.dto.SpecialProductRequestCreateBody
import hn.pollorey.vendedorforaneo.data.remote.dto.SpecialProductRequestDto
import hn.pollorey.vendedorforaneo.data.remote.dto.TransferCreateItemRequest
import hn.pollorey.vendedorforaneo.data.remote.dto.TransferCreateRequest
import hn.pollorey.vendedorforaneo.data.remote.dto.TransferDto
import hn.pollorey.vendedorforaneo.domain.fiscal.FiscalDocumentConfigProvider
import hn.pollorey.vendedorforaneo.domain.model.CashCountDeclaration
import hn.pollorey.vendedorforaneo.domain.model.CreateInvoiceRequest
import hn.pollorey.vendedorforaneo.domain.model.CustomerRoute
import hn.pollorey.vendedorforaneo.domain.model.CustomerZone
import hn.pollorey.vendedorforaneo.domain.model.DocumentType
import hn.pollorey.vendedorforaneo.domain.model.DomainCalculations
import hn.pollorey.vendedorforaneo.domain.model.InventoryMovementType
import hn.pollorey.vendedorforaneo.domain.model.PaymentMethod
import hn.pollorey.vendedorforaneo.domain.model.PrintStatus
import hn.pollorey.vendedorforaneo.domain.model.ReturnLineDeclaration
import hn.pollorey.vendedorforaneo.domain.model.RouteSettlementSummary
import hn.pollorey.vendedorforaneo.domain.model.RouteStatus
import hn.pollorey.vendedorforaneo.domain.model.SettlementInventoryRow
import hn.pollorey.vendedorforaneo.domain.model.SyncStatus
import hn.pollorey.vendedorforaneo.domain.model.TransferRequestItem
import hn.pollorey.vendedorforaneo.domain.model.UnitOfMeasure
import hn.pollorey.vendedorforaneo.domain.model.WarehouseStockItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.math.BigDecimal
import java.util.Locale
import java.util.UUID

class SessionRepository(
    private val database: PolloReyDatabase,
    private val apiService: MobileApiService,
    private val sessionStore: SecureSessionStore,
    private val connectivityMonitor: ConnectivityMonitor,
    private val gson: Gson
) {
    fun observeSession(): Flow<SellerSessionEntity?> = database.sessionDao().observeSession()

    suspend fun getSession(): SellerSessionEntity? = database.sessionDao().getSession()

    fun hasOfflineAuthorizedSession(): Boolean = sessionStore.hasAuthenticatedOnline()

    /**
     * Autenticación contra POST /api/mobile/v1/auth/login/.
     * Nunca guarda la contraseña en texto plano; almacena JWT en Android Keystore.
     */
    suspend fun loginOnline(username: String, password: String): Result<SellerSessionEntity> {
        val cleanUser = username.trim()
        if (cleanUser.isEmpty() || password.isEmpty()) {
            return Result.failure(IllegalArgumentException("Ingrese usuario y contraseña de Depósito Olanchito."))
        }
        if (!connectivityMonitor.refreshNow()) {
            return Result.failure(
                IllegalStateException(
                    "Sin conexión a Internet/Wi-Fi. La primera autenticación requiere conexión con el servidor Django."
                )
            )
        }

        return try {
            val response = apiService.login(LoginRequest(username = cleanUser, password = password))
            if (!response.isSuccessful) {
                val errBody = runCatching { response.errorBody()?.string() }.getOrNull()
                return Result.failure(IllegalStateException(ApiErrorParser.parseHttpError(response.code(), errBody)))
            }
            val body = response.body()
                ?: return Result.failure(IllegalStateException("Respuesta vacía del servidor de autenticación."))

            sessionStore.saveTokens(accessToken = body.access, refreshToken = body.refresh)

            val vehicleLabel = body.vehiculoAsignado?.let {
                "${it.nombre} (${it.codigo})"
            } ?: "Sin vehículo asignado"

            val session = SellerSessionEntity(
                id = 1,
                username = body.user.username,
                sellerName = body.vendedor.nombre.ifBlank { body.user.fullName },
                vehicleId = vehicleLabel,
                workDate = Formatters.todayIso(),
                isLoggedIn = true,
                lastLoginAt = System.currentTimeMillis(),
                remoteUserId = body.user.id,
                roleCode = body.rol?.code.orEmpty(),
                roleName = body.rol?.name.orEmpty(),
                remoteVehicleId = body.vehiculoAsignado?.id ?: 0L,
                vehicleCode = body.vehiculoAsignado?.codigo.orEmpty(),
                pointOfSaleName = body.puntoVenta?.name.orEmpty(),
                permissionsJson = gson.toJson(body.permisos.orEmpty()),
                offlineAuthorized = true
            )
            database.sessionDao().upsertSession(session)

            // Refrescar perfil oficial (/users/me/) para confirmar permisos y vehículo
            runCatching { refreshProfileFromServer() }

            Result.success(database.sessionDao().getSession() ?: session)
        } catch (t: Throwable) {
            Result.failure(IllegalStateException(ApiErrorParser.parseThrowable(t, sessionStore.getApiBaseUrl()), t))
        }
    }

    /**
     * Permite continuar en modo offline solo si el vendedor ya se autenticó previamente con Django.
     */
    suspend fun resumeOfflineSession(): Result<SellerSessionEntity> {
        val saved = database.sessionDao().getSession()
        if (saved == null || !saved.offlineAuthorized || !sessionStore.hasAuthenticatedOnline()) {
            return Result.failure(
                IllegalStateException("Debe iniciar sesión en línea al menos una vez antes de usar el modo offline.")
            )
        }
        val resumed = saved.copy(
            isLoggedIn = true,
            workDate = Formatters.todayIso()
        )
        database.sessionDao().upsertSession(resumed)
        return Result.success(resumed)
    }

    suspend fun refreshProfileFromServer(): Result<SellerSessionEntity> {
        val current = database.sessionDao().getSession()
            ?: return Result.failure(IllegalStateException("No hay sesión activa."))
        return try {
            val response = apiService.getMyProfile()
            if (!response.isSuccessful) {
                val errBody = runCatching { response.errorBody()?.string() }.getOrNull()
                return Result.failure(IllegalStateException(ApiErrorParser.parseHttpError(response.code(), errBody)))
            }
            val body = response.body() ?: return Result.success(current)
            val vehicleLabel = body.vehiculoAsignado?.let { "${it.nombre} (${it.codigo})" } ?: current.vehicleId
            val updated = current.copy(
                sellerName = body.vendedor.nombre.ifBlank { body.user.fullName },
                remoteUserId = body.user.id,
                roleCode = body.rol?.code.orEmpty(),
                roleName = body.rol?.name.orEmpty(),
                remoteVehicleId = body.vehiculoAsignado?.id ?: 0L,
                vehicleCode = body.vehiculoAsignado?.codigo.orEmpty(),
                vehicleId = vehicleLabel,
                pointOfSaleName = body.puntoVenta?.name.orEmpty(),
                permissionsJson = gson.toJson(body.permisos.orEmpty())
            )
            database.sessionDao().upsertSession(updated)
            Result.success(updated)
        } catch (t: Throwable) {
            Result.failure(IllegalStateException(ApiErrorParser.parseThrowable(t, sessionStore.getApiBaseUrl()), t))
        }
    }

    suspend fun logout() {
        if (connectivityMonitor.refreshNow() && !sessionStore.getAccessToken().isNullOrBlank()) {
            runCatching { apiService.logout() }
        }
        clearLocalSessionAndOperationalData()
    }

    suspend fun clearLocalSessionAndOperationalData() {
        sessionStore.clearTokens()
        sessionStore.resetIncrementalCursors()
        val current = database.sessionDao().getSession()
        if (current != null) {
            database.sessionDao().upsertSession(current.copy(isLoggedIn = false, offlineAuthorized = false))
        } else {
            database.sessionDao().logout()
        }
        database.clearOperationalData()
    }
}

class CatalogRepository(
    private val database: PolloReyDatabase,
    private val apiService: MobileApiService,
    private val sessionStore: SecureSessionStore,
    private val connectivityMonitor: ConnectivityMonitor
) {
    fun observeCategories(): Flow<List<CategoryEntity>> = database.categoryDao().observeActive()

    fun observeAllProducts(): Flow<List<ProductEntity>> = database.productDao().observeAll()

    fun observeActiveProducts(): Flow<List<ProductEntity>> = database.productDao().observeActive()

    fun observeAllSpecialPrices(): Flow<List<PrecioEspecialClienteEntity>> =
        database.specialPriceDao().observeAll()

    fun observeSpecialPricesForCustomer(clienteId: Long): Flow<List<PrecioEspecialClienteEntity>> =
        database.specialPriceDao().observeForCustomer(clienteId)

    suspend fun syncCatalogFromServer(forceFull: Boolean = false): Result<String> {
        if (!connectivityMonitor.refreshNow()) {
            return Result.failure(IllegalStateException("Sin conexión. Mostrando catálogo local guardado en el dispositivo."))
        }
        if (forceFull) {
            sessionStore.resetIncrementalCursors()
        }

        return try {
            var categoriesCount = 0
            var productsCount = 0
            var customersCount = 0
            var specialPricesCount = 0
            val collectedSpecialPrices = linkedMapOf<Pair<Long, Long>, PrecioEspecialClienteEntity>()
            var receivedSpecialPricesPayload = false

            // 1. Categorías
            val catResp = apiService.getCategories(
                updatedAfter = if (forceFull) null else sessionStore.getLastCategoriesSync()
            )
            if (!catResp.isSuccessful) {
                val err = runCatching { catResp.errorBody()?.string() }.getOrNull()
                return Result.failure(IllegalStateException(ApiErrorParser.parseHttpError(catResp.code(), err)))
            }
            catResp.body()?.let { body ->
                val entities = body.results.map { dto ->
                    CategoryEntity(
                        id = dto.id,
                        name = dto.nombre,
                        isActive = dto.activa,
                        pendingReview = dto.pendienteRevision,
                        updatedAtIso = dto.actualizadoEn.orEmpty()
                    )
                }
                if (entities.isNotEmpty()) {
                    database.categoryDao().upsertAll(entities)
                }
                categoriesCount = entities.size
                body.serverTime?.let { sessionStore.setLastCategoriesSync(it) }
            }

            // 2. Productos activos completos (sin filtrar por cliente ni ruta, limpiando obsoletos)
            val prodResp = apiService.getProducts(updatedAfter = null)
            if (!prodResp.isSuccessful) {
                val err = runCatching { prodResp.errorBody()?.string() }.getOrNull()
                return Result.failure(IllegalStateException(ApiErrorParser.parseHttpError(prodResp.code(), err)))
            }
            prodResp.body()?.let { body ->
                val now = System.currentTimeMillis()
                // Solo guardar productos con existencia disponible en Bodega (existencia_bodega > 0)
                val availableProducts = body.results.filter { dto ->
                    (Formatters.parseDecimal(dto.existenciaBodega) ?: BigDecimal.ZERO) > BigDecimal.ZERO
                }
                val receivedRemoteIds = availableProducts.map { it.id }
                database.withTransaction {
                    database.productDao().deleteLocalWithoutRemote()
                    if (receivedRemoteIds.isEmpty()) {
                        database.productDao().deleteAll()
                    } else {
                        database.productDao().deleteNotInRemoteIds(receivedRemoteIds)
                    }
                    for (dto in availableProducts) {
                        val existing = database.productDao().getByRemoteId(dto.id)
                            ?: database.productDao().getByExactCode(dto.codigo)
                        val parsedPrice = Formatters.parseDecimal(dto.precioVigente) ?: BigDecimal.ZERO
                        val parsedMinPrice = Formatters.scaleMoney(
                            Formatters.parseDecimal(dto.precioMinimo) ?: BigDecimal.ZERO
                        )
                        val parsedWarehouseStock = Formatters.scaleQuantity(
                            Formatters.parseDecimal(dto.existenciaBodega) ?: BigDecimal.ZERO
                        )
                        val unit = UnitOfMeasure.fromBackend(dto.unidad, dto.unidadMedida)
                        val unitCode = dto.unidadMedida?.trim()?.uppercase()?.ifBlank { unit.apiCode } ?: unit.apiCode

                        if (existing != null) {
                            database.productDao().update(
                                existing.copy(
                                    remoteId = dto.id,
                                    code = dto.codigo, // Conserva exactamente el código de Django
                                    name = dto.descripcion,
                                    description = dto.categoriaNombre.orEmpty(),
                                    unitPrice = Formatters.scaleMoney(parsedPrice),
                                    minPrice = parsedMinPrice,
                                    unitOfMeasure = unit,
                                    unitCode = unitCode,
                                    usesDecimals = dto.usaDecimales,
                                    warehouseStock = parsedWarehouseStock,
                                    categoryId = dto.categoriaId,
                                    categoryName = dto.categoriaNombre.orEmpty(),
                                    isActive = true,
                                    remoteUpdatedAt = dto.actualizadoEn.orEmpty(),
                                    updatedAt = now
                                )
                            )
                        } else {
                            database.productDao().insert(
                                ProductEntity(
                                    remoteId = dto.id,
                                    code = dto.codigo,
                                    name = dto.descripcion,
                                    description = dto.categoriaNombre.orEmpty(),
                                    unitPrice = Formatters.scaleMoney(parsedPrice),
                                    minPrice = parsedMinPrice,
                                    unitOfMeasure = unit,
                                    unitCode = unitCode,
                                    usesDecimals = dto.usaDecimales,
                                    warehouseStock = parsedWarehouseStock,
                                    categoryId = dto.categoriaId,
                                    categoryName = dto.categoriaNombre.orEmpty(),
                                    isActive = true,
                                    remoteUpdatedAt = dto.actualizadoEn.orEmpty(),
                                    createdAt = now,
                                    updatedAt = now
                                )
                            )
                        }
                    }
                }
                body.preciosEspeciales?.let { spList ->
                    receivedSpecialPricesPayload = true
                    for (sp in spList) {
                        val cId = sp.clienteId ?: continue
                        val price = Formatters.parseDecimal(sp.precioEspecial) ?: continue
                        if (price > BigDecimal.ZERO) {
                            collectedSpecialPrices[cId to sp.productoId] = PrecioEspecialClienteEntity(
                                clienteId = cId,
                                productoId = sp.productoId,
                                precioEspecial = Formatters.scaleMoney(price),
                                actualizadoEn = sp.actualizadoEn.orEmpty()
                            )
                        }
                    }
                }
                productsCount = availableProducts.size
                body.serverTime?.let { sessionStore.setLastProductsSync(it) }
            }

            // 3. Todos los clientes (todas las zonas y rutas)
            val custResp = apiService.getCustomers(updatedAfter = null)
            if (!custResp.isSuccessful) {
                val err = runCatching { custResp.errorBody()?.string() }.getOrNull()
                return Result.failure(IllegalStateException(ApiErrorParser.parseHttpError(custResp.code(), err)))
            }
            custResp.body()?.let { body ->
                database.withTransaction {
                    for (dto in body.results) {
                        upsertCustomerFromDto(dto)
                        dto.preciosEspeciales?.let { nestedList ->
                            receivedSpecialPricesPayload = true
                            for (sp in nestedList) {
                                val cId = sp.clienteId ?: dto.id
                                val price = Formatters.parseDecimal(sp.precioEspecial) ?: continue
                                if (price > BigDecimal.ZERO) {
                                    collectedSpecialPrices[cId to sp.productoId] = PrecioEspecialClienteEntity(
                                        clienteId = cId,
                                        productoId = sp.productoId,
                                        precioEspecial = Formatters.scaleMoney(price),
                                        actualizadoEn = sp.actualizadoEn.orEmpty()
                                    )
                                }
                            }
                        }
                    }
                }
                body.preciosEspeciales?.let { spList ->
                    receivedSpecialPricesPayload = true
                    for (sp in spList) {
                        val cId = sp.clienteId ?: continue
                        val price = Formatters.parseDecimal(sp.precioEspecial) ?: continue
                        if (price > BigDecimal.ZERO) {
                            collectedSpecialPrices[cId to sp.productoId] = PrecioEspecialClienteEntity(
                                clienteId = cId,
                                productoId = sp.productoId,
                                precioEspecial = Formatters.scaleMoney(price),
                                actualizadoEn = sp.actualizadoEn.orEmpty()
                            )
                        }
                    }
                }
                customersCount = body.results.size
                body.serverTime?.let { sessionStore.setLastCustomersSync(it) }
            }

            // 4. Precios especiales por cliente (endpoint dedicado con respaldo silencioso si el backend los embebe o aún no lo expone)
            runCatching {
                val spResp = apiService.getSpecialPrices().let { first ->
                    if (first.code() == 404) apiService.getSpecialPricesAlt() else first
                }
                if (spResp.isSuccessful) {
                    receivedSpecialPricesPayload = true
                    spResp.body()?.results.orEmpty().forEach { sp ->
                        val cId = sp.clienteId ?: return@forEach
                        val price = Formatters.parseDecimal(sp.precioEspecial) ?: return@forEach
                        if (price > BigDecimal.ZERO) {
                            collectedSpecialPrices[cId to sp.productoId] = PrecioEspecialClienteEntity(
                                clienteId = cId,
                                productoId = sp.productoId,
                                precioEspecial = Formatters.scaleMoney(price),
                                actualizadoEn = sp.actualizadoEn.orEmpty()
                            )
                        }
                    }
                }
            }

            if (receivedSpecialPricesPayload) {
                val specialEntities = collectedSpecialPrices.values.toList()
                database.withTransaction {
                    database.specialPriceDao().deleteAll()
                    if (specialEntities.isNotEmpty()) {
                        database.specialPriceDao().upsertAll(specialEntities)
                    }
                }
                specialPricesCount = specialEntities.size
            }

            // 5. Listas personalizadas por zona (respaldo silencioso si el backend aún no expone el endpoint)
            runCatching {
                val listsResp = apiService.getZoneLists()
                if (listsResp.isSuccessful) {
                    val remoteLists = listsResp.body()?.results.orEmpty()
                    database.withTransaction {
                        for (dto in remoteLists) {
                            upsertZoneListFromDto(dto)
                        }
                    }
                }
            }

            val specialSuffix = if (specialPricesCount > 0) ", $specialPricesCount precios esp." else ""
            Result.success(
                "Catálogo actualizado: $productsCount prod., $categoriesCount cat., $customersCount clientes$specialSuffix."
            )
        } catch (t: Throwable) {
            Result.failure(IllegalStateException(ApiErrorParser.parseThrowable(t, sessionStore.getApiBaseUrl()), t))
        }
    }

    private suspend fun upsertCustomerFromDto(dto: CustomerDto) {
        val byRemote = database.customerDao().getByRemoteId(dto.id)
        val byUuid = if (byRemote == null && !dto.mobileUuid.isNullOrBlank()) {
            database.customerDao().getByMobileUuid(dto.mobileUuid)
        } else null
        val existing = byRemote ?: byUuid

        val parsedBalance = dto.saldoPendiente?.toBigDecimalOrNull() ?: BigDecimal.ZERO
        val parsedCreditLimit = dto.limiteCredito?.toBigDecimalOrNull() ?: BigDecimal.ZERO
        val parsedDiscount = dto.descuentoPorcentaje?.toBigDecimalOrNull() ?: BigDecimal.ZERO
        val parsedRtn = dto.rtn.orEmpty().trim()

        val parsedZone = dto.zona?.trim()?.ifBlank { null }
        val parsedRoute = dto.ruta?.trim()?.ifBlank { null }
        val isCreditAuthorized = dto.creditoAutorizado ?: !dto.soloContado

        if (existing != null) {
            // Nunca sobrescribir silenciosamente un cliente con cambios/pendientes locales sin sincronizar
            if (existing.syncStatus == SyncStatus.PENDING || existing.syncStatus == SyncStatus.CONFLICT) {
                if (existing.remoteId == null) {
                    database.customerDao().update(
                        existing.copy(
                            remoteId = dto.id,
                            remoteCode = dto.codigo.orEmpty(),
                            zone = parsedZone ?: existing.zone,
                            route = parsedRoute ?: existing.route,
                            syncStatus = SyncStatus.SYNCED,
                            syncError = "",
                            remoteUpdatedAt = dto.actualizadoEn.orEmpty(),
                            identityOrRtn = parsedRtn.ifBlank { existing.identityOrRtn },
                            cxcBalance = parsedBalance,
                            creditLimit = parsedCreditLimit,
                            discountPercent = parsedDiscount,
                            isCashOnly = dto.soloContado,
                            creditoAutorizado = isCreditAuthorized
                        )
                    )
                    database.invoiceDao().linkRemoteCustomerId(existing.id, dto.id)
                }
                return
            }
            database.customerDao().update(
                existing.copy(
                    remoteId = dto.id,
                    remoteCode = dto.codigo.orEmpty(),
                    mobileUuid = dto.mobileUuid ?: existing.mobileUuid,
                    name = dto.nombre,
                    identityOrRtn = parsedRtn.ifBlank { existing.identityOrRtn },
                    phone = dto.telefono.orEmpty(),
                    zone = parsedZone ?: existing.zone,
                    route = parsedRoute ?: existing.route,
                    address = dto.direccion.orEmpty(),
                    isActive = dto.activo,
                    syncStatus = SyncStatus.SYNCED,
                    syncError = "",
                    remoteUpdatedAt = dto.actualizadoEn.orEmpty(),
                    cxcBalance = parsedBalance,
                    creditLimit = parsedCreditLimit,
                    discountPercent = parsedDiscount,
                    isCashOnly = dto.soloContado,
                    creditoAutorizado = isCreditAuthorized,
                    isFavorito = if (existing.favoritoSyncPending) existing.isFavorito else (dto.isFavorito ?: existing.isFavorito)
                )
            )
        } else {
            database.customerDao().insert(
                CustomerEntity(
                    remoteId = dto.id,
                    remoteCode = dto.codigo.orEmpty(),
                    mobileUuid = dto.mobileUuid.orEmpty(),
                    name = dto.nombre,
                    identityOrRtn = parsedRtn,
                    phone = dto.telefono.orEmpty(),
                    zone = parsedZone ?: CustomerZone.ZONA_24_DE_MAYO.apiCode,
                    route = parsedRoute ?: CustomerRoute.OLANCHITO.apiCode,
                    address = dto.direccion.orEmpty(),
                    isActive = dto.activo,
                    syncStatus = SyncStatus.SYNCED,
                    remoteUpdatedAt = dto.actualizadoEn.orEmpty(),
                    cxcBalance = parsedBalance,
                    creditLimit = parsedCreditLimit,
                    discountPercent = parsedDiscount,
                    isCashOnly = dto.soloContado,
                    creditoAutorizado = isCreditAuthorized,
                    isFavorito = dto.isFavorito ?: false,
                    favoritoSyncPending = false
                )
            )
        }
    }

    private suspend fun upsertZoneListFromDto(dto: ListaZonaDto) {
        val byRemote = dto.id?.let { database.listaZonaDao().getByRemoteId(it) }
        val byUuid = if (byRemote == null && !dto.mobileUuid.isNullOrBlank()) {
            database.listaZonaDao().getByMobileUuid(dto.mobileUuid)
        } else null
        val existing = byRemote ?: byUuid

        // Nunca sobrescribir una lista editada localmente pendiente de sincronizar
        if (existing != null && existing.syncStatus == SyncStatus.PENDING) {
            return
        }

        val listId = if (existing != null) {
            val updated = existing.copy(
                remoteId = dto.id ?: existing.remoteId,
                mobileUuid = dto.mobileUuid?.ifBlank { existing.mobileUuid } ?: existing.mobileUuid,
                nombre = dto.nombre,
                zonaCodigo = dto.zonaCodigo.orEmpty(),
                descripcion = dto.descripcion.orEmpty(),
                orden = dto.orden ?: existing.orden,
                activa = dto.activa ?: true,
                syncStatus = SyncStatus.SYNCED,
                syncError = "",
                updatedAt = System.currentTimeMillis()
            )
            database.listaZonaDao().updateList(updated)
            updated.id
        } else {
            database.listaZonaDao().insertList(
                ListaZonaEntity(
                    remoteId = dto.id,
                    mobileUuid = dto.mobileUuid?.ifBlank { null } ?: UUID.randomUUID().toString(),
                    nombre = dto.nombre,
                    zonaCodigo = dto.zonaCodigo.orEmpty(),
                    descripcion = dto.descripcion.orEmpty(),
                    orden = dto.orden ?: 0,
                    activa = dto.activa ?: true,
                    syncStatus = SyncStatus.SYNCED,
                    syncError = ""
                )
            )
        }

        val resolvedCustomerIds = mutableListOf<Long>()
        dto.clienteIds.orEmpty().forEach { remoteCustId ->
            database.customerDao().getByRemoteId(remoteCustId)?.let { resolvedCustomerIds.add(it.id) }
        }
        dto.clienteUuids.orEmpty().forEach { custUuid ->
            if (custUuid.isNotBlank()) {
                database.customerDao().getByMobileUuid(custUuid)?.let { resolvedCustomerIds.add(it.id) }
            }
        }
        database.listaZonaDao().deleteAllCrossRefsForList(listId)
        val crossRefs = resolvedCustomerIds.distinct().mapIndexed { index, localCustId ->
            ListaZonaClienteCrossRef(listaId = listId, clienteId = localCustId, orden = index)
        }
        if (crossRefs.isNotEmpty()) {
            database.listaZonaDao().insertCrossRefs(crossRefs)
        }
    }

    fun observeSpecialProductRequests(): Flow<List<SpecialProductRequestEntity>> =
        database.specialProductRequestDao().observeAll()

    suspend fun searchGeneralProducts(query: String): Result<List<GeneralProductDto>> {
        if (!connectivityMonitor.refreshNow()) {
            return Result.failure(IllegalStateException("Sin conexión. Conéctese a internet para buscar en el catálogo maestro."))
        }
        return try {
            val cleanQuery = query.trim().ifBlank { null }
            val resp = apiService.searchGeneralProducts(query = cleanQuery)
            if (!resp.isSuccessful) {
                val err = runCatching { resp.errorBody()?.string() }.getOrNull()
                return Result.failure(IllegalStateException(ApiErrorParser.parseHttpError(resp.code(), err)))
            }
            val list = resp.body()?.results.orEmpty()
            Result.success(list)
        } catch (t: Throwable) {
            Result.failure(IllegalStateException(ApiErrorParser.parseThrowable(t, sessionStore.getApiBaseUrl()), t))
        }
    }

    suspend fun fetchSpecialProductRequestsFromServer(): Result<List<SpecialProductRequestEntity>> {
        if (!connectivityMonitor.refreshNow()) {
            return Result.failure(IllegalStateException("Sin conexión. Mostrando historial local."))
        }
        return try {
            val resp = apiService.getSpecialProductRequests()
            if (!resp.isSuccessful) {
                val err = runCatching { resp.errorBody()?.string() }.getOrNull()
                return Result.failure(IllegalStateException(ApiErrorParser.parseHttpError(resp.code(), err)))
            }
            val dtos = resp.body()?.results.orEmpty()
            val saved = mutableListOf<SpecialProductRequestEntity>()
            database.withTransaction {
                for (dto in dtos) {
                    saved.add(upsertSpecialRequestFromDto(dto))
                }
            }
            Result.success(saved)
        } catch (t: Throwable) {
            Result.failure(IllegalStateException(ApiErrorParser.parseThrowable(t, sessionStore.getApiBaseUrl()), t))
        }
    }

    suspend fun submitSpecialProductRequest(
        productId: Long?,
        productCode: String?,
        productName: String,
        quantity: BigDecimal,
        note: String
    ): Result<SpecialProductRequestEntity> {
        val cleanName = productName.trim()
        if (cleanName.isEmpty()) {
            return Result.failure(IllegalArgumentException("Seleccione un producto o escriba el nombre del producto solicitado."))
        }
        if (quantity <= BigDecimal.ZERO) {
            return Result.failure(IllegalArgumentException("La cantidad deseada debe ser mayor a cero."))
        }

        val uuid = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val local = SpecialProductRequestEntity(
            mobileUuid = uuid,
            productId = productId,
            productCode = productCode.orEmpty().trim(),
            productName = cleanName,
            desiredQuantity = Formatters.scaleQuantity(quantity),
            note = note.trim(),
            statusCode = "pendiente",
            statusLabel = "Pendiente de Gerencia",
            syncStatus = SyncStatus.PENDING,
            createdAt = now,
            updatedAt = now
        )
        val localId = database.specialProductRequestDao().insert(local)
        val savedLocal = local.copy(id = localId)

        if (!connectivityMonitor.refreshNow()) {
            val errEntity = savedLocal.copy(
                syncStatus = SyncStatus.ERROR,
                syncError = "Sin conexión. La solicitud se guardó en historial local."
            )
            database.specialProductRequestDao().update(errEntity)
            return Result.failure(IllegalStateException("Sin conexión a internet para enviar la solicitud a Gerencia."))
        }

        return try {
            val resp = apiService.createSpecialProductRequest(
                SpecialProductRequestCreateBody(
                    productoId = productId,
                    productoCodigo = productCode?.trim()?.ifBlank { null },
                    productoNombre = cleanName,
                    cantidadDeseada = Formatters.apiDecimal3(quantity),
                    nota = note.trim(),
                    mobileUuid = uuid
                )
            )
            if (resp.isSuccessful) {
                val dto = resp.body()?.solicitud
                val updated = if (dto != null) {
                    savedLocal.copy(
                        remoteId = dto.id,
                        code = dto.codigo.orEmpty(),
                        statusCode = dto.estado?.ifBlank { "pendiente" } ?: "pendiente",
                        statusLabel = dto.estadoLabel?.ifBlank { "Pendiente de Gerencia" } ?: "Pendiente de Gerencia",
                        managementResponse = dto.respuestaGerencia.orEmpty(),
                        estimatedArrivalDate = dto.fechaEstimadaLlegada.orEmpty(),
                        enabledInWarehouse = dto.habilitadoEnBodega,
                        syncStatus = SyncStatus.SYNCED,
                        syncError = "",
                        updatedAt = System.currentTimeMillis()
                    )
                } else {
                    savedLocal.copy(
                        syncStatus = SyncStatus.SYNCED,
                        syncError = "",
                        updatedAt = System.currentTimeMillis()
                    )
                }
                database.specialProductRequestDao().update(updated)
                Result.success(updated)
            } else {
                val errBody = runCatching { resp.errorBody()?.string() }.getOrNull()
                val msg = ApiErrorParser.parseHttpError(resp.code(), errBody)
                val errored = savedLocal.copy(syncStatus = SyncStatus.ERROR, syncError = msg)
                database.specialProductRequestDao().update(errored)
                Result.failure(IllegalStateException(msg))
            }
        } catch (t: Throwable) {
            val msg = ApiErrorParser.parseThrowable(t, sessionStore.getApiBaseUrl())
            val errored = savedLocal.copy(syncStatus = SyncStatus.ERROR, syncError = msg)
            database.specialProductRequestDao().update(errored)
            Result.failure(IllegalStateException(msg, t))
        }
    }

    private suspend fun upsertSpecialRequestFromDto(dto: SpecialProductRequestDto): SpecialProductRequestEntity {
        val byUuid = dto.mobileUuid?.takeIf { it.isNotBlank() }?.let {
            database.specialProductRequestDao().getByMobileUuid(it)
        }
        val byRemote = dto.id?.let { database.specialProductRequestDao().getByRemoteId(it) }
        val existing = byUuid ?: byRemote
        val parsedQty = Formatters.parseDecimal(dto.cantidadDeseada) ?: BigDecimal.ZERO
        val now = System.currentTimeMillis()

        return if (existing != null) {
            val updated = existing.copy(
                remoteId = dto.id ?: existing.remoteId,
                code = dto.codigo.orEmpty().ifBlank { existing.code },
                productId = dto.productoId ?: existing.productId,
                productCode = dto.productoCodigo.orEmpty().ifBlank { existing.productCode },
                productName = dto.productoNombre.ifBlank { existing.productName },
                desiredQuantity = if (parsedQty > BigDecimal.ZERO) parsedQty else existing.desiredQuantity,
                note = dto.nota.orEmpty().ifBlank { existing.note },
                statusCode = dto.estado?.ifBlank { existing.statusCode } ?: existing.statusCode,
                statusLabel = dto.estadoLabel?.ifBlank { existing.statusLabel } ?: existing.statusLabel,
                managementResponse = dto.respuestaGerencia.orEmpty(),
                estimatedArrivalDate = dto.fechaEstimadaLlegada.orEmpty(),
                enabledInWarehouse = dto.habilitadoEnBodega,
                syncStatus = SyncStatus.SYNCED,
                syncError = "",
                updatedAt = now
            )
            database.specialProductRequestDao().update(updated)
            updated
        } else {
            val inserted = SpecialProductRequestEntity(
                remoteId = dto.id,
                code = dto.codigo.orEmpty(),
                mobileUuid = dto.mobileUuid?.ifBlank { null } ?: UUID.randomUUID().toString(),
                productId = dto.productoId,
                productCode = dto.productoCodigo.orEmpty(),
                productName = dto.productoNombre,
                desiredQuantity = Formatters.scaleQuantity(parsedQty),
                note = dto.nota.orEmpty(),
                statusCode = dto.estado?.ifBlank { "pendiente" } ?: "pendiente",
                statusLabel = dto.estadoLabel?.ifBlank { "Pendiente de Gerencia" } ?: "Pendiente de Gerencia",
                managementResponse = dto.respuestaGerencia.orEmpty(),
                estimatedArrivalDate = dto.fechaEstimadaLlegada.orEmpty(),
                enabledInWarehouse = dto.habilitadoEnBodega,
                syncStatus = SyncStatus.SYNCED,
                createdAt = now,
                updatedAt = now
            )
            val id = database.specialProductRequestDao().insert(inserted)
            inserted.copy(id = id)
        }
    }
}

class CustomerRepository(
    private val database: PolloReyDatabase,
    private val apiService: MobileApiService,
    private val sessionStore: SecureSessionStore,
    private val connectivityMonitor: ConnectivityMonitor,
    private val gson: Gson
) {
    fun observeAll(): Flow<List<CustomerEntity>> = database.customerDao().observeAll()

    fun observeZoneListsWithClientes(): Flow<List<ListaZonaWithClientes>> =
        database.listaZonaDao().observeActiveListsWithClientes()

    fun observeCustomerPurchaseTotals(): Flow<Map<Long, Double>> =
        database.customerDao().observeCustomerPurchaseTotals().map { rows ->
            rows.associate { it.customerId to it.totalAmount }
        }

    fun observePendingCount(): Flow<Int> = combine(
        database.customerDao().observePendingCount(),
        database.customerDao().observePendingFavoritoCount(),
        database.listaZonaDao().observePendingCount()
    ) { c, f, l -> c + f + l }

    suspend fun toggleFavorite(customer: CustomerEntity): Result<Pair<CustomerEntity, String>> {
        val newFav = !customer.isFavorito
        database.customerDao().updateFavorito(
            customerId = customer.id,
            isFavorito = newFav,
            syncPending = true
        )
        val updated = customer.copy(isFavorito = newFav, favoritoSyncPending = true)

        if (!connectivityMonitor.refreshNow() || sessionStore.getAccessToken().isNullOrBlank()) {
            return Result.success(
                updated to if (newFav) {
                    "Marcado como favorito (offline, se sincronizará al reconectar)."
                } else {
                    "Quitado de favoritos (offline, se sincronizará al reconectar)."
                }
            )
        }

        return syncSingleFavorite(updated)
    }

    suspend fun syncSingleFavorite(customer: CustomerEntity): Result<Pair<CustomerEntity, String>> {
        if (customer.remoteId == null && customer.mobileUuid.isBlank()) {
            return Result.success(customer to "Favorito guardado localmente (cliente aún pendiente de ID remoto).")
        }
        return try {
            val resp = apiService.toggleCustomerFavorite(
                CustomerFavoriteToggleRequest(
                    clienteId = customer.remoteId,
                    mobileUuid = customer.mobileUuid.takeIf { it.isNotBlank() },
                    isFavorito = customer.isFavorito
                )
            )
            if (resp.isSuccessful || resp.code() == 404 || resp.code() == 501) {
                // Si el backend aún no expone el endpoint (404/501), mantenemos el estado local sin bloquear al vendedor.
                if (resp.isSuccessful) {
                    database.customerDao().updateFavorito(customer.id, customer.isFavorito, syncPending = false)
                    Result.success(
                        customer.copy(favoritoSyncPending = false) to if (customer.isFavorito) {
                            "Cliente marcado como favorito."
                        } else {
                            "Cliente quitado de favoritos."
                        }
                    )
                } else {
                    Result.success(customer to "Favorito guardado localmente (pendiente de endpoint en servidor).")
                }
            } else {
                Result.success(customer to "Favorito guardado localmente; se reintentará sincronizar.")
            }
        } catch (_: Throwable) {
            Result.success(customer to "Favorito guardado localmente; se sincronizará al recuperar señal.")
        }
    }

    suspend fun createZoneList(
        nombre: String,
        zonaCodigo: String = "",
        descripcion: String = "",
        initialCustomerIds: List<Long> = emptyList()
    ): Result<Pair<ListaZonaEntity, String>> {
        val cleanName = nombre.trim()
        if (cleanName.isEmpty()) {
            return Result.failure(IllegalArgumentException("El nombre de la lista es obligatorio."))
        }
        val now = System.currentTimeMillis()
        val list = ListaZonaEntity(
            mobileUuid = UUID.randomUUID().toString(),
            nombre = cleanName,
            zonaCodigo = zonaCodigo.trim(),
            descripcion = descripcion.trim(),
            activa = true,
            syncStatus = SyncStatus.PENDING,
            createdAt = now,
            updatedAt = now
        )
        val localId = database.withTransaction {
            val id = database.listaZonaDao().insertList(list)
            if (initialCustomerIds.isNotEmpty()) {
                val refs = initialCustomerIds.distinct().mapIndexed { idx, custId ->
                    ListaZonaClienteCrossRef(listaId = id, clienteId = custId, orden = idx, agregadoEn = now)
                }
                database.listaZonaDao().insertCrossRefs(refs)
            }
            id
        }
        val saved = list.copy(id = localId)
        if (!connectivityMonitor.refreshNow() || sessionStore.getAccessToken().isNullOrBlank()) {
            return Result.success(saved to "Lista \"$cleanName\" guardada localmente (se sincronizará al reconectar).")
        }
        return syncSingleZoneList(saved)
    }

    suspend fun updateZoneList(
        list: ListaZonaEntity,
        nombre: String,
        zonaCodigo: String = list.zonaCodigo,
        descripcion: String = list.descripcion
    ): Result<Pair<ListaZonaEntity, String>> {
        val cleanName = nombre.trim()
        if (cleanName.isEmpty()) {
            return Result.failure(IllegalArgumentException("El nombre de la lista es obligatorio."))
        }
        val updated = list.copy(
            nombre = cleanName,
            zonaCodigo = zonaCodigo.trim(),
            descripcion = descripcion.trim(),
            syncStatus = SyncStatus.PENDING,
            syncError = "",
            updatedAt = System.currentTimeMillis()
        )
        database.listaZonaDao().updateList(updated)
        if (!connectivityMonitor.refreshNow() || sessionStore.getAccessToken().isNullOrBlank()) {
            return Result.success(updated to "Lista \"$cleanName\" actualizada localmente.")
        }
        return syncSingleZoneList(updated)
    }

    suspend fun replaceCustomersInZoneList(listaId: Long, customerIds: List<Long>): Result<String> {
        val list = database.listaZonaDao().getById(listaId)
            ?: return Result.failure(IllegalStateException("Lista no encontrada."))
        val now = System.currentTimeMillis()
        val updated = list.copy(
            syncStatus = SyncStatus.PENDING,
            syncError = "",
            updatedAt = now
        )
        database.withTransaction {
            database.listaZonaDao().deleteAllCrossRefsForList(listaId)
            val refs = customerIds.distinct().mapIndexed { idx, custId ->
                ListaZonaClienteCrossRef(listaId = listaId, clienteId = custId, orden = idx, agregadoEn = now)
            }
            if (refs.isNotEmpty()) {
                database.listaZonaDao().insertCrossRefs(refs)
            }
            database.listaZonaDao().updateList(updated)
        }
        if (!connectivityMonitor.refreshNow() || sessionStore.getAccessToken().isNullOrBlank()) {
            return Result.success("Clientes de \"${list.nombre}\" actualizados localmente.")
        }
        return syncSingleZoneList(updated).map { it.second }
    }

    suspend fun setCustomerInZoneList(listaId: Long, customerId: Long, include: Boolean): Result<String> {
        val list = database.listaZonaDao().getById(listaId)
            ?: return Result.failure(IllegalStateException("Lista no encontrada."))
        val now = System.currentTimeMillis()
        val updated = list.copy(
            syncStatus = SyncStatus.PENDING,
            syncError = "",
            updatedAt = now
        )
        database.withTransaction {
            if (include) {
                database.listaZonaDao().insertCrossRef(
                    ListaZonaClienteCrossRef(listaId = listaId, clienteId = customerId, agregadoEn = now)
                )
            } else {
                database.listaZonaDao().deleteCrossRef(listaId, customerId)
            }
            database.listaZonaDao().updateList(updated)
        }
        if (!connectivityMonitor.refreshNow() || sessionStore.getAccessToken().isNullOrBlank()) {
            return Result.success("Lista \"${list.nombre}\" actualizada localmente.")
        }
        return syncSingleZoneList(updated).map { it.second }
    }

    suspend fun deleteZoneList(list: ListaZonaEntity): Result<String> {
        if (list.remoteId == null) {
            database.withTransaction {
                database.listaZonaDao().deleteAllCrossRefsForList(list.id)
                database.listaZonaDao().deleteListById(list.id)
            }
            return Result.success("Lista \"${list.nombre}\" eliminada.")
        }
        val deactivated = list.copy(
            activa = false,
            syncStatus = SyncStatus.PENDING,
            updatedAt = System.currentTimeMillis()
        )
        database.listaZonaDao().updateList(deactivated)
        if (!connectivityMonitor.refreshNow() || sessionStore.getAccessToken().isNullOrBlank()) {
            return Result.success("Lista \"${list.nombre}\" eliminada localmente (se sincronizará al reconectar).")
        }
        return syncSingleZoneList(deactivated).map { "Lista \"${list.nombre}\" eliminada." }
    }

    suspend fun syncSingleZoneList(list: ListaZonaEntity): Result<Pair<ListaZonaEntity, String>> {
        val localCustomerIds = database.listaZonaDao().getCustomerIdsForList(list.id)
        val remoteIds = mutableListOf<Long>()
        val uuids = mutableListOf<String>()
        for (cid in localCustomerIds) {
            val cust = database.customerDao().getById(cid) ?: continue
            cust.remoteId?.let { remoteIds.add(it) }
            if (cust.mobileUuid.isNotBlank()) uuids.add(cust.mobileUuid)
        }
        return try {
            val resp = apiService.upsertZoneList(
                ListaZonaUpsertRequest(
                    mobileUuid = list.mobileUuid,
                    nombre = list.nombre,
                    zonaCodigo = list.zonaCodigo,
                    descripcion = list.descripcion,
                    orden = list.orden,
                    activa = list.activa,
                    clienteIds = remoteIds,
                    clienteUuids = uuids
                )
            )
            if (resp.isSuccessful) {
                val remote = resp.body()?.lista
                val synced = list.copy(
                    remoteId = remote?.id ?: list.remoteId,
                    syncStatus = SyncStatus.SYNCED,
                    syncError = "",
                    updatedAt = System.currentTimeMillis()
                )
                database.listaZonaDao().updateList(synced)
                Result.success(synced to "Lista \"${list.nombre}\" sincronizada.")
            } else if (resp.code() == 404 || resp.code() == 501) {
                Result.success(list to "Lista \"${list.nombre}\" guardada localmente.")
            } else {
                val errBody = runCatching { resp.errorBody()?.string() }.getOrNull()
                val msg = ApiErrorParser.parseHttpError(resp.code(), errBody)
                val errored = list.copy(syncStatus = SyncStatus.ERROR, syncError = msg)
                database.listaZonaDao().updateList(errored)
                Result.success(errored to "Lista guardada localmente: $msg")
            }
        } catch (t: Throwable) {
            val msg = ApiErrorParser.parseThrowable(t, sessionStore.getApiBaseUrl())
            val pending = list.copy(syncStatus = SyncStatus.PENDING, syncError = msg)
            database.listaZonaDao().updateList(pending)
            Result.success(pending to "Lista guardada localmente (pendiente de sincronización).")
        }
    }

    /**
     * Registra un cliente nuevo cumpliendo las reglas del backend Django:
     * - Nombre obligatorio
     * - Teléfono obligatorio
     * - Zona obligatoria (24_de_mayo / tierra_blanca)
     * - Ruta obligatoria (olanchito / valle_arriba)
     * - Dirección opcional
     * Si hay conexión, envía de inmediato a POST /api/mobile/v1/customers/.
     * Si está offline, guarda localmente como PENDING con mobile_uuid único.
     */
    suspend fun registerCustomer(
        name: String,
        phone: String,
        zone: CustomerZone,
        route: CustomerRoute,
        address: String
    ): Result<Pair<CustomerEntity, String>> {
        val cleanName = name.trim()
        val cleanPhone = phone.trim()
        val cleanAddress = address.trim()

        if (cleanName.isEmpty()) {
            return Result.failure(IllegalArgumentException("El nombre del cliente es obligatorio."))
        }
        if (cleanPhone.isEmpty()) {
            return Result.failure(IllegalArgumentException("El número de teléfono del cliente es obligatorio."))
        }

        val duplicate = database.customerDao().findExactDuplicate(cleanName, cleanPhone)
        if (duplicate != null) {
            return Result.failure(
                IllegalStateException("Ya existe un cliente registrado con el mismo nombre y teléfono (${duplicate.name}).")
            )
        }

        val mobileUuid = UUID.randomUUID().toString()
        val localCustomer = CustomerEntity(
            name = cleanName,
            phone = cleanPhone,
            zone = zone.apiCode,
            route = route.apiCode,
            address = cleanAddress,
            mobileUuid = mobileUuid,
            syncStatus = SyncStatus.PENDING,
            syncError = ""
        )
        val localId = database.customerDao().insert(localCustomer)
        val savedLocal = localCustomer.copy(id = localId)

        if (!connectivityMonitor.refreshNow() || sessionStore.getAccessToken().isNullOrBlank()) {
            return Result.success(
                savedLocal to "Cliente guardado localmente. Se sincronizará automáticamente al recuperar conexión."
            )
        }

        return syncSingleCustomer(savedLocal)
    }

    suspend fun syncSingleCustomer(customer: CustomerEntity): Result<Pair<CustomerEntity, String>> {
        val uuid = customer.mobileUuid.ifBlank { UUID.randomUUID().toString() }
        val working = if (customer.mobileUuid.isBlank()) {
            customer.copy(mobileUuid = uuid).also { database.customerDao().update(it) }
        } else customer

        return try {
            val response = apiService.createCustomer(
                CustomerCreateRequest(
                    mobileUuid = working.mobileUuid,
                    nombre = working.name,
                    telefono = working.phone,
                    zona = working.zone,
                    ruta = working.route,
                    direccion = working.address
                )
            )
            if (response.isSuccessful) {
                val body = response.body()
                val dto = body?.cliente
                if (dto != null) {
                    val synced = working.copy(
                        remoteId = dto.id,
                        remoteCode = dto.codigo.orEmpty(),
                        syncStatus = SyncStatus.SYNCED,
                        syncError = "",
                        remoteUpdatedAt = dto.actualizadoEn.orEmpty()
                    )
                    database.customerDao().update(synced)
                    database.invoiceDao().linkRemoteCustomerId(synced.id, dto.id)
                    val warnings = body.advertencias?.joinToString(" ").orEmpty()
                    val msg = if (warnings.isNotBlank()) {
                        "Cliente sincronizado (${dto.codigo}). Aviso: $warnings"
                    } else {
                        "Cliente sincronizado en Django (${dto.codigo})."
                    }
                    Result.success(synced to msg)
                } else {
                    Result.success(working to "Cliente enviado; respuesta incompleta del servidor.")
                }
            } else if (response.code() == 409) {
                val rawErr = runCatching { response.errorBody()?.string() }.getOrNull()
                val conflictBody = runCatching {
                    rawErr?.let { gson.fromJson(it, CustomerCreateResponse::class.java) }
                }.getOrNull()
                val detail = conflictBody?.detail ?: "Ya existe un cliente duplicado en Django."
                val dupRemoteId = conflictBody?.duplicado?.id
                val marked = working.copy(
                    remoteId = dupRemoteId ?: working.remoteId,
                    remoteCode = conflictBody?.duplicado?.codigo ?: working.remoteCode,
                    syncStatus = SyncStatus.CONFLICT,
                    syncError = detail
                )
                database.customerDao().update(marked)
                Result.success(marked to "Conflicto detectado: $detail")
            } else {
                val errBody = runCatching { response.errorBody()?.string() }.getOrNull()
                val msg = ApiErrorParser.parseHttpError(response.code(), errBody)
                val errored = working.copy(syncStatus = SyncStatus.ERROR, syncError = msg)
                database.customerDao().update(errored)
                Result.success(errored to "Guardado local con error de envío: $msg")
            }
        } catch (t: Throwable) {
            val msg = ApiErrorParser.parseThrowable(t, sessionStore.getApiBaseUrl())
            val pending = working.copy(syncStatus = SyncStatus.PENDING, syncError = msg)
            database.customerDao().update(pending)
            Result.success(pending to "Guardado localmente (pendiente de sincronización).")
        }
    }
}

class RouteOperationsRepository(
    private val database: PolloReyDatabase,
    private val apiService: MobileApiService,
    private val sessionStore: SecureSessionStore,
    private val connectivityMonitor: ConnectivityMonitor,
    private val fiscalConfigProvider: FiscalDocumentConfigProvider,
    private val gson: Gson
) {
    fun observeLatestRoute(): Flow<RouteEntity?> = database.routeDao().observeLatestRoute()

    fun observeAllRoutes(): Flow<List<RouteEntity>> = database.routeDao().observeAllRoutes()

    fun observePendingFinishCount(): Flow<Int> = database.routeDao().observePendingFinishCount()

    fun observeLoadItems(routeId: Long): Flow<List<RouteLoadItemEntity>> =
        database.routeDao().observeLoadItems(routeId)

    fun observeMovements(routeId: Long): Flow<List<InventoryMovementEntity>> =
        database.routeDao().observeMovements(routeId)

    fun observeInvoicesForRoute(routeId: Long): Flow<List<InvoiceWithItems>> =
        database.invoiceDao().observeInvoicesForRoute(routeId)

    fun observeInvoiceById(invoiceId: Long): Flow<InvoiceWithItems?> =
        database.invoiceDao().observeInvoiceById(invoiceId)

    fun observePendingInvoicesCount(): Flow<Int> = database.invoiceDao().observePendingSyncCount()

    fun observeConflictInvoicesCount(): Flow<Int> = database.invoiceDao().observeConflictCount()

    fun observeErrorInvoicesCount(): Flow<Int> = database.invoiceDao().observeErrorCount()

    /**
     * Consulta GET /api/mobile/v1/inventory/vehicle/ para obtener:
     * 1) Existencias reales de Bodega Principal (`bodega_disponible`)
     * 2) Carga activa del vehículo en Django (`carga`), sincronizándola localmente si no hay ventas offline pendientes.
     */
    suspend fun fetchCentralWarehouseAndVehicleLoad(
        sellerName: String,
        vehicleLabel: String,
        fechaIso: String = Formatters.todayIso()
    ): Result<Pair<List<WarehouseStockItem>, RouteEntity?>> {
        if (!connectivityMonitor.refreshNow()) {
            return Result.failure(
                IllegalStateException("Sin conexión. No se puede consultar la bodega central ni solicitar nuevas transferencias sin Internet.")
            )
        }
        return try {
            val response = apiService.getVehicleInventory(fecha = fechaIso)
            if (!response.isSuccessful) {
                val errBody = runCatching { response.errorBody()?.string() }.getOrNull()
                return Result.failure(IllegalStateException(ApiErrorParser.parseHttpError(response.code(), errBody)))
            }
            val body = response.body()
                ?: return Result.failure(IllegalStateException("Respuesta vacía al consultar inventario central."))

            val warehouseItems = body.bodegaDisponible.map { dto ->
                val unit = UnitOfMeasure.fromBackend(dto.unidad, dto.unidadMedida)
                WarehouseStockItem(
                    remoteProductId = dto.productoId,
                    code = dto.codigo,
                    description = dto.descripcion,
                    unit = unit,
                    unitCode = dto.unidadMedida,
                    unitPrice = Formatters.scaleMoney(Formatters.parseDecimal(dto.precioVigente) ?: BigDecimal.ZERO),
                    warehouseAvailable = Formatters.scaleQuantity(Formatters.parseDecimal(dto.disponibleBodega) ?: BigDecimal.ZERO)
                )
            }

            val syncedRoute = body.carga?.let { transferDto ->
                persistConfirmedTransferLocally(
                    transfer = transferDto,
                    fallbackSellerName = sellerName,
                    fallbackVehicleLabel = vehicleLabel
                )
            }

            if (syncedRoute == null) {
                val pendingInvoices = database.invoiceDao().getPendingOrRetryableInvoices().size
                val pendingFinishes = database.routeDao().getRoutesWithPendingFinish().size
                if (pendingInvoices == 0 && pendingFinishes == 0) {
                    database.openHelper.writableDatabase.let { db ->
                        db.execSQL("DELETE FROM inventory_movements")
                        db.execSQL("DELETE FROM route_load_items")
                        db.execSQL("DELETE FROM routes")
                    }
                }
            }

            Result.success(warehouseItems to syncedRoute)
        } catch (t: Throwable) {
            Result.failure(IllegalStateException(ApiErrorParser.parseThrowable(t, sessionStore.getApiBaseUrl()), t))
        }
    }

    /**
     * Envía solicitud de carga a POST /api/mobile/v1/transfers/.
     * Prohíbe crear inventario ficticio u operar transferencias offline.
     */
    suspend fun requestCentralTransfer(
        sellerName: String,
        vehicleLabel: String,
        items: List<TransferRequestItem>,
        nota: String = "Carga solicitada desde Android"
    ): Result<RouteEntity> {
        val valid = items.filter { it.quantity > BigDecimal.ZERO }
        if (valid.isEmpty()) {
            return Result.failure(IllegalArgumentException("Seleccione al menos un producto de bodega con cantidad mayor a cero."))
        }
        if (!connectivityMonitor.refreshNow()) {
            return Result.failure(
                IllegalStateException("No es posible solicitar transferencias de bodega sin conexión a Internet.")
            )
        }

        return try {
            val transferUuid = UUID.randomUUID().toString()
            val req = TransferCreateRequest(
                mobileUuid = transferUuid,
                fecha = Formatters.todayIso(),
                nota = nota,
                items = valid.map {
                    TransferCreateItemRequest(
                        productoId = it.remoteProductId,
                        cantidad = Formatters.apiDecimal3(it.quantity)
                    )
                }
            )
            val response = apiService.createTransfer(req)
            if (!response.isSuccessful) {
                val errBody = runCatching { response.errorBody()?.string() }.getOrNull()
                return Result.failure(IllegalStateException(ApiErrorParser.parseHttpError(response.code(), errBody)))
            }
            val transferDto = response.body()?.transfer
                ?: return Result.failure(IllegalStateException("Django no devolvió el detalle de la transferencia confirmada."))

            val savedRoute = persistConfirmedTransferLocally(
                transfer = transferDto,
                fallbackSellerName = sellerName,
                fallbackVehicleLabel = vehicleLabel
            )
            Result.success(savedRoute)
        } catch (t: Throwable) {
            Result.failure(IllegalStateException(ApiErrorParser.parseThrowable(t, sessionStore.getApiBaseUrl()), t))
        }
    }

    /**
     * Confirma la recepción física en Django (POST /api/mobile/v1/transfers/<id>/confirm/)
     * y habilita el estado EN_RUTA para facturar online u offline.
     */
    suspend fun confirmReceiptAndStartRoute(routeId: Long): Result<RouteEntity> {
        val route = database.routeDao().getById(routeId)
            ?: return Result.failure(IllegalStateException("Jornada no encontrada."))

        val transferId = route.remoteTransferId
            ?: return Result.failure(
                IllegalStateException("No se puede iniciar ruta: la carga no está sincronizada con Django.")
            )

        val loadItems = database.routeDao().getLoadItems(routeId)
        if (loadItems.isEmpty()) {
            return Result.failure(IllegalStateException("No hay productos recibidos en el vehículo."))
        }

        if (route.status == RouteStatus.EN_RUTA && route.syncStatus == SyncStatus.SYNCED) {
            return Result.success(route)
        }

        if (!connectivityMonitor.refreshNow()) {
            return Result.failure(
                IllegalStateException("Se requiere conexión con Django para confirmar la recepción de carga e iniciar la ruta.")
            )
        }

        return try {
            val response = apiService.confirmTransfer(transferId)
            if (!response.isSuccessful) {
                val errBody = runCatching { response.errorBody()?.string() }.getOrNull()
                return Result.failure(IllegalStateException(ApiErrorParser.parseHttpError(response.code(), errBody)))
            }
            val transferDto = response.body()?.transfer
            val updated = if (transferDto != null) {
                persistConfirmedTransferLocally(
                    transfer = transferDto,
                    fallbackSellerName = route.sellerName,
                    fallbackVehicleLabel = route.vehicleId
                )
            } else {
                val now = System.currentTimeMillis()
                route.copy(
                    status = RouteStatus.EN_RUTA,
                    remoteStatus = "en_ruta",
                    syncStatus = SyncStatus.SYNCED,
                    startedAt = route.startedAt ?: now,
                    syncedAt = now
                ).also { database.routeDao().updateRoute(it) }
            }
            Result.success(updated)
        } catch (t: Throwable) {
            Result.failure(IllegalStateException(ApiErrorParser.parseThrowable(t, sessionStore.getApiBaseUrl()), t))
        }
    }

    /**
     * Guarda la transferencia autorizada por Django en Room sin sobrescribir ventas offline pendientes.
     */
    private suspend fun persistConfirmedTransferLocally(
        transfer: TransferDto,
        fallbackSellerName: String,
        fallbackVehicleLabel: String
    ): RouteEntity {
        return database.withTransaction {
            val now = System.currentTimeMillis()
            val existing = database.routeDao().getByRemoteTransferId(transfer.transferId)
            val mappedStatus = RouteStatus.fromBackendCargaEstado(transfer.estado)
            val seller = transfer.vendedor?.nombre?.takeIf { it.isNotBlank() } ?: fallbackSellerName
            val vehicleStr = transfer.vehiculo?.let { "${it.nombre} (${it.codigo})" } ?: fallbackVehicleLabel

            val routeId: Long
            val savedRoute: RouteEntity
            if (existing != null) {
                // Si existe una declaración de regreso offline pendiente, conservar estado local hasta sincronizar
                val hasPendingLocalReturn = existing.finishUuid.isNotBlank() &&
                    existing.returnSyncStatus != SyncStatus.SYNCED &&
                    mappedStatus == RouteStatus.EN_RUTA
                val finalStatus = if (hasPendingLocalReturn) RouteStatus.REGRESO_PENDIENTE_SYNC else mappedStatus
                savedRoute = existing.copy(
                    sellerName = seller,
                    vehicleId = vehicleStr,
                    workDate = transfer.fecha,
                    status = finalStatus,
                    remoteStatus = transfer.estado,
                    remoteVehicleId = transfer.vehiculo?.id ?: existing.remoteVehicleId,
                    transferUuid = transfer.mobileUuid ?: existing.transferUuid,
                    authorizedRoute = transfer.rutaAutorizada?.takeIf { it.isNotBlank() } ?: existing.authorizedRoute,
                    workModality = transfer.modalidadJornada?.takeIf { it.isNotBlank() } ?: existing.workModality,
                    departureCheckApproved = transfer.chequeoSalidaAprobado || existing.departureCheckApproved || mappedStatus == RouteStatus.EN_RUTA,
                    finishUuid = transfer.finishUuid?.takeIf { it.isNotBlank() } ?: existing.finishUuid,
                    returnSyncStatus = if (mappedStatus == RouteStatus.REGRESO_PENDIENTE_CHEQUEO || mappedStatus == RouteStatus.FINALIZADA) {
                        SyncStatus.SYNCED
                    } else existing.returnSyncStatus,
                    loadConfirmedAt = existing.loadConfirmedAt ?: now,
                    startedAt = if (finalStatus == RouteStatus.EN_RUTA) (existing.startedAt ?: now) else existing.startedAt,
                    finishedAt = if (finalStatus == RouteStatus.FINALIZADA) (existing.finishedAt ?: now) else existing.finishedAt,
                    syncStatus = SyncStatus.SYNCED,
                    syncError = "",
                    syncedAt = now
                )
                database.routeDao().updateRoute(savedRoute)
                routeId = savedRoute.id
            } else {
                val toInsert = RouteEntity(
                    sellerName = seller,
                    vehicleId = vehicleStr,
                    workDate = transfer.fecha,
                    status = mappedStatus,
                    loadConfirmedAt = now,
                    startedAt = if (mappedStatus == RouteStatus.EN_RUTA) now else null,
                    finishedAt = if (mappedStatus == RouteStatus.FINALIZADA) now else null,
                    remoteTransferId = transfer.transferId,
                    remoteVehicleId = transfer.vehiculo?.id,
                    transferUuid = transfer.mobileUuid.orEmpty(),
                    remoteStatus = transfer.estado,
                    authorizedRoute = transfer.rutaAutorizada.orEmpty(),
                    workModality = transfer.modalidadJornada ?: "ruta_comercial",
                    departureCheckApproved = transfer.chequeoSalidaAprobado || mappedStatus == RouteStatus.EN_RUTA,
                    finishUuid = transfer.finishUuid.orEmpty(),
                    returnSyncStatus = SyncStatus.SYNCED,
                    syncStatus = SyncStatus.SYNCED,
                    syncError = "",
                    syncedAt = now
                )
                routeId = database.routeDao().insertRoute(toInsert)
                savedRoute = toInsert.copy(id = routeId)
            }

            // Verificar si existen ventas offline aún pendientes de sincronizar en esta ruta
            val routeInvoices = database.invoiceDao().getInvoicesForRoute(routeId)
            val hasUnsyncedLocalSales = routeInvoices.any { it.invoice.syncStatus != SyncStatus.SYNCED }

            if (!hasUnsyncedLocalSales) {
                database.routeDao().deleteLoadItemsByRoute(routeId)
                database.routeDao().deleteInitialMovementsByRoute(routeId)

                val loadItems = transfer.lineas.map { line ->
                    val unit = UnitOfMeasure.fromBackend(line.unidad, line.unidadMedida)
                    val loaded = Formatters.scaleQuantity(Formatters.parseDecimal(line.cantidadCargada) ?: BigDecimal.ZERO)
                    val available = Formatters.scaleQuantity(Formatters.parseDecimal(line.disponible) ?: loaded)
                    val price = Formatters.scaleMoney(Formatters.parseDecimal(line.precioVigente) ?: BigDecimal.ZERO)
                    val localProduct = database.productDao().getByRemoteId(line.productoId)
                        ?: database.productDao().getByExactCode(line.codigo)
                    val localProdId = localProduct?.id ?: line.productoId
                    val minPriceSnap = Formatters.scaleMoney(
                        Formatters.parseDecimal(line.precioMinimo)?.takeIf { it > BigDecimal.ZERO }
                            ?: localProduct?.minPrice
                            ?: BigDecimal.ZERO
                    )
                    val poundsAvail = if (unit == UnitOfMeasure.LIBRA) available else BigDecimal.ZERO

                    RouteLoadItemEntity(
                        routeId = routeId,
                        productId = localProdId,
                        productCodeSnapshot = line.codigo,
                        productNameSnapshot = line.descripcion,
                        unitSnapshot = unit,
                        unitPriceSnapshot = price,
                        loadedQuantity = loaded,
                        remainingQuantity = available,
                        remoteTransferId = transfer.transferId,
                        remoteCargaLineaId = line.cargaLineaId,
                        remoteProductId = line.productoId,
                        categoryNameSnapshot = line.categoriaNombre.orEmpty(),
                        unitCodeSnapshot = line.unidadMedida?.uppercase() ?: unit.apiCode,
                        poundsAvailable = poundsAvail,
                        receivedAt = now,
                        lotCode = line.lote.orEmpty(),
                        minPriceSnapshot = minPriceSnap
                    )
                }
                database.routeDao().insertLoadItems(loadItems)

                val movements = loadItems.map { item ->
                    InventoryMovementEntity(
                        routeId = routeId,
                        productId = item.productId,
                        productNameSnapshot = item.productNameSnapshot,
                        unitSnapshot = item.unitSnapshot,
                        invoiceId = null,
                        movementType = InventoryMovementType.CARGA_INICIAL,
                        quantityDelta = item.loadedQuantity,
                        stockAfter = item.remainingQuantity,
                        reference = "Transferencia #${transfer.transferId} (Bodega Central)",
                        createdAt = now
                    )
                }
                database.routeDao().insertMovements(movements)
            }

            savedRoute
        }
    }

    /**
     * Crea la factura con UUID v4 único, guarda snapshot histórico completo de cada línea,
     * descuenta inventario local del vehículo atómicamente y la marca como PENDING para sincronización.
     */
    suspend fun createInvoiceAtomic(request: CreateInvoiceRequest): Result<InvoiceWithItems> {
        if (request.items.isEmpty()) {
            return Result.failure(IllegalArgumentException("Debe agregar al menos un producto a la factura."))
        }
        data class AggregatedInvoiceLine(
            val quantity: BigDecimal,
            val appliedUnitPrice: BigDecimal?,
            val baseUnitPrice: BigDecimal?,
            val minUnitPrice: BigDecimal?,
            val isSpecialPrice: Boolean
        )
        val aggregatedByLoadItem = linkedMapOf<Long, AggregatedInvoiceLine>()
        for (line in request.items) {
            if (line.quantity <= BigDecimal.ZERO) {
                return Result.failure(IllegalArgumentException("Todas las cantidades deben ser mayores a cero."))
            }
            val current = aggregatedByLoadItem[line.loadItemId]
            aggregatedByLoadItem[line.loadItemId] = if (current == null) {
                AggregatedInvoiceLine(
                    quantity = line.quantity,
                    appliedUnitPrice = line.appliedUnitPrice,
                    baseUnitPrice = line.baseUnitPrice,
                    minUnitPrice = line.minUnitPrice,
                    isSpecialPrice = line.isSpecialPrice
                )
            } else {
                current.copy(
                    quantity = current.quantity.add(line.quantity),
                    appliedUnitPrice = line.appliedUnitPrice ?: current.appliedUnitPrice,
                    baseUnitPrice = line.baseUnitPrice ?: current.baseUnitPrice,
                    minUnitPrice = line.minUnitPrice ?: current.minUnitPrice,
                    isSpecialPrice = line.isSpecialPrice || current.isSpecialPrice
                )
            }
        }

        // Regla fiscal estricta (Sección 9): NO permitir Factura fiscal CAI sin conexión ni numeración improvisada
        if (request.llevaCai && !connectivityMonitor.refreshNow()) {
            return Result.failure(
                IllegalStateException(
                    "No es posible emitir una Factura fiscal CAI sin conexión a Internet porque el correlativo CAI autorizado se asigna únicamente en Django. Seleccione 'NO – Comprobante interno' o conéctese a la red."
                )
            )
        }

        // Si el vendedor eligió SÍ – Factura fiscal CAI, validar y emitir en línea en Django ANTES de confirmar localmente
        var caiPreSyncedId: Long? = null
        var caiPreSyncedCode = ""
        val preGeneratedUuid = UUID.randomUUID().toString()
        val preNowIso = Formatters.nowIsoOffset()
        val deviceId = sessionStore.getOrCreateDeviceId()

        if (request.llevaCai) {
            val routeSnapshot = database.routeDao().getById(request.routeId)
                ?: return Result.failure(IllegalStateException("Jornada no encontrada."))
            if (routeSnapshot.status != RouteStatus.EN_RUTA) {
                return Result.failure(IllegalStateException("Solo se puede facturar cuando la ruta está EN RUTA."))
            }
            val nextSeqPreview = database.invoiceDao().getMaxLocalSequence(routeSnapshot.id) + 1
            val linesPayload = mutableListOf<InvoiceLineUploadRequest>()
            var preDiscountTotal = BigDecimal.ZERO
            var preNetSubtotal = BigDecimal.ZERO
            for ((loadItemId, agg) in aggregatedByLoadItem) {
                val loadItem = database.routeDao().getLoadItemById(loadItemId)
                    ?: return Result.failure(IllegalStateException("Artículo no encontrado en la carga del vehículo."))
                val scaledQty = Formatters.scaleQuantity(agg.quantity)
                if (scaledQty > loadItem.remainingQuantity) {
                    return Result.failure(
                        IllegalStateException(
                            "Inventario insuficiente en vehículo para ${loadItem.productNameSnapshot}. " +
                                "Disponible: ${Formatters.quantity(loadItem.remainingQuantity, loadItem.unitSnapshot)}."
                        )
                    )
                }
                val localProd = loadItem.remoteProductId?.let { database.productDao().getByRemoteId(it) }
                    ?: database.productDao().getByExactCode(loadItem.productCodeSnapshot)
                    ?: database.productDao().getById(loadItem.productId)
                val resolvedMinPrice = listOfNotNull(
                    localProd?.minPrice?.takeIf { it > BigDecimal.ZERO },
                    loadItem.minPriceSnapshot.takeIf { it > BigDecimal.ZERO },
                    agg.minUnitPrice?.takeIf { it > BigDecimal.ZERO }
                ).maxOrNull()?.let { Formatters.scaleMoney(it) } ?: BigDecimal.ZERO.setScale(2)

                val baseUnitPrice = Formatters.scaleMoney(
                    agg.baseUnitPrice?.takeIf { it > BigDecimal.ZERO } ?: loadItem.unitPriceSnapshot
                )
                val appliedUnitPrice = Formatters.scaleMoney(
                    agg.appliedUnitPrice?.takeIf { it > BigDecimal.ZERO } ?: loadItem.unitPriceSnapshot
                )
                if (resolvedMinPrice > BigDecimal.ZERO && appliedUnitPrice < resolvedMinPrice) {
                    return Result.failure(
                        IllegalArgumentException(
                            "El precio mínimo permitido es L ${Formatters.apiDecimal2(resolvedMinPrice)} (${loadItem.productNameSnapshot})."
                        )
                    )
                }

                val isLb = loadItem.unitSnapshot == UnitOfMeasure.LIBRA
                val (netLine, lineDiscount) = if (agg.appliedUnitPrice != null) {
                    val net = Formatters.scaleMoney(scaledQty.multiply(appliedUnitPrice))
                    val disc = if (baseUnitPrice > appliedUnitPrice) {
                        Formatters.scaleMoney(scaledQty.multiply(baseUnitPrice.subtract(appliedUnitPrice)))
                    } else BigDecimal.ZERO.setScale(2)
                    net to disc
                } else {
                    val grossLine = Formatters.scaleMoney(scaledQty.multiply(baseUnitPrice))
                    val disc = if (request.discountPercent > BigDecimal.ZERO) {
                        Formatters.scaleMoney(
                            grossLine.multiply(request.discountPercent).divide(BigDecimal("100"), 4, java.math.RoundingMode.HALF_UP)
                        )
                    } else BigDecimal.ZERO.setScale(2)
                    Formatters.scaleMoney(grossLine.subtract(disc).coerceAtLeast(BigDecimal.ZERO)) to disc
                }
                preDiscountTotal = preDiscountTotal.add(lineDiscount)
                preNetSubtotal = preNetSubtotal.add(netLine)
                linesPayload += InvoiceLineUploadRequest(
                    cargaLineaId = loadItem.remoteCargaLineaId,
                    productoId = loadItem.remoteProductId,
                    codigoProducto = loadItem.productCodeSnapshot,
                    descripcion = loadItem.productNameSnapshot,
                    categoria = loadItem.categoryNameSnapshot,
                    unidadMedida = loadItem.unitCodeSnapshot.ifBlank { loadItem.unitSnapshot.apiCode },
                    unidades = Formatters.apiDecimal3(if (!isLb) scaledQty else BigDecimal.ZERO),
                    libras = Formatters.apiDecimal3(if (isLb) scaledQty else BigDecimal.ZERO),
                    cantidad = Formatters.apiDecimal3(scaledQty),
                    precioUnitario = Formatters.apiDecimal2(appliedUnitPrice),
                    precioBase = Formatters.apiDecimal2(baseUnitPrice),
                    esPrecioEspecial = agg.isSpecialPrice,
                    descuento = Formatters.apiDecimal2(lineDiscount),
                    importe = Formatters.apiDecimal2(netLine)
                )
            }
            val preTaxAmount = if (request.taxRatePercent > 0) {
                Formatters.scaleMoney(
                    preNetSubtotal.multiply(BigDecimal(request.taxRatePercent)).divide(BigDecimal("100"), 4, java.math.RoundingMode.HALF_UP)
                )
            } else BigDecimal.ZERO.setScale(2)

            val uploadReq = InvoiceUploadRequest(
                uuid = preGeneratedUuid,
                vehiculoId = routeSnapshot.remoteVehicleId,
                transferId = routeSnapshot.remoteTransferId,
                clienteId = if (request.isCounterSale) null else request.remoteCustomerId,
                clienteMobileUuid = if (request.isCounterSale) null else request.customerMobileUuid.takeIf { it.isNotBlank() },
                emitidaLocalEn = preNowIso,
                secuenciaLocal = nextSeqPreview,
                dispositivoId = deviceId,
                llevaCai = true,
                tipoDocumento = "FACTURA",
                formaPago = request.paymentMethod.apiCode,
                referenciaPago = request.paymentReference.trim(),
                banco = request.bankName.trim(),
                descuentoTotal = Formatters.apiDecimal2(preDiscountTotal),
                tasaIsv = request.taxRatePercent,
                isvTotal = Formatters.apiDecimal2(preTaxAmount),
                efectivoRecibido = Formatters.apiDecimal2(request.cashReceived),
                cambioEntregado = Formatters.apiDecimal2(request.changeGiven),
                lineas = linesPayload
            )
            try {
                val resp = apiService.createInvoice(uploadReq)
                val body = resp.body()
                if (!resp.isSuccessful || body == null || (body.status != "synced" && body.status != "already_synced")) {
                    val errRaw = runCatching { resp.errorBody()?.string() }.getOrNull()
                    val reasonMsg = body?.message ?: ApiErrorParser.parseHttpError(resp.code(), errRaw)
                    return Result.failure(
                        IllegalStateException(
                            "No se autorizó la Factura fiscal CAI en Django: $reasonMsg"
                        )
                    )
                }
                caiPreSyncedId = body.facturaId
                caiPreSyncedCode = body.codigo.orEmpty()
            } catch (t: Throwable) {
                return Result.failure(
                    IllegalStateException(
                        "No se pudo validar autorización CAI en Django: ${ApiErrorParser.parseThrowable(t, sessionStore.getApiBaseUrl())}",
                        t
                    )
                )
            }
        }

        return try {
            val created = database.withTransaction {
                val route = database.routeDao().getById(request.routeId)
                    ?: throw IllegalStateException("Jornada no encontrada.")

                if (route.status != RouteStatus.EN_RUTA) {
                    throw IllegalStateException("Solo se puede facturar cuando la carga fue confirmada y la ruta está EN RUTA.")
                }

                data class ValidatedLine(
                    val loadItem: RouteLoadItemEntity,
                    val qty: BigDecimal,
                    val appliedUnitPrice: BigDecimal,
                    val baseUnitPrice: BigDecimal,
                    val hasExplicitUnitPrice: Boolean,
                    val isSpecialPrice: Boolean
                )
                val validatedLines = mutableListOf<ValidatedLine>()
                for ((loadItemId, agg) in aggregatedByLoadItem) {
                    val loadItem = database.routeDao().getLoadItemById(loadItemId)
                        ?: throw IllegalStateException("Uno de los artículos ya no existe en la carga del vehículo.")

                    val qty = agg.quantity
                    if (!loadItem.unitSnapshot.allowsDecimals && qty.stripTrailingZeros().scale() > 0) {
                        throw IllegalArgumentException(
                            "${loadItem.productNameSnapshot} se vende por Unidad y requiere cantidad entera."
                        )
                    }

                    val scaledQty = Formatters.scaleQuantity(qty)
                    if (scaledQty > loadItem.remainingQuantity) {
                        throw IllegalStateException(
                            "Inventario insuficiente en vehículo para ${loadItem.productNameSnapshot}. " +
                                "Disponible: ${Formatters.quantity(loadItem.remainingQuantity, loadItem.unitSnapshot)}."
                        )
                    }

                    val localProd = loadItem.remoteProductId?.let { database.productDao().getByRemoteId(it) }
                        ?: database.productDao().getByExactCode(loadItem.productCodeSnapshot)
                        ?: database.productDao().getById(loadItem.productId)
                    val resolvedMinPrice = listOfNotNull(
                        localProd?.minPrice?.takeIf { it > BigDecimal.ZERO },
                        loadItem.minPriceSnapshot.takeIf { it > BigDecimal.ZERO },
                        agg.minUnitPrice?.takeIf { it > BigDecimal.ZERO }
                    ).maxOrNull()?.let { Formatters.scaleMoney(it) } ?: BigDecimal.ZERO.setScale(2)

                    val baseUnitPrice = Formatters.scaleMoney(
                        agg.baseUnitPrice?.takeIf { it > BigDecimal.ZERO } ?: loadItem.unitPriceSnapshot
                    )
                    val appliedUnitPrice = Formatters.scaleMoney(
                        agg.appliedUnitPrice?.takeIf { it > BigDecimal.ZERO } ?: loadItem.unitPriceSnapshot
                    )
                    if (resolvedMinPrice > BigDecimal.ZERO && appliedUnitPrice < resolvedMinPrice) {
                        throw IllegalArgumentException(
                            "El precio mínimo permitido es L ${Formatters.apiDecimal2(resolvedMinPrice)} (${loadItem.productNameSnapshot})."
                        )
                    }

                    validatedLines += ValidatedLine(
                        loadItem = loadItem,
                        qty = scaledQty,
                        appliedUnitPrice = appliedUnitPrice,
                        baseUnitPrice = baseUnitPrice,
                        hasExplicitUnitPrice = agg.appliedUnitPrice != null,
                        isSpecialPrice = agg.isSpecialPrice
                    )
                }

                val nextSequence = database.invoiceDao().getMaxLocalSequence(route.id) + 1
                val docCount = database.invoiceDao().countByDocumentType(request.documentType) + 1
                val documentNumber = if (request.llevaCai && caiPreSyncedCode.isNotBlank()) {
                    caiPreSyncedCode
                } else {
                    String.format(Locale.US, "CI-%06d", docCount)
                }

                var subtotal = BigDecimal.ZERO
                var discountTotal = BigDecimal.ZERO
                data class LineDraft(
                    val loadItem: RouteLoadItemEntity,
                    val qty: BigDecimal,
                    val appliedUnitPrice: BigDecimal,
                    val baseUnitPrice: BigDecimal,
                    val isSpecialPrice: Boolean,
                    val lineDiscount: BigDecimal,
                    val lineNetSubtotal: BigDecimal
                )
                val itemDrafts = validatedLines.map { line ->
                    val (lineNet, lineDiscount) = if (line.hasExplicitUnitPrice) {
                        val net = Formatters.scaleMoney(line.qty.multiply(line.appliedUnitPrice))
                        val disc = if (line.baseUnitPrice > line.appliedUnitPrice) {
                            Formatters.scaleMoney(line.qty.multiply(line.baseUnitPrice.subtract(line.appliedUnitPrice)))
                        } else BigDecimal.ZERO.setScale(2)
                        net to disc
                    } else {
                        val grossLine = Formatters.scaleMoney(line.qty.multiply(line.baseUnitPrice))
                        val disc = if (request.discountPercent > BigDecimal.ZERO) {
                            Formatters.scaleMoney(
                                grossLine.multiply(request.discountPercent).divide(BigDecimal("100"), 4, java.math.RoundingMode.HALF_UP)
                            )
                        } else BigDecimal.ZERO.setScale(2)
                        Formatters.scaleMoney(grossLine.subtract(disc).coerceAtLeast(BigDecimal.ZERO)) to disc
                    }
                    subtotal = subtotal.add(lineNet)
                    discountTotal = discountTotal.add(lineDiscount)
                    LineDraft(
                        loadItem = line.loadItem,
                        qty = line.qty,
                        appliedUnitPrice = line.appliedUnitPrice,
                        baseUnitPrice = line.baseUnitPrice,
                        isSpecialPrice = line.isSpecialPrice,
                        lineDiscount = lineDiscount,
                        lineNetSubtotal = lineNet
                    )
                }
                subtotal = Formatters.scaleMoney(subtotal)
                discountTotal = Formatters.scaleMoney(discountTotal)
                val taxRate = request.taxRatePercent.coerceIn(0, 18)
                val taxAmount = if (taxRate > 0) {
                    Formatters.scaleMoney(
                        subtotal.multiply(BigDecimal(taxRate)).divide(BigDecimal("100"), 4, java.math.RoundingMode.HALF_UP)
                    )
                } else BigDecimal.ZERO.setScale(2)
                val total = Formatters.scaleMoney(subtotal.add(taxAmount))

                val now = System.currentTimeMillis()
                val fiscalCfg = fiscalConfigProvider.getConfig()
                val invoiceEntity = InvoiceEntity(
                    routeId = route.id,
                    documentType = if (request.llevaCai) DocumentType.FACTURA_CAI_DEMO else DocumentType.COMPROBANTE_INTERNO,
                    documentNumber = documentNumber,
                    issuedAt = now,
                    issuedAtIso = preNowIso,
                    sellerName = route.sellerName,
                    vehicleId = route.vehicleId,
                    customerId = if (request.isCounterSale) null else request.customerId,
                    remoteCustomerId = if (request.isCounterSale) null else request.remoteCustomerId,
                    customerMobileUuid = if (request.isCounterSale) "" else request.customerMobileUuid,
                    customerNameSnapshot = if (request.isCounterSale) "CONSUMIDOR FINAL — CONTADO" else request.customerName.trim(),
                    customerRtnSnapshot = if (request.isCounterSale) "00000000000000" else request.customerRtn.trim(),
                    isCounterSale = request.isCounterSale,
                    paymentMethod = request.paymentMethod,
                    paymentReference = request.paymentReference.trim(),
                    bankName = request.bankName.trim(),
                    subtotal = subtotal,
                    discountTotal = discountTotal,
                    taxRatePercent = taxRate,
                    taxAmount = taxAmount,
                    total = total,
                    cashReceived = Formatters.scaleMoney(request.cashReceived),
                    changeGiven = Formatters.scaleMoney(request.changeGiven),
                    printStatus = PrintStatus.PENDIENTE,
                    printCount = 0,
                    issuerRtnDemo = if (request.llevaCai) fiscalCfg.issuerRtn else "",
                    caiDemo = if (request.llevaCai) fiscalCfg.cai else "",
                    authorizedRangeDemo = if (request.llevaCai) fiscalCfg.authorizedRange else "",
                    emissionLimitDateDemo = if (request.llevaCai) fiscalCfg.emissionLimitDate else "",
                    clientUuid = preGeneratedUuid,
                    localSequence = nextSequence,
                    deviceId = deviceId,
                    remoteVehicleId = route.remoteVehicleId,
                    remoteTransferId = route.remoteTransferId,
                    remoteInvoiceId = caiPreSyncedId,
                    remoteInvoiceCode = caiPreSyncedCode,
                    syncStatus = if (request.llevaCai && caiPreSyncedId != null) SyncStatus.SYNCED else SyncStatus.PENDING,
                    syncError = "",
                    syncedAt = if (request.llevaCai && caiPreSyncedId != null) now else null,
                    llevaCai = request.llevaCai,
                    esDocumentoFiscal = request.llevaCai
                )

                val invoiceId = database.invoiceDao().insertInvoice(invoiceEntity)

                val invoiceItems = itemDrafts.map { draft ->
                    val loadItem = draft.loadItem
                    val qty = draft.qty
                    val isLb = loadItem.unitSnapshot == UnitOfMeasure.LIBRA
                    InvoiceItemEntity(
                        invoiceId = invoiceId,
                        productId = loadItem.productId,
                        productCode = loadItem.productCodeSnapshot,
                        productName = loadItem.productNameSnapshot,
                        unitOfMeasure = loadItem.unitSnapshot,
                        quantity = qty,
                        unitPrice = draft.appliedUnitPrice,
                        lineSubtotal = draft.lineNetSubtotal,
                        lineUuid = UUID.randomUUID().toString(),
                        remoteCargaLineaId = loadItem.remoteCargaLineaId,
                        remoteProductId = loadItem.remoteProductId,
                        categoryName = loadItem.categoryNameSnapshot,
                        unitCode = loadItem.unitCodeSnapshot.ifBlank { loadItem.unitSnapshot.apiCode },
                        units = if (!isLb) qty else BigDecimal.ZERO.setScale(3),
                        pounds = if (isLb) qty else BigDecimal.ZERO.setScale(3),
                        discount = draft.lineDiscount,
                        basePrice = draft.baseUnitPrice,
                        isSpecialPrice = draft.isSpecialPrice
                    )
                }
                database.invoiceDao().insertInvoiceItems(invoiceItems)

                val movements = mutableListOf<InventoryMovementEntity>()
                for (draft in itemDrafts) {
                    val loadItem = draft.loadItem
                    val qty = draft.qty
                    val newRemaining = Formatters.scaleQuantity(loadItem.remainingQuantity.subtract(qty))
                    if (newRemaining < BigDecimal.ZERO) {
                        throw IllegalStateException("Inconsistencia detectada: el inventario del vehículo no puede quedar negativo.")
                    }
                    val newPounds = if (loadItem.unitSnapshot == UnitOfMeasure.LIBRA) newRemaining else loadItem.poundsAvailable
                    database.routeDao().updateRemainingQuantity(loadItem.id, newRemaining, newPounds)
                    movements += InventoryMovementEntity(
                        routeId = route.id,
                        productId = loadItem.productId,
                        productNameSnapshot = loadItem.productNameSnapshot,
                        unitSnapshot = loadItem.unitSnapshot,
                        invoiceId = invoiceId,
                        movementType = InventoryMovementType.VENTA_SALIDA,
                        quantityDelta = qty.negate(),
                        stockAfter = newRemaining,
                        reference = "Venta #$nextSequence ($documentNumber)",
                        createdAt = now
                    )
                }
                database.routeDao().insertMovements(movements)

                InvoiceWithItems(
                    invoice = invoiceEntity.copy(id = invoiceId),
                    items = invoiceItems
                )
            }
            Result.success(created)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Registra únicamente el resultado de impresión/reimpresión.
     * Nunca genera otra factura ni descuenta inventario nuevamente.
     */
    suspend fun recordPrintAttempt(invoiceId: Long, success: Boolean): Result<Unit> {
        val existing = database.invoiceDao().getInvoiceById(invoiceId)
            ?: return Result.failure(IllegalArgumentException("Factura no encontrada."))

        val currentCount = existing.invoice.printCount
        val (newStatus, newCount) = if (success) {
            val nextCount = currentCount + 1
            val status = if (nextCount > 1) PrintStatus.REIMPRESA else PrintStatus.IMPRESA
            status to nextCount
        } else {
            PrintStatus.ERROR to currentCount
        }
        database.invoiceDao().updatePrintStatus(invoiceId, newStatus, newCount)
        return Result.success(Unit)
    }

    suspend fun calculateSettlement(routeId: Long): RouteSettlementSummary? {
        val route = database.routeDao().getById(routeId) ?: return null
        val loadItems = database.routeDao().getLoadItems(routeId)
        val invoices = database.invoiceDao().getInvoicesForRoute(routeId)

        var totalSubtotal = BigDecimal.ZERO
        var totalTax = BigDecimal.ZERO
        var totalSales = BigDecimal.ZERO
        var cashSales = BigDecimal.ZERO
        var cashCount = 0
        var transferSales = BigDecimal.ZERO
        var transferCount = 0

        for (inv in invoices) {
            totalSubtotal = totalSubtotal.add(inv.invoice.subtotal)
            totalTax = totalTax.add(inv.invoice.taxAmount)
            totalSales = totalSales.add(inv.invoice.total)
            when (inv.invoice.paymentMethod) {
                PaymentMethod.EFECTIVO -> {
                    cashSales = cashSales.add(inv.invoice.total)
                    cashCount++
                }
                PaymentMethod.TRANSFERENCIA -> {
                    transferSales = transferSales.add(inv.invoice.total)
                    transferCount++
                }
                PaymentMethod.CREDITO -> Unit
            }
        }

        val (inventoryRows, initialValue, remainingValue) = DomainCalculations.buildSettlementInventoryRows(
            loadItems = loadItems,
            invoices = invoices
        )

        return RouteSettlementSummary(
            routeId = route.id,
            sellerName = route.sellerName,
            vehicleId = route.vehicleId,
            workDate = route.workDate,
            status = route.status,
            loadConfirmedAt = route.loadConfirmedAt,
            startedAt = route.startedAt,
            finishedAt = route.finishedAt,
            invoiceCount = invoices.size,
            totalSubtotal = Formatters.scaleMoney(totalSubtotal),
            totalTax = Formatters.scaleMoney(totalTax),
            totalSales = Formatters.scaleMoney(totalSales),
            cashSales = Formatters.scaleMoney(cashSales),
            cashCount = cashCount,
            transferSales = Formatters.scaleMoney(transferSales),
            transferCount = transferCount,
            initialInventoryValue = Formatters.scaleMoney(initialValue),
            remainingInventoryValue = Formatters.scaleMoney(remainingValue),
            inventoryRows = inventoryRows
        )
    }

    /**
     * Declara la finalización de ruta con inventario restante, dañados, pérdidas y observaciones,
     * generando un único `finish_uuid` idempotente guardado en Room.
     * Bloquea inmediatamente nuevas facturas en esta jornada.
     * NO libera el camión a Disponible; pasa a REGRESO_PENDIENTE_SYNC hasta confirmación de Django
     * (y luego a REGRESO_PENDIENTE_CHEQUEO hasta chequeo físico de Bodega en la web).
     */
    suspend fun declareRouteFinish(
        routeId: Long,
        declarations: List<ReturnLineDeclaration>,
        observations: String,
        cashCount: CashCountDeclaration? = null
    ): Result<RouteEntity> {
        return try {
            val updated = database.withTransaction {
                val route = database.routeDao().getById(routeId)
                    ?: throw IllegalStateException("Jornada no encontrada.")
                if (route.status != RouteStatus.EN_RUTA) {
                    throw IllegalStateException("Solo se puede finalizar una jornada que se encuentra EN RUTA.")
                }

                val finishUuid = route.finishUuid.ifBlank { UUID.randomUUID().toString() }
                val now = System.currentTimeMillis()
                val nowIso = Formatters.nowIsoOffset()

                val remainingList = declarations.map {
                    ReturnItemQuantityDto(
                        productoId = it.remoteProductId,
                        cantidad = Formatters.apiDecimal3(it.declaredRemaining.coerceAtLeast(BigDecimal.ZERO)),
                        codigo = it.productCode,
                        descripcion = it.productName
                    )
                }
                val damagedList = declarations
                    .filter { it.damagedQuantity > BigDecimal.ZERO }
                    .map {
                        ReturnItemQuantityDto(
                            productoId = it.remoteProductId,
                            cantidad = Formatters.apiDecimal3(it.damagedQuantity),
                            codigo = it.productCode,
                            descripcion = it.productName
                        )
                    }
                val lossList = declarations
                    .filter { it.lossQuantity > BigDecimal.ZERO }
                    .map {
                        ReturnItemQuantityDto(
                            productoId = it.remoteProductId,
                            cantidad = Formatters.apiDecimal3(it.lossQuantity),
                            codigo = it.productCode,
                            descripcion = it.productName
                        )
                    }

                val payload = FinishRouteRequest(
                    finishUuid = finishUuid,
                    observaciones = observations.trim(),
                    inventarioRestante = remainingList,
                    danados = damagedList,
                    perdidas = lossList,
                    emitidaLocalEn = nowIso,
                    conteoEfectivo = cashCount?.let {
                        CashCountDeclarationDto(
                            billetes500 = it.bills500,
                            billetes200 = it.bills200,
                            billetes100 = it.bills100,
                            billetes50 = it.bills50,
                            billetes20 = it.bills20,
                            billetes10 = it.bills10,
                            billetes5 = it.bills5,
                            billetes2 = it.bills2,
                            billetes1 = it.bills1,
                            monedasTotal = Formatters.apiDecimal2(it.coinsTotal),
                            efectivoTotal = Formatters.apiDecimal2(it.totalCashCounted)
                        )
                    },
                    vouchersTotal = Formatters.apiDecimal2(cashCount?.vouchersTotal ?: BigDecimal.ZERO),
                    cestasSobrantes = cashCount?.remainingCrates ?: 0
                )

                val saved = route.copy(
                    status = RouteStatus.REGRESO_PENDIENTE_SYNC,
                    finishUuid = finishUuid,
                    returnDeclaredAt = now,
                    finishedAt = now,
                    returnDeclarationJson = gson.toJson(payload),
                    returnSyncStatus = SyncStatus.PENDING,
                    returnSyncError = ""
                )
                database.routeDao().updateRoute(saved)
                saved
            }
            Result.success(updated)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Envía a POST /api/mobile/v1/transfers/<carga_id>/finish/ una declaración de regreso pendiente
     * conservando exactamente el mismo `finish_uuid` para idempotencia estricta.
     */
    suspend fun pushPendingRouteFinish(routeId: Long): Result<Pair<RouteEntity, String>> {
        val route = database.routeDao().getById(routeId)
            ?: return Result.failure(IllegalArgumentException("Jornada no encontrada."))
        val transferId = route.remoteTransferId
            ?: return Result.failure(IllegalStateException("Esta jornada no tiene transfer_id de Django asociado."))

        if (route.returnSyncStatus == SyncStatus.SYNCED &&
            (route.status == RouteStatus.REGRESO_PENDIENTE_CHEQUEO || route.status == RouteStatus.FINALIZADA)
        ) {
            return Result.success(route to "El regreso ya fue confirmado en Django.")
        }

        if (!connectivityMonitor.refreshNow()) {
            return Result.failure(
                IllegalStateException("Sin conexión. Regreso guardado localmente y pendiente de sincronización.")
            )
        }

        // Verificar que no queden facturas pendientes en esta misma ruta antes de cerrar el regreso en Django
        val routeInvoices = database.invoiceDao().getInvoicesForRoute(routeId)
        val pendingOnRoute = routeInvoices.count { it.invoice.syncStatus == SyncStatus.PENDING || it.invoice.syncStatus == SyncStatus.ERROR }
        if (pendingOnRoute > 0) {
            return Result.failure(
                IllegalStateException("Aún hay $pendingOnRoute factura(s) pendiente(s) por enviar antes de registrar el regreso.")
            )
        }

        val payload = runCatching {
            gson.fromJson(route.returnDeclarationJson, FinishRouteRequest::class.java)
        }.getOrNull() ?: FinishRouteRequest(
            finishUuid = route.finishUuid.ifBlank { UUID.randomUUID().toString() },
            observaciones = "Regreso declarado desde Android",
            emitidaLocalEn = Formatters.nowIsoOffset()
        )

        return try {
            val response = apiService.finishTransfer(cargaId = transferId, request = payload)
            if (response.isSuccessful) {
                val body = response.body()
                val syncedRoute = route.copy(
                    status = RouteStatus.REGRESO_PENDIENTE_CHEQUEO,
                    remoteStatus = body?.status ?: "regreso_pendiente_chequeo",
                    returnSyncStatus = SyncStatus.SYNCED,
                    returnSyncError = "",
                    syncedAt = System.currentTimeMillis()
                )
                database.routeDao().updateRoute(syncedRoute)
                val msg = body?.message ?: "Regreso recibido por Django. Pendiente de chequeo físico de bodega."
                Result.success(syncedRoute to msg)
            } else {
                val errBody = runCatching { response.errorBody()?.string() }.getOrNull()
                val msg = ApiErrorParser.parseHttpError(response.code(), errBody)
                val errored = route.copy(
                    returnSyncStatus = SyncStatus.ERROR,
                    returnSyncError = msg
                )
                database.routeDao().updateRoute(errored)
                Result.failure(IllegalStateException(msg))
            }
        } catch (t: Throwable) {
            val msg = ApiErrorParser.parseThrowable(t, sessionStore.getApiBaseUrl())
            val pending = route.copy(
                returnSyncStatus = SyncStatus.PENDING,
                returnSyncError = msg
            )
            database.routeDao().updateRoute(pending)
            Result.failure(IllegalStateException(msg, t))
        }
    }
}

class PrinterConfigRepository(
    private val database: PolloReyDatabase
) {
    fun observeConfig(): Flow<PrinterConfigEntity?> = database.printerConfigDao().observeConfig()

    suspend fun getConfig(): PrinterConfigEntity =
        database.printerConfigDao().getConfig() ?: PrinterConfigEntity()

    suspend fun saveConfig(config: PrinterConfigEntity) {
        database.printerConfigDao().upsertConfig(config.copy(id = 1))
    }
}

class CxcRepository(
    private val database: PolloReyDatabase,
    private val apiService: MobileApiService,
    private val sessionStore: SecureSessionStore,
    private val connectivityMonitor: ConnectivityMonitor
) {
    fun observeAllPayments(): Flow<List<CxcPaymentEntity>> = database.cxcPaymentDao().observeAll()

    fun observePendingCount(): Flow<Int> = database.cxcPaymentDao().observePendingCount()

    suspend fun registerCxcPayment(
        routeId: Long?,
        customer: CustomerEntity,
        amount: BigDecimal,
        paymentMethod: PaymentMethod,
        bankName: String,
        paymentReference: String,
        notes: String
    ): Result<CxcPaymentEntity> {
        if (amount <= BigDecimal.ZERO) {
            return Result.failure(IllegalArgumentException("El monto del abono debe ser mayor a cero."))
        }
        if (paymentMethod == PaymentMethod.TRANSFERENCIA && paymentReference.isBlank()) {
            return Result.failure(IllegalArgumentException("Ingrese el número de referencia o voucher bancario."))
        }
        val scaledAmount = Formatters.scaleMoney(amount)
        val clientUuid = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()

        val saved = database.withTransaction {
            val freshCust = database.customerDao().getById(customer.id) ?: customer
            val newBalance = Formatters.scaleMoney(freshCust.cxcBalance.subtract(scaledAmount).coerceAtLeast(BigDecimal.ZERO))
            database.customerDao().updateCxcBalance(freshCust.id, newBalance)

            val entity = CxcPaymentEntity(
                routeId = routeId,
                customerId = freshCust.id,
                remoteCustomerId = freshCust.remoteId,
                customerNameSnapshot = freshCust.name,
                clientUuid = clientUuid,
                amount = scaledAmount,
                paymentMethod = paymentMethod,
                paymentReference = paymentReference.trim(),
                bankName = if (paymentMethod == PaymentMethod.TRANSFERENCIA) bankName.trim() else "",
                notes = notes.trim(),
                collectedAt = now,
                syncStatus = SyncStatus.PENDING,
                syncError = ""
            )
            val id = database.cxcPaymentDao().insert(entity)
            entity.copy(id = id)
        }

        if (connectivityMonitor.refreshNow() && !sessionStore.getAccessToken().isNullOrBlank()) {
            syncSinglePayment(saved)
        }

        return Result.success(database.cxcPaymentDao().getPendingSync().firstOrNull { it.id == saved.id } ?: saved)
    }

    suspend fun syncSinglePayment(payment: CxcPaymentEntity): Result<CxcPaymentEntity> {
        if (!connectivityMonitor.refreshNow()) {
            return Result.failure(IllegalStateException("Sin conexión. Abono guardado localmente para sincronizar luego."))
        }
        return try {
            val localCust = payment.customerId?.let { database.customerDao().getById(it) }
            val req = CxcPaymentUploadRequest(
                uuid = payment.clientUuid,
                clienteId = payment.remoteCustomerId ?: localCust?.remoteId,
                clienteMobileUuid = localCust?.mobileUuid?.takeIf { it.isNotBlank() },
                transferId = payment.routeId?.let { database.routeDao().getById(it)?.remoteTransferId },
                monto = Formatters.apiDecimal2(payment.amount),
                formaPago = payment.paymentMethod.apiCode,
                banco = payment.bankName,
                referenciaPago = payment.paymentReference,
                observaciones = payment.notes,
                cobradoLocalEn = Formatters.nowIsoOffset()
            )
            val resp = apiService.createCxcPayment(req)
            val body = resp.body()
            if (resp.isSuccessful && body != null && (body.status == "synced" || body.status == "already_synced")) {
                val now = System.currentTimeMillis()
                database.cxcPaymentDao().updateSyncState(
                    id = payment.id,
                    status = SyncStatus.SYNCED,
                    error = "",
                    remotePaymentId = body.abonoId,
                    remotePaymentCode = body.codigo.orEmpty(),
                    syncedAt = now
                )
                body.nuevoSaldo?.toBigDecimalOrNull()?.let { serverBal ->
                    payment.customerId?.let { cid -> database.customerDao().updateCxcBalance(cid, Formatters.scaleMoney(serverBal)) }
                }
                Result.success(
                    payment.copy(
                        syncStatus = SyncStatus.SYNCED,
                        syncedAt = now,
                        remotePaymentId = body.abonoId,
                        remotePaymentCode = body.codigo.orEmpty()
                    )
                )
            } else {
                val errBody = runCatching { resp.errorBody()?.string() }.getOrNull()
                val msg = body?.message ?: ApiErrorParser.parseHttpError(resp.code(), errBody)
                database.cxcPaymentDao().updateSyncState(id = payment.id, status = SyncStatus.ERROR, error = msg)
                Result.failure(IllegalStateException(msg))
            }
        } catch (t: Throwable) {
            val msg = ApiErrorParser.parseThrowable(t, sessionStore.getApiBaseUrl())
            database.cxcPaymentDao().updateSyncState(id = payment.id, status = SyncStatus.PENDING, error = msg)
            Result.failure(IllegalStateException(msg, t))
        }
    }
}
