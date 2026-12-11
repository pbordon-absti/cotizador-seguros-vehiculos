# Changelog — Cotizador de seguros de vehículos

Responde **qué cambió, cuándo y en qué archivos**. Las razones y quién decidió están en `decisiones.md` (se cita el código DEC-nnn).

Formato: más reciente arriba. Una entrada por tarea terminada. Se actualiza **siempre** junto con el cambio.

Control: toda entrada responde a una instrucción del usuario, que tiene control absoluto sobre el proyecto.

---

## 2026-12-11 — Cerrar sesión de verdad: el token se invalida en el servidor (HU-24, UX8; DEC-091)
- Pedido del usuario: que el cierre de sesión sea real y que la evidencia (captura del botón) quede adjunta en KAN-4.
- SPEC primero: relevamiento #48 (la sesión termina de verdad), manual 5.1, `api.md` (`POST /auth/logout`), `backend.md` 9, `modelo-de-datos.md` (`sesion_revocada`), `criterios-de-aceptacion.md` (CA-AUT-08 a 10, CA-FE-45 ajustado, CA-FE-47 nuevo; matriz UX8), `frontend.md`, `etapas.md` (etapa 12), HU-24 (ahora Frontend y Backend, *en construcción*) y su fila en `historias/README.md`.
- Backend: migración `V5__sesion_revocada.sql`; `SesionRevocadaRepository`, `SesionRevocadaValidator`; `AuthService` agrega `jti` al token y `logout`; `AuthController` expone `POST /api/auth/logout`; `JwtConfig` suma el validador. Tests nuevos en `AuthApiTest` (vistos fallar antes). `./mvnw test`: 235 de 235.
- Frontend: `AuthService.logout()` y `app.ts` (`cerrarSesion`); `app.spec.ts` con 4 tests de UX8. `ng test` 62 de 62 y `ng build` sin errores.
- Evidencia contra la API real en marcha: `evidencia/KAN-4-logout-api.txt` (logout 204; el mismo token después responde 401; otra sesión del mismo usuario sigue valiendo).
- Jira KAN-4: adjunta la captura del botón (`e2e-capturas/UX8-03-nueva-con-boton.png`).
- `.gitignore`: se ignora `.playwright-mcp/` (archivos temporales del MCP de Playwright).
- Verificación: `qa-e2e` aprobó en el navegador real CA-FE-44, 45 y 46 y la parte de pantalla de CA-AUT-08 (POST `/api/auth/logout` con 204; el token viejo, usado a mano, responde 401 `NO_AUTENTICADO`); capturas `e2e-capturas/UX8b-*.png`. CA-FE-47 (servidor caído) se cubre solo con test automático. `revisor-spec`: sin bloqueantes; quedan 3 puntos importantes que decide el usuario (token sin `jti` y 204 silencioso, falta de tests de la purga y del token sin `jti`, consulta a la base en cada pedido protegido).
- HU-24 pasa a *implementada (etapa 12)*. Jira KAN-4: adjuntas la captura del botón (UX8-03 y UX8b-01) y `KAN-4-logout-api.txt`. Sin commit.

## 2026-12-11 — Botón Cerrar sesión, etapa 12 `logout` (HU-24, UX8; DEC-090)
- Jira: creada **KAN-4** "Botón de cerrar sesión en el cotizador" (Historia, prioridad Highest) con el MCP de Atlassian.
- Por el flujo SDD: relevamiento #48, manual 5.1, nueva `historias/HU-24-boton-cerrar-sesion.md` (y `historias/README.md`), `spec/criterios-de-aceptacion.md` (CA-FE-44, 45, 46 y matriz UX8), `spec/frontend.md` (regla UX8) y `spec/etapas.md` (etapa 12, 24 historias).
- Código: `frontend/src/app/app.ts`, `app.html`, `app.css` (botón en la cabecera, solo con sesión; borra `sessionStorage` y va a `/login`) y `app.spec.ts` (3 tests nuevos, escritos antes y vistos fallar). `ng test` 61 de 61 y `ng build` sin errores.
- Verificación: `qa-e2e` aprobó CA-FE-44, 45 y 46 en el navegador real (capturas `e2e-capturas/UX8-*.png`); `revisor-spec` sin bloqueantes. Por su revisión: CA-FE-44 redactado solo para "sin sesión" (lo que prueba el test), se quitó la cifra "184" del índice de historias y HU-24 pasa a *implementada (etapa 12)*.
- KAN-4 pasa a Finalizado en Jira. Sin cambios en el backend; sin commit.

## 2026-12-11 — Adjunto real exportado y formato aprobado (DEC-089)
- Se bajó con el MCP (`downloadJiraIssueAttachment`) el adjunto de KAN-1: `jira/adjuntos/KAN-1/Captura de pantalla 2026-02-10 110500.png` (911223 bytes, igual al tamaño que informa Jira; PNG 1900x913). `jira/issues.json` regenerado con el adjunto.
- Formato del JSON aprobado por el usuario; DEC-089 pasa a Vigente.
- Figma: se creó el FigJam "Cotizador - flujo Jira a repo y SDD" con un diagrama del flujo Jira → MCP → skill → repo (enlace en `jira/notas-clase.md`).
- Playwright: primero frenado por Docker apagado; con Docker iniciado se levantaron los servicios y se lanzó una pasada corta de `qa-e2e` : E2E-01 y E2E-02 aprobados, capturas en `e2e-capturas/`.

## 2026-12-10 — Skill jira-exportar y primera exportación de KAN (DEC-089)
- Nueva skill `.claude/skills/jira-exportar/` (`SKILL.md` + `scripts/exportar_jira.py`). Primera corrida real contra `abs-ti-team-jogyztdx.atlassian.net`: `jira/issues.json` con 3 issues (KAN-1, KAN-2, KAN-3), sin adjuntos ni comentarios, por eso `jira/adjuntos/` queda vacía.
- Limitación conocida: la subtarea KAN-3 no trae `padre` porque la respuesta no lo incluyó; se completa con otra consulta.
- Nuevo `jira/notas-clase.md`: notas para la clase del viernes con la evidencia de las llamadas MCP, qué funcionó y qué no.
- Sin cambios de código del cotizador ni de SPEC.

## 2026-12-09 — README del proyecto con el video del cotizador (DEC-088)
- Nuevo `README.md` en la raíz: descripción, video insertado (`motor-video-voz/salida/cotizador.mp4`, 386 s, con enlace de respaldo), stack, cómo levantar y probar, estructura, mapa de `.sdd/` y metodología. Sin cambios de código ni de SPEC.
- Video incrustado: se usó una copia comprimida (720p, 7,7 MB) subida como adjunto de GitHub (`user-attachments`) desde el editor de "New issue" (sin crear el issue); el README lo enlaza en su propia línea y apunta al original 1080p del repositorio.

## 2026-12-08 — Enlace "Volver a Mis cotizaciones" como botón tipo pill (DEC-086)
- Solo presentación: el enlace `a.volver` pasa de texto subrayado con "←" a un botón tipo pill con ícono de flecha en SVG, borde fino, sombra suave y estado hover/foco (`frontend/src/styles.css`, `detalle.ts`, `poliza.ts`, `nueva.html`). Los tests de CA-FE-42 verifican ahora el texto "Volver a Mis cotizaciones" (sin la flecha). `ng test` 58 de 58; `ng build` sin errores.
- Corrección: la regla global de enlaces (`a:not([nxButton]):not(.nx-button)`) le ganaba a `a.volver` y el texto seguía azul y subrayado en reposo; se igualó la prioridad de los selectores en `styles.css`. El video `-v5` salió con ese defecto y no sirve; el `-v6` lo corrige: `motor-video-voz/salida/cotizador-en-vivo-v6.mp4` (20,8 MB, 387 s) y `.srt`, con cuadros verificados (botón pill con texto oscuro, sin subrayado).

## 2026-12-08 — Motor de video: paneles de Aquila alineados con el zoom (sin decisiones)
- `motor-video-voz/build-video.mjs`: se mantiene `body { zoom: 1.3 }` y se compensa el panel de las listas desplegables (el contenedor `.cdk-overlay-container` con zoom inverso y `.nx-dropdown__panel` con zoom y ancho ajustado), porque el panel salía desplazado. Un intento intermedio (viewport más chico con `deviceScaleFactor`) dejó un marco gris en el video y se descartó. `proyecto.cotizador.json` pasa a guardar en `salida/cotizador-en-vivo-v4.mp4`.
- Video v8 generado sin errores: `motor-video-voz/salida/cotizador-en-vivo-v4.mp4` (20,7 MB, 387 s) y `.srt`. Se verificaron cuadros del video terminado (sin marco gris, panel alineado). El `-v3` tiene el marco gris y no sirve.

