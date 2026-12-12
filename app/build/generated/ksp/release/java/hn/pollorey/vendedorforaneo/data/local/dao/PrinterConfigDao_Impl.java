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
import hn.pollorey.vendedorforaneo.data.local.entity.PrinterConfigEntity;
import hn.pollorey.vendedorforaneo.domain.model.PrinterLanguage;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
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
public final class PrinterConfigDao_Impl implements PrinterConfigDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<PrinterConfigEntity> __insertionAdapterOfPrinterConfigEntity;

  private final Converters __converters = new Converters();

  public PrinterConfigDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfPrinterConfigEntity = new EntityInsertionAdapter<PrinterConfigEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `printer_config` (`id`,`deviceName`,`macAddress`,`language`,`paperWidthMm`,`printableWidthDots`,`lastConnectedAt`) VALUES (?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PrinterConfigEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getDeviceName());
        statement.bindString(3, entity.getMacAddress());
        final String _tmp = __converters.fromPrinterLanguage(entity.getLanguage());
        statement.bindString(4, _tmp);
        statement.bindLong(5, entity.getPaperWidthMm());
        statement.bindLong(6, entity.getPrintableWidthDots());
        if (entity.getLastConnectedAt() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getLastConnectedAt());
        }
      }
    };
  }

  @Override
  public Object upsertConfig(final PrinterConfigEntity config,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfPrinterConfigEntity.insert(config);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<PrinterConfigEntity> observeConfig() {
    final String _sql = "SELECT * FROM printer_config WHERE id = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"printer_config"}, new Callable<PrinterConfigEntity>() {
      @Override
      @Nullable
      public PrinterConfigEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDeviceName = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceName");
          final int _cursorIndexOfMacAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "macAddress");
          final int _cursorIndexOfLanguage = CursorUtil.getColumnIndexOrThrow(_cursor, "language");
          final int _cursorIndexOfPaperWidthMm = CursorUtil.getColumnIndexOrThrow(_cursor, "paperWidthMm");
          final int _cursorIndexOfPrintableWidthDots = CursorUtil.getColumnIndexOrThrow(_cursor, "printableWidthDots");
          final int _cursorIndexOfLastConnectedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastConnectedAt");
          final PrinterConfigEntity _result;
          if (_cursor.moveToFirst()) {
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpDeviceName;
            _tmpDeviceName = _cursor.getString(_cursorIndexOfDeviceName);
            final String _tmpMacAddress;
            _tmpMacAddress = _cursor.getString(_cursorIndexOfMacAddress);
            final PrinterLanguage _tmpLanguage;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfLanguage);
            _tmpLanguage = __converters.toPrinterLanguage(_tmp);
            final int _tmpPaperWidthMm;
            _tmpPaperWidthMm = _cursor.getInt(_cursorIndexOfPaperWidthMm);
            final int _tmpPrintableWidthDots;
            _tmpPrintableWidthDots = _cursor.getInt(_cursorIndexOfPrintableWidthDots);
            final Long _tmpLastConnectedAt;
            if (_cursor.isNull(_cursorIndexOfLastConnectedAt)) {
              _tmpLastConnectedAt = null;
            } else {
              _tmpLastConnectedAt = _cursor.getLong(_cursorIndexOfLastConnectedAt);
            }
            _result = new PrinterConfigEntity(_tmpId,_tmpDeviceName,_tmpMacAddress,_tmpLanguage,_tmpPaperWidthMm,_tmpPrintableWidthDots,_tmpLastConnectedAt);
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
  public Object getConfig(final Continuation<? super PrinterConfigEntity> $completion) {
    final String _sql = "SELECT * FROM printer_config WHERE id = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<PrinterConfigEntity>() {
      @Override
      @Nullable
      public PrinterConfigEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDeviceName = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceName");
          final int _cursorIndexOfMacAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "macAddress");
          final int _cursorIndexOfLanguage = CursorUtil.getColumnIndexOrThrow(_cursor, "language");
          final int _cursorIndexOfPaperWidthMm = CursorUtil.getColumnIndexOrThrow(_cursor, "paperWidthMm");
          final int _cursorIndexOfPrintableWidthDots = CursorUtil.getColumnIndexOrThrow(_cursor, "printableWidthDots");
          final int _cursorIndexOfLastConnectedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastConnectedAt");
          final PrinterConfigEntity _result;
          if (_cursor.moveToFirst()) {
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpDeviceName;
            _tmpDeviceName = _cursor.getString(_cursorIndexOfDeviceName);
            final String _tmpMacAddress;
            _tmpMacAddress = _cursor.getString(_cursorIndexOfMacAddress);
            final PrinterLanguage _tmpLanguage;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfLanguage);
            _tmpLanguage = __converters.toPrinterLanguage(_tmp);
            final int _tmpPaperWidthMm;
            _tmpPaperWidthMm = _cursor.getInt(_cursorIndexOfPaperWidthMm);
            final int _tmpPrintableWidthDots;
            _tmpPrintableWidthDots = _cursor.getInt(_cursorIndexOfPrintableWidthDots);
            final Long _tmpLastConnectedAt;
            if (_cursor.isNull(_cursorIndexOfLastConnectedAt)) {
              _tmpLastConnectedAt = null;
            } else {
              _tmpLastConnectedAt = _cursor.getLong(_cursorIndexOfLastConnectedAt);
            }
            _result = new PrinterConfigEntity(_tmpId,_tmpDeviceName,_tmpMacAddress,_tmpLanguage,_tmpPaperWidthMm,_tmpPrintableWidthDots,_tmpLastConnectedAt);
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
