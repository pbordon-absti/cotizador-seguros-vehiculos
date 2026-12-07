---
paths:
  - "frontend/**"
---

# Frontend (Angular 20)

La SPEC manda: `.sdd/spec/frontend.md` y `api.md`. Acá solo lo que no se puede olvidar.

- **Versión fija: Angular 20** (DEC-020). Donde la skill `angular-developer` diga "última versión" o `@latest`, gana esto: crear/actualizar con `npx @angular/cli@20`. Las funciones que la skill marca como estables solo en versiones posteriores (por ejemplo Signal Forms) no se usan.
- Componentes standalone, signals, control flow nativo (`@if`, `@for`).
- **Nunca se calcula un precio en el frontend**: se muestra lo que devuelve la API.
- Los mensajes de error de la API se muestran tal cual vienen.
- El frontend no decide reglas de negocio: valida por comodidad, el servidor es quien manda.
- `.env` solo con valores públicos (URL de la API). Sin secretos. `.env.example` sí se puede editar y se versiona como plantilla.
- Tests: un test por criterio `CA-FE-nn` / `CA-xxx-nn` que aplique, con el código de la regla en el nombre.
- Comandos desde `frontend/`: `ng test`, `ng build`, `ng serve`.
