# Backend — Cotizador de seguros de vehículos

Parte de la SPEC (índice en `README.md`). Cómo se construye el servidor: stack, módulos, validaciones, cálculos, estados, numeración, emisión, seguridad y pruebas. Contrato HTTP en `api.md`; tablas en `modelo-de-datos.md`; casos de prueba en `criterios-de-aceptacion.md`.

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

## 3. Validaciones

Los códigos de error, el HTTP y el mensaje de cada regla están en `api.md` (sección 4).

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

**Orden de validación en `comparar` [D-25]:** el de `calcular` (D-12) **sin el paso 9** (plan): cada plan existe por construcción. El resto de los pasos y de los mensajes es el mismo, y la suma se valida una sola vez.

**Documentos [D-13].** DNI: 7 u 8 dígitos (C3). CUIT: se aceptan 11 dígitos con o sin guiones; se normaliza a 11 dígitos; dígito verificador estándar: pesos `5,4,3,2,7,6,5,4,3,2` sobre los 10 primeros; `resto = suma mod 11`; `dv = 11 − resto`; si `dv = 11` ⇒ 0; si `dv = 10` ⇒ inválido; el dígito 11 debe ser igual a `dv`. Verificado con 30-71234567-1 y 30-70987654-2. DNI = persona, CUIT = empresa (C2).
**Patente:** `^[A-Za-z]{3}[0-9]{3}$`, se guarda en mayúsculas (V6).

## 3.1 Comparar planes y PDF

- **Comparar [D-25].** `POST /cotizaciones/comparar` lee los datos una sola vez, valida con D-25 y calcula los tres planes con las funciones de `pricing` ya existentes (no hay una fórmula nueva). No escribe en la base.
- **Coberturas [D-26].** El catálogo de planes devuelve, por plan, las 7 coberturas con `incluida`; la matriz está en las tablas `cobertura` y `plan_cobertura` (`modelo-de-datos.md`), no en el código.
- **PDF [D-27].** Paquete `documento`: genera el PDF a partir del detalle ya leído (el mismo que devuelven `GET /cotizaciones/{id}` y `GET /polizas/{id}`, con vencimiento aplicado); no accede a datos. Librería: OpenPDF. Contenido: encabezado con el nombre de la empresa (solo texto), título (Cotización o Póliza) con su número y estado, los datos de la pantalla de detalle (5.3 o 5.4) y el desglose con importes en formato argentino. Descargar no cambia nada por sí mismo (PD4): hereda el vencimiento del detalle, que es el único cambio posible (el pase de la cotización a `EXPIRED`, E3), por eso no es `readOnly`. Acceso: mismas reglas que el detalle (404 si es ajeno o no existe).

## 4. Cálculos

Todo en `pricing`: funciones puras sobre `BigDecimal`, sin acceso a datos. Quien llama (el servicio de `cotizacion`) le pasa los datos ya leídos: tarifas, tramos y fecha de hoy.

