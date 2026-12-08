# HU-22 — Descargar el PDF de una cotización o de una póliza

**Reglas del manual que cubre:** PD1, PD2, PD3, PD4, Manual 5.3, 5.4, 6.7
**Tipo:** Backend
**Estado:** implementada (etapa 11)
**Ejemplo / referencia de prueba:** CA-PDF-01 (PDF de COT-2026-000001)

## Objetivo
Que el sistema genere y devuelva un PDF con los datos del detalle de una cotización y de una póliza del productor.

## Sistema involucrado
- Spring Boot: módulos `cotizacion`, `poliza` y `documento` (`backend.md`)
- `GET /cotizaciones/{id}/pdf` y `GET /polizas/{id}/pdf`: `api.md` 1 y 2

## Mapeo de datos (origen -> destino)
- Detalle de la cotización (HU-07) o de la póliza (HU-10) -> contenido del PDF, con los mismos datos y formatos
- `numero` -> nombre del archivo (`COT-2026-000001.pdf`, `POL-2026-000001.pdf`)

## Parámetros
- `id` en la ruta; el productor sale del token

## Respuestas posibles
- 200 `application/pdf` con `Content-Disposition: attachment`
- 404 `COTIZACION_NO_ENCONTRADA` o `POLIZA_NO_ENCONTRADA` (ajena o inexistente)
- 401 sin token

## Consideraciones
- Aplica el vencimiento como el detalle: el PDF dice el estado real.
- No cambia ningún dato (PD4) ni se envía por email.
- Encabezado con el nombre de la empresa como texto; sin logos.
- La generación del PDF no accede a datos: recibe el detalle ya leído.

## Criterios de aceptación
- **PDF de cotización y de póliza:** CA-PDF-01 a CA-PDF-08
- Los textos que muestra la pantalla son los del manual (sección 9), sin reescribirlos.
- Los criterios listados están definidos con datos y fechas fijos en `../spec/criterios-de-aceptacion.md`; cada uno es un test automático y esta historia se da por hecha cuando pasan todos.
