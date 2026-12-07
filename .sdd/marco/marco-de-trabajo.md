# Marco de trabajo SDD

Fuente: clase "Claude Code — Clase 1" (Sergie Code). Los ejemplos de cupones son del curso, no de este proyecto.

## 1. Tres documentos, tres preguntas distintas

| | Relevamiento | Manual funcional | SPEC |
|---|---|---|---|
| Pregunta | ¿Qué se decidió? | ¿Qué hace el sistema? | ¿Cómo se construye? |
| Lo usa | Analista y negocio | Negocio, QA y desarrollo | Desarrollo y Claude Code |
| Lenguaje | Del negocio | Del negocio | Técnico |
| Contiene | Decisiones, datos y alcance | Pantallas, reglas, cálculos y estados | Modelo, API, arquitectura y criterios |
| Es la entrada de | El manual funcional | La SPEC | El código y los tests |

## 2. El mismo dato, en los tres niveles

Decisión → comportamiento → implementación. Ejemplo del curso:

- **Relevamiento:** los cupones de descuento vencen a los 7 días corridos.
- **Manual funcional:** Regla D3: un cupón vence 7 días corridos después de emitirse. Si está vencido, se muestra "El cupón está vencido" y no se aplica.
- **SPEC:** `coupons.expires_at = issued_at + 7 días`. `POST /api/orders` con cupón vencido → `409 COUPON_EXPIRED`.

## 3. El manual describe el qué, nunca el cómo

Prueba: ¿lo puede leer y aprobar alguien del negocio que no sabe programar?

- **Habla de:** actores y qué puede hacer cada uno; pantallas y recorrido del usuario; reglas, cálculos y estados; mensajes que ve el usuario.
- **No habla de:** endpoints y JSON; tablas y columnas; frameworks, clases y librerías; arquitectura.

## 4. Anatomía de un manual funcional

1. Objetivo y alcance — qué resuelve y qué queda afuera
2. Actores — quién usa el sistema
3. Recorrido — pantalla por pantalla, en orden
4. Reglas numeradas — por tema, con código propio
5. Cálculos — fórmula y ejemplos resueltos
6. Estados — qué estados hay y cuándo cambian
7. Mensajes — qué ve el usuario en cada caso
8. Glosario — el vocabulario del negocio

## 5. Una regla numerada se puede seguir hasta el test

Manual funcional (regla) → SPEC (validación + error) → Test.
Ejemplo del curso: "un cupón vence 7 días corridos después de emitirse" → validación al aplicar el cupón y error `COUPON_EXPIRED` → test `rejectsExpiredCoupon_D3()` que falla si la regla se rompe.

Los ejemplos de cálculo resueltos del manual son los primeros casos de prueba: ya tienen el resultado esperado.

## 6. El manual se valida antes de pasar a la SPEC

- [ ] Lo revisó y aprobó alguien del negocio
- [ ] No quedan preguntas abiertas ni supuestos
- [ ] Cada regla tiene su código
- [ ] Los cálculos tienen ejemplos resueltos
- [ ] El fuera de alcance está escrito
- [ ] No hay tecnología en el texto

Corregir un párrafo es mucho más barato que corregir un módulo.

## 7. Extensión: historias de usuario (no viene de la clase)

Agregado para dividir el trabajo; no reemplaza al manual. Va entre el manual y la SPEC. Formato ticket, tomado del que usa el equipo:

1. Título (acción + objeto) y ejemplo / referencia de prueba
2. Objetivo
3. Sistema involucrado
4. Mapeo de datos (origen -> destino)
5. Parámetros
6. Respuestas posibles (código y condición)
7. Consideraciones (incluye preguntas abiertas)
8. Criterios de aceptación

- A diferencia del relevamiento y el manual, la historia sí menciona tecnología: es su formato.
- Una historia es válida solo si apunta a reglas del manual. Sin regla de origen, está inventando requisitos.
- Los criterios de aceptación se verifican con tests.
- Orden y agrupamiento en etapas: lo define el cliente, no se decide por criterio propio.
- Trazabilidad: decisión (relevamiento) -> regla (manual) -> historia -> SPEC -> test.

## 8. Guía de preguntas del relevamiento

Formato usado para relevar: preguntas ordenadas por tema, con código (A, C, V, P, Q, D…) que luego coincide con el documento de preguntas y respuestas.

## 9. La SPEC: partida por responsabilidad y con criterios de aceptación

La SPEC **no inventa reglas**: traduce las del manual a decisiones técnicas. En un proyecto chico puede ser un solo archivo; en uno más grande se parte en una carpeta con un archivo por responsabilidad (índice, modelo de datos, datos iniciales, API, backend, frontend, criterios de aceptación). Estructura en `plantillas/04-spec.md`.

- **Un solo contrato de API**, en Markdown (no YAML ni Swagger), que leen backend y frontend.
- **Criterio de aceptación:** caso concreto con datos y fecha fijos y un resultado exacto, que permite decidir sin interpretar si algo está bien. Incluye felices, errores y bordes, cita la regla del manual que verifica y nombra el test que lo prueba. Cada criterio es un test automático; una etapa termina cuando pasan todos.
- **Si cambia el comportamiento, primero se actualiza la SPEC (y sus criterios) y después el código.**
- Cierre de la SPEC: tabla regla → criterios; toda regla del manual debe tener al menos uno.
