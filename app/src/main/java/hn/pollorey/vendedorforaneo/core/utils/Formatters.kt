package hn.pollorey.vendedorforaneo.core.utils

import hn.pollorey.vendedorforaneo.domain.model.UnitOfMeasure
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object Formatters {
    val ISV_RATE: BigDecimal = BigDecimal("0.15")

    private val symbols = DecimalFormatSymbols(Locale.US).apply {
        decimalSeparator = '.'
        groupingSeparator = ','
    }

    private val currencyFormat = DecimalFormat("#,##0.00", symbols)
    private val quantityDecimalFormat = DecimalFormat("#,##0.###", symbols)
    private val quantityWholeFormat = DecimalFormat("#,##0", symbols)

    private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    private val dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    fun money(amount: BigDecimal): String {
        val scaled = amount.setScale(2, RoundingMode.HALF_UP)
        return "L. ${currencyFormat.format(scaled)}"
    }

    fun moneyPlain(amount: BigDecimal): String {
        val scaled = amount.setScale(2, RoundingMode.HALF_UP)
        return "L.${currencyFormat.format(scaled)}"
    }

    fun apiDecimal2(amount: BigDecimal): String = amount.setScale(2, RoundingMode.HALF_UP).toPlainString()

    fun apiDecimal3(amount: BigDecimal): String = amount.setScale(3, RoundingMode.HALF_UP).toPlainString()

    fun quantity(qty: BigDecimal, unit: UnitOfMeasure): String {
        val formatted = if (!unit.allowsDecimals && qty.stripTrailingZeros().scale() <= 0) {
            quantityWholeFormat.format(qty)
        } else {
            quantityDecimalFormat.format(qty.setScale(3, RoundingMode.HALF_UP))
        }
        return "$formatted ${unit.shortLabel}"
    }

    fun quantityNumber(qty: BigDecimal): String {
        return if (qty.stripTrailingZeros().scale() <= 0) {
            quantityWholeFormat.format(qty)
        } else {
            quantityDecimalFormat.format(qty.setScale(3, RoundingMode.HALF_UP))
        }
    }

    fun calculateIsv(subtotal: BigDecimal): BigDecimal {
        return subtotal.multiply(ISV_RATE).setScale(2, RoundingMode.HALF_UP)
    }

    fun scaleMoney(value: BigDecimal): BigDecimal = value.setScale(2, RoundingMode.HALF_UP)

    fun scaleQuantity(value: BigDecimal): BigDecimal = value.setScale(3, RoundingMode.HALF_UP)

    fun parseDecimal(input: String?): BigDecimal? {
        val cleaned = input?.trim()?.replace(",", ".") ?: return null
        if (cleaned.isEmpty()) return null
        return try {
            BigDecimal(cleaned)
        } catch (_: NumberFormatException) {
            null
        }
    }

    fun todayIso(): String = LocalDate.now().toString()

    fun nowIsoOffset(): String = OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)

    fun formatIsoDate(isoDate: String): String {
        return try {
            LocalDate.parse(isoDate).format(dateFormatter)
        } catch (_: Exception) {
            isoDate
        }
    }

    fun formatDateTime(epochMillis: Long?): String {
        if (epochMillis == null) return "—"
        return Instant.ofEpochMilli(epochMillis)
            .atZone(ZoneId.systemDefault())
            .format(dateTimeFormatter)
    }

    fun formatTime(epochMillis: Long?): String {
        if (epochMillis == null) return "—"
        return Instant.ofEpochMilli(epochMillis)
            .atZone(ZoneId.systemDefault())
            .format(timeFormatter)
    }
}
