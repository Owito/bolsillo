// Genera las capturas PNG de los mockups con Playwright (Chromium, deviceScaleFactor 2):
//   - capturas/<direccion>/<pantalla>-<ancho>x<alto>-<tema>.png  (2 pantallas x 2 tamaños x 2 temas)
//   - capturas/<direccion>/inicio-360-texto-130-claro.png      (Inicio con el texto al 130 %, alto completo)
//   - capturas/<direccion>/lamina.png                          (Inicio y Registro, claro y oscuro, a 412)
//   - capturas/lamina-general.png                              (las tres direcciones lado a lado)
// Además comprueba en cada pantalla, al 100 % y al 130 % de texto: desborde horizontal, texto
// recortado, objetivos táctiles de menos de 48x48 dp y que las fuentes usadas estén cargadas.
// Escribe resultados/verificacion.json y la tabla de verificación en direcciones.md.
// Uso: npm run capturas            (todo)
//      node capturas.mjs libreta    (solo una dirección, sin láminas generales)
import { chromium } from 'playwright';
import { mkdir, writeFile, readFile } from 'node:fs/promises';
import { join } from 'node:path';
import { servir, RAIZ } from './servidor.mjs';
import { DIRECCIONES, PANTALLAS, cargarTokens, reemplazarEntre } from './construir.mjs';

const TAMANOS = [
  [360, 800],
  [412, 915],
];
const TEMAS = { claro: 'light', oscuro: 'dark' };
const ESCALA_DISPOSITIVO = 2;

