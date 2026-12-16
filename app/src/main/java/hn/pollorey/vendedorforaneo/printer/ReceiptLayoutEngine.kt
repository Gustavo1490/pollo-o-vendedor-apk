package hn.pollorey.vendedorforaneo.printer

import hn.pollorey.vendedorforaneo.core.utils.Formatters
import hn.pollorey.vendedorforaneo.data.local.dao.InvoiceWithItems
import hn.pollorey.vendedorforaneo.domain.fiscal.FiscalConfig
import hn.pollorey.vendedorforaneo.domain.model.DocumentType
import hn.pollorey.vendedorforaneo.domain.model.PrinterLanguage
import java.nio.charset.Charset
import java.text.Normalizer

/**
 * Motor de diseño térmico optimizado para Zebra ZQ320:
 * - Rollo de papel: 80 mm
 * - Ancho imprimible real verificado: 72 mm = 576 dots a 203 dpi (8 dots/mm)
 * - Margen lateral seguro: 24 dots por lado -> ancho útil de 528 dots
 * - Columnas monoespaciadas efectivas: 44 caracteres (12 dots/carácter)
 */
object ReceiptLayoutEngine {

    const val PAPER_WIDTH_MM = 80
    const val PRINTABLE_WIDTH_MM = 72
    const val PRINTABLE_WIDTH_DOTS = 576
    const val SAFE_MARGIN_X_DOTS = 24
    const val SAFE_CONTENT_WIDTH_DOTS = PRINTABLE_WIDTH_DOTS - (SAFE_MARGIN_X_DOTS * 2)
    const val LINE_CHARS = 44
    const val CPCL_JOURNAL_SETVAR = "! U1 setvar \"media.type\" \"journal\"\r\n"

    data class TicketLine(
        val text: String,
        val bold: Boolean = false,
        val centered: Boolean = false,
        val doubleHeight: Boolean = false
    )

