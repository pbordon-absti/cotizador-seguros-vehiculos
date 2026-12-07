"""Hook Stop: no deja terminar si hubo cambios sin registrar.

Regla del proyecto (AGENTS.md): cada tarea que cambia archivos actualiza
.sdd/decisiones.md y .sdd/changelog.md. Como el proyecto no es un repositorio git,
se compara por fecha de modificación: si algún archivo cambió después de la última
edición del changelog, se pide actualizar los registros.

Código de salida 2 = Claude no puede terminar y debe actualizarlos.
Si el hook ya bloqueó una vez en este turno (stop_hook_active), deja pasar para no entrar en un ciclo.
"""
import json
import os
import sys

IGNORAR_DIRS = {"node_modules", "target", ".git", "__pycache__", "agent-memory", "dist", ".angular"}
IGNORAR_ARCHIVOS = {"changelog.md", "decisiones.md", "settings.local.json"}
TOLERANCIA = 2  # segundos


def main():
    try:
        data = json.load(sys.stdin)
    except Exception:
        data = {}
    if data.get("stop_hook_active"):
        return 0
    root = os.environ.get("CLAUDE_PROJECT_DIR") or data.get("cwd") or os.getcwd()
    changelog = os.path.join(root, ".sdd", "changelog.md")
    if not os.path.isfile(changelog):
        return 0
    base = os.path.getmtime(changelog)
    nuevos = []
    for carpeta, dirs, archivos in os.walk(root):
        dirs[:] = [d for d in dirs if d not in IGNORAR_DIRS]
        for nombre in archivos:
            if nombre in IGNORAR_ARCHIVOS:
                continue
            ruta = os.path.join(carpeta, nombre)
            try:
                if os.path.getmtime(ruta) > base + TOLERANCIA:
                    nuevos.append(os.path.relpath(ruta, root).replace("\\", "/"))
            except OSError:
                pass
    if not nuevos:
        return 0
    muestra = ", ".join(sorted(nuevos)[:8]) + (" ..." if len(nuevos) > 8 else "")
    sys.stderr.write(
        "Hay %d archivo(s) modificados después de la última entrada de .sdd/changelog.md: %s.\n"
        "Antes de terminar, actualizá .sdd/changelog.md y, si hubo decisiones, .sdd/decisiones.md (ver AGENTS.md). "
        "Si el cambio no corresponde registrarlo, decíselo al usuario.\n" % (len(nuevos), muestra)
    )
    return 2


if __name__ == "__main__":
    sys.exit(main())
