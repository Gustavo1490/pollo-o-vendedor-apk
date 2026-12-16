package hn.pollorey.vendedorforaneo

import hn.pollorey.vendedorforaneo.core.utils.Formatters
import hn.pollorey.vendedorforaneo.data.local.dao.InvoiceWithItems
import hn.pollorey.vendedorforaneo.data.local.entity.InvoiceEntity
import hn.pollorey.vendedorforaneo.data.local.entity.InvoiceItemEntity
import hn.pollorey.vendedorforaneo.data.local.entity.ProductEntity
import hn.pollorey.vendedorforaneo.data.local.entity.RouteLoadItemEntity
import hn.pollorey.vendedorforaneo.data.remote.ApiErrorParser
import hn.pollorey.vendedorforaneo.domain.fiscal.DemoFiscalDocumentConfigProvider
import hn.pollorey.vendedorforaneo.domain.model.CustomerRoute
import hn.pollorey.vendedorforaneo.domain.model.CustomerZone
import hn.pollorey.vendedorforaneo.domain.model.DocumentType
import hn.pollorey.vendedorforaneo.domain.model.DomainCalculations
import hn.pollorey.vendedorforaneo.domain.model.LoadItemInput
import hn.pollorey.vendedorforaneo.domain.model.LoadRequestStatus
import hn.pollorey.vendedorforaneo.domain.model.PaymentMethod
import hn.pollorey.vendedorforaneo.domain.model.PrinterLanguage
import hn.pollorey.vendedorforaneo.domain.model.RouteStatus
import hn.pollorey.vendedorforaneo.domain.model.TaskStatus
import hn.pollorey.vendedorforaneo.domain.model.UnitOfMeasure
import hn.pollorey.vendedorforaneo.domain.model.WorkModality
import hn.pollorey.vendedorforaneo.printer.ReceiptLayoutEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class DomainAndReceiptTest {

    @Test
    fun `formas de pago coinciden con contrato Django`() {
        val methods = PaymentMethod.entries
        assertEquals(3, methods.size)
        assertEquals("efectivo", PaymentMethod.EFECTIVO.apiCode)
        assertEquals("transferencia", PaymentMethod.TRANSFERENCIA.apiCode)
        assertEquals("credito", PaymentMethod.CREDITO.apiCode)
    }

    @Test
    fun `zonas y rutas de clientes coinciden exactamente con el contrato Django`() {
        assertEquals("24_de_mayo", CustomerZone.ZONA_24_DE_MAYO.apiCode)
        assertEquals("tierra_blanca", CustomerZone.TIERRA_BLANCA.apiCode)
        assertEquals("olanchito", CustomerRoute.OLANCHITO.apiCode)
        assertEquals("valle_arriba", CustomerRoute.VALLE_ARRIBA.apiCode)
        assertEquals(CustomerZone.TIERRA_BLANCA, CustomerZone.fromCode("tierra_blanca"))
        assertEquals(CustomerRoute.VALLE_ARRIBA, CustomerRoute.fromCode("valle_arriba"))
    }

    @Test
    fun `mapeo de unidades y estados de carga coincide con Django`() {
        assertEquals(UnitOfMeasure.LIBRA, UnitOfMeasure.fromBackend("libra", "LB"))
        assertEquals(UnitOfMeasure.UNIDAD, UnitOfMeasure.fromBackend("unidad", "UN"))
        assertEquals(RouteStatus.SOLICITUD_PENDIENTE, RouteStatus.fromBackendCargaEstado("solicitada"))
        assertEquals(RouteStatus.CARGA_APROBADA, RouteStatus.fromBackendCargaEstado("aprobada"))
        assertEquals(RouteStatus.CHEQUEO_SALIDA_PENDIENTE, RouteStatus.fromBackendCargaEstado("pendiente_chequeo_salida"))
        assertEquals(RouteStatus.CARGA_CONFIRMADA, RouteStatus.fromBackendCargaEstado("confirmada"))
        assertEquals(RouteStatus.EN_RUTA, RouteStatus.fromBackendCargaEstado("en_ruta"))
        assertEquals(RouteStatus.REGRESO_PENDIENTE_CHEQUEO, RouteStatus.fromBackendCargaEstado("regreso_pendiente_chequeo"))
        assertEquals(RouteStatus.FINALIZADA, RouteStatus.fromBackendCargaEstado("cerrada"))
    }

    @Test
    fun `modalidades de jornada, estados de solicitud y estados de encargo coinciden con contrato v1_1`() {
        assertEquals(WorkModality.RUTA_COMERCIAL, WorkModality.fromCode("ruta_comercial"))
        assertEquals(WorkModality.ENCARGO_GERENCIA, WorkModality.fromCode("encargo_gerencia"))
        assertEquals(WorkModality.MIXTA, WorkModality.fromCode("mixta"))

        assertEquals(LoadRequestStatus.PENDIENTE_APROBACION, LoadRequestStatus.fromCode("pendiente_aprobacion"))
        assertEquals(LoadRequestStatus.PENDIENTE_CHEQUEO_BODEGA, LoadRequestStatus.fromCode("pendiente_chequeo_bodega"))
        assertEquals(LoadRequestStatus.LISTA_PARA_SALIDA, LoadRequestStatus.fromCode("lista_para_salida"))
        assertEquals(LoadRequestStatus.DESPACHADA, LoadRequestStatus.fromCode("despachada"))

        assertEquals(TaskStatus.RECIBIDO, TaskStatus.fromCode("recibido"))
        assertEquals(TaskStatus.EN_EJECUCION, TaskStatus.fromCode("en_ejecucion"))
        assertEquals(TaskStatus.COMPLETADO, TaskStatus.fromCode("completado"))
        assertEquals(TaskStatus.NO_COMPLETADO, TaskStatus.fromCode("no_completado"))
    }

    @Test
    fun `factura fiscal CAI oficial autorizada por Django se imprime sin leyenda de demostracion`() {
        val fiscalConfig = DemoFiscalDocumentConfigProvider().getConfig()
        val invoice = InvoiceEntity(
            id = 2,
            routeId = 1,
            documentType = DocumentType.FACTURA_CAI_DEMO,
            documentNumber = "FAC-000001",
            remoteInvoiceCode = "000-001-01-00000042",
            llevaCai = true,
            esDocumentoFiscal = true,
            issuedAt = 1764140000000L,
            sellerName = "Vendedor Ruta",
            vehicleId = "Camión 1 (camion-1)",
            customerNameSnapshot = "Comercial El Centro",
            paymentMethod = PaymentMethod.TRANSFERENCIA,
            subtotal = BigDecimal("200.00"),
            taxRatePercent = 0,
            taxAmount = BigDecimal("0.00"),
            total = BigDecimal("200.00")
        )
        val items = listOf(
            InvoiceItemEntity(
                id = 1,
                invoiceId = 2,
                productId = 1,
                productCode = "0112",
                productName = "ALAS DE POLLO PROG",
                unitOfMeasure = UnitOfMeasure.LIBRA,
                quantity = BigDecimal("4.000"),
                unitPrice = BigDecimal("50.00"),
                lineSubtotal = BigDecimal("200.00")
            )
        )
        val lines = ReceiptLayoutEngine.buildInvoiceLines(
            invoiceWithItems = InvoiceWithItems(invoice, items),
            fiscalConfig = fiscalConfig
        )
        val preview = ReceiptLayoutEngine.renderPreviewText(lines)
        assertTrue(preview.contains("FACTURA FISCAL CAI"))
        assertTrue(preview.contains("000-001-01-00000042"))
        assertFalse(preview.contains("DOCUMENTO DE DEMOSTRACION"))
    }

    @Test
    fun `parser de errores DRF interpreta detail y errores de campo`() {
        val msg1 = ApiErrorParser.parseHttpError(401, """{"detail":"Credenciales inválidas o cuenta inactiva."}""")
        assertEquals("Credenciales inválidas o cuenta inactiva.", msg1)

        val msg2 = ApiErrorParser.parseHttpError(400, """{"telefono":["El número de teléfono es obligatorio."]}""")
        assertTrue(msg2.contains("telefono"))
        assertTrue(msg2.contains("obligatorio"))
    }

    @Test
    fun `resumen de carga separa unidades y libras y calcula valor estimado`() {
        val p1 = ProductEntity(
            id = 1,
            code = "0112",
            name = "ALAS DE POLLO PROG",
            unitPrice = BigDecimal("68.00"),
            unitOfMeasure = UnitOfMeasure.LIBRA
        )
        val p2 = ProductEntity(
            id = 2,
            code = "0205",
            name = "Cartón Huevos",
            unitPrice = BigDecimal("118.00"),
            unitOfMeasure = UnitOfMeasure.UNIDAD
        )
        val summary = DomainCalculations.summarizeDraftLoad(
            listOf(
                LoadItemInput(p1, BigDecimal("10.500")),
                LoadItemInput(p2, BigDecimal("5"))
            )
        )
        assertEquals(2, summary.distinctProducts)
        assertEquals(BigDecimal("10.500"), summary.totalPounds)
        assertEquals(BigDecimal("5"), summary.totalUnits)
        assertEquals(BigDecimal("1304.00"), Formatters.scaleMoney(summary.estimatedValue))
    }

    @Test
    fun `comprobante interno conserva codigo exacto con ceros iniciales y genera CPCL y ZPL de 576 dots`() {
        val fiscalConfig = DemoFiscalDocumentConfigProvider().getConfig()
        val invoice = InvoiceEntity(
            id = 1,
            routeId = 1,
            documentType = DocumentType.COMPROBANTE_INTERNO,
            documentNumber = "CI-000001",
            issuedAt = 1764140000000L,
            sellerName = "Vendedor Demo",
            vehicleId = "Camión 1 (camion-1)",
            customerNameSnapshot = "Pulpería San José",
            paymentMethod = PaymentMethod.EFECTIVO,
            subtotal = BigDecimal("374.00"),
            taxRatePercent = 0,
            taxAmount = BigDecimal("0.00"),
            total = BigDecimal("374.00")
        )
        val items = listOf(
            InvoiceItemEntity(
                id = 1,
                invoiceId = 1,
                productId = 1,
                productCode = "0112",
                productName = "ALAS DE POLLO PROG",
                unitOfMeasure = UnitOfMeasure.LIBRA,
                quantity = BigDecimal("5.500"),
                unitPrice = BigDecimal("68.00"),
                lineSubtotal = BigDecimal("374.00")
            )
        )
        val lines = ReceiptLayoutEngine.buildInvoiceLines(
            invoiceWithItems = InvoiceWithItems(invoice, items),
            fiscalConfig = fiscalConfig
        )
        val preview = ReceiptLayoutEngine.renderPreviewText(lines)
        assertTrue(preview.contains("0112 ALAS DE POLLO PROG"))
        assertTrue(preview.contains("L. 374.00"))
        assertTrue(preview.contains("COMPROBANTE INTERNO DE VENTA"))

        val cpcl = String(ReceiptLayoutEngine.buildPrinterPayload(lines, PrinterLanguage.CPCL), Charsets.ISO_8859_1)
        assertTrue(cpcl.contains("PW 576"))
        assertTrue(cpcl.contains("PRINT"))
        assertFalse(cpcl.contains("\nFORM\r\n"))

        val zpl = String(ReceiptLayoutEngine.buildPrinterPayload(lines, PrinterLanguage.ZPL), Charsets.UTF_8)
        assertTrue(zpl.contains("^CI28"))
        assertTrue(zpl.contains("^PW576"))
        assertTrue(zpl.contains("^XZ"))
    }

    @Test
    fun `encabezado Deposito Olanchito, margen 24 dots, ancho 44 chars y corte journal en factura y pagina de prueba`() {
        val fiscalConfig = DemoFiscalDocumentConfigProvider().getConfig()
        val invoice = InvoiceEntity(
            id = 10,
            routeId = 1,
            documentType = DocumentType.COMPROBANTE_INTERNO,
            documentNumber = "CI-000010",
            issuedAt = 1764140000000L,
            sellerName = "Vendedor Ruta Olanchito",
            vehicleId = "Camión 2",
            customerNameSnapshot = "Pulpería La Esperanza",
            paymentMethod = PaymentMethod.EFECTIVO,
            subtotal = BigDecimal("150.00"),
            taxRatePercent = 0,
            taxAmount = BigDecimal("0.00"),
            total = BigDecimal("150.00")
        )
        val items = listOf(
            InvoiceItemEntity(
                id = 1,
                invoiceId = 10,
                productId = 1,
                productCode = "0112",
                productName = "ALAS DE POLLO PROG",
                unitOfMeasure = UnitOfMeasure.LIBRA,
                quantity = BigDecimal("3.000"),
                unitPrice = BigDecimal("50.00"),
                lineSubtotal = BigDecimal("150.00")
            )
        )
        val invoiceLines = ReceiptLayoutEngine.buildInvoiceLines(
            invoiceWithItems = InvoiceWithItems(invoice, items),
            fiscalConfig = fiscalConfig
        )
        val testLines = ReceiptLayoutEngine.buildTestPageLines(
            sellerName = "Vendedor Prueba",
            vehicleId = "Camion 1",
            driverName = "Bluetooth Classic SPP",
            language = PrinterLanguage.CPCL
        )

        for (docLines in listOf(invoiceLines, testLines)) {
            val joined = docLines.joinToString("\n") { it.text }
            assertTrue(joined.contains("DEPOSITO OLANCHITO"))
            assertTrue(joined.contains("\"DISTRIBUIMOS FRESCURA, SERVICIO Y CALIDAD.\""))
            assertTrue(joined.contains("Olanchito, Yoro, Honduras"))
            assertFalse(joined.lowercase().contains("pollo rey"))
            assertTrue(
                "Alguna línea excede ${ReceiptLayoutEngine.LINE_CHARS} chars",
                docLines.all { it.text.length <= ReceiptLayoutEngine.LINE_CHARS }
            )

            val cpcl = String(ReceiptLayoutEngine.buildPrinterPayload(docLines, PrinterLanguage.CPCL), Charsets.ISO_8859_1)
            assertTrue(cpcl.contains("! U1 setvar \"media.type\" \"journal\"\r\n"))
            assertTrue(cpcl.contains("PW 576\r\n"))
            assertTrue(cpcl.contains("TEXT 7 0 24 "))
            assertTrue(cpcl.endsWith("LEFT\r\nPRINT\r\n"))
            assertFalse(cpcl.contains("\r\nFORM\r\n"))
        }

        // Verificar altura dinámica: Y_final + 120 dots en página de prueba
        val testCpcl = String(ReceiptLayoutEngine.buildPrinterPayload(testLines, PrinterLanguage.CPCL), Charsets.ISO_8859_1)
        val headerMatch = Regex("! 0 200 200 (\\d+) 1").find(testCpcl)
        val lastTextMatch = Regex("TEXT 7 0 \\d+ (\\d+) ").findAll(testCpcl).lastOrNull()
        assertTrue(headerMatch != null && lastTextMatch != null)
        val totalHeight = headerMatch!!.groupValues[1].toInt()
        val lastTextY = lastTextMatch!!.groupValues[1].toInt()
        assertEquals(lastTextY + 26 + 120, totalHeight)

        // Verificar separación limpia de setvar journal + bloque CPCL para envío en el mismo stream
        val setvarBytes = ReceiptLayoutEngine.buildCpclJournalSetvarBytes()
        val docBytes = ReceiptLayoutEngine.buildCpclDocumentBytes(testLines)
        val setvarStr = String(setvarBytes, Charsets.ISO_8859_1)
        val docStr = String(docBytes, Charsets.ISO_8859_1)
        assertEquals("! U1 setvar \"media.type\" \"journal\"\r\n", setvarStr)
        assertTrue(docStr.startsWith("! 0 200 200 "))
        assertFalse(docStr.contains("setvar"))
        assertFalse(docStr.contains("\r\nFORM\r\n"))
        assertTrue(docStr.endsWith("LEFT\r\nPRINT\r\n"))
        assertEquals(testCpcl, setvarStr + docStr)
    }

    @Test
    fun `cuadre de inventario cruza ventas por codigo y remoteProductId aunque cambie el productId local`() {
        val loads = listOf(
            RouteLoadItemEntity(
                id = 1,
                routeId = 1,
                productId = 9, // ID local cambiado tras resincronizar catálogo
                remoteProductId = 1,
                productCodeSnapshot = "PR-00001",
                productNameSnapshot = "Alitas",
                unitSnapshot = UnitOfMeasure.LIBRA,
                unitPriceSnapshot = BigDecimal("44.00"),
                loadedQuantity = BigDecimal("3.000"),
                remainingQuantity = BigDecimal("1.500")
            ),
            RouteLoadItemEntity(
                id = 2,
                routeId = 1,
                productId = 10,
                remoteProductId = 2,
                productCodeSnapshot = "PR-00002",
                productNameSnapshot = "Pechuga",
                unitSnapshot = UnitOfMeasure.LIBRA,
                unitPriceSnapshot = BigDecimal("52.00"),
                loadedQuantity = BigDecimal("2.000"),
                remainingQuantity = BigDecimal("1.000")
            )
        )
        val invoice = InvoiceEntity(
            id = 1,
            routeId = 1,
            documentType = DocumentType.COMPROBANTE_INTERNO,
            documentNumber = "CI-000001",
            issuedAt = 1764140000000L,
            sellerName = "Vendedor",
            vehicleId = "Camión 1",
            customerNameSnapshot = "CONSUMIDOR FINAL RUTA",
            paymentMethod = PaymentMethod.EFECTIVO,
            subtotal = BigDecimal("118.00"),
            taxRatePercent = 0,
            taxAmount = BigDecimal("0.00"),
            total = BigDecimal("118.00")
        )
        val invItems = listOf(
            InvoiceItemEntity(
                id = 1,
                invoiceId = 1,
                productId = 1, // ID local antiguo distinto al 9
                remoteProductId = 1,
                productCode = "PR-00001",
                productName = "Alitas",
                unitOfMeasure = UnitOfMeasure.LIBRA,
                quantity = BigDecimal("1.500"),
                unitPrice = BigDecimal("44.00"),
                lineSubtotal = BigDecimal("66.00")
            ),
            InvoiceItemEntity(
                id = 2,
                invoiceId = 1,
                productId = 2,
                remoteProductId = 2,
                productCode = "PR-00002",
                productName = "Pechuga",
                unitOfMeasure = UnitOfMeasure.LIBRA,
                quantity = BigDecimal("1.000"),
                unitPrice = BigDecimal("52.00"),
                lineSubtotal = BigDecimal("52.00")
            )
        )

        val (rows, initialVal, remainingVal) = DomainCalculations.buildSettlementInventoryRows(
            loadItems = loads,
            invoices = listOf(InvoiceWithItems(invoice, invItems))
        )
        val alitas = rows.first { it.productCode == "PR-00001" }
        val pechuga = rows.first { it.productCode == "PR-00002" }

        assertEquals(BigDecimal("1.500"), alitas.soldQuantity)
        assertEquals(BigDecimal("0.000"), alitas.difference)
        assertEquals(BigDecimal("1.000"), pechuga.soldQuantity)
        assertEquals(BigDecimal("0.000"), pechuga.difference)
        assertEquals(BigDecimal("236.00"), initialVal)
        assertEquals(BigDecimal("118.00"), remainingVal)
    }
}