    fun buildInvoiceLines(
        invoiceWithItems: InvoiceWithItems,
        fiscalConfig: FiscalConfig,
        isReprint: Boolean = false
    ): List<TicketLine> {
        val inv = invoiceWithItems.invoice
        val isOfficialCai = inv.llevaCai && inv.esDocumentoFiscal
        val isLegacyCaiDemo = inv.documentType == DocumentType.FACTURA_CAI_DEMO && !inv.esDocumentoFiscal
        val lines = mutableListOf<TicketLine>()

        if (isLegacyCaiDemo) {
            lines += TicketLine(separator('='), bold = true)
            wrapText("DOCUMENTO DE DEMOSTRACION - SIN VALIDEZ FISCAL", LINE_CHARS)
                .forEach { lines += TicketLine(it, bold = true, centered = true) }
            lines += TicketLine(separator('='), bold = true)
        }

        lines += TicketLine(fiscalConfig.commercialName, bold = true, centered = true, doubleHeight = true)
        if (fiscalConfig.slogan.isNotBlank()) {
            lines += TicketLine(fiscalConfig.slogan, centered = true)
        }
        lines += TicketLine(fiscalConfig.location, centered = true)
        lines += TicketLine(fiscalConfig.phoneLabel, centered = true)

        if (isOfficialCai || isLegacyCaiDemo) {
            val rtn = inv.issuerRtnDemo.ifBlank { fiscalConfig.issuerRtn }
            if (rtn.isNotBlank()) {
                wrapText("RTN Emisor: $rtn", LINE_CHARS)
                    .forEach { lines += TicketLine(it, centered = true) }
            }
        }

        lines += TicketLine(separator('-'))

        val displayNumber = inv.remoteInvoiceCode.ifBlank { inv.documentNumber }
        when {
            isOfficialCai -> {
                lines += TicketLine("FACTURA FISCAL CAI", bold = true, centered = true)
                lines += TicketLine("Factura No.: $displayNumber", bold = true)
                if (inv.caiDemo.isNotBlank()) {
                    wrapText("CAI: ${inv.caiDemo}", LINE_CHARS)
                        .forEach { lines += TicketLine(it) }
                }
                if (inv.authorizedRangeDemo.isNotBlank()) {
                    wrapText("Rango: ${inv.authorizedRangeDemo}", LINE_CHARS)
                        .forEach { lines += TicketLine(it) }
                }
                if (inv.emissionLimitDateDemo.isNotBlank()) {
                    lines += TicketLine("Fecha Limite: ${inv.emissionLimitDateDemo}")
                }
            }
            isLegacyCaiDemo -> {
                lines += TicketLine("FACTURA CAI - MODO DEMOSTRACION", bold = true, centered = true)
                lines += TicketLine("No. Doc: $displayNumber", bold = true)
                wrapText("CAI (Demo): ${inv.caiDemo.ifBlank { fiscalConfig.cai }}", LINE_CHARS)
                    .forEach { lines += TicketLine(it) }
                wrapText("Rango: ${inv.authorizedRangeDemo.ifBlank { fiscalConfig.authorizedRange }}", LINE_CHARS)
                    .forEach { lines += TicketLine(it) }
                lines += TicketLine("Fecha Limite: ${inv.emissionLimitDateDemo.ifBlank { fiscalConfig.emissionLimitDate }}")
            }
            else -> {
                lines += TicketLine("COMPROBANTE INTERNO DE VENTA", bold = true, centered = true)
                lines += TicketLine("(No constituye factura fiscal CAI)", centered = true)
                lines += TicketLine("Comprobante No.: $displayNumber", bold = true)
            }
        }

        if (isReprint || inv.printCount > 0) {
            lines += TicketLine("*** COPIA / REIMPRESION ***", bold = true, centered = true)
        }

        val metaMaxLen = LINE_CHARS - 12
        lines += TicketLine(separator('-'))
        lines += TicketLine("Fecha/Hora: ${Formatters.formatDateTime(inv.issuedAt)}")
        lines += TicketLine("Vendedor  : ${truncate(inv.sellerName, metaMaxLen)}")
        lines += TicketLine("Vehiculo  : ${truncate(inv.vehicleId, metaMaxLen)}")
        lines += TicketLine("Cliente   : ${truncate(inv.customerNameSnapshot, metaMaxLen)}")
        if (inv.customerRtnSnapshot.isNotBlank()) {
            lines += TicketLine("RTN/ID    : ${truncate(inv.customerRtnSnapshot, metaMaxLen)}")
        }
        lines += TicketLine("Pago      : ${inv.paymentMethod.displayName}", bold = true)
        if (inv.bankName.isNotBlank()) {
            lines += TicketLine("Banco     : ${truncate(inv.bankName, metaMaxLen)}")
        }
        if (inv.paymentReference.isNotBlank()) {
            lines += TicketLine("Ref/Vouch.: ${truncate(inv.paymentReference, metaMaxLen)}")
        }
        lines += TicketLine(separator('-'))

        // Cabecera de detalle (44 chars)
        // CANT(9) + " " + P.UNIT(12) + " " + SUBTOTAL(14) en segunda línea, nombre completo en primera
        lines += TicketLine(padColumns("DESCRIPCION", "IMPORTE", LINE_CHARS), bold = true)
        lines += TicketLine("  CANTIDAD x PRECIO UNIT.", bold = false)
        lines += TicketLine(separator('-'))

        for (item in invoiceWithItems.items) {
            val title = "${item.productCode} ${item.productName}"
            wrapText(title, LINE_CHARS).forEach { lines += TicketLine(it, bold = true) }
            val qtyStr = Formatters.quantity(item.quantity, item.unitOfMeasure)
            val unitStr = Formatters.moneyPlain(item.unitPrice)
            val subStr = Formatters.moneyPlain(item.lineSubtotal)
            val specialSuffix = if (item.isSpecialPrice) " (P.Esp)" else ""
            lines += TicketLine(padColumns("  $qtyStr x $unitStr$specialSuffix", subStr, LINE_CHARS))
            if (item.discount > java.math.BigDecimal.ZERO) {
                val origLine = if (item.basePrice > java.math.BigDecimal.ZERO) {
                    Formatters.scaleMoney(item.quantity.multiply(item.basePrice))
                } else {
                    Formatters.scaleMoney(item.lineSubtotal.add(item.discount))
                }
                lines += TicketLine(
                    padColumns("  Normal: ${Formatters.moneyPlain(origLine)}", "Desc: -${Formatters.moneyPlain(item.discount)}", LINE_CHARS)
                )
            }
        }

        lines += TicketLine(separator('-'))

        if (inv.discountTotal > java.math.BigDecimal.ZERO) {
            val origSubtotal = Formatters.scaleMoney(inv.subtotal.add(inv.discountTotal))
            lines += TicketLine(padColumns("Subtotal normal:", Formatters.moneyPlain(origSubtotal), LINE_CHARS))
            lines += TicketLine(padColumns("Descuento / Ahorro:", "-${Formatters.moneyPlain(inv.discountTotal)}", LINE_CHARS))
        }
        if (isLegacyCaiDemo) {
            lines += TicketLine(padColumns("Importe Exento:", Formatters.moneyPlain(inv.subtotal), LINE_CHARS))
            lines += TicketLine(padColumns("ISV (${inv.taxRatePercent}%):", Formatters.moneyPlain(inv.taxAmount), LINE_CHARS))
        } else {
            lines += TicketLine(padColumns("Subtotal neto:", Formatters.moneyPlain(inv.subtotal), LINE_CHARS))
            if (inv.taxAmount > java.math.BigDecimal.ZERO || inv.taxRatePercent > 0) {
                lines += TicketLine(padColumns("ISV (${inv.taxRatePercent}%):", Formatters.moneyPlain(inv.taxAmount), LINE_CHARS))
            }
        }
        lines += TicketLine(separator('='))
        lines += TicketLine(
            padColumns("TOTAL A PAGAR:", Formatters.money(inv.total), LINE_CHARS),
            bold = true,
            doubleHeight = true
        )
        if (inv.cashReceived > java.math.BigDecimal.ZERO) {
            lines += TicketLine(padColumns("Efectivo recibido:", Formatters.moneyPlain(inv.cashReceived), LINE_CHARS))
            lines += TicketLine(padColumns("Cambio / Vuelto:", Formatters.moneyPlain(inv.changeGiven), LINE_CHARS), bold = true)
        }
        lines += TicketLine(separator('='))
        lines += TicketLine("Forma de pago: ${inv.paymentMethod.displayName}", centered = true)
        lines += TicketLine("Venta de contado - Sin credito", centered = true)

        if (isLegacyCaiDemo) {
            lines += TicketLine("")
            wrapText("DOCUMENTO DE DEMOSTRACION - SIN VALIDEZ FISCAL", LINE_CHARS)
                .forEach { lines += TicketLine(it, bold = true, centered = true) }
            lines += TicketLine("Datos fiscales ficticios de prueba", centered = true)
        } else {
            lines += TicketLine("")
            lines += TicketLine("Gracias por su compra!", bold = true, centered = true)
            lines += TicketLine("DEPOSITO OLANCHITO - Olanchito, Yoro", centered = true)
        }

        return lines
    }

