# Notas para la clase del viernes — Skills y MCPs

Fecha de la práctica: 10/12/2026. Proyecto: cotizador de seguros (SDD).

## 1. Evidencia de uso de MCP (Atlassian)

Conector: `claude.ai Atlassian` (`https://mcp.atlassian.com`), autenticado por OAuth con `/mcp` desde Claude Code.
Sitio: `abs-ti-team-jogyztdx.atlassian.net` · Proyecto Jira: `KAN` ("Equipo Astro").

Llamadas reales hechas por el agente, en orden:

| # | Herramienta MCP | Para qué | Resultado |
|---|---|---|---|
| 1 | `authenticate` | Iniciar OAuth | Pidió que el usuario lo hiciera con `/mcp`; no se puede completar desde el agente |
| 2 | `searchJiraIssuesUsingJql` (`project = KAN ORDER BY key ASC`, `view: full`) | Leer todos los issues | 3 issues: KAN-1 (Tarea, Por hacer), KAN-2 (Historia, En curso), KAN-3 (Subtarea, Por hacer). `hasNextPage: false`. Cero adjuntos y cero comentarios |
| 3 | `discover` ("download jira issue attachment") | Encontrar la operación de descarga | `downloadJiraIssueAttachment` (se ejecuta con `executeRead`) y `uploadAttachmentToJiraIssue` |
| 4 | `searchJiraIssuesUsingJql` (11/12, tras subir el adjunto) | Releer el proyecto | KAN-1 ahora trae 1 adjunto (id 10000, PNG, 911223 bytes) |
| 5 | `executeRead` → `downloadJiraIssueAttachment` | Obtener el comando de descarga | Devolvió un `downloadCommand` (curl, URL de corta vida); al ejecutarlo se guardó el PNG en `jira/adjuntos/KAN-1/` con el mismo tamaño que informa Jira |

Prueba verificable: abrir `jira/issues.json` y comparar con el tablero
https://abs-ti-team-jogyztdx.atlassian.net/jira/software/projects/KAN/boards/1
(las claves, estados, fechas de creación y vencimientos coinciden).

Impacto en el repositorio (lo que pedía la tarea):
- `.claude/skills/jira-exportar/` — la skill (`SKILL.md` + `scripts/exportar_jira.py`).
- `jira/issues.json` — JSON con formato fijo.
- `jira/adjuntos/<CLAVE>/` — carpeta de imágenes adjuntas (hoy vacía: el Jira no tiene adjuntos).

## 2. Cómo funciona la skill

MCP (lee Jira) → respuesta cruda → `exportar_jira.py` (normaliza) → `jira/issues.json` → descarga de adjuntos con `downloadJiraIssueAttachment`.
Es solo lectura. No exporta correos ni avatares.

## 3. Qué funcionó y qué no

- Funcionó: la búsqueda por JQL trae todo en una llamada, con paginación por `nextPageToken`.
- El MCP no escribe archivos: solo devuelve datos. Por eso hace falta el script, que es lo que le da "formato fijo e impacto en el repo".
- Los adjuntos no se descargan solos: el MCP devuelve un `downloadCommand` que hay que ejecutar en la shell.
- Autenticación: el agente no puede completar el OAuth; lo hace el usuario con `/mcp`.
- Límite honesto: el script se probó con una respuesta reconstruida a mano con los campos reales, no con el archivo crudo del MCP. Falta una corrida con la respuesta cruda.
- Pendiente: la subtarea KAN-3 sale sin `padre` porque la respuesta no lo traía.
- La descarga de imágenes se probó el 11/12 con el adjunto de KAN-1: llegó completa (911223 bytes, PNG 1900x913).

## 4. Otros MCPs y herramientas

| Herramienta | Estado | Observaciones |
|---|---|---|
| Atlassian (Jira) | Probado | Ver arriba |
| GitHub | Probado con `gh` CLI (no es un MCP) | Sesión iniciada como `pbordon-absti`; `gh api` lista los commits del repo (último `6c6cf26 video readme`). `gh repo view` dio 504 de GitHub en esa corrida |
| Playwright | Probado el 11/12 | Agente `qa-e2e` (`@playwright/mcp@0.0.86`) con la app levantada: E2E-01 (login válido → "Mis cotizaciones", CA-FE-01) y E2E-02 (credenciales inválidas → "Usuario o contraseña incorrectos", CA-FE-02) aprobados, con capturas en `e2e-capturas/` (carpeta ignorada por git). Herramientas usadas: navigate, snapshot, click, type, evaluate, take_screenshot. Observación: la base no estaba limpia y no hay control de cerrar sesión |
| Figma | Probado el 11/12 | Se creó un FigJam con el diagrama del flujo Jira → MCP → skill → repo: https://www.figma.com/board/Bl2OxoiaONPIQaXScLmad9 . Llamadas: `whoami`, `create_new_file`, `create_session`, `generate_diagram` (más 2 lecturas de skills de Figma). Hay que cargar primero las skills de Figma antes de `generate_diagram` y `create_new_file`. El archivo quedó en los borradores del usuario |

## 5. Para debatir el viernes
- ¿MCP o API REST con script propio? El MCP evita manejar tokens; el script da control total del formato.
- Qué hace cada agente con la misma skill y si el JSON sale igual.
- Qué datos conviene excluir del repo (correos, URLs firmadas).
