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
import hn.pollorey.vendedorforaneo.data.local.entity.CustomerEntity;
import hn.pollorey.vendedorforaneo.domain.model.SyncStatus;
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
public final class CustomerDao_Impl implements CustomerDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<CustomerEntity> __insertionAdapterOfCustomerEntity;

  private final Converters __converters = new Converters();

  private final EntityInsertionAdapter<CustomerEntity> __insertionAdapterOfCustomerEntity_1;

  private final EntityDeletionOrUpdateAdapter<CustomerEntity> __updateAdapterOfCustomerEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteById;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  private final SharedSQLiteStatement __preparedStmtOfUpdateCxcBalance;

  public CustomerDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfCustomerEntity = new EntityInsertionAdapter<CustomerEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `customers` (`id`,`name`,`identityOrRtn`,`phone`,`address`,`isActive`,`createdAt`,`remoteId`,`remoteCode`,`mobileUuid`,`zone`,`route`,`syncStatus`,`syncError`,`remoteUpdatedAt`,`cxcBalance`,`creditLimit`,`discountPercent`,`isCashOnly`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CustomerEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getIdentityOrRtn());
        statement.bindString(4, entity.getPhone());
        statement.bindString(5, entity.getAddress());
        final int _tmp = entity.isActive() ? 1 : 0;
        statement.bindLong(6, _tmp);
        statement.bindLong(7, entity.getCreatedAt());
        if (entity.getRemoteId() == null) {
          statement.bindNull(8);
        } else {
          statement.bindLong(8, entity.getRemoteId());
        }
        statement.bindString(9, entity.getRemoteCode());
        statement.bindString(10, entity.getMobileUuid());
        statement.bindString(11, entity.getZone());
        statement.bindString(12, entity.getRoute());
        final String _tmp_1 = __converters.fromSyncStatus(entity.getSyncStatus());
        statement.bindString(13, _tmp_1);
        statement.bindString(14, entity.getSyncError());
        statement.bindString(15, entity.getRemoteUpdatedAt());
        final String _tmp_2 = __converters.fromBigDecimal(entity.getCxcBalance());
        if (_tmp_2 == null) {
          statement.bindNull(16);
        } else {
          statement.bindString(16, _tmp_2);
        }
        final String _tmp_3 = __converters.fromBigDecimal(entity.getCreditLimit());
        if (_tmp_3 == null) {
          statement.bindNull(17);
        } else {
          statement.bindString(17, _tmp_3);
        }
        final String _tmp_4 = __converters.fromBigDecimal(entity.getDiscountPercent());
        if (_tmp_4 == null) {
          statement.bindNull(18);
        } else {
          statement.bindString(18, _tmp_4);
        }
        final int _tmp_5 = entity.isCashOnly() ? 1 : 0;
        statement.bindLong(19, _tmp_5);
      }
    };
    this.__insertionAdapterOfCustomerEntity_1 = new EntityInsertionAdapter<CustomerEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `customers` (`id`,`name`,`identityOrRtn`,`phone`,`address`,`isActive`,`createdAt`,`remoteId`,`remoteCode`,`mobileUuid`,`zone`,`route`,`syncStatus`,`syncError`,`remoteUpdatedAt`,`cxcBalance`,`creditLimit`,`discountPercent`,`isCashOnly`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CustomerEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getIdentityOrRtn());
        statement.bindString(4, entity.getPhone());
        statement.bindString(5, entity.getAddress());
        final int _tmp = entity.isActive() ? 1 : 0;
        statement.bindLong(6, _tmp);
        statement.bindLong(7, entity.getCreatedAt());
        if (entity.getRemoteId() == null) {
          statement.bindNull(8);
        } else {
          statement.bindLong(8, entity.getRemoteId());
        }
        statement.bindString(9, entity.getRemoteCode());
        statement.bindString(10, entity.getMobileUuid());
        statement.bindString(11, entity.getZone());
        statement.bindString(12, entity.getRoute());
        final String _tmp_1 = __converters.fromSyncStatus(entity.getSyncStatus());
        statement.bindString(13, _tmp_1);
        statement.bindString(14, entity.getSyncError());
        statement.bindString(15, entity.getRemoteUpdatedAt());
        final String _tmp_2 = __converters.fromBigDecimal(entity.getCxcBalance());
        if (_tmp_2 == null) {
          statement.bindNull(16);
        } else {
          statement.bindString(16, _tmp_2);
        }
        final String _tmp_3 = __converters.fromBigDecimal(entity.getCreditLimit());
        if (_tmp_3 == null) {
          statement.bindNull(17);
        } else {
          statement.bindString(17, _tmp_3);
        }
        final String _tmp_4 = __converters.fromBigDecimal(entity.getDiscountPercent());
        if (_tmp_4 == null) {
          statement.bindNull(18);
        } else {
          statement.bindString(18, _tmp_4);
        }
        final int _tmp_5 = entity.isCashOnly() ? 1 : 0;
        statement.bindLong(19, _tmp_5);
      }
    };
    this.__updateAdapterOfCustomerEntity = new EntityDeletionOrUpdateAdapter<CustomerEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `customers` SET `id` = ?,`name` = ?,`identityOrRtn` = ?,`phone` = ?,`address` = ?,`isActive` = ?,`createdAt` = ?,`remoteId` = ?,`remoteCode` = ?,`mobileUuid` = ?,`zone` = ?,`route` = ?,`syncStatus` = ?,`syncError` = ?,`remoteUpdatedAt` = ?,`cxcBalance` = ?,`creditLimit` = ?,`discountPercent` = ?,`isCashOnly` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CustomerEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getIdentityOrRtn());
        statement.bindString(4, entity.getPhone());
        statement.bindString(5, entity.getAddress());
        final int _tmp = entity.isActive() ? 1 : 0;
        statement.bindLong(6, _tmp);
        statement.bindLong(7, entity.getCreatedAt());
        if (entity.getRemoteId() == null) {
          statement.bindNull(8);
        } else {
          statement.bindLong(8, entity.getRemoteId());
        }
        statement.bindString(9, entity.getRemoteCode());
        statement.bindString(10, entity.getMobileUuid());
        statement.bindString(11, entity.getZone());
        statement.bindString(12, entity.getRoute());
        final String _tmp_1 = __converters.fromSyncStatus(entity.getSyncStatus());
        statement.bindString(13, _tmp_1);
        statement.bindString(14, entity.getSyncError());
        statement.bindString(15, entity.getRemoteUpdatedAt());
        final String _tmp_2 = __converters.fromBigDecimal(entity.getCxcBalance());
        if (_tmp_2 == null) {
          statement.bindNull(16);
        } else {
          statement.bindString(16, _tmp_2);
        }
        final String _tmp_3 = __converters.fromBigDecimal(entity.getCreditLimit());
        if (_tmp_3 == null) {
          statement.bindNull(17);
        } else {
          statement.bindString(17, _tmp_3);
        }
        final String _tmp_4 = __converters.fromBigDecimal(entity.getDiscountPercent());
        if (_tmp_4 == null) {
          statement.bindNull(18);
        } else {
          statement.bindString(18, _tmp_4);
        }
        final int _tmp_5 = entity.isCashOnly() ? 1 : 0;
        statement.bindLong(19, _tmp_5);
        statement.bindLong(20, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM customers WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM customers";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateCxcBalance = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE customers SET cxcBalance = ? WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final CustomerEntity customer,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfCustomerEntity.insertAndReturnId(customer);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertAll(final List<CustomerEntity> customers,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfCustomerEntity_1.insert(customers);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final CustomerEntity customer,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfCustomerEntity.handle(customer);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteById(final long id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteById.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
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
          __preparedStmtOfDeleteById.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAll(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAll.acquire();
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
          __preparedStmtOfDeleteAll.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateCxcBalance(final long customerId, final BigDecimal newBalance,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateCxcBalance.acquire();
        int _argIndex = 1;
        final String _tmp = __converters.fromBigDecimal(newBalance);
        if (_tmp == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, _tmp);
        }
        _argIndex = 2;
        _stmt.bindLong(_argIndex, customerId);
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
          __preparedStmtOfUpdateCxcBalance.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<CustomerEntity>> observeAll() {
    final String _sql = "SELECT * FROM customers WHERE isActive = 1 ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"customers"}, new Callable<List<CustomerEntity>>() {
      @Override
      @NonNull
      public List<CustomerEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfIdentityOrRtn = CursorUtil.getColumnIndexOrThrow(_cursor, "identityOrRtn");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "address");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
          final int _cursorIndexOfRemoteCode = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteCode");
          final int _cursorIndexOfMobileUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "mobileUuid");
          final int _cursorIndexOfZone = CursorUtil.getColumnIndexOrThrow(_cursor, "zone");
          final int _cursorIndexOfRoute = CursorUtil.getColumnIndexOrThrow(_cursor, "route");
          final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "syncStatus");
          final int _cursorIndexOfSyncError = CursorUtil.getColumnIndexOrThrow(_cursor, "syncError");
          final int _cursorIndexOfRemoteUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteUpdatedAt");
          final int _cursorIndexOfCxcBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "cxcBalance");
          final int _cursorIndexOfCreditLimit = CursorUtil.getColumnIndexOrThrow(_cursor, "creditLimit");
          final int _cursorIndexOfDiscountPercent = CursorUtil.getColumnIndexOrThrow(_cursor, "discountPercent");
          final int _cursorIndexOfIsCashOnly = CursorUtil.getColumnIndexOrThrow(_cursor, "isCashOnly");
          final List<CustomerEntity> _result = new ArrayList<CustomerEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CustomerEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpIdentityOrRtn;
            _tmpIdentityOrRtn = _cursor.getString(_cursorIndexOfIdentityOrRtn);
            final String _tmpPhone;
            _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            final String _tmpAddress;
            _tmpAddress = _cursor.getString(_cursorIndexOfAddress);
            final boolean _tmpIsActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final Long _tmpRemoteId;
            if (_cursor.isNull(_cursorIndexOfRemoteId)) {
              _tmpRemoteId = null;
            } else {
              _tmpRemoteId = _cursor.getLong(_cursorIndexOfRemoteId);
            }
            final String _tmpRemoteCode;
            _tmpRemoteCode = _cursor.getString(_cursorIndexOfRemoteCode);
            final String _tmpMobileUuid;
            _tmpMobileUuid = _cursor.getString(_cursorIndexOfMobileUuid);
            final String _tmpZone;
            _tmpZone = _cursor.getString(_cursorIndexOfZone);
            final String _tmpRoute;
            _tmpRoute = _cursor.getString(_cursorIndexOfRoute);
            final SyncStatus _tmpSyncStatus;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfSyncStatus);
            _tmpSyncStatus = __converters.toSyncStatus(_tmp_1);
            final String _tmpSyncError;
            _tmpSyncError = _cursor.getString(_cursorIndexOfSyncError);
            final String _tmpRemoteUpdatedAt;
            _tmpRemoteUpdatedAt = _cursor.getString(_cursorIndexOfRemoteUpdatedAt);
            final BigDecimal _tmpCxcBalance;
            final String _tmp_2;
            if (_cursor.isNull(_cursorIndexOfCxcBalance)) {
              _tmp_2 = null;
            } else {
              _tmp_2 = _cursor.getString(_cursorIndexOfCxcBalance);
            }
            final BigDecimal _tmp_3 = __converters.toBigDecimal(_tmp_2);
            if (_tmp_3 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpCxcBalance = _tmp_3;
            }
            final BigDecimal _tmpCreditLimit;
            final String _tmp_4;
            if (_cursor.isNull(_cursorIndexOfCreditLimit)) {
              _tmp_4 = null;
            } else {
              _tmp_4 = _cursor.getString(_cursorIndexOfCreditLimit);
            }
            final BigDecimal _tmp_5 = __converters.toBigDecimal(_tmp_4);
            if (_tmp_5 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpCreditLimit = _tmp_5;
            }
            final BigDecimal _tmpDiscountPercent;
            final String _tmp_6;
            if (_cursor.isNull(_cursorIndexOfDiscountPercent)) {
              _tmp_6 = null;
            } else {
              _tmp_6 = _cursor.getString(_cursorIndexOfDiscountPercent);
            }
            final BigDecimal _tmp_7 = __converters.toBigDecimal(_tmp_6);
            if (_tmp_7 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpDiscountPercent = _tmp_7;
            }
            final boolean _tmpIsCashOnly;
            final int _tmp_8;
            _tmp_8 = _cursor.getInt(_cursorIndexOfIsCashOnly);
            _tmpIsCashOnly = _tmp_8 != 0;
            _item = new CustomerEntity(_tmpId,_tmpName,_tmpIdentityOrRtn,_tmpPhone,_tmpAddress,_tmpIsActive,_tmpCreatedAt,_tmpRemoteId,_tmpRemoteCode,_tmpMobileUuid,_tmpZone,_tmpRoute,_tmpSyncStatus,_tmpSyncError,_tmpRemoteUpdatedAt,_tmpCxcBalance,_tmpCreditLimit,_tmpDiscountPercent,_tmpIsCashOnly);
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
  public Object getById(final long id, final Continuation<? super CustomerEntity> $completion) {
    final String _sql = "SELECT * FROM customers WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<CustomerEntity>() {
      @Override
      @Nullable
      public CustomerEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfIdentityOrRtn = CursorUtil.getColumnIndexOrThrow(_cursor, "identityOrRtn");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "address");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
          final int _cursorIndexOfRemoteCode = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteCode");
          final int _cursorIndexOfMobileUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "mobileUuid");
          final int _cursorIndexOfZone = CursorUtil.getColumnIndexOrThrow(_cursor, "zone");
          final int _cursorIndexOfRoute = CursorUtil.getColumnIndexOrThrow(_cursor, "route");
          final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "syncStatus");
          final int _cursorIndexOfSyncError = CursorUtil.getColumnIndexOrThrow(_cursor, "syncError");
          final int _cursorIndexOfRemoteUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteUpdatedAt");
          final int _cursorIndexOfCxcBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "cxcBalance");
          final int _cursorIndexOfCreditLimit = CursorUtil.getColumnIndexOrThrow(_cursor, "creditLimit");
          final int _cursorIndexOfDiscountPercent = CursorUtil.getColumnIndexOrThrow(_cursor, "discountPercent");
          final int _cursorIndexOfIsCashOnly = CursorUtil.getColumnIndexOrThrow(_cursor, "isCashOnly");
          final CustomerEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpIdentityOrRtn;
            _tmpIdentityOrRtn = _cursor.getString(_cursorIndexOfIdentityOrRtn);
            final String _tmpPhone;
            _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            final String _tmpAddress;
            _tmpAddress = _cursor.getString(_cursorIndexOfAddress);
            final boolean _tmpIsActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final Long _tmpRemoteId;
            if (_cursor.isNull(_cursorIndexOfRemoteId)) {
              _tmpRemoteId = null;
            } else {
              _tmpRemoteId = _cursor.getLong(_cursorIndexOfRemoteId);
            }
            final String _tmpRemoteCode;
            _tmpRemoteCode = _cursor.getString(_cursorIndexOfRemoteCode);
            final String _tmpMobileUuid;
            _tmpMobileUuid = _cursor.getString(_cursorIndexOfMobileUuid);
            final String _tmpZone;
            _tmpZone = _cursor.getString(_cursorIndexOfZone);
            final String _tmpRoute;
            _tmpRoute = _cursor.getString(_cursorIndexOfRoute);
            final SyncStatus _tmpSyncStatus;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfSyncStatus);
            _tmpSyncStatus = __converters.toSyncStatus(_tmp_1);
            final String _tmpSyncError;
            _tmpSyncError = _cursor.getString(_cursorIndexOfSyncError);
            final String _tmpRemoteUpdatedAt;
            _tmpRemoteUpdatedAt = _cursor.getString(_cursorIndexOfRemoteUpdatedAt);
            final BigDecimal _tmpCxcBalance;
            final String _tmp_2;
            if (_cursor.isNull(_cursorIndexOfCxcBalance)) {
              _tmp_2 = null;
            } else {
              _tmp_2 = _cursor.getString(_cursorIndexOfCxcBalance);
            }
            final BigDecimal _tmp_3 = __converters.toBigDecimal(_tmp_2);
            if (_tmp_3 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpCxcBalance = _tmp_3;
            }
            final BigDecimal _tmpCreditLimit;
            final String _tmp_4;
            if (_cursor.isNull(_cursorIndexOfCreditLimit)) {
              _tmp_4 = null;
            } else {
              _tmp_4 = _cursor.getString(_cursorIndexOfCreditLimit);
            }
            final BigDecimal _tmp_5 = __converters.toBigDecimal(_tmp_4);
            if (_tmp_5 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpCreditLimit = _tmp_5;
            }
            final BigDecimal _tmpDiscountPercent;
            final String _tmp_6;
            if (_cursor.isNull(_cursorIndexOfDiscountPercent)) {
              _tmp_6 = null;
            } else {
              _tmp_6 = _cursor.getString(_cursorIndexOfDiscountPercent);
            }
            final BigDecimal _tmp_7 = __converters.toBigDecimal(_tmp_6);
            if (_tmp_7 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpDiscountPercent = _tmp_7;
            }
            final boolean _tmpIsCashOnly;
            final int _tmp_8;
            _tmp_8 = _cursor.getInt(_cursorIndexOfIsCashOnly);
            _tmpIsCashOnly = _tmp_8 != 0;
            _result = new CustomerEntity(_tmpId,_tmpName,_tmpIdentityOrRtn,_tmpPhone,_tmpAddress,_tmpIsActive,_tmpCreatedAt,_tmpRemoteId,_tmpRemoteCode,_tmpMobileUuid,_tmpZone,_tmpRoute,_tmpSyncStatus,_tmpSyncError,_tmpRemoteUpdatedAt,_tmpCxcBalance,_tmpCreditLimit,_tmpDiscountPercent,_tmpIsCashOnly);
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
  public Object getByRemoteId(final long remoteId,
      final Continuation<? super CustomerEntity> $completion) {
    final String _sql = "SELECT * FROM customers WHERE remoteId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, remoteId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<CustomerEntity>() {
      @Override
      @Nullable
      public CustomerEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfIdentityOrRtn = CursorUtil.getColumnIndexOrThrow(_cursor, "identityOrRtn");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "address");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
          final int _cursorIndexOfRemoteCode = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteCode");
          final int _cursorIndexOfMobileUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "mobileUuid");
          final int _cursorIndexOfZone = CursorUtil.getColumnIndexOrThrow(_cursor, "zone");
          final int _cursorIndexOfRoute = CursorUtil.getColumnIndexOrThrow(_cursor, "route");
          final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "syncStatus");
          final int _cursorIndexOfSyncError = CursorUtil.getColumnIndexOrThrow(_cursor, "syncError");
          final int _cursorIndexOfRemoteUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteUpdatedAt");
          final int _cursorIndexOfCxcBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "cxcBalance");
          final int _cursorIndexOfCreditLimit = CursorUtil.getColumnIndexOrThrow(_cursor, "creditLimit");
          final int _cursorIndexOfDiscountPercent = CursorUtil.getColumnIndexOrThrow(_cursor, "discountPercent");
          final int _cursorIndexOfIsCashOnly = CursorUtil.getColumnIndexOrThrow(_cursor, "isCashOnly");
          final CustomerEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpIdentityOrRtn;
            _tmpIdentityOrRtn = _cursor.getString(_cursorIndexOfIdentityOrRtn);
            final String _tmpPhone;
            _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            final String _tmpAddress;
            _tmpAddress = _cursor.getString(_cursorIndexOfAddress);
            final boolean _tmpIsActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final Long _tmpRemoteId;
            if (_cursor.isNull(_cursorIndexOfRemoteId)) {
              _tmpRemoteId = null;
            } else {
              _tmpRemoteId = _cursor.getLong(_cursorIndexOfRemoteId);
            }
            final String _tmpRemoteCode;
            _tmpRemoteCode = _cursor.getString(_cursorIndexOfRemoteCode);
            final String _tmpMobileUuid;
            _tmpMobileUuid = _cursor.getString(_cursorIndexOfMobileUuid);
            final String _tmpZone;
            _tmpZone = _cursor.getString(_cursorIndexOfZone);
            final String _tmpRoute;
            _tmpRoute = _cursor.getString(_cursorIndexOfRoute);
            final SyncStatus _tmpSyncStatus;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfSyncStatus);
            _tmpSyncStatus = __converters.toSyncStatus(_tmp_1);
            final String _tmpSyncError;
            _tmpSyncError = _cursor.getString(_cursorIndexOfSyncError);
            final String _tmpRemoteUpdatedAt;
            _tmpRemoteUpdatedAt = _cursor.getString(_cursorIndexOfRemoteUpdatedAt);
            final BigDecimal _tmpCxcBalance;
            final String _tmp_2;
            if (_cursor.isNull(_cursorIndexOfCxcBalance)) {
              _tmp_2 = null;
            } else {
              _tmp_2 = _cursor.getString(_cursorIndexOfCxcBalance);
            }
            final BigDecimal _tmp_3 = __converters.toBigDecimal(_tmp_2);
            if (_tmp_3 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpCxcBalance = _tmp_3;
            }
            final BigDecimal _tmpCreditLimit;
            final String _tmp_4;
            if (_cursor.isNull(_cursorIndexOfCreditLimit)) {
              _tmp_4 = null;
            } else {
              _tmp_4 = _cursor.getString(_cursorIndexOfCreditLimit);
            }
            final BigDecimal _tmp_5 = __converters.toBigDecimal(_tmp_4);
            if (_tmp_5 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpCreditLimit = _tmp_5;
            }
            final BigDecimal _tmpDiscountPercent;
            final String _tmp_6;
            if (_cursor.isNull(_cursorIndexOfDiscountPercent)) {
              _tmp_6 = null;
            } else {
              _tmp_6 = _cursor.getString(_cursorIndexOfDiscountPercent);
            }
            final BigDecimal _tmp_7 = __converters.toBigDecimal(_tmp_6);
            if (_tmp_7 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpDiscountPercent = _tmp_7;
            }
            final boolean _tmpIsCashOnly;
            final int _tmp_8;
            _tmp_8 = _cursor.getInt(_cursorIndexOfIsCashOnly);
            _tmpIsCashOnly = _tmp_8 != 0;
            _result = new CustomerEntity(_tmpId,_tmpName,_tmpIdentityOrRtn,_tmpPhone,_tmpAddress,_tmpIsActive,_tmpCreatedAt,_tmpRemoteId,_tmpRemoteCode,_tmpMobileUuid,_tmpZone,_tmpRoute,_tmpSyncStatus,_tmpSyncError,_tmpRemoteUpdatedAt,_tmpCxcBalance,_tmpCreditLimit,_tmpDiscountPercent,_tmpIsCashOnly);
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
  public Object getByMobileUuid(final String mobileUuid,
      final Continuation<? super CustomerEntity> $completion) {
    final String _sql = "SELECT * FROM customers WHERE mobileUuid = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, mobileUuid);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<CustomerEntity>() {
      @Override
      @Nullable
      public CustomerEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfIdentityOrRtn = CursorUtil.getColumnIndexOrThrow(_cursor, "identityOrRtn");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "address");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
          final int _cursorIndexOfRemoteCode = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteCode");
          final int _cursorIndexOfMobileUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "mobileUuid");
          final int _cursorIndexOfZone = CursorUtil.getColumnIndexOrThrow(_cursor, "zone");
          final int _cursorIndexOfRoute = CursorUtil.getColumnIndexOrThrow(_cursor, "route");
          final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "syncStatus");
          final int _cursorIndexOfSyncError = CursorUtil.getColumnIndexOrThrow(_cursor, "syncError");
          final int _cursorIndexOfRemoteUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteUpdatedAt");
          final int _cursorIndexOfCxcBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "cxcBalance");
          final int _cursorIndexOfCreditLimit = CursorUtil.getColumnIndexOrThrow(_cursor, "creditLimit");
          final int _cursorIndexOfDiscountPercent = CursorUtil.getColumnIndexOrThrow(_cursor, "discountPercent");
          final int _cursorIndexOfIsCashOnly = CursorUtil.getColumnIndexOrThrow(_cursor, "isCashOnly");
          final CustomerEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpIdentityOrRtn;
            _tmpIdentityOrRtn = _cursor.getString(_cursorIndexOfIdentityOrRtn);
            final String _tmpPhone;
            _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            final String _tmpAddress;
            _tmpAddress = _cursor.getString(_cursorIndexOfAddress);
            final boolean _tmpIsActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final Long _tmpRemoteId;
            if (_cursor.isNull(_cursorIndexOfRemoteId)) {
              _tmpRemoteId = null;
            } else {
              _tmpRemoteId = _cursor.getLong(_cursorIndexOfRemoteId);
            }
            final String _tmpRemoteCode;
            _tmpRemoteCode = _cursor.getString(_cursorIndexOfRemoteCode);
            final String _tmpMobileUuid;
            _tmpMobileUuid = _cursor.getString(_cursorIndexOfMobileUuid);
            final String _tmpZone;
            _tmpZone = _cursor.getString(_cursorIndexOfZone);
            final String _tmpRoute;
            _tmpRoute = _cursor.getString(_cursorIndexOfRoute);
            final SyncStatus _tmpSyncStatus;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfSyncStatus);
            _tmpSyncStatus = __converters.toSyncStatus(_tmp_1);
            final String _tmpSyncError;
            _tmpSyncError = _cursor.getString(_cursorIndexOfSyncError);
            final String _tmpRemoteUpdatedAt;
            _tmpRemoteUpdatedAt = _cursor.getString(_cursorIndexOfRemoteUpdatedAt);
            final BigDecimal _tmpCxcBalance;
            final String _tmp_2;
            if (_cursor.isNull(_cursorIndexOfCxcBalance)) {
              _tmp_2 = null;
            } else {
              _tmp_2 = _cursor.getString(_cursorIndexOfCxcBalance);
            }
            final BigDecimal _tmp_3 = __converters.toBigDecimal(_tmp_2);
            if (_tmp_3 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpCxcBalance = _tmp_3;
            }
            final BigDecimal _tmpCreditLimit;
            final String _tmp_4;
            if (_cursor.isNull(_cursorIndexOfCreditLimit)) {
              _tmp_4 = null;
            } else {
              _tmp_4 = _cursor.getString(_cursorIndexOfCreditLimit);
            }
            final BigDecimal _tmp_5 = __converters.toBigDecimal(_tmp_4);
            if (_tmp_5 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpCreditLimit = _tmp_5;
            }
            final BigDecimal _tmpDiscountPercent;
            final String _tmp_6;
            if (_cursor.isNull(_cursorIndexOfDiscountPercent)) {
              _tmp_6 = null;
            } else {
              _tmp_6 = _cursor.getString(_cursorIndexOfDiscountPercent);
            }
            final BigDecimal _tmp_7 = __converters.toBigDecimal(_tmp_6);
            if (_tmp_7 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpDiscountPercent = _tmp_7;
            }
            final boolean _tmpIsCashOnly;
            final int _tmp_8;
            _tmp_8 = _cursor.getInt(_cursorIndexOfIsCashOnly);
            _tmpIsCashOnly = _tmp_8 != 0;
            _result = new CustomerEntity(_tmpId,_tmpName,_tmpIdentityOrRtn,_tmpPhone,_tmpAddress,_tmpIsActive,_tmpCreatedAt,_tmpRemoteId,_tmpRemoteCode,_tmpMobileUuid,_tmpZone,_tmpRoute,_tmpSyncStatus,_tmpSyncError,_tmpRemoteUpdatedAt,_tmpCxcBalance,_tmpCreditLimit,_tmpDiscountPercent,_tmpIsCashOnly);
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
  public Object findExactDuplicate(final String name, final String phone,
      final Continuation<? super CustomerEntity> $completion) {
    final String _sql = "SELECT * FROM customers WHERE LOWER(name) = LOWER(?) AND LOWER(phone) = LOWER(?) LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, name);
    _argIndex = 2;
    _statement.bindString(_argIndex, phone);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<CustomerEntity>() {
      @Override
      @Nullable
      public CustomerEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfIdentityOrRtn = CursorUtil.getColumnIndexOrThrow(_cursor, "identityOrRtn");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "address");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
          final int _cursorIndexOfRemoteCode = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteCode");
          final int _cursorIndexOfMobileUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "mobileUuid");
          final int _cursorIndexOfZone = CursorUtil.getColumnIndexOrThrow(_cursor, "zone");
          final int _cursorIndexOfRoute = CursorUtil.getColumnIndexOrThrow(_cursor, "route");
          final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "syncStatus");
          final int _cursorIndexOfSyncError = CursorUtil.getColumnIndexOrThrow(_cursor, "syncError");
          final int _cursorIndexOfRemoteUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteUpdatedAt");
          final int _cursorIndexOfCxcBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "cxcBalance");
          final int _cursorIndexOfCreditLimit = CursorUtil.getColumnIndexOrThrow(_cursor, "creditLimit");
          final int _cursorIndexOfDiscountPercent = CursorUtil.getColumnIndexOrThrow(_cursor, "discountPercent");
          final int _cursorIndexOfIsCashOnly = CursorUtil.getColumnIndexOrThrow(_cursor, "isCashOnly");
          final CustomerEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpIdentityOrRtn;
            _tmpIdentityOrRtn = _cursor.getString(_cursorIndexOfIdentityOrRtn);
            final String _tmpPhone;
            _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            final String _tmpAddress;
            _tmpAddress = _cursor.getString(_cursorIndexOfAddress);
            final boolean _tmpIsActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final Long _tmpRemoteId;
            if (_cursor.isNull(_cursorIndexOfRemoteId)) {
              _tmpRemoteId = null;
            } else {
              _tmpRemoteId = _cursor.getLong(_cursorIndexOfRemoteId);
            }
            final String _tmpRemoteCode;
            _tmpRemoteCode = _cursor.getString(_cursorIndexOfRemoteCode);
            final String _tmpMobileUuid;
            _tmpMobileUuid = _cursor.getString(_cursorIndexOfMobileUuid);
            final String _tmpZone;
            _tmpZone = _cursor.getString(_cursorIndexOfZone);
            final String _tmpRoute;
            _tmpRoute = _cursor.getString(_cursorIndexOfRoute);
            final SyncStatus _tmpSyncStatus;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfSyncStatus);
            _tmpSyncStatus = __converters.toSyncStatus(_tmp_1);
            final String _tmpSyncError;
            _tmpSyncError = _cursor.getString(_cursorIndexOfSyncError);
            final String _tmpRemoteUpdatedAt;
            _tmpRemoteUpdatedAt = _cursor.getString(_cursorIndexOfRemoteUpdatedAt);
            final BigDecimal _tmpCxcBalance;
            final String _tmp_2;
            if (_cursor.isNull(_cursorIndexOfCxcBalance)) {
              _tmp_2 = null;
            } else {
              _tmp_2 = _cursor.getString(_cursorIndexOfCxcBalance);
            }
            final BigDecimal _tmp_3 = __converters.toBigDecimal(_tmp_2);
            if (_tmp_3 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpCxcBalance = _tmp_3;
            }
            final BigDecimal _tmpCreditLimit;
            final String _tmp_4;
            if (_cursor.isNull(_cursorIndexOfCreditLimit)) {
              _tmp_4 = null;
            } else {
              _tmp_4 = _cursor.getString(_cursorIndexOfCreditLimit);
            }
            final BigDecimal _tmp_5 = __converters.toBigDecimal(_tmp_4);
            if (_tmp_5 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpCreditLimit = _tmp_5;
            }
            final BigDecimal _tmpDiscountPercent;
            final String _tmp_6;
            if (_cursor.isNull(_cursorIndexOfDiscountPercent)) {
              _tmp_6 = null;
            } else {
              _tmp_6 = _cursor.getString(_cursorIndexOfDiscountPercent);
            }
            final BigDecimal _tmp_7 = __converters.toBigDecimal(_tmp_6);
            if (_tmp_7 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpDiscountPercent = _tmp_7;
            }
            final boolean _tmpIsCashOnly;
            final int _tmp_8;
            _tmp_8 = _cursor.getInt(_cursorIndexOfIsCashOnly);
            _tmpIsCashOnly = _tmp_8 != 0;
            _result = new CustomerEntity(_tmpId,_tmpName,_tmpIdentityOrRtn,_tmpPhone,_tmpAddress,_tmpIsActive,_tmpCreatedAt,_tmpRemoteId,_tmpRemoteCode,_tmpMobileUuid,_tmpZone,_tmpRoute,_tmpSyncStatus,_tmpSyncError,_tmpRemoteUpdatedAt,_tmpCxcBalance,_tmpCreditLimit,_tmpDiscountPercent,_tmpIsCashOnly);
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
  public Object getPendingSync(final Continuation<? super List<CustomerEntity>> $completion) {
    final String _sql = "SELECT * FROM customers WHERE syncStatus IN ('PENDING', 'ERROR') ORDER BY createdAt ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<CustomerEntity>>() {
      @Override
      @NonNull
      public List<CustomerEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfIdentityOrRtn = CursorUtil.getColumnIndexOrThrow(_cursor, "identityOrRtn");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "address");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
          final int _cursorIndexOfRemoteCode = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteCode");
          final int _cursorIndexOfMobileUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "mobileUuid");
          final int _cursorIndexOfZone = CursorUtil.getColumnIndexOrThrow(_cursor, "zone");
          final int _cursorIndexOfRoute = CursorUtil.getColumnIndexOrThrow(_cursor, "route");
          final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "syncStatus");
          final int _cursorIndexOfSyncError = CursorUtil.getColumnIndexOrThrow(_cursor, "syncError");
          final int _cursorIndexOfRemoteUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteUpdatedAt");
          final int _cursorIndexOfCxcBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "cxcBalance");
          final int _cursorIndexOfCreditLimit = CursorUtil.getColumnIndexOrThrow(_cursor, "creditLimit");
          final int _cursorIndexOfDiscountPercent = CursorUtil.getColumnIndexOrThrow(_cursor, "discountPercent");
          final int _cursorIndexOfIsCashOnly = CursorUtil.getColumnIndexOrThrow(_cursor, "isCashOnly");
          final List<CustomerEntity> _result = new ArrayList<CustomerEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CustomerEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpIdentityOrRtn;
            _tmpIdentityOrRtn = _cursor.getString(_cursorIndexOfIdentityOrRtn);
            final String _tmpPhone;
            _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            final String _tmpAddress;
            _tmpAddress = _cursor.getString(_cursorIndexOfAddress);
            final boolean _tmpIsActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final Long _tmpRemoteId;
            if (_cursor.isNull(_cursorIndexOfRemoteId)) {
              _tmpRemoteId = null;
            } else {
              _tmpRemoteId = _cursor.getLong(_cursorIndexOfRemoteId);
            }
            final String _tmpRemoteCode;
            _tmpRemoteCode = _cursor.getString(_cursorIndexOfRemoteCode);
            final String _tmpMobileUuid;
            _tmpMobileUuid = _cursor.getString(_cursorIndexOfMobileUuid);
            final String _tmpZone;
            _tmpZone = _cursor.getString(_cursorIndexOfZone);
            final String _tmpRoute;
            _tmpRoute = _cursor.getString(_cursorIndexOfRoute);
            final SyncStatus _tmpSyncStatus;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfSyncStatus);
            _tmpSyncStatus = __converters.toSyncStatus(_tmp_1);
            final String _tmpSyncError;
            _tmpSyncError = _cursor.getString(_cursorIndexOfSyncError);
            final String _tmpRemoteUpdatedAt;
            _tmpRemoteUpdatedAt = _cursor.getString(_cursorIndexOfRemoteUpdatedAt);
            final BigDecimal _tmpCxcBalance;
            final String _tmp_2;
            if (_cursor.isNull(_cursorIndexOfCxcBalance)) {
              _tmp_2 = null;
            } else {
              _tmp_2 = _cursor.getString(_cursorIndexOfCxcBalance);
            }
            final BigDecimal _tmp_3 = __converters.toBigDecimal(_tmp_2);
            if (_tmp_3 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpCxcBalance = _tmp_3;
            }
            final BigDecimal _tmpCreditLimit;
            final String _tmp_4;
            if (_cursor.isNull(_cursorIndexOfCreditLimit)) {
              _tmp_4 = null;
            } else {
              _tmp_4 = _cursor.getString(_cursorIndexOfCreditLimit);
            }
            final BigDecimal _tmp_5 = __converters.toBigDecimal(_tmp_4);
            if (_tmp_5 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpCreditLimit = _tmp_5;
            }
            final BigDecimal _tmpDiscountPercent;
            final String _tmp_6;
            if (_cursor.isNull(_cursorIndexOfDiscountPercent)) {
              _tmp_6 = null;
            } else {
              _tmp_6 = _cursor.getString(_cursorIndexOfDiscountPercent);
            }
            final BigDecimal _tmp_7 = __converters.toBigDecimal(_tmp_6);
            if (_tmp_7 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpDiscountPercent = _tmp_7;
            }
            final boolean _tmpIsCashOnly;
            final int _tmp_8;
            _tmp_8 = _cursor.getInt(_cursorIndexOfIsCashOnly);
            _tmpIsCashOnly = _tmp_8 != 0;
            _item = new CustomerEntity(_tmpId,_tmpName,_tmpIdentityOrRtn,_tmpPhone,_tmpAddress,_tmpIsActive,_tmpCreatedAt,_tmpRemoteId,_tmpRemoteCode,_tmpMobileUuid,_tmpZone,_tmpRoute,_tmpSyncStatus,_tmpSyncError,_tmpRemoteUpdatedAt,_tmpCxcBalance,_tmpCreditLimit,_tmpDiscountPercent,_tmpIsCashOnly);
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
  public Flow<Integer> observePendingCount() {
    final String _sql = "SELECT COUNT(*) FROM customers WHERE syncStatus IN ('PENDING', 'ERROR', 'CONFLICT')";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"customers"}, new Callable<Integer>() {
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
  public Object countAll(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM customers";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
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
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object countAssociatedInvoices(final long customerId,
      final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM invoices WHERE customerId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, customerId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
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
