package hn.pollorey.vendedorforaneo.ui.billing

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.SettingsBluetooth
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import hn.pollorey.vendedorforaneo.core.theme.PolloReyColors
import hn.pollorey.vendedorforaneo.core.ui.components.NoticeBanner
import hn.pollorey.vendedorforaneo.core.ui.components.PrimaryActionButton
import hn.pollorey.vendedorforaneo.core.ui.components.PrintStatusBadge
import hn.pollorey.vendedorforaneo.core.ui.components.SecondaryActionButton
import hn.pollorey.vendedorforaneo.core.ui.components.SectionCard
import hn.pollorey.vendedorforaneo.core.ui.components.SyncStatusBadge
import hn.pollorey.vendedorforaneo.core.ui.components.ThermalPaperPreview
import hn.pollorey.vendedorforaneo.core.utils.Formatters
import hn.pollorey.vendedorforaneo.data.local.dao.InvoiceWithItems
import hn.pollorey.vendedorforaneo.domain.fiscal.FiscalConfig
import hn.pollorey.vendedorforaneo.domain.model.DocumentType
import hn.pollorey.vendedorforaneo.domain.model.PrintStatus
import hn.pollorey.vendedorforaneo.domain.model.SyncStatus
import hn.pollorey.vendedorforaneo.printer.ReceiptLayoutEngine

/**
 * Vista detallada del comprobante generado + estado de sincronización Django +
 * vista previa térmica 80 mm (72 mm imprimibles) + impresión/reimpresión Zebra ZQ320 sin Internet.
 */