const args = process.argv.slice(2);
const elegidas = args.filter((a) => !a.startsWith('--'));
const lista = elegidas.length ? elegidas : DIRECCIONES;
const completo = elegidas.length === 0;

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
  };
  // La acción principal (Anotar en Inicio, Guardar en Registro) debe verse sin desplazar la pantalla.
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
    const propio = [...el.childNodes].some((n) => n.nodeType === 3 && n.textContent.trim());
    if (propio) {
      conTexto.push(el);
      if (el.scrollWidth > el.clientWidth + 1 && el.clientWidth > 0 && cs.overflowX !== 'visible') res.recortes.push(desc(el));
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
  return res;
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
figure { margin: 0; }
figure img { display: block; border-radius: 26px; box-shadow: 0 0 0 1px #9C9A93; }
figcaption { font-size: 13px; margin-top: 10px; color: #3A3935; }
${estilosExtra}
</style></head><body>${cuerpo}</body></html>`;
}

async function lamina(navegador, base, slug, t) {
  const figuras = [];
  for (const p of PANTALLAS) {
    for (const tema of Object.keys(TEMAS)) {
      figuras.push(`<figure><img src="capturas/${slug}/${p}-412x915-${tema}.png" width="309"><figcaption>${p === 'inicio' ? 'Inicio' : 'Registro'} · ${tema} · 412 x 915</figcaption></figure>`);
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

async function laminaGeneral(navegador, base, tokens) {
  const bloques = tokens.map((t) => {
    const figs = [];
    for (const tema of Object.keys(TEMAS)) {
      for (const p of PANTALLAS) {
        figs.push(`<figure><img src="capturas/${t.slug}/${p}-412x915-${tema}.png" width="236"><figcaption>${p === 'inicio' ? 'Inicio' : 'Registro'} · ${tema}</figcaption></figure>`);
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

function tablaVerificacion(filas) {
  const s = (b) => (b ? 'sí' : 'no');
  const out = [
    '| Dirección | Pantalla | Ancho | Texto | Desborde horizontal | Fuera de la vista | Texto recortado | Acción principal sin desplazar | Interactivos | Objetivos < 48 dp | Fuentes cargadas |',
    '|---|---|---|---|---|---|---|---|---|---|---|',
  ];
  for (const f of filas) {
    const fuentes = f.fuentes.map((x) => `${x.familia} ${x.cargadas}/${x.caras}`).join(', ');
    out.push(
      `| ${f.direccion} | ${f.pantalla} | ${f.ancho} | ${f.texto} | ${s(f.desbordeHorizontal)} | ${f.fueraDeVista.length} | ${f.recortes.length} | ${f.sinDesplazar.length ? 'no' : 'sí'} | ${f.interactivos} | ${f.tactiles.length} | ${fuentes} |`,
    );
  }
  return out.join('\n');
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
      await mkdir(join(RAIZ, 'capturas', slug), { recursive: true });
      // Movimiento: con y sin prefers-reduced-motion, las duraciones efectivas deben ser las del token.
      const tk = await cargarTokens(slug);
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
          for (const p of PANTALLAS) {
            const pag = await abrir(ctx, `${url}/mockups/${slug}/${p}.html`);
            const nombre = `capturas/${slug}/${p}-${ancho}x${alto}-${tema}.png`;
            await pag.screenshot({ path: join(RAIZ, nombre), animations: 'disabled' });
            generadas.push(nombre);
            if (tema === 'claro') filas.push({ direccion: slug, pantalla: p, ancho, texto: '100 %', ...(await pag.evaluate(revisarPagina)) });
            await pag.close();
          }
          await ctx.close();
        }
        // Texto al 130 %: comprobación en ambas pantallas; captura de Inicio a 360 con el alto completo.
        const ctx = await navegador.newContext({ viewport: { width: ancho, height: alto }, deviceScaleFactor: ESCALA_DISPOSITIVO, colorScheme: 'light' });
        for (const p of PANTALLAS) {
          const pag = await abrir(ctx, `${url}/mockups/${slug}/${p}.html`, 1.3);
          filas.push({ direccion: slug, pantalla: p, ancho, texto: '130 %', ...(await pag.evaluate(revisarPagina)) });
          if (p === 'inicio' && ancho === 360) {
            const altoTotal = await pag.evaluate(() => document.documentElement.scrollHeight);
            await pag.setViewportSize({ width: ancho, height: Math.max(alto, altoTotal) });
            await pag.waitForTimeout(50);
            const nombre = `capturas/${slug}/inicio-360-texto-130-claro.png`;
            await pag.screenshot({ path: join(RAIZ, nombre), animations: 'disabled' });
            generadas.push(nombre);
          }
          await pag.close();
        }
        await ctx.close();
      }
    }
    const tokens = [];
    for (const slug of lista) tokens.push(await cargarTokens(slug));
    for (const t of tokens) generadas.push(await lamina(navegador, url, t.slug, t));
    if (completo) generadas.push(await laminaGeneral(navegador, url, tokens));
  } finally {
    await navegador.close();
    await cerrar();
  }

  for (const g of generadas) console.log(g);
  const malMovimiento = movimiento.filter((x) => !x.iguales || (x.modo === 'reduce' && x.cursor !== 'none'));
  for (const m of malMovimiento) console.log(`[revisar] movimiento ${m.direccion} ${m.modo}: ${JSON.stringify(m.leido)} cursor ${m.cursor}`);
  const problemas =filas.filter((f) => f.desbordeHorizontal || f.fueraDeVista.length || f.recortes.length || f.tactiles.length || f.fuentes.some((x) => x.cargadas === 0) || (f.texto === '100 %' && f.sinDesplazar.length));
  for (const f of problemas) {
    console.log(`\n[revisar] ${f.direccion} ${f.pantalla} ${f.ancho} texto ${f.texto}`);
    if (f.desbordeHorizontal) console.log(`  desborde: documento ${f.anchoDocumento} > vista ${f.anchoVista}`);
    for (const x of f.fueraDeVista) console.log(`  fuera de la vista: ${x}`);
    for (const x of f.recortes) console.log(`  recortado: ${x}`);
    for (const x of f.tactiles) console.log(`  objetivo pequeño: ${x.elemento} ${x.ancho}x${x.alto}`);
    for (const x of f.fuentes.filter((y) => y.cargadas === 0)) console.log(`  fuente sin cargar: ${x.familia}`);
    if (f.texto === '100 %') for (const x of f.sinDesplazar) console.log(`  acción principal fuera de la primera pantalla: ${x}`);
  }
  console.log(`\nCapturas: ${generadas.length}. Pantallas con algo que revisar: ${problemas.length} de ${filas.length}. Chromium ${version}.`);

  if (completo) {
    await mkdir(join(RAIZ, 'herramientas', 'resultados'), { recursive: true });
    await writeFile(join(RAIZ, 'herramientas', 'resultados', 'verificacion.json'), JSON.stringify({ chromium: version, deviceScaleFactor: ESCALA_DISPOSITIVO, filas, movimiento, capturas: generadas }, null, 2) + '\n');
    let doc = await readFile(join(RAIZ, 'direcciones.md'), 'utf8');
    const md = [
      `_Generado por \`herramientas/capturas.mjs\` con Playwright y Chromium ${version}. Texto al 130 %: \`html { font-size: 130% }\`, que escala todo lo que está en rem (el texto) y deja en dp el espaciado, como hace Android con sp y dp. Detalle por elemento en \`herramientas/resultados/verificacion.json\`._`,
      '',
      tablaVerificacion(filas),
      '',
      '**Movimiento.** Duraciones efectivas leídas de las variables CSS en Chromium, con `prefers-reduced-motion` emulado en `no-preference` y en `reduce`, comparadas con los valores del token.',
      '',
      '| Dirección | Modo | Duraciones iguales al token | Animación del cursor | Valores leídos |',
      '|---|---|---|---|---|',
      ...movimiento.map((m) => `| ${m.direccion} | ${m.modo} | ${m.iguales ? 'sí' : '**no**'} | ${m.cursor} | ${Object.entries(m.leido).map(([k, v]) => `${k} ${v}`).join(', ')} |`),
    ].join('\n');
    doc = reemplazarEntre(doc, '<!-- generado:verificacion -->', '<!-- /generado:verificacion -->', md);
    await writeFile(join(RAIZ, 'direcciones.md'), doc);
  }
  if (problemas.length || malMovimiento.length) process.exitCode = 1;
}

await principal();
