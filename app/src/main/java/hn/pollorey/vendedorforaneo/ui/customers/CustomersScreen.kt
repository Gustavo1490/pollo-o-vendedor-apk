package hn.pollorey.vendedorforaneo.ui.customers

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import hn.pollorey.vendedorforaneo.core.theme.PolloReyColors
import hn.pollorey.vendedorforaneo.core.ui.components.EmptyStateCard
import hn.pollorey.vendedorforaneo.core.ui.components.NoticeBanner
import hn.pollorey.vendedorforaneo.core.ui.components.SectionCard
import hn.pollorey.vendedorforaneo.core.ui.components.SyncStatusBadge
import hn.pollorey.vendedorforaneo.data.local.entity.CustomerEntity
import hn.pollorey.vendedorforaneo.data.repository.CustomerRepository
import hn.pollorey.vendedorforaneo.data.sync.SyncWorkScheduler
import hn.pollorey.vendedorforaneo.domain.model.CustomerChipFilter
import hn.pollorey.vendedorforaneo.domain.model.CustomerOrganization
import hn.pollorey.vendedorforaneo.domain.model.CustomerRoute
import hn.pollorey.vendedorforaneo.domain.model.CustomerZone
import hn.pollorey.vendedorforaneo.domain.model.SyncStatus
import kotlinx.coroutines.launch

