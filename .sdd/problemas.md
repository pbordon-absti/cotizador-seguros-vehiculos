# Problemas y cómo se resolvieron

Cada error repetido es una regla, un hook o un criterio que falta. Acá se anota **dónde nació** el problema y **dónde se corrigió** (no solo el código).

Dónde nace un error → qué se hace:

| Síntoma | Dónde nació | Qué hacer |
|---|---|---|
| Un detalle puntual (un texto, un campo) | Ejecución | Pedir el cambio en la misma sesión |
| Interpretó mal algo ambiguo | SPEC poco clara | Aclarar la SPEC (con el usuario), volver al último commit bueno y reejecutar la etapa |
| Ignoró una convención del equipo | `CLAUDE.md` o rules | Agregar o corregir la regla y reejecutar |
| Cada arreglo rompe otra cosa | Base mal armada | Dejar de emparchar: volver atrás y regenerar |

Corregir (la SPEC decía lo correcto y no se cumplió) o rehacer (la definición estaba mal): si hay que rehacer mucho de etapas anteriores, conviene arrancar de cero después de corregir la SPEC.

| Fecha | Etapa | Problema | Dónde nació | Dónde se corrigió |
|---|---|---|---|---|
| — | — | (sin registros todavía) | — | — |
| 07/12/2026 | 1 | `docker-compose.yml` no parseaba: el mensaje de `${DB_PASSWORD:?...}` llevaba `: ` sin comillas | Ejecución (agente) | Comillas en `docker-compose.yml` (primer intento) |
| 07/12/2026 | 1 | `mvnw.cmd` no se resuelve desde los scripts y hooks (`NoDefaultCurrentDirectoryInExePath=1`) | Configuración del entorno / scripts de `.claude/` | Scripts corregidos (DEC-045) |
| 07/12/2026 | 1 | `detener_puertos.py` no detecta procesos que escuchan en IPv6 (`ng serve`) | Script de `.claude/` | Script corregido (DEC-045); el proceso se había cerrado a mano |
| 07/12/2026 | 1 | `frontend-dev` lanzó `npm install` antes de recibir el aviso de pedir permiso (quedó completo) | Ejecución; la regla se dio durante la sesión | DEC-044 |
| 07/12/2026 | 1 | El revisor marcó que `frontend/.env.example` no existía; sí existía (el `Glob` no lista archivos con punto) | Revisión (falso positivo) | Se reescribió con comentarios (DEC-045) |
