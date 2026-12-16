package hn.pollorey.vendedorforaneo.data.remote.dto

import com.google.gson.annotations.SerializedName

data class AppVersionResponse(
    @SerializedName("min_version_code") val minVersionCode: Int = 0,
    @SerializedName("latest_version_name") val latestVersionName: String = "",
    @SerializedName("download_url") val downloadUrl: String = "",
    @SerializedName("update_message") val updateMessage: String = "",
    @SerializedName("force_update") val forceUpdate: Boolean = false
)

// =========================
// 1. Autenticación y Perfil
// =========================

data class LoginRequest(
    @SerializedName("username") val username: String,
    @SerializedName("password") val password: String
)

data class RefreshRequest(
    @SerializedName("refresh") val refresh: String
)

data class RefreshResponse(
    @SerializedName("access") val access: String
)

data class LogoutResponse(
    @SerializedName("status") val status: String?,
    @SerializedName("server_time") val serverTime: String?
)

data class UserDto(
    @SerializedName("id") val id: Long,
    @SerializedName("username") val username: String,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("email") val email: String? = "",
    @SerializedName("phone") val phone: String? = "",
    @SerializedName("is_active") val isActive: Boolean = true
)

data class VendedorDto(
    @SerializedName("id") val id: Long,
    @SerializedName("nombre") val nombre: String
)

data class RoleDto(
    @SerializedName("code") val code: String? = "",
    @SerializedName("name") val name: String? = ""
)

data class VehicleDto(
    @SerializedName("id") val id: Long,
    @SerializedName("codigo") val codigo: String,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("tipo") val tipo: String? = null,
    @SerializedName("tipo_label") val tipoLabel: String? = null
)

data class PuntoVentaDto(
    @SerializedName("id") val id: Long,
    @SerializedName("code") val code: String,
    @SerializedName("name") val name: String
)

data class LoginResponse(
    @SerializedName("access") val access: String,
    @SerializedName("refresh") val refresh: String,
    @SerializedName("user") val user: UserDto,
    @SerializedName("vendedor") val vendedor: VendedorDto,
    @SerializedName("rol") val rol: RoleDto?,
    @SerializedName("vehiculo_asignado") val vehiculoAsignado: VehicleDto?,
    @SerializedName("punto_venta") val puntoVenta: PuntoVentaDto?,
    @SerializedName("permisos") val permisos: Map<String, String>? = emptyMap(),
    @SerializedName("server_time") val serverTime: String?
)

data class ProfileResponse(
    @SerializedName("user") val user: UserDto,
    @SerializedName("vendedor") val vendedor: VendedorDto,
    @SerializedName("rol") val rol: RoleDto?,
    @SerializedName("vehiculo_asignado") val vehiculoAsignado: VehicleDto?,
    @SerializedName("punto_venta") val puntoVenta: PuntoVentaDto?,
    @SerializedName("permisos") val permisos: Map<String, String>? = emptyMap(),
    @SerializedName("server_time") val serverTime: String?
)

data class AssignedVehicleResponse(
    @SerializedName("vehiculo") val vehiculo: VehicleDto?,
    @SerializedName("server_time") val serverTime: String?
)

// =========================
// 2. Categorías y Productos
// =========================

data class CategoryDto(
    @SerializedName("id") val id: Long,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("activa") val activa: Boolean = true,
    @SerializedName("pendiente_revision") val pendienteRevision: Boolean = false,
    @SerializedName("actualizado_en") val actualizadoEn: String? = ""
)

data class CategoriesResponse(
    @SerializedName("count") val count: Int = 0,
    @SerializedName("incremental") val incremental: Boolean = false,
    @SerializedName("server_time") val serverTime: String? = null,
    @SerializedName("results") val results: List<CategoryDto> = emptyList()
)

