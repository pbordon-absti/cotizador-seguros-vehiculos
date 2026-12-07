# Semilla de catálogo desde Allianz

Fuente de datos iniciales del catálogo (DEC-037, DEC-038). Se usa **una sola vez**: el sistema no consulta a Allianz en ejecución.

- Endpoints: `GET .../vehiculos/marcas?anioModelo=` y `GET .../vehiculos/modelos?anioModelo=&codMarcaVeh=&codTipoCobertura=`.
- Requieren una clave de API. La clave se pasa por variables de entorno (`ALLIANZ_API_KEY`, `ALLIANZ_API_KEY_HEADER`), nunca se escribe en el repositorio.
- Rango pedido: años de modelo 2010 a 2026, todas las marcas y modelos.

```
python semilla/allianz/descargar_catalogo.py --desde 2010 --hasta 2026
```

Es reanudable (guarda cada respuesta en `raw/`) y genera `catalogo-allianz-2010-2026.json`. Las reglas de negocio (suma asegurada S1–S6, versiones Base/Full, ids fijos) **no cambian**: la SPEC sigue siendo la fuente. Cómo se mapean estos datos al modelo propio está pendiente en `PEN-40`.
