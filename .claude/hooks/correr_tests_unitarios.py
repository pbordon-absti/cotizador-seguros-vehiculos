"""Hook Stop: cuando Claude termina, corre los tests si hubo cambios de código.

Si fallan, sale con 2 y Claude sigue trabajando para arreglarlos. Máximo 2 bloqueos
seguidos (alineado con "máximo 2 intentos" de /implementar-etapa); después deja pasar
y Claude debe informar el fallo al usuario.

Solo actúa si hay archivos de backend/ o frontend/ más nuevos que la última corrida
exitosa (marcador .claude/.ultima_corrida_tests, ignorado por git).
"""
import json
import os
import subprocess
import sys

IGNORAR = {"node_modules", "target", ".git", "dist", ".angular", "__pycache__"}


def main():
    try:
        data = json.load(sys.stdin)
    except Exception:
        data = {}
    root = os.environ.get("CLAUDE_PROJECT_DIR") or data.get("cwd") or os.getcwd()
    marcador = os.path.join(root, ".claude", ".ultima_corrida_tests")
    fallos = os.path.join(root, ".claude", ".fallos_tests")
    base = os.path.getmtime(marcador) if os.path.isfile(marcador) else 0
    hay_cambios = False
    for carpeta in ("backend", "frontend"):
        for dirpath, dirs, files in os.walk(os.path.join(root, carpeta)):
            dirs[:] = [d for d in dirs if d not in IGNORAR]
            for f in files:
                try:
                    if os.path.getmtime(os.path.join(dirpath, f)) > base:
                        hay_cambios = True
                        break
                except OSError:
                    pass
            if hay_cambios:
                break
        if hay_cambios:
            break
    if not hay_cambios:
        return 0
    script = os.path.join(root, ".claude", "scripts", "correr_todos_los_tests.py")
    r = subprocess.run([sys.executable, script], capture_output=True, text=True, timeout=900)
    if r.returncode == 0:
        open(marcador, "w").close()
        if os.path.isfile(fallos):
            os.remove(fallos)
        return 0
    n = 0
    if os.path.isfile(fallos):
        try:
            n = int(open(fallos).read().strip() or 0)
        except ValueError:
            n = 0
    if n >= 2:
        os.remove(fallos)
        return 0
    open(fallos, "w").write(str(n + 1))
    sys.stderr.write("Los tests fallan (intento %d de 2). Corregí y volvé a terminar:\n%s\n" % (n + 1, "\n".join((r.stdout or "").splitlines()[-40:])))
    return 2


if __name__ == "__main__":
    sys.exit(main())
