# Registro de decisiones — Cotizador de seguros de vehículos

Responde **qué se decidió, quién y por qué**. Complementa a `changelog.md` (que responde *qué cambió en los archivos*).

## Quién decide

**El usuario (responsable del proyecto) tiene control absoluto.** Claude no decide por su cuenta: propone, pregunta y espera respuesta. Ninguna decisión pasa a *Vigente* sin su aprobación expresa. Si algo no está definido, se pregunta; no se completa por criterio propio.

Las decisiones **de negocio** además pueden requerir confirmación del cliente (Seguros Argentinos S.A.): se marcan en la columna *Cliente*.

## Cómo se usa

1. Antes de cambiar algo que implique elegir entre alternativas: preguntar al usuario.
2. Con la respuesta, agregar una fila acá (código `DEC-nnn` correlativo; no se reutilizan ni se renumeran) y una entrada en `changelog.md`, **en la misma tarea**.
3. Una decisión cambiada no se borra: la anterior pasa a *Reemplazada por DEC-nnn* y se agrega la nueva.

| Estado | Significa |
|---|---|
| Vigente | Aprobada por el usuario |
| Propuesta | La planteó Claude; el usuario no la revisó todavía |
| Reemplazada | Ya no rige; ver la decisión que la reemplaza |

| Cliente | Significa |
|---|---|
| — | No requiere al cliente |
| Pendiente | El cliente tiene que confirmarla |
| Confirmada | El cliente la confirmó |

## Decisiones

