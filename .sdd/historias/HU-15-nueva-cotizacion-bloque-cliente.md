# HU-15 — Nueva cotización: bloque Cliente

**Reglas del manual que cubre:** C1, C2, C6, Manual 5.2
**Tipo:** Frontend
**Estado:** implementada (etapa 4)
**Ejemplo / referencia de prueba:** CA-FE-03 (DNI 99999999 no existe)

## Objetivo
Construir el Bloque 1 de `/cotizaciones/nueva`: buscar el cliente por tipo y número de documento, mostrar sus datos en solo lectura y bloquear el resto del formulario si no existe.

## Sistema involucrado
- Angular 20: `features/cotizaciones/nueva` (`frontend.md` 1)
- `GET /clientes` (HU-02)

## Mapeo de datos (origen -> destino)
- Tipo de documento (DNI/CUIT) y número -> `tipoDocumento` y `numero`
- Persona: `nombre`, `apellido`, `fechaNacimiento`, `edad`; empresa: `razonSocial`
- Ambos: `email`, `telefono`, `domicilio`, `localidad`, `provincia`

## Parámetros
- Tipo de documento (obligatorio)
- Número de documento (obligatorio)

## Respuestas posibles
- Éxito: muestra los datos y habilita los bloques 2 y 3
- 404: "Cliente no encontrado" y los bloques 2 y 3 quedan deshabilitados
- 400 `DOCUMENTO_INVALIDO`: "El número de documento no es válido"

## Consideraciones
- Los datos del cliente no se pueden modificar desde acá (C6).
- Una empresa no muestra nacimiento ni edad.
- El mensaje de error se muestra tal como llega de la API.

## Criterios de aceptación
- **Cliente encontrado, inexistente y empresa:** CA-FE-03, CA-FE-04, CA-FE-05
- Los textos que muestra la pantalla son los del manual (sección 9), sin reescribirlos.
- Los criterios listados están definidos con datos y fechas fijos en `../spec/criterios-de-aceptacion.md`; cada uno es un test automático y esta historia se da por hecha cuando pasan todos.
