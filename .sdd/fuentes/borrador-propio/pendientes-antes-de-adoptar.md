# Pendientes — Cotizador de seguros de vehículos

Lista única de preguntas sin responder. Es la **fuente de verdad**: el relevamiento y el manual funcional solo la referencian por código (PEN-xx).

**Resumen (30/11/2026):** 7 abiertas · 3 parciales · 26 respondidas · 0 cerradas (36 en total)

**Siglas:** Ref-R = relevamiento de referencia · Ref-M = manual funcional de referencia (copias en `fuentes/referencia/`, origen: repositorio `sergiecode/practica-ia-cotizador-seguros`). Las respuestas de Ref-R / Ref-M todavía **no están bajadas** a nuestro relevamiento y manual; por eso siguen en *Respondido*, no en *Cerrado*.

## Cómo se usa

| Estado | Significa |
|---|---|
| Abierto | Nadie respondió todavía |
| Parcial | Hay respuesta, pero no cubre todo lo preguntado |
| Respondido | Hay respuesta, falta bajarla a los documentos |
| Cerrado | Ya está en el relevamiento y en el manual |

Cuando el cliente responde una pregunta:
1. Anotar la respuesta y su fuente en la columna **Respuesta**, y pasar a *Respondido*.
2. Registrar la decisión en `relevamiento/relevamiento.md` (primero ahí).
3. Bajarla al `manual-funcional/manual-funcional.md`: reemplazar la marca `[PENDIENTE PEN-xx]` por la regla, y agregar el ejemplo resuelto si es un cálculo.
4. Pasar a *Cerrado*.

Una pregunta nueva se agrega al final de su grupo con el siguiente código libre. Los códigos no se reutilizan ni se renumeran.

---

## A. Material que falta

| ID | Pregunta | Bloquea | Estado | Respuesta |
|---|---|---|---|---|
| PEN-01 | El email dice que se adjuntó un documento con las entidades, algunas reglas y las etapas del desarrollo, y no está entre los archivos. ¿Nos lo pueden reenviar? | Historias (orden y etapas); contraste de todo lo relevado | Abierto | |
| PEN-02 | ¿Qué usos corresponden a auto, moto, camioneta y camión? (Se sabe que existe una tabla, pero no se recibió.) | VEH-06 | Respondido | Ref-R §3.1 (tabla de usos por tipo de vehículo) |
| PEN-03 | ¿Cuánto puede subir o bajar el productor la suma asegurada propuesta? ¿Monto fijo o porcentaje? | SUM-03 | Respondido | Mínimo 80 % y máximo 120 % del sugerido, redondeados a miles (Ref-R §3.4; Ref-M S3) |
| PEN-04 | ¿Cuáles son las marcas, modelos y versiones, y el valor 0 km de cada una de las 48? | DAT-02, SUM-02 | Respondido | Ref-R §4.4: 24 modelos; versiones Base y Full (Base × 1,15); "disponible desde" por modelo |
| PEN-05 | ¿Cuáles son las 10 localidades y a qué zona pertenece cada una? | DAT-03 | Respondido | Ref-R §4.3 (10 ubicaciones con su zona) |
| PEN-26 | ¿Cuántas zonas de precio hay y cómo se llaman? | DAT-03, CLI-07 | Respondido | 7 zonas: Ref-R §3.3 |
| PEN-06 | ¿Qué tasa mensual tiene RC, Terceros completo y Todo riesgo? | PRE-01, cálculo 5.1 | Respondido | RC 0,10 % · Terceros completo 0,25 % · Todo riesgo 0,45 % (Ref-R §3.2) |
| PEN-07 | ¿Qué valor corresponde a cada zona, cada uso, cada rango de antigüedad y cada rango de edad del conductor? (Solo se sabe que la empresa tiene 1,00 por edad.) | PRE-02, cálculo 5.1 | Respondido | Ref-R §3.3 (factores de zona, uso, antigüedad y edad) |
| PEN-08 | ¿Qué texto se muestra como descripción corta de cada plan? | PLA-02 | Respondido | Ref-R §3.2 |
| PEN-09 | ¿Qué datos tiene cada cliente (nombre, domicilio, fecha de nacimiento, etc.) y cada productor precargados? | DAT-01 | Respondido | Ref-R §4.1 (productores) y §4.2 (clientes) |