    fun buildTestPageLines(
        sellerName: String,
        vehicleId: String,
        driverName: String,
        language: PrinterLanguage
    ): List<TicketLine> {
        val now = Formatters.formatDateTime(System.currentTimeMillis())
        val metaMaxLen = LINE_CHARS - 12
        return listOf(
            TicketLine(separator('='), bold = true),
            TicketLine("DEPOSITO OLANCHITO", bold = true, centered = true, doubleHeight = true),
            TicketLine("\"DISTRIBUIMOS FRESCURA, SERVICIO Y CALIDAD.\"", centered = true),
            TicketLine("Olanchito, Yoro, Honduras", centered = true),
            TicketLine("PRUEBA DE IMPRESION - ZEBRA ZQ320", bold = true, centered = true),
            TicketLine(separator('='), bold = true),
            TicketLine("Fecha/Hora: $now"),
            TicketLine("Vendedor  : ${truncate(sellerName, metaMaxLen)}"),
            TicketLine("Vehiculo  : ${truncate(vehicleId, metaMaxLen)}"),
            TicketLine("Driver    : ${truncate(driverName, metaMaxLen)}"),
            TicketLine("Lenguaje  : ${language.name}"),
            TicketLine("Rollo     : ${PAPER_WIDTH_MM}mm ($PRINTABLE_WIDTH_DOTS dots / util $SAFE_CONTENT_WIDTH_DOTS)"),
            TicketLine("Margen    : $SAFE_MARGIN_X_DOTS dots izq/der ($LINE_CHARS chars)"),
            TicketLine(separator('-')),
            TicketLine("|<---- ANCHO UTIL 528 DOTS / 44 CHARS ---->|" , bold = true),
            TicketLine("12345678901234567890123456789012345678901234"),
            TicketLine(separator('-')),
            TicketLine("Prueba espanol: Pollo, Camion, Ninos, Pena"),
            TicketLine("Moneda        : L. 1,250.00 (ISV 15% DEMO)"),
            TicketLine(separator('=')),
            TicketLine("IMPRESORA LISTA PARA FACTURACION EN RUTA", bold = true, centered = true),
            TicketLine(separator('='), bold = true)
        )
    }

