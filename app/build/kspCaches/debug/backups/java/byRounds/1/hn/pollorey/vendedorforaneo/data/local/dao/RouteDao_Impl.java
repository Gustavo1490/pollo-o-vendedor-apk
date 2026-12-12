package hn.pollorey.vendedorforaneo.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import hn.pollorey.vendedorforaneo.data.local.Converters;
import hn.pollorey.vendedorforaneo.data.local.entity.InventoryMovementEntity;
import hn.pollorey.vendedorforaneo.data.local.entity.RouteEntity;
import hn.pollorey.vendedorforaneo.data.local.entity.RouteLoadItemEntity;
import hn.pollorey.vendedorforaneo.domain.model.InventoryMovementType;
import hn.pollorey.vendedorforaneo.domain.model.RouteStatus;
import hn.pollorey.vendedorforaneo.domain.model.SyncStatus;
import hn.pollorey.vendedorforaneo.domain.model.UnitOfMeasure;
import java.lang.Class;
import java.lang.Exception;
import java.lang.IllegalStateException;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class RouteDao_Impl implements RouteDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<RouteEntity> __insertionAdapterOfRouteEntity;

  private final Converters __converters = new Converters();

  private final EntityInsertionAdapter<RouteLoadItemEntity> __insertionAdapterOfRouteLoadItemEntity;

  private final EntityInsertionAdapter<InventoryMovementEntity> __insertionAdapterOfInventoryMovementEntity;

  private final EntityDeletionOrUpdateAdapter<RouteEntity> __updateAdapterOfRouteEntity;

  private final EntityDeletionOrUpdateAdapter<RouteLoadItemEntity> __updateAdapterOfRouteLoadItemEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAllRoutes;

  private final SharedSQLiteStatement __preparedStmtOfUpdateRemainingQuantity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteLoadItemsByRoute;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAllLoadItems;

  private final SharedSQLiteStatement __preparedStmtOfDeleteInitialMovementsByRoute;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAllMovements;

  public RouteDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfRouteEntity = new EntityInsertionAdapter<RouteEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `routes` (`id`,`sellerName`,`vehicleId`,`workDate`,`status`,`loadConfirmedAt`,`startedAt`,`finishedAt`,`createdAt`,`remoteTransferId`,`remoteVehicleId`,`transferUuid`,`remoteStatus`,`syncStatus`,`syncError`,`syncedAt`,`authorizedRoute`,`workModality`,`departureCheckApproved`,`finishUuid`,`returnDeclaredAt`,`returnDeclarationJson`,`returnSyncStatus`,`returnSyncError`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final RouteEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getSellerName());
        statement.bindString(3, entity.getVehicleId());
        statement.bindString(4, entity.getWorkDate());
        final String _tmp = __converters.fromRouteStatus(entity.getStatus());
        statement.bindString(5, _tmp);
        if (entity.getLoadConfirmedAt() == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.getLoadConfirmedAt());
        }
        if (entity.getStartedAt() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getStartedAt());
        }
        if (entity.getFinishedAt() == null) {
          statement.bindNull(8);
        } else {
          statement.bindLong(8, entity.getFinishedAt());
        }
        statement.bindLong(9, entity.getCreatedAt());
        if (entity.getRemoteTransferId() == null) {
          statement.bindNull(10);
        } else {
          statement.bindLong(10, entity.getRemoteTransferId());
        }
        if (entity.getRemoteVehicleId() == null) {
          statement.bindNull(11);
        } else {
          statement.bindLong(11, entity.getRemoteVehicleId());
        }
        statement.bindString(12, entity.getTransferUuid());
        statement.bindString(13, entity.getRemoteStatus());
        final String _tmp_1 = __converters.fromSyncStatus(entity.getSyncStatus());
        statement.bindString(14, _tmp_1);
        statement.bindString(15, entity.getSyncError());
        if (entity.getSyncedAt() == null) {
          statement.bindNull(16);
        } else {
          statement.bindLong(16, entity.getSyncedAt());
        }
        statement.bindString(17, entity.getAuthorizedRoute());
        statement.bindString(18, entity.getWorkModality());
        final int _tmp_2 = entity.getDepartureCheckApproved() ? 1 : 0;
        statement.bindLong(19, _tmp_2);
        statement.bindString(20, entity.getFinishUuid());
        if (entity.getReturnDeclaredAt() == null) {
          statement.bindNull(21);
        } else {
          statement.bindLong(21, entity.getReturnDeclaredAt());
        }
        statement.bindString(22, entity.getReturnDeclarationJson());
        final String _tmp_3 = __converters.fromSyncStatus(entity.getReturnSyncStatus());
        statement.bindString(23, _tmp_3);
        statement.bindString(24, entity.getReturnSyncError());
      }
    };
    this.__insertionAdapterOfRouteLoadItemEntity = new EntityInsertionAdapter<RouteLoadItemEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `route_load_items` (`id`,`routeId`,`productId`,`productCodeSnapshot`,`productNameSnapshot`,`unitSnapshot`,`unitPriceSnapshot`,`loadedQuantity`,`remainingQuantity`,`remoteTransferId`,`remoteCargaLineaId`,`remoteProductId`,`categoryNameSnapshot`,`unitCodeSnapshot`,`poundsAvailable`,`receivedAt`,`lotCode`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final RouteLoadItemEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getRouteId());
        statement.bindLong(3, entity.getProductId());
        statement.bindString(4, entity.getProductCodeSnapshot());
        statement.bindString(5, entity.getProductNameSnapshot());
        final String _tmp = __converters.fromUnitOfMeasure(entity.getUnitSnapshot());
        statement.bindString(6, _tmp);
        final String _tmp_1 = __converters.fromBigDecimal(entity.getUnitPriceSnapshot());
        if (_tmp_1 == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, _tmp_1);
        }
        final String _tmp_2 = __converters.fromBigDecimal(entity.getLoadedQuantity());
        if (_tmp_2 == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, _tmp_2);
        }
        final String _tmp_3 = __converters.fromBigDecimal(entity.getRemainingQuantity());
        if (_tmp_3 == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, _tmp_3);
        }
        if (entity.getRemoteTransferId() == null) {
          statement.bindNull(10);
        } else {
          statement.bindLong(10, entity.getRemoteTransferId());
        }
        if (entity.getRemoteCargaLineaId() == null) {
          statement.bindNull(11);
        } else {
          statement.bindLong(11, entity.getRemoteCargaLineaId());
        }
        if (entity.getRemoteProductId() == null) {
          statement.bindNull(12);
        } else {
          statement.bindLong(12, entity.getRemoteProductId());
        }
        statement.bindString(13, entity.getCategoryNameSnapshot());
        statement.bindString(14, entity.getUnitCodeSnapshot());
        final String _tmp_4 = __converters.fromBigDecimal(entity.getPoundsAvailable());
        if (_tmp_4 == null) {
          statement.bindNull(15);
        } else {
          statement.bindString(15, _tmp_4);
        }
        statement.bindLong(16, entity.getReceivedAt());
        statement.bindString(17, entity.getLotCode());
      }
    };
    this.__insertionAdapterOfInventoryMovementEntity = new EntityInsertionAdapter<InventoryMovementEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `inventory_movements` (`id`,`routeId`,`productId`,`productNameSnapshot`,`unitSnapshot`,`invoiceId`,`movementType`,`quantityDelta`,`stockAfter`,`reference`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final InventoryMovementEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getRouteId());
        statement.bindLong(3, entity.getProductId());
        statement.bindString(4, entity.getProductNameSnapshot());
        final String _tmp = __converters.fromUnitOfMeasure(entity.getUnitSnapshot());
        statement.bindString(5, _tmp);
        if (entity.getInvoiceId() == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.getInvoiceId());
        }
        final String _tmp_1 = __converters.fromMovementType(entity.getMovementType());
        statement.bindString(7, _tmp_1);
        final String _tmp_2 = __converters.fromBigDecimal(entity.getQuantityDelta());
        if (_tmp_2 == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, _tmp_2);
        }
        final String _tmp_3 = __converters.fromBigDecimal(entity.getStockAfter());
        if (_tmp_3 == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, _tmp_3);
        }
        statement.bindString(10, entity.getReference());
        statement.bindLong(11, entity.getCreatedAt());
      }
    };
    this.__updateAdapterOfRouteEntity = new EntityDeletionOrUpdateAdapter<RouteEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `routes` SET `id` = ?,`sellerName` = ?,`vehicleId` = ?,`workDate` = ?,`status` = ?,`loadConfirmedAt` = ?,`startedAt` = ?,`finishedAt` = ?,`createdAt` = ?,`remoteTransferId` = ?,`remoteVehicleId` = ?,`transferUuid` = ?,`remoteStatus` = ?,`syncStatus` = ?,`syncError` = ?,`syncedAt` = ?,`authorizedRoute` = ?,`workModality` = ?,`departureCheckApproved` = ?,`finishUuid` = ?,`returnDeclaredAt` = ?,`returnDeclarationJson` = ?,`returnSyncStatus` = ?,`returnSyncError` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final RouteEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getSellerName());
        statement.bindString(3, entity.getVehicleId());
        statement.bindString(4, entity.getWorkDate());
        final String _tmp = __converters.fromRouteStatus(entity.getStatus());
        statement.bindString(5, _tmp);
        if (entity.getLoadConfirmedAt() == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.getLoadConfirmedAt());
        }
        if (entity.getStartedAt() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getStartedAt());
        }
        if (entity.getFinishedAt() == null) {
          statement.bindNull(8);
        } else {
          statement.bindLong(8, entity.getFinishedAt());
        }
        statement.bindLong(9, entity.getCreatedAt());
        if (entity.getRemoteTransferId() == null) {
          statement.bindNull(10);
        } else {
          statement.bindLong(10, entity.getRemoteTransferId());
        }
        if (entity.getRemoteVehicleId() == null) {
          statement.bindNull(11);
        } else {
          statement.bindLong(11, entity.getRemoteVehicleId());
        }
        statement.bindString(12, entity.getTransferUuid());
        statement.bindString(13, entity.getRemoteStatus());
        final String _tmp_1 = __converters.fromSyncStatus(entity.getSyncStatus());
        statement.bindString(14, _tmp_1);
        statement.bindString(15, entity.getSyncError());
        if (entity.getSyncedAt() == null) {
          statement.bindNull(16);
        } else {
          statement.bindLong(16, entity.getSyncedAt());
        }
        statement.bindString(17, entity.getAuthorizedRoute());
        statement.bindString(18, entity.getWorkModality());
        final int _tmp_2 = entity.getDepartureCheckApproved() ? 1 : 0;
        statement.bindLong(19, _tmp_2);
        statement.bindString(20, entity.getFinishUuid());
        if (entity.getReturnDeclaredAt() == null) {
          statement.bindNull(21);
        } else {
          statement.bindLong(21, entity.getReturnDeclaredAt());
        }
        statement.bindString(22, entity.getReturnDeclarationJson());
        final String _tmp_3 = __converters.fromSyncStatus(entity.getReturnSyncStatus());
        statement.bindString(23, _tmp_3);
        statement.bindString(24, entity.getReturnSyncError());
        statement.bindLong(25, entity.getId());
      }
    };
    this.__updateAdapterOfRouteLoadItemEntity = new EntityDeletionOrUpdateAdapter<RouteLoadItemEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `route_load_items` SET `id` = ?,`routeId` = ?,`productId` = ?,`productCodeSnapshot` = ?,`productNameSnapshot` = ?,`unitSnapshot` = ?,`unitPriceSnapshot` = ?,`loadedQuantity` = ?,`remainingQuantity` = ?,`remoteTransferId` = ?,`remoteCargaLineaId` = ?,`remoteProductId` = ?,`categoryNameSnapshot` = ?,`unitCodeSnapshot` = ?,`poundsAvailable` = ?,`receivedAt` = ?,`lotCode` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final RouteLoadItemEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getRouteId());
        statement.bindLong(3, entity.getProductId());
        statement.bindString(4, entity.getProductCodeSnapshot());
        statement.bindString(5, entity.getProductNameSnapshot());
        final String _tmp = __converters.fromUnitOfMeasure(entity.getUnitSnapshot());
        statement.bindString(6, _tmp);
        final String _tmp_1 = __converters.fromBigDecimal(entity.getUnitPriceSnapshot());
        if (_tmp_1 == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, _tmp_1);
        }
        final String _tmp_2 = __converters.fromBigDecimal(entity.getLoadedQuantity());
        if (_tmp_2 == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, _tmp_2);
        }
        final String _tmp_3 = __converters.fromBigDecimal(entity.getRemainingQuantity());
        if (_tmp_3 == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, _tmp_3);
        }
        if (entity.getRemoteTransferId() == null) {
          statement.bindNull(10);
        } else {
          statement.bindLong(10, entity.getRemoteTransferId());
        }
        if (entity.getRemoteCargaLineaId() == null) {
          statement.bindNull(11);
        } else {
          statement.bindLong(11, entity.getRemoteCargaLineaId());
        }
        if (entity.getRemoteProductId() == null) {
          statement.bindNull(12);
        } else {
          statement.bindLong(12, entity.getRemoteProductId());
        }
        statement.bindString(13, entity.getCategoryNameSnapshot());
        statement.bindString(14, entity.getUnitCodeSnapshot());
        final String _tmp_4 = __converters.fromBigDecimal(entity.getPoundsAvailable());
        if (_tmp_4 == null) {
          statement.bindNull(15);
        } else {
          statement.bindString(15, _tmp_4);
        }
        statement.bindLong(16, entity.getReceivedAt());
        statement.bindString(17, entity.getLotCode());
        statement.bindLong(18, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteAllRoutes = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM routes";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateRemainingQuantity = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE route_load_items SET remainingQuantity = ?, poundsAvailable = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteLoadItemsByRoute = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM route_load_items WHERE routeId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAllLoadItems = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM route_load_items";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteInitialMovementsByRoute = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM inventory_movements WHERE routeId = ? AND invoiceId IS NULL";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAllMovements = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM inventory_movements";
        return _query;
      }
    };
  }

  @Override
  public Object insertRoute(final RouteEntity route, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfRouteEntity.insertAndReturnId(route);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertLoadItems(final List<RouteLoadItemEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfRouteLoadItemEntity.insert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertMovement(final InventoryMovementEntity movement,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfInventoryMovementEntity.insertAndReturnId(movement);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertMovements(final List<InventoryMovementEntity> movements,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfInventoryMovementEntity.insert(movements);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateRoute(final RouteEntity route, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfRouteEntity.handle(route);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateLoadItem(final RouteLoadItemEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfRouteLoadItemEntity.handle(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAllRoutes(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAllRoutes.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteAllRoutes.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateRemainingQuantity(final long loadItemId, final BigDecimal newRemaining,
      final BigDecimal newPounds, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateRemainingQuantity.acquire();
        int _argIndex = 1;
        final String _tmp = __converters.fromBigDecimal(newRemaining);
        if (_tmp == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, _tmp);
        }
        _argIndex = 2;
        final String _tmp_1 = __converters.fromBigDecimal(newPounds);
        if (_tmp_1 == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, _tmp_1);
        }
        _argIndex = 3;
        _stmt.bindLong(_argIndex, loadItemId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfUpdateRemainingQuantity.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteLoadItemsByRoute(final long routeId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteLoadItemsByRoute.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, routeId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteLoadItemsByRoute.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAllLoadItems(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAllLoadItems.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteAllLoadItems.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteInitialMovementsByRoute(final long routeId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteInitialMovementsByRoute.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, routeId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteInitialMovementsByRoute.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAllMovements(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAllMovements.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteAllMovements.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<RouteEntity> observeLatestRoute() {
    final String _sql = "SELECT * FROM routes ORDER BY id DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"routes"}, new Callable<RouteEntity>() {
      @Override
      @Nullable
      public RouteEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSellerName = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerName");
          final int _cursorIndexOfVehicleId = CursorUtil.getColumnIndexOrThrow(_cursor, "vehicleId");
          final int _cursorIndexOfWorkDate = CursorUtil.getColumnIndexOrThrow(_cursor, "workDate");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfLoadConfirmedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "loadConfirmedAt");
          final int _cursorIndexOfStartedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "startedAt");
          final int _cursorIndexOfFinishedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "finishedAt");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfRemoteTransferId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteTransferId");
          final int _cursorIndexOfRemoteVehicleId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteVehicleId");
          final int _cursorIndexOfTransferUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "transferUuid");
          final int _cursorIndexOfRemoteStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteStatus");
          final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "syncStatus");
          final int _cursorIndexOfSyncError = CursorUtil.getColumnIndexOrThrow(_cursor, "syncError");
          final int _cursorIndexOfSyncedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "syncedAt");
          final int _cursorIndexOfAuthorizedRoute = CursorUtil.getColumnIndexOrThrow(_cursor, "authorizedRoute");
          final int _cursorIndexOfWorkModality = CursorUtil.getColumnIndexOrThrow(_cursor, "workModality");
          final int _cursorIndexOfDepartureCheckApproved = CursorUtil.getColumnIndexOrThrow(_cursor, "departureCheckApproved");
          final int _cursorIndexOfFinishUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "finishUuid");
          final int _cursorIndexOfReturnDeclaredAt = CursorUtil.getColumnIndexOrThrow(_cursor, "returnDeclaredAt");
          final int _cursorIndexOfReturnDeclarationJson = CursorUtil.getColumnIndexOrThrow(_cursor, "returnDeclarationJson");
          final int _cursorIndexOfReturnSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "returnSyncStatus");
          final int _cursorIndexOfReturnSyncError = CursorUtil.getColumnIndexOrThrow(_cursor, "returnSyncError");
          final RouteEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpSellerName;
            _tmpSellerName = _cursor.getString(_cursorIndexOfSellerName);
            final String _tmpVehicleId;
            _tmpVehicleId = _cursor.getString(_cursorIndexOfVehicleId);
            final String _tmpWorkDate;
            _tmpWorkDate = _cursor.getString(_cursorIndexOfWorkDate);
            final RouteStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.toRouteStatus(_tmp);
            final Long _tmpLoadConfirmedAt;
            if (_cursor.isNull(_cursorIndexOfLoadConfirmedAt)) {
              _tmpLoadConfirmedAt = null;
            } else {
              _tmpLoadConfirmedAt = _cursor.getLong(_cursorIndexOfLoadConfirmedAt);
            }
            final Long _tmpStartedAt;
            if (_cursor.isNull(_cursorIndexOfStartedAt)) {
              _tmpStartedAt = null;
            } else {
              _tmpStartedAt = _cursor.getLong(_cursorIndexOfStartedAt);
            }
            final Long _tmpFinishedAt;
            if (_cursor.isNull(_cursorIndexOfFinishedAt)) {
              _tmpFinishedAt = null;
            } else {
              _tmpFinishedAt = _cursor.getLong(_cursorIndexOfFinishedAt);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final Long _tmpRemoteTransferId;
            if (_cursor.isNull(_cursorIndexOfRemoteTransferId)) {
              _tmpRemoteTransferId = null;
            } else {
              _tmpRemoteTransferId = _cursor.getLong(_cursorIndexOfRemoteTransferId);
            }
            final Long _tmpRemoteVehicleId;
            if (_cursor.isNull(_cursorIndexOfRemoteVehicleId)) {
              _tmpRemoteVehicleId = null;
            } else {
              _tmpRemoteVehicleId = _cursor.getLong(_cursorIndexOfRemoteVehicleId);
            }
            final String _tmpTransferUuid;
            _tmpTransferUuid = _cursor.getString(_cursorIndexOfTransferUuid);
            final String _tmpRemoteStatus;
            _tmpRemoteStatus = _cursor.getString(_cursorIndexOfRemoteStatus);
            final SyncStatus _tmpSyncStatus;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfSyncStatus);
            _tmpSyncStatus = __converters.toSyncStatus(_tmp_1);
            final String _tmpSyncError;
            _tmpSyncError = _cursor.getString(_cursorIndexOfSyncError);
            final Long _tmpSyncedAt;
            if (_cursor.isNull(_cursorIndexOfSyncedAt)) {
              _tmpSyncedAt = null;
            } else {
              _tmpSyncedAt = _cursor.getLong(_cursorIndexOfSyncedAt);
            }
            final String _tmpAuthorizedRoute;
            _tmpAuthorizedRoute = _cursor.getString(_cursorIndexOfAuthorizedRoute);
            final String _tmpWorkModality;
            _tmpWorkModality = _cursor.getString(_cursorIndexOfWorkModality);
            final boolean _tmpDepartureCheckApproved;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfDepartureCheckApproved);
            _tmpDepartureCheckApproved = _tmp_2 != 0;
            final String _tmpFinishUuid;
            _tmpFinishUuid = _cursor.getString(_cursorIndexOfFinishUuid);
            final Long _tmpReturnDeclaredAt;
            if (_cursor.isNull(_cursorIndexOfReturnDeclaredAt)) {
              _tmpReturnDeclaredAt = null;
            } else {
              _tmpReturnDeclaredAt = _cursor.getLong(_cursorIndexOfReturnDeclaredAt);
            }
            final String _tmpReturnDeclarationJson;
            _tmpReturnDeclarationJson = _cursor.getString(_cursorIndexOfReturnDeclarationJson);
            final SyncStatus _tmpReturnSyncStatus;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfReturnSyncStatus);
            _tmpReturnSyncStatus = __converters.toSyncStatus(_tmp_3);
            final String _tmpReturnSyncError;
            _tmpReturnSyncError = _cursor.getString(_cursorIndexOfReturnSyncError);
            _result = new RouteEntity(_tmpId,_tmpSellerName,_tmpVehicleId,_tmpWorkDate,_tmpStatus,_tmpLoadConfirmedAt,_tmpStartedAt,_tmpFinishedAt,_tmpCreatedAt,_tmpRemoteTransferId,_tmpRemoteVehicleId,_tmpTransferUuid,_tmpRemoteStatus,_tmpSyncStatus,_tmpSyncError,_tmpSyncedAt,_tmpAuthorizedRoute,_tmpWorkModality,_tmpDepartureCheckApproved,_tmpFinishUuid,_tmpReturnDeclaredAt,_tmpReturnDeclarationJson,_tmpReturnSyncStatus,_tmpReturnSyncError);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getLatestRoute(final Continuation<? super RouteEntity> $completion) {
    final String _sql = "SELECT * FROM routes ORDER BY id DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<RouteEntity>() {
      @Override
      @Nullable
      public RouteEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSellerName = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerName");
          final int _cursorIndexOfVehicleId = CursorUtil.getColumnIndexOrThrow(_cursor, "vehicleId");
          final int _cursorIndexOfWorkDate = CursorUtil.getColumnIndexOrThrow(_cursor, "workDate");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfLoadConfirmedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "loadConfirmedAt");
          final int _cursorIndexOfStartedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "startedAt");
          final int _cursorIndexOfFinishedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "finishedAt");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfRemoteTransferId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteTransferId");
          final int _cursorIndexOfRemoteVehicleId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteVehicleId");
          final int _cursorIndexOfTransferUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "transferUuid");
          final int _cursorIndexOfRemoteStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteStatus");
          final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "syncStatus");
          final int _cursorIndexOfSyncError = CursorUtil.getColumnIndexOrThrow(_cursor, "syncError");
          final int _cursorIndexOfSyncedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "syncedAt");
          final int _cursorIndexOfAuthorizedRoute = CursorUtil.getColumnIndexOrThrow(_cursor, "authorizedRoute");
          final int _cursorIndexOfWorkModality = CursorUtil.getColumnIndexOrThrow(_cursor, "workModality");
          final int _cursorIndexOfDepartureCheckApproved = CursorUtil.getColumnIndexOrThrow(_cursor, "departureCheckApproved");
          final int _cursorIndexOfFinishUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "finishUuid");
          final int _cursorIndexOfReturnDeclaredAt = CursorUtil.getColumnIndexOrThrow(_cursor, "returnDeclaredAt");
          final int _cursorIndexOfReturnDeclarationJson = CursorUtil.getColumnIndexOrThrow(_cursor, "returnDeclarationJson");
          final int _cursorIndexOfReturnSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "returnSyncStatus");
          final int _cursorIndexOfReturnSyncError = CursorUtil.getColumnIndexOrThrow(_cursor, "returnSyncError");
          final RouteEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpSellerName;
            _tmpSellerName = _cursor.getString(_cursorIndexOfSellerName);
            final String _tmpVehicleId;
            _tmpVehicleId = _cursor.getString(_cursorIndexOfVehicleId);
            final String _tmpWorkDate;
            _tmpWorkDate = _cursor.getString(_cursorIndexOfWorkDate);
            final RouteStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.toRouteStatus(_tmp);
            final Long _tmpLoadConfirmedAt;
            if (_cursor.isNull(_cursorIndexOfLoadConfirmedAt)) {
              _tmpLoadConfirmedAt = null;
            } else {
              _tmpLoadConfirmedAt = _cursor.getLong(_cursorIndexOfLoadConfirmedAt);
            }
            final Long _tmpStartedAt;
            if (_cursor.isNull(_cursorIndexOfStartedAt)) {
              _tmpStartedAt = null;
            } else {
              _tmpStartedAt = _cursor.getLong(_cursorIndexOfStartedAt);
            }
            final Long _tmpFinishedAt;
            if (_cursor.isNull(_cursorIndexOfFinishedAt)) {
              _tmpFinishedAt = null;
            } else {
              _tmpFinishedAt = _cursor.getLong(_cursorIndexOfFinishedAt);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final Long _tmpRemoteTransferId;
            if (_cursor.isNull(_cursorIndexOfRemoteTransferId)) {
              _tmpRemoteTransferId = null;
            } else {
              _tmpRemoteTransferId = _cursor.getLong(_cursorIndexOfRemoteTransferId);
            }
            final Long _tmpRemoteVehicleId;
            if (_cursor.isNull(_cursorIndexOfRemoteVehicleId)) {
              _tmpRemoteVehicleId = null;
            } else {
              _tmpRemoteVehicleId = _cursor.getLong(_cursorIndexOfRemoteVehicleId);
            }
            final String _tmpTransferUuid;
            _tmpTransferUuid = _cursor.getString(_cursorIndexOfTransferUuid);
            final String _tmpRemoteStatus;
            _tmpRemoteStatus = _cursor.getString(_cursorIndexOfRemoteStatus);
            final SyncStatus _tmpSyncStatus;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfSyncStatus);
            _tmpSyncStatus = __converters.toSyncStatus(_tmp_1);
            final String _tmpSyncError;
            _tmpSyncError = _cursor.getString(_cursorIndexOfSyncError);
            final Long _tmpSyncedAt;
            if (_cursor.isNull(_cursorIndexOfSyncedAt)) {
              _tmpSyncedAt = null;
            } else {
              _tmpSyncedAt = _cursor.getLong(_cursorIndexOfSyncedAt);
            }
            final String _tmpAuthorizedRoute;
            _tmpAuthorizedRoute = _cursor.getString(_cursorIndexOfAuthorizedRoute);
            final String _tmpWorkModality;
            _tmpWorkModality = _cursor.getString(_cursorIndexOfWorkModality);
            final boolean _tmpDepartureCheckApproved;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfDepartureCheckApproved);
            _tmpDepartureCheckApproved = _tmp_2 != 0;
            final String _tmpFinishUuid;
            _tmpFinishUuid = _cursor.getString(_cursorIndexOfFinishUuid);
            final Long _tmpReturnDeclaredAt;
            if (_cursor.isNull(_cursorIndexOfReturnDeclaredAt)) {
              _tmpReturnDeclaredAt = null;
            } else {
              _tmpReturnDeclaredAt = _cursor.getLong(_cursorIndexOfReturnDeclaredAt);
            }
            final String _tmpReturnDeclarationJson;
            _tmpReturnDeclarationJson = _cursor.getString(_cursorIndexOfReturnDeclarationJson);
            final SyncStatus _tmpReturnSyncStatus;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfReturnSyncStatus);
            _tmpReturnSyncStatus = __converters.toSyncStatus(_tmp_3);
            final String _tmpReturnSyncError;
            _tmpReturnSyncError = _cursor.getString(_cursorIndexOfReturnSyncError);
            _result = new RouteEntity(_tmpId,_tmpSellerName,_tmpVehicleId,_tmpWorkDate,_tmpStatus,_tmpLoadConfirmedAt,_tmpStartedAt,_tmpFinishedAt,_tmpCreatedAt,_tmpRemoteTransferId,_tmpRemoteVehicleId,_tmpTransferUuid,_tmpRemoteStatus,_tmpSyncStatus,_tmpSyncError,_tmpSyncedAt,_tmpAuthorizedRoute,_tmpWorkModality,_tmpDepartureCheckApproved,_tmpFinishUuid,_tmpReturnDeclaredAt,_tmpReturnDeclarationJson,_tmpReturnSyncStatus,_tmpReturnSyncError);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getById(final long id, final Continuation<? super RouteEntity> $completion) {
    final String _sql = "SELECT * FROM routes WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<RouteEntity>() {
      @Override
      @Nullable
      public RouteEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSellerName = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerName");
          final int _cursorIndexOfVehicleId = CursorUtil.getColumnIndexOrThrow(_cursor, "vehicleId");
          final int _cursorIndexOfWorkDate = CursorUtil.getColumnIndexOrThrow(_cursor, "workDate");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfLoadConfirmedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "loadConfirmedAt");
          final int _cursorIndexOfStartedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "startedAt");
          final int _cursorIndexOfFinishedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "finishedAt");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfRemoteTransferId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteTransferId");
          final int _cursorIndexOfRemoteVehicleId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteVehicleId");
          final int _cursorIndexOfTransferUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "transferUuid");
          final int _cursorIndexOfRemoteStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteStatus");
          final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "syncStatus");
          final int _cursorIndexOfSyncError = CursorUtil.getColumnIndexOrThrow(_cursor, "syncError");
          final int _cursorIndexOfSyncedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "syncedAt");
          final int _cursorIndexOfAuthorizedRoute = CursorUtil.getColumnIndexOrThrow(_cursor, "authorizedRoute");
          final int _cursorIndexOfWorkModality = CursorUtil.getColumnIndexOrThrow(_cursor, "workModality");
          final int _cursorIndexOfDepartureCheckApproved = CursorUtil.getColumnIndexOrThrow(_cursor, "departureCheckApproved");
          final int _cursorIndexOfFinishUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "finishUuid");
          final int _cursorIndexOfReturnDeclaredAt = CursorUtil.getColumnIndexOrThrow(_cursor, "returnDeclaredAt");
          final int _cursorIndexOfReturnDeclarationJson = CursorUtil.getColumnIndexOrThrow(_cursor, "returnDeclarationJson");
          final int _cursorIndexOfReturnSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "returnSyncStatus");
          final int _cursorIndexOfReturnSyncError = CursorUtil.getColumnIndexOrThrow(_cursor, "returnSyncError");
          final RouteEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpSellerName;
            _tmpSellerName = _cursor.getString(_cursorIndexOfSellerName);
            final String _tmpVehicleId;
            _tmpVehicleId = _cursor.getString(_cursorIndexOfVehicleId);
            final String _tmpWorkDate;
            _tmpWorkDate = _cursor.getString(_cursorIndexOfWorkDate);
            final RouteStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.toRouteStatus(_tmp);
            final Long _tmpLoadConfirmedAt;
            if (_cursor.isNull(_cursorIndexOfLoadConfirmedAt)) {
              _tmpLoadConfirmedAt = null;
            } else {
              _tmpLoadConfirmedAt = _cursor.getLong(_cursorIndexOfLoadConfirmedAt);
            }
            final Long _tmpStartedAt;
            if (_cursor.isNull(_cursorIndexOfStartedAt)) {
              _tmpStartedAt = null;
            } else {
              _tmpStartedAt = _cursor.getLong(_cursorIndexOfStartedAt);
            }
            final Long _tmpFinishedAt;
            if (_cursor.isNull(_cursorIndexOfFinishedAt)) {
              _tmpFinishedAt = null;
            } else {
              _tmpFinishedAt = _cursor.getLong(_cursorIndexOfFinishedAt);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final Long _tmpRemoteTransferId;
            if (_cursor.isNull(_cursorIndexOfRemoteTransferId)) {
              _tmpRemoteTransferId = null;
            } else {
              _tmpRemoteTransferId = _cursor.getLong(_cursorIndexOfRemoteTransferId);
            }
            final Long _tmpRemoteVehicleId;
            if (_cursor.isNull(_cursorIndexOfRemoteVehicleId)) {
              _tmpRemoteVehicleId = null;
            } else {
              _tmpRemoteVehicleId = _cursor.getLong(_cursorIndexOfRemoteVehicleId);
            }
            final String _tmpTransferUuid;
            _tmpTransferUuid = _cursor.getString(_cursorIndexOfTransferUuid);
            final String _tmpRemoteStatus;
            _tmpRemoteStatus = _cursor.getString(_cursorIndexOfRemoteStatus);
            final SyncStatus _tmpSyncStatus;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfSyncStatus);
            _tmpSyncStatus = __converters.toSyncStatus(_tmp_1);
            final String _tmpSyncError;
            _tmpSyncError = _cursor.getString(_cursorIndexOfSyncError);
            final Long _tmpSyncedAt;
            if (_cursor.isNull(_cursorIndexOfSyncedAt)) {
              _tmpSyncedAt = null;
            } else {
              _tmpSyncedAt = _cursor.getLong(_cursorIndexOfSyncedAt);
            }
            final String _tmpAuthorizedRoute;
            _tmpAuthorizedRoute = _cursor.getString(_cursorIndexOfAuthorizedRoute);
            final String _tmpWorkModality;
            _tmpWorkModality = _cursor.getString(_cursorIndexOfWorkModality);
            final boolean _tmpDepartureCheckApproved;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfDepartureCheckApproved);
            _tmpDepartureCheckApproved = _tmp_2 != 0;
            final String _tmpFinishUuid;
            _tmpFinishUuid = _cursor.getString(_cursorIndexOfFinishUuid);
            final Long _tmpReturnDeclaredAt;
            if (_cursor.isNull(_cursorIndexOfReturnDeclaredAt)) {
              _tmpReturnDeclaredAt = null;
            } else {
              _tmpReturnDeclaredAt = _cursor.getLong(_cursorIndexOfReturnDeclaredAt);
            }
            final String _tmpReturnDeclarationJson;
            _tmpReturnDeclarationJson = _cursor.getString(_cursorIndexOfReturnDeclarationJson);
            final SyncStatus _tmpReturnSyncStatus;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfReturnSyncStatus);
            _tmpReturnSyncStatus = __converters.toSyncStatus(_tmp_3);
            final String _tmpReturnSyncError;
            _tmpReturnSyncError = _cursor.getString(_cursorIndexOfReturnSyncError);
            _result = new RouteEntity(_tmpId,_tmpSellerName,_tmpVehicleId,_tmpWorkDate,_tmpStatus,_tmpLoadConfirmedAt,_tmpStartedAt,_tmpFinishedAt,_tmpCreatedAt,_tmpRemoteTransferId,_tmpRemoteVehicleId,_tmpTransferUuid,_tmpRemoteStatus,_tmpSyncStatus,_tmpSyncError,_tmpSyncedAt,_tmpAuthorizedRoute,_tmpWorkModality,_tmpDepartureCheckApproved,_tmpFinishUuid,_tmpReturnDeclaredAt,_tmpReturnDeclarationJson,_tmpReturnSyncStatus,_tmpReturnSyncError);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getByRemoteTransferId(final long transferId,
      final Continuation<? super RouteEntity> $completion) {
    final String _sql = "SELECT * FROM routes WHERE remoteTransferId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, transferId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<RouteEntity>() {
      @Override
      @Nullable
      public RouteEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSellerName = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerName");
          final int _cursorIndexOfVehicleId = CursorUtil.getColumnIndexOrThrow(_cursor, "vehicleId");
          final int _cursorIndexOfWorkDate = CursorUtil.getColumnIndexOrThrow(_cursor, "workDate");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfLoadConfirmedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "loadConfirmedAt");
          final int _cursorIndexOfStartedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "startedAt");
          final int _cursorIndexOfFinishedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "finishedAt");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfRemoteTransferId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteTransferId");
          final int _cursorIndexOfRemoteVehicleId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteVehicleId");
          final int _cursorIndexOfTransferUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "transferUuid");
          final int _cursorIndexOfRemoteStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteStatus");
          final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "syncStatus");
          final int _cursorIndexOfSyncError = CursorUtil.getColumnIndexOrThrow(_cursor, "syncError");
          final int _cursorIndexOfSyncedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "syncedAt");
          final int _cursorIndexOfAuthorizedRoute = CursorUtil.getColumnIndexOrThrow(_cursor, "authorizedRoute");
          final int _cursorIndexOfWorkModality = CursorUtil.getColumnIndexOrThrow(_cursor, "workModality");
          final int _cursorIndexOfDepartureCheckApproved = CursorUtil.getColumnIndexOrThrow(_cursor, "departureCheckApproved");
          final int _cursorIndexOfFinishUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "finishUuid");
          final int _cursorIndexOfReturnDeclaredAt = CursorUtil.getColumnIndexOrThrow(_cursor, "returnDeclaredAt");
          final int _cursorIndexOfReturnDeclarationJson = CursorUtil.getColumnIndexOrThrow(_cursor, "returnDeclarationJson");
          final int _cursorIndexOfReturnSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "returnSyncStatus");
          final int _cursorIndexOfReturnSyncError = CursorUtil.getColumnIndexOrThrow(_cursor, "returnSyncError");
          final RouteEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpSellerName;
            _tmpSellerName = _cursor.getString(_cursorIndexOfSellerName);
            final String _tmpVehicleId;
            _tmpVehicleId = _cursor.getString(_cursorIndexOfVehicleId);
            final String _tmpWorkDate;
            _tmpWorkDate = _cursor.getString(_cursorIndexOfWorkDate);
            final RouteStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.toRouteStatus(_tmp);
            final Long _tmpLoadConfirmedAt;
            if (_cursor.isNull(_cursorIndexOfLoadConfirmedAt)) {
              _tmpLoadConfirmedAt = null;
            } else {
              _tmpLoadConfirmedAt = _cursor.getLong(_cursorIndexOfLoadConfirmedAt);
            }
            final Long _tmpStartedAt;
            if (_cursor.isNull(_cursorIndexOfStartedAt)) {
              _tmpStartedAt = null;
            } else {
              _tmpStartedAt = _cursor.getLong(_cursorIndexOfStartedAt);
            }
            final Long _tmpFinishedAt;
            if (_cursor.isNull(_cursorIndexOfFinishedAt)) {
              _tmpFinishedAt = null;
            } else {
              _tmpFinishedAt = _cursor.getLong(_cursorIndexOfFinishedAt);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final Long _tmpRemoteTransferId;
            if (_cursor.isNull(_cursorIndexOfRemoteTransferId)) {
              _tmpRemoteTransferId = null;
            } else {
              _tmpRemoteTransferId = _cursor.getLong(_cursorIndexOfRemoteTransferId);
            }
            final Long _tmpRemoteVehicleId;
            if (_cursor.isNull(_cursorIndexOfRemoteVehicleId)) {
              _tmpRemoteVehicleId = null;
            } else {
              _tmpRemoteVehicleId = _cursor.getLong(_cursorIndexOfRemoteVehicleId);
            }
            final String _tmpTransferUuid;
            _tmpTransferUuid = _cursor.getString(_cursorIndexOfTransferUuid);
            final String _tmpRemoteStatus;
            _tmpRemoteStatus = _cursor.getString(_cursorIndexOfRemoteStatus);
            final SyncStatus _tmpSyncStatus;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfSyncStatus);
            _tmpSyncStatus = __converters.toSyncStatus(_tmp_1);
            final String _tmpSyncError;
            _tmpSyncError = _cursor.getString(_cursorIndexOfSyncError);
            final Long _tmpSyncedAt;
            if (_cursor.isNull(_cursorIndexOfSyncedAt)) {
              _tmpSyncedAt = null;
            } else {
              _tmpSyncedAt = _cursor.getLong(_cursorIndexOfSyncedAt);
            }
            final String _tmpAuthorizedRoute;
            _tmpAuthorizedRoute = _cursor.getString(_cursorIndexOfAuthorizedRoute);
            final String _tmpWorkModality;
            _tmpWorkModality = _cursor.getString(_cursorIndexOfWorkModality);
            final boolean _tmpDepartureCheckApproved;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfDepartureCheckApproved);
            _tmpDepartureCheckApproved = _tmp_2 != 0;
            final String _tmpFinishUuid;
            _tmpFinishUuid = _cursor.getString(_cursorIndexOfFinishUuid);
            final Long _tmpReturnDeclaredAt;
            if (_cursor.isNull(_cursorIndexOfReturnDeclaredAt)) {
              _tmpReturnDeclaredAt = null;
            } else {
              _tmpReturnDeclaredAt = _cursor.getLong(_cursorIndexOfReturnDeclaredAt);
            }
            final String _tmpReturnDeclarationJson;
            _tmpReturnDeclarationJson = _cursor.getString(_cursorIndexOfReturnDeclarationJson);
            final SyncStatus _tmpReturnSyncStatus;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfReturnSyncStatus);
            _tmpReturnSyncStatus = __converters.toSyncStatus(_tmp_3);
            final String _tmpReturnSyncError;
            _tmpReturnSyncError = _cursor.getString(_cursorIndexOfReturnSyncError);
            _result = new RouteEntity(_tmpId,_tmpSellerName,_tmpVehicleId,_tmpWorkDate,_tmpStatus,_tmpLoadConfirmedAt,_tmpStartedAt,_tmpFinishedAt,_tmpCreatedAt,_tmpRemoteTransferId,_tmpRemoteVehicleId,_tmpTransferUuid,_tmpRemoteStatus,_tmpSyncStatus,_tmpSyncError,_tmpSyncedAt,_tmpAuthorizedRoute,_tmpWorkModality,_tmpDepartureCheckApproved,_tmpFinishUuid,_tmpReturnDeclaredAt,_tmpReturnDeclarationJson,_tmpReturnSyncStatus,_tmpReturnSyncError);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<RouteEntity>> observeAllRoutes() {
    final String _sql = "SELECT * FROM routes ORDER BY id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"routes"}, new Callable<List<RouteEntity>>() {
      @Override
      @NonNull
      public List<RouteEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSellerName = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerName");
          final int _cursorIndexOfVehicleId = CursorUtil.getColumnIndexOrThrow(_cursor, "vehicleId");
          final int _cursorIndexOfWorkDate = CursorUtil.getColumnIndexOrThrow(_cursor, "workDate");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfLoadConfirmedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "loadConfirmedAt");
          final int _cursorIndexOfStartedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "startedAt");
          final int _cursorIndexOfFinishedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "finishedAt");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfRemoteTransferId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteTransferId");
          final int _cursorIndexOfRemoteVehicleId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteVehicleId");
          final int _cursorIndexOfTransferUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "transferUuid");
          final int _cursorIndexOfRemoteStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteStatus");
          final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "syncStatus");
          final int _cursorIndexOfSyncError = CursorUtil.getColumnIndexOrThrow(_cursor, "syncError");
          final int _cursorIndexOfSyncedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "syncedAt");
          final int _cursorIndexOfAuthorizedRoute = CursorUtil.getColumnIndexOrThrow(_cursor, "authorizedRoute");
          final int _cursorIndexOfWorkModality = CursorUtil.getColumnIndexOrThrow(_cursor, "workModality");
          final int _cursorIndexOfDepartureCheckApproved = CursorUtil.getColumnIndexOrThrow(_cursor, "departureCheckApproved");
          final int _cursorIndexOfFinishUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "finishUuid");
          final int _cursorIndexOfReturnDeclaredAt = CursorUtil.getColumnIndexOrThrow(_cursor, "returnDeclaredAt");
          final int _cursorIndexOfReturnDeclarationJson = CursorUtil.getColumnIndexOrThrow(_cursor, "returnDeclarationJson");
          final int _cursorIndexOfReturnSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "returnSyncStatus");
          final int _cursorIndexOfReturnSyncError = CursorUtil.getColumnIndexOrThrow(_cursor, "returnSyncError");
          final List<RouteEntity> _result = new ArrayList<RouteEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final RouteEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpSellerName;
            _tmpSellerName = _cursor.getString(_cursorIndexOfSellerName);
            final String _tmpVehicleId;
            _tmpVehicleId = _cursor.getString(_cursorIndexOfVehicleId);
            final String _tmpWorkDate;
            _tmpWorkDate = _cursor.getString(_cursorIndexOfWorkDate);
            final RouteStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.toRouteStatus(_tmp);
            final Long _tmpLoadConfirmedAt;
            if (_cursor.isNull(_cursorIndexOfLoadConfirmedAt)) {
              _tmpLoadConfirmedAt = null;
            } else {
              _tmpLoadConfirmedAt = _cursor.getLong(_cursorIndexOfLoadConfirmedAt);
            }
            final Long _tmpStartedAt;
            if (_cursor.isNull(_cursorIndexOfStartedAt)) {
              _tmpStartedAt = null;
            } else {
              _tmpStartedAt = _cursor.getLong(_cursorIndexOfStartedAt);
            }
            final Long _tmpFinishedAt;
            if (_cursor.isNull(_cursorIndexOfFinishedAt)) {
              _tmpFinishedAt = null;
            } else {
              _tmpFinishedAt = _cursor.getLong(_cursorIndexOfFinishedAt);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final Long _tmpRemoteTransferId;
            if (_cursor.isNull(_cursorIndexOfRemoteTransferId)) {
              _tmpRemoteTransferId = null;
            } else {
              _tmpRemoteTransferId = _cursor.getLong(_cursorIndexOfRemoteTransferId);
            }
            final Long _tmpRemoteVehicleId;
            if (_cursor.isNull(_cursorIndexOfRemoteVehicleId)) {
              _tmpRemoteVehicleId = null;
            } else {
              _tmpRemoteVehicleId = _cursor.getLong(_cursorIndexOfRemoteVehicleId);
            }
            final String _tmpTransferUuid;
            _tmpTransferUuid = _cursor.getString(_cursorIndexOfTransferUuid);
            final String _tmpRemoteStatus;
            _tmpRemoteStatus = _cursor.getString(_cursorIndexOfRemoteStatus);
            final SyncStatus _tmpSyncStatus;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfSyncStatus);
            _tmpSyncStatus = __converters.toSyncStatus(_tmp_1);
            final String _tmpSyncError;
            _tmpSyncError = _cursor.getString(_cursorIndexOfSyncError);
            final Long _tmpSyncedAt;
            if (_cursor.isNull(_cursorIndexOfSyncedAt)) {
              _tmpSyncedAt = null;
            } else {
              _tmpSyncedAt = _cursor.getLong(_cursorIndexOfSyncedAt);
            }
            final String _tmpAuthorizedRoute;
            _tmpAuthorizedRoute = _cursor.getString(_cursorIndexOfAuthorizedRoute);
            final String _tmpWorkModality;
            _tmpWorkModality = _cursor.getString(_cursorIndexOfWorkModality);
            final boolean _tmpDepartureCheckApproved;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfDepartureCheckApproved);
            _tmpDepartureCheckApproved = _tmp_2 != 0;
            final String _tmpFinishUuid;
            _tmpFinishUuid = _cursor.getString(_cursorIndexOfFinishUuid);
            final Long _tmpReturnDeclaredAt;
            if (_cursor.isNull(_cursorIndexOfReturnDeclaredAt)) {
              _tmpReturnDeclaredAt = null;
            } else {
              _tmpReturnDeclaredAt = _cursor.getLong(_cursorIndexOfReturnDeclaredAt);
            }
            final String _tmpReturnDeclarationJson;
            _tmpReturnDeclarationJson = _cursor.getString(_cursorIndexOfReturnDeclarationJson);
            final SyncStatus _tmpReturnSyncStatus;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfReturnSyncStatus);
            _tmpReturnSyncStatus = __converters.toSyncStatus(_tmp_3);
            final String _tmpReturnSyncError;
            _tmpReturnSyncError = _cursor.getString(_cursorIndexOfReturnSyncError);
            _item = new RouteEntity(_tmpId,_tmpSellerName,_tmpVehicleId,_tmpWorkDate,_tmpStatus,_tmpLoadConfirmedAt,_tmpStartedAt,_tmpFinishedAt,_tmpCreatedAt,_tmpRemoteTransferId,_tmpRemoteVehicleId,_tmpTransferUuid,_tmpRemoteStatus,_tmpSyncStatus,_tmpSyncError,_tmpSyncedAt,_tmpAuthorizedRoute,_tmpWorkModality,_tmpDepartureCheckApproved,_tmpFinishUuid,_tmpReturnDeclaredAt,_tmpReturnDeclarationJson,_tmpReturnSyncStatus,_tmpReturnSyncError);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getRoutesWithPendingFinish(
      final Continuation<? super List<RouteEntity>> $completion) {
    final String _sql = "SELECT * FROM routes WHERE returnSyncStatus IN ('PENDING', 'ERROR') AND finishUuid != '' ORDER BY id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<RouteEntity>>() {
      @Override
      @NonNull
      public List<RouteEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSellerName = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerName");
          final int _cursorIndexOfVehicleId = CursorUtil.getColumnIndexOrThrow(_cursor, "vehicleId");
          final int _cursorIndexOfWorkDate = CursorUtil.getColumnIndexOrThrow(_cursor, "workDate");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfLoadConfirmedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "loadConfirmedAt");
          final int _cursorIndexOfStartedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "startedAt");
          final int _cursorIndexOfFinishedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "finishedAt");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfRemoteTransferId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteTransferId");
          final int _cursorIndexOfRemoteVehicleId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteVehicleId");
          final int _cursorIndexOfTransferUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "transferUuid");
          final int _cursorIndexOfRemoteStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteStatus");
          final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "syncStatus");
          final int _cursorIndexOfSyncError = CursorUtil.getColumnIndexOrThrow(_cursor, "syncError");
          final int _cursorIndexOfSyncedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "syncedAt");
          final int _cursorIndexOfAuthorizedRoute = CursorUtil.getColumnIndexOrThrow(_cursor, "authorizedRoute");
          final int _cursorIndexOfWorkModality = CursorUtil.getColumnIndexOrThrow(_cursor, "workModality");
          final int _cursorIndexOfDepartureCheckApproved = CursorUtil.getColumnIndexOrThrow(_cursor, "departureCheckApproved");
          final int _cursorIndexOfFinishUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "finishUuid");
          final int _cursorIndexOfReturnDeclaredAt = CursorUtil.getColumnIndexOrThrow(_cursor, "returnDeclaredAt");
          final int _cursorIndexOfReturnDeclarationJson = CursorUtil.getColumnIndexOrThrow(_cursor, "returnDeclarationJson");
          final int _cursorIndexOfReturnSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "returnSyncStatus");
          final int _cursorIndexOfReturnSyncError = CursorUtil.getColumnIndexOrThrow(_cursor, "returnSyncError");
          final List<RouteEntity> _result = new ArrayList<RouteEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final RouteEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpSellerName;
            _tmpSellerName = _cursor.getString(_cursorIndexOfSellerName);
            final String _tmpVehicleId;
            _tmpVehicleId = _cursor.getString(_cursorIndexOfVehicleId);
            final String _tmpWorkDate;
            _tmpWorkDate = _cursor.getString(_cursorIndexOfWorkDate);
            final RouteStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.toRouteStatus(_tmp);
            final Long _tmpLoadConfirmedAt;
            if (_cursor.isNull(_cursorIndexOfLoadConfirmedAt)) {
              _tmpLoadConfirmedAt = null;
            } else {
              _tmpLoadConfirmedAt = _cursor.getLong(_cursorIndexOfLoadConfirmedAt);
            }
            final Long _tmpStartedAt;
            if (_cursor.isNull(_cursorIndexOfStartedAt)) {
              _tmpStartedAt = null;
            } else {
              _tmpStartedAt = _cursor.getLong(_cursorIndexOfStartedAt);
            }
            final Long _tmpFinishedAt;
            if (_cursor.isNull(_cursorIndexOfFinishedAt)) {
              _tmpFinishedAt = null;
            } else {
              _tmpFinishedAt = _cursor.getLong(_cursorIndexOfFinishedAt);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final Long _tmpRemoteTransferId;
            if (_cursor.isNull(_cursorIndexOfRemoteTransferId)) {
              _tmpRemoteTransferId = null;
            } else {
              _tmpRemoteTransferId = _cursor.getLong(_cursorIndexOfRemoteTransferId);
            }
            final Long _tmpRemoteVehicleId;
            if (_cursor.isNull(_cursorIndexOfRemoteVehicleId)) {
              _tmpRemoteVehicleId = null;
            } else {
              _tmpRemoteVehicleId = _cursor.getLong(_cursorIndexOfRemoteVehicleId);
            }
            final String _tmpTransferUuid;
            _tmpTransferUuid = _cursor.getString(_cursorIndexOfTransferUuid);
            final String _tmpRemoteStatus;
            _tmpRemoteStatus = _cursor.getString(_cursorIndexOfRemoteStatus);
            final SyncStatus _tmpSyncStatus;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfSyncStatus);
            _tmpSyncStatus = __converters.toSyncStatus(_tmp_1);
            final String _tmpSyncError;
            _tmpSyncError = _cursor.getString(_cursorIndexOfSyncError);
            final Long _tmpSyncedAt;
            if (_cursor.isNull(_cursorIndexOfSyncedAt)) {
              _tmpSyncedAt = null;
            } else {
              _tmpSyncedAt = _cursor.getLong(_cursorIndexOfSyncedAt);
            }
            final String _tmpAuthorizedRoute;
            _tmpAuthorizedRoute = _cursor.getString(_cursorIndexOfAuthorizedRoute);
            final String _tmpWorkModality;
            _tmpWorkModality = _cursor.getString(_cursorIndexOfWorkModality);
            final boolean _tmpDepartureCheckApproved;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfDepartureCheckApproved);
            _tmpDepartureCheckApproved = _tmp_2 != 0;
            final String _tmpFinishUuid;
            _tmpFinishUuid = _cursor.getString(_cursorIndexOfFinishUuid);
            final Long _tmpReturnDeclaredAt;
            if (_cursor.isNull(_cursorIndexOfReturnDeclaredAt)) {
              _tmpReturnDeclaredAt = null;
            } else {
              _tmpReturnDeclaredAt = _cursor.getLong(_cursorIndexOfReturnDeclaredAt);
            }
            final String _tmpReturnDeclarationJson;
            _tmpReturnDeclarationJson = _cursor.getString(_cursorIndexOfReturnDeclarationJson);
            final SyncStatus _tmpReturnSyncStatus;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfReturnSyncStatus);
            _tmpReturnSyncStatus = __converters.toSyncStatus(_tmp_3);
            final String _tmpReturnSyncError;
            _tmpReturnSyncError = _cursor.getString(_cursorIndexOfReturnSyncError);
            _item = new RouteEntity(_tmpId,_tmpSellerName,_tmpVehicleId,_tmpWorkDate,_tmpStatus,_tmpLoadConfirmedAt,_tmpStartedAt,_tmpFinishedAt,_tmpCreatedAt,_tmpRemoteTransferId,_tmpRemoteVehicleId,_tmpTransferUuid,_tmpRemoteStatus,_tmpSyncStatus,_tmpSyncError,_tmpSyncedAt,_tmpAuthorizedRoute,_tmpWorkModality,_tmpDepartureCheckApproved,_tmpFinishUuid,_tmpReturnDeclaredAt,_tmpReturnDeclarationJson,_tmpReturnSyncStatus,_tmpReturnSyncError);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<Integer> observePendingFinishCount() {
    final String _sql = "SELECT COUNT(*) FROM routes WHERE returnSyncStatus IN ('PENDING', 'ERROR') AND finishUuid != ''";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"routes"}, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<RouteLoadItemEntity>> observeLoadItems(final long routeId) {
    final String _sql = "SELECT * FROM route_load_items WHERE routeId = ? ORDER BY productNameSnapshot ASC, id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, routeId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"route_load_items"}, new Callable<List<RouteLoadItemEntity>>() {
      @Override
      @NonNull
      public List<RouteLoadItemEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRouteId = CursorUtil.getColumnIndexOrThrow(_cursor, "routeId");
          final int _cursorIndexOfProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "productId");
          final int _cursorIndexOfProductCodeSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "productCodeSnapshot");
          final int _cursorIndexOfProductNameSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "productNameSnapshot");
          final int _cursorIndexOfUnitSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "unitSnapshot");
          final int _cursorIndexOfUnitPriceSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "unitPriceSnapshot");
          final int _cursorIndexOfLoadedQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "loadedQuantity");
          final int _cursorIndexOfRemainingQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "remainingQuantity");
          final int _cursorIndexOfRemoteTransferId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteTransferId");
          final int _cursorIndexOfRemoteCargaLineaId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteCargaLineaId");
          final int _cursorIndexOfRemoteProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteProductId");
          final int _cursorIndexOfCategoryNameSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryNameSnapshot");
          final int _cursorIndexOfUnitCodeSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "unitCodeSnapshot");
          final int _cursorIndexOfPoundsAvailable = CursorUtil.getColumnIndexOrThrow(_cursor, "poundsAvailable");
          final int _cursorIndexOfReceivedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "receivedAt");
          final int _cursorIndexOfLotCode = CursorUtil.getColumnIndexOrThrow(_cursor, "lotCode");
          final List<RouteLoadItemEntity> _result = new ArrayList<RouteLoadItemEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final RouteLoadItemEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpRouteId;
            _tmpRouteId = _cursor.getLong(_cursorIndexOfRouteId);
            final long _tmpProductId;
            _tmpProductId = _cursor.getLong(_cursorIndexOfProductId);
            final String _tmpProductCodeSnapshot;
            _tmpProductCodeSnapshot = _cursor.getString(_cursorIndexOfProductCodeSnapshot);
            final String _tmpProductNameSnapshot;
            _tmpProductNameSnapshot = _cursor.getString(_cursorIndexOfProductNameSnapshot);
            final UnitOfMeasure _tmpUnitSnapshot;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfUnitSnapshot);
            _tmpUnitSnapshot = __converters.toUnitOfMeasure(_tmp);
            final BigDecimal _tmpUnitPriceSnapshot;
            final String _tmp_1;
            if (_cursor.isNull(_cursorIndexOfUnitPriceSnapshot)) {
              _tmp_1 = null;
            } else {
              _tmp_1 = _cursor.getString(_cursorIndexOfUnitPriceSnapshot);
            }
            final BigDecimal _tmp_2 = __converters.toBigDecimal(_tmp_1);
            if (_tmp_2 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpUnitPriceSnapshot = _tmp_2;
            }
            final BigDecimal _tmpLoadedQuantity;
            final String _tmp_3;
            if (_cursor.isNull(_cursorIndexOfLoadedQuantity)) {
              _tmp_3 = null;
            } else {
              _tmp_3 = _cursor.getString(_cursorIndexOfLoadedQuantity);
            }
            final BigDecimal _tmp_4 = __converters.toBigDecimal(_tmp_3);
            if (_tmp_4 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpLoadedQuantity = _tmp_4;
            }
            final BigDecimal _tmpRemainingQuantity;
            final String _tmp_5;
            if (_cursor.isNull(_cursorIndexOfRemainingQuantity)) {
              _tmp_5 = null;
            } else {
              _tmp_5 = _cursor.getString(_cursorIndexOfRemainingQuantity);
            }
            final BigDecimal _tmp_6 = __converters.toBigDecimal(_tmp_5);
            if (_tmp_6 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpRemainingQuantity = _tmp_6;
            }
            final Long _tmpRemoteTransferId;
            if (_cursor.isNull(_cursorIndexOfRemoteTransferId)) {
              _tmpRemoteTransferId = null;
            } else {
              _tmpRemoteTransferId = _cursor.getLong(_cursorIndexOfRemoteTransferId);
            }
            final Long _tmpRemoteCargaLineaId;
            if (_cursor.isNull(_cursorIndexOfRemoteCargaLineaId)) {
              _tmpRemoteCargaLineaId = null;
            } else {
              _tmpRemoteCargaLineaId = _cursor.getLong(_cursorIndexOfRemoteCargaLineaId);
            }
            final Long _tmpRemoteProductId;
            if (_cursor.isNull(_cursorIndexOfRemoteProductId)) {
              _tmpRemoteProductId = null;
            } else {
              _tmpRemoteProductId = _cursor.getLong(_cursorIndexOfRemoteProductId);
            }
            final String _tmpCategoryNameSnapshot;
            _tmpCategoryNameSnapshot = _cursor.getString(_cursorIndexOfCategoryNameSnapshot);
            final String _tmpUnitCodeSnapshot;
            _tmpUnitCodeSnapshot = _cursor.getString(_cursorIndexOfUnitCodeSnapshot);
            final BigDecimal _tmpPoundsAvailable;
            final String _tmp_7;
            if (_cursor.isNull(_cursorIndexOfPoundsAvailable)) {
              _tmp_7 = null;
            } else {
              _tmp_7 = _cursor.getString(_cursorIndexOfPoundsAvailable);
            }
            final BigDecimal _tmp_8 = __converters.toBigDecimal(_tmp_7);
            if (_tmp_8 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpPoundsAvailable = _tmp_8;
            }
            final long _tmpReceivedAt;
            _tmpReceivedAt = _cursor.getLong(_cursorIndexOfReceivedAt);
            final String _tmpLotCode;
            _tmpLotCode = _cursor.getString(_cursorIndexOfLotCode);
            _item = new RouteLoadItemEntity(_tmpId,_tmpRouteId,_tmpProductId,_tmpProductCodeSnapshot,_tmpProductNameSnapshot,_tmpUnitSnapshot,_tmpUnitPriceSnapshot,_tmpLoadedQuantity,_tmpRemainingQuantity,_tmpRemoteTransferId,_tmpRemoteCargaLineaId,_tmpRemoteProductId,_tmpCategoryNameSnapshot,_tmpUnitCodeSnapshot,_tmpPoundsAvailable,_tmpReceivedAt,_tmpLotCode);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getLoadItems(final long routeId,
      final Continuation<? super List<RouteLoadItemEntity>> $completion) {
    final String _sql = "SELECT * FROM route_load_items WHERE routeId = ? ORDER BY productNameSnapshot ASC, id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, routeId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<RouteLoadItemEntity>>() {
      @Override
      @NonNull
      public List<RouteLoadItemEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRouteId = CursorUtil.getColumnIndexOrThrow(_cursor, "routeId");
          final int _cursorIndexOfProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "productId");
          final int _cursorIndexOfProductCodeSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "productCodeSnapshot");
          final int _cursorIndexOfProductNameSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "productNameSnapshot");
          final int _cursorIndexOfUnitSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "unitSnapshot");
          final int _cursorIndexOfUnitPriceSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "unitPriceSnapshot");
          final int _cursorIndexOfLoadedQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "loadedQuantity");
          final int _cursorIndexOfRemainingQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "remainingQuantity");
          final int _cursorIndexOfRemoteTransferId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteTransferId");
          final int _cursorIndexOfRemoteCargaLineaId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteCargaLineaId");
          final int _cursorIndexOfRemoteProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteProductId");
          final int _cursorIndexOfCategoryNameSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryNameSnapshot");
          final int _cursorIndexOfUnitCodeSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "unitCodeSnapshot");
          final int _cursorIndexOfPoundsAvailable = CursorUtil.getColumnIndexOrThrow(_cursor, "poundsAvailable");
          final int _cursorIndexOfReceivedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "receivedAt");
          final int _cursorIndexOfLotCode = CursorUtil.getColumnIndexOrThrow(_cursor, "lotCode");
          final List<RouteLoadItemEntity> _result = new ArrayList<RouteLoadItemEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final RouteLoadItemEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpRouteId;
            _tmpRouteId = _cursor.getLong(_cursorIndexOfRouteId);
            final long _tmpProductId;
            _tmpProductId = _cursor.getLong(_cursorIndexOfProductId);
            final String _tmpProductCodeSnapshot;
            _tmpProductCodeSnapshot = _cursor.getString(_cursorIndexOfProductCodeSnapshot);
            final String _tmpProductNameSnapshot;
            _tmpProductNameSnapshot = _cursor.getString(_cursorIndexOfProductNameSnapshot);
            final UnitOfMeasure _tmpUnitSnapshot;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfUnitSnapshot);
            _tmpUnitSnapshot = __converters.toUnitOfMeasure(_tmp);
            final BigDecimal _tmpUnitPriceSnapshot;
            final String _tmp_1;
            if (_cursor.isNull(_cursorIndexOfUnitPriceSnapshot)) {
              _tmp_1 = null;
            } else {
              _tmp_1 = _cursor.getString(_cursorIndexOfUnitPriceSnapshot);
            }
            final BigDecimal _tmp_2 = __converters.toBigDecimal(_tmp_1);
            if (_tmp_2 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpUnitPriceSnapshot = _tmp_2;
            }
            final BigDecimal _tmpLoadedQuantity;
            final String _tmp_3;
            if (_cursor.isNull(_cursorIndexOfLoadedQuantity)) {
              _tmp_3 = null;
            } else {
              _tmp_3 = _cursor.getString(_cursorIndexOfLoadedQuantity);
            }
            final BigDecimal _tmp_4 = __converters.toBigDecimal(_tmp_3);
            if (_tmp_4 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpLoadedQuantity = _tmp_4;
            }
            final BigDecimal _tmpRemainingQuantity;
            final String _tmp_5;
            if (_cursor.isNull(_cursorIndexOfRemainingQuantity)) {
              _tmp_5 = null;
            } else {
              _tmp_5 = _cursor.getString(_cursorIndexOfRemainingQuantity);
            }
            final BigDecimal _tmp_6 = __converters.toBigDecimal(_tmp_5);
            if (_tmp_6 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpRemainingQuantity = _tmp_6;
            }
            final Long _tmpRemoteTransferId;
            if (_cursor.isNull(_cursorIndexOfRemoteTransferId)) {
              _tmpRemoteTransferId = null;
            } else {
              _tmpRemoteTransferId = _cursor.getLong(_cursorIndexOfRemoteTransferId);
            }
            final Long _tmpRemoteCargaLineaId;
            if (_cursor.isNull(_cursorIndexOfRemoteCargaLineaId)) {
              _tmpRemoteCargaLineaId = null;
            } else {
              _tmpRemoteCargaLineaId = _cursor.getLong(_cursorIndexOfRemoteCargaLineaId);
            }
            final Long _tmpRemoteProductId;
            if (_cursor.isNull(_cursorIndexOfRemoteProductId)) {
              _tmpRemoteProductId = null;
            } else {
              _tmpRemoteProductId = _cursor.getLong(_cursorIndexOfRemoteProductId);
            }
            final String _tmpCategoryNameSnapshot;
            _tmpCategoryNameSnapshot = _cursor.getString(_cursorIndexOfCategoryNameSnapshot);
            final String _tmpUnitCodeSnapshot;
            _tmpUnitCodeSnapshot = _cursor.getString(_cursorIndexOfUnitCodeSnapshot);
            final BigDecimal _tmpPoundsAvailable;
            final String _tmp_7;
            if (_cursor.isNull(_cursorIndexOfPoundsAvailable)) {
              _tmp_7 = null;
            } else {
              _tmp_7 = _cursor.getString(_cursorIndexOfPoundsAvailable);
            }
            final BigDecimal _tmp_8 = __converters.toBigDecimal(_tmp_7);
            if (_tmp_8 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpPoundsAvailable = _tmp_8;
            }
            final long _tmpReceivedAt;
            _tmpReceivedAt = _cursor.getLong(_cursorIndexOfReceivedAt);
            final String _tmpLotCode;
            _tmpLotCode = _cursor.getString(_cursorIndexOfLotCode);
            _item = new RouteLoadItemEntity(_tmpId,_tmpRouteId,_tmpProductId,_tmpProductCodeSnapshot,_tmpProductNameSnapshot,_tmpUnitSnapshot,_tmpUnitPriceSnapshot,_tmpLoadedQuantity,_tmpRemainingQuantity,_tmpRemoteTransferId,_tmpRemoteCargaLineaId,_tmpRemoteProductId,_tmpCategoryNameSnapshot,_tmpUnitCodeSnapshot,_tmpPoundsAvailable,_tmpReceivedAt,_tmpLotCode);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getLoadItemById(final long loadItemId,
      final Continuation<? super RouteLoadItemEntity> $completion) {
    final String _sql = "SELECT * FROM route_load_items WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, loadItemId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<RouteLoadItemEntity>() {
      @Override
      @Nullable
      public RouteLoadItemEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRouteId = CursorUtil.getColumnIndexOrThrow(_cursor, "routeId");
          final int _cursorIndexOfProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "productId");
          final int _cursorIndexOfProductCodeSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "productCodeSnapshot");
          final int _cursorIndexOfProductNameSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "productNameSnapshot");
          final int _cursorIndexOfUnitSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "unitSnapshot");
          final int _cursorIndexOfUnitPriceSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "unitPriceSnapshot");
          final int _cursorIndexOfLoadedQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "loadedQuantity");
          final int _cursorIndexOfRemainingQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "remainingQuantity");
          final int _cursorIndexOfRemoteTransferId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteTransferId");
          final int _cursorIndexOfRemoteCargaLineaId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteCargaLineaId");
          final int _cursorIndexOfRemoteProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteProductId");
          final int _cursorIndexOfCategoryNameSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryNameSnapshot");
          final int _cursorIndexOfUnitCodeSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "unitCodeSnapshot");
          final int _cursorIndexOfPoundsAvailable = CursorUtil.getColumnIndexOrThrow(_cursor, "poundsAvailable");
          final int _cursorIndexOfReceivedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "receivedAt");
          final int _cursorIndexOfLotCode = CursorUtil.getColumnIndexOrThrow(_cursor, "lotCode");
          final RouteLoadItemEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpRouteId;
            _tmpRouteId = _cursor.getLong(_cursorIndexOfRouteId);
            final long _tmpProductId;
            _tmpProductId = _cursor.getLong(_cursorIndexOfProductId);
            final String _tmpProductCodeSnapshot;
            _tmpProductCodeSnapshot = _cursor.getString(_cursorIndexOfProductCodeSnapshot);
            final String _tmpProductNameSnapshot;
            _tmpProductNameSnapshot = _cursor.getString(_cursorIndexOfProductNameSnapshot);
            final UnitOfMeasure _tmpUnitSnapshot;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfUnitSnapshot);
            _tmpUnitSnapshot = __converters.toUnitOfMeasure(_tmp);
            final BigDecimal _tmpUnitPriceSnapshot;
            final String _tmp_1;
            if (_cursor.isNull(_cursorIndexOfUnitPriceSnapshot)) {
              _tmp_1 = null;
            } else {
              _tmp_1 = _cursor.getString(_cursorIndexOfUnitPriceSnapshot);
            }
            final BigDecimal _tmp_2 = __converters.toBigDecimal(_tmp_1);
            if (_tmp_2 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpUnitPriceSnapshot = _tmp_2;
            }
            final BigDecimal _tmpLoadedQuantity;
            final String _tmp_3;
            if (_cursor.isNull(_cursorIndexOfLoadedQuantity)) {
              _tmp_3 = null;
            } else {
              _tmp_3 = _cursor.getString(_cursorIndexOfLoadedQuantity);
            }
            final BigDecimal _tmp_4 = __converters.toBigDecimal(_tmp_3);
            if (_tmp_4 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpLoadedQuantity = _tmp_4;
            }
            final BigDecimal _tmpRemainingQuantity;
            final String _tmp_5;
            if (_cursor.isNull(_cursorIndexOfRemainingQuantity)) {
              _tmp_5 = null;
            } else {
              _tmp_5 = _cursor.getString(_cursorIndexOfRemainingQuantity);
            }
            final BigDecimal _tmp_6 = __converters.toBigDecimal(_tmp_5);
            if (_tmp_6 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpRemainingQuantity = _tmp_6;
            }
            final Long _tmpRemoteTransferId;
            if (_cursor.isNull(_cursorIndexOfRemoteTransferId)) {
              _tmpRemoteTransferId = null;
            } else {
              _tmpRemoteTransferId = _cursor.getLong(_cursorIndexOfRemoteTransferId);
            }
            final Long _tmpRemoteCargaLineaId;
            if (_cursor.isNull(_cursorIndexOfRemoteCargaLineaId)) {
              _tmpRemoteCargaLineaId = null;
            } else {
              _tmpRemoteCargaLineaId = _cursor.getLong(_cursorIndexOfRemoteCargaLineaId);
            }
            final Long _tmpRemoteProductId;
            if (_cursor.isNull(_cursorIndexOfRemoteProductId)) {
              _tmpRemoteProductId = null;
            } else {
              _tmpRemoteProductId = _cursor.getLong(_cursorIndexOfRemoteProductId);
            }
            final String _tmpCategoryNameSnapshot;
            _tmpCategoryNameSnapshot = _cursor.getString(_cursorIndexOfCategoryNameSnapshot);
            final String _tmpUnitCodeSnapshot;
            _tmpUnitCodeSnapshot = _cursor.getString(_cursorIndexOfUnitCodeSnapshot);
            final BigDecimal _tmpPoundsAvailable;
            final String _tmp_7;
            if (_cursor.isNull(_cursorIndexOfPoundsAvailable)) {
              _tmp_7 = null;
            } else {
              _tmp_7 = _cursor.getString(_cursorIndexOfPoundsAvailable);
            }
            final BigDecimal _tmp_8 = __converters.toBigDecimal(_tmp_7);
            if (_tmp_8 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpPoundsAvailable = _tmp_8;
            }
            final long _tmpReceivedAt;
            _tmpReceivedAt = _cursor.getLong(_cursorIndexOfReceivedAt);
            final String _tmpLotCode;
            _tmpLotCode = _cursor.getString(_cursorIndexOfLotCode);
            _result = new RouteLoadItemEntity(_tmpId,_tmpRouteId,_tmpProductId,_tmpProductCodeSnapshot,_tmpProductNameSnapshot,_tmpUnitSnapshot,_tmpUnitPriceSnapshot,_tmpLoadedQuantity,_tmpRemainingQuantity,_tmpRemoteTransferId,_tmpRemoteCargaLineaId,_tmpRemoteProductId,_tmpCategoryNameSnapshot,_tmpUnitCodeSnapshot,_tmpPoundsAvailable,_tmpReceivedAt,_tmpLotCode);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getLoadItem(final long routeId, final long productId,
      final Continuation<? super RouteLoadItemEntity> $completion) {
    final String _sql = "SELECT * FROM route_load_items WHERE routeId = ? AND productId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, routeId);
    _argIndex = 2;
    _statement.bindLong(_argIndex, productId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<RouteLoadItemEntity>() {
      @Override
      @Nullable
      public RouteLoadItemEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRouteId = CursorUtil.getColumnIndexOrThrow(_cursor, "routeId");
          final int _cursorIndexOfProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "productId");
          final int _cursorIndexOfProductCodeSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "productCodeSnapshot");
          final int _cursorIndexOfProductNameSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "productNameSnapshot");
          final int _cursorIndexOfUnitSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "unitSnapshot");
          final int _cursorIndexOfUnitPriceSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "unitPriceSnapshot");
          final int _cursorIndexOfLoadedQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "loadedQuantity");
          final int _cursorIndexOfRemainingQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "remainingQuantity");
          final int _cursorIndexOfRemoteTransferId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteTransferId");
          final int _cursorIndexOfRemoteCargaLineaId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteCargaLineaId");
          final int _cursorIndexOfRemoteProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteProductId");
          final int _cursorIndexOfCategoryNameSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryNameSnapshot");
          final int _cursorIndexOfUnitCodeSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "unitCodeSnapshot");
          final int _cursorIndexOfPoundsAvailable = CursorUtil.getColumnIndexOrThrow(_cursor, "poundsAvailable");
          final int _cursorIndexOfReceivedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "receivedAt");
          final int _cursorIndexOfLotCode = CursorUtil.getColumnIndexOrThrow(_cursor, "lotCode");
          final RouteLoadItemEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpRouteId;
            _tmpRouteId = _cursor.getLong(_cursorIndexOfRouteId);
            final long _tmpProductId;
            _tmpProductId = _cursor.getLong(_cursorIndexOfProductId);
            final String _tmpProductCodeSnapshot;
            _tmpProductCodeSnapshot = _cursor.getString(_cursorIndexOfProductCodeSnapshot);
            final String _tmpProductNameSnapshot;
            _tmpProductNameSnapshot = _cursor.getString(_cursorIndexOfProductNameSnapshot);
            final UnitOfMeasure _tmpUnitSnapshot;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfUnitSnapshot);
            _tmpUnitSnapshot = __converters.toUnitOfMeasure(_tmp);
            final BigDecimal _tmpUnitPriceSnapshot;
            final String _tmp_1;
            if (_cursor.isNull(_cursorIndexOfUnitPriceSnapshot)) {
              _tmp_1 = null;
            } else {
              _tmp_1 = _cursor.getString(_cursorIndexOfUnitPriceSnapshot);
            }
            final BigDecimal _tmp_2 = __converters.toBigDecimal(_tmp_1);
            if (_tmp_2 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpUnitPriceSnapshot = _tmp_2;
            }
            final BigDecimal _tmpLoadedQuantity;
            final String _tmp_3;
            if (_cursor.isNull(_cursorIndexOfLoadedQuantity)) {
              _tmp_3 = null;
            } else {
              _tmp_3 = _cursor.getString(_cursorIndexOfLoadedQuantity);
            }
            final BigDecimal _tmp_4 = __converters.toBigDecimal(_tmp_3);
            if (_tmp_4 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpLoadedQuantity = _tmp_4;
            }
            final BigDecimal _tmpRemainingQuantity;
            final String _tmp_5;
            if (_cursor.isNull(_cursorIndexOfRemainingQuantity)) {
              _tmp_5 = null;
            } else {
              _tmp_5 = _cursor.getString(_cursorIndexOfRemainingQuantity);
            }
            final BigDecimal _tmp_6 = __converters.toBigDecimal(_tmp_5);
            if (_tmp_6 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpRemainingQuantity = _tmp_6;
            }
            final Long _tmpRemoteTransferId;
            if (_cursor.isNull(_cursorIndexOfRemoteTransferId)) {
              _tmpRemoteTransferId = null;
            } else {
              _tmpRemoteTransferId = _cursor.getLong(_cursorIndexOfRemoteTransferId);
            }
            final Long _tmpRemoteCargaLineaId;
            if (_cursor.isNull(_cursorIndexOfRemoteCargaLineaId)) {
              _tmpRemoteCargaLineaId = null;
            } else {
              _tmpRemoteCargaLineaId = _cursor.getLong(_cursorIndexOfRemoteCargaLineaId);
            }
            final Long _tmpRemoteProductId;
            if (_cursor.isNull(_cursorIndexOfRemoteProductId)) {
              _tmpRemoteProductId = null;
            } else {
              _tmpRemoteProductId = _cursor.getLong(_cursorIndexOfRemoteProductId);
            }
            final String _tmpCategoryNameSnapshot;
            _tmpCategoryNameSnapshot = _cursor.getString(_cursorIndexOfCategoryNameSnapshot);
            final String _tmpUnitCodeSnapshot;
            _tmpUnitCodeSnapshot = _cursor.getString(_cursorIndexOfUnitCodeSnapshot);
            final BigDecimal _tmpPoundsAvailable;
            final String _tmp_7;
            if (_cursor.isNull(_cursorIndexOfPoundsAvailable)) {
              _tmp_7 = null;
            } else {
              _tmp_7 = _cursor.getString(_cursorIndexOfPoundsAvailable);
            }
            final BigDecimal _tmp_8 = __converters.toBigDecimal(_tmp_7);
            if (_tmp_8 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpPoundsAvailable = _tmp_8;
            }
            final long _tmpReceivedAt;
            _tmpReceivedAt = _cursor.getLong(_cursorIndexOfReceivedAt);
            final String _tmpLotCode;
            _tmpLotCode = _cursor.getString(_cursorIndexOfLotCode);
            _result = new RouteLoadItemEntity(_tmpId,_tmpRouteId,_tmpProductId,_tmpProductCodeSnapshot,_tmpProductNameSnapshot,_tmpUnitSnapshot,_tmpUnitPriceSnapshot,_tmpLoadedQuantity,_tmpRemainingQuantity,_tmpRemoteTransferId,_tmpRemoteCargaLineaId,_tmpRemoteProductId,_tmpCategoryNameSnapshot,_tmpUnitCodeSnapshot,_tmpPoundsAvailable,_tmpReceivedAt,_tmpLotCode);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getLoadItemByRemoteLine(final long routeId, final long remoteCargaLineaId,
      final Continuation<? super RouteLoadItemEntity> $completion) {
    final String _sql = "SELECT * FROM route_load_items WHERE routeId = ? AND remoteCargaLineaId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, routeId);
    _argIndex = 2;
    _statement.bindLong(_argIndex, remoteCargaLineaId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<RouteLoadItemEntity>() {
      @Override
      @Nullable
      public RouteLoadItemEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRouteId = CursorUtil.getColumnIndexOrThrow(_cursor, "routeId");
          final int _cursorIndexOfProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "productId");
          final int _cursorIndexOfProductCodeSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "productCodeSnapshot");
          final int _cursorIndexOfProductNameSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "productNameSnapshot");
          final int _cursorIndexOfUnitSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "unitSnapshot");
          final int _cursorIndexOfUnitPriceSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "unitPriceSnapshot");
          final int _cursorIndexOfLoadedQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "loadedQuantity");
          final int _cursorIndexOfRemainingQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "remainingQuantity");
          final int _cursorIndexOfRemoteTransferId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteTransferId");
          final int _cursorIndexOfRemoteCargaLineaId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteCargaLineaId");
          final int _cursorIndexOfRemoteProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteProductId");
          final int _cursorIndexOfCategoryNameSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryNameSnapshot");
          final int _cursorIndexOfUnitCodeSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "unitCodeSnapshot");
          final int _cursorIndexOfPoundsAvailable = CursorUtil.getColumnIndexOrThrow(_cursor, "poundsAvailable");
          final int _cursorIndexOfReceivedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "receivedAt");
          final int _cursorIndexOfLotCode = CursorUtil.getColumnIndexOrThrow(_cursor, "lotCode");
          final RouteLoadItemEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpRouteId;
            _tmpRouteId = _cursor.getLong(_cursorIndexOfRouteId);
            final long _tmpProductId;
            _tmpProductId = _cursor.getLong(_cursorIndexOfProductId);
            final String _tmpProductCodeSnapshot;
            _tmpProductCodeSnapshot = _cursor.getString(_cursorIndexOfProductCodeSnapshot);
            final String _tmpProductNameSnapshot;
            _tmpProductNameSnapshot = _cursor.getString(_cursorIndexOfProductNameSnapshot);
            final UnitOfMeasure _tmpUnitSnapshot;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfUnitSnapshot);
            _tmpUnitSnapshot = __converters.toUnitOfMeasure(_tmp);
            final BigDecimal _tmpUnitPriceSnapshot;
            final String _tmp_1;
            if (_cursor.isNull(_cursorIndexOfUnitPriceSnapshot)) {
              _tmp_1 = null;
            } else {
              _tmp_1 = _cursor.getString(_cursorIndexOfUnitPriceSnapshot);
            }
            final BigDecimal _tmp_2 = __converters.toBigDecimal(_tmp_1);
            if (_tmp_2 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpUnitPriceSnapshot = _tmp_2;
            }
            final BigDecimal _tmpLoadedQuantity;
            final String _tmp_3;
            if (_cursor.isNull(_cursorIndexOfLoadedQuantity)) {
              _tmp_3 = null;
            } else {
              _tmp_3 = _cursor.getString(_cursorIndexOfLoadedQuantity);
            }
            final BigDecimal _tmp_4 = __converters.toBigDecimal(_tmp_3);
            if (_tmp_4 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpLoadedQuantity = _tmp_4;
            }
            final BigDecimal _tmpRemainingQuantity;
            final String _tmp_5;
            if (_cursor.isNull(_cursorIndexOfRemainingQuantity)) {
              _tmp_5 = null;
            } else {
              _tmp_5 = _cursor.getString(_cursorIndexOfRemainingQuantity);
            }
            final BigDecimal _tmp_6 = __converters.toBigDecimal(_tmp_5);
            if (_tmp_6 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpRemainingQuantity = _tmp_6;
            }
            final Long _tmpRemoteTransferId;
            if (_cursor.isNull(_cursorIndexOfRemoteTransferId)) {
              _tmpRemoteTransferId = null;
            } else {
              _tmpRemoteTransferId = _cursor.getLong(_cursorIndexOfRemoteTransferId);
            }
            final Long _tmpRemoteCargaLineaId;
            if (_cursor.isNull(_cursorIndexOfRemoteCargaLineaId)) {
              _tmpRemoteCargaLineaId = null;
            } else {
              _tmpRemoteCargaLineaId = _cursor.getLong(_cursorIndexOfRemoteCargaLineaId);
            }
            final Long _tmpRemoteProductId;
            if (_cursor.isNull(_cursorIndexOfRemoteProductId)) {
              _tmpRemoteProductId = null;
            } else {
              _tmpRemoteProductId = _cursor.getLong(_cursorIndexOfRemoteProductId);
            }
            final String _tmpCategoryNameSnapshot;
            _tmpCategoryNameSnapshot = _cursor.getString(_cursorIndexOfCategoryNameSnapshot);
            final String _tmpUnitCodeSnapshot;
            _tmpUnitCodeSnapshot = _cursor.getString(_cursorIndexOfUnitCodeSnapshot);
            final BigDecimal _tmpPoundsAvailable;
            final String _tmp_7;
            if (_cursor.isNull(_cursorIndexOfPoundsAvailable)) {
              _tmp_7 = null;
            } else {
              _tmp_7 = _cursor.getString(_cursorIndexOfPoundsAvailable);
            }
            final BigDecimal _tmp_8 = __converters.toBigDecimal(_tmp_7);
            if (_tmp_8 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpPoundsAvailable = _tmp_8;
            }
            final long _tmpReceivedAt;
            _tmpReceivedAt = _cursor.getLong(_cursorIndexOfReceivedAt);
            final String _tmpLotCode;
            _tmpLotCode = _cursor.getString(_cursorIndexOfLotCode);
            _result = new RouteLoadItemEntity(_tmpId,_tmpRouteId,_tmpProductId,_tmpProductCodeSnapshot,_tmpProductNameSnapshot,_tmpUnitSnapshot,_tmpUnitPriceSnapshot,_tmpLoadedQuantity,_tmpRemainingQuantity,_tmpRemoteTransferId,_tmpRemoteCargaLineaId,_tmpRemoteProductId,_tmpCategoryNameSnapshot,_tmpUnitCodeSnapshot,_tmpPoundsAvailable,_tmpReceivedAt,_tmpLotCode);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<InventoryMovementEntity>> observeMovements(final long routeId) {
    final String _sql = "SELECT * FROM inventory_movements WHERE routeId = ? ORDER BY createdAt DESC, id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, routeId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"inventory_movements"}, new Callable<List<InventoryMovementEntity>>() {
      @Override
      @NonNull
      public List<InventoryMovementEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRouteId = CursorUtil.getColumnIndexOrThrow(_cursor, "routeId");
          final int _cursorIndexOfProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "productId");
          final int _cursorIndexOfProductNameSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "productNameSnapshot");
          final int _cursorIndexOfUnitSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "unitSnapshot");
          final int _cursorIndexOfInvoiceId = CursorUtil.getColumnIndexOrThrow(_cursor, "invoiceId");
          final int _cursorIndexOfMovementType = CursorUtil.getColumnIndexOrThrow(_cursor, "movementType");
          final int _cursorIndexOfQuantityDelta = CursorUtil.getColumnIndexOrThrow(_cursor, "quantityDelta");
          final int _cursorIndexOfStockAfter = CursorUtil.getColumnIndexOrThrow(_cursor, "stockAfter");
          final int _cursorIndexOfReference = CursorUtil.getColumnIndexOrThrow(_cursor, "reference");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<InventoryMovementEntity> _result = new ArrayList<InventoryMovementEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final InventoryMovementEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpRouteId;
            _tmpRouteId = _cursor.getLong(_cursorIndexOfRouteId);
            final long _tmpProductId;
            _tmpProductId = _cursor.getLong(_cursorIndexOfProductId);
            final String _tmpProductNameSnapshot;
            _tmpProductNameSnapshot = _cursor.getString(_cursorIndexOfProductNameSnapshot);
            final UnitOfMeasure _tmpUnitSnapshot;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfUnitSnapshot);
            _tmpUnitSnapshot = __converters.toUnitOfMeasure(_tmp);
            final Long _tmpInvoiceId;
            if (_cursor.isNull(_cursorIndexOfInvoiceId)) {
              _tmpInvoiceId = null;
            } else {
              _tmpInvoiceId = _cursor.getLong(_cursorIndexOfInvoiceId);
            }
            final InventoryMovementType _tmpMovementType;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfMovementType);
            _tmpMovementType = __converters.toMovementType(_tmp_1);
            final BigDecimal _tmpQuantityDelta;
            final String _tmp_2;
            if (_cursor.isNull(_cursorIndexOfQuantityDelta)) {
              _tmp_2 = null;
            } else {
              _tmp_2 = _cursor.getString(_cursorIndexOfQuantityDelta);
            }
            final BigDecimal _tmp_3 = __converters.toBigDecimal(_tmp_2);
            if (_tmp_3 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpQuantityDelta = _tmp_3;
            }
            final BigDecimal _tmpStockAfter;
            final String _tmp_4;
            if (_cursor.isNull(_cursorIndexOfStockAfter)) {
              _tmp_4 = null;
            } else {
              _tmp_4 = _cursor.getString(_cursorIndexOfStockAfter);
            }
            final BigDecimal _tmp_5 = __converters.toBigDecimal(_tmp_4);
            if (_tmp_5 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpStockAfter = _tmp_5;
            }
            final String _tmpReference;
            _tmpReference = _cursor.getString(_cursorIndexOfReference);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new InventoryMovementEntity(_tmpId,_tmpRouteId,_tmpProductId,_tmpProductNameSnapshot,_tmpUnitSnapshot,_tmpInvoiceId,_tmpMovementType,_tmpQuantityDelta,_tmpStockAfter,_tmpReference,_tmpCreatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getMovements(final long routeId,
      final Continuation<? super List<InventoryMovementEntity>> $completion) {
    final String _sql = "SELECT * FROM inventory_movements WHERE routeId = ? ORDER BY createdAt DESC, id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, routeId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<InventoryMovementEntity>>() {
      @Override
      @NonNull
      public List<InventoryMovementEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRouteId = CursorUtil.getColumnIndexOrThrow(_cursor, "routeId");
          final int _cursorIndexOfProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "productId");
          final int _cursorIndexOfProductNameSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "productNameSnapshot");
          final int _cursorIndexOfUnitSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "unitSnapshot");
          final int _cursorIndexOfInvoiceId = CursorUtil.getColumnIndexOrThrow(_cursor, "invoiceId");
          final int _cursorIndexOfMovementType = CursorUtil.getColumnIndexOrThrow(_cursor, "movementType");
          final int _cursorIndexOfQuantityDelta = CursorUtil.getColumnIndexOrThrow(_cursor, "quantityDelta");
          final int _cursorIndexOfStockAfter = CursorUtil.getColumnIndexOrThrow(_cursor, "stockAfter");
          final int _cursorIndexOfReference = CursorUtil.getColumnIndexOrThrow(_cursor, "reference");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<InventoryMovementEntity> _result = new ArrayList<InventoryMovementEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final InventoryMovementEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpRouteId;
            _tmpRouteId = _cursor.getLong(_cursorIndexOfRouteId);
            final long _tmpProductId;
            _tmpProductId = _cursor.getLong(_cursorIndexOfProductId);
            final String _tmpProductNameSnapshot;
            _tmpProductNameSnapshot = _cursor.getString(_cursorIndexOfProductNameSnapshot);
            final UnitOfMeasure _tmpUnitSnapshot;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfUnitSnapshot);
            _tmpUnitSnapshot = __converters.toUnitOfMeasure(_tmp);
            final Long _tmpInvoiceId;
            if (_cursor.isNull(_cursorIndexOfInvoiceId)) {
              _tmpInvoiceId = null;
            } else {
              _tmpInvoiceId = _cursor.getLong(_cursorIndexOfInvoiceId);
            }
            final InventoryMovementType _tmpMovementType;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfMovementType);
            _tmpMovementType = __converters.toMovementType(_tmp_1);
            final BigDecimal _tmpQuantityDelta;
            final String _tmp_2;
            if (_cursor.isNull(_cursorIndexOfQuantityDelta)) {
              _tmp_2 = null;
            } else {
              _tmp_2 = _cursor.getString(_cursorIndexOfQuantityDelta);
            }
            final BigDecimal _tmp_3 = __converters.toBigDecimal(_tmp_2);
            if (_tmp_3 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpQuantityDelta = _tmp_3;
            }
            final BigDecimal _tmpStockAfter;
            final String _tmp_4;
            if (_cursor.isNull(_cursorIndexOfStockAfter)) {
              _tmp_4 = null;
            } else {
              _tmp_4 = _cursor.getString(_cursorIndexOfStockAfter);
            }
            final BigDecimal _tmp_5 = __converters.toBigDecimal(_tmp_4);
            if (_tmp_5 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpStockAfter = _tmp_5;
            }
            final String _tmpReference;
            _tmpReference = _cursor.getString(_cursorIndexOfReference);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new InventoryMovementEntity(_tmpId,_tmpRouteId,_tmpProductId,_tmpProductNameSnapshot,_tmpUnitSnapshot,_tmpInvoiceId,_tmpMovementType,_tmpQuantityDelta,_tmpStockAfter,_tmpReference,_tmpCreatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
