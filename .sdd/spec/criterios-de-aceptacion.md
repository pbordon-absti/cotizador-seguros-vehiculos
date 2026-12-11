# Criterios de aceptación

Cada criterio es un caso **con datos y fecha fijos y un resultado exacto**: se decide sin interpretar. Cada uno cita la **regla del manual** que verifica y se convierte en **un test automático**. Una etapa está terminada cuando pasan todos sus criterios.

Entrada: `../manual-funcional/manual-funcional.md` (reglas C1…E10) · `datos-iniciales.md` · `api.md`.

## 1. Convenciones y datos de prueba

- **Reloj fijo (F-0):** `2026-11-19T10:00:00-03:00`, zona `America/Argentina/Buenos_Aires`, salvo que el criterio diga otro.
- **Base inicial (F-1):** los datos de `datos-iniciales.md`, sin cotizaciones, sin pólizas y sin filas en `secuencia`.
- **Productores (F-2):** **Ana** (id 1, ana.torres@aseguradora.test) y **Diego** (id 2, diego.sosa@aseguradora.test); clave de ambos `Demo2026!`. Salvo que se diga otra cosa, quien llama es Ana.
- **Clientes que existen solo en las pruebas (F-3)** (no están en los datos iniciales), personas de CABA (ubicación 1):
  - **Menor:** DNI 50000001, nacido el 20/11/2008 → el 19/11/2026 tiene 17 años.
  - **Cumple hoy:** DNI 50000002, nacido el 19/11/2008 → el 19/11/2026 cumple 18.
- **Versión sin valuación (F-4):** versión id 9001 del modelo 3, con `valor_0km` nulo. Solo en pruebas.
- **Cuerpos de pedido reutilizados** (`calcular` y `guardar`):

| Cuerpo | tipoDocumento · numeroDocumento | tipoVehiculo · anioFabricacion · versionId | tipoUso | patente | plan | sumaAsegurada |
|---|---|---|---|---|---|---|
| **B1** (caso 1) | DNI · 30123456 | AUTO · 2018 · 31 (Gol Base) | PARTICULAR | abc123 | TERCEROS_COMPLETO | 10800000 |
| **B2** (caso 2) | CUIT · 30-71234567-1 | CAMION · 2014 · 211 (Tector Base) | TRANSPORTE_CARGA | XYZ789 | RC | 50000000 |
| **B6** (caso 6) | DNI · 8765432 | MOTO · 2022 · 71 (Wave 110 Base) | DELIVERY | MNB456 | TODO_RIESGO | 2000000 |

- **Formato de los importes en JSON:** números con 2 decimales (`10800000.00`). En los mensajes de error, con punto de miles y sin decimales si son enteros (`$ 8.640.000`).
- **Columna Prueba:** nombre del test automático (inglés). Los de `pricing` son unitarios; los de API son de integración con PostgreSQL real; los `FE:` son de componente en Angular.

## 2. Ingreso y sesión

| ID | Regla | Dado | Cuando | Entonces | Prueba |
|---|---|---|---|---|---|
| CA-AUT-01 | Manual 5.1 | F-0, F-1 | `POST /auth/login` con ana.torres@aseguradora.test y `Demo2026!` | 200; `token` no vacío; `productor.nombre` = "Ana Torres"; `expiraEn` = `2026-11-19T18:00:00-03:00` | `logsInWithValidCredentials()` |
| CA-AUT-02 | Manual 5.1, 9 | F-0 | Login de Ana con clave `mala` | 401, código `LOGIN_INVALIDO`, mensaje "Usuario o contraseña incorrectos", `campo` nulo | `rejectsWrongPassword()` |
| CA-AUT-03 | Manual 5.1, 9 | F-0 | Login con nadie@aseguradora.test y `Demo2026!` | 401, **mismo** código y mismo mensaje que CA-AUT-02 | `sameMessageForUnknownUserAndBadPassword()` |
| CA-AUT-04 | Manual 5.1 | Sin cabecera `Authorization` | `GET /cotizaciones` | 401, código `NO_AUTENTICADO`, mensaje "La sesión venció. Ingresá de nuevo" | `rejectsRequestsWithoutToken()` |
| CA-AUT-05 | Manual 5.1 | Token emitido a las 10:00; reloj 17:59:59 | `GET /cotizaciones` | 200 | `tokenStillValidBefore8Hours()` |
| CA-AUT-06 | Manual 5.1 | Token emitido a las 10:00; reloj 18:00:01 | `GET /cotizaciones` | 401 `NO_AUTENTICADO` | `tokenExpiresAfter8Hours()` |
| CA-AUT-07 | Manual 5.1 | Token con la firma alterada | `GET /cotizaciones` | 401 `NO_AUTENTICADO` | `rejectsTamperedToken()` |
| CA-AUT-08 | UX8 | F-0 | Login de Ana, `POST /auth/logout` con ese token y después `GET /cotizaciones` con el mismo token | El logout responde 204; el `GET` responde 401 `NO_AUTENTICADO` con el mensaje de CA-AUT-04 | `revokesTokenOnLogout()` |
| CA-AUT-09 | UX8 | Sin cabecera `Authorization` | `POST /auth/logout` | 401 `NO_AUTENTICADO` | `rejectsLogoutWithoutToken()` |
| CA-AUT-10 | UX8 | F-0; Ana ingresa dos veces y tiene dos tokens | Cierra la sesión del primer token | El segundo token sigue respondiendo 200 en una ruta protegida | `logoutRevokesOnlyThatToken()` |

## 3. Cliente

| ID | Regla | Dado | Cuando | Entonces | Prueba |
|---|---|---|---|---|---|
| CA-CLI-01 | C1 | F-1 | `GET /clientes?tipoDocumento=DNI&numero=30123456` | 200; nombre "Lucía"; apellido "Fernández"; `fechaNacimiento` 2004-03-15; `edad` 22; localidad "CABA"; provincia "CABA"; zona `ZONA_1` | `findsExistingClient_C1()` |
| CA-CLI-02 | C1 | F-1 | DNI 99999999 | 404, `CLIENTE_NO_ENCONTRADO`, "Cliente no encontrado" | `rejectsUnknownClient_C1()` |
| CA-CLI-03 | C2 | F-1 | `tipoDocumento=CUIT&numero=30-71234567-1` | 200; `razonSocial` "Transportes del Litoral S.A."; `nombre`, `fechaNacimiento` y `edad` nulos; zona `ZONA_5` | `cuitIdentifiesCompany_C2()` |
| CA-CLI-04 | C2 | F-1 | `tipoDocumento=DNI&numero=30712345671` (11 dígitos) | 400, `DOCUMENTO_INVALIDO`, "El número de documento no es válido", `campo` "numero" | `dniTypeRejectsCuitNumber_C2()` |
| CA-CLI-05 | C3 | F-1 | DNI `8765432` (7 dígitos) | 200; cliente "Jorge Pereyra"; `edad` 72 | `acceptsDniOf7Digits_C3()` |
| CA-CLI-06 | C3 | F-1 | DNI `123456` (6 dígitos) | 400 `DOCUMENTO_INVALIDO` | `rejectsDniOf6Digits_C3()` |
| CA-CLI-07 | C3 | F-1 | DNI `123456789` (9 dígitos) | 400 `DOCUMENTO_INVALIDO` | `rejectsDniOf9Digits_C3()` |
| CA-CLI-08 | C3 | F-1 | DNI `12A45678` | 400 `DOCUMENTO_INVALIDO` | `rejectsNonNumericDni_C3()` |
| CA-CLI-09 | C4 | F-1 | CUIT `30712345671` (sin guiones) | 200; mismo cliente que CA-CLI-03 | `acceptsCuitWithoutDashes_C4()` |
| CA-CLI-10 | C4 | F-1 | CUIT `30-71234567-2` (dígito verificador incorrecto) | 400 `DOCUMENTO_INVALIDO` | `rejectsCuitWithBadCheckDigit_C4()` |
| CA-CLI-11 | C4 | F-1 | CUIT `30-7123456-1` (10 dígitos) | 400 `DOCUMENTO_INVALIDO` | `rejectsCuitOf10Digits_C4()` |
| CA-CLI-12 | C4 | F-1 | CUIT `30-70987654-2` | 200; "Agro Pampa S.R.L."; zona `ZONA_3` | `acceptsSecondSeedCuit_C4()` |
| CA-CLI-13 | C7 | F-1 | DNI 35987654 | 200; "Martín Gómez"; localidad "Quilmes"; provincia "Buenos Aires"; zona `ZONA_2` | `zoneComesFromClientLocality_C7()` |
| CA-CLI-14 | Manual 7.6 | Reloj 2026-03-14 | DNI 30123456 | `edad` 21 (cumple 22 el 15/03) | `ageIsCompletedYearsBeforeBirthday()` |
| CA-CLI-15 | Manual 7.6 | Reloj 2026-03-15 | DNI 30123456 | `edad` 22 | `ageOnBirthday()` |
| CA-CLI-16 | C6 | F-1 | `PUT`, `PATCH`, `POST` y `DELETE` sobre `/clientes` y `/clientes/1` | Ninguna responde 2xx (404 o 405) | `noEndpointModifiesClient_C6()` |

