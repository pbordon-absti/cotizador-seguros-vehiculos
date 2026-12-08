"""Detiene lo que escucha en los puertos del proyecto (backend 8080, frontend 4200),
incluido todo el árbol de procesos (java y node quedaban corriendo si solo se cerraba el padre).

Uso: python .claude/scripts/detener_puertos.py [puerto ...]
"""
import os
import re
import subprocess
import sys

PUERTOS = [int(p) for p in sys.argv[1:]] or [8080, 4200]
WIN = os.name == "nt"


def pids_en_puerto(puerto):
    pids = set()
    if WIN:
        # Sin "-p TCP": esa opción lista solo IPv4 y no ve procesos en [::1] (por ejemplo ng serve).
        out = subprocess.run(["netstat", "-ano"], capture_output=True, text=True).stdout
        for linea in out.splitlines():
            partes = linea.split()
            if len(partes) >= 5 and partes[0] == "TCP" and partes[3] == "LISTENING" and partes[1].endswith(":%d" % puerto):
                pids.add(partes[4])
    else:
        out = subprocess.run(["lsof", "-t", "-i", "tcp:%d" % puerto, "-sTCP:LISTEN"], capture_output=True, text=True).stdout
        pids.update(re.findall(r"\d+", out))
    return pids


def main():
    for puerto in PUERTOS:
        pids = pids_en_puerto(puerto)
        if not pids:
            print("Puerto %d: nada escuchando" % puerto)
            continue
        for pid in pids:
            if WIN:
                subprocess.run(["taskkill", "/PID", pid, "/T", "/F"], capture_output=True, text=True)
            else:
                subprocess.run(["kill", "-9", pid])
            print("Puerto %d: detenido PID %s" % (puerto, pid))
    return 0


if __name__ == "__main__":
    sys.exit(main())
