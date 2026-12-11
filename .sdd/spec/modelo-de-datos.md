# Modelo de datos — Cotizador de seguros de vehículos

Parte de la SPEC (índice en `README.md`). Tablas, columnas, restricciones e índices. Los valores iniciales están en `datos-iniciales.md`.

---


Convenciones **[D-05]**: `id BIGINT GENERATED ALWAYS AS IDENTITY`; fechas `DATE`; instantes `TIMESTAMPTZ`; importes `NUMERIC(15,2)`; valores 0 km `NUMERIC(15,0)`, sumas `NUMERIC(15,2)`; factores `NUMERIC(4,2)`; tasas como fracción `NUMERIC(6,4)` (0,10 % = 0,0010); estados y tipos `VARCHAR` con `CHECK`, en inglés como en Relev. #20 y #23. Nombres de tablas y columnas en español, sin tildes.

## 1. Datos precargados (no los modifica el sistema, Relev. #2)

| Tabla | Columnas | Restricciones |
|---|---|---|
| `productor` | id, nombre, email, password_hash, matricula | `email` único |
| `zona` | codigo PK (`ZONA_1`…`ZONA_7`), descripcion, factor | — |
| `ubicacion` | id, provincia, localidad, zona_codigo FK | (provincia, localidad) único |
| `cliente` | id, tipo_documento, numero_documento, nombre, apellido, razon_social, fecha_nacimiento, email, telefono, domicilio, codigo_postal, ubicacion_id FK | (tipo_documento, numero_documento) único; `tipo_documento IN ('DNI','CUIT')`; DNI ⇒ nombre, apellido y fecha_nacimiento obligatorios; CUIT ⇒ razon_social obligatoria |
| `marca` | id, tipo_vehiculo, nombre | `tipo_vehiculo IN ('AUTO','MOTO','CAMIONETA','CAMION')`; (tipo, nombre) único |
| `modelo` | id, marca_id FK, nombre, disponible_desde | (marca_id, nombre) único |
| `version` | id, modelo_id FK, nombre (`Base`/`Full`), valor_0km (nulo = sin valuación, S6) | (modelo_id, nombre) único; Full = Base × 1,15, **guardado ya calculado** |
| `tipo_uso` | codigo PK, nombre, factor | — |
| `uso_permitido` | tipo_vehiculo, tipo_uso_codigo FK | PK compuesta; contenido: Relev. 3.1 |
| `plan` | codigo PK (`RC`, `TERCEROS_COMPLETO`, `TODO_RIESGO`), nombre, descripcion, tasa_mensual | — |
| `cobertura` | codigo PK, nombre, descripcion, orden | 7 coberturas (P5); migración `V4__coberturas.sql` |
| `plan_cobertura` | plan_codigo FK, cobertura_codigo FK | PK compuesta; **una fila = el plan incluye la cobertura** |
| `tramo_antiguedad` | id, desde, hasta (nulo = sin tope), factor | Tramos sin huecos ni solapes: Manual 7.5 |
| `tramo_edad` | id, desde, hasta (nulo = sin tope), factor | Manual 7.6. La empresa no tiene tramo: factor fijo 1,00 |
| `parametro` | clave PK, valor | `IMPUESTO_PCT=0.21`, `VIGENCIA_COTIZACION_DIAS=15`, `INICIO_MAX_DIAS=30`, `EDAD_MINIMA=18`, `SESION_HORAS=8`, `ANIO_MINIMO=2010`, `DEPRECIACION_ANUAL=0.05`, `PISO_VALUACION=0.30`, `SUMA_MIN_PCT=0.80`, `SUMA_MAX_PCT=1.20`, `PAGINA_TAMANIO_DEFECTO=20`, `PAGINA_TAMANIO_MAX=100` |

Contenido de cada tabla (7 zonas, 7 usos, 3 planes, 7 coberturas, 10 ubicaciones, 6 clientes, 2 productores, 12 marcas, 24 modelos, 48 versiones): `datos-iniciales.md`. Códigos de uso **[D-05]**: `PARTICULAR`, `COMERCIAL`, `TAXI_REMIS`, `TRANSPORTE_CARGA`, `TRANSPORTE_PASAJEROS`, `AGRICOLA`, `DELIVERY`.

**[D-21]** Los valores de negocio que aparecen en el manual como constantes (21 %, 15 días, 30 días, 18 años, 2010, 5 %, 30 %, 80 %, 120 %) viven en `parametro`, no en el código. Cambiar uno es una migración, no un despliegue de código. La cotización guardada conserva lo usado (Q2).

## 2. Datos que crea el sistema

