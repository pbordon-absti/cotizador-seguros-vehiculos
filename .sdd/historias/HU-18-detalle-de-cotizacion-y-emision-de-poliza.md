# HU-18 — Detalle de cotización y emisión de póliza

**Reglas del manual que cubre:** E1, E2, E3, E4, Manual 5.3
**Tipo:** Frontend
**Estado:** implementada (etapa 9)
**Ejemplo / referencia de prueba:** CA-FE-17

## Objetivo
Construir `/cotizaciones/:id`: mostrar el detalle de la cotización en solo lectura y permitir emitir la póliza, eligiendo la fecha de inicio en un diálogo.

## Sistema involucrado
- Angular 20: `features/cotizaciones/detalle` (`frontend.md` 1)
- `GET /cotizaciones/{id}` (HU-07) y `POST /cotizaciones/{id}/poliza` (HU-09)

## Mapeo de datos (origen -> destino)
- Detalle de la API -> número, estado, creación, vencimiento, cliente, vehículo, plan, suma, desglose, prima, impuestos y total
- `poliza.numero` -> enlace a `/polizas/:id` si ya se emitió
- Fecha elegida en el diálogo -> `fechaInicio`

## Parámetros
- Fecha de inicio (diálogo): por defecto hoy; mínimo hoy; máximo hoy + 30 días

## Respuestas posibles
- Éxito: va a `/polizas/:id` con "Póliza [número] emitida correctamente"
- 409 `COTIZACION_VENCIDA` / `COTIZACION_YA_EMITIDA` y 422 `FECHA_INICIO_INVALIDA`: se muestra el mensaje de la API tal cual

## Consideraciones
- **Emitir póliza** solo está habilitado si la cotización está **Calculada**.
- El botón se deshabilita mientras el pedido está en curso: un doble clic envía **un solo** pedido (E2).
- El diálogo limita la fecha, pero el servidor la valida igual (E4).

## Criterios de aceptación
- **Detalle:** CA-FE-27
- **Botón Emitir y diálogo:** CA-FE-17, CA-FE-18, CA-FE-19
- **Envío único y errores:** CA-FE-20, CA-FE-21
- Los textos que muestra la pantalla son los del manual (sección 9), sin reescribirlos.
- Los criterios listados están definidos con datos y fechas fijos en `../spec/criterios-de-aceptacion.md`; cada uno es un test automático y esta historia se da por hecha cuando pasan todos.
