package hn.pollorey.vendedorforaneo.ui.customers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import hn.pollorey.vendedorforaneo.core.theme.PolloReyColors
import hn.pollorey.vendedorforaneo.core.ui.components.SyncStatusBadge
import hn.pollorey.vendedorforaneo.data.local.dao.ListaZonaWithClientes
import hn.pollorey.vendedorforaneo.data.local.entity.CustomerEntity
import hn.pollorey.vendedorforaneo.data.local.entity.ListaZonaEntity
import hn.pollorey.vendedorforaneo.domain.model.CustomerChipFilter
import hn.pollorey.vendedorforaneo.domain.model.CustomerZone
import hn.pollorey.vendedorforaneo.domain.model.SyncStatus

@Composable
fun FavoriteStarButton(
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
    ) {
        Icon(
            imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
            contentDescription = if (isFavorite) "Quitar de favoritos" else "Marcar como favorito",
            tint = if (isFavorite) PolloReyColors.AmberSecondary else PolloReyColors.TextSecondary
        )
    }
}

@Composable
fun CustomerFilterChipsRow(
    selectedFilter: CustomerChipFilter,
    onSelectFilter: (CustomerChipFilter) -> Unit,
    favoritesCount: Int,
    zoneLists: List<ListaZonaWithClientes>,
    availableZones: List<String> = emptyList(),
    onOpenManageLists: (() -> Unit)? = null
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        item(key = "chip_all") {
            FilterChip(
                selected = selectedFilter == CustomerChipFilter.All,
                onClick = { onSelectFilter(CustomerChipFilter.All) },
                label = { Text("Todos") }
            )
        }
        item(key = "chip_favorites") {
            val selected = selectedFilter == CustomerChipFilter.Favorites
            FilterChip(
                selected = selected,
                onClick = {
                    onSelectFilter(
                        if (selected) CustomerChipFilter.All else CustomerChipFilter.Favorites
                    )
                },
                label = {
                    Text(if (favoritesCount > 0) "★ Favoritos ($favoritesCount)" else "★ Favoritos")
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = PolloReyColors.AmberSoft,
                    selectedLabelColor = PolloReyColors.AmberDark
                )
            )
        }
        items(zoneLists, key = { "list_${it.lista.id}" }) { item ->
            val selected = selectedFilter is CustomerChipFilter.ZoneList &&
                selectedFilter.listId == item.lista.id
            FilterChip(
                selected = selected,
                onClick = {
                    onSelectFilter(
                        if (selected) CustomerChipFilter.All else CustomerChipFilter.ZoneList(item.lista.id)
                    )
                },
                label = { Text("${item.lista.nombre} (${item.clientes.size})") }
            )
        }
        items(availableZones, key = { "zone_$it" }) { zone ->
            val selected = selectedFilter is CustomerChipFilter.Zone &&
                selectedFilter.zoneCode.equals(zone, ignoreCase = true)
            FilterChip(
                selected = selected,
                onClick = {
                    onSelectFilter(
                        if (selected) CustomerChipFilter.All else CustomerChipFilter.Zone(zone)
                    )
                },
                label = { Text(CustomerZone.displayLabel(zone)) }
            )
        }
        if (onOpenManageLists != null) {
            item(key = "chip_manage_lists") {
                AssistChip(
                    onClick = onOpenManageLists,
                    label = { Text("Mis Zonas") },
                    leadingIcon = {
                        Icon(
                            Icons.Default.ListAlt,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun MisZonasListasDialog(
    zoneLists: List<ListaZonaWithClientes>,
    allCustomers: List<CustomerEntity>,
    onDismiss: () -> Unit,
    onCreateList: (nombre: String, zonaCodigo: String, descripcion: String, initialCustomerIds: List<Long>) -> Unit,
    onUpdateList: (list: ListaZonaEntity, nombre: String, zonaCodigo: String, descripcion: String) -> Unit,
    onReplaceListCustomers: (listaId: Long, customerIds: List<Long>) -> Unit,
    onDeleteList: (list: ListaZonaEntity) -> Unit
) {
    var showCreateForm by remember { mutableStateOf(false) }
    var editingList by remember { mutableStateOf<ListaZonaEntity?>(null) }
    var managingCustomersFor by remember { mutableStateOf<ListaZonaWithClientes?>(null) }
    var deletingList by remember { mutableStateOf<ListaZonaEntity?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Mis Zonas / Listas")
                OutlinedButton(onClick = { showCreateForm = true }) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Nueva")
                }
            }
        },
        text = {
            if (zoneLists.isEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Aún no has creado listas personalizadas.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        "Crea listas como \"Centro Lunes\" o \"Ruta Norte\" para organizar tus clientes y filtrar rápidamente en Facturación en Ruta.",
                        style = MaterialTheme.typography.bodySmall,
                        color = PolloReyColors.TextSecondary
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(zoneLists, key = { it.lista.id }) { item ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = PolloReyColors.SurfaceBackground,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.lista.nombre,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${item.clientes.size} cliente(s)" +
                                                if (item.lista.descripcion.isNotBlank()) " • ${item.lista.descripcion}" else "",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = PolloReyColors.TextSecondary
                                        )
                                    }
                                    if (item.lista.syncStatus != SyncStatus.SYNCED) {
                                        SyncStatusBadge(status = item.lista.syncStatus)
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { managingCustomersFor = item },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.GroupAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Clientes")
                                    }
                                    IconButton(onClick = { editingList = item.lista }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Editar lista")
                                    }
                                    IconButton(onClick = { deletingList = item.lista }) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Eliminar lista",
                                            tint = PolloReyColors.ErrorRed
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("CERRAR")
            }
        }
    )

    if (showCreateForm) {
        ZoneListFormDialog(
            title = "Nueva Lista de Zona",
            initialNombre = "",
            initialDescripcion = "",
            allCustomers = allCustomers,
            showCustomerPicker = true,
            onDismiss = { showCreateForm = false },
            onSave = { nombre, desc, selectedIds ->
                onCreateList(nombre, "", desc, selectedIds)
                showCreateForm = false
            }
        )
    }

    editingList?.let { list ->
        ZoneListFormDialog(
            title = "Editar Lista",
            initialNombre = list.nombre,
            initialDescripcion = list.descripcion,
            allCustomers = allCustomers,
            showCustomerPicker = false,
            onDismiss = { editingList = null },
            onSave = { nombre, desc, _ ->
                onUpdateList(list, nombre, list.zonaCodigo, desc)
                editingList = null
            }
        )
    }

    managingCustomersFor?.let { listWithCustomers ->
        ZoneListCustomersPickerDialog(
            listName = listWithCustomers.lista.nombre,
            allCustomers = allCustomers,
            initialSelectedIds = listWithCustomers.clientes.map { it.id }.toSet(),
            onDismiss = { managingCustomersFor = null },
            onSave = { selectedIds ->
                onReplaceListCustomers(listWithCustomers.lista.id, selectedIds)
                managingCustomersFor = null
            }
        )
    }

    deletingList?.let { list ->
        AlertDialog(
            onDismissRequest = { deletingList = null },
            title = { Text("Eliminar Lista") },
            text = { Text("¿Seguro que desea eliminar la lista \"${list.nombre}\"? Los clientes no se eliminarán.") },
            confirmButton = {
                Button(onClick = {
                    onDeleteList(list)
                    deletingList = null
                }) {
                    Text("ELIMINAR")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingList = null }) {
                    Text("CANCELAR")
                }
            }
        )
    }
}

@Composable
private fun ZoneListFormDialog(
    title: String,
    initialNombre: String,
    initialDescripcion: String,
    allCustomers: List<CustomerEntity>,
    showCustomerPicker: Boolean,
    onDismiss: () -> Unit,
    onSave: (nombre: String, descripcion: String, selectedCustomerIds: List<Long>) -> Unit
) {
    var nombre by remember { mutableStateOf(initialNombre) }
    var descripcion by remember { mutableStateOf(initialDescripcion) }
    var search by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    val selectedIds = remember { mutableStateListOf<Long>() }

    val filteredCustomers = remember(allCustomers, search) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) allCustomers
        else allCustomers.filter {
            it.name.lowercase().contains(q) ||
                it.phone.lowercase().contains(q) ||
                it.remoteCode.lowercase().contains(q)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = {
                        nombre = it
                        errorText = null
                    },
                    label = { Text("Nombre (ej. Centro Lunes, Ruta Norte)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción / Día (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorText != null) {
                    Text(errorText!!, color = PolloReyColors.ErrorRed, style = MaterialTheme.typography.bodySmall)
                }
                if (showCustomerPicker && allCustomers.isNotEmpty()) {
                    HorizontalDivider()
                    Text(
                        "Agregar clientes (${selectedIds.size} seleccionados)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("Buscar cliente...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 180.dp)
                    ) {
                        items(filteredCustomers, key = { it.id }) { cust ->
                            val checked = cust.id in selectedIds
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { isChecked ->
                                        if (isChecked) {
                                            if (cust.id !in selectedIds) selectedIds.add(cust.id)
                                        } else {
                                            selectedIds.remove(cust.id)
                                        }
                                    }
                                )
                                Text(
                                    text = if (cust.isFavorito) "★ ${cust.name}" else cust.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (nombre.trim().isEmpty()) {
                    errorText = "El nombre de la lista es obligatorio."
                } else {
                    onSave(nombre.trim(), descripcion.trim(), selectedIds.toList())
                }
            }) {
                Text("GUARDAR")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCELAR")
            }
        }
    )
}