## 2026-12-08 — Nuevo flujo de Cotizar y listas desplegables de Aquila (DEC-087)
- SPEC: `spec/frontend.md` (Bloque 3, Cotizar y listas desplegables) y `spec/criterios-de-aceptacion.md`: se ajustan CA-FE-12, 13, 14, 30, 31, 32, 33 y 41; se agrega CA-FE-43; reglas UX6 y UX7 en la matriz §13.
- Flujo: la suma asegurada va primero y después Cotizar; antes de Cotizar la tabla muestra solo coberturas, sin precios y con los radios deshabilitados; Cotizar pide `comparar` y habilita elegir plan; elegir plan calcula el desglose.
- Código: `nueva.ts`, `nueva.html`, `nueva.css`, `cotizaciones.ts`, `cotizaciones.html`, `styles.css` (tema del panel de Aquila) y el helper de tests `app/testing/dropdown.ts`. Todos los `select` pasan a `nx-dropdown` (`@allianz/ng-aquila` 20.7). El bloque 3 queda: suma, Cotizar, y debajo la tabla de planes; el título pasa a "3. Suma asegurada y plan". Tests ajustados en `nueva.spec.ts` y `cotizaciones.spec.ts` (se fusionaron `noPricesUntilComplete_P6` y `repricesWhenSumChanges_P6` en CA-FE-31 y 32; se eliminó `changeClearsResult`, reemplazado por CA-FE-14 y 33). `ng test` 58 de 58; `./mvnw test` 232 de 232; `ng build` sin errores (aviso: `nueva.css` 5,71 kB sobre el presupuesto de 4 kB).
- Video v6: `motor-video-voz/salida/cotizador-en-vivo-v2.mp4` (21,2 MB, 389 s) y `.srt`, con el flujo nuevo y las listas de Aquila. Se guardó con otro nombre porque `cotizador-en-vivo.mp4` (versión anterior) estaba abierto en el reproductor y ffmpeg no pudo sobrescribirlo; `proyecto.cotizador.json` ahora apunta a `-v2`.
- Motor de video: la acción `elegir` soporta `nx-dropdown` (abre el panel, mueve el cursor a la opción y hace clic); guion ajustado al flujo nuevo.

## 2026-12-08 — Cambios de comportamiento del frontend y del PDF (DEC-086)
- SPEC: `spec/frontend.md` (reglas UX1 a UX5 y total a la derecha) y `spec/criterios-de-aceptacion.md` (CA-FE-37 a 42 y matriz §13).
- Backend: `GeneradorPdf.java` (Prima e Impuestos a la izquierda y Total mensual a la derecha en el resumen); `SecurityConfig.java` expone `Content-Disposition` por CORS, con el test `exposesContentDispositionToBrowser_PD1` en `PdfApiTest` (no corresponde a ningún CA-PDF existente). La validación de la fecha de emisión (E4, CA-EMI-05 a 08) ya existía y no cambió. `./mvnw test`: 232 de 232.
- Frontend: directiva nueva `shared/pesos-input.ts` (suma con `$` y separador de miles, CA-FE-37); `descargarPdf(id, numero)` en `cotizacion.service.ts` y `poliza.service.ts` (nombre del servidor, con el número como respaldo, CA-FE-38); `fechaValida` en `detalle.ts` (CA-FE-39); orden de carga en `nueva.ts` y `nueva.html` (CA-FE-40 y 41); enlace `a.volver` en `detalle.ts`, `poliza.ts` y `nueva.html` (CA-FE-42); total a la derecha en `styles.css`. Tests nuevos y ajustados en `nueva.spec.ts`, `detalle.spec.ts` y `poliza.spec.ts`; ajustados `showsClientReadOnly_C6`, `loadsSuggestedSumAndRange_S3` y `quoteButtonNeedsAllFields`. `ng test` 57 de 57; `ng build` sin errores (aviso de presupuesto de `nueva.css`).
- Punto abierto: con el orden de carga (CA-FE-40), si se vacía la versión, uso y patente quedan deshabilitados pero conservan su valor (CA-FE-07 y 08 dicen que se conservan). Cotizar queda bloqueado igual. Si se prefiere que se vacíen, hay que cambiar CA-FE-07 y 08.
- Video v5 generado sin errores ni avisos de pasos fallidos: `motor-video-voz/salida/cotizador-en-vivo.mp4` (19,6 MB, 357 s) y `.srt`. Las placas de PDF se regeneraron con el backend nuevo (total a la derecha, fecha de hoy).
- Motor de video: acción nueva `fecha` (`build-video.mjs`, documentada en el README); el guion muestra la fecha de ayer rechazada y usa el enlace Volver.

## 2026-12-08 — PDF estéticos y guion completo del video (DEC-085)
- Backend: `documento/GeneradorPdf.java` rediseñado (cabecera y pie con "Página X de Y" en todas las páginas, estado como pill, bloques de datos, desglose con cabecera azul y filas alternadas, total mensual destacado). Sin cambios en `DocumentoService`, endpoints, headers ni datos. `./mvnw test` 231 de 231; `ng test` en verde. Muestras: `e2e-capturas/pdf-estetica/`.
- Motor de video: nueva acción `limpiar` en `motor-video-voz/build-video.mjs` (documentada en su `README.md`).
- Guion `motor-video-voz/proyecto.cotizador.json` ampliado a 11 capítulos en vivo: login inválido y válido, lista vacía, cliente inexistente, CUIT y DNI, dependencias del vehículo, tabla comparativa, suma fuera de rango, precio, guardado, PDF de la cotización, emisión con límites de fecha, póliza y su PDF, listado con paginador y enlace a la póliza; más placas de los PDF nuevos y de seguridad. Copia del guion anterior: `e2e-capturas/proyecto.cotizador.v3.bak.json`.
- Video v4 generado sin errores: `motor-video-voz/salida/cotizador-en-vivo.mp4` (18,7 MB, 341 s) y `.srt`. La base se reinició antes de grabar.
- Placas de PDF generadas con el backend nuevo (`motor-video-voz/capturas/pdf-*-recorte.png`).

## 2026-12-08 — Rediseño visual del frontend (DEC-084)
- Pills de estado (Calculada, Emitida, Activa, Vencida) y de plan; tarjeta de resultados con total mensual destacado y desglose en tabla; tabla comparativa de coberturas con cabecera tipo tarjeta, plan elegido resaltado y ✓/✗ en pills. Mismo bloque de total y desglose en los detalles de cotización y póliza.
- Archivos: `frontend/src/styles.css`, `app/shared/presentacion.ts` (`variantePill`), `cotizaciones.html` y `.ts`, `detalle.ts`, `poliza.ts`, `nueva.html`, `nueva.css`. Sin cambios de selectores, textos de negocio ni SPEC. `ng test` 48 de 48; `ng build` sin errores.
- Segunda pasada tras revisión con capturas (`e2e-capturas/estetica/` y `estetica2/`): tabla de planes con columna Cobertura de ancho fijo, filas parejas y hover por fila; resultados con columnas alineadas y botón Guardar en una barra inferior de la tarjeta; detalles de cotización y póliza con grilla de datos y mismo ancho en tarjetas; estado en pill sólida y plan en pill de contorno; paginador integrado a la tabla del listado; formulario del vehículo en 2 o 3 columnas. Archivos: `styles.css`, `nueva.html`, `nueva.css`, `cotizaciones.html`, `cotizaciones.css`, `detalle.ts`, `poliza.ts`. `ng test` 48 de 48; `ng build` sin errores (aviso: `nueva.css` pasa el presupuesto de 4 kB, 5,42 kB).
- Voz del video: `proyecto.cotizador.json` con Elena a +8 % de velocidad y +4 Hz de tono, y saludo y cierre reescritos con exclamaciones.
- Video regenerado con la interfaz nueva y la voz animada: `motor-video-voz/salida/cotizador-en-vivo.mp4` (9,4 MB, 177 s) y `.srt`. La base se reinició antes de grabar.
- Video v3 (`proyecto.cotizador.json`): la cámara baja a la tabla comparativa de planes y la resalta antes de elegir plan; clic en Descargar PDF en el detalle de la cotización y de la póliza; dos placas nuevas con el aspecto de los PDF (`motor-video-voz/capturas/pdf-cotizacion-recorte.png` y `pdf-poliza-recorte.png`, renderizadas de los PDF de la corrida E2E con `pypdfium2`, instalado con pip en el usuario). Resultado: 225 s, 12,7 MB.
- Pendiente: decidir el formato de la suma asegurada y el presupuesto de CSS.

