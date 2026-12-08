# Datos iniciales — Cotizador de seguros de vehículos

Parte de la SPEC (índice en `README.md`). Es **exactamente** lo que cargan las migraciones Flyway `V2__catalogo.sql` y `V3__datos_demo.sql` (`modelo-de-datos.md`, sección 3). Todo es ficticio (relevamiento, nota inicial). Los valores de negocio vienen del relevamiento y del manual; no se cambian acá sin cambiar primero esos documentos.

**Identificadores fijos [D-25]:** los `id` de las tablas están definidos en este archivo para que las pruebas (`criterios-de-aceptacion.md`) y las migraciones usen los mismos. Versión: `id = modelo.id × 10 + 1` (Base) o `+ 2` (Full).

---

## 1. Zonas (`zona`)

| codigo | descripcion | factor |
|---|---|---|
| ZONA_1 | CABA | 1,20 |
| ZONA_2 | Gran Buenos Aires | 1,15 |
| ZONA_3 | La Plata | 1,10 |
| ZONA_4 | Córdoba Capital | 1,05 |
| ZONA_5 | Rosario | 1,10 |
| ZONA_6 | Interior de Buenos Aires | 1,00 |
| ZONA_7 | Interior del país | 0,95 |

## 2. Ubicaciones (`ubicacion`)

| id | provincia | localidad | zona |
|---|---|---|---|
| 1 | CABA | CABA | ZONA_1 |
| 2 | Buenos Aires | Quilmes | ZONA_2 |
| 3 | Buenos Aires | La Matanza | ZONA_2 |
| 4 | Buenos Aires | San Isidro | ZONA_2 |
| 5 | Buenos Aires | La Plata | ZONA_3 |
| 6 | Buenos Aires | Mar del Plata | ZONA_6 |
| 7 | Córdoba | Córdoba | ZONA_4 |
| 8 | Córdoba | Villa María | ZONA_7 |
| 9 | Santa Fe | Rosario | ZONA_5 |
| 10 | Mendoza | Mendoza | ZONA_7 |

## 3. Tipos de uso (`tipo_uso`) y usos permitidos (`uso_permitido`)

| codigo | nombre | factor | AUTO | MOTO | CAMIONETA | CAMION |
|---|---|---|---|---|---|---|
| PARTICULAR | Particular | 1,00 | ✓ | ✓ | ✓ | ✓ |
| AGRICOLA | Agrícola | 1,05 |  |  | ✓ | ✓ |
| COMERCIAL | Comercial | 1,10 | ✓ | ✓ | ✓ | ✓ |
| TRANSPORTE_CARGA | Transporte de carga | 1,25 |  |  | ✓ | ✓ |
| DELIVERY | Delivery | 1,30 | ✓ | ✓ | ✓ |  |
| TRANSPORTE_PASAJEROS | Transporte de pasajeros | 1,35 |  |  |  | ✓ |
| TAXI_REMIS | Taxi / remís | 1,40 | ✓ |  |  |  |

## 4. Planes (`plan`)

| codigo | nombre | descripcion | tasa_mensual |
|---|---|---|---|
| RC | RC — Responsabilidad civil | Daños a terceros | 0,0010 |
| TERCEROS_COMPLETO | Terceros completo | RC + robo e incendio totales y parciales + destrucción total + granizo + cristales | 0,0025 |
| TODO_RIESGO | Todo riesgo | Terceros completo + daños parciales al propio vehículo | 0,0045 |

### 4.1. Coberturas (`cobertura`) y su inclusión por plan (`plan_cobertura`)

| orden | codigo | nombre | descripcion | RC | TERCEROS_COMPLETO | TODO_RIESGO |
|---|---|---|---|---|---|---|
| 1 | RESPONSABILIDAD_CIVIL | Responsabilidad civil | Daños físicos o materiales causados a terceros. | ✓ | ✓ | ✓ |
| 2 | ROBO_HURTO | Robo o hurto, total y parcial | Robo o hurto del vehículo o de sus partes. | | ✓ | ✓ |
| 3 | INCENDIO | Incendio, total y parcial | Daños por incendio del vehículo. | | ✓ | ✓ |
| 4 | DESTRUCCION_TOTAL | Destrucción total | Si el vehículo queda destruido, se paga la suma asegurada. | | ✓ | ✓ |
| 5 | GRANIZO | Granizo | Daños causados por granizo. | | ✓ | ✓ |
| 6 | CRISTALES | Cristales | Roturas de los cristales del vehículo. | | ✓ | ✓ |
| 7 | DANOS_PARCIALES_PROPIO | Daños parciales al propio vehículo | Daños parciales del propio vehículo por accidente. | | | ✓ |

