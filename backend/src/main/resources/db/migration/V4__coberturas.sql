-- Coberturas y su inclusion por plan (datos-iniciales.md 4.1, modelo-de-datos.md). Una fila de plan_cobertura =
-- el plan incluye la cobertura.

CREATE TABLE cobertura (
  codigo      VARCHAR(40)  PRIMARY KEY,
  nombre      VARCHAR(100) NOT NULL,
  descripcion VARCHAR(255) NOT NULL,
  orden       INTEGER      NOT NULL UNIQUE
);

CREATE TABLE plan_cobertura (
  plan_codigo      VARCHAR(30) NOT NULL REFERENCES plan (codigo),
  cobertura_codigo VARCHAR(40) NOT NULL REFERENCES cobertura (codigo),
  PRIMARY KEY (plan_codigo, cobertura_codigo)
);

INSERT INTO cobertura (codigo, nombre, descripcion, orden) VALUES
  ('RESPONSABILIDAD_CIVIL','Responsabilidad civil','Daños físicos o materiales causados a terceros.',1),
  ('ROBO_HURTO','Robo o hurto, total y parcial','Robo o hurto del vehículo o de sus partes.',2),
  ('INCENDIO','Incendio, total y parcial','Daños por incendio del vehículo.',3),
  ('DESTRUCCION_TOTAL','Destrucción total','Si el vehículo queda destruido, se paga la suma asegurada.',4),
  ('GRANIZO','Granizo','Daños causados por granizo.',5),
  ('CRISTALES','Cristales','Roturas de los cristales del vehículo.',6),
  ('DANOS_PARCIALES_PROPIO','Daños parciales al propio vehículo','Daños parciales del propio vehículo por accidente.',7);

INSERT INTO plan_cobertura (plan_codigo, cobertura_codigo) VALUES
  ('RC','RESPONSABILIDAD_CIVIL'),
  ('TERCEROS_COMPLETO','RESPONSABILIDAD_CIVIL'),
  ('TERCEROS_COMPLETO','ROBO_HURTO'),
  ('TERCEROS_COMPLETO','INCENDIO'),
  ('TERCEROS_COMPLETO','DESTRUCCION_TOTAL'),
  ('TERCEROS_COMPLETO','GRANIZO'),
  ('TERCEROS_COMPLETO','CRISTALES'),
  ('TODO_RIESGO','RESPONSABILIDAD_CIVIL'),
  ('TODO_RIESGO','ROBO_HURTO'),
  ('TODO_RIESGO','INCENDIO'),
  ('TODO_RIESGO','DESTRUCCION_TOTAL'),
  ('TODO_RIESGO','GRANIZO'),
  ('TODO_RIESGO','CRISTALES'),
  ('TODO_RIESGO','DANOS_PARCIALES_PROPIO');
