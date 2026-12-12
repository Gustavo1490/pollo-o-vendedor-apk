package hn.pollorey.vendedorforaneo.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.collection.LongSparseArray;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.RelationUtil;
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import hn.pollorey.vendedorforaneo.data.local.Converters;
import hn.pollorey.vendedorforaneo.data.local.entity.InvoiceEntity;
import hn.pollorey.vendedorforaneo.data.local.entity.InvoiceItemEntity;
import hn.pollorey.vendedorforaneo.domain.model.DocumentType;
import hn.pollorey.vendedorforaneo.domain.model.PaymentMethod;
import hn.pollorey.vendedorforaneo.domain.model.PrintStatus;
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
import java.lang.StringBuilder;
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
public final class InvoiceDao_Impl implements InvoiceDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<InvoiceEntity> __insertionAdapterOfInvoiceEntity;

  private final Converters __converters = new Converters();

  private final EntityInsertionAdapter<InvoiceItemEntity> __insertionAdapterOfInvoiceItemEntity;

  private final SharedSQLiteStatement __preparedStmtOfUpdatePrintStatus;

  private final SharedSQLiteStatement __preparedStmtOfUpdateSyncState;

  private final SharedSQLiteStatement __preparedStmtOfLinkRemoteCustomerId;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAllInvoiceItems;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAllInvoices;

  public InvoiceDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfInvoiceEntity = new EntityInsertionAdapter<InvoiceEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `invoices` (`id`,`routeId`,`documentType`,`documentNumber`,`issuedAt`,`sellerName`,`vehicleId`,`customerId`,`customerNameSnapshot`,`customerRtnSnapshot`,`isCounterSale`,`paymentMethod`,`subtotal`,`taxRatePercent`,`taxAmount`,`total`,`printStatus`,`printCount`,`issuerRtnDemo`,`caiDemo`,`authorizedRangeDemo`,`emissionLimitDateDemo`,`clientUuid`,`localSequence`,`deviceId`,`remoteVehicleId`,`remoteTransferId`,`remoteCustomerId`,`customerMobileUuid`,`paymentReference`,`remoteInvoiceId`,`remoteInvoiceCode`,`syncStatus`,`syncError`,`incidentId`,`syncedAt`,`issuedAtIso`,`llevaCai`,`esDocumentoFiscal`,`discountTotal`,`cashReceived`,`changeGiven`,`bankName`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final InvoiceEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getRouteId());
        final String _tmp = __converters.fromDocumentType(entity.getDocumentType());
        statement.bindString(3, _tmp);
        statement.bindString(4, entity.getDocumentNumber());
        statement.bindLong(5, entity.getIssuedAt());
        statement.bindString(6, entity.getSellerName());
        statement.bindString(7, entity.getVehicleId());
        if (entity.getCustomerId() == null) {
          statement.bindNull(8);
        } else {
          statement.bindLong(8, entity.getCustomerId());
        }
        statement.bindString(9, entity.getCustomerNameSnapshot());
        statement.bindString(10, entity.getCustomerRtnSnapshot());
        final int _tmp_1 = entity.isCounterSale() ? 1 : 0;
        statement.bindLong(11, _tmp_1);
        final String _tmp_2 = __converters.fromPaymentMethod(entity.getPaymentMethod());
        statement.bindString(12, _tmp_2);
        final String _tmp_3 = __converters.fromBigDecimal(entity.getSubtotal());
        if (_tmp_3 == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, _tmp_3);
        }
        statement.bindLong(14, entity.getTaxRatePercent());
        final String _tmp_4 = __converters.fromBigDecimal(entity.getTaxAmount());
        if (_tmp_4 == null) {
          statement.bindNull(15);
        } else {
          statement.bindString(15, _tmp_4);
        }
        final String _tmp_5 = __converters.fromBigDecimal(entity.getTotal());
        if (_tmp_5 == null) {
          statement.bindNull(16);
        } else {
          statement.bindString(16, _tmp_5);
        }
        final String _tmp_6 = __converters.fromPrintStatus(entity.getPrintStatus());
        statement.bindString(17, _tmp_6);
        statement.bindLong(18, entity.getPrintCount());
        statement.bindString(19, entity.getIssuerRtnDemo());
        statement.bindString(20, entity.getCaiDemo());
        statement.bindString(21, entity.getAuthorizedRangeDemo());
        statement.bindString(22, entity.getEmissionLimitDateDemo());
        statement.bindString(23, entity.getClientUuid());
        statement.bindLong(24, entity.getLocalSequence());
        statement.bindString(25, entity.getDeviceId());
        if (entity.getRemoteVehicleId() == null) {
          statement.bindNull(26);
        } else {
          statement.bindLong(26, entity.getRemoteVehicleId());
        }
        if (entity.getRemoteTransferId() == null) {
          statement.bindNull(27);
        } else {
          statement.bindLong(27, entity.getRemoteTransferId());
        }
        if (entity.getRemoteCustomerId() == null) {
          statement.bindNull(28);
        } else {
          statement.bindLong(28, entity.getRemoteCustomerId());
        }
        statement.bindString(29, entity.getCustomerMobileUuid());
        statement.bindString(30, entity.getPaymentReference());
        if (entity.getRemoteInvoiceId() == null) {
          statement.bindNull(31);
        } else {
          statement.bindLong(31, entity.getRemoteInvoiceId());
        }
        statement.bindString(32, entity.getRemoteInvoiceCode());
        final String _tmp_7 = __converters.fromSyncStatus(entity.getSyncStatus());
        statement.bindString(33, _tmp_7);
        statement.bindString(34, entity.getSyncError());
        if (entity.getIncidentId() == null) {
          statement.bindNull(35);
        } else {
          statement.bindLong(35, entity.getIncidentId());
        }
        if (entity.getSyncedAt() == null) {
          statement.bindNull(36);
        } else {
          statement.bindLong(36, entity.getSyncedAt());
        }
        statement.bindString(37, entity.getIssuedAtIso());
        final int _tmp_8 = entity.getLlevaCai() ? 1 : 0;
        statement.bindLong(38, _tmp_8);
        final int _tmp_9 = entity.getEsDocumentoFiscal() ? 1 : 0;
        statement.bindLong(39, _tmp_9);
        final String _tmp_10 = __converters.fromBigDecimal(entity.getDiscountTotal());
        if (_tmp_10 == null) {
          statement.bindNull(40);
        } else {
          statement.bindString(40, _tmp_10);
        }
        final String _tmp_11 = __converters.fromBigDecimal(entity.getCashReceived());
        if (_tmp_11 == null) {
          statement.bindNull(41);
        } else {
          statement.bindString(41, _tmp_11);
        }
        final String _tmp_12 = __converters.fromBigDecimal(entity.getChangeGiven());
        if (_tmp_12 == null) {
          statement.bindNull(42);
        } else {
          statement.bindString(42, _tmp_12);
        }
        statement.bindString(43, entity.getBankName());
      }
    };
    this.__insertionAdapterOfInvoiceItemEntity = new EntityInsertionAdapter<InvoiceItemEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `invoice_items` (`id`,`invoiceId`,`productId`,`productCode`,`productName`,`unitOfMeasure`,`quantity`,`unitPrice`,`lineSubtotal`,`lineUuid`,`remoteCargaLineaId`,`remoteProductId`,`categoryName`,`unitCode`,`units`,`pounds`,`discount`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final InvoiceItemEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getInvoiceId());
        statement.bindLong(3, entity.getProductId());
        statement.bindString(4, entity.getProductCode());
        statement.bindString(5, entity.getProductName());
        final String _tmp = __converters.fromUnitOfMeasure(entity.getUnitOfMeasure());
        statement.bindString(6, _tmp);
        final String _tmp_1 = __converters.fromBigDecimal(entity.getQuantity());
        if (_tmp_1 == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, _tmp_1);
        }
        final String _tmp_2 = __converters.fromBigDecimal(entity.getUnitPrice());
        if (_tmp_2 == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, _tmp_2);
        }
        final String _tmp_3 = __converters.fromBigDecimal(entity.getLineSubtotal());
        if (_tmp_3 == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, _tmp_3);
        }
        statement.bindString(10, entity.getLineUuid());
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
        statement.bindString(13, entity.getCategoryName());
        statement.bindString(14, entity.getUnitCode());
        final String _tmp_4 = __converters.fromBigDecimal(entity.getUnits());
        if (_tmp_4 == null) {
          statement.bindNull(15);
        } else {
          statement.bindString(15, _tmp_4);
        }
        final String _tmp_5 = __converters.fromBigDecimal(entity.getPounds());
        if (_tmp_5 == null) {
          statement.bindNull(16);
        } else {
          statement.bindString(16, _tmp_5);
        }
        final String _tmp_6 = __converters.fromBigDecimal(entity.getDiscount());
        if (_tmp_6 == null) {
          statement.bindNull(17);
        } else {
          statement.bindString(17, _tmp_6);
        }
      }
    };
    this.__preparedStmtOfUpdatePrintStatus = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "\n"
                + "        UPDATE invoices\n"
                + "        SET printStatus = ?, printCount = ?\n"
                + "        WHERE id = ?\n"
                + "        ";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateSyncState = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "\n"
                + "        UPDATE invoices\n"
                + "        SET syncStatus = ?,\n"
                + "            syncError = ?,\n"
                + "            remoteInvoiceId = COALESCE(?, remoteInvoiceId),\n"
                + "            remoteInvoiceCode = CASE WHEN ? != '' THEN ? ELSE remoteInvoiceCode END,\n"
                + "            incidentId = COALESCE(?, incidentId),\n"
                + "            syncedAt = COALESCE(?, syncedAt)\n"
                + "        WHERE id = ?\n"
                + "        ";
        return _query;
      }
    };
    this.__preparedStmtOfLinkRemoteCustomerId = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE invoices SET remoteCustomerId = ? WHERE customerId = ? AND remoteCustomerId IS NULL";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAllInvoiceItems = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM invoice_items";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAllInvoices = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM invoices";
        return _query;
      }
    };
  }

  @Override
  public Object insertInvoice(final InvoiceEntity invoice,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfInvoiceEntity.insertAndReturnId(invoice);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertInvoiceItems(final List<InvoiceItemEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfInvoiceItemEntity.insert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updatePrintStatus(final long invoiceId, final PrintStatus status,
      final int printCount, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdatePrintStatus.acquire();
        int _argIndex = 1;
        final String _tmp = __converters.fromPrintStatus(status);
        _stmt.bindString(_argIndex, _tmp);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, printCount);
        _argIndex = 3;
        _stmt.bindLong(_argIndex, invoiceId);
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
          __preparedStmtOfUpdatePrintStatus.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateSyncState(final long invoiceId, final SyncStatus status, final String error,
      final Long remoteId, final String remoteCode, final Long incidentId, final Long syncedAt,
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
        if (remoteId == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindLong(_argIndex, remoteId);
        }
        _argIndex = 4;
        _stmt.bindString(_argIndex, remoteCode);
        _argIndex = 5;
        _stmt.bindString(_argIndex, remoteCode);
        _argIndex = 6;
        if (incidentId == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindLong(_argIndex, incidentId);
        }
        _argIndex = 7;
        if (syncedAt == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindLong(_argIndex, syncedAt);
        }
        _argIndex = 8;
        _stmt.bindLong(_argIndex, invoiceId);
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
  public Object linkRemoteCustomerId(final long localCustomerId, final long remoteCustomerId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfLinkRemoteCustomerId.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, remoteCustomerId);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, localCustomerId);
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
          __preparedStmtOfLinkRemoteCustomerId.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAllInvoiceItems(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAllInvoiceItems.acquire();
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
          __preparedStmtOfDeleteAllInvoiceItems.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAllInvoices(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAllInvoices.acquire();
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
          __preparedStmtOfDeleteAllInvoices.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<InvoiceWithItems>> observeInvoicesForRoute(final long routeId) {
    final String _sql = "SELECT * FROM invoices WHERE routeId = ? ORDER BY issuedAt DESC, id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, routeId);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"invoice_items",
        "invoices"}, new Callable<List<InvoiceWithItems>>() {
      @Override
      @NonNull
      public List<InvoiceWithItems> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfRouteId = CursorUtil.getColumnIndexOrThrow(_cursor, "routeId");
            final int _cursorIndexOfDocumentType = CursorUtil.getColumnIndexOrThrow(_cursor, "documentType");
            final int _cursorIndexOfDocumentNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "documentNumber");
            final int _cursorIndexOfIssuedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "issuedAt");
            final int _cursorIndexOfSellerName = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerName");
            final int _cursorIndexOfVehicleId = CursorUtil.getColumnIndexOrThrow(_cursor, "vehicleId");
            final int _cursorIndexOfCustomerId = CursorUtil.getColumnIndexOrThrow(_cursor, "customerId");
            final int _cursorIndexOfCustomerNameSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "customerNameSnapshot");
            final int _cursorIndexOfCustomerRtnSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "customerRtnSnapshot");
            final int _cursorIndexOfIsCounterSale = CursorUtil.getColumnIndexOrThrow(_cursor, "isCounterSale");
            final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentMethod");
            final int _cursorIndexOfSubtotal = CursorUtil.getColumnIndexOrThrow(_cursor, "subtotal");
            final int _cursorIndexOfTaxRatePercent = CursorUtil.getColumnIndexOrThrow(_cursor, "taxRatePercent");
            final int _cursorIndexOfTaxAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "taxAmount");
            final int _cursorIndexOfTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "total");
            final int _cursorIndexOfPrintStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "printStatus");
            final int _cursorIndexOfPrintCount = CursorUtil.getColumnIndexOrThrow(_cursor, "printCount");
            final int _cursorIndexOfIssuerRtnDemo = CursorUtil.getColumnIndexOrThrow(_cursor, "issuerRtnDemo");
            final int _cursorIndexOfCaiDemo = CursorUtil.getColumnIndexOrThrow(_cursor, "caiDemo");
            final int _cursorIndexOfAuthorizedRangeDemo = CursorUtil.getColumnIndexOrThrow(_cursor, "authorizedRangeDemo");
            final int _cursorIndexOfEmissionLimitDateDemo = CursorUtil.getColumnIndexOrThrow(_cursor, "emissionLimitDateDemo");
            final int _cursorIndexOfClientUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "clientUuid");
            final int _cursorIndexOfLocalSequence = CursorUtil.getColumnIndexOrThrow(_cursor, "localSequence");
            final int _cursorIndexOfDeviceId = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceId");
            final int _cursorIndexOfRemoteVehicleId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteVehicleId");
            final int _cursorIndexOfRemoteTransferId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteTransferId");
            final int _cursorIndexOfRemoteCustomerId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteCustomerId");
            final int _cursorIndexOfCustomerMobileUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "customerMobileUuid");
            final int _cursorIndexOfPaymentReference = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentReference");
            final int _cursorIndexOfRemoteInvoiceId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteInvoiceId");
            final int _cursorIndexOfRemoteInvoiceCode = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteInvoiceCode");
            final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "syncStatus");
            final int _cursorIndexOfSyncError = CursorUtil.getColumnIndexOrThrow(_cursor, "syncError");
            final int _cursorIndexOfIncidentId = CursorUtil.getColumnIndexOrThrow(_cursor, "incidentId");
            final int _cursorIndexOfSyncedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "syncedAt");
            final int _cursorIndexOfIssuedAtIso = CursorUtil.getColumnIndexOrThrow(_cursor, "issuedAtIso");
            final int _cursorIndexOfLlevaCai = CursorUtil.getColumnIndexOrThrow(_cursor, "llevaCai");
            final int _cursorIndexOfEsDocumentoFiscal = CursorUtil.getColumnIndexOrThrow(_cursor, "esDocumentoFiscal");
            final int _cursorIndexOfDiscountTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "discountTotal");
            final int _cursorIndexOfCashReceived = CursorUtil.getColumnIndexOrThrow(_cursor, "cashReceived");
            final int _cursorIndexOfChangeGiven = CursorUtil.getColumnIndexOrThrow(_cursor, "changeGiven");
            final int _cursorIndexOfBankName = CursorUtil.getColumnIndexOrThrow(_cursor, "bankName");
            final LongSparseArray<ArrayList<InvoiceItemEntity>> _collectionItems = new LongSparseArray<ArrayList<InvoiceItemEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionItems.containsKey(_tmpKey)) {
                _collectionItems.put(_tmpKey, new ArrayList<InvoiceItemEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipinvoiceItemsAshnPolloreyVendedorforaneoDataLocalEntityInvoiceItemEntity(_collectionItems);
            final List<InvoiceWithItems> _result = new ArrayList<InvoiceWithItems>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final InvoiceWithItems _item;
              final InvoiceEntity _tmpInvoice;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final long _tmpRouteId;
              _tmpRouteId = _cursor.getLong(_cursorIndexOfRouteId);
              final DocumentType _tmpDocumentType;
              final String _tmp;
              _tmp = _cursor.getString(_cursorIndexOfDocumentType);
              _tmpDocumentType = __converters.toDocumentType(_tmp);
              final String _tmpDocumentNumber;
              _tmpDocumentNumber = _cursor.getString(_cursorIndexOfDocumentNumber);
              final long _tmpIssuedAt;
              _tmpIssuedAt = _cursor.getLong(_cursorIndexOfIssuedAt);
              final String _tmpSellerName;
              _tmpSellerName = _cursor.getString(_cursorIndexOfSellerName);
              final String _tmpVehicleId;
              _tmpVehicleId = _cursor.getString(_cursorIndexOfVehicleId);
              final Long _tmpCustomerId;
              if (_cursor.isNull(_cursorIndexOfCustomerId)) {
                _tmpCustomerId = null;
              } else {
                _tmpCustomerId = _cursor.getLong(_cursorIndexOfCustomerId);
              }
              final String _tmpCustomerNameSnapshot;
              _tmpCustomerNameSnapshot = _cursor.getString(_cursorIndexOfCustomerNameSnapshot);
              final String _tmpCustomerRtnSnapshot;
              _tmpCustomerRtnSnapshot = _cursor.getString(_cursorIndexOfCustomerRtnSnapshot);
              final boolean _tmpIsCounterSale;
              final int _tmp_1;
              _tmp_1 = _cursor.getInt(_cursorIndexOfIsCounterSale);
              _tmpIsCounterSale = _tmp_1 != 0;
              final PaymentMethod _tmpPaymentMethod;
              final String _tmp_2;
              _tmp_2 = _cursor.getString(_cursorIndexOfPaymentMethod);
              _tmpPaymentMethod = __converters.toPaymentMethod(_tmp_2);
              final BigDecimal _tmpSubtotal;
              final String _tmp_3;
              if (_cursor.isNull(_cursorIndexOfSubtotal)) {
                _tmp_3 = null;
              } else {
                _tmp_3 = _cursor.getString(_cursorIndexOfSubtotal);
              }
              final BigDecimal _tmp_4 = __converters.toBigDecimal(_tmp_3);
              if (_tmp_4 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpSubtotal = _tmp_4;
              }
              final int _tmpTaxRatePercent;
              _tmpTaxRatePercent = _cursor.getInt(_cursorIndexOfTaxRatePercent);
              final BigDecimal _tmpTaxAmount;
              final String _tmp_5;
              if (_cursor.isNull(_cursorIndexOfTaxAmount)) {
                _tmp_5 = null;
              } else {
                _tmp_5 = _cursor.getString(_cursorIndexOfTaxAmount);
              }
              final BigDecimal _tmp_6 = __converters.toBigDecimal(_tmp_5);
              if (_tmp_6 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpTaxAmount = _tmp_6;
              }
              final BigDecimal _tmpTotal;
              final String _tmp_7;
              if (_cursor.isNull(_cursorIndexOfTotal)) {
                _tmp_7 = null;
              } else {
                _tmp_7 = _cursor.getString(_cursorIndexOfTotal);
              }
              final BigDecimal _tmp_8 = __converters.toBigDecimal(_tmp_7);
              if (_tmp_8 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpTotal = _tmp_8;
              }
              final PrintStatus _tmpPrintStatus;
              final String _tmp_9;
              _tmp_9 = _cursor.getString(_cursorIndexOfPrintStatus);
              _tmpPrintStatus = __converters.toPrintStatus(_tmp_9);
              final int _tmpPrintCount;
              _tmpPrintCount = _cursor.getInt(_cursorIndexOfPrintCount);
              final String _tmpIssuerRtnDemo;
              _tmpIssuerRtnDemo = _cursor.getString(_cursorIndexOfIssuerRtnDemo);
              final String _tmpCaiDemo;
              _tmpCaiDemo = _cursor.getString(_cursorIndexOfCaiDemo);
              final String _tmpAuthorizedRangeDemo;
              _tmpAuthorizedRangeDemo = _cursor.getString(_cursorIndexOfAuthorizedRangeDemo);
              final String _tmpEmissionLimitDateDemo;
              _tmpEmissionLimitDateDemo = _cursor.getString(_cursorIndexOfEmissionLimitDateDemo);
              final String _tmpClientUuid;
              _tmpClientUuid = _cursor.getString(_cursorIndexOfClientUuid);
              final int _tmpLocalSequence;
              _tmpLocalSequence = _cursor.getInt(_cursorIndexOfLocalSequence);
              final String _tmpDeviceId;
              _tmpDeviceId = _cursor.getString(_cursorIndexOfDeviceId);
              final Long _tmpRemoteVehicleId;
              if (_cursor.isNull(_cursorIndexOfRemoteVehicleId)) {
                _tmpRemoteVehicleId = null;
              } else {
                _tmpRemoteVehicleId = _cursor.getLong(_cursorIndexOfRemoteVehicleId);
              }
              final Long _tmpRemoteTransferId;
              if (_cursor.isNull(_cursorIndexOfRemoteTransferId)) {
                _tmpRemoteTransferId = null;
              } else {
                _tmpRemoteTransferId = _cursor.getLong(_cursorIndexOfRemoteTransferId);
              }
              final Long _tmpRemoteCustomerId;
              if (_cursor.isNull(_cursorIndexOfRemoteCustomerId)) {
                _tmpRemoteCustomerId = null;
              } else {
                _tmpRemoteCustomerId = _cursor.getLong(_cursorIndexOfRemoteCustomerId);
              }
              final String _tmpCustomerMobileUuid;
              _tmpCustomerMobileUuid = _cursor.getString(_cursorIndexOfCustomerMobileUuid);
              final String _tmpPaymentReference;
              _tmpPaymentReference = _cursor.getString(_cursorIndexOfPaymentReference);
              final Long _tmpRemoteInvoiceId;
              if (_cursor.isNull(_cursorIndexOfRemoteInvoiceId)) {
                _tmpRemoteInvoiceId = null;
              } else {
                _tmpRemoteInvoiceId = _cursor.getLong(_cursorIndexOfRemoteInvoiceId);
              }
              final String _tmpRemoteInvoiceCode;
              _tmpRemoteInvoiceCode = _cursor.getString(_cursorIndexOfRemoteInvoiceCode);
              final SyncStatus _tmpSyncStatus;
              final String _tmp_10;
              _tmp_10 = _cursor.getString(_cursorIndexOfSyncStatus);
              _tmpSyncStatus = __converters.toSyncStatus(_tmp_10);
              final String _tmpSyncError;
              _tmpSyncError = _cursor.getString(_cursorIndexOfSyncError);
              final Long _tmpIncidentId;
              if (_cursor.isNull(_cursorIndexOfIncidentId)) {
                _tmpIncidentId = null;
              } else {
                _tmpIncidentId = _cursor.getLong(_cursorIndexOfIncidentId);
              }
              final Long _tmpSyncedAt;
              if (_cursor.isNull(_cursorIndexOfSyncedAt)) {
                _tmpSyncedAt = null;
              } else {
                _tmpSyncedAt = _cursor.getLong(_cursorIndexOfSyncedAt);
              }
              final String _tmpIssuedAtIso;
              _tmpIssuedAtIso = _cursor.getString(_cursorIndexOfIssuedAtIso);
              final boolean _tmpLlevaCai;
              final int _tmp_11;
              _tmp_11 = _cursor.getInt(_cursorIndexOfLlevaCai);
              _tmpLlevaCai = _tmp_11 != 0;
              final boolean _tmpEsDocumentoFiscal;
              final int _tmp_12;
              _tmp_12 = _cursor.getInt(_cursorIndexOfEsDocumentoFiscal);
              _tmpEsDocumentoFiscal = _tmp_12 != 0;
              final BigDecimal _tmpDiscountTotal;
              final String _tmp_13;
              if (_cursor.isNull(_cursorIndexOfDiscountTotal)) {
                _tmp_13 = null;
              } else {
                _tmp_13 = _cursor.getString(_cursorIndexOfDiscountTotal);
              }
              final BigDecimal _tmp_14 = __converters.toBigDecimal(_tmp_13);
              if (_tmp_14 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpDiscountTotal = _tmp_14;
              }
              final BigDecimal _tmpCashReceived;
              final String _tmp_15;
              if (_cursor.isNull(_cursorIndexOfCashReceived)) {
                _tmp_15 = null;
              } else {
                _tmp_15 = _cursor.getString(_cursorIndexOfCashReceived);
              }
              final BigDecimal _tmp_16 = __converters.toBigDecimal(_tmp_15);
              if (_tmp_16 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpCashReceived = _tmp_16;
              }
              final BigDecimal _tmpChangeGiven;
              final String _tmp_17;
              if (_cursor.isNull(_cursorIndexOfChangeGiven)) {
                _tmp_17 = null;
              } else {
                _tmp_17 = _cursor.getString(_cursorIndexOfChangeGiven);
              }
              final BigDecimal _tmp_18 = __converters.toBigDecimal(_tmp_17);
              if (_tmp_18 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpChangeGiven = _tmp_18;
              }
              final String _tmpBankName;
              _tmpBankName = _cursor.getString(_cursorIndexOfBankName);
              _tmpInvoice = new InvoiceEntity(_tmpId,_tmpRouteId,_tmpDocumentType,_tmpDocumentNumber,_tmpIssuedAt,_tmpSellerName,_tmpVehicleId,_tmpCustomerId,_tmpCustomerNameSnapshot,_tmpCustomerRtnSnapshot,_tmpIsCounterSale,_tmpPaymentMethod,_tmpSubtotal,_tmpTaxRatePercent,_tmpTaxAmount,_tmpTotal,_tmpPrintStatus,_tmpPrintCount,_tmpIssuerRtnDemo,_tmpCaiDemo,_tmpAuthorizedRangeDemo,_tmpEmissionLimitDateDemo,_tmpClientUuid,_tmpLocalSequence,_tmpDeviceId,_tmpRemoteVehicleId,_tmpRemoteTransferId,_tmpRemoteCustomerId,_tmpCustomerMobileUuid,_tmpPaymentReference,_tmpRemoteInvoiceId,_tmpRemoteInvoiceCode,_tmpSyncStatus,_tmpSyncError,_tmpIncidentId,_tmpSyncedAt,_tmpIssuedAtIso,_tmpLlevaCai,_tmpEsDocumentoFiscal,_tmpDiscountTotal,_tmpCashReceived,_tmpChangeGiven,_tmpBankName);
              final ArrayList<InvoiceItemEntity> _tmpItemsCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpItemsCollection = _collectionItems.get(_tmpKey_1);
              _item = new InvoiceWithItems(_tmpInvoice,_tmpItemsCollection);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getInvoicesForRoute(final long routeId,
      final Continuation<? super List<InvoiceWithItems>> $completion) {
    final String _sql = "SELECT * FROM invoices WHERE routeId = ? ORDER BY issuedAt DESC, id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, routeId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, true, _cancellationSignal, new Callable<List<InvoiceWithItems>>() {
      @Override
      @NonNull
      public List<InvoiceWithItems> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfRouteId = CursorUtil.getColumnIndexOrThrow(_cursor, "routeId");
            final int _cursorIndexOfDocumentType = CursorUtil.getColumnIndexOrThrow(_cursor, "documentType");
            final int _cursorIndexOfDocumentNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "documentNumber");
            final int _cursorIndexOfIssuedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "issuedAt");
            final int _cursorIndexOfSellerName = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerName");
            final int _cursorIndexOfVehicleId = CursorUtil.getColumnIndexOrThrow(_cursor, "vehicleId");
            final int _cursorIndexOfCustomerId = CursorUtil.getColumnIndexOrThrow(_cursor, "customerId");
            final int _cursorIndexOfCustomerNameSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "customerNameSnapshot");
            final int _cursorIndexOfCustomerRtnSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "customerRtnSnapshot");
            final int _cursorIndexOfIsCounterSale = CursorUtil.getColumnIndexOrThrow(_cursor, "isCounterSale");
            final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentMethod");
            final int _cursorIndexOfSubtotal = CursorUtil.getColumnIndexOrThrow(_cursor, "subtotal");
            final int _cursorIndexOfTaxRatePercent = CursorUtil.getColumnIndexOrThrow(_cursor, "taxRatePercent");
            final int _cursorIndexOfTaxAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "taxAmount");
            final int _cursorIndexOfTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "total");
            final int _cursorIndexOfPrintStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "printStatus");
            final int _cursorIndexOfPrintCount = CursorUtil.getColumnIndexOrThrow(_cursor, "printCount");
            final int _cursorIndexOfIssuerRtnDemo = CursorUtil.getColumnIndexOrThrow(_cursor, "issuerRtnDemo");
            final int _cursorIndexOfCaiDemo = CursorUtil.getColumnIndexOrThrow(_cursor, "caiDemo");
            final int _cursorIndexOfAuthorizedRangeDemo = CursorUtil.getColumnIndexOrThrow(_cursor, "authorizedRangeDemo");
            final int _cursorIndexOfEmissionLimitDateDemo = CursorUtil.getColumnIndexOrThrow(_cursor, "emissionLimitDateDemo");
            final int _cursorIndexOfClientUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "clientUuid");
            final int _cursorIndexOfLocalSequence = CursorUtil.getColumnIndexOrThrow(_cursor, "localSequence");
            final int _cursorIndexOfDeviceId = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceId");
            final int _cursorIndexOfRemoteVehicleId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteVehicleId");
            final int _cursorIndexOfRemoteTransferId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteTransferId");
            final int _cursorIndexOfRemoteCustomerId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteCustomerId");
            final int _cursorIndexOfCustomerMobileUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "customerMobileUuid");
            final int _cursorIndexOfPaymentReference = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentReference");
            final int _cursorIndexOfRemoteInvoiceId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteInvoiceId");
            final int _cursorIndexOfRemoteInvoiceCode = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteInvoiceCode");
            final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "syncStatus");
            final int _cursorIndexOfSyncError = CursorUtil.getColumnIndexOrThrow(_cursor, "syncError");
            final int _cursorIndexOfIncidentId = CursorUtil.getColumnIndexOrThrow(_cursor, "incidentId");
            final int _cursorIndexOfSyncedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "syncedAt");
            final int _cursorIndexOfIssuedAtIso = CursorUtil.getColumnIndexOrThrow(_cursor, "issuedAtIso");
            final int _cursorIndexOfLlevaCai = CursorUtil.getColumnIndexOrThrow(_cursor, "llevaCai");
            final int _cursorIndexOfEsDocumentoFiscal = CursorUtil.getColumnIndexOrThrow(_cursor, "esDocumentoFiscal");
            final int _cursorIndexOfDiscountTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "discountTotal");
            final int _cursorIndexOfCashReceived = CursorUtil.getColumnIndexOrThrow(_cursor, "cashReceived");
            final int _cursorIndexOfChangeGiven = CursorUtil.getColumnIndexOrThrow(_cursor, "changeGiven");
            final int _cursorIndexOfBankName = CursorUtil.getColumnIndexOrThrow(_cursor, "bankName");
            final LongSparseArray<ArrayList<InvoiceItemEntity>> _collectionItems = new LongSparseArray<ArrayList<InvoiceItemEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionItems.containsKey(_tmpKey)) {
                _collectionItems.put(_tmpKey, new ArrayList<InvoiceItemEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipinvoiceItemsAshnPolloreyVendedorforaneoDataLocalEntityInvoiceItemEntity(_collectionItems);
            final List<InvoiceWithItems> _result = new ArrayList<InvoiceWithItems>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final InvoiceWithItems _item;
              final InvoiceEntity _tmpInvoice;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final long _tmpRouteId;
              _tmpRouteId = _cursor.getLong(_cursorIndexOfRouteId);
              final DocumentType _tmpDocumentType;
              final String _tmp;
              _tmp = _cursor.getString(_cursorIndexOfDocumentType);
              _tmpDocumentType = __converters.toDocumentType(_tmp);
              final String _tmpDocumentNumber;
              _tmpDocumentNumber = _cursor.getString(_cursorIndexOfDocumentNumber);
              final long _tmpIssuedAt;
              _tmpIssuedAt = _cursor.getLong(_cursorIndexOfIssuedAt);
              final String _tmpSellerName;
              _tmpSellerName = _cursor.getString(_cursorIndexOfSellerName);
              final String _tmpVehicleId;
              _tmpVehicleId = _cursor.getString(_cursorIndexOfVehicleId);
              final Long _tmpCustomerId;
              if (_cursor.isNull(_cursorIndexOfCustomerId)) {
                _tmpCustomerId = null;
              } else {
                _tmpCustomerId = _cursor.getLong(_cursorIndexOfCustomerId);
              }
              final String _tmpCustomerNameSnapshot;
              _tmpCustomerNameSnapshot = _cursor.getString(_cursorIndexOfCustomerNameSnapshot);
              final String _tmpCustomerRtnSnapshot;
              _tmpCustomerRtnSnapshot = _cursor.getString(_cursorIndexOfCustomerRtnSnapshot);
              final boolean _tmpIsCounterSale;
              final int _tmp_1;
              _tmp_1 = _cursor.getInt(_cursorIndexOfIsCounterSale);
              _tmpIsCounterSale = _tmp_1 != 0;
              final PaymentMethod _tmpPaymentMethod;
              final String _tmp_2;
              _tmp_2 = _cursor.getString(_cursorIndexOfPaymentMethod);
              _tmpPaymentMethod = __converters.toPaymentMethod(_tmp_2);
              final BigDecimal _tmpSubtotal;
              final String _tmp_3;
              if (_cursor.isNull(_cursorIndexOfSubtotal)) {
                _tmp_3 = null;
              } else {
                _tmp_3 = _cursor.getString(_cursorIndexOfSubtotal);
              }
              final BigDecimal _tmp_4 = __converters.toBigDecimal(_tmp_3);
              if (_tmp_4 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpSubtotal = _tmp_4;
              }
              final int _tmpTaxRatePercent;
              _tmpTaxRatePercent = _cursor.getInt(_cursorIndexOfTaxRatePercent);
              final BigDecimal _tmpTaxAmount;
              final String _tmp_5;
              if (_cursor.isNull(_cursorIndexOfTaxAmount)) {
                _tmp_5 = null;
              } else {
                _tmp_5 = _cursor.getString(_cursorIndexOfTaxAmount);
              }
              final BigDecimal _tmp_6 = __converters.toBigDecimal(_tmp_5);
              if (_tmp_6 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpTaxAmount = _tmp_6;
              }
              final BigDecimal _tmpTotal;
              final String _tmp_7;
              if (_cursor.isNull(_cursorIndexOfTotal)) {
                _tmp_7 = null;
              } else {
                _tmp_7 = _cursor.getString(_cursorIndexOfTotal);
              }
              final BigDecimal _tmp_8 = __converters.toBigDecimal(_tmp_7);
              if (_tmp_8 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpTotal = _tmp_8;
              }
              final PrintStatus _tmpPrintStatus;
              final String _tmp_9;
              _tmp_9 = _cursor.getString(_cursorIndexOfPrintStatus);
              _tmpPrintStatus = __converters.toPrintStatus(_tmp_9);
              final int _tmpPrintCount;
              _tmpPrintCount = _cursor.getInt(_cursorIndexOfPrintCount);
              final String _tmpIssuerRtnDemo;
              _tmpIssuerRtnDemo = _cursor.getString(_cursorIndexOfIssuerRtnDemo);
              final String _tmpCaiDemo;
              _tmpCaiDemo = _cursor.getString(_cursorIndexOfCaiDemo);
              final String _tmpAuthorizedRangeDemo;
              _tmpAuthorizedRangeDemo = _cursor.getString(_cursorIndexOfAuthorizedRangeDemo);
              final String _tmpEmissionLimitDateDemo;
              _tmpEmissionLimitDateDemo = _cursor.getString(_cursorIndexOfEmissionLimitDateDemo);
              final String _tmpClientUuid;
              _tmpClientUuid = _cursor.getString(_cursorIndexOfClientUuid);
              final int _tmpLocalSequence;
              _tmpLocalSequence = _cursor.getInt(_cursorIndexOfLocalSequence);
              final String _tmpDeviceId;
              _tmpDeviceId = _cursor.getString(_cursorIndexOfDeviceId);
              final Long _tmpRemoteVehicleId;
              if (_cursor.isNull(_cursorIndexOfRemoteVehicleId)) {
                _tmpRemoteVehicleId = null;
              } else {
                _tmpRemoteVehicleId = _cursor.getLong(_cursorIndexOfRemoteVehicleId);
              }
              final Long _tmpRemoteTransferId;
              if (_cursor.isNull(_cursorIndexOfRemoteTransferId)) {
                _tmpRemoteTransferId = null;
              } else {
                _tmpRemoteTransferId = _cursor.getLong(_cursorIndexOfRemoteTransferId);
              }
              final Long _tmpRemoteCustomerId;
              if (_cursor.isNull(_cursorIndexOfRemoteCustomerId)) {
                _tmpRemoteCustomerId = null;
              } else {
                _tmpRemoteCustomerId = _cursor.getLong(_cursorIndexOfRemoteCustomerId);
              }
              final String _tmpCustomerMobileUuid;
              _tmpCustomerMobileUuid = _cursor.getString(_cursorIndexOfCustomerMobileUuid);
              final String _tmpPaymentReference;
              _tmpPaymentReference = _cursor.getString(_cursorIndexOfPaymentReference);
              final Long _tmpRemoteInvoiceId;
              if (_cursor.isNull(_cursorIndexOfRemoteInvoiceId)) {
                _tmpRemoteInvoiceId = null;
              } else {
                _tmpRemoteInvoiceId = _cursor.getLong(_cursorIndexOfRemoteInvoiceId);
              }
              final String _tmpRemoteInvoiceCode;
              _tmpRemoteInvoiceCode = _cursor.getString(_cursorIndexOfRemoteInvoiceCode);
              final SyncStatus _tmpSyncStatus;
              final String _tmp_10;
              _tmp_10 = _cursor.getString(_cursorIndexOfSyncStatus);
              _tmpSyncStatus = __converters.toSyncStatus(_tmp_10);
              final String _tmpSyncError;
              _tmpSyncError = _cursor.getString(_cursorIndexOfSyncError);
              final Long _tmpIncidentId;
              if (_cursor.isNull(_cursorIndexOfIncidentId)) {
                _tmpIncidentId = null;
              } else {
                _tmpIncidentId = _cursor.getLong(_cursorIndexOfIncidentId);
              }
              final Long _tmpSyncedAt;
              if (_cursor.isNull(_cursorIndexOfSyncedAt)) {
                _tmpSyncedAt = null;
              } else {
                _tmpSyncedAt = _cursor.getLong(_cursorIndexOfSyncedAt);
              }
              final String _tmpIssuedAtIso;
              _tmpIssuedAtIso = _cursor.getString(_cursorIndexOfIssuedAtIso);
              final boolean _tmpLlevaCai;
              final int _tmp_11;
              _tmp_11 = _cursor.getInt(_cursorIndexOfLlevaCai);
              _tmpLlevaCai = _tmp_11 != 0;
              final boolean _tmpEsDocumentoFiscal;
              final int _tmp_12;
              _tmp_12 = _cursor.getInt(_cursorIndexOfEsDocumentoFiscal);
              _tmpEsDocumentoFiscal = _tmp_12 != 0;
              final BigDecimal _tmpDiscountTotal;
              final String _tmp_13;
              if (_cursor.isNull(_cursorIndexOfDiscountTotal)) {
                _tmp_13 = null;
              } else {
                _tmp_13 = _cursor.getString(_cursorIndexOfDiscountTotal);
              }
              final BigDecimal _tmp_14 = __converters.toBigDecimal(_tmp_13);
              if (_tmp_14 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpDiscountTotal = _tmp_14;
              }
              final BigDecimal _tmpCashReceived;
              final String _tmp_15;
              if (_cursor.isNull(_cursorIndexOfCashReceived)) {
                _tmp_15 = null;
              } else {
                _tmp_15 = _cursor.getString(_cursorIndexOfCashReceived);
              }
              final BigDecimal _tmp_16 = __converters.toBigDecimal(_tmp_15);
              if (_tmp_16 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpCashReceived = _tmp_16;
              }
              final BigDecimal _tmpChangeGiven;
              final String _tmp_17;
              if (_cursor.isNull(_cursorIndexOfChangeGiven)) {
                _tmp_17 = null;
              } else {
                _tmp_17 = _cursor.getString(_cursorIndexOfChangeGiven);
              }
              final BigDecimal _tmp_18 = __converters.toBigDecimal(_tmp_17);
              if (_tmp_18 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpChangeGiven = _tmp_18;
              }
              final String _tmpBankName;
              _tmpBankName = _cursor.getString(_cursorIndexOfBankName);
              _tmpInvoice = new InvoiceEntity(_tmpId,_tmpRouteId,_tmpDocumentType,_tmpDocumentNumber,_tmpIssuedAt,_tmpSellerName,_tmpVehicleId,_tmpCustomerId,_tmpCustomerNameSnapshot,_tmpCustomerRtnSnapshot,_tmpIsCounterSale,_tmpPaymentMethod,_tmpSubtotal,_tmpTaxRatePercent,_tmpTaxAmount,_tmpTotal,_tmpPrintStatus,_tmpPrintCount,_tmpIssuerRtnDemo,_tmpCaiDemo,_tmpAuthorizedRangeDemo,_tmpEmissionLimitDateDemo,_tmpClientUuid,_tmpLocalSequence,_tmpDeviceId,_tmpRemoteVehicleId,_tmpRemoteTransferId,_tmpRemoteCustomerId,_tmpCustomerMobileUuid,_tmpPaymentReference,_tmpRemoteInvoiceId,_tmpRemoteInvoiceCode,_tmpSyncStatus,_tmpSyncError,_tmpIncidentId,_tmpSyncedAt,_tmpIssuedAtIso,_tmpLlevaCai,_tmpEsDocumentoFiscal,_tmpDiscountTotal,_tmpCashReceived,_tmpChangeGiven,_tmpBankName);
              final ArrayList<InvoiceItemEntity> _tmpItemsCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpItemsCollection = _collectionItems.get(_tmpKey_1);
              _item = new InvoiceWithItems(_tmpInvoice,_tmpItemsCollection);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
            _statement.release();
          }
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<InvoiceWithItems>> observeAllInvoices() {
    final String _sql = "SELECT * FROM invoices ORDER BY issuedAt DESC, id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"invoice_items",
        "invoices"}, new Callable<List<InvoiceWithItems>>() {
      @Override
      @NonNull
      public List<InvoiceWithItems> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfRouteId = CursorUtil.getColumnIndexOrThrow(_cursor, "routeId");
            final int _cursorIndexOfDocumentType = CursorUtil.getColumnIndexOrThrow(_cursor, "documentType");
            final int _cursorIndexOfDocumentNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "documentNumber");
            final int _cursorIndexOfIssuedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "issuedAt");
            final int _cursorIndexOfSellerName = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerName");
            final int _cursorIndexOfVehicleId = CursorUtil.getColumnIndexOrThrow(_cursor, "vehicleId");
            final int _cursorIndexOfCustomerId = CursorUtil.getColumnIndexOrThrow(_cursor, "customerId");
            final int _cursorIndexOfCustomerNameSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "customerNameSnapshot");
            final int _cursorIndexOfCustomerRtnSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "customerRtnSnapshot");
            final int _cursorIndexOfIsCounterSale = CursorUtil.getColumnIndexOrThrow(_cursor, "isCounterSale");
            final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentMethod");
            final int _cursorIndexOfSubtotal = CursorUtil.getColumnIndexOrThrow(_cursor, "subtotal");
            final int _cursorIndexOfTaxRatePercent = CursorUtil.getColumnIndexOrThrow(_cursor, "taxRatePercent");
            final int _cursorIndexOfTaxAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "taxAmount");
            final int _cursorIndexOfTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "total");
            final int _cursorIndexOfPrintStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "printStatus");
            final int _cursorIndexOfPrintCount = CursorUtil.getColumnIndexOrThrow(_cursor, "printCount");
            final int _cursorIndexOfIssuerRtnDemo = CursorUtil.getColumnIndexOrThrow(_cursor, "issuerRtnDemo");
            final int _cursorIndexOfCaiDemo = CursorUtil.getColumnIndexOrThrow(_cursor, "caiDemo");
            final int _cursorIndexOfAuthorizedRangeDemo = CursorUtil.getColumnIndexOrThrow(_cursor, "authorizedRangeDemo");
            final int _cursorIndexOfEmissionLimitDateDemo = CursorUtil.getColumnIndexOrThrow(_cursor, "emissionLimitDateDemo");
            final int _cursorIndexOfClientUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "clientUuid");
            final int _cursorIndexOfLocalSequence = CursorUtil.getColumnIndexOrThrow(_cursor, "localSequence");
            final int _cursorIndexOfDeviceId = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceId");
            final int _cursorIndexOfRemoteVehicleId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteVehicleId");
            final int _cursorIndexOfRemoteTransferId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteTransferId");
            final int _cursorIndexOfRemoteCustomerId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteCustomerId");
            final int _cursorIndexOfCustomerMobileUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "customerMobileUuid");
            final int _cursorIndexOfPaymentReference = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentReference");
            final int _cursorIndexOfRemoteInvoiceId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteInvoiceId");
            final int _cursorIndexOfRemoteInvoiceCode = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteInvoiceCode");
            final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "syncStatus");
            final int _cursorIndexOfSyncError = CursorUtil.getColumnIndexOrThrow(_cursor, "syncError");
            final int _cursorIndexOfIncidentId = CursorUtil.getColumnIndexOrThrow(_cursor, "incidentId");
            final int _cursorIndexOfSyncedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "syncedAt");
            final int _cursorIndexOfIssuedAtIso = CursorUtil.getColumnIndexOrThrow(_cursor, "issuedAtIso");
            final int _cursorIndexOfLlevaCai = CursorUtil.getColumnIndexOrThrow(_cursor, "llevaCai");
            final int _cursorIndexOfEsDocumentoFiscal = CursorUtil.getColumnIndexOrThrow(_cursor, "esDocumentoFiscal");
            final int _cursorIndexOfDiscountTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "discountTotal");
            final int _cursorIndexOfCashReceived = CursorUtil.getColumnIndexOrThrow(_cursor, "cashReceived");
            final int _cursorIndexOfChangeGiven = CursorUtil.getColumnIndexOrThrow(_cursor, "changeGiven");
            final int _cursorIndexOfBankName = CursorUtil.getColumnIndexOrThrow(_cursor, "bankName");
            final LongSparseArray<ArrayList<InvoiceItemEntity>> _collectionItems = new LongSparseArray<ArrayList<InvoiceItemEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionItems.containsKey(_tmpKey)) {
                _collectionItems.put(_tmpKey, new ArrayList<InvoiceItemEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipinvoiceItemsAshnPolloreyVendedorforaneoDataLocalEntityInvoiceItemEntity(_collectionItems);
            final List<InvoiceWithItems> _result = new ArrayList<InvoiceWithItems>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final InvoiceWithItems _item;
              final InvoiceEntity _tmpInvoice;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final long _tmpRouteId;
              _tmpRouteId = _cursor.getLong(_cursorIndexOfRouteId);
              final DocumentType _tmpDocumentType;
              final String _tmp;
              _tmp = _cursor.getString(_cursorIndexOfDocumentType);
              _tmpDocumentType = __converters.toDocumentType(_tmp);
              final String _tmpDocumentNumber;
              _tmpDocumentNumber = _cursor.getString(_cursorIndexOfDocumentNumber);
              final long _tmpIssuedAt;
              _tmpIssuedAt = _cursor.getLong(_cursorIndexOfIssuedAt);
              final String _tmpSellerName;
              _tmpSellerName = _cursor.getString(_cursorIndexOfSellerName);
              final String _tmpVehicleId;
              _tmpVehicleId = _cursor.getString(_cursorIndexOfVehicleId);
              final Long _tmpCustomerId;
              if (_cursor.isNull(_cursorIndexOfCustomerId)) {
                _tmpCustomerId = null;
              } else {
                _tmpCustomerId = _cursor.getLong(_cursorIndexOfCustomerId);
              }
              final String _tmpCustomerNameSnapshot;
              _tmpCustomerNameSnapshot = _cursor.getString(_cursorIndexOfCustomerNameSnapshot);
              final String _tmpCustomerRtnSnapshot;
              _tmpCustomerRtnSnapshot = _cursor.getString(_cursorIndexOfCustomerRtnSnapshot);
              final boolean _tmpIsCounterSale;
              final int _tmp_1;
              _tmp_1 = _cursor.getInt(_cursorIndexOfIsCounterSale);
              _tmpIsCounterSale = _tmp_1 != 0;
              final PaymentMethod _tmpPaymentMethod;
              final String _tmp_2;
              _tmp_2 = _cursor.getString(_cursorIndexOfPaymentMethod);
              _tmpPaymentMethod = __converters.toPaymentMethod(_tmp_2);
              final BigDecimal _tmpSubtotal;
              final String _tmp_3;
              if (_cursor.isNull(_cursorIndexOfSubtotal)) {
                _tmp_3 = null;
              } else {
                _tmp_3 = _cursor.getString(_cursorIndexOfSubtotal);
              }
              final BigDecimal _tmp_4 = __converters.toBigDecimal(_tmp_3);
              if (_tmp_4 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpSubtotal = _tmp_4;
              }
              final int _tmpTaxRatePercent;
              _tmpTaxRatePercent = _cursor.getInt(_cursorIndexOfTaxRatePercent);
              final BigDecimal _tmpTaxAmount;
              final String _tmp_5;
              if (_cursor.isNull(_cursorIndexOfTaxAmount)) {
                _tmp_5 = null;
              } else {
                _tmp_5 = _cursor.getString(_cursorIndexOfTaxAmount);
              }
              final BigDecimal _tmp_6 = __converters.toBigDecimal(_tmp_5);
              if (_tmp_6 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpTaxAmount = _tmp_6;
              }
              final BigDecimal _tmpTotal;
              final String _tmp_7;
              if (_cursor.isNull(_cursorIndexOfTotal)) {
                _tmp_7 = null;
              } else {
                _tmp_7 = _cursor.getString(_cursorIndexOfTotal);
              }
              final BigDecimal _tmp_8 = __converters.toBigDecimal(_tmp_7);
              if (_tmp_8 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpTotal = _tmp_8;
              }
              final PrintStatus _tmpPrintStatus;
              final String _tmp_9;
              _tmp_9 = _cursor.getString(_cursorIndexOfPrintStatus);
              _tmpPrintStatus = __converters.toPrintStatus(_tmp_9);
              final int _tmpPrintCount;
              _tmpPrintCount = _cursor.getInt(_cursorIndexOfPrintCount);
              final String _tmpIssuerRtnDemo;
              _tmpIssuerRtnDemo = _cursor.getString(_cursorIndexOfIssuerRtnDemo);
              final String _tmpCaiDemo;
              _tmpCaiDemo = _cursor.getString(_cursorIndexOfCaiDemo);
              final String _tmpAuthorizedRangeDemo;
              _tmpAuthorizedRangeDemo = _cursor.getString(_cursorIndexOfAuthorizedRangeDemo);
              final String _tmpEmissionLimitDateDemo;
              _tmpEmissionLimitDateDemo = _cursor.getString(_cursorIndexOfEmissionLimitDateDemo);
              final String _tmpClientUuid;
              _tmpClientUuid = _cursor.getString(_cursorIndexOfClientUuid);
              final int _tmpLocalSequence;
              _tmpLocalSequence = _cursor.getInt(_cursorIndexOfLocalSequence);
              final String _tmpDeviceId;
              _tmpDeviceId = _cursor.getString(_cursorIndexOfDeviceId);
              final Long _tmpRemoteVehicleId;
              if (_cursor.isNull(_cursorIndexOfRemoteVehicleId)) {
                _tmpRemoteVehicleId = null;
              } else {
                _tmpRemoteVehicleId = _cursor.getLong(_cursorIndexOfRemoteVehicleId);
              }
              final Long _tmpRemoteTransferId;
              if (_cursor.isNull(_cursorIndexOfRemoteTransferId)) {
                _tmpRemoteTransferId = null;
              } else {
                _tmpRemoteTransferId = _cursor.getLong(_cursorIndexOfRemoteTransferId);
              }
              final Long _tmpRemoteCustomerId;
              if (_cursor.isNull(_cursorIndexOfRemoteCustomerId)) {
                _tmpRemoteCustomerId = null;
              } else {
                _tmpRemoteCustomerId = _cursor.getLong(_cursorIndexOfRemoteCustomerId);
              }
              final String _tmpCustomerMobileUuid;
              _tmpCustomerMobileUuid = _cursor.getString(_cursorIndexOfCustomerMobileUuid);
              final String _tmpPaymentReference;
              _tmpPaymentReference = _cursor.getString(_cursorIndexOfPaymentReference);
              final Long _tmpRemoteInvoiceId;
              if (_cursor.isNull(_cursorIndexOfRemoteInvoiceId)) {
                _tmpRemoteInvoiceId = null;
              } else {
                _tmpRemoteInvoiceId = _cursor.getLong(_cursorIndexOfRemoteInvoiceId);
              }
              final String _tmpRemoteInvoiceCode;
              _tmpRemoteInvoiceCode = _cursor.getString(_cursorIndexOfRemoteInvoiceCode);
              final SyncStatus _tmpSyncStatus;
              final String _tmp_10;
              _tmp_10 = _cursor.getString(_cursorIndexOfSyncStatus);
              _tmpSyncStatus = __converters.toSyncStatus(_tmp_10);
              final String _tmpSyncError;
              _tmpSyncError = _cursor.getString(_cursorIndexOfSyncError);
              final Long _tmpIncidentId;
              if (_cursor.isNull(_cursorIndexOfIncidentId)) {
                _tmpIncidentId = null;
              } else {
                _tmpIncidentId = _cursor.getLong(_cursorIndexOfIncidentId);
              }
              final Long _tmpSyncedAt;
              if (_cursor.isNull(_cursorIndexOfSyncedAt)) {
                _tmpSyncedAt = null;
              } else {
                _tmpSyncedAt = _cursor.getLong(_cursorIndexOfSyncedAt);
              }
              final String _tmpIssuedAtIso;
              _tmpIssuedAtIso = _cursor.getString(_cursorIndexOfIssuedAtIso);
              final boolean _tmpLlevaCai;
              final int _tmp_11;
              _tmp_11 = _cursor.getInt(_cursorIndexOfLlevaCai);
              _tmpLlevaCai = _tmp_11 != 0;
              final boolean _tmpEsDocumentoFiscal;
              final int _tmp_12;
              _tmp_12 = _cursor.getInt(_cursorIndexOfEsDocumentoFiscal);
              _tmpEsDocumentoFiscal = _tmp_12 != 0;
              final BigDecimal _tmpDiscountTotal;
              final String _tmp_13;
              if (_cursor.isNull(_cursorIndexOfDiscountTotal)) {
                _tmp_13 = null;
              } else {
                _tmp_13 = _cursor.getString(_cursorIndexOfDiscountTotal);
              }
              final BigDecimal _tmp_14 = __converters.toBigDecimal(_tmp_13);
              if (_tmp_14 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpDiscountTotal = _tmp_14;
              }
              final BigDecimal _tmpCashReceived;
              final String _tmp_15;
              if (_cursor.isNull(_cursorIndexOfCashReceived)) {
                _tmp_15 = null;
              } else {
                _tmp_15 = _cursor.getString(_cursorIndexOfCashReceived);
              }
              final BigDecimal _tmp_16 = __converters.toBigDecimal(_tmp_15);
              if (_tmp_16 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpCashReceived = _tmp_16;
              }
              final BigDecimal _tmpChangeGiven;
              final String _tmp_17;
              if (_cursor.isNull(_cursorIndexOfChangeGiven)) {
                _tmp_17 = null;
              } else {
                _tmp_17 = _cursor.getString(_cursorIndexOfChangeGiven);
              }
              final BigDecimal _tmp_18 = __converters.toBigDecimal(_tmp_17);
              if (_tmp_18 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpChangeGiven = _tmp_18;
              }
              final String _tmpBankName;
              _tmpBankName = _cursor.getString(_cursorIndexOfBankName);
              _tmpInvoice = new InvoiceEntity(_tmpId,_tmpRouteId,_tmpDocumentType,_tmpDocumentNumber,_tmpIssuedAt,_tmpSellerName,_tmpVehicleId,_tmpCustomerId,_tmpCustomerNameSnapshot,_tmpCustomerRtnSnapshot,_tmpIsCounterSale,_tmpPaymentMethod,_tmpSubtotal,_tmpTaxRatePercent,_tmpTaxAmount,_tmpTotal,_tmpPrintStatus,_tmpPrintCount,_tmpIssuerRtnDemo,_tmpCaiDemo,_tmpAuthorizedRangeDemo,_tmpEmissionLimitDateDemo,_tmpClientUuid,_tmpLocalSequence,_tmpDeviceId,_tmpRemoteVehicleId,_tmpRemoteTransferId,_tmpRemoteCustomerId,_tmpCustomerMobileUuid,_tmpPaymentReference,_tmpRemoteInvoiceId,_tmpRemoteInvoiceCode,_tmpSyncStatus,_tmpSyncError,_tmpIncidentId,_tmpSyncedAt,_tmpIssuedAtIso,_tmpLlevaCai,_tmpEsDocumentoFiscal,_tmpDiscountTotal,_tmpCashReceived,_tmpChangeGiven,_tmpBankName);
              final ArrayList<InvoiceItemEntity> _tmpItemsCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpItemsCollection = _collectionItems.get(_tmpKey_1);
              _item = new InvoiceWithItems(_tmpInvoice,_tmpItemsCollection);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<InvoiceWithItems> observeInvoiceById(final long invoiceId) {
    final String _sql = "SELECT * FROM invoices WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, invoiceId);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"invoice_items",
        "invoices"}, new Callable<InvoiceWithItems>() {
      @Override
      @Nullable
      public InvoiceWithItems call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfRouteId = CursorUtil.getColumnIndexOrThrow(_cursor, "routeId");
            final int _cursorIndexOfDocumentType = CursorUtil.getColumnIndexOrThrow(_cursor, "documentType");
            final int _cursorIndexOfDocumentNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "documentNumber");
            final int _cursorIndexOfIssuedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "issuedAt");
            final int _cursorIndexOfSellerName = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerName");
            final int _cursorIndexOfVehicleId = CursorUtil.getColumnIndexOrThrow(_cursor, "vehicleId");
            final int _cursorIndexOfCustomerId = CursorUtil.getColumnIndexOrThrow(_cursor, "customerId");
            final int _cursorIndexOfCustomerNameSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "customerNameSnapshot");
            final int _cursorIndexOfCustomerRtnSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "customerRtnSnapshot");
            final int _cursorIndexOfIsCounterSale = CursorUtil.getColumnIndexOrThrow(_cursor, "isCounterSale");
            final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentMethod");
            final int _cursorIndexOfSubtotal = CursorUtil.getColumnIndexOrThrow(_cursor, "subtotal");
            final int _cursorIndexOfTaxRatePercent = CursorUtil.getColumnIndexOrThrow(_cursor, "taxRatePercent");
            final int _cursorIndexOfTaxAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "taxAmount");
            final int _cursorIndexOfTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "total");
            final int _cursorIndexOfPrintStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "printStatus");
            final int _cursorIndexOfPrintCount = CursorUtil.getColumnIndexOrThrow(_cursor, "printCount");
            final int _cursorIndexOfIssuerRtnDemo = CursorUtil.getColumnIndexOrThrow(_cursor, "issuerRtnDemo");
            final int _cursorIndexOfCaiDemo = CursorUtil.getColumnIndexOrThrow(_cursor, "caiDemo");
            final int _cursorIndexOfAuthorizedRangeDemo = CursorUtil.getColumnIndexOrThrow(_cursor, "authorizedRangeDemo");
            final int _cursorIndexOfEmissionLimitDateDemo = CursorUtil.getColumnIndexOrThrow(_cursor, "emissionLimitDateDemo");
            final int _cursorIndexOfClientUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "clientUuid");
            final int _cursorIndexOfLocalSequence = CursorUtil.getColumnIndexOrThrow(_cursor, "localSequence");
            final int _cursorIndexOfDeviceId = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceId");
            final int _cursorIndexOfRemoteVehicleId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteVehicleId");
            final int _cursorIndexOfRemoteTransferId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteTransferId");
            final int _cursorIndexOfRemoteCustomerId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteCustomerId");
            final int _cursorIndexOfCustomerMobileUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "customerMobileUuid");
            final int _cursorIndexOfPaymentReference = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentReference");
            final int _cursorIndexOfRemoteInvoiceId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteInvoiceId");
            final int _cursorIndexOfRemoteInvoiceCode = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteInvoiceCode");
            final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "syncStatus");
            final int _cursorIndexOfSyncError = CursorUtil.getColumnIndexOrThrow(_cursor, "syncError");
            final int _cursorIndexOfIncidentId = CursorUtil.getColumnIndexOrThrow(_cursor, "incidentId");
            final int _cursorIndexOfSyncedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "syncedAt");
            final int _cursorIndexOfIssuedAtIso = CursorUtil.getColumnIndexOrThrow(_cursor, "issuedAtIso");
            final int _cursorIndexOfLlevaCai = CursorUtil.getColumnIndexOrThrow(_cursor, "llevaCai");
            final int _cursorIndexOfEsDocumentoFiscal = CursorUtil.getColumnIndexOrThrow(_cursor, "esDocumentoFiscal");
            final int _cursorIndexOfDiscountTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "discountTotal");
            final int _cursorIndexOfCashReceived = CursorUtil.getColumnIndexOrThrow(_cursor, "cashReceived");
            final int _cursorIndexOfChangeGiven = CursorUtil.getColumnIndexOrThrow(_cursor, "changeGiven");
            final int _cursorIndexOfBankName = CursorUtil.getColumnIndexOrThrow(_cursor, "bankName");
            final LongSparseArray<ArrayList<InvoiceItemEntity>> _collectionItems = new LongSparseArray<ArrayList<InvoiceItemEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionItems.containsKey(_tmpKey)) {
                _collectionItems.put(_tmpKey, new ArrayList<InvoiceItemEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipinvoiceItemsAshnPolloreyVendedorforaneoDataLocalEntityInvoiceItemEntity(_collectionItems);
            final InvoiceWithItems _result;
            if (_cursor.moveToFirst()) {
              final InvoiceEntity _tmpInvoice;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final long _tmpRouteId;
              _tmpRouteId = _cursor.getLong(_cursorIndexOfRouteId);
              final DocumentType _tmpDocumentType;
              final String _tmp;
              _tmp = _cursor.getString(_cursorIndexOfDocumentType);
              _tmpDocumentType = __converters.toDocumentType(_tmp);
              final String _tmpDocumentNumber;
              _tmpDocumentNumber = _cursor.getString(_cursorIndexOfDocumentNumber);
              final long _tmpIssuedAt;
              _tmpIssuedAt = _cursor.getLong(_cursorIndexOfIssuedAt);
              final String _tmpSellerName;
              _tmpSellerName = _cursor.getString(_cursorIndexOfSellerName);
              final String _tmpVehicleId;
              _tmpVehicleId = _cursor.getString(_cursorIndexOfVehicleId);
              final Long _tmpCustomerId;
              if (_cursor.isNull(_cursorIndexOfCustomerId)) {
                _tmpCustomerId = null;
              } else {
                _tmpCustomerId = _cursor.getLong(_cursorIndexOfCustomerId);
              }
              final String _tmpCustomerNameSnapshot;
              _tmpCustomerNameSnapshot = _cursor.getString(_cursorIndexOfCustomerNameSnapshot);
              final String _tmpCustomerRtnSnapshot;
              _tmpCustomerRtnSnapshot = _cursor.getString(_cursorIndexOfCustomerRtnSnapshot);
              final boolean _tmpIsCounterSale;
              final int _tmp_1;
              _tmp_1 = _cursor.getInt(_cursorIndexOfIsCounterSale);
              _tmpIsCounterSale = _tmp_1 != 0;
              final PaymentMethod _tmpPaymentMethod;
              final String _tmp_2;
              _tmp_2 = _cursor.getString(_cursorIndexOfPaymentMethod);
              _tmpPaymentMethod = __converters.toPaymentMethod(_tmp_2);
              final BigDecimal _tmpSubtotal;
              final String _tmp_3;
              if (_cursor.isNull(_cursorIndexOfSubtotal)) {
                _tmp_3 = null;
              } else {
                _tmp_3 = _cursor.getString(_cursorIndexOfSubtotal);
              }
              final BigDecimal _tmp_4 = __converters.toBigDecimal(_tmp_3);
              if (_tmp_4 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpSubtotal = _tmp_4;
              }
              final int _tmpTaxRatePercent;
              _tmpTaxRatePercent = _cursor.getInt(_cursorIndexOfTaxRatePercent);
              final BigDecimal _tmpTaxAmount;
              final String _tmp_5;
              if (_cursor.isNull(_cursorIndexOfTaxAmount)) {
                _tmp_5 = null;
              } else {
                _tmp_5 = _cursor.getString(_cursorIndexOfTaxAmount);
              }
              final BigDecimal _tmp_6 = __converters.toBigDecimal(_tmp_5);
              if (_tmp_6 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpTaxAmount = _tmp_6;
              }
              final BigDecimal _tmpTotal;
              final String _tmp_7;
              if (_cursor.isNull(_cursorIndexOfTotal)) {
                _tmp_7 = null;
              } else {
                _tmp_7 = _cursor.getString(_cursorIndexOfTotal);
              }
              final BigDecimal _tmp_8 = __converters.toBigDecimal(_tmp_7);
              if (_tmp_8 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpTotal = _tmp_8;
              }
              final PrintStatus _tmpPrintStatus;
              final String _tmp_9;
              _tmp_9 = _cursor.getString(_cursorIndexOfPrintStatus);
              _tmpPrintStatus = __converters.toPrintStatus(_tmp_9);
              final int _tmpPrintCount;
              _tmpPrintCount = _cursor.getInt(_cursorIndexOfPrintCount);
              final String _tmpIssuerRtnDemo;
              _tmpIssuerRtnDemo = _cursor.getString(_cursorIndexOfIssuerRtnDemo);
              final String _tmpCaiDemo;
              _tmpCaiDemo = _cursor.getString(_cursorIndexOfCaiDemo);
              final String _tmpAuthorizedRangeDemo;
              _tmpAuthorizedRangeDemo = _cursor.getString(_cursorIndexOfAuthorizedRangeDemo);
              final String _tmpEmissionLimitDateDemo;
              _tmpEmissionLimitDateDemo = _cursor.getString(_cursorIndexOfEmissionLimitDateDemo);
              final String _tmpClientUuid;
              _tmpClientUuid = _cursor.getString(_cursorIndexOfClientUuid);
              final int _tmpLocalSequence;
              _tmpLocalSequence = _cursor.getInt(_cursorIndexOfLocalSequence);
              final String _tmpDeviceId;
              _tmpDeviceId = _cursor.getString(_cursorIndexOfDeviceId);
              final Long _tmpRemoteVehicleId;
              if (_cursor.isNull(_cursorIndexOfRemoteVehicleId)) {
                _tmpRemoteVehicleId = null;
              } else {
                _tmpRemoteVehicleId = _cursor.getLong(_cursorIndexOfRemoteVehicleId);
              }
              final Long _tmpRemoteTransferId;
              if (_cursor.isNull(_cursorIndexOfRemoteTransferId)) {
                _tmpRemoteTransferId = null;
              } else {
                _tmpRemoteTransferId = _cursor.getLong(_cursorIndexOfRemoteTransferId);
              }
              final Long _tmpRemoteCustomerId;
              if (_cursor.isNull(_cursorIndexOfRemoteCustomerId)) {
                _tmpRemoteCustomerId = null;
              } else {
                _tmpRemoteCustomerId = _cursor.getLong(_cursorIndexOfRemoteCustomerId);
              }
              final String _tmpCustomerMobileUuid;
              _tmpCustomerMobileUuid = _cursor.getString(_cursorIndexOfCustomerMobileUuid);
              final String _tmpPaymentReference;
              _tmpPaymentReference = _cursor.getString(_cursorIndexOfPaymentReference);
              final Long _tmpRemoteInvoiceId;
              if (_cursor.isNull(_cursorIndexOfRemoteInvoiceId)) {
                _tmpRemoteInvoiceId = null;
              } else {
                _tmpRemoteInvoiceId = _cursor.getLong(_cursorIndexOfRemoteInvoiceId);
              }
              final String _tmpRemoteInvoiceCode;
              _tmpRemoteInvoiceCode = _cursor.getString(_cursorIndexOfRemoteInvoiceCode);
              final SyncStatus _tmpSyncStatus;
              final String _tmp_10;
              _tmp_10 = _cursor.getString(_cursorIndexOfSyncStatus);
              _tmpSyncStatus = __converters.toSyncStatus(_tmp_10);
              final String _tmpSyncError;
              _tmpSyncError = _cursor.getString(_cursorIndexOfSyncError);
              final Long _tmpIncidentId;
              if (_cursor.isNull(_cursorIndexOfIncidentId)) {
                _tmpIncidentId = null;
              } else {
                _tmpIncidentId = _cursor.getLong(_cursorIndexOfIncidentId);
              }
              final Long _tmpSyncedAt;
              if (_cursor.isNull(_cursorIndexOfSyncedAt)) {
                _tmpSyncedAt = null;
              } else {
                _tmpSyncedAt = _cursor.getLong(_cursorIndexOfSyncedAt);
              }
              final String _tmpIssuedAtIso;
              _tmpIssuedAtIso = _cursor.getString(_cursorIndexOfIssuedAtIso);
              final boolean _tmpLlevaCai;
              final int _tmp_11;
              _tmp_11 = _cursor.getInt(_cursorIndexOfLlevaCai);
              _tmpLlevaCai = _tmp_11 != 0;
              final boolean _tmpEsDocumentoFiscal;
              final int _tmp_12;
              _tmp_12 = _cursor.getInt(_cursorIndexOfEsDocumentoFiscal);
              _tmpEsDocumentoFiscal = _tmp_12 != 0;
              final BigDecimal _tmpDiscountTotal;
              final String _tmp_13;
              if (_cursor.isNull(_cursorIndexOfDiscountTotal)) {
                _tmp_13 = null;
              } else {
                _tmp_13 = _cursor.getString(_cursorIndexOfDiscountTotal);
              }
              final BigDecimal _tmp_14 = __converters.toBigDecimal(_tmp_13);
              if (_tmp_14 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpDiscountTotal = _tmp_14;
              }
              final BigDecimal _tmpCashReceived;
              final String _tmp_15;
              if (_cursor.isNull(_cursorIndexOfCashReceived)) {
                _tmp_15 = null;
              } else {
                _tmp_15 = _cursor.getString(_cursorIndexOfCashReceived);
              }
              final BigDecimal _tmp_16 = __converters.toBigDecimal(_tmp_15);
              if (_tmp_16 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpCashReceived = _tmp_16;
              }
              final BigDecimal _tmpChangeGiven;
              final String _tmp_17;
              if (_cursor.isNull(_cursorIndexOfChangeGiven)) {
                _tmp_17 = null;
              } else {
                _tmp_17 = _cursor.getString(_cursorIndexOfChangeGiven);
              }
              final BigDecimal _tmp_18 = __converters.toBigDecimal(_tmp_17);
              if (_tmp_18 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpChangeGiven = _tmp_18;
              }
              final String _tmpBankName;
              _tmpBankName = _cursor.getString(_cursorIndexOfBankName);
              _tmpInvoice = new InvoiceEntity(_tmpId,_tmpRouteId,_tmpDocumentType,_tmpDocumentNumber,_tmpIssuedAt,_tmpSellerName,_tmpVehicleId,_tmpCustomerId,_tmpCustomerNameSnapshot,_tmpCustomerRtnSnapshot,_tmpIsCounterSale,_tmpPaymentMethod,_tmpSubtotal,_tmpTaxRatePercent,_tmpTaxAmount,_tmpTotal,_tmpPrintStatus,_tmpPrintCount,_tmpIssuerRtnDemo,_tmpCaiDemo,_tmpAuthorizedRangeDemo,_tmpEmissionLimitDateDemo,_tmpClientUuid,_tmpLocalSequence,_tmpDeviceId,_tmpRemoteVehicleId,_tmpRemoteTransferId,_tmpRemoteCustomerId,_tmpCustomerMobileUuid,_tmpPaymentReference,_tmpRemoteInvoiceId,_tmpRemoteInvoiceCode,_tmpSyncStatus,_tmpSyncError,_tmpIncidentId,_tmpSyncedAt,_tmpIssuedAtIso,_tmpLlevaCai,_tmpEsDocumentoFiscal,_tmpDiscountTotal,_tmpCashReceived,_tmpChangeGiven,_tmpBankName);
              final ArrayList<InvoiceItemEntity> _tmpItemsCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpItemsCollection = _collectionItems.get(_tmpKey_1);
              _result = new InvoiceWithItems(_tmpInvoice,_tmpItemsCollection);
            } else {
              _result = null;
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getInvoiceById(final long invoiceId,
      final Continuation<? super InvoiceWithItems> $completion) {
    final String _sql = "SELECT * FROM invoices WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, invoiceId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, true, _cancellationSignal, new Callable<InvoiceWithItems>() {
      @Override
      @Nullable
      public InvoiceWithItems call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfRouteId = CursorUtil.getColumnIndexOrThrow(_cursor, "routeId");
            final int _cursorIndexOfDocumentType = CursorUtil.getColumnIndexOrThrow(_cursor, "documentType");
            final int _cursorIndexOfDocumentNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "documentNumber");
            final int _cursorIndexOfIssuedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "issuedAt");
            final int _cursorIndexOfSellerName = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerName");
            final int _cursorIndexOfVehicleId = CursorUtil.getColumnIndexOrThrow(_cursor, "vehicleId");
            final int _cursorIndexOfCustomerId = CursorUtil.getColumnIndexOrThrow(_cursor, "customerId");
            final int _cursorIndexOfCustomerNameSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "customerNameSnapshot");
            final int _cursorIndexOfCustomerRtnSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "customerRtnSnapshot");
            final int _cursorIndexOfIsCounterSale = CursorUtil.getColumnIndexOrThrow(_cursor, "isCounterSale");
            final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentMethod");
            final int _cursorIndexOfSubtotal = CursorUtil.getColumnIndexOrThrow(_cursor, "subtotal");
            final int _cursorIndexOfTaxRatePercent = CursorUtil.getColumnIndexOrThrow(_cursor, "taxRatePercent");
            final int _cursorIndexOfTaxAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "taxAmount");
            final int _cursorIndexOfTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "total");
            final int _cursorIndexOfPrintStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "printStatus");
            final int _cursorIndexOfPrintCount = CursorUtil.getColumnIndexOrThrow(_cursor, "printCount");
            final int _cursorIndexOfIssuerRtnDemo = CursorUtil.getColumnIndexOrThrow(_cursor, "issuerRtnDemo");
            final int _cursorIndexOfCaiDemo = CursorUtil.getColumnIndexOrThrow(_cursor, "caiDemo");
            final int _cursorIndexOfAuthorizedRangeDemo = CursorUtil.getColumnIndexOrThrow(_cursor, "authorizedRangeDemo");
            final int _cursorIndexOfEmissionLimitDateDemo = CursorUtil.getColumnIndexOrThrow(_cursor, "emissionLimitDateDemo");
            final int _cursorIndexOfClientUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "clientUuid");
            final int _cursorIndexOfLocalSequence = CursorUtil.getColumnIndexOrThrow(_cursor, "localSequence");
            final int _cursorIndexOfDeviceId = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceId");
            final int _cursorIndexOfRemoteVehicleId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteVehicleId");
            final int _cursorIndexOfRemoteTransferId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteTransferId");
            final int _cursorIndexOfRemoteCustomerId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteCustomerId");
            final int _cursorIndexOfCustomerMobileUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "customerMobileUuid");
            final int _cursorIndexOfPaymentReference = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentReference");
            final int _cursorIndexOfRemoteInvoiceId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteInvoiceId");
            final int _cursorIndexOfRemoteInvoiceCode = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteInvoiceCode");
            final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "syncStatus");
            final int _cursorIndexOfSyncError = CursorUtil.getColumnIndexOrThrow(_cursor, "syncError");
            final int _cursorIndexOfIncidentId = CursorUtil.getColumnIndexOrThrow(_cursor, "incidentId");
            final int _cursorIndexOfSyncedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "syncedAt");
            final int _cursorIndexOfIssuedAtIso = CursorUtil.getColumnIndexOrThrow(_cursor, "issuedAtIso");
            final int _cursorIndexOfLlevaCai = CursorUtil.getColumnIndexOrThrow(_cursor, "llevaCai");
            final int _cursorIndexOfEsDocumentoFiscal = CursorUtil.getColumnIndexOrThrow(_cursor, "esDocumentoFiscal");
            final int _cursorIndexOfDiscountTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "discountTotal");
            final int _cursorIndexOfCashReceived = CursorUtil.getColumnIndexOrThrow(_cursor, "cashReceived");
            final int _cursorIndexOfChangeGiven = CursorUtil.getColumnIndexOrThrow(_cursor, "changeGiven");
            final int _cursorIndexOfBankName = CursorUtil.getColumnIndexOrThrow(_cursor, "bankName");
            final LongSparseArray<ArrayList<InvoiceItemEntity>> _collectionItems = new LongSparseArray<ArrayList<InvoiceItemEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionItems.containsKey(_tmpKey)) {
                _collectionItems.put(_tmpKey, new ArrayList<InvoiceItemEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipinvoiceItemsAshnPolloreyVendedorforaneoDataLocalEntityInvoiceItemEntity(_collectionItems);
            final InvoiceWithItems _result;
            if (_cursor.moveToFirst()) {
              final InvoiceEntity _tmpInvoice;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final long _tmpRouteId;
              _tmpRouteId = _cursor.getLong(_cursorIndexOfRouteId);
              final DocumentType _tmpDocumentType;
              final String _tmp;
              _tmp = _cursor.getString(_cursorIndexOfDocumentType);
              _tmpDocumentType = __converters.toDocumentType(_tmp);
              final String _tmpDocumentNumber;
              _tmpDocumentNumber = _cursor.getString(_cursorIndexOfDocumentNumber);
              final long _tmpIssuedAt;
              _tmpIssuedAt = _cursor.getLong(_cursorIndexOfIssuedAt);
              final String _tmpSellerName;
              _tmpSellerName = _cursor.getString(_cursorIndexOfSellerName);
              final String _tmpVehicleId;
              _tmpVehicleId = _cursor.getString(_cursorIndexOfVehicleId);
              final Long _tmpCustomerId;
              if (_cursor.isNull(_cursorIndexOfCustomerId)) {
                _tmpCustomerId = null;
              } else {
                _tmpCustomerId = _cursor.getLong(_cursorIndexOfCustomerId);
              }
              final String _tmpCustomerNameSnapshot;
              _tmpCustomerNameSnapshot = _cursor.getString(_cursorIndexOfCustomerNameSnapshot);
              final String _tmpCustomerRtnSnapshot;
              _tmpCustomerRtnSnapshot = _cursor.getString(_cursorIndexOfCustomerRtnSnapshot);
              final boolean _tmpIsCounterSale;
              final int _tmp_1;
              _tmp_1 = _cursor.getInt(_cursorIndexOfIsCounterSale);
              _tmpIsCounterSale = _tmp_1 != 0;
              final PaymentMethod _tmpPaymentMethod;
              final String _tmp_2;
              _tmp_2 = _cursor.getString(_cursorIndexOfPaymentMethod);
              _tmpPaymentMethod = __converters.toPaymentMethod(_tmp_2);
              final BigDecimal _tmpSubtotal;
              final String _tmp_3;
              if (_cursor.isNull(_cursorIndexOfSubtotal)) {
                _tmp_3 = null;
              } else {
                _tmp_3 = _cursor.getString(_cursorIndexOfSubtotal);
              }
              final BigDecimal _tmp_4 = __converters.toBigDecimal(_tmp_3);
              if (_tmp_4 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpSubtotal = _tmp_4;
              }
              final int _tmpTaxRatePercent;
              _tmpTaxRatePercent = _cursor.getInt(_cursorIndexOfTaxRatePercent);
              final BigDecimal _tmpTaxAmount;
              final String _tmp_5;
              if (_cursor.isNull(_cursorIndexOfTaxAmount)) {
                _tmp_5 = null;
              } else {
                _tmp_5 = _cursor.getString(_cursorIndexOfTaxAmount);
              }
              final BigDecimal _tmp_6 = __converters.toBigDecimal(_tmp_5);
              if (_tmp_6 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpTaxAmount = _tmp_6;
              }
              final BigDecimal _tmpTotal;
              final String _tmp_7;
              if (_cursor.isNull(_cursorIndexOfTotal)) {
                _tmp_7 = null;
              } else {
                _tmp_7 = _cursor.getString(_cursorIndexOfTotal);
              }
              final BigDecimal _tmp_8 = __converters.toBigDecimal(_tmp_7);
              if (_tmp_8 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpTotal = _tmp_8;
              }
              final PrintStatus _tmpPrintStatus;
              final String _tmp_9;
              _tmp_9 = _cursor.getString(_cursorIndexOfPrintStatus);
              _tmpPrintStatus = __converters.toPrintStatus(_tmp_9);
              final int _tmpPrintCount;
              _tmpPrintCount = _cursor.getInt(_cursorIndexOfPrintCount);
              final String _tmpIssuerRtnDemo;
              _tmpIssuerRtnDemo = _cursor.getString(_cursorIndexOfIssuerRtnDemo);
              final String _tmpCaiDemo;
              _tmpCaiDemo = _cursor.getString(_cursorIndexOfCaiDemo);
              final String _tmpAuthorizedRangeDemo;
              _tmpAuthorizedRangeDemo = _cursor.getString(_cursorIndexOfAuthorizedRangeDemo);
              final String _tmpEmissionLimitDateDemo;
              _tmpEmissionLimitDateDemo = _cursor.getString(_cursorIndexOfEmissionLimitDateDemo);
              final String _tmpClientUuid;
              _tmpClientUuid = _cursor.getString(_cursorIndexOfClientUuid);
              final int _tmpLocalSequence;
              _tmpLocalSequence = _cursor.getInt(_cursorIndexOfLocalSequence);
              final String _tmpDeviceId;
              _tmpDeviceId = _cursor.getString(_cursorIndexOfDeviceId);
              final Long _tmpRemoteVehicleId;
              if (_cursor.isNull(_cursorIndexOfRemoteVehicleId)) {
                _tmpRemoteVehicleId = null;
              } else {
                _tmpRemoteVehicleId = _cursor.getLong(_cursorIndexOfRemoteVehicleId);
              }
              final Long _tmpRemoteTransferId;
              if (_cursor.isNull(_cursorIndexOfRemoteTransferId)) {
                _tmpRemoteTransferId = null;
              } else {
                _tmpRemoteTransferId = _cursor.getLong(_cursorIndexOfRemoteTransferId);
              }
              final Long _tmpRemoteCustomerId;
              if (_cursor.isNull(_cursorIndexOfRemoteCustomerId)) {
                _tmpRemoteCustomerId = null;
              } else {
                _tmpRemoteCustomerId = _cursor.getLong(_cursorIndexOfRemoteCustomerId);
              }
              final String _tmpCustomerMobileUuid;
              _tmpCustomerMobileUuid = _cursor.getString(_cursorIndexOfCustomerMobileUuid);
              final String _tmpPaymentReference;
              _tmpPaymentReference = _cursor.getString(_cursorIndexOfPaymentReference);
              final Long _tmpRemoteInvoiceId;
              if (_cursor.isNull(_cursorIndexOfRemoteInvoiceId)) {
                _tmpRemoteInvoiceId = null;
              } else {
                _tmpRemoteInvoiceId = _cursor.getLong(_cursorIndexOfRemoteInvoiceId);
              }
              final String _tmpRemoteInvoiceCode;
              _tmpRemoteInvoiceCode = _cursor.getString(_cursorIndexOfRemoteInvoiceCode);
              final SyncStatus _tmpSyncStatus;
              final String _tmp_10;
              _tmp_10 = _cursor.getString(_cursorIndexOfSyncStatus);
              _tmpSyncStatus = __converters.toSyncStatus(_tmp_10);
              final String _tmpSyncError;
              _tmpSyncError = _cursor.getString(_cursorIndexOfSyncError);
              final Long _tmpIncidentId;
              if (_cursor.isNull(_cursorIndexOfIncidentId)) {
                _tmpIncidentId = null;
              } else {
                _tmpIncidentId = _cursor.getLong(_cursorIndexOfIncidentId);
              }
              final Long _tmpSyncedAt;
              if (_cursor.isNull(_cursorIndexOfSyncedAt)) {
                _tmpSyncedAt = null;
              } else {
                _tmpSyncedAt = _cursor.getLong(_cursorIndexOfSyncedAt);
              }
              final String _tmpIssuedAtIso;
              _tmpIssuedAtIso = _cursor.getString(_cursorIndexOfIssuedAtIso);
              final boolean _tmpLlevaCai;
              final int _tmp_11;
              _tmp_11 = _cursor.getInt(_cursorIndexOfLlevaCai);
              _tmpLlevaCai = _tmp_11 != 0;
              final boolean _tmpEsDocumentoFiscal;
              final int _tmp_12;
              _tmp_12 = _cursor.getInt(_cursorIndexOfEsDocumentoFiscal);
              _tmpEsDocumentoFiscal = _tmp_12 != 0;
              final BigDecimal _tmpDiscountTotal;
              final String _tmp_13;
              if (_cursor.isNull(_cursorIndexOfDiscountTotal)) {
                _tmp_13 = null;
              } else {
                _tmp_13 = _cursor.getString(_cursorIndexOfDiscountTotal);
              }
              final BigDecimal _tmp_14 = __converters.toBigDecimal(_tmp_13);
              if (_tmp_14 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpDiscountTotal = _tmp_14;
              }
              final BigDecimal _tmpCashReceived;
              final String _tmp_15;
              if (_cursor.isNull(_cursorIndexOfCashReceived)) {
                _tmp_15 = null;
              } else {
                _tmp_15 = _cursor.getString(_cursorIndexOfCashReceived);
              }
              final BigDecimal _tmp_16 = __converters.toBigDecimal(_tmp_15);
              if (_tmp_16 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpCashReceived = _tmp_16;
              }
              final BigDecimal _tmpChangeGiven;
              final String _tmp_17;
              if (_cursor.isNull(_cursorIndexOfChangeGiven)) {
                _tmp_17 = null;
              } else {
                _tmp_17 = _cursor.getString(_cursorIndexOfChangeGiven);
              }
              final BigDecimal _tmp_18 = __converters.toBigDecimal(_tmp_17);
              if (_tmp_18 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpChangeGiven = _tmp_18;
              }
              final String _tmpBankName;
              _tmpBankName = _cursor.getString(_cursorIndexOfBankName);
              _tmpInvoice = new InvoiceEntity(_tmpId,_tmpRouteId,_tmpDocumentType,_tmpDocumentNumber,_tmpIssuedAt,_tmpSellerName,_tmpVehicleId,_tmpCustomerId,_tmpCustomerNameSnapshot,_tmpCustomerRtnSnapshot,_tmpIsCounterSale,_tmpPaymentMethod,_tmpSubtotal,_tmpTaxRatePercent,_tmpTaxAmount,_tmpTotal,_tmpPrintStatus,_tmpPrintCount,_tmpIssuerRtnDemo,_tmpCaiDemo,_tmpAuthorizedRangeDemo,_tmpEmissionLimitDateDemo,_tmpClientUuid,_tmpLocalSequence,_tmpDeviceId,_tmpRemoteVehicleId,_tmpRemoteTransferId,_tmpRemoteCustomerId,_tmpCustomerMobileUuid,_tmpPaymentReference,_tmpRemoteInvoiceId,_tmpRemoteInvoiceCode,_tmpSyncStatus,_tmpSyncError,_tmpIncidentId,_tmpSyncedAt,_tmpIssuedAtIso,_tmpLlevaCai,_tmpEsDocumentoFiscal,_tmpDiscountTotal,_tmpCashReceived,_tmpChangeGiven,_tmpBankName);
              final ArrayList<InvoiceItemEntity> _tmpItemsCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpItemsCollection = _collectionItems.get(_tmpKey_1);
              _result = new InvoiceWithItems(_tmpInvoice,_tmpItemsCollection);
            } else {
              _result = null;
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
            _statement.release();
          }
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object getInvoiceByUuid(final String clientUuid,
      final Continuation<? super InvoiceWithItems> $completion) {
    final String _sql = "SELECT * FROM invoices WHERE clientUuid = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, clientUuid);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, true, _cancellationSignal, new Callable<InvoiceWithItems>() {
      @Override
      @Nullable
      public InvoiceWithItems call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfRouteId = CursorUtil.getColumnIndexOrThrow(_cursor, "routeId");
            final int _cursorIndexOfDocumentType = CursorUtil.getColumnIndexOrThrow(_cursor, "documentType");
            final int _cursorIndexOfDocumentNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "documentNumber");
            final int _cursorIndexOfIssuedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "issuedAt");
            final int _cursorIndexOfSellerName = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerName");
            final int _cursorIndexOfVehicleId = CursorUtil.getColumnIndexOrThrow(_cursor, "vehicleId");
            final int _cursorIndexOfCustomerId = CursorUtil.getColumnIndexOrThrow(_cursor, "customerId");
            final int _cursorIndexOfCustomerNameSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "customerNameSnapshot");
            final int _cursorIndexOfCustomerRtnSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "customerRtnSnapshot");
            final int _cursorIndexOfIsCounterSale = CursorUtil.getColumnIndexOrThrow(_cursor, "isCounterSale");
            final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentMethod");
            final int _cursorIndexOfSubtotal = CursorUtil.getColumnIndexOrThrow(_cursor, "subtotal");
            final int _cursorIndexOfTaxRatePercent = CursorUtil.getColumnIndexOrThrow(_cursor, "taxRatePercent");
            final int _cursorIndexOfTaxAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "taxAmount");
            final int _cursorIndexOfTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "total");
            final int _cursorIndexOfPrintStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "printStatus");
            final int _cursorIndexOfPrintCount = CursorUtil.getColumnIndexOrThrow(_cursor, "printCount");
            final int _cursorIndexOfIssuerRtnDemo = CursorUtil.getColumnIndexOrThrow(_cursor, "issuerRtnDemo");
            final int _cursorIndexOfCaiDemo = CursorUtil.getColumnIndexOrThrow(_cursor, "caiDemo");
            final int _cursorIndexOfAuthorizedRangeDemo = CursorUtil.getColumnIndexOrThrow(_cursor, "authorizedRangeDemo");
            final int _cursorIndexOfEmissionLimitDateDemo = CursorUtil.getColumnIndexOrThrow(_cursor, "emissionLimitDateDemo");
            final int _cursorIndexOfClientUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "clientUuid");
            final int _cursorIndexOfLocalSequence = CursorUtil.getColumnIndexOrThrow(_cursor, "localSequence");
            final int _cursorIndexOfDeviceId = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceId");
            final int _cursorIndexOfRemoteVehicleId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteVehicleId");
            final int _cursorIndexOfRemoteTransferId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteTransferId");
            final int _cursorIndexOfRemoteCustomerId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteCustomerId");
            final int _cursorIndexOfCustomerMobileUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "customerMobileUuid");
            final int _cursorIndexOfPaymentReference = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentReference");
            final int _cursorIndexOfRemoteInvoiceId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteInvoiceId");
            final int _cursorIndexOfRemoteInvoiceCode = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteInvoiceCode");
            final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "syncStatus");
            final int _cursorIndexOfSyncError = CursorUtil.getColumnIndexOrThrow(_cursor, "syncError");
            final int _cursorIndexOfIncidentId = CursorUtil.getColumnIndexOrThrow(_cursor, "incidentId");
            final int _cursorIndexOfSyncedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "syncedAt");
            final int _cursorIndexOfIssuedAtIso = CursorUtil.getColumnIndexOrThrow(_cursor, "issuedAtIso");
            final int _cursorIndexOfLlevaCai = CursorUtil.getColumnIndexOrThrow(_cursor, "llevaCai");
            final int _cursorIndexOfEsDocumentoFiscal = CursorUtil.getColumnIndexOrThrow(_cursor, "esDocumentoFiscal");
            final int _cursorIndexOfDiscountTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "discountTotal");
            final int _cursorIndexOfCashReceived = CursorUtil.getColumnIndexOrThrow(_cursor, "cashReceived");
            final int _cursorIndexOfChangeGiven = CursorUtil.getColumnIndexOrThrow(_cursor, "changeGiven");
            final int _cursorIndexOfBankName = CursorUtil.getColumnIndexOrThrow(_cursor, "bankName");
            final LongSparseArray<ArrayList<InvoiceItemEntity>> _collectionItems = new LongSparseArray<ArrayList<InvoiceItemEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionItems.containsKey(_tmpKey)) {
                _collectionItems.put(_tmpKey, new ArrayList<InvoiceItemEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipinvoiceItemsAshnPolloreyVendedorforaneoDataLocalEntityInvoiceItemEntity(_collectionItems);
            final InvoiceWithItems _result;
            if (_cursor.moveToFirst()) {
              final InvoiceEntity _tmpInvoice;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final long _tmpRouteId;
              _tmpRouteId = _cursor.getLong(_cursorIndexOfRouteId);
              final DocumentType _tmpDocumentType;
              final String _tmp;
              _tmp = _cursor.getString(_cursorIndexOfDocumentType);
              _tmpDocumentType = __converters.toDocumentType(_tmp);
              final String _tmpDocumentNumber;
              _tmpDocumentNumber = _cursor.getString(_cursorIndexOfDocumentNumber);
              final long _tmpIssuedAt;
              _tmpIssuedAt = _cursor.getLong(_cursorIndexOfIssuedAt);
              final String _tmpSellerName;
              _tmpSellerName = _cursor.getString(_cursorIndexOfSellerName);
              final String _tmpVehicleId;
              _tmpVehicleId = _cursor.getString(_cursorIndexOfVehicleId);
              final Long _tmpCustomerId;
              if (_cursor.isNull(_cursorIndexOfCustomerId)) {
                _tmpCustomerId = null;
              } else {
                _tmpCustomerId = _cursor.getLong(_cursorIndexOfCustomerId);
              }
              final String _tmpCustomerNameSnapshot;
              _tmpCustomerNameSnapshot = _cursor.getString(_cursorIndexOfCustomerNameSnapshot);
              final String _tmpCustomerRtnSnapshot;
              _tmpCustomerRtnSnapshot = _cursor.getString(_cursorIndexOfCustomerRtnSnapshot);
              final boolean _tmpIsCounterSale;
              final int _tmp_1;
              _tmp_1 = _cursor.getInt(_cursorIndexOfIsCounterSale);
              _tmpIsCounterSale = _tmp_1 != 0;
              final PaymentMethod _tmpPaymentMethod;
              final String _tmp_2;
              _tmp_2 = _cursor.getString(_cursorIndexOfPaymentMethod);
              _tmpPaymentMethod = __converters.toPaymentMethod(_tmp_2);
              final BigDecimal _tmpSubtotal;
              final String _tmp_3;
              if (_cursor.isNull(_cursorIndexOfSubtotal)) {
                _tmp_3 = null;
              } else {
                _tmp_3 = _cursor.getString(_cursorIndexOfSubtotal);
              }
              final BigDecimal _tmp_4 = __converters.toBigDecimal(_tmp_3);
              if (_tmp_4 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpSubtotal = _tmp_4;
              }
              final int _tmpTaxRatePercent;
              _tmpTaxRatePercent = _cursor.getInt(_cursorIndexOfTaxRatePercent);
              final BigDecimal _tmpTaxAmount;
              final String _tmp_5;
              if (_cursor.isNull(_cursorIndexOfTaxAmount)) {
                _tmp_5 = null;
              } else {
                _tmp_5 = _cursor.getString(_cursorIndexOfTaxAmount);
              }
              final BigDecimal _tmp_6 = __converters.toBigDecimal(_tmp_5);
              if (_tmp_6 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpTaxAmount = _tmp_6;
              }
              final BigDecimal _tmpTotal;
              final String _tmp_7;
              if (_cursor.isNull(_cursorIndexOfTotal)) {
                _tmp_7 = null;
              } else {
                _tmp_7 = _cursor.getString(_cursorIndexOfTotal);
              }
              final BigDecimal _tmp_8 = __converters.toBigDecimal(_tmp_7);
              if (_tmp_8 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpTotal = _tmp_8;
              }
              final PrintStatus _tmpPrintStatus;
              final String _tmp_9;
              _tmp_9 = _cursor.getString(_cursorIndexOfPrintStatus);
              _tmpPrintStatus = __converters.toPrintStatus(_tmp_9);
              final int _tmpPrintCount;
              _tmpPrintCount = _cursor.getInt(_cursorIndexOfPrintCount);
              final String _tmpIssuerRtnDemo;
              _tmpIssuerRtnDemo = _cursor.getString(_cursorIndexOfIssuerRtnDemo);
              final String _tmpCaiDemo;
              _tmpCaiDemo = _cursor.getString(_cursorIndexOfCaiDemo);
              final String _tmpAuthorizedRangeDemo;
              _tmpAuthorizedRangeDemo = _cursor.getString(_cursorIndexOfAuthorizedRangeDemo);
              final String _tmpEmissionLimitDateDemo;
              _tmpEmissionLimitDateDemo = _cursor.getString(_cursorIndexOfEmissionLimitDateDemo);
              final String _tmpClientUuid;
              _tmpClientUuid = _cursor.getString(_cursorIndexOfClientUuid);
              final int _tmpLocalSequence;
              _tmpLocalSequence = _cursor.getInt(_cursorIndexOfLocalSequence);
              final String _tmpDeviceId;
              _tmpDeviceId = _cursor.getString(_cursorIndexOfDeviceId);
              final Long _tmpRemoteVehicleId;
              if (_cursor.isNull(_cursorIndexOfRemoteVehicleId)) {
                _tmpRemoteVehicleId = null;
              } else {
                _tmpRemoteVehicleId = _cursor.getLong(_cursorIndexOfRemoteVehicleId);
              }
              final Long _tmpRemoteTransferId;
              if (_cursor.isNull(_cursorIndexOfRemoteTransferId)) {
                _tmpRemoteTransferId = null;
              } else {
                _tmpRemoteTransferId = _cursor.getLong(_cursorIndexOfRemoteTransferId);
              }
              final Long _tmpRemoteCustomerId;
              if (_cursor.isNull(_cursorIndexOfRemoteCustomerId)) {
                _tmpRemoteCustomerId = null;
              } else {
                _tmpRemoteCustomerId = _cursor.getLong(_cursorIndexOfRemoteCustomerId);
              }
              final String _tmpCustomerMobileUuid;
              _tmpCustomerMobileUuid = _cursor.getString(_cursorIndexOfCustomerMobileUuid);
              final String _tmpPaymentReference;
              _tmpPaymentReference = _cursor.getString(_cursorIndexOfPaymentReference);
              final Long _tmpRemoteInvoiceId;
              if (_cursor.isNull(_cursorIndexOfRemoteInvoiceId)) {
                _tmpRemoteInvoiceId = null;
              } else {
                _tmpRemoteInvoiceId = _cursor.getLong(_cursorIndexOfRemoteInvoiceId);
              }
              final String _tmpRemoteInvoiceCode;
              _tmpRemoteInvoiceCode = _cursor.getString(_cursorIndexOfRemoteInvoiceCode);
              final SyncStatus _tmpSyncStatus;
              final String _tmp_10;
              _tmp_10 = _cursor.getString(_cursorIndexOfSyncStatus);
              _tmpSyncStatus = __converters.toSyncStatus(_tmp_10);
              final String _tmpSyncError;
              _tmpSyncError = _cursor.getString(_cursorIndexOfSyncError);
              final Long _tmpIncidentId;
              if (_cursor.isNull(_cursorIndexOfIncidentId)) {
                _tmpIncidentId = null;
              } else {
                _tmpIncidentId = _cursor.getLong(_cursorIndexOfIncidentId);
              }
              final Long _tmpSyncedAt;
              if (_cursor.isNull(_cursorIndexOfSyncedAt)) {
                _tmpSyncedAt = null;
              } else {
                _tmpSyncedAt = _cursor.getLong(_cursorIndexOfSyncedAt);
              }
              final String _tmpIssuedAtIso;
              _tmpIssuedAtIso = _cursor.getString(_cursorIndexOfIssuedAtIso);
              final boolean _tmpLlevaCai;
              final int _tmp_11;
              _tmp_11 = _cursor.getInt(_cursorIndexOfLlevaCai);
              _tmpLlevaCai = _tmp_11 != 0;
              final boolean _tmpEsDocumentoFiscal;
              final int _tmp_12;
              _tmp_12 = _cursor.getInt(_cursorIndexOfEsDocumentoFiscal);
              _tmpEsDocumentoFiscal = _tmp_12 != 0;
              final BigDecimal _tmpDiscountTotal;
              final String _tmp_13;
              if (_cursor.isNull(_cursorIndexOfDiscountTotal)) {
                _tmp_13 = null;
              } else {
                _tmp_13 = _cursor.getString(_cursorIndexOfDiscountTotal);
              }
              final BigDecimal _tmp_14 = __converters.toBigDecimal(_tmp_13);
              if (_tmp_14 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpDiscountTotal = _tmp_14;
              }
              final BigDecimal _tmpCashReceived;
              final String _tmp_15;
              if (_cursor.isNull(_cursorIndexOfCashReceived)) {
                _tmp_15 = null;
              } else {
                _tmp_15 = _cursor.getString(_cursorIndexOfCashReceived);
              }
              final BigDecimal _tmp_16 = __converters.toBigDecimal(_tmp_15);
              if (_tmp_16 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpCashReceived = _tmp_16;
              }
              final BigDecimal _tmpChangeGiven;
              final String _tmp_17;
              if (_cursor.isNull(_cursorIndexOfChangeGiven)) {
                _tmp_17 = null;
              } else {
                _tmp_17 = _cursor.getString(_cursorIndexOfChangeGiven);
              }
              final BigDecimal _tmp_18 = __converters.toBigDecimal(_tmp_17);
              if (_tmp_18 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpChangeGiven = _tmp_18;
              }
              final String _tmpBankName;
              _tmpBankName = _cursor.getString(_cursorIndexOfBankName);
              _tmpInvoice = new InvoiceEntity(_tmpId,_tmpRouteId,_tmpDocumentType,_tmpDocumentNumber,_tmpIssuedAt,_tmpSellerName,_tmpVehicleId,_tmpCustomerId,_tmpCustomerNameSnapshot,_tmpCustomerRtnSnapshot,_tmpIsCounterSale,_tmpPaymentMethod,_tmpSubtotal,_tmpTaxRatePercent,_tmpTaxAmount,_tmpTotal,_tmpPrintStatus,_tmpPrintCount,_tmpIssuerRtnDemo,_tmpCaiDemo,_tmpAuthorizedRangeDemo,_tmpEmissionLimitDateDemo,_tmpClientUuid,_tmpLocalSequence,_tmpDeviceId,_tmpRemoteVehicleId,_tmpRemoteTransferId,_tmpRemoteCustomerId,_tmpCustomerMobileUuid,_tmpPaymentReference,_tmpRemoteInvoiceId,_tmpRemoteInvoiceCode,_tmpSyncStatus,_tmpSyncError,_tmpIncidentId,_tmpSyncedAt,_tmpIssuedAtIso,_tmpLlevaCai,_tmpEsDocumentoFiscal,_tmpDiscountTotal,_tmpCashReceived,_tmpChangeGiven,_tmpBankName);
              final ArrayList<InvoiceItemEntity> _tmpItemsCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpItemsCollection = _collectionItems.get(_tmpKey_1);
              _result = new InvoiceWithItems(_tmpInvoice,_tmpItemsCollection);
            } else {
              _result = null;
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
            _statement.release();
          }
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object getPendingOrRetryableInvoices(
      final Continuation<? super List<InvoiceWithItems>> $completion) {
    final String _sql = "SELECT * FROM invoices WHERE syncStatus IN ('PENDING', 'ERROR') ORDER BY localSequence ASC, issuedAt ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, true, _cancellationSignal, new Callable<List<InvoiceWithItems>>() {
      @Override
      @NonNull
      public List<InvoiceWithItems> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfRouteId = CursorUtil.getColumnIndexOrThrow(_cursor, "routeId");
            final int _cursorIndexOfDocumentType = CursorUtil.getColumnIndexOrThrow(_cursor, "documentType");
            final int _cursorIndexOfDocumentNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "documentNumber");
            final int _cursorIndexOfIssuedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "issuedAt");
            final int _cursorIndexOfSellerName = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerName");
            final int _cursorIndexOfVehicleId = CursorUtil.getColumnIndexOrThrow(_cursor, "vehicleId");
            final int _cursorIndexOfCustomerId = CursorUtil.getColumnIndexOrThrow(_cursor, "customerId");
            final int _cursorIndexOfCustomerNameSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "customerNameSnapshot");
            final int _cursorIndexOfCustomerRtnSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "customerRtnSnapshot");
            final int _cursorIndexOfIsCounterSale = CursorUtil.getColumnIndexOrThrow(_cursor, "isCounterSale");
            final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentMethod");
            final int _cursorIndexOfSubtotal = CursorUtil.getColumnIndexOrThrow(_cursor, "subtotal");
            final int _cursorIndexOfTaxRatePercent = CursorUtil.getColumnIndexOrThrow(_cursor, "taxRatePercent");
            final int _cursorIndexOfTaxAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "taxAmount");
            final int _cursorIndexOfTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "total");
            final int _cursorIndexOfPrintStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "printStatus");
            final int _cursorIndexOfPrintCount = CursorUtil.getColumnIndexOrThrow(_cursor, "printCount");
            final int _cursorIndexOfIssuerRtnDemo = CursorUtil.getColumnIndexOrThrow(_cursor, "issuerRtnDemo");
            final int _cursorIndexOfCaiDemo = CursorUtil.getColumnIndexOrThrow(_cursor, "caiDemo");
            final int _cursorIndexOfAuthorizedRangeDemo = CursorUtil.getColumnIndexOrThrow(_cursor, "authorizedRangeDemo");
            final int _cursorIndexOfEmissionLimitDateDemo = CursorUtil.getColumnIndexOrThrow(_cursor, "emissionLimitDateDemo");
            final int _cursorIndexOfClientUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "clientUuid");
            final int _cursorIndexOfLocalSequence = CursorUtil.getColumnIndexOrThrow(_cursor, "localSequence");
            final int _cursorIndexOfDeviceId = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceId");
            final int _cursorIndexOfRemoteVehicleId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteVehicleId");
            final int _cursorIndexOfRemoteTransferId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteTransferId");
            final int _cursorIndexOfRemoteCustomerId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteCustomerId");
            final int _cursorIndexOfCustomerMobileUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "customerMobileUuid");
            final int _cursorIndexOfPaymentReference = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentReference");
            final int _cursorIndexOfRemoteInvoiceId = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteInvoiceId");
            final int _cursorIndexOfRemoteInvoiceCode = CursorUtil.getColumnIndexOrThrow(_cursor, "remoteInvoiceCode");
            final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "syncStatus");
            final int _cursorIndexOfSyncError = CursorUtil.getColumnIndexOrThrow(_cursor, "syncError");
            final int _cursorIndexOfIncidentId = CursorUtil.getColumnIndexOrThrow(_cursor, "incidentId");
            final int _cursorIndexOfSyncedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "syncedAt");
            final int _cursorIndexOfIssuedAtIso = CursorUtil.getColumnIndexOrThrow(_cursor, "issuedAtIso");
            final int _cursorIndexOfLlevaCai = CursorUtil.getColumnIndexOrThrow(_cursor, "llevaCai");
            final int _cursorIndexOfEsDocumentoFiscal = CursorUtil.getColumnIndexOrThrow(_cursor, "esDocumentoFiscal");
            final int _cursorIndexOfDiscountTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "discountTotal");
            final int _cursorIndexOfCashReceived = CursorUtil.getColumnIndexOrThrow(_cursor, "cashReceived");
            final int _cursorIndexOfChangeGiven = CursorUtil.getColumnIndexOrThrow(_cursor, "changeGiven");
            final int _cursorIndexOfBankName = CursorUtil.getColumnIndexOrThrow(_cursor, "bankName");
            final LongSparseArray<ArrayList<InvoiceItemEntity>> _collectionItems = new LongSparseArray<ArrayList<InvoiceItemEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionItems.containsKey(_tmpKey)) {
                _collectionItems.put(_tmpKey, new ArrayList<InvoiceItemEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipinvoiceItemsAshnPolloreyVendedorforaneoDataLocalEntityInvoiceItemEntity(_collectionItems);
            final List<InvoiceWithItems> _result = new ArrayList<InvoiceWithItems>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final InvoiceWithItems _item;
              final InvoiceEntity _tmpInvoice;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final long _tmpRouteId;
              _tmpRouteId = _cursor.getLong(_cursorIndexOfRouteId);
              final DocumentType _tmpDocumentType;
              final String _tmp;
              _tmp = _cursor.getString(_cursorIndexOfDocumentType);
              _tmpDocumentType = __converters.toDocumentType(_tmp);
              final String _tmpDocumentNumber;
              _tmpDocumentNumber = _cursor.getString(_cursorIndexOfDocumentNumber);
              final long _tmpIssuedAt;
              _tmpIssuedAt = _cursor.getLong(_cursorIndexOfIssuedAt);
              final String _tmpSellerName;
              _tmpSellerName = _cursor.getString(_cursorIndexOfSellerName);
              final String _tmpVehicleId;
              _tmpVehicleId = _cursor.getString(_cursorIndexOfVehicleId);
              final Long _tmpCustomerId;
              if (_cursor.isNull(_cursorIndexOfCustomerId)) {
                _tmpCustomerId = null;
              } else {
                _tmpCustomerId = _cursor.getLong(_cursorIndexOfCustomerId);
              }
              final String _tmpCustomerNameSnapshot;
              _tmpCustomerNameSnapshot = _cursor.getString(_cursorIndexOfCustomerNameSnapshot);
              final String _tmpCustomerRtnSnapshot;
              _tmpCustomerRtnSnapshot = _cursor.getString(_cursorIndexOfCustomerRtnSnapshot);
              final boolean _tmpIsCounterSale;
              final int _tmp_1;
              _tmp_1 = _cursor.getInt(_cursorIndexOfIsCounterSale);
              _tmpIsCounterSale = _tmp_1 != 0;
              final PaymentMethod _tmpPaymentMethod;
              final String _tmp_2;
              _tmp_2 = _cursor.getString(_cursorIndexOfPaymentMethod);
              _tmpPaymentMethod = __converters.toPaymentMethod(_tmp_2);
              final BigDecimal _tmpSubtotal;
              final String _tmp_3;
              if (_cursor.isNull(_cursorIndexOfSubtotal)) {
                _tmp_3 = null;
              } else {
                _tmp_3 = _cursor.getString(_cursorIndexOfSubtotal);
              }
              final BigDecimal _tmp_4 = __converters.toBigDecimal(_tmp_3);
              if (_tmp_4 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpSubtotal = _tmp_4;
              }
              final int _tmpTaxRatePercent;
              _tmpTaxRatePercent = _cursor.getInt(_cursorIndexOfTaxRatePercent);
              final BigDecimal _tmpTaxAmount;
              final String _tmp_5;
              if (_cursor.isNull(_cursorIndexOfTaxAmount)) {
                _tmp_5 = null;
              } else {
                _tmp_5 = _cursor.getString(_cursorIndexOfTaxAmount);
              }
              final BigDecimal _tmp_6 = __converters.toBigDecimal(_tmp_5);
              if (_tmp_6 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpTaxAmount = _tmp_6;
              }
              final BigDecimal _tmpTotal;
              final String _tmp_7;
              if (_cursor.isNull(_cursorIndexOfTotal)) {
                _tmp_7 = null;
              } else {
                _tmp_7 = _cursor.getString(_cursorIndexOfTotal);
              }
              final BigDecimal _tmp_8 = __converters.toBigDecimal(_tmp_7);
              if (_tmp_8 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpTotal = _tmp_8;
              }
              final PrintStatus _tmpPrintStatus;
              final String _tmp_9;
              _tmp_9 = _cursor.getString(_cursorIndexOfPrintStatus);
              _tmpPrintStatus = __converters.toPrintStatus(_tmp_9);
              final int _tmpPrintCount;
              _tmpPrintCount = _cursor.getInt(_cursorIndexOfPrintCount);
              final String _tmpIssuerRtnDemo;
              _tmpIssuerRtnDemo = _cursor.getString(_cursorIndexOfIssuerRtnDemo);
              final String _tmpCaiDemo;
              _tmpCaiDemo = _cursor.getString(_cursorIndexOfCaiDemo);
              final String _tmpAuthorizedRangeDemo;
              _tmpAuthorizedRangeDemo = _cursor.getString(_cursorIndexOfAuthorizedRangeDemo);
              final String _tmpEmissionLimitDateDemo;
              _tmpEmissionLimitDateDemo = _cursor.getString(_cursorIndexOfEmissionLimitDateDemo);
              final String _tmpClientUuid;
              _tmpClientUuid = _cursor.getString(_cursorIndexOfClientUuid);
              final int _tmpLocalSequence;
              _tmpLocalSequence = _cursor.getInt(_cursorIndexOfLocalSequence);
              final String _tmpDeviceId;
              _tmpDeviceId = _cursor.getString(_cursorIndexOfDeviceId);
              final Long _tmpRemoteVehicleId;
              if (_cursor.isNull(_cursorIndexOfRemoteVehicleId)) {
                _tmpRemoteVehicleId = null;
              } else {
                _tmpRemoteVehicleId = _cursor.getLong(_cursorIndexOfRemoteVehicleId);
              }
              final Long _tmpRemoteTransferId;
              if (_cursor.isNull(_cursorIndexOfRemoteTransferId)) {
                _tmpRemoteTransferId = null;
              } else {
                _tmpRemoteTransferId = _cursor.getLong(_cursorIndexOfRemoteTransferId);
              }
              final Long _tmpRemoteCustomerId;
              if (_cursor.isNull(_cursorIndexOfRemoteCustomerId)) {
                _tmpRemoteCustomerId = null;
              } else {
                _tmpRemoteCustomerId = _cursor.getLong(_cursorIndexOfRemoteCustomerId);
              }
              final String _tmpCustomerMobileUuid;
              _tmpCustomerMobileUuid = _cursor.getString(_cursorIndexOfCustomerMobileUuid);
              final String _tmpPaymentReference;
              _tmpPaymentReference = _cursor.getString(_cursorIndexOfPaymentReference);
              final Long _tmpRemoteInvoiceId;
              if (_cursor.isNull(_cursorIndexOfRemoteInvoiceId)) {
                _tmpRemoteInvoiceId = null;
              } else {
                _tmpRemoteInvoiceId = _cursor.getLong(_cursorIndexOfRemoteInvoiceId);
              }
              final String _tmpRemoteInvoiceCode;
              _tmpRemoteInvoiceCode = _cursor.getString(_cursorIndexOfRemoteInvoiceCode);
              final SyncStatus _tmpSyncStatus;
              final String _tmp_10;
              _tmp_10 = _cursor.getString(_cursorIndexOfSyncStatus);
              _tmpSyncStatus = __converters.toSyncStatus(_tmp_10);
              final String _tmpSyncError;
              _tmpSyncError = _cursor.getString(_cursorIndexOfSyncError);
              final Long _tmpIncidentId;
              if (_cursor.isNull(_cursorIndexOfIncidentId)) {
                _tmpIncidentId = null;
              } else {
                _tmpIncidentId = _cursor.getLong(_cursorIndexOfIncidentId);
              }
              final Long _tmpSyncedAt;
              if (_cursor.isNull(_cursorIndexOfSyncedAt)) {
                _tmpSyncedAt = null;
              } else {
                _tmpSyncedAt = _cursor.getLong(_cursorIndexOfSyncedAt);
              }
              final String _tmpIssuedAtIso;
              _tmpIssuedAtIso = _cursor.getString(_cursorIndexOfIssuedAtIso);
              final boolean _tmpLlevaCai;
              final int _tmp_11;
              _tmp_11 = _cursor.getInt(_cursorIndexOfLlevaCai);
              _tmpLlevaCai = _tmp_11 != 0;
              final boolean _tmpEsDocumentoFiscal;
              final int _tmp_12;
              _tmp_12 = _cursor.getInt(_cursorIndexOfEsDocumentoFiscal);
              _tmpEsDocumentoFiscal = _tmp_12 != 0;
              final BigDecimal _tmpDiscountTotal;
              final String _tmp_13;
              if (_cursor.isNull(_cursorIndexOfDiscountTotal)) {
                _tmp_13 = null;
              } else {
                _tmp_13 = _cursor.getString(_cursorIndexOfDiscountTotal);
              }
              final BigDecimal _tmp_14 = __converters.toBigDecimal(_tmp_13);
              if (_tmp_14 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpDiscountTotal = _tmp_14;
              }
              final BigDecimal _tmpCashReceived;
              final String _tmp_15;
              if (_cursor.isNull(_cursorIndexOfCashReceived)) {
                _tmp_15 = null;
              } else {
                _tmp_15 = _cursor.getString(_cursorIndexOfCashReceived);
              }
              final BigDecimal _tmp_16 = __converters.toBigDecimal(_tmp_15);
              if (_tmp_16 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpCashReceived = _tmp_16;
              }
              final BigDecimal _tmpChangeGiven;
              final String _tmp_17;
              if (_cursor.isNull(_cursorIndexOfChangeGiven)) {
                _tmp_17 = null;
              } else {
                _tmp_17 = _cursor.getString(_cursorIndexOfChangeGiven);
              }
              final BigDecimal _tmp_18 = __converters.toBigDecimal(_tmp_17);
              if (_tmp_18 == null) {
                throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
              } else {
                _tmpChangeGiven = _tmp_18;
              }
              final String _tmpBankName;
              _tmpBankName = _cursor.getString(_cursorIndexOfBankName);
              _tmpInvoice = new InvoiceEntity(_tmpId,_tmpRouteId,_tmpDocumentType,_tmpDocumentNumber,_tmpIssuedAt,_tmpSellerName,_tmpVehicleId,_tmpCustomerId,_tmpCustomerNameSnapshot,_tmpCustomerRtnSnapshot,_tmpIsCounterSale,_tmpPaymentMethod,_tmpSubtotal,_tmpTaxRatePercent,_tmpTaxAmount,_tmpTotal,_tmpPrintStatus,_tmpPrintCount,_tmpIssuerRtnDemo,_tmpCaiDemo,_tmpAuthorizedRangeDemo,_tmpEmissionLimitDateDemo,_tmpClientUuid,_tmpLocalSequence,_tmpDeviceId,_tmpRemoteVehicleId,_tmpRemoteTransferId,_tmpRemoteCustomerId,_tmpCustomerMobileUuid,_tmpPaymentReference,_tmpRemoteInvoiceId,_tmpRemoteInvoiceCode,_tmpSyncStatus,_tmpSyncError,_tmpIncidentId,_tmpSyncedAt,_tmpIssuedAtIso,_tmpLlevaCai,_tmpEsDocumentoFiscal,_tmpDiscountTotal,_tmpCashReceived,_tmpChangeGiven,_tmpBankName);
              final ArrayList<InvoiceItemEntity> _tmpItemsCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpItemsCollection = _collectionItems.get(_tmpKey_1);
              _item = new InvoiceWithItems(_tmpInvoice,_tmpItemsCollection);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
            _statement.release();
          }
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<Integer> observePendingSyncCount() {
    final String _sql = "SELECT COUNT(*) FROM invoices WHERE syncStatus IN ('PENDING', 'SYNCING', 'ERROR')";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"invoices"}, new Callable<Integer>() {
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
  public Flow<Integer> observeConflictCount() {
    final String _sql = "SELECT COUNT(*) FROM invoices WHERE syncStatus = 'CONFLICT'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"invoices"}, new Callable<Integer>() {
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
  public Flow<Integer> observeErrorCount() {
    final String _sql = "SELECT COUNT(*) FROM invoices WHERE syncStatus = 'ERROR'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"invoices"}, new Callable<Integer>() {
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
  public Object countByDocumentType(final DocumentType documentType,
      final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM invoices WHERE documentType = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    final String _tmp = __converters.fromDocumentType(documentType);
    _statement.bindString(_argIndex, _tmp);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(0);
            _result = _tmp_1;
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
  public Object getMaxLocalSequence(final long routeId,
      final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COALESCE(MAX(localSequence), 0) FROM invoices WHERE routeId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, routeId);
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

  private void __fetchRelationshipinvoiceItemsAshnPolloreyVendedorforaneoDataLocalEntityInvoiceItemEntity(
      @NonNull final LongSparseArray<ArrayList<InvoiceItemEntity>> _map) {
    if (_map.isEmpty()) {
      return;
    }
    if (_map.size() > RoomDatabase.MAX_BIND_PARAMETER_CNT) {
      RelationUtil.recursiveFetchLongSparseArray(_map, true, (map) -> {
        __fetchRelationshipinvoiceItemsAshnPolloreyVendedorforaneoDataLocalEntityInvoiceItemEntity(map);
        return Unit.INSTANCE;
      });
      return;
    }
    final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
    _stringBuilder.append("SELECT `id`,`invoiceId`,`productId`,`productCode`,`productName`,`unitOfMeasure`,`quantity`,`unitPrice`,`lineSubtotal`,`lineUuid`,`remoteCargaLineaId`,`remoteProductId`,`categoryName`,`unitCode`,`units`,`pounds`,`discount` FROM `invoice_items` WHERE `invoiceId` IN (");
    final int _inputSize = _map.size();
    StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
    _stringBuilder.append(")");
    final String _sql = _stringBuilder.toString();
    final int _argCount = 0 + _inputSize;
    final RoomSQLiteQuery _stmt = RoomSQLiteQuery.acquire(_sql, _argCount);
    int _argIndex = 1;
    for (int i = 0; i < _map.size(); i++) {
      final long _item = _map.keyAt(i);
      _stmt.bindLong(_argIndex, _item);
      _argIndex++;
    }
    final Cursor _cursor = DBUtil.query(__db, _stmt, false, null);
    try {
      final int _itemKeyIndex = CursorUtil.getColumnIndex(_cursor, "invoiceId");
      if (_itemKeyIndex == -1) {
        return;
      }
      final int _cursorIndexOfId = 0;
      final int _cursorIndexOfInvoiceId = 1;
      final int _cursorIndexOfProductId = 2;
      final int _cursorIndexOfProductCode = 3;
      final int _cursorIndexOfProductName = 4;
      final int _cursorIndexOfUnitOfMeasure = 5;
      final int _cursorIndexOfQuantity = 6;
      final int _cursorIndexOfUnitPrice = 7;
      final int _cursorIndexOfLineSubtotal = 8;
      final int _cursorIndexOfLineUuid = 9;
      final int _cursorIndexOfRemoteCargaLineaId = 10;
      final int _cursorIndexOfRemoteProductId = 11;
      final int _cursorIndexOfCategoryName = 12;
      final int _cursorIndexOfUnitCode = 13;
      final int _cursorIndexOfUnits = 14;
      final int _cursorIndexOfPounds = 15;
      final int _cursorIndexOfDiscount = 16;
      while (_cursor.moveToNext()) {
        final long _tmpKey;
        _tmpKey = _cursor.getLong(_itemKeyIndex);
        final ArrayList<InvoiceItemEntity> _tmpRelation = _map.get(_tmpKey);
        if (_tmpRelation != null) {
          final InvoiceItemEntity _item_1;
          final long _tmpId;
          _tmpId = _cursor.getLong(_cursorIndexOfId);
          final long _tmpInvoiceId;
          _tmpInvoiceId = _cursor.getLong(_cursorIndexOfInvoiceId);
          final long _tmpProductId;
          _tmpProductId = _cursor.getLong(_cursorIndexOfProductId);
          final String _tmpProductCode;
          _tmpProductCode = _cursor.getString(_cursorIndexOfProductCode);
          final String _tmpProductName;
          _tmpProductName = _cursor.getString(_cursorIndexOfProductName);
          final UnitOfMeasure _tmpUnitOfMeasure;
          final String _tmp;
          _tmp = _cursor.getString(_cursorIndexOfUnitOfMeasure);
          _tmpUnitOfMeasure = __converters.toUnitOfMeasure(_tmp);
          final BigDecimal _tmpQuantity;
          final String _tmp_1;
          if (_cursor.isNull(_cursorIndexOfQuantity)) {
            _tmp_1 = null;
          } else {
            _tmp_1 = _cursor.getString(_cursorIndexOfQuantity);
          }
          final BigDecimal _tmp_2 = __converters.toBigDecimal(_tmp_1);
          if (_tmp_2 == null) {
            throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
          } else {
            _tmpQuantity = _tmp_2;
          }
          final BigDecimal _tmpUnitPrice;
          final String _tmp_3;
          if (_cursor.isNull(_cursorIndexOfUnitPrice)) {
            _tmp_3 = null;
          } else {
            _tmp_3 = _cursor.getString(_cursorIndexOfUnitPrice);
          }
          final BigDecimal _tmp_4 = __converters.toBigDecimal(_tmp_3);
          if (_tmp_4 == null) {
            throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
          } else {
            _tmpUnitPrice = _tmp_4;
          }
          final BigDecimal _tmpLineSubtotal;
          final String _tmp_5;
          if (_cursor.isNull(_cursorIndexOfLineSubtotal)) {
            _tmp_5 = null;
          } else {
            _tmp_5 = _cursor.getString(_cursorIndexOfLineSubtotal);
          }
          final BigDecimal _tmp_6 = __converters.toBigDecimal(_tmp_5);
          if (_tmp_6 == null) {
            throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
          } else {
            _tmpLineSubtotal = _tmp_6;
          }
          final String _tmpLineUuid;
          _tmpLineUuid = _cursor.getString(_cursorIndexOfLineUuid);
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
          final String _tmpCategoryName;
          _tmpCategoryName = _cursor.getString(_cursorIndexOfCategoryName);
          final String _tmpUnitCode;
          _tmpUnitCode = _cursor.getString(_cursorIndexOfUnitCode);
          final BigDecimal _tmpUnits;
          final String _tmp_7;
          if (_cursor.isNull(_cursorIndexOfUnits)) {
            _tmp_7 = null;
          } else {
            _tmp_7 = _cursor.getString(_cursorIndexOfUnits);
          }
          final BigDecimal _tmp_8 = __converters.toBigDecimal(_tmp_7);
          if (_tmp_8 == null) {
            throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
          } else {
            _tmpUnits = _tmp_8;
          }
          final BigDecimal _tmpPounds;
          final String _tmp_9;
          if (_cursor.isNull(_cursorIndexOfPounds)) {
            _tmp_9 = null;
          } else {
            _tmp_9 = _cursor.getString(_cursorIndexOfPounds);
          }
          final BigDecimal _tmp_10 = __converters.toBigDecimal(_tmp_9);
          if (_tmp_10 == null) {
            throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
          } else {
            _tmpPounds = _tmp_10;
          }
          final BigDecimal _tmpDiscount;
          final String _tmp_11;
          if (_cursor.isNull(_cursorIndexOfDiscount)) {
            _tmp_11 = null;
          } else {
            _tmp_11 = _cursor.getString(_cursorIndexOfDiscount);
          }
          final BigDecimal _tmp_12 = __converters.toBigDecimal(_tmp_11);
          if (_tmp_12 == null) {
            throw new IllegalStateException("Expected NON-NULL 'java.math.BigDecimal', but it was NULL.");
          } else {
            _tmpDiscount = _tmp_12;
          }
          _item_1 = new InvoiceItemEntity(_tmpId,_tmpInvoiceId,_tmpProductId,_tmpProductCode,_tmpProductName,_tmpUnitOfMeasure,_tmpQuantity,_tmpUnitPrice,_tmpLineSubtotal,_tmpLineUuid,_tmpRemoteCargaLineaId,_tmpRemoteProductId,_tmpCategoryName,_tmpUnitCode,_tmpUnits,_tmpPounds,_tmpDiscount);
          _tmpRelation.add(_item_1);
        }
      }
    } finally {
      _cursor.close();
    }
  }
}