Una celda con ✓ es una fila de `plan_cobertura`. Coincide con las descripciones de los planes de la tabla anterior y con la regla P5 del manual.

## 5. Tramos de antigüedad (`tramo_antiguedad`) y de edad (`tramo_edad`)

| tabla | desde | hasta | factor |
|---|---|---|---|
| antigüedad | 0 | 2 | 1,00 |
| antigüedad | 3 | 5 | 1,05 |
| antigüedad | 6 | 10 | 1,10 |
| antigüedad | 11 | (sin tope) | 1,20 |
| edad | 18 | 24 | 1,30 |
| edad | 25 | 29 | 1,15 |
| edad | 30 | 59 | 1,00 |
| edad | 60 | 69 | 1,05 |
| edad | 70 | (sin tope) | 1,15 |

La empresa (CUIT) no tiene tramo de edad: factor fijo 1,00 (Manual 7.6).

## 6. Parámetros (`parametro`) **[D-21]**

| clave | valor | Regla |
|---|---|---|
| IMPUESTO_PCT | 0.21 | Manual 7.1 |
| VIGENCIA_COTIZACION_DIAS | 15 | Q3 |
| INICIO_MAX_DIAS | 30 | E4 |
| EDAD_MINIMA | 18 | C5 |
| SESION_HORAS | 8 | Manual 5.1 |
| ANIO_MINIMO | 2010 | V3 |
| DEPRECIACION_ANUAL | 0.05 | S2 |
| PISO_VALUACION | 0.30 | S2 |
| SUMA_MIN_PCT | 0.80 | S3 |
| SUMA_MAX_PCT | 1.20 | S3 |
| PAGINA_TAMANIO_DEFECTO | 20 | Manual 5.5 |
| PAGINA_TAMANIO_MAX | 100 | Manual 5.5 |

## 7. Productores (`productor`)

| id | nombre | email | matricula | contraseña de demo |
|---|---|---|---|---|
| 1 | Ana Torres | ana.torres@aseguradora.test | 12345 | `Demo2026!` |
| 2 | Diego Sosa | diego.sosa@aseguradora.test | 67890 | `Demo2026!` |

La contraseña se guarda como hash BCrypt (la migración guarda el hash, nunca el texto).

## 8. Clientes (`cliente`)

| id | tipo | numero_documento | nombre / razón social | nacimiento | ubicación |
|---|---|---|---|---|---|
| 1 | DNI | 30123456 | Lucía Fernández | 2004-03-15 | 1 (CABA) |
| 2 | DNI | 35987654 | Martín Gómez | 1999-07-02 | 2 (Quilmes) |
| 3 | DNI | 25456789 | Carolina Ruiz | 1981-05-10 | 7 (Córdoba) |
| 4 | DNI | 8765432 | Jorge Pereyra | 1954-02-08 | 10 (Mendoza) |
| 5 | CUIT | 30712345671 | Transportes del Litoral S.A. | — | 9 (Rosario) |
| 6 | CUIT | 30709876542 | Agro Pampa S.R.L. | — | 5 (La Plata) |

El CUIT se guarda normalizado a 11 dígitos, sin guiones (`30-71234567-1` es `30712345671`).

**Datos de contacto [D-26, propuesta]:** el relevamiento dice que todos tienen email, teléfono, domicilio y código postal ficticios, pero no los da. Se proponen estos (a aprobar):

| id | email | teléfono | domicilio | código postal |
|---|---|---|---|---|
| 1 | lucia.fernandez@cliente.test | 11-5555-0001 | Calle Ficticia 100 | 1001 |
| 2 | martin.gomez@cliente.test | 11-5555-0002 | Calle Ficticia 200 | 1002 |
| 3 | carolina.ruiz@cliente.test | 11-5555-0003 | Calle Ficticia 300 | 1003 |
| 4 | jorge.pereyra@cliente.test | 11-5555-0004 | Calle Ficticia 400 | 1004 |
| 5 | contacto@transportesdellitoral.test | 11-5555-0005 | Calle Ficticia 500 | 1005 |
| 6 | contacto@agropampa.test | 11-5555-0006 | Calle Ficticia 600 | 1006 |

## 9. Catálogo de vehículos

Marcas (`marca`), modelos (`modelo`) y versiones (`version`). **Full = Base × 1,15** (guardado ya calculado). Disponible desde = primer año de fabricación en que se cotiza el modelo.

