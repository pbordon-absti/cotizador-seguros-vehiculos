# SPEC — Cotizador de seguros de vehículos

| | |
|---|---|
| Versión | 2.0 — 30/11/2026 · **para revisión** (estructura partida por responsabilidad) |
| Entradas | `../manual-funcional/manual-funcional.md` v1.2 (reglas C, V, S, P, Q, E) · `../relevamiento/relevamiento.md` v1.2 (decisiones #1 a #43) |
| Pendientes | Ninguno abierto (`../pendientes.md`). Las decisiones ◆ esperan confirmación del cliente |
| Siguiente paso | Historias de usuario y código |
| Skill | `../../.claude/skills/cotizador-spec/` (cómo implementar y verificar esta SPEC) |

La SPEC **no inventa reglas**: traduce a decisiones técnicas las que ya están en el manual. Todo lo que no sale del manual es una decisión técnica marcada **[D-xx]**.

## Archivos

| Archivo | Responde | Lo leen |
|---|---|---|
| `README.md` (este) | Índice, decisiones técnicas, fuera de alcance | Todos |
| `modelo-de-datos.md` | Qué tablas, columnas y restricciones existen | Backend |
| `datos-iniciales.md` | Qué datos trae el sistema al arrancar (con ids fijos) | Backend, pruebas |
| `api.md` | **El contrato HTTP único**: rutas, cuerpos, respuestas y errores | Backend y frontend |
| `backend.md` | Cómo se construye el servidor: módulos, validaciones, cálculos, estados, numeración, emisión, seguridad | Backend |
| `frontend.md` | Pantallas, rutas y comportamiento en Angular | Frontend |
| `criterios-de-aceptacion.md` | Casos con datos y fechas fijos y resultado exacto, cada uno con su regla y su test | Todos, QA |
| `etapas.md` | Etapas de construcción (propuesta), commit por etapa y escenarios E2E del cierre | Todos |

## Cómo leer

- **C1…E10** = regla del manual funcional. **Relev. #n** = decisión del relevamiento. **CA-xxx-nn** = criterio de aceptación. **[D-xx]** = decisión técnica.
- Los valores de negocio (tasas, factores, catálogo, mensajes) viven en el manual y el relevamiento y no se copian en prosa: se citan. El único lugar donde se escriben como datos es `datos-iniciales.md`.
- **debe** = obligatorio y tiene un criterio que lo prueba.

## Orden recomendado de lectura y de construcción

1. `modelo-de-datos.md` + `datos-iniciales.md` → migraciones.
2. `backend.md` §4 (cálculos) + `criterios-de-aceptacion.md` §4 y §5 → `pricing` con sus tests.
3. `api.md` + `backend.md` + `criterios-de-aceptacion.md` §2, §3, §6 a §10 → módulos y rutas.
4. `frontend.md` + `criterios-de-aceptacion.md` §11 → pantallas.

## Decisiones técnicas

Todas aprobadas por el usuario (DEC-016, DEC-021, DEC-023, DEC-024).

| ID | Decisión | Dónde |
|---|---|---|
| D-01 | Backend modular por paquetes y capas | `backend.md` 2.1 |
| D-02 | `Clock` inyectado, zona Buenos Aires | `backend.md` 2.2 |
| D-03 | `BigDecimal`, `HALF_UP` | `backend.md` 2.2 |
| D-04 | El servidor recalcula; no confía en importes del cliente | `backend.md` 2.2 |
| D-05 | Convenciones de columnas, estados y códigos | `modelo-de-datos.md` 1 |
| D-06 | La póliza no copia datos de la cotización | `modelo-de-datos.md` 2 |
| D-07 | Índice por productor y fecha | `modelo-de-datos.md` 2 |
| D-08 | Migraciones Flyway; hashes BCrypt | `modelo-de-datos.md` 3 |
| D-09 | Rutas, verbos y códigos HTTP | `api.md` 1 |
| D-10 | Formato de error `{codigo, mensaje, campo}` | `api.md` 3 |
| D-11 | `NO_AUTENTICADO` y `PARAMETRO_INVALIDO` | `api.md` 4 |
| D-12 | Orden de validación | `backend.md` 3 |
| D-13 | Algoritmo CUIT estándar; DNI; patente | `backend.md` 3 |
| D-15 | Vencimiento al leer, emitir y listar, persistido | `backend.md` 5 |
| D-16 | Secuencia por tipo y año con `UPSERT` | `backend.md` 6 |
| D-17 | Emisión transaccional con bloqueo y restricción única | `backend.md` 8 |
| D-18 | JWT de 8 horas | `backend.md` 9 |
| D-19 | Rutas del frontend | `frontend.md` 1 |
| D-20 | Capas de prueba | `backend.md` 11 |
| D-21 | Constantes de negocio en la tabla `parametro` | `modelo-de-datos.md` 1, `datos-iniciales.md` 6 |
| D-22 | No funcionales: zona horaria, variables de entorno (`.properties` y `.env`), perfiles, salud, logs sin datos sensibles | `backend.md` 10 |
| D-23 | Paginación de "Mis cotizaciones": `page`, `size`, máximo 100 → 400 | `api.md` 2 |
| D-24 | Dependencias entre campos del Bloque 2 (qué se vacía al cambiar cada uno) | `frontend.md` 2 |
| D-25 | Identificadores fijos en los datos iniciales | `datos-iniciales.md` |
| D-26 | Datos de contacto ficticios de los clientes | `datos-iniciales.md` 8 |

(D-14 pasó a ser decisión de negocio: Relev. #39, sin redondeo a miles.)

**Decisiones de negocio ◆ a confirmar con el cliente:** Relev. #36 a #43. Si cambian, se actualiza el relevamiento, después el manual y después los archivos de esta SPEC que las citan.

## Fuera de alcance

Pagos, emails, anulación, endosos y renovación, alta/edición de productores, clientes y catálogos, cotizar más de un plan a la vez, coberturas adicionales y franquicias, roles distintos de productor (Relev. 5), listado de pólizas (#41), paginación de catálogos (#43), bloqueo por intentos fallidos (#42), patentes con formato Mercosur o de moto (Relev. 6).