## 4. Catálogo y valuación

| ID | Regla | Dado | Cuando | Entonces | Prueba |
|---|---|---|---|---|---|
| CA-CAT-01 | V4 | F-1 | `GET /catalogo/marcas?tipo=AUTO&anio=2017` | 200; 3 marcas: Toyota, Volkswagen, Fiat | `listsBrandsOfTypeForYear_V4()` |
| CA-CAT-02 | V4 | F-1 | `GET /catalogo/modelos?tipo=AUTO&anio=2017&marcaId=2` (Volkswagen) | 200; solo "Gol" (el Polo está disponible desde 2018) | `hidesModelNotYetAvailable_V4()` |
| CA-CAT-03 | V4 | F-1 | Ídem con `anio=2018` | 200; "Gol" y "Polo" | `showsModelFromItsFirstYear_V4()` |
| CA-CAT-04 | V4 | F-1 | `modelos?tipo=CAMIONETA&anio=2021&marcaId=8` (Ford) | 200; solo "Ranger" | `hidesMaverickBefore2022_V4()` |
| CA-CAT-05 | V4 | F-1 | Ídem con `anio=2022` | 200; "Ranger" y "Maverick" | `showsMaverickFrom2022_V4()` |
| CA-CAT-06 | V4 | F-1 | `marcas?tipo=MOTO&anio=2010` | 200; Honda, Yamaha, Motomel | `listsMotoBrands_V4()` |
| CA-CAT-07 | V3 | F-1 | `marcas?tipo=AUTO&anio=2009` y `anio=2027` | Ambas 400 `PARAMETRO_INVALIDO`, `campo` "anio" | `rejectsYearOutsideRange_V3()` |
| CA-CAT-08 | V3 | F-1 | `marcas?tipo=AUTO&anio=2010` y `anio=2026` | Ambas 200 | `acceptsRangeLimits_V3()` |
| CA-CAT-09 | V1 | F-1 | `marcas?tipo=BICICLETA&anio=2018` | 400 `PARAMETRO_INVALIDO`, `campo` "tipo" | `rejectsUnknownVehicleType_V1()` |
| CA-CAT-10 | V5 | F-1 | `GET /catalogo/usos?tipo=AUTO` | PARTICULAR, COMERCIAL, TAXI_REMIS, DELIVERY | `allowedUsesForAuto_V5()` |
| CA-CAT-11 | V5 | F-1 | `usos?tipo=MOTO` | PARTICULAR, COMERCIAL, DELIVERY | `allowedUsesForMoto_V5()` |
| CA-CAT-12 | V5 | F-1 | `usos?tipo=CAMIONETA` | PARTICULAR, COMERCIAL, TRANSPORTE_CARGA, AGRICOLA, DELIVERY | `allowedUsesForPickup_V5()` |
| CA-CAT-13 | V5 | F-1 | `usos?tipo=CAMION` | PARTICULAR, COMERCIAL, TRANSPORTE_CARGA, TRANSPORTE_PASAJEROS, AGRICOLA | `allowedUsesForTruck_V5()` |
| CA-CAT-14 | P2 | F-1 | `GET /catalogo/planes` | 3 planes: `RC` "RC — Responsabilidad civil", `TERCEROS_COMPLETO` "Terceros completo", `TODO_RIESGO` "Todo riesgo", cada uno con su descripción del manual 5.2 | `listsThreePlans_P2()` |
| CA-CAT-15 | V4 | F-1 | `GET /catalogo/versiones?modeloId=3` | "Base" (id 31) y "Full" (id 32) | `listsVersionsOfModel_V4()` |
| CA-CAT-16 | V4 | F-1 | `versiones?modeloId=999` | 404 `MODELO_NO_ENCONTRADO` | `rejectsUnknownModel()` |
| CA-CAT-17 | P5 | F-1 | `GET /catalogo/planes` | Cada plan trae 7 coberturas, en este orden: RESPONSABILIDAD_CIVIL, ROBO_HURTO, INCENDIO, DESTRUCCION_TOTAL, GRANIZO, CRISTALES, DANOS_PARCIALES_PROPIO. `incluida`: RC solo la 1.ª; TERCEROS_COMPLETO las 6 primeras; TODO_RIESGO las 7 | `listsCoverageMatrix_P5()` |
| CA-CAT-18 | P5 | F-1 | `GET /catalogo/planes` | Cada cobertura trae `codigo`, `nombre` y `descripcion` no vacíos | `coverageHasCodeNameAndDescription_P5()` |
| CA-VAL-01 | S1, S3 | F-0 | `GET /valuacion?versionId=31&anio=2018` | 200; `valor0km` 18000000; `antiguedad` 8; `sugerida` 10800000.00; `minima` 8640000.00; `maxima` 12960000.00 | `computesSuggestedMinMax_S3()` |
| CA-VAL-02 | S2 | F-0 | `versionId=11&anio=2010` (Etios Base) | `antiguedad` 16; `sugerida` 6600000.00 (piso del 30 %); `minima` 5280000.00; `maxima` 7920000.00 | `suggestedSumAppliesFloor_S2()` |
| CA-VAL-03 | S2 | F-0 | `versionId=11&anio=2013` | `antiguedad` 13; `sugerida` 7700000.00 (`22.000.000 × 0,35`, todavía sin piso) | `floorNotAppliedYet_S2()` |
| CA-VAL-04 | S2 | F-0 | `versionId=11&anio=2012` | `antiguedad` 14; `sugerida` 6600000.00 (justo en el piso) | `floorReachedAtAge14_S2()` |
| CA-VAL-05 | S2 | F-0 | `versionId=31&anio=2026` | `antiguedad` 0; `sugerida` 18000000.00 (sin depreciación) | `currentYearVehicleHasNoDepreciation_S2()` |
| CA-VAL-06 | S4 | F-0 | `versionId=112&anio=2025` (Blitz 110 Full, valor 0 km 2.070.000) | `sugerida` 1966500.00; `minima` 1573200.00; `maxima` 2359800.00 (**no** se redondean a miles) | `keepsAmountsWithoutRoundingToThousands_S4()` |
| CA-VAL-07 | S1 | F-0 | `versionId=32&anio=2026` (Gol Full) | `valor0km` 20700000 (= Base × 1,15); `sugerida` 20700000.00 | `fullVersionIsBasePlus15Percent_S1()` |
| CA-VAL-08 | S6 | F-0, F-4 | `versionId=9001&anio=2018` | 422, `SIN_VALUACION`, "No hay valuación disponible para este vehículo" | `rejectsWhenNoValuation_S6()` |
| CA-VAL-09 | V4 | F-0 | `versionId=999999&anio=2018` | 404 `VERSION_NO_ENCONTRADA` | `rejectsUnknownVersion()` |
| CA-VAL-10 | V4 | F-0 | `versionId=41&anio=2017` (Polo, disponible desde 2018) | 400 `PARAMETRO_INVALIDO`, `campo` "anio" | `rejectsModelNotAvailableThatYear_V4()` |

## 5. Cálculo del precio

Fecha de referencia: 19/11/2026. Todos los importes en ARS.

