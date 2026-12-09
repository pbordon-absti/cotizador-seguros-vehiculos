// Motor de videos 1920x1080 con voz sintetizada (edge-tts), v2.
//
//   node build-video.mjs                  # usa proyecto.json (al lado de este archivo)
//   node build-video.mjs otro-proyecto.json
//
// Tipos de escena ("tipo"):
//   placa    (por defecto) placa con captura en marco de teléfono o navegador + locución.
//   portada  placa a pantalla completa (apertura o cierre) + locución.
//   sesion   uso EN VIVO: el motor abre la aplicación en un navegador, la recorre con un cursor
//            visible y graba la pantalla; cada paso lleva su frase de locución y la voz se
//            sincroniza con las acciones. Ver README.md.
//
// Requisitos: Node 18+, Python 3 con edge-tts, ffmpeg/ffprobe y Chromium de Playwright.
import { execFileSync } from 'node:child_process';
import crypto from 'node:crypto';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';

const scriptDir = path.dirname(fileURLToPath(import.meta.url));
let configPath = path.resolve(process.argv[2] ?? path.join(scriptDir, 'proyecto.json'));

if (!process.argv[2] && !fs.existsSync(configPath)) {
  const ejemplo = path.join(scriptDir, 'proyecto.ejemplo.json');
  if (fs.existsSync(ejemplo)) {
    console.warn('No hay proyecto.json: uso proyecto.ejemplo.json (copialo y editalo para tu proyecto).');
    configPath = ejemplo;
  }
}

const fail = (message) => {
  console.error(`\nERROR: ${message}\n`);
  process.exit(1);
};

if (!fs.existsSync(configPath)) {
  fail(`No encuentro el proyecto: ${configPath}\nCrealo a partir de proyecto.ejemplo.json o pasá la ruta como argumento.`);
}

const root = path.dirname(configPath);

// Notepad y PowerShell escriben UTF-8 con BOM: JSON.parse lo rechaza.
const leerJson = (file) => {
  const texto = fs.readFileSync(file, 'utf8').replace(/^\uFEFF/, '');
  try {
    return JSON.parse(texto);
  } catch (error) {
    return fail(`El proyecto no es JSON válido (${path.basename(file)}): ${error.message}`);
  }
};
const config = leerJson(configPath);
const nombreProyecto = path.basename(configPath, path.extname(configPath));
const work = path.join(root, '.trabajo');

const escenasConfig = Array.isArray(config.escenas) ? config.escenas : [];
if (escenasConfig.length === 0) fail('El proyecto no tiene escenas ("escenas": [...]).');

