# Manual funcional — Cotizador de seguros de vehículos

**Cliente:** Seguros Argentinos S.A. (Área Comercial)
**Versión:** 0.1 — BORRADOR · **Fecha:** 24/11/2026 · **Aprobó (negocio):** pendiente
**Entrada:** `../relevamiento/relevamiento.md` (con pendientes abiertos).

> Describe **qué hace el sistema**, no cómo se construye. Cada regla indica su origen: **(Email)** o el código de pregunta del relevamiento, por ejemplo **(C3)**.
> Donde el cliente no definió algo aparece **[PENDIENTE PEN-xx]**. No se completó por suposición. Las preguntas están en `../pendientes.md`.

---

## 1. Objetivo y alcance

**Qué resuelve.** Permite que un productor cotice un seguro de vehículo a un cliente y, si el cliente acepta, emita la póliza (Email).

**Qué incluye.**
- Cotizar autos, motos, camionetas y camiones en un único cotizador (A1).
- Guardar la cotización (D1).
- Emitir la póliza desde la cotización guardada (D1).
- Consultar cotizaciones y pólizas (A3, Q4).

**Qué queda afuera** (A3): pagos, PDF, emails y anulación. De las pólizas solo se puede crear y consultar. Tampoco se dan de alta usuarios ni clientes (A5).

## 2. Actores

| Actor | Qué puede hacer | Qué ve |
|---|---|---|
| Productor (único rol, A4) | Cotizar, guardar cotizaciones, emitir pólizas y consultarlas | Solo sus propias cotizaciones y pólizas (A6) |

No hay supervisor ni aprobación de nadie (A7). Los productores y los clientes ya vienen cargados en el sistema (A5).

## 3. Recorrido

El cliente definió **tres acciones separadas** (D1). El orden exacto de los campos dentro de cada pantalla **no fue definido** **[PENDIENTE PEN-24]**.

### 3.1 Pantalla de cotización
- **Datos que se necesitan:**
  - Cliente: persona (DNI) o empresa (CUIT) ya cargados (CLI-01 a CLI-05). Cómo se busca **[PENDIENTE PEN-23]**.
  - Vehículo: tipo, año, marca, modelo, versión, patente y uso (VEH-01 a VEH-07).
  - Suma asegurada (SUM-01 a SUM-04).
  - Plan, elegido de una lista (PLA-01 a PLA-03).
- **Acción "Cotizar":** calcula el precio y lo muestra. **No guarda nada** (D1, PRE-07). Qué se muestra exactamente del resultado **[PENDIENTE PEN-13]**.
- **Acción "Guardar cotización":** registra la cotización (D1, COT-01).

### 3.2 Detalle de la cotización
- Muestra la cotización guardada. Contenido exacto **[PENDIENTE PEN-24]**.
- **Acción "Emitir póliza":** se hace desde acá, no desde la pantalla de cotización (D1, POL-01). Antes de emitir se define la fecha de inicio (POL-06) **[PENDIENTE PEN-18]**.

### 3.3 Consulta de cotizaciones y pólizas
Existe (A3, A6). Cómo se listan, se buscan y qué datos muestran **[PENDIENTE PEN-24]**.

### 3.4 Ingreso del productor
Cómo se identifica el productor ante el sistema **[PENDIENTE PEN-22]**.

## 4. Reglas numeradas

### 4.1 Acceso y alcance (ACC)
| Código | Regla | Origen |
|---|---|---|
| ACC-01 | El único rol es el productor. | A4 |
| ACC-02 | Los usuarios y los clientes vienen cargados; nadie los da de alta desde el sistema. | A5 |
| ACC-03 | Cada productor ve solo sus cotizaciones y sus pólizas. | A6 |
| ACC-04 | Cada cotización queda registrada con el productor que la hizo. | Email |
| ACC-05 | Una cotización se convierte en póliza sin que nadie la apruebe. | A7, Email |
| ACC-06 | Quedan fuera del sistema los pagos, los PDF, los emails y la anulación. De las pólizas solo se crea y se consulta. | A3 |

