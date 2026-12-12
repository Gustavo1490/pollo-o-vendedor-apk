package hn.pollorey.vendedorforaneo.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import hn.pollorey.vendedorforaneo.data.local.Converters;
import hn.pollorey.vendedorforaneo.data.local.entity.ManagementTaskEntity;
import hn.pollorey.vendedorforaneo.domain.model.SyncStatus;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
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
public final class ManagementTaskDao_Impl implements ManagementTaskDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ManagementTaskEntity> __insertionAdapterOfManagementTaskEntity;

  private final Converters __converters = new Converters();

  public ManagementTaskDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfManagementTaskEntity = new EntityInsertionAdapter<ManagementTaskEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `management_tasks` (`remoteId`,`code`,`subject`,`description`,`instructions`,`observations`,`routeDestination`,`scheduledDate`,`vehicleName`,`assignedByName`,`statusCode`,`statusLabel`,`sellerResult`,`linesJson`,`pendingStatusSync`,`syncStatus`,`syncError`,`updatedAt`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ManagementTaskEntity entity) {
        statement.bindLong(1, entity.getRemoteId());
        statement.bindString(2, entity.getCode());
        statement.bindString(3, entity.getSubject());
        statement.bindString(4, entity.getDescription());
        statement.bindString(5, entity.getInstructions());
        statement.bindString(6, entity.getObservations());
        statement.bindString(7, entity.getRouteDestination());
        statement.bindString(8, entity.getScheduledDate());
        statement.bindString(9, entity.getVehicleName());
        statement.bindString(10, entity.getAssignedByName());
        statement.bindString(11, entity.getStatusCode());
        statement.bindString(12, entity.getStatusLabel());
        statement.bindString(13, entity.getSellerResult());
        statement.bindString(14, entity.getLinesJson());
        final int _tmp = entity.getPendingStatusSync() ? 1 : 0;
        statement.bindLong(15, _tmp);
        final String _tmp_1 = __converters.fromSyncStatus(entity.getSyncStatus());
        statement.bindString(16, _tmp_1);
        statement.bindString(17, entity.getSyncError());
        statement.bindLong(18, entity.getUpdatedAt());
      }
    };
  }

  @Override
  public Object upsert(final ManagementTaskEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfManagementTaskEntity.insert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<ManagementTaskEntity>> observeAll() {
    final String _sql = "SELECT * FROM management_tasks ORDER BY scheduledDate DESC, remoteId DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"management_tasks"}, new Callable<List<ManagementTaskEntity>>() {
      @Override
      @NonNull
      public List<ManagementTaskEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
          final int _cursorIndexOfCode = CursorUtil.getColumnIndexOrThrow(_cursor, "code");
          final int _cursorIndexOfSubject = CursorUtil.getColumnIndexOrThrow(_cursor, "subject");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfInstructions = CursorUtil.getColumnIndexOrThrow(_cursor, "instructions");
          final int _cursorIndexOfObservations = CursorUtil.getColumnIndexOrThrow(_cursor, "observations");
          final int _cursorIndexOfRouteDestination = CursorUtil.getColumnIndexOrThrow(_cursor, "routeDestination");
          final int _cursorIndexOfScheduledDate = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduledDate");
          final int _cursorIndexOfVehicleName = CursorUtil.getColumnIndexOrThrow(_cursor, "vehicleName");
          final int _cursorIndexOfAssignedByName = CursorUtil.getColumnIndexOrThrow(_cursor, "assignedByName");
          final int _cursorIndexOfStatusCode = CursorUtil.getColumnIndexOrThrow(_cursor, "statusCode");
          final int _cursorIndexOfStatusLabel = CursorUtil.getColumnIndexOrThrow(_cursor, "statusLabel");
          final int _cursorIndexOfSellerResult = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerResult");
          final int _cursorIndexOfLinesJson = CursorUtil.getColumnIndexOrThrow(_cursor, "linesJson");
          final int _cursorIndexOfPendingStatusSync = CursorUtil.getColumnIndexOrThrow(_cursor, "pendingStatusSync");
          final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "syncStatus");
          final int _cursorIndexOfSyncError = CursorUtil.getColumnIndexOrThrow(_cursor, "syncError");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<ManagementTaskEntity> _result = new ArrayList<ManagementTaskEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ManagementTaskEntity _item;
            final long _tmpRemoteId;
            _tmpRemoteId = _cursor.getLong(_cursorIndexOfRemoteId);
            final String _tmpCode;
            _tmpCode = _cursor.getString(_cursorIndexOfCode);
            final String _tmpSubject;
            _tmpSubject = _cursor.getString(_cursorIndexOfSubject);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final String _tmpInstructions;
            _tmpInstructions = _cursor.getString(_cursorIndexOfInstructions);
            final String _tmpObservations;
            _tmpObservations = _cursor.getString(_cursorIndexOfObservations);
            final String _tmpRouteDestination;
            _tmpRouteDestination = _cursor.getString(_cursorIndexOfRouteDestination);
            final String _tmpScheduledDate;
            _tmpScheduledDate = _cursor.getString(_cursorIndexOfScheduledDate);
            final String _tmpVehicleName;
            _tmpVehicleName = _cursor.getString(_cursorIndexOfVehicleName);
            final String _tmpAssignedByName;
            _tmpAssignedByName = _cursor.getString(_cursorIndexOfAssignedByName);
            final String _tmpStatusCode;
            _tmpStatusCode = _cursor.getString(_cursorIndexOfStatusCode);
            final String _tmpStatusLabel;
            _tmpStatusLabel = _cursor.getString(_cursorIndexOfStatusLabel);
            final String _tmpSellerResult;
            _tmpSellerResult = _cursor.getString(_cursorIndexOfSellerResult);
            final String _tmpLinesJson;
            _tmpLinesJson = _cursor.getString(_cursorIndexOfLinesJson);
            final boolean _tmpPendingStatusSync;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfPendingStatusSync);
            _tmpPendingStatusSync = _tmp != 0;
            final SyncStatus _tmpSyncStatus;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfSyncStatus);
            _tmpSyncStatus = __converters.toSyncStatus(_tmp_1);
            final String _tmpSyncError;
            _tmpSyncError = _cursor.getString(_cursorIndexOfSyncError);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new ManagementTaskEntity(_tmpRemoteId,_tmpCode,_tmpSubject,_tmpDescription,_tmpInstructions,_tmpObservations,_tmpRouteDestination,_tmpScheduledDate,_tmpVehicleName,_tmpAssignedByName,_tmpStatusCode,_tmpStatusLabel,_tmpSellerResult,_tmpLinesJson,_tmpPendingStatusSync,_tmpSyncStatus,_tmpSyncError,_tmpUpdatedAt);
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
  public Object getById(final long remoteId,
      final Continuation<? super ManagementTaskEntity> $completion) {
    final String _sql = "SELECT * FROM management_tasks WHERE remoteId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, remoteId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<ManagementTaskEntity>() {
      @Override
      @Nullable
      public ManagementTaskEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
          final int _cursorIndexOfCode = CursorUtil.getColumnIndexOrThrow(_cursor, "code");
          final int _cursorIndexOfSubject = CursorUtil.getColumnIndexOrThrow(_cursor, "subject");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfInstructions = CursorUtil.getColumnIndexOrThrow(_cursor, "instructions");
          final int _cursorIndexOfObservations = CursorUtil.getColumnIndexOrThrow(_cursor, "observations");
          final int _cursorIndexOfRouteDestination = CursorUtil.getColumnIndexOrThrow(_cursor, "routeDestination");
          final int _cursorIndexOfScheduledDate = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduledDate");
          final int _cursorIndexOfVehicleName = CursorUtil.getColumnIndexOrThrow(_cursor, "vehicleName");
          final int _cursorIndexOfAssignedByName = CursorUtil.getColumnIndexOrThrow(_cursor, "assignedByName");
          final int _cursorIndexOfStatusCode = CursorUtil.getColumnIndexOrThrow(_cursor, "statusCode");
          final int _cursorIndexOfStatusLabel = CursorUtil.getColumnIndexOrThrow(_cursor, "statusLabel");
          final int _cursorIndexOfSellerResult = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerResult");
          final int _cursorIndexOfLinesJson = CursorUtil.getColumnIndexOrThrow(_cursor, "linesJson");
          final int _cursorIndexOfPendingStatusSync = CursorUtil.getColumnIndexOrThrow(_cursor, "pendingStatusSync");
          final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "syncStatus");
          final int _cursorIndexOfSyncError = CursorUtil.getColumnIndexOrThrow(_cursor, "syncError");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final ManagementTaskEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpRemoteId;
            _tmpRemoteId = _cursor.getLong(_cursorIndexOfRemoteId);
            final String _tmpCode;
            _tmpCode = _cursor.getString(_cursorIndexOfCode);
            final String _tmpSubject;
            _tmpSubject = _cursor.getString(_cursorIndexOfSubject);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final String _tmpInstructions;
            _tmpInstructions = _cursor.getString(_cursorIndexOfInstructions);
            final String _tmpObservations;
            _tmpObservations = _cursor.getString(_cursorIndexOfObservations);
            final String _tmpRouteDestination;
            _tmpRouteDestination = _cursor.getString(_cursorIndexOfRouteDestination);
            final String _tmpScheduledDate;
            _tmpScheduledDate = _cursor.getString(_cursorIndexOfScheduledDate);
            final String _tmpVehicleName;
            _tmpVehicleName = _cursor.getString(_cursorIndexOfVehicleName);
            final String _tmpAssignedByName;
            _tmpAssignedByName = _cursor.getString(_cursorIndexOfAssignedByName);
            final String _tmpStatusCode;
            _tmpStatusCode = _cursor.getString(_cursorIndexOfStatusCode);
            final String _tmpStatusLabel;
            _tmpStatusLabel = _cursor.getString(_cursorIndexOfStatusLabel);
            final String _tmpSellerResult;
            _tmpSellerResult = _cursor.getString(_cursorIndexOfSellerResult);
            final String _tmpLinesJson;
            _tmpLinesJson = _cursor.getString(_cursorIndexOfLinesJson);
            final boolean _tmpPendingStatusSync;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfPendingStatusSync);
            _tmpPendingStatusSync = _tmp != 0;
            final SyncStatus _tmpSyncStatus;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfSyncStatus);
            _tmpSyncStatus = __converters.toSyncStatus(_tmp_1);
            final String _tmpSyncError;
            _tmpSyncError = _cursor.getString(_cursorIndexOfSyncError);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _result = new ManagementTaskEntity(_tmpRemoteId,_tmpCode,_tmpSubject,_tmpDescription,_tmpInstructions,_tmpObservations,_tmpRouteDestination,_tmpScheduledDate,_tmpVehicleName,_tmpAssignedByName,_tmpStatusCode,_tmpStatusLabel,_tmpSellerResult,_tmpLinesJson,_tmpPendingStatusSync,_tmpSyncStatus,_tmpSyncError,_tmpUpdatedAt);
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
  public Object getPendingStatusUpdates(
      final Continuation<? super List<ManagementTaskEntity>> $completion) {
    final String _sql = "SELECT * FROM management_tasks WHERE pendingStatusSync = 1 ORDER BY updatedAt ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<ManagementTaskEntity>>() {
      @Override
      @NonNull
      public List<ManagementTaskEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
          final int _cursorIndexOfCode = CursorUtil.getColumnIndexOrThrow(_cursor, "code");
          final int _cursorIndexOfSubject = CursorUtil.getColumnIndexOrThrow(_cursor, "subject");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfInstructions = CursorUtil.getColumnIndexOrThrow(_cursor, "instructions");
          final int _cursorIndexOfObservations = CursorUtil.getColumnIndexOrThrow(_cursor, "observations");
          final int _cursorIndexOfRouteDestination = CursorUtil.getColumnIndexOrThrow(_cursor, "routeDestination");
          final int _cursorIndexOfScheduledDate = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduledDate");
          final int _cursorIndexOfVehicleName = CursorUtil.getColumnIndexOrThrow(_cursor, "vehicleName");
          final int _cursorIndexOfAssignedByName = CursorUtil.getColumnIndexOrThrow(_cursor, "assignedByName");
          final int _cursorIndexOfStatusCode = CursorUtil.getColumnIndexOrThrow(_cursor, "statusCode");
          final int _cursorIndexOfStatusLabel = CursorUtil.getColumnIndexOrThrow(_cursor, "statusLabel");
          final int _cursorIndexOfSellerResult = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerResult");
          final int _cursorIndexOfLinesJson = CursorUtil.getColumnIndexOrThrow(_cursor, "linesJson");
          final int _cursorIndexOfPendingStatusSync = CursorUtil.getColumnIndexOrThrow(_cursor, "pendingStatusSync");
          final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "syncStatus");
          final int _cursorIndexOfSyncError = CursorUtil.getColumnIndexOrThrow(_cursor, "syncError");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<ManagementTaskEntity> _result = new ArrayList<ManagementTaskEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ManagementTaskEntity _item;
            final long _tmpRemoteId;
            _tmpRemoteId = _cursor.getLong(_cursorIndexOfRemoteId);
            final String _tmpCode;
            _tmpCode = _cursor.getString(_cursorIndexOfCode);
            final String _tmpSubject;
            _tmpSubject = _cursor.getString(_cursorIndexOfSubject);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final String _tmpInstructions;
            _tmpInstructions = _cursor.getString(_cursorIndexOfInstructions);
            final String _tmpObservations;
            _tmpObservations = _cursor.getString(_cursorIndexOfObservations);
            final String _tmpRouteDestination;
            _tmpRouteDestination = _cursor.getString(_cursorIndexOfRouteDestination);
            final String _tmpScheduledDate;
            _tmpScheduledDate = _cursor.getString(_cursorIndexOfScheduledDate);
            final String _tmpVehicleName;
            _tmpVehicleName = _cursor.getString(_cursorIndexOfVehicleName);
            final String _tmpAssignedByName;
            _tmpAssignedByName = _cursor.getString(_cursorIndexOfAssignedByName);
            final String _tmpStatusCode;
            _tmpStatusCode = _cursor.getString(_cursorIndexOfStatusCode);
            final String _tmpStatusLabel;
            _tmpStatusLabel = _cursor.getString(_cursorIndexOfStatusLabel);
            final String _tmpSellerResult;
            _tmpSellerResult = _cursor.getString(_cursorIndexOfSellerResult);
            final String _tmpLinesJson;
            _tmpLinesJson = _cursor.getString(_cursorIndexOfLinesJson);
            final boolean _tmpPendingStatusSync;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfPendingStatusSync);
            _tmpPendingStatusSync = _tmp != 0;
            final SyncStatus _tmpSyncStatus;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfSyncStatus);
            _tmpSyncStatus = __converters.toSyncStatus(_tmp_1);
            final String _tmpSyncError;
            _tmpSyncError = _cursor.getString(_cursorIndexOfSyncError);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new ManagementTaskEntity(_tmpRemoteId,_tmpCode,_tmpSubject,_tmpDescription,_tmpInstructions,_tmpObservations,_tmpRouteDestination,_tmpScheduledDate,_tmpVehicleName,_tmpAssignedByName,_tmpStatusCode,_tmpStatusLabel,_tmpSellerResult,_tmpLinesJson,_tmpPendingStatusSync,_tmpSyncStatus,_tmpSyncError,_tmpUpdatedAt);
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
  public Flow<Integer> observePendingSyncCount() {
    final String _sql = "SELECT COUNT(*) FROM management_tasks WHERE pendingStatusSync = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"management_tasks"}, new Callable<Integer>() {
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
  public Flow<Integer> observeActiveCount() {
    final String _sql = "SELECT COUNT(*) FROM management_tasks WHERE statusCode IN ('pendiente', 'recibido', 'en_ejecucion')";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"management_tasks"}, new Callable<Integer>() {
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