data class ProductDto(
    @SerializedName("id") val id: Long,
    @SerializedName("codigo") val codigo: String = "",
    @SerializedName(value = "descripcion", alternate = ["nombre", "name"]) val descripcion: String = "",
    @SerializedName("categoria_id") val categoriaId: Long? = null,
    @SerializedName("categoria_nombre") val categoriaNombre: String? = "",
    @SerializedName("categoria_confirmada") val categoriaConfirmada: Boolean = true,
    @SerializedName("unidad") val unidad: String? = "unidad",
    @SerializedName("unidad_medida") val unidadMedida: String? = "UN",
    @SerializedName(value = "precio_vigente", alternate = ["precio", "price", "precio_base"]) val precioVigente: String = "0.00",
    @SerializedName(value = "precio_minimo", alternate = ["min_price", "precio_min"]) val precioMinimo: String? = null,
    @SerializedName(value = "existencia_bodega", alternate = ["stock", "disponible", "disponible_bodega"]) val existenciaBodega: String? = null,
    @SerializedName("usa_decimales") val usaDecimales: Boolean = false,
    @SerializedName(value = "activo", alternate = ["is_active", "active"]) val activoRaw: Boolean? = null,
    @SerializedName("estado") val estadoRaw: String? = null,
    @SerializedName("actualizado_en") val actualizadoEn: String? = ""
) {
    fun resolvedIsActive(): Boolean {
        if (activoRaw != null) return activoRaw
        val st = estadoRaw?.trim()?.lowercase()
        if (!st.isNullOrBlank()) {
            return st in setOf("activo", "activa", "active", "1", "true", "habilitado")
        }
        return true
    }
}

data class SpecialPriceDto(
    @SerializedName("cliente_id") val clienteId: Long? = null,
    @SerializedName("producto_id") val productoId: Long,
    @SerializedName(value = "precio_especial", alternate = ["precio", "price"]) val precioEspecial: String = "0.00",
    @SerializedName("actualizado_en") val actualizadoEn: String? = ""
)

data class SpecialPricesResponse(
    @SerializedName("count") val count: Int = 0,
    @SerializedName("server_time") val serverTime: String? = null,
    @SerializedName(value = "results", alternate = ["precios_especiales"]) val results: List<SpecialPriceDto> = emptyList()
)

data class ProductsResponse(
    @SerializedName("count") val count: Int = 0,
    @SerializedName("incremental") val incremental: Boolean = false,
    @SerializedName("server_time") val serverTime: String? = null,
    @SerializedName("results") val results: List<ProductDto> = emptyList(),
    @SerializedName("precios_especiales") val preciosEspeciales: List<SpecialPriceDto>? = null
)

// =========================
// 3. Clientes
// =========================

data class CatalogOptionDto(
    @SerializedName("code") val code: String,
    @SerializedName("name") val name: String
)

data class CustomerDto(
    @SerializedName("id") val id: Long,
    @SerializedName("codigo") val codigo: String? = "",
    @SerializedName("mobile_uuid") val mobileUuid: String? = null,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("telefono") val telefono: String? = "",
    @SerializedName("zona") val zona: String? = "24_de_mayo",
    @SerializedName("zona_label") val zonaLabel: String? = "",
    @SerializedName("ruta") val ruta: String? = "olanchito",
    @SerializedName("ruta_label") val rutaLabel: String? = "",
    @SerializedName("direccion") val direccion: String? = "",
    @SerializedName("punto_id") val puntoId: Long? = null,
    @SerializedName("punto_code") val puntoCode: String? = null,
    @SerializedName("punto_nombre") val puntoNombre: String? = null,
    @SerializedName("vendedor_id") val vendedorId: Long? = null,
    @SerializedName("activo") val activo: Boolean = true,
    @SerializedName("creado_en") val creadoEn: String? = null,
    @SerializedName("actualizado_en") val actualizadoEn: String? = "",
    @SerializedName("rtn") val rtn: String? = "",
    @SerializedName("saldo_pendiente") val saldoPendiente: String? = "0.00",
    @SerializedName("limite_credito") val limiteCredito: String? = "0.00",
    @SerializedName("descuento_porcentaje") val descuentoPorcentaje: String? = "0.00",
    @SerializedName("solo_contado") val soloContado: Boolean = true,
    @SerializedName("credito_autorizado") val creditoAutorizado: Boolean? = null,
    @SerializedName("is_favorito") val isFavorito: Boolean? = null,
    @SerializedName("precios_especiales") val preciosEspeciales: List<SpecialPriceDto>? = null
)

