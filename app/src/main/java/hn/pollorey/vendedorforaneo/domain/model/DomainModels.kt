package hn.pollorey.vendedorforaneo.domain.model

import hn.pollorey.vendedorforaneo.core.utils.Formatters
import hn.pollorey.vendedorforaneo.data.local.dao.InvoiceWithItems
import hn.pollorey.vendedorforaneo.data.local.entity.ProductEntity
import hn.pollorey.vendedorforaneo.data.local.entity.RouteLoadItemEntity
import java.math.BigDecimal

/**
 * Credenciales de referencia (la autenticación principal se ejecuta contra Django API).
 */
data class DemoSellerCredential(
    val username: String,
    val password: String,
    val sellerName: String,
    val defaultVehicleId: String
)

object DemoCredentialsCatalog {
    val sellers: List<DemoSellerCredential> = listOf(
        DemoSellerCredential(
            username = "vendedor",
            password = "",
            sellerName = "Vendedor Ruta Foránea",
            defaultVehicleId = "Camión 1"
        )
    )
}

data class WarehouseStockItem(
    val remoteProductId: Long,
    val code: String,
    val description: String,
    val unit: UnitOfMeasure,
    val unitCode: String,
    val unitPrice: BigDecimal,
    val warehouseAvailable: BigDecimal
)

data class TransferRequestItem(
    val remoteProductId: Long,
    val quantity: BigDecimal
)

data class LoadItemInput(
    val product: ProductEntity,
    val quantity: BigDecimal
)

data class InvoiceLineRequest(
    val loadItemId: Long,
    val productId: Long,
    val quantity: BigDecimal,
    val appliedUnitPrice: BigDecimal? = null,
    val baseUnitPrice: BigDecimal? = null,
    val minUnitPrice: BigDecimal? = null,
    val isSpecialPrice: Boolean = false
)

data class CreateInvoiceRequest(
    val routeId: Long,
    val customerId: Long?,
    val remoteCustomerId: Long?,
    val customerMobileUuid: String,
    val customerName: String,
    val customerRtn: String,
    val isCounterSale: Boolean,
    val llevaCai: Boolean = false,
    val documentType: DocumentType,
    val paymentMethod: PaymentMethod,
    val paymentReference: String = "",
    val bankName: String = "",
    val discountPercent: BigDecimal = BigDecimal.ZERO,
    val taxRatePercent: Int = 0,
    val cashReceived: BigDecimal = BigDecimal.ZERO,
    val changeGiven: BigDecimal = BigDecimal.ZERO,
    val items: List<InvoiceLineRequest>
)

data class CashCountDeclaration(
    val bills500: Int = 0,
    val bills200: Int = 0,
    val bills100: Int = 0,
    val bills50: Int = 0,
    val bills20: Int = 0,
    val bills10: Int = 0,
    val bills5: Int = 0,
    val bills2: Int = 0,
    val bills1: Int = 0,
    val coinsTotal: BigDecimal = BigDecimal.ZERO,
    val vouchersTotal: BigDecimal = BigDecimal.ZERO,
    val remainingCrates: Int = 0
) {
    val totalCashCounted: BigDecimal
        get() {
            val billsSum = BigDecimal(
                bills500 * 500 +
                    bills200 * 200 +
                    bills100 * 100 +
                    bills50 * 50 +
                    bills20 * 20 +
                    bills10 * 10 +
                    bills5 * 5 +
                    bills2 * 2 +
                    bills1
            )
            return Formatters.scaleMoney(billsSum.add(coinsTotal))
        }
}

object HonduranBanks {
    val options = listOf(
        "Banco Atlántida",
        "Banco de Occidente",
        "Banco Cuscatlán",
        "Davivienda",
        "BAC",
        "Otros"
    )
}

data class ReturnLineDeclaration(
    val remoteProductId: Long,
    val productCode: String,
    val productName: String,
    val unit: UnitOfMeasure,
    val declaredRemaining: BigDecimal,
    val damagedQuantity: BigDecimal,
    val lossQuantity: BigDecimal
)

data class LoadSummary(
    val distinctProducts: Int,
    val totalUnits: BigDecimal,
    val totalPounds: BigDecimal,
    val estimatedValue: BigDecimal
)

data class SettlementInventoryRow(
    val productId: Long,
    val productCode: String,
    val productName: String,
    val unit: UnitOfMeasure,
    val unitPrice: BigDecimal,
    val initialQuantity: BigDecimal,
    val soldQuantity: BigDecimal,
    val remainingQuantity: BigDecimal,
    val difference: BigDecimal
)

data class RouteSettlementSummary(
    val routeId: Long,
    val sellerName: String,
    val vehicleId: String,
    val workDate: String,
    val status: RouteStatus,
    val loadConfirmedAt: Long?,
    val startedAt: Long?,
    val finishedAt: Long?,
    val invoiceCount: Int,
    val totalSubtotal: BigDecimal,
    val totalTax: BigDecimal,
    val totalSales: BigDecimal,
    val cashSales: BigDecimal,
    val cashCount: Int,
    val transferSales: BigDecimal,
    val transferCount: Int,
    val initialInventoryValue: BigDecimal,
    val remainingInventoryValue: BigDecimal,
    val inventoryRows: List<SettlementInventoryRow>
)