| ID | Regla | Dado | Cuando | Entonces | Prueba |
|---|---|---|---|---|---|
| CA-PRE-01 | Manual 7.7 ej. 1 | F-0, F-1 | `POST /cotizaciones/calcular` con **B1** | 200. Edad 22 → `factorEdad` 1.30; antigüedad 8 → `factorAntiguedad` 1.10; `factorGeografico` 1.20 (ZONA_1); `factorUso` 1.00; `tasaMensual` 0.0025. Rango de suma 8640000.00 a 12960000.00. Desglose: base 27000.00 → 32400.00 → 32400.00 → 35640.00 → 46332.00. **`primaMensual` 46332.00; `impuestos` 9729.72; `totalMensual` 56061.72**. `vehiculo.patente` "ABC123" | `matchesManualExample1()` |
| CA-PRE-02 | Manual 7.7 ej. 2 | F-0, F-1 | `calcular` con **B2** | 200. Empresa → `factorEdad` 1.00; antigüedad 12 → 1.20; geográfico 1.10 (ZONA_5); uso 1.25; `tasaMensual` 0.0010. Sugerida 44000000.00; rango 35200000.00 a 52800000.00. Desglose: 50000.00 → 55000.00 → 68750.00 → 82500.00 → 82500.00. **`primaMensual` 82500.00; `impuestos` 17325.00; `totalMensual` 99825.00** | `matchesManualExample2()` |
| CA-PRE-03 | S4, Manual 7.1 | F-0, F-1 | `calcular` con **B6** | 200. Edad 72 → 1.15; antigüedad 4 → 1.05; ZONA_7 → 0.95; DELIVERY → 1.30; tasa 0.0045. Sugerida 2000000.00. Desglose: 9000.00 → 8550.00 → 11115.00 → 11670.75 → 13421.36. **`primaMensual` 13421.36; `impuestos` 2818.49; `totalMensual` 16239.85** (el subtotal sin redondear es 13421.3625) | `roundsOnlyAtTheEnd_Case6()` |
| CA-PRE-04 | Manual 5.2 | F-0, F-1 | `calcular` con **B1**, y después `GET /cotizaciones` | `calcular` no guarda: el listado responde `contenido` vacío y `totalElementos` 0; la secuencia COT sigue sin filas | `calculateDoesNotSave()` |
| CA-PRE-05 | Manual 7.1 | Unitario `pricing` | `round2` de 0.005 / 0.0049 / 2.675 / 13421.3625 | 0.01 / 0.00 / 2.68 / 13421.36 (hacia arriba desde 0,005) | `roundsHalfUpAtTwoDecimals()` |
| CA-PRE-06 | Manual 7.6 | Unitario `pricing`, edad de persona | Edades 18, 24, 25, 29, 30, 59, 60, 69, 70, 99 | Factores 1.30, 1.30, 1.15, 1.15, 1.00, 1.00, 1.05, 1.05, 1.15, 1.15 | `ageFactorBoundaries()` |
| CA-PRE-07 | Manual 7.5 | Unitario `pricing`, antigüedad | Antigüedades 0, 2, 3, 5, 6, 10, 11, 16 | Factores 1.00, 1.00, 1.05, 1.05, 1.10, 1.10, 1.20, 1.20 | `ageOfVehicleFactorBoundaries()` |
| CA-PRE-08 | C7, Manual 7.3 | Unitario `pricing` | `ZONA_1` a `ZONA_7` | 1.20, 1.15, 1.10, 1.05, 1.10, 1.00, 0.95 | `appliesGeoFactorByZone_C7()` |
| CA-PRE-09 | Manual 7.4 | Unitario `pricing` | PARTICULAR, AGRICOLA, COMERCIAL, TRANSPORTE_CARGA, DELIVERY, TRANSPORTE_PASAJEROS, TAXI_REMIS | 1.00, 1.05, 1.10, 1.25, 1.30, 1.35, 1.40 | `appliesUseFactor()` |
| CA-PRE-10 | Manual 7.2 | Unitario `pricing` | RC, TERCEROS_COMPLETO, TODO_RIESGO | Tasas 0.0010, 0.0025, 0.0045 | `appliesPlanRate()` |
| CA-PRE-11 | P3 | F-0 | `calcular` con **B1** más los campos `franquicia` 5000 y `adicionales` ["granizo"] | Los campos desconocidos se ignoran: `primaMensual` 46332.00 | `priceIgnoresDeductiblesAndAddons_P3()` |
| CA-PRE-12 | P2 | F-0 | `calcular` con **B1** cambiando solo `plan` a `RC`, y a `TODO_RIESGO` | `primaMensual` 18532.80 y 83397.60 (tasas 0,10 % y 0,45 %; mismos factores) | `allPlansWorkForAllTypes_P2()` |
| CA-PRE-13 | V2 | F-0 | `calcular` con **B1** cambiando `anioFabricacion` a 2017, 2016 y 2015 (la suma se ajusta a la sugerida) | Se usa el año de **fabricación**: antigüedad 9, 10 y 11; `factorAntiguedad` 1.10, 1.10 y 1.20; sugerida 9900000.00, 9000000.00 y 8100000.00 | `usesManufactureYearForAge_V2()` |
| CA-PRE-14 | P6 | F-0, F-1 | `POST /cotizaciones/comparar` con **B1** (sin `plan`) | 200. `planes` en orden RC, TERCEROS_COMPLETO, TODO_RIESGO con `primaMensual` / `impuestos` / `totalMensual`: 18532.80 / 3891.89 / 22424.69; 46332.00 / 9729.72 / 56061.72; 83397.60 / 17513.50 / 100911.10. `suma` con asegurada 10800000 | `comparesThreePlans_P6()` |
| CA-PRE-15 | P6 | F-0, F-1 | `comparar` con **B6**, y `calcular` con **B6** para cada plan | El `primaMensual`, `impuestos` y `totalMensual` de cada plan en `comparar` es igual al de `calcular` con ese plan | `compareMatchesCalculate_P6()` |
| CA-PRE-16 | P6 | F-0, F-1 | `comparar` con **B1**, y después `GET /cotizaciones` | No guarda nada: el listado sigue vacío y la secuencia COT sigue sin filas | `compareDoesNotSave_P6()` |
| CA-PRE-17 | S5, P6 | F-0, F-1 | `comparar` con **B1** y `sumaAsegurada` 8639999 | 422 `SUMA_FUERA_DE_RANGO`, "La suma asegurada debe estar entre $ 8.640.000 y $ 12.960.000" | `compareRejectsSumOutsideRange_S5()` |
| CA-PRE-18 | C1, P6 | F-0, F-1 | `comparar` con **B1** cambiando el documento a un DNI inexistente | 404 `CLIENTE_NO_ENCONTRADO` | `compareRejectsUnknownClient_C1()` |

Los factores y tasas de CA-PRE-06 a CA-PRE-10 salen de la tabla `tramo_*`, `zona`, `tipo_uso` y `plan` ya cargada (no de constantes en el código).

## 6. Validaciones de `calcular` y `guardar`

Se prueban sobre **ambas** rutas: el resultado debe ser idéntico.

