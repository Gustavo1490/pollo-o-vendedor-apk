package hn.pollorey.vendedorforaneo.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import hn.pollorey.vendedorforaneo.domain.model.DocumentType
import hn.pollorey.vendedorforaneo.domain.model.InventoryMovementType
import hn.pollorey.vendedorforaneo.domain.model.PaymentMethod
import hn.pollorey.vendedorforaneo.domain.model.PrintStatus
import hn.pollorey.vendedorforaneo.domain.model.PrinterLanguage
import hn.pollorey.vendedorforaneo.domain.model.RouteStatus
import hn.pollorey.vendedorforaneo.domain.model.SyncStatus
import hn.pollorey.vendedorforaneo.domain.model.UnitOfMeasure
import java.math.BigDecimal

@Entity(tableName = "seller_sessions")
data class SellerSessionEntity(
    @PrimaryKey val id: Int = 1,
    val username: String,
    val sellerName: String,
    val vehicleId: String,
    val workDate: String,
    val isLoggedIn: Boolean,
    val lastLoginAt: Long,
    val remoteUserId: Long = 0L,
    val roleCode: String = "",
    val roleName: String = "",
    val remoteVehicleId: Long = 0L,
    val vehicleCode: String = "",
    val pointOfSaleName: String = "",
    val permissionsJson: String = "{}",
    val offlineAuthorized: Boolean = false
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val isActive: Boolean = true,
    val pendingReview: Boolean = false,
    val updatedAtIso: String = ""
)

@Entity(
    tableName = "products",
    indices = [
        Index(value = ["code"], unique = true),
        Index(value = ["remoteId"])
    ]
)
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val code: String,
    val name: String,
    val description: String = "",
    val unitPrice: BigDecimal,
    val unitOfMeasure: UnitOfMeasure,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val remoteId: Long? = null,
    val categoryId: Long? = null,
    val categoryName: String = "",
    val unitCode: String = "UN",
    val usesDecimals: Boolean = false,
    val warehouseStock: BigDecimal = BigDecimal.ZERO,
    @ColumnInfo(name = "precio_minimo") val minPrice: BigDecimal = BigDecimal.ZERO,
    val remoteUpdatedAt: String = ""
)

@Entity(
    tableName = "precios_especiales_cliente",
    primaryKeys = ["cliente_id", "producto_id"],
    indices = [
        Index(value = ["cliente_id"]),
        Index(value = ["producto_id"])
    ]
)
data class PrecioEspecialClienteEntity(
    @ColumnInfo(name = "cliente_id") val clienteId: Long,
    @ColumnInfo(name = "producto_id") val productoId: Long,
    @ColumnInfo(name = "precio_especial") val precioEspecial: BigDecimal,
    @ColumnInfo(name = "actualizado_en") val actualizadoEn: String = ""
)

@Entity(
    tableName = "customers",
    indices = [
        Index(value = ["remoteId"]),
        Index(value = ["mobileUuid"])
    ]
)
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val identityOrRtn: String = "",
    val phone: String = "",
    val address: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val remoteId: Long? = null,
    val remoteCode: String = "",
    val mobileUuid: String = "",
    val zone: String = "24_de_mayo",
    val route: String = "olanchito",
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
    val syncError: String = "",
    val remoteUpdatedAt: String = "",
    // v5: perfil CxC, límite de crédito y descuento por nivel de cliente
    val cxcBalance: BigDecimal = BigDecimal.ZERO,
    val creditLimit: BigDecimal = BigDecimal.ZERO,
    val discountPercent: BigDecimal = BigDecimal.ZERO,
    val isCashOnly: Boolean = true,
    @ColumnInfo(name = "credito_autorizado") val creditoAutorizado: Boolean = false,
    @ColumnInfo(name = "is_favorito") val isFavorito: Boolean = false,
    @ColumnInfo(name = "favorito_sync_pending") val favoritoSyncPending: Boolean = false
)

@Entity(tableName = "routes")
data class RouteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val sellerName: String,
    val vehicleId: String,
    val workDate: String,
    val status: RouteStatus = RouteStatus.SIN_CARGA,
    val loadConfirmedAt: Long? = null,
    val startedAt: Long? = null,
    val finishedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val remoteTransferId: Long? = null,
    val remoteVehicleId: Long? = null,
    val transferUuid: String = "",
    val remoteStatus: String = "",
    val syncStatus: SyncStatus = SyncStatus.PENDING,
    val syncError: String = "",
    val syncedAt: Long? = null,
    // v3: flujo operativo completo (ruta autorizada, modalidad, chequeo salida y declaración de regreso)
    val authorizedRoute: String = "",
    val workModality: String = "ruta_comercial",
    val departureCheckApproved: Boolean = false,
    val finishUuid: String = "",
    val returnDeclaredAt: Long? = null,
    val returnDeclarationJson: String = "",
    val returnSyncStatus: SyncStatus = SyncStatus.SYNCED,
    val returnSyncError: String = ""
)

