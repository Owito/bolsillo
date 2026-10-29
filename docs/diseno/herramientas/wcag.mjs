// Cálculo de contraste según WCAG 2.1 (definiciones de "relative luminance" y "contrast ratio").
// https://www.w3.org/TR/WCAG21/#dfn-relative-luminance
// Se usa el umbral 0,03928 tal como lo publica WCAG 2.1. Los colores con transparencia se
// componen sobre el color de abajo antes de medir (composición alfa estándar, "source over").

/** Convierte "#RRGGBB", "#RGB", "rgb(r, g, b)" o "rgba(r, g, b, a)" a {r, g, b, a} (0..255, a 0..1). */
export function parseColor(texto) {
  const t = String(texto).trim().toLowerCase();
  let m = t.match(/^#([0-9a-f]{3})$/);
  if (m) {
    const [r, g, b] = m[1].split('').map((c) => parseInt(c + c, 16));
    return { r, g, b, a: 1 };
  }
  m = t.match(/^#([0-9a-f]{6})([0-9a-f]{2})?$/);
  if (m) {
    const n = parseInt(m[1], 16);
    const a = m[2] ? parseInt(m[2], 16) / 255 : 1;
    return { r: (n >> 16) & 255, g: (n >> 8) & 255, b: n & 255, a };
  }
  m = t.match(/^rgba?\(\s*([\d.]+)[\s,]+([\d.]+)[\s,]+([\d.]+)(?:[\s,/]+([\d.]+%?))?\s*\)$/);
  if (m) {
    let a = 1;
    if (m[4] !== undefined) a = m[4].endsWith('%') ? parseFloat(m[4]) / 100 : parseFloat(m[4]);
    return { r: +m[1], g: +m[2], b: +m[3], a };
  }
  throw new Error(`Color no reconocido: ${texto}`);
}

/** Compone un color (posiblemente translúcido) sobre un fondo opaco. */
export function componer(arriba, abajo) {
  const a = arriba.a;
  return {
    r: arriba.r * a + abajo.r * (1 - a),
    g: arriba.g * a + abajo.g * (1 - a),
    b: arriba.b * a + abajo.b * (1 - a),
    a: 1,
  };
}

function canal(c) {
  const s = c / 255;
  return s <= 0.03928 ? s / 12.92 : ((s + 0.055) / 1.055) ** 2.4;
}

/** Luminancia relativa WCAG 2.1 de un color opaco. */
export function luminancia(color) {
  const c = typeof color === 'string' ? parseColor(color) : color;
  return 0.2126 * canal(c.r) + 0.7152 * canal(c.g) + 0.0722 * canal(c.b);
}

/** Razón de contraste WCAG 2.1 entre dos colores opacos (siempre >= 1). */
export function contraste(a, b) {
  const la = luminancia(a);
  const lb = luminancia(b);
  const [claro, oscuro] = la > lb ? [la, lb] : [lb, la];
  return (claro + 0.05) / (oscuro + 0.05);
}

/** "#RRGGBB" de un color {r,g,b}. */
export function aHex(c) {
  const h = (n) => Math.round(n).toString(16).padStart(2, '0');
  return `#${h(c.r)}${h(c.g)}${h(c.b)}`.toUpperCase();
}

/**
 * Texto grande según WCAG 2.1: al menos 18 pt (24 px CSS) o al menos 14 pt (18,66 px CSS) en negrita.
 * Se considera negrita un peso de 700 o más.
 */
export function esTextoGrande(tamanoPx, peso) {
  return tamanoPx >= 24 || (tamanoPx >= 18.66 && Number(peso) >= 700);
}

/** Muestra una razón con dos decimales y coma decimal, truncando (nunca redondea hacia arriba). */
export function formatoRazon(r) {
  const truncado = Math.floor(r * 100) / 100;
  return `${truncado.toFixed(2).replace('.', ',')}:1`;
}
