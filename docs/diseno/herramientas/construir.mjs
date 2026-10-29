// Construye los mockups y la documentación de tokens a partir de tokens/<direccion>.json.
// Una sola fuente de verdad: el JSON. Este script:
//   1. Genera las variables CSS (claro y oscuro), las clases tipográficas y los @font-face,
//      y los inyecta en cada mockups/<direccion>/*.html junto con su estilo.css y los iconos.
//   2. Escribe las tablas de tokens y el mapeo a Material 3 en el documento de la dirección
//      (direcciones.md para la exploración y `final`; cuenta-clara.md para `cuenta-clara`).
// Los iconos son los de mockups/<direccion>/iconos.svg si la dirección tiene los suyos, o los comunes
// de mockups/iconos.svg. Los bloques generados van entre marcadores; lo demás de cada archivo no se toca.
import { readFile, writeFile, readdir, access } from 'node:fs/promises';
import { join } from 'node:path';
import { RAIZ } from './servidor.mjs';

// Las tres direcciones de exploración (paso 1b) quedan como registro histórico. Las estrictas son las
// que se entregan: `final` (elegida el 28-oct-2026, hoy registro) y `cuenta-clara` (la vigente desde el
// 29-oct-2026). En una estricta cualquier falla de contraste o de verificación termina con código 1.
export const EXPLORACION = ['libreta', 'sereno', 'cartel'];
export const ESTRICTAS = ['final', 'cuenta-clara'];
export const DIRECCIONES = [...EXPLORACION, ...ESTRICTAS];
export const PANTALLAS = ['inicio', 'registro'];

/** Pantallas de una dirección: las que declara su JSON o, si no declara, Inicio y Registro. */
export const pantallasDe = (t) => t.pantallas ?? PANTALLAS;

/** Documento donde van los bloques generados de cada dirección (tokens, contrastes y verificación). */
const DOCUMENTO = { 'cuenta-clara': 'cuenta-clara.md' };
export const documentoDe = (slug) => DOCUMENTO[slug] ?? 'direcciones.md';

/** Lee y escribe varios documentos: cada uno se lee una vez y se escribe solo si se tocó. */
export function documentos() {
  const leidos = new Map();
  return {
    async reemplazar(archivo, inicio, fin, contenido) {
      if (!leidos.has(archivo)) leidos.set(archivo, await readFile(join(RAIZ, archivo), 'utf8'));
      leidos.set(archivo, reemplazarEntre(leidos.get(archivo), inicio, fin, contenido));
    },
    async guardar() {
      for (const [archivo, texto] of leidos) await writeFile(join(RAIZ, archivo), texto);
      return [...leidos.keys()];
    },
  };
}

/** Iconos de una dirección: los propios (mockups/<direccion>/iconos.svg) o, si no tiene, los comunes. */
async function iconosDe(slug) {
  const propio = join(RAIZ, 'mockups', slug, 'iconos.svg');
  try {
    await access(propio);
    return readFile(propio, 'utf8');
  } catch {
    return readFile(join(RAIZ, 'mockups', 'iconos.svg'), 'utf8');
  }
}

/** Direcciones pedidas por línea de comandos (argumentos que no empiezan por --), o todas. */
export function direccionesPedidas(argv = process.argv.slice(2)) {
  const pedidas = argv.filter((a) => !a.startsWith('--'));
  for (const p of pedidas) if (!DIRECCIONES.includes(p)) throw new Error(`Dirección desconocida: ${p}. Opciones: ${DIRECCIONES.join(', ')}`);
  return pedidas.length ? pedidas : DIRECCIONES;
}

export async function cargarTokens(slug) {
  return JSON.parse(await readFile(join(RAIZ, 'tokens', `${slug}.json`), 'utf8'));
}

export function reemplazarEntre(texto, inicio, fin, contenido) {
  const i = texto.indexOf(inicio);
  const j = texto.indexOf(fin);
  if (i < 0 || j < 0 || j < i) throw new Error(`Faltan los marcadores ${inicio} y ${fin}`);
  return `${texto.slice(0, i + inicio.length)}\n${contenido}\n${texto.slice(j)}`;
}

