# Cotizador de seguros de vehículos — Seguros Argentinos S.A.

Proyecto trabajado con SDD (Spec-Driven Development): la SPEC es la fuente de verdad; primero se actualiza ella y después el código.

@AGENTS.md

## Mapa

| Qué | Dónde |
|---|---|
| Decisiones del negocio | `.sdd/relevamiento/relevamiento.md` |
| Qué hace el sistema (reglas C1…E10) | `.sdd/manual-funcional/manual-funcional.md` |
| Historias de usuario HU-01…HU-19 | `.sdd/historias/` |
| Cómo se construye y cuándo está bien | `.sdd/spec/README.md` (índice) |
| Casos de aceptación (CA-xxx-nn) | `.sdd/spec/criterios-de-aceptacion.md` |
| Qué se decidió y qué cambió | `.sdd/decisiones.md`, `.sdd/changelog.md` |
| Preguntas abiertas | `.sdd/pendientes.md` |
| Método y plantillas reutilizables | `.sdd/marco/` |

## Stack y comandos

Angular 20 (`frontend/`) · Java 21 (sirve cualquier JDK del 21 al 25) + Spring Boot 4 con Maven (`backend/`) · PostgreSQL 16 con Docker. El código aún no existe. Backend en el puerto 8080, frontend en el 4200.

- Backend: `./mvnw test` · `./mvnw compile` (desde `backend/`)
- Frontend: `ng test` · `ng build` · `ng serve` (desde `frontend/`)
- Todos los tests: `python .claude/scripts/correr_todos_los_tests.py`

## Flujo

Relevamiento → manual funcional → historias → SPEC → código y tests. Un cambio de negocio entra primero por el relevamiento.

La construcción es **por etapas** (`.sdd/spec/etapas.md`): `/implementar-etapa <n>` y, al final, `/implementar-etapa cierre` (prueba exploratoria). Una etapa por sesión; `/clear` entre etapas. Una etapa termina cuando pasan todos sus criterios como tests, la app arranca de verdad y el revisor no marca desvíos. Skills: `cotizador-spec`, `angular-developer`, `verificar-entorno`.

## Cómo se trabaja

- **El usuario decide.** Se pregunta antes de elegir; no se inventa (va a `.sdd/pendientes.md`). Si la SPEC y el manual se contradicen o falta información: detenerse y preguntar.
- **Git lo maneja el usuario**: Claude no hace commit ni push. Un commit por etapa, que hace el usuario con el mensaje `feat(stage-<n>): <nombre en inglés>` que Claude le propone en el informe.
- Nombres de tests en inglés (SPEC); textos de pantalla en español.
- Cuando algo sale mal, se corrige donde nació (ejecución, SPEC, regla); ver `.sdd/problemas.md`.
- Los detalles por carpeta están en `.claude/rules/` y se cargan solos al trabajar ahí.
- Lo que no puede fallar no es un pedido: son permisos y hooks en `.claude/settings.json`.
- Las pruebas salen de los criterios de aceptación; cada una lleva el código de su regla (`rejectsExpiredQuote_E3()`).
- Idioma de los documentos: español.

## Estado

Ver el último movimiento en `.sdd/changelog.md` y lo pendiente en `.sdd/pendientes.md`.
