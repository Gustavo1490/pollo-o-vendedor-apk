package hn.pollorey.vendedorforaneo.ui.products

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import hn.pollorey.vendedorforaneo.core.theme.PolloReyColors
import hn.pollorey.vendedorforaneo.core.ui.components.NoticeBanner
import hn.pollorey.vendedorforaneo.core.utils.Formatters
import hn.pollorey.vendedorforaneo.data.remote.dto.GeneralProductDto
import hn.pollorey.vendedorforaneo.data.repository.CatalogRepository
import hn.pollorey.vendedorforaneo.domain.model.UnitOfMeasure
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.math.BigDecimal

@Composable
fun UnavailableProductRequestButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        border = BorderStroke(1.5.dp, PolloReyColors.CrimsonPrimary),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = PolloReyColors.CrimsonSoft.copy(alpha = 0.45f),
            contentColor = PolloReyColors.CrimsonDark
        ),
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            text = "¿No está en bodega? Solicitar producto a Gerencia",
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SpecialProductRequestModal(
    catalogRepository: CatalogRepository,
    initialSearchQuery: String = "",
    onDismiss: () -> Unit,
    onCatalogRefreshed: (String) -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val history by catalogRepository.observeSpecialProductRequests().collectAsState(initial = emptyList())

    var selectedTab by remember { mutableStateOf(0) } // 0 = Solicitar, 1 = Historial
    var searchQuery by remember { mutableStateOf(initialSearchQuery) }
    var searchResults by remember { mutableStateOf<List<GeneralProductDto>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var searchError by remember { mutableStateOf<String?>(null) }

    var selectedGeneralProduct by remember { mutableStateOf<GeneralProductDto?>(null) }
    var manualProductName by remember { mutableStateOf(initialSearchQuery) }
    var desiredQuantity by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    var isSubmitting by remember { mutableStateOf(false) }
    var isRefreshingHistory by remember { mutableStateOf(false) }
    var isRefreshingCatalog by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<Pair<String, Boolean>?>(null) }

    LaunchedEffect(Unit) {
        catalogRepository.fetchSpecialProductRequestsFromServer()
    }

    LaunchedEffect(searchQuery) {
        delay(350)
        isSearching = true
        searchError = null
        val res = catalogRepository.searchGeneralProducts(searchQuery)
        isSearching = false
        if (res.isSuccess) {
            searchResults = res.getOrThrow()
        } else {
            searchError = res.exceptionOrNull()?.message
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 680.dp),
            shape = RoundedCornerShape(16.dp),
            color = PolloReyColors.SurfaceBackground
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Solicitar producto a Gerencia",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        label = { Text("Nueva solicitud") }
                    )
                    FilterChip(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        label = { Text("Historial (${history.size})") }
                    )
                }

                if (feedback != null) {
                    NoticeBanner(text = feedback!!.first, isError = feedback!!.second)
                }

                if (selectedTab == 0) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = {
                            searchQuery = it
                            if (selectedGeneralProduct == null) {
                                manualProductName = it
                            }
                        },
                        label = { Text("Buscar en catálogo maestro") },
                        placeholder = { Text("Código o nombre del producto...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (isSearching) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (searchError != null) {
                        Text(
                            text = searchError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = PolloReyColors.ErrorRed
                        )
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 90.dp, max = 180.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(searchResults, key = { "${it.id}_${it.codigo}_${it.nombre}" }) { item ->
                            val isSelected = selectedGeneralProduct?.id == item.id &&
                                selectedGeneralProduct?.nombre == item.nombre
                            val stock = Formatters.parseDecimal(item.existenciaBodega) ?: BigDecimal.ZERO
                            val unit = UnitOfMeasure.fromBackend(item.unidad, null)

                            Card(
                                onClick = {
                                    selectedGeneralProduct = item
                                    manualProductName = item.nombre
                                    feedback = null
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) PolloReyColors.CrimsonSoft else PolloReyColors.CardWhite
                                ),
                                border = BorderStroke(
                                    if (isSelected) 1.5.dp else 1.dp,
                                    if (isSelected) PolloReyColors.CrimsonPrimary else PolloReyColors.BorderSubtle
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = listOfNotNull(
                                                item.codigo?.takeIf { it.isNotBlank() },
                                                item.nombre
                                            ).joinToString(" • "),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "Bodega: ${Formatters.quantity(stock, unit)} (${unit.displayName})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = PolloReyColors.TextSecondary
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = PolloReyColors.CrimsonPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (!isSearching && searchQuery.isNotBlank()) {
                            item {
                                TextButton(
                                    onClick = {
                                        selectedGeneralProduct = null
                                        manualProductName = searchQuery.trim()
                                    }
                                ) {
                                    Text("Usar nombre manual: \"${searchQuery.trim()}\"")
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = manualProductName,
                        onValueChange = {
                            manualProductName = it
                            if (selectedGeneralProduct != null && it != selectedGeneralProduct?.nombre) {
                                selectedGeneralProduct = null
                            }
                        },
                        label = { Text("Producto solicitado *") },
                        placeholder = { Text("Nombre del producto (manual o seleccionado)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = desiredQuantity,
                        onValueChange = { raw ->
                            desiredQuantity = raw.filter { it.isDigit() || it == '.' || it == ',' }
                        },
                        label = { Text("Cantidad deseada *") },
                        placeholder = { Text("Ej. 10") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Nota para Gerencia (opcional)") },
                        placeholder = { Text("Ej. Cliente lo necesita para mañana") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        enabled = !isSubmitting,
                        onClick = {
                            val qty = Formatters.parseDecimal(desiredQuantity) ?: BigDecimal.ZERO
                            scope.launch {
                                isSubmitting = true
                                feedback = null
                                val res = catalogRepository.submitSpecialProductRequest(
                                    productId = selectedGeneralProduct?.id?.takeIf { it > 0L },
                                    productCode = selectedGeneralProduct?.codigo,
                                    productName = manualProductName,
                                    quantity = qty,
                                    note = note
                                )
                                isSubmitting = false
                                if (res.isSuccess) {
                                    desiredQuantity = ""
                                    note = ""
                                    selectedGeneralProduct = null
                                    manualProductName = ""
                                    selectedTab = 1
                                    feedback = "Solicitud enviada a Gerencia." to false
                                } else {
                                    feedback = (res.exceptionOrNull()?.message ?: "Error al enviar solicitud.") to true
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = PolloReyColors.CrimsonPrimary)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (isSubmitting) "Enviando..." else "Enviar solicitud a Gerencia")
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            enabled = !isRefreshingHistory,
                            onClick = {
                                scope.launch {
                                    isRefreshingHistory = true
                                    val res = catalogRepository.fetchSpecialProductRequestsFromServer()
                                    isRefreshingHistory = false
                                    if (res.isFailure) {
                                        feedback = (res.exceptionOrNull()?.message ?: "No se pudo actualizar historial.") to true
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isRefreshingHistory) "Consultando..." else "Ver respuestas")
                        }

                        Button(
                            enabled = !isRefreshingCatalog,
                            onClick = {
                                scope.launch {
                                    isRefreshingCatalog = true
                                    val res = catalogRepository.syncCatalogFromServer(forceFull = true)
                                    isRefreshingCatalog = false
                                    if (res.isSuccess) {
                                        val msg = res.getOrNull() ?: "Catálogo actualizado."
                                        feedback = msg to false
                                        onCatalogRefreshed(msg)
                                    } else {
                                        feedback = (res.exceptionOrNull()?.message ?: "Error al refrescar catálogo.") to true
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = PolloReyColors.SuccessGreen)
                        ) {
                            Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isRefreshingCatalog) "Refrescando..." else "Refrescar catálogo")
                        }
                    }

                    if (history.isEmpty()) {
                        Text(
                            text = "No tienes solicitudes especiales registradas aún.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PolloReyColors.TextSecondary,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 360.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(history, key = { it.id }) { req ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = CardDefaults.cardColors(containerColor = PolloReyColors.CardWhite),
                                    border = BorderStroke(1.dp, PolloReyColors.BorderSubtle)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = listOfNotNull(
                                                    req.productCode.takeIf { it.isNotBlank() },
                                                    req.productName
                                                ).joinToString(" • "),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Surface(
                                                color = if (req.enabledInWarehouse) PolloReyColors.SuccessSoft else PolloReyColors.InfoSoft,
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = if (req.enabledInWarehouse) "Habilitado en bodega" else req.statusLabel,
                                                    color = if (req.enabledInWarehouse) PolloReyColors.SuccessGreen else PolloReyColors.InfoBlue,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = "Cantidad solicitada: ${req.desiredQuantity.stripTrailingZeros().toPlainString()}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = PolloReyColors.TextSecondary
                                        )
                                        if (req.note.isNotBlank()) {
                                            Text(
                                                text = "Nota: ${req.note}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = PolloReyColors.TextSecondary
                                            )
                                        }
                                        if (req.estimatedArrivalDate.isNotBlank()) {
                                            Text(
                                                text = "Llegada estimada: ${req.estimatedArrivalDate}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = PolloReyColors.InfoBlue,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        if (req.managementResponse.isNotBlank()) {
                                            Text(
                                                text = "Respuesta Gerencia: ${req.managementResponse}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = PolloReyColors.TextPrimary
                                            )
                                        }
                                        if (req.syncError.isNotBlank()) {
                                            Text(
                                                text = req.syncError,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = PolloReyColors.ErrorRed
                                            )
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
}
