"""Levanta los servicios del proyecto: PostgreSQL (docker), backend (8080) y frontend (4200).

Uso: python .claude/skills/servicios/scripts/levantar.py [backend] [frontend] [--sin-db]
Sin argumentos levanta todo. Carga el `.env` de la raíz en el entorno del backend
(el script lo lee en memoria; nunca imprime sus valores). Los logs quedan en la
carpeta temporal del sistema: cotizador-backend.log y cotizador-frontend.log.
"""
import os
import subprocess
import sys
import tempfile
import time
import urllib.request

RAIZ = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", "..", "..", ".."))
WIN = os.name == "nt"
LOGS = tempfile.gettempdir()


def cargar_env():
    """Lee RAIZ/.env (KEY=VALUE, '#' comenta) y devuelve un dict. No imprime nada."""
    ruta = os.path.join(RAIZ, ".env")
    if not os.path.isfile(ruta):
        sys.exit("FALLA: no existe .env en la raíz (copiá .env.example a .env y completalo).")
    datos = {}
    with open(ruta, encoding="utf-8-sig") as f:
        for linea in f:
            linea = linea.strip()
            if not linea or linea.startswith("#") or "=" not in linea:
                continue
            clave, valor = linea.split("=", 1)
            valor = valor.strip()
            if len(valor) >= 2 and valor[0] == valor[-1] and valor[0] in "\"'":
                valor = valor[1:-1]
            datos[clave.strip()] = valor
    return datos


def puerto_responde(url):
    try:
        with urllib.request.urlopen(url, timeout=3) as r:
            return r.status == 200
    except Exception:
        return False


def arrancar(comando, carpeta, env, log):
    salida = open(os.path.join(LOGS, log), "w", encoding="utf-8")
    flags = (subprocess.CREATE_NO_WINDOW | subprocess.CREATE_NEW_PROCESS_GROUP) if WIN else 0
    subprocess.Popen(comando, cwd=carpeta, env=env, stdout=salida, stderr=subprocess.STDOUT,
                     stdin=subprocess.DEVNULL, creationflags=flags, start_new_session=not WIN)


def esperar(nombre, url, segundos):
    limite = time.time() + segundos
    while time.time() < limite:
        if puerto_responde(url):
            print("OK    %s responde en %s" % (nombre, url))
            return True
        time.sleep(3)
    print("FALLA %s no respondió en %d s (ver log en %s)" % (nombre, segundos, LOGS))
    return False


def main():
    args = sys.argv[1:]
    quiere = [a for a in args if a in ("backend", "frontend")] or ["backend", "frontend"]
    env = dict(os.environ)
    ok = True

    if "--sin-db" not in args:
        r = subprocess.run(["docker", "compose", "up", "-d"], cwd=RAIZ, capture_output=True, text=True)
        if r.returncode != 0:
            sys.exit("FALLA docker compose up -d:\n" + r.stderr[-500:])
        print("OK    PostgreSQL (docker compose up -d)")

    if "backend" in quiere:
        if puerto_responde("http://localhost:8080/actuator/health"):
            print("OK    backend ya estaba levantado")
        else:
            env.update(cargar_env())
            carpeta = os.path.join(RAIZ, "backend")
            mvnw = os.path.join(carpeta, "mvnw.cmd" if WIN else "mvnw")
            arrancar([mvnw, "spring-boot:run"], carpeta, env, "cotizador-backend.log")
            ok = esperar("backend", "http://localhost:8080/actuator/health", 120) and ok

    if "frontend" in quiere:
        if puerto_responde("http://localhost:4200"):
            print("OK    frontend ya estaba levantado")
        else:
            npx = "npx.cmd" if WIN else "npx"
            arrancar([npx, "ng", "serve"], os.path.join(RAIZ, "frontend"), env, "cotizador-frontend.log")
            ok = esperar("frontend", "http://localhost:4200", 120) and ok

    print("\nBackend:  http://localhost:8080   Frontend: http://localhost:4200")
    print("Logs en:  " + LOGS)
    return 0 if ok else 1


if __name__ == "__main__":
    sys.exit(main())
