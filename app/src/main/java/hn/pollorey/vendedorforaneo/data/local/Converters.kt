package hn.pollorey.vendedorforaneo.data.local

import androidx.room.TypeConverter
import hn.pollorey.vendedorforaneo.domain.model.DocumentType
import hn.pollorey.vendedorforaneo.domain.model.InventoryMovementType
import hn.pollorey.vendedorforaneo.domain.model.PaymentMethod
import hn.pollorey.vendedorforaneo.domain.model.PrintStatus
import hn.pollorey.vendedorforaneo.domain.model.PrinterLanguage
import hn.pollorey.vendedorforaneo.domain.model.RouteStatus
import hn.pollorey.vendedorforaneo.domain.model.SyncStatus
import hn.pollorey.vendedorforaneo.domain.model.UnitOfMeasure
import java.math.BigDecimal

class Converters {

    @TypeConverter
    fun fromBigDecimal(value: BigDecimal?): String? = value?.toPlainString()

    @TypeConverter
    fun toBigDecimal(value: String?): BigDecimal? = value?.let { BigDecimal(it) }

    @TypeConverter
    fun fromUnitOfMeasure(value: UnitOfMeasure): String = value.name

    @TypeConverter
    fun toUnitOfMeasure(value: String): UnitOfMeasure = UnitOfMeasure.valueOf(value)

    @TypeConverter
    fun fromRouteStatus(value: RouteStatus): String = value.name

    @TypeConverter
    fun toRouteStatus(value: String): RouteStatus = RouteStatus.valueOf(value)

    @TypeConverter
    fun fromDocumentType(value: DocumentType): String = value.name

    @TypeConverter
    fun toDocumentType(value: String): DocumentType = DocumentType.valueOf(value)

    @TypeConverter
    fun fromPaymentMethod(value: PaymentMethod): String = value.name

    @TypeConverter
    fun toPaymentMethod(value: String): PaymentMethod = PaymentMethod.valueOf(value)

    @TypeConverter
    fun fromPrintStatus(value: PrintStatus): String = value.name

    @TypeConverter
    fun toPrintStatus(value: String): PrintStatus = PrintStatus.valueOf(value)

    @TypeConverter
    fun fromMovementType(value: InventoryMovementType): String = value.name

    @TypeConverter
    fun toMovementType(value: String): InventoryMovementType = InventoryMovementType.valueOf(value)

    @TypeConverter
    fun fromPrinterLanguage(value: PrinterLanguage): String = value.name

    @TypeConverter
    fun toPrinterLanguage(value: String): PrinterLanguage = PrinterLanguage.valueOf(value)

    @TypeConverter
    fun fromSyncStatus(value: SyncStatus): String = value.name

    @TypeConverter
    fun toSyncStatus(value: String): SyncStatus =
        runCatching { SyncStatus.valueOf(value) }.getOrDefault(SyncStatus.PENDING)
}