| ID | Fecha | Decisión | Decidió | Estado | Cliente | Alcance / dónde |
|---|---|---|---|---|---|---|
| DEC-001 | hasta 29/11/2026 | Se trabaja con SDD en 5 etapas: relevamiento → manual funcional → historias → SPEC → código y tests; no se pasa a la siguiente sin validar la anterior | Usuario | Vigente | — | `marco/marco-de-trabajo.md`, `CLAUDE.md` |
| DEC-002 | hasta 29/11/2026 | No inventar: lo que no figura en las fuentes va a `pendientes.md` | Usuario | Vigente | — | `CLAUDE.md` |
| DEC-003 | hasta 29/11/2026 | Relevamiento y manual en lenguaje del negocio, sin tecnología (el relevamiento solo nombra la restricción del cliente) | Usuario | Vigente | — | `CLAUDE.md` |
| DEC-004 | hasta 29/11/2026 | Las historias de usuario siguen el formato ticket del usuario (Objetivo, Sistema involucrado, Mapeo de datos, Parámetros, Respuestas posibles, Consideraciones, Criterios de aceptación) | Usuario | Vigente | — | `marco/plantillas/03-historia.md` |
| DEC-005 | hasta 29/11/2026 | El marco de trabajo es reutilizable en otros proyectos y no menciona imágenes | Usuario | Vigente | — | `.sdd/marco/` |
| DEC-006 | hasta 29/11/2026 | Una sola lista de preguntas: `pendientes.md` (códigos PEN-xx) | Usuario | Vigente | — | `pendientes.md` |
| DEC-007 | 30/11/2026 | Se adopta el relevamiento y el manual funcional de referencia (repositorio de la clase) como documentos base; nuestros borradores se archivan | Usuario | Vigente | — | `relevamiento/`, `manual-funcional/`, `fuentes/borrador-propio/` |
| DEC-008 | 30/11/2026 | Cotización vigente hasta el final del día 15 desde que se guarda (día de guardado = día 0) | Usuario (aprobó la propuesta de Claude) | Vigente | Pendiente | Relevamiento #36; manual Q3; SPEC 7 |
| DEC-009 | 30/11/2026 | "Mis cotizaciones" muestra el estado real (vencidas incluidas) | Usuario (aprobó la propuesta de Claude) | Vigente | Pendiente | Relevamiento #37; manual 5.5; SPEC 7 |
| DEC-010 | 30/11/2026 | Fin de póliza: mismo día y mes del año siguiente; un inicio 29/02 termina el 28/02 si el año siguiente no es bisiesto (el sistema valida bisiesto) | Usuario (aprobó la propuesta de Claude; interpretación de "ok si valida bisiesto": ver nota) | Vigente | Pendiente | Relevamiento #38; manual E5; SPEC 9 |
| DEC-011 | 30/11/2026 | Redondeo a miles con criterio propuesto por Claude | Claude (propuesta) | Reemplazada por DEC-019 | — | — |
| DEC-012 | 30/11/2026 | Quien cumple 18 años el día de la cotización puede cotizar | Usuario (aprobó la propuesta de Claude) | Vigente | Pendiente | Relevamiento #40; manual C5 |
| DEC-013 | 30/11/2026 | No hay listado de pólizas; se consultan desde el detalle de la cotización ("por ahora": el usuario lo deja revisable) | Usuario (aprobó la propuesta de Claude) | Vigente | Pendiente | Relevamiento #41; manual 5.3 |
| DEC-014 | 30/11/2026 | Sesión de 8 horas; sin bloqueo por intentos fallidos | Usuario (aprobó la propuesta de Claude) | Vigente | Pendiente | Relevamiento #42; manual 5.1; SPEC 11 |
| DEC-015 | 30/11/2026 | Listado sin paginar; versiones Java 21, Spring Boot 3, Angular 17, PostgreSQL 16 | Claude (propuesta) | Reemplazada por DEC-020 | — | — |
| DEC-016 | 30/11/2026 | Decisiones técnicas D-01 a D-22 de la SPEC (D-22: zona horaria Argentina, variables de entorno con archivos `.properties` de Spring y `.env` de Angular, perfiles `local` y `test`, endpoint de salud, nunca datos sensibles en logs) (módulos, `BigDecimal`, `Clock`, rutas, errores, JWT, Flyway, parámetros en tabla, etc.) | Usuario (aprobó D-01 a D-22 una por una; D-13 "estándar"; D-22 con ajustes) | Vigente | — | `spec/spec.md` sección 15 |
| DEC-017 | 30/11/2026 | La SPEC se empaqueta como skill de proyecto `cotizador-spec`, que apunta a la carpeta `spec/` (una sola fuente) | Usuario | Vigente | — | `.claude/skills/cotizador-spec/` |
| DEC-018 | 30/11/2026 | Claude no decide solo: pregunta todo al usuario, que tiene control absoluto, y actualiza `decisiones.md` y `changelog.md` en cada cambio | Usuario | Vigente | — | `CLAUDE.md`, `AGENTS.md` |
| DEC-019 | 30/11/2026 | **No se redondea a miles.** Solo se redondea a 2 decimales (de 0,005 hacia arriba), al final de cada resultado; impuestos sobre la prima ya redondeada. Reemplaza el redondeo a miles del material de referencia | Usuario | Vigente | Pendiente | Relevamiento #39 y 3.4; manual S4, 7.1; SPEC 6.2, 6.4 (caso 5) |
| DEC-020 | 30/11/2026 | "Mis cotizaciones" se pagina siempre: 20 por defecto, máximo 100, más reciente primero; solo ese listado. Versiones: Java 21, Spring Boot 4, Angular 20, PostgreSQL 16 | Usuario | Vigente | Pendiente (paginación) | Relevamiento #43; manual 5.5; SPEC 1, 4, 12 |
| DEC-021 | 30/11/2026 | Detalle técnico de la paginación: parámetros `page` (desde 0) y `size`, respuesta `{contenido, page, size, totalElementos, totalPaginas}`, `size` > 100 → 400 | Usuario (aprobó la propuesta de Claude) | Vigente | — | SPEC 4.2 (D-23) |
| DEC-022 | 30/11/2026 | La SPEC se parte por responsabilidad en `spec/`: `README.md` (índice), `modelo-de-datos.md`, `datos-iniciales.md`, `api.md` (contrato único en Markdown), `backend.md`, `frontend.md` y `criterios-de-aceptacion.md`. Los criterios de aceptación viven en la SPEC; las historias los referencian por código. Los datos iniciales se escriben como tablas Markdown en la SPEC | Usuario | Vigente | — | `.sdd/spec/`, plantilla `marco/plantillas/04-spec.md`, skill |
| DEC-023 | 30/11/2026 | Dependencias entre campos del Bloque 2 del formulario (qué se vacía al cambiar cada uno), derivadas de V4 y V5 (D-24) | Usuario (aprobó la propuesta de Claude) | Vigente | — | `spec/frontend.md` 2; CA-FE-07, CA-FE-08 |
| DEC-024 | 30/11/2026 | Datos iniciales: identificadores fijos para marcas, modelos y versiones (`versión = modelo × 10 + 1/2`) y datos de contacto ficticios de los 6 clientes, que el relevamiento menciona pero no da (D-25, D-26) | Usuario (aprobó la propuesta de Claude) | Vigente | — | `spec/datos-iniciales.md` |
| DEC-025 | 30/11/2026 | Se amplía la SPEC con 175 criterios de aceptación (casos felices, errores y bordes, datos y fechas fijos) y se agrega al marco la sección 9 sobre SPEC y criterios, basada en la recomendación que recibió el usuario | Usuario | Vigente | — | `spec/criterios-de-aceptacion.md`, `marco/marco-de-trabajo.md` |
| DEC-026 | 30/11/2026 | Las historias de usuario se escriben en `historias/`, **un archivo por historia**, en el formato ticket del usuario: 19 historias (12 de backend y 7 de frontend), con numeración de identificación y **sin orden de entrega ni etapas** (eso lo define el cliente) | Claude (propuesta); pedido del usuario: "hacé las historias aparte"; aprobada por el usuario el 03/12/2026 | Vigente | — | `historias/` |
| DEC-027 | 30/11/2026 | Cada historia referencia sus criterios de aceptación por código (fuente única en la SPEC). Se agregan a la SPEC los criterios CA-DAT-01 a 07 (datos iniciales) y CA-FE-26 y 27 (detalle de póliza y de cotización) que faltaban | Claude (propuesta); aprobada por el usuario el 03/12/2026 | Vigente | — | `spec/criterios-de-aceptacion.md` 11 y 12; `historias/` |
| DEC-028 | 30/11/2026 | La carpeta `.claude` (con la skill `cotizador-spec`) se ubica dentro de `marco_de_trabajo/`, junto a `.sdd/`, `CLAUDE.md` y `AGENTS.md` | Usuario | Vigente | — | `marco_de_trabajo/.claude/` |
| DEC-029 | 02/12/2026 | Configuración de Claude Code (tarea del profesor), elecciones del usuario: `CLAUDE.md` corto como mapa que importa `@AGENTS.md`; `.claude/settings.json` con permisos (deny: leer/editar `.env`; ask: git push, reset --hard, rm, instalar dependencias, editar relevamiento/manual/SPEC; allow: tests, build y lectura) y hooks (compilar Java al editar `.java`, typecheck Angular al editar `.ts`, recordar decisiones/changelog al terminar); reglas por carpeta (backend, frontend, base de datos, `.sdd`); un comando `/implementar-historia` por historia; 4 agentes (backend, frontend, tester, revisor con memoria de proyecto); de las skills de angular/skills se copia solo `angular-developer` (revisada); Maven con wrapper; código en `backend/` y `frontend/` dentro de `marco_de_trabajo`; sin git por ahora | Usuario | Vigente | — | `CLAUDE.md`, `.claude/` |
| DEC-030 | 02/12/2026 | Redacción concreta de las piezas de DEC-029 escrita por Claude: `.claude/hooks/verificar_codigo.py` y `recordar_registros.py` (el Stop compara fechas contra el changelog porque no hay git), `.claude/rules/*.md`, `.claude/commands/implementar-historia.md` (pide aprobar el plan y no hace commit) y `.claude/agents/*.md`. En frontend gana Angular 20 fijo sobre el "última versión" de la skill | Claude (propuesta); el usuario la leyó y la aprobó el 03/12/2026 | Vigente | — | `.claude/` |
| DEC-031 | 03/12/2026 | Ajustes por el feedback del profesor, aplicados por pedido del usuario: script `.claude/scripts/correr_todos_los_tests.py` (usado por el comando y el tester al terminar una historia); nuevo comando `/verificar-criterios` (solo informa); encargos compactos a subagentes por contexto acotado; la SPEC no la modifica ningún agente sin el usuario (ya protegida con `ask`); `.env.example` queda editable y versionado como plantilla (ya permitido en `settings.json`) | Usuario (pidió aplicar el feedback; el contenido concreto lo redactó Claude) | Vigente | — | `.claude/` |
| DEC-032 | 07/12/2026 | Skill `verificar-entorno` con script Python (solo biblioteca estándar) que comprueba versiones (Java 21, Node 20+, Spring Boot 4, Angular 20) y servicios (PostgreSQL, Docker, backend, frontend). Corre solo como hook `UserPromptSubmit` cuando el prompt empieza con `/implementar-historia` (informa, no bloquea) y también se puede correr a mano | Usuario | Vigente | — | `.claude/skills/verificar-entorno/`, `.claude/settings.json` |
| DEC-033 | 07/12/2026 | Se usa git: repositorio local con un commit inicial (documentación y configuración) y un commit por etapa, formato `feat(stage-<n>): <nombre en inglés>`; nunca `git push` sin pedido del usuario. Reemplaza el "sin git por ahora" de DEC-029. Se agregan `.gitignore` (excluye `.env*` salvo `.env.example`) y `.gitattributes` (`eol=lf`) | Usuario ("hacé lo que dijo el profe"; el profesor recomienda `git init` y commit inicial) | Vigente | — | `.gitignore`, `.gitattributes`, `CLAUDE.md` |
| DEC-034 | 07/12/2026 | La construcción pasa a ser por etapas: 9 etapas (proyecto base, datos iniciales, ingreso y seguridad, clientes, catálogo y planes, valuación, cálculo, cotizaciones, pólizas) y un cierre de prueba exploratoria con 6 escenarios E2E. Las 19 historias quedan asignadas a una etapa. Reemplaza lo dicho en DEC-026 sobre no definir etapas; el agrupamiento lo propuso Claude | Claude (propuesta, por pedido del usuario de seguir al profesor) | Propuesta | Pendiente (el cliente podría definir otro orden) | `spec/etapas.md` |
| DEC-035 | 07/12/2026 | Configuración de ejecución por etapas, según las capturas del profesor: comando `/implementar-etapa <n\|cierre>` (reemplaza a `/implementar-historia`) con pasos entender, plan confirmado, implementar, verificar (tests, arranque real con docker compose, curl, revisor; máximo 2 intentos), cerrar y informe; agente `qa-e2e` (Playwright MCP, modelo sonnet); `tester` pasa a modelo sonnet; `revisor-spec` suma Bash y trabaja desde la raíz; hook Stop que corre los tests (máximo 2 bloqueos); scripts `detener_puertos.py` y `correr_todos_los_tests.py`; `verificar-entorno` con Node 20.19+/22.12+/24+, Java 21 a 25, Docker Compose y Claude Code; `.sdd/problemas.md` | Usuario ("hacé lo que dijo el profe"); redacción de Claude | Vigente | — | `.claude/`, `.sdd/problemas.md` |
| DEC-036 | 07/12/2026 | MCP de terceros en agentes: `qa-e2e` usa `@playwright/mcp@0.0.86` y `frontend-dev` usaría `@angular/cli@20.3.43 mcp`, ambos con `npx`. El sistema de permisos rechazó el de `frontend-dev` (no aplicado); el de `qa-e2e` está escrito pero necesita la confirmación explícita del usuario | Claude (propuesta) | Propuesta | — | `.claude/agents/qa-e2e.md` |
| DEC-037 | 07/12/2026 | Los endpoints públicos de Allianz (marcas por año: `/api/v1/public/vehiculos/marcas?anioModelo=` y modelos: `/vehiculos/modelos?anioModelo=&codMarcaVeh=&codTipoCobertura=`) se usan **una sola vez como fuente de los datos iniciales** del catálogo; el sistema no los consulta en ejecución. El usuario declara tener la autorización de Allianz. Aún no se cambió la SPEC: faltan PEN-37 a PEN-39 | Usuario | Vigente (alcance); detalle pendiente | Pendiente (autorización y datos) | `pendientes.md` PEN-37…39 |

**Pendiente de revisión del usuario:** DEC-034 (etapas) y DEC-036 (MCP de terceros) están en *Propuesta*. DEC-026, DEC-027 y DEC-030 fueron aprobadas el 03/12/2026.

**Nota DEC-010:** el usuario respondió "ok si valida bisiesto"; se interpretó como aceptar el 28/02 cuando el año siguiente no es bisiesto, con validación de año bisiesto. Si se quiso decir otra cosa, se corrige.
