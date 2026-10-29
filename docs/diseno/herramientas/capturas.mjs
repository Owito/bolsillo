// Genera las capturas PNG de los mockups con Playwright (Chromium, deviceScaleFactor 2):
//   - capturas/<direccion>/<pantalla>-<ancho>x<alto>-<tema>.png  (cada pantalla x 2 tamaños x 2 temas)
//   - exploración: capturas/<direccion>/inicio-360-texto-130-claro.png (Inicio al 130 %, alto completo)
//   - estrictas (final, cuenta-clara): capturas/<direccion>/<pantalla>-360-texto-130-claro.png
//                  (cada pantalla al 130 %, alto completo)
//   - capturas/<direccion>/lamina.png ; capturas/lamina-general.png (las tres de exploración)
// Comprueba en cada pantalla, al 100 % y al 130 % de texto: desborde horizontal, texto recortado,
// objetivos táctiles de menos de 48x48 dp, fuentes cargadas, que la acción principal se vea sin
// desplazar, que ningún texto de menos de 14 sp vaya en mayúsculas sostenidas y que ningún contenido
// quede tapado por la acción principal, la barra de navegación u otro elemento fijo, en reposo y al
// desplazar hasta el final (intersección de cajas). Si la pantalla marca elementos decorativos con
// data-sin-texto-encima, comprueba además que ninguna línea de texto se cruce con ellos.
// Las tres direcciones de exploración son registro histórico: en ellas el contenido tapado y las
// mayúsculas pequeñas se reportan como defecto conocido y no detienen la ejecución (salvo con
// --estricto). En las direcciones estrictas cualquier problema termina con código 1.
// Uso: npm run capturas                          (las cinco direcciones)
//      node capturas.mjs cuenta-clara            (solo una)
//      node capturas.mjs cartel --sin-capturas --estricto
//                                                (solo comprobar, sin escribir nada, y fallar también
//                                                 por los defectos conocidos de la exploración)
import { chromium } from 'playwright';
import { mkdir, writeFile } from 'node:fs/promises';
import { join } from 'node:path';
import { servir, RAIZ } from './servidor.mjs';
import { EXPLORACION, ESTRICTAS, pantallasDe, direccionesPedidas, cargarTokens, documentos, documentoDe } from './construir.mjs';

const TAMANOS = [
  [360, 800],
  [412, 915],
];
const TEMAS = { claro: 'light', oscuro: 'dark' };
const ESCALA_DISPOSITIVO = 2;
const NOMBRE_PANTALLA = { inicio: 'Inicio', 'inicio-vacio': 'Inicio sin movimientos', registro: 'Registro', historial: 'Historial', categorias: 'Categorías', resumen: 'Resumen' };

const args = process.argv.slice(2);
const lista = direccionesPedidas(args);
const sinCapturas = args.includes('--sin-capturas');
const estricto = args.includes('--estricto');
const esExploracion = (slug) => EXPLORACION.includes(slug);

