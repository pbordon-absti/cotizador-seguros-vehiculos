# Historias de usuario

**Versión:** 1.0 — 30/11/2026 · **borrador** (sin validar). Formato ticket: objetivo, sistema involucrado, mapeo de datos, parámetros, respuestas posibles, consideraciones y criterios de aceptación (plantilla: `../marco/plantillas/03-historia.md`).

Cada historia apunta a las **reglas del manual** que cubre y a sus **criterios de aceptación**, que viven en `../spec/criterios-de-aceptacion.md` (fuente única: no se copian acá). Una historia está hecha cuando pasan todos sus criterios.

**Orden y etapas:** las historias llevan un número de identificación, **no un orden de entrega**. El orden y el agrupamiento en etapas lo define el cliente y no se decide por criterio propio; si llega el documento de etapas que menciona el email, se asigna ahí. El orden de construcción técnica sugerido está en la skill `cotizador-spec`. Desde el 07/12/2026 hay una propuesta de etapas en `../spec/etapas.md` (DEC-034), pendiente de validación.

**Preguntas abiertas:** ninguna. P-1 (HU-13) se resolvió: el token va en `sessionStorage` (DEC-048).

## Historias

| HU | Título | Tipo | Reglas del manual | Estado |
|---|---|---|---|---|
| [HU-01](HU-01-ingresar-al-sistema.md) | Ingresar al sistema | Backend | Manual 5.1, 9 | implementada (etapa 3) |
| [HU-02](HU-02-buscar-un-cliente-por-documento.md) | Buscar un cliente por documento | Backend | C1, C2, C3, C4, C6, C7 | implementada (etapa 4) |
| [HU-03](HU-03-consultar-el-catalogo-de-vehiculos-y-planes.md) | Consultar el catálogo de vehículos y planes | Backend | V1, V3, V4, V5, P2, P3 | implementada (etapa 5) |
| [HU-04](HU-04-obtener-la-valuacion-de-un-vehiculo.md) | Obtener la valuación de un vehículo | Backend | S1, S2, S3, S4, S6, V2 | borrador |
| [HU-05](HU-05-calcular-el-precio-de-una-cotizacion.md) | Calcular el precio de una cotización | Backend | C1, C5, V1, V2, V3, V4, V5, V6, V7, S5, P1, P3, Manual 7 | borrador |
| [HU-06](HU-06-guardar-una-cotizacion.md) | Guardar una cotización | Backend | Q1, Q2, Q4, Q6, Q7 | borrador |
| [HU-07](HU-07-consultar-el-detalle-de-una-cotizacion.md) | Consultar el detalle de una cotización | Backend | Q3, Q5, V7, Manual 5.3, 8.1 | borrador |
| [HU-08](HU-08-listar-mis-cotizaciones.md) | Listar mis cotizaciones | Backend | Q5, Manual 5.5, 8.1 | borrador |
| [HU-09](HU-09-emitir-una-poliza.md) | Emitir una póliza | Backend | E1, E2, E3, E4, E5, E6, E7, E8, E9, E10, Q5 | borrador |
| [HU-10](HU-10-consultar-el-detalle-de-una-poliza.md) | Consultar el detalle de una póliza | Backend | E6, E10, Manual 5.4, 8.2 | borrador |
| [HU-11](HU-11-cargar-los-datos-iniciales.md) | Cargar los datos iniciales | Backend | Manual 4, C7, V4, V5 | implementada (etapa 2) |
| [HU-12](HU-12-proteger-los-accesos-y-los-datos.md) | Proteger los accesos y los datos | Backend | Q5, E10, C6, Manual 9 | parcial (etapa 3) |
| [HU-13](HU-13-pantalla-de-ingreso.md) | Pantalla de ingreso | Frontend | Manual 5.1, 9 | implementada (etapa 3) |
| [HU-14](HU-14-pantalla-mis-cotizaciones.md) | Pantalla Mis cotizaciones | Frontend | Manual 5.5 | borrador |
| [HU-15](HU-15-nueva-cotizacion-bloque-cliente.md) | Nueva cotización: bloque Cliente | Frontend | C1, C2, C6, Manual 5.2 | implementada (etapa 4) |
| [HU-16](HU-16-nueva-cotizacion-bloque-vehiculo.md) | Nueva cotización: bloque Vehículo | Frontend | V1, V3, V4, V5, Manual 5.2 | implementada (etapa 5) |
| [HU-17](HU-17-nueva-cotizacion-plan-suma-cotizar-y-guardar.md) | Nueva cotización: plan, suma, cotizar y guardar | Frontend | S3, S5, P1, Q1, Manual 5.2, 7.1 | borrador |
| [HU-18](HU-18-detalle-de-cotizacion-y-emision-de-poliza.md) | Detalle de cotización y emisión de póliza | Frontend | E1, E2, E3, E4, Manual 5.3 | borrador |
| [HU-19](HU-19-pantalla-detalle-de-poliza.md) | Pantalla Detalle de póliza | Frontend | E6, Manual 5.4, 8.2 | borrador |
| [HU-20](HU-20-comparar-los-planes-coberturas-y-precios.md) | Comparar los planes: coberturas y precios | Backend | P2, P4, P5, P6, Manual 5.2, 6.4 | implementada (etapa 10) |
| [HU-21](HU-21-nueva-cotizacion-selector-comparativo-de-planes.md) | Nueva cotización: selector comparativo de planes | Frontend | P1, P4, P5, P6, Manual 5.2 | implementada (etapa 10) |
| [HU-22](HU-22-descargar-el-pdf-de-una-cotizacion-o-de-una-poliza.md) | Descargar el PDF de una cotización o de una póliza | Backend | PD1, PD2, PD3, PD4, Manual 5.3, 5.4, 6.7 | implementada (etapa 11) |
| [HU-23](HU-23-boton-descargar-pdf-en-los-detalles.md) | Botón Descargar PDF en los detalles | Frontend | PD1, PD3, Manual 5.3, 5.4 | implementada (etapa 11) |
| [HU-24](HU-24-boton-cerrar-sesion.md) | Cerrar sesión | Frontend y Backend | UX8, Manual 5.1 | implementada (etapa 12) |

