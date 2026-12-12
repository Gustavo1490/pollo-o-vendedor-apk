package hn.pollorey.vendedorforaneo.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import hn.pollorey.vendedorforaneo.data.local.entity.SellerSessionEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class SessionDao_Impl implements SessionDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<SellerSessionEntity> __insertionAdapterOfSellerSessionEntity;

  private final SharedSQLiteStatement __preparedStmtOfLogout;

  public SessionDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfSellerSessionEntity = new EntityInsertionAdapter<SellerSessionEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `seller_sessions` (`id`,`username`,`sellerName`,`vehicleId`,`workDate`,`isLoggedIn`,`lastLoginAt`,`remoteUserId`,`roleCode`,`roleName`,`remoteVehicleId`,`vehicleCode`,`pointOfSaleName`,`permissionsJson`,`offlineAuthorized`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SellerSessionEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getUsername());
        statement.bindString(3, entity.getSellerName());
        statement.bindString(4, entity.getVehicleId());
        statement.bindString(5, entity.getWorkDate());
        final int _tmp = entity.isLoggedIn() ? 1 : 0;
        statement.bindLong(6, _tmp);
        statement.bindLong(7, entity.getLastLoginAt());
        statement.bindLong(8, entity.getRemoteUserId());
        statement.bindString(9, entity.getRoleCode());
        statement.bindString(10, entity.getRoleName());
        statement.bindLong(11, entity.getRemoteVehicleId());
        statement.bindString(12, entity.getVehicleCode());
        statement.bindString(13, entity.getPointOfSaleName());
        statement.bindString(14, entity.getPermissionsJson());
        final int _tmp_1 = entity.getOfflineAuthorized() ? 1 : 0;
        statement.bindLong(15, _tmp_1);
      }
    };
    this.__preparedStmtOfLogout = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE seller_sessions SET isLoggedIn = 0 WHERE id = 1";
        return _query;
      }
    };
  }

  @Override
  public Object upsertSession(final SellerSessionEntity session,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfSellerSessionEntity.insert(session);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object logout(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfLogout.acquire();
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
          __preparedStmtOfLogout.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<SellerSessionEntity> observeSession() {
    final String _sql = "SELECT * FROM seller_sessions WHERE id = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"seller_sessions"}, new Callable<SellerSessionEntity>() {
      @Override
      @Nullable
      public SellerSessionEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfUsername = CursorUtil.getColumnIndexOrThrow(_cursor, "username");
          final int _cursorIndexOfSellerName = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerName");
          final int _cursorIndexOfVehicleId = CursorUtil.getColumnIndexOrThrow(_cursor, "vehicleId");
          final int _cursorIndexOfWorkDate = CursorUtil.getColumnIndexOrThrow(_cursor, "workDate");
          final int _cursorIndexOfIsLoggedIn = CursorUtil.getColumnIndexOrThrow(_cursor, "isLoggedIn");
          final int _cursorIndexOfLastLoginAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastLoginAt");
          final int _cursorIndexOfRemoteUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteUserId");
          final int _cursorIndexOfRoleCode = CursorUtil.getColumnIndexOrThrow(_cursor, "roleCode");
          final int _cursorIndexOfRoleName = CursorUtil.getColumnIndexOrThrow(_cursor, "roleName");
          final int _cursorIndexOfRemoteVehicleId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteVehicleId");
          final int _cursorIndexOfVehicleCode = CursorUtil.getColumnIndexOrThrow(_cursor, "vehicleCode");
          final int _cursorIndexOfPointOfSaleName = CursorUtil.getColumnIndexOrThrow(_cursor, "pointOfSaleName");
          final int _cursorIndexOfPermissionsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "permissionsJson");
          final int _cursorIndexOfOfflineAuthorized = CursorUtil.getColumnIndexOrThrow(_cursor, "offlineAuthorized");
          final SellerSessionEntity _result;
          if (_cursor.moveToFirst()) {
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpUsername;
            _tmpUsername = _cursor.getString(_cursorIndexOfUsername);
            final String _tmpSellerName;
            _tmpSellerName = _cursor.getString(_cursorIndexOfSellerName);
            final String _tmpVehicleId;
            _tmpVehicleId = _cursor.getString(_cursorIndexOfVehicleId);
            final String _tmpWorkDate;
            _tmpWorkDate = _cursor.getString(_cursorIndexOfWorkDate);
            final boolean _tmpIsLoggedIn;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsLoggedIn);
            _tmpIsLoggedIn = _tmp != 0;
            final long _tmpLastLoginAt;
            _tmpLastLoginAt = _cursor.getLong(_cursorIndexOfLastLoginAt);
            final long _tmpRemoteUserId;
            _tmpRemoteUserId = _cursor.getLong(_cursorIndexOfRemoteUserId);
            final String _tmpRoleCode;
            _tmpRoleCode = _cursor.getString(_cursorIndexOfRoleCode);
            final String _tmpRoleName;
            _tmpRoleName = _cursor.getString(_cursorIndexOfRoleName);
            final long _tmpRemoteVehicleId;
            _tmpRemoteVehicleId = _cursor.getLong(_cursorIndexOfRemoteVehicleId);
            final String _tmpVehicleCode;
            _tmpVehicleCode = _cursor.getString(_cursorIndexOfVehicleCode);
            final String _tmpPointOfSaleName;
            _tmpPointOfSaleName = _cursor.getString(_cursorIndexOfPointOfSaleName);
            final String _tmpPermissionsJson;
            _tmpPermissionsJson = _cursor.getString(_cursorIndexOfPermissionsJson);
            final boolean _tmpOfflineAuthorized;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfOfflineAuthorized);
            _tmpOfflineAuthorized = _tmp_1 != 0;
            _result = new SellerSessionEntity(_tmpId,_tmpUsername,_tmpSellerName,_tmpVehicleId,_tmpWorkDate,_tmpIsLoggedIn,_tmpLastLoginAt,_tmpRemoteUserId,_tmpRoleCode,_tmpRoleName,_tmpRemoteVehicleId,_tmpVehicleCode,_tmpPointOfSaleName,_tmpPermissionsJson,_tmpOfflineAuthorized);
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
  public Object getSession(final Continuation<? super SellerSessionEntity> $completion) {
    final String _sql = "SELECT * FROM seller_sessions WHERE id = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<SellerSessionEntity>() {
      @Override
      @Nullable
      public SellerSessionEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfUsername = CursorUtil.getColumnIndexOrThrow(_cursor, "username");
          final int _cursorIndexOfSellerName = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerName");
          final int _cursorIndexOfVehicleId = CursorUtil.getColumnIndexOrThrow(_cursor, "vehicleId");
          final int _cursorIndexOfWorkDate = CursorUtil.getColumnIndexOrThrow(_cursor, "workDate");
          final int _cursorIndexOfIsLoggedIn = CursorUtil.getColumnIndexOrThrow(_cursor, "isLoggedIn");
          final int _cursorIndexOfLastLoginAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastLoginAt");
          final int _cursorIndexOfRemoteUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteUserId");
          final int _cursorIndexOfRoleCode = CursorUtil.getColumnIndexOrThrow(_cursor, "roleCode");
          final int _cursorIndexOfRoleName = CursorUtil.getColumnIndexOrThrow(_cursor, "roleName");
          final int _cursorIndexOfRemoteVehicleId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteVehicleId");
          final int _cursorIndexOfVehicleCode = CursorUtil.getColumnIndexOrThrow(_cursor, "vehicleCode");
          final int _cursorIndexOfPointOfSaleName = CursorUtil.getColumnIndexOrThrow(_cursor, "pointOfSaleName");
          final int _cursorIndexOfPermissionsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "permissionsJson");
          final int _cursorIndexOfOfflineAuthorized = CursorUtil.getColumnIndexOrThrow(_cursor, "offlineAuthorized");
          final SellerSessionEntity _result;
          if (_cursor.moveToFirst()) {
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpUsername;
            _tmpUsername = _cursor.getString(_cursorIndexOfUsername);
            final String _tmpSellerName;
            _tmpSellerName = _cursor.getString(_cursorIndexOfSellerName);
            final String _tmpVehicleId;
            _tmpVehicleId = _cursor.getString(_cursorIndexOfVehicleId);
            final String _tmpWorkDate;
            _tmpWorkDate = _cursor.getString(_cursorIndexOfWorkDate);
            final boolean _tmpIsLoggedIn;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsLoggedIn);
            _tmpIsLoggedIn = _tmp != 0;
            final long _tmpLastLoginAt;
            _tmpLastLoginAt = _cursor.getLong(_cursorIndexOfLastLoginAt);
            final long _tmpRemoteUserId;
            _tmpRemoteUserId = _cursor.getLong(_cursorIndexOfRemoteUserId);
            final String _tmpRoleCode;
            _tmpRoleCode = _cursor.getString(_cursorIndexOfRoleCode);
            final String _tmpRoleName;
            _tmpRoleName = _cursor.getString(_cursorIndexOfRoleName);
            final long _tmpRemoteVehicleId;
            _tmpRemoteVehicleId = _cursor.getLong(_cursorIndexOfRemoteVehicleId);
            final String _tmpVehicleCode;
            _tmpVehicleCode = _cursor.getString(_cursorIndexOfVehicleCode);
            final String _tmpPointOfSaleName;
            _tmpPointOfSaleName = _cursor.getString(_cursorIndexOfPointOfSaleName);
            final String _tmpPermissionsJson;
            _tmpPermissionsJson = _cursor.getString(_cursorIndexOfPermissionsJson);
            final boolean _tmpOfflineAuthorized;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfOfflineAuthorized);
            _tmpOfflineAuthorized = _tmp_1 != 0;
            _result = new SellerSessionEntity(_tmpId,_tmpUsername,_tmpSellerName,_tmpVehicleId,_tmpWorkDate,_tmpIsLoggedIn,_tmpLastLoginAt,_tmpRemoteUserId,_tmpRoleCode,_tmpRoleName,_tmpRemoteVehicleId,_tmpVehicleCode,_tmpPointOfSaleName,_tmpPermissionsJson,_tmpOfflineAuthorized);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