| ID | Regla | Dado | Cuando | Entonces | Prueba |
|---|---|---|---|---|---|
| CA-VAL-11 | C5 | F-0, F-3 | **B1** con DNI 50000001 (Menor, 17 años) | 422, `CLIENTE_MENOR_DE_EDAD`, "El cliente debe ser mayor de 18 años" | `rejectsUnderageClient_C5()` |
| CA-VAL-12 | C5 | F-0, F-3 | **B1** con DNI 50000002 (cumple 18 hoy) | 200; `factorEdad` 1.30 | `acceptsClientTurning18Today_C5()` |
| CA-VAL-13 | C5 | Reloj 2026-11-20, F-3 | **B1** con DNI 50000001 | 200 (ya cumplió 18) | `acceptsClientTurning18Yesterday_C5()` |
| CA-VAL-14 | C1 | F-0 | **B1** con DNI 99999999 | 404 `CLIENTE_NO_ENCONTRADO` | `rejectsUnknownClientOnQuote_C1()` |
| CA-VAL-15 | V3 | F-0 | **B1** con `anioFabricacion` 2009 | 400 `PARAMETRO_INVALIDO`, `campo` "anioFabricacion" | `rejectsYearBefore2010_V3()` |
| CA-VAL-16 | V3 | F-0 | **B1** con `anioFabricacion` 2027 | 400 `PARAMETRO_INVALIDO`, `campo` "anioFabricacion" | `rejectsFutureYear_V3()` |
| CA-VAL-17 | V3 | F-0 | Versión 11 (Etios Base), `anioFabricacion` 2010 | 200 (límite inferior) | `acceptsYear2010_V3()` |
| CA-VAL-18 | V1 | F-0 | **B1** con `tipoVehiculo` "BICICLETA" | 400 `PARAMETRO_INVALIDO`, `campo` "tipoVehiculo" | `rejectsUnknownVehicleTypeOnQuote_V1()` |
| CA-VAL-19 | V1, V4 | F-0 | **B1** con `tipoVehiculo` MOTO (la versión 31 es de un auto) | 400 `PARAMETRO_INVALIDO`, `campo` "versionId" | `rejectsVersionOfAnotherType_V4()` |
| CA-VAL-20 | V4 | F-0 | **B1** con `versionId` 41 (Polo) y `anioFabricacion` 2017 | 400 `PARAMETRO_INVALIDO`, `campo` "anioFabricacion" | `rejectsModelNotAvailableOnQuote_V4()` |
| CA-VAL-21 | V5 | F-0 | **B6** con `tipoUso` TAXI_REMIS (una moto no puede) | 400 `PARAMETRO_INVALIDO`, `campo` "tipoUso" | `rejectsUseNotAllowedForType_V5()` |
| CA-VAL-22 | V6 | F-0 | **B1** con `patente` "AB1234" | 400 `PATENTE_INVALIDA`, "La patente debe tener el formato ABC123", `campo` "patente" | `rejectsPlateWithTwoLetters_V6()` |
| CA-VAL-23 | V6 | F-0 | **B1** con `patente` "AB123CD" | 400 `PATENTE_INVALIDA` | `rejectsMercosurPlate_V6()` |
| CA-VAL-24 | V6 | F-0 | **B1** con `patente` "ABC12" | 400 `PATENTE_INVALIDA` | `rejectsShortPlate_V6()` |
| CA-VAL-25 | V6 | F-0 | **B1** con `patente` "abc123" | 200; `vehiculo.patente` "ABC123" (mayúsculas) | `storesPlateUppercase_V6()` |
| CA-VAL-26 | S5 | F-0 | **B1** con `sumaAsegurada` 8640000 y con 12960000 | Ambas 200 (límites incluidos) | `acceptsSumAtBothLimits_S5()` |
| CA-VAL-27 | S5 | F-0 | **B1** con `sumaAsegurada` 8639999 | 422, `SUMA_FUERA_DE_RANGO`, "La suma asegurada debe estar entre $ 8.640.000 y $ 12.960.000", `campo` "sumaAsegurada" | `rejectsSumBelowMinimum_S5()` |
| CA-VAL-28 | S5 | F-0 | **B1** con `sumaAsegurada` 12960001 | 422 `SUMA_FUERA_DE_RANGO`, mismo mensaje | `rejectsSumAboveMaximum_S5()` |
| CA-VAL-29 | S6 | F-0, F-4 | **B1** con `versionId` 9001 | 422 `SIN_VALUACION` | `rejectsQuoteWhenNoValuation_S6()` |
| CA-VAL-30 | P1 | F-0 | **B1** con `plan` "PLATINO" | 400 `PARAMETRO_INVALIDO`, `campo` "plan" | `rejectsUnknownPlan_P1()` |
| CA-VAL-31 | P1 | F-0 | **B1** sin `plan` | 400 `CAMPO_OBLIGATORIO`, "Completá este campo", `campo` "plan" | `requiresExactlyOnePlan_P1()` |
| CA-VAL-32 | Manual 9 | F-0 | **B1** sin `patente` | 400 `CAMPO_OBLIGATORIO`, `campo` "patente" | `requiresPlate()` |
| CA-VAL-33 | Manual 9 | F-0 | **B1** sin `sumaAsegurada` | 400 `CAMPO_OBLIGATORIO`, `campo` "sumaAsegurada" | `requiresInsuredSum()` |
| CA-VAL-34 | Orden de validación | F-0 | **B1** con DNI "123456" **y** patente "AB1234" | 400 `DOCUMENTO_INVALIDO` (gana la primera validación) | `validationOrderDocumentFirst()` |
| CA-VAL-35 | Orden de validación | F-0, F-3 | **B1** con DNI 50000001 (menor) **y** `anioFabricacion` 2009 | 422 `CLIENTE_MENOR_DE_EDAD` (la edad se valida antes que el año) | `validationOrderAgeBeforeYear()` |
| CA-VAL-36 | Orden de validación | F-0 | **B1** con `patente` "AB1234" **y** `sumaAsegurada` 1 | 400 `PATENTE_INVALIDA` (la patente antes que la suma) | `validationOrderPlateBeforeSum()` |

## 7. Guardado, estados y listado de cotizaciones

| ID | Regla | Dado | Cuando | Entonces | Prueba |
|---|---|---|---|---|---|
| CA-COT-01 | Q1, Q7 | F-0, F-1 | Ana: `POST /cotizaciones` con **B1** | 201; `numero` "COT-2026-000001"; `estado` `CALCULATED`; `creadaEn` `2026-11-19T10:00:00-03:00`; `venceEl` 2026-12-04; `primaMensual` 46332.00; `totalMensual` 56061.72 | `savesQuoteWithNumberAndState_Q7()` |
| CA-COT-02 | Q6 | Tras CA-COT-01 | Leer la fila de `cotizacion` | `productor_id` = 1 (Ana) | `storesCreatorProducer_Q6()` |
| CA-COT-03 | Q7 | Tras CA-COT-01 | Ana guarda **B2** | `numero` "COT-2026-000002" | `quoteNumbersAreCorrelative_Q7()` |
| CA-COT-04 | Q7 | Con 2 cotizaciones de 2026; reloj 2027-01-02 | Ana guarda **B1** | `numero` "COT-2027-000001"; la secuencia 2026 queda en 2 | `quoteNumberResetsEachYear_Q7()` |
| CA-COT-05 | Q7 | F-0 | Dos `guardar` simultáneos | Números "COT-2026-000001" y "COT-2026-000002", sin repetidos ni fallos | `concurrentSavesGetDistinctNumbers_Q7()` |
| CA-COT-06 | Q1 | F-0 | `guardar` con **B1** más `primaMensual` 1 y `totalMensual` 1 | El servidor ignora esos campos: `primaMensual` 46332.00 | `ignoresAmountsSentByClient_Q1()` |
| CA-COT-07 | Q1 | F-0 | `calcular` y `guardar` con **B1**, con **B2** y con **B6** | Los importes de la cotización guardada son idénticos a los de `calcular` | `savedQuoteEqualsRecomputedQuote_Q1()` |
| CA-COT-08 | Q2 | Tras CA-COT-01 | Cambiar `plan.tasa_mensual` de TERCEROS_COMPLETO a 0.0030; `GET /cotizaciones/1` | `tasaMensual` 0.0025 y `primaMensual` 46332.00 (no cambian) | `quoteKeepsPricesAfterTariffChange_Q2()` |
| CA-COT-09 | Q3 | Cotización guardada el 2026-11-19 | `GET /cotizaciones/1` con reloj 2026-12-04T23:59:59 | `estado` `CALCULATED` (el día 15 todavía vale) | `validUntilEndOfDay15_Q3()` |
| CA-COT-10 | Q3 | Ídem | `GET /cotizaciones/1` con reloj 2026-12-05T00:00:00 | `estado` `EXPIRED`; la fila queda en `EXPIRED` | `expiredOnDay16_Q3()` |
| CA-COT-11 | Q3 | Cotización guardada el 2026-12-01 (ejemplo del relevamiento) | Detalle con reloj 2026-12-16 y con 2026-12-17 | `venceEl` 2026-12-16; el 16/12 `CALCULATED`; el 17/12 `EXPIRED` | `matchesRelevamientoExample_Q3()` |
| CA-COT-12 | Q4 | Tras CA-COT-01 | `PUT`, `PATCH` y `DELETE` sobre `/cotizaciones/1` | Ninguna responde 2xx | `noEndpointModifiesSavedQuote_Q4()` |
| CA-COT-13 | Q5 | Cotización 1 de Ana | Diego: `GET /cotizaciones/1` | 404, `COTIZACION_NO_ENCONTRADA`, "Cotización no encontrada" | `hidesOtherProducersQuote_Q5()` |
| CA-COT-14 | Q5 | F-0 | Ana: `GET /cotizaciones/9999` | 404 con el mismo código y mensaje | `unknownQuoteLooksLikeOthersQuote_Q5()` |
| CA-COT-15 | Q5, Manual 5.5 | Ana guardó 2 (B1, B2) y Diego 1 (B1) | `GET /cotizaciones` de cada uno | Ana: 2 elementos, "COT-2026-000002" primero y "COT-2026-000001" después. Diego: 1 elemento | `listShowsOnlyOwnQuotes_Q5()` |
| CA-COT-16 | Manual 5.5 | Ana con 25 cotizaciones guardadas | `GET /cotizaciones` | `contenido` con 20 elementos; `page` 0; `size` 20; `totalElementos` 25; `totalPaginas` 2; ordenadas por `creadaEn` descendente | `listIsPagedMostRecentFirst_5_5()` |
| CA-COT-17 | Manual 5.5 | Ídem | `GET /cotizaciones?page=1` y `?page=2` | `page=1` → 5 elementos; `page=2` → `contenido` vacío (200) | `lastPageAndBeyond_5_5()` |
| CA-COT-18 | Manual 5.5 | Ídem | `?size=100` | 200; 25 elementos, 1 página | `acceptsMaxPageSize_5_5()` |
| CA-COT-19 | Manual 5.5 | Ídem | `?size=101` | 400, `PARAMETRO_INVALIDO`, `campo` "size" | `rejectsSizeOver100_5_5()` |
| CA-COT-20 | Manual 5.5 | Ídem | `?size=0`, y `?page=-1` | Ambas 400 `PARAMETRO_INVALIDO` (`campo` "size" y "page") | `rejectsInvalidPageParams_5_5()` |
| CA-COT-21 | Manual 5.5 | Dos cotizaciones guardadas en el mismo instante | `GET /cotizaciones` | Orden por `creadaEn` descendente y, si empatan, por `id` descendente | `tieBreaksById_5_5()` |
| CA-COT-22 | Manual 8.1, relev. #37 | Cotización guardada el 2026-11-19 sin abrirla; reloj 2026-12-05 | `GET /cotizaciones` | Su `estado` en el listado es `EXPIRED`, y la fila quedó actualizada | `listShowsRealState_R37()` |
| CA-COT-23 | Manual 8.1, relev. #37 | 25 cotizaciones, 5 de ellas vencidas y fuera de la página pedida; reloj posterior al vencimiento | `GET /cotizaciones?page=0` | Las 5 quedaron en `EXPIRED` en la base aunque no estén en la página | `pagingDoesNotSkipExpiryUpdate_5_5()` |
| CA-COT-24 | Manual 5.3 | Tras CA-COT-01 | `GET /cotizaciones/1` | Detalle con número, estado, `creadaEn`, `venceEl`, cliente, vehículo, plan, suma, desglose completo, prima, impuestos, total y `poliza` nulo | `detailShowsFullBreakdown_5_3()` |
| CA-COT-25 | V7 | Tras CA-COT-01 | `GET /cotizaciones/1` | El detalle trae **un único** objeto `vehiculo` (una cotización, un vehículo) | `quoteHasSingleVehicle_V7()` |

