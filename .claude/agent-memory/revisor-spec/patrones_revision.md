---
name: patrones-revision
description: Patrones de error recurrentes vistos al revisar etapas del cotizador (tests que no tocan la tabla, redondeo de entradas, asserts debiles)
metadata:
  type: feedback
---

- Tests unitarios de factores (CA-PRE-06/07) que pasan los tramos hardcodeados en el test: no verifican la tabla cargada aunque el criterio lo exija. Buscar un test que lea `tramo_*`.
- `round2` aplicado a la entrada del cliente (sumaAsegurada) antes de validar/calcular: redondeo temprano; vigilar.
- `jsonPath(...).doesNotExist()` pasa tambien con `null`: no distingue omitir de "factor": null.
- Criterios con datos que no cuadran con el caso base (CA-VAL-17): el implementador ajusta el dato; la correccion de la SPEC la decide el usuario.
- Constantes "1.00" para empresa sin edad hardcodeada en el servicio (Manual 7.6); revisar si hay parametro.