    fun renderPreviewText(lines: List<TicketLine>): String {
        return lines.joinToString("\n") { line ->
            if (line.centered && line.text.length < LINE_CHARS) {
                val leftPad = (LINE_CHARS - line.text.length) / 2
                " ".repeat(leftPad) + line.text
            } else {
                line.text
            }
        }
    }

    fun buildPrinterPayload(
        lines: List<TicketLine>,
        language: PrinterLanguage
    ): ByteArray {
        return when (language) {
            PrinterLanguage.CPCL -> buildCpclBytes(lines)
            PrinterLanguage.ZPL -> buildZplBytes(lines)
        }
    }

    fun buildCpclJournalSetvarBytes(): ByteArray =
        CPCL_JOURNAL_SETVAR.toByteArray(Charset.forName("ISO-8859-1"))

    /**
     * Genera el bloque CPCL de impresión (sin el comando SGD `setvar` inicial) para enviarlo
     * en el mismo OutputStream después de `buildCpclJournalSetvarBytes()` + flush + pausa.
     */
    fun buildCpclDocumentBytes(lines: List<TicketLine>): ByteArray {
        val marginX = SAFE_MARGIN_X_DOTS
        val normalStepY = 26
        val doubleStepY = 44
        val topMargin = 20
        val bottomFeed = 120

        var cursorY = topMargin
        val body = StringBuilder()

        for (line in lines) {
            val clean = sanitizeForThermal(line.text)
            if (clean.isBlank()) {
                cursorY += 16
                continue
            }

            val wrappedSegments = wrapText(clean, LINE_CHARS)
            for (segment in wrappedSegments) {
                if (line.centered) {
                    body.append("CENTER\r\n")
                } else {
                    body.append("LEFT\r\n")
                }

                if (line.bold) {
                    body.append("SETBOLD 1\r\n")
                }

                if (line.doubleHeight) {
                    // Fuente 7 tamaño 0 con escala 1x2 para encabezados legibles en 528 dots útiles
                    body.append("SETMAG 1 2\r\n")
                    val x = if (line.centered) 0 else marginX
                    body.append("TEXT 7 0 $x $cursorY $segment\r\n")
                    body.append("SETMAG 0 0\r\n")
                    cursorY += doubleStepY
                } else {
                    // Fuente 7 tamaño 0 (12 dots de ancho -> 44 caracteres = 528 dots útiles)
                    val x = if (line.centered) 0 else marginX
                    body.append("TEXT 7 0 $x $cursorY $segment\r\n")
                    cursorY += normalStepY
                }

                if (line.bold) {
                    body.append("SETBOLD 0\r\n")
                }
            }
        }

        val totalHeight = cursorY + bottomFeed
        val fullCommand = buildString {
            append("! 0 200 200 $totalHeight 1\r\n")
            append("PW $PRINTABLE_WIDTH_DOTS\r\n")
            append("TONE 0\r\n")
            append("SPEED 3\r\n")
            append("ON-FEED IGNORE\r\n")
            append(body)
            append("LEFT\r\n")
            append("PRINT\r\n")
        }

        return fullCommand.toByteArray(Charset.forName("ISO-8859-1"))
    }

    /**
     * Genera comandos CPCL nativos completos para Zebra ZQ320 en papel continuo de 80 mm (576 dots imprimibles).
     * CPCL es interpretado directamente por la ZQ320 sin requerir recalibración de etiquetas.
     */
    private fun buildCpclBytes(lines: List<TicketLine>): ByteArray =
        buildCpclJournalSetvarBytes() + buildCpclDocumentBytes(lines)

