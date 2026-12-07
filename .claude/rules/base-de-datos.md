---
paths:
  - "backend/src/main/resources/db/migration/**"
---

# Base de datos (PostgreSQL 16 + Flyway)

Fuente: `.sdd/spec/modelo-de-datos.md` y `datos-iniciales.md`.

- Una migración aplicada **no se edita**: se crea una nueva (`V<n>__descripcion.sql`).
- Ids fijos de los datos iniciales: marcas 1–12, modelos 1–24, versión = modelo×10+1 (Base) / +2 (Full).
- Precio Full = Base × 1,15 (ver `datos-iniciales.md`).
- Contraseñas iniciales con hash BCrypt, nunca en texto plano.
- Las constantes de negocio viven en la tabla `parametro`.
- Cotización inmutable: sin `UPDATE` sobre sus datos calculados; solo cambia el estado.
- Toda migración nueva se contrasta con `modelo-de-datos.md`; si no coincide, primero se actualiza la SPEC (se pregunta al usuario).