## Cobertura: de la regla a la historia

Toda regla del manual (C, V, S, P, Q, E, PD) está cubierta por al menos una historia.

| Regla | Historias |
|---|---|
| C1 | HU-02, HU-05, HU-15 |
| C2 | HU-02, HU-15 |
| C3 | HU-02 |
| C4 | HU-02 |
| C5 | HU-05 |
| C6 | HU-02, HU-12, HU-15 |
| C7 | HU-02, HU-11 |
| V1 | HU-03, HU-05, HU-16 |
| V2 | HU-04, HU-05 |
| V3 | HU-03, HU-05, HU-16 |
| V4 | HU-03, HU-05, HU-11, HU-16 |
| V5 | HU-03, HU-05, HU-11, HU-16 |
| V6 | HU-05 |
| V7 | HU-05, HU-07 |
| S1 | HU-04 |
| S2 | HU-04 |
| S3 | HU-04, HU-17 |
| S4 | HU-04 |
| S5 | HU-05, HU-17 |
| S6 | HU-04 |
| P1 | HU-05, HU-17, HU-21 |
| P2 | HU-03, HU-20 |
| P3 | HU-03, HU-05 |
| P4 | HU-20, HU-21 |
| P5 | HU-20, HU-21 |
| P6 | HU-20, HU-21 |
| PD1 | HU-22, HU-23 |
| PD2 | HU-22 |
| PD3 | HU-22, HU-23 |
| PD4 | HU-22 |
| Q1 | HU-06, HU-17 |
| Q2 | HU-06 |
| Q3 | HU-07 |
| Q4 | HU-06 |
| Q5 | HU-07, HU-08, HU-09, HU-12 |
| Q6 | HU-06 |
| Q7 | HU-06 |
| E1 | HU-09, HU-18 |
| E2 | HU-09, HU-18 |
| E3 | HU-09, HU-18 |
| E4 | HU-09, HU-18 |
| E5 | HU-09 |
| E6 | HU-09, HU-10, HU-19 |
| E7 | HU-09 |
| E8 | HU-09 |
| E9 | HU-09 |
| E10 | HU-09, HU-10, HU-12 |

Cobertura de criterios: todos los criterios de aceptación de la SPEC pertenecen cada uno a una sola historia.
