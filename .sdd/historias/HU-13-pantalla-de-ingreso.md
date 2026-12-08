# HU-13 — Pantalla de ingreso

**Reglas del manual que cubre:** Manual 5.1, 9
**Tipo:** Frontend
**Estado:** implementada (etapa 3)
**Ejemplo / referencia de prueba:** CA-FE-01

## Objetivo
Construir la pantalla `/login` donde el productor ingresa con email y contraseña y llega a Mis cotizaciones; cierra la sesión y vuelve acá cuando vence.

## Sistema involucrado
- Angular 20: `features/login`, `core/auth` (interceptor y guard) (`frontend.md` 1)
- `POST /auth/login` (HU-01)

## Mapeo de datos (origen -> destino)
- Campo email -> `email` del pedido
- Campo contraseña -> `password` del pedido
- Respuesta `token` -> sesión del interceptor
- Respuesta `mensaje` de error -> se muestra sin reescribir

## Parámetros
- Email (obligatorio)
- Contraseña (obligatoria)

## Respuestas posibles
- Éxito: va a `/cotizaciones`
- 401 `LOGIN_INVALIDO`: muestra "Usuario o contraseña incorrectos"
- 401 `NO_AUTENTICADO` en cualquier pantalla: vuelve a `/login`

## Consideraciones
- **P-1 (pregunta abierta):** la SPEC no define dónde guarda el navegador el token (memoria, `sessionStorage` o `localStorage`). **Resuelta (DEC-048):** `sessionStorage`.
- Todas las rutas salvo `/login` exigen sesión (D-19).
- Los mensajes de error son los de la API, sin reescribirlos.

## Criterios de aceptación
- **Pantallas de ingreso y sesión:** CA-FE-01, CA-FE-02, CA-FE-25
- Los textos que muestra la pantalla son los del manual (sección 9), sin reescribirlos.
- Los criterios listados están definidos con datos y fechas fijos en `../spec/criterios-de-aceptacion.md`; cada uno es un test automático y esta historia se da por hecha cuando pasan todos.
