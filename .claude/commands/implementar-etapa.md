---
description: Implementa una etapa del proyecto (o el cierre) siguiendo la SPEC, con plan confirmado, verificación automática y mensaje de commit propuesto
argument-hint: "[1-9 | cierre]"
disable-model-invocation: true
---

Ejecutá la etapa **$ARGUMENTS** definida en `.sdd/spec/etapas.md`. Una etapa por sesión. El usuario decide: no avances donde se pide su confirmación.

Trabajá siempre desde la **raíz del repositorio** (no hagas `cd` a `backend/` o `frontend/` de forma persistente; así la memoria de los agentes queda en `.claude/agent-memory/` de la raíz). Si `$ARGUMENTS` es `cierre`, andá directo a la sección **Cierre**.

## 0. Entorno
Un hook ya corrió `verificar-entorno` y su informe está en el contexto. Si no aparece, corré `python .claude/skills/verificar-entorno/scripts/verificar_entorno.py`. Si hay **FALLA**, frená e informá.

## 1. Entender
Leé la fila de la etapa en `etapas.md`, sus historias (`.sdd/historias/`), los criterios `CA-` que citan, las reglas del manual y los archivos de `.sdd/spec/` que correspondan. Verificá que las etapas anteriores estén hechas (commits `feat(stage-n)`).

Si la SPEC y el manual se contradicen o falta información: **frená y preguntale al usuario**; no inventes. Lo que quede abierto va a `.sdd/pendientes.md`.

## 2. Plan (esperar confirmación)
Presentá un plan corto: qué se crea o cambia, qué tests (nombre y criterio) y en qué orden. **Detenete y esperá la confirmación del usuario.**

## 3. Implementar
Delegá en `backend-dev` y `frontend-dev`. Tests primero, con el nombre que fija el criterio. Dales un **encargo compacto**: el texto de los criterios `CA-` de la etapa, las reglas del manual que citan y las rutas a tocar; no documentos enteros.

**La SPEC no se modifica sin el usuario.** Si el código y la SPEC no coinciden, o la SPEC está mal, frená e informá.

## 4. Verificar (sin que el usuario pruebe nada a mano)
1. **Tests:** `python .claude/scripts/correr_todos_los_tests.py`; el agente `tester` informa los fallos con su `CA-`. Cada criterio de la etapa debe tener su test.
2. **Arranque real** (la app levanta de verdad, no solo compila):
   1. `docker compose up -d`
   2. Levantá el backend y esperá a que `http://localhost:8080/actuator/health` responda 200.
   3. Si hay frontend: `ng build` y levantalo en el puerto 4200.
   4. `curl` a cada endpoint nuevo de la etapa y compará con `.sdd/spec/api.md`.
   5. Detené backend y frontend con `python .claude/scripts/detener_puertos.py` (por puerto, con todo el árbol de procesos).
3. **Revisor:** `revisor-spec` compara el resultado contra la SPEC y los criterios, antes del commit.

**Máximo 2 intentos de corrección.** Si algo sigue fallando después del segundo, **frená y explicá por qué**, indicando dónde nació el error (ejecución, SPEC poco clara, regla o configuración faltante, base mal armada). Anotalo en `.sdd/problemas.md`.

## 5. Cerrar
- Actualizá el Estado de las historias de la etapa.
- Registrá en `.sdd/decisiones.md` (si hubo decisiones) y `.sdd/changelog.md`.
- **No hagas `git add`, `git commit` ni `git push`: el commit lo hace el usuario.** Dejá el árbol de trabajo listo y proponé en el informe el mensaje: `feat(stage-<n>): <nombre en inglés de etapas.md>`.

## 6. Informe
Criterio por criterio: cumple / falla / sin test, con el nombre del test. Listá además: problemas encontrados y dónde se corrigieron, preguntas pendientes, y recordale al usuario hacer `/clear` antes de la siguiente etapa.

## Etapa 1
Al final, pedile al usuario que cree `.env` a partir de `.env.example` (no lo leas ni lo edites).

## Cierre
No implementa nada. Delegá en `qa-e2e`: base limpia, levantar backend (8080) y frontend (4200), recorrer E2E-01…06 con Playwright y capturas. Al terminar dejá la app corriendo e informá las URLs y el resultado por escenario.
