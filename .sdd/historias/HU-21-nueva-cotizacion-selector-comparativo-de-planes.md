# HU-21 — Nueva cotización: selector comparativo de planes

**Reglas del manual que cubre:** P1, P4, P5, P6, Manual 5.2
**Tipo:** Frontend
**Estado:** implementada (etapa 10)
**Ejemplo / referencia de prueba:** CA-FE-30 (B1: totales $ 22.424,69, $ 56.061,72 y $ 100.911,10)

## Objetivo
Reemplazar la lista de planes del Bloque 3 por una tabla comparativa: tres columnas (los planes), una fila por cobertura con ✓ o ✗, y el precio mensual de cada plan. Se elige un solo plan.

## Sistema involucrado
- Angular 20: `features/cotizaciones/nueva` (`frontend.md` 2)
- `GET /catalogo/planes` (HU-20), `GET /valuacion` (HU-04), `POST /cotizaciones/comparar` (HU-20)

## Mapeo de datos (origen -> destino)
- `planes[].coberturas[].incluida` -> ✓ o ✗ de cada celda
- `comparar.planes[].totalMensual`, `primaMensual`, `impuestos` -> precio de cada columna, sin recalcular nada
- Plan elegido -> `plan` del pedido de `calcular` y de `guardar`

## Parámetros
- Plan (uno solo, obligatorio)
- La suma y los datos del cliente y del vehículo, para pedir los precios

## Respuestas posibles
- Con cliente, vehículo y suma completos y válidos: la tabla muestra el precio de cada plan
- Antes: la tabla muestra las coberturas y no los precios, y no se pide `comparar`
- Errores de la API: se muestran tal cual

## Consideraciones
- **Nunca se calcula un precio en el frontend**: solo se muestra lo que devuelve `comparar`.
- Al cambiar la suma o cualquier dato, se vuelven a pedir los precios.
- Cotizar y Guardar siguen como en HU-17: la tabla solo ayuda a elegir el plan.
- La tabla debe poder leerse con teclado y lector de pantalla (radio por plan).

## Criterios de aceptación
- **Tabla y precios:** CA-FE-29, CA-FE-30, CA-FE-31, CA-FE-32
- **Un solo plan:** CA-FE-33
- Los textos que muestra la pantalla son los del manual (sección 9), sin reescribirlos.
- Los criterios listados están definidos con datos y fechas fijos en `../spec/criterios-de-aceptacion.md`; cada uno es un test automático y esta historia se da por hecha cuando pasan todos.