## 2026-12-08 — Cierre: video narrado con `motor-video-voz` (sin cambios de código ni SPEC; sin decisiones)
- `node build-video.mjs proyecto.cotizador.json`: video en vivo con voz sintetizada (es-AR-ElenaNeural), música y subtítulos. Salida: `motor-video-voz/salida/cotizador-en-vivo.mp4` (9,6 MB, 190 s) y `.srt`. Intermedios en `motor-video-voz/.trabajo/`.
- El paso `antes` reinició la base (`docker compose down -v`): se borraron las cotizaciones y pólizas de las pruebas E2E anteriores. Quedó en la base lo que creó la grabación (una cotización y una póliza).

## 2026-12-08 — Cierre: PDF, límites de fecha y video (sin cambios de código ni SPEC; sin decisiones)
- `qa-e2e` probó Descargar PDF en cotización y póliza (CA-FE-34, 35; CA-PDF-01 y 04), los límites de fecha de emisión (CA-FE-19) y el doble clic (CA-FE-20): pasan. No probados: CA-PDF-03, 06, 07, 08 y CA-FE-36.
- Video del recorrido completo: `e2e-capturas/video/cotizador-recorrido-completo.webm` (WebM, 1440x900, ~60 s) y script `grabar-recorrido.js`. PDFs descargados en `e2e-capturas/pdf-descargas/`.
- Quedaron en la base COT-2026-000002 a 000005 y POL-2026-000002 a 000005.
- Dudas para el usuario (no resueltas, sin entrada en `pendientes.md` todavía): sin validación previa de fecha en el frontend, nombre del PDF descargado desde la UI (`cotizacion-1.pdf`, no el del `Content-Disposition`) y falta de enlace de vuelta al listado desde los detalles.

## 2026-12-08 — Cierre: prueba exploratoria E2E (sin cambios de código ni SPEC; sin decisiones)
- `qa-e2e` recorrió E2E-01 a E2E-06 con Playwright sobre base limpia: los 6 pasan (CA-FE-01, 02, 04, 13, 16, 17, 19, 20, 26, 27, 29, 30). Caso B1: prima $ 46.332,00, total $ 56.061,72; quedaron COT-2026-000001 y POL-2026-000001 en la base.
- Archivos generados (no son de la SPEC): capturas en `e2e-capturas/` y registros de Playwright en `.playwright-mcp/`.
- No probado por no estar en E2E-01…06: límites de fecha del diálogo de emisión (CA-FE-19), doble clic (CA-FE-20) y Descargar PDF (CA-FE-34 y 35).
- La app quedó corriendo (backend 8080, frontend 4200).

## 2026-12-08 — D-27 corregido: el PDF hereda el vencimiento del detalle (DEC-083, PEN-63)
- `spec/backend.md` 3.1 (D-27): se quita `readOnly`. PEN-63 resuelto en `pendientes.md`.

## 2026-12-08 — Etapa 11: pdf-documents (HU-22, HU-23; DEC-082, PEN-63)
- Backend: `GET /api/cotizaciones/{id}/pdf` y `GET /api/polizas/{id}/pdf` (OpenPDF 3.0.7). Nuevos `documento/GeneradorPdf`, `documento/service/DocumentoService`, `common/PdfRespuesta`; cambios en `CotizacionController`, `PolizaController`, `ArchitectureTest`, `pom.xml`. Tests: `PdfApiTest` (CA-PDF-01 a 08).
- Frontend: botón Descargar PDF en el detalle de cotización y de póliza (`detalle.ts`, `poliza.ts`), `descargarPdf` en `cotizacion.service.ts` y `poliza.service.ts`, nuevo `shared/descarga.ts`, `auth.interceptor.ts` (errores Blob), specs (CA-FE-34 a 36).
- HU-22 y HU-23 pasan a *implementada (etapa 11)* (`historias/`). PEN-63 abierto: `readOnly` de D-27.

## 2026-12-08 — Aprobación de DEC-080 y V4 en la SPEC (DEC-080, DEC-081)
- DEC-080 pasa a *Vigente* por aprobación del usuario. `spec/modelo-de-datos.md` suma `V4__coberturas.sql` a la lista de migraciones; PEN-62 resuelto.


## 2026-12-08 — Etapa 10: comparación de planes (HU-20, HU-21; DEC-080)
- **Backend:** migración `V4__coberturas.sql` (tablas `cobertura` y `plan_cobertura`, matriz de `datos-iniciales.md` 4.1); `GET /catalogo/planes` devuelve `coberturas[]` por plan; nuevo `POST /cotizaciones/comparar` (no guarda; mismas funciones que `calcular`). Archivos: `PlanCobertura`, `CatalogoRepository`, `CatalogoService`, `CalculoService` (validación común `leerYValidar`), `CotizacionController`, `ResultadoComparacion`, `ComparacionResponse`. Tests: `CatalogoApiTest` (CA-CAT-17 y 18) y `CompararApiTest` (CA-PRE-14 a 18). `./mvnw test`: 222 de 222.
- **Frontend:** la lista de planes del bloque 3 pasa a una tabla comparativa con ✓/✗, precio mensual por plan y radio por plan; `catalogo.service.ts`, `cotizacion.service.ts` (`comparar`), `nueva.ts`, `nueva.html`, `nueva.css`, `nueva.spec.ts` (CA-FE-29 a 33). `ng test`: 44 de 44; `ng build` sin errores.
- Arranque real: `curl` a `/catalogo/planes` y `/cotizaciones/comparar` coincide con `api.md` (totales 22.424,69 / 56.061,72 / 100.911,10; 422 fuera de rango; 401 sin token).
- Correcciones tras la revisión (`revisor-spec`): la tabla muestra también prima mensual e impuestos por plan (`frontend.md`); el error de `comparar` se limpia al reintentar; accesibilidad de la tabla (`caption`, cabecera "Cobertura", sin `radiogroup` sobre la tabla). Tests 44 de 44. Nuevo PEN-62 (`modelo-de-datos.md` no lista V4).
- Historias HU-20 y HU-21 pasan a "implementada (etapa 10)". Pendiente: commit del usuario `feat(stage-10): plan-comparison`.

---

## 2026-12-08 — Documentos: PDF y planes comparativos (DEC-078, DEC-079)
- **Relevamiento v1.3:** #46 (PDF) y #47 (planes comparativos); se sacan ambos de "fuera de alcance".
- **Manual v1.4:** bloque 3 con tabla comparativa; reglas P4, P5 (matriz de coberturas) y P6; nueva 6.7 con PD1 a PD4; botón Descargar PDF en 5.3 y 5.4.
- **Historias:** nuevas HU-20 a HU-23 e índice con la cobertura de reglas; HU-17 apunta a HU-21.
- **SPEC:** `api.md`, `backend.md` (3.1, D-25 a D-27), `modelo-de-datos.md`, `datos-iniciales.md` 4.1, `frontend.md`, `criterios-de-aceptacion.md` (CA-CAT-17 y 18, CA-PRE-14 a 18, CA-PDF-01 a 08, CA-FE-29 a 36 y matriz), `README.md` (fuera de alcance) y `etapas.md` (etapas 10 y 11).
- Sin código. Pendiente: que el usuario confirme las decisiones técnicas de DEC-079 y pida `/implementar-etapa 10` y `/implementar-etapa 11`.

## 2026-12-08 — Alcance: PDF y planes comparativos (DEC-078, PEN-61)
- Solo decisiones y pendiente; no se tocó el relevamiento, el manual, la SPEC ni el código. Falta la aprobación de la propuesta (PEN-61).

