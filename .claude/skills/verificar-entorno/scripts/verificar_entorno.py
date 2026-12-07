"""Verifica versiones de herramientas y servicios levantados antes de implementar.

Uso:
  python verificar_entorno.py            informe completo (exit 1 si algo obligatorio falla)
  python verificar_entorno.py --hook     modo hook UserPromptSubmit: lee el JSON de stdin y solo corre
                                         si el prompt empieza con /implementar-etapa; imprime el
                                         informe como contexto y siempre sale con 0 (no bloquea).

Solo biblioteca estándar. Las versiones requeridas salen de la SPEC (DEC-020):
Java 21, Spring Boot 4, Angular 20, PostgreSQL 16.
"""
import json
import os
import re
import shutil
import socket
import subprocess
import sys
import urllib.request

RAIZ = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", "..", "..", ".."))
WIN = os.name == "nt"
OK, FALLA, AVISO = "OK", "FALLA", "AVISO"
filas = []


def agregar(estado, nombre, detalle):
    filas.append((estado, nombre, detalle))


def correr(cmd, cwd=None):
    try:
        exe = shutil.which(cmd[0])
        if not exe:
            return None
        r = subprocess.run([exe] + cmd[1:], cwd=cwd, capture_output=True, text=True, timeout=30)
        return ((r.stdout or "") + (r.stderr or "")).strip()
    except Exception:
        return None


def puerto_abierto(puerto, host="127.0.0.1"):
    try:
        with socket.create_connection((host, puerto), timeout=1.5):
            return True
    except OSError:
        return False


def herramienta(nombre, cmd, patron, minimo=None, exacto=None, obligatorio=True, maximo=None):
    out = correr(cmd)
    if out is None:
        agregar(FALLA if obligatorio else AVISO, nombre, "no está instalado o no está en el PATH")
        return
    m = re.search(patron, out)
    if not m:
        agregar(AVISO, nombre, "no pude leer la versión: " + out.splitlines()[0][:80])
        return
    v = m.group(1)
    mayor = int(v.split(".")[0])
    if exacto is not None and mayor != exacto:
        agregar(FALLA, nombre, "versión %s; se requiere %d" % (v, exacto))
    elif maximo is not None and mayor > maximo:
        agregar(FALLA, nombre, "versión %s; se requiere entre %d y %d" % (v, minimo, maximo))
    elif minimo is not None and mayor < minimo:
        agregar(FALLA, nombre, "versión %s; se requiere %d o superior" % (v, minimo))
    else:
        agregar(OK, nombre, v)


def node():
    """Angular 20 exige Node ^20.19 || ^22.12 || ^24."""
    out = correr(["node", "--version"])
    m = re.search(r"v(\d+)\.(\d+)\.(\d+)", out or "")
    if not m:
        agregar(FALLA, "Node", "no está instalado o no está en el PATH")
        return
    ma, mi = int(m.group(1)), int(m.group(2))
    ok = (ma == 20 and mi >= 19) or (ma == 22 and mi >= 12) or ma >= 24
    v = "%d.%d.%s" % (ma, mi, m.group(3))
    agregar(OK if ok else FALLA, "Node", v if ok else "versión %s; Angular 20 pide 20.19+, 22.12+ o 24+" % v)


def leer(ruta):
    try:
        with open(ruta, encoding="utf-8") as f:
            return f.read()
    except OSError:
        return None


def proyecto_backend():
    pom = leer(os.path.join(RAIZ, "backend", "pom.xml"))
    if pom is None:
        agregar(AVISO, "backend/pom.xml", "todavía no existe")
        return
    m = re.search(r"<parent>.*?<version>([^<]+)</version>", pom, re.S)
    if m:
        v = m.group(1)
        agregar(OK if v.startswith("4.") else FALLA, "Spring Boot (pom.xml)", v + ("" if v.startswith("4.") else "; se requiere 4.x"))
    else:
        agregar(AVISO, "Spring Boot (pom.xml)", "no encontré la versión del parent")
    m = re.search(r"<java.version>([^<]+)</java.version>", pom)
    if m:
        agregar(OK if m.group(1).strip() == "21" else FALLA, "java.version (pom.xml)", m.group(1).strip())
    wrapper = os.path.join(RAIZ, "backend", "mvnw.cmd" if WIN else "mvnw")
    agregar(OK if os.path.isfile(wrapper) else FALLA, "Maven wrapper", "presente" if os.path.isfile(wrapper) else "falta en backend/")