data class CustomersResponse(
    @SerializedName("count") val count: Int = 0,
    @SerializedName("incremental") val incremental: Boolean = false,
    @SerializedName("zonas") val zonas: List<CatalogOptionDto> = emptyList(),
    @SerializedName("rutas") val rutas: List<CatalogOptionDto> = emptyList(),
    @SerializedName("server_time") val serverTime: String? = null,
    @SerializedName("results") val results: List<CustomerDto> = emptyList(),
    @SerializedName("precios_especiales") val preciosEspeciales: List<SpecialPriceDto>? = null
)

data class CustomerCreateRequest(
    @SerializedName("mobile_uuid") val mobileUuid: String,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("telefono") val telefono: String,
    @SerializedName("zona") val zona: String,
    @SerializedName("ruta") val ruta: String,
    @SerializedName("direccion") val direccion: String = ""
)

data class CustomerCreateResponse(
    @SerializedName("status") val status: String? = null,
    @SerializedName("cliente") val cliente: CustomerDto? = null,
    @SerializedName("advertencias") val advertencias: List<String>? = null,
    @SerializedName("detail") val detail: String? = null,
    @SerializedName("duplicado") val duplicado: CustomerDto? = null
)

data class CustomerFavoriteToggleRequest(
    @SerializedName("cliente_id") val clienteId: Long? = null,
    @SerializedName("mobile_uuid") val mobileUuid: String? = null,
    @SerializedName("is_favorito") val isFavorito: Boolean
)

data class CustomerFavoriteToggleResponse(
    @SerializedName("status") val status: String? = null,
    @SerializedName("is_favorito") val isFavorito: Boolean? = null,
    @SerializedName("detail") val detail: String? = null
)

data class ListaZonaDto(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("mobile_uuid") val mobileUuid: String? = null,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("zona_codigo") val zonaCodigo: String? = "",
    @SerializedName("descripcion") val descripcion: String? = "",
    @SerializedName("orden") val orden: Int? = 0,
    @SerializedName("activa") val activa: Boolean? = true,
    @SerializedName("cliente_ids") val clienteIds: List<Long>? = null,
    @SerializedName("cliente_uuids") val clienteUuids: List<String>? = null,
    @SerializedName("actualizado_en") val actualizadoEn: String? = ""
)

data class ListasZonaResponse(
    @SerializedName("results") val results: List<ListaZonaDto>? = null,
    @SerializedName("server_time") val serverTime: String? = null
)

data class ListaZonaUpsertRequest(
    @SerializedName("mobile_uuid") val mobileUuid: String,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("zona_codigo") val zonaCodigo: String = "",
    @SerializedName("descripcion") val descripcion: String = "",
    @SerializedName("orden") val orden: Int = 0,
    @SerializedName("activa") val activa: Boolean = true,
    @SerializedName("cliente_ids") val clienteIds: List<Long> = emptyList(),
    @SerializedName("cliente_uuids") val clienteUuids: List<String> = emptyList()
)

data class ListaZonaUpsertResponse(
    @SerializedName("status") val status: String? = null,
    @SerializedName("lista") val lista: ListaZonaDto? = null,
    @SerializedName("detail") val detail: String? = null
)

// =========================
// 4. Inventario y Transferencias
// =========================

data class WarehouseStockDto(
    @SerializedName("producto_id") val productoId: Long,
    @SerializedName("codigo") val codigo: String,
    @SerializedName("descripcion") val descripcion: String,
    @SerializedName("unidad") val unidad: String,
    @SerializedName("unidad_medida") val unidadMedida: String,
    @SerializedName("precio_vigente") val precioVigente: String,
    @SerializedName("disponible_bodega") val disponibleBodega: String
)

data class TransferLineDto(
    @SerializedName("carga_linea_id") val cargaLineaId: Long,
    @SerializedName("producto_id") val productoId: Long,
    @SerializedName("codigo") val codigo: String,
    @SerializedName("descripcion") val descripcion: String,
    @SerializedName("categoria_nombre") val categoriaNombre: String? = "",
    @SerializedName("unidad") val unidad: String? = "unidad",
    @SerializedName("unidad_medida") val unidadMedida: String? = "UN",
    @SerializedName("lote") val lote: String? = null,
    @SerializedName("fecha_vencimiento") val fechaVencimiento: String? = null,
    @SerializedName("cantidad_cargada") val cantidadCargada: String = "0.000",
    @SerializedName("despachado") val despachado: String? = "0.000",
    @SerializedName("vendido") val vendido: String = "0.000",
    @SerializedName("disponible") val disponible: String = "0.000",
    @SerializedName("precio_vigente") val precioVigente: String = "0.00",
    @SerializedName(value = "precio_minimo", alternate = ["min_price", "precio_min"]) val precioMinimo: String? = null
)