## 8. Emisión de póliza

Salvo que se diga otra cosa: cotización `COT-2026-000001` de Ana, guardada con **B1** el 2026-11-19, en estado `CALCULATED`.

| ID | Regla | Dado | Cuando | Entonces | Prueba |
|---|---|---|---|---|---|
| CA-EMI-01 | E1, E5, E8, E9 | F-0 | Ana: `POST /cotizaciones/1/poliza` con `fechaInicio` 2026-11-20 | 201; `numero` "POL-2026-000001"; `estado` `ACTIVE`; `fechaInicio` 2026-11-20; `fechaFin` 2027-11-20; `cotizacion.numero` "COT-2026-000001"; `totalMensual` 56061.72 | `emitsPolicyFromCalculatedQuote_E8()` |
| CA-EMI-02 | E8 | Tras CA-EMI-01 | `GET /cotizaciones/1` | `estado` `EMITTED`; `poliza.numero` "POL-2026-000001" | `setsQuoteEmittedOnEmission_E8()` |
| CA-EMI-03 | E6 | Tras CA-EMI-01; la tasa del plan se cambia a 0.0030 | `GET /polizas/1` | `primaMensual` 46332.00; `impuestos` 9729.72; `totalMensual` 56061.72; plan y suma idénticos a la cotización | `policyShowsQuoteConditions_E6()` |
| CA-EMI-04 | E7 | F-0 | Emitir con un solo `POST` | 201 sin ningún paso previo de aprobación; no existe ninguna ruta de aprobación | `emitsWithoutApproval_E7()` |
| CA-EMI-05 | E4 | Reloj 2026-11-19 | `fechaInicio` 2026-11-19 (hoy) | 201 | `acceptsStartToday_E4()` |
| CA-EMI-06 | E4 | Reloj 2026-11-19 | `fechaInicio` 2026-12-19 (hoy + 30) | 201 | `acceptsStartPlus30Days_E4()` |
| CA-EMI-07 | E4 | Reloj 2026-11-19 | `fechaInicio` 2026-11-18 (ayer) | 422, `FECHA_INICIO_INVALIDA`, "La fecha de inicio debe estar entre hoy y los próximos 30 días", `campo` "fechaInicio" | `rejectsYesterday_E4()` |
| CA-EMI-08 | E4 | Reloj 2026-11-19 | `fechaInicio` 2026-12-20 (hoy + 31) | 422 `FECHA_INICIO_INVALIDA` | `rejectsPlus31Days_E4()` |
| CA-EMI-09 | E4 | F-0 | Sin `fechaInicio` | 400 `CAMPO_OBLIGATORIO`, `campo` "fechaInicio" | `requiresStartDate_E4()` |
| CA-EMI-10 | E4 | F-0 | `fechaInicio` "2026-13-45" | 400 `PARAMETRO_INVALIDO`, `campo` "fechaInicio" | `rejectsMalformedDate()` |
| CA-EMI-11 | E4 | F-0 | Emitir con 2026-11-18 (error 422) | La cotización sigue `CALCULATED`; no hay póliza; la secuencia POL sigue sin filas | `failedEmissionChangesNothing_E4()` |
| CA-EMI-12 | E1, E2 | Tras CA-EMI-01 | Ana emite otra vez la misma cotización | 409, `COTIZACION_YA_EMITIDA`, "Esta cotización ya fue emitida (póliza POL-2026-000001)" | `rejectsEmittingTwice_E2()` |
| CA-EMI-13 | E2 | F-0 | Dos `POST /cotizaciones/1/poliza` **simultáneos** | Exactamente uno responde 201 y el otro 409; la tabla `poliza` tiene 1 fila; `secuencia` POL en 1 | `createsOnlyOnePolicyOnDoubleSubmit_E2()` |
| CA-EMI-14 | E3 | Cotización guardada el 2026-11-19; reloj 2026-12-05 | Emitir | 409, `COTIZACION_VENCIDA`, "La cotización está vencida. Generá una nueva"; la cotización queda `EXPIRED` | `rejectsExpiredQuote_E3()` |
| CA-EMI-15 | E3 | Ídem; reloj 2026-12-04 (día 15) | Emitir con `fechaInicio` 2026-12-04 | 201 | `emitsOnDay15_E3()` |
| CA-EMI-16 | E1 | Cotización ya persistida como `EXPIRED` | Emitir | 409 `COTIZACION_VENCIDA` | `rejectsEmittingNonCalculatedQuote_E1()` |
| CA-EMI-17 | E5 | Cotización guardada el 2026-11-19; reloj 2026-12-04 (día 15) | Emitir con `fechaInicio` 2026-12-31 | `fechaFin` 2027-12-31 | `endsSameDayNextYear_E5()` |
| CA-EMI-18 | E5 | Reloj 2027-02-20, cotización guardada ese día | Emitir con `fechaInicio` 2027-02-28 | `fechaFin` 2028-02-28 | `endsFeb28NextYear_E5()` |
| CA-EMI-19 | E5 | Reloj 2028-02-20, cotización guardada ese día | Emitir con `fechaInicio` 2028-02-29 | `fechaFin` 2029-02-28 (2029 no es bisiesto) | `leapDayEndsFeb28_E5()` |
| CA-EMI-20 | E5 | Reloj 2027-02-20, cotización guardada ese día | Emitir con `fechaInicio` 2027-02-29 | 400 `PARAMETRO_INVALIDO` (esa fecha no existe) | `rejectsFeb29InNonLeapYear_E5()` |
| CA-EMI-21 | E9 | Tras CA-EMI-01, Ana guardó la cotización 2 | Emitir la cotización 2 | `numero` "POL-2026-000002" | `policyNumbersAreCorrelative_E9()` |
| CA-EMI-22 | E9 | Reloj 2027-01-02 | Emitir una cotización guardada ese día | `numero` "POL-2027-000001" | `policyNumberResetsEachYear_E9()` |
| CA-EMI-23 | E10, Q5 | Cotización 1 de Ana | Diego: `POST /cotizaciones/1/poliza` | 404 `COTIZACION_NO_ENCONTRADA`; no se crea póliza | `otherProducerCannotEmit_E10()` |
| CA-EMI-24 | Manual 8.1 | Tras CA-EMI-01 | `GET /cotizaciones/1` con reloj 2027-12-31 | `estado` sigue `EMITTED` (nunca pasa a vencida) | `emittedQuoteNeverExpires()` |

## 9. Consulta de póliza

| ID | Regla | Dado | Cuando | Entonces | Prueba |
|---|---|---|---|---|---|
| CA-POL-01 | E10 | Póliza 1 de Ana | Diego: `GET /polizas/1` | 404, `POLIZA_NO_ENCONTRADA`, "Póliza no encontrada" | `hidesOtherProducersPolicy_E10()` |
| CA-POL-02 | E10 | F-0 | Ana: `GET /polizas/9999` | 404 con el mismo código y mensaje | `unknownPolicyLooksLikeOthersPolicy_E10()` |
| CA-POL-03 | Manual 5.4 | Tras CA-EMI-01 | `GET /polizas/1` | Trae número, estado, `fechaInicio`, `fechaFin`, `cotizacion.numero`, cliente, vehículo, plan, suma, prima mensual, impuestos y total | `policyDetailShowsAllFields_5_4()` |
| CA-POL-04 | Manual 8.2 | Póliza con `fechaFin` 2027-11-20 | `GET /polizas/1` con reloj 2027-11-20 | `estado` `ACTIVE` (el último día todavía vale) | `activeOnEndDate_8_2()` |
| CA-POL-05 | Manual 8.2 | Ídem | `GET /polizas/1` con reloj 2027-11-21 | `estado` `EXPIRED`; la fila queda en `EXPIRED` | `policyExpiresAfterEndDate_8_2()` |
| CA-POL-06 | Manual 8.2 | Reloj 2026-11-19 | Emitir con `fechaInicio` 2026-12-10 y consultar | `estado` `ACTIVE` desde la emisión, aunque empiece en el futuro | `futureStartPolicyIsActive_8_2()` |

