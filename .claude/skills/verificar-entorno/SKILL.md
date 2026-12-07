---
name: verificar-entorno
description: Verifica que las herramientas tengan las versiones del proyecto (Java 21, Node, Angular 20, Spring Boot 4) y qué servicios están levantados (PostgreSQL, Docker, backend, frontend). Usar antes de implementar una historia o cuando algo falle por el entorno.
---

# Verificar entorno

Corré el script y leé el informe antes de escribir código:

```
python .claude/skills/verificar-entorno/scripts/verificar_entorno.py
```

- **FALLA**: falta una herramienta obligatoria o la versión no es la de la SPEC (DEC-020). Frená y avisale al usuario; no instales ni cambies versiones por tu cuenta.
- **AVISO**: informativo (proyecto aún sin crear, servicio apagado). Solo importa si la tarea necesita ese servicio, por ejemplo Docker para Testcontainers o el backend levantado para probar endpoints.
- Versiones requeridas: Java 21, Spring Boot 4, Angular 20, PostgreSQL 16, Node 20 o superior.
- Solo lee el entorno: no modifica nada ni arranca servicios.

Se ejecuta solo al lanzar `/implementar-historia` (hook UserPromptSubmit en `.claude/settings.json`), pero se puede correr a mano en cualquier momento.
