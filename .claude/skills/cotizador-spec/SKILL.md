---
name: cotizador-spec
description: Implementa, modifica o verifica el cotizador de seguros de vehículos (Angular 20 + Spring Boot 4 + PostgreSQL) siguiendo la SPEC del proyecto. Usar al escribir código, tests, migraciones o endpoints del cotizador, al revisar si algo cumple una regla del manual (C1…E10) o un criterio de aceptación (CA-xxx-nn), o al cambiar una regla de negocio.
---

# Cotizador — cómo trabajar con la SPEC

La SPEC es la carpeta `.sdd/spec/`. Empezá por `.sdd/spec/README.md` (índice) y leé los archivos que toquen a tu tarea **completos** antes de escribir código. Esta skill no los reemplaza: dice cómo usarlos.

| Si vas a tocar… | Leé |
|---|---|
| Tablas, migraciones | `modelo-de-datos.md`, `datos-iniciales.md` |
| Rutas, cuerpos, errores (backend **y** frontend) | `api.md` (único contrato) |
| Cálculos, validaciones, estados, numeración, emisión, seguridad | `backend.md` |
| Pantallas Angular | `frontend.md` |
| Cualquier cosa: qué significa "terminado" | `criterios-de-aceptacion.md` |

## Cadena de documentos (de arriba hacia abajo, no se salta ninguna)

1. `.sdd/relevamiento/relevamiento.md` — decisiones (#1…#43).
2. `.sdd/manual-funcional/manual-funcional.md` — reglas C1…E10, cálculo, estados, mensajes.
3. `.sdd/spec/` — cómo se construye y cuándo está bien.
4. Código y tests.

## Autoridad y registro (obligatorio)

- **El usuario decide todo.** Ante cualquier elección que no esté escrita, **preguntale** antes de avanzar. No inventes.
- Al terminar una tarea que cambie documentos o código, actualizá `.sdd/decisiones.md` y `.sdd/changelog.md` (ver `AGENTS.md`). Lo que propongas y el usuario no aprobó queda como *Propuesta*.

## Reglas que no se rompen

- **No inventar.** Si algo no está en el manual ni en la SPEC, no se completa por criterio propio: se anota en `.sdd/pendientes.md` (PEN-37 en adelante) y se pregunta.
- **Un cambio de negocio empieza en el relevamiento**, baja al manual y recién después a la SPEC y al código. Nunca al revés.
- **Si cambia el comportamiento, primero se actualizan la SPEC y sus criterios de aceptación; después el código.**
- **Mensajes:** texto exacto del manual (sección 9). No reescribirlos.
- **Dinero:** `BigDecimal`, `HALF_UP`; redondeo solo a 2 decimales y solo al final, **nunca a miles**. Prohibido `double`.
- **Fechas:** todo "hoy" sale del `Clock` inyectado (zona Buenos Aires). Prohibido `LocalDate.now()` suelto.
- **El servidor recalcula;** el frontend nunca calcula.
- **La cotización es inmutable;** solo cambia su estado. La póliza no copia datos: los lee de la cotización.
- **Cada productor ve solo lo suyo:** consulta ajena = 404, igual que inexistente.
- **Constantes de negocio** (21 %, 15 días, 30 días, 18 años, 2010, 5 %, 30 %, 80 %, 120 %, tamaño de página) en la tabla `parametro`, no en el código.
- **Logs:** nunca datos sensibles, en ningún nivel.
- **Configuración:** Java con archivos `.properties` que leen variables de entorno; Angular con `.env` (solo valores públicos).

## Orden de construcción recomendado

1. Migraciones Flyway con el esquema y los datos (`modelo-de-datos.md`, `datos-iniciales.md`): CA-DAT.
2. `pricing` como funciones puras + los criterios CA-PRE y CA-VAL-01…10. **Es el corazón: no se avanza si no pasan.**
3. `cliente` (DNI/CUIT, edad) y `catalogo` (cascada tipo → año → marca → modelo → versión): CA-CLI, CA-CAT.
4. `numeracion`, luego `cotizacion` (calcular, guardar, listar paginado, detalle, vencimiento): CA-VAL-11…36, CA-COT.
5. `poliza` (emisión transaccional y concurrente): CA-EMI, CA-POL.
6. `auth` y transversales: CA-AUT, CA-SEG.
7. Frontend por pantallas, en el orden del recorrido: CA-FE.

## Cómo se escribe cada test

1. Cada criterio de `criterios-de-aceptacion.md` es **un** test; usá **el nombre de la columna *Prueba*** (`rejectsExpiredQuote_E3()`). El sufijo es el código de la regla.
2. Escribí el test primero con los datos y fechas fijos del criterio, verlo fallar, implementar, verlo pasar.
3. Citá la regla en el código que la implementa (`// E3`).
4. Los valores esperados salen del criterio. No los recalcules "a ojo" ni los ajustes para que pasen: si un valor parece mal, se pregunta al usuario.

## Antes de dar algo por terminado

- [ ] Cada criterio de las secciones que tocaste existe como test, con su nombre, y pasa.
- [ ] Cada código de error de `api.md` (sección 4) tiene un test de API con su HTTP y mensaje exactos.
- [ ] Las pruebas de arquitectura (`backend.md` 2.1) pasan: `pricing` no depende de nadie.
- [ ] No quedó ningún importe calculado en el frontend ni ningún `double`.
- [ ] Si se cambió una regla: relevamiento, manual y SPEC (incluidos los criterios) quedaron coherentes.
- [ ] `decisiones.md` y `changelog.md` actualizados.

## Estado de las decisiones

Las decisiones ◆ (Relev. #36 a #43: día 15, listado con estado real, 29/02 con validación de bisiesto, redondeo solo a 2 decimales, 18 años, sin listado de pólizas, sesión de 8 h, listado paginado de 20 en 20 y máximo 100, Spring Boot 4 y Angular 20) son del usuario y están **a confirmar con el cliente**. Se implementan como están escritas; si el cliente decide otra cosa, cambia primero el relevamiento.
