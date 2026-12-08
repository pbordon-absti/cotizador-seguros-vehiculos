-- Catalogo: zonas, ubicaciones, usos, planes, tramos, parametros, marcas, modelos y versiones
-- (datos-iniciales.md, secciones 1 a 6 y 9). Ids fijos [D-25]; Full = Base x 1,15 ya calculado.

INSERT INTO zona (codigo, descripcion, factor) VALUES
  ('ZONA_1','CABA',1.20),
  ('ZONA_2','Gran Buenos Aires',1.15),
  ('ZONA_3','La Plata',1.10),
  ('ZONA_4','Córdoba Capital',1.05),
  ('ZONA_5','Rosario',1.10),
  ('ZONA_6','Interior de Buenos Aires',1.00),
  ('ZONA_7','Interior del país',0.95);

INSERT INTO ubicacion (id, provincia, localidad, zona_codigo) OVERRIDING SYSTEM VALUE VALUES
  (1,'CABA','CABA','ZONA_1'),
  (2,'Buenos Aires','Quilmes','ZONA_2'),
  (3,'Buenos Aires','La Matanza','ZONA_2'),
  (4,'Buenos Aires','San Isidro','ZONA_2'),
  (5,'Buenos Aires','La Plata','ZONA_3'),
  (6,'Buenos Aires','Mar del Plata','ZONA_6'),
  (7,'Córdoba','Córdoba','ZONA_4'),
  (8,'Córdoba','Villa María','ZONA_7'),
  (9,'Santa Fe','Rosario','ZONA_5'),
  (10,'Mendoza','Mendoza','ZONA_7');

INSERT INTO tipo_uso (codigo, nombre, factor) VALUES
  ('PARTICULAR','Particular',1.00),
  ('AGRICOLA','Agrícola',1.05),
  ('COMERCIAL','Comercial',1.10),
  ('TRANSPORTE_CARGA','Transporte de carga',1.25),
  ('DELIVERY','Delivery',1.30),
  ('TRANSPORTE_PASAJEROS','Transporte de pasajeros',1.35),
  ('TAXI_REMIS','Taxi / remís',1.40);

INSERT INTO uso_permitido (tipo_vehiculo, tipo_uso_codigo) VALUES
  ('AUTO','PARTICULAR'),('MOTO','PARTICULAR'),('CAMIONETA','PARTICULAR'),('CAMION','PARTICULAR'),
  ('CAMIONETA','AGRICOLA'),('CAMION','AGRICOLA'),
  ('AUTO','COMERCIAL'),('MOTO','COMERCIAL'),('CAMIONETA','COMERCIAL'),('CAMION','COMERCIAL'),
  ('CAMIONETA','TRANSPORTE_CARGA'),('CAMION','TRANSPORTE_CARGA'),
  ('AUTO','DELIVERY'),('MOTO','DELIVERY'),('CAMIONETA','DELIVERY'),
  ('CAMION','TRANSPORTE_PASAJEROS'),
  ('AUTO','TAXI_REMIS');

INSERT INTO plan (codigo, nombre, descripcion, tasa_mensual) VALUES
  ('RC','RC — Responsabilidad civil','Daños a terceros',0.0010),
  ('TERCEROS_COMPLETO','Terceros completo','RC + robo e incendio totales y parciales + destrucción total + granizo + cristales',0.0025),
  ('TODO_RIESGO','Todo riesgo','Terceros completo + daños parciales al propio vehículo',0.0045);

INSERT INTO tramo_antiguedad (desde, hasta, factor) VALUES
  (0,2,1.00),(3,5,1.05),(6,10,1.10),(11,NULL,1.20);

INSERT INTO tramo_edad (desde, hasta, factor) VALUES
  (18,24,1.30),(25,29,1.15),(30,59,1.00),(60,69,1.05),(70,NULL,1.15);

INSERT INTO parametro (clave, valor) VALUES
  ('IMPUESTO_PCT','0.21'),
  ('VIGENCIA_COTIZACION_DIAS','15'),
  ('INICIO_MAX_DIAS','30'),
  ('EDAD_MINIMA','18'),
  ('SESION_HORAS','8'),
  ('ANIO_MINIMO','2010'),
  ('DEPRECIACION_ANUAL','0.05'),
  ('PISO_VALUACION','0.30'),
  ('SUMA_MIN_PCT','0.80'),
  ('SUMA_MAX_PCT','1.20'),
  ('PAGINA_TAMANIO_DEFECTO','20'),
  ('PAGINA_TAMANIO_MAX','100');

