-- UX8 / DEC-091: tokens cuya sesion el productor cerro. Se identifican por el jti del JWT.
CREATE TABLE sesion_revocada (
  jti   VARCHAR(36) PRIMARY KEY,
  vence TIMESTAMPTZ NOT NULL
);
