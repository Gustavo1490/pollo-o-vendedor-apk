package hn.pollorey.vendedorforaneo

import hn.pollorey.vendedorforaneo.data.local.entity.CustomerEntity
import hn.pollorey.vendedorforaneo.domain.model.CustomerChipFilter
import hn.pollorey.vendedorforaneo.domain.model.CustomerOrganization
import org.junit.Assert.assertEquals
import org.junit.Test

class CustomerOrganizationTest {

    private val c1 = CustomerEntity(
        id = 1L,
        name = "Pulpería El Centro",
        phone = "99001122",
        remoteCode = "CLI-001",
        zone = "24_de_mayo",
        isFavorito = false
    )
    private val c2 = CustomerEntity(
        id = 2L,
        name = "Bodega La Norteña",
        phone = "88001122",
        remoteCode = "CLI-002",
        zone = "tierra_blanca",
        isFavorito = true
    )
    private val c3 = CustomerEntity(
        id = 3L,
        name = "Abastos San José",
        phone = "77001122",
        remoteCode = "CLI-003",
        zone = "24_de_mayo",
        isFavorito = false
    )
    private val c4 = CustomerEntity(
        id = 4L,
        name = "Comedor Central",
        phone = "33001122",
        remoteCode = "CLI-004",
        zone = "24_de_mayo",
        isFavorito = true
    )

    private val all = listOf(c1, c2, c3, c4)

    @Test
    fun `ordena primero favoritos y luego mayores compradores y alfabetico`() {
        val totals = mapOf(
            1L to 1500.0,
            2L to 400.0,
            3L to 3200.0,
            4L to 900.0
        )

        val sorted = CustomerOrganization.filterAndSort(
            customers = all,
            query = "",
            filter = CustomerChipFilter.All,
            purchaseTotalsByCustomerId = totals
        )

        // Favoritos primero: c4 (900.0) > c2 (400.0); luego no favoritos: c3 (3200.0) > c1 (1500.0)
        assertEquals(listOf(4L, 2L, 3L, 1L), sorted.map { it.id })
    }

    @Test
    fun `chip favoritos filtra solo clientes marcados con estrella`() {
        val result = CustomerOrganization.filterAndSort(
            customers = all,
            query = "",
            filter = CustomerChipFilter.Favorites
        )

        assertEquals(setOf(2L, 4L), result.map { it.id }.toSet())
    }

    @Test
    fun `chip de lista personalizada filtra por clientes de esa lista y mantiene orden de favoritos y mayores compradores`() {
        val listMap = mapOf(10L to setOf(1L, 3L, 4L))
        val totals = mapOf(1L to 500.0, 3L to 2500.0, 4L to 100.0)

        val result = CustomerOrganization.filterAndSort(
            customers = all,
            query = "",
            filter = CustomerChipFilter.ZoneList(10L),
            listCustomerIdsByListId = listMap,
            purchaseTotalsByCustomerId = totals
        )

        // c4 es favorito (primero), luego c3 (2500.0), luego c1 (500.0)
        assertEquals(listOf(4L, 3L, 1L), result.map { it.id })
    }

    @Test
    fun `busqueda instantanea prioriza favoritos dentro de los resultados coincidentes`() {
        val result = CustomerOrganization.filterAndSort(
            customers = all,
            query = "centr",
            filter = CustomerChipFilter.All
        )

        // "Comedor Central" (favorito) antes que "Pulpería El Centro"
        assertEquals(listOf(4L, 1L), result.map { it.id })
    }
}
