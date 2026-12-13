package hn.pollorey.vendedorforaneo.domain.model

enum class UnitOfMeasure(
    val displayName: String,
    val shortLabel: String,
    val apiCode: String,
    val allowsDecimals: Boolean
) {
    UNIDAD("Unidad", "u", "UN", false),
    LIBRA("Libra", "lb", "LB", true);

    companion object {
        fun fromBackend(unidad: String?, unidadMedida: String?): UnitOfMeasure {
            val code = unidadMedida?.trim()?.uppercase()
            val name = unidad?.trim()?.lowercase()
            return if (code == "LB" || name == "libra" || name == "libras") LIBRA else UNIDAD
        }
    }
}

enum class RouteStatus(val displayName: String) {
    SIN_CARGA("Sin carga"),
    SOLICITUD_PENDIENTE("Solicitud de carga pendiente"),
    CARGA_APROBADA("Carga aprobada"),
    CHEQUEO_SALIDA_PENDIENTE("Chequeo de salida pendiente"),
    CARGA_CONFIRMADA("Lista para salir"),
    EN_RUTA("En ruta"),
    REGRESO_PENDIENTE_SYNC("Regreso pendiente de sincronización"),
    REGRESO_PENDIENTE_CHEQUEO("Pendiente de chequeo de bodega"),
    FINALIZADA("Jornada cerrada");

    companion object {
        fun fromBackendCargaEstado(estado: String?): RouteStatus {
            return when (estado?.trim()?.lowercase()) {
                "solicitada", "pendiente_aprobacion" -> SOLICITUD_PENDIENTE
                "aprobada" -> CARGA_APROBADA
                "pendiente_chequeo_salida" -> CHEQUEO_SALIDA_PENDIENTE
                "confirmada" -> CARGA_CONFIRMADA
                "en_ruta" -> EN_RUTA
                "regreso_pendiente_chequeo" -> REGRESO_PENDIENTE_CHEQUEO
                "cerrada", "finalizada", "retornada", "cancelada" -> FINALIZADA
                else -> SIN_CARGA
            }
        }
    }
}

enum class WorkModality(val apiCode: String, val displayName: String) {
    RUTA_COMERCIAL("ruta_comercial", "Ruta comercial (vendedor)"),
    ENCARGO_GERENCIA("encargo_gerencia", "Encargo de gerencia"),
    MIXTA("mixta", "Jornada mixta");

    companion object {
        fun fromCode(code: String?): WorkModality =
            entries.firstOrNull { it.apiCode.equals(code?.trim(), ignoreCase = true) } ?: RUTA_COMERCIAL
    }
}

enum class LoadRequestStatus(val apiCode: String, val displayName: String) {
    BORRADOR("borrador", "Borrador"),
    PENDIENTE_APROBACION("pendiente_aprobacion", "Pendiente de aprobación"),
    APROBADA("aprobada", "Aprobada por gerencia"),
    RECHAZADA("rechazada", "Rechazada"),
    EN_PREPARACION("en_preparacion", "En preparación"),
    PENDIENTE_CHEQUEO_BODEGA("pendiente_chequeo_bodega", "Pendiente de chequeo de bodega"),
    LISTA_PARA_SALIDA("lista_para_salida", "Lista para salida"),
    DESPACHADA("despachada", "Despachada"),
    CANCELADA("cancelada", "Cancelada");

    companion object {
        fun fromCode(code: String?): LoadRequestStatus =
            entries.firstOrNull { it.apiCode.equals(code?.trim(), ignoreCase = true) } ?: PENDIENTE_APROBACION
    }
}

enum class TaskStatus(val apiCode: String, val displayName: String) {
    PENDIENTE("pendiente", "Pendiente"),
    RECIBIDO("recibido", "Recibido"),
    EN_EJECUCION("en_ejecucion", "En ejecución"),
    COMPLETADO("completado", "Completado"),
    NO_COMPLETADO("no_completado", "No completado"),
    CANCELADO("cancelado", "Cancelado");

    companion object {
        fun fromCode(code: String?): TaskStatus =
            entries.firstOrNull { it.apiCode.equals(code?.trim(), ignoreCase = true) } ?: PENDIENTE
    }
}

enum class DocumentType(val displayName: String, val shortName: String, val apiCode: String) {
    COMPROBANTE_INTERNO("NO – Comprobante interno", "Comprobante interno", "COMPROBANTE_INTERNO"),
    FACTURA_CAI_DEMO("SÍ – Factura fiscal CAI", "Factura fiscal CAI", "FACTURA")
}

enum class PaymentMethod(val displayName: String, val apiCode: String) {
    EFECTIVO("Efectivo", "efectivo"),
    TRANSFERENCIA("Transferencia bancaria", "transferencia"),
    CREDITO("Crédito", "credito")
}

enum class PrintStatus(val displayName: String) {
    PENDIENTE("Pendiente"),
    IMPRESA("Impresa"),
    ERROR("Error al imprimir"),
    REIMPRESA("Reimpresa")
}

enum class InventoryMovementType(val displayName: String) {
    CARGA_INICIAL("Carga inicial"),
    VENTA_SALIDA("Salida por venta")
}

enum class PrinterLanguage(val displayName: String) {
    CPCL("CPCL (Recibo continuo ZQ320)"),
    ZPL("ZPL (UTF-8 ^CI28)")
}

enum class SyncStatus(val displayName: String) {
    PENDING("Pendiente de sincronización"),
    SYNCING("Sincronizando"),
    SYNCED("Sincronizada"),
    CONFLICT("Conflicto"),
    ERROR("Error de sincronización")
}

enum class CustomerZone(val apiCode: String, val displayName: String) {
    ZONA_24_DE_MAYO("24_de_mayo", "24 de Mayo"),
    TIERRA_BLANCA("tierra_blanca", "Tierra Blanca");

    companion object {
        fun fromCode(code: String?): CustomerZone =
            entries.firstOrNull { it.apiCode.equals(code?.trim(), ignoreCase = true) } ?: ZONA_24_DE_MAYO

        fun displayLabel(code: String?): String {
            val clean = code?.trim().orEmpty()
            if (clean.isEmpty()) return ZONA_24_DE_MAYO.displayName
            entries.firstOrNull { it.apiCode.equals(clean, ignoreCase = true) }?.let { return it.displayName }
            return clean.replace('_', ' ')
                .split(' ')
                .filter { it.isNotBlank() }
                .joinToString(" ") { part ->
                    part.lowercase().replaceFirstChar { ch -> ch.uppercase() }
                }
        }
    }
}

enum class CustomerRoute(val apiCode: String, val displayName: String) {
    OLANCHITO("olanchito", "Olanchito"),
    VALLE_ARRIBA("valle_arriba", "Valle Arriba");

    companion object {
        fun fromCode(code: String?): CustomerRoute =
            entries.firstOrNull { it.apiCode.equals(code?.trim(), ignoreCase = true) } ?: OLANCHITO

        fun displayLabel(code: String?): String {
            val clean = code?.trim().orEmpty()
            if (clean.isEmpty()) return OLANCHITO.displayName
            entries.firstOrNull { it.apiCode.equals(clean, ignoreCase = true) }?.let { return it.displayName }
            return clean.replace('_', ' ')
                .split(' ')
                .filter { it.isNotBlank() }
                .joinToString(" ") { part ->
                    part.lowercase().replaceFirstChar { ch -> ch.uppercase() }
                }
        }
    }
}
