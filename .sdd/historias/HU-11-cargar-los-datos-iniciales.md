# HU-11 — Cargar los datos iniciales

**Reglas del manual que cubre:** Manual 4, C7, V4, V5
**Tipo:** Backend
**Estado:** implementada (etapa 2)
**Ejemplo / referencia de prueba:** CA-DAT-01

## Objetivo
Dejar listas, al arrancar el sistema, las migraciones que cargan los datos precargados: productores, clientes, ubicaciones, zonas, usos, planes, tramos, parámetros y catálogo de vehículos.

## Sistema involucrado
- Migraciones Flyway `V1__esquema.sql`, `V2__catalogo.sql`, `V3__datos_demo.sql` (`modelo-de-datos.md` 3)
- PostgreSQL

## Mapeo de datos (origen -> destino)
- `datos-iniciales.md` -> filas de cada tabla, con los mismos `id`
- Contraseña de demo de cada productor -> `productor.password_hash` (BCrypt; nunca en claro)
- Valor Base × 1,15 -> `version.valor_0km` de cada versión Full, ya calculado
- CUIT -> `cliente.numero_documento` normalizado a 11 dígitos

## Parámetros
- No hay parámetros: se ejecutan al iniciar la base.

## Respuestas posibles
- Migración aplicada: la base queda con los conteos de `datos-iniciales.md`
- Si falla una migración, el arranque se detiene y no queda un estado a medias

## Consideraciones
- Los productores, clientes y catálogos no se administran desde el sistema (Relev. #2, #3): estas migraciones son la única forma de cargarlos.
- Todo es ficticio.
- Datos de contacto de los clientes y ids fijos: decisiones D-25 y D-26 (DEC-024).
- Los fixtures de pruebas (menores de edad, versión sin valuación) **no** se cargan acá (`datos-iniciales.md` 10).

## Criterios de aceptación
- **Carga completa:** CA-DAT-01, CA-DAT-02, CA-DAT-03, CA-DAT-04, CA-DAT-05, CA-DAT-06, CA-DAT-07
- Cada error de "Respuestas posibles" devuelve el código indicado, con el mensaje exacto del manual (`api.md` 4).
- Los criterios listados están definidos con datos y fechas fijos en `../spec/criterios-de-aceptacion.md`; cada uno es un test automático y esta historia se da por hecha cuando pasan todos.