### 9.1. Descarga en PDF

Datos: cotización `COT-2026-000001` de Ana (**B1**, guardada el 2026-11-19) y la póliza `POL-2026-000001` emitida de ella (CA-EMI-01), salvo que el criterio diga otra cosa. Para leer el contenido, el test extrae el texto del PDF.

| ID | Regla | Dado | Cuando | Entonces | Prueba |
|---|---|---|---|---|---|
| CA-PDF-01 | PD1 | La cotización 1 de Ana | `GET /cotizaciones/1/pdf` | 200; `Content-Type` `application/pdf`; `Content-Disposition` `attachment; filename="COT-2026-000001.pdf"`; el cuerpo empieza con `%PDF` | `downloadsQuotePdf_PD1()` |
| CA-PDF-02 | PD2 | Ídem | Extrae el texto del PDF | Contiene "COT-2026-000001", "Calculada", "Lucía Fernández", "Volkswagen", "Gol", "Terceros completo", "$ 10.800.000,00", "$ 46.332,00", "$ 9.729,72", "$ 56.061,72" y los 5 conceptos del desglose | `quotePdfHasDetailData_PD2()` |
| CA-PDF-03 | PD1, PD2 | Ídem, con reloj 2026-12-05 | `GET /cotizaciones/1/pdf` | 200; el texto contiene "Vencida" | `expiredQuotePdfShowsState_PD1()` |
| CA-PDF-04 | PD1 | La póliza 1 | `GET /polizas/1/pdf` | 200; `application/pdf`; `filename="POL-2026-000001.pdf"` | `downloadsPolicyPdf_PD1()` |
| CA-PDF-05 | PD2 | Ídem | Extrae el texto del PDF | Contiene "POL-2026-000001", "Activa", la fecha de inicio y la de fin, "COT-2026-000001", "$ 46.332,00", "$ 9.729,72" y "$ 56.061,72" | `policyPdfHasDetailData_PD2()` |
| CA-PDF-06 | PD3 | Diego, con la cotización 1 y la póliza 1 de Ana | Pide ambos PDF | 404 `COTIZACION_NO_ENCONTRADA` y 404 `POLIZA_NO_ENCONTRADA`; el id 999 también da 404 | `pdfOfOthersOrMissingIs404_PD3()` |
| CA-PDF-07 | PD3 | Sin token | Pide ambos PDF | 401 `NO_AUTENTICADO` | `pdfRequiresToken_PD3()` |
| CA-PDF-08 | PD4 | Una cotización `CALCULATED` | Pide su PDF | Sigue `CALCULATED` y no hay póliza ni filas nuevas en `secuencia` | `pdfChangesNothing_PD4()` |

## 10. Transversales

| ID | Regla | Dado | Cuando | Entonces | Prueba |
|---|---|---|---|---|---|
| CA-SEG-01 | Seguridad | Flujo completo (login, cliente, calcular, guardar, emitir, consultas) | Revisar todas las respuestas | Ninguna contiene `password`, `password_hash` ni el token de otro usuario | `noSensitiveFieldsInResponses()` |
| CA-SEG-02 | Seguridad | F-0 | Llamar a `/api/productores`, `PUT /api/catalogo/planes`, `DELETE /api/polizas/1` | Ninguna responde 2xx | `noEndpointsToManageMasterData()` |
| CA-SEG-03 | Logs | Flujo completo de CA-SEG-01 con logs en nivel TRACE | Buscar en toda la salida de logs | **Cero** ocurrencias de `Demo2026!`, del token, de `$2a$`, de `30123456`, de `30-71234567-1`, de `ana.torres@aseguradora.test` y de `Fernández` | `logsContainNoSensitiveData()` |
| CA-SEG-04 | No funcional | La aplicación en marcha | `GET /actuator/health` | 200 con `{"status":"UP"}` y sin detalles internos | `healthEndpointIsUpWithoutDetails()` |
| CA-SEG-05 | No funcional | Origen distinto del configurado | Pedido con cabecera `Origin` ajena | Sin cabecera `Access-Control-Allow-Origin` | `rejectsForeignOrigin()` |
| CA-SEG-06 | D-02 | Reloj `2026-11-19T23:30:00-03:00` (ya es el 20/11 en UTC) | `guardar` con **B1** | `venceEl` 2026-12-04 (hoy es el 19/11 en Buenos Aires) | `usesBuenosAiresDate()` |
| CA-SEG-07 | Manual 9 | F-0 | Una ruta inexistente, `GET /api/nada`, **con token** (sin token responde 401, DEC-050) | 404 `RUTA_NO_ENCONTRADA` con el formato de error `codigo`, `mensaje`, `campo` | `unknownRouteReturnsJsonError()` |

## 11. Pantallas (Angular)

Pruebas de componente con la API simulada. Los textos son los del manual.

