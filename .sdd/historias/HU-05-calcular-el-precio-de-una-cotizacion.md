# HU-05 — Calcular el precio de una cotización

**Reglas del manual que cubre:** C1, C5, V1, V2, V3, V4, V5, V6, V7, S5, P1, P3, Manual 7
**Tipo:** Backend
**Estado:** implementada (etapa 7)
**Ejemplo / referencia de prueba:** CA-PRE-01 (Caso 1: prima 46.332,00; total 56.061,72)

## Objetivo
Exponer `POST /cotizaciones/calcular`: valida los datos, calcula la prima mensual con su desglose y la devuelve **sin guardar nada**.

## Sistema involucrado
- Módulos `cotizacion`, `cliente`, `catalogo` y `pricing` (`backend.md` 2.1, 3 y 4)
- Tablas `cliente`, `ubicacion`, `zona`, `version`, `tipo_uso`, `plan`, `tramo_antiguedad`, `tramo_edad`, `parametro`

## Mapeo de datos (origen -> destino)
- `tipoDocumento` + `numeroDocumento` -> cliente (edad, zona)
- `zona.factor` -> `factorGeografico`; `tipo_uso.factor` -> `factorUso`
- `tramo_antiguedad.factor` (por antigüedad) -> `factorAntiguedad`; `tramo_edad.factor` (por edad; 1,00 si es empresa) -> `factorEdad`
- `plan.tasa_mensual` -> `tasaMensual`
- `sumaAsegurada × tasa × los 4 factores` -> `primaMensual` (redondeada a 2 decimales al final)
- `primaMensual × IMPUESTO_PCT` -> `impuestos`; `primaMensual + impuestos` -> `totalMensual`
- Se descartan: cualquier campo del pedido que no esté en la lista de parámetros (se ignoran)

## Parámetros
- `tipoDocumento` (body, obligatorio): `DNI` o `CUIT`
- `numeroDocumento` (body, obligatorio): el CUIT puede llevar guiones
- `tipoVehiculo` (body, obligatorio): `AUTO`, `MOTO`, `CAMIONETA` o `CAMION`
- `anioFabricacion` (body, obligatorio): de 2010 al año actual
- `versionId` (body, obligatorio): id de la versión
- `tipoUso` (body, obligatorio): código del uso (ej. `PARTICULAR`)
- `patente` (body, obligatorio): formato ABC123; se guarda en mayúsculas
- `plan` (body, obligatorio): `RC`, `TERCEROS_COMPLETO` o `TODO_RIESGO`
- `sumaAsegurada` (body, obligatorio): dentro del rango mínimo–máximo

## Respuestas posibles
- 400 `CAMPO_OBLIGATORIO`: falta un campo obligatorio (campo en `campo`)
- 400 `DOCUMENTO_INVALIDO`: DNI o CUIT con formato incorrecto
- 400 `PATENTE_INVALIDA`: la patente no es 3 letras y 3 números
- 400 `PARAMETRO_INVALIDO`: año, tipo de vehículo, versión, modelo no disponible ese año, uso no permitido o plan inexistentes
- 401 `NO_AUTENTICADO`: falta el token o está vencido
- 404 `CLIENTE_NO_ENCONTRADO`: el documento no corresponde a ningún cliente
- 404 `VERSION_NO_ENCONTRADA`: la versión no existe
- 422 `CLIENTE_MENOR_DE_EDAD`: persona con menos de 18 años el día de hoy
- 422 `SIN_VALUACION`: la versión no tiene valor 0 km
- 422 `SUMA_FUERA_DE_RANGO`: la suma asegurada queda fuera de [mínimo, máximo]

## Consideraciones
- Orden de validación: `backend.md` 3 (D-12); se corta en el primer error.
- El servidor ignora importes que venga del cliente; solo recibe `sumaAsegurada` (D-04).
- Fórmula y redondeo: `backend.md` 4.3. Desglose: `api.md` 2.
- Una cotización tiene un solo vehículo (V7). No hay coberturas adicionales ni franquicias (P3).
- El mismo pedido y las mismas validaciones sirven para guardar (HU-06).

## Criterios de aceptación
- **Ejemplos resueltos del manual:** CA-PRE-01, CA-PRE-02, CA-PRE-03
- **No guarda:** CA-PRE-04
- **Redondeo, factores y tasas:** CA-PRE-05, CA-PRE-06, CA-PRE-07, CA-PRE-08, CA-PRE-09, CA-PRE-10
- **P2, P3 y V2:** CA-PRE-11, CA-PRE-12, CA-PRE-13
- **Validaciones (edad, año, tipo, uso, patente, suma, plan, obligatorios):** CA-VAL-11, CA-VAL-12, CA-VAL-13, CA-VAL-14, CA-VAL-15, CA-VAL-16, CA-VAL-17, CA-VAL-18, CA-VAL-19, CA-VAL-20, CA-VAL-21, CA-VAL-22, CA-VAL-23, CA-VAL-24, CA-VAL-25, CA-VAL-26, CA-VAL-27, CA-VAL-28, CA-VAL-29, CA-VAL-30, CA-VAL-31, CA-VAL-32, CA-VAL-33
- **Orden de validación:** CA-VAL-34, CA-VAL-35, CA-VAL-36
- Cada error de "Respuestas posibles" devuelve el código indicado, con el mensaje exacto del manual (`api.md` 4).
- Los criterios listados están definidos con datos y fechas fijos en `../spec/criterios-de-aceptacion.md`; cada uno es un test automático y esta historia se da por hecha cuando pasan todos.
