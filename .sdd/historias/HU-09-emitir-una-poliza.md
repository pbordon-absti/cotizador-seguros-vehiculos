# HU-09 — Emitir una póliza

**Reglas del manual que cubre:** E1, E2, E3, E4, E5, E6, E7, E8, E9, E10, Q5
**Tipo:** Backend
**Estado:** implementada (etapa 9)
**Ejemplo / referencia de prueba:** CA-EMI-01 (emitir COT-2026-000001 con inicio 2026-11-20: POL-2026-000001)

## Objetivo
Exponer `POST /cotizaciones/{id}/poliza`: crea la póliza a partir de una cotización vigente y no emitida, en una sola transacción, sin aprobación de nadie.

## Sistema involucrado
- Módulo `poliza` y `numeracion` (`backend.md` 6 y 8)
- Tablas `cotizacion`, `poliza`, `secuencia`

## Mapeo de datos (origen -> destino)
- `id` (path) + productor del token -> cotización a emitir (con bloqueo de fila)
- `fechaInicio` (body) -> `poliza.fecha_inicio`
- `fechaInicio` + 1 año (29/02 -> 28/02 si el año siguiente no es bisiesto) -> `poliza.fecha_fin`
- Secuencia `POL` del año -> `poliza.numero` (`POL-AAAA-NNNNNN`)
- Constante `ACTIVE` -> `poliza.estado`; ahora -> `emitida_en`
- `cotizacion.estado` -> `EMITTED`
- La póliza **no copia** datos: cliente, vehículo, plan e importes se leen de la cotización (E6)

## Parámetros
- `id` (path, obligatorio): id de la cotización
- `fechaInicio` (body, obligatorio): de hoy a hoy + 30 días

## Respuestas posibles
- 201: la póliza (`numero`, `estado`, `fechaInicio`, `fechaFin`, `cotizacion`, y los datos de la cotización)
- 400 `CAMPO_OBLIGATORIO`: falta `fechaInicio`
- 400 `PARAMETRO_INVALIDO`: fecha mal formada o inexistente
- 401 `NO_AUTENTICADO`
- 404 `COTIZACION_NO_ENCONTRADA`: no existe o es de otro productor
- 409 `COTIZACION_YA_EMITIDA`: ya tiene póliza (el mensaje incluye el número)
- 409 `COTIZACION_VENCIDA`: pasó su vencimiento
- 422 `FECHA_INICIO_INVALIDA`: antes de hoy o a más de 30 días

## Consideraciones
- Pasos y concurrencia: `backend.md` 8 (D-17). Un doble clic o dos pedidos simultáneos crean **una sola** póliza (E2): el segundo recibe 409.
- Se aplica el vencimiento antes de evaluar el estado (`backend.md` 5). Una cotización vencida no se emite (E3).
- Un pedido fallido no cambia nada: ni estado ni número consumido.
- Mensaje de pantalla: "Póliza [número] emitida correctamente" (Manual 9). Fin de póliza: Relev. #38 (◆).
- Contrato: `api.md` 2.

## Criterios de aceptación
- **Camino feliz y estados:** CA-EMI-01, CA-EMI-02, CA-EMI-04
- **Fecha de inicio (E4):** CA-EMI-05, CA-EMI-06, CA-EMI-07, CA-EMI-08, CA-EMI-09, CA-EMI-10, CA-EMI-11
- **Ya emitida y doble envío (E1, E2):** CA-EMI-12, CA-EMI-13, CA-EMI-16
- **Vencida (E3):** CA-EMI-14, CA-EMI-15
- **Fin de póliza y 29/02 (E5):** CA-EMI-17, CA-EMI-18, CA-EMI-19, CA-EMI-20
- **Numeración (E9):** CA-EMI-21, CA-EMI-22
- **Ajena (E10):** CA-EMI-23
- Cada error de "Respuestas posibles" devuelve el código indicado, con el mensaje exacto del manual (`api.md` 4).
- Los criterios listados están definidos con datos y fechas fijos en `../spec/criterios-de-aceptacion.md`; cada uno es un test automático y esta historia se da por hecha cuando pasan todos.
