# SPEC — <NOMBRE DEL PROYECTO>

La SPEC no inventa reglas: traduce a decisiones técnicas las del manual funcional validado. Lenguaje técnico. Es la entrada del código y de los tests.

**En un proyecto chico puede ser un solo archivo; en uno más grande conviene partirla por responsabilidad, en una carpeta `spec/` con estos archivos:**

| Archivo | Contenido |
|---|---|
| `README.md` | Índice, versión, entradas, decisiones técnicas [D-xx], fuera de alcance |
| `modelo-de-datos.md` | Entidades, campos, tipos, relaciones, restricciones, índices |
| `datos-iniciales.md` | Los datos con que arranca el sistema, con identificadores fijos |
| `api.md` | **Un solo contrato** de API en Markdown, que leen backend y frontend: rutas, métodos, cuerpos, respuestas, catálogo de errores y mensajes del manual |
| `backend.md` | Stack, arquitectura, validaciones, cálculos, estados, seguridad, no funcionales, capas de prueba |
| `frontend.md` | Pantallas, rutas, comportamiento |
| `criterios-de-aceptacion.md` | Casos con datos y fechas fijos y resultado exacto (felices, errores, bordes); cada uno cita la regla del manual y nombra su test; al final, la cobertura regla → criterios |

## Contenido mínimo de cada archivo

### README.md
**Versión:** <n> · **Fecha:** <dd/mm/aaaa> · **Entrada:** manual funcional <versión>.
Tabla de archivos, cómo leer (códigos de regla, de criterio, de decisión) y tabla de decisiones técnicas `| ID | Decisión | Dónde |`.

### modelo-de-datos.md
Entidades, campos, tipos, relaciones, restricciones.

### api.md
Por recurso: ruta, método, parámetros, respuesta, errores. Formato de error único.

| Regla (manual) | Dónde se valida | Código / error | HTTP | Mensaje (manual) |
|---|---|---|---|---|

### backend.md
Cálculos: fórmula implementada, sin ejemplos propios (los ejemplos resueltos del manual son criterios de aceptación).

### criterios-de-aceptacion.md
Reglas para escribirlos:
- **Datos y fechas fijos** (un reloj fijo, una base inicial conocida). Nada de "una fecha cualquiera".
- **Resultado exacto**: código, mensaje, importes.
- **Casos felices, errores y bordes** (el día anterior, el día justo, el día siguiente).
- **Cita la regla del manual** que verifica, y **nombra el test automático** que lo prueba.
- Cada criterio se convierte en un test; una etapa está terminada cuando pasan todos.

| ID | Regla | Dado | Cuando | Entonces | Prueba |
|---|---|---|---|---|---|

Cierre: tabla `Regla → criterios` (toda regla del manual tiene al menos uno).

## Decisiones técnicas y preguntas abiertas
| Decisión / pregunta | Estado | Origen |
|---|---|---|
