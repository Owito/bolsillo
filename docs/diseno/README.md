# Diseño de Bolsillo: direcciones visuales y dirección final

Material del paso 1b del plan ([`docs/PLAN.md`](../PLAN.md), sección 2.2). Primero se exploraron tres
direcciones visuales (Libreta, Sereno y Cartel); el 28-oct-2026 Carlos eligió **Cartel con la tipografía
de Libreta**, y de esa elección sale la dirección `final`: los tokens del tema y los mockups de las cinco
pantallas de las historias, más Inicio sin movimientos. Aquí no hay código de la app; solo
documentación, tokens, mockups HTML y sus capturas.

## Índice

| Qué | Dónde |
|---|---|
| **Dirección elegida:** decisiones de la mezcla, defecto corregido, tokens finales, contrastes, verificaciones, registro de decisión y obstáculos | [`direcciones.md`, sección Dirección elegida](direcciones.md#dirección-elegida) |
| Lámina de la dirección final (seis pantallas, 412 dp, claro arriba y oscuro abajo) | [`capturas/final/lamina.png`](capturas/final/lamina.png) |
| Capturas de la dirección final (24: 6 pantallas x 2 tamaños x 2 temas) | `capturas/final/<pantalla>-<ancho>x<alto>-<tema>.png` |
| Cada pantalla final con el texto al 130 % (360 dp, claro, alto completo) | `capturas/final/<pantalla>-360-texto-130-claro.png` |
| Tokens de la dirección final | [`tokens/final.json`](tokens/final.json) |
| Mockups de la dirección final | `mockups/final/inicio.html`, `inicio-vacio.html`, `registro.html`, `historial.html`, `categorias.html` y `resumen.html` |
| Las tres direcciones de exploración: concepto, tokens, mapeo a Material 3, tensión, autoevaluación, contrastes y verificaciones | [`direcciones.md`](direcciones.md), secciones 1 a 3 |
| Lámina general de la exploración (las tres lado a lado, 412 dp, claro y oscuro) | [`capturas/lamina-general.png`](capturas/lamina-general.png) |
| Lámina por dirección de exploración (Inicio y Registro, claro y oscuro, 412 dp) | [`capturas/libreta/lamina.png`](capturas/libreta/lamina.png), [`capturas/sereno/lamina.png`](capturas/sereno/lamina.png), [`capturas/cartel/lamina.png`](capturas/cartel/lamina.png) |
| Capturas de la exploración (24: 3 direcciones x 2 pantallas x 2 tamaños x 2 temas) | `capturas/<direccion>/<pantalla>-<ancho>x<alto>-<tema>.png` |
| Inicio de la exploración con el texto al 130 % (una por dirección) | `capturas/<direccion>/inicio-360-texto-130-claro.png` |
| Tokens de la exploración (fuente única, claro y oscuro, con el porqué de cada valor) | [`tokens/libreta.json`](tokens/libreta.json), [`tokens/sereno.json`](tokens/sereno.json), [`tokens/cartel.json`](tokens/cartel.json) |
| Mockups autocontenidos (CSS e iconos dentro del HTML; fuentes locales) | `mockups/<direccion>/*.html` |
| Estilo de componentes de cada dirección (se inyecta en sus HTML) | `mockups/<direccion>/estilo.css` |
| Iconos propios (retícula de 24) | [`mockups/iconos.svg`](mockups/iconos.svg) |
| Fuentes empaquetadas con su licencia | `fuentes/<familia>/` |
| Herramientas: construcción, contraste WCAG y capturas | [`herramientas/`](herramientas/) |
| Resultados medidos (JSON) | exploración: `herramientas/resultados/contrastes.json` y `verificacion.json`; final: `herramientas/resultados/contrastes-final.json` y `verificacion-final.json` |

## Cómo regenerar todo

Requisitos: Node 22 y el Chromium de Playwright. Versiones con las que se generó lo que está en el
repositorio: Node 22.23.2, Playwright 1.64.1 (fijado en `package.json`) y Chromium 156.0.8078.4
(revisión 1248 de Playwright).

```sh
cd docs/diseno/herramientas
npm ci
npx playwright install chromium   # solo si ese Chromium no está instalado
npm run todo                      # construir + contrastes + capturas, las cuatro direcciones
```

Solo la dirección final (lo que se hizo para generar `final`):

```sh
node construir.mjs final && node contrastes.mjs final && node capturas.mjs final
```

Cada paso por separado (los tres aceptan nombres de dirección como argumentos: `libreta`, `sereno`,
`cartel`, `final`; sin argumentos trabajan sobre las cuatro):

| Comando | Qué hace |
|---|---|
| `npm run construir` | Lee `tokens/*.json` y escribe, entre marcadores, las variables CSS (claro y oscuro), las clases tipográficas y los `@font-face` en cada mockup, junto con su `estilo.css` y los iconos; también escribe las tablas de tokens y de Material 3 en `direcciones.md`. Las pantallas de cada dirección salen del campo `pantallas` de su JSON (Inicio y Registro si no lo tiene). |
| `npm run contrastes` | Abre cada mockup en Chromium, en claro y en oscuro, recorre todos los textos visibles y calcula el contraste WCAG 2.1 de cada par texto y fondo efectivo (incluido el peor caso contra la textura), mide los elementos gráficos marcados con `data-contraste` y el anillo de foco recorriendo la pantalla con Tab (un anillo interior se mide contra el fondo del propio control). El mínimo de texto normal es 4,5:1, o el que declare la dirección en `contraste.textoNormal` (4,7:1 en `final`). Escribe `resultados/contrastes.json` (exploración) o `resultados/contrastes-final.json` y sus tablas en `direcciones.md`. Sale con código 1 si algo no cumple. |
| `npm run capturas` | Genera las capturas (deviceScaleFactor 2), las de texto al 130 % y las láminas. Comprueba desborde horizontal, texto recortado, que la acción principal se vea sin desplazar, objetivos táctiles de al menos 48 dp, fuentes cargadas, la reducción de movimiento, que ningún texto de menos de 14 sp vaya en mayúsculas sostenidas y que ningún contenido quede tapado por la acción principal, la barra de navegación u otro elemento fijo, en reposo y al desplazar hasta el final (intersección de cajas). Escribe `resultados/verificacion.json` (exploración) o `resultados/verificacion-final.json` y sus tablas en `direcciones.md`. Sale con código 1 si algo no cumple. |
| `npm run servir` | Sirve `docs/diseno` en `http://127.0.0.1:4173` para ver los mockups vivos. |

Las tres direcciones de exploración se conservan como registro: en ellas el contenido tapado y las
mayúsculas pequeñas se reportan como defecto conocido y no detienen `npm run capturas`. Para verlos
fallar sin escribir ningún archivo: `node capturas.mjs libreta sereno cartel --sin-capturas --estricto`.
En `final` cualquier problema termina con código 1.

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
| Newsreader | Libreta y final, toda la interfaz | `fuentes/newsreader/` (normal e itálica, variable opsz y wght) | [OFL 1.1](fuentes/newsreader/OFL.txt) | google/fonts `ofl/newsreader`, vía `@fontsource-variable/newsreader` 5.3.0, subconjunto latin |
| Manrope | Sereno, toda la interfaz | `fuentes/manrope/` (variable wght) | [OFL 1.1](fuentes/manrope/OFL.txt) | google/fonts `ofl/manrope`, vía `@fontsource-variable/manrope` 5.3.0, subconjunto latin |
| Instrument Serif | Sereno, solo el saldo | `fuentes/instrument-serif/` (itálica 400) | [OFL 1.1](fuentes/instrument-serif/OFL.txt) | google/fonts `ofl/instrumentserif`, vía `@fontsource/instrument-serif` 5.3.0, subconjunto latin |
| Archivo | Cartel, toda la interfaz | `fuentes/archivo/` (variable wdth y wght) | [OFL 1.1](fuentes/archivo/OFL.txt) | google/fonts `ofl/archivo`, vía `@fontsource-variable/archivo` 5.3.0, subconjunto latin |
| JetBrains Mono | Cartel y final, solo el sello de guardado | `fuentes/jetbrains-mono/` (variable wght) | [OFL 1.1](fuentes/jetbrains-mono/OFL.txt) | google/fonts `ofl/jetbrainsmono`, vía `@fontsource-variable/jetbrains-mono` 5.3.0, subconjunto latin |

El subconjunto latin cubre el español (tildes, eñe, signos de apertura) y el signo menos U+2212; se
comprobó con fontTools sobre cada archivo empaquetado.