const kebab = (s) => s.replace(/[A-Z]/g, (m) => `-${m.toLowerCase()}`);

function texturaUrl(t, tema) {
  const plantilla = t.textura?.plantilla;
  if (!plantilla) return null;
  const svg = plantilla.replace(/\{([a-z0-9-]+)\}/g, (_, n) => {
    if (!t.color[n]) throw new Error(`La textura usa un color que no existe: ${n}`);
    return t.color[n][tema];
  });
  return `url("data:image/svg+xml,${encodeURIComponent(svg)}")`;
}

function bloqueColores(t, tema, sangria) {
  const s = ' '.repeat(sangria);
  const lineas = Object.entries(t.color).map(([n, c]) => `${s}--c-${n}: ${c[tema]};`);
  const tex = texturaUrl(t, tema);
  if (tex) lineas.push(`${s}--textura: ${tex};`);
  return lineas.join('\n');
}

export function cssTokens(t) {
  const L = [];
  L.push('/* Generado desde tokens/' + t.slug + '.json con `npm run construir`. No editar a mano. */');
  for (const f of Object.values(t.tipografia.familias)) {
    for (const a of f.archivos) {
      L.push(
        `@font-face { font-family: '${f.nombre}'; src: url('../../fuentes/${a.ruta}') format('woff2'); ` +
          `font-style: ${a.estilo}; font-weight: ${a.peso};${a.ancho ? ` font-stretch: ${a.ancho};` : ''} font-display: block; }`,
      );
    }
  }
  const raiz = [];
  raiz.push('  color-scheme: light dark;');
  raiz.push(bloqueColores(t, 'claro', 2));
  for (const [rol, tok] of [...Object.entries(t.material3), ...Object.entries(t.propios)]) {
    if (!t.color[tok]) throw new Error(`El rol ${rol} apunta a un token que no existe: ${tok}`);
    raiz.push(`  --rol-${kebab(rol)}: var(--c-${tok});`);
  }
  if (t.textura?.colores?.length) {
    raiz.push(`  --colores-textura: ${t.textura.colores.map((c) => `var(--c-${c})`).join(' ')};`);
  }
  for (const [n, v] of Object.entries(t.forma)) raiz.push(`  --forma-${n}: ${v.valor};`);
  t.espaciado.pasos.forEach((v, i) => raiz.push(`  --e-${i + 1}: ${v}px;`));
  for (const [n, v] of Object.entries(t.espaciado.nombrados)) raiz.push(`  --e-${n}: ${v.valor};`);
  for (const [n, v] of Object.entries(t.luz.sombras ?? {})) raiz.push(`  --sombra-${n}: ${v.valor};`);
  for (const [n, v] of Object.entries(t.movimiento.duraciones)) raiz.push(`  --m-${n}: ${v.valor};`);
  for (const [n, v] of Object.entries(t.movimiento.curvas)) raiz.push(`  --curva-${n}: ${v.valor};`);
  L.push(`:root {\n${raiz.join('\n')}\n}`);
  L.push(`@media (prefers-color-scheme: dark) {\n  :root:not([data-tema="claro"]) {\n${bloqueColores(t, 'oscuro', 4)}\n  }\n}`);
  L.push(`:root[data-tema="oscuro"] {\n  color-scheme: dark;\n${bloqueColores(t, 'oscuro', 2)}\n}`);
  L.push(':root[data-tema="claro"] { color-scheme: light; }');
  const reducido = Object.entries(t.movimiento.duraciones).map(([n, v]) => `    --m-${n}: ${v.reducido};`);
  L.push(`@media (prefers-reduced-motion: reduce) {\n  :root {\n${reducido.join('\n')}\n  }\n}`);
  for (const [rol, r] of Object.entries(t.tipografia.roles)) {
    const fam = t.tipografia.familias[r.familia];
    if (!fam) throw new Error(`El rol tipográfico ${rol} usa una familia que no existe: ${r.familia}`);
    const tam = r.tope ? `min(${r.tamano}rem, ${r.tope})` : `${r.tamano}rem`;
    const p = [
      `font-family: ${fam.pila}`,
      `font-style: ${r.estilo ?? 'normal'}`,
      `font-weight: ${r.peso}`,
      `font-size: ${tam}`,
      `line-height: ${r.interlinea}`,
    ];
    if (r.ancho) p.push(`font-stretch: ${r.ancho}%`);
    if (r.espaciado) p.push(`letter-spacing: ${r.espaciado}`);
    if (r.rasgos) p.push(`font-feature-settings: ${r.rasgos}`);
    if (r.mayusculas) p.push('text-transform: uppercase');
    L.push(`.t-${rol} { ${p.join('; ')}; }`);
  }
  return L.join('\n');
}

