# HU-24 — Cerrar sesión

**Reglas del manual que cubre:** UX8, Manual 5.1
**Tipo:** Frontend y Backend
**Estado:** implementada (etapa 12)
**Ejemplo / referencia de prueba:** CA-AUT-08 (el token revocado deja de valer) y CA-FE-44 (botón en la cabecera)
**Jira:** KAN-4 (prioridad máxima)

## Objetivo
Que el productor pueda terminar su sesión con un botón **Cerrar sesión**: el sistema deja de aceptar ese token y vuelve al ingreso, sin borrar nada a mano.

## Sistema involucrado
- Angular 20: `app` (cabecera) y `core/auth` (`frontend.md` 1)
- Spring Boot: `POST /api/auth/logout`, tabla `sesion_revocada` y validador del token (`api.md`, `backend.md` 9, `modelo-de-datos.md`)

## Mapeo de datos (origen -> destino)
- Clic en el botón -> `POST /api/auth/logout` con el token -> el servidor guarda el `jti` del token en `sesion_revocada`
- Respuesta (o error, o falta de respuesta) -> se borra la sesión guardada y se navega a `/login`

## Parámetros
- Cabecera `Authorization: Bearer <token>`; sin cuerpo

## Respuestas posibles
- 204: sesión cerrada; ese token pasa a responder 401 `NO_AUTENTICADO`
- 401 `NO_AUTENTICADO`: sin token, token inválido o ya revocado
- Sin sesión (pantalla de ingreso): el botón no se muestra

## Consideraciones
- El botón está en la cabecera común, visible en todas las pantallas internas con sesión.
- Solo se revoca el token del pedido; otros tokens del mismo productor siguen valiendo.
- Aunque el servidor falle, el navegador borra su sesión y vuelve al ingreso.
- Tokens emitidos antes de este cambio no tienen `jti`: no se pueden revocar y valen hasta vencer (8 h).

## Criterios de aceptación
- **Servidor:** CA-AUT-08, CA-AUT-09, CA-AUT-10
- **Pantalla:** CA-FE-44, CA-FE-45, CA-FE-46, CA-FE-47
- Los criterios listados están definidos con datos fijos en `../spec/criterios-de-aceptacion.md`; cada uno es un test automático y esta historia se da por hecha cuando pasan todos.
