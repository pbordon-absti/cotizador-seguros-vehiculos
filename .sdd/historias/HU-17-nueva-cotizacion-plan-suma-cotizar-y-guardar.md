# HU-17 — Nueva cotización: plan, suma, cotizar y guardar

**Reglas del manual que cubre:** S3, S5, P1, Q1, Manual 5.2, 7.1
**Tipo:** Frontend
**Estado:** implementada (etapa 8)
**Ejemplo / referencia de prueba:** CA-FE-13 (B1: prima $ 46.332,00; total $ 56.061,72)

## Objetivo
Construir el Bloque 3 y los botones: elegir el plan y la suma asegurada dentro del rango, **Cotizar** para ver el desglose y **Guardar cotización** para registrarla.

## Sistema involucrado
- Angular 20: `features/cotizaciones/nueva` (`frontend.md` 1)
- `GET /catalogo/planes` (HU-03), `GET /valuacion` (HU-04), `POST /cotizaciones/calcular` (HU-05), `POST /cotizaciones` (HU-06)

## Mapeo de datos (origen -> destino)
- Plan elegido -> `plan` (el selector comparativo es de HU-21)
- `valuacion.minima`, `maxima` -> límites mostrados; `valuacion.sugerida` -> valor inicial de la suma
- Suma -> `sumaAsegurada`
- Respuesta de `calcular` (`desglose`, `primaMensual`, `impuestos`, `totalMensual`) -> pantalla de resultado, sin recalcular nada
- Respuesta de `guardar` (`id`, `numero`) -> navegación al detalle y mensaje

## Parámetros
- Plan (uno solo, obligatorio)
- Suma asegurada (obligatoria, dentro del rango)

## Respuestas posibles
- Cotizar: 200 muestra el desglose
- Guardar: 201 va a `/cotizaciones/:id` con "Cotización [número] guardada"
- 422 `SUMA_FUERA_DE_RANGO` y demás errores: se muestra el mensaje de la API tal cual

## Consideraciones
- **Cotizar** se habilita con todo completo y válido; **Guardar cotización** aparece solo después de cotizar y mientras nada cambie.
- Cualquier cambio posterior borra el resultado y el botón Guardar (Q1).
- **El frontend nunca calcula el precio** (Manual 7.1): solo muestra lo que devuelve la API.
- Importes en pesos argentinos, con punto de miles y coma decimal.

## Criterios de aceptación
- **Suma y rango:** CA-FE-10, CA-FE-11
- **Botones y resultado:** CA-FE-12, CA-FE-13, CA-FE-14, CA-FE-15, CA-FE-16
- Los textos que muestra la pantalla son los del manual (sección 9), sin reescribirlos.
- Los criterios listados están definidos con datos y fechas fijos en `../spec/criterios-de-aceptacion.md`; cada uno es un test automático y esta historia se da por hecha cuando pasan todos.
