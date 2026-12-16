package hn.pollorey.vendedorforaneo.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import hn.pollorey.vendedorforaneo.data.local.dao.CategoryDao
import hn.pollorey.vendedorforaneo.data.local.dao.CustomerDao
import hn.pollorey.vendedorforaneo.data.local.dao.CxcPaymentDao
import hn.pollorey.vendedorforaneo.data.local.dao.InvoiceDao
import hn.pollorey.vendedorforaneo.data.local.dao.ListaZonaDao
import hn.pollorey.vendedorforaneo.data.local.dao.LoadRequestDao
import hn.pollorey.vendedorforaneo.data.local.dao.ManagementTaskDao
import hn.pollorey.vendedorforaneo.data.local.dao.PrecioEspecialClienteDao
import hn.pollorey.vendedorforaneo.data.local.dao.PrinterConfigDao
import hn.pollorey.vendedorforaneo.data.local.dao.ProductDao
import hn.pollorey.vendedorforaneo.data.local.dao.RouteDao
import hn.pollorey.vendedorforaneo.data.local.dao.SessionDao
import hn.pollorey.vendedorforaneo.data.local.dao.SpecialProductRequestDao
import hn.pollorey.vendedorforaneo.data.local.dao.SyncLogDao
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

@Database(
    entities = [
        SellerSessionEntity::class,
        CategoryEntity::class,
        ProductEntity::class,
        CustomerEntity::class,
        RouteEntity::class,
        RouteLoadItemEntity::class,
        InvoiceEntity::class,
        InvoiceItemEntity::class,
        InventoryMovementEntity::class,
        PrinterConfigEntity::class,
        SyncLogEntity::class,
        LoadRequestEntity::class,
        ManagementTaskEntity::class,
        CxcPaymentEntity::class,
        SpecialProductRequestEntity::class,
        PrecioEspecialClienteEntity::class,
        ListaZonaEntity::class,
        ListaZonaClienteCrossRef::class
    ],
    version = 10,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class PolloReyDatabase : RoomDatabase() {
    abstract fun sessionDao(): SessionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun productDao(): ProductDao
    abstract fun customerDao(): CustomerDao
    abstract fun routeDao(): RouteDao
    abstract fun invoiceDao(): InvoiceDao
    abstract fun printerConfigDao(): PrinterConfigDao
    abstract fun syncLogDao(): SyncLogDao
    abstract fun loadRequestDao(): LoadRequestDao
    abstract fun managementTaskDao(): ManagementTaskDao
    abstract fun cxcPaymentDao(): CxcPaymentDao
    abstract fun specialProductRequestDao(): SpecialProductRequestDao
    abstract fun specialPriceDao(): PrecioEspecialClienteDao
    abstract fun listaZonaDao(): ListaZonaDao

    /**
     * Limpia las tablas operativas al cerrar sesión o cambiar de servidor (Local <-> Producción),
     * preservando la configuración de impresora Bluetooth y la fila de sesión (desconectada).
     */
    suspend fun clearOperationalData() {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            runInTransaction {
                val db = openHelper.writableDatabase
                db.execSQL("DELETE FROM invoice_items")
                db.execSQL("DELETE FROM invoices")
                db.execSQL("DELETE FROM inventory_movements")
                db.execSQL("DELETE FROM route_load_items")
                db.execSQL("DELETE FROM routes")
                db.execSQL("DELETE FROM load_requests")
                db.execSQL("DELETE FROM management_tasks")
                db.execSQL("DELETE FROM cxc_payments")
                db.execSQL("DELETE FROM special_product_requests")
                db.execSQL("DELETE FROM sync_logs")
            }
        }
    }

    companion object {
        const val DATABASE_NAME = "pollo_rey_vendedor_foraneo.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE seller_sessions ADD COLUMN remoteUserId INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE seller_sessions ADD COLUMN roleCode TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE seller_sessions ADD COLUMN roleName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE seller_sessions ADD COLUMN remoteVehicleId INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE seller_sessions ADD COLUMN vehicleCode TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE seller_sessions ADD COLUMN pointOfSaleName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE seller_sessions ADD COLUMN permissionsJson TEXT NOT NULL DEFAULT '{}'")
                db.execSQL("ALTER TABLE seller_sessions ADD COLUMN offlineAuthorized INTEGER NOT NULL DEFAULT 0")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS categories (
                        id INTEGER NOT NULL PRIMARY KEY,
                        name TEXT NOT NULL,
                        isActive INTEGER NOT NULL,
                        pendingReview INTEGER NOT NULL,
                        updatedAtIso TEXT NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL("ALTER TABLE products ADD COLUMN remoteId INTEGER")
                db.execSQL("ALTER TABLE products ADD COLUMN categoryId INTEGER")
                db.execSQL("ALTER TABLE products ADD COLUMN categoryName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE products ADD COLUMN unitCode TEXT NOT NULL DEFAULT 'UN'")
                db.execSQL("ALTER TABLE products ADD COLUMN usesDecimals INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE products ADD COLUMN remoteUpdatedAt TEXT NOT NULL DEFAULT ''")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_products_remoteId ON products(remoteId)")

                db.execSQL("ALTER TABLE customers ADD COLUMN remoteId INTEGER")
                db.execSQL("ALTER TABLE customers ADD COLUMN remoteCode TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE customers ADD COLUMN mobileUuid TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE customers ADD COLUMN zone TEXT NOT NULL DEFAULT '24_de_mayo'")
                db.execSQL("ALTER TABLE customers ADD COLUMN route TEXT NOT NULL DEFAULT 'olanchito'")
                db.execSQL("ALTER TABLE customers ADD COLUMN syncStatus TEXT NOT NULL DEFAULT 'SYNCED'")
                db.execSQL("ALTER TABLE customers ADD COLUMN syncError TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE customers ADD COLUMN remoteUpdatedAt TEXT NOT NULL DEFAULT ''")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_customers_remoteId ON customers(remoteId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_customers_mobileUuid ON customers(mobileUuid)")

                db.execSQL("ALTER TABLE routes ADD COLUMN remoteTransferId INTEGER")
                db.execSQL("ALTER TABLE routes ADD COLUMN remoteVehicleId INTEGER")
                db.execSQL("ALTER TABLE routes ADD COLUMN transferUuid TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE routes ADD COLUMN remoteStatus TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE routes ADD COLUMN syncStatus TEXT NOT NULL DEFAULT 'PENDING'")
                db.execSQL("ALTER TABLE routes ADD COLUMN syncError TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE routes ADD COLUMN syncedAt INTEGER")

                db.execSQL("ALTER TABLE route_load_items ADD COLUMN remoteTransferId INTEGER")
                db.execSQL("ALTER TABLE route_load_items ADD COLUMN remoteCargaLineaId INTEGER")
                db.execSQL("ALTER TABLE route_load_items ADD COLUMN remoteProductId INTEGER")
                db.execSQL("ALTER TABLE route_load_items ADD COLUMN categoryNameSnapshot TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE route_load_items ADD COLUMN unitCodeSnapshot TEXT NOT NULL DEFAULT 'UN'")
                db.execSQL("ALTER TABLE route_load_items ADD COLUMN poundsAvailable TEXT NOT NULL DEFAULT '0'")
                db.execSQL("ALTER TABLE route_load_items ADD COLUMN receivedAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("DROP INDEX IF EXISTS index_route_load_items_routeId_productId")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_route_load_items_routeId_productId ON route_load_items(routeId, productId)")

                db.execSQL("ALTER TABLE invoices ADD COLUMN clientUuid TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE invoices ADD COLUMN localSequence INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE invoices ADD COLUMN deviceId TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE invoices ADD COLUMN remoteVehicleId INTEGER")
                db.execSQL("ALTER TABLE invoices ADD COLUMN remoteTransferId INTEGER")
                db.execSQL("ALTER TABLE invoices ADD COLUMN remoteCustomerId INTEGER")
                db.execSQL("ALTER TABLE invoices ADD COLUMN customerMobileUuid TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE invoices ADD COLUMN paymentReference TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE invoices ADD COLUMN remoteInvoiceId INTEGER")
                db.execSQL("ALTER TABLE invoices ADD COLUMN remoteInvoiceCode TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE invoices ADD COLUMN syncStatus TEXT NOT NULL DEFAULT 'PENDING'")
                db.execSQL("ALTER TABLE invoices ADD COLUMN syncError TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE invoices ADD COLUMN incidentId INTEGER")
                db.execSQL("ALTER TABLE invoices ADD COLUMN syncedAt INTEGER")
                db.execSQL("ALTER TABLE invoices ADD COLUMN issuedAtIso TEXT NOT NULL DEFAULT ''")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_invoices_clientUuid ON invoices(clientUuid)")

                db.execSQL("ALTER TABLE invoice_items ADD COLUMN lineUuid TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE invoice_items ADD COLUMN remoteCargaLineaId INTEGER")
                db.execSQL("ALTER TABLE invoice_items ADD COLUMN remoteProductId INTEGER")
                db.execSQL("ALTER TABLE invoice_items ADD COLUMN categoryName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE invoice_items ADD COLUMN unitCode TEXT NOT NULL DEFAULT 'UN'")
                db.execSQL("ALTER TABLE invoice_items ADD COLUMN units TEXT NOT NULL DEFAULT '0'")
                db.execSQL("ALTER TABLE invoice_items ADD COLUMN pounds TEXT NOT NULL DEFAULT '0'")
                db.execSQL("ALTER TABLE invoice_items ADD COLUMN discount TEXT NOT NULL DEFAULT '0'")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS sync_logs (
                        id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                        entityType TEXT NOT NULL,
                        entityUuid TEXT NOT NULL,
                        status TEXT NOT NULL,
                        message TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        /**
         * Migración no destructiva v2 -> v3 para solicitudes de carga, encargos de gerencia,
         * declaración de regreso idempotente (finish_uuid) y selector fiscal lleva_cai.
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE routes ADD COLUMN authorizedRoute TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE routes ADD COLUMN workModality TEXT NOT NULL DEFAULT 'ruta_comercial'")
                db.execSQL("ALTER TABLE routes ADD COLUMN departureCheckApproved INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE routes ADD COLUMN finishUuid TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE routes ADD COLUMN returnDeclaredAt INTEGER")
                db.execSQL("ALTER TABLE routes ADD COLUMN returnDeclarationJson TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE routes ADD COLUMN returnSyncStatus TEXT NOT NULL DEFAULT 'SYNCED'")
                db.execSQL("ALTER TABLE routes ADD COLUMN returnSyncError TEXT NOT NULL DEFAULT ''")

                db.execSQL("ALTER TABLE invoices ADD COLUMN llevaCai INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE invoices ADD COLUMN esDocumentoFiscal INTEGER NOT NULL DEFAULT 0")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS load_requests (
                        remoteId INTEGER NOT NULL PRIMARY KEY,
                        code TEXT NOT NULL,
                        mobileUuid TEXT NOT NULL,
                        vehicleName TEXT NOT NULL,
                        sellerName TEXT NOT NULL,
                        requestedRoute TEXT NOT NULL,
                        requestedRouteLabel TEXT NOT NULL,
                        approvedRoute TEXT NOT NULL,
                        approvedRouteLabel TEXT NOT NULL,
                        workModality TEXT NOT NULL,
                        workModalityLabel TEXT NOT NULL,
                        requestedDate TEXT NOT NULL,
                        observations TEXT NOT NULL,
                        statusCode TEXT NOT NULL,
                        statusLabel TEXT NOT NULL,
                        managementInstructions TEXT NOT NULL,
                        approvedByName TEXT NOT NULL,
                        warehouseNotes TEXT NOT NULL,
                        remoteCargaId INTEGER,
                        linesJson TEXT NOT NULL,
                        modifiedByManagement INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS management_tasks (
                        remoteId INTEGER NOT NULL PRIMARY KEY,
                        code TEXT NOT NULL,
                        subject TEXT NOT NULL,
                        description TEXT NOT NULL,
                        instructions TEXT NOT NULL,
                        observations TEXT NOT NULL,
                        routeDestination TEXT NOT NULL,
                        scheduledDate TEXT NOT NULL,
                        vehicleName TEXT NOT NULL,
                        assignedByName TEXT NOT NULL,
                        statusCode TEXT NOT NULL,
                        statusLabel TEXT NOT NULL,
                        sellerResult TEXT NOT NULL,
                        linesJson TEXT NOT NULL,
                        pendingStatusSync INTEGER NOT NULL,
                        syncStatus TEXT NOT NULL,
                        syncError TEXT NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE route_load_items ADD COLUMN lotCode TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS cxc_payments (
                        id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                        routeId INTEGER,
                        customerId INTEGER,
                        remoteCustomerId INTEGER,
                        customerNameSnapshot TEXT NOT NULL,
                        clientUuid TEXT NOT NULL,
                        amount TEXT NOT NULL,
                        paymentMethod TEXT NOT NULL,
                        paymentReference TEXT NOT NULL,
                        notes TEXT NOT NULL,
                        collectedAt INTEGER NOT NULL,
                        syncStatus TEXT NOT NULL,
                        syncError TEXT NOT NULL,
                        syncedAt INTEGER
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_cxc_payments_clientUuid ON cxc_payments(clientUuid)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_cxc_payments_customerId ON cxc_payments(customerId)")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE customers ADD COLUMN cxcBalance TEXT NOT NULL DEFAULT '0'")
                db.execSQL("ALTER TABLE customers ADD COLUMN creditLimit TEXT NOT NULL DEFAULT '0'")
                db.execSQL("ALTER TABLE customers ADD COLUMN discountPercent TEXT NOT NULL DEFAULT '0'")
                db.execSQL("ALTER TABLE customers ADD COLUMN isCashOnly INTEGER NOT NULL DEFAULT 1")

                db.execSQL("ALTER TABLE invoices ADD COLUMN discountTotal TEXT NOT NULL DEFAULT '0'")
                db.execSQL("ALTER TABLE invoices ADD COLUMN cashReceived TEXT NOT NULL DEFAULT '0'")
                db.execSQL("ALTER TABLE invoices ADD COLUMN changeGiven TEXT NOT NULL DEFAULT '0'")
                db.execSQL("ALTER TABLE invoices ADD COLUMN bankName TEXT NOT NULL DEFAULT ''")

                db.execSQL("ALTER TABLE cxc_payments ADD COLUMN bankName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE cxc_payments ADD COLUMN remotePaymentId INTEGER")
                db.execSQL("ALTER TABLE cxc_payments ADD COLUMN remotePaymentCode TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE products ADD COLUMN warehouseStock TEXT NOT NULL DEFAULT '0'")
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS special_product_requests (
                        id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                        remoteId INTEGER,
                        code TEXT NOT NULL DEFAULT '',
                        mobileUuid TEXT NOT NULL,
                        productId INTEGER,
                        productCode TEXT NOT NULL DEFAULT '',
                        productName TEXT NOT NULL,
                        desiredQuantity TEXT NOT NULL,
                        note TEXT NOT NULL DEFAULT '',
                        statusCode TEXT NOT NULL DEFAULT 'pendiente',
                        statusLabel TEXT NOT NULL DEFAULT 'Pendiente de Gerencia',
                        managementResponse TEXT NOT NULL DEFAULT '',
                        estimatedArrivalDate TEXT NOT NULL DEFAULT '',
                        enabledInWarehouse INTEGER NOT NULL DEFAULT 0,
                        syncStatus TEXT NOT NULL DEFAULT 'PENDING',
                        syncError TEXT NOT NULL DEFAULT '',
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_special_product_requests_mobileUuid ON special_product_requests(mobileUuid)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_special_product_requests_remoteId ON special_product_requests(remoteId)")
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE customers ADD COLUMN credito_autorizado INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE customers SET credito_autorizado = CASE WHEN isCashOnly = 0 THEN 1 ELSE 0 END")
            }
        }

        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE products ADD COLUMN precio_minimo TEXT NOT NULL DEFAULT '0'")
                db.execSQL("ALTER TABLE route_load_items ADD COLUMN precio_minimo_snapshot TEXT NOT NULL DEFAULT '0'")
                db.execSQL("ALTER TABLE invoice_items ADD COLUMN precio_base TEXT NOT NULL DEFAULT '0'")
                db.execSQL("ALTER TABLE invoice_items ADD COLUMN es_precio_especial INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS precios_especiales_cliente (
                        cliente_id INTEGER NOT NULL,
                        producto_id INTEGER NOT NULL,
                        precio_especial TEXT NOT NULL,
                        actualizado_en TEXT NOT NULL DEFAULT '',
                        PRIMARY KEY(cliente_id, producto_id)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_precios_especiales_cliente_cliente_id ON precios_especiales_cliente(cliente_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_precios_especiales_cliente_producto_id ON precios_especiales_cliente(producto_id)")
            }
        }

        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE customers ADD COLUMN is_favorito INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE customers ADD COLUMN favorito_sync_pending INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS listas_zona (
                        id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                        remote_id INTEGER,
                        mobile_uuid TEXT NOT NULL,
                        nombre TEXT NOT NULL,
                        zona_codigo TEXT NOT NULL DEFAULT '',
                        descripcion TEXT NOT NULL DEFAULT '',
                        orden INTEGER NOT NULL DEFAULT 0,
                        activa INTEGER NOT NULL DEFAULT 1,
                        sync_status TEXT NOT NULL DEFAULT 'PENDING',
                        sync_error TEXT NOT NULL DEFAULT '',
                        created_at INTEGER NOT NULL DEFAULT 0,
                        updated_at INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_listas_zona_remote_id ON listas_zona(remote_id)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_listas_zona_mobile_uuid ON listas_zona(mobile_uuid)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS lista_zona_clientes (
                        lista_id INTEGER NOT NULL,
                        cliente_id INTEGER NOT NULL,
                        orden INTEGER NOT NULL DEFAULT 0,
                        agregado_en INTEGER NOT NULL DEFAULT 0,
                        PRIMARY KEY(lista_id, cliente_id)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_lista_zona_clientes_lista_id ON lista_zona_clientes(lista_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_lista_zona_clientes_cliente_id ON lista_zona_clientes(cliente_id)")
            }
        }

        fun create(context: Context): PolloReyDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                PolloReyDatabase::class.java,
                DATABASE_NAME
            )
                .addMigrations(
                    MIGRATION_1_2,
                    MIGRATION_2_3,
                    MIGRATION_3_4,
                    MIGRATION_4_5,
                    MIGRATION_5_6,
                    MIGRATION_6_7,
                    MIGRATION_7_8,
                    MIGRATION_8_9,
                    MIGRATION_9_10
                )
                .build()
        }
    }
}
