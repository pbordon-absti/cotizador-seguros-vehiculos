-- Esquema completo del cotizador (modelo-de-datos.md, secciones 1 y 2).
-- parametro.valor es VARCHAR: guarda numeros como texto (0.21, 15); el codigo los convierte.

CREATE TABLE productor (
  id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  nombre        VARCHAR(100) NOT NULL,
  email         VARCHAR(150) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  matricula     VARCHAR(20)  NOT NULL
);

CREATE TABLE zona (
  codigo      VARCHAR(10)  PRIMARY KEY,
  descripcion VARCHAR(100) NOT NULL,
  factor      NUMERIC(4,2) NOT NULL
);

CREATE TABLE ubicacion (
  id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  provincia   VARCHAR(60) NOT NULL,
  localidad   VARCHAR(80) NOT NULL,
  zona_codigo VARCHAR(10) NOT NULL REFERENCES zona(codigo),
  UNIQUE (provincia, localidad)
);

CREATE TABLE cliente (
  id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  tipo_documento   VARCHAR(4)   NOT NULL CHECK (tipo_documento IN ('DNI','CUIT')),
  numero_documento VARCHAR(11)  NOT NULL,
  nombre           VARCHAR(80),
  apellido         VARCHAR(80),
  razon_social     VARCHAR(150),
  fecha_nacimiento DATE,
  email            VARCHAR(150) NOT NULL,
  telefono         VARCHAR(30)  NOT NULL,
  domicilio        VARCHAR(150) NOT NULL,
  codigo_postal    VARCHAR(10)  NOT NULL,
  ubicacion_id     BIGINT       NOT NULL REFERENCES ubicacion(id),
  UNIQUE (tipo_documento, numero_documento),
  CHECK (tipo_documento <> 'DNI'
         OR (nombre IS NOT NULL AND apellido IS NOT NULL AND fecha_nacimiento IS NOT NULL)),
  CHECK (tipo_documento <> 'CUIT' OR razon_social IS NOT NULL)
);

CREATE TABLE marca (
  id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  tipo_vehiculo VARCHAR(10) NOT NULL CHECK (tipo_vehiculo IN ('AUTO','MOTO','CAMIONETA','CAMION')),
  nombre        VARCHAR(60) NOT NULL,
  UNIQUE (tipo_vehiculo, nombre)
);

CREATE TABLE modelo (
  id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  marca_id         BIGINT      NOT NULL REFERENCES marca(id),
  nombre           VARCHAR(60) NOT NULL,
  disponible_desde INT         NOT NULL,
  UNIQUE (marca_id, nombre)
);

CREATE TABLE version (
  id        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  modelo_id BIGINT      NOT NULL REFERENCES modelo(id),
  nombre    VARCHAR(10) NOT NULL CHECK (nombre IN ('Base','Full')),
  valor_0km NUMERIC(15,0),
  UNIQUE (modelo_id, nombre)
);

CREATE TABLE tipo_uso (
  codigo VARCHAR(30)  PRIMARY KEY,
  nombre VARCHAR(60)  NOT NULL,
  factor NUMERIC(4,2) NOT NULL
);

CREATE TABLE uso_permitido (
  tipo_vehiculo   VARCHAR(10) NOT NULL CHECK (tipo_vehiculo IN ('AUTO','MOTO','CAMIONETA','CAMION')),
  tipo_uso_codigo VARCHAR(30) NOT NULL REFERENCES tipo_uso(codigo),
  PRIMARY KEY (tipo_vehiculo, tipo_uso_codigo)
);

CREATE TABLE plan (
  codigo       VARCHAR(30)  PRIMARY KEY,
  nombre       VARCHAR(60)  NOT NULL,
  descripcion  VARCHAR(200) NOT NULL,
  tasa_mensual NUMERIC(6,4) NOT NULL
);

CREATE TABLE tramo_antiguedad (
  id     BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  desde  INT          NOT NULL,
  hasta  INT,
  factor NUMERIC(4,2) NOT NULL
);

CREATE TABLE tramo_edad (
  id     BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  desde  INT          NOT NULL,
  hasta  INT,
  factor NUMERIC(4,2) NOT NULL
);

CREATE TABLE parametro (
  clave VARCHAR(50) PRIMARY KEY,
  valor VARCHAR(20) NOT NULL
);

CREATE TABLE cotizacion (
  id                    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  numero                VARCHAR(15)   NOT NULL UNIQUE,
  productor_id          BIGINT        NOT NULL REFERENCES productor(id),
  cliente_id            BIGINT        NOT NULL REFERENCES cliente(id),
  version_id            BIGINT        NOT NULL REFERENCES version(id),
  anio_fabricacion      INT           NOT NULL,
  tipo_uso_codigo       VARCHAR(30)   NOT NULL REFERENCES tipo_uso(codigo),
  patente               CHAR(6)       NOT NULL CHECK (patente ~ '^[A-Z]{3}[0-9]{3}$'),
  plan_codigo           VARCHAR(30)   NOT NULL REFERENCES plan(codigo),
  valor_0km             NUMERIC(15,0) NOT NULL,
  antiguedad            INT           NOT NULL,
  edad_cliente          INT,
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
  vence_el              DATE          NOT NULL,
  CHECK (suma_asegurada BETWEEN suma_minima AND suma_maxima),
  CHECK (anio_fabricacion >= 2010)
);

CREATE TABLE poliza (
  id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  numero         VARCHAR(15) NOT NULL UNIQUE,
  cotizacion_id  BIGINT      NOT NULL UNIQUE REFERENCES cotizacion(id),
  fecha_inicio   DATE        NOT NULL,
  fecha_fin      DATE        NOT NULL,
  estado         VARCHAR(10) NOT NULL CHECK (estado IN ('ACTIVE','EXPIRED')),
  emitida_en     TIMESTAMPTZ NOT NULL,
  CHECK (fecha_fin > fecha_inicio)
);

CREATE TABLE secuencia (
  tipo         VARCHAR(3) NOT NULL CHECK (tipo IN ('COT','POL')),
  anio         INT        NOT NULL,
  ultimo_valor INT        NOT NULL,
  PRIMARY KEY (tipo, anio)
);

CREATE INDEX ix_cotizacion_productor ON cotizacion (productor_id, creada_en DESC);