data class TransferDto(
    @SerializedName("transfer_id") val transferId: Long,
    @SerializedName("mobile_uuid") val mobileUuid: String? = null,
    @SerializedName("bodega_origen") val bodegaOrigen: String? = "Bodega Principal",
    @SerializedName("vehiculo") val vehiculo: VehicleDto? = null,
    @SerializedName("vendedor") val vendedor: VendedorDto? = null,
    @SerializedName("fecha") val fecha: String,
    @SerializedName("estado") val estado: String,
    @SerializedName("ruta_autorizada") val rutaAutorizada: String? = null,
    @SerializedName("modalidad_jornada") val modalidadJornada: String? = null,
    @SerializedName("origen") val origen: String? = null,
    @SerializedName("finish_uuid") val finishUuid: String? = null,
    @SerializedName("confirmada_en") val confirmadaEn: String? = null,
    @SerializedName("chequeo_salida_aprobado") val chequeoSalidaAprobado: Boolean = false,
    @SerializedName("chequeo_salida_en") val chequeoSalidaEn: String? = null,
    @SerializedName("regreso_declarado_en") val regresoDeclaradoEn: String? = null,
    @SerializedName("creado_en") val creadoEn: String? = null,
    @SerializedName("lineas") val lineas: List<TransferLineDto> = emptyList()
)

data class VehicleInventoryResponse(
    @SerializedName("vehiculo") val vehiculo: VehicleDto?,
    @SerializedName("fecha") val fecha: String,
    @SerializedName("carga") val carga: TransferDto?,
    @SerializedName("bodega_disponible") val bodegaDisponible: List<WarehouseStockDto> = emptyList(),
    @SerializedName("server_time") val serverTime: String? = null
)

data class TransferCreateItemRequest(
    @SerializedName("producto_id") val productoId: Long,
    @SerializedName("cantidad") val cantidad: String
)

data class TransferCreateRequest(
    @SerializedName("mobile_uuid") val mobileUuid: String,
    @SerializedName("fecha") val fecha: String,
    @SerializedName("nota") val nota: String = "Carga solicitada desde Android",
    @SerializedName("items") val items: List<TransferCreateItemRequest>
)

data class TransferActionResponse(
    @SerializedName("status") val status: String? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("transfer") val transfer: TransferDto? = null
)

data class TransferListResponse(
    @SerializedName("results") val results: List<TransferDto> = emptyList(),
    @SerializedName("server_time") val serverTime: String? = null
)

// =========================
// 5. Facturación y Sincronización
// =========================

data class InvoiceLineUploadRequest(
    @SerializedName("carga_linea_id") val cargaLineaId: Long?,
    @SerializedName("producto_id") val productoId: Long?,
    @SerializedName("codigo_producto") val codigoProducto: String,
    @SerializedName("descripcion") val descripcion: String,
    @SerializedName("categoria") val categoria: String,
    @SerializedName("unidad_medida") val unidadMedida: String,
    @SerializedName("unidades") val unidades: String,
    @SerializedName("libras") val libras: String,
    @SerializedName("cantidad") val cantidad: String,
    @SerializedName("precio_unitario") val precioUnitario: String,
    @SerializedName("precio_base") val precioBase: String? = null,
    @SerializedName("es_precio_especial") val esPrecioEspecial: Boolean = false,
    @SerializedName("descuento") val descuento: String = "0.00",
    @SerializedName("importe") val importe: String
)

