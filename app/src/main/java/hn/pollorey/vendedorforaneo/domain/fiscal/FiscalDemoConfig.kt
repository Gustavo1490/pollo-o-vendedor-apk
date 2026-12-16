package hn.pollorey.vendedorforaneo.domain.fiscal

/**
 * Contrato extensible para futura integración con facturación fiscal real (SAR Honduras).
 * En esta versión prototipo únicamente provee datos ficticios claramente marcados como demostración.
 */
interface FiscalDocumentConfigProvider {
    fun getConfig(): FiscalConfig
}

data class FiscalConfig(
    val commercialName: String,
    val slogan: String = "\"DISTRIBUIMOS FRESCURA, SERVICIO Y CALIDAD.\"",
    val location: String,
    val phoneLabel: String,
    val issuerRtn: String,
    val cai: String,
    val authorizedRange: String,
    val emissionLimitDate: String,
    val isvRatePercent: Int,
    val isDemoMode: Boolean,
    val demoDisclaimer: String
)

class DemoFiscalDocumentConfigProvider : FiscalDocumentConfigProvider {
    override fun getConfig(): FiscalConfig = FiscalConfig(
        commercialName = "DEPOSITO OLANCHITO",
        slogan = "\"DISTRIBUIMOS FRESCURA, SERVICIO Y CALIDAD.\"",
        location = "Olanchito, Yoro, Honduras",
        phoneLabel = "Tel. Demo: (504) 2446-0000",
        issuerRtn = "0000-0000-000000 (DEMO)",
        cai = "DEMO00-000000-000000-000000-000000-00",
        authorizedRange = "000-001-01-00000001 al 000-001-01-00005000 (DEMO)",
        emissionLimitDate = "31/12/2026 (DEMO)",
        isvRatePercent = 15,
        isDemoMode = true,
        demoDisclaimer = "DOCUMENTO DE DEMOSTRACIÓN – SIN VALIDEZ FISCAL"
    )
}
