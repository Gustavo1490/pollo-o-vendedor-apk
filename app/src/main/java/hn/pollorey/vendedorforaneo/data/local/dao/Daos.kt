package hn.pollorey.vendedorforaneo.data.local.dao

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.Junction
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Update
import hn.pollorey.vendedorforaneo.data.local.entity.CategoryEntity
import hn.pollorey.vendedorforaneo.data.local.entity.CustomerEntity
import hn.pollorey.vendedorforaneo.data.local.entity.CxcPaymentEntity
import hn.pollorey.vendedorforaneo.data.local.entity.InventoryMovementEntity
import hn.pollorey.vendedorforaneo.data.local.entity.InvoiceEntity
import hn.pollorey.vendedorforaneo.data.local.entity.InvoiceItemEntity
import hn.pollorey.vendedorforaneo.data.local.entity.ListaZonaClienteCrossRef
import hn.pollorey.vendedorforaneo.data.local.entity.ListaZonaEntity
import hn.pollorey.vendedorforaneo.data.local.entity.LoadRequestEntity
import hn.pollorey.vendedorforaneo.data.local.entity.ManagementTaskEntity
import hn.pollorey.vendedorforaneo.data.local.entity.PrecioEspecialClienteEntity
import hn.pollorey.vendedorforaneo.data.local.entity.PrinterConfigEntity
import hn.pollorey.vendedorforaneo.data.local.entity.ProductEntity
import hn.pollorey.vendedorforaneo.data.local.entity.RouteEntity
import hn.pollorey.vendedorforaneo.data.local.entity.RouteLoadItemEntity
import hn.pollorey.vendedorforaneo.data.local.entity.SellerSessionEntity
import hn.pollorey.vendedorforaneo.data.local.entity.SpecialProductRequestEntity
import hn.pollorey.vendedorforaneo.data.local.entity.SyncLogEntity
import hn.pollorey.vendedorforaneo.domain.model.DocumentType
import hn.pollorey.vendedorforaneo.domain.model.PrintStatus
import hn.pollorey.vendedorforaneo.domain.model.SyncStatus
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal

data class InvoiceWithItems(
    @Embedded val invoice: InvoiceEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "invoiceId"
    )
    val items: List<InvoiceItemEntity>
)

data class ListaZonaWithClientes(
    @Embedded val lista: ListaZonaEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = ListaZonaClienteCrossRef::class,
            parentColumn = "lista_id",
            entityColumn = "cliente_id"
        )
    )
    val clientes: List<CustomerEntity>
)

data class CustomerPurchaseTotal(
    val customerId: Long,
    val totalAmount: Double
)

@Dao
interface SessionDao {
    @Query("SELECT * FROM seller_sessions WHERE id = 1")
    fun observeSession(): Flow<SellerSessionEntity?>

    @Query("SELECT * FROM seller_sessions WHERE id = 1")
    suspend fun getSession(): SellerSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSession(session: SellerSessionEntity)

