package hn.pollorey.vendedorforaneo.data.remote

import hn.pollorey.vendedorforaneo.data.remote.dto.AppVersionResponse
import hn.pollorey.vendedorforaneo.data.remote.dto.AssignedVehicleResponse
import hn.pollorey.vendedorforaneo.data.remote.dto.CategoriesResponse
import hn.pollorey.vendedorforaneo.data.remote.dto.CustomerCreateRequest
import hn.pollorey.vendedorforaneo.data.remote.dto.CustomerCreateResponse
import hn.pollorey.vendedorforaneo.data.remote.dto.CustomerFavoriteToggleRequest
import hn.pollorey.vendedorforaneo.data.remote.dto.CustomerFavoriteToggleResponse
import hn.pollorey.vendedorforaneo.data.remote.dto.CustomersResponse
import hn.pollorey.vendedorforaneo.data.remote.dto.ListaZonaUpsertRequest
import hn.pollorey.vendedorforaneo.data.remote.dto.ListaZonaUpsertResponse
import hn.pollorey.vendedorforaneo.data.remote.dto.ListasZonaResponse
import hn.pollorey.vendedorforaneo.data.remote.dto.CxcPaymentBatchRequest
import hn.pollorey.vendedorforaneo.data.remote.dto.CxcPaymentBatchResponse
import hn.pollorey.vendedorforaneo.data.remote.dto.CxcPaymentSyncResultDto
import hn.pollorey.vendedorforaneo.data.remote.dto.CxcPaymentUploadRequest
import hn.pollorey.vendedorforaneo.data.remote.dto.FinishRouteRequest
import hn.pollorey.vendedorforaneo.data.remote.dto.FinishRouteResponse
import hn.pollorey.vendedorforaneo.data.remote.dto.GeneralProductsResponse
import hn.pollorey.vendedorforaneo.data.remote.dto.InvoiceBatchRequest
import hn.pollorey.vendedorforaneo.data.remote.dto.InvoiceBatchResponse
import hn.pollorey.vendedorforaneo.data.remote.dto.InvoiceSyncResultDto
import hn.pollorey.vendedorforaneo.data.remote.dto.InvoiceUploadRequest
import hn.pollorey.vendedorforaneo.data.remote.dto.LoadRequestCreateBody
import hn.pollorey.vendedorforaneo.data.remote.dto.LoadRequestCreateResponse
import hn.pollorey.vendedorforaneo.data.remote.dto.LoadRequestListResponse
import hn.pollorey.vendedorforaneo.data.remote.dto.LoginRequest
import hn.pollorey.vendedorforaneo.data.remote.dto.LoginResponse
import hn.pollorey.vendedorforaneo.data.remote.dto.LogoutResponse
import hn.pollorey.vendedorforaneo.data.remote.dto.ManagementTaskListResponse
import hn.pollorey.vendedorforaneo.data.remote.dto.ManagementTaskStatusRequest
import hn.pollorey.vendedorforaneo.data.remote.dto.ManagementTaskStatusResponse
import hn.pollorey.vendedorforaneo.data.remote.dto.ProductsResponse
import hn.pollorey.vendedorforaneo.data.remote.dto.ProfileResponse
import hn.pollorey.vendedorforaneo.data.remote.dto.RefreshRequest
import hn.pollorey.vendedorforaneo.data.remote.dto.RefreshResponse
import hn.pollorey.vendedorforaneo.data.remote.dto.SpecialPricesResponse
import hn.pollorey.vendedorforaneo.data.remote.dto.SpecialProductRequestCreateBody
import hn.pollorey.vendedorforaneo.data.remote.dto.SpecialProductRequestCreateResponse
import hn.pollorey.vendedorforaneo.data.remote.dto.SpecialProductRequestListResponse
import hn.pollorey.vendedorforaneo.data.remote.dto.SyncStatusResponse
import hn.pollorey.vendedorforaneo.data.remote.dto.TransferActionResponse
import hn.pollorey.vendedorforaneo.data.remote.dto.TransferCreateRequest
import hn.pollorey.vendedorforaneo.data.remote.dto.TransferListResponse
import hn.pollorey.vendedorforaneo.data.remote.dto.VehicleInventoryResponse
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Contrato oficial Retrofit basado estrictamente en docs/mobile_api_contract.md
 * Base URL configurada por BuildConfig: /api/mobile/v1/
 */
interface MobileApiService {

    // 1. Control de versión de la aplicación
    @GET("/api/app-version/")
    suspend fun getAppVersion(): Response<AppVersionResponse>

    // 2. Autenticación y Perfil
    @POST("auth/login/")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/refresh/")
    fun refreshTokenSync(@Body request: RefreshRequest): Call<RefreshResponse>

    @POST("auth/logout/")
    suspend fun logout(): Response<LogoutResponse>