## 2026-12-08 — Diálogo de emisión centrado y cursor sobre el modal en el video (DEC-077)
- **Frontend:** los botones del diálogo "Emitir póliza" quedan centrados (`dialog .acciones { justify-content: center; }` en `detalle/detalle.ts`). Solo estilo; `ng test` 39 de 39.
- **Motor de video:** el cursor y la onda del clic usan popovers (capa superior del navegador) y se vuelven a mostrar al abrirse un diálogo, para que no queden detrás del modal. `build-video.mjs`. Video regrabado: `motor-video-voz/salida/cotizador-en-vivo.mp4`.

## 2026-12-08 — Video: formato compatible (DEC-077)
- El MP4 salía en H.264 4:4:4 con audio a 96 kHz y no se reproducía bien en Windows. `motor-video-voz/build-video.mjs` ahora exporta siempre `yuv420p` (perfil High) y audio a 48 kHz; `salida/cotizador-en-vivo.mp4` se reconvirtió sin regrabar. El original quedó en `.trabajo/roto-444.mp4`. Sin cambios en el cotizador.

## 2026-12-08 — Video del cotizador en vivo y motor de video v2 (DEC-077)
- **Motor:** `build-video.mjs` reescrito (escenas `portada` y `sesion` en vivo, voz por frase, mezcla con ducking, subtítulos), `voz.py`, `reiniciar-cotizador.py`, `proyecto.cotizador.json`, README. Respaldo del motor anterior: `build-video.v1.mjs.bak`.
- **Resultado:** `motor-video-voz/salida/cotizador-en-vivo.mp4` (190 s, 1920x1080, voz Elena) y `.srt`. Sin cambios en el código ni en la SPEC del cotizador.

## 2026-12-08 — Mensaje de lista vacía en Mis cotizaciones (DEC-076)
- **Documentos:** relevamiento #45; manual 5.5 y sección 9 (v1.3); HU-14; nuevo CA-FE-28 en `criterios-de-aceptacion.md`; PEN-60 resuelta.
- **Frontend:** `cotizaciones.html` muestra el mensaje y oculta tabla y paginador cuando `totalElementos` es 0; test `FE: showsEmptyListMessage_5_5`. `ng test` 39 de 39; `ng build` sin avisos.

## 2026-12-08 — Rediseño visual (DEC-075)
- **Frontend:** nuevo sistema visual en `styles.css` y en las 6 pantallas (avisos con color, tarjetas, tabla, selects sin superposición, enlace y diálogo). `ng test` 39 de 39; `ng build` sin avisos, bundle inicial 478 kB. Sin revisión visual en navegador. Hallazgos previos de `qa-e2e`: A y B son del entorno de desarrollo, no del código. PEN-60 abierta.

## 2026-12-08 — Skill de diseño `design-taste-frontend` (DEC-074)
- Instalada con `npx skills add Leonxlnx/taste-skill` en `.agents/skills/design-taste-frontend/` (con enlace en `.claude/skills/`). Son unos 3.300 archivos de terceros, no del proyecto. Sin cambios de código. Pendiente: rediseño visual tras el informe de `qa-e2e`.

## 2026-12-08 — Tema claro, rutas lazy y marco sin `<main>` anidado (DEC-073)
- **Frontend:** `styles.css` con tema claro; `app.routes.ts` con `loadComponent` (bundle inicial 484 kB); `app.html` con `<div class="marco">`. `ng test` 39 de 39; `ng build` sin avisos. Sin revisión visual en navegador.

## 2026-12-08 — UI con ng-aquila (DEC-071, DEC-072)
- **Frontend:** las 6 pantallas (marco, login, Mis cotizaciones, nueva, detalle de cotización, detalle de póliza) usan `ng-aquila` 20.7.0 con `aquila.css` + `normalize.css`. Se conservaron ids, `<dialog>`, textos y mensajes de la API. `ng test`: 39 de 39, sin ajustar tests. `ng build` compila con aviso de presupuesto. Sin revisión visual en navegador.
- Archivos: `package.json`, `package-lock.json`, `angular.json`, `app.config.ts`, `app.{ts,html,css}`, `login/`, `cotizaciones/`, `nueva/`, `detalle/detalle.ts`, `polizas/poliza.ts`.

## 2026-12-08 — Brand Kit: decisión de tema (sin código)
- Solo documentación: el usuario eligió el tema A1 en todas las pantallas y reemplazar los estilos pantalla por pantalla. Se registra DEC-070 y PEN-59 (registry Nexus y compatibilidad con Angular 20). No se instaló nada. El usuario eligió después usar `ng-aquila` 20.x con tema `aposin` (DEC-071, reemplaza a DEC-070). `decisiones.md`, `pendientes.md`.

## 2026-12-08 — Mis cotizaciones en español (corrección tras la etapa de cierre)
- **Frontend:** el listado muestra el estado (Calculada / Vencida / Emitida) y el tipo de vehículo (Auto / Moto / Camioneta / Camión) en español. Etiquetas compartidas en `shared/presentacion.ts` (el detalle las reutiliza). `cotizaciones.{ts,html}`, `cotizaciones.spec.ts` (`FE: showsFirstPage_5_5`), `detalle/detalle.ts`. `ng test`: 39 de 39 pasan.
- Cierre E2E-01…06: los 6 escenarios pasan (capturas en `e2e-capturas/`).
- Decisiones: DEC-069 (vigente; reemplaza parte de DEC-064). PEN-56 queda solo con los tamaños de página.

## 2026-12-08 — Etapa 9: pólizas (`policies`, HU-09, 10, 18, 19)
- **Backend:** `POST /api/cotizaciones/{id}/poliza` (un método transaccional: bloqueo `FOR UPDATE` por id y productor, vencimiento, ya emitida, vencida, fecha en [hoy, hoy+30], número POL, `fecha_fin` = +1 año, cotización a `EMITTED`; el pase a `EXPIRED` se conserva aunque el pedido falle) y `GET /api/polizas/{id}` (aplica el vencimiento; ajena o inexistente = 404). Módulo `poliza` (web, service, repository, domain). La póliza no copia datos: se leen de la cotización (E6).
- **Frontend:** `/cotizaciones/:id` completo (detalle, desglose, botón Emitir póliza, diálogo de fecha con envío único y mensaje de la API tal cual) y `/polizas/:id` (`features/polizas`), `PolizaService`, `shared/fechas.ts` y `shared/presentacion.ts`.
- **Tests (backend 215 y frontend 39, todos en verde):** CA-EMI-01…23 y CA-POL-01…06 con el nombre exacto de la SPEC (`PolizaApiTest`, más `policyEndpointsRequireToken_E10`), CA-EMI-13 con dos hilos reales; CA-FE-17…21, 26 y 27. CA-EMI-24 ya estaba (etapa 8).
- **SPEC corregida a pedido del usuario:** CA-EMI-17 contradecía E4 (hoy + 42 días); ahora dice cotización guardada el 2026-11-19 y reloj 2026-12-04, como ya probaba el test (DEC-067 vigente, PEN-58 cerrada). Archivo: `.sdd/spec/criterios-de-aceptacion.md`.
- **Arranque real verificado:** backend y frontend arriba; `curl` a emitir (sin fecha 400, fuera de rango 422, mal formada 400, correcta 201 POL-2026-000001, repetida 409, cotización inexistente 404) y a `GET /polizas/{id}` (200, 404, sin token 401) coincide con `api.md`. Se detuvieron con `detener.py`. Quedó la póliza POL-2026-000001 (cotización 1) en la base local.
- **Revisión (`revisor-spec`):** sin bloqueantes de código; todos los criterios de la etapa tienen test. Menores sin cambios: el "30 días" fijo en el mensaje de `PolizaService` y en `detalle.ts` (el límite real sale de `INICIO_MAX_DIAS`). Los agentes escribieron código y tests en la misma pasada (no se vio fallar cada test antes).
- Archivos: `backend/src/main/java/.../poliza/`, `backend/src/test/java/.../poliza/PolizaApiTest.java`, `frontend/src/app/{core/api,shared,features/polizas,features/cotizaciones/detalle}/`, `frontend/src/app/app.routes.ts`, `.sdd/historias/HU-09, 10, 18, 19`, `.sdd/decisiones.md`, `.sdd/pendientes.md`.
- Decisiones: DEC-066, DEC-067 y DEC-068 (vigentes). PEN-58 cerrada.

