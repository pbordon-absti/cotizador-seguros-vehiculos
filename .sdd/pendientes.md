# Pendientes — Cotizador de seguros de vehículos

Lista única de preguntas. Es la **fuente de verdad**: los demás documentos solo las referencian por código (PEN-xx).

**Resumen (07/12/2026):** 1 abierta · 43 cerradas (44 en total). PEN-37 a PEN-40 se cerraron al descartar Allianz (DEC-039). 27 se cerraron con el material de referencia adoptado; 9 con decisiones del equipo **a confirmar con el cliente** (marcadas ◆).

## Cómo se usa

| Estado | Significa |
|---|---|
| Abierto | Sin respuesta |
| Respondido | Hay respuesta, falta bajarla a los documentos |
| Cerrado | Ya está en el relevamiento y en el manual |

Una pregunta nueva se agrega al final con el siguiente código libre (PEN-37 en adelante). Los códigos no se reutilizan ni se renumeran. Cuando se responde: anotar la respuesta, registrarla primero en el relevamiento, bajarla al manual y a la SPEC, y pasar a *Cerrado*.

**Historia de este cierre:** el 30/11/2026 se adoptó el relevamiento y el manual de referencia (`fuentes/referencia/`) como documentos base. Nuestros borradores anteriores y la lista original de 30 preguntas están archivados en `fuentes/borrador-propio/`.

Sin cerrar con el cliente (◆): si decide distinto, se cambia en el relevamiento 2.1, y de ahí al manual y a la SPEC.

---