## B. Cómo se calcula el precio

| ID | Pregunta | Bloquea | Estado | Respuesta |
|---|---|---|---|---|
| PEN-10 | ¿En qué orden se aplican los cuatro factores a la prima base y sobre qué monto se suma el 21 %? | PRE-04, cálculo 5.1 | Respondido | Prima = suma × tasa × los 4 factores; impuestos 21 % sobre la prima mensual; redondeo solo al final (Ref-M §7.1) |
| PEN-11 | La baja de 5 % por año, ¿es 5 % del valor 0 km cada año (siempre lo mismo) o 5 % sobre el valor del año anterior? ¿Con qué año de referencia? ¿Un vehículo del año en curso no baja nada? | SUM-02, cálculo 5.2 | Respondido | Lineal: valor 0 km × (1 − 5 % × antigüedad), piso 30 %; antigüedad = año actual − año de fabricación (Ref-M S2, §7.5) |
| PEN-12 | ¿Cómo se cuentan la edad y la antigüedad (años cumplidos o año calendario) y dónde se pasa de un rango al siguiente? | PRE-02 | Respondido | Antigüedad = año actual − año de fabricación; edad al día de la cotización; tramos en Ref-M §7.5 y §7.6 |
| PEN-13 | ¿Qué se muestra al cotizar: solo el total mensual o también la prima base, los ajustes y el impuesto por separado? | Recorrido 3.1, cálculo 5.1 | Respondido | Desglose completo: cada factor, prima mensual, impuestos y total (Ref-M §5.2, §5.3) |
| PEN-28 | El email dice que "también influyen otras cosas que después vemos"; el Q&A fija cuatro factores. ¿La lista de cuatro es definitiva? | PRE-02 | Respondido | Cuatro factores (Ref-R #6) |

## C. Fechas y estados

| ID | Pregunta | Bloquea | Estado | Respuesta |
|---|---|---|---|---|
| PEN-14 | ¿El día 15 todavía se puede emitir? ¿Los 15 días se cuentan desde el mismo día de guardado o desde el siguiente? | COT-03, cálculo 5.5 | Parcial | "15 días corridos desde que se guarda" (Ref-R #32). Sigue sin definirse si el día 15 todavía vale |
| PEN-15 | La cotización pasa a "Vencida" al consultarla. ¿Qué estado ve el productor en un listado si todavía no la abrió? | COT-04 | Parcial | Pasa a Vencida "al consultarla o al intentar emitirla" (Ref-M §8.1). No dice si el listado lo actualiza |
| PEN-16 | ¿Cuándo pasa una póliza de Activa a Vencida? | POL-04, estados | Respondido | Al consultarla después de su fecha de fin (Ref-M §8.2) |
| PEN-17 | "Del 20 al 20" es un ejemplo. ¿Qué pasa si la fecha de inicio no es 20 o si es 29 de febrero? | POL-05, cálculo 5.3 | Parcial | Mismo día y mes del año siguiente (Ref-M E5). No define el 29 de febrero |
| PEN-18 | ¿La fecha de inicio la elige el productor? ¿Hay una sugerida? ¿Qué pasa si la cotización vence antes de la fecha elegida? | POL-06, recorrido 3.2 | Respondido | La elige el productor al emitir, en un diálogo; desde hoy hasta 30 días (Ref-M §5.3, E4). Una cotización vencida no se emite (E3) |
| PEN-19 | Los 18 años del cliente, ¿se controlan a la fecha de cotizar o a la de emitir? | CLI-03 | Respondido | El día de la cotización (Ref-M C5) |
| PEN-20 | El número de cotización y de póliza, ¿se asigna al guardar o al emitir? ¿De qué fecha sale el año? | COT-07, POL-07 | Respondido | El número COT se asigna al guardar y el POL al emitir; AAAA = año de creación / de emisión (Ref-R #29; Ref-M Q7, E9) |
| PEN-29 | ¿Una cotización nace "Calculada" al guardarse y pasa a "Emitida" cuando se emite su póliza? | Estados | Respondido | Calculada al guardar; Emitida al emitir la póliza (Ref-M §8.1) |

## D. Pantallas y mensajes

| ID | Pregunta | Bloquea | Estado | Respuesta |
|---|---|---|---|---|
| PEN-21 | ¿Qué texto ve el usuario en cada caso? Falta: menor de 18, DNI o CUIT inválido, patente inválida, año fuera de rango, vehículo sin valor cargado, suma fuera de rango, cotización vencida al intentar emitir, fecha de inicio inválida y cotización que ya tiene póliza. | Mensajes (sección 7) | Respondido | Ref-M §9. "Año fuera de rango" no tiene mensaje: la lista solo ofrece años válidos |
| PEN-22 | ¿Cómo entra el productor al sistema? | Recorrido 3.4 | Respondido | Email y contraseña (Ref-M §5.1) |
| PEN-23 | ¿El cliente se busca por DNI o CUIT en el mismo campo? | Recorrido 3.1 | Respondido | Tipo de documento (DNI o CUIT) y número (Ref-M §5.2) |
| PEN-24 | ¿Cómo se listan y buscan las cotizaciones y pólizas? ¿Qué datos muestra el detalle de cada una? ¿En qué orden van los campos de cada pantalla? | Recorrido 3.1, 3.2, 3.3 | Respondido | Ref-M §5.3 a §5.5 (detalle de cotización, de póliza y "Mis cotizaciones"). Listado de pólizas: ver PEN-33 |
| PEN-25 | La marca depende del año elegido, pero el catálogo se definió igual para todos los años. ¿Cambian las marcas disponibles según el año? | VEH-05, DAT-02 | Respondido | Sí: cada modelo tiene "disponible desde" y el catálogo se filtra por año (Ref-R §4.4; Ref-M V4) |

## E. Confirmaciones y glosario

| ID | Pregunta | Bloquea | Estado | Respuesta |
|---|---|---|---|---|
| PEN-27 | El email dice "emitir la póliza ahí mismo"; el Q&A dice que se emite desde el detalle de la cotización guardada. Se tomó el segundo. ¿Es correcto? | POL-01, recorrido 3.2 | Respondido | Desde el detalle de la cotización (Ref-R #28; Ref-M §5.3) |
| PEN-30 | ¿Qué significa la sigla "RC" del plan? | Glosario | Respondido | RC = Responsabilidad civil (Ref-R §3.2) |

## F. Surgidos al escribir la SPEC

| ID | Pregunta | Bloquea | Estado | Respuesta |
|---|---|---|---|---|
| PEN-31 | Los importes de la suma (sugerida, mínima, máxima) se redondean "a miles de pesos": ¿hacia dónde se redondea (por ejemplo, 10.500 → ?)? ¿El mínimo y el máximo se calculan sobre el sugerido ya redondeado o sin redondear? ¿Los impuestos se calculan sobre la prima ya redondeada a 2 decimales? | SPEC 6.2, 6.3 (D-14) | Abierto | |
| PEN-32 | La regla dice "18 años o más", pero el mensaje dice "El cliente debe ser mayor de 18 años". ¿Quien cumple 18 el día de la cotización puede cotizar? | C5, mensaje §9 | Abierto | |
| PEN-33 | El alcance incluye "consulta de pólizas", pero el recorrido solo llega a la póliza desde el detalle de la cotización. ¿Hace falta un listado de pólizas? | Recorrido, API | Abierto | |
| PEN-34 | ¿Cuánto dura la sesión del productor y qué pasa cuando se vence? ¿Se bloquea el usuario tras intentos fallidos? | SPEC 9 | Abierto | |
| PEN-35 | ¿"Mis cotizaciones" se pagina? ¿Cuántas cotizaciones se espera por productor? | SPEC 4.1 | Abierto | |
| PEN-36 | ¿Qué versiones de Java, Spring Boot, Angular y PostgreSQL pidió Sistemas? | SPEC 1 | Abierto | |

---

## Vista por documento

| Para poder... | Hay que cerrar |
|---|---|
| Cerrar el manual funcional | Bajar a nuestro manual las 26 respuestas de la referencia; y definir PEN-14, 15, 17, 32, 33 |
| Cerrar la SPEC | PEN-14, 15, 17, 31, 32, 33, 34, 35, 36 |
| Poder ordenar las historias | PEN-01 |

**Para pasar a historias y código:** cero abiertas, manual y SPEC aprobados por el negocio.
