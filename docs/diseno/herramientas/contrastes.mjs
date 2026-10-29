// Calcula el contraste WCAG 2.1 de cada par texto/fondo que de verdad aparece en los mockups.
// No lee una lista de pares escrita a mano: abre cada pantalla en Chromium (claro y oscuro), recorre
// todos los textos visibles, toma el color computado del texto y su fondo efectivo (subiendo por los
// ancestros y componiendo las capas translúcidas), y mide con la fórmula de WCAG 2.1 (wcag.mjs).
//   - Si el fondo efectivo lleva textura, el texto se mide también contra cada color de la textura
//     (variable CSS --colores-textura) y se reporta el peor caso.
//   - Los elementos gráficos marcados con data-contraste (barras, iconos, bordes de controles,
//     estados elegidos) se miden contra el fondo adyacente con el mínimo de 3:1 (WCAG 1.4.11).
//   - El anillo de foco se mide recorriendo la pantalla con la tecla Tab (activa :focus-visible).
// Salida: para las tres direcciones de exploración, resultados/contrastes.json y el bloque
// generado:contrastes de direcciones.md; para cada dirección estricta (`final`, `cuenta-clara`),
// resultados/contrastes-<direccion>.json y el bloque generado:contrastes:<direccion> de su documento
// (direcciones.md o cuenta-clara.md). Cada salida se escribe solo si se midió su grupo completo.
// Uso: npm run contrastes                 (las cinco)
//      node contrastes.mjs cuenta-clara   (solo una)
// Termina con código 1 si algún par no cumple.
import { chromium } from 'playwright';
import { mkdir, writeFile } from 'node:fs/promises';
import { join } from 'node:path';
import { servir, RAIZ } from './servidor.mjs';
import { EXPLORACION, ESTRICTAS, pantallasDe, direccionesPedidas, cargarTokens, documentos, documentoDe } from './construir.mjs';
import { parseColor, componer, contraste, aHex, esTextoGrande, formatoRazon } from './wcag.mjs';

const TEMAS = { claro: 'light', oscuro: 'dark' };
const NOMBRE_PANTALLA = { inicio: 'Inicio', 'inicio-vacio': 'Inicio sin movimientos', registro: 'Registro', historial: 'Historial', categorias: 'Categorías', resumen: 'Resumen' };
const CUANTAS = ['', 'la', 'las dos', 'las tres', 'las cuatro', 'las cinco', 'las seis', 'las siete', 'las ocho'];

/** "las seis pantallas (Inicio, ..., Categorías y Resumen)", para el encabezado del informe. */
function describirPantallas(pantallas) {
  const n = pantallas.map((p) => NOMBRE_PANTALLA[p] ?? p);
  const lista = n.length > 1 ? `${n.slice(0, -1).join(', ')} y ${n.at(-1)}` : n[0];
  return `${CUANTAS[n.length] ?? `las ${n.length}`} pantalla${n.length > 1 ? 's' : ''} (${lista})`;
}