| ID | Regla | Dado | Cuando | Entonces | Prueba |
|---|---|---|---|---|---|
| CA-FE-01 | Manual 5.1 | Ingreso correcto | Se envía el formulario | Va a `/cotizaciones` (pantalla por defecto) | `FE: goesToMyQuotesAfterLogin` |
| CA-FE-02 | Manual 5.1 | La API responde 401 `LOGIN_INVALIDO` | Se envía el formulario | Muestra "Usuario o contraseña incorrectos" | `FE: showsLoginError` |
| CA-FE-03 | C1 | Bloque 1 | Busca DNI 99999999 (404) | Muestra "Cliente no encontrado"; los bloques 2 y 3 quedan **deshabilitados** | `FE: blocksNextBlocksWhenClientNotFound_C1` |
| CA-FE-04 | C1, C6 | Bloque 1 | Busca DNI 30123456 | Muestra nombre "Lucía", apellido "Fernández", nacimiento 15/03/2004, edad 22, localidad "CABA", provincia "CABA"; los campos son de solo lectura | `FE: showsClientReadOnly_C6` |
| CA-FE-05 | C2 | Bloque 1 | Busca CUIT 30-71234567-1 | Muestra razón social "Transportes del Litoral S.A."; **no** muestra nacimiento ni edad | `FE: showsCompanyWithoutBirthDate_C2` |
| CA-FE-06 | V3 | Bloque 2, reloj 2026 | Abre la lista de años | 17 opciones, de 2010 a 2026; no están 2009 ni 2027 | `FE: yearListFrom2010ToCurrent_V3` |
| CA-FE-07 | V4 | Elegido tipo AUTO, año 2018, marca Volkswagen, modelo Gol, versión Base | Cambia el **año** a 2017 | Se vacían marca, modelo y versión; se conservan tipo, uso y patente | `FE: changingYearClearsDependents_V4` |
| CA-FE-08 | V4, V5 | Elegido tipo AUTO, marca, modelo, versión, uso TAXI_REMIS y patente | Cambia el **tipo** a MOTO | Se vacían marca, modelo, versión y uso (TAXI_REMIS ya no es válido); se conservan año y patente | `FE: changingTypeClearsDependents_V5` |
| CA-FE-09 | V5 | Tipo CAMIÓN | Abre la lista de usos | 5 opciones: Particular, Comercial, Transporte de carga, Transporte de pasajeros, Agrícola | `FE: usesFilteredByType_V5` |
| CA-FE-10 | S3, S5 | Elige la versión Gol Base, año 2018 | Termina la carga de la valuación | Muestra mínimo 8.640.000, máximo 12.960.000 y carga 10.800.000 como suma | `FE: loadsSuggestedSumAndRange_S3` |
| CA-FE-11 | S5 | Suma cargada | Escribe 8.639.999 | Muestra "La suma asegurada debe estar entre $ 8.640.000 y $ 12.960.000" y **Cotizar** queda deshabilitado | `FE: rejectsSumOutsideRange_S5` |
| CA-FE-12 | Manual 5.2, UX6 | Cliente y vehículo completos | Mira el botón **Cotizar** con la suma vacía o fuera de rango y luego con la suma válida | **Cotizar** deshabilitado mientras falte cliente, vehículo o suma válida; habilitado al completarlos (no exige elegir plan) | `FE: quoteButtonNeedsAllFields` |
| CA-FE-13 | Manual 7.1, UX6 | Precios mostrados tras **Cotizar** con **B1** | Elige el plan Terceros completo (la API devuelve el resultado del CA-PRE-01) | Pide `calcular` y muestra el desglose y "$ 46.332,00" de prima, "$ 9.729,72" de impuestos y "$ 56.061,72" de total; aparece **Guardar cotización** | `FE: showsBreakdownAfterChoosingPlan` |
| CA-FE-14 | Manual 5.2, UX6 | Precios y resultado mostrados | Cambia cualquier dato del cliente, del vehículo o la suma | Los precios, el resultado y **Guardar cotización** desaparecen y hay que pulsar **Cotizar** de nuevo | `FE: changeClearsResult` |
| CA-FE-15 | Manual 7.1 | La API simulada devuelve `primaMensual` 1.00 | Pulsa **Cotizar** | La pantalla muestra "$ 1,00": **no** recalcula nada | `FE: neverComputesPrice` |
| CA-FE-16 | Manual 5.2, 9 | Resultado mostrado | Pulsa **Guardar cotización** | Va a `/cotizaciones/:id` y muestra "Cotización COT-2026-000001 guardada" | `FE: savesAndGoesToDetail` |
| CA-FE-17 | Manual 5.3 | Detalle de una cotización `CALCULATED` | Mira el botón | **Emitir póliza** habilitado | `FE: emitEnabledWhenCalculated` |
| CA-FE-18 | Manual 5.3 | Detalle de una cotización `EMITTED` y de una `EXPIRED` | Mira el botón | **Emitir póliza** deshabilitado en ambas; la emitida muestra el número de póliza con enlace | `FE: emitDisabledWhenNotCalculated` |
| CA-FE-19 | E4, Manual 5.3 | Pulsa **Emitir póliza** | Se abre el diálogo | La fecha propuesta es hoy (19/11/2026); el mínimo es hoy y el máximo 19/12/2026 | `FE: startDateDialogLimits_E4` |
| CA-FE-20 | E2, Manual 9 | Diálogo abierto | Confirma (y pulsa dos veces seguidas) | Se envía **un solo** pedido; el botón se deshabilita mientras tanto; luego va a `/polizas/:id` con "Póliza POL-2026-000001 emitida correctamente" | `FE: emitSendsSingleRequest_E2` |
| CA-FE-21 | E3, Manual 9 | La API responde 409 `COTIZACION_VENCIDA` | Confirma la emisión | Muestra, sin reescribirlo, "La cotización está vencida. Generá una nueva" | `FE: showsApiMessageAsIs` |
| CA-FE-22 | Manual 5.5 | La API devuelve 20 de 25 cotizaciones (2 páginas) | Abre Mis cotizaciones | Muestra 20 filas con número, fecha, cliente, vehículo, plan, total mensual y estado; paginador con 2 páginas | `FE: showsFirstPage_5_5` |
| CA-FE-23 | Manual 5.5 | Ídem | Pasa a la página 2 | Pide `GET /cotizaciones?page=1&size=20` y muestra 5 filas | `FE: requestsNextPage_5_5` |
| CA-FE-24 | Manual 5.5 | Ídem | Cambia el tamaño a 100 | Pide `size=100` y vuelve a la página 1; no ofrece tamaños mayores a 100 | `FE: pageSizeCappedAt100_5_5` |
| CA-FE-25 | Manual 5.1 | Sesión vencida: la API responde 401 `NO_AUTENTICADO` | Cualquier pedido | Lleva a `/login` | `FE: redirectsToLoginOnExpiredSession` |
| CA-FE-26 | Manual 5.4, 8.2 | Detalle de póliza | Abre `/polizas/1` (la API devuelve la póliza de CA-EMI-01) | Muestra número "POL-2026-000001", estado "Activa", inicio 20/11/2026, fin 20/11/2027, cotización de origen "COT-2026-000001" con enlace, cliente, vehículo, plan, suma, prima "$ 46.332,00", impuestos "$ 9.729,72" y total "$ 56.061,72"; todo en solo lectura | `FE: showsPolicyDetail_5_4` |
| CA-FE-27 | Manual 5.3 | Detalle de cotización | Abre `/cotizaciones/1` (la API devuelve la cotización de CA-COT-24) | Muestra número, estado, fecha de creación 19/11/2026, vencimiento 04/12/2026, cliente, vehículo, plan, suma y el desglose completo con cada factor; todo en solo lectura | `FE: showsQuoteDetail_5_3` |
| CA-FE-28 | Manual 5.5, 9 | La API devuelve `contenido` vacío y `totalElementos` 0 | Abre Mis cotizaciones | Muestra "Todavía no tenés cotizaciones"; no muestra tabla ni paginador; el botón **Nueva cotización** sigue visible | `FE: showsEmptyListMessage_5_5` |
| CA-FE-29 | P4, P5 | La API de planes devuelve la matriz de CA-CAT-17 | Abre el bloque 3 | Muestra 3 columnas (RC, Terceros completo, Todo riesgo) y 7 filas de coberturas, con ✓ o ✗ según la matriz | `FE: showsPlanComparisonTable_P4` |
| CA-FE-30 | P6, UX6 | Cliente, vehículo (**B1**) y suma completos; la API devuelve el resultado de CA-PRE-14 | Pulsa **Cotizar** | Pide `POST /cotizaciones/comparar` y muestra "$ 22.424,69", "$ 56.061,72" y "$ 100.911,10" de total mensual, uno por plan, y habilita la elección de plan | `FE: showsPricePerPlan_P6` |
| CA-FE-31 | P6, UX6 | Cualquier momento antes de pulsar **Cotizar** (con o sin todos los datos) | Mira la tabla | Muestra las coberturas, no muestra precios, no pide `comparar` y los radios de plan están deshabilitados | `FE: noPricesBeforeQuote_P6` |
| CA-FE-32 | P6, UX6 | Precios mostrados | Cambia la suma a otro valor válido | Los precios y el resultado desaparecen, los radios vuelven a deshabilitarse y no se pide `comparar` hasta pulsar **Cotizar** de nuevo | `FE: sumChangeClearsPrices_P6` |
| CA-FE-33 | P1, UX6 | Tabla con precios | Elige Todo riesgo | Queda marcado solo ese plan y `calcular` se pide con `plan` TODO_RIESGO | `FE: selectsSinglePlan_P1` |
| CA-FE-34 | PD1 | Detalle de la cotización 1 (cualquier estado) | Pulsa **Descargar PDF** | Pide `GET /cotizaciones/1/pdf` con el token y descarga el archivo; el botón está habilitado también si está vencida o emitida | `FE: downloadsQuotePdf_PD1` |
| CA-FE-35 | PD1 | Detalle de la póliza 1 | Pulsa **Descargar PDF** | Pide `GET /polizas/1/pdf` con el token y descarga el archivo | `FE: downloadsPolicyPdf_PD1` |
| CA-FE-36 | PD3 | La API responde 404 `COTIZACION_NO_ENCONTRADA` al pedir el PDF | Pulsa **Descargar PDF** | Muestra el mensaje de la API sin reescribirlo | `FE: showsPdfErrorAsIs_PD3` |
| CA-FE-37 | UX1 | Bloque 3 con la suma cargada (10.800.000) | Mira y edita el campo Suma asegurada | Se muestra "$ 10.800.000" (símbolo y separador de miles); acepta solo dígitos; el valor validado y enviado es el número 10800000; el rango (CA-FE-11) se valida igual | `FE: formatsSumWithThousandsSeparator_UX1` |
| CA-FE-38 | PD1, UX2 | Detalle de la cotización 1 y de la póliza 1; la API responde `Content-Disposition` con `COT-2026-000001.pdf` / `POL-2026-000001.pdf` | Pulsa **Descargar PDF** | El archivo se guarda con ese nombre | `FE: savesPdfWithServerFileName_UX2` |
| CA-FE-39 | E4, UX3 | Diálogo de emisión abierto | Pone una fecha anterior a hoy, posterior a hoy + 30 días, o vacía/inválida (también escrita a mano) | **Confirmar** queda deshabilitado, muestra "La fecha de inicio debe estar entre hoy y los próximos 30 días" y no se envía ningún pedido; hoy y hoy + 30 son válidas | `FE: rejectsStartDateOutsideRange_UX3` |
| CA-FE-40 | V4, UX4 | Bloque 2, cliente encontrado | Mira los campos y los va completando | Cada campo queda deshabilitado hasta completar el anterior, en el orden tipo → año → marca → modelo → versión → uso → patente; si se vacía uno, los siguientes se vacían y se deshabilitan | `FE: vehicleFieldsFollowOrder_UX4` |
| CA-FE-41 | UX4, UX6 | Cliente encontrado y vehículo incompleto | Mira el bloque 3 | La tabla de coberturas se ve (sin precios), pero la suma y **Cotizar** están deshabilitados hasta completar el vehículo | `FE: planBlockNeedsCompleteVehicle_UX4` |
| CA-FE-42 | UX5 | Detalle de cotización, detalle de póliza y Nueva cotización | Mira la parte superior | Hay un enlace "Volver a Mis cotizaciones" que lleva a `/cotizaciones` | `FE: linksBackToQuoteList_UX5` |
| CA-FE-43 | UX7 | Pantalla Nueva cotización y Mis cotizaciones | Abre cualquier lista desplegable (tipo de documento, tipo, año, marca, modelo, versión, uso, tamaño de página) | Es un componente de lista de Aquila (no un `select` nativo) con sus opciones visibles en un panel; elegir una opción la selecciona | `FE: usesAquilaDropdowns_UX7` |
| CA-FE-44 | UX8 | Cualquier pantalla interna, con sesión iniciada; y la pantalla de ingreso sin sesión | Mira la cabecera | Con sesión hay un botón "Cerrar sesión"; sin sesión no se muestra | `FE: showsLogoutButtonOnlyWithSession_UX8` |
| CA-FE-45 | UX8 | Sesión iniciada | Pulsa "Cerrar sesión" | Se pide `POST /api/auth/logout` con el token; al responder se borra la sesión guardada en el navegador y se va a `/login` | `FE: logoutCallsApiClearsSessionAndGoesToLogin_UX8` |
| CA-FE-46 | UX8 | Sesión recién cerrada | Intenta abrir `/cotizaciones` | Lo lleva a `/login`, donde puede ingresar con otro usuario | `FE: redirectsToLoginAfterLogout_UX8` |
| CA-FE-47 | UX8 | Sesión iniciada y el servidor no responde o devuelve error al cerrar | Pulsa "Cerrar sesión" | Igual se borra la sesión del navegador y se va a `/login` | `FE: logoutClearsSessionEvenIfServerFails_UX8` |

