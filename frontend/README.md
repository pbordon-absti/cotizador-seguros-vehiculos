# Frontend — Cotizador de seguros de vehículos

Angular 20 (standalone, signals, control flow nativo). La SPEC está en `.sdd/spec/frontend.md`.

## Versiones fijadas (resueltas en `package-lock.json`)

| Herramienta | Versión |
|---|---|
| Angular | 20.3.36 |
| Angular CLI | 20.3.43 |
| TypeScript | 5.9.3 |
| Karma / Jasmine | 6.4.4 / 5.9.0 |
| Node | 20.20.0 (mínimo 20.19) |
| npm | 10.8.2 |

El proyecto se creó con `npx @angular/cli@20` (versión fija, DEC-020; nunca `@latest`).

## Configuración

La URL de la API sale de `frontend/.env` (solo valores públicos, nunca secretos). Se versiona `.env.example`; el `.env` real está en `.gitignore`.

`scripts/generar-env.mjs` lee `.env` (o `.env.example` si no existe) y genera `src/environments/environment.ts` antes de `start`, `build` y `test`.

## Comandos (desde `frontend/`)

- `ng serve` — desarrollo en http://localhost:4200
- `ng build` — compilación
- `ng test` — tests con Karma en modo interactivo
- `npm run test:ci` — tests en Chrome headless, una sola corrida (`ChromeHeadlessCI`)

## Estructura

`src/app/core/` (auth, interceptor, guard), `src/app/shared/` (formatos) y `src/app/features/` (login, cotizaciones, polizas). Por ahora solo hay la página base; las pantallas llegan en las etapas siguientes.
