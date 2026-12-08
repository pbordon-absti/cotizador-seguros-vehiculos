# HU-03 — Consultar el catálogo de vehículos y planes

**Reglas del manual que cubre:** V1, V3, V4, V5, P2, P3
**Tipo:** Backend
**Estado:** implementada (etapa 5)
**Ejemplo / referencia de prueba:** CA-CAT-01 (marcas de AUTO para 2017)

## Objetivo
Exponer las consultas de catálogo que alimentan el formulario: marcas, modelos, versiones, usos permitidos y planes, filtradas como pide el manual.

## Sistema involucrado
- Módulo `catalogo` (`backend.md` 2.1)
- Tablas `marca`, `modelo`, `version`, `tipo_uso`, `uso_permitido`, `plan`

## Mapeo de datos (origen -> destino)
- `marca.id`, `marca.nombre` -> `{id, nombre}`
- `modelo.id`, `modelo.nombre` -> `{id, nombre}`
- `version.id`, `version.nombre` -> `{id, nombre}`
- `tipo_uso.codigo`, `tipo_uso.nombre` -> `{codigo, nombre}`
- `plan.codigo`, `plan.nombre`, `plan.descripcion` -> `{codigo, nombre, descripcion}`
- Se descartan: valores 0 km, factores y tasas (no se exponen en el catálogo)

## Parámetros
- `GET /catalogo/marcas`: `tipo` (query, obligatorio), `anio` (query, obligatorio)
- `GET /catalogo/modelos`: `tipo`, `anio`, `marcaId` (query, obligatorios)
- `GET /catalogo/versiones`: `modeloId` (query, obligatorio)
- `GET /catalogo/usos`: `tipo` (query, obligatorio)
- `GET /catalogo/planes`: sin parámetros

## Respuestas posibles
- 200: lista
- 400 `PARAMETRO_INVALIDO`: tipo desconocido o año fuera de 2010–año actual (`campo`: `tipo` o `anio`)
- 401 `NO_AUTENTICADO`
- 404 `MODELO_NO_ENCONTRADO`: `modeloId` inexistente en versiones

## Consideraciones
- Una marca aparece solo si tiene al menos un modelo disponible para ese año; un modelo, si `disponible_desde` ≤ año (V4).
- Usos y planes: tabla de usos permitidos de `datos-iniciales.md` 3 (V5); los tres planes valen para los cuatro tipos (P2); sin adicionales ni franquicias (P3).
- Estas listas no se paginan (Relev. #43). Contrato: `api.md` 2.

## Criterios de aceptación
- **Cascada por año:** CA-CAT-01, CA-CAT-02, CA-CAT-03, CA-CAT-04, CA-CAT-05, CA-CAT-06
- **Rango de años y tipo:** CA-CAT-07, CA-CAT-08, CA-CAT-09
- **Usos por tipo:** CA-CAT-10, CA-CAT-11, CA-CAT-12, CA-CAT-13
- **Planes:** CA-CAT-14
- **Versiones:** CA-CAT-15, CA-CAT-16
- Cada error de "Respuestas posibles" devuelve el código indicado, con el mensaje exacto del manual (`api.md` 4).
- Los criterios listados están definidos con datos y fechas fijos en `../spec/criterios-de-aceptacion.md`; cada uno es un test automático y esta historia se da por hecha cuando pasan todos.
