"""Detiene los servicios del proyecto: backend (8080) y frontend (4200) con todo su árbol
de procesos, y opcionalmente PostgreSQL.

Uso: python .claude/skills/servicios/scripts/detener.py [--db]
Sin argumentos solo detiene backend y frontend (la base sigue arriba, con sus datos).
Con --db también hace `docker compose stop` (no borra el volumen).
"""
import os
import subprocess
import sys

RAIZ = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", "..", "..", ".."))
PUERTOS = os.path.join(RAIZ, ".claude", "scripts", "detener_puertos.py")


def main():
    subprocess.run([sys.executable, PUERTOS, "8080", "4200"])
    if "--db" in sys.argv[1:]:
        r = subprocess.run(["docker", "compose", "stop"], cwd=RAIZ, capture_output=True, text=True)
        print("PostgreSQL detenido" if r.returncode == 0 else "FALLA docker compose stop:\n" + r.stderr[-500:])
    return 0


if __name__ == "__main__":
    sys.exit(main())
