# <NOMBRE DEL PROYECTO> — <cliente>

Proyecto trabajado con SDD (Spec-Driven Development). Todo el trabajo vive en `.sdd/`.
El método completo está en `.sdd/marco/marco-de-trabajo.md`; leerlo antes de escribir el manual, las historias o la SPEC. Las plantillas están en `.sdd/marco/plantillas/`.

## Flujo (en orden, no se salta ninguna etapa)

1. `.sdd/relevamiento/` — ¿Qué se decidió? Lenguaje del negocio.
2. `.sdd/manual-funcional/` — ¿Qué hace el sistema? Lenguaje del negocio. Reglas con código propio y ejemplos resueltos.
3. `.sdd/historias/` — ¿En qué partes se divide el trabajo? Historias de usuario en formato ticket (objetivo, sistema, mapeo, parámetros, respuestas, criterios de aceptación) que apuntan a reglas del manual.
4. `.sdd/spec/` — ¿Cómo se construye? Lenguaje técnico. Modelo, API, arquitectura, criterios.
5. Código y tests — cada regla del manual se sigue hasta un test.

Cada etapa es la entrada de la siguiente. No se pasa a la siguiente hasta que la anterior esté validada.

## Reglas de trabajo

- **No inventar.** Lo que no figura en las fuentes va a `.sdd/pendientes.md` (lista única, código PEN-xx); no se completa por criterio propio. En los demás documentos solo se referencia por código.
- Toda decisión cita su fuente.
- Relevamiento y manual funcional **no** mencionan tecnología (las historias sí pueden, es su formato). Prueba: ¿lo puede leer y aprobar alguien del negocio que no sabe programar?
- Una decisión nueva o cambiada se registra primero en el relevamiento y después se baja al resto.
- Si dos fuentes se contradicen, va a Pendientes: no se elige en silencio.
- Una historia que no apunta a una regla del manual no se escribe.
- Idioma de los documentos: <español>.

## Estado actual
<etapa en curso, qué está validado y qué no>
