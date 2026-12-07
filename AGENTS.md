# AGENTS.md

Las reglas completas del proyecto están en `CLAUDE.md`. Este archivo fija lo que **todo agente** (Claude u otro) debe cumplir siempre.

## Autoridad
- **El usuario tiene control absoluto.** Ningún agente decide por su cuenta: ante cualquier elección (negocio, diseño, alcance, estructura, nombres, borrado) **pregunta primero** y espera la respuesta.
- Si falta un dato, no se inventa: se pregunta y, si queda sin responder, va a `.sdd/pendientes.md`.

## Trazabilidad obligatoria
En **cada tarea que cambie documentos o código**, antes de dar la tarea por terminada:
1. Actualizar `.sdd/decisiones.md`: una fila `DEC-nnn` por cada decisión tomada o cambiada (quién decidió, estado, si el cliente debe confirmar). Si la decisión reemplaza a otra, marcar la anterior como *Reemplazada*.
2. Actualizar `.sdd/changelog.md`: una entrada con fecha (más reciente arriba), qué cambió, en qué archivos y los DEC relacionados.
3. Una decisión que el agente propone y el usuario no aprobó se registra como *Propuesta*, nunca como *Vigente*.

## Flujo
Relevamiento → manual funcional → historias → SPEC → código y tests. Un cambio de negocio se escribe primero en el relevamiento y baja en orden. Para implementar: skill `cotizador-spec`.
