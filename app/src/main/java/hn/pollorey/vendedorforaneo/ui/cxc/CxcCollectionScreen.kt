package hn.pollorey.vendedorforaneo.ui.cxc

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import hn.pollorey.vendedorforaneo.core.network.ConnectivityMonitor
import hn.pollorey.vendedorforaneo.core.theme.PolloReyColors
import hn.pollorey.vendedorforaneo.core.ui.components.EmptyStateCard
import hn.pollorey.vendedorforaneo.core.ui.components.NoticeBanner
import hn.pollorey.vendedorforaneo.core.ui.components.PrimaryActionButton
import hn.pollorey.vendedorforaneo.core.ui.components.SectionCard
import hn.pollorey.vendedorforaneo.core.ui.components.SyncStatusBadge
import hn.pollorey.vendedorforaneo.core.utils.Formatters
import hn.pollorey.vendedorforaneo.data.local.entity.CustomerEntity
import hn.pollorey.vendedorforaneo.data.local.entity.RouteEntity
import hn.pollorey.vendedorforaneo.data.repository.CustomerRepository
import hn.pollorey.vendedorforaneo.data.repository.CxcRepository
import hn.pollorey.vendedorforaneo.data.sync.SyncManager
import hn.pollorey.vendedorforaneo.data.sync.SyncWorkScheduler
import hn.pollorey.vendedorforaneo.domain.model.HonduranBanks
import hn.pollorey.vendedorforaneo.domain.model.PaymentMethod
import kotlinx.coroutines.launch
import java.math.BigDecimal