/** Dentro de la página: devuelve los textos, los gráficos y una función para leer el foco. */
function recolectar() {
  const capas = (desde) => {
    const out = [];
    for (let n = desde; n && n.nodeType === 1; n = n.parentElement) {
      const cs = getComputedStyle(n);
      out.push({ color: cs.backgroundColor, imagen: cs.backgroundImage !== 'none' });
    }
    return out;
  };
  const opacidad = (el) => {
    let o = 1;
    for (let n = el; n && n.nodeType === 1; n = n.parentElement) o *= parseFloat(getComputedStyle(n).opacity);
    return o;
  };
  const visible = (el) => {
    const cs = getComputedStyle(el);
    if (cs.display === 'none' || cs.visibility === 'hidden' || el.closest('.sr')) return false;
    const r = el.getBoundingClientRect();
    return r.width > 0 && r.height > 0;
  };
  const textos = [];
  for (const el of document.querySelectorAll('body *')) {
    if (!visible(el)) continue;
    const propio = [...el.childNodes].filter((n) => n.nodeType === 3).map((n) => n.textContent).join('').replace(/\s+/g, ' ').trim();
    if (!propio) continue;
    const cs = getComputedStyle(el);
    textos.push({
      texto: propio.slice(0, 48),
      color: cs.color,
      tamano: parseFloat(cs.fontSize),
      peso: cs.fontWeight,
      capas: capas(el),
      textura: cs.getPropertyValue('--colores-textura'),
      opacidad: opacidad(el),
    });
  }
  const graficos = [];
  for (const el of document.querySelectorAll('[data-contraste]')) {
    if (!visible(el)) continue;
    const prop = el.dataset.contrasteProp || 'background-color';
    const cs = getComputedStyle(el);
    const valor = prop === 'border-color' ? cs.borderTopColor : prop === 'border-left-color' ? cs.borderLeftColor : cs.getPropertyValue(prop);
    // Un icono (color) se dibuja dentro del elemento; un relleno o un borde se compara con lo que lo rodea.
    const desde = prop === 'color' ? el : el.parentElement;
    graficos.push({ descripcion: el.dataset.contraste, color: valor, capas: capas(desde), textura: cs.getPropertyValue('--colores-textura'), opacidad: opacidad(el) });
  }
  return { textos, graficos };
}

function focoActual() {
  const el = document.activeElement;
  if (!el || el === document.body) return null;
  const cs = getComputedStyle(el);
  const capas = [];
  // Un anillo exterior se ve contra lo que rodea al control; uno interior (separación negativa),
  // contra el fondo del propio control.
  const desde = parseFloat(cs.outlineOffset) < 0 ? el : el.parentElement;
  for (let n = desde; n && n.nodeType === 1; n = n.parentElement) {
    const c = getComputedStyle(n);
    capas.push({ color: c.backgroundColor, imagen: c.backgroundImage !== 'none' });
  }
  const t = (el.getAttribute('aria-label') || el.textContent || '').trim().replace(/\s+/g, ' ').slice(0, 30);
  return {
    elemento: `${el.tagName.toLowerCase()} "${t}"`,
    indice: [...document.querySelectorAll('a[href], button, [tabindex]')].indexOf(el),
    visibleFoco: el.matches(':focus-visible'),
    estilo: cs.outlineStyle,
    ancho: parseFloat(cs.outlineWidth),
    color: cs.outlineColor,
    separacion: parseFloat(cs.outlineOffset),
    capas,
    textura: cs.getPropertyValue('--colores-textura'),
  };
}

/** Resuelve el fondo opaco efectivo a partir de las capas (de la más cercana a la raíz). */
function fondoEfectivo(capas) {
  let i = capas.findIndex((c) => parseColor(c.color).a >= 1);
  let base = i >= 0 ? parseColor(capas[i].color) : { r: 255, g: 255, b: 255, a: 1 };
  const conImagen = i >= 0 ? capas[i].imagen : false;
  for (let j = (i >= 0 ? i : capas.length) - 1; j >= 0; j--) {
    const c = parseColor(capas[j].color);
    if (c.a > 0) base = componer(c, base);
  }
  return { color: base, conTextura: conImagen };
}

