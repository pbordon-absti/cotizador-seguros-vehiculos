# Usar este marco en otro proyecto

1. Copiar la carpeta `marco/` a `<proyecto>/.sdd/marco/`.
2. Crear las carpetas de trabajo:
   ```
   mkdir -p .sdd/relevamiento .sdd/manual-funcional .sdd/historias .sdd/spec
   ```
3. Copiar `.sdd/marco/CLAUDE.plantilla.md` a la raíz como `CLAUDE.md` y completar nombre del proyecto, cliente e idioma.
4. Copiar cada plantilla a su carpeta, sin las dos primeras cifras del nombre:
   - `plantillas/01-relevamiento.md` → `.sdd/relevamiento/relevamiento.md`
   - `plantillas/02-manual-funcional.md` → `.sdd/manual-funcional/manual-funcional.md` (cuando el relevamiento esté validado)
   - `plantillas/03-historia.md` → `.sdd/historias/HU-nn.md` (cuando el manual esté validado)
   - `plantillas/04-spec.md` → carpeta `.sdd/spec/` (un archivo por responsabilidad; ver la plantilla)
   - `plantillas/05-pendientes.md` → `.sdd/pendientes.md` (desde el primer día)
5. Dejar las fuentes originales del cliente (emails, documentos) en la raíz o en `.sdd/fuentes/`, sin modificar, y citarlas en el relevamiento.
6. Empezar por el relevamiento. Regla central: **no inventar**; lo no definido va a Pendientes.

## Qué NO copiar entre proyectos
Los contenidos de `relevamiento/`, `manual-funcional/`, `historias/` y `spec/` son del proyecto. Lo reutilizable es solo `marco/`.
