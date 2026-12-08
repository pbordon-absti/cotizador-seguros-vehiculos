// Genera src/environments/environment.ts a partir de .env (o .env.example si no existe).
// Solo valores públicos (URL de la API). Sin dependencias extra.
import { existsSync, readFileSync, writeFileSync, mkdirSync } from 'node:fs';
import { dirname, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const raiz = resolve(dirname(fileURLToPath(import.meta.url)), '..');
const origen = ['.env', '.env.example'].map((f) => resolve(raiz, f)).find(existsSync);
const valores = {};
if (origen) {
  for (const linea of readFileSync(origen, 'utf8').split(/\r?\n/)) {
    const m = linea.match(/^\s*([A-Z_][A-Z0-9_]*)\s*=\s*(.*?)\s*$/);
    if (m) valores[m[1]] = m[2].replace(/^(['"])(.*)\1$/, '$2');
  }
}
const apiUrl = valores.API_URL || 'http://localhost:8080';
const destino = resolve(raiz, 'src/environments/environment.ts');
mkdirSync(dirname(destino), { recursive: true });
writeFileSync(
  destino,
  `// Archivo generado por scripts/generar-env.mjs. No editar a mano.\nexport const environment = {\n  apiUrl: ${JSON.stringify(apiUrl)},\n};\n`,
);
console.log(`environment.ts generado (API_URL=${apiUrl}, origen: ${origen ?? 'valor por defecto'})`);