| marca id | tipo | marca |
|---|---|---|
| 1 | AUTO | Toyota |
| 2 | AUTO | Volkswagen |
| 3 | AUTO | Fiat |
| 4 | MOTO | Honda |
| 5 | MOTO | Yamaha |
| 6 | MOTO | Motomel |
| 7 | CAMIONETA | Toyota |
| 8 | CAMIONETA | Ford |
| 9 | CAMIONETA | Volkswagen |
| 10 | CAMION | Mercedes-Benz |
| 11 | CAMION | Iveco |
| 12 | CAMION | Scania |

| modelo id | marca id | tipo | marca | modelo | disponible desde | versión Base (id) · valor 0 km | versión Full (id) · valor 0 km |
|---|---|---|---|---|---|---|---|
| 1 | 1 | AUTO | Toyota | Etios | 2010 | 11 · 22.000.000 | 12 · 25.300.000 |
| 2 | 1 | AUTO | Toyota | Corolla | 2010 | 21 · 38.000.000 | 22 · 43.700.000 |
| 3 | 2 | AUTO | Volkswagen | Gol | 2010 | 31 · 18.000.000 | 32 · 20.700.000 |
| 4 | 2 | AUTO | Volkswagen | Polo | 2018 | 41 · 28.000.000 | 42 · 32.200.000 |
| 5 | 3 | AUTO | Fiat | Cronos | 2018 | 51 · 25.000.000 | 52 · 28.750.000 |
| 6 | 3 | AUTO | Fiat | Argo | 2010 | 61 · 23.000.000 | 62 · 26.450.000 |
| 7 | 4 | MOTO | Honda | Wave 110 | 2010 | 71 · 2.500.000 | 72 · 2.875.000 |
| 8 | 4 | MOTO | Honda | CB 250 Twister | 2010 | 81 · 7.000.000 | 82 · 8.050.000 |
| 9 | 5 | MOTO | Yamaha | YBR 125 | 2010 | 91 · 4.000.000 | 92 · 4.600.000 |
| 10 | 5 | MOTO | Yamaha | FZ 25 | 2010 | 101 · 7.500.000 | 102 · 8.625.000 |
| 11 | 6 | MOTO | Motomel | Blitz 110 | 2010 | 111 · 1.800.000 | 112 · 2.070.000 |
| 12 | 6 | MOTO | Motomel | Skua 250 | 2010 | 121 · 4.500.000 | 122 · 5.175.000 |
| 13 | 7 | CAMIONETA | Toyota | Hilux | 2010 | 131 · 55.000.000 | 132 · 63.250.000 |
| 14 | 7 | CAMIONETA | Toyota | SW4 | 2010 | 141 · 70.000.000 | 142 · 80.500.000 |
| 15 | 8 | CAMIONETA | Ford | Ranger | 2010 | 151 · 52.000.000 | 152 · 59.800.000 |
| 16 | 8 | CAMIONETA | Ford | Maverick | 2022 | 161 · 45.000.000 | 162 · 51.750.000 |
| 17 | 9 | CAMIONETA | Volkswagen | Amarok | 2010 | 171 · 60.000.000 | 172 · 69.000.000 |
| 18 | 9 | CAMIONETA | Volkswagen | Saveiro | 2010 | 181 · 26.000.000 | 182 · 29.900.000 |
| 19 | 10 | CAMION | Mercedes-Benz | Accelo | 2010 | 191 · 85.000.000 | 192 · 97.750.000 |
| 20 | 10 | CAMION | Mercedes-Benz | Atego | 2010 | 201 · 120.000.000 | 202 · 138.000.000 |
| 21 | 11 | CAMION | Iveco | Tector | 2010 | 211 · 110.000.000 | 212 · 126.500.000 |
| 22 | 11 | CAMION | Iveco | Daily | 2010 | 221 · 70.000.000 | 222 · 80.500.000 |
| 23 | 12 | CAMION | Scania | Serie P | 2010 | 231 · 150.000.000 | 232 · 172.500.000 |
| 24 | 12 | CAMION | Scania | Serie R | 2010 | 241 · 210.000.000 | 242 · 241.500.000 |

Verificación: 12 marcas, 24 modelos, 48 versiones.

## 10. Fixtures solo para pruebas

No forman parte de la carga inicial; los crean las pruebas (`criterios-de-aceptacion.md`, sección 1): clientes **Menor** (DNI 50000001, nacido 2008-11-20) y **Cumple hoy** (DNI 50000002, nacido 2008-11-19), y la versión **9001** sin `valor_0km`.