INSERT INTO marca (id, tipo_vehiculo, nombre) OVERRIDING SYSTEM VALUE VALUES
  (1,'AUTO','Toyota'),
  (2,'AUTO','Volkswagen'),
  (3,'AUTO','Fiat'),
  (4,'MOTO','Honda'),
  (5,'MOTO','Yamaha'),
  (6,'MOTO','Motomel'),
  (7,'CAMIONETA','Toyota'),
  (8,'CAMIONETA','Ford'),
  (9,'CAMIONETA','Volkswagen'),
  (10,'CAMION','Mercedes-Benz'),
  (11,'CAMION','Iveco'),
  (12,'CAMION','Scania');

INSERT INTO modelo (id, marca_id, nombre, disponible_desde) OVERRIDING SYSTEM VALUE VALUES
  (1,1,'Etios',2010),
  (2,1,'Corolla',2010),
  (3,2,'Gol',2010),
  (4,2,'Polo',2018),
  (5,3,'Cronos',2018),
  (6,3,'Argo',2010),
  (7,4,'Wave 110',2010),
  (8,4,'CB 250 Twister',2010),
  (9,5,'YBR 125',2010),
  (10,5,'FZ 25',2010),
  (11,6,'Blitz 110',2010),
  (12,6,'Skua 250',2010),
  (13,7,'Hilux',2010),
  (14,7,'SW4',2010),
  (15,8,'Ranger',2010),
  (16,8,'Maverick',2022),
  (17,9,'Amarok',2010),
  (18,9,'Saveiro',2010),
  (19,10,'Accelo',2010),
  (20,10,'Atego',2010),
  (21,11,'Tector',2010),
  (22,11,'Daily',2010),
  (23,12,'Serie P',2010),
  (24,12,'Serie R',2010);

INSERT INTO version (id, modelo_id, nombre, valor_0km) OVERRIDING SYSTEM VALUE VALUES
  (11,1,'Base',22000000),
  (12,1,'Full',25300000),
  (21,2,'Base',38000000),
  (22,2,'Full',43700000),
  (31,3,'Base',18000000),
  (32,3,'Full',20700000),
  (41,4,'Base',28000000),
  (42,4,'Full',32200000),
  (51,5,'Base',25000000),
  (52,5,'Full',28750000),
  (61,6,'Base',23000000),
  (62,6,'Full',26450000),
  (71,7,'Base',2500000),
  (72,7,'Full',2875000),
  (81,8,'Base',7000000),
  (82,8,'Full',8050000),
  (91,9,'Base',4000000),
  (92,9,'Full',4600000),
  (101,10,'Base',7500000),
  (102,10,'Full',8625000),
  (111,11,'Base',1800000),
  (112,11,'Full',2070000),
  (121,12,'Base',4500000),
  (122,12,'Full',5175000),
  (131,13,'Base',55000000),
  (132,13,'Full',63250000),
  (141,14,'Base',70000000),
  (142,14,'Full',80500000),
  (151,15,'Base',52000000),
  (152,15,'Full',59800000),
  (161,16,'Base',45000000),
  (162,16,'Full',51750000),
  (171,17,'Base',60000000),
  (172,17,'Full',69000000),
  (181,18,'Base',26000000),
  (182,18,'Full',29900000),
  (191,19,'Base',85000000),
  (192,19,'Full',97750000),
  (201,20,'Base',120000000),
  (202,20,'Full',138000000),
  (211,21,'Base',110000000),
  (212,21,'Full',126500000),
  (221,22,'Base',70000000),
  (222,22,'Full',80500000),
  (231,23,'Base',150000000),
  (232,23,'Full',172500000),
  (241,24,'Base',210000000),
  (242,24,'Full',241500000);

-- Reajuste de secuencias de identidad tras los ids fijos
SELECT setval(pg_get_serial_sequence('ubicacion','id'), (SELECT MAX(id) FROM ubicacion));
SELECT setval(pg_get_serial_sequence('marca','id'), (SELECT MAX(id) FROM marca));
SELECT setval(pg_get_serial_sequence('modelo','id'), (SELECT MAX(id) FROM modelo));
SELECT setval(pg_get_serial_sequence('version','id'), (SELECT MAX(id) FROM version));
