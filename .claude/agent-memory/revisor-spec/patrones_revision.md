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
- Etapas con cambios de config/refactor (p. ej. niveles de log, mover records): el implementador no deja fila en `.sdd/decisiones.md` ni `changelog.md` (AGENTS.md); verificar con `git status` si `.sdd/` quedo sin tocar.
- Logs CA-SEG-03: el test usa MockMvc, no un servidor real; loggers de Tomcat (org.apache.coyote) no quedan cubiertos. Los niveles se bajan por logger, no hay filtro general.
- Frontend: los CA solo piden parte de lo que dice frontend.md (p. ej. etapa 10: tabla con total, pero frontend.md pide prima e impuestos debajo); comparar la descripcion del bloque con el HTML, no solo con los CA.
- Constantes "1.00" para empresa sin edad hardcodeada en el servicio (Manual 7.6); revisar si hay parametro.
- Revocacion de JWT por jti (UX8): vigilar logout 204 silencioso con token sin jti, falta de test de purga/jti-null, validador que consulta DB en cada request, y manual/relevamiento sin tecnologia.
