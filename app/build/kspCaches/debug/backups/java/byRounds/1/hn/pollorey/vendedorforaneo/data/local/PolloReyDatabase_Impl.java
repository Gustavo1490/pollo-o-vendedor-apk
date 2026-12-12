package hn.pollorey.vendedorforaneo.data.local;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import hn.pollorey.vendedorforaneo.data.local.dao.CategoryDao;
import hn.pollorey.vendedorforaneo.data.local.dao.CategoryDao_Impl;
import hn.pollorey.vendedorforaneo.data.local.dao.CustomerDao;
import hn.pollorey.vendedorforaneo.data.local.dao.CustomerDao_Impl;
import hn.pollorey.vendedorforaneo.data.local.dao.CxcPaymentDao;
import hn.pollorey.vendedorforaneo.data.local.dao.CxcPaymentDao_Impl;
import hn.pollorey.vendedorforaneo.data.local.dao.InvoiceDao;
import hn.pollorey.vendedorforaneo.data.local.dao.InvoiceDao_Impl;
import hn.pollorey.vendedorforaneo.data.local.dao.LoadRequestDao;
import hn.pollorey.vendedorforaneo.data.local.dao.LoadRequestDao_Impl;
import hn.pollorey.vendedorforaneo.data.local.dao.ManagementTaskDao;
import hn.pollorey.vendedorforaneo.data.local.dao.ManagementTaskDao_Impl;
import hn.pollorey.vendedorforaneo.data.local.dao.PrinterConfigDao;
import hn.pollorey.vendedorforaneo.data.local.dao.PrinterConfigDao_Impl;
import hn.pollorey.vendedorforaneo.data.local.dao.ProductDao;
import hn.pollorey.vendedorforaneo.data.local.dao.ProductDao_Impl;
import hn.pollorey.vendedorforaneo.data.local.dao.RouteDao;
import hn.pollorey.vendedorforaneo.data.local.dao.RouteDao_Impl;
import hn.pollorey.vendedorforaneo.data.local.dao.SessionDao;
import hn.pollorey.vendedorforaneo.data.local.dao.SessionDao_Impl;
import hn.pollorey.vendedorforaneo.data.local.dao.SyncLogDao;
import hn.pollorey.vendedorforaneo.data.local.dao.SyncLogDao_Impl;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class PolloReyDatabase_Impl extends PolloReyDatabase {
  private volatile SessionDao _sessionDao;

  private volatile CategoryDao _categoryDao;

  private volatile ProductDao _productDao;

  private volatile CustomerDao _customerDao;

  private volatile RouteDao _routeDao;

  private volatile InvoiceDao _invoiceDao;

  private volatile PrinterConfigDao _printerConfigDao;

  private volatile SyncLogDao _syncLogDao;

  private volatile LoadRequestDao _loadRequestDao;

  private volatile ManagementTaskDao _managementTaskDao;

  private volatile CxcPaymentDao _cxcPaymentDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(5) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `seller_sessions` (`id` INTEGER NOT NULL, `username` TEXT NOT NULL, `sellerName` TEXT NOT NULL, `vehicleId` TEXT NOT NULL, `workDate` TEXT NOT NULL, `isLoggedIn` INTEGER NOT NULL, `lastLoginAt` INTEGER NOT NULL, `remoteUserId` INTEGER NOT NULL, `roleCode` TEXT NOT NULL, `roleName` TEXT NOT NULL, `remoteVehicleId` INTEGER NOT NULL, `vehicleCode` TEXT NOT NULL, `pointOfSaleName` TEXT NOT NULL, `permissionsJson` TEXT NOT NULL, `offlineAuthorized` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `categories` (`id` INTEGER NOT NULL, `name` TEXT NOT NULL, `isActive` INTEGER NOT NULL, `pendingReview` INTEGER NOT NULL, `updatedAtIso` TEXT NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `products` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `code` TEXT NOT NULL, `name` TEXT NOT NULL, `description` TEXT NOT NULL, `unitPrice` TEXT NOT NULL, `unitOfMeasure` TEXT NOT NULL, `isActive` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, `remoteId` INTEGER, `categoryId` INTEGER, `categoryName` TEXT NOT NULL, `unitCode` TEXT NOT NULL, `usesDecimals` INTEGER NOT NULL, `remoteUpdatedAt` TEXT NOT NULL)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_products_code` ON `products` (`code`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_products_remoteId` ON `products` (`remoteId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `customers` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `identityOrRtn` TEXT NOT NULL, `phone` TEXT NOT NULL, `address` TEXT NOT NULL, `isActive` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `remoteId` INTEGER, `remoteCode` TEXT NOT NULL, `mobileUuid` TEXT NOT NULL, `zone` TEXT NOT NULL, `route` TEXT NOT NULL, `syncStatus` TEXT NOT NULL, `syncError` TEXT NOT NULL, `remoteUpdatedAt` TEXT NOT NULL, `cxcBalance` TEXT NOT NULL, `creditLimit` TEXT NOT NULL, `discountPercent` TEXT NOT NULL, `isCashOnly` INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_customers_remoteId` ON `customers` (`remoteId`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_customers_mobileUuid` ON `customers` (`mobileUuid`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `routes` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `sellerName` TEXT NOT NULL, `vehicleId` TEXT NOT NULL, `workDate` TEXT NOT NULL, `status` TEXT NOT NULL, `loadConfirmedAt` INTEGER, `startedAt` INTEGER, `finishedAt` INTEGER, `createdAt` INTEGER NOT NULL, `remoteTransferId` INTEGER, `remoteVehicleId` INTEGER, `transferUuid` TEXT NOT NULL, `remoteStatus` TEXT NOT NULL, `syncStatus` TEXT NOT NULL, `syncError` TEXT NOT NULL, `syncedAt` INTEGER, `authorizedRoute` TEXT NOT NULL, `workModality` TEXT NOT NULL, `departureCheckApproved` INTEGER NOT NULL, `finishUuid` TEXT NOT NULL, `returnDeclaredAt` INTEGER, `returnDeclarationJson` TEXT NOT NULL, `returnSyncStatus` TEXT NOT NULL, `returnSyncError` TEXT NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `route_load_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `routeId` INTEGER NOT NULL, `productId` INTEGER NOT NULL, `productCodeSnapshot` TEXT NOT NULL, `productNameSnapshot` TEXT NOT NULL, `unitSnapshot` TEXT NOT NULL, `unitPriceSnapshot` TEXT NOT NULL, `loadedQuantity` TEXT NOT NULL, `remainingQuantity` TEXT NOT NULL, `remoteTransferId` INTEGER, `remoteCargaLineaId` INTEGER, `remoteProductId` INTEGER, `categoryNameSnapshot` TEXT NOT NULL, `unitCodeSnapshot` TEXT NOT NULL, `poundsAvailable` TEXT NOT NULL, `receivedAt` INTEGER NOT NULL, `lotCode` TEXT NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_route_load_items_routeId` ON `route_load_items` (`routeId`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_route_load_items_productId` ON `route_load_items` (`productId`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_route_load_items_routeId_productId` ON `route_load_items` (`routeId`, `productId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `invoices` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `routeId` INTEGER NOT NULL, `documentType` TEXT NOT NULL, `documentNumber` TEXT NOT NULL, `issuedAt` INTEGER NOT NULL, `sellerName` TEXT NOT NULL, `vehicleId` TEXT NOT NULL, `customerId` INTEGER, `customerNameSnapshot` TEXT NOT NULL, `customerRtnSnapshot` TEXT NOT NULL, `isCounterSale` INTEGER NOT NULL, `paymentMethod` TEXT NOT NULL, `subtotal` TEXT NOT NULL, `taxRatePercent` INTEGER NOT NULL, `taxAmount` TEXT NOT NULL, `total` TEXT NOT NULL, `printStatus` TEXT NOT NULL, `printCount` INTEGER NOT NULL, `issuerRtnDemo` TEXT NOT NULL, `caiDemo` TEXT NOT NULL, `authorizedRangeDemo` TEXT NOT NULL, `emissionLimitDateDemo` TEXT NOT NULL, `clientUuid` TEXT NOT NULL, `localSequence` INTEGER NOT NULL, `deviceId` TEXT NOT NULL, `remoteVehicleId` INTEGER, `remoteTransferId` INTEGER, `remoteCustomerId` INTEGER, `customerMobileUuid` TEXT NOT NULL, `paymentReference` TEXT NOT NULL, `remoteInvoiceId` INTEGER, `remoteInvoiceCode` TEXT NOT NULL, `syncStatus` TEXT NOT NULL, `syncError` TEXT NOT NULL, `incidentId` INTEGER, `syncedAt` INTEGER, `issuedAtIso` TEXT NOT NULL, `llevaCai` INTEGER NOT NULL, `esDocumentoFiscal` INTEGER NOT NULL, `discountTotal` TEXT NOT NULL, `cashReceived` TEXT NOT NULL, `changeGiven` TEXT NOT NULL, `bankName` TEXT NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_invoices_routeId` ON `invoices` (`routeId`)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_invoices_documentNumber` ON `invoices` (`documentNumber`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_invoices_clientUuid` ON `invoices` (`clientUuid`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `invoice_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `invoiceId` INTEGER NOT NULL, `productId` INTEGER NOT NULL, `productCode` TEXT NOT NULL, `productName` TEXT NOT NULL, `unitOfMeasure` TEXT NOT NULL, `quantity` TEXT NOT NULL, `unitPrice` TEXT NOT NULL, `lineSubtotal` TEXT NOT NULL, `lineUuid` TEXT NOT NULL, `remoteCargaLineaId` INTEGER, `remoteProductId` INTEGER, `categoryName` TEXT NOT NULL, `unitCode` TEXT NOT NULL, `units` TEXT NOT NULL, `pounds` TEXT NOT NULL, `discount` TEXT NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_invoice_items_invoiceId` ON `invoice_items` (`invoiceId`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_invoice_items_productId` ON `invoice_items` (`productId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `inventory_movements` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `routeId` INTEGER NOT NULL, `productId` INTEGER NOT NULL, `productNameSnapshot` TEXT NOT NULL, `unitSnapshot` TEXT NOT NULL, `invoiceId` INTEGER, `movementType` TEXT NOT NULL, `quantityDelta` TEXT NOT NULL, `stockAfter` TEXT NOT NULL, `reference` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_inventory_movements_routeId` ON `inventory_movements` (`routeId`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_inventory_movements_productId` ON `inventory_movements` (`productId`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_inventory_movements_invoiceId` ON `inventory_movements` (`invoiceId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `printer_config` (`id` INTEGER NOT NULL, `deviceName` TEXT NOT NULL, `macAddress` TEXT NOT NULL, `language` TEXT NOT NULL, `paperWidthMm` INTEGER NOT NULL, `printableWidthDots` INTEGER NOT NULL, `lastConnectedAt` INTEGER, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `sync_logs` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `entityType` TEXT NOT NULL, `entityUuid` TEXT NOT NULL, `status` TEXT NOT NULL, `message` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `load_requests` (`remoteId` INTEGER NOT NULL, `code` TEXT NOT NULL, `mobileUuid` TEXT NOT NULL, `vehicleName` TEXT NOT NULL, `sellerName` TEXT NOT NULL, `requestedRoute` TEXT NOT NULL, `requestedRouteLabel` TEXT NOT NULL, `approvedRoute` TEXT NOT NULL, `approvedRouteLabel` TEXT NOT NULL, `workModality` TEXT NOT NULL, `workModalityLabel` TEXT NOT NULL, `requestedDate` TEXT NOT NULL, `observations` TEXT NOT NULL, `statusCode` TEXT NOT NULL, `statusLabel` TEXT NOT NULL, `managementInstructions` TEXT NOT NULL, `approvedByName` TEXT NOT NULL, `warehouseNotes` TEXT NOT NULL, `remoteCargaId` INTEGER, `linesJson` TEXT NOT NULL, `modifiedByManagement` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`remoteId`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `management_tasks` (`remoteId` INTEGER NOT NULL, `code` TEXT NOT NULL, `subject` TEXT NOT NULL, `description` TEXT NOT NULL, `instructions` TEXT NOT NULL, `observations` TEXT NOT NULL, `routeDestination` TEXT NOT NULL, `scheduledDate` TEXT NOT NULL, `vehicleName` TEXT NOT NULL, `assignedByName` TEXT NOT NULL, `statusCode` TEXT NOT NULL, `statusLabel` TEXT NOT NULL, `sellerResult` TEXT NOT NULL, `linesJson` TEXT NOT NULL, `pendingStatusSync` INTEGER NOT NULL, `syncStatus` TEXT NOT NULL, `syncError` TEXT NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`remoteId`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `cxc_payments` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `routeId` INTEGER, `customerId` INTEGER, `remoteCustomerId` INTEGER, `customerNameSnapshot` TEXT NOT NULL, `clientUuid` TEXT NOT NULL, `amount` TEXT NOT NULL, `paymentMethod` TEXT NOT NULL, `paymentReference` TEXT NOT NULL, `bankName` TEXT NOT NULL, `notes` TEXT NOT NULL, `collectedAt` INTEGER NOT NULL, `syncStatus` TEXT NOT NULL, `syncError` TEXT NOT NULL, `syncedAt` INTEGER, `remotePaymentId` INTEGER, `remotePaymentCode` TEXT NOT NULL)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_cxc_payments_clientUuid` ON `cxc_payments` (`clientUuid`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_cxc_payments_customerId` ON `cxc_payments` (`customerId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '8801cf1ff270151e158391c9e23f15dc')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `seller_sessions`");
        db.execSQL("DROP TABLE IF EXISTS `categories`");
        db.execSQL("DROP TABLE IF EXISTS `products`");
        db.execSQL("DROP TABLE IF EXISTS `customers`");
        db.execSQL("DROP TABLE IF EXISTS `routes`");
        db.execSQL("DROP TABLE IF EXISTS `route_load_items`");
        db.execSQL("DROP TABLE IF EXISTS `invoices`");
        db.execSQL("DROP TABLE IF EXISTS `invoice_items`");
        db.execSQL("DROP TABLE IF EXISTS `inventory_movements`");
        db.execSQL("DROP TABLE IF EXISTS `printer_config`");
        db.execSQL("DROP TABLE IF EXISTS `sync_logs`");
        db.execSQL("DROP TABLE IF EXISTS `load_requests`");
        db.execSQL("DROP TABLE IF EXISTS `management_tasks`");
        db.execSQL("DROP TABLE IF EXISTS `cxc_payments`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsSellerSessions = new HashMap<String, TableInfo.Column>(15);
        _columnsSellerSessions.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSellerSessions.put("username", new TableInfo.Column("username", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSellerSessions.put("sellerName", new TableInfo.Column("sellerName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSellerSessions.put("vehicleId", new TableInfo.Column("vehicleId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSellerSessions.put("workDate", new TableInfo.Column("workDate", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSellerSessions.put("isLoggedIn", new TableInfo.Column("isLoggedIn", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSellerSessions.put("lastLoginAt", new TableInfo.Column("lastLoginAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSellerSessions.put("remoteUserId", new TableInfo.Column("remoteUserId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSellerSessions.put("roleCode", new TableInfo.Column("roleCode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSellerSessions.put("roleName", new TableInfo.Column("roleName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSellerSessions.put("remoteVehicleId", new TableInfo.Column("remoteVehicleId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSellerSessions.put("vehicleCode", new TableInfo.Column("vehicleCode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSellerSessions.put("pointOfSaleName", new TableInfo.Column("pointOfSaleName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSellerSessions.put("permissionsJson", new TableInfo.Column("permissionsJson", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSellerSessions.put("offlineAuthorized", new TableInfo.Column("offlineAuthorized", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysSellerSessions = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesSellerSessions = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoSellerSessions = new TableInfo("seller_sessions", _columnsSellerSessions, _foreignKeysSellerSessions, _indicesSellerSessions);
        final TableInfo _existingSellerSessions = TableInfo.read(db, "seller_sessions");
        if (!_infoSellerSessions.equals(_existingSellerSessions)) {
          return new RoomOpenHelper.ValidationResult(false, "seller_sessions(hn.pollorey.vendedorforaneo.data.local.entity.SellerSessionEntity).\n"
                  + " Expected:\n" + _infoSellerSessions + "\n"
                  + " Found:\n" + _existingSellerSessions);
        }
        final HashMap<String, TableInfo.Column> _columnsCategories = new HashMap<String, TableInfo.Column>(5);
        _columnsCategories.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCategories.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCategories.put("isActive", new TableInfo.Column("isActive", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCategories.put("pendingReview", new TableInfo.Column("pendingReview", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCategories.put("updatedAtIso", new TableInfo.Column("updatedAtIso", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCategories = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesCategories = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoCategories = new TableInfo("categories", _columnsCategories, _foreignKeysCategories, _indicesCategories);
        final TableInfo _existingCategories = TableInfo.read(db, "categories");
        if (!_infoCategories.equals(_existingCategories)) {
          return new RoomOpenHelper.ValidationResult(false, "categories(hn.pollorey.vendedorforaneo.data.local.entity.CategoryEntity).\n"
                  + " Expected:\n" + _infoCategories + "\n"
                  + " Found:\n" + _existingCategories);
        }
        final HashMap<String, TableInfo.Column> _columnsProducts = new HashMap<String, TableInfo.Column>(15);
        _columnsProducts.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProducts.put("code", new TableInfo.Column("code", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProducts.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProducts.put("description", new TableInfo.Column("description", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProducts.put("unitPrice", new TableInfo.Column("unitPrice", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProducts.put("unitOfMeasure", new TableInfo.Column("unitOfMeasure", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProducts.put("isActive", new TableInfo.Column("isActive", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProducts.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProducts.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProducts.put("remoteId", new TableInfo.Column("remoteId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProducts.put("categoryId", new TableInfo.Column("categoryId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProducts.put("categoryName", new TableInfo.Column("categoryName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProducts.put("unitCode", new TableInfo.Column("unitCode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProducts.put("usesDecimals", new TableInfo.Column("usesDecimals", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProducts.put("remoteUpdatedAt", new TableInfo.Column("remoteUpdatedAt", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysProducts = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesProducts = new HashSet<TableInfo.Index>(2);
        _indicesProducts.add(new TableInfo.Index("index_products_code", true, Arrays.asList("code"), Arrays.asList("ASC")));
        _indicesProducts.add(new TableInfo.Index("index_products_remoteId", false, Arrays.asList("remoteId"), Arrays.asList("ASC")));
        final TableInfo _infoProducts = new TableInfo("products", _columnsProducts, _foreignKeysProducts, _indicesProducts);
        final TableInfo _existingProducts = TableInfo.read(db, "products");
        if (!_infoProducts.equals(_existingProducts)) {
          return new RoomOpenHelper.ValidationResult(false, "products(hn.pollorey.vendedorforaneo.data.local.entity.ProductEntity).\n"
                  + " Expected:\n" + _infoProducts + "\n"
                  + " Found:\n" + _existingProducts);
        }
        final HashMap<String, TableInfo.Column> _columnsCustomers = new HashMap<String, TableInfo.Column>(19);
        _columnsCustomers.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomers.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomers.put("identityOrRtn", new TableInfo.Column("identityOrRtn", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomers.put("phone", new TableInfo.Column("phone", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomers.put("address", new TableInfo.Column("address", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomers.put("isActive", new TableInfo.Column("isActive", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomers.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomers.put("remoteId", new TableInfo.Column("remoteId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomers.put("remoteCode", new TableInfo.Column("remoteCode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomers.put("mobileUuid", new TableInfo.Column("mobileUuid", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomers.put("zone", new TableInfo.Column("zone", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomers.put("route", new TableInfo.Column("route", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomers.put("syncStatus", new TableInfo.Column("syncStatus", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomers.put("syncError", new TableInfo.Column("syncError", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomers.put("remoteUpdatedAt", new TableInfo.Column("remoteUpdatedAt", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomers.put("cxcBalance", new TableInfo.Column("cxcBalance", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomers.put("creditLimit", new TableInfo.Column("creditLimit", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomers.put("discountPercent", new TableInfo.Column("discountPercent", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCustomers.put("isCashOnly", new TableInfo.Column("isCashOnly", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCustomers = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesCustomers = new HashSet<TableInfo.Index>(2);
        _indicesCustomers.add(new TableInfo.Index("index_customers_remoteId", false, Arrays.asList("remoteId"), Arrays.asList("ASC")));
        _indicesCustomers.add(new TableInfo.Index("index_customers_mobileUuid", false, Arrays.asList("mobileUuid"), Arrays.asList("ASC")));
        final TableInfo _infoCustomers = new TableInfo("customers", _columnsCustomers, _foreignKeysCustomers, _indicesCustomers);
        final TableInfo _existingCustomers = TableInfo.read(db, "customers");
        if (!_infoCustomers.equals(_existingCustomers)) {
          return new RoomOpenHelper.ValidationResult(false, "customers(hn.pollorey.vendedorforaneo.data.local.entity.CustomerEntity).\n"
                  + " Expected:\n" + _infoCustomers + "\n"
                  + " Found:\n" + _existingCustomers);
        }
        final HashMap<String, TableInfo.Column> _columnsRoutes = new HashMap<String, TableInfo.Column>(24);
        _columnsRoutes.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("sellerName", new TableInfo.Column("sellerName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("vehicleId", new TableInfo.Column("vehicleId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("workDate", new TableInfo.Column("workDate", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("status", new TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("loadConfirmedAt", new TableInfo.Column("loadConfirmedAt", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("startedAt", new TableInfo.Column("startedAt", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("finishedAt", new TableInfo.Column("finishedAt", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("remoteTransferId", new TableInfo.Column("remoteTransferId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("remoteVehicleId", new TableInfo.Column("remoteVehicleId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("transferUuid", new TableInfo.Column("transferUuid", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("remoteStatus", new TableInfo.Column("remoteStatus", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("syncStatus", new TableInfo.Column("syncStatus", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("syncError", new TableInfo.Column("syncError", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("syncedAt", new TableInfo.Column("syncedAt", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("authorizedRoute", new TableInfo.Column("authorizedRoute", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("workModality", new TableInfo.Column("workModality", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("departureCheckApproved", new TableInfo.Column("departureCheckApproved", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("finishUuid", new TableInfo.Column("finishUuid", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("returnDeclaredAt", new TableInfo.Column("returnDeclaredAt", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("returnDeclarationJson", new TableInfo.Column("returnDeclarationJson", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("returnSyncStatus", new TableInfo.Column("returnSyncStatus", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("returnSyncError", new TableInfo.Column("returnSyncError", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysRoutes = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesRoutes = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoRoutes = new TableInfo("routes", _columnsRoutes, _foreignKeysRoutes, _indicesRoutes);
        final TableInfo _existingRoutes = TableInfo.read(db, "routes");
        if (!_infoRoutes.equals(_existingRoutes)) {
          return new RoomOpenHelper.ValidationResult(false, "routes(hn.pollorey.vendedorforaneo.data.local.entity.RouteEntity).\n"
                  + " Expected:\n" + _infoRoutes + "\n"
                  + " Found:\n" + _existingRoutes);
        }
        final HashMap<String, TableInfo.Column> _columnsRouteLoadItems = new HashMap<String, TableInfo.Column>(17);
        _columnsRouteLoadItems.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRouteLoadItems.put("routeId", new TableInfo.Column("routeId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRouteLoadItems.put("productId", new TableInfo.Column("productId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRouteLoadItems.put("productCodeSnapshot", new TableInfo.Column("productCodeSnapshot", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRouteLoadItems.put("productNameSnapshot", new TableInfo.Column("productNameSnapshot", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRouteLoadItems.put("unitSnapshot", new TableInfo.Column("unitSnapshot", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRouteLoadItems.put("unitPriceSnapshot", new TableInfo.Column("unitPriceSnapshot", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRouteLoadItems.put("loadedQuantity", new TableInfo.Column("loadedQuantity", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRouteLoadItems.put("remainingQuantity", new TableInfo.Column("remainingQuantity", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRouteLoadItems.put("remoteTransferId", new TableInfo.Column("remoteTransferId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRouteLoadItems.put("remoteCargaLineaId", new TableInfo.Column("remoteCargaLineaId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRouteLoadItems.put("remoteProductId", new TableInfo.Column("remoteProductId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRouteLoadItems.put("categoryNameSnapshot", new TableInfo.Column("categoryNameSnapshot", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRouteLoadItems.put("unitCodeSnapshot", new TableInfo.Column("unitCodeSnapshot", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRouteLoadItems.put("poundsAvailable", new TableInfo.Column("poundsAvailable", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRouteLoadItems.put("receivedAt", new TableInfo.Column("receivedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRouteLoadItems.put("lotCode", new TableInfo.Column("lotCode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysRouteLoadItems = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesRouteLoadItems = new HashSet<TableInfo.Index>(3);
        _indicesRouteLoadItems.add(new TableInfo.Index("index_route_load_items_routeId", false, Arrays.asList("routeId"), Arrays.asList("ASC")));
        _indicesRouteLoadItems.add(new TableInfo.Index("index_route_load_items_productId", false, Arrays.asList("productId"), Arrays.asList("ASC")));
        _indicesRouteLoadItems.add(new TableInfo.Index("index_route_load_items_routeId_productId", false, Arrays.asList("routeId", "productId"), Arrays.asList("ASC", "ASC")));
        final TableInfo _infoRouteLoadItems = new TableInfo("route_load_items", _columnsRouteLoadItems, _foreignKeysRouteLoadItems, _indicesRouteLoadItems);
        final TableInfo _existingRouteLoadItems = TableInfo.read(db, "route_load_items");
        if (!_infoRouteLoadItems.equals(_existingRouteLoadItems)) {
          return new RoomOpenHelper.ValidationResult(false, "route_load_items(hn.pollorey.vendedorforaneo.data.local.entity.RouteLoadItemEntity).\n"
                  + " Expected:\n" + _infoRouteLoadItems + "\n"
                  + " Found:\n" + _existingRouteLoadItems);
        }
        final HashMap<String, TableInfo.Column> _columnsInvoices = new HashMap<String, TableInfo.Column>(43);
        _columnsInvoices.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("routeId", new TableInfo.Column("routeId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("documentType", new TableInfo.Column("documentType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("documentNumber", new TableInfo.Column("documentNumber", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("issuedAt", new TableInfo.Column("issuedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("sellerName", new TableInfo.Column("sellerName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("vehicleId", new TableInfo.Column("vehicleId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("customerId", new TableInfo.Column("customerId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("customerNameSnapshot", new TableInfo.Column("customerNameSnapshot", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("customerRtnSnapshot", new TableInfo.Column("customerRtnSnapshot", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("isCounterSale", new TableInfo.Column("isCounterSale", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("paymentMethod", new TableInfo.Column("paymentMethod", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("subtotal", new TableInfo.Column("subtotal", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("taxRatePercent", new TableInfo.Column("taxRatePercent", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("taxAmount", new TableInfo.Column("taxAmount", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("total", new TableInfo.Column("total", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("printStatus", new TableInfo.Column("printStatus", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("printCount", new TableInfo.Column("printCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("issuerRtnDemo", new TableInfo.Column("issuerRtnDemo", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("caiDemo", new TableInfo.Column("caiDemo", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("authorizedRangeDemo", new TableInfo.Column("authorizedRangeDemo", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("emissionLimitDateDemo", new TableInfo.Column("emissionLimitDateDemo", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("clientUuid", new TableInfo.Column("clientUuid", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("localSequence", new TableInfo.Column("localSequence", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("deviceId", new TableInfo.Column("deviceId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("remoteVehicleId", new TableInfo.Column("remoteVehicleId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("remoteTransferId", new TableInfo.Column("remoteTransferId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("remoteCustomerId", new TableInfo.Column("remoteCustomerId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("customerMobileUuid", new TableInfo.Column("customerMobileUuid", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("paymentReference", new TableInfo.Column("paymentReference", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("remoteInvoiceId", new TableInfo.Column("remoteInvoiceId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("remoteInvoiceCode", new TableInfo.Column("remoteInvoiceCode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("syncStatus", new TableInfo.Column("syncStatus", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("syncError", new TableInfo.Column("syncError", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("incidentId", new TableInfo.Column("incidentId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("syncedAt", new TableInfo.Column("syncedAt", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("issuedAtIso", new TableInfo.Column("issuedAtIso", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("llevaCai", new TableInfo.Column("llevaCai", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("esDocumentoFiscal", new TableInfo.Column("esDocumentoFiscal", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("discountTotal", new TableInfo.Column("discountTotal", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("cashReceived", new TableInfo.Column("cashReceived", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("changeGiven", new TableInfo.Column("changeGiven", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoices.put("bankName", new TableInfo.Column("bankName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysInvoices = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesInvoices = new HashSet<TableInfo.Index>(3);
        _indicesInvoices.add(new TableInfo.Index("index_invoices_routeId", false, Arrays.asList("routeId"), Arrays.asList("ASC")));
        _indicesInvoices.add(new TableInfo.Index("index_invoices_documentNumber", true, Arrays.asList("documentNumber"), Arrays.asList("ASC")));
        _indicesInvoices.add(new TableInfo.Index("index_invoices_clientUuid", false, Arrays.asList("clientUuid"), Arrays.asList("ASC")));
        final TableInfo _infoInvoices = new TableInfo("invoices", _columnsInvoices, _foreignKeysInvoices, _indicesInvoices);
        final TableInfo _existingInvoices = TableInfo.read(db, "invoices");
        if (!_infoInvoices.equals(_existingInvoices)) {
          return new RoomOpenHelper.ValidationResult(false, "invoices(hn.pollorey.vendedorforaneo.data.local.entity.InvoiceEntity).\n"
                  + " Expected:\n" + _infoInvoices + "\n"
                  + " Found:\n" + _existingInvoices);
        }
        final HashMap<String, TableInfo.Column> _columnsInvoiceItems = new HashMap<String, TableInfo.Column>(17);
        _columnsInvoiceItems.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoiceItems.put("invoiceId", new TableInfo.Column("invoiceId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoiceItems.put("productId", new TableInfo.Column("productId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoiceItems.put("productCode", new TableInfo.Column("productCode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoiceItems.put("productName", new TableInfo.Column("productName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoiceItems.put("unitOfMeasure", new TableInfo.Column("unitOfMeasure", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoiceItems.put("quantity", new TableInfo.Column("quantity", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoiceItems.put("unitPrice", new TableInfo.Column("unitPrice", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoiceItems.put("lineSubtotal", new TableInfo.Column("lineSubtotal", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoiceItems.put("lineUuid", new TableInfo.Column("lineUuid", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoiceItems.put("remoteCargaLineaId", new TableInfo.Column("remoteCargaLineaId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoiceItems.put("remoteProductId", new TableInfo.Column("remoteProductId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoiceItems.put("categoryName", new TableInfo.Column("categoryName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoiceItems.put("unitCode", new TableInfo.Column("unitCode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoiceItems.put("units", new TableInfo.Column("units", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoiceItems.put("pounds", new TableInfo.Column("pounds", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInvoiceItems.put("discount", new TableInfo.Column("discount", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysInvoiceItems = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesInvoiceItems = new HashSet<TableInfo.Index>(2);
        _indicesInvoiceItems.add(new TableInfo.Index("index_invoice_items_invoiceId", false, Arrays.asList("invoiceId"), Arrays.asList("ASC")));
        _indicesInvoiceItems.add(new TableInfo.Index("index_invoice_items_productId", false, Arrays.asList("productId"), Arrays.asList("ASC")));
        final TableInfo _infoInvoiceItems = new TableInfo("invoice_items", _columnsInvoiceItems, _foreignKeysInvoiceItems, _indicesInvoiceItems);
        final TableInfo _existingInvoiceItems = TableInfo.read(db, "invoice_items");
        if (!_infoInvoiceItems.equals(_existingInvoiceItems)) {
          return new RoomOpenHelper.ValidationResult(false, "invoice_items(hn.pollorey.vendedorforaneo.data.local.entity.InvoiceItemEntity).\n"
                  + " Expected:\n" + _infoInvoiceItems + "\n"
                  + " Found:\n" + _existingInvoiceItems);
        }
        final HashMap<String, TableInfo.Column> _columnsInventoryMovements = new HashMap<String, TableInfo.Column>(11);
        _columnsInventoryMovements.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInventoryMovements.put("routeId", new TableInfo.Column("routeId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInventoryMovements.put("productId", new TableInfo.Column("productId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInventoryMovements.put("productNameSnapshot", new TableInfo.Column("productNameSnapshot", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInventoryMovements.put("unitSnapshot", new TableInfo.Column("unitSnapshot", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInventoryMovements.put("invoiceId", new TableInfo.Column("invoiceId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInventoryMovements.put("movementType", new TableInfo.Column("movementType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInventoryMovements.put("quantityDelta", new TableInfo.Column("quantityDelta", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInventoryMovements.put("stockAfter", new TableInfo.Column("stockAfter", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInventoryMovements.put("reference", new TableInfo.Column("reference", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInventoryMovements.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysInventoryMovements = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesInventoryMovements = new HashSet<TableInfo.Index>(3);
        _indicesInventoryMovements.add(new TableInfo.Index("index_inventory_movements_routeId", false, Arrays.asList("routeId"), Arrays.asList("ASC")));
        _indicesInventoryMovements.add(new TableInfo.Index("index_inventory_movements_productId", false, Arrays.asList("productId"), Arrays.asList("ASC")));
        _indicesInventoryMovements.add(new TableInfo.Index("index_inventory_movements_invoiceId", false, Arrays.asList("invoiceId"), Arrays.asList("ASC")));
        final TableInfo _infoInventoryMovements = new TableInfo("inventory_movements", _columnsInventoryMovements, _foreignKeysInventoryMovements, _indicesInventoryMovements);
        final TableInfo _existingInventoryMovements = TableInfo.read(db, "inventory_movements");
        if (!_infoInventoryMovements.equals(_existingInventoryMovements)) {
          return new RoomOpenHelper.ValidationResult(false, "inventory_movements(hn.pollorey.vendedorforaneo.data.local.entity.InventoryMovementEntity).\n"
                  + " Expected:\n" + _infoInventoryMovements + "\n"
                  + " Found:\n" + _existingInventoryMovements);
        }
        final HashMap<String, TableInfo.Column> _columnsPrinterConfig = new HashMap<String, TableInfo.Column>(7);
        _columnsPrinterConfig.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPrinterConfig.put("deviceName", new TableInfo.Column("deviceName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPrinterConfig.put("macAddress", new TableInfo.Column("macAddress", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPrinterConfig.put("language", new TableInfo.Column("language", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPrinterConfig.put("paperWidthMm", new TableInfo.Column("paperWidthMm", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPrinterConfig.put("printableWidthDots", new TableInfo.Column("printableWidthDots", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPrinterConfig.put("lastConnectedAt", new TableInfo.Column("lastConnectedAt", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysPrinterConfig = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesPrinterConfig = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoPrinterConfig = new TableInfo("printer_config", _columnsPrinterConfig, _foreignKeysPrinterConfig, _indicesPrinterConfig);
        final TableInfo _existingPrinterConfig = TableInfo.read(db, "printer_config");
        if (!_infoPrinterConfig.equals(_existingPrinterConfig)) {
          return new RoomOpenHelper.ValidationResult(false, "printer_config(hn.pollorey.vendedorforaneo.data.local.entity.PrinterConfigEntity).\n"
                  + " Expected:\n" + _infoPrinterConfig + "\n"
                  + " Found:\n" + _existingPrinterConfig);
        }
        final HashMap<String, TableInfo.Column> _columnsSyncLogs = new HashMap<String, TableInfo.Column>(6);
        _columnsSyncLogs.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSyncLogs.put("entityType", new TableInfo.Column("entityType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSyncLogs.put("entityUuid", new TableInfo.Column("entityUuid", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSyncLogs.put("status", new TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSyncLogs.put("message", new TableInfo.Column("message", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSyncLogs.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysSyncLogs = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesSyncLogs = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoSyncLogs = new TableInfo("sync_logs", _columnsSyncLogs, _foreignKeysSyncLogs, _indicesSyncLogs);
        final TableInfo _existingSyncLogs = TableInfo.read(db, "sync_logs");
        if (!_infoSyncLogs.equals(_existingSyncLogs)) {
          return new RoomOpenHelper.ValidationResult(false, "sync_logs(hn.pollorey.vendedorforaneo.data.local.entity.SyncLogEntity).\n"
                  + " Expected:\n" + _infoSyncLogs + "\n"
                  + " Found:\n" + _existingSyncLogs);
        }
        final HashMap<String, TableInfo.Column> _columnsLoadRequests = new HashMap<String, TableInfo.Column>(22);
        _columnsLoadRequests.put("remoteId", new TableInfo.Column("remoteId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoadRequests.put("code", new TableInfo.Column("code", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoadRequests.put("mobileUuid", new TableInfo.Column("mobileUuid", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoadRequests.put("vehicleName", new TableInfo.Column("vehicleName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoadRequests.put("sellerName", new TableInfo.Column("sellerName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoadRequests.put("requestedRoute", new TableInfo.Column("requestedRoute", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoadRequests.put("requestedRouteLabel", new TableInfo.Column("requestedRouteLabel", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoadRequests.put("approvedRoute", new TableInfo.Column("approvedRoute", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoadRequests.put("approvedRouteLabel", new TableInfo.Column("approvedRouteLabel", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoadRequests.put("workModality", new TableInfo.Column("workModality", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoadRequests.put("workModalityLabel", new TableInfo.Column("workModalityLabel", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoadRequests.put("requestedDate", new TableInfo.Column("requestedDate", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoadRequests.put("observations", new TableInfo.Column("observations", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoadRequests.put("statusCode", new TableInfo.Column("statusCode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoadRequests.put("statusLabel", new TableInfo.Column("statusLabel", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoadRequests.put("managementInstructions", new TableInfo.Column("managementInstructions", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoadRequests.put("approvedByName", new TableInfo.Column("approvedByName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoadRequests.put("warehouseNotes", new TableInfo.Column("warehouseNotes", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoadRequests.put("remoteCargaId", new TableInfo.Column("remoteCargaId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoadRequests.put("linesJson", new TableInfo.Column("linesJson", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoadRequests.put("modifiedByManagement", new TableInfo.Column("modifiedByManagement", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoadRequests.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysLoadRequests = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesLoadRequests = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoLoadRequests = new TableInfo("load_requests", _columnsLoadRequests, _foreignKeysLoadRequests, _indicesLoadRequests);
        final TableInfo _existingLoadRequests = TableInfo.read(db, "load_requests");
        if (!_infoLoadRequests.equals(_existingLoadRequests)) {
          return new RoomOpenHelper.ValidationResult(false, "load_requests(hn.pollorey.vendedorforaneo.data.local.entity.LoadRequestEntity).\n"
                  + " Expected:\n" + _infoLoadRequests + "\n"
                  + " Found:\n" + _existingLoadRequests);
        }
        final HashMap<String, TableInfo.Column> _columnsManagementTasks = new HashMap<String, TableInfo.Column>(18);
        _columnsManagementTasks.put("remoteId", new TableInfo.Column("remoteId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsManagementTasks.put("code", new TableInfo.Column("code", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsManagementTasks.put("subject", new TableInfo.Column("subject", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsManagementTasks.put("description", new TableInfo.Column("description", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsManagementTasks.put("instructions", new TableInfo.Column("instructions", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsManagementTasks.put("observations", new TableInfo.Column("observations", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsManagementTasks.put("routeDestination", new TableInfo.Column("routeDestination", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsManagementTasks.put("scheduledDate", new TableInfo.Column("scheduledDate", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsManagementTasks.put("vehicleName", new TableInfo.Column("vehicleName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsManagementTasks.put("assignedByName", new TableInfo.Column("assignedByName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsManagementTasks.put("statusCode", new TableInfo.Column("statusCode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsManagementTasks.put("statusLabel", new TableInfo.Column("statusLabel", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsManagementTasks.put("sellerResult", new TableInfo.Column("sellerResult", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsManagementTasks.put("linesJson", new TableInfo.Column("linesJson", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsManagementTasks.put("pendingStatusSync", new TableInfo.Column("pendingStatusSync", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsManagementTasks.put("syncStatus", new TableInfo.Column("syncStatus", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsManagementTasks.put("syncError", new TableInfo.Column("syncError", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsManagementTasks.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysManagementTasks = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesManagementTasks = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoManagementTasks = new TableInfo("management_tasks", _columnsManagementTasks, _foreignKeysManagementTasks, _indicesManagementTasks);
        final TableInfo _existingManagementTasks = TableInfo.read(db, "management_tasks");
        if (!_infoManagementTasks.equals(_existingManagementTasks)) {
          return new RoomOpenHelper.ValidationResult(false, "management_tasks(hn.pollorey.vendedorforaneo.data.local.entity.ManagementTaskEntity).\n"
                  + " Expected:\n" + _infoManagementTasks + "\n"
                  + " Found:\n" + _existingManagementTasks);
        }
        final HashMap<String, TableInfo.Column> _columnsCxcPayments = new HashMap<String, TableInfo.Column>(17);
        _columnsCxcPayments.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCxcPayments.put("routeId", new TableInfo.Column("routeId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCxcPayments.put("customerId", new TableInfo.Column("customerId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCxcPayments.put("remoteCustomerId", new TableInfo.Column("remoteCustomerId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCxcPayments.put("customerNameSnapshot", new TableInfo.Column("customerNameSnapshot", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCxcPayments.put("clientUuid", new TableInfo.Column("clientUuid", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCxcPayments.put("amount", new TableInfo.Column("amount", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCxcPayments.put("paymentMethod", new TableInfo.Column("paymentMethod", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCxcPayments.put("paymentReference", new TableInfo.Column("paymentReference", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCxcPayments.put("bankName", new TableInfo.Column("bankName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCxcPayments.put("notes", new TableInfo.Column("notes", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCxcPayments.put("collectedAt", new TableInfo.Column("collectedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCxcPayments.put("syncStatus", new TableInfo.Column("syncStatus", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCxcPayments.put("syncError", new TableInfo.Column("syncError", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCxcPayments.put("syncedAt", new TableInfo.Column("syncedAt", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCxcPayments.put("remotePaymentId", new TableInfo.Column("remotePaymentId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCxcPayments.put("remotePaymentCode", new TableInfo.Column("remotePaymentCode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCxcPayments = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesCxcPayments = new HashSet<TableInfo.Index>(2);
        _indicesCxcPayments.add(new TableInfo.Index("index_cxc_payments_clientUuid", true, Arrays.asList("clientUuid"), Arrays.asList("ASC")));
        _indicesCxcPayments.add(new TableInfo.Index("index_cxc_payments_customerId", false, Arrays.asList("customerId"), Arrays.asList("ASC")));
        final TableInfo _infoCxcPayments = new TableInfo("cxc_payments", _columnsCxcPayments, _foreignKeysCxcPayments, _indicesCxcPayments);
        final TableInfo _existingCxcPayments = TableInfo.read(db, "cxc_payments");
        if (!_infoCxcPayments.equals(_existingCxcPayments)) {
          return new RoomOpenHelper.ValidationResult(false, "cxc_payments(hn.pollorey.vendedorforaneo.data.local.entity.CxcPaymentEntity).\n"
                  + " Expected:\n" + _infoCxcPayments + "\n"
                  + " Found:\n" + _existingCxcPayments);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "8801cf1ff270151e158391c9e23f15dc", "4e419c52aa73d90a407fbf5dc3fdf1eb");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "seller_sessions","categories","products","customers","routes","route_load_items","invoices","invoice_items","inventory_movements","printer_config","sync_logs","load_requests","management_tasks","cxc_payments");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `seller_sessions`");
      _db.execSQL("DELETE FROM `categories`");
      _db.execSQL("DELETE FROM `products`");
      _db.execSQL("DELETE FROM `customers`");
      _db.execSQL("DELETE FROM `routes`");
      _db.execSQL("DELETE FROM `route_load_items`");
      _db.execSQL("DELETE FROM `invoices`");
      _db.execSQL("DELETE FROM `invoice_items`");
      _db.execSQL("DELETE FROM `inventory_movements`");
      _db.execSQL("DELETE FROM `printer_config`");
      _db.execSQL("DELETE FROM `sync_logs`");
      _db.execSQL("DELETE FROM `load_requests`");
      _db.execSQL("DELETE FROM `management_tasks`");
      _db.execSQL("DELETE FROM `cxc_payments`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(SessionDao.class, SessionDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(CategoryDao.class, CategoryDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(ProductDao.class, ProductDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(CustomerDao.class, CustomerDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(RouteDao.class, RouteDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(InvoiceDao.class, InvoiceDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(PrinterConfigDao.class, PrinterConfigDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(SyncLogDao.class, SyncLogDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(LoadRequestDao.class, LoadRequestDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(ManagementTaskDao.class, ManagementTaskDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(CxcPaymentDao.class, CxcPaymentDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public SessionDao sessionDao() {
    if (_sessionDao != null) {
      return _sessionDao;
    } else {
      synchronized(this) {
        if(_sessionDao == null) {
          _sessionDao = new SessionDao_Impl(this);
        }
        return _sessionDao;
      }
    }
  }

  @Override
  public CategoryDao categoryDao() {
    if (_categoryDao != null) {
      return _categoryDao;
    } else {
      synchronized(this) {
        if(_categoryDao == null) {
          _categoryDao = new CategoryDao_Impl(this);
        }
        return _categoryDao;
      }
    }
  }

  @Override
  public ProductDao productDao() {
    if (_productDao != null) {
      return _productDao;
    } else {
      synchronized(this) {
        if(_productDao == null) {
          _productDao = new ProductDao_Impl(this);
        }
        return _productDao;
      }
    }
  }

  @Override
  public CustomerDao customerDao() {
    if (_customerDao != null) {
      return _customerDao;
    } else {
      synchronized(this) {
        if(_customerDao == null) {
          _customerDao = new CustomerDao_Impl(this);
        }
        return _customerDao;
      }
    }
  }

  @Override
  public RouteDao routeDao() {
    if (_routeDao != null) {
      return _routeDao;
    } else {
      synchronized(this) {
        if(_routeDao == null) {
          _routeDao = new RouteDao_Impl(this);
        }
        return _routeDao;
      }
    }
  }

  @Override
  public InvoiceDao invoiceDao() {
    if (_invoiceDao != null) {
      return _invoiceDao;
    } else {
      synchronized(this) {
        if(_invoiceDao == null) {
          _invoiceDao = new InvoiceDao_Impl(this);
        }
        return _invoiceDao;
      }
    }
  }

  @Override
  public PrinterConfigDao printerConfigDao() {
    if (_printerConfigDao != null) {
      return _printerConfigDao;
    } else {
      synchronized(this) {
        if(_printerConfigDao == null) {
          _printerConfigDao = new PrinterConfigDao_Impl(this);
        }
        return _printerConfigDao;
      }
    }
  }

  @Override
  public SyncLogDao syncLogDao() {
    if (_syncLogDao != null) {
      return _syncLogDao;
    } else {
      synchronized(this) {
        if(_syncLogDao == null) {
          _syncLogDao = new SyncLogDao_Impl(this);
        }
        return _syncLogDao;
      }
    }
  }

  @Override
  public LoadRequestDao loadRequestDao() {
    if (_loadRequestDao != null) {
      return _loadRequestDao;
    } else {
      synchronized(this) {
        if(_loadRequestDao == null) {
          _loadRequestDao = new LoadRequestDao_Impl(this);
        }
        return _loadRequestDao;
      }
    }
  }

  @Override
  public ManagementTaskDao managementTaskDao() {
    if (_managementTaskDao != null) {
      return _managementTaskDao;
    } else {
      synchronized(this) {
        if(_managementTaskDao == null) {
          _managementTaskDao = new ManagementTaskDao_Impl(this);
        }
        return _managementTaskDao;
      }
    }
  }

  @Override
  public CxcPaymentDao cxcPaymentDao() {
    if (_cxcPaymentDao != null) {
      return _cxcPaymentDao;
    } else {
      synchronized(this) {
        if(_cxcPaymentDao == null) {
          _cxcPaymentDao = new CxcPaymentDao_Impl(this);
        }
        return _cxcPaymentDao;
      }
    }
  }
}
