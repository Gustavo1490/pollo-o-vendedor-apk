package hn.pollorey.vendedorforaneo

import com.google.gson.Gson
import hn.pollorey.vendedorforaneo.data.local.dao.InvoiceWithItems
import hn.pollorey.vendedorforaneo.data.local.entity.CustomerEntity
import hn.pollorey.vendedorforaneo.data.local.entity.InvoiceEntity
import hn.pollorey.vendedorforaneo.data.local.entity.InvoiceItemEntity
import hn.pollorey.vendedorforaneo.data.local.entity.PrecioEspecialClienteEntity
import hn.pollorey.vendedorforaneo.data.local.entity.ProductEntity
import hn.pollorey.vendedorforaneo.data.local.entity.RouteLoadItemEntity
import hn.pollorey.vendedorforaneo.data.remote.dto.InvoiceLineUploadRequest
import hn.pollorey.vendedorforaneo.data.remote.dto.ProductDto
import hn.pollorey.vendedorforaneo.domain.fiscal.DemoFiscalDocumentConfigProvider
import hn.pollorey.vendedorforaneo.domain.model.DocumentType
import hn.pollorey.vendedorforaneo.domain.model.PaymentMethod
import hn.pollorey.vendedorforaneo.domain.model.UnitOfMeasure
import hn.pollorey.vendedorforaneo.printer.ReceiptLayoutEngine
import hn.pollorey.vendedorforaneo.ui.billing.BillingPricingEngine
import hn.pollorey.vendedorforaneo.ui.billing.BillingPricingViewModel
import hn.pollorey.vendedorforaneo.ui.billing.PriceValidationResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class HybridPricingTest {

    private val sampleCustomer = CustomerEntity(
        id = 10L,
        remoteId = 100L,
        name = "Pulpería La Esperanza"
    )

    private val sampleProduct = ProductEntity(
        id = 1L,
        remoteId = 50L,
        code = "0112",
        name = "ALAS DE POLLO PROG",
        unitPrice = BigDecimal("48.00"),
        minPrice = BigDecimal("40.00"),
        unitOfMeasure = UnitOfMeasure.LIBRA
    )

    private val sampleLoadItem = RouteLoadItemEntity(
        id = 7L,
        routeId = 1L,
        productId = 1L,
        remoteProductId = 50L,
        productCodeSnapshot = "0112",
        productNameSnapshot = "ALAS DE POLLO PROG",
        unitSnapshot = UnitOfMeasure.LIBRA,
        unitPriceSnapshot = BigDecimal("48.00"),
        loadedQuantity = BigDecimal("20.000"),
        remainingQuantity = BigDecimal("20.000"),
        minPriceSnapshot = BigDecimal("40.00")
    )

    @Test
    fun `carga automaticamente precio especial cuando el cliente tiene tarifa registrada`() {
        val specialPrices = mapOf(
            (100L to 50L) to PrecioEspecialClienteEntity(
                clienteId = 100L,
                productoId = 50L,
                precioEspecial = BigDecimal("43.50")
            )
        )

        val resolved = BillingPricingEngine.resolveLinePricing(
            loadItem = sampleLoadItem,
            customer = sampleCustomer,
            isCounterSale = false,
            productsByRemoteId = mapOf(50L to sampleProduct),
            productsByCode = mapOf("0112" to sampleProduct),
            productsByLocalId = mapOf(1L to sampleProduct),
            specialPricesByKey = specialPrices,
            manualUnitPriceOverride = null
        )

        assertEquals(BigDecimal("48.00"), resolved.normalPrice)
        assertEquals(BigDecimal("40.00"), resolved.minPrice)
        assertEquals(BigDecimal("43.50"), resolved.specialPrice)
        assertEquals(BigDecimal("43.50"), resolved.appliedPrice)
        assertTrue(resolved.isSpecialPriceActive)
        assertFalse(resolved.isManuallyAdjusted)
        assertEquals(BigDecimal("4.50"), resolved.unitDiscountFromNormal)
    }

    @Test
    fun `carga precio normal cuando el cliente no tiene precio especial o es consumidor final`() {
        val specialPrices = mapOf(
            (100L to 50L) to PrecioEspecialClienteEntity(
                clienteId = 100L,
                productoId = 50L,
                precioEspecial = BigDecimal("43.50")
            )
        )

        val counterResolved = BillingPricingEngine.resolveLinePricing(
            loadItem = sampleLoadItem,
            customer = sampleCustomer,
            isCounterSale = true,
            productsByRemoteId = mapOf(50L to sampleProduct),
            productsByCode = mapOf("0112" to sampleProduct),
            productsByLocalId = mapOf(1L to sampleProduct),
            specialPricesByKey = specialPrices,
            manualUnitPriceOverride = null
        )

        assertEquals(BigDecimal("48.00"), counterResolved.appliedPrice)
        assertFalse(counterResolved.isSpecialPriceActive)
        assertNull(counterResolved.specialPrice)
    }

    @Test
    fun `bloquea en ViewModel cualquier precio manual por debajo de precio_minimo con mensaje exacto`() {
        val vm = BillingPricingViewModel()

        val blocked = vm.applyManualUnitPrice(
            loadItemId = sampleLoadItem.id,
            candidatePrice = BigDecimal("39.99"),
            minPrice = BigDecimal("40.00")
        )
        assertTrue(blocked is PriceValidationResult.Invalid)
        assertEquals(
            "El precio mínimo permitido es L 40.00",
            (blocked as PriceValidationResult.Invalid).errorMessage
        )
        assertEquals("El precio mínimo permitido es L 40.00", vm.pricingError.value)
        assertTrue(vm.manualUnitPrices.value.isEmpty())

        // Descuento manual que empuja el precio bajo el mínimo también se bloquea
        val blockedDisc = vm.applyManualDiscount(
            loadItemId = sampleLoadItem.id,
            referencePrice = BigDecimal("43.50"),
            discountPerUnit = BigDecimal("4.00"), // 39.50 < 40.00
            minPrice = BigDecimal("40.00")
        )
        assertTrue(blockedDisc is PriceValidationResult.Invalid)
        assertEquals(
            "El precio mínimo permitido es L 40.00",
            (blockedDisc as PriceValidationResult.Invalid).errorMessage
        )

        // Exactamente en el mínimo permitido (40.00) sí se acepta
        val allowed = vm.applyManualUnitPrice(
            loadItemId = sampleLoadItem.id,
            candidatePrice = BigDecimal("40.00"),
            minPrice = BigDecimal("40.00")
        )
        assertTrue(allowed is PriceValidationResult.Valid)
        assertEquals(BigDecimal("40.00"), vm.manualUnitPrices.value[sampleLoadItem.id])
        assertNull(vm.pricingError.value)
    }

    @Test
    fun `calcula totales exactos con precio especial y descuento manual sin doble descuento`() {
        val vm = BillingPricingViewModel()
        vm.applyManualUnitPrice(sampleLoadItem.id, BigDecimal("42.00"), BigDecimal("40.00"))

        val pricing = BillingPricingEngine.resolveLinePricing(
            loadItem = sampleLoadItem,
            customer = sampleCustomer,
            isCounterSale = false,
            productsByRemoteId = mapOf(50L to sampleProduct),
            productsByCode = mapOf("0112" to sampleProduct),
            productsByLocalId = mapOf(1L to sampleProduct),
            specialPricesByKey = emptyMap(),
            manualUnitPriceOverride = vm.manualUnitPrices.value[sampleLoadItem.id]
        )
        val totals = BillingPricingEngine.calculateCartTotals(
            cartLines = listOf(sampleLoadItem to BigDecimal("5.000")),
            pricingByLoadItemId = mapOf(sampleLoadItem.id to pricing),
            taxRatePercent = 0
        )

        assertEquals(BigDecimal("240.00"), totals.grossNormalSubtotal)
        assertEquals(BigDecimal("30.00"), totals.discountTotal)
        assertEquals(BigDecimal("210.00"), totals.netSubtotal)
        assertEquals(BigDecimal("0.00"), totals.taxAmount)
        assertEquals(BigDecimal("210.00"), totals.totalToCharge)
    }

    @Test
    fun `ticket Bluetooth refleja precio aplicado, ahorro real y total final exacto`() {
        val fiscalConfig = DemoFiscalDocumentConfigProvider().getConfig()
        val invoice = InvoiceEntity(
            id = 5,
            routeId = 1,
            documentType = DocumentType.COMPROBANTE_INTERNO,
            documentNumber = "CI-000005",
            issuedAt = 1764140000000L,
            sellerName = "Vendedor Ruta",
            vehicleId = "Camión 1",
            customerNameSnapshot = "Pulpería La Esperanza",
            paymentMethod = PaymentMethod.EFECTIVO,
            subtotal = BigDecimal("210.00"),
            discountTotal = BigDecimal("30.00"),
            taxRatePercent = 0,
            taxAmount = BigDecimal("0.00"),
            total = BigDecimal("210.00")
        )
        val item = InvoiceItemEntity(
            id = 1,
            invoiceId = 5,
            productId = 1,
            productCode = "0112",
            productName = "ALAS DE POLLO PROG",
            unitOfMeasure = UnitOfMeasure.LIBRA,
            quantity = BigDecimal("5.000"),
            unitPrice = BigDecimal("42.00"),
            basePrice = BigDecimal("48.00"),
            isSpecialPrice = true,
            discount = BigDecimal("30.00"),
            lineSubtotal = BigDecimal("210.00")
        )

        val lines = ReceiptLayoutEngine.buildInvoiceLines(
            invoiceWithItems = InvoiceWithItems(invoice, listOf(item)),
            fiscalConfig = fiscalConfig
        )
        val preview = ReceiptLayoutEngine.renderPreviewText(lines)

        assertTrue(preview.contains("5 lb x L.42.00 (P.Esp)"))
        assertTrue(preview.contains("L.210.00"))
        assertTrue(preview.contains("Normal: L.240.00"))
        assertTrue(preview.contains("Desc: -L.30.00"))
        assertTrue(preview.contains("L. 210.00"))
    }

    @Test
    fun `payload JSON de factura y catalogo serializan precio_minimo, precio_unitario y precio_base`() {
        val gson = Gson()
        val prodDto = gson.fromJson(
            """{"id":50,"codigo":"0112","descripcion":"ALAS","precio_vigente":"48.00","precio_minimo":"40.00","existencia_bodega":"100.000"}""",
            ProductDto::class.java
        )
        assertEquals("40.00", prodDto.precioMinimo)

        val lineUpload = InvoiceLineUploadRequest(
            cargaLineaId = 99L,
            productoId = 50L,
            codigoProducto = "0112",
            descripcion = "ALAS DE POLLO PROG",
            categoria = "Pollo",
            unidadMedida = "LB",
            unidades = "0.000",
            libras = "5.000",
            cantidad = "5.000",
            precioUnitario = "42.00",
            precioBase = "48.00",
            esPrecioEspecial = true,
            descuento = "30.00",
            importe = "210.00"
        )
        val json = gson.toJson(lineUpload)
        assertNotNull(json)
        assertTrue(json.contains("\"precio_unitario\":\"42.00\""))
        assertTrue(json.contains("\"precio_base\":\"48.00\""))
        assertTrue(json.contains("\"es_precio_especial\":true"))
        assertTrue(json.contains("\"descuento\":\"30.00\""))
        assertTrue(json.contains("\"importe\":\"210.00\""))
    }
}
