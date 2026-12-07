# Problemas y cómo se resolvieron

Cada error repetido es una regla, un hook o un criterio que falta. Acá se anota **dónde nació** el problema y **dónde se corrigió** (no solo el código).

Dónde nace un error → qué se hace:

| Síntoma | Dónde nació | Qué hacer |
|---|---|---|
| Un detalle puntual (un texto, un campo) | Ejecución | Pedir el cambio en la misma sesión |
| Interpretó mal algo ambiguo | SPEC poco clara | Aclarar la SPEC (con el usuario), volver al último commit bueno y reejecutar la etapa |
| Ignoró una convención del equipo | `CLAUDE.md` o rules | Agregar o corregir la regla y reejecutar |
| Cada arreglo rompe otra cosa | Base mal armada | Dejar de emparchar: volver atrás y regenerar |

Corregir (la SPEC decía lo correcto y no se cumplió) o rehacer (la definición estaba mal): si hay que rehacer mucho de etapas anteriores, conviene arrancar de cero después de corregir la SPEC.

| Fecha | Etapa | Problema | Dónde nació | Dónde se corrigió |
|---|---|---|---|---|
| — | — | (sin registros todavía) | — | — |