@Entity(
    tableName = "route_load_items",
    indices = [
        Index(value = ["routeId"]),
        Index(value = ["productId"]),
        Index(value = ["routeId", "productId"])
    ]
)
data class RouteLoadItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val routeId: Long,
    val productId: Long,
    val productCodeSnapshot: String,
    val productNameSnapshot: String,
    val unitSnapshot: UnitOfMeasure,
    val unitPriceSnapshot: BigDecimal,
    val loadedQuantity: BigDecimal,
    val remainingQuantity: BigDecimal,
    val remoteTransferId: Long? = null,
    val remoteCargaLineaId: Long? = null,
    val remoteProductId: Long? = null,
    val categoryNameSnapshot: String = "",
    val unitCodeSnapshot: String = "UN",
    val poundsAvailable: BigDecimal = BigDecimal.ZERO,
    val receivedAt: Long = 0L,
    val lotCode: String = "",
    @ColumnInfo(name = "precio_minimo_snapshot") val minPriceSnapshot: BigDecimal = BigDecimal.ZERO
)

@Entity(
    tableName = "invoices",
    indices = [
        Index(value = ["routeId"]),
        Index(value = ["documentNumber"], unique = true),
        Index(value = ["clientUuid"])
    ]
)
data class InvoiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val routeId: Long,
    val documentType: DocumentType,
    val documentNumber: String,
    val issuedAt: Long,
    val sellerName: String,
    val vehicleId: String,
    val customerId: Long? = null,
    val customerNameSnapshot: String,
    val customerRtnSnapshot: String = "",
    val isCounterSale: Boolean = false,
    val paymentMethod: PaymentMethod,
    val subtotal: BigDecimal,
    val taxRatePercent: Int = 0,
    val taxAmount: BigDecimal,
    val total: BigDecimal,
    val printStatus: PrintStatus = PrintStatus.PENDIENTE,
    val printCount: Int = 0,
    val issuerRtnDemo: String = "",
    val caiDemo: String = "",
    val authorizedRangeDemo: String = "",
    val emissionLimitDateDemo: String = "",
    val clientUuid: String = "",
    val localSequence: Int = 0,
    val deviceId: String = "",
    val remoteVehicleId: Long? = null,
    val remoteTransferId: Long? = null,
    val remoteCustomerId: Long? = null,
    val customerMobileUuid: String = "",
    val paymentReference: String = "",
    val remoteInvoiceId: Long? = null,
    val remoteInvoiceCode: String = "",
    val syncStatus: SyncStatus = SyncStatus.PENDING,
    val syncError: String = "",
    val incidentId: Long? = null,
    val syncedAt: Long? = null,
    val issuedAtIso: String = "",
    // v3: bandera oficial lleva_cai y es_documento_fiscal
    val llevaCai: Boolean = false,
    val esDocumentoFiscal: Boolean = false,
    // v5: descuento, cobro en efectivo/cambio y banco
    val discountTotal: BigDecimal = BigDecimal.ZERO,
    val cashReceived: BigDecimal = BigDecimal.ZERO,
    val changeGiven: BigDecimal = BigDecimal.ZERO,
    val bankName: String = ""
)

@Entity(
    tableName = "invoice_items",
    indices = [
        Index(value = ["invoiceId"]),
        Index(value = ["productId"])
    ]
)
data class InvoiceItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val invoiceId: Long,
    val productId: Long,
    val productCode: String,
    val productName: String,
    val unitOfMeasure: UnitOfMeasure,
    val quantity: BigDecimal,
    val unitPrice: BigDecimal,
    val lineSubtotal: BigDecimal,
    val lineUuid: String = "",
    val remoteCargaLineaId: Long? = null,
    val remoteProductId: Long? = null,
    val categoryName: String = "",
    val unitCode: String = "UN",
    val units: BigDecimal = BigDecimal.ZERO,
    val pounds: BigDecimal = BigDecimal.ZERO,
    val discount: BigDecimal = BigDecimal.ZERO,
    @ColumnInfo(name = "precio_base") val basePrice: BigDecimal = BigDecimal.ZERO,
    @ColumnInfo(name = "es_precio_especial") val isSpecialPrice: Boolean = false
)

@Entity(
    tableName = "inventory_movements",
    indices = [
        Index(value = ["routeId"]),
        Index(value = ["productId"]),
        Index(value = ["invoiceId"])
    ]
)
data class InventoryMovementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val routeId: Long,
    val productId: Long,
    val productNameSnapshot: String,
    val unitSnapshot: UnitOfMeasure,
    val invoiceId: Long? = null,
    val movementType: InventoryMovementType,
    val quantityDelta: BigDecimal,
    val stockAfter: BigDecimal,
    val reference: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "printer_config")