@Composable
fun CxcCollectionScreen(
    currentRoute: RouteEntity?,
    customerRepository: CustomerRepository,
    cxcRepository: CxcRepository,
    syncManager: SyncManager,
    connectivityMonitor: ConnectivityMonitor
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isOnline by connectivityMonitor.isOnline.collectAsState()
    val isSyncing by syncManager.isSyncing.collectAsState()

    val customers by customerRepository.observeAll().collectAsState(initial = emptyList())
    val payments by cxcRepository.observeAllPayments().collectAsState(initial = emptyList())

    var searchQuery by remember { mutableStateOf("") }
    var onlyWithBalance by remember { mutableStateOf(false) }
    var selectedCustomer by remember { mutableStateOf<CustomerEntity?>(null) }

    var amountInput by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf(PaymentMethod.EFECTIVO) }
    var selectedBank by remember { mutableStateOf(HonduranBanks.options.first()) }
    var paymentReference by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    var isSubmitting by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<Pair<String, Boolean>?>(null) }

    val filteredCustomers = remember(customers, searchQuery, onlyWithBalance) {
        val q = searchQuery.trim().lowercase()
        customers.filter { cust ->
            val matchesDebt = !onlyWithBalance || cust.cxcBalance > BigDecimal.ZERO
            val matchesQuery = q.isEmpty() ||
                cust.name.lowercase().contains(q) ||
                cust.remoteCode.lowercase().contains(q) ||
                cust.identityOrRtn.lowercase().contains(q)
            matchesDebt && matchesQuery
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionCard(
                title = "Cobrar Saldo Pendiente (CxC)",
                subtitle = "Registre abonos en efectivo o transferencia bancaria (funciona online u offline)."
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Buscar cliente por nombre, código o RTN") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !onlyWithBalance,
                        onClick = { onlyWithBalance = false },
                        label = { Text("Todos") }
                    )
                    FilterChip(
                        selected = onlyWithBalance,
                        onClick = { onlyWithBalance = true },
                        label = { Text("Con saldo pendiente") }
                    )
                    Spacer(Modifier.weight(1f))
                    OutlinedButton(
                        enabled = isOnline && !isSyncing,
                        onClick = {
                            scope.launch {
                                feedback = null
                                val res = syncManager.syncPendingOperations(includeCatalogRefresh = false)
                                feedback = if (res.isSuccess) {
                                    (res.getOrNull()?.message ?: "Abonos sincronizados.") to false
                                } else {
                                    (res.exceptionOrNull()?.message ?: "Error al sincronizar.") to true
                                }
                            }
                        }
                    ) {
                        Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Sincronizar")
                    }
                }
            }
        }

        if (feedback != null) {
            item {
                NoticeBanner(text = feedback!!.first, isError = feedback!!.second)
            }
        }

        if (selectedCustomer != null) {
            val cust = selectedCustomer!!
            item {
                SectionCard(
                    title = "Registrar Abono — ${cust.name}",
                    subtitle = "Saldo CxC actual: ${Formatters.money(cust.cxcBalance)}"
                ) {
                    if (cust.cxcBalance > BigDecimal.ZERO) {
                        OutlinedButton(
                            onClick = { amountInput = Formatters.apiDecimal2(cust.cxcBalance) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Pagar saldo completo (${Formatters.money(cust.cxcBalance)})")
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { amountInput = it },
                        label = { Text("Monto del abono (L) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = paymentMethod == PaymentMethod.EFECTIVO,
                            onClick = { paymentMethod = PaymentMethod.EFECTIVO },
                            leadingIcon = { Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            label = { Text("Efectivo") },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = paymentMethod == PaymentMethod.TRANSFERENCIA,
                            onClick = { paymentMethod = PaymentMethod.TRANSFERENCIA },
                            leadingIcon = { Icon(Icons.Default.AccountBalance, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            label = { Text("Transferencia / Voucher") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (paymentMethod == PaymentMethod.TRANSFERENCIA) {
                        Spacer(Modifier.height(8.dp))
                        HonduranBanks.options.chunked(2).forEach { rowBanks ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowBanks.forEach { bank ->
                                    FilterChip(
                                        selected = selectedBank == bank,
                                        onClick = { selectedBank = bank },
                                        label = { Text(bank, maxLines = 1) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = paymentReference,
                            onValueChange = { paymentReference = it },
                            label = { Text("Número de referencia / voucher *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Observaciones (opcional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                selectedCustomer = null
                                amountInput = ""
                                paymentReference = ""
                                notes = ""
                            },
                            modifier = Modifier.weight(0.38f)
                        ) { Text("Cancelar") }

                        PrimaryActionButton(
                            text = if (isSubmitting) "GUARDANDO..." else "GUARDAR ABONO",
                            enabled = !isSubmitting,
                            onClick = {
                                val parsed = amountInput.trim().toBigDecimalOrNull()
                                if (parsed == null || parsed <= BigDecimal.ZERO) {
                                    feedback = "Ingrese un monto válido mayor a cero." to true
                                    return@PrimaryActionButton
                                }
                                if (paymentMethod == PaymentMethod.TRANSFERENCIA && paymentReference.isBlank()) {
                                    feedback = "Ingrese el número de referencia o voucher." to true
                                    return@PrimaryActionButton
                                }
                                scope.launch {
                                    isSubmitting = true
                                    feedback = null
                                    try {
                                        val res = cxcRepository.registerCxcPayment(
                                            routeId = currentRoute?.id,
                                            customer = cust,
                                            amount = parsed,
                                            paymentMethod = paymentMethod,
                                            bankName = selectedBank,
                                            paymentReference = paymentReference,
                                            notes = notes
                                        )
                                        if (res.isSuccess) {
                                            val saved = res.getOrThrow()
                                            feedback = "Abono de ${Formatters.money(saved.amount)} registrado para ${cust.name}." to false
                                            selectedCustomer = null
                                            amountInput = ""
                                            paymentReference = ""
                                            notes = ""
                                            if (isOnline) {
                                                SyncWorkScheduler.enqueueImmediateSync(context)
                                            }
                                        } else {
                                            feedback = (res.exceptionOrNull()?.message ?: "Error al registrar abono.") to true
                                        }
                                    } catch (_: Throwable) {
                                        feedback = "No se pudo registrar el abono. Intente de nuevo." to true
                                    } finally {
                                        isSubmitting = false
                                    }
                                }
                            },
                            modifier = Modifier.weight(0.62f)
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Clientes (${filteredCustomers.size})",
                style = MaterialTheme.typography.titleSmall,
                color = PolloReyColors.TextSecondary
            )
        }

        items(filteredCustomers, key = { it.id }) { cust ->
            val isSelected = selectedCustomer?.id == cust.id
            Card(
                onClick = {
                    selectedCustomer = cust
                    if (cust.cxcBalance > BigDecimal.ZERO) {
                        amountInput = Formatters.apiDecimal2(cust.cxcBalance)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) PolloReyColors.CrimsonPrimary.copy(alpha = 0.08f) else PolloReyColors.CardWhite
                ),
                border = BorderStroke(1.dp, if (isSelected) PolloReyColors.CrimsonPrimary else PolloReyColors.BorderSubtle)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(cust.name, fontWeight = FontWeight.Bold)
                        Text(
                            buildString {
                                if (cust.remoteCode.isNotBlank()) append(cust.remoteCode)
                                if (cust.identityOrRtn.isNotBlank()) {
                                    if (isNotEmpty()) append(" • ")
                                    append("RTN: ${cust.identityOrRtn}")
                                }
                            }.ifBlank { "Sin código/RTN" },
                            style = MaterialTheme.typography.bodySmall,
                            color = PolloReyColors.TextSecondary
                        )
                    }
                    Surface(
                        color = if (cust.cxcBalance > BigDecimal.ZERO) PolloReyColors.ErrorRed.copy(alpha = 0.14f) else PolloReyColors.SuccessGreen.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (cust.cxcBalance > BigDecimal.ZERO) Formatters.money(cust.cxcBalance) else "Sin deuda",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (cust.cxcBalance > BigDecimal.ZERO) PolloReyColors.ErrorRed else PolloReyColors.SuccessGreen,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Historial de Abonos CxC (${payments.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (payments.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Payments,
                    title = "Sin abonos registrados",
                    message = "Seleccione un cliente arriba para registrar un abono a su cuenta por cobrar."
                )
            }
        } else {
            items(payments, key = { it.id }) { pay ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = PolloReyColors.CardWhite),
                    border = BorderStroke(1.dp, PolloReyColors.BorderSubtle)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(pay.customerNameSnapshot, fontWeight = FontWeight.Bold)
                            Text(
                                "${pay.paymentMethod.displayName}${if (pay.bankName.isNotBlank()) " (${pay.bankName})" else ""}" +
                                    if (pay.paymentReference.isNotBlank()) " • Ref: ${pay.paymentReference}" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = PolloReyColors.TextSecondary
                            )
                            Text(
                                Formatters.formatDateTime(pay.collectedAt),
                                style = MaterialTheme.typography.labelSmall,
                                color = PolloReyColors.TextSecondary
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                Formatters.money(pay.amount),
                                fontWeight = FontWeight.ExtraBold,
                                color = PolloReyColors.SuccessGreen
                            )
                            Spacer(Modifier.height(4.dp))
                            SyncStatusBadge(status = pay.syncStatus)
                        }
                    }
                }
            }
        }
    }
}
