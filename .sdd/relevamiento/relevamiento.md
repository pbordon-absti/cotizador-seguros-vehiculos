# Relevamiento — Cotizador de seguros de vehículos

| | |
| --- | --- |
| Negocio | Aseguradora (Argentina) |
| Sistema | Cotizador de seguros de vehículos con emisión de póliza |
| Restricción tecnológica del cliente | Frontend Angular · Backend Java (Spring Boot) · PostgreSQL · API REST/JSON |
| Fecha del relevamiento | 19/11/2026 |
| Versión | 1.3 — 08/12/2026 (decisiones 46 y 47: PDF y planes comparativos; antes 1.2 — 30/11/2026, base del proyecto) |
| Fuentes | Documento funcional inicial del negocio + sesión de preguntas y respuestas + material de referencia (`../fuentes/referencia/`) |
| Siguiente paso | `../manual-funcional/manual-funcional.md` |

> Todos los datos, montos, tasas y factores de este documento son **ficticios** y se usan solo con fines educativos.

---

## 1. Contexto

La aseguradora necesita que sus **productores de seguros** puedan cotizar un seguro para un vehículo de un cliente y, si el cliente acepta, emitir la póliza a partir de esa cotización.

El cotizador es **uno solo para cuatro tipos de vehículo**: AUTO, MOTO, CAMIONETA y CAMION. Las opciones disponibles en pantalla cambian según el tipo elegido.

Lo central del sistema es **el cotizador**. Usuarios, clientes y catálogos de vehículos vienen precargados y no se administran desde el sistema.

---

## 2. Decisiones tomadas en el relevamiento