```sql
CREATE TABLE cotizacion (
  id                    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  numero                VARCHAR(15)   NOT NULL UNIQUE,            -- COT-AAAA-NNNNNN (Q7)
  productor_id          BIGINT        NOT NULL REFERENCES productor(id),   -- Q6
  cliente_id            BIGINT        NOT NULL REFERENCES cliente(id),
  version_id            BIGINT        NOT NULL REFERENCES version(id),
  anio_fabricacion      INT           NOT NULL,
  tipo_uso_codigo       VARCHAR(30)   NOT NULL REFERENCES tipo_uso(codigo),
  patente               CHAR(6)       NOT NULL CHECK (patente ~ '^[A-Z]{3}[0-9]{3}$'),  -- V6
  plan_codigo           VARCHAR(30)   NOT NULL REFERENCES plan(codigo),
  -- valores usados en el cálculo (Q2): si cambian las tarifas, esto no cambia
  valor_0km             NUMERIC(15,0) NOT NULL,
  antiguedad            INT           NOT NULL,
  edad_cliente          INT,                                       -- nulo para empresas
  suma_sugerida         NUMERIC(15,2) NOT NULL,
  suma_minima           NUMERIC(15,2) NOT NULL,
  suma_maxima           NUMERIC(15,2) NOT NULL,
  suma_asegurada        NUMERIC(15,2) NOT NULL,
  tasa_plan             NUMERIC(6,4)  NOT NULL,
  factor_geografico     NUMERIC(4,2)  NOT NULL,
  factor_uso            NUMERIC(4,2)  NOT NULL,
  factor_antiguedad     NUMERIC(4,2)  NOT NULL,
  factor_edad           NUMERIC(4,2)  NOT NULL,
  porcentaje_impuesto   NUMERIC(4,2)  NOT NULL,
  prima_mensual         NUMERIC(15,2) NOT NULL,
  impuestos             NUMERIC(15,2) NOT NULL,
  total_mensual         NUMERIC(15,2) NOT NULL,
  estado                VARCHAR(10)   NOT NULL CHECK (estado IN ('CALCULATED','EMITTED','EXPIRED')),
  creada_en             TIMESTAMPTZ   NOT NULL,
  vence_el              DATE          NOT NULL,                    -- creada_en (día) + 15 (Q3, #36)
  CHECK (suma_asegurada BETWEEN suma_minima AND suma_maxima),      -- S5
  CHECK (anio_fabricacion >= 2010)                                  -- V3 (tope superior: aplicación)
);

CREATE TABLE poliza (
  id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  numero         VARCHAR(15) NOT NULL UNIQUE,                       -- POL-AAAA-NNNNNN (E9)
  cotizacion_id  BIGINT      NOT NULL UNIQUE REFERENCES cotizacion(id),   -- E2
  fecha_inicio   DATE        NOT NULL,
  fecha_fin      DATE        NOT NULL,
  estado         VARCHAR(10) NOT NULL CHECK (estado IN ('ACTIVE','EXPIRED')),
  emitida_en     TIMESTAMPTZ NOT NULL,
  CHECK (fecha_fin > fecha_inicio)
);

CREATE TABLE secuencia (
  tipo          VARCHAR(3) NOT NULL CHECK (tipo IN ('COT','POL')),
  anio          INT        NOT NULL,
  ultimo_valor  INT        NOT NULL,
  PRIMARY KEY (tipo, anio)
);

CREATE INDEX ix_cotizacion_productor ON cotizacion (productor_id, creada_en DESC);   -- [D-07]
```

- La cotización es **inmutable** (Q4): solo cambia `estado`. La aplicación no ofrece ninguna operación que actualice otros campos.
- **[D-06]** La póliza **no copia** cliente, vehículo, plan ni importes: los lee de su cotización inmutable. Así se cumple E6 sin riesgo de divergencia.
- `anio_fabricacion` ≤ año actual lo valida la aplicación (el año cambia solo; no va en un `CHECK`).

### Sesiones revocadas (UX8, DEC-091)

```sql
CREATE TABLE sesion_revocada (
  jti   VARCHAR(36) PRIMARY KEY,   -- identificador único del token
  vence TIMESTAMPTZ NOT NULL       -- cuándo vence el token; después la fila ya no hace falta
);
```

## 3. Carga inicial **[D-08]**

Las migraciones Flyway (`V1__esquema.sql`, `V2__catalogo.sql`, `V3__datos_demo.sql`, `V4__coberturas.sql`) cargan **exactamente** el contenido de `datos-iniciales.md`. Las contraseñas de demo se guardan con hash **BCrypt**, nunca en claro. Los valores de las versiones Full se escriben ya multiplicados.
