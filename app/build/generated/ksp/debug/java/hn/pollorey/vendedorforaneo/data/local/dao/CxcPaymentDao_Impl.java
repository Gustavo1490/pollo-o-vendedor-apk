package hn.pollorey.vendedorforaneo.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import hn.pollorey.vendedorforaneo.data.local.Converters;
import hn.pollorey.vendedorforaneo.data.local.entity.CxcPaymentEntity;
import hn.pollorey.vendedorforaneo.domain.model.PaymentMethod;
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
public final class CxcPaymentDao_Impl implements CxcPaymentDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<CxcPaymentEntity> __insertionAdapterOfCxcPaymentEntity;

  private final Converters __converters = new Converters();

  private final SharedSQLiteStatement __preparedStmtOfUpdateSyncState;

  public CxcPaymentDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfCxcPaymentEntity = new EntityInsertionAdapter<CxcPaymentEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `cxc_payments` (`id`,`routeId`,`customerId`,`remoteCustomerId`,`customerNameSnapshot`,`clientUuid`,`amount`,`paymentMethod`,`paymentReference`,`bankName`,`notes`,`collectedAt`,`syncStatus`,`syncError`,`syncedAt`,`remotePaymentId`,`remotePaymentCode`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CxcPaymentEntity entity) {
        statement.bindLong(1, entity.getId());
        if (entity.getRouteId() == null) {
          statement.bindNull(2);
        } else {
          statement.bindLong(2, entity.getRouteId());
        }
        if (entity.getCustomerId() == null) {
          statement.bindNull(3);
        } else {
          statement.bindLong(3, entity.getCustomerId());
        }
        if (entity.getRemoteCustomerId() == null) {
          statement.bindNull(4);
        } else {
          statement.bindLong(4, entity.getRemoteCustomerId());
        }
        statement.bindString(5, entity.getCustomerNameSnapshot());
        statement.bindString(6, entity.getClientUuid());
        final String _tmp = __converters.fromBigDecimal(entity.getAmount());
        if (_tmp == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, _tmp);
        }
        final String _tmp_1 = __converters.fromPaymentMethod(entity.getPaymentMethod());
        statement.bindString(8, _tmp_1);
        statement.bindString(9, entity.getPaymentReference());
        statement.bindString(10, entity.getBankName());
        statement.bindString(11, entity.getNotes());
        statement.bindLong(12, entity.getCollectedAt());
        final String _tmp_2 = __converters.fromSyncStatus(entity.getSyncStatus());
        statement.bindString(13, _tmp_2);
        statement.bindString(14, entity.getSyncError());
        if (entity.getSyncedAt() == null) {
          statement.bindNull(15);
        } else {
          statement.bindLong(15, entity.getSyncedAt());
        }
        if (entity.getRemotePaymentId() == null) {
          statement.bindNull(16);
        } else {
          statement.bindLong(16, entity.getRemotePaymentId());
        }
        statement.bindString(17, entity.getRemotePaymentCode());
      }
    };
    this.__preparedStmtOfUpdateSyncState = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "\n"
                + "        UPDATE cxc_payments\n"
                + "        SET syncStatus = ?,\n"
                + "            syncError = ?,\n"
                + "            remotePaymentId = COALESCE(?, remotePaymentId),\n"
                + "            remotePaymentCode = CASE WHEN ? != '' THEN ? ELSE remotePaymentCode END,\n"
                + "            syncedAt = COALESCE(?, syncedAt)\n"
                + "        WHERE id = ?\n"
                + "        ";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final CxcPaymentEntity payment,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfCxcPaymentEntity.insertAndReturnId(payment);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateSyncState(final long id, final SyncStatus status, final String error,
      final Long remotePaymentId, final String remotePaymentCode, final Long syncedAt,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateSyncState.acquire();
        int _argIndex = 1;
        final String _tmp = __converters.fromSyncStatus(status);
        _stmt.bindString(_argIndex, _tmp);
        _argIndex = 2;
        _stmt.bindString(_argIndex, error);
        _argIndex = 3;
        if (remotePaymentId == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindLong(_argIndex, remotePaymentId);
        }
        _argIndex = 4;
        _stmt.bindString(_argIndex, remotePaymentCode);
        _argIndex = 5;
        _stmt.bindString(_argIndex, remotePaymentCode);
        _argIndex = 6;
        if (syncedAt == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindLong(_argIndex, syncedAt);
        }
        _argIndex = 7;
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
          __preparedStmtOfUpdateSyncState.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<CxcPaymentEntity>> observeAll() {
    final String _sql = "SELECT * FROM cxc_payments ORDER BY collectedAt DESC, id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"cxc_payments"}, new Callable<List<CxcPaymentEntity>>() {
      @Override
      @NonNull
      public List<CxcPaymentEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRouteId = CursorUtil.getColumnIndexOrThrow(_cursor, "routeId");
          final int _cursorIndexOfCustomerId = CursorUtil.getColumnIndexOrThrow(_cursor, "customerId");
          final int _cursorIndexOfRemoteCustomerId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteCustomerId");
          final int _cursorIndexOfCustomerNameSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "customerNameSnapshot");
          final int _cursorIndexOfClientUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "clientUuid");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentMethod");
          final int _cursorIndexOfPaymentReference = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentReference");
          final int _cursorIndexOfBankName = CursorUtil.getColumnIndexOrThrow(_cursor, "bankName");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfCollectedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "collectedAt");
          final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "syncStatus");
          final int _cursorIndexOfSyncError = CursorUtil.getColumnIndexOrThrow(_cursor, "syncError");
          final int _cursorIndexOfSyncedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "syncedAt");
          final int _cursorIndexOfRemotePaymentId = CursorUtil.getColumnIndexOrThrow(_cursor, "remotePaymentId");
          final int _cursorIndexOfRemotePaymentCode = CursorUtil.getColumnIndexOrThrow(_cursor, "remotePaymentCode");
          final List<CxcPaymentEntity> _result = new ArrayList<CxcPaymentEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CxcPaymentEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final Long _tmpRouteId;
            if (_cursor.isNull(_cursorIndexOfRouteId)) {
              _tmpRouteId = null;
            } else {
              _tmpRouteId = _cursor.getLong(_cursorIndexOfRouteId);
            }
            final Long _tmpCustomerId;
            if (_cursor.isNull(_cursorIndexOfCustomerId)) {
              _tmpCustomerId = null;
            } else {
              _tmpCustomerId = _cursor.getLong(_cursorIndexOfCustomerId);
            }
            final Long _tmpRemoteCustomerId;
            if (_cursor.isNull(_cursorIndexOfRemoteCustomerId)) {
              _tmpRemoteCustomerId = null;
            } else {
              _tmpRemoteCustomerId = _cursor.getLong(_cursorIndexOfRemoteCustomerId);
            }
            final String _tmpCustomerNameSnapshot;
            _tmpCustomerNameSnapshot = _cursor.getString(_cursorIndexOfCustomerNameSnapshot);
            final String _tmpClientUuid;
            _tmpClientUuid = _cursor.getString(_cursorIndexOfClientUuid);
            final BigDecimal _tmpAmount;
            final String _tmp;
            if (_cursor.isNull(_cursorIndexOfAmount)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getString(_cursorIndexOfAmount);
            }
            final BigDecimal _tmp_1 = __converters.toBigDecimal(_tmp);
            if (_tmp_1 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpAmount = _tmp_1;
            }
            final PaymentMethod _tmpPaymentMethod;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfPaymentMethod);
            _tmpPaymentMethod = __converters.toPaymentMethod(_tmp_2);
            final String _tmpPaymentReference;
            _tmpPaymentReference = _cursor.getString(_cursorIndexOfPaymentReference);
            final String _tmpBankName;
            _tmpBankName = _cursor.getString(_cursorIndexOfBankName);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final long _tmpCollectedAt;
            _tmpCollectedAt = _cursor.getLong(_cursorIndexOfCollectedAt);
            final SyncStatus _tmpSyncStatus;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfSyncStatus);
            _tmpSyncStatus = __converters.toSyncStatus(_tmp_3);
            final String _tmpSyncError;
            _tmpSyncError = _cursor.getString(_cursorIndexOfSyncError);
            final Long _tmpSyncedAt;
            if (_cursor.isNull(_cursorIndexOfSyncedAt)) {
              _tmpSyncedAt = null;
            } else {
              _tmpSyncedAt = _cursor.getLong(_cursorIndexOfSyncedAt);
            }
            final Long _tmpRemotePaymentId;
            if (_cursor.isNull(_cursorIndexOfRemotePaymentId)) {
              _tmpRemotePaymentId = null;
            } else {
              _tmpRemotePaymentId = _cursor.getLong(_cursorIndexOfRemotePaymentId);
            }
            final String _tmpRemotePaymentCode;
            _tmpRemotePaymentCode = _cursor.getString(_cursorIndexOfRemotePaymentCode);
            _item = new CxcPaymentEntity(_tmpId,_tmpRouteId,_tmpCustomerId,_tmpRemoteCustomerId,_tmpCustomerNameSnapshot,_tmpClientUuid,_tmpAmount,_tmpPaymentMethod,_tmpPaymentReference,_tmpBankName,_tmpNotes,_tmpCollectedAt,_tmpSyncStatus,_tmpSyncError,_tmpSyncedAt,_tmpRemotePaymentId,_tmpRemotePaymentCode);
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
  public Flow<Integer> observePendingCount() {
    final String _sql = "SELECT COUNT(*) FROM cxc_payments WHERE syncStatus IN ('PENDING', 'SYNCING', 'ERROR')";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"cxc_payments"}, new Callable<Integer>() {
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
  public Object getPendingSync(final Continuation<? super List<CxcPaymentEntity>> $completion) {
    final String _sql = "SELECT * FROM cxc_payments WHERE syncStatus IN ('PENDING', 'ERROR') ORDER BY collectedAt ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<CxcPaymentEntity>>() {
      @Override
      @NonNull
      public List<CxcPaymentEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRouteId = CursorUtil.getColumnIndexOrThrow(_cursor, "routeId");
          final int _cursorIndexOfCustomerId = CursorUtil.getColumnIndexOrThrow(_cursor, "customerId");
          final int _cursorIndexOfRemoteCustomerId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteCustomerId");
          final int _cursorIndexOfCustomerNameSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "customerNameSnapshot");
          final int _cursorIndexOfClientUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "clientUuid");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentMethod");
          final int _cursorIndexOfPaymentReference = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentReference");
          final int _cursorIndexOfBankName = CursorUtil.getColumnIndexOrThrow(_cursor, "bankName");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfCollectedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "collectedAt");
          final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "syncStatus");
          final int _cursorIndexOfSyncError = CursorUtil.getColumnIndexOrThrow(_cursor, "syncError");
          final int _cursorIndexOfSyncedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "syncedAt");
          final int _cursorIndexOfRemotePaymentId = CursorUtil.getColumnIndexOrThrow(_cursor, "remotePaymentId");
          final int _cursorIndexOfRemotePaymentCode = CursorUtil.getColumnIndexOrThrow(_cursor, "remotePaymentCode");
          final List<CxcPaymentEntity> _result = new ArrayList<CxcPaymentEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CxcPaymentEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final Long _tmpRouteId;
            if (_cursor.isNull(_cursorIndexOfRouteId)) {
              _tmpRouteId = null;
            } else {
              _tmpRouteId = _cursor.getLong(_cursorIndexOfRouteId);
            }
            final Long _tmpCustomerId;
            if (_cursor.isNull(_cursorIndexOfCustomerId)) {
              _tmpCustomerId = null;
            } else {
              _tmpCustomerId = _cursor.getLong(_cursorIndexOfCustomerId);
            }
            final Long _tmpRemoteCustomerId;
            if (_cursor.isNull(_cursorIndexOfRemoteCustomerId)) {
              _tmpRemoteCustomerId = null;
            } else {
              _tmpRemoteCustomerId = _cursor.getLong(_cursorIndexOfRemoteCustomerId);
            }
            final String _tmpCustomerNameSnapshot;
            _tmpCustomerNameSnapshot = _cursor.getString(_cursorIndexOfCustomerNameSnapshot);
            final String _tmpClientUuid;
            _tmpClientUuid = _cursor.getString(_cursorIndexOfClientUuid);
            final BigDecimal _tmpAmount;
            final String _tmp;
            if (_cursor.isNull(_cursorIndexOfAmount)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getString(_cursorIndexOfAmount);
            }
            final BigDecimal _tmp_1 = __converters.toBigDecimal(_tmp);
            if (_tmp_1 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpAmount = _tmp_1;
            }
            final PaymentMethod _tmpPaymentMethod;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfPaymentMethod);
            _tmpPaymentMethod = __converters.toPaymentMethod(_tmp_2);
            final String _tmpPaymentReference;
            _tmpPaymentReference = _cursor.getString(_cursorIndexOfPaymentReference);
            final String _tmpBankName;
            _tmpBankName = _cursor.getString(_cursorIndexOfBankName);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final long _tmpCollectedAt;
            _tmpCollectedAt = _cursor.getLong(_cursorIndexOfCollectedAt);
            final SyncStatus _tmpSyncStatus;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfSyncStatus);
            _tmpSyncStatus = __converters.toSyncStatus(_tmp_3);
            final String _tmpSyncError;
            _tmpSyncError = _cursor.getString(_cursorIndexOfSyncError);
            final Long _tmpSyncedAt;
            if (_cursor.isNull(_cursorIndexOfSyncedAt)) {
              _tmpSyncedAt = null;
            } else {
              _tmpSyncedAt = _cursor.getLong(_cursorIndexOfSyncedAt);
            }
            final Long _tmpRemotePaymentId;
            if (_cursor.isNull(_cursorIndexOfRemotePaymentId)) {
              _tmpRemotePaymentId = null;
            } else {
              _tmpRemotePaymentId = _cursor.getLong(_cursorIndexOfRemotePaymentId);
            }
            final String _tmpRemotePaymentCode;
            _tmpRemotePaymentCode = _cursor.getString(_cursorIndexOfRemotePaymentCode);
            _item = new CxcPaymentEntity(_tmpId,_tmpRouteId,_tmpCustomerId,_tmpRemoteCustomerId,_tmpCustomerNameSnapshot,_tmpClientUuid,_tmpAmount,_tmpPaymentMethod,_tmpPaymentReference,_tmpBankName,_tmpNotes,_tmpCollectedAt,_tmpSyncStatus,_tmpSyncError,_tmpSyncedAt,_tmpRemotePaymentId,_tmpRemotePaymentCode);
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
