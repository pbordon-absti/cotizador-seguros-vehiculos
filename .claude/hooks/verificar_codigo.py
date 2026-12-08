"""Hook PostToolUse (Edit|Write): verifica el código recién editado.

- Edita un .java dentro de backend/  -> compila el backend con el wrapper de Maven.
- Edita un .ts   dentro de frontend/ -> verifica los tipos con tsc (sin generar archivos).

Código de salida 2 = error bloqueante: el mensaje vuelve a Claude y debe corregirlo.
No hace nada (código 0) si el proyecto todavía no existe o si el archivo es de otro tipo.
"""
import json
import os
import subprocess
import sys

TIMEOUT = 280


def run(cmd, cwd):
    try:
        r = subprocess.run(cmd, cwd=cwd, capture_output=True, text=True, timeout=TIMEOUT)
    except subprocess.TimeoutExpired:
        return 2, "Tiempo agotado (%d s) ejecutando: %s" % (TIMEOUT, " ".join(cmd))
    except FileNotFoundError as e:
        # herramienta no instalada todavía: no bloquea
        return 0, str(e)
    out = (r.stdout or "") + (r.stderr or "")
    return r.returncode, "\n".join(out.strip().splitlines()[-40:])


def main():
    try:
        data = json.load(sys.stdin)
    except Exception:
        return 0
    path = (data.get("tool_input") or {}).get("file_path") or ""
    norm = path.replace("\\", "/")
    root = os.environ.get("CLAUDE_PROJECT_DIR") or data.get("cwd") or os.getcwd()
    root = root.replace("\\", "/")
    win = os.name == "nt"

    if norm.endswith(".java") and "/backend/" in norm:
        backend = os.path.join(root, "backend")
        wrapper = ".\\mvnw.cmd" if win else "./mvnw"  # ".\" porque NoDefaultCurrentDirectoryInExePath=1 impide resolverlo sin ruta
        if not os.path.isfile(os.path.join(backend, "pom.xml")):
            return 0
        cmd = ["cmd", "/c", wrapper, "-q", "compile"] if win else [wrapper, "-q", "compile"]
        code, out = run(cmd, backend)
        if code != 0:
            sys.stderr.write("La compilación del backend falló después de editar %s.\nCorregilo antes de seguir:\n%s\n" % (path, out))
            return 2
        return 0

    if norm.endswith(".ts") and "/frontend/" in norm:
        frontend = os.path.join(root, "frontend")
        tsconfig = os.path.join(frontend, "tsconfig.app.json")
        if not os.path.isfile(tsconfig) or not os.path.isdir(os.path.join(frontend, "node_modules")):
            return 0
        npx = "npx.cmd" if win else "npx"
        cmd = ["cmd", "/c", npx, "tsc", "--noEmit", "-p", "tsconfig.app.json"] if win else [npx, "tsc", "--noEmit", "-p", "tsconfig.app.json"]
        code, out = run(cmd, frontend)
        if code != 0:
            sys.stderr.write("La verificación de tipos del frontend falló después de editar %s.\nCorregilo antes de seguir:\n%s\n" % (path, out))
            return 2
        return 0

    return 0


if __name__ == "__main__":
    sys.exit(main())
