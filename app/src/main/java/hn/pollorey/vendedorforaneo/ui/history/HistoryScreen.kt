package hn.pollorey.vendedorforaneo.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import hn.pollorey.vendedorforaneo.core.theme.PolloReyColors
import hn.pollorey.vendedorforaneo.core.ui.components.EmptyStateCard
import hn.pollorey.vendedorforaneo.core.ui.components.NoticeBanner
import hn.pollorey.vendedorforaneo.core.ui.components.PrintStatusBadge
import hn.pollorey.vendedorforaneo.core.ui.components.SecondaryActionButton
import hn.pollorey.vendedorforaneo.core.ui.components.SyncStatusBadge
import hn.pollorey.vendedorforaneo.core.utils.Formatters
import hn.pollorey.vendedorforaneo.data.local.dao.InvoiceWithItems
import hn.pollorey.vendedorforaneo.data.local.entity.RouteEntity
import hn.pollorey.vendedorforaneo.data.repository.RouteOperationsRepository
import hn.pollorey.vendedorforaneo.data.sync.SyncManager
import hn.pollorey.vendedorforaneo.domain.fiscal.FiscalDocumentConfigProvider
import hn.pollorey.vendedorforaneo.domain.model.SyncStatus
import hn.pollorey.vendedorforaneo.printer.ZebraPrinterManager
import hn.pollorey.vendedorforaneo.ui.billing.InvoiceDocumentSection
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

@Composable
fun HistoryScreen(
    currentRoute: RouteEntity?,
    routeRepository: RouteOperationsRepository,
    fiscalConfigProvider: FiscalDocumentConfigProvider,
    printerManager: ZebraPrinterManager,
    syncManager: SyncManager,
    onGoToPrinterConfig: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val fiscalConfig = remember { fiscalConfigProvider.getConfig() }

    val invoices by remember(currentRoute?.id) {
        if (currentRoute != null) routeRepository.observeInvoicesForRoute(currentRoute.id) else flowOf(emptyList())
    }.collectAsState(initial = emptyList<InvoiceWithItems>())

    var selectedInvoiceId by remember { mutableStateOf<Long?>(null) }
    var isPrinting by remember { mutableStateOf(false) }
    var printFeedback by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    var isSyncing by remember { mutableStateOf(false) }
    var syncFeedback by remember { mutableStateOf<Pair<String, Boolean>?>(null) }

    val selectedInvoice = remember(invoices, selectedInvoiceId) {
        invoices.firstOrNull { it.invoice.id == selectedInvoiceId }
    }

    if (selectedInvoice != null) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SecondaryActionButton(
                    text = "Volver al historial de facturas",
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    onClick = {
                        selectedInvoiceId = null
                        printFeedback = null
                        syncFeedback = null
                    }
                )
            }
            item {
                InvoiceDocumentSection(
                    invoiceWithItems = selectedInvoice,
                    fiscalConfig = fiscalConfig,
                    isPrinting = isPrinting,
                    printFeedback = printFeedback,
                    isSyncingInvoice = isSyncing,
                    syncFeedback = syncFeedback,
                    onRetrySyncClick = {
                        scope.launch {
                            isSyncing = true
                            syncFeedback = null
                            try {
                                val res = syncManager.retrySingleInvoice(selectedInvoice.invoice.id)
                                syncFeedback = if (res.isSuccess) {
                                    (res.getOrNull() ?: "Sincronización procesada.") to false
                                } else {
                                    (res.exceptionOrNull()?.message ?: "No se pudo sincronizar.") to true
                                }
                            } catch (_: Throwable) {
                                syncFeedback = "No se pudo sincronizar la factura." to true
                            } finally {
                                isSyncing = false
                            }
                        }
                    },
                    onPrintClick = {
                        scope.launch {
                            isPrinting = true
                            printFeedback = null
                            try {
                                // La reimpresión NO genera otra factura ni descuenta inventario
                                val res = printerManager.printInvoice(
                                    invoiceWithItems = selectedInvoice,
                                    isReprint = selectedInvoice.invoice.printCount > 0
                                )
                                printFeedback = if (res.isSuccess) {
                                    "Reimpresión completada en Zebra ZQ320 sin generar otra operación." to false
                                } else {
                                    (res.exceptionOrNull()?.message ?: "No se pudo reimprimir el comprobante.") to true
                                }
                            } catch (_: Throwable) {
                                printFeedback = "No se pudo reimprimir el comprobante." to true
                            } finally {
                                isPrinting = false
                            }
                        }
                    },
                    onConfigurePrinterClick = onGoToPrinterConfig
                )
            }
        }
        return
    }

    if (invoices.isEmpty()) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            EmptyStateCard(
                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                title = "Sin facturas registradas en esta jornada",
                message = "Las ventas emitidas online u offline aparecerán aquí con su estado de sincronización e impresión."
            )
        }
        return
    }

    val pendingCount = invoices.count { it.invoice.syncStatus != SyncStatus.SYNCED }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Facturas (${invoices.size}) • Pend.: $pendingCount",
                    style = MaterialTheme.typography.titleMedium
                )
                if (pendingCount > 0) {
                    Button(
                        enabled = !isSyncing,
                        onClick = {
                            scope.launch {
                                isSyncing = true
                                syncFeedback = null
                                try {
                                    val res = syncManager.syncPendingOperations(includeCatalogRefresh = false)
                                    syncFeedback = if (res.isSuccess) {
                                        (res.getOrNull()?.message ?: "Sincronización completa.") to false
                                    } else {
                                        (res.exceptionOrNull()?.message ?: "Error de sincronización.") to true
                                    }
                                } catch (_: Throwable) {
                                    syncFeedback = "No se pudo completar la sincronización." to true
                                } finally {
                                    isSyncing = false
                                }
                            }
                        }
                    ) {
                        Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isSyncing) "Enviando..." else "Sincronizar")
                    }
                }
            }
        }

        if (syncFeedback != null) {
            item { NoticeBanner(text = syncFeedback!!.first, isError = syncFeedback!!.second) }
        }

        items(invoices, key = { it.invoice.id }) { invWithItems ->
            val inv = invWithItems.invoice
            Card(
                onClick = {
                    selectedInvoiceId = inv.id
                    printFeedback = null
                    syncFeedback = null
                },
                colors = CardDefaults.cardColors(containerColor = PolloReyColors.CardWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (inv.remoteInvoiceCode.isNotBlank()) {
                                    "${inv.remoteInvoiceCode} (${inv.documentNumber})"
                                } else "${inv.documentNumber} • Sec. #${inv.localSequence}",
                                style = MaterialTheme.typography.titleMedium,
                                color = PolloReyColors.CrimsonPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(inv.customerNameSnapshot, style = MaterialTheme.typography.titleMedium)
                        }
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            SyncStatusBadge(status = inv.syncStatus)
                            PrintStatusBadge(status = inv.printStatus, printCount = inv.printCount)
                        }
                    }

                    Text(
                        "${inv.paymentMethod.displayName} • ${Formatters.formatDateTime(inv.issuedAt)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PolloReyColors.TextSecondary
                    )

                    if (inv.syncError.isNotBlank() && inv.syncStatus != SyncStatus.SYNCED) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = inv.syncError,
                            style = MaterialTheme.typography.labelMedium,
                            color = PolloReyColors.ErrorRed
                        )
                    }

                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            Formatters.money(inv.total),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}
