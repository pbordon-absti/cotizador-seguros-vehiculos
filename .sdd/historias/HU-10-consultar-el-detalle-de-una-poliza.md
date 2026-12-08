# HU-10 — Consultar el detalle de una póliza

**Reglas del manual que cubre:** E6, E10, Manual 5.4, 8.2
**Tipo:** Backend
**Estado:** implementada (etapa 9)
**Ejemplo / referencia de prueba:** CA-POL-03 (detalle de POL-2026-000001)

## Objetivo
Exponer `GET /polizas/{id}` con el detalle de una póliza del productor y su estado real (aplica el vencimiento al consultarla).

## Sistema involucrado
- Módulo `poliza` (`backend.md` 5)
- Tablas `poliza`, `cotizacion`

## Mapeo de datos (origen -> destino)
- `poliza.numero`, `estado`, `fecha_inicio`, `fecha_fin` -> mismos campos
- `cotizacion.numero` -> `cotizacion.numero`; cliente, vehículo, plan, suma, prima mensual, impuestos y total -> se leen de la cotización

## Parámetros
- `id` (path, obligatorio)

## Respuestas posibles
- 200: detalle
- 401 `NO_AUTENTICADO`
- 404 `POLIZA_NO_ENCONTRADA`: no existe o es de otro productor

## Consideraciones
- Si hoy > `fecha_fin`, se persiste `EXPIRED` y se responde así; el último día todavía es `ACTIVE` (Manual 8.2).
- Una póliza con inicio futuro es `ACTIVE` desde la emisión.
- Conserva exactamente las condiciones y precios de la cotización (E6), aunque cambien las tarifas.
- No hay listado de pólizas (Relev. #41, ◆). Contrato: `api.md` 2.

## Criterios de aceptación
- **Detalle completo y E6:** CA-POL-03, CA-EMI-03
- **Ajena o inexistente (E10):** CA-POL-01, CA-POL-02
- **Vencimiento e inicio futuro:** CA-POL-04, CA-POL-05, CA-POL-06
- Cada error de "Respuestas posibles" devuelve el código indicado, con el mensaje exacto del manual (`api.md` 4).
- Los criterios listados están definidos con datos y fechas fijos en `../spec/criterios-de-aceptacion.md`; cada uno es un test automático y esta historia se da por hecha cuando pasan todos.
