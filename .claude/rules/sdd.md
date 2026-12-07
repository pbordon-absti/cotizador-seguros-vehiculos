---
paths:
  - ".sdd/**"
---

# Documentos SDD (`.sdd/`)

- Un cambio de negocio entra primero por `relevamiento.md`; después manual, historias y SPEC.
- El relevamiento y el manual funcional no mencionan tecnología.
- No se inventa: lo que no esté en las fuentes va a `pendientes.md` como pregunta.
- Una propuesta sin aprobación del usuario se marca **Propuesta**; solo pasa a **Vigente** cuando el usuario la aprueba.
- Cada cambio se registra en `decisiones.md` (si hay decisión) y en `changelog.md`.
- Los criterios de aceptación mantienen su matriz de cobertura (§13 de `criterios-de-aceptacion.md`): al agregar o quitar un criterio, actualizarla.
- **La SPEC la cambia el usuario, no el agente.** Si hay que modificarla, se propone el cambio y se espera su aprobación; nunca se edita para hacer cuadrar el código.
- Idioma: español.
- `.sdd/marco/` es independiente del proyecto: no debe mencionar este cotizador.
