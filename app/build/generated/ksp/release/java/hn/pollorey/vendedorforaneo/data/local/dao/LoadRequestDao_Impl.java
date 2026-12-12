package hn.pollorey.vendedorforaneo.data.local.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import hn.pollorey.vendedorforaneo.data.local.entity.LoadRequestEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Long;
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
public final class LoadRequestDao_Impl implements LoadRequestDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<LoadRequestEntity> __insertionAdapterOfLoadRequestEntity;

  public LoadRequestDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfLoadRequestEntity = new EntityInsertionAdapter<LoadRequestEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `load_requests` (`remoteId`,`code`,`mobileUuid`,`vehicleName`,`sellerName`,`requestedRoute`,`requestedRouteLabel`,`approvedRoute`,`approvedRouteLabel`,`workModality`,`workModalityLabel`,`requestedDate`,`observations`,`statusCode`,`statusLabel`,`managementInstructions`,`approvedByName`,`warehouseNotes`,`remoteCargaId`,`linesJson`,`modifiedByManagement`,`updatedAt`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final LoadRequestEntity entity) {
        statement.bindLong(1, entity.getRemoteId());
        statement.bindString(2, entity.getCode());
        statement.bindString(3, entity.getMobileUuid());
        statement.bindString(4, entity.getVehicleName());
        statement.bindString(5, entity.getSellerName());
        statement.bindString(6, entity.getRequestedRoute());
        statement.bindString(7, entity.getRequestedRouteLabel());
        statement.bindString(8, entity.getApprovedRoute());
        statement.bindString(9, entity.getApprovedRouteLabel());
        statement.bindString(10, entity.getWorkModality());
        statement.bindString(11, entity.getWorkModalityLabel());
        statement.bindString(12, entity.getRequestedDate());
        statement.bindString(13, entity.getObservations());
        statement.bindString(14, entity.getStatusCode());
        statement.bindString(15, entity.getStatusLabel());
        statement.bindString(16, entity.getManagementInstructions());
        statement.bindString(17, entity.getApprovedByName());
        statement.bindString(18, entity.getWarehouseNotes());
        if (entity.getRemoteCargaId() == null) {
          statement.bindNull(19);
        } else {
          statement.bindLong(19, entity.getRemoteCargaId());
        }
        statement.bindString(20, entity.getLinesJson());
        final int _tmp = entity.getModifiedByManagement() ? 1 : 0;
        statement.bindLong(21, _tmp);
        statement.bindLong(22, entity.getUpdatedAt());
      }
    };
  }

  @Override
  public Object upsertAll(final List<LoadRequestEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfLoadRequestEntity.insert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsert(final LoadRequestEntity item, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfLoadRequestEntity.insert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<LoadRequestEntity>> observeAll() {
    final String _sql = "SELECT * FROM load_requests ORDER BY requestedDate DESC, remoteId DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"load_requests"}, new Callable<List<LoadRequestEntity>>() {
      @Override
      @NonNull
      public List<LoadRequestEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
          final int _cursorIndexOfCode = CursorUtil.getColumnIndexOrThrow(_cursor, "code");
          final int _cursorIndexOfMobileUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "mobileUuid");
          final int _cursorIndexOfVehicleName = CursorUtil.getColumnIndexOrThrow(_cursor, "vehicleName");
          final int _cursorIndexOfSellerName = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerName");
          final int _cursorIndexOfRequestedRoute = CursorUtil.getColumnIndexOrThrow(_cursor, "requestedRoute");
          final int _cursorIndexOfRequestedRouteLabel = CursorUtil.getColumnIndexOrThrow(_cursor, "requestedRouteLabel");
          final int _cursorIndexOfApprovedRoute = CursorUtil.getColumnIndexOrThrow(_cursor, "approvedRoute");
          final int _cursorIndexOfApprovedRouteLabel = CursorUtil.getColumnIndexOrThrow(_cursor, "approvedRouteLabel");
          final int _cursorIndexOfWorkModality = CursorUtil.getColumnIndexOrThrow(_cursor, "workModality");
          final int _cursorIndexOfWorkModalityLabel = CursorUtil.getColumnIndexOrThrow(_cursor, "workModalityLabel");
          final int _cursorIndexOfRequestedDate = CursorUtil.getColumnIndexOrThrow(_cursor, "requestedDate");
          final int _cursorIndexOfObservations = CursorUtil.getColumnIndexOrThrow(_cursor, "observations");
          final int _cursorIndexOfStatusCode = CursorUtil.getColumnIndexOrThrow(_cursor, "statusCode");
          final int _cursorIndexOfStatusLabel = CursorUtil.getColumnIndexOrThrow(_cursor, "statusLabel");
          final int _cursorIndexOfManagementInstructions = CursorUtil.getColumnIndexOrThrow(_cursor, "managementInstructions");
          final int _cursorIndexOfApprovedByName = CursorUtil.getColumnIndexOrThrow(_cursor, "approvedByName");
          final int _cursorIndexOfWarehouseNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "warehouseNotes");
          final int _cursorIndexOfRemoteCargaId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteCargaId");
          final int _cursorIndexOfLinesJson = CursorUtil.getColumnIndexOrThrow(_cursor, "linesJson");
          final int _cursorIndexOfModifiedByManagement = CursorUtil.getColumnIndexOrThrow(_cursor, "modifiedByManagement");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<LoadRequestEntity> _result = new ArrayList<LoadRequestEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final LoadRequestEntity _item;
            final long _tmpRemoteId;
            _tmpRemoteId = _cursor.getLong(_cursorIndexOfRemoteId);
            final String _tmpCode;
            _tmpCode = _cursor.getString(_cursorIndexOfCode);
            final String _tmpMobileUuid;
            _tmpMobileUuid = _cursor.getString(_cursorIndexOfMobileUuid);
            final String _tmpVehicleName;
            _tmpVehicleName = _cursor.getString(_cursorIndexOfVehicleName);
            final String _tmpSellerName;
            _tmpSellerName = _cursor.getString(_cursorIndexOfSellerName);
            final String _tmpRequestedRoute;
            _tmpRequestedRoute = _cursor.getString(_cursorIndexOfRequestedRoute);
            final String _tmpRequestedRouteLabel;
            _tmpRequestedRouteLabel = _cursor.getString(_cursorIndexOfRequestedRouteLabel);
            final String _tmpApprovedRoute;
            _tmpApprovedRoute = _cursor.getString(_cursorIndexOfApprovedRoute);
            final String _tmpApprovedRouteLabel;
            _tmpApprovedRouteLabel = _cursor.getString(_cursorIndexOfApprovedRouteLabel);
            final String _tmpWorkModality;
            _tmpWorkModality = _cursor.getString(_cursorIndexOfWorkModality);
            final String _tmpWorkModalityLabel;
            _tmpWorkModalityLabel = _cursor.getString(_cursorIndexOfWorkModalityLabel);
            final String _tmpRequestedDate;
            _tmpRequestedDate = _cursor.getString(_cursorIndexOfRequestedDate);
            final String _tmpObservations;
            _tmpObservations = _cursor.getString(_cursorIndexOfObservations);
            final String _tmpStatusCode;
            _tmpStatusCode = _cursor.getString(_cursorIndexOfStatusCode);
            final String _tmpStatusLabel;
            _tmpStatusLabel = _cursor.getString(_cursorIndexOfStatusLabel);
            final String _tmpManagementInstructions;
            _tmpManagementInstructions = _cursor.getString(_cursorIndexOfManagementInstructions);
            final String _tmpApprovedByName;
            _tmpApprovedByName = _cursor.getString(_cursorIndexOfApprovedByName);
            final String _tmpWarehouseNotes;
            _tmpWarehouseNotes = _cursor.getString(_cursorIndexOfWarehouseNotes);
            final Long _tmpRemoteCargaId;
            if (_cursor.isNull(_cursorIndexOfRemoteCargaId)) {
              _tmpRemoteCargaId = null;
            } else {
              _tmpRemoteCargaId = _cursor.getLong(_cursorIndexOfRemoteCargaId);
            }
            final String _tmpLinesJson;
            _tmpLinesJson = _cursor.getString(_cursorIndexOfLinesJson);
            final boolean _tmpModifiedByManagement;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfModifiedByManagement);
            _tmpModifiedByManagement = _tmp != 0;
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new LoadRequestEntity(_tmpRemoteId,_tmpCode,_tmpMobileUuid,_tmpVehicleName,_tmpSellerName,_tmpRequestedRoute,_tmpRequestedRouteLabel,_tmpApprovedRoute,_tmpApprovedRouteLabel,_tmpWorkModality,_tmpWorkModalityLabel,_tmpRequestedDate,_tmpObservations,_tmpStatusCode,_tmpStatusLabel,_tmpManagementInstructions,_tmpApprovedByName,_tmpWarehouseNotes,_tmpRemoteCargaId,_tmpLinesJson,_tmpModifiedByManagement,_tmpUpdatedAt);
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
  public Flow<Integer> observeActiveCount() {
    final String _sql = "SELECT COUNT(*) FROM load_requests WHERE statusCode IN ('pendiente_aprobacion', 'aprobada', 'en_preparacion', 'pendiente_chequeo_bodega', 'lista_para_salida')";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"load_requests"}, new Callable<Integer>() {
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
