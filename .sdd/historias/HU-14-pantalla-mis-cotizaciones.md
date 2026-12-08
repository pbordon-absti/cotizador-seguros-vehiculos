# HU-14 — Pantalla Mis cotizaciones

**Reglas del manual que cubre:** Manual 5.5
**Tipo:** Frontend
**Estado:** implementada (etapa 8 y CA-FE-28)
**Ejemplo / referencia de prueba:** CA-FE-22

## Objetivo
Construir `/cotizaciones`: el listado paginado de las cotizaciones del productor, de la más reciente a la más antigua, con acceso al detalle y botón Nueva cotización.

## Sistema involucrado
- Angular 20: `features/cotizaciones` (`frontend.md` 1)
- `GET /cotizaciones` (HU-08)

## Mapeo de datos (origen -> destino)
- `contenido[].numero`, `creadaEn`, `cliente`, `vehiculo` (tipo, marca, modelo), `plan`, `totalMensual`, `estado` -> columnas de la tabla
- Fila -> clic lleva a `/cotizaciones/:id`
- `totalPaginas`, `page`, `size` -> paginador

## Parámetros
- Número de página (por defecto la primera)
- Tamaño de página (por defecto 20; el usuario puede subir hasta 100)

## Respuestas posibles
- Éxito: tabla con paginador
- Sin cotizaciones: mensaje "Todavía no tenés cotizaciones" y sin paginador (Relev. #45)
- 401: vuelve a `/login`

## Consideraciones
- Es la pantalla por defecto después de ingresar.
- Muestra el estado tal como lo devuelve la API (ya real, Relev. #37).
- El orden lo define el servidor; la pantalla no reordena.
- Importes con formato argentino (punto de miles, coma decimal).

## Criterios de aceptación
- **Listado y paginador:** CA-FE-22, CA-FE-23, CA-FE-24
- **Sin cotizaciones:** CA-FE-28
- Los textos que muestra la pantalla son los del manual (sección 9), sin reescribirlos.
- Los criterios listados están definidos con datos y fechas fijos en `../spec/criterios-de-aceptacion.md`; cada uno es un test automático y esta historia se da por hecha cuando pasan todos.
