# Motor de videos con voz sintetizada

Paquete autónomo para armar videos **1920×1080 (30 fps)** a partir de capturas de pantalla:
placas de presentación, zoom de la captura en un marco de teléfono o navegador, **locución en
español rioplatense** y música suave de fondo. Es el motor que usa Reims para sus videos internos,
generalizado para cualquier proyecto.

El video se arma solo: cada escena dura lo que dura su locución, las escenas se unen con fundidos y
al final se mezcla la música muy abajo de la voz.

## Requisitos (una sola vez)

| Herramienta | Para qué | Cómo se instala |
| --- | --- | --- |
| Node 18+ | corre el motor | https://nodejs.org |
| Python 3 | genera la voz y la música | https://python.org |
| ffmpeg / ffprobe | corta y une el video | `winget install Gyan.FFmpeg` |
| Chromium de Playwright | captura las placas | lo baja `instalar.ps1` |

## Instalación

En esta carpeta:

```powershell
powershell -ExecutionPolicy Bypass -File .\instalar.ps1
```

Eso instala Playwright + Chromium, `edge-tts` y `numpy`, y genera `music.wav`. Si preferís a mano:

```powershell
npm install
npx playwright install chromium
python -m pip install edge-tts numpy
python .\make-music.py
```

> `edge-tts` usa las voces de Microsoft: **la primera vez necesita internet**. Después el video se
> renderiza local.

## Uso

1. Copiá `proyecto.ejemplo.json` como `proyecto.json` y editalo.
2. Poné las capturas en `capturas/` (PNG o JPG, 1080 px de ancho o más).
3. Generá el video:

```powershell
npm run video
```

o doble clic en **`generar-video.cmd`**.

El resultado queda en `salida/`. Las placas, la voz y los cortes intermedios quedan en `.trabajo/`
(se pueden borrar: se regeneran).

Sin `proyecto.json`, el motor usa `proyecto.ejemplo.json` para que puedas probar de una.

## El archivo del proyecto

```json
{
  "salida": "salida/mi-video.mp4",
  "voz": "es-AR-ElenaNeural",
  "musica": "music.wav",
  "volumenMusica": 0.16,
  "pausaSegundos": 1.4,
  "marca": { "nombre": "Mi marca", "bajada": "PRODUCTOS · SERVICIOS" },
  "colores": {
    "fondoPlaca": "#eef2f7",
    "fondoA": "#08213f",
    "fondoB": "#0b2c5a",
    "fondoC": "#16407a",
    "acento": "#b08d3f",
    "acentoClaro": "#d8c08a",
    "acentoTexto": "#f1dfb8"
  },
  "escenas": [
    {
      "kicker": "Paso 1",
      "titulo": "Abrí la aplicación",
      "bajada": "Ingresá con tu usuario y contraseña.",
      "captura": "capturas/01-ingreso.png",
      "dispositivo": "phone",
      "app": "app.mimarca.com",
      "narracion": "Texto que se escucha en esta escena."
    }
  ]
}
```

| Campo | Qué hace |
| --- | --- |
| `salida` | Ruta del MP4, relativa a esta carpeta. |
| `voz` | Voz de `edge-tts`. Por defecto `es-AR-ElenaNeural`. |
| `musica` | WAV de fondo. Si no existe, el video sale sin música. `null` para no usarla. |
| `volumenMusica` | Volumen de la música (0.16 = bien abajo de la voz). |
| `pausaSegundos` | Silencio después de cada locución (1.4 s). |
| `marca`, `colores` | Nombre, bajada y paleta de la placa. |
| `escenas[]` | Una placa + su locución. |
| `escenas[].captura` | Imagen relativa a la carpeta del proyecto. Si falta, se dibuja un recuadro "Falta la captura". |
| `escenas[].dispositivo` | `phone` (marco de teléfono) o `desktop` (marco de navegador). |
| `escenas[].app` | Texto de la barra de URL en el marco de navegador. |
| `escenas[].narracion` | Lo que se locuta. La duración de la escena sale de acá. |

También acepta los nombres en inglés (`title`, `take`, `image`, `device`, `narration`).

## Novedades de la v2: uso en vivo

Además de placas con capturas, el motor puede **grabar la aplicación funcionando**: abre un
navegador, la recorre con un cursor visible (con onda al hacer clic), escribe con ritmo humano y
sincroniza cada paso con su frase de locución. Todo el recorrido sale en un solo video con un
título por capítulo. Ejemplo completo: `proyecto.cotizador.json`.

```powershell
node build-video.mjs proyecto.cotizador.json
```