data class PrinterConfigEntity(
    @PrimaryKey val id: Int = 1,
    val deviceName: String = "",
    val macAddress: String = "",
    val language: PrinterLanguage = PrinterLanguage.CPCL,
    val paperWidthMm: Int = 80,
    val printableWidthDots: Int = 576,
    val lastConnectedAt: Long? = null
)

@Entity(tableName = "sync_logs")
data class SyncLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val entityType: String,
    val entityUuid: String,
    val status: SyncStatus,
    val message: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "load_requests")
data class LoadRequestEntity(
    @PrimaryKey val remoteId: Long,
    val code: String,
    val mobileUuid: String = "",
    val vehicleName: String = "",
    val sellerName: String = "",
    val requestedRoute: String = "",
    val requestedRouteLabel: String = "",
    val approvedRoute: String = "",
    val approvedRouteLabel: String = "",
    val workModality: String = "ruta_comercial",
    val workModalityLabel: String = "",
    val requestedDate: String = "",
    val observations: String = "",
    val statusCode: String = "pendiente_aprobacion",
    val statusLabel: String = "Pendiente de aprobación",
    val managementInstructions: String = "",
    val approvedByName: String = "",
    val warehouseNotes: String = "",
    val remoteCargaId: Long? = null,
    val linesJson: String = "[]",
    val modifiedByManagement: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "management_tasks")
data class ManagementTaskEntity(
    @PrimaryKey val remoteId: Long,
    val code: String,
    val subject: String,
    val description: String = "",
    val instructions: String = "",
    val observations: String = "",
    val routeDestination: String = "",
    val scheduledDate: String = "",
    val vehicleName: String = "",
    val assignedByName: String = "",
    val statusCode: String = "pendiente",
    val statusLabel: String = "Pendiente",
    val sellerResult: String = "",
    val linesJson: String = "[]",
    val pendingStatusSync: Boolean = false,
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
    val syncError: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "cxc_payments",
    indices = [
        Index(value = ["clientUuid"], unique = true),
        Index(value = ["customerId"])
    ]
)
data class CxcPaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val routeId: Long? = null,
    val customerId: Long? = null,
    val remoteCustomerId: Long? = null,
    val customerNameSnapshot: String,
    val clientUuid: String,
    val amount: BigDecimal,
    val paymentMethod: PaymentMethod = PaymentMethod.EFECTIVO,
    val paymentReference: String = "",
    val bankName: String = "",
    val notes: String = "",
    val collectedAt: Long = System.currentTimeMillis(),
    val syncStatus: SyncStatus = SyncStatus.PENDING,
    val syncError: String = "",
    val syncedAt: Long? = null,
    val remotePaymentId: Long? = null,
    val remotePaymentCode: String = ""
)

@Entity(
    tableName = "special_product_requests",
    indices = [
        Index(value = ["mobileUuid"], unique = true),
        Index(value = ["remoteId"])
    ]
)
data class SpecialProductRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val remoteId: Long? = null,
    val code: String = "",
    val mobileUuid: String,
    val productId: Long? = null,
    val productCode: String = "",
    val productName: String,
    val desiredQuantity: BigDecimal,
    val note: String = "",
    val statusCode: String = "pendiente",
    val statusLabel: String = "Pendiente de Gerencia",
    val managementResponse: String = "",
    val estimatedArrivalDate: String = "",
    val enabledInWarehouse: Boolean = false,
    val syncStatus: SyncStatus = SyncStatus.PENDING,
    val syncError: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "listas_zona",
    indices = [
        Index(value = ["remote_id"]),
        Index(value = ["mobile_uuid"], unique = true)
    ]
)
data class ListaZonaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    @ColumnInfo(name = "remote_id") val remoteId: Long? = null,
    @ColumnInfo(name = "mobile_uuid") val mobileUuid: String,
    @ColumnInfo(name = "nombre") val nombre: String,
    @ColumnInfo(name = "zona_codigo") val zonaCodigo: String = "",
    @ColumnInfo(name = "descripcion") val descripcion: String = "",
    @ColumnInfo(name = "orden") val orden: Int = 0,
    @ColumnInfo(name = "activa") val activa: Boolean = true,
    @ColumnInfo(name = "sync_status") val syncStatus: SyncStatus = SyncStatus.PENDING,
    @ColumnInfo(name = "sync_error") val syncError: String = "",
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "lista_zona_clientes",
    primaryKeys = ["lista_id", "cliente_id"],
    indices = [
        Index(value = ["lista_id"]),
        Index(value = ["cliente_id"])
    ]
)
data class ListaZonaClienteCrossRef(
    @ColumnInfo(name = "lista_id") val listaId: Long,
    @ColumnInfo(name = "cliente_id") val clienteId: Long,
    @ColumnInfo(name = "orden") val orden: Int = 0,
    @ColumnInfo(name = "agregado_en") val agregadoEn: Long = System.currentTimeMillis()
)
