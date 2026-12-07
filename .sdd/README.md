# .sdd — Cotizador de seguros de vehículos

| Carpeta | Pregunta que responde | Lo usa | Estado |
|---|---|---|---|
| `relevamiento/` | ¿Qué se decidió? | Analista y negocio | v1.2 adoptado — pendiente de aprobación del negocio |
| `manual-funcional/` | ¿Qué hace el sistema? | Negocio, QA y desarrollo | v1.2 adoptado — pendiente de aprobación del negocio |
| `historias/` | ¿En qué partes se divide el trabajo? | Desarrollo y QA | v1.0 borrador — 19 historias, sin orden ni etapas |
| `spec/` | ¿Cómo se construye? | Desarrollo y Claude Code | v2.0 — para revisión (carpeta con 7 archivos; empezar por `spec/README.md`) |
| `marco/` | Kit reutilizable: método, plantillas, CLAUDE.md modelo | Cualquier proyecto | Listo |

Trazabilidad: `decisiones.md` (qué se decidió y quién) y `changelog.md` (qué cambió). El usuario tiene control absoluto; ver `../AGENTS.md`.

Lista única de preguntas: `pendientes.md` (0 abiertas; 9 decisiones ◆ a confirmar con el cliente).

Skill para implementar la SPEC: `../.claude/skills/cotizador-spec/SKILL.md`.

Para reutilizar el marco en otro proyecto: `marco/INSTALAR.md`.

Fuentes de referencia, base del relevamiento y del manual (repositorio de la clase): `fuentes/referencia/`. Nuestros borradores anteriores, archivados: `fuentes/borrador-propio/`.

Fuentes originales (en la raíz del proyecto, sin modificar):
- `email del cliente.txt`
- `Preguntas y respuestas - Cotizador.pdf` (v2, 24/11/2026)

Reglas de trabajo: ver `../CLAUDE.md`.
