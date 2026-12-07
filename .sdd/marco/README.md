# Kit del marco SDD (reutilizable)

Esta carpeta es **independiente del proyecto**: no contiene nada del cotizador. Se copia tal cual a cualquier proyecto nuevo.

## Contenido

| Archivo | Para qué sirve |
|---|---|
| `marco-de-trabajo.md` | El método: tres documentos, anatomía del manual, validación, trazabilidad, capa de historias |
| `plantillas/01-relevamiento.md` | Qué se decidió |
| `plantillas/02-manual-funcional.md` | Qué hace el sistema |
| `plantillas/03-historia.md` | Historia de usuario (ticket: objetivo, sistema, mapeo, parámetros, respuestas, criterios de aceptación) |
| `plantillas/04-spec.md` | Cómo se construye y cuándo está bien (SPEC partida por responsabilidad, con criterios de aceptación) |
| `plantillas/05-pendientes.md` | Lista única de preguntas sin responder |
| `CLAUDE.plantilla.md` | Reglas para Claude, listas para copiar a la raíz del proyecto como `CLAUDE.md` |
| `INSTALAR.md` | Pasos para usarlo en otro proyecto |

## Flujo

Relevamiento → Manual funcional → Historias → SPEC → Código y tests.
Cada etapa se valida antes de pasar a la siguiente.