| ID | Tema | Estado | Resolución (dónde está) |
|---|---|---|---|
| PEN-01 | Documento adjunto del email que no se recibió | Cerrado | Se adopta el relevamiento y manual de referencia como base (decisión del 30/11/2026). Si llega el adjunto, se contrasta y se abre un PEN nuevo por cada diferencia |
| PEN-02 | Usos por tipo de vehículo | Cerrado | Relevamiento 3.1; manual 5.2 (tabla) y V5 |
| PEN-03 | Rango de la suma asegurada | Cerrado | 80 % a 120 % del sugerido: manual S3, S5 |
| PEN-04 | Marcas, modelos, versiones y valor 0 km | Cerrado | Relevamiento 4.4 (24 modelos, 48 versiones) |
| PEN-05 | Localidades y zona | Cerrado | Relevamiento 4.3 |
| PEN-06 | Tasa de cada plan | Cerrado | Manual 7.2 |
| PEN-07 | Valores de los factores | Cerrado | Manual 7.3 a 7.6 |
| PEN-08 | Descripción de cada plan | Cerrado | Manual 5.2 (Bloque 3) |
| PEN-09 | Datos de clientes y productores | Cerrado | Relevamiento 4.1, 4.2 |
| PEN-10 | Orden de factores e impuesto | Cerrado | Manual 7.1 |
| PEN-11 | Depreciación del 5 % anual | Cerrado | Manual S2: valor 0 km × (1 − 5 % × antigüedad), piso 30 % |
| PEN-12 | Cómo se cuentan edad y antigüedad | Cerrado | Manual 7.5, 7.6 |
| PEN-13 | Qué se muestra al cotizar | Cerrado | Manual 5.3, 7.1 (desglose completo) |
| PEN-14 ◆ | Último día de la cotización | Cerrado | Relevamiento #36; manual Q3: vale hasta el final del día 15 |
| PEN-15 ◆ | Estado en el listado | Cerrado | Relevamiento #37; manual 5.5: el listado muestra el estado real |
| PEN-16 | Cuándo vence una póliza | Cerrado | Manual 8.2 |
| PEN-17 ◆ | Fin de póliza que empieza un 29/02 | Cerrado | Relevamiento #38; manual E5: 28/02 si el año siguiente no es bisiesto (valida bisiesto) |
| PEN-18 | Elección de la fecha de inicio | Cerrado | Manual 5.3, E4 |
| PEN-19 | Edad a la fecha de cotizar | Cerrado | Manual C5, 7.6 |
| PEN-20 | Número y año de cotización y póliza | Cerrado | Manual Q7, E9 |
| PEN-21 | Mensajes al usuario | Cerrado | Manual 9. El año fuera de rango no tiene mensaje: la lista solo ofrece años válidos |
| PEN-22 | Cómo entra el productor | Cerrado | Manual 5.1 |
| PEN-23 | Búsqueda del cliente | Cerrado | Manual 5.2 (Bloque 1) |
| PEN-24 | Listados y detalles | Cerrado | Manual 5.3 a 5.5 |
| PEN-25 | Marcas según el año | Cerrado | Relevamiento 4.4; manual V4 |
| PEN-26 | Zonas de precio | Cerrado | Relevamiento 3.3 (7 zonas) |
| PEN-27 | Emisión desde el detalle | Cerrado | Relevamiento #28; manual 5.3 |
| PEN-28 | Cuatro factores | Cerrado | Relevamiento #6 |
| PEN-29 | Estados de la cotización | Cerrado | Manual 8.1 |
| PEN-30 | Sigla RC | Cerrado | Responsabilidad civil: manual 5.2 |
| PEN-31 ◆ | Redondeo | Cerrado | Relevamiento #39; manual S4, 7.1: solo 2 decimales, sin redondeo a miles |
| PEN-32 ◆ | Cliente que cumple 18 años | Cerrado | Relevamiento #40; manual C5 |
| PEN-33 ◆ | Listado de pólizas | Cerrado | Relevamiento #41: no hay; manual 5.3 |
| PEN-34 ◆ | Sesión y bloqueo | Cerrado | Relevamiento #42; manual 5.1: 8 horas, sin bloqueo |
| PEN-35 ◆ | Paginación | Cerrado | Relevamiento #43; manual 5.5: paginado, 20 por página, máximo 100, solo cotizaciones |
| PEN-36 ◆ | Versiones de tecnología | Cerrado | Relevamiento #43; SPEC `backend.md` 1: Java 21, Spring Boot 4, Angular 20, PostgreSQL 16 |
| PEN-37 | Endpoints de Allianz como fuente de datos iniciales: el usuario decidió (07/12/2026, declara tener autorización de Allianz) usarlos **una vez** para cargar el catálogo; no se llaman en ejecución. ¿Se mantiene la estructura marca → modelo → versión (Base/Full) con ids fijos y los criterios CA-CAT/CA-DAT/CA-VAL, o la carga los reemplaza? | Cerrado | Decisión del usuario 07/12/2026 (DEC-038): se mantienen los criterios y la estructura de la SPEC; Allianz solo alimenta la semilla inicial |
| PEN-38 | Los endpoints devuelven por vehículo `codVehAllianz`, `anioModelo`, `descModeloVehiculo` y `impSumaAsegurada` (valor ya calculado por año), mientras que la SPEC calcula la suma con valor 0 km y reglas S1–S6 y define Full = Base × 1,15. ¿Cómo se mapea? (¿se usa `impSumaAsegurada` como valor de referencia o se mantiene el cálculo propio? ¿qué pasa con Base/Full?) | Cerrado | Decisión del usuario 07/12/2026 (DEC-038): rige la regla del profesor (S1–S6, Base/Full); `impSumaAsegurada` de Allianz no entra en el cálculo |
| PEN-39 | Parámetros de la carga: ¿qué años de modelo (`anioModelo`), qué `codTipoCobertura` (el ejemplo usa `055`), qué marcas y cuántos modelos? ¿La carga queda como script reproducible o como migración Flyway? | Cerrado | Descartada: se deja de usar Allianz (DEC-039) |
| PEN-40 | La semilla de Allianz traerá miles de modelos 2010–2026, pero la SPEC fija 12 marcas, 24 modelos y 48 versiones (Base/Full) con ids fijos que usan los criterios CA-CAT/CA-DAT/CA-VAL. ¿Cómo convive? (por ejemplo: la semilla completa se carga como catálogo adicional y el conjunto fijo se mantiene para los tests, o se reemplaza el conjunto fijo) | Cerrado | Descartada: se deja de usar Allianz (DEC-039) |
| PEN-41 | Scripts de `.claude/` que fallan en Windows: (a) `correr_todos_los_tests.py` y `hooks/verificar_codigo.py` usan `mvnw.cmd`, que no se resuelve con `NoDefaultCurrentDirectoryInExePath=1` (hace falta `.\mvnw.cmd`); (b) `detener_puertos.py` usa `netstat -p TCP` y no ve procesos en IPv6 como `ng serve` (`[::1]:4200`). ¿Se corrigen? | Cerrado | Se corrigen (DEC-045) |
| PEN-42 | Plantilla `API_URL` del frontend: `scripts/generar-env.mjs` busca `frontend/.env` o `frontend/.env.example`, y ninguno existe (la plantilla de la raíz no tiene `API_URL`). ¿Se crea `frontend/.env.example` o se agrega `API_URL` a la plantilla de la raíz? Además: ¿`src/environments/environment.ts` generado se versiona o se ignora? | Cerrado | `frontend/.env.example` (ya existía) y `environment.ts` versionado (DEC-045) |
| PEN-43 | ¿Qué código y qué mensaje se usan para el 404 de ruta inexistente (CA-SEG-07)? Hoy el código usa `RUTA_NO_ENCONTRADA` / "Recurso no encontrado" (DEC-049 a). Además falta definir si los errores no previstos (500, 415) también usan el formato `{codigo, mensaje, campo}` | Cerrado | `RUTA_NO_ENCONTRADA` / "Recurso no encontrado" aprobado (DEC-050). Lo del formato para 500/415 pasa a PEN-47 |
| PEN-44 | Una ruta inexistente sin token, ¿responde 401 (hoy) o 404? Un verbo no previsto (405), ¿se convierte en 404 (hoy) o responde 405? Si se acepta lo actual, aclararlo en CA-SEG-07 y `api.md` (DEC-049 b, c) | Cerrado | Se acepta: 401 sin token, 404 con token, 405 como 404 (DEC-050) |
| PEN-45 | `/actuator/health` devuelve `{"status":"UP","groups":["liveness","readiness"]}` y CA-SEG-04 dice `{"status":"UP"}`. ¿Se ajusta el criterio para tolerar `groups` o se quitan los grupos de la respuesta? (DEC-049 d) | Cerrado | Solo `{"status":"UP"}`: se quitan los grupos (DEC-050) |
| PEN-46 | Texto que muestra el login cuando no hay respuesta del servidor: hoy "No se pudo conectar con el servidor", que no está en el manual sección 9. ¿Se aprueba ese texto u otro? (DEC-049 e) | Cerrado | Se aprueba un texto más elaborado (DEC-050) |
| PEN-47 | Errores no previstos (500, 415 por Content-Type, parámetros mal formados): hoy salen con el formato por defecto de Spring, no con `{codigo, mensaje, campo}`. ¿Se agrega un manejador general con un código y mensaje genéricos? (observación de `revisor-spec`, etapa 3) | Abierto | — |
| PEN-48 | La lista de años del Bloque 2 usa 2010 fijo en el frontend (CA-FE-06 y `frontend.md` 1 lo permiten), pero el backend lo lee de `parametro.ANIO_MINIMO` (D-21), así que el valor está duplicado. ¿Se acepta la duplicación o se expone el mínimo por API? (observación de `revisor-spec`, etapa 5; cambiarlo toca la SPEC) | Abierto | — |
| PEN-49 | `api.md` no fija el texto del 400 de CA-VAL-10 (modelo no disponible ese año). Se usó "El modelo no estaba disponible en ese año" (DEC-055). ¿Se acepta o se fija otro en la SPEC? (etapa 6) | Abierto | — |
| PEN-50 | La fixture F-4 de `criterios-de-aceptacion.md` ("versión 9001 del modelo 3, con `valor_0km` nulo") es imposible con el esquema: el modelo 3 ya tiene Base y Full y `version.nombre` solo admite esos dos valores con `UNIQUE (modelo_id, nombre)`. El test usa un modelo temporal (DEC-056). ¿Se corrige F-4 en la SPEC (por ejemplo "una versión sin valor 0 km en un modelo de prueba")? Afecta también a CA-VAL-29 (etapa 7) | Abierto | — |
| PEN-51 | `CA-VAL-17` dice "versión 11, `anioFabricacion` 2010" sobre B1, pero con la suma de B1 (10.800.000) la API responde 422 `SUMA_FUERA_DE_RANGO` (rango 5.280.000 a 7.920.000). El test usa la suma sugerida 6.600.000 (DEC-058). ¿Se aclara en la SPEC que la suma se ajusta a la sugerida, como en CA-PRE-13? | Abierto | — |
| PEN-52 | `api.md` 3 dice que `campo` es el nombre del campo del pedido, pero no fija el de `DOCUMENTO_INVALIDO` en `calcular`/`guardar` (en `GET /clientes` es "numero"). Se usa "numeroDocumento" (DEC-059). ¿Se deja así y se escribe en la SPEC? | Abierto | — |
| PEN-53 | `CalculoService` redondea `sumaAsegurada` a 2 decimales antes de validar el rango y de calcular (una suma como 8639999.995 pasaría el mínimo). La SPEC no dice qué hacer con sumas de más de 2 decimales. ¿Se rechazan (400 `PARAMETRO_INVALIDO`) o se aceptan y se calcula con el valor sin redondear? | Respondido | Se rechazan (usuario, 08/12/2026): 400 `PARAMETRO_INVALIDO`, `campo` "sumaAsegurada" (DEC-060). Falta bajarlo a `api.md` y a un criterio CA-VAL (la SPEC la cambia el usuario) |
| PEN-54 | El `factorEdad` de la empresa (1,00, Manual 7.6) está fijo en `CalculoService`, no en una tabla ni en `parametro`. ¿Se acepta como regla fija o pasa a `parametro`? | Abierto | — |
| PEN-55 | Logs: se bajaron a INFO los loggers de Spring web/security (DEC-061). ¿Se acepta el riesgo residual de Tomcat/Coyote a TRACE (la query con el documento), o se pide `org.apache.coyote=INFO` y un test con servidor real (`RANDOM_PORT`)? | Abierto | — |
| PEN-56 | Mis cotizaciones: (estado y vehículo en español: resuelto por el usuario, DEC-069). Queda abierto: ¿qué tamaños de página se ofrecen (hoy 20, 50, 100)? (DEC-064) | Abierto | — |
| PEN-57 | `api.md` y los criterios no reflejan aún DEC-060 (máx. 2 decimales de `sumaAsegurada`); CA-VAL-17 (versión 11, año 2010) solo entra en rango con una suma menor a 10.800.000: el test usa 6.600.000 y la SPEC dice solo "200". ¿Se ajusta la SPEC? | Abierto | — |
| PEN-58 | CA-EMI-17 contradice E4: con reloj 2026-11-19 y `fechaInicio` 2026-12-31 (hoy + 42 días) la emisión debe dar 422, pero el criterio espera 201 y `fechaFin` 2027-12-31. ¿Se corrige el dato en la SPEC (reloj 2026-12-04, o `fechaInicio` 2026-12-19)? Hoy el test usa el reloj 2026-12-04 (DEC-067) | Cerrado | El usuario eligió reloj 2026-12-04; el criterio ya está corregido (DEC-067) |
| PEN-59 | (Diferido por DEC-071, se usa `ng-aquila`) Brand Kit (`@allianz/ngx-brand-kit`, tema A1, DEC-070): falta la URL del registry Allianz Nexus (la token la carga el usuario fuera del repo) y confirmar que soporta Angular 20 (peer dependencies) | Abierto | — |
| PEN-60 | Mis cotizaciones sin datos: ¿se agrega un mensaje de lista vacía (por ejemplo "Todavía no tenés cotizaciones") y se oculta o corrige el paginador "Página 1 de 0"? Hay que escribirlo antes en la SPEC y los criterios | Resuelto: mensaje "Todavía no tenés cotizaciones" y sin paginador (relevamiento #45, CA-FE-28) | — |
| PEN-61 | Planes comparativos y PDF (DEC-078): aprobar la matriz de coberturas, el contenido de los PDF y el reparto en etapas 10 y 11 | Resuelto (08/12/2026: aprobado; DEC-079 deja las decisiones técnicas como propuesta) | — |
| PEN-62 | `modelo-de-datos.md` línea 98 lista solo las migraciones V1 a V3, pero la línea 24 ya cita `V4__coberturas.sql` (creada en la etapa 10). ¿Se agrega V4 a esa lista? (la SPEC la cambia el usuario) | Resuelto (08/12/2026: el usuario pidió agregar V4; DEC-081) | — |
| PEN-63 | D-27 pide que el PDF sea `readOnly` y con el vencimiento aplicado, pero el detalle persiste el pase a `EXPIRED` y `readOnly` lo impide (CA-PDF-03). Se implementó con `@Transactional` común (DEC-082). ¿Se corrige D-27 ("sin cambios propios; hereda el vencimiento del detalle") o el PDF calcula el estado vencido sin persistirlo? | Resuelto (08/12/2026: D-27 hereda el vencimiento del detalle; DEC-083) | — |

---

## Condición para pasar a historias y código

Cero abiertas ✔ · Manual y SPEC aprobados por el negocio ☐ · Decisiones ◆ confirmadas por el cliente ☐
