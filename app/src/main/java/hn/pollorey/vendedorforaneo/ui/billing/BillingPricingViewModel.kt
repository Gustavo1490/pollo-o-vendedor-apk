package hn.pollorey.vendedorforaneo.ui.billing

import hn.pollorey.vendedorforaneo.core.utils.Formatters
import hn.pollorey.vendedorforaneo.data.local.entity.CustomerEntity
import hn.pollorey.vendedorforaneo.data.local.entity.PrecioEspecialClienteEntity
import hn.pollorey.vendedorforaneo.data.local.entity.ProductEntity
import hn.pollorey.vendedorforaneo.data.local.entity.RouteLoadItemEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.math.BigDecimal
import java.math.RoundingMode

data class ResolvedLinePricing(
    val loadItemId: Long,
    val normalPrice: BigDecimal,
    val minPrice: BigDecimal,
    val specialPrice: BigDecimal?,
    val initialPrice: BigDecimal,
    val appliedPrice: BigDecimal,
    val isSpecialPriceActive: Boolean,
    val isManuallyAdjusted: Boolean,
    val unitDiscountFromNormal: BigDecimal
)

data class BillingCartTotals(
    val grossNormalSubtotal: BigDecimal,
    val discountTotal: BigDecimal,
    val netSubtotal: BigDecimal,
    val taxAmount: BigDecimal,
    val totalToCharge: BigDecimal
)

sealed class PriceValidationResult {
    data class Valid(val validatedPrice: BigDecimal) : PriceValidationResult()
    data class Invalid(val errorMessage: String) : PriceValidationResult()
}

/**
 * Motor puro de reglas de negocio para el esquema híbrido de precios:
 * 1) Precio especial por cliente (si existe para cliente + producto)
 * 2) Precio normal del producto
 * 3) Edición manual de precio unitario / descuento manual con piso duro (`precio_minimo`)
 */
object BillingPricingEngine {

    fun minPriceErrorMessage(minPrice: BigDecimal): String =
        "El precio mínimo permitido es L ${Formatters.apiDecimal2(minPrice)}"

    fun validateUnitPrice(
        candidatePrice: BigDecimal,
        minPrice: BigDecimal
    ): PriceValidationResult {
        val scaledCandidate = Formatters.scaleMoney(candidatePrice)
        if (scaledCandidate <= BigDecimal.ZERO) {
            return PriceValidationResult.Invalid("El precio unitario debe ser mayor a cero.")
        }
        val scaledMin = Formatters.scaleMoney(minPrice)
        if (scaledMin > BigDecimal.ZERO && scaledCandidate < scaledMin) {
            return PriceValidationResult.Invalid(minPriceErrorMessage(scaledMin))
        }
        return PriceValidationResult.Valid(scaledCandidate)
    }

    fun validateManualDiscount(
        referencePrice: BigDecimal,
        discountPerUnit: BigDecimal,
        minPrice: BigDecimal
    ): PriceValidationResult {
        if (discountPerUnit < BigDecimal.ZERO) {
            return PriceValidationResult.Invalid("El descuento manual no puede ser negativo.")
        }
        val candidate = Formatters.scaleMoney(referencePrice.subtract(discountPerUnit))
        return validateUnitPrice(candidate, minPrice)
    }

    fun resolveMinPrice(
        loadItem: RouteLoadItemEntity,
        productsByRemoteId: Map<Long, ProductEntity>,
        productsByCode: Map<String, ProductEntity>,
        productsByLocalId: Map<Long, ProductEntity>
    ): BigDecimal {
        val matchedProduct = loadItem.remoteProductId?.let { productsByRemoteId[it] }
            ?: productsByCode[loadItem.productCodeSnapshot.trim().uppercase()]
            ?: productsByLocalId[loadItem.productId]
        val resolved = matchedProduct?.minPrice?.takeIf { it > BigDecimal.ZERO }
            ?: loadItem.minPriceSnapshot.takeIf { it > BigDecimal.ZERO }
            ?: BigDecimal.ZERO
        return Formatters.scaleMoney(resolved)
    }

