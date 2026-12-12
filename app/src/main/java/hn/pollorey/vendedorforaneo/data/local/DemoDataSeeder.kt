package hn.pollorey.vendedorforaneo.data.local

import androidx.room.withTransaction
import hn.pollorey.vendedorforaneo.data.local.entity.CustomerEntity
import hn.pollorey.vendedorforaneo.data.local.entity.ProductEntity
import hn.pollorey.vendedorforaneo.domain.model.UnitOfMeasure
import java.math.BigDecimal

/**
 * Datos ficticios de demostración para facilitar pruebas inmediatas en Olanchito, Yoro.
 * Ningún dato corresponde a clientes reales ni información tributaria real.
 */
class DemoDataSeeder(
    private val database: PolloReyDatabase
) {
    suspend fun seedIfEmpty() {
        val productCount = database.productDao().countAll()
        val customerCount = database.customerDao().countAll()
        if (productCount == 0) {
            database.productDao().insertAll(demoProducts())
        }
        if (customerCount == 0) {
            database.customerDao().insertAll(demoCustomers())
        }
    }

    suspend fun resetAllDemoData() {
        database.withTransaction {
            database.invoiceDao().deleteAllInvoiceItems()
            database.invoiceDao().deleteAllInvoices()
            database.routeDao().deleteAllMovements()
            database.routeDao().deleteAllLoadItems()
            database.routeDao().deleteAllRoutes()
            database.productDao().deleteAll()
            database.customerDao().deleteAll()
            database.productDao().insertAll(demoProducts())
            database.customerDao().insertAll(demoCustomers())
        }
    }

    companion object {
        fun demoProducts(): List<ProductEntity> = listOf(
            ProductEntity(
                code = "PR-001",
                name = "Pollo Entero Fresco",
                description = "Pollo entero limpio y refrigerado por libra",
                unitPrice = BigDecimal("36.00"),
                unitOfMeasure = UnitOfMeasure.LIBRA,
                isActive = true
            ),
            ProductEntity(
                code = "PR-002",
                name = "Pechuga con Hueso",
                description = "Corte fresco seleccionado por libra",
                unitPrice = BigDecimal("48.00"),
                unitOfMeasure = UnitOfMeasure.LIBRA,
                isActive = true
            ),
            ProductEntity(
                code = "PR-003",
                name = "Filete de Pechuga",
                description = "Pechuga deshuesada empacada por libra",
                unitPrice = BigDecimal("62.00"),
                unitOfMeasure = UnitOfMeasure.LIBRA,
                isActive = true
            ),
            ProductEntity(
                code = "PR-004",
                name = "Muslo y Pierna",
                description = "Corte familiar fresco por libra",
                unitPrice = BigDecimal("34.50"),
                unitOfMeasure = UnitOfMeasure.LIBRA,
                isActive = true
            ),
            ProductEntity(
                code = "PR-005",
                name = "Alitas de Pollo",
                description = "Alitas limpias por libra",
                unitPrice = BigDecimal("44.00"),
                unitOfMeasure = UnitOfMeasure.LIBRA,
                isActive = true
            ),
            ProductEntity(
                code = "PR-006",
                name = "Menudos Mixtos",
                description = "Bolsa de menudos seleccionados",
                unitPrice = BigDecimal("22.00"),
                unitOfMeasure = UnitOfMeasure.UNIDAD,
                isActive = true
            ),
            ProductEntity(
                code = "PR-007",
                name = "Cartón de Huevos Mediano (30 u)",
                description = "Cartón comercial de 30 unidades",
                unitPrice = BigDecimal("118.00"),
                unitOfMeasure = UnitOfMeasure.UNIDAD,
                isActive = true
            ),
            ProductEntity(
                code = "PR-008",
                name = "Caja Pollo Institucional (40 lb)",
                description = "Presentación mayorista para comedores",
                unitPrice = BigDecimal("1380.00"),
                unitOfMeasure = UnitOfMeasure.UNIDAD,
                isActive = true
            )
        )

        fun demoCustomers(): List<CustomerEntity> = listOf(
            CustomerEntity(
                name = "Pulpería La Esperanza (Demo)",
                identityOrRtn = "1807-1985-001122",
                phone = "9800-1101",
                address = "Barrio El Centro, Olanchito, Yoro"
            ),
            CustomerEntity(
                name = "Comedor Doña Rosa (Demo)",
                identityOrRtn = "1807-1979-003344",
                phone = "9800-2202",
                address = "Colonia Ponce, Olanchito, Yoro"
            ),
            CustomerEntity(
                name = "Mercadito El Valle (Demo)",
                identityOrRtn = "1807-1990-005566",
                phone = "9800-3303",
                address = "Aldea Tepusteca, Olanchito, Yoro"
            ),
            CustomerEntity(
                name = "Bodega San Jorge (Demo)",
                identityOrRtn = "1807-1982-007788",
                phone = "9800-4404",
                address = "Sector Sabá – Ruta Valle del Aguán"
            )
        )
    }
}