## 2026-12-08 — Etapa 8: cotizaciones (`quotes`, HU-06, 07, 08, 14, 17)
- **Backend:** `POST /api/cotizaciones` (recalcula, numera `COT-AAAA-NNNNNN` con UPSERT en la misma transacción y guarda con todos los valores usados), `GET /api/cotizaciones/{id}` (valores guardados, aplica vencimiento, `poliza` nulo o `{id,numero}`) y `GET /api/cotizaciones?page=&size=` (paginado, vence todas las del productor antes de listar). Módulos `numeracion` y `cotizacion` (repository, service, DTO). `ClienteConEdad` pasa a `cliente/domain` (DEC-065).
- **Frontend:** Bloque 3 de `nueva` (plan, suma con rango, Cotizar, Guardar cotización), `/cotizaciones` con tabla y paginador (hasta 100), pantalla mínima `/cotizaciones/:id` (DEC-062), servicios `valuacion` y `cotizacion`, formato de pesos en `shared/importes.ts`.
- **Tests (backend 185 y frontend 32, todos en verde):** CA-COT-01…25, CA-SEG-06 y CA-EMI-24 (DEC-063) con el nombre exacto de la SPEC; CA-VAL-11…36 corren sobre `calcular` y sobre `guardar`; CA-FE-10…16 y 22…24. CA-SEG-03 ampliado con el flujo de cotizaciones. CA-PRE-04 verifica además el listado vacío.
- **Problema encontrado y corregido:** a TRACE, Spring web/security imprimían el documento y el nombre del cliente (fuga desde la etapa 4); se bajaron a INFO (DEC-061, PEN-55).
- **Arranque real verificado:** backend y frontend arriba; `curl` a guardar, listar (`size=2`), detalle, `size=101` (400), id inexistente (404), `PUT` (404 `RUTA_NO_ENCONTRADA`) y sin token (401) coincide con `api.md`. Se detuvieron con `detener_puertos.py`. Quedó una cotización de prueba (COT-2026-000001) en la base local.
- **Revisión (`revisor-spec`):** sin bloqueantes; todos los criterios de la etapa tienen test. Para decidir: PEN-55, PEN-56, PEN-57. La SPEC no se modificó.
- Archivos: `backend/src/main/java/.../{numeracion,cotizacion,cliente}/`, `backend/src/main/resources/application.properties`, `backend/src/test/java/.../{cotizacion,auth}/`, `backend/src/test/resources/application-test.properties`, `frontend/src/app/{features/cotizaciones,core/api,shared}/`, `.sdd/historias/HU-06, 07, 08, 14, 17`, `.sdd/decisiones.md`, `.sdd/pendientes.md`.
- Decisiones: DEC-062 y DEC-063 (vigentes); DEC-061, DEC-064 y DEC-065 (propuestas). Preguntas: PEN-55, PEN-56, PEN-57.

## 2026-12-08 — Etapa 7 (ajuste): suma asegurada con máximo 2 decimales (PEN-53)
- **Backend:** `CalculoService` rechaza `sumaAsegurada` con más de 2 decimales (400 `PARAMETRO_INVALIDO`, `campo` "sumaAsegurada") y ya no la redondea antes de validar el rango ni de calcular (DEC-060).
- **Tests backend (128 en verde en total; frontend en verde):** `rejectsInsuredSumWithMoreThanTwoDecimals_DEC060` y `acceptsInsuredSumWithTwoDecimals_DEC060` en `CalculoApiTest` (sin código CA: la SPEC no define aún el criterio). La SPEC no se modificó; falta bajar la regla a `api.md` y a los criterios CA-VAL (PEN-53, *Respondido*).
- Archivos: `backend/src/main/java/.../cotizacion/service/CalculoService.java`, `backend/src/test/java/.../cotizacion/CalculoApiTest.java`, `.sdd/decisiones.md`, `.sdd/pendientes.md`.
- Decisiones: DEC-060 (vigente). Pregunta: PEN-53.

## 2026-12-08 — Etapa 7: cálculo del precio (`price-calculation`, HU-05)
- **Backend:** `POST /api/cotizaciones/calcular` (valida con el orden D-12, calcula la prima con desglose y no guarda nada). `pricing/CalculadoraPrima` (función pura: `round2` HALF_UP, factor por tramo, fórmula `backend.md` 4.3) con `Tramo`, `LineaDesglose` y `Prima`; `cotizacion/service/CalculoService`, `CotizacionController`, `CalculoRequest`, `CalculoResponse`, `PedidoCotizacion`, `ResultadoCalculo`; `catalogo` con consultas de versión con detalle, uso permitido, factores de uso y zona, plan y tramos (`VersionDetalle`, `PlanTarifa`); `ValuacionService.valuar(valor0km, antiguedad)` reutilizable; `ClienteResponse.de(...)` compartido con `GET /clientes`. Factores y tasas desde las tablas; `IMPUESTO_PCT` y `EDAD_MINIMA` desde `parametro`.
- **Tests backend (126 en verde en total; frontend sin cambios, en verde):** `CalculoApiTest` (34: CA-PRE-01…04, 11…13 y CA-VAL-11…36 con el nombre exacto de la SPEC, más `rejectsCalculateWithoutToken`), `CalculadoraPrimaTest` (CA-PRE-05…07), `TarifasCatalogoTest` (CA-PRE-08…10 y dos de integración que prueban los tramos de edad y antigüedad de la tabla, CA-PRE-06/07). `ArchitectureTest` sigue en verde.
- **Arranque real verificado:** backend arriba; `curl` a `calcular` con B1 (200, prima 46332.00, total 56061.72), suma fuera de rango (422 con el mensaje del manual) y sin token (401) coincide con `api.md`. Se detuvo con `detener_puertos.py`. HU-05 pasa a *implementada (etapa 7)*.
- **Revisión (`revisor-spec`):** sin bloqueantes; los 13 CA-PRE y CA-VAL-11…36 tienen test. Corregido: CA-PRE-06/07 no probaban la tabla (se agregaron los dos tests de integración). Para decidir: PEN-53 (redondeo previo de `sumaAsegurada`) y PEN-54 (`factorEdad` de empresa fijo). Menores sin cambios: asserts de CA-VAL-34/35 sin mensaje ni `campo`, `trim()` en patente y códigos, código inalcanzable en `buscarCliente`.
- **Pendiente de la etapa 8:** la aserción de CA-PRE-04 por `GET /cotizaciones` y las validaciones también sobre `guardar` (DEC-057). La SPEC no se modificó.
- Archivos: `backend/src/main/java/.../{pricing,cotizacion,catalogo,cliente}/`, `backend/src/test/java/.../{pricing,cotizacion,catalogo}/`, `.sdd/historias/HU-05-*.md`, `.sdd/decisiones.md`, `.sdd/pendientes.md`.
- Decisiones: DEC-057 (vigente), DEC-058 y DEC-059 (propuestas). Preguntas: PEN-51, PEN-52, PEN-53, PEN-54.

## 2026-12-08 — Etapa 6: valuación (`valuation`, HU-04)
- **Backend:** `GET /api/valuacion?versionId=&anio=` → `{valor0km, antiguedad, sugerida, minima, maxima}` (2 decimales, sin redondeo a miles). `pricing/Valuador` (función pura) y `Valuacion`; `cotizacion/ValuacionService` y `ValuacionController` (DEC-054); `CatalogoService/Repository.versionValuable`, `VersionValuable`; `ParametroRepository.getDecimal`. Parámetros `DEPRECIACION_ANUAL`, `PISO_VALUACION`, `SUMA_MIN_PCT`, `SUMA_MAX_PCT` y `ANIO_MINIMO` desde la tabla `parametro`; año actual del `Clock`. Errores: 400 `PARAMETRO_INVALIDO`, 404 `VERSION_NO_ENCONTRADA`, 422 `SIN_VALUACION`, 401.
- **Tests backend (83 en verde en total; frontend sin cambios, en verde):** `ValuacionApiTest` con CA-VAL-01…10 con el nombre exacto de la SPEC y dos extra (`rejectsInvalidYearAndVersionParams`, `rejectsValuationWithoutToken`); `ValuadorTest` (6 unitarios).
- **Problema encontrado y corregido en el test:** la fixture F-4 no se puede crear como dice la SPEC (esquema); se usa un modelo temporal (DEC-056, PEN-50). La SPEC no se modificó.
- **Arranque real verificado:** backend arriba; `curl` a `/api/valuacion` (Gol Base 2018, Etios 2010 con piso, Blitz Full 2025, versión inexistente, modelo no disponible, año fuera de rango, `versionId` no numérico y sin token) coincide con `api.md`. Se detuvo con `detener_puertos.py`. HU-04 pasa a *implementada (etapa 6)*.
- Archivos: `backend/src/main/java/.../{pricing,cotizacion,catalogo,common}/`, `backend/src/test/java/.../{pricing,cotizacion}/`, `.sdd/historias/HU-04-*.md`, `.sdd/decisiones.md`, `.sdd/pendientes.md`.
- Decisiones: DEC-054 (vigente), DEC-055 y DEC-056 (propuestas). Preguntas: PEN-49, PEN-50.