def proyecto_frontend():
    txt = leer(os.path.join(RAIZ, "frontend", "package.json"))
    if txt is None:
        agregar(AVISO, "frontend/package.json", "todavía no existe")
        return
    try:
        deps = json.loads(txt).get("dependencies", {})
    except ValueError:
        agregar(FALLA, "frontend/package.json", "JSON inválido")
        return
    v = deps.get("@angular/core", "")
    m = re.search(r"(\d+)", v)
    if not m:
        agregar(FALLA, "Angular (package.json)", "no declara @angular/core")
    else:
        agregar(OK if m.group(1) == "20" else FALLA, "Angular (package.json)", v + ("" if m.group(1) == "20" else "; se requiere 20"))


def servicios():
    # PostgreSQL
    if puerto_abierto(5432):
        agregar(OK, "PostgreSQL (puerto 5432)", "responde")
    else:
        agregar(AVISO, "PostgreSQL (puerto 5432)", "no responde (para integración se levanta con Docker/Testcontainers)")
    # Docker daemon
    out = correr(["docker", "info", "--format", "{{.ServerVersion}}"])
    if out and "error" not in out.lower() and "cannot" not in out.lower():
        agregar(OK, "Docker daemon", out.splitlines()[0])
    else:
        agregar(AVISO, "Docker daemon", "apagado o no instalado (Testcontainers lo necesita)")
    # Backend
    try:
        with urllib.request.urlopen("http://localhost:8080/actuator/health", timeout=3) as r:
            cuerpo = r.read().decode("utf-8", "ignore")
            agregar(OK if '"UP"' in cuerpo else AVISO, "Backend /actuator/health (8080)", cuerpo[:60])
    except Exception:
        agregar(AVISO, "Backend /actuator/health (8080)", "no está levantado")
    # Frontend
    agregar(OK if puerto_abierto(4200) else AVISO, "Frontend (puerto 4200)", "responde" if puerto_abierto(4200) else "no está levantado")


def informe():
    ancho = max(len(n) for _, n, _ in filas)
    lineas = ["Verificación de entorno (OK / AVISO = informativo / FALLA = bloquea):"]
    for e, n, d in filas:
        lineas.append("  [%-5s] %s  %s" % (e, n.ljust(ancho), d))
    fallas = [n for e, n, _ in filas if e == FALLA]
    lineas.append("Resultado: " + ("FALLAN %d requisito(s): %s" % (len(fallas), ", ".join(fallas)) if fallas else "requisitos obligatorios cumplidos"))
    lineas.append("Los servicios (backend, frontend, base) solo hacen falta para la verificación con la app levantada; AVISO no bloquea.")
    return "\n".join(lineas), bool(fallas)


def main():
    try:
        sys.stdout.reconfigure(encoding="utf-8")
    except Exception:
        pass
    hook = "--hook" in sys.argv
    if hook:
        try:
            prompt = json.load(sys.stdin).get("prompt", "")
        except Exception:
            return 0
        if not prompt.lstrip().startswith("/implementar-etapa"):
            return 0
    herramienta("Java (21 a 25)", ["java", "-version"], r'version "(\d+(?:\.\d+)*)', minimo=21, maximo=25)
    node()
    herramienta("npm", ["npm", "--version"], r"(\d+(?:\.\d+)*)", minimo=9)
    herramienta("Git", ["git", "--version"], r"version (\d+(?:\.\d+)*)", obligatorio=False)
    herramienta("Docker", ["docker", "--version"], r"version (\d+(?:\.\d+)*)", obligatorio=False)
    herramienta("Docker Compose", ["docker", "compose", "version"], r"v?(\d+(?:\.\d+)*)", obligatorio=False)
    herramienta("Claude Code", ["claude", "--version"], r"(\d+(?:\.\d+)*)", obligatorio=False)
    proyecto_backend()
    proyecto_frontend()
    servicios()
    texto, hay_fallas = informe()
    print(texto)
    if hook:
        return 0
    return 1 if hay_fallas else 0


if __name__ == "__main__":
    sys.exit(main())