### 4.2 Cliente (CLI)
| Código | Regla | Origen |
|---|---|---|
| CLI-01 | El cliente es una persona (se identifica con DNI) o una empresa (se identifica con CUIT). | Email, C1 |
| CLI-02 | El DNI tiene 7 u 8 dígitos. El CUIT tiene 11 dígitos y debe ser un CUIT válido. | C3 |
| CLI-03 | Una persona debe tener al menos 18 años. Fecha con la que se mide la edad **[PENDIENTE PEN-19]**. | C2 |
| CLI-04 | Si el cliente existe, sus datos se muestran solos y no se pueden modificar. | C4 |
| CLI-05 | Si el cliente no existe, se informa "Cliente no encontrado" y no se puede seguir. | C5 |
| CLI-06 | El conductor del vehículo es el propio cliente. Si es una empresa, el valor por edad del conductor es 1,00. | C6 |
| CLI-07 | La zona de la tarifa depende de la localidad del domicilio del cliente. | C7 |

### 4.3 Vehículo (VEH)
| Código | Regla | Origen |
|---|---|---|
| VEH-01 | Se cotizan autos, motos, camionetas y camiones en un único cotizador; las opciones cambian según el tipo. | Email, A1 |
| VEH-02 | Cada cotización es de un solo vehículo. | V5 |
| VEH-03 | Se piden año, marca, modelo, versión, patente y uso (particular, comercial, taxi, carga, etc.). | Email |
| VEH-04 | Se aceptan vehículos desde 2010 hasta el año actual. Se toma el año de fabricación. | Email, V1 |
| VEH-05 | La marca se elige según el tipo y el año; el modelo, según el tipo, el año y la marca; la versión, según el modelo. | V2 |
| VEH-06 | Se muestran solo los usos que corresponden al tipo de vehículo. Tabla de usos **[PENDIENTE PEN-02]**. | V3 |
| VEH-07 | La patente es obligatoria y tiene el formato tres letras y tres números (ABC123). | V4 |

### 4.4 Suma asegurada (SUM)
| Código | Regla | Origen |
|---|---|---|
| SUM-01 | El sistema propone la suma asegurada a partir del valor del vehículo. | V6, Email |
| SUM-02 | El valor del vehículo parte del valor 0 km de su versión y baja 5 % por año de antigüedad, sin bajar del 30 % del valor 0 km. Forma exacta del cálculo **[PENDIENTE PEN-11]**. | V7 |
| SUM-03 | El productor puede cambiar la suma propuesta dentro de un mínimo y un máximo. Valores **[PENDIENTE PEN-03]**. | V6 |
| SUM-04 | Si el vehículo no tiene valor cargado, no se puede continuar. | V8 |

### 4.5 Plan (PLA)
| Código | Regla | Origen |
|---|---|---|
| PLA-01 | Se elige un único plan de una lista; no se comparan alternativas. | P1 |
| PLA-02 | Los planes son RC, Terceros completo y Todo riesgo, cada uno con una descripción corta de lo que cubre. Textos **[PENDIENTE PEN-08]**. | P2 |
| PLA-03 | No hay franquicia ni adicionales. | P3 |

### 4.6 Precio (PRE)
| Código | Regla | Origen |
|---|---|---|
| PRE-01 | La prima base es la suma asegurada multiplicada por la tasa mensual del plan. Tasas **[PENDIENTE PEN-06]**. | P4 |
| PRE-02 | El precio también depende de cuatro cosas: la zona del cliente, el uso del vehículo, la antigüedad del vehículo y la edad del conductor. Valores **[PENDIENTE PEN-07]** y rangos **[PENDIENTE PEN-12]**. | P5, Email |
| PRE-03 | La edad y la antigüedad se calculan con la fecha de la cotización. | P6 |
| PRE-04 | Hay un único impuesto: 21 % (ficticio). Sobre qué monto se aplica **[PENDIENTE PEN-10]**. | P7 |
| PRE-05 | El precio es mensual. | P8 |
| PRE-06 | Los importes se redondean a 2 decimales. | P9 |
| PRE-07 | "Cotizar" calcula y muestra el precio sin guardar nada. | D1 |

