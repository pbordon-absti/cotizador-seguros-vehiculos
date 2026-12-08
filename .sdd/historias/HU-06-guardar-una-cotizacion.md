# HU-06 — Guardar una cotización

**Reglas del manual que cubre:** Q1, Q2, Q4, Q6, Q7
**Tipo:** Backend
**Estado:** implementada (etapa 8)
**Ejemplo / referencia de prueba:** CA-COT-01 (B1 guardada: COT-2026-000001, vence 2026-12-04)

## Objetivo
Exponer `POST /cotizaciones`: recalcula con las tarifas actuales y guarda la cotización en estado `CALCULATED`, con todos los valores usados, su número y su vencimiento.

## Sistema involucrado
- Módulo `cotizacion` y `numeracion` (`backend.md` 2.1, 6 y 7)
- Tablas `cotizacion`, `secuencia`

## Mapeo de datos (origen -> destino)
- Pedido (mismos campos que `calcular`) -> `cotizacion.cliente_id`, `version_id`, `anio_fabricacion`, `tipo_uso_codigo`, `patente`, `plan_codigo`, `suma_asegurada`
- Valores calculados -> `valor_0km`, `antiguedad`, `edad_cliente`, `suma_sugerida/minima/maxima`, `tasa_plan`, `factor_*`, `porcentaje_impuesto`, `prima_mensual`, `impuestos`, `total_mensual`
- Productor del token -> `productor_id`
- Secuencia `COT` del año -> `numero` (`COT-AAAA-NNNNNN`)
- Constante `CALCULATED` -> `estado`; ahora -> `creada_en`; hoy + 15 días -> `vence_el`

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
- 201: la cotización guardada (`id`, `numero`, `estado`, `creadaEn`, `venceEl` y el desglose)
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
- La cotización **no se modifica** después: no hay rutas de edición (Q4). Si algo cambia, se crea otra.
- Guarda los valores usados: si cambian las tarifas, la cotización no cambia (Q2).
- La numeración reinicia cada año y no repite con usuarios simultáneos (D-16): `backend.md` 6.
- Mensaje de pantalla: "Cotización [número] guardada" (Manual 9).
- El vencimiento se cuenta desde el día de guardado (día 0), vale hasta el final del día 15 (Relev. #36, ◆).

## Criterios de aceptación
- **Camino feliz, productor y número:** CA-COT-01, CA-COT-02, CA-COT-03
- **Reinicio anual y concurrencia:** CA-COT-04, CA-COT-05
- **Q1: ignora importes del cliente e iguala a `calcular`:** CA-COT-06, CA-COT-07
- **Q2: conserva tarifas:** CA-COT-08
- **Q4: sin edición:** CA-COT-12
- Cada error de "Respuestas posibles" devuelve el código indicado, con el mensaje exacto del manual (`api.md` 4).
- Los criterios listados están definidos con datos y fechas fijos en `../spec/criterios-de-aceptacion.md`; cada uno es un test automático y esta historia se da por hecha cuando pasan todos.
