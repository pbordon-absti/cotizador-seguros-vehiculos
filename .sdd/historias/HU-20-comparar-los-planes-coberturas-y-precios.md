# HU-20 — Comparar los planes: coberturas y precios

**Reglas del manual que cubre:** P2, P4, P5, P6, Manual 5.2, 6.4
**Tipo:** Backend
**Estado:** implementada (etapa 10)
**Ejemplo / referencia de prueba:** CA-PRE-14 (B1: los tres planes con su precio)

## Objetivo
Que el catálogo de planes devuelva las coberturas de cada plan y que exista un cálculo comparativo que devuelva, de una sola vez, el precio mensual de los tres planes para el mismo cliente, vehículo y suma.

## Sistema involucrado
- Spring Boot: módulos `catalogo` y `cotizacion` (`backend.md`)
- `GET /catalogo/planes` (se amplía) y `POST /cotizaciones/comparar` (nuevo): `api.md` 1 y 2
- Tablas `cobertura` y `plan_cobertura`: `modelo-de-datos.md`

## Mapeo de datos (origen -> destino)
- `cobertura` (código, nombre, descripción, orden) y `plan_cobertura` -> `coberturas[]` de cada plan, con `incluida` verdadero o falso
- Cuerpo de `comparar` = cuerpo de `calcular` sin `plan` -> `planes[]` con `primaMensual`, `impuestos` y `totalMensual` de cada plan, en el orden RC, Terceros completo, Todo riesgo

## Parámetros
- Los mismos campos que `calcular`, salvo `plan` (que `comparar` no pide)

## Respuestas posibles
- 200 con los tres planes y la suma
- 400, 404 y 422: los mismos errores y mensajes que `calcular`, en el mismo orden de validación (sin el paso del plan)
- 401 sin token

## Consideraciones
- `comparar` **no guarda nada** (P6) y reutiliza las mismas funciones de `pricing` que `calcular`: el precio de un plan en `comparar` es exactamente el que daría `calcular` con ese plan.
- Las coberturas y su contenido están en `datos-iniciales.md` (4.1); cambiar la matriz es una migración, no código.
- No hay franquicias, adicionales, descuentos ni plan "recomendado" (relevamiento #47).

## Criterios de aceptación
- **Coberturas del catálogo:** CA-CAT-17, CA-CAT-18
- **Comparar precios:** CA-PRE-14, CA-PRE-15, CA-PRE-16, CA-PRE-17, CA-PRE-18
- Los textos que muestra la pantalla son los del manual (sección 9), sin reescribirlos.
- Los criterios listados están definidos con datos y fechas fijos en `../spec/criterios-de-aceptacion.md`; cada uno es un test automático y esta historia se da por hecha cuando pasan todos.
