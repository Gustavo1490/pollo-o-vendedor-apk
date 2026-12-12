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
import hn.pollorey.vendedorforaneo.data.local.entity.ProductEntity;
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
public final class ProductDao_Impl implements ProductDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ProductEntity> __insertionAdapterOfProductEntity;

  private final Converters __converters = new Converters();

  private final EntityInsertionAdapter<ProductEntity> __insertionAdapterOfProductEntity_1;

  private final EntityDeletionOrUpdateAdapter<ProductEntity> __updateAdapterOfProductEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteById;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public ProductDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfProductEntity = new EntityInsertionAdapter<ProductEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `products` (`id`,`code`,`name`,`description`,`unitPrice`,`unitOfMeasure`,`isActive`,`createdAt`,`updatedAt`,`remoteId`,`categoryId`,`categoryName`,`unitCode`,`usesDecimals`,`remoteUpdatedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ProductEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getCode());
        statement.bindString(3, entity.getName());
        statement.bindString(4, entity.getDescription());
        final String _tmp = __converters.fromBigDecimal(entity.getUnitPrice());
        if (_tmp == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, _tmp);
        }
        final String _tmp_1 = __converters.fromUnitOfMeasure(entity.getUnitOfMeasure());
        statement.bindString(6, _tmp_1);
        final int _tmp_2 = entity.isActive() ? 1 : 0;
        statement.bindLong(7, _tmp_2);
        statement.bindLong(8, entity.getCreatedAt());
        statement.bindLong(9, entity.getUpdatedAt());
        if (entity.getRemoteId() == null) {
          statement.bindNull(10);
        } else {
          statement.bindLong(10, entity.getRemoteId());
        }
        if (entity.getCategoryId() == null) {
          statement.bindNull(11);
        } else {
          statement.bindLong(11, entity.getCategoryId());
        }
        statement.bindString(12, entity.getCategoryName());
        statement.bindString(13, entity.getUnitCode());
        final int _tmp_3 = entity.getUsesDecimals() ? 1 : 0;
        statement.bindLong(14, _tmp_3);
        statement.bindString(15, entity.getRemoteUpdatedAt());
      }
    };
    this.__insertionAdapterOfProductEntity_1 = new EntityInsertionAdapter<ProductEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `products` (`id`,`code`,`name`,`description`,`unitPrice`,`unitOfMeasure`,`isActive`,`createdAt`,`updatedAt`,`remoteId`,`categoryId`,`categoryName`,`unitCode`,`usesDecimals`,`remoteUpdatedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ProductEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getCode());
        statement.bindString(3, entity.getName());
        statement.bindString(4, entity.getDescription());
        final String _tmp = __converters.fromBigDecimal(entity.getUnitPrice());
        if (_tmp == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, _tmp);
        }
        final String _tmp_1 = __converters.fromUnitOfMeasure(entity.getUnitOfMeasure());
        statement.bindString(6, _tmp_1);
        final int _tmp_2 = entity.isActive() ? 1 : 0;
        statement.bindLong(7, _tmp_2);
        statement.bindLong(8, entity.getCreatedAt());
        statement.bindLong(9, entity.getUpdatedAt());
        if (entity.getRemoteId() == null) {
          statement.bindNull(10);
        } else {
          statement.bindLong(10, entity.getRemoteId());
        }
        if (entity.getCategoryId() == null) {
          statement.bindNull(11);
        } else {
          statement.bindLong(11, entity.getCategoryId());
        }
        statement.bindString(12, entity.getCategoryName());
        statement.bindString(13, entity.getUnitCode());
        final int _tmp_3 = entity.getUsesDecimals() ? 1 : 0;
        statement.bindLong(14, _tmp_3);
        statement.bindString(15, entity.getRemoteUpdatedAt());
      }
    };
    this.__updateAdapterOfProductEntity = new EntityDeletionOrUpdateAdapter<ProductEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `products` SET `id` = ?,`code` = ?,`name` = ?,`description` = ?,`unitPrice` = ?,`unitOfMeasure` = ?,`isActive` = ?,`createdAt` = ?,`updatedAt` = ?,`remoteId` = ?,`categoryId` = ?,`categoryName` = ?,`unitCode` = ?,`usesDecimals` = ?,`remoteUpdatedAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ProductEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getCode());
        statement.bindString(3, entity.getName());
        statement.bindString(4, entity.getDescription());
        final String _tmp = __converters.fromBigDecimal(entity.getUnitPrice());
        if (_tmp == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, _tmp);
        }
        final String _tmp_1 = __converters.fromUnitOfMeasure(entity.getUnitOfMeasure());
        statement.bindString(6, _tmp_1);
        final int _tmp_2 = entity.isActive() ? 1 : 0;
        statement.bindLong(7, _tmp_2);
        statement.bindLong(8, entity.getCreatedAt());
        statement.bindLong(9, entity.getUpdatedAt());
        if (entity.getRemoteId() == null) {
          statement.bindNull(10);
        } else {
          statement.bindLong(10, entity.getRemoteId());
        }
        if (entity.getCategoryId() == null) {
          statement.bindNull(11);
        } else {
          statement.bindLong(11, entity.getCategoryId());
        }
        statement.bindString(12, entity.getCategoryName());
        statement.bindString(13, entity.getUnitCode());
        final int _tmp_3 = entity.getUsesDecimals() ? 1 : 0;
        statement.bindLong(14, _tmp_3);
        statement.bindString(15, entity.getRemoteUpdatedAt());
        statement.bindLong(16, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM products WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM products";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final ProductEntity product, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfProductEntity.insertAndReturnId(product);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertAll(final List<ProductEntity> products,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfProductEntity_1.insert(products);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final ProductEntity product, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfProductEntity.handle(product);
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
  public Flow<List<ProductEntity>> observeAll() {
    final String _sql = "SELECT * FROM products ORDER BY isActive DESC, name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"products"}, new Callable<List<ProductEntity>>() {
      @Override
      @NonNull
      public List<ProductEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCode = CursorUtil.getColumnIndexOrThrow(_cursor, "code");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfUnitPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "unitPrice");
          final int _cursorIndexOfUnitOfMeasure = CursorUtil.getColumnIndexOrThrow(_cursor, "unitOfMeasure");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
          final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryId");
          final int _cursorIndexOfCategoryName = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryName");
          final int _cursorIndexOfUnitCode = CursorUtil.getColumnIndexOrThrow(_cursor, "unitCode");
          final int _cursorIndexOfUsesDecimals = CursorUtil.getColumnIndexOrThrow(_cursor, "usesDecimals");
          final int _cursorIndexOfRemoteUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteUpdatedAt");
          final List<ProductEntity> _result = new ArrayList<ProductEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ProductEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpCode;
            _tmpCode = _cursor.getString(_cursorIndexOfCode);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final BigDecimal _tmpUnitPrice;
            final String _tmp;
            if (_cursor.isNull(_cursorIndexOfUnitPrice)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getString(_cursorIndexOfUnitPrice);
            }
            final BigDecimal _tmp_1 = __converters.toBigDecimal(_tmp);
            if (_tmp_1 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpUnitPrice = _tmp_1;
            }
            final UnitOfMeasure _tmpUnitOfMeasure;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfUnitOfMeasure);
            _tmpUnitOfMeasure = __converters.toUnitOfMeasure(_tmp_2);
            final boolean _tmpIsActive;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp_3 != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final Long _tmpRemoteId;
            if (_cursor.isNull(_cursorIndexOfRemoteId)) {
              _tmpRemoteId = null;
            } else {
              _tmpRemoteId = _cursor.getLong(_cursorIndexOfRemoteId);
            }
            final Long _tmpCategoryId;
            if (_cursor.isNull(_cursorIndexOfCategoryId)) {
              _tmpCategoryId = null;
            } else {
              _tmpCategoryId = _cursor.getLong(_cursorIndexOfCategoryId);
            }
            final String _tmpCategoryName;
            _tmpCategoryName = _cursor.getString(_cursorIndexOfCategoryName);
            final String _tmpUnitCode;
            _tmpUnitCode = _cursor.getString(_cursorIndexOfUnitCode);
            final boolean _tmpUsesDecimals;
            final int _tmp_4;
            _tmp_4 = _cursor.getInt(_cursorIndexOfUsesDecimals);
            _tmpUsesDecimals = _tmp_4 != 0;
            final String _tmpRemoteUpdatedAt;
            _tmpRemoteUpdatedAt = _cursor.getString(_cursorIndexOfRemoteUpdatedAt);
            _item = new ProductEntity(_tmpId,_tmpCode,_tmpName,_tmpDescription,_tmpUnitPrice,_tmpUnitOfMeasure,_tmpIsActive,_tmpCreatedAt,_tmpUpdatedAt,_tmpRemoteId,_tmpCategoryId,_tmpCategoryName,_tmpUnitCode,_tmpUsesDecimals,_tmpRemoteUpdatedAt);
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
  public Flow<List<ProductEntity>> observeActive() {
    final String _sql = "SELECT * FROM products WHERE isActive = 1 ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"products"}, new Callable<List<ProductEntity>>() {
      @Override
      @NonNull
      public List<ProductEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCode = CursorUtil.getColumnIndexOrThrow(_cursor, "code");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfUnitPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "unitPrice");
          final int _cursorIndexOfUnitOfMeasure = CursorUtil.getColumnIndexOrThrow(_cursor, "unitOfMeasure");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
          final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryId");
          final int _cursorIndexOfCategoryName = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryName");
          final int _cursorIndexOfUnitCode = CursorUtil.getColumnIndexOrThrow(_cursor, "unitCode");
          final int _cursorIndexOfUsesDecimals = CursorUtil.getColumnIndexOrThrow(_cursor, "usesDecimals");
          final int _cursorIndexOfRemoteUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteUpdatedAt");
          final List<ProductEntity> _result = new ArrayList<ProductEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ProductEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpCode;
            _tmpCode = _cursor.getString(_cursorIndexOfCode);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final BigDecimal _tmpUnitPrice;
            final String _tmp;
            if (_cursor.isNull(_cursorIndexOfUnitPrice)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getString(_cursorIndexOfUnitPrice);
            }
            final BigDecimal _tmp_1 = __converters.toBigDecimal(_tmp);
            if (_tmp_1 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpUnitPrice = _tmp_1;
            }
            final UnitOfMeasure _tmpUnitOfMeasure;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfUnitOfMeasure);
            _tmpUnitOfMeasure = __converters.toUnitOfMeasure(_tmp_2);
            final boolean _tmpIsActive;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp_3 != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final Long _tmpRemoteId;
            if (_cursor.isNull(_cursorIndexOfRemoteId)) {
              _tmpRemoteId = null;
            } else {
              _tmpRemoteId = _cursor.getLong(_cursorIndexOfRemoteId);
            }
            final Long _tmpCategoryId;
            if (_cursor.isNull(_cursorIndexOfCategoryId)) {
              _tmpCategoryId = null;
            } else {
              _tmpCategoryId = _cursor.getLong(_cursorIndexOfCategoryId);
            }
            final String _tmpCategoryName;
            _tmpCategoryName = _cursor.getString(_cursorIndexOfCategoryName);
            final String _tmpUnitCode;
            _tmpUnitCode = _cursor.getString(_cursorIndexOfUnitCode);
            final boolean _tmpUsesDecimals;
            final int _tmp_4;
            _tmp_4 = _cursor.getInt(_cursorIndexOfUsesDecimals);
            _tmpUsesDecimals = _tmp_4 != 0;
            final String _tmpRemoteUpdatedAt;
            _tmpRemoteUpdatedAt = _cursor.getString(_cursorIndexOfRemoteUpdatedAt);
            _item = new ProductEntity(_tmpId,_tmpCode,_tmpName,_tmpDescription,_tmpUnitPrice,_tmpUnitOfMeasure,_tmpIsActive,_tmpCreatedAt,_tmpUpdatedAt,_tmpRemoteId,_tmpCategoryId,_tmpCategoryName,_tmpUnitCode,_tmpUsesDecimals,_tmpRemoteUpdatedAt);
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
  public Object getById(final long id, final Continuation<? super ProductEntity> $completion) {
    final String _sql = "SELECT * FROM products WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<ProductEntity>() {
      @Override
      @Nullable
      public ProductEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCode = CursorUtil.getColumnIndexOrThrow(_cursor, "code");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfUnitPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "unitPrice");
          final int _cursorIndexOfUnitOfMeasure = CursorUtil.getColumnIndexOrThrow(_cursor, "unitOfMeasure");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
          final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryId");
          final int _cursorIndexOfCategoryName = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryName");
          final int _cursorIndexOfUnitCode = CursorUtil.getColumnIndexOrThrow(_cursor, "unitCode");
          final int _cursorIndexOfUsesDecimals = CursorUtil.getColumnIndexOrThrow(_cursor, "usesDecimals");
          final int _cursorIndexOfRemoteUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteUpdatedAt");
          final ProductEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpCode;
            _tmpCode = _cursor.getString(_cursorIndexOfCode);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final BigDecimal _tmpUnitPrice;
            final String _tmp;
            if (_cursor.isNull(_cursorIndexOfUnitPrice)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getString(_cursorIndexOfUnitPrice);
            }
            final BigDecimal _tmp_1 = __converters.toBigDecimal(_tmp);
            if (_tmp_1 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpUnitPrice = _tmp_1;
            }
            final UnitOfMeasure _tmpUnitOfMeasure;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfUnitOfMeasure);
            _tmpUnitOfMeasure = __converters.toUnitOfMeasure(_tmp_2);
            final boolean _tmpIsActive;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp_3 != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final Long _tmpRemoteId;
            if (_cursor.isNull(_cursorIndexOfRemoteId)) {
              _tmpRemoteId = null;
            } else {
              _tmpRemoteId = _cursor.getLong(_cursorIndexOfRemoteId);
            }
            final Long _tmpCategoryId;
            if (_cursor.isNull(_cursorIndexOfCategoryId)) {
              _tmpCategoryId = null;
            } else {
              _tmpCategoryId = _cursor.getLong(_cursorIndexOfCategoryId);
            }
            final String _tmpCategoryName;
            _tmpCategoryName = _cursor.getString(_cursorIndexOfCategoryName);
            final String _tmpUnitCode;
            _tmpUnitCode = _cursor.getString(_cursorIndexOfUnitCode);
            final boolean _tmpUsesDecimals;
            final int _tmp_4;
            _tmp_4 = _cursor.getInt(_cursorIndexOfUsesDecimals);
            _tmpUsesDecimals = _tmp_4 != 0;
            final String _tmpRemoteUpdatedAt;
            _tmpRemoteUpdatedAt = _cursor.getString(_cursorIndexOfRemoteUpdatedAt);
            _result = new ProductEntity(_tmpId,_tmpCode,_tmpName,_tmpDescription,_tmpUnitPrice,_tmpUnitOfMeasure,_tmpIsActive,_tmpCreatedAt,_tmpUpdatedAt,_tmpRemoteId,_tmpCategoryId,_tmpCategoryName,_tmpUnitCode,_tmpUsesDecimals,_tmpRemoteUpdatedAt);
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
      final Continuation<? super ProductEntity> $completion) {
    final String _sql = "SELECT * FROM products WHERE remoteId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, remoteId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<ProductEntity>() {
      @Override
      @Nullable
      public ProductEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCode = CursorUtil.getColumnIndexOrThrow(_cursor, "code");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfUnitPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "unitPrice");
          final int _cursorIndexOfUnitOfMeasure = CursorUtil.getColumnIndexOrThrow(_cursor, "unitOfMeasure");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
          final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryId");
          final int _cursorIndexOfCategoryName = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryName");
          final int _cursorIndexOfUnitCode = CursorUtil.getColumnIndexOrThrow(_cursor, "unitCode");
          final int _cursorIndexOfUsesDecimals = CursorUtil.getColumnIndexOrThrow(_cursor, "usesDecimals");
          final int _cursorIndexOfRemoteUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteUpdatedAt");
          final ProductEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpCode;
            _tmpCode = _cursor.getString(_cursorIndexOfCode);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final BigDecimal _tmpUnitPrice;
            final String _tmp;
            if (_cursor.isNull(_cursorIndexOfUnitPrice)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getString(_cursorIndexOfUnitPrice);
            }
            final BigDecimal _tmp_1 = __converters.toBigDecimal(_tmp);
            if (_tmp_1 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpUnitPrice = _tmp_1;
            }
            final UnitOfMeasure _tmpUnitOfMeasure;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfUnitOfMeasure);
            _tmpUnitOfMeasure = __converters.toUnitOfMeasure(_tmp_2);
            final boolean _tmpIsActive;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp_3 != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final Long _tmpRemoteId;
            if (_cursor.isNull(_cursorIndexOfRemoteId)) {
              _tmpRemoteId = null;
            } else {
              _tmpRemoteId = _cursor.getLong(_cursorIndexOfRemoteId);
            }
            final Long _tmpCategoryId;
            if (_cursor.isNull(_cursorIndexOfCategoryId)) {
              _tmpCategoryId = null;
            } else {
              _tmpCategoryId = _cursor.getLong(_cursorIndexOfCategoryId);
            }
            final String _tmpCategoryName;
            _tmpCategoryName = _cursor.getString(_cursorIndexOfCategoryName);
            final String _tmpUnitCode;
            _tmpUnitCode = _cursor.getString(_cursorIndexOfUnitCode);
            final boolean _tmpUsesDecimals;
            final int _tmp_4;
            _tmp_4 = _cursor.getInt(_cursorIndexOfUsesDecimals);
            _tmpUsesDecimals = _tmp_4 != 0;
            final String _tmpRemoteUpdatedAt;
            _tmpRemoteUpdatedAt = _cursor.getString(_cursorIndexOfRemoteUpdatedAt);
            _result = new ProductEntity(_tmpId,_tmpCode,_tmpName,_tmpDescription,_tmpUnitPrice,_tmpUnitOfMeasure,_tmpIsActive,_tmpCreatedAt,_tmpUpdatedAt,_tmpRemoteId,_tmpCategoryId,_tmpCategoryName,_tmpUnitCode,_tmpUsesDecimals,_tmpRemoteUpdatedAt);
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
  public Object getByExactCode(final String code,
      final Continuation<? super ProductEntity> $completion) {
    final String _sql = "SELECT * FROM products WHERE code = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, code);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<ProductEntity>() {
      @Override
      @Nullable
      public ProductEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCode = CursorUtil.getColumnIndexOrThrow(_cursor, "code");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfUnitPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "unitPrice");
          final int _cursorIndexOfUnitOfMeasure = CursorUtil.getColumnIndexOrThrow(_cursor, "unitOfMeasure");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
          final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryId");
          final int _cursorIndexOfCategoryName = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryName");
          final int _cursorIndexOfUnitCode = CursorUtil.getColumnIndexOrThrow(_cursor, "unitCode");
          final int _cursorIndexOfUsesDecimals = CursorUtil.getColumnIndexOrThrow(_cursor, "usesDecimals");
          final int _cursorIndexOfRemoteUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteUpdatedAt");
          final ProductEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpCode;
            _tmpCode = _cursor.getString(_cursorIndexOfCode);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final BigDecimal _tmpUnitPrice;
            final String _tmp;
            if (_cursor.isNull(_cursorIndexOfUnitPrice)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getString(_cursorIndexOfUnitPrice);
            }
            final BigDecimal _tmp_1 = __converters.toBigDecimal(_tmp);
            if (_tmp_1 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpUnitPrice = _tmp_1;
            }
            final UnitOfMeasure _tmpUnitOfMeasure;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfUnitOfMeasure);
            _tmpUnitOfMeasure = __converters.toUnitOfMeasure(_tmp_2);
            final boolean _tmpIsActive;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp_3 != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final Long _tmpRemoteId;
            if (_cursor.isNull(_cursorIndexOfRemoteId)) {
              _tmpRemoteId = null;
            } else {
              _tmpRemoteId = _cursor.getLong(_cursorIndexOfRemoteId);
            }
            final Long _tmpCategoryId;
            if (_cursor.isNull(_cursorIndexOfCategoryId)) {
              _tmpCategoryId = null;
            } else {
              _tmpCategoryId = _cursor.getLong(_cursorIndexOfCategoryId);
            }
            final String _tmpCategoryName;
            _tmpCategoryName = _cursor.getString(_cursorIndexOfCategoryName);
            final String _tmpUnitCode;
            _tmpUnitCode = _cursor.getString(_cursorIndexOfUnitCode);
            final boolean _tmpUsesDecimals;
            final int _tmp_4;
            _tmp_4 = _cursor.getInt(_cursorIndexOfUsesDecimals);
            _tmpUsesDecimals = _tmp_4 != 0;
            final String _tmpRemoteUpdatedAt;
            _tmpRemoteUpdatedAt = _cursor.getString(_cursorIndexOfRemoteUpdatedAt);
            _result = new ProductEntity(_tmpId,_tmpCode,_tmpName,_tmpDescription,_tmpUnitPrice,_tmpUnitOfMeasure,_tmpIsActive,_tmpCreatedAt,_tmpUpdatedAt,_tmpRemoteId,_tmpCategoryId,_tmpCategoryName,_tmpUnitCode,_tmpUsesDecimals,_tmpRemoteUpdatedAt);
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
  public Object getByCode(final String code,
      final Continuation<? super ProductEntity> $completion) {
    final String _sql = "SELECT * FROM products WHERE UPPER(code) = UPPER(?) LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, code);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<ProductEntity>() {
      @Override
      @Nullable
      public ProductEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCode = CursorUtil.getColumnIndexOrThrow(_cursor, "code");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfUnitPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "unitPrice");
          final int _cursorIndexOfUnitOfMeasure = CursorUtil.getColumnIndexOrThrow(_cursor, "unitOfMeasure");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfRemoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteId");
          final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryId");
          final int _cursorIndexOfCategoryName = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryName");
          final int _cursorIndexOfUnitCode = CursorUtil.getColumnIndexOrThrow(_cursor, "unitCode");
          final int _cursorIndexOfUsesDecimals = CursorUtil.getColumnIndexOrThrow(_cursor, "usesDecimals");
          final int _cursorIndexOfRemoteUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteUpdatedAt");
          final ProductEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpCode;
            _tmpCode = _cursor.getString(_cursorIndexOfCode);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final BigDecimal _tmpUnitPrice;
            final String _tmp;
            if (_cursor.isNull(_cursorIndexOfUnitPrice)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getString(_cursorIndexOfUnitPrice);
            }
            final BigDecimal _tmp_1 = __converters.toBigDecimal(_tmp);
            if (_tmp_1 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
            } else {
              _tmpUnitPrice = _tmp_1;
            }
            final UnitOfMeasure _tmpUnitOfMeasure;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfUnitOfMeasure);
            _tmpUnitOfMeasure = __converters.toUnitOfMeasure(_tmp_2);
            final boolean _tmpIsActive;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp_3 != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final Long _tmpRemoteId;
            if (_cursor.isNull(_cursorIndexOfRemoteId)) {
              _tmpRemoteId = null;
            } else {
              _tmpRemoteId = _cursor.getLong(_cursorIndexOfRemoteId);
            }
            final Long _tmpCategoryId;
            if (_cursor.isNull(_cursorIndexOfCategoryId)) {
              _tmpCategoryId = null;
            } else {
              _tmpCategoryId = _cursor.getLong(_cursorIndexOfCategoryId);
            }
            final String _tmpCategoryName;
            _tmpCategoryName = _cursor.getString(_cursorIndexOfCategoryName);
            final String _tmpUnitCode;
            _tmpUnitCode = _cursor.getString(_cursorIndexOfUnitCode);
            final boolean _tmpUsesDecimals;
            final int _tmp_4;
            _tmp_4 = _cursor.getInt(_cursorIndexOfUsesDecimals);
            _tmpUsesDecimals = _tmp_4 != 0;
            final String _tmpRemoteUpdatedAt;
            _tmpRemoteUpdatedAt = _cursor.getString(_cursorIndexOfRemoteUpdatedAt);
            _result = new ProductEntity(_tmpId,_tmpCode,_tmpName,_tmpDescription,_tmpUnitPrice,_tmpUnitOfMeasure,_tmpIsActive,_tmpCreatedAt,_tmpUpdatedAt,_tmpRemoteId,_tmpCategoryId,_tmpCategoryName,_tmpUnitCode,_tmpUsesDecimals,_tmpRemoteUpdatedAt);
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
  public Object countAll(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM products";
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
  public Object countAssociatedRecords(final long productId,
      final Continuation<? super Integer> $completion) {
    final String _sql = "\n"
            + "        SELECT (\n"
            + "            (SELECT COUNT(*) FROM route_load_items WHERE productId = ?) +\n"
            + "            (SELECT COUNT(*) FROM invoice_items WHERE productId = ?) +\n"
            + "            (SELECT COUNT(*) FROM inventory_movements WHERE productId = ?)\n"
            + "        )\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 3);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, productId);
    _argIndex = 2;
    _statement.bindLong(_argIndex, productId);
    _argIndex = 3;
    _statement.bindLong(_argIndex, productId);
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
