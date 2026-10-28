# Diseño de Bolsillo: tres direcciones visuales

Material del paso 1b del plan ([`docs/PLAN.md`](../PLAN.md), sección 2.2): tres direcciones visuales
para elegir antes de programar pantallas. Aquí no hay código de la app; solo documentación, tokens,
mockups HTML y sus capturas.

## Índice

| Qué | Dónde |
|---|---|
| Las tres direcciones: concepto, tokens, mapeo a Material 3, tensión, autoevaluación, contrastes y verificaciones | [`direcciones.md`](direcciones.md) |
| Lámina general (las tres lado a lado, 412 dp, claro y oscuro) | [`capturas/lamina-general.png`](capturas/lamina-general.png) |
| Lámina por dirección (Inicio y Registro, claro y oscuro, 412 dp) | [`capturas/libreta/lamina.png`](capturas/libreta/lamina.png), [`capturas/sereno/lamina.png`](capturas/sereno/lamina.png), [`capturas/cartel/lamina.png`](capturas/cartel/lamina.png) |
| Capturas de pantalla (24: 3 direcciones x 2 pantallas x 2 tamaños x 2 temas) | `capturas/<direccion>/<pantalla>-<ancho>x<alto>-<tema>.png` |
| Inicio con el texto al 130 % (una por dirección) | `capturas/<direccion>/inicio-360-texto-130-claro.png` |
| Tokens (fuente única, claro y oscuro, con el porqué de cada valor) | [`tokens/libreta.json`](tokens/libreta.json), [`tokens/sereno.json`](tokens/sereno.json), [`tokens/cartel.json`](tokens/cartel.json) |
| Mockups autocontenidos (CSS e iconos dentro del HTML; fuentes locales) | `mockups/<direccion>/inicio.html` y `registro.html` |
| Estilo de componentes de cada dirección (se inyecta en sus HTML) | `mockups/<direccion>/estilo.css` |
| Iconos propios (retícula de 24) | [`mockups/iconos.svg`](mockups/iconos.svg) |
| Fuentes empaquetadas con su licencia | `fuentes/<familia>/` |
| Herramientas: construcción, contraste WCAG y capturas | [`herramientas/`](herramientas/) |
| Resultados medidos (JSON) | `herramientas/resultados/contrastes.json`, `herramientas/resultados/verificacion.json` |

## Cómo regenerar todo

Requisitos: Node 22 y el Chromium de Playwright. Versiones con las que se generó lo que está en el
repositorio: Node 22.23.2, Playwright 1.64.1 (fijado en `package.json`) y Chromium 156.0.8078.4
(revisión 1248 de Playwright).

```sh
cd docs/diseno/herramientas
npm ci
npx playwright install chromium   # solo si ese Chromium no está instalado
npm run todo                      # construir + contrastes + capturas
```

Cada paso por separado:

| Comando | Qué hace |
|---|---|
| `npm run construir` | Lee `tokens/*.json` y escribe, entre marcadores, las variables CSS (claro y oscuro), las clases tipográficas y los `@font-face` en cada mockup, junto con su `estilo.css` y los iconos; también escribe las tablas de tokens y de Material 3 en `direcciones.md`. |
| `npm run contrastes` | Abre cada mockup en Chromium, en claro y en oscuro, recorre todos los textos visibles y calcula el contraste WCAG 2.1 de cada par texto y fondo efectivo (incluido el peor caso contra la textura), mide los elementos gráficos marcados con `data-contraste` y el anillo de foco recorriendo la pantalla con Tab. Escribe `resultados/contrastes.json` y las tablas de contraste de `direcciones.md`. Sale con código 1 si algo no cumple. |
| `npm run capturas` | Genera las 24 capturas (deviceScaleFactor 2), las de texto al 130 % y las láminas; comprueba desborde horizontal, texto recortado, que la acción principal se vea sin desplazar, objetivos táctiles de al menos 48 dp, fuentes cargadas y la reducción de movimiento. Escribe `resultados/verificacion.json` y la tabla de verificación de `direcciones.md`. Sale con código 1 si algo no cumple. |
| `npm run servir` | Sirve `docs/diseno` en `http://127.0.0.1:4173` para ver los mockups vivos. |

Los mockups se abren por HTTP y no con doble clic porque Chromium bloquea las fuentes cargadas desde
`file://`. Para ver el tema oscuro, cambia el tema del sistema o agrega `data-tema="oscuro"` al
elemento `html`.

La fórmula de contraste está en [`herramientas/wcag.mjs`](herramientas/wcag.mjs) (luminancia relativa y
razón de contraste tal como las define WCAG 2.1, con el umbral 0,03928). Las razones se truncan a dos
decimales, nunca se redondean hacia arriba.

## Fuentes y licencias

Todas con SIL Open Font License 1.1, sin nombres de fuente reservados. La licencia se verificó en tres
lugares: el campo `license` del `METADATA.pb` de cada familia en el repositorio google/fonts, el
`OFL.txt` oficial de ese mismo repositorio (es el que se incluye en cada carpeta) y la URL de licencia
que trae el propio archivo de fuente (tabla `name`, identificador 14), leída con fontTools.

| Familia | Uso | Archivos | Licencia | Origen |
|---|---|---|---|---|
| Newsreader | Libreta, toda la interfaz | `fuentes/newsreader/` (normal e itálica, variable opsz y wght) | [OFL 1.1](fuentes/newsreader/OFL.txt) | google/fonts `ofl/newsreader`, vía `@fontsource-variable/newsreader` 5.3.0, subconjunto latin |
| Manrope | Sereno, toda la interfaz | `fuentes/manrope/` (variable wght) | [OFL 1.1](fuentes/manrope/OFL.txt) | google/fonts `ofl/manrope`, vía `@fontsource-variable/manrope` 5.3.0, subconjunto latin |
| Instrument Serif | Sereno, solo el saldo | `fuentes/instrument-serif/` (itálica 400) | [OFL 1.1](fuentes/instrument-serif/OFL.txt) | google/fonts `ofl/instrumentserif`, vía `@fontsource/instrument-serif` 5.3.0, subconjunto latin |
| Archivo | Cartel, toda la interfaz | `fuentes/archivo/` (variable wdth y wght) | [OFL 1.1](fuentes/archivo/OFL.txt) | google/fonts `ofl/archivo`, vía `@fontsource-variable/archivo` 5.3.0, subconjunto latin |
| JetBrains Mono | Cartel, solo el sello de guardado | `fuentes/jetbrains-mono/` (variable wght) | [OFL 1.1](fuentes/jetbrains-mono/OFL.txt) | google/fonts `ofl/jetbrainsmono`, vía `@fontsource-variable/jetbrains-mono` 5.3.0, subconjunto latin |

El subconjunto latin cubre el español (tildes, eñe, signos de apertura) y el signo menos U+2212; se
comprobó con fontTools sobre cada archivo empaquetado.