    @Query("UPDATE seller_sessions SET isLoggedIn = 0 WHERE id = 1")
    suspend fun logout()
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories WHERE isActive = 1 ORDER BY name ASC")
    fun observeActive(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY name ASC")
    suspend fun getAll(): List<CategoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(categories: List<CategoryEntity>)
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY isActive DESC, name ASC")
    fun observeAll(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE isActive = 1 ORDER BY name ASC")
    fun observeActive(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getById(id: Long): ProductEntity?

    @Query("SELECT * FROM products WHERE remoteId = :remoteId LIMIT 1")
    suspend fun getByRemoteId(remoteId: Long): ProductEntity?

    @Query("SELECT * FROM products WHERE code = :code LIMIT 1")
    suspend fun getByExactCode(code: String): ProductEntity?

    @Query("SELECT * FROM products WHERE UPPER(code) = UPPER(:code) LIMIT 1")
    suspend fun getByCode(code: String): ProductEntity?

    @Query("SELECT COUNT(*) FROM products")
    suspend fun countAll(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(product: ProductEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<ProductEntity>)

    @Update
    suspend fun update(product: ProductEntity)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM products WHERE remoteId IS NOT NULL AND remoteId NOT IN (:activeRemoteIds)")
    suspend fun deleteNotInRemoteIds(activeRemoteIds: List<Long>)

    @Query("DELETE FROM products WHERE remoteId IS NULL")
    suspend fun deleteLocalWithoutRemote()

    @Query("DELETE FROM products")
    suspend fun deleteAll()

    @Query(
        """
        SELECT (
            (SELECT COUNT(*) FROM route_load_items WHERE productId = :productId) +
            (SELECT COUNT(*) FROM invoice_items WHERE productId = :productId) +
            (SELECT COUNT(*) FROM inventory_movements WHERE productId = :productId)
        )
        """
    )
    suspend fun countAssociatedRecords(productId: Long): Int
}

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers WHERE isActive = 1 ORDER BY name ASC")
    fun observeAll(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers WHERE id = :id")
    suspend fun getById(id: Long): CustomerEntity?

    @Query("SELECT * FROM customers WHERE remoteId = :remoteId LIMIT 1")
    suspend fun getByRemoteId(remoteId: Long): CustomerEntity?

    @Query("SELECT * FROM customers WHERE mobileUuid = :mobileUuid LIMIT 1")
    suspend fun getByMobileUuid(mobileUuid: String): CustomerEntity?

    @Query("SELECT * FROM customers WHERE LOWER(name) = LOWER(:name) AND LOWER(phone) = LOWER(:phone) LIMIT 1")
    suspend fun findExactDuplicate(name: String, phone: String): CustomerEntity?

    @Query("SELECT * FROM customers WHERE syncStatus IN ('PENDING', 'ERROR') ORDER BY createdAt ASC")
    suspend fun getPendingSync(): List<CustomerEntity>

    @Query("SELECT COUNT(*) FROM customers WHERE syncStatus IN ('PENDING', 'ERROR', 'CONFLICT')")
    fun observePendingCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM customers")
    suspend fun countAll(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(customer: CustomerEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(customers: List<CustomerEntity>)

    @Update
    suspend fun update(customer: CustomerEntity)

    @Query("DELETE FROM customers WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM customers")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM invoices WHERE customerId = :customerId")
    suspend fun countAssociatedInvoices(customerId: Long): Int

    @Query("UPDATE customers SET cxcBalance = :newBalance WHERE id = :customerId")
    suspend fun updateCxcBalance(customerId: Long, newBalance: BigDecimal)

    @Query("UPDATE customers SET is_favorito = :isFavorito, favorito_sync_pending = :syncPending WHERE id = :customerId")
    suspend fun updateFavorito(customerId: Long, isFavorito: Boolean, syncPending: Boolean)

    @Query("SELECT * FROM customers WHERE favorito_sync_pending = 1")
    suspend fun getPendingFavoritoSync(): List<CustomerEntity>

    @Query("SELECT COUNT(*) FROM customers WHERE favorito_sync_pending = 1")
    fun observePendingFavoritoCount(): Flow<Int>

    @Query(
        """
        SELECT customerId AS customerId, COALESCE(SUM(CAST(total AS REAL)), 0.0) AS totalAmount
        FROM invoices
        WHERE customerId IS NOT NULL
        GROUP BY customerId
        """
    )
    fun observeCustomerPurchaseTotals(): Flow<List<CustomerPurchaseTotal>>
}

@Dao
interface RouteDao {
    @Query("SELECT * FROM routes ORDER BY id DESC LIMIT 1")
    fun observeLatestRoute(): Flow<RouteEntity?>

    @Query("SELECT * FROM routes ORDER BY id DESC LIMIT 1")
    suspend fun getLatestRoute(): RouteEntity?

    @Query("SELECT * FROM routes WHERE id = :id")
    suspend fun getById(id: Long): RouteEntity?

    @Query("SELECT * FROM routes WHERE remoteTransferId = :transferId LIMIT 1")
    suspend fun getByRemoteTransferId(transferId: Long): RouteEntity?

    @Query("SELECT * FROM routes ORDER BY id DESC")
    fun observeAllRoutes(): Flow<List<RouteEntity>>

    @Query("SELECT * FROM routes WHERE returnSyncStatus IN ('PENDING', 'ERROR') AND finishUuid != '' ORDER BY id ASC")
    suspend fun getRoutesWithPendingFinish(): List<RouteEntity>

    @Query("SELECT COUNT(*) FROM routes WHERE returnSyncStatus IN ('PENDING', 'ERROR') AND finishUuid != ''")
    fun observePendingFinishCount(): Flow<Int>

    @Insert
    suspend fun insertRoute(route: RouteEntity): Long

    @Update
    suspend fun updateRoute(route: RouteEntity)

    @Query("DELETE FROM routes")
    suspend fun deleteAllRoutes()

    @Query("SELECT * FROM route_load_items WHERE routeId = :routeId ORDER BY productNameSnapshot ASC, id ASC")
    fun observeLoadItems(routeId: Long): Flow<List<RouteLoadItemEntity>>

    @Query("SELECT * FROM route_load_items WHERE routeId = :routeId ORDER BY productNameSnapshot ASC, id ASC")
    suspend fun getLoadItems(routeId: Long): List<RouteLoadItemEntity>

    @Query("SELECT * FROM route_load_items WHERE id = :loadItemId LIMIT 1")
    suspend fun getLoadItemById(loadItemId: Long): RouteLoadItemEntity?

    @Query("SELECT * FROM route_load_items WHERE routeId = :routeId AND productId = :productId LIMIT 1")
    suspend fun getLoadItem(routeId: Long, productId: Long): RouteLoadItemEntity?

    @Query("SELECT * FROM route_load_items WHERE routeId = :routeId AND remoteCargaLineaId = :remoteCargaLineaId LIMIT 1")
    suspend fun getLoadItemByRemoteLine(routeId: Long, remoteCargaLineaId: Long): RouteLoadItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLoadItems(items: List<RouteLoadItemEntity>)

    @Update
    suspend fun updateLoadItem(item: RouteLoadItemEntity)

    @Query("UPDATE route_load_items SET remainingQuantity = :newRemaining, poundsAvailable = :newPounds WHERE id = :loadItemId")
    suspend fun updateRemainingQuantity(loadItemId: Long, newRemaining: BigDecimal, newPounds: BigDecimal)

    @Query("DELETE FROM route_load_items WHERE routeId = :routeId")
    suspend fun deleteLoadItemsByRoute(routeId: Long)

    @Query("DELETE FROM route_load_items")
    suspend fun deleteAllLoadItems()

    @Query("SELECT * FROM inventory_movements WHERE routeId = :routeId ORDER BY createdAt DESC, id DESC")
    fun observeMovements(routeId: Long): Flow<List<InventoryMovementEntity>>

    @Query("SELECT * FROM inventory_movements WHERE routeId = :routeId ORDER BY createdAt DESC, id DESC")
    suspend fun getMovements(routeId: Long): List<InventoryMovementEntity>

    @Insert
    suspend fun insertMovement(movement: InventoryMovementEntity): Long

    @Insert
    suspend fun insertMovements(movements: List<InventoryMovementEntity>)

    @Query("DELETE FROM inventory_movements WHERE routeId = :routeId AND invoiceId IS NULL")
    suspend fun deleteInitialMovementsByRoute(routeId: Long)

    @Query("DELETE FROM inventory_movements")
    suspend fun deleteAllMovements()
}

@Dao
interface InvoiceDao {
    @Transaction
    @Query("SELECT * FROM invoices WHERE routeId = :routeId ORDER BY issuedAt DESC, id DESC")
    fun observeInvoicesForRoute(routeId: Long): Flow<List<InvoiceWithItems>>

    @Transaction
    @Query("SELECT * FROM invoices WHERE routeId = :routeId ORDER BY issuedAt DESC, id DESC")
    suspend fun getInvoicesForRoute(routeId: Long): List<InvoiceWithItems>

    @Transaction
    @Query("SELECT * FROM invoices ORDER BY issuedAt DESC, id DESC")
    fun observeAllInvoices(): Flow<List<InvoiceWithItems>>

    @Transaction
    @Query("SELECT * FROM invoices WHERE id = :invoiceId")
    fun observeInvoiceById(invoiceId: Long): Flow<InvoiceWithItems?>

    @Transaction
    @Query("SELECT * FROM invoices WHERE id = :invoiceId")
    suspend fun getInvoiceById(invoiceId: Long): InvoiceWithItems?

    @Transaction
    @Query("SELECT * FROM invoices WHERE clientUuid = :clientUuid LIMIT 1")
    suspend fun getInvoiceByUuid(clientUuid: String): InvoiceWithItems?

    @Transaction
    @Query("SELECT * FROM invoices WHERE syncStatus IN ('PENDING', 'ERROR') ORDER BY localSequence ASC, issuedAt ASC")
    suspend fun getPendingOrRetryableInvoices(): List<InvoiceWithItems>

    @Query("SELECT COUNT(*) FROM invoices WHERE syncStatus IN ('PENDING', 'SYNCING', 'ERROR')")
    fun observePendingSyncCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM invoices WHERE syncStatus = 'CONFLICT'")
    fun observeConflictCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM invoices WHERE syncStatus = 'ERROR'")
    fun observeErrorCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM invoices WHERE documentType = :documentType")
    suspend fun countByDocumentType(documentType: DocumentType): Int

    @Query("SELECT COALESCE(MAX(localSequence), 0) FROM invoices WHERE routeId = :routeId")
    suspend fun getMaxLocalSequence(routeId: Long): Int

    @Insert
    suspend fun insertInvoice(invoice: InvoiceEntity): Long

    @Insert
    suspend fun insertInvoiceItems(items: List<InvoiceItemEntity>)

    @Query(
        """
        UPDATE invoices
        SET printStatus = :status, printCount = :printCount
        WHERE id = :invoiceId
        """
    )
    suspend fun updatePrintStatus(invoiceId: Long, status: PrintStatus, printCount: Int)

    @Query(
        """
        UPDATE invoices
        SET syncStatus = :status,
            syncError = :error,
            remoteInvoiceId = COALESCE(:remoteId, remoteInvoiceId),
            remoteInvoiceCode = CASE WHEN :remoteCode != '' THEN :remoteCode ELSE remoteInvoiceCode END,
            incidentId = COALESCE(:incidentId, incidentId),
            syncedAt = COALESCE(:syncedAt, syncedAt)
        WHERE id = :invoiceId
        """
    )
    suspend fun updateSyncState(
        invoiceId: Long,
        status: SyncStatus,
        error: String,
        remoteId: Long? = null,
        remoteCode: String = "",
        incidentId: Long? = null,
        syncedAt: Long? = null
    )

    @Query("UPDATE invoices SET remoteCustomerId = :remoteCustomerId WHERE customerId = :localCustomerId AND remoteCustomerId IS NULL")
    suspend fun linkRemoteCustomerId(localCustomerId: Long, remoteCustomerId: Long)

    @Query("DELETE FROM invoice_items")
    suspend fun deleteAllInvoiceItems()

    @Query("DELETE FROM invoices")
    suspend fun deleteAllInvoices()
}

@Dao
interface PrinterConfigDao {
    @Query("SELECT * FROM printer_config WHERE id = 1")
    fun observeConfig(): Flow<PrinterConfigEntity?>

    @Query("SELECT * FROM printer_config WHERE id = 1")
    suspend fun getConfig(): PrinterConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConfig(config: PrinterConfigEntity)
}

@Dao
interface SyncLogDao {
    @Query("SELECT * FROM sync_logs ORDER BY createdAt DESC LIMIT 50")
    fun observeRecentLogs(): Flow<List<SyncLogEntity>>

    @Insert
    suspend fun insert(log: SyncLogEntity): Long

    @Query("DELETE FROM sync_logs")
    suspend fun clearAll()
}

@Dao
interface LoadRequestDao {
    @Query("SELECT * FROM load_requests ORDER BY requestedDate DESC, remoteId DESC")
    fun observeAll(): Flow<List<LoadRequestEntity>>

    @Query("SELECT COUNT(*) FROM load_requests WHERE statusCode IN ('pendiente_aprobacion', 'aprobada', 'en_preparacion', 'pendiente_chequeo_bodega', 'lista_para_salida')")
    fun observeActiveCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<LoadRequestEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: LoadRequestEntity)
}

@Dao
interface ManagementTaskDao {
    @Query("SELECT * FROM management_tasks ORDER BY scheduledDate DESC, remoteId DESC")
    fun observeAll(): Flow<List<ManagementTaskEntity>>

    @Query("SELECT * FROM management_tasks WHERE remoteId = :remoteId LIMIT 1")
    suspend fun getById(remoteId: Long): ManagementTaskEntity?

    @Query("SELECT * FROM management_tasks WHERE pendingStatusSync = 1 ORDER BY updatedAt ASC")
    suspend fun getPendingStatusUpdates(): List<ManagementTaskEntity>

    @Query("SELECT COUNT(*) FROM management_tasks WHERE pendingStatusSync = 1")
    fun observePendingSyncCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM management_tasks WHERE statusCode IN ('pendiente', 'recibido', 'en_ejecucion')")
    fun observeActiveCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ManagementTaskEntity)
}

@Dao
interface CxcPaymentDao {
    @Query("SELECT * FROM cxc_payments ORDER BY collectedAt DESC, id DESC")
    fun observeAll(): Flow<List<CxcPaymentEntity>>

    @Query("SELECT COUNT(*) FROM cxc_payments WHERE syncStatus IN ('PENDING', 'SYNCING', 'ERROR')")
    fun observePendingCount(): Flow<Int>

    @Query("SELECT * FROM cxc_payments WHERE syncStatus IN ('PENDING', 'ERROR') ORDER BY collectedAt ASC")
    suspend fun getPendingSync(): List<CxcPaymentEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(payment: CxcPaymentEntity): Long

    @Query(
        """
        UPDATE cxc_payments
        SET syncStatus = :status,
            syncError = :error,
            remotePaymentId = COALESCE(:remotePaymentId, remotePaymentId),
            remotePaymentCode = CASE WHEN :remotePaymentCode != '' THEN :remotePaymentCode ELSE remotePaymentCode END,
            syncedAt = COALESCE(:syncedAt, syncedAt)
        WHERE id = :id
        """
    )
    suspend fun updateSyncState(
        id: Long,
        status: SyncStatus,
        error: String,
        remotePaymentId: Long? = null,
        remotePaymentCode: String = "",
        syncedAt: Long? = null
    )
}

@Dao
interface SpecialProductRequestDao {
    @Query("SELECT * FROM special_product_requests ORDER BY updatedAt DESC, id DESC")
    fun observeAll(): Flow<List<SpecialProductRequestEntity>>

    @Query("SELECT * FROM special_product_requests WHERE mobileUuid = :mobileUuid LIMIT 1")
    suspend fun getByMobileUuid(mobileUuid: String): SpecialProductRequestEntity?

    @Query("SELECT * FROM special_product_requests WHERE remoteId = :remoteId LIMIT 1")
    suspend fun getByRemoteId(remoteId: Long): SpecialProductRequestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: SpecialProductRequestEntity): Long

    @Update
    suspend fun update(item: SpecialProductRequestEntity)
}

@Dao
interface PrecioEspecialClienteDao {
    @Query("SELECT * FROM precios_especiales_cliente")
    fun observeAll(): Flow<List<PrecioEspecialClienteEntity>>

    @Query("SELECT * FROM precios_especiales_cliente WHERE cliente_id = :clienteId")
    fun observeForCustomer(clienteId: Long): Flow<List<PrecioEspecialClienteEntity>>

    @Query("SELECT * FROM precios_especiales_cliente WHERE cliente_id = :clienteId AND producto_id = :productoId LIMIT 1")
    suspend fun getForCustomerAndProduct(clienteId: Long, productoId: Long): PrecioEspecialClienteEntity?

    @Query("SELECT COUNT(*) FROM precios_especiales_cliente")
    suspend fun countAll(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<PrecioEspecialClienteEntity>)

    @Query("DELETE FROM precios_especiales_cliente")
    suspend fun deleteAll()
}

@Dao
interface ListaZonaDao {
    @Query("SELECT * FROM listas_zona WHERE activa = 1 ORDER BY orden ASC, nombre ASC")
    fun observeActiveLists(): Flow<List<ListaZonaEntity>>

    @Transaction
    @Query("SELECT * FROM listas_zona WHERE activa = 1 ORDER BY orden ASC, nombre ASC")
    fun observeActiveListsWithClientes(): Flow<List<ListaZonaWithClientes>>

    @Query("SELECT * FROM lista_zona_clientes")
    fun observeAllCrossRefs(): Flow<List<ListaZonaClienteCrossRef>>

    @Query("SELECT * FROM listas_zona WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ListaZonaEntity?

    @Query("SELECT * FROM listas_zona WHERE remote_id = :remoteId LIMIT 1")
    suspend fun getByRemoteId(remoteId: Long): ListaZonaEntity?

    @Query("SELECT * FROM listas_zona WHERE mobile_uuid = :mobileUuid LIMIT 1")
    suspend fun getByMobileUuid(mobileUuid: String): ListaZonaEntity?

    @Query("SELECT * FROM listas_zona WHERE sync_status IN ('PENDING', 'ERROR') ORDER BY updated_at ASC")
    suspend fun getPendingSync(): List<ListaZonaEntity>

    @Query("SELECT COUNT(*) FROM listas_zona WHERE sync_status IN ('PENDING', 'ERROR', 'CONFLICT')")
    fun observePendingCount(): Flow<Int>

    @Query("SELECT cliente_id FROM lista_zona_clientes WHERE lista_id = :listaId ORDER BY orden ASC, agregado_en ASC")
    suspend fun getCustomerIdsForList(listaId: Long): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertList(list: ListaZonaEntity): Long

    @Update
    suspend fun updateList(list: ListaZonaEntity)

    @Query("DELETE FROM listas_zona WHERE id = :id")
    suspend fun deleteListById(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCrossRef(crossRef: ListaZonaClienteCrossRef)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCrossRefs(crossRefs: List<ListaZonaClienteCrossRef>)

    @Query("DELETE FROM lista_zona_clientes WHERE lista_id = :listaId AND cliente_id = :clienteId")
    suspend fun deleteCrossRef(listaId: Long, clienteId: Long)

    @Query("DELETE FROM lista_zona_clientes WHERE lista_id = :listaId")
    suspend fun deleteAllCrossRefsForList(listaId: Long)

    @Query("DELETE FROM lista_zona_clientes WHERE cliente_id = :clienteId")
    suspend fun deleteAllCrossRefsForCustomer(clienteId: Long)
}
