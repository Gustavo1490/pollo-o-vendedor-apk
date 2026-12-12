# Depósito Olanchito (Distribuidora Pollo Rey) – App Android Vendedores Foráneos v2.1.0

Aplicación Android nativa (Kotlin + Jetpack Compose + Material 3 + Room v3 + Retrofit + WorkManager + Android Keystore + Zebra ZQ320) integrada con el flujo operativo v1.1 de **Django (`/api/mobile/v1/`)** de Depósito Olanchito.

---

## 1. Configuración de Entornos (Desarrollo vs. Producción)

| Entorno | Build Type | URL Base por Defecto | Tráfico HTTP sin cifrar |
|---|---|---|---|
| **Desarrollo Local** | `debug` | `http://10.0.0.7:8000/api/mobile/v1/` | Habilitado **únicamente** para `10.0.0.7` en `app/src/debug/res/xml/network_security_config.xml` |
| **Producción** | `release` | `https://api.depositoolanchito.hn/api/mobile/v1/` | **Estrictamente deshabilitado** (`cleartextTrafficPermitted="false"`) en `app/src/main/res/xml/network_security_config.xml` |

* Para sobreescribir las URLs sin modificar repositorios ni pantallas, agregue `api.dev.url=...` o `api.prod.url=...` en `local.properties`.
* En builds `debug`, la pantalla de inicio de sesión también permite ajustar la URL de desarrollo temporalmente.
* Se conserva el mismo `applicationId` (`hn.pollorey.vendedorforaneo` / `.debug`), la misma firma release (`keystore/pollorey-release.jks`) y migraciones no destructivas de Room (`MIGRATION_1_2` y `MIGRATION_2_3`).

---

## 2. Resumen de Cambios v2.1.0 (Proceso Operativo v1.1)

### Pantallas y Módulos Actualizados
1. **Inicio de Jornada (`DashboardScreen`)**: Muestra vendedor, vehículo asignado, estado actual del vehículo/jornada, ruta autorizada, modalidad de jornada, conteo de solicitudes activas, conteo de encargos de gerencia y estado de sincronización. Impide iniciar jornada comercial sin carga aprobada y confirmada por Bodega.
2. **Solicitar Productos (`TruckLoadScreen`)**: Permite seleccionar ruta (`Olanchito` / `Valle Arriba`), tipo de jornada (`Ruta comercial`, `Encargo de gerencia`, `Jornada mixta`), productos reales del catálogo central descargado de Django, cantidades y observaciones, enviando `POST /api/mobile/v1/requests/` sin descontar bodega. Muestra todos los estados de solicitud y resalta diferencias cuando Gerencia modifica cantidades o ruta.
3. **Encargos de Gerencia (`ManagementTasksScreen`)**: Lista encargos asignados (`GET /api/mobile/v1/tasks/`), detalle de productos e instrucciones, permite cambiar estado (`recibido`, `en_ejecucion`, `completado`, `no_completado` + observaciones del vendedor; nunca `cancelado`) y sincroniza offline mediante WorkManager. Un encargo nunca se convierte automáticamente en factura.
4. **Inicio de Ruta (`RouteStartScreen`)**: Muestra la ruta autorizada (inmutable en Android), modalidad, chequeo de salida de Bodega y cantidades reales entregadas. Habilita `INICIAR RUTA` únicamente cuando Bodega ha confirmado la salida (`confirmada` / `lista_para_salida`).
5. **Facturación con Selector CAI (`BillingScreen`, `InvoiceDocumentSection`, `ReceiptLayoutEngine`)**:
   - Pregunta explícita **“¿La factura llevará CAI?”** con opción predeterminada **`NO – Comprobante interno`** (`lleva_cai: false`).
   - Opción **`SÍ – Factura fiscal CAI`** (`lleva_cai: true`): valida y solicita correlativo oficial en línea contra Django; si no hay conexión o Django rechaza (`cai_no_disponible`), bloquea la emisión sin inventar números fiscales.
   - Una vez confirmada la factura, el tipo de documento queda bloqueado. Solo ventas de contado (`Efectivo` y `Transferencia`).
6. **Liquidación y Declaración de Regreso (`SettlementScreen`)**:
   - Al presionar **`FINALIZAR RUTA`**, recopila inventario físico restante declarado, productos dañados (`danados`), pérdidas/mermas (`perdidas`) y observaciones.
   - Genera un único `finish_uuid` inmutable, bloquea inmediatamente nuevas facturas en esa jornada y envía `POST /api/mobile/v1/transfers/<carga_id>/finish/`.
   - **Con conexión:** cambia a **`Pendiente de chequeo de bodega`** (`regreso_pendiente_chequeo`). El vehículo NO queda disponible hasta que Bodega cierre físicamente en la web (`/regreso`).
   - **Sin conexión:** cambia a **`Regreso pendiente de sincronización`** (`REGRESO_PENDIENTE_SYNC`). Al reconectar, `SyncManager` / `WorkManager` sincroniza **primero** todas las facturas pendientes de esa ruta y **después** envía el regreso con el mismo `finish_uuid`.