| # | Tema | Decisión |
| --- | --- | --- |
| 1 | Tipos de vehículo | AUTO, MOTO, CAMIONETA y CAMION en el mismo cotizador; las condiciones cambian según el tipo |
| 2 | Datos iniciales | Productores, clientes, catálogos de vehículos, valuaciones, ubicaciones y planes vienen precargados |
| 3 | Fuera de alcance | Pagos, envío de emails, anulación de pólizas, alta y edición de usuarios y clientes (el PDF entró después: #46) |
| 4 | Pólizas | Solo creación (emisión) y consulta |
| 5 | Cálculo | Reglas inventadas para el ejercicio, explicadas paso a paso |
| 6 | Factores de precio | Ubicación, tipo de uso, antigüedad del vehículo y edad del conductor |
| 7 | Impuestos | Un único porcentaje ficticio: 21 % sobre la prima |
| 8 | Periodicidad | La prima es **mensual** |
| 9 | Redondeo | 2 decimales |
| 10 | Plan | Un desplegable con 3 planes (RC, Terceros completo, Todo riesgo), igual para los 4 tipos |
| 11 | Franquicia y adicionales | No se usan |
| 12 | Tipo de cliente | DNI = persona física · CUIT = empresa |
| 13 | Edad mínima | 18 años para personas físicas |
| 14 | Búsqueda de cliente | Por documento: si existe se autocompleta (solo lectura); si no existe, no se puede continuar |
| 15 | Validación de formatos | Sí (DNI, CUIT, patente) |
| 16 | Patente | Obligatoria, formato ABC123 |
| 17 | Tipos de uso | Se filtran según el tipo de vehículo |
| 18 | Conductor | Es el mismo cliente; para empresas el factor de edad es 1,00 |
| 19 | Vigencia de cotización | 15 días |
| 20 | Estados de cotización | CALCULATED, EMITTED, EXPIRED (se elimina DRAFT) |
| 21 | Edición de cotización | No se edita; si algo cambia se crea una nueva |
| 22 | Estado de póliza al emitir | ACTIVE (todo lo relacionado con el pago se considera resuelto) |
| 23 | Estados de póliza | ACTIVE y EXPIRED (se eliminan PENDING_PAYMENT y CANCELLED) |
| 24 | Vigencia de póliza | 1 año |
| 25 | Fecha de inicio | Elegida al emitir; no se permite una fecha pasada |
| 26 | Roles | Solo productor |
| 27 | Visibilidad | Cada productor ve solo sus cotizaciones y pólizas |
| 28 | Flujo de pantallas | "Cotizar" calcula sin guardar · "Guardar cotización" la registra · "Emitir póliza" desde el detalle de la cotización |
| 29 | Numeración | Cotización `COT-AAAA-NNNNNN` · Póliza `POL-AAAA-NNNNNN`; correlativo que vuelve a 1 cada año (`AAAA` = año de creación) |
| 30 | Fecha de inicio máxima | Hasta 30 días hacia adelante |
| 31 | Edad y antigüedad | Se calculan con la fecha de la cotización |
| 32 | Cómputo de la vigencia de la cotización | 15 días corridos desde que se guarda |
| 33 | Paso a vencida | La cotización o la póliza cambia de estado cuando se consulta después de su vencimiento (sin proceso automático) |
| 34 | Fin de la póliza | Mismo día y mes del año siguiente (del 20/11/2026 al 20/11/2027) |
| 35 | Valor por año del vehículo | Un único valor 0 km por versión; la diferencia por año la da la depreciación del 5 % anual |

### 2.1. Decisiones complementarias del equipo

Cierran puntos que el material no definía (antes eran las preguntas PEN-14, 15, 17, 31 a 36 de `../pendientes.md`). Son decisiones **del equipo, pendientes de confirmación del cliente**: si el cliente decide otra cosa, se cambia acá primero y se baja al manual y a la SPEC.

| # | Tema | Decisión | Cierra |
| --- | --- | --- | --- |
| 36 | Último día de la cotización | La cotización vale hasta el **final del día 15** contado desde el día en que se guardó (ese día es el día 0). Ejemplo: guardada el 01/12 → se puede emitir hasta el 16/12 inclusive; el 17/12 está vencida | PEN-14 |
| 37 | Estado en el listado | "Mis cotizaciones" muestra el estado real: una cotización que pasó su vencimiento se ve **Vencida** aunque el productor no la haya abierto | PEN-15 |
| 38 | Fin de póliza en año no bisiesto | Termina el mismo día y mes del año siguiente. Si esa fecha no existe (inicio un 29 de febrero y el año siguiente no es bisiesto) termina el 28 de febrero. El sistema valida si el año es bisiesto | PEN-17 |
| 39 | Redondeo | **No se redondea a miles.** Solo se redondea a 2 decimales (de 0,005 hacia arriba), al final de cada resultado. Los impuestos se calculan sobre la prima mensual ya redondeada. Reemplaza lo que decía el material de referencia (redondeo a miles) | PEN-31 |
| 40 | Cliente que cumple 18 años | Puede cotizar desde el día en que cumple 18 (la regla "18 años o más" manda). El mensaje se mantiene tal como figura en el manual | PEN-32 |
| 41 | Consulta de pólizas | La póliza se consulta desde el detalle de su cotización. No hay listado de pólizas | PEN-33 |
| 42 | Sesión del productor | La sesión dura **8 horas**; al vencer, el productor vuelve al ingreso. No hay bloqueo por intentos fallidos | PEN-34 |
| 43 | Listado y versiones | "Mis cotizaciones" se **pagina siempre**: 20 por página por defecto, hasta 100; de la más reciente a la más antigua. Solo se pagina este listado. Versiones: Java 21, Spring Boot 4, Angular 20, PostgreSQL 16 | PEN-35, 36 |
| 44 | Sin respuesta del servidor | Cuando la pantalla no recibe respuesta del sistema (o la respuesta no trae mensaje), muestra: "No pudimos comunicarnos con el servidor. Verificá tu conexión e intentá nuevamente en unos instantes." | PEN-46 |
| 45 | Listado sin cotizaciones | Cuando el productor no tiene cotizaciones, "Mis cotizaciones" muestra el mensaje "Todavía no tenés cotizaciones" y no muestra el paginador | PEN-60 |
| 46 | PDF | Se puede descargar en PDF la cotización (en cualquier estado) y la póliza, con los mismos datos que su detalle en pantalla. El PDF lo genera el sistema; no se envía por email | PEN-61 |
| 47 | Planes comparativos | Al cotizar, los tres planes se ven lado a lado, con las coberturas que incluye cada uno y su precio mensual calculado para el mismo cliente, vehículo y suma. Se sigue eligiendo **un solo** plan y comparar no guarda nada. Sin franquicias, adicionales, descuentos ni plan "recomendado" | PEN-61 |
| 48 | Cerrar sesión | El productor debe poder **cerrar su sesión** con un botón "Cerrar sesión" visible en todas las pantallas internas. Al pulsarlo la sesión **termina de verdad**: el sistema deja de aceptar ese token (aunque no haya vencido), el productor vuelve al ingreso y puede entrar con otro usuario. Los demás tokens del productor no se ven afectados. Lo pidió el usuario tras la prueba exploratoria del 11/12/2026 (Jira KAN-4, prioridad máxima) | — |

---

## 3. Datos relevados

### 3.1. Tipos de uso por tipo de vehículo

| Tipo de uso | AUTO | MOTO | CAMIONETA | CAMION |
| --- | --- | --- | --- | --- |
| Particular | Sí | Sí | Sí | Sí |
| Comercial | Sí | Sí | Sí | Sí |
| Taxi / remís | Sí | No | No | No |
| Transporte de carga | No | No | Sí | Sí |
| Transporte de pasajeros | No | No | No | Sí |
| Agrícola | No | No | Sí | Sí |
| Delivery | Sí | Sí | Sí | No |

### 3.2. Planes

| Plan | Qué cubre (descripción) | Tasa mensual sobre la suma asegurada |
| --- | --- | --- |
| RC — Responsabilidad civil | Daños a terceros | 0,10 % |
| Terceros completo | RC + robo e incendio totales y parciales + destrucción total + granizo + cristales | 0,25 % |
| Todo riesgo | Terceros completo + daños parciales al propio vehículo | 0,45 % |

### 3.3. Factores de cálculo

**Factor geográfico** (según la localidad del cliente)

| Zona | Ubicación | Factor |
| --- | --- | --- |
| ZONA_1 | CABA | 1,20 |
| ZONA_2 | Gran Buenos Aires | 1,15 |
| ZONA_3 | La Plata | 1,10 |
| ZONA_4 | Córdoba Capital | 1,05 |
| ZONA_5 | Rosario | 1,10 |
| ZONA_6 | Interior de Buenos Aires | 1,00 |
| ZONA_7 | Interior del país | 0,95 |

**Factor de uso**

| Tipo de uso | Factor |
| --- | --- |
| Particular | 1,00 |
| Comercial | 1,10 |
| Agrícola | 1,05 |
| Transporte de carga | 1,25 |
| Delivery | 1,30 |
| Transporte de pasajeros | 1,35 |
| Taxi / remís | 1,40 |

**Factor de antigüedad** (antigüedad = año actual − año de fabricación)

| Antigüedad | Factor |
| --- | --- |
| 0 a 2 años | 1,00 |
| 3 a 5 años | 1,05 |
| 6 a 10 años | 1,10 |
| 11 años o más | 1,20 |

**Factor de edad del conductor** (el conductor es el cliente)

| Edad | Factor |
| --- | --- |
| 18 a 24 años | 1,30 |
| 25 a 29 años | 1,15 |
| 30 a 59 años | 1,00 |
| 60 a 69 años | 1,05 |
| 70 años o más | 1,15 |
| Empresa (CUIT) | 1,00 |

**Impuestos:** 21 % sobre la prima mensual.

### 3.4. Valuación (suma asegurada)

Cada versión de vehículo tiene un **valor 0 km de referencia**. A partir de él:

- **Sugerido** = valor 0 km × (1 − 5 % × antigüedad). Nunca baja del 30 % del valor 0 km.
- **Mínimo** = 80 % del sugerido.
- **Máximo** = 120 % del sugerido.
- Los importes no se redondean a miles: solo se redondea a 2 decimales (de 0,005 hacia arriba), al final de cada resultado (decisión 39).

---

## 4. Datos precargados

### 4.1. Productores

| Nombre | Email (usuario) | Contraseña de demo | Matrícula |
| --- | --- | --- | --- |
| Ana Torres | ana.torres@aseguradora.test | Demo2026! | 12345 |
| Diego Sosa | diego.sosa@aseguradora.test | Demo2026! | 67890 |

Dos productores permiten mostrar que cada uno ve solo sus cotizaciones.

### 4.2. Clientes

| Documento | Cliente | Nacimiento | Edad* | Localidad (provincia) | Zona |
| --- | --- | --- | --- | --- | --- |
| DNI 30123456 | Lucía Fernández | 15/03/2004 | 22 | CABA (CABA) | ZONA_1 |
| DNI 35987654 | Martín Gómez | 02/07/1999 | 27 | Quilmes (Buenos Aires) | ZONA_2 |
| DNI 25456789 | Carolina Ruiz | 10/05/1981 | 45 | Córdoba (Córdoba) | ZONA_4 |
| DNI 8765432 | Jorge Pereyra | 08/02/1954 | 72 | Mendoza (Mendoza) | ZONA_7 |
| CUIT 30-71234567-1 | Transportes del Litoral S.A. | — | — | Rosario (Santa Fe) | ZONA_5 |
| CUIT 30-70987654-2 | Agro Pampa S.R.L. | — | — | La Plata (Buenos Aires) | ZONA_3 |

\* Edad al 19/11/2026. Los clientes cubren las 4 franjas de edad más frecuentes y 6 de las 7 zonas.

Todos tienen además email, teléfono, domicilio y código postal ficticios.

### 4.3. Ubicaciones

| Provincia | Localidad | Zona |
| --- | --- | --- |
| CABA | CABA | ZONA_1 |
| Buenos Aires | Quilmes | ZONA_2 |
| Buenos Aires | La Matanza | ZONA_2 |
| Buenos Aires | San Isidro | ZONA_2 |
| Buenos Aires | La Plata | ZONA_3 |
| Buenos Aires | Mar del Plata | ZONA_6 |
| Córdoba | Córdoba | ZONA_4 |
| Córdoba | Villa María | ZONA_7 |
| Santa Fe | Rosario | ZONA_5 |
| Mendoza | Mendoza | ZONA_7 |

### 4.4. Catálogo de vehículos

3 marcas × 2 modelos por tipo. Cada modelo tiene 2 versiones: **Base** (valor de la tabla) y **Full** (valor Base × 1,15). En total: 24 modelos y 48 versiones.

Salvo que se indique otra cosa, cada modelo está disponible para todos los años desde 2010 hasta el año actual.

| Tipo | Marca | Modelo | Valor 0 km versión Base (ARS) | Disponible desde |
| --- | --- | --- | --- | --- |
| AUTO | Toyota | Etios | 22.000.000 | 2010 |
| AUTO | Toyota | Corolla | 38.000.000 | 2010 |
| AUTO | Volkswagen | Gol | 18.000.000 | 2010 |
| AUTO | Volkswagen | Polo | 28.000.000 | 2018 |
| AUTO | Fiat | Cronos | 25.000.000 | 2018 |
| AUTO | Fiat | Argo | 23.000.000 | 2010 |
| MOTO | Honda | Wave 110 | 2.500.000 | 2010 |
| MOTO | Honda | CB 250 Twister | 7.000.000 | 2010 |
| MOTO | Yamaha | YBR 125 | 4.000.000 | 2010 |
| MOTO | Yamaha | FZ 25 | 7.500.000 | 2010 |
| MOTO | Motomel | Blitz 110 | 1.800.000 | 2010 |
| MOTO | Motomel | Skua 250 | 4.500.000 | 2010 |
| CAMIONETA | Toyota | Hilux | 55.000.000 | 2010 |
| CAMIONETA | Toyota | SW4 | 70.000.000 | 2010 |
| CAMIONETA | Ford | Ranger | 52.000.000 | 2010 |
| CAMIONETA | Ford | Maverick | 45.000.000 | 2022 |
| CAMIONETA | Volkswagen | Amarok | 60.000.000 | 2010 |
| CAMIONETA | Volkswagen | Saveiro | 26.000.000 | 2010 |
| CAMION | Mercedes-Benz | Accelo | 85.000.000 | 2010 |
| CAMION | Mercedes-Benz | Atego | 120.000.000 | 2010 |
| CAMION | Iveco | Tector | 110.000.000 | 2010 |
| CAMION | Iveco | Daily | 70.000.000 | 2010 |
| CAMION | Scania | Serie P | 150.000.000 | 2010 |
| CAMION | Scania | Serie R | 210.000.000 | 2010 |

Los modelos con "Disponible desde" posterior a 2010 sirven para mostrar que el catálogo se filtra por año.

---

## 5. Fuera de alcance

- Pagos y medios de pago
- Envío de emails
- Anulación, endosos o renovación de pólizas
- Alta, edición o baja de productores, clientes y catálogos
- Cotizar o guardar más de un plan en la misma cotización (los planes se comparan en pantalla, pero se elige uno solo: #47)
- Coberturas adicionales, franquicias, asistencia mecánica, vehículo sustituto y accidentes personales
- Roles distintos de productor (supervisor, administrador)

---

## 6. Simplificaciones respecto de la realidad

Para que el ejercicio sea manejable se simplificaron algunos aspectos del negocio real:

- **Patentes:** en Argentina conviven el formato viejo (ABC123), el Mercosur (AB123CD) y formatos propios de motos. Se acepta solo ABC123.
- **Impuestos:** en la realidad hay varios (IVA, ingresos brutos, sellados) y dependen de la provincia. Se usa un único 21 %.
- **Conductor:** se asume que maneja el cliente. En la realidad puede declararse otro conductor habitual.
- **Tarifas:** las tasas y factores son inventados y no reflejan ninguna tarifa real.
---

## 7. Pendientes

No quedan preguntas abiertas. El estado y el historial de cada una están en `../pendientes.md`. Las decisiones del equipo de la sección 2.1 esperan confirmación del cliente.