    fun findSpecialPrice(
        customer: CustomerEntity?,
        isCounterSale: Boolean,
        loadItem: RouteLoadItemEntity,
        specialPricesByKey: Map<Pair<Long, Long>, PrecioEspecialClienteEntity>
    ): BigDecimal? {
        if (isCounterSale || customer == null) return null
        val customerIds = listOfNotNull(customer.remoteId, customer.id).distinct()
        val productIds = listOfNotNull(loadItem.remoteProductId, loadItem.productId).distinct()
        for (cId in customerIds) {
            for (pId in productIds) {
                val match = specialPricesByKey[cId to pId]
                if (match != null && match.precioEspecial > BigDecimal.ZERO) {
                    return Formatters.scaleMoney(match.precioEspecial)
                }
            }
        }
        return null
    }

    fun resolveLinePricing(
        loadItem: RouteLoadItemEntity,
        customer: CustomerEntity?,
        isCounterSale: Boolean,
        productsByRemoteId: Map<Long, ProductEntity>,
        productsByCode: Map<String, ProductEntity>,
        productsByLocalId: Map<Long, ProductEntity>,
        specialPricesByKey: Map<Pair<Long, Long>, PrecioEspecialClienteEntity>,
        manualUnitPriceOverride: BigDecimal?
    ): ResolvedLinePricing {
        val normalPrice = Formatters.scaleMoney(loadItem.unitPriceSnapshot)
        val minPrice = resolveMinPrice(loadItem, productsByRemoteId, productsByCode, productsByLocalId)
        val specialPrice = findSpecialPrice(customer, isCounterSale, loadItem, specialPricesByKey)
        val initialPrice = specialPrice ?: normalPrice
        val appliedPrice = manualUnitPriceOverride?.let { Formatters.scaleMoney(it) } ?: initialPrice
        val isManuallyAdjusted = manualUnitPriceOverride != null &&
            appliedPrice.compareTo(initialPrice) != 0
        val isSpecialActive = specialPrice != null && !isManuallyAdjusted
        val unitDiscount = Formatters.scaleMoney(
            normalPrice.subtract(appliedPrice).coerceAtLeast(BigDecimal.ZERO)
        )

        return ResolvedLinePricing(
            loadItemId = loadItem.id,
            normalPrice = normalPrice,
            minPrice = minPrice,
            specialPrice = specialPrice,
            initialPrice = initialPrice,
            appliedPrice = appliedPrice,
            isSpecialPriceActive = isSpecialActive,
            isManuallyAdjusted = isManuallyAdjusted,
            unitDiscountFromNormal = unitDiscount
        )
    }

    fun calculateCartTotals(
        cartLines: List<Pair<RouteLoadItemEntity, BigDecimal>>,
        pricingByLoadItemId: Map<Long, ResolvedLinePricing>,
        taxRatePercent: Int
    ): BillingCartTotals {
        var grossNormal = BigDecimal.ZERO
        var netSubtotal = BigDecimal.ZERO
        var discountTotal = BigDecimal.ZERO

        for ((item, qty) in cartLines) {
            val pricing = pricingByLoadItemId[item.id]
            val normalPrice = pricing?.normalPrice ?: Formatters.scaleMoney(item.unitPriceSnapshot)
            val appliedPrice = pricing?.appliedPrice ?: normalPrice

            val lineNormal = Formatters.scaleMoney(qty.multiply(normalPrice))
            val lineNet = Formatters.scaleMoney(qty.multiply(appliedPrice))
            val lineDisc = if (normalPrice > appliedPrice) {
                Formatters.scaleMoney(qty.multiply(normalPrice.subtract(appliedPrice)))
            } else {
                BigDecimal.ZERO.setScale(2)
            }

            grossNormal = grossNormal.add(lineNormal)
            netSubtotal = netSubtotal.add(lineNet)
            discountTotal = discountTotal.add(lineDisc)
        }

        val scaledGross = Formatters.scaleMoney(grossNormal)
        val scaledNet = Formatters.scaleMoney(netSubtotal)
        val scaledDiscount = Formatters.scaleMoney(discountTotal)
        val taxAmount = if (taxRatePercent > 0) {
            Formatters.scaleMoney(
                scaledNet.multiply(BigDecimal(taxRatePercent))
                    .divide(BigDecimal("100"), 4, RoundingMode.HALF_UP)
            )
        } else {
            BigDecimal.ZERO.setScale(2)
        }
        val total = Formatters.scaleMoney(scaledNet.add(taxAmount))

        return BillingCartTotals(
            grossNormalSubtotal = scaledGross,
            discountTotal = scaledDiscount,
            netSubtotal = scaledNet,
            taxAmount = taxAmount,
            totalToCharge = total
        )
    }
}

