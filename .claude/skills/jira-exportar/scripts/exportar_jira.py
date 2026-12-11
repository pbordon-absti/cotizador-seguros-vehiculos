"""Normaliza la respuesta cruda de searchJiraIssuesUsingJql a jira/issues.json.

Uso: python -I exportar_jira.py crudo1.json [crudo2.json ...] --salida jira
"""
import argparse
import json
from datetime import datetime, timezone
from pathlib import Path


def nombre(persona):
    return persona.get("displayName", "").strip() if persona else None


def normalizar(nodo):
    f = nodo["fields"]
    return {
        "clave": nodo["key"],
        "id": nodo["id"],
        "url": nodo.get("webUrl"),
        "tipo": f["issuetype"]["name"],
        "resumen": f["summary"],
        "descripcion": f.get("description") or "",
        "estado": f["status"]["name"],
        "categoria_estado": f["status"]["statusCategory"]["name"],
        "prioridad": (f.get("priority") or {}).get("name"),
        "etiquetas": f.get("labels", []),
        "responsable": nombre(f.get("assignee")),
        "informante": nombre(f.get("reporter")),
        "creado": f.get("created"),
        "actualizado": f.get("updated"),
        "vencimiento": f.get("duedate"),
        "padre": (f.get("parent") or {}).get("key"),
        "subtareas": [s["key"] for s in f.get("subtasks", [])],
        "vinculos": [
            {"tipo": l.get("type", {}).get("name"),
             "clave": (l.get("outwardIssue") or l.get("inwardIssue") or {}).get("key")}
            for l in f.get("issuelinks", [])
        ],
        "comentarios": [
            {"autor": nombre(c.get("author")), "fecha": c.get("created"), "texto": c.get("body")}
            for c in f.get("comment", {}).get("comments", [])
        ],
        "adjuntos": [
            {"id": a["id"], "archivo": a["filename"], "tipo_mime": a.get("mimeType"),
             "bytes": a.get("size"), "ruta": f"adjuntos/{nodo['key']}/{a['filename']}"}
            for a in f.get("attachment", [])
        ],
    }


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("crudos", nargs="+")
    ap.add_argument("--salida", default="jira")
    args = ap.parse_args()

    issues = []
    for ruta in args.crudos:
        datos = json.loads(Path(ruta).read_text(encoding="utf-8"))
        nodos = datos["issues"]["nodes"] if "issues" in datos else datos
        issues += [normalizar(n) for n in nodos]
    issues.sort(key=lambda i: int(i["clave"].split("-")[1]))

    salida = Path(args.salida)
    salida.mkdir(parents=True, exist_ok=True)
    (salida / "adjuntos").mkdir(exist_ok=True)
    doc = {
        "exportado": datetime.now(timezone.utc).isoformat(timespec="seconds"),
        "total": len(issues),
        "issues": issues,
    }
    (salida / "issues.json").write_text(json.dumps(doc, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    pendientes = [(i["clave"], a) for i in issues for a in i["adjuntos"]]
    print(f"{len(issues)} issues -> {salida / 'issues.json'}")
    for clave, a in pendientes:
        (salida / "adjuntos" / clave).mkdir(parents=True, exist_ok=True)
        print(f"PENDIENTE {clave} {a['id']} {a['archivo']}")
    if not pendientes:
        print("Sin adjuntos.")


if __name__ == "__main__":
    main()
