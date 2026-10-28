# Direcciones visuales de Bolsillo

Paso 1b del plan ([`docs/PLAN.md`](../PLAN.md), sección 2.2): tres direcciones distintas, aplicadas a
las mismas dos pantallas clave (Inicio y Registro), a 360 y 412 dp de ancho, en claro y en oscuro.
Carlos elige una o pide una mezcla; de la elegida salen los tokens del tema de Material 3 y los mockups
de las cinco pantallas.

Marcas, como en el plan: ✅ verificado (con el comando o archivo que lo respalda) · 🟡 inferido (de qué)
· ❓ no se sabe (y cómo averiguarlo).

**Decisión (28-oct-2026):** Carlos eligió Cartel con la tipografía de Libreta. La dirección resultante,
`final`, con sus tokens, las seis pantallas, los contrastes medidos y el registro de decisión, está en
[Dirección elegida](#dirección-elegida), al final de este documento. Las secciones 1 a 3 quedan como
registro de la exploración.

**Para mirar primero:** la lámina general [`capturas/lamina-general.png`](capturas/lamina-general.png)
y la lámina de cada dirección (enlazadas en su sección). Los mockups vivos se abren con `npm run servir`
(ver [`README.md`](README.md)).

![Las tres direcciones lado a lado](capturas/lamina-general.png)

## Lo que es igual en las tres

- **Contenido:** octubre de 2026; ingresos $ 3.200.000, gastos $ 2.145.300, saldo $ 1.054.700; Ocio
  pasó su tope ($ 236.000 de $ 200.000); seis categorías que suman los gastos del mes; los mismos cuatro
  movimientos. ✅ La aritmética se comprobó con un cálculo en Node: 3.200.000 menos 2.145.300 da
  1.054.700, las seis categorías suman 2.145.300 y los porcentajes de Cartel suman 100,0.
- **Tres pasos para un gasto (I-05):** 1, monto con teclado propio; 2, categoría como opción táctil;
  3, guardar. Los tres pasos están numerados en pantalla en las tres direcciones, con un monto a medio
  escribir ($ 18.500) y Ocio elegida.
- **El tope informa y nunca bloquea (I-04):** en Inicio es un aviso con tono de nota, no de error; en
  Registro, al elegir Ocio, una línea dice "Ocio ya pasó su tope del mes. Igual se guarda." y el botón
  Guardar sigue activo.
- **El color nunca es la única señal:** el ingreso lleva signo +, el gasto signo −, y cada movimiento un
  icono de bolsillo con la flecha que entra o sale. Para lectores de pantalla cada monto lleva el texto
  oculto "Gasto" o "Ingreso". El signo menos es el carácter matemático U+2212 (no es un guion), con
  espacio no separable para que el signo no se separe de la cifra cuando el texto crece.
- **Iconos propios** ([`mockups/iconos.svg`](mockups/iconos.svg)): un solo dibujo en retícula de 24 y
  cada dirección decide el grosor y los remates del trazo (redondo y fino en Libreta, redondo y medio en
  Sereno, cuadrado y grueso en Cartel). Nada de librerías de iconos.
- **Barra de estado en modo avión:** recuerda en cada pantalla que la app funciona sin red (I-02).
- **Accesibilidad de base:** objetivos táctiles de al menos 48 x 48 dp, foco visible con anillo propio,
  texto en `rem` (equivale a sp) y espaciado en px (equivale a dp), así que al subir el tamaño de letra
  crece el texto y no el espaciado, como en Android. Las cifras gigantes tienen un tope relativo al ancho
  para no desbordarse; 🟡 es la misma idea del escalado no lineal de Android 14 (los tamaños grandes
  crecen menos), pero no se comprobó en un teléfono.
- **Reducción de movimiento:** cada token de duración trae su valor reducido y el CSS generado lo aplica
  con `prefers-reduced-motion`; el cursor deja de parpadear. ✅ Comprobado en Chromium (tabla de
  movimiento en la sección de verificación).

## Comparación rápida

| | Libreta | Sereno | Cartel |
|---|---|---|---|
| Tema de partida | claro: papel crema | oscuro: grafito | claro: pliego, que se invierte en oscuro |
| Paleta | tinta, papel, verde de libro mayor, ocre | grafito verdoso, luna, una sola lumbre cálida | imprenta, pliego, amarillo señal, minio |
| Tipografía | Newsreader (serif con eje óptico) en todo | Manrope; Instrument Serif itálica solo en el saldo | Archivo (eje de ancho); JetBrains Mono solo en el sello |
| Escala | modular 1,2, suave | pocos pasos y un salto grande | 12, 16, 24 y cifras de 72 a 80 |
| Forma | radios 2, 6 y 999 según el rol | radios 14, 18, 28 y 999, crecen con el objeto | 0 en todo; bordes de 1, 2 y 8 dp |
| Luz | sin sombras; renglones y papel hundido | elevación tonal, sin sombras | sombra dura solo en la acción principal |
| Textura | fibras de papel y línea de margen | grano fino | retícula de cuatro columnas a la vista |
| Densidad | media, filas de 52 dp | aireada, márgenes de 24 dp, filas de 64 dp | alta, filetes, filas de 56 dp |
| Movimiento | hoja que se posa, 90 a 280 ms | lento y suave, 140 a 480 ms | mecánico, 80 a 220 ms |
| Acción principal | botón de tinta "Anotar" | píldora de lumbre "Anotar" | bloque amarillo "Registrar" con sombra dura |
| Tensión (una sola) | el saldo cruza la línea del margen | el saldo en serif itálica | el sello técnico en monoespaciada |

## 1. Libreta

**Concepto.** La libreta donde en la casa se llevaban las cuentas: papel crema, tinta, renglones y
números en columna. Cada cifra se lee como una suma hecha a mano y revisada sin afán. Calidez de papel
con la precisión de un contador.

**Lámina:** [`capturas/libreta/lamina.png`](capturas/libreta/lamina.png) · mockups:
[`inicio.html`](mockups/libreta/inicio.html), [`registro.html`](mockups/libreta/registro.html)

![Libreta](capturas/libreta/lamina.png)

**Decisiones de composición.** Una columna de margen a la izquierda, con su línea roja, guarda el día
de cada movimiento, el icono del aviso (como nota al margen) y el número de cada paso del registro. El
balance se escribe como una suma de libro: ingresos, gastos, una raya y el total con doble raya. "En qué
se te va" usa barras que hacen de puntos guía, como el índice de un libro. La acción principal es tinta
sobre papel, porque anotar es escribir.

### Tokens

<!-- generado:tokens:libreta -->
_Generado desde [`tokens/libreta.json`](tokens/libreta.json) con `npm run construir`._

#### Color

| Token | Claro | Oscuro | Rol | Por qué |
|---|---|---|---|---|
| `papel` | `#F4EEE3` | `#1B1712` | fondo y superficie base | Crema de libreta. En claro evita el blanco puro, que encandila y delata plantilla; en oscuro es papel carbón tibio (marrón casi negro), no el gris azulado de los temas oscuros por defecto. |
| `papel-fibra` | `#EAE1D0` | `#231E18` | textura: fibras del papel | Un tono apenas distinto del papel para dibujar fibras cortas. Como hay texto encima, el script de contraste lo mide como peor caso del fondo. |
| `papel-hundido` | `#EAE1D1` | `#29231C` | contenedor: teclas y barra de navegación | Una hoja más gastada, no una tarjeta que flota: los contenedores se hunden en el papel en vez de levantarse con sombra. |
| `papel-ocre` | `#F4E3BD` | `#3A2C12` | contenedor del aviso de tope | El color de un resaltador viejo sobre la libreta: se nota sin el rojo de alarma. |
| `tinta` | `#221B14` | `#F0E7D8` | texto principal, acción principal y foco | Negro tibio de estilógrafo, no #000: contraste alto sin la dureza del negro puro. La acción principal es de tinta porque anotar es escribir. |
| `lapiz` | `#5E5345` | `#BFB3A1` | texto secundario: etiquetas, fechas, notas | Grafito cálido para lo que acompaña a la cifra. Supera 4,5:1 en todos los fondos donde aparece, así que puede ir en texto pequeño. |
| `trazo` | `#82735F` | `#8E806C` | borde de controles | Borde de lo que se puede tocar. Llega a 3:1 contra el papel y el papel hundido, para que un control sin relleno no desaparezca. |
| `renglon` | `#D3C6B0` | `#3B342A` | renglones y separadores | Las líneas de la libreta. Son decorativas (separan filas que ya se distinguen por su texto), por eso no se les exige 3:1. |
| `margen` | `#D9917C` | `#7E4636` | línea de margen, decorativa | La línea roja del cuaderno escolar, apagada para no competir con el texto. Separa la columna de días y pasos del cuerpo de la página. |
| `verde-libro` | `#2D6744` | `#8FCB9F` | ingreso | Tinta verde de libro mayor para lo que entra. Va siempre con signo + y con la flecha que entra al bolsillo: el color nunca es la única señal. |
| `ocre` | `#7A4B06` | `#E8B65E` | alerta de tope: icono y énfasis | Ocre de lápiz de color. Informa que pasaste el tope sin el rojo de error: pasarse del tope no es una falla, y la app no lo trata como tal. |
| `bermellon` | `#A3301E` | `#F29C8A` | error de validación | Reservado a errores reales (por ejemplo, guardar un monto en cero). Distinto del ocre para que avisar y fallar no se confundan. |

#### Mapeo a roles de Material 3

La acción principal (primary) es la tinta, no un color de marca: el botón de anotar se ve como tinta sobre papel. El gasto no tiene color propio (es tinta), por decisión: gastar no es un error. Para Compose, cada fila es un campo de `ColorScheme` o de un `CompositionLocal` propio para los roles que Material 3 no trae.

| Rol | Token | Claro | Oscuro |
|---|---|---|---|
| `primary` | `tinta` | `#221B14` | `#F0E7D8` |
| `onPrimary` | `papel` | `#F4EEE3` | `#1B1712` |
| `surface` | `papel` | `#F4EEE3` | `#1B1712` |
| `onSurface` | `tinta` | `#221B14` | `#F0E7D8` |
| `onSurfaceVariant` | `lapiz` | `#5E5345` | `#BFB3A1` |
| `surfaceContainer` | `papel-hundido` | `#EAE1D1` | `#29231C` |
| `outline` | `trazo` | `#82735F` | `#8E806C` |
| `outlineVariant` | `renglon` | `#D3C6B0` | `#3B342A` |
| `error` | `bermellon` | `#A3301E` | `#F29C8A` |
| `onError` | `papel` | `#F4EEE3` | `#1B1712` |
| propio `ingreso` | `verde-libro` | `#2D6744` | `#8FCB9F` |
| propio `gasto` | `tinta` | `#221B14` | `#F0E7D8` |
| propio `alertaTope` | `ocre` | `#7A4B06` | `#E8B65E` |
| propio `alertaTopeContenedor` | `papel-ocre` | `#F4E3BD` | `#3A2C12` |
| propio `onAlertaTopeContenedor` | `tinta` | `#221B14` | `#F0E7D8` |
| propio `foco` | `tinta` | `#221B14` | `#F0E7D8` |

#### Tipografía

| Familia | Archivo empaquetado | Ejes y rasgos | Licencia | Por qué |
|---|---|---|---|---|
| Newsreader (Production Type) | `fuentes/newsreader/newsreader-latin-standard-normal.woff2`<br>`fuentes/newsreader/newsreader-latin-standard-italic.woff2` | variable: opsz 6 a 72, wght 200 a 800; cifras tabulares (tnum) | [SIL Open Font License 1.1](fuentes/newsreader/OFL.txt) | Serif de periódico con eje de tamaño óptico: a 13 sp se abre y gana legibilidad, a 48 sp se afina como titular. Tiene cifras tabulares, así que los montos quedan en columna como en un libro de cuentas. Una sola familia para toda la interfaz, como un libro. |

| Rol | Familia y estilo | Peso | Tamaño | Interlínea | Rasgos | Uso y por qué |
|---|---|---|---|---|---|---|
| `saldo` | Newsreader (tracking -0.015em) | 500 | 48 sp (tope 13,5 % del ancho) | 1 | tnum, lnum | Cifra del saldo en Inicio. El número más grande de la app; tabular para que no baile cuando cambia. |
| `titular` | Newsreader (tracking -0.01em) | 600 | 28 sp | 1,1 | ninguno | Mes y título de pantalla. Peso 600 con tamaño óptico grande: titular de diario, no de dashboard. |
| `cifra-grande` | Newsreader | 500 | 40 sp (tope 12 % del ancho) | 1,05 | tnum, lnum | Monto que se escribe en Registro. Grande para leerlo de un vistazo mientras se teclea. |
| `cifra` | Newsreader | 500 | 16 sp | 1,3 | tnum, lnum | Montos de listas y del balance. Tabulares y alineadas a la derecha: las unidades de mil caen una debajo de otra. |
| `cuerpo` | Newsreader | 400 | 16 sp | 1,4 | ninguno | Descripciones y textos. 16 sp con tamaño óptico de texto: abierto y legible en pantalla pequeña. |
| `etiqueta` | Newsreader (itálica) | 400 | 16 sp | 1,3 | ninguno | Etiquetas como ingresos, gastos, saldo. La itálica hace de etiqueta sin bajar el tamaño: se distingue de la cifra por el estilo, no por ser diminuta. |
| `nota` | Newsreader | 400 | 13 sp | 1,35 | tnum, lnum | Días del margen, notas y textos de apoyo. El tamaño mínimo de la app; con eje óptico pequeño sigue siendo legible. |
| `tecla` | Newsreader | 500 | 23 sp | 1 | tnum, lnum | Dígitos del teclado propio. Los dígitos del teclado son los mismos del monto: se ve que lo que tocas es lo que se escribe. |
| `boton` | Newsreader | 600 | 16 sp | 1,2 | ninguno | Botones y opciones. Peso 600 para que la acción se lea como acción sin pasar a mayúsculas. |
| `navegacion` | Newsreader | 500 | 13 sp | 1,2 | ninguno | Etiquetas de la barra inferior. Pequeña pero siempre visible: los iconos solos no bastan para navegar. |

**Escala tipográfica:** 13, 16, 19, 23, 28, 33, 40, 48 sp. Escala modular de razón 1,2 (tercera menor) a partir de 16: saltos suaves, de libro, donde ningún tamaño grita. La jerarquía la hace la itálica y el peso tanto como el tamaño.

#### Radios y bordes

| Token | Valor | Por qué |
|---|---|---|
| `radio-hoja` | `2px` | Bloques y avisos: esquina de papel cortado, casi recta. |
| `radio-tecla` | `6px` | Teclas y botones: un poco redondeados para que se lean tocables, como una sumadora. |
| `radio-sello` | `999px` | Opciones que se eligen (categorías, gasto o ingreso): redondas como un sello de caucho. Lo que se elige es redondo, lo que se lee es recto. |
| `borde-renglon` | `1px` | Separadores: el grosor de una línea de cuaderno. |
| `borde-control` | `1.5px` | Opciones sin elegir: visibles en trazo, sin ruido. |
| `borde-elegido` | `2px` | Opción elegida: el trazo se engruesa y se llena, como cuando uno repasa con el lapicero. |
| `foco-anillo` | `2px` | Anillo de foco de tinta, separado 2 dp del control para que se vea incluso sobre el botón de tinta. |

#### Luz y sombra

Ninguna sombra. La luz es la del papel: mate y pareja. Lo que separa son los renglones y el tono del papel hundido; lo que se toca se reconoce por su borde o por su relleno de tinta. En Compose: `tonalElevation` y `shadowElevation` en 0.

#### Textura

Fibras de papel: un mosaico SVG de trazos cortos en `papel-fibra` sobre `papel`, más la línea de margen. No se anima. El contraste del texto se calcula también contra el color de la fibra (peor caso), así que la textura no puede bajar un texto de AA.

#### Densidad y espaciado

Base de 4 dp. Densidad media: filas de 52 dp, aire de cuaderno sin desperdiciar pantalla. Pasos: 4, 8, 12, 16, 24, 32, 48 dp.

| Token | Valor | Por qué |
|---|---|---|
| `margen-columna` | `40px` | Ancho de la columna de margen (días del movimiento y número de paso). La línea roja va en su borde derecho. |
| `margen-izq` | `52px` | Donde empieza el cuerpo: columna de margen más 12 dp de aire. |
| `margen-der` | `16px` | Margen derecho estándar de teléfono; las cifras se alinean contra él. |
| `fila` | `52px` | Alto mínimo de un movimiento: deja el objetivo táctil por encima de 48 dp. |

#### Movimiento

Movimiento de papel: la pantalla de registro entra como una hoja que se posa, y el pulsado es un cambio de tinta inmediato. Con reducción de movimiento no hay desplazamientos: la hoja aparece con un fundido corto y el pulsado sigue siendo cambio de color.

| Token | Valor | Con movimiento reducido | Por qué |
|---|---|---|---|
| `pulsar` | `90ms` | `90ms` | La tinta marca al instante: es cambio de color, no movimiento, así que no se reduce. |
| `cambiar` | `200ms` | `0ms` | Cambio de opción (gasto o ingreso, categoría): lo justo para seguirlo con el ojo. |
| `entrar` | `280ms` | `120ms` | La hoja de registro se posa. Con reducción solo hay fundido. |
| `salir` | `200ms` | `0ms` | Salir es más rápido que entrar: lo que se va no pide atención. |
| `cursor` | `1100ms` | `0ms` | Parpadeo del cursor del monto; con reducción queda fijo. |

| Token | Valor | Por qué |
|---|---|---|
| `hoja` | `cubic-bezier(0.25, 0.8, 0.25, 1)` | Arranca decidida y se posa suave, como una hoja que cae sobre la mesa. |
| `trazo` | `cubic-bezier(0.45, 0, 0.25, 1)` | Cambios pequeños con inicio y final suaves, sin rebote. |
| `salida` | `cubic-bezier(0.5, 0, 0.75, 0)` | Acelera al irse: lo que sale no se queda frenando en pantalla. |
<!-- /generado:tokens:libreta -->

### Elemento de tensión: el saldo se sale del margen

Todo el contenido respeta la línea roja del margen, como en un cuaderno, menos la cifra del saldo:
arranca a la izquierda de la línea y la cruza. Es lo único que rompe la retícula y es justo lo que la
persona vino a ver. La línea pasa por detrás de la cifra, así que el script de contraste mide el saldo
también contra el color de esa línea (ver la tabla de contrastes).

### Autoevaluación con los 7 filtros

| Filtro | Estado | Por qué |
|---|---|---|
| Color | decidido | Paleta de libreta con nombre por rol (papel, tinta, lápiz, renglón, margen); el gasto no tiene color a propósito y el tope es ocre, no rojo. |
| Tipografía | decidido | Una sola serif con eje óptico y cifras tabulares, elegida por las columnas de números; la itálica hace de etiqueta. |
| Luz | decidido | Ninguna sombra, por decisión: papel mate. |
| Forma | parcial | Los radios se reparten por rol (2, 6 y 999), pero los iconos son el set común con trazo fino: no se dibujaron iconos propios de libreta (por ejemplo, de trazo a mano). |
| Textura | decidido | Fibras de papel y línea de margen, medidas en el contraste. |
| Composición | decidido | Columna de margen con días y pasos, suma de libro con doble raya, barras como puntos guía. |
| Tensión | decidido | Una sola: el saldo que cruza el margen. |

## 2. Sereno

**Concepto.** Para revisar las cuentas de noche, al final del día, sin que la pantalla grite. Oscuro
primero: grafito profundo, texto de luna y un solo acento cálido, la lumbre, que marca lo único que te
pide algo: anotar, y el tope que pasaste. Todo lo demás baja la voz.

**Lámina:** [`capturas/sereno/lamina.png`](capturas/sereno/lamina.png) · mockups:
[`inicio.html`](mockups/sereno/inicio.html), [`registro.html`](mockups/sereno/registro.html)

![Sereno](capturas/sereno/lamina.png)

**Decisiones de composición.** Se ve menos cosa a la vez: el saldo solo, grande, y debajo dos cifras
pequeñas. Sin líneas: las superficies se separan por tono y por aire. La opción elegida se invierte
(relleno de voz) en lugar de pintarse de lumbre, para que el acento siga significando "acción". El
aviso de tope es la única superficie con borde, y el borde es de lumbre.

### Tokens

<!-- generado:tokens:sereno -->
_Generado desde [`tokens/sereno.json`](tokens/sereno.json) con `npm run construir`._

#### Color

| Token | Claro | Oscuro | Rol | Por qué |
|---|---|---|---|---|
| `lienzo` | `#EEF1EE` | `#0F1214` | fondo | Grafito con un dejo verde. No es el gris azulado ni el morado de los temas oscuros por defecto. En claro, una niebla verdosa que mantiene la misma temperatura. |
| `grano` | `#E5E9E5` | `#171B1E` | textura: grano fino | Puntos apenas más claros que el lienzo: rompen la lisura del negro digital sin dibujar nada. Se mide como peor caso del fondo. |
| `velo-1` | `#E7EBE7` | `#161B1E` | superficie baja: tarjetas, barra de navegación | Primer escalón de elevación tonal: un poco más cerca de ti, un poco más claro (en oscuro). |
| `velo-2` | `#DFE5E0` | `#1C2226` | superficie media: opciones, teclas, contenedor de iconos | Segundo escalón: lo que se toca está un tono más arriba que lo que se lee. |
| `velo-3` | `#D5DCD7` | `#252C31` | superficie alta: selector y estados presionados | Tercer escalón, solo para lo que está activo o bajo el dedo. |
| `voz` | `#13181B` | `#E4E7E1` | texto principal, opción elegida, foco | Blanco de luna apagado: en fondo oscuro el blanco puro hace halo y cansa. La opción elegida se invierte a voz para no gastar el acento. |
| `susurro` | `#4F5A5F` | `#9DA6A9` | texto secundario y barras del gráfico | Lo que acompaña habla bajo, pero supera 4,5:1 en todas las superficies donde aparece. |
| `hilo` | `#CBD2CE` | `#2A3237` | separadores decorativos | Casi invisible a propósito; casi no se usa, porque aquí separa el tono y no la línea. |
| `contorno` | `#76828A` | `#66737A` | borde de controles | Para el control que no tiene relleno propio; llega a 3:1 contra lienzo y velos. |
| `lumbre` | `#9A4F0E` | `#F2A65A` | acción principal y aviso de tope | El único color cálido de la interfaz, una vela en la penumbra. En oscuro es albaricoque; en claro se quema a un ámbar oscuro para seguir legible como texto. Solo aparece en lo que te pide algo. |
| `sobre-lumbre` | `#FFF4E6` | `#2B1704` | texto e icono sobre la lumbre | La tinta del botón cambia con el tema porque la lumbre también cambia: nunca se cruza un token fijo con uno de tema. |
| `salvia` | `#2C6A45` | `#8CCBA0` | ingreso | Verde apagado, sin brillo: el ingreso se celebra en voz baja. Siempre con + y con la flecha que entra al bolsillo. |
| `coral` | `#A8322B` | `#F4A0A0` | error de validación | Rosa coral, separado de la lumbre en tono y en uso: el error es raro y no compite con la acción. |

#### Mapeo a roles de Material 3

Es un tema de un solo acento: `primary` es la lumbre y casi todo lo demás son superficies tonales (`surfaceContainerLow`, `surfaceContainer`, `surfaceContainerHigh`). La opción elegida usa `onSurface` como relleno (inversión), no `primary`, para que el acento siga significando acción. Los roles propios van en un `CompositionLocal`.

| Rol | Token | Claro | Oscuro |
|---|---|---|---|
| `primary` | `lumbre` | `#9A4F0E` | `#F2A65A` |
| `onPrimary` | `sobre-lumbre` | `#FFF4E6` | `#2B1704` |
| `surface` | `lienzo` | `#EEF1EE` | `#0F1214` |
| `onSurface` | `voz` | `#13181B` | `#E4E7E1` |
| `onSurfaceVariant` | `susurro` | `#4F5A5F` | `#9DA6A9` |
| `surfaceContainerLow` | `velo-1` | `#E7EBE7` | `#161B1E` |
| `surfaceContainer` | `velo-2` | `#DFE5E0` | `#1C2226` |
| `surfaceContainerHigh` | `velo-3` | `#D5DCD7` | `#252C31` |
| `outline` | `contorno` | `#76828A` | `#66737A` |
| `outlineVariant` | `hilo` | `#CBD2CE` | `#2A3237` |
| `error` | `coral` | `#A8322B` | `#F4A0A0` |
| `onError` | `lienzo` | `#EEF1EE` | `#0F1214` |
| propio `ingreso` | `salvia` | `#2C6A45` | `#8CCBA0` |
| propio `gasto` | `voz` | `#13181B` | `#E4E7E1` |
| propio `alertaTope` | `lumbre` | `#9A4F0E` | `#F2A65A` |
| propio `alertaTopeContenedor` | `velo-1` | `#E7EBE7` | `#161B1E` |
| propio `onAlertaTopeContenedor` | `voz` | `#13181B` | `#E4E7E1` |
| propio `foco` | `voz` | `#13181B` | `#E4E7E1` |

#### Tipografía

| Familia | Archivo empaquetado | Ejes y rasgos | Licencia | Por qué |
|---|---|---|---|---|
| Manrope (Mikhail Sharanda) | `fuentes/manrope/manrope-latin-wght-normal.woff2` | variable: wght 200 a 800; cifras tabulares (tnum) | [SIL Open Font License 1.1](fuentes/manrope/OFL.txt) | Grotesca geométrica de formas abiertas y terminales suaves: calmada sin verse infantil. No es Inter ni Roboto: tiene la a y la g más redondas, que en oscuro se leen sin esfuerzo. Trae cifras tabulares para los montos. |
| Instrument Serif (Rodrigo Fuenzalida y Jordan Egstad) | `fuentes/instrument-serif/instrument-serif-latin-400-italic.woff2` | estática, solo itálica 400; sin cifras tabulares (no hacen falta: es una sola cifra) | [SIL Open Font License 1.1](fuentes/instrument-serif/OFL.txt) | Serif condensada de contraste alto. Se usa en un único rol, el saldo: es el elemento de tensión. Se empaqueta solo la itálica para no cargar lo que no se usa. |

| Rol | Familia y estilo | Peso | Tamaño | Interlínea | Rasgos | Uso y por qué |
|---|---|---|---|---|---|---|
| `saldo` | Instrument Serif (itálica, tracking -0.01em) | 400 | 60 sp (tope 16 % del ancho) | 1 | ninguno | Cifra del saldo en Inicio. La única serif e itálica de la app: el saldo se lee como algo escrito, no como un dato más. |
| `titular` | Manrope (tracking -0.01em) | 700 | 20 sp | 1,2 | ninguno | Mes y título de pantalla. Titular pequeño a propósito: aquí el protagonista es el saldo, no el encabezado. |
| `cifra-grande` | Manrope (tracking -0.03em) | 600 | 52 sp (tope 14 % del ancho) | 1,05 | tnum | Monto que se escribe en Registro. Tabular para que los dígitos no salten mientras se teclea; tracking cerrado porque a 52 sp la grotesca se abre demasiado. |
| `cifra` | Manrope | 600 | 16 sp | 1,3 | tnum | Montos de listas y del balance. Peso 600 para que la cifra pese más que su descripción sin subir de tamaño. |
| `cuerpo` | Manrope | 500 | 16 sp | 1,4 | ninguno | Descripciones. 500 y no 400: en oscuro los trazos finos se adelgazan a la vista. |
| `etiqueta` | Manrope (tracking 0.02em) | 600 | 13 sp | 1,3 | ninguno | Etiquetas y pasos. Pequeña y espaciada: se lee como rótulo, no como texto. |
| `nota` | Manrope | 500 | 14 sp | 1,4 | tnum | Notas, categoría de un movimiento, avisos. El texto de apoyo nunca baja de 14 sp en esta dirección: el oscuro castiga lo diminuto. |
| `opcion` | Manrope | 600 | 14 sp | 1,2 | ninguno | Nombre de la categoría en las opciones. Cabe en tres columnas a 360 dp y pasa a dos cuando el texto crece. |
| `tecla` | Manrope | 500 | 24 sp | 1 | tnum | Dígitos del teclado propio. Mismo peso que el monto escrito: el teclado y la cifra hablan igual. |
| `boton` | Manrope | 700 | 16 sp | 1,2 | ninguno | Botones. La única palabra en 700 de cada pantalla es la acción. |
| `navegacion` | Manrope | 600 | 12 sp | 1,2 | ninguno | Etiquetas de la barra inferior. Las etiquetas siempre visibles; pequeñas porque la barra no debe competir. |

**Escala tipográfica:** 12, 13, 14, 16, 20, 24, 52, 60 sp. Salto grande y pocos pasos: casi todo vive entre 12 y 20; solo dos cifras son grandes. El salto sin intermedios deja una sola cosa protagonista y el resto en voz baja.

#### Radios y bordes

| Token | Valor | Por qué |
|---|---|---|
| `radio-velo` | `28px` | Tarjetas grandes: curva amplia, como guijarro. La curva crece con el tamaño del objeto. |
| `radio-opcion` | `18px` | Opciones y teclas: objetos medianos, curva media. |
| `radio-icono` | `14px` | Contenedor de icono de 40 dp: cuadrado suave, no círculo, para no confundirse con un botón. |
| `radio-pastilla` | `999px` | Botones, selector de tipo y acción principal: la forma más blanda para lo que se pulsa. |
| `borde-aviso` | `1px` | El aviso de tope es la única superficie con borde, y el borde es de lumbre: se nota por el acento, no por el tamaño. |
| `foco-anillo` | `2px` | Anillo de voz a 3 dp del control: en oscuro, lo más claro es lo que tiene el foco. |

#### Luz y sombra

Elevación tonal, cero sombras: entre más cerca de ti está una superficie, más clara (velo 1, 2 y 3 en oscuro; más oscura en claro). En un fondo oscuro una sombra no se ve, así que la luz la pone el tono. En Compose: `tonalElevation` sobre los velos y `shadowElevation` en 0.

#### Textura

Grano fino: mosaico SVG de puntos de 1 dp en `grano` sobre `lienzo`, como papel fotográfico mate. Solo en el fondo; las tarjetas y teclas son lisas para que el grano se lea como ambiente y no como suciedad. El contraste se calcula también contra el color del grano.

#### Densidad y espaciado

Base de 8 dp y aire generoso. Se ve menos cosa a la vez: la calma sale del vacío. Pasos: 8, 12, 16, 24, 32, 40, 56 dp.

| Token | Valor | Por qué |
|---|---|---|
| `margen` | `24px` | Margen lateral amplio: el contenido respira y el pulgar no roza el borde. |
| `entre-bloques` | `32px` | Separación entre secciones: sin líneas, solo aire. |
| `fila` | `64px` | Alto de un movimiento: holgado, con el icono en su contenedor de 40 dp. |

#### Movimiento

Lento y suave, como respirar: las entradas tardan más que en una app de productividad, sin rebotes. El pulsado se nota con un leve encogimiento. Con reducción de movimiento no hay escala ni desplazamiento: solo fundidos cortos, y el pulsado se marca con el cambio de tono de la superficie.

| Token | Valor | Con movimiento reducido | Por qué |
|---|---|---|---|
| `pulsar` | `140ms` | `0ms` | Encogimiento de 3 % al pulsar; con reducción desaparece y queda el cambio de tono. |
| `posar` | `320ms` | `0ms` | Cambio de opción y de selector: se posa, no salta. |
| `respirar` | `420ms` | `150ms` | Entrada de la hoja de registro. Con reducción, fundido de 150 ms. |
| `cifra` | `480ms` | `0ms` | Cambio del saldo: fundido cruzado entre el valor viejo y el nuevo, nunca un contador que gira. |
| `cursor` | `1200ms` | `0ms` | Parpadeo lento del cursor; con reducción queda fijo. |

| Token | Valor | Por qué |
|---|---|---|
| `respirar` | `cubic-bezier(0.22, 1, 0.36, 1)` | Desacelera largo: casi todo el recorrido ocurre al inicio y el final se alarga en calma. |
| `posar` | `cubic-bezier(0.33, 1, 0.68, 1)` | Salida suave sin sobrepasarse: nada rebota en esta dirección. |
| `pulsar` | `cubic-bezier(0.4, 0, 0.6, 1)` | Simétrica para el ida y vuelta del encogimiento. |
<!-- /generado:tokens:sereno -->

### Elemento de tensión: el saldo en serif itálica

Toda la interfaz habla en Manrope, una grotesca geométrica; solo el saldo está escrito en Instrument
Serif itálica, como una cifra anotada con buena letra. Es la única serif y la única itálica de la
dirección, y cae sobre el número que importa. Costo conocido: Instrument Serif no trae cifras tabulares
(✅ revisado con fontTools sobre el archivo empaquetado), así que el ancho del saldo cambia cuando cambia
el número; por eso el token de movimiento `cifra` hace un fundido cruzado y no un contador.

### Autoevaluación con los 7 filtros

| Filtro | Estado | Por qué |
|---|---|---|
| Color | decidido | Grafito verdoso y luna en vez del gris azulado o morado por defecto; un solo acento con un único significado. |
| Tipografía | decidido | Manrope por sus formas abiertas en oscuro; la serif itálica solo en el saldo. |
| Luz | parcial | La elevación tonal es también el mecanismo por defecto de Material 3 en oscuro; lo propio está en los valores (velos verdosos) y en renunciar a la sombra también en claro. |
| Forma | parcial | La escala de radios crece con el objeto, pero el radio de 28 dp de las tarjetas coincide con la forma "extra grande" de Material 3. |
| Textura | decidido | Grano fino en el fondo, medido en el contraste. |
| Composición | parcial | El saldo como único protagonista y la rejilla de categorías son propios; la barra de navegación con el botón flotante extendido abajo a la derecha es el patrón de Material 3. |
| Tensión | decidido | Una sola: la serif itálica del saldo. |

## 3. Cartel

**Concepto.** Las cuentas del mes como un cartel tipográfico: retícula visible, tinta de imprenta sobre
pliego y una sola cifra gigante que manda, lo que te queda. Lectura inmediata y sin adornos; la
estructura es la estética. El único color de acción es el amarillo de una señal de tránsito.

**Lámina:** [`capturas/cartel/lamina.png`](capturas/cartel/lamina.png) · mockups:
[`inicio.html`](mockups/cartel/inicio.html), [`registro.html`](mockups/cartel/registro.html)

![Cartel](capturas/cartel/lamina.png)

**Decisiones de composición.** Retícula de cuatro columnas dibujada detrás de todo. El saldo ocupa el
ancho de la pantalla en Archivo extracondensada. "En qué se te va" es una sola barra apilada y numerada,
con su leyenda en celdas (número, categoría, monto y porcentaje). Los movimientos son una tabla de
filetes. El teclado es una cuadrícula, como una caja registradora. La acción principal es un bloque
amarillo con sombra dura que se hunde al pulsar.

### Tokens

<!-- generado:tokens:cartel -->
_Generado desde [`tokens/cartel.json`](tokens/cartel.json) con `npm run construir`._

#### Color

| Token | Claro | Oscuro | Rol | Por qué |
|---|---|---|---|---|
| `pliego` | `#F3F3EF` | `#101010` | fondo | Pliego de imprenta: blanco hueso neutro, ni crema (eso es Libreta) ni blanco puro de plantilla. En oscuro, el cartel se invierte a casi negro. |
| `reticula` | `#DFDFD8` | `#232321` | textura: columnas de la retícula | Las cuatro columnas se dibujan detrás del contenido: la grilla no se esconde, se muestra. Se mide como peor caso del fondo. |
| `celda` | `#E6E6E0` | `#1D1D1B` | contenedor: teclas presionadas, celdas de leyenda | Un gris de papel prensado para separar celdas sin cambiar de color. |
| `imprenta` | `#111111` | `#F1F1EC` | texto, filetes, bordes, opción elegida y foco | Tinta de imprenta: casi negro en claro y casi blanco en oscuro. Es el color de la estructura: filetes de 2 dp, bordes y texto. |
| `menuda` | `#4B4B47` | `#B3B3AC` | letra menuda: texto secundario y sello | Gris de pie de imprenta para lo secundario. Pasa 4,5:1 sobre pliego, celda y las líneas de la retícula. |
| `senal` | `#FFD21F` | `#FFD21F` | acción principal (superficie fija) | Amarillo de señal de tránsito: el único color de acción de toda la dirección. Es superficie fija: no cambia con el tema, porque se reconoce por su color. |
| `sobre-senal` | `#111111` | `#111111` | texto e icono sobre la señal (tinta fija) | La señal es fija, así que su tinta también lo es: nunca un token de tema sobre una superficie fija. Con la tinta de tema, el texto del botón caería a 1,28:1 en oscuro. |
| `verde-alza` | `#00704A` | `#4FD39A` | ingreso | Verde de tablero de cotizaciones. Siempre con + y con la flecha que entra; en un cartel monocromo, el verde es la única cifra con color. |
| `minio` | `#B04410` | `#FF8A4C` | alerta de tope | Naranja minio, el de la pintura de imprimación: marca sin alarmar. En el aviso es una franja y un icono; el texto sigue en imprenta para que el mensaje no grite. |
| `fallo` | `#A61B1B` | `#FF8F86` | error de validación | Rojo reservado a errores reales, separado del minio en tono para que pasarse del tope no parezca una falla. |

#### Mapeo a roles de Material 3

`primary` es la señal amarilla y `onPrimary` la tinta fija `sobre-senal`: en Compose se declaran iguales en el esquema claro y en el oscuro. `outline` es la misma imprenta del texto, porque aquí los bordes son estructura y no decoración. Los roles propios van en un `CompositionLocal`.

| Rol | Token | Claro | Oscuro |
|---|---|---|---|
| `primary` | `senal` | `#FFD21F` | `#FFD21F` |
| `onPrimary` | `sobre-senal` | `#111111` | `#111111` |
| `surface` | `pliego` | `#F3F3EF` | `#101010` |
| `onSurface` | `imprenta` | `#111111` | `#F1F1EC` |
| `onSurfaceVariant` | `menuda` | `#4B4B47` | `#B3B3AC` |
| `surfaceContainer` | `celda` | `#E6E6E0` | `#1D1D1B` |
| `outline` | `imprenta` | `#111111` | `#F1F1EC` |
| `outlineVariant` | `reticula` | `#DFDFD8` | `#232321` |
| `error` | `fallo` | `#A61B1B` | `#FF8F86` |
| `onError` | `pliego` | `#F3F3EF` | `#101010` |
| propio `ingreso` | `verde-alza` | `#00704A` | `#4FD39A` |
| propio `gasto` | `imprenta` | `#111111` | `#F1F1EC` |
| propio `alertaTope` | `minio` | `#B04410` | `#FF8A4C` |
| propio `alertaTopeContenedor` | `pliego` | `#F3F3EF` | `#101010` |
| propio `onAlertaTopeContenedor` | `imprenta` | `#111111` | `#F1F1EC` |
| propio `foco` | `imprenta` | `#111111` | `#F1F1EC` |

#### Tipografía

| Familia | Archivo empaquetado | Ejes y rasgos | Licencia | Por qué |
|---|---|---|---|---|
| Archivo (Omnibus-Type) | `fuentes/archivo/archivo-latin-standard-normal.woff2` | variable: wdth 62 a 125, wght 100 a 900; cifras tabulares (tnum) | [SIL Open Font License 1.1](fuentes/archivo/OFL.txt) | Grotesca de origen periodístico con eje de ancho: la misma familia da la cifra extracondensada y negra del saldo, el texto normal y las etiquetas expandidas. Un solo sistema tipográfico, como un cartel suizo. |
| JetBrains Mono (JetBrains, Philipp Nurullin y Konstantin Bulenkov) | `fuentes/jetbrains-mono/jetbrains-mono-latin-wght-normal.woff2` | variable: wght 100 a 800; monoespaciada | [SIL Open Font License 1.1](fuentes/jetbrains-mono/OFL.txt) | Monoespaciada de terminal, usada en un único rol: el sello de guardado (elemento de tensión). |

| Rol | Familia y estilo | Peso | Tamaño | Interlínea | Rasgos | Uso y por qué |
|---|---|---|---|---|---|---|
| `saldo` | Archivo (ancho 62 %, tracking -0.01em) | 800 | 80 sp (tope 21 % del ancho) | 0,9 | tnum | Cifra del saldo en Inicio. Extracondensada y negra para que la cifra más importante ocupe el ancho de la pantalla. |
| `cifra-grande` | Archivo (ancho 62 %) | 800 | 72 sp (tope 19 % del ancho) | 0,95 | tnum | Monto que se escribe en Registro. Misma voz que el saldo: lo que escribes se ve con el mismo peso que lo que te queda. |
| `titular` | Archivo (ancho 112 %, mayúsculas, tracking 0.01em) | 800 | 24 sp | 1,05 | ninguno | Mes y título de pantalla. Expandida y en mayúsculas: rótulo de cartel. |
| `cifra-media` | Archivo (ancho 75 %) | 750 | 24 sp | 1,05 | tnum | Ingresos y gastos del mes. Condensada para que dos cifras de siete dígitos quepan lado a lado a 360 dp. |
| `indice` | Archivo (ancho 62 %) | 800 | 24 sp | 1 | tnum | Número de paso y de leyenda. Los pasos 1, 2 y 3 se numeran como en un cartel: grandes y condensados. |
| `cifra` | Archivo (ancho 87 %) | 650 | 16 sp | 1,25 | tnum | Montos de listas. Semicondensada y tabular: columnas de cifras alineadas sin ocupar media fila. |
| `cuerpo` | Archivo (ancho 100 %) | 450 | 16 sp | 1,35 | ninguno | Descripciones y avisos. Ancho normal y peso de lectura: el cartel también tiene texto corrido. |
| `opcion` | Archivo (ancho 87 %) | 650 | 16 sp | 1,15 | ninguno | Nombre de la categoría en las opciones. Semicondensada para que quepan tres columnas. |
| `etiqueta` | Archivo (ancho 112 %, mayúsculas, tracking 0.08em) | 700 | 12 sp | 1,2 | ninguno | Rótulos de bloque y categoría de un movimiento. Pequeña, expandida y espaciada: se lee como rótulo técnico, nunca como texto. |
| `tecla` | Archivo (ancho 87 %) | 700 | 24 sp | 1 | tnum | Dígitos del teclado propio. Pesados y semicondensados, como teclas de una caja registradora. |
| `boton` | Archivo (ancho 112 %, mayúsculas, tracking 0.06em) | 800 | 16 sp | 1,1 | ninguno | Botones. La acción se rotula igual que los títulos: mayúscula expandida. |
| `navegacion` | Archivo (ancho 87 %) | 700 | 12 sp | 1,2 | ninguno | Etiquetas de la barra inferior. Semicondensada y sin mayúsculas para que Categorías quepa al 130 %. |
| `sello` | JetBrains Mono | 500 | 12 sp | 1,3 | ninguno | Sello de guardado (tensión). La única monoespaciada y la única línea en minúsculas de la interfaz. |

**Escala tipográfica:** 12, 16, 24, 72, 80 sp. Salto de cartel: tres tamaños de lectura (12, 16 y 24) y dos cifras gigantes, sin intermedios. La jerarquía la hacen el ancho y el peso tanto como el tamaño.

#### Radios y bordes

| Token | Valor | Por qué |
|---|---|---|
| `radio` | `0px` | Esquinas rectas en todo, por decisión: en un cartel de retícula la curva sería ruido. No es el radio por defecto repetido sin pensar; es la ausencia de radio como identidad, y la variación está en el grosor de los bordes. |
| `borde-estructura` | `2px` | Filetes y bordes de bloques y controles: la estructura se dibuja en imprenta. |
| `borde-reticula` | `1px` | Divisiones internas (teclado, celdas de leyenda): la mitad del filete principal. |
| `borde-enfasis` | `8px` | Franja de minio del aviso de tope: el grosor marca la diferencia, no un color de alarma. |
| `foco-anillo` | `3px` | Anillo de foco de imprenta a 2 dp del control: más grueso que el borde de 2 dp para que no se confunda con él. |

#### Luz y sombra

Sombra dura sin desenfoque, solo en la acción principal: un desplazamiento de 4 dp en imprenta, como un bloque impreso con el registro corrido. Al pulsar, el bloque baja 4 dp y la sombra se cierra: la luz explica la acción. Nada más tiene sombra. En Compose: un `Modifier` de dibujo propio (rectángulo desplazado), no `shadowElevation`.

| Token | Valor | Por qué |
|---|---|---|
| `bloque` | `4px 4px 0 0 var(--c-imprenta)` | Sombra dura de la acción principal: dice que se puede presionar. |
| `bloque-presionado` | `0 0 0 0 var(--c-imprenta)` | Al presionar la sombra desaparece y el bloque se desplaza 4 dp. |

#### Textura

Retícula visible: las cuatro columnas de la grilla dibujadas con líneas de 1 dp en `reticula` detrás de todo el contenido (un `linear-gradient` repetido; en Compose, un `drawBehind`). La estructura es el adorno. El contraste del texto se calcula también contra el color de la línea.

#### Densidad y espaciado

Base estricta de 8 dp con un medio paso de 4. Densidad alta, de herramienta: más información por pantalla, separada por filetes y no por aire. Pasos: 4, 8, 16, 24, 32 dp.

| Token | Valor | Por qué |
|---|---|---|
| `margen` | `16px` | Margen lateral de la retícula. |
| `medianil` | `8px` | Separación entre las cuatro columnas. |
| `fila` | `56px` | Alto de un movimiento: objetivo táctil holgado con dos líneas de texto. |

#### Movimiento

Mecánico y corto: cortes rápidos en el centro y frenos secos, como una persiana metálica. El pulsado de la acción principal es un golpe: el bloque baja 4 dp y la sombra se cierra. Con reducción de movimiento todo cambia de estado al instante, sin desplazamientos animados.

| Token | Valor | Con movimiento reducido | Por qué |
|---|---|---|---|
| `golpe` | `80ms` | `0ms` | El bloque amarillo baja al pulsar: casi instantáneo, como una tecla. |
| `corte` | `160ms` | `0ms` | Cambio de opción y de selector. |
| `entrada` | `220ms` | `0ms` | La hoja de registro sube. Con reducción, aparece sin animar. |
| `cursor` | `1000ms` | `0ms` | Cursor de bloque que parpadea en pasos secos; con reducción queda fijo. |

| Token | Valor | Por qué |
|---|---|---|
| `corte` | `cubic-bezier(0.7, 0, 0.3, 1)` | Lento al arrancar y al frenar, muy rápido en el centro: se siente mecánico. |
| `entrada` | `cubic-bezier(0.85, 0, 0.15, 1)` | Como una persiana: arranca lento, cruza rápido y frena seco. |
| `golpe` | `linear` | Un golpe no tiene curva: va y vuelve. |
<!-- /generado:tokens:cartel -->

### Elemento de tensión: el sello de guardado en monoespaciada

En un cartel de cifras gigantes y mayúsculas expandidas, un solo texto va diminuto, en minúsculas y en
JetBrains Mono: "guardado en este teléfono · 28.10.2026 10:22". Es un detalle honestamente técnico, el
único que no grita, y recuerda la promesa de la app: nada sale del teléfono. Riesgo: por su tamaño
puede pasar desapercibido; si en la lámina no se nota, no cumple su papel.

### Autoevaluación con los 7 filtros

| Filtro | Estado | Por qué |
|---|---|---|
| Color | decidido | Monocromo de imprenta con un solo color de acción (amarillo señal, superficie fija con tinta fija) y un minio para el tope. |
| Tipografía | decidido | Una familia con eje de ancho para todos los roles, del extracondensado del saldo al expandido de los rótulos. |
| Luz | decidido | Sombra dura solo donde explica la acción (el bloque que se hunde). |
| Forma | decidido | Radio 0 en todo como identidad, con la variación en el grosor de los bordes (1, 2 y 8 dp). |
| Textura | decidido | La retícula a la vista, medida en el contraste. |
| Composición | decidido | Barra apilada numerada, tabla de filetes, teclado en cuadrícula, densidad de herramienta. |
| Tensión | decidido | Una sola: el sello técnico. Ver el riesgo de que pase desapercibido. |

## Contrastes WCAG 2.1 (calculados)

Todos los valores de esta sección los calcula [`herramientas/contrastes.mjs`](herramientas/contrastes.mjs);
ninguno está escrito a mano.

<!-- generado:contrastes -->
_Generado por `herramientas/contrastes.mjs` con Playwright y Chromium 156.0.8078.4. Fórmula de luminancia relativa y razón de contraste de WCAG 2.1 (umbral 0,03928), sin redondear hacia arriba: las razones se truncan a dos decimales. Los pares salen del DOM renderizado de Inicio y Registro, no de una lista escrita a mano. Detalle completo en `herramientas/resultados/contrastes.json`._

**Resumen por dirección y tema** (el mínimo es el peor par encontrado; "texto grande" es 24 px o más, o 18,66 px o más en negrita).

| Dirección | Tema | Pares de texto | Mínimo texto normal (exige 4,5:1) | Mínimo texto grande (exige 3:1) | Mínimo gráficos y estados (exige 3:1) | Foco: elementos, mínimo (exige 3:1) | Resultado |
|---|---|---|---|---|---|---|---|
| Libreta | claro | 9 | 5,16:1 | 6,71:1 | 3,54:1 | 29, 13,10:1 | cumple AA |
| Libreta | oscuro | 9 | 7,53:1 | 6,08:1 | 4,29:1 | 29, 12,67:1 | cumple AA |
| Sereno | claro | 12 | 5,25:1 | 14,57:1 | 4,89:1 | 29, 13,98:1 | cumple AA |
| Sereno | oscuro | 12 | 6,47:1 | 13,87:1 | 6,99:1 | 29, 12,87:1 | cumple AA |
| Cartel | claro | 13 | 4,59:1 | 4,26:1 | 4,26:1 | 29, 14,10:1 | cumple AA |
| Cartel | oscuro | 13 | 7,46:1 | 6,74:1 | 6,74:1 | 29, 13,89:1 | cumple AA |

<details><summary><strong>Libreta</strong>: todos los pares medidos</summary>

**Libreta, tema claro: texto**

| Texto | Fondo | Peor caso con textura | Razón | Tamaño | Mínimo | Cumple | Ejemplo |
|---|---|---|---|---|---|---|---|
| `verde-libro` | `papel` | `papel-fibra` | 5,16:1 | normal | 4,5:1 | sí | + $ 3.200.000 |
| `lapiz` | `papel` | `papel-fibra` | 5,78:1 | normal | 4,5:1 | sí | al miércoles 28 / ingresos |
| `lapiz` | `papel-hundido` | sin textura | 5,78:1 | normal | 4,5:1 | sí | Historial / Resumen |
| `tinta` | `papel` | `margen` | 6,71:1 | grande | 3:1 | sí | $ 1.054.700 |
| `tinta` | `papel` | `papel-fibra` | 13,10:1 | normal | 4,5:1 | sí | 10:24 / − $ 2.145.300 |
| `tinta` | `papel` | `papel-fibra` | 13,10:1 | grande | 3:1 | sí | Octubre 2026 / Anotar |
| `tinta` | `papel-hundido` | sin textura | 13,10:1 | normal | 4,5:1 | sí | Inicio / 1 |
| `tinta` | `papel-ocre` | sin textura | 13,41:1 | normal | 4,5:1 | sí | Ocio pasó su tope / Llevas $ 236.000 de $ 200.000. Es solo un aviso: |
| `papel` | `tinta` | sin textura | 14,72:1 | normal | 4,5:1 | sí | Anotar / Gasto |

**Libreta, tema claro: gráficos, estados y foco**

| Elemento | Color | Fondo adyacente | Razón | Mínimo | Cumple |
|---|---|---|---|---|---|
| borde de opción sin elegir (registro) | `trazo` | `papel` (peor caso `papel-fibra`) | 3,54:1 | 3:1 | sí |
| icono de ingreso (inicio) | `verde-libro` | `papel` (peor caso `papel-fibra`) | 5,16:1 | 3:1 | sí |
| barra de Ocio, por encima del tope (inicio) | `ocre` | `papel` (peor caso `papel-fibra`) | 5,70:1 | 3:1 | sí |
| icono de tope (registro) | `ocre` | `papel` (peor caso `papel-fibra`) | 5,70:1 | 3:1 | sí |
| marca del tope de Ocio (inicio) | `tinta` | `papel` (peor caso `papel-fibra`) | 13,10:1 | 3:1 | sí |
| barra de categoría (inicio) | `tinta` | `papel` (peor caso `papel-fibra`) | 13,10:1 | 3:1 | sí |
| icono de gasto (inicio) | `tinta` | `papel` (peor caso `papel-fibra`) | 13,10:1 | 3:1 | sí |
| opción elegida (relleno de tinta) (registro) | `tinta` | `papel` (peor caso `papel-fibra`) | 13,10:1 | 3:1 | sí |
| anillo de foco, 25 elementos (2 px, separación 2 px) | `tinta` | `papel` | 13,10:1 | 3:1 | sí |
| anillo de foco, 4 elementos (2 px, separación 2 px) | `tinta` | `papel-hundido` | 13,10:1 | 3:1 | sí |

**Libreta, tema oscuro: texto**

| Texto | Fondo | Peor caso con textura | Razón | Tamaño | Mínimo | Cumple | Ejemplo |
|---|---|---|---|---|---|---|---|
| `tinta` | `papel` | `margen` | 6,08:1 | grande | 3:1 | sí | $ 1.054.700 |
| `lapiz` | `papel-hundido` | sin textura | 7,53:1 | normal | 4,5:1 | sí | Historial / Resumen |
| `lapiz` | `papel` | `papel-fibra` | 8,01:1 | normal | 4,5:1 | sí | al miércoles 28 / ingresos |
| `verde-libro` | `papel` | `papel-fibra` | 8,82:1 | normal | 4,5:1 | sí | + $ 3.200.000 |
| `tinta` | `papel-ocre` | sin textura | 11,05:1 | normal | 4,5:1 | sí | Ocio pasó su tope / Llevas $ 236.000 de $ 200.000. Es solo un aviso: |
| `tinta` | `papel-hundido` | sin textura | 12,67:1 | normal | 4,5:1 | sí | Inicio / 1 |
| `tinta` | `papel` | `papel-fibra` | 13,48:1 | normal | 4,5:1 | sí | 10:24 / − $ 2.145.300 |
| `tinta` | `papel` | `papel-fibra` | 13,48:1 | grande | 3:1 | sí | Octubre 2026 / Anotar |
| `papel` | `tinta` | sin textura | 14,54:1 | normal | 4,5:1 | sí | Anotar / Gasto |

**Libreta, tema oscuro: gráficos, estados y foco**

| Elemento | Color | Fondo adyacente | Razón | Mínimo | Cumple |
|---|---|---|---|---|---|
| borde de opción sin elegir (registro) | `trazo` | `papel` (peor caso `papel-fibra`) | 4,29:1 | 3:1 | sí |
| icono de ingreso (inicio) | `verde-libro` | `papel` (peor caso `papel-fibra`) | 8,82:1 | 3:1 | sí |
| barra de Ocio, por encima del tope (inicio) | `ocre` | `papel` (peor caso `papel-fibra`) | 8,88:1 | 3:1 | sí |
| icono de tope (registro) | `ocre` | `papel` (peor caso `papel-fibra`) | 8,88:1 | 3:1 | sí |
| marca del tope de Ocio (inicio) | `tinta` | `papel` (peor caso `papel-fibra`) | 13,48:1 | 3:1 | sí |
| barra de categoría (inicio) | `tinta` | `papel` (peor caso `papel-fibra`) | 13,48:1 | 3:1 | sí |
| icono de gasto (inicio) | `tinta` | `papel` (peor caso `papel-fibra`) | 13,48:1 | 3:1 | sí |
| opción elegida (relleno de tinta) (registro) | `tinta` | `papel` (peor caso `papel-fibra`) | 13,48:1 | 3:1 | sí |
| anillo de foco, 25 elementos (2 px, separación 2 px) | `tinta` | `papel` | 13,48:1 | 3:1 | sí |
| anillo de foco, 4 elementos (2 px, separación 2 px) | `tinta` | `papel-hundido` | 12,67:1 | 3:1 | sí |

</details>

<details><summary><strong>Sereno</strong>: todos los pares medidos</summary>

**Sereno, tema claro: texto**

| Texto | Fondo | Peor caso con textura | Razón | Tamaño | Mínimo | Cumple | Ejemplo |
|---|---|---|---|---|---|---|---|
| `salvia` | `lienzo` | `grano` | 5,25:1 | normal | 4,5:1 | sí | + $ 3.200.000 |
| `sobre-lumbre` | `lumbre` | sin textura | 5,52:1 | normal | 4,5:1 | sí | Anotar / Guardar gasto |
| `lumbre` | `sobre-lumbre` | sin textura | 5,52:1 | normal | 4,5:1 | sí | 3 |
| `susurro` | `velo-2` | sin textura | 5,54:1 | normal | 4,5:1 | sí | Ingreso |
| `susurro` | `lienzo` | `grano` | 5,78:1 | normal | 4,5:1 | sí | al miércoles 28 / Te quedan |
| `susurro` | `velo-1` | sin textura | 5,88:1 | normal | 4,5:1 | sí | $ 236.000 de $ 200.000. Es solo un aviso: puedes / Mercado |
| `voz` | `velo-2` | sin textura | 13,98:1 | normal | 4,5:1 | sí | 1 / 2 |
| `voz` | `lienzo` | `grano` | 14,57:1 | normal | 4,5:1 | sí | 10:24 / − $ 2.145.300 |
| `voz` | `lienzo` | `grano` | 14,57:1 | grande | 3:1 | sí | Octubre 2026 / $ 1.054.700 |
| `voz` | `velo-1` | sin textura | 14,84:1 | normal | 4,5:1 | sí | Ocio pasó su tope / $ 812.400 |
| `voz` | `velo-1` | sin textura | 14,84:1 | grande | 3:1 | sí | 1 / 2 |
| `lienzo` | `voz` | sin textura | 15,71:1 | normal | 4,5:1 | sí | Gasto / Ocio |

**Sereno, tema claro: gráficos, estados y foco**

| Elemento | Color | Fondo adyacente | Razón | Mínimo | Cumple |
|---|---|---|---|---|---|
| icono de tope (registro) | `lumbre` | `lienzo` (peor caso `grano`) | 4,89:1 | 3:1 | sí |
| icono del aviso de tope (inicio) | `lumbre` | `velo-1` | 4,98:1 | 3:1 | sí |
| barra de Ocio, por encima del tope (inicio) | `lumbre` | `velo-1` | 4,98:1 | 3:1 | sí |
| icono de ingreso (inicio) | `salvia` | `velo-2` | 5,04:1 | 3:1 | sí |
| barra de categoría (inicio) | `susurro` | `velo-1` | 5,88:1 | 3:1 | sí |
| icono de gasto (inicio) | `voz` | `velo-2` | 13,98:1 | 3:1 | sí |
| opción elegida del selector (registro) | `voz` | `velo-2` | 13,98:1 | 3:1 | sí |
| icono de categoría sin elegir (registro) | `voz` | `velo-2` | 13,98:1 | 3:1 | sí |
| opción de categoría elegida (relleno de voz) (registro) | `voz` | `lienzo` (peor caso `grano`) | 14,57:1 | 3:1 | sí |
| marca del tope de Ocio (inicio) | `voz` | `velo-1` | 14,84:1 | 3:1 | sí |
| anillo de foco, 23 elementos (2 px, separación 3 px) | `voz` | `lienzo` | 14,57:1 | 3:1 | sí |
| anillo de foco, 4 elementos (2 px, separación 3 px) | `voz` | `velo-1` | 14,84:1 | 3:1 | sí |
| anillo de foco, 2 elementos (2 px, separación 3 px) | `voz` | `velo-2` | 13,98:1 | 3:1 | sí |

**Sereno, tema oscuro: texto**

| Texto | Fondo | Peor caso con textura | Razón | Tamaño | Mínimo | Cumple | Ejemplo |
|---|---|---|---|---|---|---|---|
| `susurro` | `velo-2` | sin textura | 6,47:1 | normal | 4,5:1 | sí | Ingreso |
| `susurro` | `lienzo` | `grano` | 6,98:1 | normal | 4,5:1 | sí | al miércoles 28 / Te quedan |
| `susurro` | `velo-1` | sin textura | 6,99:1 | normal | 4,5:1 | sí | $ 236.000 de $ 200.000. Es solo un aviso: puedes / Mercado |
| `sobre-lumbre` | `lumbre` | sin textura | 8,45:1 | normal | 4,5:1 | sí | Anotar / Guardar gasto |
| `lumbre` | `sobre-lumbre` | sin textura | 8,45:1 | normal | 4,5:1 | sí | 3 |
| `salvia` | `lienzo` | `grano` | 9,21:1 | normal | 4,5:1 | sí | + $ 3.200.000 |
| `voz` | `velo-2` | sin textura | 12,87:1 | normal | 4,5:1 | sí | 1 / 2 |
| `voz` | `lienzo` | `grano` | 13,87:1 | normal | 4,5:1 | sí | 10:24 / − $ 2.145.300 |
| `voz` | `lienzo` | `grano` | 13,87:1 | grande | 3:1 | sí | Octubre 2026 / $ 1.054.700 |
| `voz` | `velo-1` | sin textura | 13,90:1 | normal | 4,5:1 | sí | Ocio pasó su tope / $ 812.400 |
| `voz` | `velo-1` | sin textura | 13,90:1 | grande | 3:1 | sí | 1 / 2 |
| `lienzo` | `voz` | sin textura | 15,05:1 | normal | 4,5:1 | sí | Gasto / Ocio |

**Sereno, tema oscuro: gráficos, estados y foco**

| Elemento | Color | Fondo adyacente | Razón | Mínimo | Cumple |
|---|---|---|---|---|---|
| barra de categoría (inicio) | `susurro` | `velo-1` | 6,99:1 | 3:1 | sí |
| icono de ingreso (inicio) | `salvia` | `velo-2` | 8,54:1 | 3:1 | sí |
| icono de tope (registro) | `lumbre` | `lienzo` (peor caso `grano`) | 8,56:1 | 3:1 | sí |
| icono del aviso de tope (inicio) | `lumbre` | `velo-1` | 8,57:1 | 3:1 | sí |
| barra de Ocio, por encima del tope (inicio) | `lumbre` | `velo-1` | 8,57:1 | 3:1 | sí |
| icono de gasto (inicio) | `voz` | `velo-2` | 12,87:1 | 3:1 | sí |
| opción elegida del selector (registro) | `voz` | `velo-2` | 12,87:1 | 3:1 | sí |
| icono de categoría sin elegir (registro) | `voz` | `velo-2` | 12,87:1 | 3:1 | sí |
| opción de categoría elegida (relleno de voz) (registro) | `voz` | `lienzo` (peor caso `grano`) | 13,87:1 | 3:1 | sí |
| marca del tope de Ocio (inicio) | `voz` | `velo-1` | 13,90:1 | 3:1 | sí |
| anillo de foco, 23 elementos (2 px, separación 3 px) | `voz` | `lienzo` | 13,87:1 | 3:1 | sí |
| anillo de foco, 4 elementos (2 px, separación 3 px) | `voz` | `velo-1` | 13,90:1 | 3:1 | sí |
| anillo de foco, 2 elementos (2 px, separación 3 px) | `voz` | `velo-2` | 12,87:1 | 3:1 | sí |

</details>

<details><summary><strong>Cartel</strong>: todos los pares medidos</summary>

**Cartel, tema claro: texto**

| Texto | Fondo | Peor caso con textura | Razón | Tamaño | Mínimo | Cumple | Ejemplo |
|---|---|---|---|---|---|---|---|
| `minio` | `pliego` | `reticula` | 4,26:1 | grande | 3:1 | sí | 4 |
| `verde-alza` | `pliego` | `reticula` | 4,59:1 | normal | 4,5:1 | sí | + $ 3.200.000 |
| `pliego` | `minio` | sin textura | 5,12:1 | normal | 4,5:1 | sí | 4 |
| `verde-alza` | `pliego` | sin textura | 5,52:1 | grande | 3:1 | sí | + $ 3.200.000 |
| `menuda` | `pliego` | `reticula` | 6,54:1 | normal | 4,5:1 | sí | Al miércoles 28 / guardado en este teléfono · 28.10.2026 10:22 |
| `menuda` | `pliego` | sin textura | 7,87:1 | normal | 4,5:1 | sí | Historial / Resumen |
| `imprenta / sobre-senal` | `senal` | sin textura | 13,02:1 | normal | 4,5:1 | sí | Registrar / Guardar gasto |
| `imprenta / sobre-senal` | `senal` | sin textura | 13,02:1 | grande | 3:1 | sí | 3 |
| `imprenta / sobre-senal` | `pliego` | `reticula` | 14,10:1 | normal | 4,5:1 | sí | 10:24 / Te quedan |
| `imprenta / sobre-senal` | `pliego` | `reticula` | 14,10:1 | grande | 3:1 | sí | Octubre 2026 / $ 1.054.700 |
| `imprenta / sobre-senal` | `pliego` | sin textura | 16,97:1 | normal | 4,5:1 | sí | Ingresos / Gastos |
| `imprenta / sobre-senal` | `pliego` | sin textura | 16,97:1 | grande | 3:1 | sí | − $ 2.145.300 / 1 |
| `pliego` | `imprenta / sobre-senal` | sin textura | 16,97:1 | normal | 4,5:1 | sí | 1 / 2 |

**Cartel, tema claro: gráficos, estados y foco**

| Elemento | Color | Fondo adyacente | Razón | Mínimo | Cumple |
|---|---|---|---|---|---|
| segmento de Ocio, por encima del tope (inicio) | `minio` | `pliego` (peor caso `reticula`) | 4,26:1 | 3:1 | sí |
| franja de minio de la nota de tope (registro) | `minio` | `pliego` (peor caso `reticula`) | 4,26:1 | 3:1 | sí |
| icono de ingreso (inicio) | `verde-alza` | `pliego` (peor caso `reticula`) | 4,59:1 | 3:1 | sí |
| icono del aviso de tope (inicio) | `minio` | `pliego` | 5,12:1 | 3:1 | sí |
| segmento de categoría (inicio) | `imprenta / sobre-senal` | `pliego` (peor caso `reticula`) | 14,10:1 | 3:1 | sí |
| icono de gasto (inicio) | `imprenta / sobre-senal` | `pliego` (peor caso `reticula`) | 14,10:1 | 3:1 | sí |
| borde del bloque de acción (inicio) | `imprenta / sobre-senal` | `pliego` (peor caso `reticula`) | 14,10:1 | 3:1 | sí |
| borde del botón cerrar (registro) | `imprenta / sobre-senal` | `pliego` (peor caso `reticula`) | 14,10:1 | 3:1 | sí |
| opción elegida (relleno de imprenta) (registro) | `imprenta / sobre-senal` | `pliego` (peor caso `reticula`) | 14,10:1 | 3:1 | sí |
| categoría elegida (relleno de imprenta) (registro) | `imprenta / sobre-senal` | `pliego` (peor caso `reticula`) | 14,10:1 | 3:1 | sí |
| anillo de foco, 29 elementos (3 px, separación 2 px) | `imprenta / sobre-senal` | `pliego` | 14,10:1 | 3:1 | sí |

**Cartel, tema oscuro: texto**

| Texto | Fondo | Peor caso con textura | Razón | Tamaño | Mínimo | Cumple | Ejemplo |
|---|---|---|---|---|---|---|---|
| `minio` | `pliego` | `reticula` | 6,74:1 | grande | 3:1 | sí | 4 |
| `menuda` | `pliego` | `reticula` | 7,46:1 | normal | 4,5:1 | sí | Al miércoles 28 / guardado en este teléfono · 28.10.2026 10:22 |
| `pliego` | `minio` | sin textura | 8,14:1 | normal | 4,5:1 | sí | 4 |
| `verde-alza` | `pliego` | `reticula` | 8,33:1 | normal | 4,5:1 | sí | + $ 3.200.000 |
| `menuda` | `pliego` | sin textura | 9,02:1 | normal | 4,5:1 | sí | Historial / Resumen |
| `verde-alza` | `pliego` | sin textura | 10,07:1 | grande | 3:1 | sí | + $ 3.200.000 |
| `sobre-senal` | `senal` | sin textura | 13,02:1 | normal | 4,5:1 | sí | Registrar / Guardar gasto |
| `sobre-senal` | `senal` | sin textura | 13,02:1 | grande | 3:1 | sí | 3 |
| `imprenta` | `pliego` | `reticula` | 13,89:1 | normal | 4,5:1 | sí | 10:24 / Te quedan |
| `imprenta` | `pliego` | `reticula` | 13,89:1 | grande | 3:1 | sí | Octubre 2026 / $ 1.054.700 |
| `imprenta` | `pliego` | sin textura | 16,79:1 | normal | 4,5:1 | sí | Ingresos / Gastos |
| `imprenta` | `pliego` | sin textura | 16,79:1 | grande | 3:1 | sí | − $ 2.145.300 / 1 |
| `pliego` | `imprenta` | sin textura | 16,79:1 | normal | 4,5:1 | sí | 1 / 2 |

**Cartel, tema oscuro: gráficos, estados y foco**

| Elemento | Color | Fondo adyacente | Razón | Mínimo | Cumple |
|---|---|---|---|---|---|
| segmento de Ocio, por encima del tope (inicio) | `minio` | `pliego` (peor caso `reticula`) | 6,74:1 | 3:1 | sí |
| franja de minio de la nota de tope (registro) | `minio` | `pliego` (peor caso `reticula`) | 6,74:1 | 3:1 | sí |
| icono del aviso de tope (inicio) | `minio` | `pliego` | 8,14:1 | 3:1 | sí |
| icono de ingreso (inicio) | `verde-alza` | `pliego` (peor caso `reticula`) | 8,33:1 | 3:1 | sí |
| segmento de categoría (inicio) | `imprenta` | `pliego` (peor caso `reticula`) | 13,89:1 | 3:1 | sí |
| icono de gasto (inicio) | `imprenta` | `pliego` (peor caso `reticula`) | 13,89:1 | 3:1 | sí |
| borde del bloque de acción (inicio) | `imprenta` | `pliego` (peor caso `reticula`) | 13,89:1 | 3:1 | sí |
| borde del botón cerrar (registro) | `imprenta` | `pliego` (peor caso `reticula`) | 13,89:1 | 3:1 | sí |
| opción elegida (relleno de imprenta) (registro) | `imprenta` | `pliego` (peor caso `reticula`) | 13,89:1 | 3:1 | sí |
| categoría elegida (relleno de imprenta) (registro) | `imprenta` | `pliego` (peor caso `reticula`) | 13,89:1 | 3:1 | sí |
| anillo de foco, 29 elementos (3 px, separación 2 px) | `imprenta` | `pliego` | 13,89:1 | 3:1 | sí |

</details>
<!-- /generado:contrastes -->

Notas de lectura:

- Los bordes tonales de algunos controles (teclas de Libreta y de Sereno, opciones de categoría de
  Sereno) tienen poco contraste con el fondo. No se reportan como falla porque cada uno tiene texto o
  icono visible que lo identifica: la guía de WCAG 2.1 para el criterio 1.4.11 dice que el criterio
  "does not require that controls have a visual boundary indicating the hit area" y que el límite hace
  falta solo "when there is no other visual way to identify the presence of the control" (Understanding
  Non-text Contrast, w3.org, leída el 28-oct-2026). Sí se miden el texto, el icono y el estado elegido.
- El foco sí se mide en todos los elementos enfocables, porque la misma guía exige que el indicador de
  foco tenga contraste suficiente aunque el control no necesite borde.

## Otras verificaciones: objetivos táctiles, texto al 130 %, fuentes y movimiento

Capturas de Inicio con el texto al 130 % (alto completo, 360 dp, claro):
[Libreta](capturas/libreta/inicio-360-texto-130-claro.png) ·
[Sereno](capturas/sereno/inicio-360-texto-130-claro.png) ·
[Cartel](capturas/cartel/inicio-360-texto-130-claro.png).

<!-- generado:verificacion -->
_Generado por `herramientas/capturas.mjs` con Playwright y Chromium 156.0.8078.4. Texto al 130 %: `html { font-size: 130% }`, que escala todo lo que está en rem (el texto) y deja en dp el espaciado, como hace Android con sp y dp. Detalle por elemento en `herramientas/resultados/verificacion.json`._

| Dirección | Pantalla | Ancho | Texto | Desborde horizontal | Fuera de la vista | Texto recortado | Acción principal sin desplazar | Interactivos | Objetivos < 48 dp | Fuentes cargadas |
|---|---|---|---|---|---|---|---|---|---|---|
| libreta | inicio | 360 | 100 % | no | 0 | 0 | sí | 7 | 0 | Newsreader 2/2 |
| libreta | registro | 360 | 100 % | no | 0 | 0 | sí | 22 | 0 | Newsreader 2/2 |
| libreta | inicio | 360 | 130 % | no | 0 | 0 | sí | 7 | 0 | Newsreader 2/2 |
| libreta | registro | 360 | 130 % | no | 0 | 0 | no | 22 | 0 | Newsreader 2/2 |
| libreta | inicio | 412 | 100 % | no | 0 | 0 | sí | 7 | 0 | Newsreader 2/2 |
| libreta | registro | 412 | 100 % | no | 0 | 0 | sí | 22 | 0 | Newsreader 2/2 |
| libreta | inicio | 412 | 130 % | no | 0 | 0 | sí | 7 | 0 | Newsreader 2/2 |
| libreta | registro | 412 | 130 % | no | 0 | 0 | no | 22 | 0 | Newsreader 2/2 |
| sereno | inicio | 360 | 100 % | no | 0 | 0 | sí | 7 | 0 | Manrope 1/1, Instrument Serif 1/1 |
| sereno | registro | 360 | 100 % | no | 0 | 0 | sí | 22 | 0 | Manrope 1/1 |
| sereno | inicio | 360 | 130 % | no | 0 | 0 | sí | 7 | 0 | Manrope 1/1, Instrument Serif 1/1 |
| sereno | registro | 360 | 130 % | no | 0 | 0 | no | 22 | 0 | Manrope 1/1 |
| sereno | inicio | 412 | 100 % | no | 0 | 0 | sí | 7 | 0 | Manrope 1/1, Instrument Serif 1/1 |
| sereno | registro | 412 | 100 % | no | 0 | 0 | sí | 22 | 0 | Manrope 1/1 |
| sereno | inicio | 412 | 130 % | no | 0 | 0 | sí | 7 | 0 | Manrope 1/1, Instrument Serif 1/1 |
| sereno | registro | 412 | 130 % | no | 0 | 0 | sí | 22 | 0 | Manrope 1/1 |
| cartel | inicio | 360 | 100 % | no | 0 | 0 | sí | 7 | 0 | Archivo 1/1, JetBrains Mono 1/1 |
| cartel | registro | 360 | 100 % | no | 0 | 0 | sí | 22 | 0 | Archivo 1/1 |
| cartel | inicio | 360 | 130 % | no | 0 | 0 | sí | 7 | 0 | Archivo 1/1, JetBrains Mono 1/1 |
| cartel | registro | 360 | 130 % | no | 0 | 0 | no | 22 | 0 | Archivo 1/1 |
| cartel | inicio | 412 | 100 % | no | 0 | 0 | sí | 7 | 0 | Archivo 1/1, JetBrains Mono 1/1 |
| cartel | registro | 412 | 100 % | no | 0 | 0 | sí | 22 | 0 | Archivo 1/1 |
| cartel | inicio | 412 | 130 % | no | 0 | 0 | sí | 7 | 0 | Archivo 1/1, JetBrains Mono 1/1 |
| cartel | registro | 412 | 130 % | no | 0 | 0 | sí | 22 | 0 | Archivo 1/1 |

**Movimiento.** Duraciones efectivas leídas de las variables CSS en Chromium, con `prefers-reduced-motion` emulado en `no-preference` y en `reduce`, comparadas con los valores del token.

| Dirección | Modo | Duraciones iguales al token | Animación del cursor | Valores leídos |
|---|---|---|---|---|
| libreta | no-preference | sí | parpadeo | pulsar 90ms, cambiar 200ms, entrar 280ms, salir 200ms, cursor 1100ms |
| libreta | reduce | sí | none | pulsar 90ms, cambiar 0ms, entrar 120ms, salir 0ms, cursor 0ms |
| sereno | no-preference | sí | parpadeo | pulsar 140ms, posar 320ms, respirar 420ms, cifra 480ms, cursor 1200ms |
| sereno | reduce | sí | none | pulsar 0ms, posar 0ms, respirar 150ms, cifra 0ms, cursor 0ms |
| cartel | no-preference | sí | parpadeo | golpe 80ms, corte 160ms, entrada 220ms, cursor 1000ms |
| cartel | reduce | sí | none | golpe 0ms, corte 0ms, entrada 0ms, cursor 0ms |
<!-- /generado:verificacion -->

## Lo que no se verificó (obstáculos)

| | Qué | Por qué no | Cómo se averigua |
|---|---|---|---|
| ❓ | Cómo se ven y se leen en un teléfono real (brillo, sol, densidad de pantalla) | Solo hay render de Chromium; 🟡 se asume 1 px CSS = 1 dp porque 360 y 412 son anchos en dp | Abrir los mockups en el teléfono de pruebas (servidor local y la IP del equipo), o esperar al tema en Compose |
| ❓ | Lectura con TalkBack y VoiceOver | No se corrió un lector de pantalla; el HTML tiene roles, etiquetas y textos ocultos, pero es un mockup | Probar con TalkBack cuando exista la pantalla en Compose |
| ❓ | Escalado de letra real de Android 14 (no lineal) | La prueba al 130 % escala todo el texto por igual; las cifras grandes tienen tope por ancho | En el emulador: Ajustes, Pantalla, Tamaño de fuente al máximo, con la app ya en Compose |
| 🟡 | Que el mapeo a Material 3 se traslade tal cual a Compose | No hay código de la app en este paso (a propósito) | Al implementar el tema elegido: `ColorScheme`, `Typography` con `FontVariation` (opsz, wdth) y `fontFeatureSettings = "tnum"` |
| 🟡 | Antialiasing de la textura | El contraste se mide contra el color sólido de la textura; los píxeles de borde quedan entre ese color y el fondo, por eso el color sólido es el peor caso | Muestrear píxeles de las capturas si se quiere el dato exacto |
| 🟡 | Bordes tonales de controles (ver notas de contraste) | Permitidos por WCAG 1.4.11 porque tienen etiqueta; pueden costar a personas con baja visión | Prueba con usuarios; si hay confusión, agregar un contorno de 1 dp |
| ❓ | Rendimiento de las texturas en gama baja | No se midió | Perfilar el `drawBehind` de la textura en Compose en un teléfono de gama baja |
| ❓ | Movimiento en pantalla | Las capturas son estáticas; se verificaron los valores de los tokens y su reducción, no la sensación | Grabar las transiciones cuando existan en Compose |

## Pregunta para elegir

**¿Cuál dirección eliges: Libreta, Sereno o Cartel?** También vale una mezcla, siempre que se diga qué se
toma de cada una (por ejemplo, la paleta y la luz de una con la tipografía de otra), porque cada
dirección tiene un solo elemento de tensión y al mezclar hay que escoger cuál se queda.

**Respuesta (28-oct-2026):** Cartel, con la tipografía de Libreta. Se queda la tensión de Cartel (el
sello en monoespaciada). Ver la sección siguiente.

## Dirección elegida

Carlos eligió el 28-oct-2026 "Cartel, con la tipografía de Libreta". De esa mezcla sale la dirección
`final`: tokens del tema (claro y oscuro, con su mapeo a Material 3) y mockups de las cinco pantallas de
las historias, más Inicio sin movimientos.

**Lámina:** [`capturas/final/lamina.png`](capturas/final/lamina.png) (las seis pantallas a 412 dp,
claro arriba y oscuro abajo) · mockups: [`inicio.html`](mockups/final/inicio.html),
[`inicio-vacio.html`](mockups/final/inicio-vacio.html), [`registro.html`](mockups/final/registro.html),
[`historial.html`](mockups/final/historial.html), [`categorias.html`](mockups/final/categorias.html),
[`resumen.html`](mockups/final/resumen.html) · capturas: `capturas/final/<pantalla>-<ancho>x<alto>-<tema>.png`
(24) y `capturas/final/<pantalla>-360-texto-130-claro.png` (6, alto completo).

![Dirección final: seis pantallas, claro arriba y oscuro abajo](capturas/final/lamina.png)

### Qué se tomó de cada una

| Aspecto | Viene de | Cómo quedó y por qué |
|---|---|---|
| Retícula de cuatro columnas a la vista | Cartel | Igual. Queda quieta detrás del contenido, que se desplaza encima. El contraste de cada texto se mide también contra la línea de la retícula. |
| Paleta: pliego, imprenta, menuda, celda y señal amarilla con tinta fija | Cartel | Igual en valores. La señal sigue siendo el único color de acción. |
| Verde de ingreso y minio de tope | Cartel, ajustados | En claro, `verde-alza` pasa de `#00704A` a `#006643` (de 4,59:1 a 5,26:1 contra la retícula) y `minio` de `#B04410` a `#A03C0D` (de 4,26:1 a 4,98:1), para que el peor caso de texto normal supere el objetivo de 4,7:1. En oscuro no cambian. |
| Tipografía: Newsreader en toda la interfaz | Libreta | Reemplaza a Archivo. Sin eje de ancho, la jerarquía que en Cartel hacían el ancho y las mayúsculas la hacen la itálica, el peso y el tamaño. El eje de tamaño óptico lo ajusta el navegador solo al tamaño de cada texto. |
| Itálica como rótulo | Libreta | Las etiquetas (te quedan, ingresos, categoría y hora de un movimiento, día de la semana) van en itálica de 14 sp en vez de las mayúsculas expandidas de 12 sp de Cartel. Los números de paso, de puesto y de día también van en itálica, para distinguirlos de los montos. |
| Escala de cartel | Cartel, adaptada | Se conserva el salto (tres tamaños de lectura y dos cifras gigantes): 14, 16, 24, 56 y 72 sp, más 13 sp solo para el sello. El piso sube de 12 a 14 sp; las cifras gigantes bajan de 80 y 72 a 72 y 56 sp, con tope por ancho, porque Newsreader no tiene corte condensado. |
| Ranking de categorías (barra apilada numerada y leyenda) | Cartel | En Inicio igual que en Cartel; se extiende a Categorías (ranking con estado del tope) y a Resumen (barra apilada más una barra por porción). |
| Elemento de tensión: el sello "guardado en este teléfono · fecha y hora" en JetBrains Mono | Cartel | Es el único uso de la monoespaciada y el único texto por debajo de 14 sp. Ahora va enmarcado con un filete de 1 dp y en dos líneas, como un sello de caucho: responde al riesgo anotado en Cartel puro (que pasara desapercibido) sin subirle el tamaño. Contra una interfaz toda en serif, el contraste de familia es mayor que contra la grotesca de Cartel. |
| Forma, luz y movimiento | Cartel | Radio 0, bordes de 1, 2 y 8 dp; sombra dura solo en la acción principal; movimiento mecánico de 80 a 220 ms con su versión reducida. |
| Cifras | Nuevo | Proporcionales en el saldo (una cifra sola a 72 sp; las tabulares se ven sueltas a ese tamaño) y tabulares en las columnas y en el monto que se escribe (los dígitos no saltan mientras se teclea). |
| Acción principal y barra en un muelle fijo | Nuevo | Corrige el defecto de las tres direcciones (ver abajo). |
| Lo que no pasó de Libreta | Libreta | La crema, la columna de margen con su línea roja y su tensión (el saldo que cruza el margen): la mezcla admite un solo elemento de tensión y se quedó el de Cartel. |

### Ningún rótulo pequeño en mayúsculas: la decisión

Las tres salidas posibles eran versalitas, peso o tamaño. **Se descartaron las versalitas:** la
Newsreader empaquetada no trae versalitas reales. ✅ Con fontTools 4.68.0 sobre
`fuentes/newsreader/newsreader-latin-standard-normal.woff2` y la itálica, la tabla GSUB solo tiene
`liga`, `pnum`, `rvrn` y `tnum` (no hay `smcp` ni `c2sc`); pedirlas haría que Chromium las fabricara
achicando mayúsculas, con trazos más delgados que el resto del texto. Por eso el `html` lleva
`font-synthesis: none`, que impide fabricar versalitas, negritas o itálicas.

**Se eligieron itálica, peso y tamaño:** los rótulos van en itálica de 14 sp, los títulos de bloque y
los botones en peso 650 y los titulares a 24 sp, todos en caja baja (solo la inicial en mayúscula).
Ningún rol tipográfico de `tokens/final.json` lleva mayúsculas, tampoco los de 14 sp o más: con serif,
la palabra entera en mayúsculas pierde su silueta, y Cartel solo las usaba para compensar con el eje
de ancho, que Newsreader no tiene. ✅ `capturas.mjs` cuenta los textos de menos de 14 sp en mayúsculas
sostenidas: 0 en las 24 combinaciones de `final` (tabla de verificación); en Cartel puro la misma
comprobación encuentra 16 en Inicio y 2 en Registro (`node capturas.mjs cartel --sin-capturas --estricto`).

### El defecto de la acción flotante, corregido

**Qué pasaba.** En las tres direcciones la acción principal flotaba (`position: fixed`) encima de la
lista de Inicio, junto con la barra de navegación. Al final del desplazamiento el relleno inferior
dejaba todo a la vista, pero en reposo había montos debajo del botón. ✅ Medido con la comprobación
nueva (`node capturas.mjs libreta sereno cartel --sin-capturas --estricto`, que no escribe nada y sale
con código 1): elementos de Inicio con su caja visible cruzada con un elemento fijo.

| Dirección | 360, texto 100 % | 360, texto 130 % | 412, texto 100 % | 412, texto 130 % | Al desplazar hasta el final |
|---|---|---|---|---|---|
| Libreta | 9 | 4 | 6 | 6 | 0 en los cuatro casos |
| Sereno | 3 | 8 | 6 | 6 | 0 en los cuatro casos |
| Cartel | 14 | 15 | 11 | 9 | 0 en los cuatro casos |

En Cartel a 360 dp, entre otros, "$ 150.000", "7,0 %", "$ 142.000" y "6,6 %" quedaban bajo
Registrar, y "Mercado del barrio" y "− $ 84.500" bajo la barra. En Registro no aparece en ninguna de
las tres.

**Cómo se corrigió.** La acción principal deja de flotar. Cada pantalla tiene tres partes: la barra de
estado, un lienzo que es lo único que se desplaza y un muelle fijo abajo con el bloque amarillo y la
barra de navegación (en Registro, el teclado y Guardar). El lienzo termina donde empieza el muelle, así
que ninguna fila puede quedar debajo: es la misma estructura que `Scaffold` con `innerPadding` en
Compose. En Registro el lienzo mide lo que su contenido y el muelle toma el resto: el teclado crece de
52 a 72 dp por fila cuando hay espacio y, con el texto al 130 %, lo que se desplaza es el contenido de
arriba mientras el teclado y Guardar siguen enteros a la vista.

**Cómo se comprueba.** `capturas.mjs` toma como cubiertas los elementos `fixed` o `sticky` y los
marcados con `data-cubierta` (acción principal, barra de navegación, muelle). Como contenido toma cada
texto (las cajas de línea de sus nodos de texto), cada icono SVG y cada gráfico marcado con
`data-contraste` que no esté dentro de una cubierta. Recorta cada caja por la vista y por cada
ancestro que recorta su desbordamiento, y falla si alguna se cruza con una cubierta. Lo hace en reposo y
después de llevar al final cada contenedor que la persona puede desplazar, al 100 % y al 130 % de
texto, a 360 y 412 dp. En `final` cualquier cruce termina con código 1; en las tres de exploración se
reporta como defecto conocido y no detiene `npm run capturas`, salvo con `--estricto`. ✅ Resultado en
`final`: 0 en reposo y 0 al final en las 24 combinaciones (tabla de verificación más abajo).

**Una falla que apareció al medir, y su arreglo.** La primera corrida dio 0 elementos revisados al
final del desplazamiento en Inicio al 130 %. La causa: los textos solo para lector de pantalla (`.sr`,
posición absoluta) se ubicaban fuera del lienzo y estiraban el documento a 1451 px, y el script movía
por código un documento que la persona no puede desplazar (`body` con `overflow: hidden`). Se corrigió
en los dos lados: el lienzo lleva `position: relative` (✅ el documento vuelve a medir 800 px a
360 x 800) y el script solo desplaza lo que el dedo puede desplazar.

### Las seis pantallas

Contenido coherente entre pantallas. ✅ Aritmética y fechas comprobadas con un script de Node: los días
de la semana con `Intl.DateTimeFormat('es-CO', { timeZone: 'America/Bogota' })` (28-oct-2026 es
miércoles y 1-nov-2026 es domingo); las sumas, con enteros.

- **Inicio:** el mismo contenido de los tres Inicio de la exploración (saldo $ 1.054.700, ingresos
  $ 3.200.000, gastos $ 2.145.300, aviso de Ocio, ranking y los mismos cuatro movimientos), con el sello
  debajo del saldo.
- **Inicio sin movimientos:** noviembre de 2026, al domingo 1. Saldo $ 0, ingresos y gastos en $ 0, los
  tres pasos para registrar como invitación y el bloque amarillo dice "Registrar el primero". La
  etiqueta del saldo cambia a "Saldo del mes": "Te quedan $ 0" en un mes que apenas empieza se lee como
  "no te queda nada", y la app no presiona. No hay sello porque todavía no hay nada guardado.
- **Registro:** pasos numerados 1 (monto, $ 18.500 a medio escribir, con cursor), 2 (categoría, Ocio
  elegida) y 3 (Guardar gasto, en el bloque amarillo). La línea con franja de minio dice "Ocio ya pasó su
  tope del mes. Igual se guarda." y Guardar sigue activo (I-04).
- **Historial:** octubre de 2026 con selector de mes (el siguiente está deshabilitado porque noviembre
  todavía no empieza), totales del mes y diez movimientos del 28 al 22 de octubre agrupados por día, del
  más reciente al más antiguo. Cada uno con día, categoría y hora, signo, icono de bolsillo con la flecha
  que entra o sale y el texto oculto "Gasto" o "Ingreso". Gastos mostrados $ 605.150 e ingresos
  $ 3.200.000; el pie dice que del 1 al 21 de octubre hay gastos por $ 1.540.150 y ningún ingreso
  (605.150 + 1.540.150 = 2.145.300), y ninguna categoría mostrada pasa su total del mes.
- **Categorías:** el ranking de las seis, que suman $ 2.145.300. Ocio pasó su tope de $ 200.000 por
  $ 36.000: icono y tramo de minio, mensaje en imprenta, sin rojo. Transporte tiene tope de $ 400.000 sin
  superar ("Te quedan $ 82.000"). Mercado, Servicios, Otros y Salud no tienen tope. En la barra del
  tope, la pista es el tope, el relleno lo gastado, el tramo de minio el exceso y una marca de imprenta
  señala dónde estaba el tope.
- **Resumen:** la barra apilada numerada y, debajo, cada porción con número, nombre, monto, porcentaje y
  una barra del ancho de su porcentaje. Los porcentajes 37,9; 22,7; 14,8; 11,0; 7,0 y 6,6 suman 100,0 y
  cada uno es el redondeo a un decimal de su valor (37,869; 22,696; 14,823; 11,001; 6,992; 6,619). Ocio
  lleva además el texto "pasó su tope". La frase "Gastaste el 67 % de lo que entró" sale de
  2.145.300 / 3.200.000 = 67,04 %.

### Tokens finales

<!-- generado:tokens:final -->
_Generado desde [`tokens/final.json`](tokens/final.json) con `npm run construir`._

#### Color

| Token | Claro | Oscuro | Rol | Por qué |
|---|---|---|---|---|
| `pliego` | `#F3F3EF` | `#101010` | fondo | Igual que Cartel: blanco hueso neutro, ni crema (la crema era de Libreta y no se tomó) ni blanco puro de plantilla. En oscuro el cartel se invierte a casi negro. |
| `reticula` | `#DFDFD8` | `#232321` | textura: columnas de la retícula | Igual que Cartel: las cuatro columnas se dibujan detrás del contenido. Se mide como peor caso del fondo de todo texto que pasa por encima. |
| `celda` | `#E6E6E0` | `#1D1D1B` | contenedor: tecla presionada, pista de la barra de tope | Igual que Cartel: un gris de papel prensado para separar sin cambiar de color. |
| `imprenta` | `#111111` | `#F1F1EC` | texto, filetes, bordes, opción elegida y foco | Igual que Cartel: la tinta de la estructura. Con Newsreader, que tiene trazos más finos que Archivo, el negro casi puro sostiene la lectura de la serif en tamaños de texto. |
| `menuda` | `#4B4B47` | `#B3B3AC` | letra menuda: etiquetas, texto secundario y sello | Igual que Cartel. Ya pasaba 6,5:1 sobre la retícula en claro y 7,4:1 en oscuro, por encima del objetivo de 4,7:1 aun con la itálica fina de Newsreader. |
| `senal` | `#FFD21F` | `#FFD21F` | acción principal (superficie fija) | Igual que Cartel: amarillo de señal de tránsito, el único color de acción. Superficie fija que no cambia con el tema; contra el pliego claro da 1,30:1, por eso el bloque lleva siempre su borde de imprenta de 2 dp. |
| `sobre-senal` | `#111111` | `#111111` | texto e icono sobre la señal (tinta fija) | La señal es fija, así que su tinta también: 13,02:1 en los dos temas. Con la tinta de tema el texto del botón caería a 1,27:1 en oscuro. |
| `verde-alza` | `#006643` | `#4FD39A` | ingreso | En claro se oscureció desde #00704A: en Cartel puro era el par de texto normal más justo (4,59:1 contra la retícula); ahora da 5,26:1 en el peor caso, por encima del objetivo de 4,7:1. Sigue siendo el verde de tablero de cotizaciones y va siempre con + y con la flecha que entra. |
| `minio` | `#A03C0D` | `#FF8A4C` | alerta de tope | En claro se oscureció desde #B04410 (4,26:1 contra la retícula) a 4,98:1, para que pueda llevar texto si hace falta. Naranja minio: marca sin alarmar. En los avisos es franja, icono y tramo de barra; el mensaje sigue en imprenta. |
| `fallo` | `#A61B1B` | `#FF8F86` | error de validación | Igual que Cartel: rojo reservado a errores reales (por ejemplo, guardar en cero), separado del minio para que pasarse del tope no parezca una falla. |

#### Mapeo a roles de Material 3

`primary` es la señal amarilla y `onPrimary` la tinta fija `sobre-senal`: en Compose se declaran iguales en el esquema claro y en el oscuro. La opción elegida y la sección actual de la barra se invierten (relleno de imprenta y texto de pliego): eso es exactamente `inverseSurface` e `inverseOnSurface`. `outline` es la imprenta del texto porque los bordes son estructura. Los roles propios (ingreso, gasto, alerta de tope, foco y sello) van en un `CompositionLocal`; en CSS ya son variables `--rol-*`.

| Rol | Token | Claro | Oscuro |
|---|---|---|---|
| `primary` | `senal` | `#FFD21F` | `#FFD21F` |
| `onPrimary` | `sobre-senal` | `#111111` | `#111111` |
| `surface` | `pliego` | `#F3F3EF` | `#101010` |
| `onSurface` | `imprenta` | `#111111` | `#F1F1EC` |
| `onSurfaceVariant` | `menuda` | `#4B4B47` | `#B3B3AC` |
| `surfaceContainer` | `celda` | `#E6E6E0` | `#1D1D1B` |
| `inverseSurface` | `imprenta` | `#111111` | `#F1F1EC` |
| `inverseOnSurface` | `pliego` | `#F3F3EF` | `#101010` |
| `outline` | `imprenta` | `#111111` | `#F1F1EC` |
| `outlineVariant` | `reticula` | `#DFDFD8` | `#232321` |
| `error` | `fallo` | `#A61B1B` | `#FF8F86` |
| `onError` | `pliego` | `#F3F3EF` | `#101010` |
| propio `ingreso` | `verde-alza` | `#006643` | `#4FD39A` |
| propio `gasto` | `imprenta` | `#111111` | `#F1F1EC` |
| propio `alertaTope` | `minio` | `#A03C0D` | `#FF8A4C` |
| propio `alertaTopeContenedor` | `pliego` | `#F3F3EF` | `#101010` |
| propio `onAlertaTopeContenedor` | `imprenta` | `#111111` | `#F1F1EC` |
| propio `foco` | `imprenta` | `#111111` | `#F1F1EC` |
| propio `sello` | `menuda` | `#4B4B47` | `#B3B3AC` |

#### Tipografía

| Familia | Archivo empaquetado | Ejes y rasgos | Licencia | Por qué |
|---|---|---|---|---|
| Newsreader (Production Type) | `fuentes/newsreader/newsreader-latin-standard-normal.woff2`<br>`fuentes/newsreader/newsreader-latin-standard-italic.woff2` | variable: opsz 6 a 72, wght 200 a 800; cifras tabulares (tnum) y proporcionales (pnum); sin versalitas (smcp) | [SIL Open Font License 1.1](fuentes/newsreader/OFL.txt) | La tipografía de Libreta, ahora en toda la interfaz de Cartel. Serif de periódico con eje de tamaño óptico (el navegador lo ajusta solo al tamaño; en Compose va como FontVariation opsz): a 14 sp se abre para leerse, a 72 sp se afina como titular de primera página. Reemplaza a Archivo: sin eje de ancho, la jerarquía que en Cartel hacían el ancho y las mayúsculas aquí la hacen la itálica, el peso y el tamaño. |
| JetBrains Mono (JetBrains, Philipp Nurullin y Konstantin Bulenkov) | `fuentes/jetbrains-mono/jetbrains-mono-latin-wght-normal.woff2` | variable: wght 100 a 800; monoespaciada | [SIL Open Font License 1.1](fuentes/jetbrains-mono/OFL.txt) | Se conserva de Cartel en un único rol, el sello de guardado (elemento de tensión). Contra la serif de periódico el contraste es aún mayor que contra la grotesca de Cartel. |

| Rol | Familia y estilo | Peso | Tamaño | Interlínea | Rasgos | Uso y por qué |
|---|---|---|---|---|---|---|
| `saldo` | Newsreader (tracking -0.02em) | 600 | 72 sp (tope 17 % del ancho) | 0,95 | pnum | Cifra del saldo en Inicio. La cifra gigante de Cartel, ahora en serif de titular. Newsreader no tiene corte extracondensado, así que baja de 80 a 72 sp y el tope por ancho la mantiene dentro de 360 dp. Cifras proporcionales: es una cifra sola y a este tamaño las tabulares se ven sueltas. |
| `cifra-grande` | Newsreader (tracking -0.01em) | 600 | 56 sp (tope 15 % del ancho) | 1 | tnum | Monto que se escribe en Registro. Misma voz que el saldo. Tabular a propósito: mientras se teclea, los dígitos no deben saltar de lugar. |
| `titular` | Newsreader (tracking -0.01em) | 600 | 24 sp | 1,15 | ninguno | Mes y título de pantalla. Titular de periódico en caja baja (solo la inicial en mayúscula). Cartel lo ponía en mayúsculas expandidas; con serif, la palabra entera en mayúsculas pierde su silueta y el eje de ancho ya no existe. |
| `cifra-media` | Newsreader | 600 | 24 sp | 1,1 | tnum | Ingresos y gastos del mes. Dos cifras de siete dígitos lado a lado a 360 dp; con el texto al 130 % pasan a una columna. |
| `indice` | Newsreader (itálica) | 500 | 24 sp | 1 | tnum | Número de paso, de puesto en el ranking y día del mes. Los números de Cartel, en itálica de Newsreader: se leen como la numeración de una columna de periódico y se distinguen de los montos (rectos) sin cambiar de familia. |
| `tecla` | Newsreader | 500 | 24 sp | 1 | tnum | Dígitos del teclado propio. Los dígitos del teclado son los mismos del monto: se ve que lo que tocas es lo que se escribe. |
| `cifra` | Newsreader | 600 | 16 sp | 1,3 | tnum | Montos de listas y porcentajes. Tabulares y alineadas a la derecha: las unidades de mil caen en columna. |
| `cuerpo` | Newsreader | 400 | 16 sp | 1,4 | ninguno | Descripciones y avisos. 16 sp con tamaño óptico de texto: abierto y legible. |
| `boton` | Newsreader | 650 | 16 sp | 1,2 | ninguno | Botones, títulos de bloque y opciones del selector. La acción se reconoce por el peso, no por las mayúsculas: 650 sobre el 400 del cuerpo. |
| `opcion` | Newsreader | 600 | 16 sp | 1,15 | ninguno | Nombre de la categoría en las opciones y en el ranking. Peso de opción; cabe en tres columnas a 360 dp y pasa a dos con el texto al 130 %. |
| `etiqueta` | Newsreader (itálica) | 400 | 14 sp | 1,3 | ninguno | Rótulos: te quedan, ingresos, categoría y hora de un movimiento. Reemplaza la etiqueta de 12 sp en mayúsculas expandidas de Cartel. La itálica (de Libreta) hace de rótulo y el tamaño sube a 14 sp: se distingue por el estilo, no por ser diminuta ni por gritar en mayúsculas. |
| `nota` | Newsreader | 400 | 14 sp | 1,35 | tnum | Texto de apoyo: estado del tope, totales al pie. Mismo tamaño que la etiqueta pero recta, para lo que se lee como frase. |
| `navegacion` | Newsreader | 500 | 14 sp | 1,2 | ninguno | Etiquetas de la barra inferior. Siempre visibles junto al icono; 14 sp en caja baja para que Categorías quepa en un cuarto de 360 dp al 130 %. |
| `sello` | JetBrains Mono | 500 | 13 sp | 1,45 | ninguno | Sello de guardado (tensión). La única monoespaciada y el único texto por debajo de 14 sp, en minúsculas. Va enmarcado en dos líneas como un sello de caucho. |

**Escala tipográfica:** 13, 14, 16, 24, 56, 72 sp. El salto de cartel se conserva: tres tamaños de lectura (14, 16 y 24) y dos cifras gigantes, sin intermedios. El piso sube de 12 a 14 sp porque ya no hay rótulos expandidos en mayúsculas que compensen con ancho; los 13 sp son solo del sello. Las cifras gigantes bajan de 80 y 72 a 72 y 56 porque Newsreader no tiene corte condensado.

#### Radios y bordes

| Token | Valor | Por qué |
|---|---|---|
| `radio` | `0px` | De Cartel: esquinas rectas en todo como identidad; la variación está en el grosor de los bordes. |
| `borde-estructura` | `2px` | Filetes y bordes de bloques y controles, en imprenta. |
| `borde-reticula` | `1px` | Divisiones internas (teclado, filas, marco del sello): la mitad del filete principal. |
| `borde-enfasis` | `8px` | Franja de minio del aviso de tope: el grosor marca la diferencia, no un color de alarma. |
| `foco-anillo` | `3px` | Anillo de foco de imprenta a 2 dp del control: más grueso que el borde de 2 dp para que no se confunda con él. |

#### Luz y sombra

De Cartel: sombra dura sin desenfoque, solo en la acción principal (Registrar y Guardar). Al pulsar, el bloque baja 4 dp y la sombra se cierra. Nada más tiene sombra. En Compose: un `Modifier` de dibujo propio (rectángulo desplazado), no `shadowElevation`.

| Token | Valor | Por qué |
|---|---|---|
| `bloque` | `4px 4px 0 0 var(--c-imprenta)` | Sombra dura de la acción principal: dice que se puede presionar. |
| `bloque-presionado` | `0 0 0 0 var(--c-imprenta)` | Al presionar la sombra desaparece y el bloque se desplaza 4 dp. |

#### Textura

De Cartel: retícula visible, las cuatro columnas dibujadas con líneas de 1 dp en `reticula` detrás del contenido (un `linear-gradient` repetido; en Compose, un `drawBehind`). La retícula queda quieta y el contenido se desplaza encima. El contraste de cada texto se calcula también contra el color de la línea.

#### Densidad y espaciado

De Cartel: base de 8 dp con medio paso de 4 y densidad de herramienta, separada por filetes y no por aire. Nuevo: la acción principal y la barra de navegación viven en un muelle fijo y el contenido se desplaza solo en el espacio de arriba, así que nada puede quedar debajo de ellas. Pasos: 4, 8, 16, 24, 32 dp.

| Token | Valor | Por qué |
|---|---|---|
| `margen` | `16px` | Margen lateral de la retícula. |
| `medianil` | `8px` | Separación entre las cuatro columnas. |
| `fila` | `56px` | Alto mínimo de un movimiento: objetivo táctil holgado con dos líneas de texto. |
| `accion` | `56px` | Alto del bloque amarillo de la acción principal. |
| `barra` | `64px` | Alto de la barra de navegación. |
| `tecla` | `52px` | Alto mínimo de una fila del teclado propio, por encima de 48 dp. Cuando sobra espacio el teclado crece hasta 72 dp por fila; cuando falta (texto al 130 %), el que se desplaza es el contenido de arriba y el teclado sigue entero a la vista. |

#### Movimiento

De Cartel: mecánico y corto, cortes rápidos en el centro y frenos secos. El pulsado de la acción principal es un golpe: el bloque baja 4 dp y la sombra se cierra. Con reducción de movimiento todo cambia de estado al instante.

| Token | Valor | Con movimiento reducido | Por qué |
|---|---|---|---|
| `golpe` | `80ms` | `0ms` | El bloque amarillo baja al pulsar: casi instantáneo, como una tecla. |
| `corte` | `160ms` | `0ms` | Cambio de opción, de selector y de mes. |
| `entrada` | `220ms` | `0ms` | La hoja de registro sube. Con reducción, aparece sin animar. |
| `cursor` | `1000ms` | `0ms` | Cursor de bloque que parpadea en pasos secos; con reducción queda fijo. |

| Token | Valor | Por qué |
|---|---|---|
| `corte` | `cubic-bezier(0.7, 0, 0.3, 1)` | Lento al arrancar y al frenar, muy rápido en el centro: se siente mecánico. |
| `entrada` | `cubic-bezier(0.85, 0, 0.15, 1)` | Como una persiana: arranca lento, cruza rápido y frena seco. |
| `golpe` | `linear` | Un golpe no tiene curva: va y vuelve. |
<!-- /generado:tokens:final -->

### Contrastes de la dirección final (calculados)

Todos los valores los calcula [`herramientas/contrastes.mjs`](herramientas/contrastes.mjs) desde el DOM
de las seis pantallas, en claro y en oscuro (`node contrastes.mjs final`). El objetivo de 4,7:1 para
texto normal no es solo una cifra: `tokens/final.json` lo declara en `contraste.textoNormal` y el script
lo exige en esta dirección en lugar del 4,5:1 de WCAG.

<!-- generado:contrastes:final -->
_Generado por `herramientas/contrastes.mjs` con Playwright y Chromium 156.0.8078.4. Fórmula de luminancia relativa y razón de contraste de WCAG 2.1 (umbral 0,03928), sin redondear hacia arriba: las razones se truncan a dos decimales. Los pares salen del DOM renderizado de las seis pantallas (Inicio, Inicio sin movimientos, Registro, Historial, Categorías y Resumen), no de una lista escrita a mano. Detalle completo en `herramientas/resultados/contrastes-final.json`._

**Resumen por dirección y tema** (el mínimo es el peor par encontrado; "texto grande" es 24 px o más, o 18,66 px o más en negrita).

| Dirección | Tema | Pares de texto | Mínimo texto normal (exige 4,7:1, objetivo propio; WCAG pide 4,5:1) | Mínimo texto grande (exige 3:1) | Mínimo gráficos y estados (exige 3:1) | Foco: elementos, mínimo (exige 3:1) | Resultado |
|---|---|---|---|---|---|---|---|
| Final | claro | 13 | 5,26:1 | 4,98:1 | 4,98:1 | 59, 7,87:1 | cumple AA |
| Final | oscuro | 13 | 7,46:1 | 6,74:1 | 6,74:1 | 59, 9,02:1 | cumple AA |

<details><summary><strong>Final</strong>: todos los pares medidos</summary>

**Final, tema claro: texto**

| Texto | Fondo | Peor caso con textura | Razón | Tamaño | Mínimo | Cumple | Ejemplo |
|---|---|---|---|---|---|---|---|
| `minio` | `pliego` | `reticula` | 4,98:1 | grande | 3:1 | sí | 4 |
| `verde-alza` | `pliego` | `reticula` | 5,26:1 | grande | 3:1 | sí | + $ 3.200.000 |
| `verde-alza` | `pliego` | `reticula` | 5,26:1 | normal | 4,7:1 | sí | + $ 3.200.000 |
| `pliego` | `minio` | sin textura | 5,99:1 | normal | 4,7:1 | sí | 4 |
| `menuda` | `pliego` | `reticula` | 6,54:1 | normal | 4,7:1 | sí | Al miércoles 28 / guardado en este teléfono · |
| `menuda` | `pliego` | sin textura | 7,87:1 | normal | 4,7:1 | sí | Historial / Resumen |
| `imprenta / sobre-senal` | `senal` | sin textura | 13,02:1 | normal | 4,7:1 | sí | Registrar / Registrar el primero |
| `imprenta / sobre-senal` | `senal` | sin textura | 13,02:1 | grande | 3:1 | sí | 3 |
| `imprenta / sobre-senal` | `pliego` | `reticula` | 14,10:1 | normal | 4,7:1 | sí | 10:24 / Te quedan |
| `imprenta / sobre-senal` | `pliego` | `reticula` | 14,10:1 | grande | 3:1 | sí | Octubre de 2026 / $ 1.054.700 |
| `imprenta / sobre-senal` | `pliego` | sin textura | 16,97:1 | normal | 4,7:1 | sí | Ocio pasó su tope / $ 236.000 de $ 200.000. Es solo un aviso: puedes |
| `pliego` | `imprenta / sobre-senal` | sin textura | 16,97:1 | normal | 4,7:1 | sí | 1 / 2 |
| `imprenta / sobre-senal` | `pliego` | sin textura | 16,97:1 | grande | 3:1 | sí | 1 / 2 |

**Final, tema claro: gráficos, estados y foco**

| Elemento | Color | Fondo adyacente | Razón | Mínimo | Cumple |
|---|---|---|---|---|---|
| tramo de Ocio, por encima del tope (inicio) | `minio` | `pliego` (peor caso `reticula`) | 4,98:1 | 3:1 | sí |
| icono de tope en el ranking (inicio) | `minio` | `pliego` (peor caso `reticula`) | 4,98:1 | 3:1 | sí |
| franja de minio de la nota de tope (registro) | `minio` | `pliego` (peor caso `reticula`) | 4,98:1 | 3:1 | sí |
| icono de tope superado (categorias) | `minio` | `pliego` (peor caso `reticula`) | 4,98:1 | 3:1 | sí |
| tramo por encima del tope (categorias) | `minio` | `pliego` (peor caso `reticula`) | 4,98:1 | 3:1 | sí |
| icono de tope en el gráfico (resumen) | `minio` | `pliego` (peor caso `reticula`) | 4,98:1 | 3:1 | sí |
| barra de Ocio, por encima del tope (resumen) | `minio` | `pliego` (peor caso `reticula`) | 4,98:1 | 3:1 | sí |
| icono de ingreso (inicio) | `verde-alza` | `pliego` (peor caso `reticula`) | 5,26:1 | 3:1 | sí |
| icono del aviso de tope (inicio) | `minio` | `pliego` | 5,99:1 | 3:1 | sí |
| tramo de categoría (inicio) | `imprenta / sobre-senal` | `pliego` (peor caso `reticula`) | 14,10:1 | 3:1 | sí |
| icono de gasto (inicio) | `imprenta / sobre-senal` | `pliego` (peor caso `reticula`) | 14,10:1 | 3:1 | sí |
| borde del botón cerrar (registro) | `imprenta / sobre-senal` | `pliego` (peor caso `reticula`) | 14,10:1 | 3:1 | sí |
| opción elegida (relleno de imprenta) (registro) | `imprenta / sobre-senal` | `pliego` (peor caso `reticula`) | 14,10:1 | 3:1 | sí |
| categoría elegida (relleno de imprenta) (registro) | `imprenta / sobre-senal` | `pliego` (peor caso `reticula`) | 14,10:1 | 3:1 | sí |
| borde del botón de mes (historial) | `imprenta / sobre-senal` | `pliego` (peor caso `reticula`) | 14,10:1 | 3:1 | sí |
| icono de categoría (categorias) | `imprenta / sobre-senal` | `pliego` (peor caso `reticula`) | 14,10:1 | 3:1 | sí |
| pista del tope (borde) (categorias) | `imprenta / sobre-senal` | `pliego` (peor caso `reticula`) | 14,10:1 | 3:1 | sí |
| barra de lo gastado (categorias) | `imprenta / sobre-senal` | `pliego` (peor caso `reticula`) | 14,10:1 | 3:1 | sí |
| marca del tope (categorias) | `imprenta / sobre-senal` | `pliego` (peor caso `reticula`) | 14,10:1 | 3:1 | sí |
| barra de categoría (resumen) | `imprenta / sobre-senal` | `pliego` (peor caso `reticula`) | 14,10:1 | 3:1 | sí |
| borde del bloque de acción (inicio) | `imprenta / sobre-senal` | `pliego` | 16,97:1 | 3:1 | sí |
| anillo de foco, 38 elementos (3 px, separación 2 px) | `imprenta / sobre-senal` | `pliego` | 14,10:1 | 3:1 | sí |
| anillo de foco, 5 elementos (3 px, separación -7 px) | `pliego` | `imprenta / sobre-senal` | 16,97:1 | 3:1 | sí |
| anillo de foco, 15 elementos (3 px, separación -7 px) | `menuda` | `pliego` | 7,87:1 | 3:1 | sí |
| anillo de foco, 1 elementos (3 px, separación -3 px) | `imprenta / sobre-senal` | `pliego` | 14,10:1 | 3:1 | sí |

**Final, tema oscuro: texto**

| Texto | Fondo | Peor caso con textura | Razón | Tamaño | Mínimo | Cumple | Ejemplo |
|---|---|---|---|---|---|---|---|
| `minio` | `pliego` | `reticula` | 6,74:1 | grande | 3:1 | sí | 4 |
| `menuda` | `pliego` | `reticula` | 7,46:1 | normal | 4,7:1 | sí | Al miércoles 28 / guardado en este teléfono · |
| `pliego` | `minio` | sin textura | 8,14:1 | normal | 4,7:1 | sí | 4 |
| `verde-alza` | `pliego` | `reticula` | 8,33:1 | grande | 3:1 | sí | + $ 3.200.000 |
| `verde-alza` | `pliego` | `reticula` | 8,33:1 | normal | 4,7:1 | sí | + $ 3.200.000 |
| `menuda` | `pliego` | sin textura | 9,02:1 | normal | 4,7:1 | sí | Historial / Resumen |
| `sobre-senal` | `senal` | sin textura | 13,02:1 | normal | 4,7:1 | sí | Registrar / Registrar el primero |
| `sobre-senal` | `senal` | sin textura | 13,02:1 | grande | 3:1 | sí | 3 |
| `imprenta` | `pliego` | `reticula` | 13,89:1 | normal | 4,7:1 | sí | 10:24 / Te quedan |
| `imprenta` | `pliego` | `reticula` | 13,89:1 | grande | 3:1 | sí | Octubre de 2026 / $ 1.054.700 |
| `imprenta` | `pliego` | sin textura | 16,79:1 | normal | 4,7:1 | sí | Ocio pasó su tope / $ 236.000 de $ 200.000. Es solo un aviso: puedes |
| `pliego` | `imprenta` | sin textura | 16,79:1 | normal | 4,7:1 | sí | 1 / 2 |
| `imprenta` | `pliego` | sin textura | 16,79:1 | grande | 3:1 | sí | 1 / 2 |

**Final, tema oscuro: gráficos, estados y foco**

| Elemento | Color | Fondo adyacente | Razón | Mínimo | Cumple |
|---|---|---|---|---|---|
| tramo de Ocio, por encima del tope (inicio) | `minio` | `pliego` (peor caso `reticula`) | 6,74:1 | 3:1 | sí |
| icono de tope en el ranking (inicio) | `minio` | `pliego` (peor caso `reticula`) | 6,74:1 | 3:1 | sí |
| franja de minio de la nota de tope (registro) | `minio` | `pliego` (peor caso `reticula`) | 6,74:1 | 3:1 | sí |
| icono de tope superado (categorias) | `minio` | `pliego` (peor caso `reticula`) | 6,74:1 | 3:1 | sí |
| tramo por encima del tope (categorias) | `minio` | `pliego` (peor caso `reticula`) | 6,74:1 | 3:1 | sí |
| icono de tope en el gráfico (resumen) | `minio` | `pliego` (peor caso `reticula`) | 6,74:1 | 3:1 | sí |
| barra de Ocio, por encima del tope (resumen) | `minio` | `pliego` (peor caso `reticula`) | 6,74:1 | 3:1 | sí |
| icono del aviso de tope (inicio) | `minio` | `pliego` | 8,14:1 | 3:1 | sí |
| icono de ingreso (inicio) | `verde-alza` | `pliego` (peor caso `reticula`) | 8,33:1 | 3:1 | sí |
| tramo de categoría (inicio) | `imprenta` | `pliego` (peor caso `reticula`) | 13,89:1 | 3:1 | sí |
| icono de gasto (inicio) | `imprenta` | `pliego` (peor caso `reticula`) | 13,89:1 | 3:1 | sí |
| borde del botón cerrar (registro) | `imprenta` | `pliego` (peor caso `reticula`) | 13,89:1 | 3:1 | sí |
| opción elegida (relleno de imprenta) (registro) | `imprenta` | `pliego` (peor caso `reticula`) | 13,89:1 | 3:1 | sí |
| categoría elegida (relleno de imprenta) (registro) | `imprenta` | `pliego` (peor caso `reticula`) | 13,89:1 | 3:1 | sí |
| borde del botón de mes (historial) | `imprenta` | `pliego` (peor caso `reticula`) | 13,89:1 | 3:1 | sí |
| icono de categoría (categorias) | `imprenta` | `pliego` (peor caso `reticula`) | 13,89:1 | 3:1 | sí |
| pista del tope (borde) (categorias) | `imprenta` | `pliego` (peor caso `reticula`) | 13,89:1 | 3:1 | sí |
| barra de lo gastado (categorias) | `imprenta` | `pliego` (peor caso `reticula`) | 13,89:1 | 3:1 | sí |
| marca del tope (categorias) | `imprenta` | `pliego` (peor caso `reticula`) | 13,89:1 | 3:1 | sí |
| barra de categoría (resumen) | `imprenta` | `pliego` (peor caso `reticula`) | 13,89:1 | 3:1 | sí |
| borde del bloque de acción (inicio) | `imprenta` | `pliego` | 16,79:1 | 3:1 | sí |
| anillo de foco, 38 elementos (3 px, separación 2 px) | `imprenta` | `pliego` | 13,89:1 | 3:1 | sí |
| anillo de foco, 5 elementos (3 px, separación -7 px) | `pliego` | `imprenta` | 16,79:1 | 3:1 | sí |
| anillo de foco, 15 elementos (3 px, separación -7 px) | `menuda` | `pliego` | 9,02:1 | 3:1 | sí |
| anillo de foco, 1 elementos (3 px, separación -3 px) | `imprenta` | `pliego` | 13,89:1 | 3:1 | sí |

</details>
<!-- /generado:contrastes:final -->

Notas de lectura:

- Los dos pares más justos de texto en claro son el minio del puesto 4 (texto grande, 4,98:1) y el
  verde de los ingresos (texto normal, 5,26:1), ambos contra la línea de la retícula, que es el peor
  caso.
- El bloque amarillo contra el pliego claro da 1,30:1 (✅ calculado con `wcag.mjs`); por eso lleva
  siempre su borde de imprenta de 2 dp, que es lo que se mide como límite del control (16,97:1).
- El botón "mes siguiente" del Historial está deshabilitado y su borde va en menuda; WCAG 1.4.11 no
  exige contraste a los controles inactivos, y aun así menuda da 7,87:1 sobre el pliego.

### Verificaciones de la dirección final

Capturas de cada pantalla con el texto al 130 % (360 dp, claro, alto completo):
[Inicio](capturas/final/inicio-360-texto-130-claro.png) ·
[Inicio sin movimientos](capturas/final/inicio-vacio-360-texto-130-claro.png) ·
[Registro](capturas/final/registro-360-texto-130-claro.png) ·
[Historial](capturas/final/historial-360-texto-130-claro.png) ·
[Categorías](capturas/final/categorias-360-texto-130-claro.png) ·
[Resumen](capturas/final/resumen-360-texto-130-claro.png).

<!-- generado:verificacion:final -->
_Generado por `herramientas/capturas.mjs` con Playwright y Chromium 156.0.8078.4. Texto al 130 %: `html { font-size: 130% }`, que escala todo lo que está en rem (el texto) y deja en dp el espaciado, como hace Android con sp y dp. "Tapados" cuenta los textos, iconos y gráficos cuya caja visible se cruza con la acción principal, la barra de navegación o el muelle inferior (o con cualquier elemento `fixed` o `sticky`), en reposo y después de llevar al final cada contenedor que se desplaza; "Elementos revisados" dice cuántos tenían caja visible en cada momento. "Mayúsculas < 14 sp" cuenta textos de menos de 14 sp en mayúsculas sostenidas. Detalle por elemento en `herramientas/resultados/verificacion-final.json`._

| Pantalla | Ancho | Texto | Desborde horizontal | Fuera de la vista | Texto recortado | Acción principal sin desplazar | Se desplaza | Elementos revisados | Tapados en reposo | Tapados al final | Mayúsculas < 14 sp | Interactivos | Objetivos < 48 dp | Fuentes cargadas |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Inicio | 360 | 100 % | no | 0 | 0 | sí | sí | 46 / 61 | 0 | 0 | 0 | 7 | 0 | Newsreader 2/2, JetBrains Mono 1/1 |
| Inicio sin movimientos | 360 | 100 % | no | 0 | 0 | sí | no | 22 / 22 | 0 | 0 | 0 | 5 | 0 | Newsreader 2/2 |
| Registro | 360 | 100 % | no | 0 | 0 | sí | no | 30 / 30 | 0 | 0 | 0 | 22 | 0 | Newsreader 2/2 |
| Historial | 360 | 100 % | no | 0 | 0 | sí | sí | 40 / 33 | 0 | 0 | 0 | 8 | 0 | Newsreader 2/2 |
| Categorías | 360 | 100 % | no | 0 | 0 | sí | sí | 43 / 42 | 0 | 0 | 0 | 11 | 0 | Newsreader 2/2 |
| Resumen | 360 | 100 % | no | 0 | 0 | sí | sí | 41 / 43 | 0 | 0 | 0 | 5 | 0 | Newsreader 2/2 |
| Inicio | 360 | 130 % | no | 0 | 0 | sí | sí | 19 / 41 | 0 | 0 | 0 | 7 | 0 | Newsreader 2/2, JetBrains Mono 1/1 |
| Inicio sin movimientos | 360 | 130 % | no | 0 | 0 | sí | sí | 17 / 18 | 0 | 0 | 0 | 5 | 0 | Newsreader 2/2 |
| Registro | 360 | 130 % | no | 0 | 0 | sí | sí | 30 / 27 | 0 | 0 | 0 | 22 | 0 | Newsreader 2/2 |
| Historial | 360 | 130 % | no | 0 | 0 | sí | sí | 31 / 31 | 0 | 0 | 0 | 8 | 0 | Newsreader 2/2 |
| Categorías | 360 | 130 % | no | 0 | 0 | sí | sí | 31 / 31 | 0 | 0 | 0 | 11 | 0 | Newsreader 2/2 |
| Resumen | 360 | 130 % | no | 0 | 0 | sí | sí | 34 / 42 | 0 | 0 | 0 | 5 | 0 | Newsreader 2/2 |
| Inicio | 412 | 100 % | no | 0 | 0 | sí | sí | 53 / 65 | 0 | 0 | 0 | 7 | 0 | Newsreader 2/2, JetBrains Mono 1/1 |
| Inicio sin movimientos | 412 | 100 % | no | 0 | 0 | sí | no | 22 / 22 | 0 | 0 | 0 | 5 | 0 | Newsreader 2/2 |
| Registro | 412 | 100 % | no | 0 | 0 | sí | no | 30 / 30 | 0 | 0 | 0 | 22 | 0 | Newsreader 2/2 |
| Historial | 412 | 100 % | no | 0 | 0 | sí | sí | 47 / 42 | 0 | 0 | 0 | 8 | 0 | Newsreader 2/2 |
| Categorías | 412 | 100 % | no | 0 | 0 | sí | no | 44 / 44 | 0 | 0 | 0 | 11 | 0 | Newsreader 2/2 |
| Resumen | 412 | 100 % | no | 0 | 0 | sí | sí | 49 / 49 | 0 | 0 | 0 | 5 | 0 | Newsreader 2/2 |
| Inicio | 412 | 130 % | no | 0 | 0 | sí | sí | 31 / 51 | 0 | 0 | 0 | 7 | 0 | Newsreader 2/2, JetBrains Mono 1/1 |
| Inicio sin movimientos | 412 | 130 % | no | 0 | 0 | sí | sí | 21 / 20 | 0 | 0 | 0 | 5 | 0 | Newsreader 2/2 |
| Registro | 412 | 130 % | no | 0 | 0 | sí | no | 30 / 30 | 0 | 0 | 0 | 22 | 0 | Newsreader 2/2 |
| Historial | 412 | 130 % | no | 0 | 0 | sí | sí | 39 / 37 | 0 | 0 | 0 | 8 | 0 | Newsreader 2/2 |
| Categorías | 412 | 130 % | no | 0 | 0 | sí | sí | 43 / 42 | 0 | 0 | 0 | 11 | 0 | Newsreader 2/2 |
| Resumen | 412 | 130 % | no | 0 | 0 | sí | sí | 41 / 44 | 0 | 0 | 0 | 5 | 0 | Newsreader 2/2 |

**Movimiento.** Duraciones efectivas leídas de las variables CSS en Chromium, con `prefers-reduced-motion` emulado en `no-preference` y en `reduce`, comparadas con los valores del token.

| Dirección | Modo | Duraciones iguales al token | Animación del cursor | Valores leídos |
|---|---|---|---|---|
| final | no-preference | sí | parpadeo | golpe 80ms, corte 160ms, entrada 220ms, cursor 1000ms |
| final | reduce | sí | none | golpe 0ms, corte 0ms, entrada 0ms, cursor 0ms |
<!-- /generado:verificacion:final -->

Lo que la tabla no mide y se revisó mirando las capturas: choques entre un texto y un filete. En la
primera corrida, en Resumen, la frase "Gastaste el 67 %..." quedaba tachada por el filete inferior de
los totales (un margen negativo); ninguna comprobación automática lo detectó y se corrigió al ver la
captura.

### Registro de decisión

```yaml
decision: diseno/direccion-visual
valor: >-
  final: retícula, paleta amarilla y negra, ranking de categorías y sello en JetBrains Mono de Cartel,
  con Newsreader (la tipografía de Libreta) en toda la interfaz; tokens en tokens/final.json y mockups
  de seis pantallas en mockups/final/.
detonante: >-
  Elección del dueño el 28-oct-2026: "Cartel, con la tipografía de Libreta".
alternativas:
  - opcion: Libreta
    por_que_se_descarto: >-
      No se eligió como dirección completa; de ella se toma solo la tipografía (Newsreader y la itálica
      como rótulo). Su paleta crema, la columna de margen y su tensión (el saldo que cruza el margen)
      quedan fuera: la mezcla admite un solo elemento de tensión y conserva el de Cartel. En su
      autoevaluación la forma quedó en "parcial" (iconos sin dibujo propio).
  - opcion: Sereno
    por_que_se_descarto: >-
      No se eligió. En su autoevaluación quedaron en "parcial" la luz, la forma y la composición, por
      coincidir con valores por defecto de Material 3 (elevación tonal, radio de 28 dp y botón flotante
      extendido abajo a la derecha).
  - opcion: Cartel puro
    por_que_se_descarto: >-
      El dueño pidió cambiarle la tipografía. Además, medido en esta carpeta: su par de texto normal más
      justo era 4,59:1 en claro (verde de ingreso contra la retícula); 16 textos de Inicio y 2 de
      Registro iban por debajo de 14 sp en mayúsculas sostenidas; y su acción principal flotante tapaba
      en reposo entre 9 y 15 elementos de Inicio según ancho y tamaño de letra (defecto común a las
      tres direcciones).
evidencia:
  - "capturas/final/lamina.png: las seis pantallas a 412 dp, claro arriba y oscuro abajo"
  - "herramientas/resultados/contrastes-final.json (node contrastes.mjs final): 0 fallas; texto normal mínimo 5,26:1 en claro y 7,46:1 en oscuro; gráficos mínimo 4,98:1 y 6,74:1; 59 elementos enfocables con anillo de 7,87:1 o más"
  - "herramientas/resultados/verificacion-final.json (node capturas.mjs final): en 24 combinaciones (6 pantallas, 360 y 412 dp, texto al 100 y al 130 %) 0 contenidos tapados en reposo y al final, 0 textos de menos de 14 sp en mayúsculas, 0 objetivos de menos de 48 dp, 0 desbordes y 0 recortes"
  - "node capturas.mjs libreta sereno cartel --sin-capturas --estricto: la comprobación de contenido tapado detecta el defecto en el Inicio de las tres direcciones de exploración y sale con código 1"
  - "fontTools 4.68.0 sobre la Newsreader empaquetada: GSUB con liga, pnum, rvrn y tnum, sin smcp ni c2sc"
invariante: >-
  En claro y en oscuro, medido desde el DOM: texto normal de al menos 4,7:1 y texto grande, gráficos y
  anillo de foco de al menos 3:1. Ningún texto, icono o gráfico se cruza con la acción principal, la
  barra de navegación o el muelle, en reposo ni al desplazar hasta el final. Ningún texto de menos de
  14 sp en mayúsculas sostenidas. Una sola monoespaciada, JetBrains Mono, y solo en el sello de
  guardado. Objetivos táctiles de al menos 48 x 48 dp. Superar un tope informa y nunca bloquea (I-04).
  contrastes.mjs y capturas.mjs fallan con código 1 si algo de esto deja de cumplirse.
condiciones:
  - "Si la tutora exige Ionic, los tokens pasan a variables CSS sin cambios: en los mockups ya son variables (--c-*, --rol-*, --forma-*, --e-*, --m-*, --curva-*) generadas desde tokens/final.json por construir.mjs."
  - "Si en un teléfono real el sello de 13 sp pasa desapercibido o cuesta leerlo, se sube a 14 sp; la tensión sigue siendo la monoespaciada, no el tamaño."
  - "Si las categorías dejan de ser seis fijas (duda 3 de intencion.md), el ranking y la barra apilada siguen siendo monocromos: no se generan colores por categoría; el tope sigue siendo el único color, con icono y texto."
  - "Si un cambio de contenido hace que algo quede bajo el muelle o baja un texto de 4,7:1, la tubería lo detiene: se corrige el contenido o el token, no la comprobación."
no_se_sabia:
  - "Por qué el dueño prefirió Newsreader a Archivo: el motivo no quedó registrado."
  - "Cómo se ve y se lee en un teléfono real (brillo, sol, densidad de pantalla): solo hay render de Chromium."
  - "Si Compose Multiplatform aplica el eje de tamaño óptico (opsz) de Newsreader igual en Android y en iOS."
  - "Cómo lo lee TalkBack: el HTML tiene roles y textos ocultos, pero no se probó con un lector de pantalla."
  - "El escalado de letra no lineal de Android 14 sobre las cifras con tope por ancho."
aprobado_por: Carlos
fecha: 2026-10-28
```

### Lo que no se verificó en la dirección final (obstáculos)

| | Qué | Por qué no | Cómo se averigua |
|---|---|---|---|
| ❓ | Cómo se ve en un teléfono real | Solo hay render de Chromium 156; 🟡 se asume 1 px CSS = 1 dp | `npm run servir` y abrir `http://<IP del equipo>:4173/mockups/final/inicio.html` en el teléfono de pruebas, o esperar al tema en Compose |
| ❓ | Lectura con TalkBack y VoiceOver | No se corrió un lector de pantalla | Probar con TalkBack cuando exista la pantalla en Compose |
| ❓ | Eje `opsz` de Newsreader en Compose Multiplatform | No hay código de la app en este paso | Al implementar `Typography`: `FontVariation.Setting("opsz", tamaño)` en Android e iOS, y comparar capturas |
| ❓ | Escalado de letra no lineal de Android 14 | La prueba al 130 % escala todo el texto por igual; las cifras gigantes tienen tope por ancho y no crecen | En el emulador, tamaño de fuente al máximo, con la app ya en Compose |
| 🟡 | Que el muelle se traslade igual a Compose | Se infiere de que `Scaffold` reparte `innerPadding` entre contenido y barras; no se programó | Al implementar: `Scaffold(bottomBar = { muelle })` y `Modifier.padding(innerPadding)` en la lista, con la misma comprobación sobre capturas |
| 🟡 | Choques entre texto y filetes | La comprobación automática cubre cruces con elementos fijos, no con bordes de otros bloques; se revisaron las capturas a ojo (así apareció y se corrigió el caso de Resumen) | Agregar a `capturas.mjs` una comprobación de cajas de línea contra bordes de otros elementos |
| ❓ | Sensación del movimiento | Las capturas son estáticas; se verificaron los tokens y su reducción | Grabar las transiciones cuando existan en Compose |
