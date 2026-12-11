# Etapas de construcción

**Estado:** Vigente (DEC-034, aprobada el 07/12/2026). El agrupamiento es una propuesta de Claude basada en las dependencias entre historias; no es un orden pedido por el cliente. Si el cliente define otro, este archivo se reemplaza.

El sistema se construye **etapa por etapa**, con `/implementar-etapa <n>` (una etapa por sesión; `/clear` entre etapas). Una etapa está terminada cuando **pasan todos sus criterios como tests**, la app arranca de verdad y el revisor no encuentra desvíos. Cada etapa termina en un commit `feat(stage-<n>): <nombre en inglés>` que hace el usuario (Claude propone el mensaje, no commitea).

| Etapa | Nombre del commit | Historias | Criterios (`criterios-de-aceptacion.md`) |
|---|---|---|---|
| 1 | `project-setup` | — (esqueleto) | Ver "Etapa 1" abajo |
| 2 | `initial-data` | HU-11 | CA-DAT-01…07 |
| 3 | `login-and-security` | HU-01, HU-12, HU-13 | los que citan esas historias (CA-AUT, CA-SEG, CA-FE de ingreso) |
| 4 | `customers` | HU-02, HU-15 | los que citan esas historias (CA-CLI, CA-FE del bloque Cliente) |
| 5 | `vehicle-catalog-and-plans` | HU-03, HU-16 | los que citan esas historias (CA-CAT, CA-FE del bloque Vehículo) |
| 6 | `valuation` | HU-04 | los que cita HU-04 |
| 7 | `price-calculation` | HU-05 | los que cita HU-05 (CA-PRE, CA-VAL) |
| 8 | `quotes` | HU-06, HU-07, HU-08, HU-14, HU-17 | los que citan esas historias (CA-COT, CA-FE) |
| 9 | `policies` | HU-09, HU-10, HU-18, HU-19 | los que citan esas historias (CA-EMI, CA-POL, CA-FE) |
| 10 | `plan-comparison` | HU-20, HU-21 | los que citan esas historias (CA-CAT-17 y 18, CA-PRE-14 a 18, CA-FE-29 a 33) |
| 11 | `pdf-documents` | HU-22, HU-23 | los que citan esas historias (CA-PDF, CA-FE-34 a 36) |
| 12 | `logout` | HU-24 | CA-AUT-08 a 10, CA-FE-44 a 47 (UX8) |
| Cierre | — | — | Escenarios E2E-01…06 (abajo) |

Cada historia cita sus criterios por código; esa lista es la fuente (no se copia acá). Las 24 historias quedan asignadas una sola vez.

## Etapa 1 — Proyecto base (sin historias)

Crea `backend/` (Spring Boot 4, Java 21, Maven con wrapper) y `frontend/` (Angular 20, con `npx @angular/cli@20`), `docker-compose.yml` con PostgreSQL 16, `.env.example`, perfiles `local` y `test`, Flyway, `/actuator/health`. Al final de la etapa el usuario crea el `.env` real a mano.

Criterios de la etapa (no son CA de negocio; se verifican en el arranque real):
- E1-1: `./mvnw test` pasa (puede haber un test de arranque del contexto).
- E1-2: `docker compose up -d` deja PostgreSQL disponible.
- E1-3: el backend arranca y `/actuator/health` responde 200 con `UP`.
- E1-4: `ng build` termina sin errores y `ng test` pasa.

## Cierre — Prueba exploratoria

No implementa nada. El agente `qa-e2e` deja la base limpia, levanta todo (backend 8080, frontend 4200), usa la app en un navegador real con Playwright, saca capturas de cada escenario y deja la app corriendo con las URLs. Los datos salen de `datos-iniciales.md`.

| Escenario | Qué recorre |
|---|---|
| E2E-01 | Ingresar con un usuario válido y ver "Mis cotizaciones" |
| E2E-02 | Ingresar con credenciales inválidas y ver el mensaje de error |
| E2E-03 | Nueva cotización con un cliente existente: completar los tres bloques y ver el precio |
| E2E-04 | Guardar la cotización y encontrarla en "Mis cotizaciones" |
| E2E-05 | Ver el detalle de la cotización y emitir la póliza |
| E2E-06 | Ver el detalle de la póliza emitida |

Los pasos finos de cada escenario (datos exactos, mensajes esperados) los toma el agente de los criterios `CA-FE` y de `datos-iniciales.md`; si falta un dato, lo pregunta al usuario en lugar de inventarlo.