@Composable
fun InvoiceDocumentSection(
    invoiceWithItems: InvoiceWithItems,
    fiscalConfig: FiscalConfig,
    isPrinting: Boolean,
    printFeedback: Pair<String, Boolean>?,
    onPrintClick: () -> Unit,
    onConfigurePrinterClick: () -> Unit,
    isSyncingInvoice: Boolean = false,
    syncFeedback: Pair<String, Boolean>? = null,
    onRetrySyncClick: (() -> Unit)? = null
) {
    val inv = invoiceWithItems.invoice
    val isOfficialCai = inv.llevaCai && inv.esDocumentoFiscal
    val isLegacyCaiDemo = inv.documentType == DocumentType.FACTURA_CAI_DEMO && !inv.esDocumentoFiscal
    val thermalPreview = remember(invoiceWithItems, fiscalConfig) {
        val lines = ReceiptLayoutEngine.buildInvoiceLines(
            invoiceWithItems = invoiceWithItems,
            fiscalConfig = fiscalConfig,
            isReprint = inv.printCount > 0
        )
        ReceiptLayoutEngine.renderPreviewText(lines)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (isOfficialCai) {
            Surface(
                color = PolloReyColors.InfoSoft,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, PolloReyColors.InfoBlue),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "FACTURA FISCAL CAI AUTORIZADA POR DJANGO",
                    color = PolloReyColors.InfoBlue,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                )
            }
        } else if (isLegacyCaiDemo) {
            Surface(
                color = PolloReyColors.AmberSoft,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, PolloReyColors.AmberSecondary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = fiscalConfig.demoDisclaimer,
                    color = PolloReyColors.AmberDark,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                )
            }
        }

        SectionCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isOfficialCai) "FACTURA FISCAL CAI" else "COMPROBANTE INTERNO",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isOfficialCai) PolloReyColors.InfoBlue else PolloReyColors.CrimsonPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (inv.remoteInvoiceCode.isNotBlank()) {
                            "${inv.remoteInvoiceCode} (Local: ${inv.documentNumber})"
                        } else inv.documentNumber,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (isOfficialCai) {
                            "Tipo de documento bloqueado • Con CAI"
                        } else {
                            "No constituye factura fiscal CAI • Tipo bloqueado"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = PolloReyColors.TextSecondary
                    )
                }
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SyncStatusBadge(status = inv.syncStatus)
                    PrintStatusBadge(status = inv.printStatus, printCount = inv.printCount)
                }
            }

            if (inv.clientUuid.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "UUID: ${inv.clientUuid} • Sec. #${inv.localSequence}",
                    style = MaterialTheme.typography.labelMedium,
                    color = PolloReyColors.TextSecondary
                )
            }

            if (inv.syncError.isNotBlank() && inv.syncStatus != SyncStatus.SYNCED) {
                Spacer(Modifier.height(8.dp))
                NoticeBanner(
                    text = inv.syncError,
                    isError = inv.syncStatus == SyncStatus.CONFLICT || inv.syncStatus == SyncStatus.ERROR,
                    isWarning = inv.syncStatus == SyncStatus.PENDING
                )
            }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))

            Text(fiscalConfig.commercialName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (fiscalConfig.slogan.isNotBlank()) {
                Text(fiscalConfig.slogan, style = MaterialTheme.typography.bodySmall, color = PolloReyColors.TextSecondary)
            }
            Text(fiscalConfig.location, style = MaterialTheme.typography.bodyMedium, color = PolloReyColors.TextSecondary)

            Spacer(Modifier.height(8.dp))
            Text("Fecha y hora: ${Formatters.formatDateTime(inv.issuedAt)}", style = MaterialTheme.typography.bodyMedium)
            Text("Vendedor: ${inv.sellerName} (${inv.vehicleId})", style = MaterialTheme.typography.bodyMedium)
            Text("Cliente: ${inv.customerNameSnapshot}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text("Forma de pago: ${inv.paymentMethod.displayName} (Contado)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            if (inv.paymentReference.isNotBlank()) {
                Text("Referencia pago: ${inv.paymentReference}", style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))

            Text("Detalle de Productos", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(6.dp))
            invoiceWithItems.items.forEach { line ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${line.productCode} - ${line.productName}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        if (line.categoryName.isNotBlank()) {
                            Text(line.categoryName, style = MaterialTheme.typography.labelMedium, color = PolloReyColors.InfoBlue)
                        }
                        Text(
                            "${Formatters.quantity(line.quantity, line.unitOfMeasure)} x ${Formatters.money(line.unitPrice)}" +
                                if (line.isSpecialPrice) " • Precio especial" else "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PolloReyColors.TextSecondary
                        )
                        if (line.discount > java.math.BigDecimal.ZERO) {
                            val orig = if (line.basePrice > java.math.BigDecimal.ZERO) {
                                Formatters.scaleMoney(line.quantity.multiply(line.basePrice))
                            } else {
                                Formatters.scaleMoney(line.lineSubtotal.add(line.discount))
                            }
                            Text(
                                "Normal: ${Formatters.money(orig)} • Ahorro: -${Formatters.money(line.discount)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = PolloReyColors.SuccessGreen
                            )
                        }
                    }
                    Text(
                        Formatters.money(line.lineSubtotal),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))

            SummaryLine("Subtotal", Formatters.money(inv.subtotal))
            if (inv.taxAmount > java.math.BigDecimal.ZERO) {
                SummaryLine("ISV (${inv.taxRatePercent}%)", Formatters.money(inv.taxAmount))
            }
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("TOTAL", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                Text(
                    Formatters.money(inv.total),
                    style = MaterialTheme.typography.titleLarge,
                    color = PolloReyColors.CrimsonPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        if (syncFeedback != null) {
            NoticeBanner(text = syncFeedback.first, isError = syncFeedback.second)
        }

        if (onRetrySyncClick != null && inv.syncStatus != SyncStatus.SYNCED) {
            PrimaryActionButton(
                text = if (isSyncingInvoice) "SINCRONIZANDO CON DJANGO..." else "ENVIAR / REINTENTAR SINCRONIZACIÓN",
                icon = Icons.Default.Sync,
                containerColor = PolloReyColors.InfoBlue,
                enabled = !isSyncingInvoice,
                onClick = onRetrySyncClick
            )
        }

        if (printFeedback != null) {
            NoticeBanner(
                text = printFeedback.first,
                isError = printFeedback.second
            )
        }

        val printLabel = when {
            isPrinting -> "IMPRIMIENDO EN ZEBRA ZQ320..."
            inv.printStatus == PrintStatus.ERROR -> "REINTENTAR IMPRESIÓN (SIN DUPLICAR)"
            inv.printCount > 0 -> "REIMPRIMIR EN ZEBRA ZQ320"
            else -> "IMPRIMIR EN ZEBRA ZQ320"
        }

        PrimaryActionButton(
            text = printLabel,
            icon = Icons.Default.Print,
            containerColor = PolloReyColors.OfflineBarBg,
            enabled = !isPrinting,
            onClick = onPrintClick
        )

        SecondaryActionButton(
            text = "Configurar / Conectar Zebra ZQ320",
            icon = Icons.Default.SettingsBluetooth,
            onClick = onConfigurePrinterClick
        )

        SectionCard(
            title = "Vista Previa Térmica (Rollo 80 mm / 72 mm útiles)",
            subtitle = "Impresión directa por Bluetooth sin necesidad de Internet."
        ) {
            ThermalPaperPreview(previewText = thermalPreview)
        }
    }
}

@Composable
private fun SummaryLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = PolloReyColors.TextSecondary)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}