data class InvoiceUploadRequest(
    @SerializedName("uuid") val uuid: String,
    @SerializedName("vehiculo_id") val vehiculoId: Long?,
    @SerializedName("transfer_id") val transferId: Long?,
    @SerializedName("cliente_id") val clienteId: Long?,
    @SerializedName("cliente_mobile_uuid") val clienteMobileUuid: String? = null,
    @SerializedName("emitida_local_en") val emitidaLocalEn: String,
    @SerializedName("secuencia_local") val secuenciaLocal: Int,
    @SerializedName("dispositivo_id") val dispositivoId: String,
    @SerializedName("lleva_cai") val llevaCai: Boolean = false,
    @SerializedName("tipo_documento") val tipoDocumento: String = "COMPROBANTE_INTERNO",
    @SerializedName("forma_pago") val formaPago: String,
    @SerializedName("referencia_pago") val referenciaPago: String = "",
    @SerializedName("banco") val banco: String = "",
    @SerializedName("descuento_total") val descuentoTotal: String = "0.00",
    @SerializedName("tasa_isv") val tasaIsv: Int = 0,
    @SerializedName("isv_total") val isvTotal: String = "0.00",
    @SerializedName("efectivo_recibido") val efectivoRecibido: String = "0.00",
    @SerializedName("cambio_entregado") val cambioEntregado: String = "0.00",
    @SerializedName("lineas") val lineas: List<InvoiceLineUploadRequest>
)

data class InvoiceBatchRequest(
    @SerializedName("invoices") val invoices: List<InvoiceUploadRequest>
)

data class InvoiceSyncResultDto(
    @SerializedName("uuid") val uuid: String? = null,
    @SerializedName("status") val status: String,
    @SerializedName("factura_id") val facturaId: Long? = null,
    @SerializedName("codigo") val codigo: String? = null,
    @SerializedName("estado_sincronizacion") val estadoSincronizacion: String? = null,
    @SerializedName("es_documento_fiscal") val esDocumentoFiscal: Boolean? = null,
    @SerializedName("incident_id") val incidentId: Long? = null,
    @SerializedName("recibido_en") val recibidoEn: String? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("reason") val reason: String? = null
)

data class InvoiceBatchSummaryDto(
    @SerializedName("synced") val synced: Int = 0,
    @SerializedName("already_synced") val alreadySynced: Int = 0,
    @SerializedName("conflict") val conflict: Int = 0,
    @SerializedName("rejected") val rejected: Int = 0
)

data class InvoiceBatchResponse(
    @SerializedName("server_time") val serverTime: String? = null,
    @SerializedName("summary") val summary: InvoiceBatchSummaryDto? = null,
    @SerializedName("results") val results: List<InvoiceSyncResultDto> = emptyList()
)

data class SyncConflictSummaryDto(
    @SerializedName("incident_id") val incidentId: Long,
    @SerializedName("uuid") val uuid: String,
    @SerializedName("tipo_conflicto") val tipoConflicto: String,
    @SerializedName("mensaje") val mensaje: String,
    @SerializedName("creado_en") val creadoEn: String? = null
)

data class SyncCargaSummaryDto(
    @SerializedName("transfer_id") val transferId: Long,
    @SerializedName("estado") val estado: String,
    @SerializedName("fecha") val fecha: String
)

data class SyncStatusResponse(
    @SerializedName("server_time") val serverTime: String? = null,
    @SerializedName("vehiculo_id") val vehiculoId: Long? = null,
    @SerializedName("carga_hoy") val cargaHoy: SyncCargaSummaryDto? = null,
    @SerializedName("facturas_sincronizadas_hoy") val facturasSincronizadasHoy: Int = 0,
    @SerializedName("facturas_sincronizadas_total") val facturasSincronizadasTotal: Int = 0,
    @SerializedName("ultima_secuencia_hoy") val ultimaSecuenciaHoy: Int? = null,
    @SerializedName("conflictos_pendientes") val conflictosPendientes: List<SyncConflictSummaryDto> = emptyList()
)

// =========================
// 6. v1.1: Finalización de Ruta (Regreso), Solicitudes de Carga y Encargos de Gerencia
// =========================

data class ReturnItemQuantityDto(
    @SerializedName("producto_id") val productoId: Long,
    @SerializedName("cantidad") val cantidad: String,
    @SerializedName("codigo") val codigo: String = "",
    @SerializedName("descripcion") val descripcion: String = ""
)

