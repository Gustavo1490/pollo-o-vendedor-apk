package hn.pollorey.vendedorforaneo.ui.billing

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import hn.pollorey.vendedorforaneo.core.utils.Formatters
import hn.pollorey.vendedorforaneo.data.local.dao.InvoiceWithItems
import hn.pollorey.vendedorforaneo.domain.fiscal.FiscalConfig
import hn.pollorey.vendedorforaneo.domain.model.PaymentMethod
import java.io.File
import java.io.FileOutputStream
import java.math.BigDecimal

object ReceiptPdfGenerator {

    fun generateAndSharePdf(
        context: Context,
        invoiceWithItems: InvoiceWithItems,
        fiscalConfig: FiscalConfig
    ): Result<Unit> {
        return runCatching {
            val uri = generateReceiptPdf(context, invoiceWithItems, fiscalConfig)
            val inv = invoiceWithItems.invoice
            val docNo = inv.remoteInvoiceCode.ifBlank { inv.documentNumber }
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(
                    Intent.EXTRA_SUBJECT,
                    "Comprobante $docNo - ${fiscalConfig.commercialName}"
                )
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Adjunto comprobante $docNo por ${Formatters.money(inv.total)}."
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Compartir comprobante por WhatsApp / PDF")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        }
    }

    fun generateReceiptPdf(
        context: Context,
        invoiceWithItems: InvoiceWithItems,
        fiscalConfig: FiscalConfig
    ): Uri {
        val inv = invoiceWithItems.invoice
        val docNo = inv.remoteInvoiceCode.ifBlank { inv.documentNumber }
        val pageWidth = 420
        val lineCount = invoiceWithItems.items.size
        val pageHeight = (460 + lineCount * 36).coerceAtLeast(520)

        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint().apply {
            color = Color.BLACK
            textSize = 15f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val subtitlePaint = Paint().apply {
            color = Color.DKGRAY
            textSize = 10f
            textAlign = Paint.Align.CENTER
        }
        val boldPaint = Paint().apply {
            color = Color.BLACK
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val regularPaint = Paint().apply {
            color = Color.BLACK
            textSize = 10.5f
        }
        val mutedPaint = Paint().apply {
            color = Color.DKGRAY
            textSize = 9.5f
        }
        val rightBoldPaint = Paint(boldPaint).apply { textAlign = Paint.Align.RIGHT }
        val rightRegularPaint = Paint(regularPaint).apply { textAlign = Paint.Align.RIGHT }
        val linePaint = Paint().apply {
            color = Color.LTGRAY
            strokeWidth = 1f
        }

        val centerX = pageWidth / 2f
        val leftX = 24f
        val rightX = pageWidth - 24f
        var y = 34f

        canvas.drawText(fiscalConfig.commercialName, centerX, y, titlePaint)
        y += 16f
        if (fiscalConfig.slogan.isNotBlank()) {
            canvas.drawText(fiscalConfig.slogan, centerX, y, subtitlePaint)
            y += 13f
        }
        canvas.drawText(fiscalConfig.location, centerX, y, subtitlePaint)
        y += 13f
        canvas.drawText(fiscalConfig.phoneLabel, centerX, y, subtitlePaint)
        y += 14f

        val docTitle = if (inv.llevaCai) "FACTURA FISCAL CAI" else "COMPROBANTE INTERNO DE VENTA"
        canvas.drawText(docTitle, centerX, y, boldPaint.apply { textAlign = Paint.Align.CENTER })
        boldPaint.textAlign = Paint.Align.LEFT
        y += 14f
        canvas.drawText("No.: $docNo", leftX, y, boldPaint)
        y += 14f
        if (inv.llevaCai && inv.caiDemo.isNotBlank()) {
            canvas.drawText("CAI: ${inv.caiDemo}", leftX, y, mutedPaint)
            y += 12f
        }

        canvas.drawLine(leftX, y, rightX, y, linePaint)
        y += 16f

        canvas.drawText("Fecha: ${Formatters.formatDateTime(inv.issuedAt)}", leftX, y, regularPaint)
        y += 14f
        canvas.drawText("Vendedor: ${inv.sellerName}", leftX, y, regularPaint)
        y += 14f
        canvas.drawText("Cliente: ${inv.customerNameSnapshot}", leftX, y, regularPaint)
        y += 14f
        if (inv.customerRtnSnapshot.isNotBlank()) {
            canvas.drawText("RTN: ${inv.customerRtnSnapshot}", leftX, y, regularPaint)
            y += 14f
        }
        val payLabel = when (inv.paymentMethod) {
            PaymentMethod.EFECTIVO -> "Efectivo"
            PaymentMethod.TRANSFERENCIA -> buildString {
                append("Transferencia")
                if (inv.bankName.isNotBlank()) append(" (${inv.bankName})")
                if (inv.paymentReference.isNotBlank()) append(" Ref: ${inv.paymentReference}")
            }
            PaymentMethod.CREDITO -> "Crédito"
        }
        canvas.drawText("Pago: $payLabel", leftX, y, regularPaint)
        y += 10f
        canvas.drawLine(leftX, y, rightX, y, linePaint)
        y += 16f

        canvas.drawText("PRODUCTO", leftX, y, boldPaint)
        canvas.drawText("IMPORTE", rightX, y, rightBoldPaint)
        y += 14f

        for (item in invoiceWithItems.items) {
            canvas.drawText("${item.productCode} - ${item.productName}", leftX, y, regularPaint)
            y += 13f
            val specialSuffix = if (item.isSpecialPrice) " (Precio especial)" else ""
            val qtyStr = "${Formatters.quantity(item.quantity, item.unitOfMeasure)} x ${Formatters.money(item.unitPrice)}$specialSuffix"
            canvas.drawText(qtyStr, leftX + 8f, y, mutedPaint)
            canvas.drawText(Formatters.money(item.lineSubtotal), rightX, y, rightRegularPaint)
            y += 13f
            if (item.discount > BigDecimal.ZERO) {
                val orig = if (item.basePrice > BigDecimal.ZERO) {
                    Formatters.scaleMoney(item.quantity.multiply(item.basePrice))
                } else {
                    Formatters.scaleMoney(item.lineSubtotal.add(item.discount))
                }
                canvas.drawText(
                    "  Normal: ${Formatters.money(orig)}  Desc: -${Formatters.money(item.discount)}",
                    leftX + 8f,
                    y,
                    mutedPaint
                )
                y += 12f
            }
        }

        y += 4f
        canvas.drawLine(leftX, y, rightX, y, linePaint)
        y += 16f

        if (inv.discountTotal > BigDecimal.ZERO) {
            val grossTotal = Formatters.scaleMoney(inv.subtotal.add(inv.discountTotal))
            canvas.drawText("Subtotal original:", leftX, y, regularPaint)
            canvas.drawText(Formatters.money(grossTotal), rightX, y, rightRegularPaint)
            y += 14f
            canvas.drawText("Descuento cliente:", leftX, y, regularPaint)
            canvas.drawText("-${Formatters.money(inv.discountTotal)}", rightX, y, rightRegularPaint)
            y += 14f
        }

        canvas.drawText("Subtotal neto:", leftX, y, regularPaint)
        canvas.drawText(Formatters.money(inv.subtotal), rightX, y, rightRegularPaint)
        y += 14f
        canvas.drawText("ISV (${inv.taxRatePercent}%):", leftX, y, regularPaint)
        canvas.drawText(Formatters.money(inv.taxAmount), rightX, y, rightRegularPaint)
        y += 16f

        canvas.drawText("TOTAL A COBRAR:", leftX, y, boldPaint)
        canvas.drawText(Formatters.money(inv.total), rightX, y, rightBoldPaint)
        y += 16f

        if (inv.paymentMethod == PaymentMethod.EFECTIVO && inv.cashReceived > BigDecimal.ZERO) {
            canvas.drawText("Efectivo recibido:", leftX, y, regularPaint)
            canvas.drawText(Formatters.money(inv.cashReceived), rightX, y, rightRegularPaint)
            y += 14f
            canvas.drawText("Cambio / Vuelto:", leftX, y, boldPaint)
            canvas.drawText(Formatters.money(inv.changeGiven), rightX, y, rightBoldPaint)
            y += 16f
        }

        y += 10f
        canvas.drawText("¡Gracias por su compra!", centerX, y, subtitlePaint)

        pdf.finishPage(page)

        val dir = File(context.cacheDir, "receipts").apply { mkdirs() }
        val safeName = docNo.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val file = File(dir, "comprobante_$safeName.pdf")
        FileOutputStream(file).use { out ->
            pdf.writeTo(out)
        }
        pdf.close()

        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }
}