const coloresTextura = (s) => (String(s).match(/#[0-9a-f]{6}/gi) ?? []).map((h) => parseColor(h));

function medir(colorPrimerPlano, capas, textura, opacidad) {
  const { color: fondo, conTextura } = fondoEfectivo(capas);
  let fg = parseColor(colorPrimerPlano);
  if (fg.a < 1 || opacidad < 1) fg = componer({ ...fg, a: fg.a * opacidad }, fondo);
  let razon = contraste(fg, fondo);
  let peorFondo = fondo;
  if (conTextura) {
    for (const tc of coloresTextura(textura)) {
      const r = contraste(fg, tc);
      if (r < razon) {
        razon = r;
        peorFondo = tc;
      }
    }
  }
  return { fg, fondo, peorFondo, razon, translucido: fg.a < 1 || opacidad < 1 };
}

function nombres(t, tema) {
  const m = new Map();
  for (const [n, c] of Object.entries(t.color)) {
    const h = c[tema].toUpperCase();
    m.set(h, m.has(h) ? `${m.get(h)} / ${n}` : n);
  }
  return (hex) => m.get(hex) ?? `${hex} (fuera de los tokens)`;
}

async function principal() {
  const lista = direccionesPedidas();
  const { url, cerrar } = await servir();
  const navegador = await chromium.launch();
  const version = navegador.version();
  const resultado = { chromium: version, formula: 'WCAG 2.1, luminancia relativa con umbral 0,03928', direcciones: {} };
  try {
    for (const slug of lista) {
      const t = await cargarTokens(slug);
      const pantallas = pantallasDe(t);
      // Mínimo para texto normal: 4,5:1 de WCAG, o el objetivo propio de la dirección si es mayor.
      const minNormal = Math.max(4.5, t.contraste?.textoNormal ?? 4.5);
      resultado.direcciones[slug] = { nombre: t.nombre, pantallas, minNormal, temas: {} };
      for (const [tema, esquema] of Object.entries(TEMAS)) {
        const nombre = nombres(t, tema);
        const textos = new Map();
        const graficos = new Map();
        const focos = [];
        const ctx = await navegador.newContext({ viewport: { width: 412, height: 915 }, deviceScaleFactor: 1, colorScheme: esquema });
        for (const p of pantallas) {
          const pag = await ctx.newPage();
          await pag.goto(`${url}/mockups/${slug}/${p}.html`, { waitUntil: 'load' });
          await pag.evaluate(() => document.fonts.ready);
          const datos = await pag.evaluate(recolectar);
          for (const x of datos.textos) {
            const m = medir(x.color, x.capas, x.textura, x.opacidad);
            const grande = esTextoGrande(x.tamano, x.peso);
            const clave = `${aHex(m.fg)}|${aHex(m.fondo)}|${aHex(m.peorFondo)}|${grande}`;
            const previo = textos.get(clave);
            if (previo) {
              previo.elementos++;
              if (previo.ejemplos.length < 2 && !previo.ejemplos.includes(x.texto)) previo.ejemplos.push(x.texto);
              previo.pantallas.add(p);
            } else {
              textos.set(clave, {
                texto: nombre(aHex(m.fg)),
                fondo: nombre(aHex(m.fondo)),
                peorFondo: aHex(m.peorFondo) !== aHex(m.fondo) ? nombre(aHex(m.peorFondo)) : null,
                hexTexto: aHex(m.fg),
                hexFondo: aHex(m.fondo),
                grande,
                minimo: grande ? 3 : minNormal,
                razon: m.razon,
                cumple: m.razon >= (grande ? 3 : minNormal),
                translucido: m.translucido,
                elementos: 1,
                ejemplos: [x.texto],
                pantallas: new Set([p]),
              });
            }
          }
          for (const g of datos.graficos) {
            const m = medir(g.color, g.capas, g.textura, g.opacidad);
            const clave = `${g.descripcion}|${aHex(m.fg)}|${aHex(m.fondo)}`;
            if (!graficos.has(clave)) {
              graficos.set(clave, { descripcion: g.descripcion, color: nombre(aHex(m.fg)), fondo: nombre(aHex(m.fondo)), peorFondo: aHex(m.peorFondo) !== aHex(m.fondo) ? nombre(aHex(m.peorFondo)) : null, razon: m.razon, minimo: 3, cumple: m.razon >= 3, pantalla: p });
            }
          }
          // Foco: recorrer con Tab hasta volver al primero.
          const vistos = new Set();
          for (let i = 0; i < 80; i++) {
            await pag.keyboard.press('Tab');
            const f = await pag.evaluate(focoActual);
            if (!f) continue;
            const firma = `${f.elemento}@${f.indice}`;
            if (vistos.has(firma)) break;
            vistos.add(firma);
            const m = medir(f.color, f.capas, f.textura, 1);
            focos.push({ pantalla: p, elemento: f.elemento, visibleFoco: f.visibleFoco, estilo: f.estilo, ancho: f.ancho, separacion: f.separacion, color: nombre(aHex(m.fg)), fondo: nombre(aHex(m.fondo)), razon: m.razon, cumple: f.visibleFoco && f.estilo !== 'none' && f.ancho >= 2 && m.razon >= 3 });
          }
          await pag.close();
        }
        await ctx.close();
        const listaTextos = [...textos.values()].map((x) => ({ ...x, pantallas: [...x.pantallas] })).sort((a, b) => a.razon - b.razon);
        const listaGraficos = [...graficos.values()].sort((a, b) => a.razon - b.razon);
        resultado.direcciones[slug].temas[tema] = { textos: listaTextos, graficos: listaGraficos, focos };
      }
    }
  } finally {
    await navegador.close();
    await cerrar();
  }

  const min = (arr) => (arr.length ? Math.min(...arr.map((x) => x.razon)) : null);
  const fallas = [];
  for (const [slug, d] of Object.entries(resultado.direcciones)) {
    for (const [tema, r] of Object.entries(d.temas)) {
      fallas.push(...[...r.textos, ...r.graficos, ...r.focos].filter((x) => !x.cumple).map((x) => ({ slug, tema, ...x })));
    }
  }

  // ---------- Informe ----------
  function informe(slugs, dePantallas, archivo) {
    const md = [];
    md.push(`_Generado por \`herramientas/contrastes.mjs\` con Playwright y Chromium ${resultado.chromium}. Fórmula de luminancia relativa y razón de contraste de WCAG 2.1 (umbral 0,03928), sin redondear hacia arriba: las razones se truncan a dos decimales. Los pares salen del DOM renderizado de ${dePantallas}, no de una lista escrita a mano. Detalle completo en \`herramientas/resultados/${archivo}\`._`);
    md.push('');
    md.push('**Resumen por dirección y tema** (el mínimo es el peor par encontrado; "texto grande" es 24 px o más, o 18,66 px o más en negrita).');
    md.push('');
    const exige = Math.max(...slugs.map((x) => resultado.direcciones[x].minNormal));
    md.push(`| Dirección | Tema | Pares de texto | Mínimo texto normal (exige ${String(exige).replace('.', ',')}:1${exige > 4.5 ? ', objetivo propio; WCAG pide 4,5:1' : ''}) | Mínimo texto grande (exige 3:1) | Mínimo gráficos y estados (exige 3:1) | Foco: elementos, mínimo (exige 3:1) | Resultado |`);
    md.push('|---|---|---|---|---|---|---|---|');
    for (const slug of slugs) {
      const d = resultado.direcciones[slug];
      for (const [tema, r] of Object.entries(d.temas)) {
        const malos = [...r.textos, ...r.graficos, ...r.focos].filter((x) => !x.cumple);
        const f = (v) => (v === null ? 'sin pares' : formatoRazon(v));
        md.push(`| ${d.nombre} | ${tema} | ${r.textos.length} | ${f(min(r.textos.filter((x) => !x.grande)))} | ${f(min(r.textos.filter((x) => x.grande)))} | ${f(min(r.graficos))} | ${r.focos.length}, ${f(min(r.focos))} | ${malos.length ? `**${malos.length} no cumplen**` : 'cumple AA'} |`);
      }
    }
    for (const slug of slugs) {
      const d = resultado.direcciones[slug];
      md.push('', `<details><summary><strong>${d.nombre}</strong>: todos los pares medidos</summary>`, '');
      for (const [tema, r] of Object.entries(d.temas)) {
        md.push(`**${d.nombre}, tema ${tema}: texto**`, '');
        md.push('| Texto | Fondo | Peor caso con textura | Razón | Tamaño | Mínimo | Cumple | Ejemplo |');
        md.push('|---|---|---|---|---|---|---|---|');
        for (const x of r.textos) {
          md.push(`| \`${x.texto}\` | \`${x.fondo}\` | ${x.peorFondo ? `\`${x.peorFondo}\`` : 'sin textura'} | ${formatoRazon(x.razon)} | ${x.grande ? 'grande' : 'normal'} | ${String(x.minimo).replace('.', ',')}:1 | ${x.cumple ? 'sí' : '**no**'} | ${x.ejemplos.map((e) => e.replace(/\|/g, '/')).join(' / ')} |`);
        }
        md.push('', `**${d.nombre}, tema ${tema}: gráficos, estados y foco**`, '');
        md.push('| Elemento | Color | Fondo adyacente | Razón | Mínimo | Cumple |');
        md.push('|---|---|---|---|---|---|');
        for (const g of r.graficos) md.push(`| ${g.descripcion} (${g.pantalla}) | \`${g.color}\` | \`${g.fondo}\`${g.peorFondo ? ` (peor caso \`${g.peorFondo}\`)` : ''} | ${formatoRazon(g.razon)} | 3:1 | ${g.cumple ? 'sí' : '**no**'} |`);
        const porColor = new Map();
        for (const f of r.focos) {
          const k = `${f.color}|${f.fondo}|${f.ancho}|${f.separacion}`;
          const v = porColor.get(k) ?? { ...f, n: 0, malos: 0 };
          v.n++;
          if (!f.cumple) v.malos++;
          v.razon = Math.min(v.razon, f.razon);
          porColor.set(k, v);
        }
        for (const v of porColor.values()) md.push(`| anillo de foco, ${v.n} elementos (${String(v.ancho).replace('.', ',')} px, separación ${String(v.separacion).replace('.', ',')} px) | \`${v.color}\` | \`${v.fondo}\` | ${formatoRazon(v.razon)} | 3:1 | ${v.malos ? `**${v.malos} no**` : 'sí'} |`);
        md.push('');
      }
      md.push('</details>');
    }
    return md.join('\n');
  }

  await mkdir(join(RAIZ, 'herramientas', 'resultados'), { recursive: true });
  const docs = documentos();
  if (EXPLORACION.every((s) => lista.includes(s))) {
    const parcial = { ...resultado, direcciones: Object.fromEntries(EXPLORACION.map((s) => [s, resultado.direcciones[s]])) };
    await writeFile(join(RAIZ, 'herramientas', 'resultados', 'contrastes.json'), JSON.stringify(parcial, null, 2) + '\n');
    await docs.reemplazar('direcciones.md', '<!-- generado:contrastes -->', '<!-- /generado:contrastes -->', informe(EXPLORACION, 'Inicio y Registro', 'contrastes.json'));
  }
  for (const slug of ESTRICTAS.filter((s) => lista.includes(s))) {
    const archivo = `contrastes-${slug}.json`;
    const parcial = { ...resultado, direcciones: { [slug]: resultado.direcciones[slug] } };
    await writeFile(join(RAIZ, 'herramientas', 'resultados', archivo), JSON.stringify(parcial, null, 2) + '\n');
    await docs.reemplazar(documentoDe(slug), `<!-- generado:contrastes:${slug} -->`, `<!-- /generado:contrastes:${slug} -->`, informe([slug], describirPantallas(resultado.direcciones[slug].pantallas), archivo));
  }
  await docs.guardar();

  for (const [, d] of Object.entries(resultado.direcciones)) {
    for (const [tema, r] of Object.entries(d.temas)) {
      console.log(`${d.nombre.padEnd(8)} ${tema.padEnd(7)} textos ${String(r.textos.length).padStart(2)}  min normal ${formatoRazon(min(r.textos.filter((x) => !x.grande)) ?? 0)}  min grande ${formatoRazon(min(r.textos.filter((x) => x.grande)) ?? 0)}  graficos ${formatoRazon(min(r.graficos) ?? 0)}  foco ${r.focos.length} ${formatoRazon(min(r.focos) ?? 0)}`);
    }
  }
  for (const f of fallas) console.log(`NO CUMPLE ${f.slug} ${f.tema}: ${f.texto ?? f.descripcion ?? f.elemento} sobre ${f.fondo} = ${formatoRazon(f.razon)}`);
  console.log(`Fallas: ${fallas.length}`);
  if (fallas.length) process.exitCode = 1;
}

await principal();