data class CashCountDeclarationDto(
    @SerializedName("billetes_500") val billetes500: Int = 0,
    @SerializedName("billetes_200") val billetes200: Int = 0,
    @SerializedName("billetes_100") val billetes100: Int = 0,
    @SerializedName("billetes_50") val billetes50: Int = 0,
    @SerializedName("billetes_20") val billetes20: Int = 0,
    @SerializedName("billetes_10") val billetes10: Int = 0,
    @SerializedName("billetes_5") val billetes5: Int = 0,
    @SerializedName("billetes_2") val billetes2: Int = 0,
    @SerializedName("billetes_1") val billetes1: Int = 0,
    @SerializedName("monedas_total") val monedasTotal: String = "0.00",
    @SerializedName("efectivo_total") val efectivoTotal: String = "0.00"
)

data class FinishRouteRequest(
    @SerializedName("finish_uuid") val finishUuid: String,
    @SerializedName("observaciones") val observaciones: String = "",
    @SerializedName("inventario_restante") val inventarioRestante: List<ReturnItemQuantityDto> = emptyList(),
    @SerializedName("danados") val danados: List<ReturnItemQuantityDto> = emptyList(),
    @SerializedName("perdidas") val perdidas: List<ReturnItemQuantityDto> = emptyList(),
    @SerializedName("emitida_local_en") val emitidaLocalEn: String,
    @SerializedName("conteo_efectivo") val conteoEfectivo: CashCountDeclarationDto? = null,
    @SerializedName("vouchers_total") val vouchersTotal: String = "0.00",
    @SerializedName("cestas_sobrantes") val cestasSobrantes: Int = 0
)

data class VehicleStateDto(
    @SerializedName("code") val code: String? = null,
    @SerializedName("label") val label: String? = null
)

data class FinishRouteResponse(
    @SerializedName("status") val status: String? = null,
    @SerializedName("already_processed") val alreadyProcessed: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("vehicle_state") val vehicleState: Any? = null,
    @SerializedName("transfer") val transfer: TransferDto? = null,
    @SerializedName("server_time") val serverTime: String? = null
)

data class RequestWarehouseStockDto(
    @SerializedName("id") val id: Long,
    @SerializedName("codigo") val codigo: String? = "",
    @SerializedName("nombre") val nombre: String,
    @SerializedName("unidad") val unidad: String? = "unidad",
    @SerializedName("categoria_nombre") val categoriaNombre: String? = "",
    @SerializedName("stock_disponible") val stockDisponible: String = "0.000"
)

data class ModalityOptionDto(
    @SerializedName("value") val value: String,
    @SerializedName("label") val label: String
)

data class LoadRequestLineDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("producto_id") val productoId: Long,
    @SerializedName("producto_codigo") val productoCodigo: String? = "",
    @SerializedName("producto_nombre") val productoNombre: String = "",
    @SerializedName("unidad") val unidad: String? = "unidad",
    @SerializedName("cantidad_solicitada") val cantidadSolicitada: String = "0.000",
    @SerializedName("cantidad_aprobada") val cantidadAprobada: String? = null,
    @SerializedName("cantidad_preparada") val cantidadPreparada: String? = null,
    @SerializedName("observacion") val observacion: String? = ""
)

data class LoadRequestDto(
    @SerializedName("id") val id: Long,
    @SerializedName("codigo") val codigo: String = "",
    @SerializedName("mobile_uuid") val mobileUuid: String? = null,
    @SerializedName("vendedor_id") val vendedorId: Long? = null,
    @SerializedName("vendedor_nombre") val vendedorNombre: String? = "",
    @SerializedName("vehiculo_id") val vehiculoId: Long? = null,
    @SerializedName("vehiculo_nombre") val vehiculoNombre: String? = "",
    @SerializedName("vehiculo_codigo") val vehiculoCodigo: String? = "",
    @SerializedName("ruta_solicitada") val rutaSolicitada: String? = "",
    @SerializedName("ruta_solicitada_label") val rutaSolicitadaLabel: String? = "",
    @SerializedName("ruta_aprobada") val rutaAprobada: String? = "",
    @SerializedName("ruta_aprobada_label") val rutaAprobadaLabel: String? = "",
    @SerializedName("modalidad_jornada") val modalidadJornada: String? = "ruta_comercial",
    @SerializedName("modalidad_label") val modalidadLabel: String? = "",
    @SerializedName("fecha_solicitada") val fechaSolicitada: String = "",
    @SerializedName("observaciones") val observaciones: String? = "",
    @SerializedName("estado") val estado: String = "pendiente_aprobacion",
    @SerializedName("estado_label") val estadoLabel: String? = "",
    @SerializedName("instrucciones_gerencia") val instruccionesGerencia: String? = "",
    @SerializedName("aprobado_por_nombre") val aprobadoPorNombre: String? = "",
    @SerializedName("aprobado_en") val aprobadoEn: String? = null,
    @SerializedName("chequeado_por_nombre") val chequeadoPorNombre: String? = "",
    @SerializedName("chequeado_en") val chequeadoEn: String? = null,
    @SerializedName("notas_bodega") val notasBodega: String? = "",
    @SerializedName("carga_id") val cargaId: Long? = null,
    @SerializedName("creado_en") val creadoEn: String? = null,
    @SerializedName("lineas") val lineas: List<LoadRequestLineDto> = emptyList()
)

