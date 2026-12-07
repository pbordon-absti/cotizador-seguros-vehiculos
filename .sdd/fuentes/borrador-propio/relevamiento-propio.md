# Relevamiento — Cotizador de seguros de vehículos

**Cliente:** Seguros Argentinos S.A. (Área Comercial)
**Fecha:** 24/11/2026
**Estado:** borrador. Hay preguntas sin responder (ver `../pendientes.md`). El manual funcional existe como borrador 0.1, con esos puntos marcados como pendientes.

Este documento cuenta **qué se decidió**, en palabras del negocio. No explica cómo se construye. Cada punto indica de dónde sale: **(Email)** o el código de la pregunta del documento de preguntas y respuestas, por ejemplo **(C3)**. Lo que nadie definió no se completó: está en la sección 6.

---

## 1. Qué se quiere lograr

Que los productores puedan **cotizar un seguro de vehículo** a sus clientes y, si el cliente acepta, **emitir la póliza** (Email).

## 2. Qué entra y qué no

**Entra:**
- Cotizar autos, motos, camionetas y camiones, todo en un único cotizador. Las opciones cambian según el tipo de vehículo (Email, A1).
- Guardar la cotización y emitir la póliza (D1).
- Consultar cotizaciones y pólizas ya creadas (A3).

**No entra:**
- Pagos (A3). Se considera que el pago ya está resuelto (Q6).
- Generar PDF (A3).
- Envío de emails (A3).
- Anular pólizas (A3). De las pólizas solo se puede **crear y consultar**.
- Dar de alta usuarios o clientes: ya vienen cargados en el sistema (A2, A5).

El foco del proyecto es el cotizador (A2).

## 3. Quién lo usa

- **Un solo tipo de usuario: el productor** (A4).
- Cada productor ve **solo sus cotizaciones y sus pólizas** (A6).
- Cada cotización queda registrada con el productor que la hizo (Email).
- **Nadie tiene que aprobar** una cotización para que se convierta en póliza (A7, Email).

## 4. Qué se decidió, por tema

### 4.1 Cliente
- Puede ser **persona** (se identifica con DNI) o **empresa** (se identifica con CUIT) (Email, C1).
- La persona debe tener **al menos 18 años** (C2).
- Se controla que el documento esté bien escrito: el DNI tiene 7 u 8 números; el CUIT tiene 11 números y debe ser un CUIT válido (C3).
- Si el cliente ya existe en el sistema, sus datos aparecen solos y **no se pueden modificar** (C4).
- Si el cliente no existe, aparece el mensaje **"Cliente no encontrado"** y no se puede seguir (C5).
- La persona que conduce el vehículo es el propio cliente. Si el cliente es una empresa, el valor por edad es 1,00, es decir, la edad no cambia el precio (C6).
- La **zona** de la tarifa depende de la **localidad del domicilio del cliente** (C7).

### 4.2 Vehículo
- Se cotiza **un solo vehículo por cotización** (V5).
- Datos que se piden: año, marca, modelo, versión, patente y para qué se usa (particular, comercial, taxi, carga, etc.) (Email).
- **Año:** desde 2010 hasta el año actual. Se toma el año de fabricación. No se aceptan vehículos anteriores a 2010 (Email, V1).
- **Marca, modelo y versión** se eligen de a uno y cada lista depende de la anterior: la marca depende del tipo de vehículo y del año; el modelo, de la marca; la versión, del modelo (V2).
- **Uso:** la pantalla muestra solo los usos que corresponden al tipo de vehículo elegido (V3).
- **Patente:** es obligatoria y tiene formato tres letras y tres números, por ejemplo ABC123 (V4).

### 4.3 Suma asegurada
- El sistema **propone** la suma asegurada según el vehículo, y el productor puede **cambiarla dentro de un mínimo y un máximo** (V6, Email).
- La propuesta parte del valor del vehículo 0 km. Ese valor **baja 5 % por cada año de antigüedad, sin bajar nunca del 30 %** del valor 0 km (V7).
- Si el vehículo no tiene valor cargado en el sistema, **no se puede continuar** (V8).