## 2026-12-08 — Etapa 5: catálogo de vehículos y planes (`vehicle-catalog-and-plans`, HU-03, HU-16)
- **Backend:** `GET /api/catalogo/{marcas,modelos,versiones,usos,planes}` (módulo `catalogo`: `Opcion`, `Uso`, `PlanCobertura`, `CatalogoRepository`, `CatalogoService`, `CatalogoController`). Solo lectura; no expone valor 0 km, factores ni tasas. Validación de `tipo`, `anio` (de `parametro.ANIO_MINIMO`, D-21, al año actual del `Clock`), `marcaId` y `modeloId` con 400 `PARAMETRO_INVALIDO`; 404 `MODELO_NO_ENCONTRADO`. Orden fijo de usos y planes en el servicio (DEC-053).
- **Tests backend (65 en verde en total):** `CatalogoApiTest` con CA-CAT-01…16 y dos extra sin código CA (`requiresAuthentication_D11`, `rejectsMissingParams_V1`).
- **Frontend (18 tests en verde en total):** `CatalogoService` y Bloque 2 de `/cotizaciones/nueva` (tipo, año, marca, modelo, versión, uso, patente; cascada D-24; formato de patente). CA-FE-06…09.
- **Arranque real verificado:** `curl` a los cinco endpoints, a los errores 400/404 y a un pedido sin token coincide con `api.md`; `ng build` sin errores. HU-03 y HU-16 pasan a *implementada (etapa 5)*.
- **Revisión (`revisor-spec`):** sin desvíos bloqueantes ni importantes; CA-CAT-01…16 y CA-FE-06…09 con test. Menor para decidir: año mínimo duplicado en el frontend (PEN-48).
- Archivos: `backend/src/main/java/.../catalogo/`, `backend/src/test/java/.../catalogo/`, `frontend/src/app/core/api/catalogo.service.ts`, `frontend/src/app/features/cotizaciones/nueva/`, `.sdd/historias/`.

