# HU-16 — Nueva cotización: bloque Vehículo

**Reglas del manual que cubre:** V1, V3, V4, V5, Manual 5.2
**Tipo:** Frontend
**Estado:** implementada (etapa 5)
**Ejemplo / referencia de prueba:** CA-FE-07 (cambiar el año vacía marca, modelo y versión)

## Objetivo
Construir el Bloque 2: tipo, año, marca, modelo, versión, uso y patente, con listas que se filtran en cascada y se vacían al cambiar un campo del que dependen.

## Sistema involucrado
- Angular 20: `features/cotizaciones/nueva` (`frontend.md` 1 y 2)
- `GET /catalogo/*` (HU-03)

## Mapeo de datos (origen -> destino)
- Tipo -> `tipo` de marcas, modelos y usos
- Año (2010–año actual) -> `anio`
- Marca elegida -> `marcaId`
- Modelo elegido -> `modeloId`
- Versión elegida -> `versionId` del pedido de cotización
- Uso -> `tipoUso`; patente -> `patente`

## Parámetros
- Tipo, año, marca, modelo, versión, uso y patente: todos obligatorios, en ese orden

## Respuestas posibles
- Listas con las opciones válidas de la API
- Patente con formato incorrecto: "La patente debe tener el formato ABC123"

## Consideraciones
- Qué se vacía al cambiar cada campo: tabla de `frontend.md` 2 (D-24).
- Los años van de 2010 al año actual (17 opciones en 2026); los usos se limitan al tipo.
- La patente nunca se vacía por cambios de otros campos.
- La validación del formulario no reemplaza la del servidor.

## Criterios de aceptación
- **Años, cascada y usos:** CA-FE-06, CA-FE-07, CA-FE-08, CA-FE-09
- Los textos que muestra la pantalla son los del manual (sección 9), sin reescribirlos.
- Los criterios listados están definidos con datos y fechas fijos en `../spec/criterios-de-aceptacion.md`; cada uno es un test automático y esta historia se da por hecha cuando pasan todos.