## 12. Datos iniciales

| ID | Regla | Dado | Cuando | Entonces | Prueba |
|---|---|---|---|---|---|
| CA-DAT-01 | Manual 4 | Base de datos vacía | Se aplican las migraciones | Conteos: `productor` 2; `cliente` 6 (4 `DNI` y 2 `CUIT`); `zona` 7; `ubicacion` 10; `tipo_uso` 7; `plan` 3; `marca` 12; `modelo` 24; `version` 48 | `seedsExpectedRowCounts()` |
| CA-DAT-02 | Manual 4, Seguridad | Ídem | Leer `productor.password_hash` de Ana | Empieza con `$2` (BCrypt), no es igual a `Demo2026!` y `Demo2026!` lo verifica | `storesPasswordsHashed()` |
| CA-DAT-03 | Manual 4 | Ídem | Comparar los 24 pares Base/Full | Cada valor 0 km Full es exactamente Base × 1,15 (ej.: Gol 18.000.000 → 20.700.000) | `fullVersionIsBasePlus15Percent()` |
| CA-DAT-04 | V4 | Ídem | Leer `modelo.disponible_desde` | Polo 2018, Cronos 2018, Maverick 2022; los otros 21 modelos 2010 | `seedsAvailableFromYears()` |
| CA-DAT-05 | C7 | Ídem | Leer la zona de cada cliente | Lucía `ZONA_1`; Martín `ZONA_2`; Carolina `ZONA_4`; Jorge `ZONA_7`; Transportes del Litoral `ZONA_5`; Agro Pampa `ZONA_3` | `seedsClientZones_C7()` |
| CA-DAT-06 | V5 | Ídem | Contar `uso_permitido` | 17 filas, iguales a la matriz de `datos-iniciales.md` sección 3 | `seedsAllowedUses_V5()` |
| CA-DAT-07 | Manual 7.5, 7.6 | Ídem | Leer `tramo_antiguedad` y `tramo_edad` | Sin huecos ni solapes: antigüedad de 0 a sin tope; edad de 18 a sin tope | `bracketsHaveNoGapsNorOverlaps()` |

## 13. Cobertura: de la regla a los criterios

Generada a partir de las columnas **Regla** de este archivo. Toda regla del manual tiene al menos un criterio.

| Regla | Criterios |
|---|---|
| C1 | CA-CLI-01, CA-CLI-02, CA-VAL-14, CA-FE-03, CA-FE-04 |
| C2 | CA-CLI-03, CA-CLI-04, CA-FE-05 |
| C3 | CA-CLI-05, CA-CLI-06, CA-CLI-07, CA-CLI-08 |
| C4 | CA-CLI-09, CA-CLI-10, CA-CLI-11, CA-CLI-12 |
| C5 | CA-VAL-11, CA-VAL-12, CA-VAL-13 |
| C6 | CA-CLI-16, CA-FE-04 |
| C7 | CA-CLI-13, CA-PRE-08 |
| V1 | CA-CAT-09, CA-VAL-18, CA-VAL-19 |
| V2 | CA-PRE-13 |
| V3 | CA-CAT-07, CA-CAT-08, CA-VAL-15, CA-VAL-16, CA-VAL-17, CA-FE-06 |
| V4 | CA-CAT-01, CA-CAT-02, CA-CAT-03, CA-CAT-04, CA-CAT-05, CA-CAT-06, CA-CAT-15, CA-CAT-16, CA-VAL-09, CA-VAL-10, CA-VAL-19, CA-VAL-20, CA-FE-07, CA-FE-08 |
| V5 | CA-CAT-10, CA-CAT-11, CA-CAT-12, CA-CAT-13, CA-VAL-21, CA-FE-08, CA-FE-09 |
| V6 | CA-VAL-22, CA-VAL-23, CA-VAL-24, CA-VAL-25 |
| V7 | CA-COT-25 |
| S1 | CA-VAL-01, CA-VAL-07 |
| S2 | CA-VAL-02, CA-VAL-03, CA-VAL-04, CA-VAL-05 |
| S3 | CA-VAL-01, CA-FE-10 |
| S4 | CA-VAL-06, CA-PRE-03 |
| S5 | CA-VAL-26, CA-VAL-27, CA-VAL-28, CA-FE-10, CA-FE-11 |
| S6 | CA-VAL-08, CA-VAL-29 |
| P1 | CA-VAL-30, CA-VAL-31, CA-FE-33 |
| P2 | CA-CAT-14, CA-PRE-12, CA-PRE-15 |
| P3 | CA-PRE-11 |
| P4 | CA-FE-29 |
| P5 | CA-CAT-17, CA-CAT-18, CA-FE-29 |
| P6 | CA-PRE-14, CA-PRE-15, CA-PRE-16, CA-PRE-17, CA-PRE-18, CA-FE-30, CA-FE-31, CA-FE-32 |
| PD1 | CA-PDF-01, CA-PDF-03, CA-PDF-04, CA-FE-34, CA-FE-35 |
| PD2 | CA-PDF-02, CA-PDF-03, CA-PDF-05 |
| PD3 | CA-PDF-06, CA-PDF-07, CA-FE-36 |
| PD4 | CA-PDF-08 |
| UX1 | CA-FE-37 |
| UX2 | CA-FE-38 |
| UX3 | CA-FE-39 |
| UX4 | CA-FE-40, CA-FE-41 |
| UX5 | CA-FE-42 |
| UX6 | CA-FE-12, CA-FE-13, CA-FE-14, CA-FE-30, CA-FE-31, CA-FE-32, CA-FE-33, CA-FE-41 |
| UX7 | CA-FE-43 |
| UX8 | CA-AUT-08, CA-AUT-09, CA-AUT-10, CA-FE-44, CA-FE-45, CA-FE-46, CA-FE-47 |
| Q1 | CA-COT-01, CA-COT-06, CA-COT-07 |
| Q2 | CA-COT-08 |
| Q3 | CA-COT-09, CA-COT-10, CA-COT-11 |
| Q4 | CA-COT-12 |
| Q5 | CA-COT-13, CA-COT-14, CA-COT-15, CA-EMI-23 |
| Q6 | CA-COT-02 |
| Q7 | CA-COT-01, CA-COT-03, CA-COT-04, CA-COT-05 |
| E1 | CA-EMI-01, CA-EMI-12, CA-EMI-16 |
| E2 | CA-EMI-12, CA-EMI-13, CA-FE-20 |
| E3 | CA-EMI-14, CA-EMI-15, CA-FE-21 |
| E4 | CA-EMI-05, CA-EMI-06, CA-EMI-07, CA-EMI-08, CA-EMI-09, CA-EMI-10, CA-EMI-11, CA-FE-19 |
| E5 | CA-EMI-01, CA-EMI-17, CA-EMI-18, CA-EMI-19, CA-EMI-20 |
| E6 | CA-EMI-03 |
| E7 | CA-EMI-04 |
| E8 | CA-EMI-01, CA-EMI-02 |
| E9 | CA-EMI-01, CA-EMI-21, CA-EMI-22 |
| E10 | CA-EMI-23, CA-POL-01, CA-POL-02 |