### 4.1 Antigüedad y edad
- `antigüedad = añoActual − añoFabricación` (Manual 7.5; V2). Nunca negativa: el año de fabricación máximo es el actual.
- `edad` = años cumplidos al día de hoy (Manual 7.6; Relev. #31). Empresa: sin edad, factor 1,00.
- `factor` por tramo: el tramo con `desde ≤ valor ≤ hasta` (`hasta` nulo = sin tope). Si no hay tramo, error interno (los tramos cubren todo el dominio válido).

### 4.2 Valuación (S1–S4, Relev. #39)
```
sugerido = max( valor0km × (1 − 0,05 × antigüedad) , valor0km × 0,30 )
mínimo   = 0,80 × sugerido
máximo   = 1,20 × sugerido
```
**Sin redondeo a miles** (Relev. #39). Los tres importes se guardan y se informan con 2 decimales (`setScale(2, HALF_UP)`); con los datos actuales del catálogo siempre dan enteros. Si la versión no tiene `valor_0km` → `SIN_VALUACION` (S6).

### 4.3 Prima (Manual 7.1, Relev. #39)
```
base          = suma × tasa
subtotal      = base × f_geo × f_uso × f_antig × f_edad     // sin redondear en el medio
prima_mensual = round2( subtotal )
impuestos     = round2( prima_mensual × 0,21 )              // sobre la prima ya redondeada
total_mensual = prima_mensual + impuestos
```
`round2` = `setScale(2, HALF_UP)`. En el desglose se muestran los acumulados con 2 decimales sin que el redondeo cambie el siguiente paso.

### 4.4 Casos de prueba

Los casos de cálculo con valores exactos (ejemplos 1 y 2 del manual y los derivados) están en `criterios-de-aceptacion.md`, sección 5 (CA-PRE) y sección 4 (CA-VAL). Son los primeros tests que se escriben.

## 5. Estados y vencimiento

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

## 6. Numeración **[D-16]**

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

## 7. Guardado de cotización

`POST /cotizaciones` en una transacción: validar (orden de la sección 3) → calcular con las tarifas **actuales** (Q1, D-04) → número COT → insertar con todos los valores usados (Q2), `estado = CALCULATED`, `creada_en = ahora`, `vence_el = hoy + 15`, `productor_id` del token (Q6) → 201. No se actualiza después (Q4).

## 8. Emisión de póliza **[D-17]**

`POST /cotizaciones/{id}/poliza` es **un método transaccional** del módulo `poliza`:

1. Buscar la cotización por `id` **y** `productor_id` del token, con `SELECT … FOR UPDATE`. No existe o es ajena ⇒ 404 (Q5).
2. Aplicar vencimiento (sección 5).
3. `EMITTED` ⇒ 409 `COTIZACION_YA_EMITIDA` con el número de póliza existente (E1, E2).
4. `EXPIRED` ⇒ 409 `COTIZACION_VENCIDA` (E3).
5. `fechaInicio` presente y en `[hoy, hoy + 30]` ⇒ si no, 422 `FECHA_INICIO_INVALIDA` (E4).
6. Número POL (sección 6); `fecha_fin = fechaInicio.plusYears(1)` (E5; el 29/02 cae en 28/02, Relev. #38); estado `ACTIVE`; insertar póliza; cotización a `EMITTED` (E8, E7: sin aprobación).
7. Confirmar. Cualquier error revierte todo.

El bloqueo del paso 1 y `UNIQUE (poliza.cotizacion_id)` garantizan que un doble clic o dos pedidos simultáneos crean **una sola** póliza (E2); el segundo recibe 409.

## 9. Seguridad

- **[D-18] Token:** JWT firmado (HS256, clave por configuración) en `Authorization: Bearer`. Vence a las `SESION_HORAS` = 8 (Relev. #42). Al vencer o ser inválido ⇒ 401 `NO_AUTENTICADO` y la interfaz lleva a `/login`. Sin bloqueo por intentos fallidos.
- **Cierre de sesión (UX8, DEC-091):** cada token lleva un identificador único (`jti`). `POST /auth/logout` guarda ese `jti` en la tabla `sesion_revocada`; el validador del token rechaza (401 `NO_AUTENTICADO`) todo `jti` revocado. Al revocar se borran las filas ya vencidas. Un token sin `jti` (emitido antes de este cambio) no se puede revocar: vale hasta que vence.
- Contraseñas: BCrypt (`modelo-de-datos.md`, sección 3). Mismo mensaje ante usuario inexistente y clave incorrecta.
- **Autorización por propiedad (Q5, E10):** toda lectura de cotizaciones y pólizas filtra por el productor del token. El id de otro productor responde 404, igual que uno inexistente. Es la única regla de acceso (rol único, Relev. #26).
- Sin rutas de alta o edición de productores, clientes o catálogos (Relev. #2, #3).
- Ninguna respuesta incluye `password_hash`.
- CORS: solo el origen del frontend, por configuración. HTTPS en cualquier entorno que no sea local.
- **Nunca datos sensibles en los logs, en ningún nivel** (contraseñas, tokens, hashes, documento, email, teléfono, domicilio, fecha de nacimiento). Ver sección 10.

## 10. No funcionales **[D-22]**

- **Zona horaria:** `America/Argentina/Buenos_Aires` en la aplicación y en la base para las fechas de negocio; los instantes se guardan en `TIMESTAMPTZ`.
- **Configuración por variables de entorno** (URL y credenciales de la base, clave del token, origen CORS). Nada de secretos en el repositorio.
  - **Backend (Java):** archivos `.properties` de Spring (`application.properties`, `application-local.properties`, `application-test.properties`) que leen los valores de variables de entorno (`${NOMBRE}`).
  - **Frontend (Angular):** archivo `.env` leído en la compilación. Solo contiene valores **públicos** (por ejemplo la URL base de la API), porque todo lo que entra en el frontend queda visible para el usuario; nunca secretos. Se versiona un `.env.example` y el `.env` real está en `.gitignore`.
- **Perfiles:** `local` (datos de demo) y `test` (base PostgreSQL con Testcontainers).
- **Salud:** endpoint de estado del framework (`/actuator/health`), sin detalles internos ni datos sensibles.
- **Logs:** nunca se registran datos sensibles, en ningún nivel (INFO, DEBUG ni TRACE): contraseñas, tokens, hashes, documento, email, teléfono, domicilio, fecha de nacimiento. Se identifica por id interno y número de cotización o póliza. Prueba: `logsContainNoSensitiveData()`.
- **Rendimiento:** sin objetivos del cliente: no se especifican.

## 11. Capas de prueba

**Capas [D-20]:** (a) unitarias de `pricing` y de las validaciones, sin Spring ni base; (b) de integración con PostgreSQL real (Testcontainers) para repositorios, numeración y emisión concurrente; (c) de API (MockMvc o RestAssured) para cada código de la sección 5; (d) de arquitectura (ArchUnit) para las dependencias de 2.1; (e) del frontend: lógica de dependencias entre campos y estado de botones. Cada criterio de `criterios-de-aceptacion.md` es **un** test automático; se escribe primero el test y después el código.

**Convención de nombre:** `comportamiento_Regla`, por ejemplo `rejectsExpiredQuote_E3()`. El sufijo es el código de la regla del manual; el nombre de cada test figura en la columna *Prueba* de `criterios-de-aceptacion.md`, y la sección 13 de ese archivo lleva de la regla a sus criterios.