data class SyncRunSummary(
    val customersSynced: Int = 0,
    val customersConflicts: Int = 0,
    val customersErrors: Int = 0,
    val tasksSynced: Int = 0,
    val tasksErrors: Int = 0,
    val invoicesSynced: Int = 0,
    val invoicesAlreadySynced: Int = 0,
    val invoicesConflicts: Int = 0,
    val invoicesErrors: Int = 0,
    val finishesSynced: Int = 0,
    val finishesErrors: Int = 0,
    val cxcPaymentsSynced: Int = 0,
    val cxcPaymentsErrors: Int = 0,
    val message: String = ""
)

object DomainCalculations {
    fun summarizeLoad(items: List<RouteLoadItemEntity>): LoadSummary {
        var units = BigDecimal.ZERO
        var pounds = BigDecimal.ZERO
        var totalValue = BigDecimal.ZERO

        for (item in items) {
            when (item.unitSnapshot) {
                UnitOfMeasure.UNIDAD -> units = units.add(item.loadedQuantity)
                UnitOfMeasure.LIBRA -> pounds = pounds.add(item.loadedQuantity)
            }
            totalValue = totalValue.add(item.loadedQuantity.multiply(item.unitPriceSnapshot))
        }
        return LoadSummary(
            distinctProducts = items.size,
            totalUnits = units,
            totalPounds = pounds,
            estimatedValue = totalValue
        )
    }

    fun summarizeDraftLoad(items: List<LoadItemInput>): LoadSummary {
        var units = BigDecimal.ZERO
        var pounds = BigDecimal.ZERO
        var totalValue = BigDecimal.ZERO

        for (item in items) {
            if (item.quantity <= BigDecimal.ZERO) continue
            when (item.product.unitOfMeasure) {
                UnitOfMeasure.UNIDAD -> units = units.add(item.quantity)
                UnitOfMeasure.LIBRA -> pounds = pounds.add(item.quantity)
            }
            totalValue = totalValue.add(item.quantity.multiply(item.product.unitPrice))
        }
        return LoadSummary(
            distinctProducts = items.count { it.quantity > BigDecimal.ZERO },
            totalUnits = units,
            totalPounds = pounds,
            estimatedValue = totalValue
        )
    }

    /**
     * Cruza inventario cargado vs líneas vendidas usando clave estable
     * (remoteProductId -> código exacto -> productId local) para evitar desajustes
     * cuando el catálogo local se resincroniza con Django.
     */
    fun buildSettlementInventoryRows(
        loadItems: List<RouteLoadItemEntity>,
        invoices: List<InvoiceWithItems>
    ): Triple<List<SettlementInventoryRow>, BigDecimal, BigDecimal> {
        val soldByRemoteId = mutableMapOf<Long, BigDecimal>()
        val soldByCode = mutableMapOf<String, BigDecimal>()
        val soldByLocalId = mutableMapOf<Long, BigDecimal>()

        for (inv in invoices) {
            for (line in inv.items) {
                val remoteId = line.remoteProductId
                if (remoteId != null && remoteId > 0L) {
                    soldByRemoteId[remoteId] = (soldByRemoteId[remoteId] ?: BigDecimal.ZERO).add(line.quantity)
                }
                val codeKey = line.productCode.trim()
                if (codeKey.isNotEmpty()) {
                    soldByCode[codeKey] = (soldByCode[codeKey] ?: BigDecimal.ZERO).add(line.quantity)
                }
                soldByLocalId[line.productId] = (soldByLocalId[line.productId] ?: BigDecimal.ZERO).add(line.quantity)
            }
        }

        val groupedLoads = loadItems.groupBy { item ->
            when {
                item.remoteProductId != null && item.remoteProductId > 0L -> "remote:${item.remoteProductId}"
                item.productCodeSnapshot.isNotBlank() -> "code:${item.productCodeSnapshot.trim()}"
                else -> "local:${item.productId}"
            }
        }

        var initialValue = BigDecimal.ZERO
        var remainingValue = BigDecimal.ZERO

        val rows = groupedLoads.values.map { list ->
            val first = list.first()
            val loaded = Formatters.scaleQuantity(list.fold(BigDecimal.ZERO) { acc, i -> acc.add(i.loadedQuantity) })
            val remaining = Formatters.scaleQuantity(list.fold(BigDecimal.ZERO) { acc, i -> acc.add(i.remainingQuantity) })
            val matchedSold = first.remoteProductId?.takeIf { it > 0L }?.let { soldByRemoteId[it] }
                ?: first.productCodeSnapshot.trim().takeIf { it.isNotEmpty() }?.let { soldByCode[it] }
                ?: soldByLocalId[first.productId]
                ?: BigDecimal.ZERO
            val sold = Formatters.scaleQuantity(matchedSold)
            val expectedRemaining = Formatters.scaleQuantity(loaded.subtract(sold))
            val difference = Formatters.scaleQuantity(remaining.subtract(expectedRemaining))
            initialValue = initialValue.add(loaded.multiply(first.unitPriceSnapshot))
            remainingValue = remainingValue.add(remaining.multiply(first.unitPriceSnapshot))
            SettlementInventoryRow(
                productId = first.remoteProductId ?: first.productId,
                productCode = first.productCodeSnapshot,
                productName = first.productNameSnapshot,
                unit = first.unitSnapshot,
                unitPrice = first.unitPriceSnapshot,
                initialQuantity = loaded,
                soldQuantity = sold,
                remainingQuantity = remaining,
                difference = difference
            )
        }

        return Triple(rows, Formatters.scaleMoney(initialValue), Formatters.scaleMoney(remainingValue))
    }
}
