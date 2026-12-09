# Cotizador de seguros de vehículos — Seguros Argentinos S.A.

Aplicación web para que los productores coticen seguros de vehículos, comparen planes, guarden cotizaciones, emitan pólizas y descarguen los PDF. Construida con **SDD (Spec-Driven Development)**: la SPEC es la fuente de verdad y el código y los tests salen de ella.

## Video del cotizador

Recorrido completo de la aplicación funcionando, con locución (6 min 27 s): ingreso, cliente, vehículo, comparación de planes, cotización, PDF, emisión y póliza.

https://github.com/user-attachments/assets/ba567163-0798-4565-b39c-b11d3820a4a6

> El reproductor de arriba usa una copia liviana (720p, 7,7 MB). El video en calidad completa (1080p, 21 MB) está en [`motor-video-voz/salida/cotizador.mp4`](motor-video-voz/salida/cotizador.mp4).

## Qué hace

- **Ingreso** con usuario y contraseña, y listado de "Mis cotizaciones" con paginador.
- **Nueva cotización** en tres bloques: cliente (por CUIT o DNI), vehículo (marca, modelo, versión, uso, patente) y suma asegurada con plan.
- **Comparación de planes** con sus coberturas y el desglose del precio (prima, impuestos y total mensual).
- **Guardado** de la cotización y **detalle** con descarga en PDF.
- **Emisión de la póliza** con validación de la fecha de emisión, y descarga de su PDF.

## Stack

| Capa | Tecnología |
|---|---|
| Frontend | Angular 20 (`frontend/`), componentes `@allianz/ng-aquila` |
| Backend | Java 21 + Spring Boot 4 con Maven (`backend/`), Flyway |
| Base de datos | PostgreSQL 16 con Docker (`docker-compose.yml`) |

Puertos: backend **8080**, frontend **4200**, PostgreSQL **5432**.

## Cómo levantarlo

Requisitos: JDK 21 (sirve cualquiera del 21 al 25), Node con Angular CLI 20 y Docker.

1. Copiar `.env.example` a `.env` y completar la contraseña de la base (el `.env` no se versiona).
2. Base de datos:
   ```bash
   docker compose up -d
   ```
3. Backend (desde `backend/`):
   ```bash
   ./mvnw spring-boot:run
   ```
   Salud: <http://localhost:8080/actuator/health>
4. Frontend (desde `frontend/`):
   ```bash
   npm install
   ng serve
   ```
   Aplicación: <http://localhost:4200>

Los datos de prueba (usuarios, clientes, catálogo) están en `.sdd/spec/datos-iniciales.md`.

## Tests

| Qué | Comando |
|---|---|
| Backend | `./mvnw test` (desde `backend/`) |
| Frontend | `ng test` (desde `frontend/`) |
| Build del frontend | `ng build` |
| Todos | `python .claude/scripts/correr_todos_los_tests.py` |

Cada test lleva el código de su regla o criterio de aceptación (por ejemplo `rejectsExpiredQuote_E3()`).

## Cómo está organizado el proyecto

```
backend/            API REST (Spring Boot)
frontend/           Aplicación Angular
docker-compose.yml  PostgreSQL 16
motor-video-voz/    Motor que genera los videos con voz a partir de la app
.sdd/               Documentación y SPEC (fuente de verdad)
.claude/            Reglas, skills, agentes y hooks de Claude Code
```

### Documentación (`.sdd/`)

| Qué | Dónde |
|---|---|
| Decisiones del negocio | `.sdd/relevamiento/relevamiento.md` |
| Qué hace el sistema (reglas C1…E10) | `.sdd/manual-funcional/manual-funcional.md` |
| Historias de usuario | `.sdd/historias/` |
| Cómo se construye (índice de la SPEC) | `.sdd/spec/README.md` |
| Criterios de aceptación (CA-xxx-nn) | `.sdd/spec/criterios-de-aceptacion.md` |
| Etapas de construcción | `.sdd/spec/etapas.md` |
| Decisiones y cambios | `.sdd/decisiones.md`, `.sdd/changelog.md` |
| Preguntas abiertas | `.sdd/pendientes.md` |

## Metodología

Flujo: **relevamiento → manual funcional → historias → SPEC → código y tests**. Un cambio de negocio entra primero por el relevamiento y baja en orden.

La construcción fue **por etapas** (11 etapas más el cierre con prueba exploratoria): proyecto base, datos iniciales, ingreso y seguridad, clientes, catálogo y planes, valuación, cálculo de precio, cotizaciones, pólizas, comparación de planes y documentos PDF. Una etapa termina cuando pasan todos sus criterios como tests, la app arranca de verdad y el revisor no marca desvíos.

Reglas de trabajo: [`CLAUDE.md`](CLAUDE.md) y [`AGENTS.md`](AGENTS.md).

## Regenerar el video

El video lo arma `motor-video-voz/` a partir de un guion (`proyecto.cotizador.json`) que maneja la app real en un navegador. Ver [`motor-video-voz/README.md`](motor-video-voz/README.md).