// ---------- Documentación ----------

const esc = (s) => String(s).replace(/\|/g, '\\|');
const hex = (v) => `\`${v}\``;

function tablaColor(t) {
  const f = ['| Token | Claro | Oscuro | Rol | Por qué |', '|---|---|---|---|---|'];
  for (const [n, c] of Object.entries(t.color)) {
    f.push(`| \`${n}\` | ${hex(c.claro)} | ${hex(c.oscuro)} | ${esc(c.rol)} | ${esc(c.porque)} |`);
  }
  return f.join('\n');
}

function tablaM3(t) {
  const f = ['| Rol | Token | Claro | Oscuro |', '|---|---|---|---|'];
  for (const [rol, tok] of Object.entries(t.material3)) {
    f.push(`| \`${rol}\` | \`${tok}\` | ${hex(t.color[tok].claro)} | ${hex(t.color[tok].oscuro)} |`);
  }
  for (const [rol, tok] of Object.entries(t.propios)) {
    f.push(`| propio \`${rol}\` | \`${tok}\` | ${hex(t.color[tok].claro)} | ${hex(t.color[tok].oscuro)} |`);
  }
  return f.join('\n');
}

function tablaFamilias(t) {
  const f = ['| Familia | Archivo empaquetado | Ejes y rasgos | Licencia | Por qué |', '|---|---|---|---|---|'];
  for (const fam of Object.values(t.tipografia.familias)) {
    const archivos = fam.archivos.map((a) => `\`fuentes/${a.ruta}\``).join('<br>');
    f.push(
      `| ${fam.nombre} (${esc(fam.autoria)}) | ${archivos} | ${esc(fam.ejes)} | [${esc(fam.licencia)}](${fam.licenciaArchivo}) | ${esc(fam.porque)} |`,
    );
  }
  return f.join('\n');
}

function tamanoDoc(r) {
  const sp = Math.round(r.tamano * 16 * 100) / 100;
  return r.tope ? `${String(sp).replace('.', ',')} sp (tope ${r.tope.replace('vw', ' % del ancho').replace('.', ',')})` : `${String(sp).replace('.', ',')} sp`;
}

function tablaRoles(t) {
  const f = ['| Rol | Familia y estilo | Peso | Tamaño | Interlínea | Rasgos | Uso y por qué |', '|---|---|---|---|---|---|---|'];
  for (const [rol, r] of Object.entries(t.tipografia.roles)) {
    const fam = t.tipografia.familias[r.familia].nombre;
    const extra = [r.estilo === 'italic' ? 'itálica' : null, r.ancho ? `ancho ${r.ancho} %` : null, r.mayusculas ? 'mayúsculas' : null, r.espaciado ? `tracking ${r.espaciado}` : null]
      .filter(Boolean)
      .join(', ');
    f.push(
      `| \`${rol}\` | ${fam}${extra ? ` (${extra})` : ''} | ${r.peso} | ${tamanoDoc(r)} | ${String(r.interlinea).replace('.', ',')} | ${r.rasgos ? esc(r.rasgos.replace(/"/g, '').replace(/ 1/g, '')) : 'ninguno'} | ${esc(r.uso)}. ${esc(r.porque)} |`,
    );
  }
  return f.join('\n');
}