### 4.4 Plan y precio
- El cliente elige **un solo plan**; no se comparan alternativas (P1).
- Los planes son **tres: RC, Terceros completo y Todo riesgo**. Cada uno se muestra con una descripción corta de lo que cubre (P2).
- No hay franquicia ni adicionales (P3).
- El precio se calcula así: **suma asegurada × tasa mensual del plan** = prima base (P4). Estas reglas son ficticias, armadas para el ejercicio.
- Sobre ese precio influyen **cuatro cosas**: la zona donde vive el cliente, el uso del vehículo, la antigüedad del vehículo y la edad del conductor (P5).
- La edad y la antigüedad se cuentan **a la fecha de la cotización** (P6).
- Hay **un único impuesto: 21 %** (ficticio) (P7).
- El precio es **mensual** (P8) y se redondea a **2 decimales** (P9).

### 4.5 Cotización
- Estados posibles: **Calculada, Emitida y Vencida**. No existe el borrador (Q1).
- La cotización **vale 15 días corridos desde que se guarda** (Q2).
- Una cotización **vencida no se puede emitir** (Email). Pasa a "Vencida" cuando alguien la consulta después de su fecha de vencimiento (Q3).
- Una cotización guardada **no se modifica**. Si algo cambia, se hace una nueva (Q4).
- Su número tiene la forma **COT-AAAA-NNNNNN** (año y número de orden). La numeración **vuelve a empezar en 1 cada año** (Q5).

### 4.6 Póliza
- Se emite a partir de una cotización, **una sola póliza como máximo por cotización** (Q10).
- Queda **Activa** (Q6).
- Estados posibles: **Activa y Vencida** (Q7).
- Dura **1 año, del 20 al 20**. Ejemplo: del 20/11/2026 al 20/11/2027 (Q8).
- La fecha de inicio puede ser **desde hoy hasta 30 días hacia adelante**, nunca una fecha pasada (Q9).
- Su número tiene la forma **POL-AAAA-NNNNNN** y también vuelve a 1 cada año (Q5).

### 4.7 Pantallas
Son tres acciones separadas (D1):
- **Cotizar:** calcula el precio, pero **no guarda** nada.
- **Guardar cotización:** registra la cotización.
- **Emitir póliza:** se hace desde el **detalle de la cotización guardada**.

### 4.8 Datos con los que arranca el sistema
Todos ficticios (D2, D3):
- 2 productores y 6 clientes.
- Catálogo de vehículos con su valor y los planes.
- Catálogo de **3 marcas × 2 modelos × 2 versiones por cada tipo de vehículo** (48 versiones en total) (V9).
- Lista de **10 localidades** que cubre las distintas zonas de precio, por ejemplo CABA frente al interior (D3, Email).

## 5. Lo técnico que ya pidió el cliente

Esto **no forma parte del manual funcional**; se usará más adelante, cuando se arme la especificación técnica (SPEC):
- Frontend en Angular.
- Backend en Java con Spring Boot.
- Base de datos PostgreSQL.

Lo pidió el área de Sistemas del cliente (Email).

---

## 6. Preguntas pendientes

Las preguntas sin responder (PEN-01 a PEN-30) están en **`../pendientes.md`**, que es la lista única. Nada de eso se completó por suposición.

Las más importantes: falta el documento adjunto del email (PEN-01); faltan tasas, factores y catálogo (PEN-04, 06, 07); no está definido cómo se combinan los factores ni cómo baja el valor del vehículo (PEN-10, 11); y solo se conoce un mensaje al usuario (PEN-21).

---

## 7. ¿Se puede pasar al manual funcional?

| Condición | Estado |
|---|---|
| Lo revisó y aprobó alguien del negocio | Pendiente |
| No quedan preguntas abiertas ni supuestos | **No**: hay 30 abiertas (ver `../pendientes.md`) |
| Lo que queda fuera de alcance está escrito | Sí (sección 2) |
| El texto no tiene tecnología | Sí (lo técnico está aparte, en la sección 5) |

**Fuentes:** `email del cliente.txt` y `Preguntas y respuestas - Cotizador.pdf` (v2, 24/11/2026).
