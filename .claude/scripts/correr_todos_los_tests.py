"""Corre todos los tests del proyecto (backend y frontend) y resume el resultado.

Uso: python .claude/scripts/correr_todos_los_tests.py [backend|frontend]
Sin argumento corre ambos. Omite el que todavía no existe.
Código de salida 0 = todo pasó; 1 = algún test falló.
"""
import os
import subprocess
import sys

RAIZ = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
WIN = os.name == "nt"


def correr(nombre, cmd, cwd):
    print("== %s: %s" % (nombre, " ".join(cmd)))
    try:
        r = subprocess.run(cmd, cwd=cwd, capture_output=True, text=True, timeout=900)
    except subprocess.TimeoutExpired:
        print("Tiempo agotado")
        return False
    salida = ((r.stdout or "") + (r.stderr or "")).strip().splitlines()
    print("\n".join(salida[-60:]))
    print("-> %s" % ("OK" if r.returncode == 0 else "FALLÓ"))
    return r.returncode == 0


def main():
    que = sys.argv[1] if len(sys.argv) > 1 else "todo"
    resultados = {}
    back = os.path.join(RAIZ, "backend")
    front = os.path.join(RAIZ, "frontend")
    if que in ("todo", "backend"):
        if os.path.isfile(os.path.join(back, "pom.xml")):
            w = ".\\mvnw.cmd" if WIN else "./mvnw"  # ".\" porque NoDefaultCurrentDirectoryInExePath=1 impide resolverlo sin ruta
            cmd = ["cmd", "/c", w, "test"] if WIN else [w, "test"]
            resultados["backend"] = correr("backend", cmd, back)
        else:
            print("backend: todavía no existe (omitido)")
    if que in ("todo", "frontend"):
        if os.path.isfile(os.path.join(front, "angular.json")):
            npx = "npx.cmd" if WIN else "npx"
            cmd = ["cmd", "/c", npx, "ng", "test", "--watch=false"] if WIN else [npx, "ng", "test", "--watch=false"]
            resultados["frontend"] = correr("frontend", cmd, front)
        else:
            print("frontend: todavía no existe (omitido)")
    print("\nResumen: " + (", ".join("%s=%s" % (k, "OK" if v else "FALLÓ") for k, v in resultados.items()) or "nada que correr"))
    return 0 if all(resultados.values()) else 1


if __name__ == "__main__":
    sys.exit(main())
