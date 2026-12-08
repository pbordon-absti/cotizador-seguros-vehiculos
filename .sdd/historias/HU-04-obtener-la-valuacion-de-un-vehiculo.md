# HU-04 — Obtener la valuación de un vehículo

**Reglas del manual que cubre:** S1, S2, S3, S4, S6, V2
**Tipo:** Backend
**Estado:** implementada (etapa 6)
**Ejemplo / referencia de prueba:** CA-VAL-01 (Gol Base 2018: sugerida 10.800.000)

## Objetivo
Exponer `GET /valuacion` que, dada una versión y un año de fabricación, devuelve la suma asegurada sugerida y su rango mínimo–máximo.

## Sistema involucrado
- Módulo `pricing` (funciones puras) invocado desde `cotizacion` (`backend.md` 2.1 y 4.2)
- Tablas `version`, `modelo`, `parametro`

## Mapeo de datos (origen -> destino)
- `version.valor_0km` -> `valor0km`
- año actual (Clock) − `anio` -> `antiguedad`
- `valor0km × (1 − DEPRECIACION_ANUAL × antiguedad)`, con piso `valor0km × PISO_VALUACION` -> `sugerida`
- `SUMA_MIN_PCT × sugerida` -> `minima`; `SUMA_MAX_PCT × sugerida` -> `maxima`

## Parámetros
- `versionId` (query, obligatorio)
- `anio` (query, obligatorio): año de fabricación, de 2010 al año actual

## Respuestas posibles
- 200: `{valor0km, antiguedad, sugerida, minima, maxima}`
- 400 `PARAMETRO_INVALIDO`: año fuera de rango o modelo no disponible ese año
- 401 `NO_AUTENTICADO`
- 404 `VERSION_NO_ENCONTRADA`
- 422 `SIN_VALUACION`: la versión no tiene valor 0 km

## Consideraciones
- **No se redondea a miles** (Relev. #39): solo 2 decimales (`backend.md` 4.2).
- El año es el de fabricación, no el de patentamiento (V2).
- El piso del 30 % se alcanza con 14 años de antigüedad.
- Contrato: `api.md` 2.

## Criterios de aceptación
- **Ejemplo del manual, piso y año en curso:** CA-VAL-01, CA-VAL-02, CA-VAL-03, CA-VAL-04, CA-VAL-05
- **Sin redondeo a miles (Caso 5) y Full = Base × 1,15:** CA-VAL-06, CA-VAL-07
- **Errores:** CA-VAL-08, CA-VAL-09, CA-VAL-10
- Cada error de "Respuestas posibles" devuelve el código indicado, con el mensaje exacto del manual (`api.md` 4).
- Los criterios listados están definidos con datos y fechas fijos en `../spec/criterios-de-aceptacion.md`; cada uno es un test automático y esta historia se da por hecha cuando pasan todos.
