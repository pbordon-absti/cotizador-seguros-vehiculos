# Backend — Cotizador

API REST (Spring Boot + JDBC + PostgreSQL). Spec en `.sdd/spec/backend.md`.

## Versiones fijadas

| Componente | Versión |
|---|---|
| Java | 21 (compilado con `java.version=21`; probado con Temurin 21.0.9) |
| Spring Boot | 4.2.0 |
| Maven (wrapper) | el de `mvnw` (generado con Maven 3.9.12) |
| Flyway | 12.11.0 (BOM de Boot; `spring-boot-starter-flyway` + `flyway-database-postgresql`) |
| Driver PostgreSQL | 42.7.14 (BOM de Boot) |
| PostgreSQL | 16 (`postgres:16`) |
| JUnit Jupiter | 6.1.3 (BOM de Boot) |
| Testcontainers | 2.0.5 (BOM de Boot; `testcontainers-postgresql`, `testcontainers-junit-jupiter`, `spring-boot-testcontainers`) |
| ArchUnit | 1.5.1 (`archunit-junit5`) |

Persistencia con Spring JDBC (sin JPA). Paquete base `ar.com.segurosargentinos.cotizador`.

## Configuración

Variables de entorno (plantilla en `../.env.example`): `DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`, `CORS_ORIGIN`, `SESION_HORAS`.
Perfil por defecto `local` (`DB_URL` y `DB_USER` con default no secreto; `DB_PASSWORD` obligatoria). Perfil `test`: PostgreSQL con Testcontainers.

## Comandos (desde `backend/`)

- `./mvnw test` — tests (requiere Docker para Testcontainers)
- `./mvnw compile`
- `./mvnw spring-boot:run` — con la base levantada (`docker compose up -d` en la raíz) y las variables de entorno cargadas

Salud: `GET /actuator/health` (público, sin detalles).

## Notas

- Los tests fijan `-Duser.timezone=America/Argentina/Buenos_Aires` (surefire): en Windows la JVM reporta `America/Buenos_Aires` y PostgreSQL 16 lo rechaza. `CotizadorApplication.main` fija la misma zona.