data class LoadRequestListResponse(
    @SerializedName("results") val results: List<LoadRequestDto> = emptyList(),
    @SerializedName("bodega_disponible") val bodegaDisponible: List<RequestWarehouseStockDto> = emptyList(),
    @SerializedName("modalidades") val modalidades: List<ModalityOptionDto> = emptyList(),
    @SerializedName("server_time") val serverTime: String? = null
)

data class LoadRequestCreateItemDto(
    @SerializedName("producto_id") val productoId: Long,
    @SerializedName("cantidad") val cantidad: String
)

data class LoadRequestCreateBody(
    @SerializedName("mobile_uuid") val mobileUuid: String,
    @SerializedName("ruta_solicitada") val rutaSolicitada: String,
    @SerializedName("modalidad_jornada") val modalidadJornada: String,
    @SerializedName("fecha_solicitada") val fechaSolicitada: String,
    @SerializedName("observaciones") val observaciones: String = "",
    @SerializedName("items") val items: List<LoadRequestCreateItemDto>
)

data class LoadRequestCreateResponse(
    @SerializedName("status") val status: String? = null,
    @SerializedName("request") val request: LoadRequestDto? = null,
    @SerializedName("server_time") val serverTime: String? = null
)

data class ManagementTaskLineDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("producto_id") val productoId: Long,
    @SerializedName("producto_nombre") val productoNombre: String = "",
    @SerializedName("unidad") val unidad: String? = "unidad",
    @SerializedName("cantidad") val cantidad: String = "0.000"
)

data class ManagementTaskDto(
    @SerializedName("id") val id: Long,
    @SerializedName("codigo") val codigo: String = "",
    @SerializedName("asunto") val asunto: String = "",
    @SerializedName("descripcion") val descripcion: String? = "",
    @SerializedName("vendedor_id") val vendedorId: Long? = null,
    @SerializedName("vendedor_nombre") val vendedorNombre: String? = "",
    @SerializedName("vehiculo_id") val vehiculoId: Long? = null,
    @SerializedName("vehiculo_nombre") val vehiculoNombre: String? = "",
    @SerializedName("ruta_destino") val rutaDestino: String? = "",
    @SerializedName("fecha_prevista") val fechaPrevista: String = "",
    @SerializedName("instrucciones") val instrucciones: String? = "",
    @SerializedName("observaciones") val observaciones: String? = "",
    @SerializedName("estado") val estado: String = "pendiente",
    @SerializedName("estado_label") val estadoLabel: String? = "",
    @SerializedName("resultado_vendedor") val resultadoVendedor: String? = "",
    @SerializedName("asignado_por_nombre") val asignadoPorNombre: String? = "",
    @SerializedName("recibido_en") val recibidoEn: String? = null,
    @SerializedName("completado_en") val completadoEn: String? = null,
    @SerializedName("creado_en") val creadoEn: String? = null,
    @SerializedName("lineas") val lineas: List<ManagementTaskLineDto> = emptyList()
)

data class ManagementTaskListResponse(
    @SerializedName("results") val results: List<ManagementTaskDto> = emptyList(),
    @SerializedName("server_time") val serverTime: String? = null
)

data class ManagementTaskStatusRequest(
    @SerializedName("estado") val estado: String,
    @SerializedName("resultado") val resultado: String = ""
)

data class ManagementTaskStatusResponse(
    @SerializedName("status") val status: String? = null,
    @SerializedName("task") val task: ManagementTaskDto? = null,
    @SerializedName("server_time") val serverTime: String? = null
)