@Composable
fun CustomersScreen(
    customerRepository: CustomerRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val customers by customerRepository.observeAll().collectAsState(initial = emptyList())
    val zoneLists by customerRepository.observeZoneListsWithClientes().collectAsState(initial = emptyList())
    val purchaseTotals by customerRepository.observeCustomerPurchaseTotals().collectAsState(initial = emptyMap())

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf<CustomerChipFilter>(CustomerChipFilter.All) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showManageListsDialog by remember { mutableStateOf(false) }
    var assignListsForCustomer by remember { mutableStateOf<CustomerEntity?>(null) }
    var bannerMessage by remember { mutableStateOf<Pair<String, Boolean>?>(null) }

    val availableZones = remember(customers) {
        customers.map { it.zone.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sorted()
    }

    val listCustomerIdsByListId = remember(zoneLists) {
        zoneLists.associate { it.lista.id to it.clientes.map { c -> c.id }.toSet() }
    }

    val favoritesCount = remember(customers) { customers.count { it.isFavorito } }

    val filtered = remember(customers, searchQuery, selectedFilter, listCustomerIdsByListId, purchaseTotals) {
        CustomerOrganization.filterAndSort(
            customers = customers,
            query = searchQuery,
            filter = selectedFilter,
            listCustomerIdsByListId = listCustomerIdsByListId,
            purchaseTotalsByCustomerId = purchaseTotals
        )
    }

    Scaffold(
        containerColor = PolloReyColors.SurfaceBackground,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = PolloReyColors.CrimsonPrimary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo cliente")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            NoticeBanner(
                text = "Los clientes nuevos se envían al sistema si hay red; si está sin conexión se guardan localmente y se sincronizan al reconectar."
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Buscar por nombre, código o teléfono...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(onClick = { showManageListsDialog = true }) {
                    Icon(Icons.Default.ListAlt, contentDescription = "Mis Zonas / Listas", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Mis Zonas")
                }
            }

            CustomerFilterChipsRow(
                selectedFilter = selectedFilter,
                onSelectFilter = { selectedFilter = it },
                favoritesCount = favoritesCount,
                zoneLists = zoneLists,
                availableZones = availableZones
            )

            if (bannerMessage != null) {
                NoticeBanner(text = bannerMessage!!.first, isError = bannerMessage!!.second)
            }

            if (filtered.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Default.People,
                    title = "Sin clientes registrados",
                    message = "Registre un cliente nuevo indicando nombre, teléfono obligatorio, zona y ruta.",
                    actionLabel = "NUEVO CLIENTE",
                    onAction = { showCreateDialog = true }
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 84.dp)
                ) {
                    items(filtered, key = { it.id }) { customer ->
                        val zoneLabel = CustomerZone.displayLabel(customer.zone)
                        val routeLabel = CustomerRoute.displayLabel(customer.route)
                        SectionCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (customer.remoteCode.isNotBlank()) {
                                            "${customer.remoteCode} • ${customer.name}"
                                        } else customer.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PolloReyColors.TextPrimary
                                    )
                                    Text(
                                        text = "Tel: ${customer.phone.ifBlank { "—" }}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = PolloReyColors.TextSecondary
                                    )
                                    Text(
                                        text = "Zona: $zoneLabel  •  Ruta: $routeLabel",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = PolloReyColors.InfoBlue,
                                        fontWeight = FontWeight.Medium
                                    )
                                    if (customer.address.isNotBlank()) {
                                        Text(
                                            text = customer.address,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = PolloReyColors.TextSecondary
                                        )
                                    }
                                    if (customer.syncError.isNotBlank() && customer.syncStatus != SyncStatus.SYNCED) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = customer.syncError,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = PolloReyColors.ErrorRed
                                        )
                                    }
                                }
                                Spacer(Modifier.width(4.dp))
                                Column(horizontalAlignment = Alignment.End) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        FavoriteStarButton(
                                            isFavorite = customer.isFavorito,
                                            onClick = {
                                                scope.launch {
                                                    val res = customerRepository.toggleFavorite(customer)
                                                    if (res.isSuccess) {
                                                        val (updated, msg) = res.getOrThrow()
                                                        if (updated.favoritoSyncPending) {
                                                            SyncWorkScheduler.enqueueImmediateSync(context)
                                                        }
                                                        bannerMessage = msg to false
                                                    }
                                                }
                                            }
                                        )
                                        IconButton(onClick = { assignListsForCustomer = customer }) {
                                            Icon(
                                                Icons.Default.ListAlt,
                                                contentDescription = "Asignar a listas de zona",
                                                tint = PolloReyColors.InfoBlue
                                            )
                                        }
                                    }
                                    SyncStatusBadge(status = customer.syncStatus)
                                    if (customer.syncStatus == SyncStatus.PENDING || customer.syncStatus == SyncStatus.ERROR) {
                                        Spacer(Modifier.height(6.dp))
                                        OutlinedButton(
                                            onClick = {
                                                scope.launch {
                                                    val res = customerRepository.syncSingleCustomer(customer)
                                                    bannerMessage = if (res.isSuccess) {
                                                        (res.getOrNull()?.second ?: "Actualizado.") to false
                                                    } else {
                                                        (res.exceptionOrNull()?.message ?: "Error al sincronizar.") to true
                                                    }
                                                }
                                            }
                                        ) {
                                            Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Reintentar")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CustomerRegisterDialog(
            onDismiss = { showCreateDialog = false },
            onSave = { name, phone, zone, route, address ->
                scope.launch {
                    val res = customerRepository.registerCustomer(
                        name = name,
                        phone = phone,
                        zone = zone,
                        route = route,
                        address = address
                    )
                    if (res.isSuccess) {
                        val (saved, msg) = res.getOrThrow()
                        if (saved.syncStatus != SyncStatus.SYNCED) {
                            SyncWorkScheduler.enqueueImmediateSync(context)
                        }
                        showCreateDialog = false
                        bannerMessage = msg to (saved.syncStatus == SyncStatus.CONFLICT || saved.syncStatus == SyncStatus.ERROR)
                    } else {
                        bannerMessage = (res.exceptionOrNull()?.message ?: "Error al registrar cliente.") to true
                    }
                }
            }
        )
    }

    if (showManageListsDialog) {
        MisZonasListasDialog(
            zoneLists = zoneLists,
            allCustomers = customers,
            onDismiss = { showManageListsDialog = false },
            onCreateList = { nombre, zonaCodigo, desc, initialIds ->
                scope.launch {
                    val res = customerRepository.createZoneList(nombre, zonaCodigo, desc, initialIds)
                    res.onSuccess { (saved, msg) ->
                        if (saved.syncStatus != SyncStatus.SYNCED) {
                            SyncWorkScheduler.enqueueImmediateSync(context)
                        }
                        bannerMessage = msg to false
                    }.onFailure { err ->
                        bannerMessage = (err.message ?: "Error al crear lista.") to true
                    }
                }
            },
            onUpdateList = { list, nombre, zonaCodigo, desc ->
                scope.launch {
                    val res = customerRepository.updateZoneList(list, nombre, zonaCodigo, desc)
                    res.onSuccess { (saved, msg) ->
                        if (saved.syncStatus != SyncStatus.SYNCED) {
                            SyncWorkScheduler.enqueueImmediateSync(context)
                        }
                        bannerMessage = msg to false
                    }.onFailure { err ->
                        bannerMessage = (err.message ?: "Error al actualizar lista.") to true
                    }
                }
            },
            onReplaceListCustomers = { listaId, customerIds ->
                scope.launch {
                    val res = customerRepository.replaceCustomersInZoneList(listaId, customerIds)
                    res.onSuccess { msg ->
                        SyncWorkScheduler.enqueueImmediateSync(context)
                        bannerMessage = msg to false
                    }.onFailure { err ->
                        bannerMessage = (err.message ?: "Error al actualizar clientes de la lista.") to true
                    }
                }
            },
            onDeleteList = { list ->
                scope.launch {
                    val res = customerRepository.deleteZoneList(list)
                    res.onSuccess { msg ->
                        if (selectedFilter is CustomerChipFilter.ZoneList &&
                            (selectedFilter as CustomerChipFilter.ZoneList).listId == list.id
                        ) {
                            selectedFilter = CustomerChipFilter.All
                        }
                        SyncWorkScheduler.enqueueImmediateSync(context)
                        bannerMessage = msg to false
                    }.onFailure { err ->
                        bannerMessage = (err.message ?: "Error al eliminar lista.") to true
                    }
                }
            }
        )
    }

    assignListsForCustomer?.let { targetCustomer ->
        CustomerAssignListsDialog(
            customer = targetCustomer,
            zoneLists = zoneLists,
            onDismiss = { assignListsForCustomer = null },
            onToggleMembership = { listaId, include ->
                scope.launch {
                    val res = customerRepository.setCustomerInZoneList(listaId, targetCustomer.id, include)
                    res.onSuccess { msg ->
                        SyncWorkScheduler.enqueueImmediateSync(context)
                        bannerMessage = msg to false
                    }
                }
            },
            onOpenManageLists = { showManageListsDialog = true }
        )
    }
}

@Composable
fun CustomerRegisterDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, CustomerZone, CustomerRoute, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var zone by remember { mutableStateOf(CustomerZone.ZONA_24_DE_MAYO) }
    var route by remember { mutableStateOf(CustomerRoute.OLANCHITO) }
    var address by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar cliente nuevo", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = { Text("Nombre *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it; error = null },
                    label = { Text("Teléfono obligatorio *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Zona *", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CustomerZone.entries.forEach { z ->
                        FilterChip(
                            selected = zone == z,
                            onClick = { zone = z },
                            label = { Text(z.displayName) }
                        )
                    }
                }

                Text("Ruta *", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CustomerRoute.entries.forEach { r ->
                        FilterChip(
                            selected = route == r,
                            onClick = { route = r },
                            label = { Text(r.displayName) }
                        )
                    }
                }

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Dirección (opcional)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) {
                    Text(error!!, color = PolloReyColors.ErrorRed, style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        name.isBlank() -> error = "Ingrese el nombre del cliente."
                        phone.isBlank() -> error = "El teléfono es obligatorio."
                        else -> onSave(name, phone, zone, route, address)
                    }
                }
            ) {
                Text("Guardar cliente")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