## 2026-12-08 — Etapa 4: clientes (`customers`, HU-02, HU-15)
- **Backend:** `GET /api/clientes?tipoDocumento=&numero=` (módulo `cliente`: dominio, repositorio con `JdbcClient`, `ClienteService` con validación D-13 y edad con `Clock`, `ClienteController`, `ClienteResponse` según `api.md` 2). Solo lectura (C6).
- **Tests backend (47 en verde en total):** `ClienteApiTest` con CA-CLI-01…16 y tres extra sin código CA (`rejectsMissingParameter`, `rejectsUnknownDocumentType`, `rejectsClientSearchWithoutToken`).
- **Frontend (13 tests en verde en total):** ruta `/cotizaciones/nueva` con el Bloque 1 (búsqueda, datos en solo lectura, bloques 2 y 3 deshabilitados sin cliente) y `ClienteService`. CA-FE-03, 04 y 05.
- **Revisión (`revisor-spec`):** sin bloqueantes. Tres desvíos menores a decidir por el usuario: texto de error de red no definido en el manual 9, rótulos de pantalla que la SPEC no fija, y falta de test frontend para el 400 `DOCUMENTO_INVALIDO`.
- **Decisiones del usuario (DEC-051):** se agrega al relevamiento (2.1 #44), al manual (9) y a `frontend.md` el texto de error cuando no hay respuesta del servidor; se aceptan los rótulos de la pantalla; se agrega el test `FE: showsInvalidDocumentMessageAsReceived` (14 tests frontend en verde).
- **Arranque real verificado:** `/actuator/health` 200; `curl` a `/api/clientes` (DNI, CUIT con y sin guiones, DNI de 7 dígitos, inexistente, formatos inválidos, parámetro ausente, POST y sin token) coincide con `api.md`; `ng build` sin errores. HU-02 y HU-15 pasan a *implementada (etapa 4)*.
- **Skill liviana `servicios` (DEC-052):** `levantar.py` (base + backend + frontend, carga el `.env` en memoria sin mostrarlo) y `detener.py` (por puerto; `--db` también apaga PostgreSQL). Archivos: `.claude/skills/servicios/{SKILL.md,scripts/levantar.py,scripts/detener.py}`.
- Archivos: `backend/src/main/java/.../cliente/`, `backend/src/test/java/.../cliente/`, `frontend/src/app/{core/api,features/cotizaciones/nueva}`, `app.routes.ts`.

## 2026-12-08 — Etapa 3: respuestas a PEN-43 a PEN-46 (DEC-050)
- `api.md` 4: nueva fila `RUTA_NO_ENCONTRADA` (404, "Recurso no encontrado") y nota sobre 401 sin token y 405 como 404. `criterios-de-aceptacion.md`: CA-SEG-07 aclara que va con token.
- `/actuator/health` devuelve solo `{"status":"UP"}` (`application.properties`, `management.endpoint.health.probes.enabled=false`); `healthEndpointIsUpWithoutDetails` compara el cuerpo exacto.
- Login: texto de error de conexión más elaborado (`login.ts`).
- PEN-43 a PEN-46 cerradas; nueva PEN-47 (errores 500/415). DEC-050 vigente; DEC-049 parcialmente reemplazada.

## 2026-12-07 — Etapa 3: ingreso y seguridad (`login-and-security`, HU-01, HU-12, HU-13)
- **Backend:** `POST /api/auth/login` con JWT HS256 de 8 horas (`SESION_HORAS` de la tabla `parametro`, reloj inyectado), BCrypt y mismo mensaje ante usuario inexistente o clave incorrecta; filtro Bearer con 401 `NO_AUTENTICADO`; CORS solo del origen configurado; 404 JSON; manejador de errores `{codigo, mensaje, campo}`; la aplicación no arranca si `JWT_SECRET` tiene menos de 32 caracteres. Nueva dependencia: `spring-boot-starter-oauth2-resource-server`. En `application.properties` se fija en INFO el log de `org.springframework.jdbc.core` y `org.postgresql` (a TRACE imprimían el email como parámetro SQL).
- **Tests backend (25 en verde):** CA-AUT-01…07, CA-SEG-02, 04, 05 y 07 completos; CA-SEG-01 y CA-SEG-03 parciales; `rejectsLoginWithoutEmailOrPassword` (400 `CAMPO_OBLIGATORIO`). ArchUnit ampliado: `web` no habla con `repository`, capas internas no dependen de las externas, y la regla del reloj cubre `OffsetDateTime`, `ZonedDateTime` y `System.currentTimeMillis`. Soporte de prueba en `testsupport/`.
- **Frontend (10 tests en verde):** pantalla `/login`, sesión en `sessionStorage`, interceptor Bearer, guard de rutas, redirección a `/login` ante 401 `NO_AUTENTICADO`, pantalla provisional `/cotizaciones`. CA-FE-01, 02 y 25. Los campos vacíos muestran "Completá este campo" (texto del catálogo de errores).
- `.env.example`: `JWT_SECRET` de ejemplo alargado a más de 32 caracteres. El `.env` real del usuario tiene un valor de 22 caracteres y hay que alargarlo a mano.
- Historias HU-01, HU-12 (parcial) y HU-13: estado actualizado; P-1 resuelta.
- Archivos: `backend/pom.xml`, `backend/src/main/java/.../{auth,common}/`, `backend/src/test/java/.../{auth,testsupport}/`, `application.properties`, `frontend/src/app/{core/auth,features/login,features/cotizaciones}`, `app.config.ts`, `app.routes.ts`, `.env.example`.
- Decisiones: DEC-048 (vigente) y DEC-049 (propuesta, preguntas PEN-43 a PEN-46).

## 2026-12-07 — Etapa 2: datos iniciales (`initial-data`, HU-11)
- Se reemplaza `V1__baseline.sql` por `V1__esquema.sql` (13 tablas precargadas + `cotizacion`, `poliza`, `secuencia`, índice). Nuevas `V2__catalogo.sql` (zonas, ubicaciones, usos, planes, tramos, parámetros, 12 marcas, 24 modelos, 48 versiones) y `V3__datos_demo.sql` (2 productores con hash BCrypt, 6 clientes). Nuevo `DatosInicialesTest` con los 7 tests CA-DAT-01…07. Estado de HU-11: implementada. Verificado: 11 tests de backend y frontend en verde; arranque real con `/actuator/health` 200, Flyway 1-3 aplicadas y conteos correctos en PostgreSQL. (DEC-046, DEC-047)

## 2026-12-07 — Cierre de PEN-41/PEN-42 y DEC-043 aprobada
- Scripts corregidos para Windows: `.claude/scripts/correr_todos_los_tests.py` y `.claude/hooks/verificar_codigo.py` usan `\mvnw.cmd`; `.claude/scripts/detener_puertos.py` usa `netstat -ano` (ve IPv6). `frontend/.env.example` con comentarios; `environment.ts` queda versionado. DEC-043 pasa a *Vigente*. `pendientes.md` y `problemas.md` actualizados. (DEC-043, DEC-045)

## 2026-12-07 — Etapa 1: proyecto base (`project-setup`)
- Se crean `backend/` (Spring Boot 4.2.0, Java 21, Maven wrapper, Spring JDBC, Flyway con `V1__baseline.sql`, `/actuator/health`, `Clock` inyectable, seguridad mínima, perfiles `local` y `test`, tests `contextLoads_E1_1`, `healthEndpointReportsUp_E1_3` y `ArchitectureTest`), `frontend/` (Angular 20.3, Karma/Jasmine con Chrome headless, `scripts/generar-env.mjs`, estructura `core/shared/features`, test `renders the app title_E1_4`), `docker-compose.yml` (PostgreSQL 16), `.env.example` y los README de cada parte. Verificado: E1-1 a E1-4 (tests, `docker compose up`, health 200 `UP`, `ng build` y `ng test`). Quedan abiertos PEN-41 y PEN-42. (DEC-042, DEC-043, DEC-044)
- `.sdd/problemas.md`: se anotan 5 problemas de la etapa.

## 2026-12-07 — Git queda a cargo del usuario
- `/implementar-etapa` ya no commitea (propone el mensaje); `CLAUDE.md` y `spec/etapas.md` actualizados; se quitan `git add` y `git commit` de los permisos. Claude no vuelve a hacer commits. (DEC-041)

## 2026-12-07 — DEC-036 aprobada y MCP de Angular aplicado
- `frontend-dev` incorpora el MCP `angular-cli` (`@angular/cli@20.3.43 mcp`); `qa-e2e` conserva `@playwright/mcp@0.0.86`. DEC-036 pasa a *Vigente*. (DEC-036)

## 2026-12-07 — DEC-034 aprobada y permisos ampliados
- El usuario aprueba las 9 etapas y el cierre (`spec/etapas.md`); DEC-034 pasa a *Vigente*. Se agregan a `permissions.allow` los comandos de arranque real y de commit. (DEC-034, DEC-040)

## 2026-12-07 — Se descarta Allianz
- Por decisión del usuario se elimina `semilla/` (script y README), se quita su línea de `.gitignore` y se cierran PEN-37 a PEN-40. El catálogo sigue siendo el de la SPEC. (DEC-039)

## 2026-12-07 — Script de semilla de Allianz
- Nuevo `semilla/allianz/` (script reproducible y reanudable, README); `.gitignore` excluye `semilla/allianz/raw/`. Probé los endpoints: responden 401 sin clave, así que no se descargó nada. PEN-37 y PEN-38 cerradas; PEN-39 respondida en parte; nuevo PEN-40 (convivencia con el catálogo fijo de la SPEC). (DEC-038)

## 2026-12-07 — Endpoints de Allianz como fuente de datos iniciales
- Por indicación del usuario se registra su uso único para cargar el catálogo y se abren PEN-37 a PEN-39 (estructura, mapeo de suma asegurada y parámetros de la carga). No se modificó la SPEC, el manual ni los criterios hasta tener las respuestas. (DEC-037)

## 2026-12-07 — Ejecución por etapas (material del profesor)
- Nuevo `spec/etapas.md` (9 etapas + cierre con E2E-01…06) y `.sdd/problemas.md`. (DEC-034)
- Comando `/implementar-etapa` reemplaza a `/implementar-historia`; `CLAUDE.md` actualizado (etapas, commit por etapa, nunca push, JDK 21 a 25, puertos). (DEC-035)
- Agentes: nuevo `qa-e2e`; `tester` en sonnet; `revisor-spec` con Bash; colores. Hook Stop `correr_tests_unitarios.py`; scripts `detener_puertos.py`; `verificar-entorno` ampliado y disparado por `/implementar-etapa`. (DEC-035, DEC-036)
- `.gitignore` y `.gitattributes`; repositorio git local con commit inicial. (DEC-033)
- No aplicado: ampliar `permissions.allow` (docker compose, curl, git add/commit, npm run) y el MCP de Angular en `frontend-dev`; el sistema de permisos los rechazó y quedan a decisión del usuario.

## 2026-12-07 — Skill verificar-entorno
- Nueva skill `.claude/skills/verificar-entorno/` (SKILL.md + `scripts/verificar_entorno.py`); hook `UserPromptSubmit` en `settings.json` y paso 0 en `/implementar-historia`; permiso `allow` para el script. Probado a mano: Java 21, Node 20, Docker OK; proyecto y servicios aún sin crear (AVISO). (DEC-032)

## 2026-12-03 — Ajustes por feedback del profesor
- Nuevo `.claude/scripts/correr_todos_los_tests.py`; `permissions.allow` lo habilita; el comando `/implementar-historia` y el agente `tester` lo usan. (DEC-031)
- Nuevo comando `.claude/commands/verificar-criterios.md`. (DEC-031)
- Comando y agentes: encargos compactos a subagentes y SPEC solo la cambia el usuario; regla `sdd.md` igual; `.env.example` editable en reglas de backend y frontend. (DEC-031)
- `.sdd/marco/img/` borrada (7 imágenes sin uso) por pedido del usuario.
- No aplicado todavía: agente e2e con Playwright MCP (pendiente de decisión); crear el repo en GitHub (falta login de la cuenta).

## 2026-12-03 — DEC-026 y DEC-027 aprobadas
- El usuario leyó y aprobó las 19 historias (sin orden ni etapas) y los criterios nuevos de la SPEC. Pasan a *Vigente*. Ya no quedan decisiones en *Propuesta*. Sin cambios en otros archivos. (DEC-026, DEC-027)

## 2026-12-03 — DEC-030 aprobada
- El usuario leyó y aprobó la redacción de hooks, reglas, comando y agentes. DEC-030 pasa a *Vigente*. Sin cambios en archivos de `.claude/`. (DEC-030)

## 2026-12-02 — Configuración de Claude Code
- `CLAUDE.md` reescrito como mapa corto con `@AGENTS.md`. (DEC-029)
- `.claude/settings.json`: permisos (deny/ask/allow) y hooks PostToolUse y Stop. (DEC-029)
- `.claude/hooks/`: `verificar_codigo.py` (compila Java / typecheck TS al editar) y `recordar_registros.py` (exige actualizar changelog/decisiones). (DEC-030)
- `.claude/rules/`: `backend.md`, `frontend.md`, `base-de-datos.md`, `sdd.md`, cada una con `paths:`. (DEC-030)
- `.claude/commands/implementar-historia.md` y agentes `backend-dev`, `frontend-dev`, `tester`, `revisor-spec` (este con `memory: project`). (DEC-030)
- `.claude/skills/angular-developer/` copiada de angular/skills (45 archivos, revisada). (DEC-029)
- Nota: abrir Claude Code dentro de `marco_de_trabajo` para que se carguen; los hooks aún no se probaron porque no existe código.

## 2026-11-30 — `.claude` dentro de `marco_de_trabajo`
- Por pedido del usuario, la carpeta `.claude` (skill `cotizador-spec`) se mueve de `Equipo IA/` a `Equipo IA/marco_de_trabajo/.claude`. Las rutas relativas de `CLAUDE.md`, `.sdd/README.md` y `spec/README.md` siguen siendo válidas. (DEC-028)

## 2026-11-30 — Historias de usuario (borrador 1.0)
- Se escriben 19 historias en `historias/` (HU-01 a HU-19), una por archivo, en el formato ticket del usuario: 12 de backend (ingreso, cliente, catálogo, valuación, cálculo, guardado, detalle y listado de cotizaciones, emisión, detalle de póliza, datos iniciales, seguridad) y 7 de frontend (ingreso, Mis cotizaciones, los tres bloques de Nueva cotización, detalle de cotización con emisión, detalle de póliza). `historias/README.md` con el índice y la matriz regla → historias. (DEC-026)
- Cobertura verificada por script: las 40 reglas del manual tienen historia y los 184 criterios de la SPEC pertenecen cada uno a una sola historia. Sin orden de entrega ni etapas.
- SPEC: `criterios-de-aceptacion.md` suma CA-DAT-01 a 07 (nueva sección 12 de datos iniciales; la cobertura pasa a la 13) y CA-FE-26 y 27; total 184 criterios. (DEC-027)
- Pregunta abierta P-1 en HU-13: dónde guarda el navegador el token de sesión (no definido en la SPEC).
- `CLAUDE.md`, `.sdd/README.md` y `backend.md` (referencia a la sección 13) actualizados.

## 2026-11-30 — DEC-023 y DEC-024 aprobadas
- El usuario aprueba las dependencias entre campos del formulario (D-24) y los ids fijos y datos de contacto ficticios de los datos iniciales (D-25, D-26). Pasan a *Vigente*; ya no hay decisiones en *Propuesta*. `spec/README.md` ajustado. Sin otros cambios.

## 2026-11-30 — SPEC 2.0: partida por responsabilidad y con criterios de aceptación
- Por pedido del usuario (recomendación recibida), `spec/spec.md` se parte en `spec/README.md`, `modelo-de-datos.md`, `datos-iniciales.md`, `api.md`, `backend.md`, `frontend.md` y `criterios-de-aceptacion.md`. El archivo anterior queda archivado en `fuentes/borrador-propio/spec-1.1-un-solo-archivo.md`. (DEC-022)
- Nuevo `datos-iniciales.md`: las tablas completas (12 marcas, 24 modelos, 48 versiones con ids fijos, 10 ubicaciones, 6 clientes, 2 productores, planes, tramos y parámetros). (DEC-024 propuesta)
- Nuevo `criterios-de-aceptacion.md`: 175 criterios con datos y fechas fijos (sesión, cliente, catálogo, valuación, cálculo, validaciones, guardado y listado paginado, emisión, póliza, seguridad y logs, pantallas) y matriz regla → criterios (las 40 reglas del manual cubiertas). Se corrigió el caso 5 de la SPEC anterior para no usar el redondeo a miles. (DEC-025)
- `api.md`: se agregan los contratos del catálogo y el formato de importes en mensajes. `frontend.md`: tabla de dependencias entre campos. (DEC-023 propuesta)
- Skill `cotizador-spec` reescrita para la nueva estructura; plantilla `marco/plantillas/04-spec.md`, `marco/marco-de-trabajo.md` (sección 9), `marco/INSTALAR.md`, `marco/README.md`, `manual-funcional.md` ("Siguiente paso"), `pendientes.md` y `.sdd/README.md` actualizados.

## 2026-11-30 — Corrección de D-22: `.properties`
- El usuario aclara que en Java se usa `.properties`. SPEC 13 pasa de `application.yml` a `application.properties`, `application-local.properties` y `application-test.properties`. `decisiones.md` (DEC-016) ajustado. Sin otros cambios.

## 2026-11-30 — DEC-016 aprobada (decisiones técnicas)
- El usuario aprueba D-01 a D-13, D-15 a D-21 tal como estaban (D-13: algoritmo "estándar" del CUIT) y D-22 con ajustes: zona horaria Argentina, variables de entorno (config de Spring en Java y `.env` en Angular), perfiles `local` y `test`, endpoint de salud y nunca datos sensibles en logs.
- SPEC 1.1: sección 13 reescrita; viñeta de logs en la sección 11; D-22 en la sección 15; nueva prueba `logsContainNoSensitiveData()`.
- `decisiones.md`: DEC-016 pasa a *Vigente*; ya no hay decisiones en *Propuesta*.

## 2026-11-30 — DEC-021 aprobada
- El usuario aprueba DEC-021: la paginación usa `page` y `size`; un `size` mayor a 100 responde 400 `PARAMETRO_INVALIDO` (no se recorta). Ya estaba así en la SPEC 4.2; solo cambia el estado a *Vigente*.

## 2026-11-30 — Ajustes de decisiones: bisiesto, sin redondeo a miles, paginación y versiones
- Aprobadas por el usuario: DEC-010 (bisiesto), DEC-019 (sin redondeo a miles; reemplaza a DEC-011) y DEC-020 (paginación y versiones; reemplaza a DEC-015). DEC-021 propuesta.
- Relevamiento 1.2: #38, #39, #43 y sección 3.4. Manual 1.2: S4, E5, 5.5, 7.1 y tabla de cambios. SPEC 1.1: versiones (Spring Boot 4, Angular 20), sumas con 2 decimales, API paginada de `GET /cotizaciones`, caso de prueba 5 recalculado (sugerido 1.966.500,00; mínimo 1.573.200,00; máximo 2.359.800,00), pruebas de paginación y de año bisiesto, D-23.
- `pendientes.md` (PEN-17, 31, 35, 36), skill `cotizador-spec`, READMEs, `decisiones.md`.

## 2026-11-30 — Revisión de decisiones (parcial)
- El usuario aprueba DEC-008, DEC-009, DEC-012, DEC-013 ("por ahora") y DEC-014: pasan a *Vigente* en `decisiones.md`. Sin cambios en el relevamiento, el manual ni la SPEC (ya decían eso).
- DEC-010, DEC-011 y DEC-015 quedan en revisión: el usuario dio instrucciones que cambian o piden aclarar lo escrito; no se modifica nada hasta que las responda.

## 2026-11-30 — Registro de decisiones y changelog
- Se crean `decisiones.md` y `changelog.md`. Se registran las decisiones DEC-001 a DEC-018.
- Se agrega `AGENTS.md` y se actualiza `CLAUDE.md` con la regla: el usuario decide, Claude pregunta y mantiene ambos registros. (DEC-018)

## 2026-11-30 — SPEC 1.0 y skill
- `spec/spec.md` reescrita como versión 1.0: SQL del modelo, contratos de la API, catálogo de errores, 6 casos de cálculo verificados, vencimiento, numeración, emisión, seguridad, frontend, trazabilidad regla → prueba, decisiones D-01 a D-22. (DEC-016)
- Nueva skill `.claude/skills/cotizador-spec/SKILL.md`. (DEC-017)
- Actualizados `spec/README.md`, `.sdd/README.md`, `CLAUDE.md`.

## 2026-11-30 — Adopción del material de referencia y cierre de pendientes
- `relevamiento/relevamiento.md` y `manual-funcional/manual-funcional.md` pasan a ser los de la referencia, versión 1.1. (DEC-007)
- Relevamiento: nueva sección 2.1 con decisiones #36 a #43. Manual: precisiones en 5.1, 5.3, 5.5, C5, S4, Q3, E5, 7.1 y sección de cambios. (DEC-008 a DEC-015)
- `pendientes.md` reescrito: 0 abiertas, 36 cerradas; 9 marcadas ◆ a confirmar con el cliente.
- Archivados en `fuentes/borrador-propio/`: relevamiento, manual y pendientes anteriores.

## 2026-11-30 — SPEC borrador 0.1
- Se copian sin modificar el relevamiento y el manual de referencia a `fuentes/referencia/`.
- Primera `spec/spec.md` (borrador 0.1) y 6 pendientes nuevos (PEN-31 a PEN-36).

## Hasta 2026-11-29 — Armado inicial (historial reconstruido, sin fechas exactas)
- Estructura `.sdd/` y `CLAUDE.md`. (DEC-001, DEC-002)
- Relevamiento funcional en lenguaje claro y manual funcional borrador 0.1 sobre las fuentes originales (email del cliente y Q&A v2). (DEC-003)
- Marco de trabajo reutilizable con plantillas, incluida la historia en formato ticket; sin menciones a imágenes. (DEC-004, DEC-005)
- `pendientes.md` como lista única (30 preguntas). (DEC-006)
- Borrador de email al cliente con las preguntas (no enviado).