// =========================
// 7. Abonos CxC (Cuentas por Cobrar)
// =========================

data class CxcPaymentUploadRequest(
    @SerializedName("uuid") val uuid: String,
    @SerializedName("cliente_id") val clienteId: Long?,
    @SerializedName("cliente_mobile_uuid") val clienteMobileUuid: String? = null,
    @SerializedName("transfer_id") val transferId: Long? = null,
    @SerializedName("monto") val monto: String,
    @SerializedName("forma_pago") val formaPago: String,
    @SerializedName("banco") val banco: String = "",
    @SerializedName("referencia_pago") val referenciaPago: String = "",
    @SerializedName("observaciones") val observaciones: String = "",
    @SerializedName("cobrado_local_en") val cobradoLocalEn: String
)

data class CxcPaymentBatchRequest(
    @SerializedName("payments") val payments: List<CxcPaymentUploadRequest>
)

data class CxcPaymentSyncResultDto(
    @SerializedName("uuid") val uuid: String? = null,
    @SerializedName("status") val status: String = "synced",
    @SerializedName("abono_id") val abonoId: Long? = null,
    @SerializedName("codigo") val codigo: String? = null,
    @SerializedName("nuevo_saldo") val nuevoSaldo: String? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("reason") val reason: String? = null
)

data class CxcPaymentBatchResponse(
    @SerializedName("server_time") val serverTime: String? = null,
    @SerializedName("results") val results: List<CxcPaymentSyncResultDto> = emptyList()
)

// =========================
// 8. Productos Generales y Solicitudes Especiales a Gerencia
// =========================

data class GeneralProductDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("codigo") val codigo: String? = "",
    @SerializedName("nombre", alternate = ["descripcion"]) val nombre: String = "",
    @SerializedName("unidad", alternate = ["unidad_medida"]) val unidad: String? = "UN",
    @SerializedName("categoria_nombre") val categoriaNombre: String? = "",
    @SerializedName("precio_vigente") val precioVigente: String? = "0.00",
    @SerializedName("existencia_bodega", alternate = ["stock_disponible"]) val existenciaBodega: String? = "0.000"
)

data class GeneralProductsResponse(
    @SerializedName("count") val count: Int = 0,
    @SerializedName("results") val results: List<GeneralProductDto> = emptyList()
)

data class SpecialProductRequestCreateBody(
    @SerializedName("producto_id") val productoId: Long? = null,
    @SerializedName("producto_codigo") val productoCodigo: String? = null,
    @SerializedName("producto_nombre") val productoNombre: String,
    @SerializedName("cantidad_deseada") val cantidadDeseada: String,
    @SerializedName("nota") val nota: String = "",
    @SerializedName("mobile_uuid") val mobileUuid: String = ""
)

data class SpecialProductRequestDto(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("codigo") val codigo: String? = "",
    @SerializedName("mobile_uuid") val mobileUuid: String? = "",
    @SerializedName("producto_id") val productoId: Long? = null,
    @SerializedName("producto_codigo") val productoCodigo: String? = "",
    @SerializedName("producto_nombre") val productoNombre: String = "",
    @SerializedName("cantidad_deseada") val cantidadDeseada: String = "0",
    @SerializedName("nota") val nota: String? = "",
    @SerializedName("estado") val estado: String? = "pendiente",
    @SerializedName("estado_label") val estadoLabel: String? = "Pendiente de Gerencia",
    @SerializedName("respuesta_gerencia") val respuestaGerencia: String? = "",
    @SerializedName("fecha_estimada_llegada") val fechaEstimadaLlegada: String? = "",
    @SerializedName("habilitado_en_bodega") val habilitadoEnBodega: Boolean = false,
    @SerializedName("creado_en") val creadoEn: String? = "",
    @SerializedName("actualizado_en") val actualizadoEn: String? = ""
)

data class SpecialProductRequestCreateResponse(
    @SerializedName("detail") val detail: String? = null,
    @SerializedName("solicitud") val solicitud: SpecialProductRequestDto? = null
)

data class SpecialProductRequestListResponse(
    @SerializedName("results") val results: List<SpecialProductRequestDto> = emptyList()
)
