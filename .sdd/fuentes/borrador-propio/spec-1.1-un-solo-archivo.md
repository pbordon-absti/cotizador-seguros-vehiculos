# SPEC — Cotizador de seguros de vehículos

| | |
|---|---|
| Versión | 1.1 — 30/11/2026 · **para revisión** |
| Entradas | `../manual-funcional/manual-funcional.md` v1.2 (reglas C, V, S, P, Q, E) · `../relevamiento/relevamiento.md` v1.2 (decisiones #1 a #43) |
| Pendientes | Ninguno abierto (`../pendientes.md`). Las decisiones ◆ esperan confirmación del cliente |
| Siguiente paso | Historias de usuario y código |
| Skill | `.claude/skills/cotizador-spec/` (cómo implementar y verificar esta SPEC) |

## Cómo leer este documento

- **Manual C1…E10** = regla numerada del manual funcional. **Relev. #n** = decisión del relevamiento. Todo valor de negocio (tasas, factores, catálogo, mensajes) vive allá y **no se copia acá**: se cita.
- **[D-xx]** = decisión técnica de esta SPEC (no sale del negocio). Están todas en la sección 15.
- Palabras: **debe** = obligatorio y tiene prueba; **puede** = opcional.
- Los montos, tasas y factores son ficticios (Relev. nota inicial).

---

## 1. Stack

| Ítem | Valor | Origen |
|---|---|---|
| Frontend | Angular 20 (standalone components) | Relev. restricción del cliente; #43 |
| Backend | Java 21, Spring Boot 4.x | ídem |
| Base de datos | PostgreSQL 16 | ídem |
| Interfaz | API REST con JSON | Relev. restricción del cliente |
| Migraciones | Flyway **[D-08]** | — |
| Pruebas | JUnit 5, AssertJ, Spring Boot Test, Testcontainers (PostgreSQL), Jasmine/Karma o Jest en Angular **[D-20]** | — |

Las versiones exactas (parche) se fijan al crear el proyecto (`pom.xml`, `package.json`) y se anotan en el README del código. Spring Boot 4 trae cambios de bibliotecas (por ejemplo Spring Security y Jackson): al crear el proyecto se verifica que cada dependencia (JWT, Flyway, Testcontainers, ArchUnit) sea compatible.

## 2. Arquitectura

```
Angular (SPA)  ──REST/JSON──►  Spring Boot  ──JDBC──►  PostgreSQL
```

Un solo backend, sin servicios externos: el catálogo viene precargado (Relev. #2).

### 2.1 Módulos del backend **[D-01]**

Un paquete por módulo bajo `ar.com.segurosargentinos.cotizador`; dentro de cada uno, `web` (controller, DTO) → `service` → `repository` (+ `domain`).

| Módulo | Responsabilidad | Reglas |
|---|---|---|
| `auth` | Login, emisión y validación del token | Manual 5.1 |
| `cliente` | Búsqueda por documento; validación de DNI/CUIT; edad | C1–C7 |
| `catalogo` | Tipos, marcas, modelos, versiones, usos, planes, zonas, ubicaciones | V1, V4, V5, P1–P3 |
| `pricing` | Valuación y cálculo de prima. **Funciones puras**: sin base, sin HTTP, sin reloj propio | S1–S4, Manual 7 |
| `cotizacion` | Calcular, guardar, listar, consultar; estado y vencimiento | Q1–Q7, V2, V3, V6, V7 |
| `poliza` | Emitir y consultar | E1–E10 |
| `numeracion` | Correlativos COT y POL por año | Q7, E9 |
| `common` | `Clock`, errores, seguridad, configuración | — |

**Reglas de dependencia:** `pricing` no depende de nadie. `cotizacion` y `poliza` usan `cliente`, `catalogo`, `pricing`, `numeracion`. `web` nunca habla con `repository`. Una prueba de arquitectura (ArchUnit) lo verifica **[D-20]**.

### 2.2 Decisiones transversales

- **[D-02] Reloj inyectable.** Todo "hoy" y "año actual" sale de un `Clock` inyectado con zona `America/Argentina/Buenos_Aires`. Prohibido `LocalDate.now()` sin reloj.
- **[D-03] Dinero.** `BigDecimal` siempre; nunca `double`/`float`. Redondeo `RoundingMode.HALF_UP` (Manual 7.1).
- **[D-04] El servidor recalcula siempre.** Ningún importe llega del cliente HTTP, salvo `sumaAsegurada`, que se valida contra el rango recalculado. Así lo guardado coincide con lo calculado con los datos actuales (Q1).

## 3. Modelo de datos

Convenciones **[D-05]**: `id BIGINT GENERATED ALWAYS AS IDENTITY`; fechas `DATE`; instantes `TIMESTAMPTZ`; importes `NUMERIC(15,2)`; valores 0 km `NUMERIC(15,0)`, sumas `NUMERIC(15,2)`; factores `NUMERIC(4,2)`; tasas como fracción `NUMERIC(6,4)` (0,10 % = 0,0010); estados y tipos `VARCHAR` con `CHECK`, en inglés como en Relev. #20 y #23. Nombres de tablas y columnas en español, sin tildes.

### 3.1 Datos precargados (no los modifica el sistema, Relev. #2)

| Tabla | Columnas | Restricciones |
|---|---|---|
| `productor` | id, nombre, email, password_hash, matricula | `email` único |
| `zona` | codigo PK (`ZONA_1`…`ZONA_7`), descripcion, factor | — |
| `ubicacion` | id, provincia, localidad, zona_codigo FK | (provincia, localidad) único |
| `cliente` | id, tipo_documento, numero_documento, nombre, apellido, razon_social, fecha_nacimiento, email, telefono, domicilio, codigo_postal, ubicacion_id FK | (tipo_documento, numero_documento) único; `tipo_documento IN ('DNI','CUIT')`; DNI ⇒ nombre, apellido y fecha_nacimiento obligatorios; CUIT ⇒ razon_social obligatoria |
| `marca` | id, tipo_vehiculo, nombre | `tipo_vehiculo IN ('AUTO','MOTO','CAMIONETA','CAMION')`; (tipo, nombre) único |
| `modelo` | id, marca_id FK, nombre, disponible_desde | (marca_id, nombre) único |
| `version` | id, modelo_id FK, nombre (`Base`/`Full`), valor_0km | (modelo_id, nombre) único; Full = Base × 1,15, **guardado ya calculado** |
| `tipo_uso` | codigo PK, nombre, factor | — |
| `uso_permitido` | tipo_vehiculo, tipo_uso_codigo FK | PK compuesta; contenido: Relev. 3.1 |
| `plan` | codigo PK (`RC`, `TERCEROS_COMPLETO`, `TODO_RIESGO`), nombre, descripcion, tasa_mensual | — |
| `tramo_antiguedad` | id, desde, hasta (nulo = sin tope), factor | Tramos sin huecos ni solapes: Manual 7.5 |
| `tramo_edad` | id, desde, hasta (nulo = sin tope), factor | Manual 7.6. La empresa no tiene tramo: factor fijo 1,00 |
| `parametro` | clave PK, valor | `IMPUESTO_PCT=0.21`, `VIGENCIA_COTIZACION_DIAS=15`, `INICIO_MAX_DIAS=30`, `EDAD_MINIMA=18`, `SESION_HORAS=8`, `ANIO_MINIMO=2010`, `DEPRECIACION_ANUAL=0.05`, `PISO_VALUACION=0.30`, `SUMA_MIN_PCT=0.80`, `SUMA_MAX_PCT=1.20`, `PAGINA_TAMANIO_DEFECTO=20`, `PAGINA_TAMANIO_MAX=100` |

Contenido de cada tabla: Relev. 3 y 4 (7 zonas, 7 usos, 3 planes, 10 ubicaciones, 6 clientes, 2 productores, 24 modelos, 48 versiones). Códigos de uso **[D-05]**: `PARTICULAR`, `COMERCIAL`, `TAXI_REMIS`, `TRANSPORTE_CARGA`, `TRANSPORTE_PASAJEROS`, `AGRICOLA`, `DELIVERY`.

**[D-21]** Los valores de negocio que aparecen en el manual como constantes (21 %, 15 días, 30 días, 18 años, 2010, 5 %, 30 %, 80 %, 120 %) viven en `parametro`, no en el código. Cambiar uno es una migración, no un despliegue de código. La cotización guardada conserva lo usado (Q2).

### 3.2 Datos que crea el sistema

```sql
CREATE TABLE cotizacion (
  id                    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  numero                VARCHAR(15)   NOT NULL UNIQUE,            -- COT-AAAA-NNNNNN (Q7)
  productor_id          BIGINT        NOT NULL REFERENCES productor(id),   -- Q6
  cliente_id            BIGINT        NOT NULL REFERENCES cliente(id),
  version_id            BIGINT        NOT NULL REFERENCES version(id),
  anio_fabricacion      INT           NOT NULL,
  tipo_uso_codigo       VARCHAR(30)   NOT NULL REFERENCES tipo_uso(codigo),
  patente               CHAR(6)       NOT NULL CHECK (patente ~ '^[A-Z]{3}[0-9]{3}$'),  -- V6
  plan_codigo           VARCHAR(30)   NOT NULL REFERENCES plan(codigo),
  -- valores usados en el cálculo (Q2): si cambian las tarifas, esto no cambia
  valor_0km             NUMERIC(15,0) NOT NULL,
  antiguedad            INT           NOT NULL,
  edad_cliente          INT,                                       -- nulo para empresas
  suma_sugerida         NUMERIC(15,2) NOT NULL,
  suma_minima           NUMERIC(15,2) NOT NULL,
  suma_maxima           NUMERIC(15,2) NOT NULL,
  suma_asegurada        NUMERIC(15,2) NOT NULL,
  tasa_plan             NUMERIC(6,4)  NOT NULL,
  factor_geografico     NUMERIC(4,2)  NOT NULL,
  factor_uso            NUMERIC(4,2)  NOT NULL,
  factor_antiguedad     NUMERIC(4,2)  NOT NULL,
  factor_edad           NUMERIC(4,2)  NOT NULL,
  porcentaje_impuesto   NUMERIC(4,2)  NOT NULL,
  prima_mensual         NUMERIC(15,2) NOT NULL,
  impuestos             NUMERIC(15,2) NOT NULL,
  total_mensual         NUMERIC(15,2) NOT NULL,
  estado                VARCHAR(10)   NOT NULL CHECK (estado IN ('CALCULATED','EMITTED','EXPIRED')),
  creada_en             TIMESTAMPTZ   NOT NULL,
  vence_el              DATE          NOT NULL,                    -- creada_en (día) + 15 (Q3, #36)
  CHECK (suma_asegurada BETWEEN suma_minima AND suma_maxima),      -- S5
  CHECK (anio_fabricacion >= 2010)                                  -- V3 (tope superior: aplicación)
);

CREATE TABLE poliza (
  id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  numero         VARCHAR(15) NOT NULL UNIQUE,                       -- POL-AAAA-NNNNNN (E9)
  cotizacion_id  BIGINT      NOT NULL UNIQUE REFERENCES cotizacion(id),   -- E2
  fecha_inicio   DATE        NOT NULL,
  fecha_fin      DATE        NOT NULL,
  estado         VARCHAR(10) NOT NULL CHECK (estado IN ('ACTIVE','EXPIRED')),
  emitida_en     TIMESTAMPTZ NOT NULL,
  CHECK (fecha_fin > fecha_inicio)
);

CREATE TABLE secuencia (
  tipo          VARCHAR(3) NOT NULL CHECK (tipo IN ('COT','POL')),
  anio          INT        NOT NULL,
  ultimo_valor  INT        NOT NULL,
  PRIMARY KEY (tipo, anio)
);

CREATE INDEX ix_cotizacion_productor ON cotizacion (productor_id, creada_en DESC);   -- [D-07]
```

- La cotización es **inmutable** (Q4): solo cambia `estado`. La aplicación no ofrece ninguna operación que actualice otros campos.
- **[D-06]** La póliza **no copia** cliente, vehículo, plan ni importes: los lee de su cotización inmutable. Así se cumple E6 sin riesgo de divergencia.
- `anio_fabricacion` ≤ año actual lo valida la aplicación (el año cambia solo; no va en un `CHECK`).

### 3.3 Carga inicial **[D-08]**

Migraciones Flyway versionadas: `V1__esquema.sql`, `V2__catalogo.sql` (zonas, ubicaciones, usos, planes, tramos, marcas, modelos, versiones, parámetros), `V3__datos_demo.sql` (productores, clientes). Contenido exacto: Relev. 3 y 4. Las contraseñas de demo (Relev. 4.1) se guardan con hash **BCrypt**, nunca en claro. Los valores de las versiones Full se escriben ya multiplicados.

## 4. API

Base `/api`. JSON UTF-8. Salvo `POST /auth/login`, todo exige `Authorization: Bearer <token>` (sección 11). **[D-09]** Rutas, verbos y códigos HTTP los propone esta SPEC; los textos de mensaje son los del Manual 9.

### 4.1 Recursos

| Método y ruta | Qué hace | Éxito | Errores |
|---|---|---|---|
| `POST /auth/login` | Ingreso | 200 `{token, expiraEn, productor:{nombre}}` | 401 `LOGIN_INVALIDO` |
| `GET /clientes?tipoDocumento=&numero=` | Busca cliente (C1) | 200 cliente | 400 `DOCUMENTO_INVALIDO`, 404 `CLIENTE_NO_ENCONTRADO` |
| `GET /catalogo/marcas?tipo=&anio=` | Marcas del tipo con ≥ 1 modelo disponible ese año (V4) | 200 lista | 400 `PARAMETRO_INVALIDO` |
| `GET /catalogo/modelos?tipo=&anio=&marcaId=` | Modelos con `disponible_desde ≤ anio` | 200 lista | 400 |
| `GET /catalogo/versiones?modeloId=` | Versiones del modelo | 200 lista | 404 `MODELO_NO_ENCONTRADO` |
| `GET /catalogo/usos?tipo=` | Usos permitidos del tipo (V5) | 200 lista | 400 |
| `GET /catalogo/planes` | Planes con descripción | 200 lista | — |
| `GET /valuacion?versionId=&anio=` | Sugerido, mínimo, máximo (S1–S4) | 200 | 400, 404 `VERSION_NO_ENCONTRADA`, 422 `SIN_VALUACION` |
| `POST /cotizaciones/calcular` | Valida y calcula. **No guarda** | 200 desglose | 400, 404, 422 |
| `POST /cotizaciones` | Valida, recalcula y guarda (Q1, Q2) | 201 cotización | 400, 404, 422 |
| `GET /cotizaciones?page=&size=` | Listado **paginado** del productor, más reciente primero; estado real (Relev. #43) | 200 página | 400 `PARAMETRO_INVALIDO` |
| `GET /cotizaciones/{id}` | Detalle; aplica vencimiento | 200 | 404 `COTIZACION_NO_ENCONTRADA` |
| `POST /cotizaciones/{id}/poliza` | Emite póliza | 201 póliza | 400, 404, 409, 422 |
| `GET /polizas/{id}` | Detalle; aplica vencimiento | 200 | 404 `POLIZA_NO_ENCONTRADA` |

No existe listado de pólizas (Relev. #41), ni ruta que modifique clientes, catálogos o cotizaciones (C6, Q4). Cualquier otra ruta responde 404.

### 4.2 Contratos

**`POST /auth/login`**
```json
// pedido
{ "email": "ana.torres@aseguradora.test", "password": "Demo2026!" }
// respuesta 200
{ "token": "eyJ...", "expiraEn": "2026-11-30T20:00:00-03:00", "productor": { "nombre": "Ana Torres" } }
```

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
  "tipoVehiculo": "AUTO", "anioFabricacion": 2018, "versionId": 101,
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

### 4.3 Formato de error **[D-10]**

```json
{ "codigo": "SUMA_FUERA_DE_RANGO",
  "mensaje": "La suma asegurada debe estar entre $ 8.640.000 y $ 12.960.000",
  "campo": "sumaAsegurada" }
```
`campo` es el nombre del campo del pedido cuando el error es de un campo; si no, `null`. Los importes del mensaje se formatean con punto de miles. El texto es **siempre** el del Manual 9, sin reescribirlo.

## 5. Validaciones y errores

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

**Reglas sin mensaje propio en el manual** (V1, V3, V4, V5, P1, formato de fecha y parámetros de página): la interfaz no permite elegir esos casos, pero la API no confía en el cliente. Responden **400** con código `PARAMETRO_INVALIDO` y `campo` **[D-11]**, mensaje técnico corto, no mostrado al usuario final. Códigos de recurso inexistente del catálogo: `MODELO_NO_ENCONTRADO`, `VERSION_NO_ENCONTRADA`, 404.

**Orden de validación en `calcular` y `guardar` [D-12]** (se corta en el primer error):
1. Obligatorios (`CAMPO_OBLIGATORIO`) →
2. Formato de documento (C3, C4) →
3. Cliente existe (C1) →
4. Edad ≥ 18 si es persona (C5) →
5. Año 2010…año actual (V3), tipo (V1), versión existe y pertenece al tipo, y su modelo está disponible ese año (V4) →
6. Uso permitido para el tipo (V5) →
7. Patente (V6) →
8. Valuación disponible (S6) →
9. Plan existe (P1) →
10. Suma dentro del rango (S5).

**Documentos [D-13].** DNI: 7 u 8 dígitos (C3). CUIT: se aceptan 11 dígitos con o sin guiones; se normaliza a 11 dígitos; dígito verificador estándar: pesos `5,4,3,2,7,6,5,4,3,2` sobre los 10 primeros; `resto = suma mod 11`; `dv = 11 − resto`; si `dv = 11` ⇒ 0; si `dv = 10` ⇒ inválido; el dígito 11 debe ser igual a `dv`. Verificado con 30-71234567-1 y 30-70987654-2. DNI = persona, CUIT = empresa (C2).
**Patente:** `^[A-Za-z]{3}[0-9]{3}$`, se guarda en mayúsculas (V6).

## 6. Cálculos

Todo en `pricing`: funciones puras sobre `BigDecimal`, sin acceso a datos. Quien llama (el servicio de `cotizacion`) le pasa los datos ya leídos: tarifas, tramos y fecha de hoy.

### 6.1 Antigüedad y edad
- `antigüedad = añoActual − añoFabricación` (Manual 7.5; V2). Nunca negativa: el año de fabricación máximo es el actual.
- `edad` = años cumplidos al día de hoy (Manual 7.6; Relev. #31). Empresa: sin edad, factor 1,00.
- `factor` por tramo: el tramo con `desde ≤ valor ≤ hasta` (`hasta` nulo = sin tope). Si no hay tramo, error interno (los tramos cubren todo el dominio válido).

### 6.2 Valuación (S1–S4, Relev. #39)
```
sugerido = max( valor0km × (1 − 0,05 × antigüedad) , valor0km × 0,30 )
mínimo   = 0,80 × sugerido
máximo   = 1,20 × sugerido
```
**Sin redondeo a miles** (Relev. #39). Los tres importes se guardan y se informan con 2 decimales (`setScale(2, HALF_UP)`); con los datos actuales del catálogo siempre dan enteros. Si la versión no tiene `valor_0km` → `SIN_VALUACION` (S6).

### 6.3 Prima (Manual 7.1, Relev. #39)
```
base          = suma × tasa
subtotal      = base × f_geo × f_uso × f_antig × f_edad     // sin redondear en el medio
prima_mensual = round2( subtotal )
impuestos     = round2( prima_mensual × 0,21 )              // sobre la prima ya redondeada
total_mensual = prima_mensual + impuestos
```
`round2` = `setScale(2, HALF_UP)`. En el desglose se muestran los acumulados con 2 decimales sin que el redondeo cambie el siguiente paso.

### 6.4 Casos de prueba (valores esperados exactos)

Fecha de referencia salvo que se diga otra: **19/11/2026** (reloj fijo).

**Caso 1** — Manual 7.7, ejemplo 1. Lucía Fernández (DNI 30123456, 22 años, CABA); Volkswagen Gol Base 2018; Particular; Terceros completo.

| Paso | Esperado |
|---|---|
| Antigüedad / factor · edad / factor | 8 / 1,10 · 22 / 1,30 |
| Sugerido · mínimo · máximo | 10.800.000 · 8.640.000 · 12.960.000 |
| Base (× 0,25 %) | 27.000,00 |
| × geo 1,20 → × uso 1,00 → × antig. 1,10 → × edad 1,30 | 32.400,00 → 32.400,00 → 35.640,00 → 46.332,00 |
| **Prima · impuestos · total** | **46.332,00 · 9.729,72 · 56.061,72** |

**Caso 2** — Manual 7.7, ejemplo 2. Transportes del Litoral S.A. (CUIT 30-71234567-1, Rosario); Iveco Tector Base 2014; Transporte de carga; RC; suma 50.000.000.

| Paso | Esperado |
|---|---|
| Antigüedad / factor · edad | 12 / 1,20 · empresa 1,00 |
| Sugerido · mínimo · máximo | 44.000.000 · 35.200.000 · 52.800.000 |
| Base (× 0,10 %) | 50.000,00 |
| × geo 1,10 → × uso 1,25 → × antig. 1,20 → × edad 1,00 | 55.000,00 → 68.750,00 → 82.500,00 → 82.500,00 |
| **Prima · impuestos · total** | **82.500,00 · 17.325,00 · 99.825,00** |

**Caso 3** (derivado, piso del 30 %) — Toyota Etios Base 2010, año 2026: antigüedad 16, `1 − 0,05×16 = 0,20 < 0,30` ⇒ sugerido **6.600.000**; mínimo **5.280.000**; máximo **7.920.000**.

**Caso 4** (derivado, año en curso) — antigüedad 0 ⇒ sugerido = valor 0 km; factor de antigüedad 1,00.

**Caso 5** (derivado, sin redondeo a miles) — Motomel Blitz 110 **Full** (valor 0 km 2.070.000), fabricada 2025 (antigüedad 1): sugerido `2.070.000 × 0,95 =` **1.966.500,00** (no se redondea a 1.967.000); mínimo `0,80 × 1.966.500 =` **1.573.200,00**; máximo `1,20 × 1.966.500 =` **2.359.800,00**.

**Caso 6** (derivado, redondeo de prima y persona mayor) — Jorge Pereyra (DNI 8765432, 7 dígitos, 72 años, Mendoza, ZONA_7); Honda Wave 110 Base 2022; Delivery; Todo riesgo; suma = sugerido 2.000.000 (rango 1.600.000 a 2.400.000).

| Paso | Esperado |
|---|---|
| Antigüedad / factor · edad / factor | 4 / 1,05 · 72 / 1,15 |
| Base (× 0,45 %) | 9.000,00 |
| × geo 0,95 → × uso 1,30 → × antig. 1,05 → × edad 1,15 | 8.550,00 → 11.115,00 → 11.670,75 → 13.421,3625 |
| **Prima** (redondeada) | **13.421,36** |
| Impuestos (13.421,36 × 21 %) | 2.818,49 (2.818,4856) |
| **Total** | **16.239,85** |

**Bordes de factores** (Manual 7.5, 7.6):

| Dato | Valor → factor |
|---|---|
| Edad | 17 → rechazo C5 · 18 → 1,30 · 24 → 1,30 · 25 → 1,15 · 29 → 1,15 · 30 → 1,00 · 59 → 1,00 · 60 → 1,05 · 69 → 1,05 · 70 → 1,15 |
| Antigüedad | 0 → 1,00 · 2 → 1,00 · 3 → 1,05 · 5 → 1,05 · 6 → 1,10 · 10 → 1,10 · 11 → 1,20 |
| Cumpleaños | cliente que cumple 18 **hoy** → acepta (Relev. #40); que los cumple **mañana** → rechaza |

## 7. Estados y vencimiento

Sin proceso automático (Relev. #33): el estado se resuelve al leer o emitir **[D-15]**.

```
CALCULATED ──emitir──► EMITTED          (nunca pasa a EXPIRED)
    └── hoy > vence_el ──► EXPIRED

ACTIVE ── hoy > fecha_fin ──► EXPIRED
```

- **Cotización** (Q3, Relev. #36): `vence_el = fecha(creada_en) + 15 días`. Vigente **hasta el fin de `vence_el`** inclusive; es `EXPIRED` si `hoy > vence_el`. Guardada el 01/12/2026 → `vence_el` 16/12/2026.
- **Póliza:** `EXPIRED` si `hoy > fecha_fin`.
- **Aplicación del vencimiento:** (a) `GET /cotizaciones/{id}` y `GET /polizas/{id}`: si corresponde, se persiste `EXPIRED` y se responde con ese estado. (b) emisión: ídem antes de evaluar E1/E3. (c) `GET /cotizaciones` (Relev. #37): antes de listar, `UPDATE cotizacion SET estado='EXPIRED' WHERE productor_id=? AND estado='CALCULATED' AND vence_el < hoy`, sobre **todas** las cotizaciones del productor (no solo la página pedida), en la misma transacción.
- Una póliza con inicio futuro es `ACTIVE` desde la emisión (Manual 8.2).
- `hoy` sale del `Clock` (D-02), no de la base.

## 8. Numeración **[D-16]**

Tabla `secuencia (tipo, anio)`. Al guardar o emitir, **dentro de la misma transacción**:

```sql
INSERT INTO secuencia (tipo, anio, ultimo_valor) VALUES (?, ?, 1)
ON CONFLICT (tipo, anio) DO UPDATE SET ultimo_valor = secuencia.ultimo_valor + 1
RETURNING ultimo_valor;
```
El bloqueo de fila que toma el `UPSERT` evita repetidos con usuarios simultáneos.

- Cotización: `COT-` + año de creación + `-` + correlativo de 6 dígitos con ceros. `COT-2026-000001` (Q7).
- Póliza: `POL-` + año de emisión + `-` + correlativo. `POL-2026-000001` (E9).
- El correlativo reinicia cada año porque la clave incluye el año (Relev. #29). El año sale del `Clock`.
- Si la transacción falla se revierte el incremento: no quedan huecos.

## 9. Emisión de póliza **[D-17]**

`POST /cotizaciones/{id}/poliza` es **un método transaccional** del módulo `poliza`:

1. Buscar la cotización por `id` **y** `productor_id` del token, con `SELECT … FOR UPDATE`. No existe o es ajena ⇒ 404 (Q5).
2. Aplicar vencimiento (sección 7).
3. `EMITTED` ⇒ 409 `COTIZACION_YA_EMITIDA` con el número de póliza existente (E1, E2).
4. `EXPIRED` ⇒ 409 `COTIZACION_VENCIDA` (E3).
5. `fechaInicio` presente y en `[hoy, hoy + 30]` ⇒ si no, 422 `FECHA_INICIO_INVALIDA` (E4).
6. Número POL (sección 8); `fecha_fin = fechaInicio.plusYears(1)` (E5; el 29/02 cae en 28/02, Relev. #38); estado `ACTIVE`; insertar póliza; cotización a `EMITTED` (E8, E7: sin aprobación).
7. Confirmar. Cualquier error revierte todo.

El bloqueo del paso 1 y `UNIQUE (poliza.cotizacion_id)` garantizan que un doble clic o dos pedidos simultáneos crean **una sola** póliza (E2); el segundo recibe 409.

## 10. Guardado de cotización

`POST /cotizaciones` en una transacción: validar (orden de la sección 5) → calcular con las tarifas **actuales** (Q1, D-04) → número COT → insertar con todos los valores usados (Q2), `estado = CALCULATED`, `creada_en = ahora`, `vence_el = hoy + 15`, `productor_id` del token (Q6) → 201. No se actualiza después (Q4).

## 11. Seguridad

- **[D-18] Token:** JWT firmado (HS256, clave por configuración) en `Authorization: Bearer`. Vence a las `SESION_HORAS` = 8 (Relev. #42). Al vencer o ser inválido ⇒ 401 `NO_AUTENTICADO` y la interfaz lleva a `/login`. Sin bloqueo por intentos fallidos.
- Contraseñas: BCrypt (3.3). Mismo mensaje ante usuario inexistente y clave incorrecta.
- **Autorización por propiedad (Q5, E10):** toda lectura de cotizaciones y pólizas filtra por el productor del token. El id de otro productor responde 404, igual que uno inexistente. Es la única regla de acceso (rol único, Relev. #26).
- Sin rutas de alta o edición de productores, clientes o catálogos (Relev. #2, #3).
- Ninguna respuesta incluye `password_hash`.
- CORS: solo el origen del frontend, por configuración. HTTPS en cualquier entorno que no sea local.
- **Nunca datos sensibles en los logs, en ningún nivel** (contraseñas, tokens, hashes, documento, email, teléfono, domicilio, fecha de nacimiento). Ver 13.

## 12. Frontend (Angular)

Rutas **[D-19]** (todas salvo `/login` exigen sesión):

| Ruta | Pantalla | Manual |
|---|---|---|
| `/login` | Ingreso | 5.1 |
| `/cotizaciones` | Mis cotizaciones (por defecto al ingresar) | 5.5 |
| `/cotizaciones/nueva` | Formulario de tres bloques | 5.2 |
| `/cotizaciones/:id` | Detalle; botón Emitir póliza | 5.3 |
| `/polizas/:id` | Detalle de póliza | 5.4 |

**Estructura:** `core/` (auth, interceptor HTTP, guard), `shared/` (formato de importes y fechas), `features/{login,cotizaciones,polizas}/`. Un servicio por recurso de la API.

**Comportamiento obligatorio** (Manual 5.2):
- **Bloque 1:** tipo de documento + número → `GET /clientes`. Si no existe: "Cliente no encontrado" y bloques 2 y 3 **deshabilitados**. Datos del cliente en solo lectura.
- **Bloque 2:** orden tipo → año → marca → modelo → versión → uso → patente. **Cambiar un campo vacía todos los que dependen de él.** Años de 2010 al año actual. Usos limitados al tipo. Cada lista sale de `/catalogo/*`.
- **Bloque 3:** plan con descripción. Al elegir la versión, `GET /valuacion` carga mínimo, máximo y la suma sugerida como valor inicial; la suma solo se acepta dentro del rango (validación en pantalla, que el servidor repite).
- **Cotizar** (habilitado con todo completo y válido) → `POST /cotizaciones/calcular` y muestra el desglose. **Cualquier cambio posterior borra el resultado.**
- **Guardar cotización** solo visible tras cotizar y mientras nada cambie → `POST /cotizaciones` → va al detalle con "Cotización [número] guardada".
- **Mis cotizaciones:** tabla con paginador (20 por página; el usuario puede cambiar el tamaño hasta 100); orden más reciente primero; al cambiar de página se vuelve a pedir `GET /cotizaciones?page=&size=`.
- **Detalle:** Emitir póliza habilitado solo con `CALCULATED`; abre diálogo con fecha de inicio (por defecto hoy; mínimo hoy, máximo hoy + 30) → emite → va al detalle de póliza con "Póliza [número] emitida correctamente". Deshabilitar el botón mientras el pedido está en curso (defensa extra de E2).
- Los mensajes de error se muestran **tal como llegan** de la API.
- **Nunca se calcula en el frontend** (Manual 7.1); solo se formatea. Moneda: ARS con punto de miles y coma decimal.

## 13. No funcionales **[D-22]**

- **Zona horaria:** `America/Argentina/Buenos_Aires` en la aplicación y en la base para las fechas de negocio; los instantes se guardan en `TIMESTAMPTZ`.
- **Configuración por variables de entorno** (URL y credenciales de la base, clave del token, origen CORS). Nada de secretos en el repositorio.
  - **Backend (Java):** archivos `.properties` de Spring (`application.properties`, `application-local.properties`, `application-test.properties`) que leen los valores de variables de entorno (`${NOMBRE}`).
  - **Frontend (Angular):** archivo `.env` leído en la compilación. Solo contiene valores **públicos** (por ejemplo la URL base de la API), porque todo lo que entra en el frontend queda visible para el usuario; nunca secretos. Se versiona un `.env.example` y el `.env` real está en `.gitignore`.
- **Perfiles:** `local` (datos de demo) y `test` (base PostgreSQL con Testcontainers).
- **Salud:** endpoint de estado del framework (`/actuator/health`), sin detalles internos ni datos sensibles.
- **Logs:** nunca se registran datos sensibles, en ningún nivel (INFO, DEBUG ni TRACE): contraseñas, tokens, hashes, documento, email, teléfono, domicilio, fecha de nacimiento. Se identifica por id interno y número de cotización o póliza. Prueba: `logsContainNoSensitiveData()`.
- **Rendimiento:** sin objetivos del cliente: no se especifican.

## 14. Pruebas y trazabilidad

**Capas [D-20]:** (a) unitarias de `pricing` y de las validaciones, sin Spring ni base; (b) de integración con PostgreSQL real (Testcontainers) para repositorios, numeración y emisión concurrente; (c) de API (MockMvc o RestAssured) para cada código de la sección 5; (d) de arquitectura (ArchUnit) para las dependencias de 2.1; (e) del frontend: lógica de dependencias entre campos y estado de botones. Se escribe primero la prueba de la regla (de la tabla) y después el código.

**Convención de nombre:** `comportamiento_Regla`, por ejemplo `rejectsExpiredQuote_E3()`. El sufijo es el código de la regla del manual, para encontrar la prueba desde la regla y la regla desde la prueba.

| Regla | Componente | Prueba |
|---|---|---|
| C1 solo cliente existente | `cliente` | `rejectsUnknownClient_C1()` |
| C2 DNI persona, CUIT empresa | `cliente` | `mapsDocumentTypeToClientKind_C2()` |
| C3 DNI 7 u 8 dígitos | `cliente` | `acceptsDniOf7And8Digits_C3()`, `rejectsDniWithWrongLength_C3()` |
| C4 CUIT con verificador | `cliente` | `acceptsValidCuitWithAndWithoutDashes_C4()`, `rejectsCuitWithBadCheckDigit_C4()` |
| C5 18 años o más | `cotizacion` | `rejectsUnderageClient_C5()`, `acceptsClientTurning18Today_C5()`, `rejectsClientTurning18Tomorrow_C5()` |
| C6 datos de cliente no modificables | API | `noEndpointModifiesClient_C6()` |
| C7 localidad → zona | `pricing` | `appliesGeoFactorByZone_C7()` |
| V1 cuatro tipos | `catalogo` | `rejectsUnknownVehicleType_V1()` |
| V2 año de fabricación | `pricing` | `usesManufactureYearForAge_V2()` |
| V3 2010 a año actual | `cotizacion` | `rejectsYearOutsideRange_V3()` |
| V4 cascada tipo/año/marca/modelo | `catalogo` | `filtersBrandsAndModelsByYear_V4()` (Polo 2018, Maverick 2022) |
| V5 uso permitido | `catalogo` | `rejectsUseNotAllowedForType_V5()` |
| V6 patente | `cotizacion` | `rejectsInvalidPlate_V6()`, `storesPlateUppercase_V6()` |
| V7 un vehículo | `cotizacion` | `quoteHasSingleVehicle_V7()` |
| S1–S2 sugerido y piso | `pricing` | `suggestedSumAppliesFloor_S2()` (caso 3), `currentYearVehicleHasNoDepreciation_S2()` (caso 4) |
| S3 mínimo y máximo | `pricing` | `computesMinAndMax_S3()` (casos 1 y 2) |
| S4 sin redondeo a miles | `pricing` | `keepsAmountsWithoutRoundingToThousands_S4()` (caso 5), `roundsOnlyTwoDecimals_S4()` |
| S5 suma en rango | `pricing` | `rejectsSumOutsideRange_S5()`, `acceptsSumAtBothLimits_S5()` |
| S6 sin valuación | `pricing` | `rejectsWhenNoValuation_S6()` |
| P1 un plan | `cotizacion` | `requiresExactlyOnePlan_P1()` |
| P2 planes para todos los tipos | `catalogo` | `allPlansAvailableForAllTypes_P2()` |
| P3 sin adicionales | `pricing` | `priceIgnoresDeductiblesAndAddons_P3()` |
| Q1 solo lo calculado con datos actuales | `cotizacion` | `savedQuoteEqualsRecomputedQuote_Q1()`, `ignoresAmountsSentByClient_Q1()` |
| Q2 guarda factores y tasas | `cotizacion` | `quoteKeepsPricesAfterTariffChange_Q2()` |
| Q3 vence a los 15 días | `cotizacion` | `validOnDay15_Q3()`, `expiredOnDay16_Q3()` (guardada 01/12 → válida 16/12, vencida 17/12) |
| Q4 no se modifica | `cotizacion` | `noEndpointModifiesSavedQuote_Q4()` |
| Q5 ajena → no encontrada | `cotizacion` | `hidesOtherProducersQuote_Q5()` |
| Q6 registra al productor | `cotizacion` | `storesCreatorProducer_Q6()` |
| Q7 numeración COT | `numeracion` | `generatesQuoteNumberAndResetsEachYear_Q7()` |
| E1 solo se emite Calculada | `poliza` | `rejectsEmittingNonCalculatedQuote_E1()` |
| E2 una póliza por cotización | `poliza` | `createsOnlyOnePolicyOnDoubleSubmit_E2()` (concurrente) |
| E3 no se emite vencida | `poliza` | `rejectsExpiredQuote_E3()` |
| E4 inicio entre hoy y +30 | `poliza` | `acceptsToday_E4()`, `acceptsToday30_E4()`, `rejectsYesterday_E4()`, `rejectsToday31_E4()` |
| E5 fin = inicio + 1 año | `poliza` | `endsOneYearAfterStart_E5()` (20/11/2026 → 20/11/2027), `leapDayEndsFeb28_E5()` (29/02/2028 → 28/02/2029), `sameDayNextYear_E5()` (28/02/2027 → 28/02/2028), `rejectsFeb29InNonLeapYear_E5()` |
| E6 conserva condiciones | `poliza` | `policyShowsQuoteConditions_E6()` |
| E7 sin aprobación | `poliza` | `emitsWithoutApproval_E7()` |
| E8 estados al emitir | `poliza` | `setsStatesOnEmission_E8()` |
| E9 numeración POL única | `numeracion` | `generatesUniquePolicyNumber_E9()` |
| E10 pólizas del productor | `poliza` | `hidesOtherProducersPolicy_E10()` |
| Manual 7.7 ejemplos 1 y 2 | `pricing` | `matchesManualExample1()`, `matchesManualExample2()` |
| Caso 6 (redondeo de prima) | `pricing` | `roundsPrimaAndTaxOnRoundedPrima_Case6()` |
| Manual 8.1 estados | `cotizacion` | `marksExpiredOnReadAfterDeadline()`, `emittedQuoteNeverExpires()`, `listShowsRealState_R37()` |
| Manual 5.5 listado paginado | `cotizacion` | `listIsPagedMostRecentFirst_5_5()` (20 por defecto), `rejectsSizeOver100_5_5()`, `rejectsNegativePage_5_5()`, `pagingDoesNotSkipExpiryUpdate_5_5()` |
| Manual 8.2 póliza vence | `poliza` | `policyExpiresAfterEndDate_8_2()` |
| Manual 5.1 sesión | `auth` | `tokenExpiresAfter8Hours_R42()`, `sameMessageForUnknownUserAndBadPassword()` |
| Seguridad | `auth` | `rejectsRequestsWithoutToken()` |
| Logs sin datos sensibles (13) | `common` | `logsContainNoSensitiveData()` |

**Definición de terminado** de cada regla: la prueba existe con el nombre de la tabla, pasa, y la regla está citada en el código que la implementa (`// C5`).

## 15. Decisiones técnicas

| ID | Decisión | Dónde |
|---|---|---|
| D-01 | Backend modular por paquetes y capas | 2.1 |
| D-02 | `Clock` inyectado, zona Buenos Aires | 2.2 |
| D-03 | `BigDecimal`, `HALF_UP` | 2.2 |
| D-04 | El servidor recalcula; no confía en importes del cliente | 2.2 |
| D-05 | Convenciones de columnas, estados y códigos | 3 |
| D-06 | La póliza no copia datos de la cotización | 3.2 |
| D-07 | Índice por productor y fecha | 3.2 |
| D-08 | Migraciones Flyway; hashes BCrypt | 3.3 |
| D-09 | Rutas, verbos y códigos HTTP | 4 |
| D-10 | Formato de error `{codigo, mensaje, campo}` | 4.3 |
| D-11 | `NO_AUTENTICADO` y `PARAMETRO_INVALIDO` para casos sin mensaje en el manual | 5 |
| D-12 | Orden de validación | 5 |
| D-13 | Algoritmo CUIT; DNI; patente | 5 |
| D-15 | Vencimiento al leer, emitir y listar, persistido | 7 |
| D-16 | Secuencia por tipo y año con `UPSERT` | 8 |
| D-17 | Emisión transaccional con bloqueo y restricción única | 9 |
| D-18 | JWT de 8 horas | 11 |
| D-19 | Rutas del frontend | 12 |
| D-20 | Capas de prueba | 14 |
| D-21 | Constantes de negocio en la tabla `parametro` | 3.1 |
| D-22 | No funcionales: zona horaria, variables de entorno (config de Spring y `.env` de Angular), perfiles `local` y `test`, endpoint de salud, sin datos sensibles en logs | 13 |
| D-23 | Parámetros y forma de la respuesta paginada de "Mis cotizaciones" | 4.2 |

(D-14 pasó a ser decisión de negocio: Relev. #39, que ya no redondea a miles.)

**Decisiones de negocio ◆ a confirmar con el cliente:** Relev. #36 a #43. Si cambian, se actualiza el relevamiento, después el manual y esta SPEC (secciones 4, 6.2, 6.3, 7, 8, 9, 11, 12).

## 16. Fuera de alcance

Pagos, PDF, emails, anulación, endosos y renovación, alta/edición de productores, clientes y catálogos, comparación de planes, coberturas adicionales y franquicias, roles distintos de productor (Relev. 5), listado de pólizas (#41), paginación de catálogos (#43), bloqueo por intentos fallidos (#42), patentes con formato Mercosur o de moto (Relev. 6).