### 4.7 Cotización (COT)
| Código | Regla | Origen |
|---|---|---|
| COT-01 | "Guardar cotización" registra la cotización. | D1 |
| COT-02 | Los estados son Calculada, Emitida y Vencida. No existe el borrador. | Q1 |
| COT-03 | La cotización vale 15 días corridos desde que se guarda. Último día válido **[PENDIENTE PEN-14]**. | Q2, Email |
| COT-04 | Pasa a Vencida cuando se la consulta después de su vencimiento. Qué ocurre en listados **[PENDIENTE PEN-15]**. | Q3 |
| COT-05 | Una cotización vencida no se puede emitir. | Email |
| COT-06 | Una cotización guardada no se modifica. Si algo cambia, se crea una nueva. | Q4 |
| COT-07 | Su número tiene la forma COT-AAAA-NNNNNN. La numeración vuelve a 1 cada año. Momento de asignación **[PENDIENTE PEN-20]**. | Q5 |

### 4.8 Póliza (POL)
| Código | Regla | Origen |
|---|---|---|
| POL-01 | La póliza se emite desde el detalle de la cotización guardada. | D1 |
| POL-02 | Cada cotización genera como máximo una póliza. | Q10 |
| POL-03 | La póliza queda Activa. Todo lo relacionado con el pago se considera resuelto. | Q6 |
| POL-04 | Los estados de la póliza son Activa y Vencida. Cuándo pasa a Vencida **[PENDIENTE PEN-16]**. | Q7 |
| POL-05 | La póliza dura 1 año, del 20 al 20. Casos no cubiertos por el ejemplo **[PENDIENTE PEN-17]**. | Q8 |
| POL-06 | La fecha de inicio va desde hoy hasta 30 días hacia adelante; nunca una fecha pasada. | Q9 |
| POL-07 | Su número tiene la forma POL-AAAA-NNNNNN. La numeración vuelve a 1 cada año. | Q5 |

### 4.9 Datos con los que arranca el sistema (DAT)
| Código | Regla | Origen |
|---|---|---|
| DAT-01 | Todos los datos iniciales son ficticios: 2 productores, 6 clientes, el catálogo de vehículos con sus valores y los planes. Contenido **[PENDIENTE PEN-09]**. | D2 |
| DAT-02 | Hay 3 marcas × 2 modelos × 2 versiones por cada tipo de vehículo (48 versiones en total). Contenido **[PENDIENTE PEN-04]**. | V9 |
| DAT-03 | Hay 10 localidades que cubren las zonas de precio, por ejemplo CABA frente al interior. Lista y zonas **[PENDIENTE PEN-05, PEN-26]**. | D3, Email |

## 5. Cálculos

### 5.1 Precio mensual de la cotización
- **Se conoce:** prima base = suma asegurada × tasa mensual del plan (PRE-01).
- **Se conoce:** el resultado se ajusta por zona, uso, antigüedad y edad (PRE-02), se aplica el 21 % (PRE-04) y se redondea a 2 decimales (PRE-06).
- **No se conoce:** cómo se combinan los factores, sobre qué monto se aplica el impuesto, ni los valores de tasas y factores **[PENDIENTE PEN-06, PEN-07, PEN-10]**.
- **Ejemplo resuelto:** **[PENDIENTE]** no se puede resolver sin esos datos.

### 5.2 Valor del vehículo y suma asegurada propuesta
- **Se conoce:** parte del valor 0 km; baja 5 % por año; piso 30 % (SUM-02).
- **No se conoce:** si el 5 % es siempre sobre el valor 0 km o sobre el valor del año anterior, ni el año de referencia **[PENDIENTE PEN-11]**.
- **Ejemplo resuelto:** **[PENDIENTE]**.

### 5.3 Vigencia de la póliza
- **Regla:** dura 1 año, del 20 al 20 (POL-05).
- **Ejemplo resuelto (el único que da el cliente):** inicio 20/11/2026 → fin 20/11/2027 (Q8).
- Otros casos (inicio un día distinto de 20, 29 de febrero) **[PENDIENTE PEN-17]**.

