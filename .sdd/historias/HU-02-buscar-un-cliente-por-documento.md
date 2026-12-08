# HU-02 — Buscar un cliente por documento

**Reglas del manual que cubre:** C1, C2, C3, C4, C6, C7
**Tipo:** Backend
**Estado:** implementada (etapa 4)
**Ejemplo / referencia de prueba:** CA-CLI-01 (DNI 30123456, Lucía Fernández)

## Objetivo
Exponer `GET /clientes` para buscar un cliente existente por tipo y número de documento y devolver sus datos en solo lectura, con localidad y zona.

## Sistema involucrado
- Módulo `cliente` (`backend.md` 2.1)
- Tablas `cliente`, `ubicacion`, `zona`

## Mapeo de datos (origen -> destino)
- `cliente.nombre`, `apellido`, `razon_social`, `fecha_nacimiento`, `email`, `telefono`, `domicilio`, `codigo_postal` -> mismos campos de la respuesta (camelCase)
- `ubicacion.localidad` -> `localidad`; `ubicacion.provincia` -> `provincia`; `ubicacion.zona_codigo` -> `zona`
- `fecha_nacimiento` + fecha de hoy (Clock) -> `edad` (años cumplidos; nulo para empresas)
- Se descartan: ids de ubicación y cualquier campo interno

## Parámetros
- `tipoDocumento` (query, obligatorio): `DNI` o `CUIT`
- `numero` (query, obligatorio): DNI de 7 u 8 dígitos; CUIT de 11 dígitos con o sin guiones

## Respuestas posibles
- 200: datos del cliente
- 400 `DOCUMENTO_INVALIDO`: formato incorrecto (DNI no numérico o de largo inválido; CUIT con dígito verificador incorrecto)
- 400 `CAMPO_OBLIGATORIO`: falta un parámetro
- 401 `NO_AUTENTICADO`
- 404 `CLIENTE_NO_ENCONTRADO`: no existe el cliente

## Consideraciones
- DNI identifica persona y CUIT empresa (C2). El CUIT se normaliza a 11 dígitos antes de buscar.
- Algoritmo del dígito verificador: `backend.md` 3 (D-13).
- No existe ninguna ruta que modifique clientes (C6).
- La zona del cliente determina el factor geográfico (C7); acá solo se informa.
- Contrato: `api.md` 2.

## Criterios de aceptación
- **Camino feliz y mapeo:** CA-CLI-01, CA-CLI-03, CA-CLI-05, CA-CLI-09, CA-CLI-12, CA-CLI-13
- **Formato de documento:** CA-CLI-04, CA-CLI-06, CA-CLI-07, CA-CLI-08, CA-CLI-10, CA-CLI-11
- **Cliente inexistente:** CA-CLI-02
- **Edad al día:** CA-CLI-14, CA-CLI-15
- **Sin escritura (C6):** CA-CLI-16
- Cada error de "Respuestas posibles" devuelve el código indicado, con el mensaje exacto del manual (`api.md` 4).
- Los criterios listados están definidos con datos y fechas fijos en `../spec/criterios-de-aceptacion.md`; cada uno es un test automático y esta historia se da por hecha cuando pasan todos.
