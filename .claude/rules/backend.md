---
paths:
  - "backend/**"
---

# Backend (Java 21 + Spring Boot 4 + Maven)

La SPEC manda: `.sdd/spec/backend.md`, `api.md` y `modelo-de-datos.md`. Acá solo lo que no se puede olvidar.

- Dinero siempre con `BigDecimal` (nunca `double`/`float`); 2 decimales, `HALF_UP`, redondeo solo al final. Sin redondeo a miles.
- Hora siempre desde un `Clock` inyectado (zona `America/Argentina/Buenos_Aires`). Prohibido `LocalDate.now()` y `Instant.now()` sin reloj.
- El servidor siempre recalcula; nunca confía en un precio que venga del cliente.
- Cotización inmutable; la póliza no copia datos de la cotización.
- Constantes de negocio desde la tabla `parametro`, no hardcodeadas.
- Configuración en `application*.properties` leyendo variables de entorno; perfiles `local` y `test`. Sin secretos en el repositorio.
- Logs: nunca datos sensibles (contraseñas, tokens, documentos).
- Contraseñas con BCrypt. Sesión JWT de 8 h, sin bloqueo de cuenta.
- "Mis cotizaciones" siempre paginado (página base 0, tamaño 20 por defecto, máximo 100; mayor → 400 `PARAMETRO_INVALIDO`).
- Tests: un test por criterio `CA-xxx-nn`, nombrado con el código de la regla (`rejectsExpiredQuote_E3()`). Integración con Testcontainers; arquitectura con ArchUnit.
- `.env.example` (sin datos sensibles) sí se puede editar y se versiona como plantilla; el `.env` real lo completa el usuario a mano.
- Comandos desde `backend/`: `./mvnw test`, `./mvnw compile`.