function tablaValores(obj, columnaReducido = false) {
  const cab = columnaReducido ? '| Token | Valor | Con movimiento reducido | Por qué |\n|---|---|---|---|' : '| Token | Valor | Por qué |\n|---|---|---|';
  const f = [cab];
  for (const [n, v] of Object.entries(obj)) {
    f.push(columnaReducido ? `| \`${n}\` | \`${v.valor}\` | \`${v.reducido}\` | ${esc(v.porque)} |` : `| \`${n}\` | \`${v.valor}\` | ${esc(v.porque)} |`);
  }
  return f.join('\n');
}

export function docTokens(t) {
  const d = [];
  d.push(`_Generado desde [\`tokens/${t.slug}.json\`](tokens/${t.slug}.json) con \`npm run construir\`._`);
  d.push('', '#### Color', '', tablaColor(t));
  d.push('', '#### Mapeo a roles de Material 3', '', t.notaMaterial3, '', tablaM3(t));
  d.push('', '#### Tipografía', '', tablaFamilias(t), '', tablaRoles(t));
  if (t.tipografia.escala) {
    d.push('', `**Escala tipográfica:** ${t.tipografia.escala.pasos.join(', ')} sp. ${t.tipografia.escala.porque}`);
  } else {
    // Sin escala declarada, se lista la que resulta de los roles (sin inventar un porqué).
    const pasos = [...new Set(Object.values(t.tipografia.roles).map((r) => Math.round(r.tamano * 16 * 100) / 100))].sort((a, b) => a - b);
    d.push('', `**Escala tipográfica (la que resulta de los roles):** ${pasos.map((p) => String(p).replace('.', ',')).join(', ')} sp.`);
  }
  d.push('', '#### Radios y bordes', '', tablaValores(t.forma));
  d.push('', '#### Luz y sombra', '', t.luz.decision);
  if (Object.keys(t.luz.sombras ?? {}).length) d.push('', tablaValores(t.luz.sombras));
  d.push('', '#### Textura', '', t.textura.decision);
  d.push('', '#### Densidad y espaciado', '', `${t.espaciado.porque} Pasos: ${t.espaciado.pasos.join(', ')} dp.`, '', tablaValores(t.espaciado.nombrados));
  d.push('', '#### Movimiento', '', t.movimiento.decision, '', tablaValores(t.movimiento.duraciones, true), '', tablaValores(t.movimiento.curvas));
  return d.join('\n');
}

// ---------- Programa ----------

async function construir() {
  const docs = documentos();
  for (const slug of direccionesPedidas()) {
    const t = await cargarTokens(slug);
    const css = cssTokens(t);
    const iconos = await iconosDe(slug);
    const estilo = await readFile(join(RAIZ, 'mockups', slug, 'estilo.css'), 'utf8');
    const archivos = (await readdir(join(RAIZ, 'mockups', slug))).filter((a) => a.endsWith('.html'));
    for (const a of archivos) {
      const ruta = join(RAIZ, 'mockups', slug, a);
      let html = await readFile(ruta, 'utf8');
      html = reemplazarEntre(html, '/* generado:tokens */', '/* /generado:tokens */', css);
      html = reemplazarEntre(html, '/* generado:estilo */', '/* /generado:estilo */', estilo.trim());
      html = reemplazarEntre(html, '<!-- generado:iconos -->', '<!-- /generado:iconos -->', iconos.trim());
      await writeFile(ruta, html);
      console.log(`mockups/${slug}/${a}`);
    }
    await docs.reemplazar(documentoDe(slug), `<!-- generado:tokens:${slug} -->`, `<!-- /generado:tokens:${slug} -->`, docTokens(t));
  }
  for (const archivo of await docs.guardar()) console.log(`${archivo} (tablas de tokens)`);
}

if (process.argv[1]?.endsWith('construir.mjs')) {
  await construir();
}