@Composable
private fun ZoneListCustomersPickerDialog(
    listName: String,
    allCustomers: List<CustomerEntity>,
    initialSelectedIds: Set<Long>,
    onDismiss: () -> Unit,
    onSave: (List<Long>) -> Unit
) {
    var search by remember { mutableStateOf("") }
    val selectedIds = remember { mutableStateListOf<Long>().apply { addAll(initialSelectedIds) } }

    val filtered = remember(allCustomers, search) {
        val q = search.trim().lowercase()
        allCustomers
            .filter {
                q.isEmpty() ||
                    it.name.lowercase().contains(q) ||
                    it.phone.lowercase().contains(q) ||
                    it.remoteCode.lowercase().contains(q)
            }
            .sortedWith(
                compareByDescending<CustomerEntity> { it.id in selectedIds }
                    .thenByDescending { it.isFavorito }
                    .thenBy { it.name.lowercase() }
            )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Clientes en \"$listName\"") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Buscar por nombre, código o teléfono...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "${selectedIds.size} seleccionado(s)",
                    style = MaterialTheme.typography.labelMedium,
                    color = PolloReyColors.TextSecondary
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp)
                ) {
                    items(filtered, key = { it.id }) { cust ->
                        val checked = cust.id in selectedIds
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { isChecked ->
                                    if (isChecked) {
                                        if (cust.id !in selectedIds) selectedIds.add(cust.id)
                                    } else {
                                        selectedIds.remove(cust.id)
                                    }
                                }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (cust.isFavorito) "★ ${cust.name}" else cust.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = CustomerZone.displayLabel(cust.zone) +
                                        if (cust.phone.isNotBlank()) " • ${cust.phone}" else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PolloReyColors.TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(selectedIds.toList()) }) {
                Text("GUARDAR")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCELAR")
            }
        }
    )
}

@Composable
fun CustomerAssignListsDialog(
    customer: CustomerEntity,
    zoneLists: List<ListaZonaWithClientes>,
    onDismiss: () -> Unit,
    onToggleMembership: (listaId: Long, include: Boolean) -> Unit,
    onOpenManageLists: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Listas para ${customer.name}") },
        text = {
            if (zoneLists.isEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("No tienes listas creadas aún.")
                    OutlinedButton(onClick = {
                        onDismiss()
                        onOpenManageLists()
                    }) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Crear primera lista")
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp)
                ) {
                    items(zoneLists, key = { it.lista.id }) { item ->
                        val isMember = item.clientes.any { it.id == customer.id }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isMember,
                                onCheckedChange = { checked ->
                                    onToggleMembership(item.lista.id, checked)
                                }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.lista.nombre, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                Text(
                                    "${item.clientes.size} cliente(s)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PolloReyColors.TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("LISTO")
            }
        }
    )
}
