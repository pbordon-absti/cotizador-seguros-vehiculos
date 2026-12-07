"""Descarga el catálogo de marcas y modelos de Allianz para usarlo como semilla inicial.

Reproducible y reanudable: cada respuesta se guarda en raw/ y, si ya existe, no se vuelve a pedir.
Solo biblioteca estándar. Los datos descargados son datos de un tercero: este script solo los
guarda y consolida; no ejecuta nada de lo que traen.

Variables de entorno (la clave NUNCA va en el código ni en el repositorio):
  ALLIANZ_API_KEY         valor de la clave
  ALLIANZ_API_KEY_HEADER  nombre del header que la lleva (lo da quien entregó la clave)

Uso:
  python descargar_catalogo.py [--desde 2010] [--hasta 2026] [--cod-tipo-cobertura 055] [--pausa 0.3]

Salida:
  raw/marcas-<anio>.json, raw/modelos-<anio>-<marca>.json   respuestas tal cual
  catalogo-allianz-<desde>-<hasta>.json                     consolidado: marcas y modelos por año
"""
import argparse
import json
import os
import sys
import time
import urllib.error
import urllib.parse
import urllib.request

BASE = "https://leads.allianz.com.ar/api/v1/public/vehiculos"
AQUI = os.path.dirname(os.path.abspath(__file__))
RAW = os.path.join(AQUI, "raw")


def pedir(url, clave, header, pausa, reintentos=3):
    req = urllib.request.Request(url, headers={header: clave, "User-Agent": "cotizador-seed/1.0", "Accept": "application/json"})
    for intento in range(1, reintentos + 1):
        try:
            with urllib.request.urlopen(req, timeout=30) as r:
                cuerpo = r.read().decode("utf-8")
            time.sleep(pausa)
            return json.loads(cuerpo)
        except urllib.error.HTTPError as e:
            if e.code in (401, 403):
                sys.exit("HTTP %d: la clave o el nombre del header no son válidos." % e.code)
            if e.code == 404:
                return None
            if intento == reintentos:
                raise
        except (urllib.error.URLError, TimeoutError):
            if intento == reintentos:
                raise
        time.sleep(2 * intento)


def con_cache(nombre, url, clave, header, pausa):
    ruta = os.path.join(RAW, nombre)
    if os.path.isfile(ruta):
        with open(ruta, encoding="utf-8") as f:
            return json.load(f)
    dato = pedir(url, clave, header, pausa)
    if dato is not None:
        with open(ruta, "w", encoding="utf-8") as f:
            json.dump(dato, f, ensure_ascii=False)
    return dato


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--desde", type=int, default=2010)
    ap.add_argument("--hasta", type=int, default=2026)
    ap.add_argument("--cod-tipo-cobertura", default="055")
    ap.add_argument("--pausa", type=float, default=0.3)
    a = ap.parse_args()
    clave = os.environ.get("ALLIANZ_API_KEY")
    header = os.environ.get("ALLIANZ_API_KEY_HEADER")
    if not clave or not header:
        sys.exit("Faltan las variables ALLIANZ_API_KEY y ALLIANZ_API_KEY_HEADER.")
    os.makedirs(RAW, exist_ok=True)
    consolidado = {"fuente": BASE, "codTipoCobertura": a.cod_tipo_cobertura, "anios": {}}
    for anio in range(a.desde, a.hasta + 1):
        d = con_cache("marcas-%d.json" % anio, "%s/marcas?anioModelo=%d" % (BASE, anio), clave, header, a.pausa)
        marcas = []
        for bloque in (d or {}).get("FabricaVehiculoOut", []):
            marcas.extend(bloque.get("fabricas", []))
        modelos = []
        for m in marcas:
            q = urllib.parse.urlencode({"anioModelo": anio, "codMarcaVeh": m["codMarcaVeh"], "codTipoCobertura": a.cod_tipo_cobertura})
            r = con_cache("modelos-%d-%s.json" % (anio, m["codMarcaVeh"]), "%s/modelos?%s" % (BASE, q), clave, header, a.pausa)
            for bloque in (r or {}).get("ModeloVehiculoOut", []):
                modelos.extend(bloque.get("modelos", []))
        consolidado["anios"][str(anio)] = {"marcas": marcas, "modelos": modelos}
        print("%d: %d marcas, %d modelos" % (anio, len(marcas), len(modelos)), flush=True)
    salida = os.path.join(AQUI, "catalogo-allianz-%d-%d.json" % (a.desde, a.hasta))
    with open(salida, "w", encoding="utf-8") as f:
        json.dump(consolidado, f, ensure_ascii=False, indent=1)
    print("Listo:", salida)


if __name__ == "__main__":
    main()