    /**
     * Genera comandos ZPL con ^CI28 (UTF-8) para impresoras Zebra ZQ320 configuradas en modo ZPL.
     */
    private fun buildZplBytes(lines: List<TicketLine>): ByteArray {
        val marginX = SAFE_MARGIN_X_DOTS
        val normalStepY = 26
        val doubleStepY = 42
        var cursorY = 20
        val body = StringBuilder()

        for (line in lines) {
            val clean = escapeZpl(line.text)
            if (clean.isBlank()) {
                cursorY += 16
                continue
            }
            val fontH = if (line.doubleHeight) 34 else 22
            val fontW = if (line.doubleHeight) 22 else 11
            val blockAlign = if (line.centered) "C" else "L"
            val blockWidth = PRINTABLE_WIDTH_DOTS - (marginX * 2)

            body.append("^FO$marginX,$cursorY")
            body.append("^A0N,$fontH,$fontW")
            body.append("^FB$blockWidth,1,0,$blockAlign,0")
            body.append("^FD$clean^FS\r\n")

            cursorY += if (line.doubleHeight) doubleStepY else normalStepY
        }

        val totalHeight = cursorY + 80
        val zpl = buildString {
            append("^XA\r\n")
            append("^CI28\r\n")
            append("^PW$PRINTABLE_WIDTH_DOTS\r\n")
            append("^LL$totalHeight\r\n")
            append("^MNN\r\n")
            append(body)
            append("^XZ\r\n")
        }
        return zpl.toByteArray(Charsets.UTF_8)
    }

    private fun separator(ch: Char): String = ch.toString().repeat(LINE_CHARS)

    private fun padColumns(left: String, right: String, width: Int): String {
        val cleanLeft = left.trimEnd()
        val cleanRight = right.trim()
        val spaces = (width - cleanLeft.length - cleanRight.length).coerceAtLeast(1)
        val adjustedLeft = if (cleanLeft.length + cleanRight.length + 1 > width) {
            cleanLeft.take((width - cleanRight.length - 1).coerceAtLeast(1))
        } else {
            cleanLeft
        }
        val finalSpaces = (width - adjustedLeft.length - cleanRight.length).coerceAtLeast(1)
        return adjustedLeft + " ".repeat(finalSpaces) + cleanRight
    }

    private fun truncate(text: String, maxLen: Int): String {
        return if (text.length <= maxLen) text else text.take(maxLen - 1) + "."
    }

    private fun wrapText(text: String, maxLen: Int): List<String> {
        if (text.length <= maxLen) return listOf(text)
        val words = text.split(" ")
        val result = mutableListOf<String>()
        var current = StringBuilder()
        for (word in words) {
            if (current.isEmpty()) {
                if (word.length > maxLen) {
                    result += word.chunked(maxLen)
                } else {
                    current.append(word)
                }
            } else if (current.length + 1 + word.length <= maxLen) {
                current.append(' ').append(word)
            } else {
                result += current.toString()
                current = StringBuilder(word.take(maxLen))
            }
        }
        if (current.isNotEmpty()) result += current.toString()
        return result
    }

    /**
     * Normaliza tildes/caracteres especiales a ASCII limpio para máxima compatibilidad
     * con fuentes internas CPCL de fábrica en Zebra ZQ320 sin fuente Unicode cargada.
     */
    private fun sanitizeForThermal(input: String): String {
        val replaced = input
            .replace('–', '-')
            .replace('—', '-')
            .replace('ñ', 'n')
            .replace('Ñ', 'N')
        val normalized = Normalizer.normalize(replaced, Normalizer.Form.NFD)
        return normalized.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .replace("\r", " ")
            .replace("\n", " ")
    }

    private fun escapeZpl(input: String): String {
        return input.replace("^", " ").replace("~", " ")
    }

    /**
     * Genera bytes ESC/POS estándar (sin dependencias externas) para impresoras térmicas Bluetooth genéricas.
     */
    fun renderEscPos(lines: List<TicketLine>): ByteArray {
        val out = java.io.ByteArrayOutputStream()
        // ESC @ (Reset)
        out.write(byteArrayOf(0x1B, 0x40))
        for (line in lines) {
            val clean = sanitizeForThermal(line.text)
            // Alineación: ESC a n (0=izq, 1=centro)
            out.write(byteArrayOf(0x1B, 0x61, if (line.centered) 1 else 0))
            // Negrita: ESC E n
            out.write(byteArrayOf(0x1B, 0x45, if (line.bold) 1 else 0))
            // Doble altura: GS ! n
            out.write(byteArrayOf(0x1D, 0x21, if (line.doubleHeight) 0x01 else 0x00))
            out.write(clean.toByteArray(Charsets.US_ASCII))
            out.write('\n'.code)
        }
        // Reset formato y avanzar 3 líneas + corte parcial si soporta
        out.write(byteArrayOf(0x1B, 0x45, 0x00, 0x1D, 0x21, 0x00, 0x1B, 0x61, 0x00))
        out.write("\n\n\n".toByteArray(Charsets.US_ASCII))
        out.write(byteArrayOf(0x1D, 0x56, 0x42, 0x00))
        return out.toByteArray()
    }
}