### 5.4 Fecha de inicio permitida de la póliza
- **Regla:** desde hoy hasta 30 días hacia adelante (POL-06).
- **Ejemplo resuelto:** si hoy es 20/11/2026, se puede elegir cualquier fecha entre el 20/11/2026 y el 20/12/2026; el 19/11/2026 no se permite.

### 5.5 Vigencia de la cotización
- **Regla:** 15 días corridos desde que se guarda (COT-03).
- **Ejemplo resuelto:** **[PENDIENTE]** hasta definir si el día 15 todavía es válido **[PEN-14]**.

## 6. Estados

### Cotización
| Estado | Significado | Cuándo se llega |
|---|---|---|
| Calculada | Cotización guardada y vigente | Al guardarse **[a confirmar, PEN-29]** |
| Emitida | Ya generó su póliza | Al emitirse la póliza **[a confirmar, PEN-29]** |
| Vencida | Pasaron los 15 días corridos | Cuando se la consulta después del vencimiento (Q3) |

### Póliza
| Estado | Significado | Cuándo se llega |
|---|---|---|
| Activa | Póliza emitida | Al emitirse (Q6) |
| Vencida | — | **[PENDIENTE PEN-16]** |

## 7. Mensajes

| Situación | Regla | Texto que ve el usuario |
|---|---|---|
| Cliente inexistente | CLI-05 | "Cliente no encontrado" (C5) |
| Menor de 18 años | CLI-03 | **[PENDIENTE PEN-21]** |
| DNI o CUIT inválido | CLI-02 | **[PENDIENTE PEN-21]** |
| Patente inválida | VEH-07 | **[PENDIENTE PEN-21]** |
| Año fuera de rango | VEH-04 | **[PENDIENTE PEN-21]** |
| Vehículo sin valor cargado | SUM-04 | **[PENDIENTE PEN-21]** |
| Suma asegurada fuera de rango | SUM-03 | **[PENDIENTE PEN-21]** |
| Emitir una cotización vencida | COT-05 | **[PENDIENTE PEN-21]** |
| Fecha de inicio inválida | POL-06 | **[PENDIENTE PEN-21]** |
| Cotización que ya tiene póliza | POL-02 | **[PENDIENTE PEN-21]** |

## 8. Glosario

| Término | Significado según las fuentes |
|---|---|
| Productor | Usuario del sistema; cotiza y emite pólizas a sus clientes. |
| Cotización | Cálculo del precio del seguro para un cliente y un vehículo; puede guardarse. |
| Póliza | Contrato de seguro que se emite a partir de una cotización guardada. |
| DNI | Documento que identifica a una persona física. |
| CUIT | Documento que identifica a una empresa. |
| Suma asegurada | Valor por el que se asegura el vehículo; el sistema la propone y el productor puede ajustarla. |
| Valor 0 km | Valor del vehículo nuevo, por versión; base para calcular la suma propuesta. |
| Prima base | Suma asegurada × tasa mensual del plan. |
| Tasa mensual | Valor propio de cada plan que se multiplica por la suma asegurada. |
| Zona | Grupo de localidades con tarifa distinta (por ejemplo, CABA frente al interior). |
| Plan | Cobertura elegida: RC, Terceros completo o Todo riesgo. Significado de la sigla "RC" **[PENDIENTE PEN-30]**. |
| Emitir | Convertir una cotización guardada en póliza. |

## 9. Pendientes del manual

Todos los **[PENDIENTE]** de este documento remiten a las preguntas PEN-01 a PEN-30 de **`../pendientes.md`**, la lista única. Allí está, además, la vista de qué hay que cerrar para poder validar cada parte del manual.

## Validación antes de pasar a historias y SPEC

- [ ] Lo revisó y aprobó alguien del negocio — **pendiente**
- [ ] No quedan preguntas abiertas ni supuestos — **no**: 30 abiertas
- [x] Cada regla tiene su código
- [ ] Los cálculos tienen ejemplos resueltos — **no**: faltan 5.1, 5.2 y 5.5
- [x] El fuera de alcance está escrito (sección 1)
- [x] No hay tecnología en el texto
