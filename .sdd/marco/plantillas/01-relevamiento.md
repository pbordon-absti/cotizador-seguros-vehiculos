# Relevamiento — <NOMBRE DEL PROYECTO>

**Cliente:** <cliente / área>
**Fecha:** <dd/mm/aaaa>
**Estado:** borrador | con pendientes | validado

> Este documento cuenta **qué se decidió**, en lenguaje del negocio. No explica cómo se construye. Cada punto indica su fuente. Lo que nadie definió no se completa: va a Pendientes.

## 1. Qué se quiere lograr
<una o dos frases>

## 2. Qué entra y qué no
**Entra:**
- <ítem> (<fuente>)

**No entra:**
- <ítem> (<fuente>)

## 3. Quién lo usa
- <rol>: qué puede hacer y qué ve (<fuente>)

## 4. Qué se decidió, por tema
### 4.x <Tema>
- <decisión en una oración> (<fuente>)

## 5. Lo técnico que ya pidió el cliente
Insumo para la SPEC; no va al manual.
- <tecnología / restricción> (<fuente>)

## 6. Preguntas pendientes
Viven en `../pendientes.md` (lista única). Acá solo se resumen las más importantes.

## 7. ¿Se puede pasar al manual funcional?
| Condición | Estado |
|---|---|
| Lo revisó y aprobó alguien del negocio | |
| No quedan preguntas abiertas ni supuestos | |
| Lo que queda fuera de alcance está escrito | |
| El texto no tiene tecnología | |

**Fuentes:** <lista de archivos / documentos>

---
Reglas de uso
- Fuente = "Email", ID de pregunta (C3) o nombre de documento. Sin fuente no es una decisión.
- Si dos fuentes se contradicen, va a Pendientes, no se elige en silencio.
- Una decisión que cambia se corrige acá primero.