/**
 * ViewModel / controlador de estado de precios para facturación en ruta.
 * Aplica el piso duro (`precio_minimo`) de forma estricta e independiente de la UI.
 */
class BillingPricingViewModel {

    private val _manualUnitPrices = MutableStateFlow<Map<Long, BigDecimal>>(emptyMap())
    val manualUnitPrices: StateFlow<Map<Long, BigDecimal>> = _manualUnitPrices.asStateFlow()

    private val _pricingError = MutableStateFlow<String?>(null)
    val pricingError: StateFlow<String?> = _pricingError.asStateFlow()

    fun applyManualUnitPrice(
        loadItemId: Long,
        candidatePrice: BigDecimal,
        minPrice: BigDecimal
    ): PriceValidationResult {
        val result = BillingPricingEngine.validateUnitPrice(candidatePrice, minPrice)
        when (result) {
            is PriceValidationResult.Valid -> {
                _manualUnitPrices.value = _manualUnitPrices.value + (loadItemId to result.validatedPrice)
                _pricingError.value = null
            }
            is PriceValidationResult.Invalid -> {
                _pricingError.value = result.errorMessage
            }
        }
        return result
    }

    fun applyManualDiscount(
        loadItemId: Long,
        referencePrice: BigDecimal,
        discountPerUnit: BigDecimal,
        minPrice: BigDecimal
    ): PriceValidationResult {
        val result = BillingPricingEngine.validateManualDiscount(referencePrice, discountPerUnit, minPrice)
        when (result) {
            is PriceValidationResult.Valid -> {
                _manualUnitPrices.value = _manualUnitPrices.value + (loadItemId to result.validatedPrice)
                _pricingError.value = null
            }
            is PriceValidationResult.Invalid -> {
                _pricingError.value = result.errorMessage
            }
        }
        return result
    }

    fun clearManualPrice(loadItemId: Long) {
        _manualUnitPrices.value = _manualUnitPrices.value - loadItemId
        _pricingError.value = null
    }

    fun onCustomerChanged() {
        _manualUnitPrices.value = emptyMap()
        _pricingError.value = null
    }

    fun clearError() {
        _pricingError.value = null
    }

    fun reset() {
        _manualUnitPrices.value = emptyMap()
        _pricingError.value = null
    }

    fun validateCartBeforeCheckout(
        cartLines: List<Pair<RouteLoadItemEntity, BigDecimal>>,
        pricingByLoadItemId: Map<Long, ResolvedLinePricing>
    ): String? {
        for ((item, _) in cartLines) {
            val pricing = pricingByLoadItemId[item.id] ?: continue
            val validation = BillingPricingEngine.validateUnitPrice(pricing.appliedPrice, pricing.minPrice)
            if (validation is PriceValidationResult.Invalid) {
                val msg = "${validation.errorMessage} (${item.productNameSnapshot})"
                _pricingError.value = msg
                return msg
            }
        }
        _pricingError.value = null
        return null
    }
}
