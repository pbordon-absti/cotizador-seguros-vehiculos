# HU-01 — Ingresar al sistema

**Reglas del manual que cubre:** Manual 5.1, 9
**Tipo:** Backend
**Estado:** implementada (etapa 3)
**Ejemplo / referencia de prueba:** CA-AUT-01 (Ana: ana.torres@aseguradora.test / `Demo2026!`)

## Objetivo
Exponer `POST /auth/login` para que un productor ingrese con email y contraseña y reciba un token de sesión de 8 horas.

## Sistema involucrado
- Módulo `auth` del backend (`backend.md` 2.1 y 9)
- Tabla `productor` (`modelo-de-datos.md` 1)

## Mapeo de datos (origen -> destino)
- `email` (body) -> búsqueda en `productor.email`
- `password` (body) -> se verifica contra `productor.password_hash` (BCrypt)
- `productor.nombre` -> `productor.nombre` de la respuesta
- ahora (Clock) + `SESION_HORAS` (8) -> `expiraEn`
- Se descartan: `password_hash`, `matricula` e `id` (no se devuelven)

## Parámetros
- `email` (body, obligatorio)
- `password` (body, obligatorio)
- Sin autenticación previa.

## Respuestas posibles
- 200: `{token, expiraEn, productor:{nombre}}`
- 400 `CAMPO_OBLIGATORIO`: falta email o contraseña
- 401 `LOGIN_INVALIDO`: usuario o contraseña incorrectos (mismo mensaje en ambos casos)
- 401 `NO_AUTENTICADO`: en cualquier otra ruta, token ausente, alterado o vencido

## Consideraciones
- No distingue usuario inexistente de contraseña incorrecta (Manual 9).
- Sin bloqueo por intentos fallidos (Relev. #42, ◆ a confirmar con el cliente).
- La duración de 8 horas sale de la tabla `parametro` (D-21).
- Contrato: `api.md` 2 y 4. Token: `backend.md` 9 (D-18).
- Cada pedido posterior lleva `Authorization: Bearer <token>`.

## Criterios de aceptación
- **Camino feliz:** CA-AUT-01
- **Errores de ingreso:** CA-AUT-02, CA-AUT-03
- **Sesión: ausente, vigente, vencida y alterada:** CA-AUT-04, CA-AUT-05, CA-AUT-06, CA-AUT-07
- Cada error de "Respuestas posibles" devuelve el código indicado, con el mensaje exacto del manual (`api.md` 4).
- Los criterios listados están definidos con datos y fechas fijos en `../spec/criterios-de-aceptacion.md`; cada uno es un test automático y esta historia se da por hecha cuando pasan todos.