    @GET("users/me/")
    suspend fun getMyProfile(): Response<ProfileResponse>

    // 3. Catálogo de Productos y Categorías
    @GET("products/")
    suspend fun getProducts(
        @Query("updated_after") updatedAfter: String? = null,
        @Query("q") query: String? = null,
        @Query("categoria_id") categoryId: Long? = null
    ): Response<ProductsResponse>

    @GET("categories/")
    suspend fun getCategories(
        @Query("updated_after") updatedAfter: String? = null
    ): Response<CategoriesResponse>

    @GET("precios-especiales/")
    suspend fun getSpecialPrices(): Response<SpecialPricesResponse>

    @GET("special-prices/")
    suspend fun getSpecialPricesAlt(): Response<SpecialPricesResponse>

    // 4. Clientes
    @GET("customers/")
    suspend fun getCustomers(
        @Query("updated_after") updatedAfter: String? = null,
        @Query("q") query: String? = null,
        @Query("zona") zona: String? = null,
        @Query("ruta") ruta: String? = null
    ): Response<CustomersResponse>

    @POST("customers/")
    suspend fun createCustomer(@Body request: CustomerCreateRequest): Response<CustomerCreateResponse>

    @POST("customers/favorito/")
    suspend fun toggleCustomerFavorite(@Body request: CustomerFavoriteToggleRequest): Response<CustomerFavoriteToggleResponse>

    @GET("customers/listas-zona/")
    suspend fun getZoneLists(): Response<ListasZonaResponse>

    @POST("customers/listas-zona/")
    suspend fun upsertZoneList(@Body request: ListaZonaUpsertRequest): Response<ListaZonaUpsertResponse>

    // 5. Vehículo, Inventario y Transferencias de Carga
    @GET("vehicles/assigned/")
    suspend fun getAssignedVehicle(): Response<AssignedVehicleResponse>

    @GET("inventory/vehicle/")
    suspend fun getVehicleInventory(
        @Query("fecha") fecha: String? = null
    ): Response<VehicleInventoryResponse>

    @GET("transfers/")
    suspend fun getTransfers(): Response<TransferListResponse>

    @POST("transfers/")
    suspend fun createTransfer(@Body request: TransferCreateRequest): Response<TransferActionResponse>

    @POST("transfers/{carga_id}/confirm/")
    suspend fun confirmTransfer(@Path("carga_id") cargaId: Long): Response<TransferActionResponse>

    @POST("transfers/{carga_id}/finish/")
    suspend fun finishTransfer(
        @Path("carga_id") cargaId: Long,
        @Body request: FinishRouteRequest
    ): Response<FinishRouteResponse>

    // 6. v1.1 Solicitudes de Carga y Encargos de Gerencia
    @GET("requests/")
    suspend fun getLoadRequests(): Response<LoadRequestListResponse>

    @POST("requests/")
    suspend fun createLoadRequest(@Body request: LoadRequestCreateBody): Response<LoadRequestCreateResponse>

    @GET("tasks/")
    suspend fun getManagementTasks(): Response<ManagementTaskListResponse>

    @POST("tasks/{task_id}/status/")
    suspend fun updateManagementTaskStatus(
        @Path("task_id") taskId: Long,
        @Body request: ManagementTaskStatusRequest
    ): Response<ManagementTaskStatusResponse>

    // 7. Facturación Móvil y Sincronización por Lotes
    @POST("invoices/")
    suspend fun createInvoice(@Body request: InvoiceUploadRequest): Response<InvoiceSyncResultDto>

    @POST("invoices/batch/")
    suspend fun syncInvoicesBatch(@Body request: InvoiceBatchRequest): Response<InvoiceBatchResponse>

    // 7. Estado de Sincronización
    @GET("sync/status/")
    suspend fun getSyncStatus(): Response<SyncStatusResponse>

    // 8. Abonos a Cuentas por Cobrar (CxC)
    @POST("cxc/payments/")
    suspend fun createCxcPayment(@Body request: CxcPaymentUploadRequest): Response<CxcPaymentSyncResultDto>

    @POST("cxc/payments/batch/")
    suspend fun syncCxcPaymentsBatch(@Body request: CxcPaymentBatchRequest): Response<CxcPaymentBatchResponse>

    // 9. Productos generales y solicitudes especiales a Gerencia
    @GET("/api/movil/productos-generales/")
    suspend fun searchGeneralProducts(
        @Query("q") query: String? = null
    ): Response<GeneralProductsResponse>

    @GET("/api/movil/solicitudes-productos-especiales/")
    suspend fun getSpecialProductRequests(): Response<SpecialProductRequestListResponse>

    @POST("/api/movil/solicitudes-productos-especiales/")
    suspend fun createSpecialProductRequest(
        @Body request: SpecialProductRequestCreateBody
    ): Response<SpecialProductRequestCreateResponse>
}
