# HU-19 — Pantalla Detalle de póliza

**Reglas del manual que cubre:** E6, Manual 5.4, 8.2
**Tipo:** Frontend
**Estado:** implementada (etapa 9)
**Ejemplo / referencia de prueba:** CA-FE-26

## Objetivo
Construir `/polizas/:id`: mostrar en solo lectura la póliza emitida con las condiciones de su cotización.

## Sistema involucrado
- Angular 20: `features/polizas` (`frontend.md` 1)
- `GET /polizas/{id}` (HU-10)

## Mapeo de datos (origen -> destino)
- `numero`, `estado`, `fechaInicio`, `fechaFin` -> encabezado
- `cotizacion.numero` -> enlace a la cotización de origen
- Cliente, vehículo, plan, suma, prima mensual, impuestos y total -> bloque de condiciones

## Parámetros
- `id` (ruta)

## Respuestas posibles
- Éxito: detalle
- 404 `POLIZA_NO_ENCONTRADA`: muestra "Póliza no encontrada"
- 401: vuelve a `/login`

## Consideraciones
- El estado se muestra como lo devuelve la API: "Activa" o "Vencida" (Manual 8.2).
- No hay listado de pólizas: se llega desde el detalle de la cotización (Relev. #41, ◆).
- Todo en solo lectura.

## Criterios de aceptación
- **Pantalla:** CA-FE-26
- Los textos que muestra la pantalla son los del manual (sección 9), sin reescribirlos.
- Los criterios listados están definidos con datos y fechas fijos en `../spec/criterios-de-aceptacion.md`; cada uno es un test automático y esta historia se da por hecha cuando pasan todos.
