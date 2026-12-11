# API — Cotizador de seguros de vehículos

Parte de la SPEC (índice en `README.md`). **Es el único contrato HTTP**: el backend y el frontend leen este mismo archivo. Los criterios con datos exactos están en `criterios-de-aceptacion.md`.

---


Base `/api`. JSON UTF-8. Salvo `POST /auth/login`, todo exige `Authorization: Bearer <token>` (`backend.md`, sección 9). **[D-09]** Rutas, verbos y códigos HTTP los propone esta SPEC; los textos de mensaje son los del Manual 9.

## 1. Recursos

| Método y ruta | Qué hace | Éxito | Errores |
|---|---|---|---|
| `POST /auth/login` | Ingreso | 200 `{token, expiraEn, productor:{nombre}}` | 401 `LOGIN_INVALIDO` |
| `POST /auth/logout` | Cierra la sesión: revoca el token del pedido (UX8) | 204 sin cuerpo | 401 `NO_AUTENTICADO` |
| `GET /clientes?tipoDocumento=&numero=` | Busca cliente (C1) | 200 cliente | 400 `DOCUMENTO_INVALIDO`, 404 `CLIENTE_NO_ENCONTRADO` |
| `GET /catalogo/marcas?tipo=&anio=` | Marcas del tipo con ≥ 1 modelo disponible ese año (V4) | 200 lista | 400 `PARAMETRO_INVALIDO` |
| `GET /catalogo/modelos?tipo=&anio=&marcaId=` | Modelos con `disponible_desde ≤ anio` | 200 lista | 400 |
| `GET /catalogo/versiones?modeloId=` | Versiones del modelo | 200 lista | 404 `MODELO_NO_ENCONTRADO` |
| `GET /catalogo/usos?tipo=` | Usos permitidos del tipo (V5) | 200 lista | 400 |
| `GET /catalogo/planes` | Planes con descripción y coberturas (P5) | 200 lista | — |
| `GET /valuacion?versionId=&anio=` | Sugerido, mínimo, máximo (S1–S4) | 200 | 400, 404 `VERSION_NO_ENCONTRADA`, 422 `SIN_VALUACION` |
| `POST /cotizaciones/calcular` | Valida y calcula. **No guarda** | 200 desglose | 400, 404, 422 |
| `POST /cotizaciones/comparar` | Calcula los tres planes para los mismos datos (P6). **No guarda** | 200 tres precios | 400, 404, 422 |
| `POST /cotizaciones` | Valida, recalcula y guarda (Q1, Q2) | 201 cotización | 400, 404, 422 |
| `GET /cotizaciones?page=&size=` | Listado **paginado** del productor, más reciente primero; estado real (Relev. #43) | 200 página | 400 `PARAMETRO_INVALIDO` |
| `GET /cotizaciones/{id}` | Detalle; aplica vencimiento | 200 | 404 `COTIZACION_NO_ENCONTRADA` |
| `GET /cotizaciones/{id}/pdf` | PDF del detalle (PD1, PD2) | 200 `application/pdf` | 404 `COTIZACION_NO_ENCONTRADA` |
| `POST /cotizaciones/{id}/poliza` | Emite póliza | 201 póliza | 400, 404, 409, 422 |
| `GET /polizas/{id}` | Detalle; aplica vencimiento | 200 | 404 `POLIZA_NO_ENCONTRADA` |
| `GET /polizas/{id}/pdf` | PDF del detalle (PD1, PD2) | 200 `application/pdf` | 404 `POLIZA_NO_ENCONTRADA` |

No existe listado de pólizas (Relev. #41), ni ruta que modifique clientes, catálogos o cotizaciones (C6, Q4). Cualquier otra ruta responde 404.

## 2. Contratos

**`POST /auth/login`**
```json
// pedido
{ "email": "ana.torres@aseguradora.test", "password": "Demo2026!" }
// respuesta 200
{ "token": "eyJ...", "expiraEn": "2026-11-30T20:00:00-03:00", "productor": { "nombre": "Ana Torres" } }
```

**`POST /auth/logout`** (UX8, DEC-091): sin cuerpo; lleva `Authorization: Bearer <token>`. Responde 204. Desde ese momento ese token responde 401 `NO_AUTENTICADO` en cualquier ruta protegida. Repetirlo con el mismo token ya revocado responde 401 (el token ya no vale). Los demás tokens del productor siguen valiendo.

**`GET /clientes?tipoDocumento=DNI&numero=30123456`** (el `numero` acepta guiones para CUIT)
```json
{ "id": 1, "tipoDocumento": "DNI", "numeroDocumento": "30123456",
  "nombre": "Lucía", "apellido": "Fernández", "razonSocial": null,
  "fechaNacimiento": "2004-03-15", "edad": 22,
  "email": "…", "telefono": "…", "domicilio": "…", "codigoPostal": "…",
  "localidad": "CABA", "provincia": "CABA", "zona": "ZONA_1" }
```
`edad` es nula para empresas. No se devuelve ningún campo de acceso.

**`GET /valuacion?versionId=&anio=`**
```json
{ "valor0km": 18000000, "antiguedad": 8, "sugerida": 10800000, "minima": 8640000, "maxima": 12960000 }
```

**Cuerpo de `calcular` y de `guardar`** (idéntico)
```json
{ "tipoDocumento": "DNI", "numeroDocumento": "30123456",
  "tipoVehiculo": "AUTO", "anioFabricacion": 2018, "versionId": 31,
  "tipoUso": "PARTICULAR", "patente": "abc123",
  "plan": "TERCEROS_COMPLETO", "sumaAsegurada": 10800000 }
```
`tipoVehiculo` se valida contra la versión (V1, V4). La patente se normaliza a mayúsculas.

**Respuesta de `calcular`** (200) — desglose completo (Manual 5.3, 7.1)
```json
{ "cliente": { "...": "..." },
  "vehiculo": { "tipo": "AUTO", "marca": "Volkswagen", "modelo": "Gol", "version": "Base",
                "anioFabricacion": 2018, "antiguedad": 8, "patente": "ABC123", "tipoUso": "PARTICULAR" },
  "plan": { "codigo": "TERCEROS_COMPLETO", "nombre": "Terceros completo", "tasaMensual": 0.0025 },
  "suma": { "asegurada": 10800000, "sugerida": 10800000, "minima": 8640000, "maxima": 12960000 },
  "desglose": [
    { "concepto": "Base del plan",         "factor": null, "importe": 27000.00 },
    { "concepto": "Factor geográfico",     "factor": 1.20, "importe": 32400.00 },
    { "concepto": "Factor de uso",         "factor": 1.00, "importe": 32400.00 },
    { "concepto": "Factor de antigüedad",  "factor": 1.10, "importe": 35640.00 },
    { "concepto": "Factor de edad",        "factor": 1.30, "importe": 46332.00 } ],
  "primaMensual": 46332.00, "porcentajeImpuesto": 0.21, "impuestos": 9729.72, "totalMensual": 56061.72 }
```
El `importe` de cada línea del desglose es el valor sin redondear mostrado con 2 decimales; solo `primaMensual`, `impuestos` y `totalMensual` son los redondeados oficiales (Manual 7.1).

**Respuesta de `guardar`** (201): lo anterior más `id`, `numero`, `estado` (`CALCULATED`), `creadaEn`, `venceEl` (fecha). Mensaje de pantalla: "Cotización [número] guardada" (Manual 9).

**Detalle de cotización** (200): igual que guardar, con el `estado` ya actualizado y `poliza: { id, numero } | null`.

**Listado de cotizaciones** (200), paginado **[D-23]**: parámetros `page` (desde 0, por defecto 0) y `size` (por defecto 20, máximo 100). Un `size` mayor a 100, menor a 1, o un `page` negativo responde 400 `PARAMETRO_INVALIDO`. Orden fijo: `creada_en` descendente, desempate por `id` descendente.
```json
{ "contenido": [ { "id": 5, "numero": "COT-2026-000003", "creadaEn": "...", "cliente": "Lucía Fernández",
                  "vehiculo": { "tipo": "AUTO", "marca": "Volkswagen", "modelo": "Gol" },
                  "plan": "Terceros completo", "totalMensual": 56061.72, "estado": "CALCULATED" } ],
  "page": 0, "size": 20, "totalElementos": 41, "totalPaginas": 3 }
```
Los catálogos y demás listas **no** se paginan (Relev. #43).

**`POST /cotizaciones/{id}/poliza`**
```json
// pedido
{ "fechaInicio": "2026-11-20" }
// respuesta 201
{ "id": 9, "numero": "POL-2026-000001", "estado": "ACTIVE",
  "fechaInicio": "2026-11-20", "fechaFin": "2027-11-20",
  "cotizacion": { "id": 5, "numero": "COT-2026-000003" },
  "cliente": {...}, "vehiculo": {...}, "plan": {...}, "suma": {...},
  "primaMensual": 46332.00, "impuestos": 9729.72, "totalMensual": 56061.72 }
```
Mensaje de pantalla: "Póliza [número] emitida correctamente".

**`POST /cotizaciones/comparar`** — cuerpo idéntico al de `calcular` **sin `plan`** (si llega, se ignora). Respuesta 200:
```json
{ "suma": { "asegurada": 10800000, "sugerida": 10800000, "minima": 8640000, "maxima": 12960000 },
  "planes": [
    { "plan": { "codigo": "RC", "nombre": "RC — Responsabilidad civil" },
      "primaMensual": 18532.80, "impuestos": 3891.89, "totalMensual": 22424.69 },
    { "plan": { "codigo": "TERCEROS_COMPLETO", "nombre": "Terceros completo" },
      "primaMensual": 46332.00, "impuestos": 9729.72, "totalMensual": 56061.72 },
    { "plan": { "codigo": "TODO_RIESGO", "nombre": "Todo riesgo" },
      "primaMensual": 83397.60, "impuestos": 17513.50, "totalMensual": 100911.10 } ] }
```
Los planes van siempre en ese orden. Los importes son los que daría `calcular` con cada plan (mismas funciones, mismo redondeo).

**`GET /cotizaciones/{id}/pdf` y `GET /polizas/{id}/pdf`** — respuesta 200 con `Content-Type: application/pdf` y `Content-Disposition: attachment; filename="COT-2026-000001.pdf"` (o `POL-2026-000001.pdf`). El cuerpo es el PDF. Los errores usan el formato JSON de la sección 3.

### Contratos del catálogo (respuestas 200)

| Ruta | Respuesta |
|---|---|
| `GET /catalogo/marcas` | `[ { "id": 2, "nombre": "Volkswagen" } ]` |
| `GET /catalogo/modelos` | `[ { "id": 3, "nombre": "Gol" } ]` |
| `GET /catalogo/versiones` | `[ { "id": 31, "nombre": "Base" }, { "id": 32, "nombre": "Full" } ]` |
| `GET /catalogo/usos` | `[ { "codigo": "PARTICULAR", "nombre": "Particular" } ]` |
| `GET /catalogo/planes` | `[ { "codigo": "RC", "nombre": "RC — Responsabilidad civil", "descripcion": "Daños a terceros", "coberturas": [ { "codigo": "RESPONSABILIDAD_CIVIL", "nombre": "Responsabilidad civil", "descripcion": "Daños físicos o materiales causados a terceros.", "incluida": true }, { "codigo": "ROBO_HURTO", "nombre": "Robo o hurto, total y parcial", "descripcion": "…", "incluida": false } ] } ]` Todos los planes traen las 7 coberturas, en el orden de `datos-iniciales.md` 4.1. |

Las listas van ordenadas por `id` (marcas, modelos, versiones) o en el orden del manual (usos, planes). No se paginan (Relev. #43).

## 3. Formato de error **[D-10]**

```json
{ "codigo": "SUMA_FUERA_DE_RANGO",
  "mensaje": "La suma asegurada debe estar entre $ 8.640.000 y $ 12.960.000",
  "campo": "sumaAsegurada" }
```
`campo` es el nombre del campo del pedido cuando el error es de un campo; si no, `null`. Los importes del mensaje se formatean con punto de miles y sin decimales si son enteros (`$ 8.640.000`). El texto es **siempre** el del Manual 9, sin reescribirlo.

## 4. Catálogo de errores

| Regla | Módulo | Código | HTTP | Mensaje (Manual 9) |
|---|---|---|---|---|
| Login incorrecto (usuario inexistente o clave mala: mismo mensaje) | `auth` | `LOGIN_INVALIDO` | 401 | Usuario o contraseña incorrectos |
| Falta token, token inválido o vencido | `common` | `NO_AUTENTICADO` | 401 | La sesión venció. Ingresá de nuevo **[D-11]** |
| C3, C4 formato de documento | `cliente` | `DOCUMENTO_INVALIDO` | 400 | El número de documento no es válido |
| C1 cliente inexistente | `cliente` | `CLIENTE_NO_ENCONTRADO` | 404 | Cliente no encontrado |
| C5 menor de 18 | `cotizacion` | `CLIENTE_MENOR_DE_EDAD` | 422 | El cliente debe ser mayor de 18 años |
| V6 patente | `cotizacion` | `PATENTE_INVALIDA` | 400 | La patente debe tener el formato ABC123 |
| S6 sin valuación | `pricing` | `SIN_VALUACION` | 422 | No hay valuación disponible para este vehículo |
| S5 suma fuera de rango | `pricing` | `SUMA_FUERA_DE_RANGO` | 422 | La suma asegurada debe estar entre $ [mínimo] y $ [máximo] |
| Campo obligatorio vacío o ausente | entrada | `CAMPO_OBLIGATORIO` | 400 | Completá este campo |
| E3 cotización vencida | `poliza` | `COTIZACION_VENCIDA` | 409 | La cotización está vencida. Generá una nueva |
| E1, E2 ya emitida | `poliza` | `COTIZACION_YA_EMITIDA` | 409 | Esta cotización ya fue emitida (póliza [número]) |
| E4 fecha de inicio | `poliza` | `FECHA_INICIO_INVALIDA` | 422 | La fecha de inicio debe estar entre hoy y los próximos 30 días |
| Q5 ajena o inexistente | `cotizacion` | `COTIZACION_NO_ENCONTRADA` | 404 | Cotización no encontrada |
| E10 ajena o inexistente | `poliza` | `POLIZA_NO_ENCONTRADA` | 404 | Póliza no encontrada |
| Ruta inexistente o verbo no previsto (CA-SEG-07) | `common` | `RUTA_NO_ENCONTRADA` | 404 | Recurso no encontrado **[DEC-050]** |

Una ruta inexistente **sin token** responde 401 `NO_AUTENTICADO` (todo exige sesión salvo el login); con token responde 404 `RUTA_NO_ENCONTRADA`. Un verbo no previsto en una ruta (405) también responde 404 `RUTA_NO_ENCONTRADA` **[DEC-050]**.

**Reglas sin mensaje propio en el manual** (V1, V3, V4, V5, P1, formato de fecha y parámetros de página): la interfaz no permite elegir esos casos, pero la API no confía en el cliente. Responden **400** con código `PARAMETRO_INVALIDO` y `campo` **[D-11]**, mensaje técnico corto, no mostrado al usuario final. Códigos de recurso inexistente del catálogo: `MODELO_NO_ENCONTRADO`, `VERSION_NO_ENCONTRADA`, 404.

El **orden** en que se validan los campos y las reglas de documentos están en `backend.md`, sección 3.
