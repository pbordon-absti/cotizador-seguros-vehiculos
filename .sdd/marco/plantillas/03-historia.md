# HU-<nn> — <Título: acción + objeto>

**Reglas del manual que cubre:** <códigos, ej. TEMA-01, TEMA-02>
**Estado:** borrador | lista | en desarrollo | hecha
**Ejemplo / referencia de prueba:** <URL o caso en el ambiente de pruebas, si existe>

## Objetivo
<qué se expone o construye, en una o dos frases>

## Sistema involucrado
- <sistema, servicio o API> y qué se usa de él

## Mapeo de datos (origen -> destino)
- <campo origen> -> <campo destino>
- Se descartan: <campos que no se llevan>

## Parámetros
- <nombre> (<dónde: header, query, body>, obligatorio | opcional, por defecto <valor>): <qué hace>

## Respuestas posibles
- <código>: <condición>

## Consideraciones
- <comportamientos, orden, limitaciones conocidas, referencias a diccionarios o contratos>
- <preguntas abiertas, con su identificador, ej. P-1>

## Criterios de aceptación
- <criterio verificable con un test>
- Cada error de "Respuestas posibles" devuelve el código indicado.
- Desplegado en <ambiente> y responde según los criterios anteriores.

---
Reglas de uso
- Las secciones Mapeo, Parámetros y Respuestas aplican si hay API o integración; si la historia es de otro tipo (pantalla, cálculo), se omiten o se adaptan.
- Todo dato debe tener origen: regla del manual, contrato del sistema externo o decisión registrada. Sin origen va a Consideraciones como pregunta abierta.
- Los valores de ejemplo se escriben tal como figuran en la fuente.
- Una historia que no apunta a una regla del manual está inventando requisitos.
