"""Deja el cotizador con la base vacía y los servicios levantados (datos de prueba locales).

Lo usa proyecto.cotizador.json en "antes": cada grabación arranca igual, sin cotizaciones.
"""
import pathlib
import subprocess
import sys

RAIZ = pathlib.Path(__file__).resolve().parent.parent


def correr(*args):
    resultado = subprocess.run(list(args), cwd=RAIZ)
    if resultado.returncode != 0:
        sys.exit(f"Falló: {' '.join(args)}")


correr(sys.executable, ".claude/scripts/detener_puertos.py")
correr("docker", "compose", "down", "-v")
correr(sys.executable, ".claude/skills/servicios/scripts/levantar.py")
