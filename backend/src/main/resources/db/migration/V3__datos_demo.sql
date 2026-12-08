-- Datos de demostracion (datos-iniciales.md, secciones 7 y 8; contactos D-26, aprobados en DEC-024).
-- Contrasena de demo: hash BCrypt, nunca texto claro.

INSERT INTO productor (id, nombre, email, password_hash, matricula) OVERRIDING SYSTEM VALUE VALUES
  (1,'Ana Torres','ana.torres@aseguradora.test','$2a$10$/19zGJJP51Fu0ShF4S8Gh.oJyEtQZGl4LoYbw1D17nQlEA2oCTjw6','12345'),
  (2,'Diego Sosa','diego.sosa@aseguradora.test','$2a$10$/19zGJJP51Fu0ShF4S8Gh.oJyEtQZGl4LoYbw1D17nQlEA2oCTjw6','67890');

INSERT INTO cliente (id, tipo_documento, numero_documento, nombre, apellido, razon_social, fecha_nacimiento,
                     email, telefono, domicilio, codigo_postal, ubicacion_id) OVERRIDING SYSTEM VALUE VALUES
  (1,'DNI','30123456','Lucía','Fernández',NULL,DATE '2004-03-15','lucia.fernandez@cliente.test','11-5555-0001','Calle Ficticia 100','1001',1),
  (2,'DNI','35987654','Martín','Gómez',NULL,DATE '1999-07-02','martin.gomez@cliente.test','11-5555-0002','Calle Ficticia 200','1002',2),
  (3,'DNI','25456789','Carolina','Ruiz',NULL,DATE '1981-05-10','carolina.ruiz@cliente.test','11-5555-0003','Calle Ficticia 300','1003',7),
  (4,'DNI','8765432','Jorge','Pereyra',NULL,DATE '1954-02-08','jorge.pereyra@cliente.test','11-5555-0004','Calle Ficticia 400','1004',10),
  (5,'CUIT','30712345671',NULL,NULL,'Transportes del Litoral S.A.',NULL,'contacto@transportesdellitoral.test','11-5555-0005','Calle Ficticia 500','1005',9),
  (6,'CUIT','30709876542',NULL,NULL,'Agro Pampa S.R.L.',NULL,'contacto@agropampa.test','11-5555-0006','Calle Ficticia 600','1006',5);

SELECT setval(pg_get_serial_sequence('productor','id'), (SELECT MAX(id) FROM productor));
SELECT setval(pg_get_serial_sequence('cliente','id'), (SELECT MAX(id) FROM cliente));