### Endpoints Django Consumidos (`/api/mobile/v1/`)
- `POST auth/login/`, `POST auth/refresh/`, `GET auth/me/`
- `GET catalog/categories/`, `GET catalog/products/`
- `GET customers/`, `POST customers/`
- `GET inventory/vehicle/`, `POST transfers/<carga_id>/confirm/`, `POST transfers/<carga_id>/finish/`
- `GET requests/`, `POST requests/`
- `GET tasks/`, `POST tasks/<task_id>/status/`
- `POST invoices/`, `POST invoices/batch/`

### Persistencia Local Room v3 (`MIGRATION_2_3`)
- Nuevas tablas: `load_requests` (`LoadRequestEntity`) y `management_tasks` (`ManagementTaskEntity`).
- Campos nuevos en `routes`: `authorizedRoute`, `workModality`, `departureCheckApproved`, `finishUuid`, `returnDeclaredAt`, `returnDeclarationJson`, `returnSyncStatus`, `returnSyncError`.
- Campos nuevos en `invoices`: `llevaCai`, `esDocumentoFiscal`.

---

## 3. Arranque del Servidor Django en la Mac (Red Wi-Fi Local)

Asegúrese de que la Mac (`10.0.0.7`) y el **Samsung Galaxy S23 Ultra** estén en la misma red Wi-Fi y ejecute:

```bash
cd /Users/admin/.gemini/antigravity/scratch/pollo_o/backend
../.venv/bin/python manage.py runserver 0.0.0.0:8000
```

---

## 4. Lista de Pruebas Obligatorias en Samsung Galaxy S23 Ultra

1. Iniciar sesión desde el Samsung S23 Ultra conectado a `http://10.0.0.7:8000/api/mobile/v1/`.
2. Consultar catálogo de productos y clientes descargados desde Django (conservando códigos exactos como `0112`).
3. Crear una **solicitud de productos** seleccionando ruta y tipo de jornada; verificar en Django que queda en `pendiente_aprobacion` y no descuenta bodega.
4. Aprobar o modificar la solicitud desde Gerencia en el sistema web y comprobar que Android muestra cantidades solicitadas vs. aprobadas/modificadas.
5. Completar el chequeo físico de salida desde Bodega en el sistema web y confirmar que Android muestra cantidades reales entregadas y la ruta autorizada inmutable.
6. Confirmar carga e **iniciar ruta** desde Android (`POST /transfers/<id>/confirm/`).
7. Crear una factura **sin CAI** (`NO – Comprobante interno`, opción preseleccionada por defecto) y verificar su impresión en **Zebra ZQ320**.
8. Crear una factura **con CAI** (`SÍ – Factura fiscal CAI`) con conexión y verificar validación/correlativo oficial de Django (o rechazo claro si no hay rango CAI configurado).
9. Activar **Modo Avión** (sin conexión) e intentar crear una factura **con CAI**: comprobar que la app bloquea la emisión y nunca inventa números CAI.
10. Sin conexión, emitir facturas **sin CAI** (`NO – Comprobante interno`) y verificar el descuento inmediato del stock local del vehículo y la impresión Bluetooth sin Internet.
11. Consultar **Encargos de gerencia** asignados en Django y verificar que nunca generan facturas automáticamente.
12. Cambiar el estado de un encargo (`recibido` → `en_ejecucion` → `completado` o `no_completado` con observaciones), incluso sin conexión, y comprobar su sincronización automática al reconectar.
13. **Finalizar ruta con conexión** declarando inventario restante, dañados, pérdidas y observaciones: comprobar que Django recibe `POST /transfers/<id>/finish/` y la jornada pasa a **`Pendiente de chequeo de bodega`** (el vehículo NO queda Disponible todavía y la facturación queda bloqueada).
14. **Finalizar ruta sin conexión**: comprobar que cambia a **`Regreso pendiente de sincronización`**, la facturación queda bloqueada y al reactivar Wi-Fi se envían primero las facturas pendientes y luego el regreso con el mismo `finish_uuid`.
15. Reintentar o sincronizar dos veces un mismo regreso/factura y comprobar en Django que **no existen duplicados** (`finish_uuid` y `uuid` idempotentes).
16. Cerrar y volver a abrir la app sin conexión: confirmar que facturas, inventario, encargos y regreso pendiente persisten intactos en Room v3.
17. Actualizar el APK sobre una instalación anterior sin desinstalar: comprobar que `MIGRATION_2_3` conserva todos los datos locales.
18. Verificar **reimpresión** en Zebra ZQ320 desde Historial sin duplicar factura ni descontar inventario nuevamente.
19. Completar el chequeo físico de regreso en la web (`/regreso`) y verificar que al actualizar en Android la jornada aparece como **Jornada cerrada**.
