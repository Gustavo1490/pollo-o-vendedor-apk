package hn.pollorey.vendedorforaneo.ui.products

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import hn.pollorey.vendedorforaneo.core.theme.PolloReyColors
import hn.pollorey.vendedorforaneo.core.ui.components.EmptyStateCard
import hn.pollorey.vendedorforaneo.core.ui.components.NoticeBanner
import hn.pollorey.vendedorforaneo.core.ui.components.SectionCard
import hn.pollorey.vendedorforaneo.core.utils.Formatters
import hn.pollorey.vendedorforaneo.data.local.entity.ProductEntity
import hn.pollorey.vendedorforaneo.data.repository.CatalogRepository
import kotlinx.coroutines.launch
import java.math.BigDecimal

@Composable
fun ProductsScreen(
    catalogRepository: CatalogRepository
) {
    val scope = rememberCoroutineScope()
    val products by catalogRepository.observeAllProducts().collectAsState(initial = emptyList())
    val categories by catalogRepository.observeCategories().collectAsState(initial = emptyList())

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }
    var isSyncing by remember { mutableStateOf(false) }
    var bannerMessage by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    var showSpecialRequestModal by remember { mutableStateOf(false) }

    val availableInWarehouse = remember(products) {
        products.filter { it.warehouseStock > BigDecimal.ZERO }
    }

    val filtered = remember(availableInWarehouse, searchQuery, selectedCategoryId) {
        val q = searchQuery.trim().lowercase()
        availableInWarehouse.filter { p ->
            (selectedCategoryId == null || p.categoryId == selectedCategoryId) &&
                (q.isEmpty() ||
                    p.name.lowercase().contains(q) ||
                    p.code.lowercase().contains(q) ||
                    p.categoryName.lowercase().contains(q))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Catálogo Central (${filtered.size} productos)",
                style = MaterialTheme.typography.titleMedium
            )
            Button(
                enabled = !isSyncing,
                onClick = {
                    scope.launch {
                        isSyncing = true
                        bannerMessage = null
                        try {
                            val res = catalogRepository.syncCatalogFromServer(forceFull = true)
                            bannerMessage = if (res.isSuccess) {
                                (res.getOrNull() ?: "Catálogo sincronizado.") to false
                            } else {
                                (res.exceptionOrNull()?.message ?: "Error al sincronizar catálogo.") to true
                            }
                        } catch (_: Throwable) {
                            bannerMessage = "Error al sincronizar catálogo." to true
                        } finally {
                            isSyncing = false
                        }
                    }
                }
            ) {
                Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isSyncing) "Descargando..." else "Actualizar")
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Buscar por código exacto, descripción o categoría...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        if (categories.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategoryId == null,
                    onClick = { selectedCategoryId = null },
                    label = { Text("Todas (${availableInWarehouse.size})") }
                )
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategoryId == cat.id,
                        onClick = { selectedCategoryId = if (selectedCategoryId == cat.id) null else cat.id },
                        label = { Text(cat.name) }
                    )
                }
            }
        }

        if (bannerMessage != null) {
            NoticeBanner(text = bannerMessage!!.first, isError = bannerMessage!!.second)
        }

        if (filtered.isEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                EmptyStateCard(
                    icon = Icons.Default.Category,
                    title = if (searchQuery.isBlank()) "Sin productos disponibles en bodega" else "Sin resultados en bodega",
                    message = if (searchQuery.isBlank()) {
                        "Presione Actualizar con conexión a internet para descargar los productos disponibles en Bodega."
                    } else {
                        "No se encontraron productos con existencia en bodega para \"$searchQuery\"."
                    },
                    actionLabel = "DESCARGAR CATÁLOGO",
                    onAction = {
                        scope.launch {
                            isSyncing = true
                            try {
                                val res = catalogRepository.syncCatalogFromServer(forceFull = true)
                                bannerMessage = if (res.isSuccess) {
                                    (res.getOrNull() ?: "Catálogo descargado.") to false
                                } else {
                                    (res.exceptionOrNull()?.message ?: "Error al descargar.") to true
                                }
                            } catch (_: Throwable) {
                                bannerMessage = "Error al descargar catálogo." to true
                            } finally {
                                isSyncing = false
                            }
                        }
                    }
                )
                UnavailableProductRequestButton(
                    onClick = { showSpecialRequestModal = true }
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filtered, key = { it.id }) { product ->
                    CatalogProductCard(product = product)
                }
                item {
                    UnavailableProductRequestButton(
                        onClick = { showSpecialRequestModal = true }
                    )
                }
            }
        }
    }

    if (showSpecialRequestModal) {
        SpecialProductRequestModal(
            catalogRepository = catalogRepository,
            initialSearchQuery = searchQuery,
            onDismiss = { showSpecialRequestModal = false },
            onCatalogRefreshed = { msg -> bannerMessage = msg to false }
        )
    }
}

@Composable
private fun CatalogProductCard(product: ProductEntity) {
    SectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(color = PolloReyColors.CrimsonSoft, shape = RoundedCornerShape(6.dp)) {
                        Text(
                            text = product.code,
                            color = PolloReyColors.CrimsonDark,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    if (product.categoryName.isNotBlank()) {
                        Surface(color = PolloReyColors.InfoSoft, shape = RoundedCornerShape(6.dp)) {
                            Text(
                                text = product.categoryName,
                                color = PolloReyColors.InfoBlue,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = PolloReyColors.TextPrimary
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${Formatters.money(product.unitPrice)} / ${product.unitOfMeasure.displayName} (${product.unitCode})",
                            style = MaterialTheme.typography.titleMedium,
                            color = PolloReyColors.CrimsonPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        if (product.minPrice > BigDecimal.ZERO) {
                            Text(
                                text = "Precio mínimo: ${Formatters.money(product.minPrice)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = PolloReyColors.TextSecondary
                            )
                        }
                    }
                    Surface(
                        color = if (product.warehouseStock > java.math.BigDecimal.ZERO) PolloReyColors.SuccessSoft else Color(0xFFE5E7EB),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "Bodega: ${Formatters.quantity(product.warehouseStock, product.unitOfMeasure)}",
                            color = if (product.warehouseStock > java.math.BigDecimal.ZERO) PolloReyColors.SuccessGreen else Color(0xFF4B5563),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
