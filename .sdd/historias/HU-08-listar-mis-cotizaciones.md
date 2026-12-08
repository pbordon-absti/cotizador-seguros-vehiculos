# HU-08 — Listar mis cotizaciones

**Reglas del manual que cubre:** Q5, Manual 5.5, 8.1
**Tipo:** Backend
**Estado:** implementada (etapa 8)
**Ejemplo / referencia de prueba:** CA-COT-16 (Ana con 25 cotizaciones: 20 en la página 0)

## Objetivo
Exponer `GET /cotizaciones` con las cotizaciones del productor ingresado, paginadas, de la más reciente a la más antigua y con su estado real.

## Sistema involucrado
- Módulo `cotizacion` (`backend.md` 5)
- Tabla `cotizacion` (índice por productor y fecha)

## Mapeo de datos (origen -> destino)
- `cotizacion.id`, `numero`, `creada_en`, `total_mensual`, `estado` -> mismos campos de cada elemento
- Cliente (nombre o razón social) -> `cliente`; versión -> `vehiculo.tipo`, `marca`, `modelo`; plan -> `plan`
- Total de filas / tamaño de página -> `totalElementos`, `totalPaginas`

## Parámetros
- `page` (query, opcional, por defecto 0): número de página desde 0
- `size` (query, opcional, por defecto 20): entre 1 y 100

## Respuestas posibles
- 200: `{contenido, page, size, totalElementos, totalPaginas}`
- 400 `PARAMETRO_INVALIDO`: `size` mayor a 100 o menor a 1, o `page` negativo (`campo` indica cuál)
- 401 `NO_AUTENTICADO`

## Consideraciones
- Solo cotizaciones del productor del token (Q5). Orden fijo: `creada_en` descendente y, si empatan, `id` descendente.
- Antes de listar se pasan a `EXPIRED` **todas** las vencidas del productor, no solo las de la página (Relev. #37, ◆; `backend.md` 5).
- Una página fuera de rango devuelve `contenido` vacío con 200.
- Paginación: Relev. #43 (◆) y D-23; contrato: `api.md` 2.

## Criterios de aceptación
- **Solo las propias:** CA-COT-15
- **Paginación y orden:** CA-COT-16, CA-COT-17, CA-COT-18, CA-COT-21
- **Parámetros inválidos:** CA-COT-19, CA-COT-20
- **Estado real:** CA-COT-22, CA-COT-23
- Cada error de "Respuestas posibles" devuelve el código indicado, con el mensaje exacto del manual (`api.md` 4).
- Los criterios listados están definidos con datos y fechas fijos en `../spec/criterios-de-aceptacion.md`; cada uno es un test automático y esta historia se da por hecha cuando pasan todos.