### Tipos de escena (`tipo`)

| Tipo | Qué es |
| --- | --- |
| `placa` | (por defecto) captura en marco de teléfono o navegador + locución. |
| `portada` | Placa a pantalla completa para abrir o cerrar. Usa `kicker`, `titulo`, `bajada`, `narracion`. |
| `sesion` | Uso en vivo. Campos: `url`, `inicio`, `zoom` (1.3), `velocidad` (1.1 = más pausado), `precalentar`, `capitulos`. |

Cada capítulo tiene `kicker`, `titulo` y `pasos`. Cada paso lleva una frase (`dice`) y las acciones
(`haz`) que se hacen mientras se la escucha:

| Acción | Qué hace |
| --- | --- |
| `{"ir": "/ruta"}` | Abre una página de la aplicación. |
| `{"clic": "selector"}` | Mueve el cursor y hace clic. |
| `{"escribir": "selector", "texto": "...", "demora": 85}` | Escribe tecla por tecla. |
| `{"limpiar": "selector"}` | Vacía un campo (antes de volver a escribir en él). |
| `{"fecha": "selector", "dias": -1}` | Pone en un campo de fecha el día de hoy más `dias` (puede ser negativo). |
| `{"elegir": "selector", "etiqueta": "..."}` | Elige una opción de una lista (o `"valor"`). |
| `{"mover": "selector"}` | Lleva el cursor sin hacer clic. |
| `{"resaltar": "selector", "ms": 2000}` | Marca un elemento con un recuadro naranja. |
| `{"scroll": "selector"}` o `{"scroll": 400}` | Desplaza la página. |
| `{"esperarVisible": "selector"}`, `{"esperarTexto": "..."}`, `{"esperar": ms}` | Esperas. |

Otras claves del paso: `lee` (cómo se pronuncia, si difiere de lo que se muestra: por ejemplo los
importes escritos en palabras) y `orden: "acciones-primero"` (primero se hace y después se habla).
Los selectores son los de Playwright (CSS, `text=...`, `button:has-text('X')`).

### Voz más natural

- Voz `es-AR-ElenaNeural`, apenas más lenta (`velocidadVoz: "-4%"`) y con **cada frase sintetizada
  por separado**, con pausas entre frases (`pausaFraseSegundos`).
- `pronunciaciones`: reemplazos globales para lo que la voz lee mal (siglas, códigos).
- Las frases se guardan en un caché (`.trabajo/voz/`): si cambiás una sola, solo esa se vuelve a generar.
- Mezcla: filtro y compresión suave de la voz, música que **baja sola cuando hay voz** y volumen
  final parejo (-16 LUFS).
- Genera además un archivo `.srt` con los subtítulos y sus tiempos reales.

### Antes de grabar

- `antes`: comandos que dejan el sistema en el estado inicial (en el cotizador: base vacía).
- `precalentar` (dentro de la sesión): recorre las rutas sin grabar para que el servidor de
  desarrollo no recargue la página delante de la cámara.
- Al grabar se usa `--lang=es-AR`, para que los campos de fecha salgan como dd/mm/aaaa.

> `edge-tts` envía el texto de la locución a un servicio de Microsoft para sintetizarlo: no pongas
> datos personales reales en las frases.

## Otros comandos

```powershell
node build-video.mjs otro-proyecto.json   # otro proyecto, sin tocar el principal
npm run musica                            # regenera music.wav (7 minutos)
python .\make-music.py --duracion 300     # música de 5 minutos
python -m edge_tts --list-voices          # ver todas las voces (filtrá "es-AR")
```

## Problemas comunes

- **"No encuentro ffmpeg"**: instalalo con `winget install Gyan.FFmpeg` o poné la ruta en
  `"ffmpeg"` / `"ffprobe"` dentro de `proyecto.json`.
- **"No se pudo generar la voz"**: falta `edge-tts` (`python -m pip install edge-tts`), la voz no
  existe o no hay internet.
- **"Falta Playwright"**: `npm install && npx playwright install chromium`.
- **El texto se ve borroso o la captura queda cortada**: usá capturas de 1080 px o más de ancho;
  el motor escala al tamaño de la placa sin deformar (`object-fit`).
- **La música no entra**: `npm run musica`, o poné `"musica": null` para omitirla.

## Moverlo a otra PC

La carpeta es autónoma: copiala completa (incluida `node_modules`, o corré `instalar.ps1` en la PC
nueva). En otra máquina hacen falta Node, Python, ffmpeg y Playwright/Chromium.
