# Frontend — Cotizador de seguros de vehículos

Parte de la SPEC (índice en `README.md`). Angular 20. Pantallas, rutas y comportamiento. Todo viene del manual funcional, sección 5. Habla con el backend **solo** según `api.md`.

---

## 1. Pantallas y rutas

Rutas **[D-19]** (todas salvo `/login` exigen sesión):

| Ruta | Pantalla | Manual |
|---|---|---|
| `/login` | Ingreso | 5.1 |
| `/cotizaciones` | Mis cotizaciones (por defecto al ingresar) | 5.5 |
| `/cotizaciones/nueva` | Formulario de tres bloques | 5.2 |
| `/cotizaciones/:id` | Detalle; botón Emitir póliza | 5.3 |
| `/polizas/:id` | Detalle de póliza | 5.4 |

**Estructura:** `core/` (auth, interceptor HTTP, guard), `shared/` (formato de importes y fechas), `features/{login,cotizaciones,polizas}/`. Un servicio por recurso de la API.

**Comportamiento obligatorio** (Manual 5.2):
- **Bloque 1:** tipo de documento + número → `GET /clientes`. Si no existe: "Cliente no encontrado" y bloques 2 y 3 **deshabilitados**. Datos del cliente en solo lectura.
- **Bloque 2:** orden tipo → año → marca → modelo → versión → uso → patente. **Cambiar un campo vacía todos los que dependen de él.** Años de 2010 al año actual. Usos limitados al tipo. Cada lista sale de `/catalogo/*`.
- **Bloque 3 (UX6, DEC-087):** primero se pide la **suma asegurada** (al elegir la versión, `GET /valuacion` carga mínimo, máximo y la suma sugerida; la suma solo se acepta dentro del rango, validación en pantalla que el servidor repite) y debajo está **Cotizar**. Debajo, la tabla comparativa de planes (HU-21): una columna por plan (radio, nombre, total mensual con prima e impuestos debajo) y una fila por cobertura con ✓ o ✗ (`GET /catalogo/planes`). **Antes de pulsar Cotizar la tabla muestra solo las coberturas, sin precios, y los radios están deshabilitados.** Se elige un solo plan.
- **Cotizar** (habilitado con cliente, vehículo y suma completos y válidos; no exige plan) → `POST /cotizaciones/comparar`: aparecen los precios de cada plan y se habilita elegir plan. **Al elegir un plan** → `POST /cotizaciones/calcular` con ese plan y se muestra el desglose y Guardar cotización. **Cualquier cambio de cliente, vehículo o suma borra precios y resultado** (hay que pulsar Cotizar otra vez); cambiar de plan solo recalcula.
- **Guardar cotización** solo visible tras cotizar y mientras nada cambie → `POST /cotizaciones` → va al detalle con "Cotización [número] guardada".
- **Mis cotizaciones:** tabla con paginador (20 por página; el usuario puede cambiar el tamaño hasta 100); orden más reciente primero; al cambiar de página se vuelve a pedir `GET /cotizaciones?page=&size=`.
- **Descargar PDF** (HU-23): botón siempre disponible en el detalle de cotización y en el de póliza; pide `GET /cotizaciones/{id}/pdf` o `GET /polizas/{id}/pdf` con el token y guarda el archivo con el nombre del servidor. Un error se muestra tal cual.
- **Detalle:** Emitir póliza habilitado solo con `CALCULATED`; abre diálogo con fecha de inicio (por defecto hoy; mínimo hoy, máximo hoy + 30) → emite → va al detalle de póliza con "Póliza [número] emitida correctamente". Deshabilitar el botón mientras el pedido está en curso (defensa extra de E2).
- **Orden de carga (UX4, DEC-086):** en el Bloque 2 cada campo queda deshabilitado hasta completar el anterior (tipo → año → marca → modelo → versión → uso → patente). El Bloque 3 (elección de plan, suma y Cotizar) queda deshabilitado hasta completar el vehículo; la tabla de coberturas se ve desde el principio, en solo lectura.
- **Listas desplegables (UX7, DEC-087):** todas son el componente de lista de Aquila (`nx-dropdown`), no el `select` nativo.
- **Suma asegurada (UX1, DEC-086):** se muestra y se edita con símbolo y separador de miles ("$ 10.800.000"); el valor validado y enviado es el número.
- **Descarga de PDF (UX2, DEC-086):** el archivo se guarda con el nombre del encabezado `Content-Disposition` del servidor (el backend lo expone por CORS).
- **Fecha de inicio de la póliza (UX3, DEC-086):** una fecha anterior a hoy, posterior a hoy + 30 o inválida (también escrita a mano) deshabilita Confirmar y muestra "La fecha de inicio debe estar entre hoy y los próximos 30 días"; no se envía el pedido. El servidor repite la validación (E4).
- **Volver (UX5, DEC-086):** los detalles de cotización y de póliza y la pantalla Nueva cotización muestran un enlace "Volver a Mis cotizaciones".
- **Cerrar sesión (UX8, DEC-090, HU-24):** la cabecera común muestra el botón "Cerrar sesión" solo con sesión iniciada. Al pulsarlo pide `POST /api/auth/logout` con el token (revoca el token en el servidor, DEC-091); al responder, o si falla o no hay respuesta, se borra la sesión del navegador (`sessionStorage`) y se navega a `/login`.
- **Importes (DEC-086):** en los resúmenes de importes (resultado, detalles y PDF) el Total mensual (el premio) va a la derecha de Prima mensual e Impuestos.
- Los mensajes de error se muestran **tal como llegan** de la API. Si no hay respuesta del servidor o la respuesta no trae mensaje, se muestra el texto del Manual 9: "No pudimos comunicarnos con el servidor. Verificá tu conexión e intentá nuevamente en unos instantes." (DEC-051).
- **Nunca se calcula en el frontend** (Manual 7.1); solo se formatea. Moneda: ARS con punto de miles y coma decimal.

## 2. Dependencias entre campos del Bloque 2 **[D-24]**

Salen de las reglas V4 y V5 del manual (las marcas dependen del tipo y del año; los modelos, del tipo, el año y la marca; las versiones, del modelo; el uso, del tipo). Al cambiar un campo se vacían **solo** los que dependen de él:

| Al cambiar | Se vacían | No se tocan |
|---|---|---|
| Tipo de vehículo | marca, modelo, versión, uso, suma | año, patente |
| Año de fabricación | marca, modelo, versión, suma | tipo, uso, patente |
| Marca | modelo, versión, suma | tipo, año, uso, patente |
| Modelo | versión, suma | tipo, año, marca, uso, patente |
| Versión | (se recarga la suma sugerida y el rango) | todo lo demás |
| Uso, patente, plan, suma | nada de este bloque | — |

**Cualquier** cambio, en cualquier bloque, borra el resultado de la cotización (Manual 5.2).

## 3. Criterios de aceptación

Los casos con datos exactos de cada pantalla están en `criterios-de-aceptacion.md`, sección 11 (CA-FE).
