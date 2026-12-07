---
description: Chequea si se cumplen los criterios de aceptación de una sección (p. ej. CA-COT) o historia (HU-nn). Solo informa.
argument-hint: [CA-XXX | HU-nn]
disable-model-invocation: true
---

Verificá el cumplimiento de **$ARGUMENTS** sin modificar nada.

1. Listá los criterios `CA-` que corresponden (de `.sdd/spec/criterios-de-aceptacion.md`; si es `HU-nn`, los que cita esa historia).
2. Corré `python .claude/scripts/correr_todos_los_tests.py` y asociá cada criterio a su test.
3. Delegá en `revisor-spec` la comparación del código contra esos criterios. Pasale **solo** los criterios y las rutas relevantes, no documentos enteros.
4. Informá una tabla: criterio → test → estado (cumple / falla / sin test / no implementado).

No corrijas nada ni toques la SPEC. Los desvíos se los informás al usuario, que decide.
