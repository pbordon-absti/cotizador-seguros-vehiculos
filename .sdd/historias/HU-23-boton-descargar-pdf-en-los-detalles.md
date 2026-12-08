# HU-23 — Botón Descargar PDF en los detalles

**Reglas del manual que cubre:** PD1, PD3, Manual 5.3, 5.4
**Tipo:** Frontend
**Estado:** implementada (etapa 11)
**Ejemplo / referencia de prueba:** CA-FE-34 (descargar el PDF de COT-2026-000001)

## Objetivo
Agregar el botón **Descargar PDF** en el detalle de la cotización y en el detalle de la póliza.

## Sistema involucrado
- Angular 20: `features/cotizaciones/detalle` y `features/polizas` (`frontend.md` 2)
- `GET /cotizaciones/{id}/pdf` y `GET /polizas/{id}/pdf` (HU-22)

## Mapeo de datos (origen -> destino)
- Respuesta PDF -> archivo descargado con el nombre que indica el servidor
- Error de la API -> mensaje en pantalla

## Parámetros
- El `id` del detalle abierto

## Respuestas posibles
- Descarga correcta: el navegador guarda el archivo
- 404 u otro error: se muestra el mensaje de la API tal cual
- 401: vuelve a `/login`

## Consideraciones
- El botón está siempre disponible, también con la cotización vencida o emitida (PD1).
- El pedido lleva el token como el resto de la API (no es un simple enlace).
- Mientras descarga, el botón se deshabilita para no repetir el pedido.

## Criterios de aceptación
- **Descarga de PDF:** CA-FE-34, CA-FE-35, CA-FE-36
- Los textos que muestra la pantalla son los del manual (sección 9), sin reescribirlos.
- Los criterios listados están definidos con datos y fechas fijos en `../spec/criterios-de-aceptacion.md`; cada uno es un test automático y esta historia se da por hecha cuando pasan todos.