const escapar = (value) =>
  String(value ?? '').replace(
    /[&<>"']/g,
    (char) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' })[char],
  );
const dormir = (ms) => new Promise((resolve) => setTimeout(resolve, ms));

// ---------------------------------------------------------------------------------------------
// Configuración
// ---------------------------------------------------------------------------------------------
const voz = config.voz ?? 'es-AR-ElenaNeural';
// Una voz más pausada y apenas más grave suena menos "locutor de GPS".
const velocidadVoz = config.velocidadVoz ?? '-4%';
const tonoVoz = config.tonoVoz ?? '+0Hz';
const python = config.python ?? 'python';
const pausaFinal = Number(config.pausaSegundos ?? 1.2); // silencio al terminar una escena
const pausaFrase = Number(config.pausaFraseSegundos ?? 0.45); // silencio entre frases
const pronunciaciones = config.pronunciaciones ?? {};
const marca = { nombre: config.marca?.nombre ?? 'Mi marca', bajada: config.marca?.bajada ?? '' };
const colores = {
  placa: config.colores?.fondoPlaca ?? '#eef2f7',
  fondoA: config.colores?.fondoA ?? '#08213f',
  fondoB: config.colores?.fondoB ?? '#0b2c5a',
  fondoC: config.colores?.fondoC ?? '#16407a',
  acento: config.colores?.acento ?? '#b08d3f',
  acentoClaro: config.colores?.acentoClaro ?? '#d8c08a',
  acentoTexto: config.colores?.acentoTexto ?? '#f1dfb8',
};
const FADE = 0.6;

/** Busca una herramienta: valor del proyecto, variable de entorno, PATH o carpeta conocida. */
function resolverHerramienta(nombre, configurada) {
  if (configurada) return configurada;
  const desdeEntorno = process.env[nombre.toUpperCase()];
  if (desdeEntorno) return desdeEntorno;

  const exe = process.platform === 'win32' ? `${nombre}.exe` : nombre;
  try {
    execFileSync(exe, ['-version'], { stdio: 'ignore' });
    return exe;
  } catch {
    // No está en el PATH: se buscan las instalaciones típicas.
  }

  const candidatos = [];
  const carpetas = [path.join(os.homedir(), 'tools')];
  if (process.env.LOCALAPPDATA) {
    carpetas.push(path.join(process.env.LOCALAPPDATA, 'Microsoft', 'WinGet', 'Packages'));
  }
  for (const carpeta of carpetas) {
    const pila = [carpeta];
    while (pila.length > 0) {
      const actual = pila.pop();
      let entradas = [];
      try {
        entradas = fs.readdirSync(actual, { withFileTypes: true });
      } catch {
        continue;
      }
      for (const entrada of entradas) {
        const ruta = path.join(actual, entrada.name);
        if (entrada.isDirectory() && pila.length < 400 && actual.split(path.sep).length < carpeta.split(path.sep).length + 5) {
          pila.push(ruta);
        } else if (entrada.isFile() && entrada.name.toLowerCase() === exe.toLowerCase()) {
          candidatos.push(ruta);
        }
      }
    }
  }
  candidatos.push(`C:/ffmpeg/bin/${exe}`, `/usr/bin/${nombre}`, `/usr/local/bin/${nombre}`);
  for (const candidato of candidatos) {
    if (fs.existsSync(candidato)) return candidato;
  }
  return fail(
    `No encuentro ${nombre}. Instalá ffmpeg (winget install Gyan.FFmpeg) o poné la ruta en ` +
      `"${nombre}" dentro de ${path.basename(configPath)}.`,
  );
}

const ffmpeg = resolverHerramienta('ffmpeg', config.ffmpeg);
const ffprobe = resolverHerramienta('ffprobe', config.ffprobe);

const salida = path.resolve(root, config.salida ?? 'salida/video.mp4');
const musica = config.musica === null ? null : path.resolve(root, config.musica ?? 'music.wav');
const volumenMusica = Number(config.volumenMusica ?? 0.3);

fs.mkdirSync(path.join(work, 'voz'), { recursive: true });
fs.mkdirSync(path.dirname(salida), { recursive: true });

const ejecutar = (comando, args) => {
  try {
    return execFileSync(comando, args, { maxBuffer: 1 << 28, stdio: ['ignore', 'pipe', 'pipe'] });
  } catch (error) {
    const detalle = error.stderr ? error.stderr.toString().slice(-1500) : error.message;
    return fail(`Falló ${path.basename(comando)}:\n${detalle}`);
  }
};

const duracion = (file) =>
  Number(
    ejecutar(ffprobe, [
      '-v', 'error', '-show_entries', 'format=duration', '-of', 'default=noprint_wrappers=1:nokey=1', file,
    ])
      .toString()
      .trim(),
  );

// ---------------------------------------------------------------------------------------------
// Voz
// ---------------------------------------------------------------------------------------------
const hablar = (texto) =>
  Object.entries(pronunciaciones).reduce((acumulado, [clave, valor]) => acumulado.split(clave).join(valor), texto);

const partirFrases = (texto) =>
  String(texto)
    .split(/(?<=[.!?…])\s+/)
    .map((frase) => frase.trim())
    .filter(Boolean);

/** Genera (o reutiliza del caché) la locución de cada frase. Devuelve archivo y duración. */
function sintetizar(frases) {
  const resultado = [];
  const pendientes = [];
  for (const frase of frases) {
    const dicho = hablar(frase.lee ?? frase.texto);
    const hash = crypto
      .createHash('sha1')
      .update([voz, velocidadVoz, tonoVoz, dicho].join('|'))
      .digest('hex')
      .slice(0, 16);
    const file = path.join(work, 'voz', `${hash}.mp3`);
    if (!fs.existsSync(file) && !pendientes.some((p) => p.out === file)) {
      pendientes.push({ text: dicho, voice: voz, rate: velocidadVoz, pitch: tonoVoz, out: file });
    }
    resultado.push({ file, texto: frase.texto });
  }
  if (pendientes.length > 0) {
    const lista = path.join(work, 'frases.json');
    fs.writeFileSync(lista, JSON.stringify(pendientes), 'utf8');
    console.log(`voz: generando ${pendientes.length} frase(s) con ${voz} (hace falta internet la primera vez)`);
    try {
      execFileSync(python, [path.join(scriptDir, 'voz.py'), lista], { stdio: ['ignore', 'inherit', 'inherit'] });
    } catch {
      fail(
        'No se pudo generar la voz. Revisá que Python tenga edge-tts (python -m pip install edge-tts), ' +
          `que la voz "${voz}" exista (python -m edge_tts --list-voices) y que haya internet.`,
      );
    }
  }
  for (const item of resultado) item.dur = duracion(item.file);
  return resultado;
}

/** Mezcla las frases en una pista de audio con sus tiempos de entrada. */
function construirAudio(items, total, archivo) {
  const entradas = items.flatMap((item) => ['-i', item.file]);
  const partes = items
    .map((item, k) => {
      const ms = Math.round(item.start * 1000);
      return `[${k}:a]aresample=44100,aformat=channel_layouts=stereo,adelay=${ms}|${ms}[a${k}]`;
    })
    .join(';');
  const unir =
    items.length > 1
      ? `${items.map((_, k) => `[a${k}]`).join('')}amix=inputs=${items.length}:normalize=0:dropout_transition=0[m]`
      : '[a0]anull[m]';
  ejecutar(ffmpeg, [
    '-y', '-v', 'error', ...entradas,
    '-filter_complex', `${partes};${unir};[m]apad=whole_dur=${total.toFixed(2)}[aout]`,
    '-map', '[aout]', '-t', total.toFixed(2), '-c:a', 'pcm_s16le', archivo,
  ]);
}

// ---------------------------------------------------------------------------------------------
// Placas HTML
// ---------------------------------------------------------------------------------------------
const img = (relative) => pathToFileURL(path.resolve(root, relative)).href;

const estiloBase = `
  * { box-sizing: border-box; }
  body { margin: 0; font-family: 'Segoe UI', Arial, sans-serif; }
`;

function placaEstandar(escena, index, total) {
  const captura = escena.captura ? path.resolve(root, escena.captura) : null;
  const falta = !captura || !fs.existsSync(captura);
  const aviso = falta
    ? `<div class="placeholder"><strong>Falta la captura</strong><span>${escapar(escena.captura ?? '(sin "captura")')}</span></div>`
    : '';
  const contenido =
    escena.dispositivo === 'phone'
      ? `<div class="phone">${falta ? aviso : `<img src="${img(escena.captura)}" alt="" />`}</div>`
      : `<div class="browser"><div class="bar"><i></i><i></i><i></i><span class="url">${escapar(escena.app)}</span></div>${
          falta ? aviso : `<img src="${img(escena.captura)}" alt="" />`
        }</div>`;
  return `<section class="slide" id="s${index}">
  <div class="left">
    <p class="brand">${escapar(marca.nombre)}<small>${escapar(marca.bajada)}</small></p>
    <div class="rule"></div>
    <p class="kicker">${escapar(escena.kicker)}</p>
    <h1>${escapar(escena.titulo)}</h1>
    <div class="take">${escapar(escena.bajada)}</div>
    <div class="foot"><div class="dots">${Array.from({ length: total }, (_, i) => `<span class="dot ${i === index ? 'on' : ''}"></span>`).join('')}</div>
      <span>${String(index + 1).padStart(2, '0')} / ${String(total).padStart(2, '0')}</span></div>
  </div>
  <div class="stage">${contenido}</div>
</section>`;
}

function placaPortada(escena, index) {
  return `<section class="slide portada" id="s${index}">
  <div class="centro">
    <p class="brand">${escapar(marca.nombre)}<small>${escapar(marca.bajada)}</small></p>
    <div class="rule"></div>
    <p class="kicker">${escapar(escena.kicker)}</p>
    <h1>${escapar(escena.titulo)}</h1>
    <div class="sub">${escapar(escena.bajada)}</div>
  </div>
</section>`;
}

/** Fondo de una escena en vivo: título del capítulo arriba y marco de navegador vacío. */
function marcoVivo(capitulo, index, urlMostrada) {
  return `<section class="slide vivo" id="s${index}">
  <div class="cabecera">
    <div><p class="kicker">${escapar(capitulo.kicker)}</p><h1>${escapar(capitulo.titulo)}</h1></div>
    <p class="brand">${escapar(marca.nombre)}<small>${escapar(marca.bajada)}</small></p>
  </div>
  <div class="ventana"><div class="bar"><i></i><i></i><i></i><span class="url">${escapar(urlMostrada)}</span></div><div class="hueco"></div></div>
</section>`;
}

const estiloPlacas = `${estiloBase}
  .slide { width: 1920px; height: 1080px; display: grid; grid-template-columns: 820px 1fr; background: ${colores.placa}; overflow: hidden; position: relative; }
  .left { background: linear-gradient(160deg, ${colores.fondoA} 0%, ${colores.fondoB} 52%, ${colores.fondoC} 100%); color: #fff; padding: 64px 70px; position: relative; }
  .brand { font-family: Georgia, serif; font-size: 38px; margin: 0; color: #fff; }
  .brand small { display: block; font-family: 'Segoe UI', sans-serif; font-size: 10px; letter-spacing: 5px; color: #cfd9e6; margin-top: 3px; }
  .rule { width: 120px; height: 5px; background: ${colores.acento}; margin: 30px 0; }
  .kicker { font-size: 17px; letter-spacing: 4px; text-transform: uppercase; color: ${colores.acentoClaro}; margin: 0 0 14px; font-weight: 700; }
  h1 { font-family: Georgia, serif; font-size: 62px; line-height: 1.1; margin: 0 0 30px; }
  .take { position: absolute; left: 70px; right: 70px; bottom: 104px; border-left: 4px solid ${colores.acento}; padding-left: 18px; color: ${colores.acentoTexto}; font-size: 22px; line-height: 1.4; font-style: italic; }
  .foot { position: absolute; left: 70px; right: 70px; bottom: 46px; font-size: 14px; color: #b9c7d9; border-top: 1px solid rgb(255 255 255 / 0.18); padding-top: 14px; display: flex; justify-content: space-between; align-items: center; }
  .dots { display: flex; gap: 6px; }
  .dot { width: 18px; height: 4px; border-radius: 2px; background: rgb(255 255 255 / 0.22); }
  .dot.on { background: ${colores.acento}; }
  .stage { display: flex; align-items: center; justify-content: center; padding: 48px 54px; }
  .phone { width: 430px; height: 932px; border: 12px solid #0b1220; border-radius: 56px; overflow: hidden; background: #000; position: relative; box-shadow: 0 40px 90px rgb(8 33 63 / 0.32); }
  .phone img { width: 100%; height: 100%; object-fit: cover; display: block; }
  .phone::after { content: ''; position: absolute; top: 14px; left: 50%; width: 120px; height: 22px; border-radius: 999px; background: #0b1220; transform: translateX(-50%); }
  .browser { width: 1010px; background: #fff; border-radius: 16px; overflow: hidden; box-shadow: 0 40px 90px rgb(8 33 63 / 0.26); }
  .bar { height: 44px; background: #f1f4f8; border-bottom: 1px solid #e3e8ef; display: flex; align-items: center; gap: 8px; padding: 0 16px; }
  .bar i { width: 11px; height: 11px; border-radius: 50%; display: block; }
  .bar i:nth-child(1) { background: #ff5f57; } .bar i:nth-child(2) { background: #febc2e; } .bar i:nth-child(3) { background: #28c840; }
  .url { margin-left: 14px; flex: 1; background: #fff; border: 1px solid #e3e8ef; border-radius: 8px; font-size: 13px; color: #5b6572; padding: 6px 12px; }
  .browser img { width: 100%; height: 620px; object-fit: contain; background: #fff; display: block; }
  .placeholder { width: 100%; height: 100%; min-height: 620px; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 10px; color: #7b8797; background: repeating-linear-gradient(45deg, #f4f7fb, #f4f7fb 18px, #eaf0f7 18px, #eaf0f7 36px); font-size: 22px; text-align: center; padding: 24px; }
  .placeholder strong { font-family: Georgia, serif; font-size: 30px; color: #4d5b6d; }
  .placeholder span { font-size: 16px; color: #8a94a3; }

  .portada { display: flex; align-items: center; justify-content: center; background: linear-gradient(160deg, ${colores.fondoA} 0%, ${colores.fondoB} 52%, ${colores.fondoC} 100%); color: #fff; }
  .portada .centro { width: 1200px; }
  .portada h1 { font-size: 96px; margin: 0 0 26px; }
  .portada .sub { font-size: 32px; line-height: 1.4; color: ${colores.acentoTexto}; font-style: italic; max-width: 1000px; }
  .portada .kicker { font-size: 20px; }

  .vivo { display: block; background: linear-gradient(160deg, ${colores.fondoA} 0%, ${colores.fondoB} 60%, ${colores.fondoC} 100%); color: #fff; }
  .vivo .cabecera { position: absolute; left: 160px; right: 160px; top: 22px; height: 100px; display: flex; justify-content: space-between; align-items: center; }
  .vivo .kicker { font-size: 15px; margin: 0 0 4px; }
  .vivo h1 { font-size: 44px; margin: 0; line-height: 1.05; }
  .vivo .brand { font-size: 26px; text-align: right; }
  .vivo .ventana { position: absolute; left: 160px; top: 128px; width: 1600px; height: 920px; border-radius: 14px 14px 10px 10px; overflow: hidden; background: #fff; box-shadow: 0 30px 80px rgb(0 0 0 / 0.45); }
  .vivo .hueco { height: 876px; background: #fff; }
`;

async function renderizarPlacas(htmls, prefijo) {
  const chromium = await abrirChromium();
  const browser = await chromium.launch();
  const page = await browser.newPage({ viewport: { width: 1920, height: 1080 } });
  const archivo = path.join(work, `${prefijo}.html`);
  fs.writeFileSync(
    archivo,
    `<!doctype html><html lang="es"><head><meta charset="utf-8"><style>${estiloPlacas}</style></head><body>${htmls.join('\n')}</body></html>`,
    'utf8',
  );
  await page.goto(pathToFileURL(archivo).href, { waitUntil: 'networkidle' });
  await page.evaluate(() => document.fonts.ready);
  const salidas = [];
  const slides = await page.locator('.slide').all();
  for (const [index, slide] of slides.entries()) {
    const png = path.join(work, `${prefijo}-${String(index).padStart(2, '0')}.png`);
    await slide.screenshot({ path: png });
    salidas.push(png);
  }
  await browser.close();
  return salidas;
}

let chromiumCache;
async function abrirChromium() {
  if (chromiumCache) return chromiumCache;
  try {
    chromiumCache = (await import('@playwright/test')).chromium;
    return chromiumCache;
  } catch {
    return fail('Falta Playwright. Corré: npm install && npx playwright install chromium');
  }
}

// ---------------------------------------------------------------------------------------------
// Escenas estáticas (placa, portada)
// ---------------------------------------------------------------------------------------------
function normalizarEscena(escena, index) {
  const tipo = escena.tipo ?? 'placa';
  if (tipo === 'sesion') {
    if (!Array.isArray(escena.capitulos) || escena.capitulos.length === 0) {
      fail(`La escena ${index + 1} (sesion) necesita "capitulos".`);
    }
    return { ...escena, tipo };
  }
  const narracion = escena.narracion ?? escena.narration;
  if (!narracion || String(narracion).trim() === '') fail(`La escena ${index + 1} no tiene "narracion".`);
  return {
    tipo,
    kicker: escena.kicker ?? '',
    titulo: escena.titulo ?? escena.title ?? '',
    bajada: escena.bajada ?? escena.take ?? '',
    captura: escena.captura ?? escena.image ?? null,
    dispositivo: escena.dispositivo ?? escena.device ?? 'phone',
    app: escena.app ?? '',
    narracion: String(narracion),
  };
}

const escenas = escenasConfig.map(normalizarEscena);

// "antes": comandos que dejan el sistema en el estado inicial (por ejemplo, base vacía).
for (const paso of Array.isArray(config.antes) ? config.antes : []) {
  console.log(`antes: ${[paso.cmd, ...(paso.args ?? [])].join(' ')}`);
  try {
    execFileSync(paso.cmd, paso.args ?? [], { cwd: path.resolve(root, paso.cwd ?? '.'), stdio: 'inherit' });
  } catch {
    fail(`Falló el paso previo: ${paso.cmd} ${(paso.args ?? []).join(' ')}`);
  }
}

function codificarSegmento(entradaVideo, audio, total, destino, tipoEntrada) {
  ejecutar(ffmpeg, [
    '-y', '-v', 'error', ...tipoEntrada, '-i', entradaVideo, '-i', audio,
    '-t', total.toFixed(2),
    '-filter_complex', '[0:v]scale=1920:1080:flags=lanczos,fps=30,format=yuv420p[v]',
    '-map', '[v]', '-map', '1:a',
    '-c:v', 'libx264', '-preset', 'medium', '-crf', '18',
    '-c:a', 'aac', '-b:a', '192k', '-ar', '44100', '-ac', '2', '-shortest', destino,
  ]);
}

function segmentoEstatico(escena, png, index, subtitulos) {
  const numero = String(index).padStart(2, '0');
  const frases = sintetizar(partirFrases(escena.narracion).map((texto) => ({ texto })));
  let cursor = 0.7;
  const items = frases.map((frase) => {
    const item = { file: frase.file, start: cursor, texto: frase.texto, dur: frase.dur };
    cursor += frase.dur + pausaFrase;
    return item;
  });
  const total = cursor - pausaFrase + pausaFinal;
  const audio = path.join(work, `audio-${numero}.wav`);
  construirAudio(items, total, audio);
  const destino = path.join(work, `segmento-${numero}.mp4`);
  codificarSegmento(png, audio, total, destino, ['-loop', '1', '-framerate', '30']);
  subtitulos.push(...items.map((i) => ({ inicio: i.start, fin: i.start + i.dur, texto: i.texto, escena: index })));
  return { archivo: destino, duracion: total };
}

// ---------------------------------------------------------------------------------------------
// Sesión en vivo
// ---------------------------------------------------------------------------------------------
const CURSOR_JS = `(() => {
  const poner = () => {
    if (document.getElementById('__cursor')) return;
    const estilo = document.createElement('style');
    estilo.textContent = \`
      #__cursor, #__onda { inset: auto; border: 0; padding: 0; background: none; overflow: visible; color: inherit; }
      #__cursor { position: fixed; z-index: 2147483647; left: 0; top: 0; width: 34px; height: 34px; margin: 0; pointer-events: none;
        transform: translate(-6px, -4px); filter: drop-shadow(0 3px 4px rgb(0 0 0 / 0.35)); }
      #__onda { position: fixed; z-index: 2147483646; width: 14px; height: 14px; margin: -7px 0 0 -7px; border-radius: 50%;
        border: 3px solid #0b5cad; pointer-events: none; opacity: 0; }
      #__onda.on { animation: __onda 0.55s ease-out; }
      @keyframes __onda { from { opacity: 0.9; transform: scale(0.6); } to { opacity: 0; transform: scale(4.2); } }
      .__resalte { outline: 4px solid #f5a524 !important; outline-offset: 4px !important; border-radius: 8px;
        transition: outline-color 0.2s; }
    \`;
    document.documentElement.appendChild(estilo);
    const cursor = document.createElement('div');
    cursor.id = '__cursor';
    cursor.innerHTML = '<svg viewBox="0 0 24 24" width="34" height="34"><path d="M4 2 L4 19 L8.6 14.8 L11.6 21.6 L14.6 20.3 L11.6 13.6 L18 13.4 Z" fill="#fff" stroke="#10243a" stroke-width="1.6" stroke-linejoin="round"/></svg>';
    const onda = document.createElement('div');
    onda.id = '__onda';
    onda.setAttribute('popover', 'manual');
    cursor.setAttribute('popover', 'manual');
    document.documentElement.appendChild(onda);
    document.documentElement.appendChild(cursor);
    // Un <dialog> modal vive en la capa superior del navegador y tapa cualquier z-index. Los
    // popovers también van a esa capa y el último en mostrarse queda arriba: se vuelven a mostrar
    // cada vez que se abre un diálogo (y al cargar).
    let sobreDialogo = false;
    const subir = () => {
      for (const el of [onda, cursor]) {
        try { if (el.matches(':popover-open')) el.hidePopover(); el.showPopover(); } catch (e) { /* sin soporte */ }
      }
    };
    subir();
    new MutationObserver(() => {
      const abierto = !!document.querySelector('dialog[open]');
      if (abierto && !sobreDialogo) subir();
      sobreDialogo = abierto;
    }).observe(document, { subtree: true, attributes: true, attributeFilter: ['open'], childList: true });
    const mover = (x, y) => { cursor.style.left = x + 'px'; cursor.style.top = y + 'px'; };
    const guardado = sessionStorage.getItem('__cursor');
    if (guardado) { const [x, y] = guardado.split(','); mover(+x, +y); } else { mover(-60, -60); }
    addEventListener('mousemove', (e) => { mover(e.clientX, e.clientY); sessionStorage.setItem('__cursor', e.clientX + ',' + e.clientY); }, true);
    addEventListener('mousedown', (e) => {
      onda.style.left = e.clientX + 'px'; onda.style.top = e.clientY + 'px';
      onda.classList.remove('on'); void onda.offsetWidth; onda.classList.add('on');
    }, true);
  };
  if (document.documentElement) poner();
  addEventListener('DOMContentLoaded', poner);
  new MutationObserver(poner).observe(document, { childList: true });
})();`;

const suavizado = (t) => (t < 0.5 ? 2 * t * t : 1 - (-2 * t + 2) ** 2 / 2);

async function sesionEnVivo(escena, index, subtitulos) {
  const chromium = await abrirChromium();
  const base = (escena.url ?? 'http://localhost:4200').replace(/\/$/, '');
  const ancho = 1600;
  const alto = 876;
  const lento = Number(escena.velocidad ?? 1); // 1 = normal; 1.3 = más pausado
  // "zoom" agranda la interfaz (como un navegador al 130 %): en un video 1080p se lee mucho mejor.
  // Se hace con CSS sobre <body>; el cursor y la onda cuelgan de <html> y no se agrandan.
  const zoom = Number(escena.zoom ?? 1.3);
  const contextoOpciones = {
    viewport: { width: ancho, height: alto },
    deviceScaleFactor: 1,
    locale: 'es-AR',
    timezoneId: 'America/Argentina/Buenos_Aires',
    colorScheme: 'light',
  };

  // --lang hace que los campos de fecha nativos salgan como dd/mm/aaaa.
  const browser = await chromium.launch({ args: ['--lang=es-AR'] });
  let posicion = { x: -60, y: -60 };

  const preparar = async (page) => {
    page.setDefaultTimeout(20000);
  };

  const sincronizar = async (page) => {
    await page.waitForLoadState('networkidle').catch(() => {});
  };

  const centro = async (page, selector) => {
    const loc = page.locator(selector).first();
    await loc.waitFor({ state: 'visible' });
    await loc.scrollIntoViewIfNeeded();
    const caja = await loc.boundingBox();
    if (!caja) throw new Error(`Sin caja visible: ${selector}`);
    return { loc, x: caja.x + Math.min(caja.width / 2, 120), y: caja.y + caja.height / 2 };
  };

  const moverCursor = async (page, x, y, ms = 750) => {
    const distancia = Math.hypot(x - posicion.x, y - posicion.y);
    const duracionMs = Math.min(1100, Math.max(350, ms * (0.35 + distancia / 1400))) * lento;
    const pasos = Math.max(10, Math.round(duracionMs / 18));
    const desde = { ...posicion };
    for (let i = 1; i <= pasos; i += 1) {
      const e = suavizado(i / pasos);
      await page.mouse.move(desde.x + (x - desde.x) * e, desde.y + (y - desde.y) * e);
      await dormir(duracionMs / pasos);
    }
    posicion = { x, y };
  };

  const resaltar = async (page, selector, ms = 1500) => {
    const loc = page.locator(selector).first();
    await loc.waitFor({ state: 'visible' });
    await loc.scrollIntoViewIfNeeded();
    await loc.evaluate((el) => el.classList.add('__resalte'));
    await dormir(ms);
    await loc.evaluate((el) => el.classList.remove('__resalte')).catch(() => {});
  };

  const accion = async (page, paso) => {
    if (paso.ir !== undefined) {
      await page.goto(paso.ir.startsWith('http') ? paso.ir : `${base}${paso.ir}`, { waitUntil: 'domcontentloaded' });
      await sincronizar(page);
    } else if (paso.clic !== undefined) {
      const { loc, x, y } = await centro(page, paso.clic);
      await moverCursor(page, x, y);
      await dormir(180);
      await loc.click();
      await dormir(250);
    } else if (paso.fecha !== undefined) {
      // Pone una fecha relativa a hoy (en días) en un campo de tipo fecha.
      const { loc, x, y } = await centro(page, paso.fecha);
      await moverCursor(page, x, y);
      await loc.click();
      await dormir(200);
      const d = new Date();
      d.setDate(d.getDate() + Number(paso.dias ?? 0));
      const iso = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
      await loc.fill(iso);
      await dormir(450);
    } else if (paso.limpiar !== undefined) {
      const { loc, x, y } = await centro(page, paso.limpiar);
      await moverCursor(page, x, y);
      await loc.click();
      await dormir(200);
      await loc.fill('');
      await dormir(250);
    } else if (paso.escribir !== undefined) {
      const { loc, x, y } = await centro(page, paso.escribir);
      await moverCursor(page, x, y);
      await loc.click();
      await dormir(200);
      await loc.pressSequentially(String(paso.texto), { delay: Number(paso.demora ?? 85) });
    } else if (paso.elegir !== undefined && (await page.locator(paso.elegir).first().evaluate((el) => el.tagName)) === 'NX-DROPDOWN') {
      // Lista desplegable de Aquila: se abre el panel, se ve la lista y se hace clic en la opción.
      const { loc, x, y } = await centro(page, paso.elegir);
      await moverCursor(page, x, y);
      await dormir(250);
      await loc.click();
      await dormir(900);
      const opcion = page.getByRole('option', { name: String(paso.etiqueta ?? paso.valor), exact: true });
      await opcion.waitFor({ state: 'visible' });
      const caja = await opcion.boundingBox();
      if (caja) await moverCursor(page, caja.x + caja.width / 2, caja.y + caja.height / 2);
      await dormir(700);
      await opcion.click();
      await dormir(600);
    } else if (paso.elegir !== undefined) {
      const { loc, x, y } = await centro(page, paso.elegir);
      await moverCursor(page, x, y);
      await dormir(200);
      await loc.focus();
      await dormir(250);
      await loc.selectOption(paso.etiqueta !== undefined ? { label: String(paso.etiqueta) } : String(paso.valor));
      await dormir(450);
    } else if (paso.mover !== undefined) {
      const { x, y } = await centro(page, paso.mover);
      await moverCursor(page, x, y);
    } else if (paso.resaltar !== undefined) {
      await resaltar(page, paso.resaltar, Number(paso.ms ?? 1500));
    } else if (paso.esperar !== undefined) {
      await dormir(Number(paso.esperar));
    } else if (paso.esperarVisible !== undefined) {
      await page.locator(paso.esperarVisible).first().waitFor({ state: 'visible' });
    } else if (paso.esperarTexto !== undefined) {
      await page.getByText(paso.esperarTexto, { exact: false }).first().waitFor({ state: 'visible' });
    } else if (paso.scroll !== undefined) {
      if (typeof paso.scroll === 'number') {
        await page.mouse.wheel(0, paso.scroll);
      } else {
        await page.locator(paso.scroll).first().scrollIntoViewIfNeeded();
      }
      await dormir(500);
    } else {
      throw new Error(`Acción desconocida: ${JSON.stringify(paso)}`);
    }
  };

  // 1) Precalentamiento sin grabar: el servidor de desarrollo recarga la página la primera vez que
  //    carga cada ruta; así esa recarga no sale en el video.
  if (Array.isArray(escena.precalentar) && escena.precalentar.length > 0) {
    console.log('sesión: precalentando rutas (sin grabar)');
    const ctx = await browser.newContext(contextoOpciones);
    const page = await ctx.newPage();
    await preparar(page);
    for (const paso of escena.precalentar) {
      if (paso.ir !== undefined || paso.escribir !== undefined || paso.clic !== undefined) {
        try {
          await accion(page, paso);
        } catch (error) {
          console.warn(`  precalentar: ${JSON.stringify(paso)} -> ${error.message.split('\n')[0]}`);
        }
      } else if (paso.esperar !== undefined) {
        await dormir(Number(paso.esperar));
      }
    }
    await ctx.close();
  }

  // 2) Locuciones de toda la sesión, antes de grabar, para conocer cada duración.
  const capitulos = escena.capitulos.map((capitulo) => ({
    ...capitulo,
    pasos: capitulo.pasos.map((paso) => ({ ...paso })),
  }));
  const todos = capitulos.flatMap((capitulo) => capitulo.pasos);
  const frasesPasos = todos.filter((paso) => paso.dice);
  const sintetizadas = sintetizar(frasesPasos.map((paso) => ({ texto: paso.dice, lee: paso.lee })));
  frasesPasos.forEach((paso, k) => {
    paso.audio = sintetizadas[k];
  });

  // 3) Grabación.
  const dirVideo = path.join(work, 'video');
  fs.rmSync(dirVideo, { recursive: true, force: true });
  fs.mkdirSync(dirVideo, { recursive: true });
  const ctx = await browser.newContext({ ...contextoOpciones, recordVideo: { dir: dirVideo, size: { width: ancho, height: alto } } });
  await ctx.addInitScript(CURSOR_JS);
  if (zoom !== 1) {
    // Los paneles flotantes (listas de Aquila) cuelgan de <body>: se compensa el zoom del contenedor y se
    // agranda el panel por dentro, para que queden alineados con su campo y con el mismo tamaño de letra.
    await ctx.addInitScript(`(() => { const z = () => { const e = document.createElement('style'); e.textContent = 'body { zoom: ${zoom}; } .cdk-overlay-container { zoom: ${1 / zoom}; } .cdk-overlay-pane .nx-dropdown__panel { zoom: ${zoom}; width: calc(100% / ${zoom}); }'; (document.head || document.documentElement).appendChild(e); }; if (document.head) z(); else addEventListener('DOMContentLoaded', z); })();`);
  }
  const antes = Date.now();
  const page = await ctx.newPage();
  await preparar(page);
  const t0 = Date.now();
  const delta = (t0 - antes) / 1000;
  const ahora = () => (Date.now() - t0) / 1000 + delta;

  await page.goto(`${base}${escena.inicio ?? '/'}`, { waitUntil: 'domcontentloaded' });
  await sincronizar(page);
  await dormir(Number(escena.esperaInicial ?? 900));

  const items = [];
  const marcas = [];
  for (const [c, capitulo] of capitulos.entries()) {
    marcas.push({ indice: c, desde: c === 0 ? 0 : ahora() });
    console.log(`  capítulo ${c + 1}/${capitulos.length}: ${capitulo.titulo}`);
    for (const paso of capitulo.pasos) {
      const acciones = Array.isArray(paso.haz) ? paso.haz : [];
      const accionesPrimero = paso.orden === 'acciones-primero';
      const retraso = Number(paso.retraso ?? 0.5) * 1000;
      const correr = async () => {
        for (const a of acciones) {
          try {
            await accion(page, a);
          } catch (error) {
            console.warn(`  ! acción fallida ${JSON.stringify(a)}: ${error.message.split('\n')[0]}`);
          }
        }
      };
      if (accionesPrimero) {
        await correr();
        if (paso.audio) {
          const inicio = ahora() + 0.25;
          items.push({ file: paso.audio.file, start: inicio, texto: paso.dice, dur: paso.audio.dur });
          await dormir(Math.max(0, (inicio + paso.audio.dur + pausaFrase - ahora()) * 1000));
        }
      } else {
        const inicio = ahora();
        if (paso.audio) items.push({ file: paso.audio.file, start: inicio, texto: paso.dice, dur: paso.audio.dur });
        const finVoz = paso.audio ? inicio + paso.audio.dur + pausaFrase : inicio;
        await dormir(paso.audio ? retraso : 0);
        await correr();
        await dormir(Math.max(0, (finVoz - ahora()) * 1000));
      }
    }
  }
  await dormir(Number(escena.esperaFinal ?? 800));
  const total = ahora() + pausaFinal - 0.8;
  const video = page.video();
  await ctx.close();
  const webm = await video.path();
  await browser.close();

  // 4) Marcos (un fondo por capítulo) y composición.
  const marcosPng = await renderizarPlacas(
    capitulos.map((capitulo, c) => marcoVivo(capitulo, c, `${base.replace(/^https?:\/\//, '')}`)),
    `marco-${String(index).padStart(2, '0')}`,
  );
  const numero = String(index).padStart(2, '0');
  const audio = path.join(work, `audio-${numero}.wav`);
  construirAudio(items, total, audio);

  const entradas = ['-i', webm];
  for (const png of marcosPng) entradas.push('-loop', '1', '-framerate', '30', '-t', total.toFixed(2), '-i', png);
  entradas.push('-i', audio);
  let grafo = `[1:v]format=yuv420p[b0];`;
  for (let c = 1; c < capitulos.length; c += 1) {
    grafo += `[b${c - 1}][${c + 1}:v]overlay=enable='gte(t,${marcas[c].desde.toFixed(2)})'[b${c}];`;
  }
  grafo += `[0:v]fps=30,scale=${ancho}:${alto}:flags=lanczos,format=yuv420p[vivo];`;
  grafo += `[b${capitulos.length - 1}][vivo]overlay=160:172:eof_action=repeat,format=yuv420p[v]`;
  const destino = path.join(work, `segmento-${numero}.mp4`);
  ejecutar(ffmpeg, [
    '-y', '-v', 'error', ...entradas,
    '-filter_complex', grafo, '-map', '[v]', '-map', `${marcosPng.length + 1}:a`,
    '-t', total.toFixed(2),
    '-c:v', 'libx264', '-preset', 'medium', '-crf', '18',
    '-c:a', 'aac', '-b:a', '192k', '-ar', '44100', '-ac', '2', destino,
  ]);
  subtitulos.push(...items.map((i) => ({ inicio: i.start, fin: i.start + i.dur, texto: i.texto, escena: index })));
  return { archivo: destino, duracion: total };
}

// ---------------------------------------------------------------------------------------------
// Armado
// ---------------------------------------------------------------------------------------------
const htmlsEstaticos = [];
const indiceEstatico = new Map();
escenas.forEach((escena, index) => {
  if (escena.tipo === 'sesion') return;
  indiceEstatico.set(index, htmlsEstaticos.length);
  htmlsEstaticos.push(escena.tipo === 'portada' ? placaPortada(escena, index) : placaEstandar(escena, index, escenas.length));
});
const pngsEstaticos = htmlsEstaticos.length > 0 ? await renderizarPlacas(htmlsEstaticos, `placa-${nombreProyecto}`) : [];
console.log(`placas: ${pngsEstaticos.length}, escenas: ${escenas.length}`);

const segmentos = [];
const subtitulosPorEscena = [];
for (const [index, escena] of escenas.entries()) {
  const subs = [];
  console.log(`escena ${index + 1}/${escenas.length} (${escena.tipo})`);
  const segmento =
    escena.tipo === 'sesion'
      ? await sesionEnVivo(escena, index, subs)
      : segmentoEstatico(escena, pngsEstaticos[indiceEstatico.get(index)], index, subs);
  segmentos.push(segmento);
  subtitulosPorEscena.push(subs);
  console.log(`  -> ${segmento.duracion.toFixed(1)} s`);
}

// Une con fundidos (video y audio).
let unido;
if (segmentos.length === 1) {
  unido = segmentos[0].archivo;
} else {
  const entradas = segmentos.flatMap((s) => ['-i', s.archivo]);
  let grafo = '';
  let videoPrevio = '0:v';
  let audioPrevio = '0:a';
  let offset = segmentos[0].duracion - FADE;
  for (let index = 1; index < segmentos.length; index += 1) {
    grafo +=
      `[${videoPrevio}][${index}:v]xfade=transition=fade:duration=${FADE}:offset=${offset.toFixed(2)}[v${index}];` +
      `[${audioPrevio}][${index}:a]acrossfade=d=${FADE}:c1=tri:c2=tri[a${index}];`;
    videoPrevio = `v${index}`;
    audioPrevio = `a${index}`;
    offset += segmentos[index].duracion - FADE;
  }
  unido = path.join(work, 'narrado.mp4');
  ejecutar(ffmpeg, [
    '-y', '-v', 'error', ...entradas, '-filter_complex', grafo.replace(/;$/, ''),
    '-map', `[${videoPrevio}]`, '-map', `[${audioPrevio}]`,
    '-pix_fmt', 'yuv420p', '-profile:v', 'high',
    '-c:v', 'libx264', '-preset', 'medium', '-crf', '18',
    '-c:a', 'aac', '-b:a', '192k', '-ar', '44100', '-ac', '2', unido,
  ]);
}
const total = duracion(unido);

// Voz: filtro suave (graves de ruido fuera, compresión leve) y volumen parejo; música con "ducking".
const filtroVoz = 'highpass=f=70,acompressor=threshold=-20dB:ratio=2.5:attack=8:release=120:makeup=2';
if (musica && fs.existsSync(musica)) {
  ejecutar(ffmpeg, [
    '-y', '-v', 'error', '-i', unido, '-i', musica,
    '-filter_complex',
    `[0:a]${filtroVoz},asplit=2[voz][guia];` +
      `[1:a]atrim=0:${total.toFixed(2)},asetpts=PTS-STARTPTS,volume=${volumenMusica},afade=t=in:st=0:d=2,afade=t=out:st=${(total - 3).toFixed(2)}:d=3[m];` +
      `[m][guia]sidechaincompress=threshold=0.02:ratio=10:attack=30:release=700[bajada];` +
      `[voz][bajada]amix=inputs=2:duration=first:dropout_transition=0:normalize=0,loudnorm=I=-16:TP=-1.5:LRA=9[a]`,
    '-map', '0:v', '-map', '[a]', '-pix_fmt', 'yuv420p', '-profile:v', 'high', '-c:v', 'libx264', '-preset', 'medium', '-crf', '18',
    '-c:a', 'aac', '-b:a', '192k', '-ar', '48000', '-ac', '2', '-movflags', '+faststart', salida,
  ]);
} else {
  if (musica) console.warn(`Sin música: no existe ${path.relative(root, musica)} ("npm run musica" la genera).`);
  ejecutar(ffmpeg, [
    '-y', '-v', 'error', '-i', unido,
    '-filter_complex', `[0:a]${filtroVoz},loudnorm=I=-16:TP=-1.5:LRA=9[a]`,
    '-map', '0:v', '-map', '[a]', '-pix_fmt', 'yuv420p', '-profile:v', 'high', '-c:v', 'libx264', '-preset', 'medium', '-crf', '18',
    '-c:a', 'aac', '-b:a', '192k', '-ar', '48000', '-ac', '2', '-movflags', '+faststart', salida,
  ]);
}

// Subtítulos (.srt) con los tiempos reales de cada frase en el video final.
const formatoTiempo = (segundos) => {
  const ms = Math.max(0, Math.round(segundos * 1000));
  const p = (n, l = 2) => String(n).padStart(l, '0');
  return `${p(Math.floor(ms / 3600000))}:${p(Math.floor(ms / 60000) % 60)}:${p(Math.floor(ms / 1000) % 60)},${p(ms % 1000, 3)}`;
};
let inicioEscena = 0;
const lineas = [];
let n = 1;
segmentos.forEach((segmento, index) => {
  for (const sub of subtitulosPorEscena[index]) {
    lineas.push(`${n}\n${formatoTiempo(inicioEscena + sub.inicio)} --> ${formatoTiempo(inicioEscena + sub.fin)}\n${sub.texto}\n`);
    n += 1;
  }
  inicioEscena += segmento.duracion - FADE;
});
const srt = salida.replace(/\.mp4$/i, '.srt');
fs.writeFileSync(srt, lineas.join('\n'), 'utf8');

console.log(`LISTO: ${salida} - ${(fs.statSync(salida).size / 1024 / 1024).toFixed(1)} MB, ${total.toFixed(0)} s`);
console.log(`Subtítulos: ${srt}`);
