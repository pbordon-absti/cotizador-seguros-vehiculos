---
name: jira-exportar
description: Exporta un proyecto de Jira (por MCP Atlassian) a jira/issues.json con formato fijo y baja los adjuntos a jira/adjuntos/<CLAVE>/. Usar cuando se pida traer, volcar o sincronizar el Jira al repositorio.
---

# jira-exportar

Trae todos los issues de un proyecto Jira y los deja en el repo: `jira/issues.json` (formato fijo, ver `scripts/exportar_jira.py`) y `jira/adjuntos/<CLAVE>/<archivo>`.

Sitio y proyecto por defecto: `abs-ti-team-jogyztdx.atlassian.net`, proyecto `KAN`. Si el usuario indica otro, usar ese.

## Pasos

1. Buscar los issues con el MCP: `searchJiraIssuesUsingJql` con `jql: "project = <CLAVE> ORDER BY key ASC"`, `view: "full"`, `maxResults: 100`; paginar con `nextPageToken` mientras no sea la última página.
2. Guardar la respuesta cruda (una o varias páginas) como archivos JSON en la carpeta temporal de la sesión, **fuera del repo**.
3. Ejecutar: `python -I .claude/skills/jira-exportar/scripts/exportar_jira.py <crudo1.json> [crudo2.json ...] --salida jira`
   - Escribe `jira/issues.json` y crea `jira/adjuntos/<CLAVE>/`.
   - Imprime los adjuntos pendientes (`CLAVE  id  archivo`).
4. Por cada adjunto pendiente: `executeRead({ name: "downloadJiraIssueAttachment", cloudId, inputs: { attachmentId, outputPath: "jira/adjuntos/<CLAVE>/<archivo>" } })` y correr el `downloadCommand` que devuelve.
5. Informar cuántos issues y adjuntos se exportaron. Si no hay adjuntos, decirlo.

## Reglas
- Solo lectura sobre Jira: esta skill nunca crea ni edita issues.
- No guardar tokens ni URLs firmadas en el repo.
- Los correos y avatares de las personas no se exportan: solo nombre visible.
- Un cambio de formato del JSON se registra en `.sdd/decisiones.md` y `.sdd/changelog.md`.
