# HU-12 — Proteger los accesos y los datos

**Reglas del manual que cubre:** Q5, E10, C6, Manual 9
**Tipo:** Backend
**Estado:** parcial (etapa 3): CA-SEG-01, 03 y 06 se completan en las etapas 4 a 8
**Ejemplo / referencia de prueba:** CA-SEG-01

## Objetivo
Garantizar las condiciones transversales de seguridad: respuestas sin datos de acceso, sin rutas de administración, logs sin datos sensibles, estado de salud, CORS y fecha de negocio en zona Argentina.

## Sistema involucrado
- Módulo `common` y configuración Spring (`backend.md` 9 y 10)
- Archivos `.properties` y variables de entorno

## Mapeo de datos (origen -> destino)
- `password` y `password_hash` -> nunca salen en una respuesta
- Documento, email, teléfono, domicilio, nacimiento, contraseñas, tokens y hashes -> nunca entran a un log, en ningún nivel
- Origen configurado -> único origen CORS permitido

## Parámetros
- `GET /actuator/health`: sin parámetros, sin detalles internos

## Respuestas posibles
- 200 `{"status":"UP"}` en salud
- 404 en rutas inexistentes, con el formato de error `{codigo, mensaje, campo}`

## Consideraciones
- Solo existe el rol productor (Relev. #26); la única regla de acceso es la propiedad de los datos.
- Configuración: variables de entorno leídas desde `.properties` (backend) y `.env` (frontend, solo valores públicos).
- Hoy de negocio = fecha en `America/Argentina/Buenos_Aires` (D-02).
- Cualquier cambio de configuración de logs debe volver a pasar CA-SEG-03.

## Criterios de aceptación
- **Respuestas, rutas y logs:** CA-SEG-01, CA-SEG-02, CA-SEG-03
- **Salud, CORS, zona horaria y rutas:** CA-SEG-04, CA-SEG-05, CA-SEG-06, CA-SEG-07
- Cada error de "Respuestas posibles" devuelve el código indicado, con el mensaje exacto del manual (`api.md` 4).
- Los criterios listados están definidos con datos y fechas fijos en `../spec/criterios-de-aceptacion.md`; cada uno es un test automático y esta historia se da por hecha cuando pasan todos.
