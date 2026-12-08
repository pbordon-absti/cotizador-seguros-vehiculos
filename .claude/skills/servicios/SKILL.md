---
name: servicios
description: Levanta o detiene los servicios del cotizador (PostgreSQL, backend 8080, frontend 4200) con un solo comando, cargando el .env sin mostrarlo. Usar cuando haya que arrancar la app para probar endpoints o la pantalla, o apagarla al terminar.
---

# Servicios

Desde la raíz del repositorio:

```
python .claude/skills/servicios/scripts/levantar.py              # base + backend + frontend
python .claude/skills/servicios/scripts/levantar.py backend      # solo el backend (acepta frontend, --sin-db)
python .claude/skills/servicios/scripts/detener.py               # detiene backend y frontend
python .claude/skills/servicios/scripts/detener.py --db          # además detiene PostgreSQL
```

- `levantar.py` corre `docker compose up -d`, lee el `.env` en memoria para el proceso del backend (no lo imprime ni lo modifica), arranca cada servicio desacoplado y espera `/actuator/health` (200) y el puerto 4200. Si algo ya está levantado, lo deja como está. Informa las URLs y dónde están los logs (carpeta temporal: `cotizador-backend.log`, `cotizador-frontend.log`).
- `detener.py` usa `.claude/scripts/detener_puertos.py` (por puerto, con todo el árbol de procesos). La base conserva sus datos.
- Si el `.env` falta, el script frena y lo dice: lo crea el usuario a mano desde `.env.example`.
- Si el backend no responde, leer el final del log antes de reintentar; máximo 2 intentos.
