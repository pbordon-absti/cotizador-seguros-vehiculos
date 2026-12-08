# HU-07 — Consultar el detalle de una cotización

**Reglas del manual que cubre:** Q3, Q5, V7, Manual 5.3, 8.1
**Tipo:** Backend
**Estado:** implementada (etapa 8)
**Ejemplo / referencia de prueba:** CA-COT-24 (detalle de COT-2026-000001)

## Objetivo
Exponer `GET /cotizaciones/{id}` con el detalle completo de una cotización del productor y su estado real (aplica el vencimiento al consultarla).

## Sistema involucrado
- Módulos `cotizacion` y `poliza` (`backend.md` 5)
- Tablas `cotizacion`, `poliza`

## Mapeo de datos (origen -> destino)
- Todas las columnas de `cotizacion` -> detalle (cliente, vehículo, plan, suma, desglose, prima, impuestos, total)
- `poliza.numero` -> `poliza.numero` (o `poliza` nulo si no se emitió)
- Se descartan: `productor_id` y los ids internos

## Parámetros
- `id` (path, obligatorio)

## Respuestas posibles
- 200: detalle
- 401 `NO_AUTENTICADO`
- 404 `COTIZACION_NO_ENCONTRADA`: no existe o es de otro productor

## Consideraciones
- Si `estado = CALCULATED` y hoy > `vence_el`, se persiste `EXPIRED` y se responde así (D-15, `backend.md` 5).
- El día 15 todavía vale; el día 16 está vencida (Relev. #36, ◆).
- Una cotización `EMITTED` nunca pasa a vencida.
- Una cotización ajena responde igual que una inexistente (Q5).
- Contrato: `api.md` 2.

## Criterios de aceptación
- **Detalle completo:** CA-COT-24, CA-COT-25
- **Vencimiento (día 15, día 16, ejemplo del relevamiento):** CA-COT-09, CA-COT-10, CA-COT-11
- **Cotización emitida nunca vence:** CA-EMI-24
- **Ajena o inexistente:** CA-COT-13, CA-COT-14
- Cada error de "Respuestas posibles" devuelve el código indicado, con el mensaje exacto del manual (`api.md` 4).
- Los criterios listados están definidos con datos y fechas fijos en `../spec/criterios-de-aceptacion.md`; cada uno es un test automático y esta historia se da por hecha cuando pasan todos.
