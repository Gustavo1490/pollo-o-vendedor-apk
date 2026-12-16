package hn.pollorey.vendedorforaneo.domain.model

import hn.pollorey.vendedorforaneo.data.local.entity.CustomerEntity

sealed interface CustomerChipFilter {
    data object All : CustomerChipFilter
    data object Favorites : CustomerChipFilter
    data class ZoneList(val listId: Long) : CustomerChipFilter
    data class Zone(val zoneCode: String) : CustomerChipFilter
}

object CustomerOrganization {

    /**
     * Filtra clientes por chip activo ([Todos], [★ Favoritos], [Lista X], [Zona]) y búsqueda instantánea,
     * ordenando siempre:
     * 1) Favoritos primero
     * 2) Mayores compradores (total facturado local)
     * 3) Orden alfabético por nombre
     */
    fun filterAndSort(
        customers: List<CustomerEntity>,
        query: String,
        filter: CustomerChipFilter,
        listCustomerIdsByListId: Map<Long, Set<Long>> = emptyMap(),
        purchaseTotalsByCustomerId: Map<Long, Double> = emptyMap()
    ): List<CustomerEntity> {
        val q = query.trim().lowercase()
        val targetListIds = if (filter is CustomerChipFilter.ZoneList) {
            listCustomerIdsByListId[filter.listId].orEmpty()
        } else {
            emptySet()
        }

        return customers
            .asSequence()
            .filter { c ->
                when (filter) {
                    CustomerChipFilter.All -> true
                    CustomerChipFilter.Favorites -> c.isFavorito
                    is CustomerChipFilter.ZoneList -> c.id in targetListIds
                    is CustomerChipFilter.Zone -> c.zone.trim().equals(filter.zoneCode, ignoreCase = true)
                }
            }
            .filter { c ->
                q.isEmpty() ||
                    c.name.lowercase().contains(q) ||
                    c.remoteCode.lowercase().contains(q) ||
                    c.identityOrRtn.lowercase().contains(q) ||
                    c.phone.lowercase().contains(q) ||
                    c.address.lowercase().contains(q)
            }
            .sortedWith(
                compareByDescending<CustomerEntity> { it.isFavorito }
                    .thenByDescending { purchaseTotalsByCustomerId[it.id] ?: 0.0 }
                    .thenBy { it.name.lowercase() }
            )
            .toList()
    }
}
