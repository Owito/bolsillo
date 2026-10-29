// Servidor estático mínimo para ver los mockups con sus fuentes locales.
// Chromium bloquea por CORS las fuentes cargadas desde file://, por eso los mockups se sirven por HTTP.
// Uso directo: `npm run servir` y abrir http://localhost:4173/mockups/libreta/inicio.html
import http from 'node:http';
import { readFile } from 'node:fs/promises';
import { extname, join, normalize, resolve, dirname } from 'node:path';
import { fileURLToPath } from 'node:url';

export const RAIZ = resolve(dirname(fileURLToPath(import.meta.url)), '..');

const TIPOS = {
  '.html': 'text/html; charset=utf-8',
  '.css': 'text/css; charset=utf-8',
  '.js': 'text/javascript; charset=utf-8',
  '.mjs': 'text/javascript; charset=utf-8',
  '.json': 'application/json; charset=utf-8',
  '.svg': 'image/svg+xml',
  '.png': 'image/png',
  '.woff2': 'font/woff2',
  '.txt': 'text/plain; charset=utf-8',
};

/** Arranca el servidor sobre docs/diseno. Devuelve { url, cerrar }. */
export function servir(puerto = 0) {
  const servidor = http.createServer(async (req, res) => {
    try {
      const ruta = decodeURIComponent(new URL(req.url, 'http://x').pathname);
      const archivo = normalize(join(RAIZ, ruta));
      if (!archivo.startsWith(RAIZ)) {
        res.writeHead(403).end();
        return;
      }
      const datos = await readFile(archivo);
      res.writeHead(200, { 'content-type': TIPOS[extname(archivo)] ?? 'application/octet-stream' });
      res.end(datos);
    } catch {
      res.writeHead(404).end('No encontrado');
    }
  });
  return new Promise((ok) => {
    servidor.listen(puerto, '127.0.0.1', () => {
      const { port } = servidor.address();
      ok({ url: `http://127.0.0.1:${port}`, cerrar: () => new Promise((c) => servidor.close(c)) });
    });
  });
}

if (process.argv[1] && resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  const { url } = await servir(Number(process.env.PUERTO ?? 4173));
  console.log(`Sirviendo docs/diseno en ${url}`);
  for (const d of ['libreta', 'sereno', 'cartel']) {
    console.log(`  ${url}/mockups/${d}/inicio.html   ${url}/mockups/${d}/registro.html`);
  }
  for (const [nombre, slug] of [['Dirección final (registro)', 'final'], ['Cuenta clara (vigente)', 'cuenta-clara']]) {
    console.log(`  ${nombre}:`);
    for (const p of ['inicio', 'inicio-vacio', 'registro', 'historial', 'categorias', 'resumen']) console.log(`  ${url}/mockups/${slug}/${p}.html`);
  }
}