/** Se ejecuta dentro de la página: devuelve las comprobaciones de maquetación. */
function revisarPagina() {
  const desc = (el) => {
    const t = (el.getAttribute('aria-label') || el.textContent || '').trim().replace(/\s+/g, ' ').slice(0, 40);
    return `${el.tagName.toLowerCase()}${el.className && typeof el.className === 'string' ? '.' + el.className.trim().split(/\s+/).join('.') : ''}${t ? ` "${t}"` : ''}`;
  };
  const visible = (el) => {
    const cs = getComputedStyle(el);
    if (cs.display === 'none' || cs.visibility === 'hidden') return false;
    if (el.closest('.sr')) return false;
    const r = el.getBoundingClientRect();
    return r.width > 0 && r.height > 0;
  };
  const vista = window.innerWidth;
  const escalaTexto = parseFloat(getComputedStyle(document.documentElement).fontSize) / 16;
  const res = {
    anchoVista: vista,
    anchoDocumento: document.documentElement.scrollWidth,
    desbordeHorizontal: document.documentElement.scrollWidth > vista,
    fueraDeVista: [],
    recortes: [],
    tactiles: [],
    interactivos: 0,
    fuentes: [],
    sinDesplazar: [],
    mayusculas: [],
  };
  // La acción principal (Registrar en Inicio, Guardar en Registro) debe verse sin desplazar la pantalla.
  for (const el of document.querySelectorAll('[data-sin-desplazar]')) {
    const r = el.getBoundingClientRect();
    if (r.top < 0 || r.bottom > window.innerHeight + 0.5) res.sinDesplazar.push(desc(el));
  }
  const conTexto = [];
  for (const el of document.querySelectorAll('body *')) {
    if (!visible(el)) continue;
    const r = el.getBoundingClientRect();
    if (r.right > vista + 0.5 || r.left < -0.5) res.fueraDeVista.push(desc(el));
    const cs = getComputedStyle(el);
    const propio = [...el.childNodes].filter((n) => n.nodeType === 3).map((n) => n.textContent).join('').trim();
    if (propio) {
      conTexto.push(el);
      if (el.scrollWidth > el.clientWidth + 1 && el.clientWidth > 0 && cs.overflowX !== 'visible') res.recortes.push(desc(el));
      // Mayúsculas sostenidas en texto de menos de 14 sp (el tamaño se divide por la escala de texto).
      const sp = parseFloat(cs.fontSize) / escalaTexto;
      const letras = propio.replace(/[^\p{L}]/gu, '');
      const enMayusculas = cs.textTransform === 'uppercase' || (letras.length >= 2 && letras === letras.toUpperCase() && letras !== letras.toLowerCase());
      if (sp < 13.99 && letras.length && enMayusculas) res.mayusculas.push({ elemento: desc(el), sp: Math.round(sp * 100) / 100 });
    }
  }
  for (const el of document.querySelectorAll('a[href], button, [role="button"], [role="radio"], [role="tab"], input, select, textarea')) {
    if (!visible(el)) continue;
    res.interactivos++;
    const r = el.getBoundingClientRect();
    if (r.width < 48 || r.height < 48) res.tactiles.push({ elemento: desc(el), ancho: Math.round(r.width * 10) / 10, alto: Math.round(r.height * 10) / 10 });
  }
  const familias = new Set(conTexto.map((el) => getComputedStyle(el).fontFamily.split(',')[0].trim().replace(/^["']|["']$/g, '')));
  for (const f of familias) {
    const caras = [...document.fonts].filter((c) => c.family.replace(/^["']|["']$/g, '') === f);
    res.fuentes.push({ familia: f, caras: caras.length, cargadas: caras.filter((c) => c.status === 'loaded').length });
  }
  // Decoración sin texto encima (solo si la pantalla la marca, para no cambiar el resultado de las
  // direcciones que no la usan): ninguna caja de línea de texto se cruza con la caja del elemento.
  const decorados = [...document.querySelectorAll('[data-sin-texto-encima]')].filter(visible);
  if (decorados.length) {
    res.textoSobreDecoracion = [];
    for (const d of decorados) {
      const k = d.getBoundingClientRect();
      for (const el of conTexto) {
        if (d.contains(el)) continue;
        for (const n of el.childNodes) {
          if (n.nodeType !== 3 || !n.textContent.trim()) continue;
          const rango = document.createRange();
          rango.selectNodeContents(n);
          for (const r of rango.getClientRects()) {
            const ancho = Math.min(r.right, k.right) - Math.max(r.left, k.left);
            const alto = Math.min(r.bottom, k.bottom) - Math.max(r.top, k.top);
            if (ancho > 0.5 && alto > 0.5) res.textoSobreDecoracion.push({ decoracion: d.dataset.sinTextoEncima, texto: n.textContent.trim().slice(0, 40), ancho: Math.round(ancho * 10) / 10, alto: Math.round(alto * 10) / 10 });
          }
        }
      }
    }
    res.decoradosRevisados = decorados.length;
  }
  return res;
}

/**
 * Se ejecuta dentro de la página: contenido tapado. Las "cubiertas" son los elementos con
 * position fixed o sticky y los marcados con data-cubierta (acción principal, barra de navegación,
 * muelle inferior). El "contenido" es cada texto (las cajas de línea de sus nodos de texto), cada
 * icono SVG y cada gráfico marcado con data-contraste que no esté dentro de una cubierta. Para cada
 * uno se calcula su caja visible (recortada por la vista y por cada ancestro que recorta su
 * desbordamiento) y se informa si se cruza con alguna cubierta.
 */
function revisarTapados() {
  const visible = (el) => {
    const cs = getComputedStyle(el);
    if (cs.display === 'none' || cs.visibility === 'hidden' || el.closest('.sr')) return false;
    const r = el.getBoundingClientRect();
    return r.width > 0 && r.height > 0;
  };
  const caja = (r) => ({ l: r.left, t: r.top, r: r.right, b: r.bottom });
  const cruce = (a, b) => {
    const c = { l: Math.max(a.l, b.l), t: Math.max(a.t, b.t), r: Math.min(a.r, b.r), b: Math.min(a.b, b.b) };
    return c.r - c.l > 0.5 && c.b - c.t > 0.5 ? c : null;
  };
  const vista = { l: 0, t: 0, r: window.innerWidth, b: window.innerHeight };
  const recortar = (el, r) => {
    let c = cruce(r, vista);
    for (let a = el; c && a && a !== document.documentElement; a = a.parentElement) {
      const cs = getComputedStyle(a);
      if (cs.overflowX === 'visible' && cs.overflowY === 'visible') continue;
      const ra = a.getBoundingClientRect();
      const x = ra.left + a.clientLeft;
      const y = ra.top + a.clientTop;
      c = cruce(c, { l: x, t: y, r: x + a.clientWidth, b: y + a.clientHeight });
    }
    return c;
  };
  const nombre = (el) => el.dataset.cubierta || `${el.tagName.toLowerCase()}${typeof el.className === 'string' && el.className ? '.' + el.className.trim().split(/\s+/).join('.') : ''} (${getComputedStyle(el).position})`;
  const cubiertas = [...document.querySelectorAll('body *')]
    .filter((el) => visible(el) && (el.hasAttribute('data-cubierta') || ['fixed', 'sticky'].includes(getComputedStyle(el).position)))
    .map((el) => ({ el, nombre: nombre(el), caja: cruce(caja(el.getBoundingClientRect()), vista) }))
    .filter((c) => c.caja);
  const tapados = [];
  let revisados = 0;
  for (const el of document.querySelectorAll('body *')) {
    if (!visible(el)) continue;
    if (el.closest('svg') && el.tagName.toLowerCase() !== 'svg') continue;
    if (cubiertas.some((c) => c.el === el || c.el.contains(el) || el.contains(c.el))) continue;
    const nodos = [...el.childNodes].filter((n) => n.nodeType === 3 && n.textContent.trim());
    const grafico = el.matches('svg, img, [data-contraste]');
    if (!nodos.length && !grafico) continue;
    const cajas = [];
    for (const n of nodos) {
      const rango = document.createRange();
      rango.selectNodeContents(n);
      for (const r of rango.getClientRects()) if (r.width > 0 && r.height > 0) cajas.push(caja(r));
    }
    if (grafico) cajas.push(caja(el.getBoundingClientRect()));
    let contado = false;
    for (const k of cajas) {
      const v = recortar(el, k);
      if (!v) continue;
      if (!contado) {
        revisados++;
        contado = true;
      }
      for (const c of cubiertas) {
        const x = cruce(v, c.caja);
        if (x) {
          const texto = nodos.map((n) => n.textContent).join(' ').replace(/\s+/g, ' ').trim().slice(0, 40) || el.getAttribute('data-contraste') || el.tagName.toLowerCase();
          tapados.push({ contenido: texto, cubierta: c.nombre, ancho: Math.round((x.r - x.l) * 10) / 10, alto: Math.round((x.b - x.t) * 10) / 10 });
        }
      }
    }
  }
  return { cubiertas: cubiertas.map((c) => c.nombre), revisados, tapados };
}

/**
 * Lleva al final cada contenedor que la persona puede desplazar: el documento (si el desbordamiento
 * de la vista no está oculto) y los elementos con overflow auto o scroll. Un contenedor con overflow
 * hidden se puede mover por código, pero no con el dedo: moverlo aquí falsearía la comprobación.
 */
function desplazarAlFinal() {
  const raiz = document.scrollingElement;
  const html = getComputedStyle(document.documentElement).overflowY;
  const vistaDesplazable = !/(hidden|clip)/.test(html !== 'visible' ? html : getComputedStyle(document.body).overflowY);
  const desplazables = [raiz, ...document.querySelectorAll('body *')].filter((el) => {
    if (!el) return false;
    const puede = el === raiz ? vistaDesplazable : /(auto|scroll)/.test(getComputedStyle(el).overflowY);
    return puede && el.scrollHeight > el.clientHeight + 1;
  });
  for (const el of desplazables) el.scrollTop = el.scrollHeight;
  return desplazables.length;
}

function desplazarAlInicio() {
  for (const el of [document.scrollingElement, ...document.querySelectorAll('body *')]) if (el && el.scrollTop) el.scrollTop = 0;
}

/** Alto que hace falta para que todo el contenido quepa sin desplazar (documento o contenedor interno). */
function altoCompleto() {
  let extra = 0;
  for (const el of document.querySelectorAll('body *')) {
    if (/(auto|scroll)/.test(getComputedStyle(el).overflowY)) extra = Math.max(extra, el.scrollHeight - el.clientHeight);
  }
  return Math.max(document.documentElement.scrollHeight, window.innerHeight + extra);
}

async function tapadosEnDosMomentos(pag) {
  const reposo = await pag.evaluate(revisarTapados);
  const desplazables = await pag.evaluate(desplazarAlFinal);
  await pag.waitForTimeout(30);
  const alFinal = await pag.evaluate(revisarTapados);
  await pag.evaluate(desplazarAlInicio);
  await pag.waitForTimeout(30);
  return { reposo, alFinal, desplazables };
}

async function abrir(contexto, url, escalaTexto = 1) {
  const pagina = await contexto.newPage();
  await pagina.goto(url, { waitUntil: 'load' });
  if (escalaTexto !== 1) await pagina.addStyleTag({ content: `html { font-size: ${escalaTexto * 100}% !important; }` });
  await pagina.evaluate(() => document.fonts.ready);
  await pagina.waitForTimeout(50);
  return pagina;
}

function htmlLamina(base, cuerpo, estilosExtra = '') {
  return `<!doctype html><html lang="es-CO"><head><meta charset="utf-8"><base href="${base}/">
<style>
@font-face { font-family: 'JetBrains Mono'; src: url('fuentes/jetbrains-mono/jetbrains-mono-latin-wght-normal.woff2') format('woff2'); font-weight: 100 800; }
@font-face { font-family: 'Newsreader'; src: url('fuentes/newsreader/newsreader-latin-standard-normal.woff2') format('woff2'); font-weight: 200 800; }
@font-face { font-family: 'Manrope'; src: url('fuentes/manrope/manrope-latin-wght-normal.woff2') format('woff2'); font-weight: 200 800; }
@font-face { font-family: 'Archivo'; src: url('fuentes/archivo/archivo-latin-standard-normal.woff2') format('woff2'); font-weight: 100 900; font-stretch: 62% 125%; }
* { box-sizing: border-box; }
body { margin: 0; padding: 48px; background: #DEDCD5; color: #1D1D1B; font-family: 'JetBrains Mono', monospace; }
h1, h2, p { margin: 0; }
.nombre-libreta { font-family: 'Newsreader', serif; font-weight: 600; }
.nombre-sereno { font-family: 'Manrope', sans-serif; font-weight: 700; letter-spacing: -0.01em; }
.nombre-cartel { font-family: 'Archivo', sans-serif; font-weight: 800; font-stretch: 112%; text-transform: uppercase; }
.nombre-final { font-family: 'Newsreader', serif; font-weight: 600; letter-spacing: -0.01em; }
.nombre-cuenta-clara { font-family: 'Manrope', sans-serif; font-weight: 800; letter-spacing: -0.02em; }
figure { margin: 0; }
figure img { display: block; border-radius: 26px; box-shadow: 0 0 0 1px #9C9A93; }
figcaption { font-size: 13px; margin-top: 10px; color: #3A3935; }
${estilosExtra}
</style></head><body>${cuerpo}</body></html>`;
}

async function lamina(navegador, base, slug, t) {
  const figuras = [];
  for (const p of pantallasDe(t)) {
    for (const tema of Object.keys(TEMAS)) {
      figuras.push(`<figure><img src="capturas/${slug}/${p}-412x915-${tema}.png" width="309"><figcaption>${NOMBRE_PANTALLA[p]} · ${tema} · 412 x 915</figcaption></figure>`);
    }
  }
  const cuerpo = `<header style="max-width:1290px;margin-bottom:28px"><h1 class="nombre-${slug}" style="font-size:44px">${t.nombre}</h1>
<p style="font-size:14px;line-height:1.5;margin-top:8px">${t.concepto}</p>
<p style="font-size:13px;margin-top:8px;color:#3A3935">Tensión: ${t.tension.elemento.charAt(0).toLowerCase()}${t.tension.elemento.slice(1)}</p></header>
<div style="display:grid;grid-template-columns:repeat(4,309px);gap:28px">${figuras.join('')}</div>`;
  const ctx = await navegador.newContext({ viewport: { width: 1420, height: 900 }, deviceScaleFactor: ESCALA_DISPOSITIVO });
  const pag = await ctx.newPage();
  await pag.setContent(htmlLamina(base, cuerpo), { waitUntil: 'load' });
  await pag.evaluate(() => document.fonts.ready);
  const ruta = join(RAIZ, 'capturas', slug, 'lamina.png');
  await pag.screenshot({ path: ruta, fullPage: true });
  await ctx.close();
  return `capturas/${slug}/lamina.png`;
}

/** Lámina de una dirección estricta: sus pantallas en claro arriba y en oscuro abajo, a 412 dp. */
async function laminaEstricta(navegador, base, t) {
  const slug = t.slug;
  const pantallas = pantallasDe(t);
  const fila = (tema) =>
    pantallas.map((p) => `<figure><img src="capturas/${slug}/${p}-412x915-${tema}.png" width="236"><figcaption>${NOMBRE_PANTALLA[p]} · ${tema}</figcaption></figure>`).join('');
  const ancho = 236 * pantallas.length + 20 * (pantallas.length - 1);
  const titulo = slug === 'final' ? 'Bolsillo · dirección final' : `Bolsillo · ${t.nombre}`;
  const cuerpo = `<header style="max-width:${ancho}px;margin-bottom:28px"><h1 class="nombre-${slug}" style="font-size:44px">${titulo}</h1>
<p style="font-size:14px;line-height:1.5;margin-top:8px;max-width:1100px">${t.concepto}</p>
<p style="font-size:13px;margin-top:8px;color:#3A3935">Tensión: ${t.tension.elemento.charAt(0).toLowerCase()}${t.tension.elemento.slice(1)}. Arriba tema claro, abajo tema oscuro; 412 x 915 dp.</p></header>
<div style="display:grid;grid-template-columns:repeat(${pantallas.length},236px);gap:28px 20px">${fila('claro')}${fila('oscuro')}</div>`;
  const ctx = await navegador.newContext({ viewport: { width: ancho + 96, height: 900 }, deviceScaleFactor: ESCALA_DISPOSITIVO });
  const pag = await ctx.newPage();
  await pag.setContent(htmlLamina(base, cuerpo), { waitUntil: 'load' });
  await pag.evaluate(() => document.fonts.ready);
  await pag.screenshot({ path: join(RAIZ, 'capturas', slug, 'lamina.png'), fullPage: true });
  await ctx.close();
  return `capturas/${slug}/lamina.png`;
}

async function laminaGeneral(navegador, base, tokens) {
  const bloques = tokens.map((t) => {
    const figs = [];
    for (const tema of Object.keys(TEMAS)) {
      for (const p of pantallasDe(t)) {
        figs.push(`<figure><img src="capturas/${t.slug}/${p}-412x915-${tema}.png" width="236"><figcaption>${NOMBRE_PANTALLA[p]} · ${tema}</figcaption></figure>`);
      }
    }
    return `<section><h2 class="nombre-${t.slug}" style="font-size:34px;height:44px;line-height:44px;white-space:nowrap">${t.nombre}</h2>
<p style="font-size:12.5px;line-height:1.45;margin:6px 0 18px;max-width:488px;min-height:56px">${t.tension.elemento}</p>
<div style="display:grid;grid-template-columns:repeat(2,236px);gap:16px">${figs.join('')}</div></section>`;
  });
  const cuerpo = `<h1 style="font-size:15px;font-weight:600;margin-bottom:24px">Bolsillo · tres direcciones visuales · 412 x 915 dp · claro y oscuro</h1>
<div style="display:grid;grid-template-columns:repeat(3,488px);gap:56px">${bloques.join('')}</div>`;
  const ctx = await navegador.newContext({ viewport: { width: 1672, height: 900 }, deviceScaleFactor: ESCALA_DISPOSITIVO });
  const pag = await ctx.newPage();
  await pag.setContent(htmlLamina(base, cuerpo), { waitUntil: 'load' });
  await pag.evaluate(() => document.fonts.ready);
  await pag.screenshot({ path: join(RAIZ, 'capturas', 'lamina-general.png'), fullPage: true });
  await ctx.close();
  return 'capturas/lamina-general.png';
}

const s = (b) => (b ? 'sí' : 'no');
const fuentesTexto = (f) => f.fuentes.map((x) => `${x.familia} ${x.cargadas}/${x.caras}`).join(', ');

function tablaVerificacion(filas) {
  const out = [
    '| Dirección | Pantalla | Ancho | Texto | Desborde horizontal | Fuera de la vista | Texto recortado | Acción principal sin desplazar | Interactivos | Objetivos < 48 dp | Fuentes cargadas |',
    '|---|---|---|---|---|---|---|---|---|---|---|',
  ];
  for (const f of filas) {
    out.push(`| ${f.direccion} | ${f.pantalla} | ${f.ancho} | ${f.texto} | ${s(f.desbordeHorizontal)} | ${f.fueraDeVista.length} | ${f.recortes.length} | ${f.sinDesplazar.length ? 'no' : 'sí'} | ${f.interactivos} | ${f.tactiles.length} | ${fuentesTexto(f)} |`);
  }
  return out.join('\n');
}

function tablaVerificacionFinal(filas) {
  const out = [
    '| Pantalla | Ancho | Texto | Desborde horizontal | Fuera de la vista | Texto recortado | Acción principal sin desplazar | Se desplaza | Elementos revisados | Tapados en reposo | Tapados al final | Mayúsculas < 14 sp | Interactivos | Objetivos < 48 dp | Fuentes cargadas |',
    '|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|',
  ];
  for (const f of filas) {
    out.push(
      `| ${NOMBRE_PANTALLA[f.pantalla]} | ${f.ancho} | ${f.texto} | ${s(f.desbordeHorizontal)} | ${f.fueraDeVista.length} | ${f.recortes.length} | ${f.sinDesplazar.length ? 'no' : 'sí'} | ${f.tapados.desplazables ? 'sí' : 'no'} | ${f.tapados.reposo.revisados} / ${f.tapados.alFinal.revisados} | ${f.tapados.reposo.tapados.length} | ${f.tapados.alFinal.tapados.length} | ${f.mayusculas.length} | ${f.interactivos} | ${f.tactiles.length} | ${fuentesTexto(f)} |`,
    );
  }
  return out.join('\n');
}

function tablaMovimiento(movimiento) {
  return [
    '| Dirección | Modo | Duraciones iguales al token | Animación del cursor | Valores leídos |',
    '|---|---|---|---|---|',
    ...movimiento.map((m) => `| ${m.direccion} | ${m.modo} | ${m.iguales ? 'sí' : '**no**'} | ${m.cursor} | ${Object.entries(m.leido).map(([k, v]) => `${k} ${v}`).join(', ')} |`),
  ].join('\n');
}

async function principal() {
  const { url, cerrar } = await servir();
  const navegador = await chromium.launch();
  const version = navegador.version();
  const filas = [];
  const generadas = [];
  const movimiento = [];
  try {
    for (const slug of lista) {
      const tk = await cargarTokens(slug);
      const pantallas = pantallasDe(tk);
      if (!sinCapturas) await mkdir(join(RAIZ, 'capturas', slug), { recursive: true });
      // Movimiento: con y sin prefers-reduced-motion, las duraciones efectivas deben ser las del token.
      for (const modo of ['no-preference', 'reduce']) {
        const ctxM = await navegador.newContext({ viewport: { width: 412, height: 915 }, reducedMotion: modo });
        const pagM = await abrir(ctxM, `${url}/mockups/${slug}/registro.html`);
        const leido = await pagM.evaluate((nombres) => {
          const cs = getComputedStyle(document.documentElement);
          const cursor = document.querySelector('.cursor');
          return { vars: Object.fromEntries(nombres.map((n) => [n, cs.getPropertyValue('--m-' + n).trim()])), cursor: cursor ? getComputedStyle(cursor).animationName : null };
        }, Object.keys(tk.movimiento.duraciones));
        const esperado = Object.fromEntries(Object.entries(tk.movimiento.duraciones).map(([n, v]) => [n, modo === 'reduce' ? v.reducido : v.valor]));
        const iguales = Object.keys(esperado).every((n) => leido.vars[n] === esperado[n]);
        movimiento.push({ direccion: slug, modo, iguales, cursor: leido.cursor, leido: leido.vars, esperado });
        await ctxM.close();
      }
      for (const [ancho, alto] of TAMANOS) {
        for (const [tema, esquema] of Object.entries(TEMAS)) {
          const ctx = await navegador.newContext({ viewport: { width: ancho, height: alto }, deviceScaleFactor: ESCALA_DISPOSITIVO, colorScheme: esquema });
          for (const p of pantallas) {
            const pag = await abrir(ctx, `${url}/mockups/${slug}/${p}.html`);
            if (!sinCapturas) {
              const nombre = `capturas/${slug}/${p}-${ancho}x${alto}-${tema}.png`;
              await pag.screenshot({ path: join(RAIZ, nombre), animations: 'disabled' });
              generadas.push(nombre);
            }
            if (tema === 'claro') {
              const revision = await pag.evaluate(revisarPagina);
              const tapados = await tapadosEnDosMomentos(pag);
              filas.push({ direccion: slug, pantalla: p, ancho, texto: '100 %', ...revision, tapados });
            }
            await pag.close();
          }
          await ctx.close();
        }
        // Texto al 130 %: comprobación en todas las pantallas; captura a 360 con el alto completo
        // (en la exploración solo de Inicio; en la final, de cada pantalla).
        const ctx = await navegador.newContext({ viewport: { width: ancho, height: alto }, deviceScaleFactor: ESCALA_DISPOSITIVO, colorScheme: 'light' });
        for (const p of pantallas) {
          const pag = await abrir(ctx, `${url}/mockups/${slug}/${p}.html`, 1.3);
          const revision = await pag.evaluate(revisarPagina);
          const tapados = await tapadosEnDosMomentos(pag);
          filas.push({ direccion: slug, pantalla: p, ancho, texto: '130 %', ...revision, tapados });
          const capturar = !sinCapturas && ancho === 360 && (esExploracion(slug) ? p === 'inicio' : true);
          if (capturar) {
            const altoTotal = await pag.evaluate(altoCompleto);
            await pag.setViewportSize({ width: ancho, height: Math.max(alto, Math.ceil(altoTotal)) });
            await pag.waitForTimeout(50);
            const nombre = esExploracion(slug) ? `capturas/${slug}/inicio-360-texto-130-claro.png` : `capturas/${slug}/${p}-360-texto-130-claro.png`;
            await pag.screenshot({ path: join(RAIZ, nombre), animations: 'disabled' });
            generadas.push(nombre);
          }
          await pag.close();
        }
        await ctx.close();
      }
    }
    if (!sinCapturas) {
      const tokens = [];
      for (const slug of lista) tokens.push(await cargarTokens(slug));
      for (const t of tokens) generadas.push(esExploracion(t.slug) ? await lamina(navegador, url, t.slug, t) : await laminaEstricta(navegador, url, t));
      if (EXPLORACION.every((x) => lista.includes(x))) generadas.push(await laminaGeneral(navegador, url, tokens.filter((t) => esExploracion(t.slug))));
    }
  } finally {
    await navegador.close();
    await cerrar();
  }

  for (const g of generadas) console.log(g);
  const malMovimiento = movimiento.filter((x) => !x.iguales || (x.modo === 'reduce' && x.cursor !== 'none'));
  for (const m of malMovimiento) console.log(`[revisar] movimiento ${m.direccion} ${m.modo}: ${JSON.stringify(m.leido)} cursor ${m.cursor}`);

  // Qué cuenta como problema. Las comprobaciones nuevas (tapados, mayúsculas pequeñas, acción
  // principal sin desplazar al 130 %) se exigen en las estrictas; en la exploración se reportan.
  const exige = (f) => !esExploracion(f.direccion) || estricto;
  const tapadosDe = (f) => [...f.tapados.reposo.tapados.map((x) => ({ ...x, momento: 'en reposo' })), ...f.tapados.alFinal.tapados.map((x) => ({ ...x, momento: 'al desplazar hasta el final' }))];
  const problemasDe = (f) => {
    const p = [];
    if (f.desbordeHorizontal) p.push(`desborde: documento ${f.anchoDocumento} > vista ${f.anchoVista}`);
    for (const x of f.fueraDeVista) p.push(`fuera de la vista: ${x}`);
    for (const x of f.recortes) p.push(`recortado: ${x}`);
    for (const x of f.tactiles) p.push(`objetivo pequeño: ${x.elemento} ${x.ancho}x${x.alto}`);
    for (const x of f.fuentes.filter((y) => y.cargadas === 0)) p.push(`fuente sin cargar: ${x.familia}`);
    for (const x of f.textoSobreDecoracion ?? []) p.push(`texto sobre ${x.decoracion}: "${x.texto}" (${x.ancho} x ${x.alto} px)`);
    if (f.texto === '100 %' || exige(f)) for (const x of f.sinDesplazar) p.push(`acción principal fuera de la primera pantalla: ${x}`);
    return p;
  };
  const conocidosDe = (f) => [...tapadosDe(f).map((x) => `tapado ${x.momento}: "${x.contenido}" bajo ${x.cubierta} (${x.ancho} x ${x.alto} px)`), ...f.mayusculas.map((x) => `mayúsculas sostenidas a ${x.sp} sp: ${x.elemento}`)];
  let nProblemas = 0;
  for (const f of filas) {
    const p = problemasDe(f);
    const c = conocidosDe(f);
    const cuentan = exige(f) ? [...p, ...c] : p;
    const informativos = exige(f) ? [] : c;
    if (cuentan.length) nProblemas++;
    if (!cuentan.length && !informativos.length) continue;
    console.log(`\n[${cuentan.length ? 'revisar' : 'defecto conocido'}] ${f.direccion} ${f.pantalla} ${f.ancho} texto ${f.texto}`);
    for (const x of cuentan) console.log(`  ${x}`);
    for (const x of informativos.slice(0, 6)) console.log(`  (conocido, no detiene) ${x}`);
    if (informativos.length > 6) console.log(`  (conocido, no detiene) ... y ${informativos.length - 6} más`);
  }
  console.log(`\nCapturas: ${generadas.length}. Pantallas con algo que revisar: ${nProblemas} de ${filas.length}. Chromium ${version}.`);

  if (!sinCapturas) {
    await mkdir(join(RAIZ, 'herramientas', 'resultados'), { recursive: true });
    const docs = documentos();
    const intro = `_Generado por \`herramientas/capturas.mjs\` con Playwright y Chromium ${version}. Texto al 130 %: \`html { font-size: 130% }\`, que escala todo lo que está en rem (el texto) y deja en dp el espaciado, como hace Android con sp y dp.`;
    const deEstricta = (g) => ESTRICTAS.some((s) => g.includes(`/${s}/`));
    if (EXPLORACION.every((x) => lista.includes(x))) {
      const filasE = filas.filter((f) => esExploracion(f.direccion));
      const movE = movimiento.filter((m) => esExploracion(m.direccion));
      await writeFile(join(RAIZ, 'herramientas', 'resultados', 'verificacion.json'), JSON.stringify({ chromium: version, deviceScaleFactor: ESCALA_DISPOSITIVO, filas: filasE, movimiento: movE, capturas: generadas.filter((g) => !deEstricta(g)) }, null, 2) + '\n');
      const md = [`${intro} Detalle por elemento en \`herramientas/resultados/verificacion.json\`._`, '', tablaVerificacion(filasE), '', '**Movimiento.** Duraciones efectivas leídas de las variables CSS en Chromium, con `prefers-reduced-motion` emulado en `no-preference` y en `reduce`, comparadas con los valores del token.', '', tablaMovimiento(movE)].join('\n');
      await docs.reemplazar('direcciones.md', '<!-- generado:verificacion -->', '<!-- /generado:verificacion -->', md);
    }
    for (const slug of ESTRICTAS.filter((x) => lista.includes(x))) {
      const archivo = `verificacion-${slug}.json`;
      const filasS = filas.filter((f) => f.direccion === slug);
      const movS = movimiento.filter((m) => m.direccion === slug);
      await writeFile(join(RAIZ, 'herramientas', 'resultados', archivo), JSON.stringify({ chromium: version, deviceScaleFactor: ESCALA_DISPOSITIVO, filas: filasS, movimiento: movS, capturas: generadas.filter((g) => g.includes(`/${slug}/`)) }, null, 2) + '\n');
      const md = [
        `${intro} "Tapados" cuenta los textos, iconos y gráficos cuya caja visible se cruza con la acción principal, la barra de navegación o el muelle inferior (o con cualquier elemento \`fixed\` o \`sticky\`), en reposo y después de llevar al final cada contenedor que se desplaza; "Elementos revisados" dice cuántos tenían caja visible en cada momento. "Mayúsculas < 14 sp" cuenta textos de menos de 14 sp en mayúsculas sostenidas. Detalle por elemento en \`herramientas/resultados/${archivo}\`._`,
        '',
        tablaVerificacionFinal(filasS),
        '',
        '**Movimiento.** Duraciones efectivas leídas de las variables CSS en Chromium, con `prefers-reduced-motion` emulado en `no-preference` y en `reduce`, comparadas con los valores del token.',
        '',
        tablaMovimiento(movS),
      ].join('\n');
      await docs.reemplazar(documentoDe(slug), `<!-- generado:verificacion:${slug} -->`, `<!-- /generado:verificacion:${slug} -->`, md);
    }
    await docs.guardar();
  }
  if (nProblemas || malMovimiento.length) process.exitCode = 1;
}

await principal();
