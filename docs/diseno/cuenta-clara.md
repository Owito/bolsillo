# Rediseño "Cuenta clara": que Bolsillo se sienta como una app de finanzas personales

Historia: HU-009 (Azure DevOps #586). Pedido del 29-oct-2026: "me gustaria que se sienta como una
aplicacion de finanzas personales, ese UI no es lo mas visual". Tokens: [`tokens/cuenta-clara.json`](tokens/cuenta-clara.json).
Reemplaza a la dirección `final` (Cartel con Newsreader), que se conserva como registro en
[`direcciones.md`](direcciones.md).

Marcas: ✅ verificado · 🟡 inferido · ❓ no se sabe.

## 1. Por qué cambiar

La dirección `final` pasó contraste y verificaciones, pero se lee como la primera página de un
periódico: serif de titular, retícula a la vista, cero color por categoría, cero tarjetas, y un ranking
cuyo "gráfico" es un bloque con el número 1. Cumple, pero no se parece a ninguna app de plata.

| Fuente (O'Reilly Learning, leída el 29-oct-2026) | Qué dice, en paráfrasis | Qué cambia |
|---|---|---|
| Yablonski, *Laws of UX*, 2.ª ed., cap. 1 (Jakob) | la gente pasa casi todo su tiempo en otras apps y espera que la nueva funcione igual; conviene partir de las convenciones y desviarse solo con un argumento y prueba con usuarios | estructura de app financiera: tarjeta de saldo arriba, movimientos por día con icono de categoría, barra inferior, botón flotante |
| Yablonski, cap. 7 (estética-usabilidad) y cap. 8 (Von Restorff) | lo que se ve cuidado se percibe más fácil de usar; lo distinto se recuerda, pero un solo énfasis por pantalla y sin depender del color | la tarjeta del mes es el único bloque de color fuerte |
| Yablonski, cap. 2 (Fitts) y cap. 10 (Doherty) | objetivos táctiles de 48 dp o más con 8 dp de separación; respuesta en menos de 400 ms | teclas de 56 dp con 8 dp entre ellas; guardado inmediato con aviso y Deshacer |
| Tidwell y otros, *Designing Interfaces*, 3.ª ed., cap. 5 | una sola familia sans; base apagada con uno o dos acentos; el color nunca va solo | Manrope en toda la app; verde de acción y naranja de tope como únicos acentos; color de categoría siempre con icono y nombre |
| Tidwell, cap. 6 | lo útil en los primeros 100 px; registro con la mínima escritura; tarjetas para colecciones | saldo arriba; teclado propio y categoría por toque; topes en tarjetas |
| Tidwell, cap. 9 | ordenar por valor; etiquetas directas; el gráfico se lee sin tocarlo | barras ordenadas de mayor a menor con el valor escrito |
| Tidwell, cap. 11 | diseñar el sistema antes que las pantallas | tokens como fuente única, que alimentan los mockups y el tema de Compose |
| Knaflic, *Storytelling with Data*, caps. 2 a 5 | barra horizontal en vez de dona o torta; un acento y el resto en gris; sin leyenda; título que concluye; naranja o azul antes que rojo y verde | resumen con barras ordenadas, la mayor en su color y las demás en gris; títulos como "Mercado se lleva el 45 %" |
| Wendel, *Designing for Behavior Change*, 2.ª ed., caps. 2, 4, 9 y 10 | la conducta habitual necesita una señal, una reacción y poca fricción; nada que dependa de que la persona no se dé cuenta; castigar hace abandonar; los compromisos que la persona se pone funcionan mejor | registro siempre igual en tres toques; topes que pone la persona y avisan sin bloquear, con texto informativo; sin rachas ni puntos |

Fichas completas: repositorio del sistema agéntico, `fuentes/fichas/` (yablonski, tidwell, knaflic,
wendel). Notas de aplicación con 28 a 40 reglas cada una: `C:\Users\fgogu\apuntes\diseno-interfaz-movil\`
(fuera del repositorio).

## 2. Decisiones y lo descartado

| Decisión | Por qué | Descartado |
|---|---|---|
| Estructura de app financiera (Jakob) | se entiende sin aprenderla | mantener Cartel con más color: seguía rompiendo la convención en la estructura |
| Una sola sans (Manrope), cifras tabulares | Tidwell cap. 5; los montos se alinean por la unidad | Newsreader para las cifras (dos familias) e Inter (la sans de plantilla) |
| Verde de marca profundo en la tarjeta del mes y verde saturado de acción | color de la plata; se distingue del morado, el rojo y el amarillo de las billeteras más usadas | degradado violeta de plantilla; azul de banco genérico |
| Gasto en tinta, ingreso en verde con signo + | gastar no es un error; el color nunca va solo | gasto en rojo (culpa, y rojo y verde juntos fallan con daltonismo) |
| Tope superado en naranja con texto informativo | Knaflic cap. 4 y Wendel cap. 9 | rojo de alarma y "te pasaste" |
| Gasto por categoría en barras horizontales ordenadas, la mayor en su color y el resto en gris | Knaflic caps. 2 y 4, Tidwell cap. 9 | dona (la convención de muchas apps, pero el ojo compara mal los arcos) y todas las barras de color (seis acentos compiten) |
| El color de categoría vive en el icono (círculo con tinte) en todas las pantallas | identidad consistente (Tidwell cap. 9) sin convertir cada gráfico en arcoíris | colores de categoría solo en el resumen |
| Ingresos contra gastos como dos cifras grandes con una frase que concluye | Knaflic cap. 2: con dos números basta el texto | gráfico de dos barras o dona partida |
| Gasto día a día como línea acumulada con etiqueta solo al final | Knaflic caps. 2 y 4 | 30 barras finas; marcadores en cada punto |
| Estilo plano: tarjetas por color, una sola sombra (el botón flotante) | Tidwell cap. 5 | sombras en todas las tarjetas |
| Botón flotante "Registrar" sobre la barra inferior, en las cuatro secciones | I-05 cuenta los pasos desde Inicio; Fitts: zona del pulgar | botón de ancho completo encima de la barra (ocupaba una fila entera en cada pantalla) |
| Tocar la categoría guarda (D-06 se mantiene) | tres toques: abrir, monto, categoría | botón Guardar aparte (cuarto toque) |

## 3. Pantallas (contenido de los mockups)

Datos de ejemplo, ilustrativos: jueves 29 de octubre de 2026.

- Ingreso del mes: $ 3.200.000 (Otros, día 1).
- Gastos del mes por categoría: Mercado $ 642.300 (45,0 %), Servicios $ 298.000 (20,9 %), Transporte
  $ 186.400 (13,1 %), Ocio $ 164.900 (11,5 %), Salud $ 95.000 (6,6 %), Otros $ 41.200 (2,9 %); total
  $ 1.427.800 (porcentajes por restos mayores: suman 100,0 %).
- Saldo: $ 1.772.200. Gastaste el 45 % de lo que entró.
- Topes que puso la persona: Mercado $ 600.000 (lleva $ 642.300: $ 42.300 por encima), Transporte
  $ 250.000 (75 %), Ocio $ 200.000 (82 %). Servicios, Salud y Otros sin tope.
- Movimientos recientes: hoy 29, Mercado − $ 54.300 (13:15) y Transporte − $ 18.500 (9:48); ayer 28,
  Ocio − $ 32.000 (20:30) y Salud − $ 45.000 (11:05).

| Pantalla | Qué lleva |
|---|---|
| Inicio | Cabecera con el mes (‹ Octubre 2026 ›). Tarjeta del mes: "Saldo de octubre", la cifra, ingresos y gastos dentro de la tarjeta con flecha y signo, la cinta del avance del mes ("Día 29 de 31") y el candado con "Guardado solo en este teléfono". Bloque "En qué se te va" con las tres categorías mayores (icono, nombre, monto, barra corta) y enlace "Ver resumen". Bloque "Movimientos" agrupado por día (Hoy, Ayer) con enlace "Ver todo". Botón flotante "Registrar" y barra inferior (Inicio, Historial, Resumen, Categorías). |
| Inicio sin movimientos | Tarjeta del mes en $ 0 con "Noviembre empieza en limpio" (comienzo nuevo, Wendel cap. 10) y un estado vacío que señala el botón Registrar, sin ilustración decorativa. |
| Registro | Cierre (X) y "Nuevo gasto". Selector Gasto o Ingreso en píldora. Monto grande con cursor. "Hoy, 29 oct" como dato por defecto. Rejilla de seis categorías (icono en círculo de su color y nombre) con la indicación "Toca la categoría y queda guardado". Teclado propio 1 a 9, 000, 0 y borrar, teclas de 56 dp con 8 dp entre ellas. |
| Historial | Título y mes. Franja con entró y salió del mes. Filtro Todos, Gastos, Ingresos. Lista agrupada por día con el total del día. |
| Categorías | "Topes de octubre". Una tarjeta por categoría: icono, nombre, "Llevas $ X de $ Y" con barra; si pasó el tope, la barra en naranja con una marca en el tope y el texto "$ 42.300 por encima del tope" más "Ajustar tope"; si no tiene tope, "Sin tope · $ 298.000 este mes" y "Fijar tope". |
| Resumen | Título y mes. "Te quedan $ 1.772.200" con entró y salió como cifras grandes. "Mercado se lleva el 45 % de tus gastos" con las seis barras ordenadas, la mayor en su color y las demás en gris, cada una con monto y porcentaje escritos. "Gasto día a día" como línea acumulada, sin cuadrícula, con la etiqueta "Hoy $ 1.427.800" al final y marcas de los días 1, 8, 15, 22 y 29. |

## 4. Cómo se verifica

Las mismas herramientas de `herramientas/` que midieron `final`, con `cuenta-clara` como dirección
estricta (cualquier falla termina con código 1): contraste WCAG 2.1 de todo texto contra su fondo
efectivo (4,5:1) y de los elementos gráficos marcados (3:1), anillo de foco recorriendo con Tab, sin
desborde ni texto recortado al 100 % y al 130 %, objetivos táctiles de 48 dp o más, la acción
principal visible sin desplazar y ningún contenido tapado por el botón flotante ni por la barra.
Resultados: `herramientas/resultados/contrastes-cuenta-clara.json` y `verificacion-cuenta-clara.json`.

## 5. Resultados medidos

Medido el 29-oct-2026 con Node 22.23.2, Playwright 1.64.1 y Chromium 156.0.8078.4:

```sh
cd docs/diseno/herramientas
node construir.mjs cuenta-clara && node contrastes.mjs cuenta-clara && node capturas.mjs cuenta-clara
```

✅ Los tres terminan con código 0. Las cifras de esta sección se copiaron de
`herramientas/resultados/contrastes-cuenta-clara.json` y `herramientas/resultados/verificacion-cuenta-clara.json`;
las tablas completas van más abajo y las escriben las mismas herramientas.

**Lámina:** [`capturas/cuenta-clara/lamina.png`](capturas/cuenta-clara/lamina.png) (las seis pantallas a
412 dp, claro arriba y oscuro abajo) · mockups: [`inicio.html`](mockups/cuenta-clara/inicio.html),
[`inicio-vacio.html`](mockups/cuenta-clara/inicio-vacio.html), [`registro.html`](mockups/cuenta-clara/registro.html),
[`historial.html`](mockups/cuenta-clara/historial.html), [`categorias.html`](mockups/cuenta-clara/categorias.html),
[`resumen.html`](mockups/cuenta-clara/resumen.html).

![Cuenta clara: seis pantallas, claro arriba y oscuro abajo](capturas/cuenta-clara/lamina.png)

### Resumen de lo medido

| Tema | Texto normal, mínimo (exige 4,5:1) | Texto grande, mínimo (exige 3:1) | Gráficos y estados, mínimo (exige 3:1) | Anillo de foco | Fallas |
|---|---|---|---|---|---|
| claro | ✅ 4,86:1: `accion` sobre `fondo` (enlaces Ver resumen y Ver todo), de 17 pares | ✅ 10,20:1 | ✅ 4,19:1: cinta del avance del mes, de 16 gráficos marcados | ✅ 64 elementos con Tab, mínimo 14,04:1 | 0 |
| oscuro | ✅ 5,09:1: `sobre-marca-suave` sobre el panel translúcido de Ingresos y Gastos (compuesto `#2A644E`), de 17 pares | ✅ 8,60:1 | ✅ 3,92:1: cinta del avance del mes, de 16 gráficos marcados | ✅ 64 elementos con Tab, mínimo 12,37:1 | 0 |

Gráficos marcados con `data-contraste`: la barra destacada de Mercado (Inicio y Resumen), la línea del
gasto acumulado, las barras de los topes y la marca del tope, los iconos de categoría contra su tinte,
el icono del aviso de tope, la opción elegida del selector y del filtro, y la cinta del avance del mes.
Las barras en `barra-neutra` no se marcan: cada una lleva su monto y su porcentaje escritos, así que la
barra no es la única forma de leer el dato.

✅ Verificaciones en 24 combinaciones (6 pantallas x 360 y 412 dp x texto al 100 y al 130 %), en
`verificacion-cuenta-clara.json`:

| Comprobación | Resultado |
|---|---|
| Desborde horizontal, elementos fuera de la vista, texto recortado | 0, 0 y 0 |
| Objetivos táctiles de menos de 48 x 48 dp | 0 (entre 5 y 22 elementos interactivos por pantalla) |
| Acción principal visible sin desplazar (Registrar; en Registro, la rejilla de categorías) | 24 de 24 |
| Contenido tapado por Registrar, la barra o el muelle | 0 en reposo (617 cajas revisadas en total) y 0 al desplazar hasta el final (651) |
| Texto de menos de 14 sp en mayúsculas sostenidas | 0 |
| Texto sobre los arcos de la tarjeta del mes (comprobación nueva, `data-sin-texto-encima`) | 0 en las 8 combinaciones de Inicio e Inicio sin movimientos |
| Fuentes cargadas | Manrope 1/1 en todas |
| Movimiento: duraciones iguales al token, con y sin `prefers-reduced-motion` | sí en los dos modos; el cursor de Registro deja de parpadear con movimiento reducido |

**Capturas (31)**, en `capturas/cuenta-clara/`:

- 24 de pantalla: `<pantalla>-360x800-claro.png`, `-360x800-oscuro.png`, `-412x915-claro.png` y
  `-412x915-oscuro.png` para `inicio`, `inicio-vacio`, `registro`, `historial`, `categorias` y `resumen`.
- 6 con el texto al 130 % (360 dp, claro, alto completo):
  [Inicio](capturas/cuenta-clara/inicio-360-texto-130-claro.png) ·
  [Inicio sin movimientos](capturas/cuenta-clara/inicio-vacio-360-texto-130-claro.png) ·
  [Registro](capturas/cuenta-clara/registro-360-texto-130-claro.png) ·
  [Historial](capturas/cuenta-clara/historial-360-texto-130-claro.png) ·
  [Categorías](capturas/cuenta-clara/categorias-360-texto-130-claro.png) ·
  [Resumen](capturas/cuenta-clara/resumen-360-texto-130-claro.png).
- 1 lámina: [`lamina.png`](capturas/cuenta-clara/lamina.png).

**Colores ajustados:** ninguno. Ninguna medición falló, así que `tokens/cuenta-clara.json` quedó igual.

### Decisiones de los mockups que se apartan del brief o lo completan

| Qué | Por qué | Cómo se deshace |
|---|---|---|
| **Registrar no flota sobre la lista.** Tiene la forma y el lugar del botón flotante extendido (56 dp, radio 16, abajo a la derecha, sobre la barra, con la sombra `flotante`), pero el lienzo termina encima de él. | La sección 4 exige "ningún contenido tapado por el botón flotante" y la comprobación estricta lo mide también en reposo, no solo al final. Con un botón que flota sobre la lista, en reposo siempre hay filas debajo: es el defecto que `final` ya había medido y corregido ([`direcciones.md`](direcciones.md#el-defecto-de-la-acción-flotante-corregido)). Costo: 76 dp de lista visible menos (8 + 56 + 12). | Si se acepta que la lista pase por debajo y se revele al desplazar, hay que decidir antes si la comprobación de "tapados en reposo" deja de exigirse para el botón flotante; no se cambió la comprobación para hacerla pasar. |
| La barra de navegación tiene los cuatro destinos contiguos, sin 8 dp entre ellos. | Es la convención de la barra de Material 3. A 360 dp cada destino mide 90 dp de ancho y "Categorías" al 130 % mide 89 px: con separación no cabría. | Separar los destinos exige quitar etiquetas o achicar la letra de la barra. |
| El indicador del destino activo es la píldora en `superficie-alta`, más el icono y la etiqueta en `tinta` (los demás en `tinta-suave`). | Convención de Material 3 y rol del token ("selector"). | Si se quiere que la píldora sola cumpla 3:1, haría falta un token de contenedor más oscuro. |
| Dentro de la tarjeta del mes, Ingresos y Gastos van en paneles de blanco al 8 % con un círculo al 14 %, y la cinta del mes es una pista blanca al 18 %. | Separan los dos conceptos sin otro color. Son composiciones de `sobre-marca` sobre `marca`, no tokens nuevos; el contraste se midió sobre el color compuesto (5,09:1 de texto en oscuro, el par más bajo de ese tema). | Quitar los paneles deja los textos directamente sobre `marca` (6,29:1 en oscuro). |
| Registro con texto al 130 %: la rejilla pasa de 3 columnas (icono arriba) a 2 (icono al lado). | "Transporte" mide 102 px a 130 % y no cabe en un tercio del ancho a 360 dp. | No aplica: es la misma rejilla con otra disposición. |
| Contenido que el brief no enumera: los movimientos del 25 al 27 de octubre, el pie del Historial ("Del 1 al 24 de octubre: gastos por $ 1.010.400 y un ingreso de $ 3.200.000" y el botón para mostrarlos), el gasto diario de los días 1 a 24 que dibuja la línea, "Ajustar tope" también en Transporte y Ocio, y la frase "Gastaste el 45 % de lo que entró" en Resumen. | Hacía falta para que las pantallas sean coherentes entre sí. ✅ Con un script de Node: los días 25 a 29 suman $ 417.400 y los días 1 a 24 $ 1.010.400 (total $ 1.427.800); ninguna categoría mostrada en el Historial pasa su total del mes; el acumulado es $ 86.200 el día 1, $ 377.400 el 8, $ 645.200 el 15, $ 876.200 el 22 y $ 1.427.800 el 29; los porcentajes por restos mayores dan 45,0; 20,9; 13,1; 11,5; 6,6 y 2,9 (suman 100,0); el 29 de octubre de 2026 es jueves y el 1 de noviembre, domingo. Los datos de los días 1 a 24 son ilustrativos. | Cambiar los datos en los HTML; el gasto diario está en el `d` de los dos `path` de `resumen.html`. |
| Iconos propios de la dirección en `mockups/cuenta-clara/iconos.svg` (trazo redondeado), con cuatro más de los que pide el brief: calendario, check, aviso y la flecha que señala Registrar en el estado vacío. | Los comunes de `mockups/iconos.svg` siguen sirviendo a `final` y a la exploración sin cambiar ni un byte de sus HTML. | No aplica. |

### Lo que no se verificó (obstáculos)

| | Qué | Por qué no | Cómo se averigua |
|---|---|---|---|
| ❓ | Cómo se ve en un teléfono real (brillo, sol, densidad) | Solo hay render de Chromium 156; 🟡 se asume 1 px CSS = 1 dp | `npm run servir` y abrir `http://<IP del equipo>:4173/mockups/cuenta-clara/inicio.html` en el teléfono de pruebas |
| ❓ | Lectura con TalkBack y VoiceOver | No se corrió un lector de pantalla; el HTML tiene roles, `aria-label` en los controles de solo icono, textos ocultos ("Gasto de", "Total del día") y el texto equivalente de la línea | Probar con TalkBack cuando exista la pantalla en Compose |
| 🟡 | Separación de 8 dp entre objetivos táctiles | Está en el CSS (`gap: var(--e-2)` en teclado, categorías, filtros y selector), pero la tubería no la mide; la barra de navegación es la excepción anotada arriba | Agregar a `capturas.mjs` la distancia mínima entre cajas de elementos interactivos vecinos |
| 🟡 | Que el muelle con Registrar anclado se traslade igual a Compose | Se infiere de `Scaffold(bottomBar = …)` con `innerPadding`; no se programó | Al implementar, la misma comprobación sobre capturas del emulador |
| 🟡 | Choques entre texto y bordes de otros bloques | La comprobación automática cubre cruces con elementos fijos y con los arcos; lo demás se revisó mirando las capturas | Comprobación de cajas de línea contra bordes de otros elementos en `capturas.mjs` |
| ❓ | Sensación del movimiento (barras que crecen, cursor) | Las capturas son estáticas; se verificaron las duraciones y su reducción | Grabar las transiciones cuando existan en Compose |
| ❓ | Escalado de letra no lineal de Android 14 | La prueba al 130 % escala todo el texto por igual; el saldo y el monto tienen tope por ancho | En el emulador, con el tamaño de fuente al máximo |

### Contrastes WCAG 2.1 (calculados)

<!-- generado:contrastes:cuenta-clara -->
_Generado por `herramientas/contrastes.mjs` con Playwright y Chromium 156.0.8078.4. Fórmula de luminancia relativa y razón de contraste de WCAG 2.1 (umbral 0,03928), sin redondear hacia arriba: las razones se truncan a dos decimales. Los pares salen del DOM renderizado de las seis pantallas (Inicio, Inicio sin movimientos, Registro, Historial, Categorías y Resumen), no de una lista escrita a mano. Detalle completo en `herramientas/resultados/contrastes-cuenta-clara.json`._

**Resumen por dirección y tema** (el mínimo es el peor par encontrado; "texto grande" es 24 px o más, o 18,66 px o más en negrita).

| Dirección | Tema | Pares de texto | Mínimo texto normal (exige 4,5:1) | Mínimo texto grande (exige 3:1) | Mínimo gráficos y estados (exige 3:1) | Foco: elementos, mínimo (exige 3:1) | Resultado |
|---|---|---|---|---|---|---|---|
| Cuenta clara | claro | 17 | 4,86:1 | 10,20:1 | 4,19:1 | 64, 14,04:1 | cumple AA |
| Cuenta clara | oscuro | 17 | 5,09:1 | 8,60:1 | 3,92:1 | 64, 12,37:1 | cumple AA |

<details><summary><strong>Cuenta clara</strong>: todos los pares medidos</summary>

**Cuenta clara, tema claro: texto**

| Texto | Fondo | Peor caso con textura | Razón | Tamaño | Mínimo | Cumple | Ejemplo |
|---|---|---|---|---|---|---|---|
| `accion` | `fondo` | sin textura | 4,86:1 | normal | 4,5:1 | sí | Ver resumen / Ver todo |
| `superficie / sobre-marca / sobre-accion` | `accion` | sin textura | 5,34:1 | normal | 4,5:1 | sí | Registrar / Gasto |
| `accion` | `superficie / sobre-marca / sobre-accion` | sin textura | 5,34:1 | normal | 4,5:1 | sí | Ajustar tope / Fijar tope |
| `sobre-marca-suave` | `#225848 (fuera de los tokens)` | sin textura | 5,57:1 | normal | 4,5:1 | sí | Ingresos / Gastos |
| `tinta-suave` | `superficie-alta` | sin textura | 5,89:1 | normal | 4,5:1 | sí | Ingreso |
| `ingreso` | `superficie / sobre-marca / sobre-accion` | sin textura | 5,90:1 | normal | 4,5:1 | sí | + $ 3.200.000 |
| `tinta-suave` | `fondo` | sin textura | 6,42:1 | normal | 4,5:1 | sí | Hoy / Ayer |
| `sobre-marca-suave` | `marca` | sin textura | 6,97:1 | normal | 4,5:1 | sí | Saldo de octubre / Día 29 de 31 |
| `tinta-suave` | `superficie / sobre-marca / sobre-accion` | sin textura | 7,05:1 | normal | 4,5:1 | sí | 13:15 / 9:48 |
| `superficie / sobre-marca / sobre-accion` | `#225848 (fuera de los tokens)` | sin textura | 8,15:1 | normal | 4,5:1 | sí | + $ 3.200.000 / − $ 1.427.800 |
| `superficie / sobre-marca / sobre-accion` | `marca` | sin textura | 10,20:1 | grande | 3:1 | sí | $ 1.772.200 / $ 0 |
| `sobre-alerta-contenedor` | `alerta-contenedor` | sin textura | 10,35:1 | normal | 4,5:1 | sí | $ 42.300 por encima del tope |
| `tinta` | `superficie-alta` | sin textura | 14,04:1 | grande | 3:1 | sí | 1 / 2 |
| `tinta` | `fondo` | sin textura | 15,31:1 | normal | 4,5:1 | sí | 13:20 / En qué se te va |
| `tinta` | `fondo` | sin textura | 15,31:1 | grande | 3:1 | sí | Octubre 2026 / Noviembre 2026 |
| `tinta` | `superficie / sobre-marca / sobre-accion` | sin textura | 16,81:1 | normal | 4,5:1 | sí | Mercado / $ 642.300 |
| `tinta` | `superficie / sobre-marca / sobre-accion` | sin textura | 16,81:1 | grande | 3:1 | sí | $ 1.772.200 |

**Cuenta clara, tema claro: gráficos, estados y foco**

| Elemento | Color | Fondo adyacente | Razón | Mínimo | Cumple |
|---|---|---|---|---|---|
| cinta del avance del mes (inicio) | `sobre-marca-suave` | `#3A6B5C (fuera de los tokens)` | 4,19:1 | 3:1 | sí |
| opción elegida del selector (relleno de acción) (registro) | `accion` | `superficie-alta` | 4,46:1 | 3:1 | sí |
| barra de Mercado, por encima del tope (categorias) | `alerta` | `superficie-alta` | 4,49:1 | 3:1 | sí |
| icono del aviso de tope (categorias) | `alerta` | `alerta-contenedor` | 4,57:1 | 3:1 | sí |
| filtro elegido (relleno de acción) (historial) | `accion` | `fondo` | 4,86:1 | 3:1 | sí |
| barra de Ocio hacia su tope (categorias) | `cat-ocio` | `superficie-alta` | 4,93:1 | 3:1 | sí |
| icono de Ocio contra su tinte (inicio) | `cat-ocio` | `cat-ocio-fondo` | 5,00:1 | 3:1 | sí |
| icono de Transporte contra su tinte (inicio) | `cat-transporte` | `cat-transporte-fondo` | 5,24:1 | 3:1 | sí |
| icono de Mercado contra su tinte (inicio) | `cat-mercado` | `cat-mercado-fondo` | 5,24:1 | 3:1 | sí |
| icono de Salud contra su tinte (inicio) | `cat-salud` | `cat-salud-fondo` | 5,39:1 | 3:1 | sí |
| barra de Transporte hacia su tope (categorias) | `cat-transporte` | `superficie-alta` | 5,40:1 | 3:1 | sí |
| icono de Servicios contra su tinte (inicio) | `cat-servicios` | `cat-servicios-fondo` | 5,42:1 | 3:1 | sí |
| barra de Mercado, la mayor (inicio) | `cat-mercado` | `superficie / sobre-marca / sobre-accion` | 5,92:1 | 3:1 | sí |
| icono de Otros contra su tinte (registro) | `cat-otros` | `cat-otros-fondo` | 6,15:1 | 3:1 | sí |
| marca del tope de Mercado (categorias) | `tinta` | `superficie / sobre-marca / sobre-accion` | 16,81:1 | 3:1 | sí |
| línea del gasto acumulado (resumen) | `tinta` | `superficie / sobre-marca / sobre-accion` | 16,81:1 | 3:1 | sí |
| anillo de foco, 35 elementos (3 px, separación 2 px) | `tinta` | `fondo` | 15,31:1 | 3:1 | sí |
| anillo de foco, 20 elementos (3 px, separación -4 px) | `tinta` | `superficie / sobre-marca / sobre-accion` | 16,81:1 | 3:1 | sí |
| anillo de foco, 2 elementos (3 px, separación 2 px) | `tinta` | `superficie-alta` | 14,04:1 | 3:1 | sí |
| anillo de foco, 6 elementos (3 px, separación 2 px) | `tinta` | `superficie / sobre-marca / sobre-accion` | 16,81:1 | 3:1 | sí |
| anillo de foco, 1 elementos (3 px, separación -3 px) | `tinta` | `fondo` | 15,31:1 | 3:1 | sí |

**Cuenta clara, tema oscuro: texto**

| Texto | Fondo | Peor caso con textura | Razón | Tamaño | Mínimo | Cumple | Ejemplo |
|---|---|---|---|---|---|---|---|
| `sobre-marca-suave` | `#2A644E (fuera de los tokens)` | sin textura | 5,09:1 | normal | 4,5:1 | sí | Ingresos / Gastos |
| `sobre-marca-suave` | `marca` | sin textura | 6,29:1 | normal | 4,5:1 | sí | Saldo de octubre / Día 29 de 31 |
| `tinta-suave` | `superficie-alta` | sin textura | 6,91:1 | normal | 4,5:1 | sí | Ingreso |
| `sobre-marca` | `#2A644E (fuera de los tokens)` | sin textura | 6,97:1 | normal | 4,5:1 | sí | + $ 3.200.000 / − $ 1.427.800 |
| `sobre-accion` | `accion` | sin textura | 7,76:1 | normal | 4,5:1 | sí | Registrar / Gasto |
| `tinta-suave` | `superficie` | sin textura | 8,05:1 | normal | 4,5:1 | sí | 13:15 / 9:48 |
| `accion` | `superficie` | sin textura | 8,16:1 | normal | 4,5:1 | sí | Ajustar tope / Fijar tope |
| `sobre-marca` | `marca` | sin textura | 8,60:1 | grande | 3:1 | sí | $ 1.772.200 / $ 0 |
| `tinta-suave` | `fondo` | sin textura | 8,89:1 | normal | 4,5:1 | sí | Hoy / Ayer |
| `accion` | `fondo` | sin textura | 9,02:1 | normal | 4,5:1 | sí | Ver resumen / Ver todo |
| `ingreso` | `superficie` | sin textura | 9,15:1 | normal | 4,5:1 | sí | + $ 3.200.000 |
| `sobre-alerta-contenedor` | `alerta-contenedor` | sin textura | 11,24:1 | normal | 4,5:1 | sí | $ 42.300 por encima del tope |
| `tinta` | `superficie-alta` | sin textura | 12,37:1 | grande | 3:1 | sí | 1 / 2 |
| `tinta` | `superficie` | sin textura | 14,41:1 | normal | 4,5:1 | sí | Mercado / $ 642.300 |
| `tinta` | `superficie` | sin textura | 14,41:1 | grande | 3:1 | sí | $ 1.772.200 |
| `tinta` | `fondo` | sin textura | 15,93:1 | normal | 4,5:1 | sí | 13:20 / En qué se te va |
| `tinta` | `fondo` | sin textura | 15,93:1 | grande | 3:1 | sí | Octubre 2026 / Noviembre 2026 |

**Cuenta clara, tema oscuro: gráficos, estados y foco**

| Elemento | Color | Fondo adyacente | Razón | Mínimo | Cumple |
|---|---|---|---|---|---|
| cinta del avance del mes (inicio) | `sobre-marca-suave` | `#417462 (fuera de los tokens)` | 3,92:1 | 3:1 | sí |
| opción elegida del selector (relleno de acción) (registro) | `accion` | `superficie-alta` | 7,00:1 | 3:1 | sí |
| barra de Mercado, por encima del tope (categorias) | `alerta` | `superficie-alta` | 7,01:1 | 3:1 | sí |
| icono del aviso de tope (categorias) | `alerta` | `alerta-contenedor` | 7,12:1 | 3:1 | sí |
| barra de Transporte hacia su tope (categorias) | `cat-transporte` | `superficie-alta` | 7,25:1 | 3:1 | sí |
| icono de Salud contra su tinte (inicio) | `cat-salud` | `cat-salud-fondo` | 7,59:1 | 3:1 | sí |
| icono de Transporte contra su tinte (inicio) | `cat-transporte` | `cat-transporte-fondo` | 7,63:1 | 3:1 | sí |
| icono de Otros contra su tinte (registro) | `cat-otros` | `cat-otros-fondo` | 7,64:1 | 3:1 | sí |
| icono de Servicios contra su tinte (inicio) | `cat-servicios` | `cat-servicios-fondo` | 7,76:1 | 3:1 | sí |
| icono de Ocio contra su tinte (inicio) | `cat-ocio` | `cat-ocio-fondo` | 8,10:1 | 3:1 | sí |
| icono de Mercado contra su tinte (inicio) | `cat-mercado` | `cat-mercado-fondo` | 8,18:1 | 3:1 | sí |
| barra de Ocio hacia su tope (categorias) | `cat-ocio` | `superficie-alta` | 8,63:1 | 3:1 | sí |
| filtro elegido (relleno de acción) (historial) | `accion` | `fondo` | 9,02:1 | 3:1 | sí |
| barra de Mercado, la mayor (inicio) | `cat-mercado` | `superficie` | 10,23:1 | 3:1 | sí |
| marca del tope de Mercado (categorias) | `tinta` | `superficie` | 14,41:1 | 3:1 | sí |
| línea del gasto acumulado (resumen) | `tinta` | `superficie` | 14,41:1 | 3:1 | sí |
| anillo de foco, 35 elementos (3 px, separación 2 px) | `tinta` | `fondo` | 15,93:1 | 3:1 | sí |
| anillo de foco, 20 elementos (3 px, separación -4 px) | `tinta` | `superficie` | 14,41:1 | 3:1 | sí |
| anillo de foco, 2 elementos (3 px, separación 2 px) | `tinta` | `superficie-alta` | 12,37:1 | 3:1 | sí |
| anillo de foco, 6 elementos (3 px, separación 2 px) | `tinta` | `superficie` | 14,41:1 | 3:1 | sí |
| anillo de foco, 1 elementos (3 px, separación -3 px) | `tinta` | `fondo` | 15,93:1 | 3:1 | sí |

</details>
<!-- /generado:contrastes:cuenta-clara -->

### Verificaciones

<!-- generado:verificacion:cuenta-clara -->
_Generado por `herramientas/capturas.mjs` con Playwright y Chromium 156.0.8078.4. Texto al 130 %: `html { font-size: 130% }`, que escala todo lo que está en rem (el texto) y deja en dp el espaciado, como hace Android con sp y dp. "Tapados" cuenta los textos, iconos y gráficos cuya caja visible se cruza con la acción principal, la barra de navegación o el muelle inferior (o con cualquier elemento `fixed` o `sticky`), en reposo y después de llevar al final cada contenedor que se desplaza; "Elementos revisados" dice cuántos tenían caja visible en cada momento. "Mayúsculas < 14 sp" cuenta textos de menos de 14 sp en mayúsculas sostenidas. Detalle por elemento en `herramientas/resultados/verificacion-cuenta-clara.json`._

| Pantalla | Ancho | Texto | Desborde horizontal | Fuera de la vista | Texto recortado | Acción principal sin desplazar | Se desplaza | Elementos revisados | Tapados en reposo | Tapados al final | Mayúsculas < 14 sp | Interactivos | Objetivos < 48 dp | Fuentes cargadas |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Inicio | 360 | 100 % | no | 0 | 0 | sí | sí | 30 / 34 | 0 | 0 | 0 | 9 | 0 | Manrope 1/1 |
| Inicio sin movimientos | 360 | 100 % | no | 0 | 0 | sí | sí | 23 / 23 | 0 | 0 | 0 | 7 | 0 | Manrope 1/1 |
| Registro | 360 | 100 % | no | 0 | 0 | sí | no | 12 / 12 | 0 | 0 | 0 | 22 | 0 | Manrope 1/1 |
| Historial | 360 | 100 % | no | 0 | 0 | sí | sí | 33 / 31 | 0 | 0 | 0 | 9 | 0 | Manrope 1/1 |
| Categorías | 360 | 100 % | no | 0 | 0 | sí | sí | 22 / 19 | 0 | 0 | 0 | 11 | 0 | Manrope 1/1 |
| Resumen | 360 | 100 % | no | 0 | 0 | sí | sí | 33 / 38 | 0 | 0 | 0 | 5 | 0 | Manrope 1/1 |
| Inicio | 360 | 130 % | no | 0 | 0 | sí | sí | 25 / 32 | 0 | 0 | 0 | 9 | 0 | Manrope 1/1 |
| Inicio sin movimientos | 360 | 130 % | no | 0 | 0 | sí | sí | 21 / 16 | 0 | 0 | 0 | 7 | 0 | Manrope 1/1 |
| Registro | 360 | 130 % | no | 0 | 0 | sí | sí | 12 / 12 | 0 | 0 | 0 | 22 | 0 | Manrope 1/1 |
| Historial | 360 | 130 % | no | 0 | 0 | sí | sí | 28 / 29 | 0 | 0 | 0 | 9 | 0 | Manrope 1/1 |
| Categorías | 360 | 130 % | no | 0 | 0 | sí | sí | 17 / 18 | 0 | 0 | 0 | 11 | 0 | Manrope 1/1 |
| Resumen | 360 | 130 % | no | 0 | 0 | sí | sí | 22 / 32 | 0 | 0 | 0 | 5 | 0 | Manrope 1/1 |
| Inicio | 412 | 100 % | no | 0 | 0 | sí | sí | 37 / 39 | 0 | 0 | 0 | 9 | 0 | Manrope 1/1 |
| Inicio sin movimientos | 412 | 100 % | no | 0 | 0 | sí | no | 23 / 23 | 0 | 0 | 0 | 7 | 0 | Manrope 1/1 |
| Registro | 412 | 100 % | no | 0 | 0 | sí | no | 12 / 12 | 0 | 0 | 0 | 22 | 0 | Manrope 1/1 |
| Historial | 412 | 100 % | no | 0 | 0 | sí | sí | 39 / 39 | 0 | 0 | 0 | 9 | 0 | Manrope 1/1 |
| Categorías | 412 | 100 % | no | 0 | 0 | sí | sí | 26 / 25 | 0 | 0 | 0 | 11 | 0 | Manrope 1/1 |
| Resumen | 412 | 100 % | no | 0 | 0 | sí | sí | 43 / 43 | 0 | 0 | 0 | 5 | 0 | Manrope 1/1 |
| Inicio | 412 | 130 % | no | 0 | 0 | sí | sí | 32 / 39 | 0 | 0 | 0 | 9 | 0 | Manrope 1/1 |
| Inicio sin movimientos | 412 | 130 % | no | 0 | 0 | sí | sí | 23 / 23 | 0 | 0 | 0 | 7 | 0 | Manrope 1/1 |
| Registro | 412 | 130 % | no | 0 | 0 | sí | no | 12 / 12 | 0 | 0 | 0 | 22 | 0 | Manrope 1/1 |
| Historial | 412 | 130 % | no | 0 | 0 | sí | sí | 36 / 35 | 0 | 0 | 0 | 9 | 0 | Manrope 1/1 |
| Categorías | 412 | 130 % | no | 0 | 0 | sí | sí | 23 / 23 | 0 | 0 | 0 | 11 | 0 | Manrope 1/1 |
| Resumen | 412 | 130 % | no | 0 | 0 | sí | sí | 33 / 42 | 0 | 0 | 0 | 5 | 0 | Manrope 1/1 |

**Movimiento.** Duraciones efectivas leídas de las variables CSS en Chromium, con `prefers-reduced-motion` emulado en `no-preference` y en `reduce`, comparadas con los valores del token.

| Dirección | Modo | Duraciones iguales al token | Animación del cursor | Valores leídos |
|---|---|---|---|---|
| cuenta-clara | no-preference | sí | parpadeo | toque 100ms, corte 200ms, entrada 300ms, grafico 450ms |
| cuenta-clara | reduce | sí | none | toque 0ms, corte 0ms, entrada 0ms, grafico 0ms |
<!-- /generado:verificacion:cuenta-clara -->

## 6. Tokens (tablas generadas)

<!-- generado:tokens:cuenta-clara -->
_Generado desde [`tokens/cuenta-clara.json`](tokens/cuenta-clara.json) con `npm run construir`._

#### Color

| Token | Claro | Oscuro | Rol | Por qué |
|---|---|---|---|---|
| `fondo` | `#F2F5F3` | `#0D1311` | fondo de pantalla | Gris verdoso muy claro, ni blanco puro ni crema: deja que las tarjetas blancas se separen sin sombra (Tidwell cap. 5, estilo plano). En oscuro, casi negro con un tinte verde para que la marca no se vea pegada. |
| `superficie` | `#FFFFFF` | `#161E1B` | tarjetas, filas y hojas | La convención de las apps financieras: contenido en tarjetas sobre un fondo apenas más oscuro. En oscuro la superficie sube de tono en lugar de llevar sombra. |
| `superficie-alta` | `#E6ECE9` | `#212B27` | tecla en reposo, pista de las barras, chip neutro y selector | Un paso más que la superficie para que el teclado y las pistas se lean como controles sin necesitar borde. |
| `linea` | `#D5DDD9` | `#2C3833` | divisores entre filas y bordes de tarjeta en oscuro | Divisores tenues: la separación la hacen el aire y las tarjetas, no los filetes (lo contrario de Cartel). |
| `tinta` | `#13201A` | `#E7EEEA` | texto principal, gasto y foco | Casi negro con tinte verde: lee como negro y combina con la marca. |
| `tinta-suave` | `#4D5C55` | `#A7B6AF` | texto secundario: rótulos, horas, notas | Secundario con contraste holgado sobre fondo, superficie y superficie alta. |
| `barra-neutra` | `#BCC8C2` | `#4A5852` | barras de las categorías que no se destacan | Knaflic cap. 4: todo en gris salvo el dato del mensaje. Cada barra lleva su valor escrito al lado, así que la barra no es la única forma de leer el dato. |
| `marca` | `#0F4A38` | `#17563F` | fondo de la tarjeta del mes | Verde billete profundo: el color de la plata y de crecer, y se separa del morado, el rojo y el amarillo de las billeteras más usadas en Colombia. Es el único bloque de color fuerte (Von Restorff). |
| `sobre-marca` | `#FFFFFF` | `#FFFFFF` | saldo y textos fuertes sobre la tarjeta del mes | Blanco sobre verde profundo: contraste muy alto para la cifra que manda. |
| `sobre-marca-suave` | `#BFDCCF` | `#C6E3D6` | rótulos sobre la tarjeta del mes | Verde pálido para los rótulos de la tarjeta, por encima de 4,5:1 contra la marca. |
| `accion` | `#0D7A55` | `#4CC994` | acción principal: Registrar, Guardar, opción elegida | El acento saturado, reservado a la acción (Tidwell cap. 5). En oscuro se aclara y su texto pasa a tinta oscura. |
| `sobre-accion` | `#FFFFFF` | `#062619` | texto e icono sobre la acción | Blanco sobre el verde de acción en claro; verde casi negro sobre el verde claro en oscuro. |
| `ingreso` | `#0A7347` | `#5ED3A1` | montos de ingreso | Verde de texto, siempre con el signo + y la flecha que entra: el color nunca va solo (Tidwell cap. 5, Knaflic cap. 4). El gasto va en tinta, sin rojo: gastar no es un error. |
| `alerta` | `#B34A0B` | `#FF9B5E` | tope superado: barra, icono y monto excedido | Naranja y no rojo (Knaflic cap. 4: azul o naranja antes que rojo y verde): avisa sin culpa. Siempre con texto informativo y el monto ("Llevas $642.300 de $600.000"), nunca reproche (Wendel cap. 9: castigar hace abandonar). |
| `alerta-contenedor` | `#FCE9DC` | `#3A2214` | fondo del aviso de tope | Tinte suave del naranja para el aviso dentro de la tarjeta de la categoría. |
| `sobre-alerta-contenedor` | `#5C2504` | `#FFD9C2` | texto del aviso de tope | Texto oscuro del mismo tono sobre el tinte, con contraste alto. |
| `fallo` | `#B42318` | `#FF8A80` | error de validación | Rojo reservado a errores reales (por ejemplo, guardar en cero), separado del naranja del tope. |
| `cat-mercado` | `#8A5A00` | `#F2C25B` | icono y barra destacada de Mercado | Mostaza: canasta y mercado. Cada categoría tiene un tono distinto de la marca, del ingreso y de la alerta. |
| `cat-mercado-fondo` | `#FFF0CC` | `#3A2C0C` | fondo del icono de Mercado | Tinte del mismo tono: el icono se lee contra él por encima de 3:1. |
| `cat-transporte` | `#1F5BB8` | `#8EB8FF` | icono y barra destacada de Transporte | Azul. |
| `cat-transporte-fondo` | `#DDE8FC` | `#142540` | fondo del icono de Transporte | Tinte del azul. |
| `cat-servicios` | `#6A42BF` | `#C3A8FF` | icono y barra destacada de Servicios | Violeta. |
| `cat-servicios-fondo` | `#ECE4FC` | `#281C42` | fondo del icono de Servicios | Tinte del violeta. |
| `cat-salud` | `#B0224F` | `#FF94B3` | icono y barra destacada de Salud | Frambuesa: cálido sin ser el rojo del error. |
| `cat-salud-fondo` | `#FCE2EA` | `#3E1522` | fondo del icono de Salud | Tinte de la frambuesa. |
| `cat-ocio` | `#0B6E7F` | `#6FD6E6` | icono y barra destacada de Ocio | Turquesa. |
| `cat-ocio-fondo` | `#D6F1F5` | `#0F3238` | fondo del icono de Ocio | Tinte del turquesa. |
| `cat-otros` | `#4B5660` | `#B6C0C9` | icono y barra destacada de Otros | Gris pizarra: lo que no es de ninguna categoría no compite por atención. |
| `cat-otros-fondo` | `#E6E9EC` | `#262C31` | fondo del icono de Otros | Tinte del gris. |

#### Mapeo a roles de Material 3

`primary` es la acción (verde saturado) y `primaryContainer` la marca (la tarjeta del mes). `background` y `surface` son el fondo; las tarjetas usan `surfaceContainerLowest` (blanco en claro) y los controles `surfaceContainerHigh`. `tertiary` y sus contenedores son el naranja del tope. Los roles propios (ingreso, gasto, alerta de tope, barra neutra y los doce colores de categoría) van en un `CompositionLocal`; en CSS son variables `--rol-*` y `--c-cat-*`.

| Rol | Token | Claro | Oscuro |
|---|---|---|---|
| `primary` | `accion` | `#0D7A55` | `#4CC994` |
| `onPrimary` | `sobre-accion` | `#FFFFFF` | `#062619` |
| `primaryContainer` | `marca` | `#0F4A38` | `#17563F` |
| `onPrimaryContainer` | `sobre-marca` | `#FFFFFF` | `#FFFFFF` |
| `background` | `fondo` | `#F2F5F3` | `#0D1311` |
| `onBackground` | `tinta` | `#13201A` | `#E7EEEA` |
| `surface` | `fondo` | `#F2F5F3` | `#0D1311` |
| `onSurface` | `tinta` | `#13201A` | `#E7EEEA` |
| `onSurfaceVariant` | `tinta-suave` | `#4D5C55` | `#A7B6AF` |
| `surfaceContainerLowest` | `superficie` | `#FFFFFF` | `#161E1B` |
| `surfaceContainerHigh` | `superficie-alta` | `#E6ECE9` | `#212B27` |
| `outline` | `tinta-suave` | `#4D5C55` | `#A7B6AF` |
| `outlineVariant` | `linea` | `#D5DDD9` | `#2C3833` |
| `tertiary` | `alerta` | `#B34A0B` | `#FF9B5E` |
| `tertiaryContainer` | `alerta-contenedor` | `#FCE9DC` | `#3A2214` |
| `onTertiaryContainer` | `sobre-alerta-contenedor` | `#5C2504` | `#FFD9C2` |
| `error` | `fallo` | `#B42318` | `#FF8A80` |
| `onError` | `superficie` | `#FFFFFF` | `#161E1B` |
| propio `ingreso` | `ingreso` | `#0A7347` | `#5ED3A1` |
| propio `gasto` | `tinta` | `#13201A` | `#E7EEEA` |
| propio `alertaTope` | `alerta` | `#B34A0B` | `#FF9B5E` |
| propio `foco` | `tinta` | `#13201A` | `#E7EEEA` |
| propio `barraNeutra` | `barra-neutra` | `#BCC8C2` | `#4A5852` |
| propio `tarjetaMes` | `marca` | `#0F4A38` | `#17563F` |
| propio `sobreTarjetaMes` | `sobre-marca` | `#FFFFFF` | `#FFFFFF` |
| propio `sobreTarjetaMesSuave` | `sobre-marca-suave` | `#BFDCCF` | `#C6E3D6` |

#### Tipografía

| Familia | Archivo empaquetado | Ejes y rasgos | Licencia | Por qué |
|---|---|---|---|---|
| Manrope (Mikhail Sharanda) | `fuentes/manrope/manrope-latin-wght-normal.woff2` | variable: wght 200 a 800; cifras tabulares (tnum) | [SIL Open Font License 1.1](fuentes/manrope/OFL.txt) | Una sola familia sans para toda la interfaz (Tidwell cap. 5): la jerarquía la hacen el peso y el tamaño. Manrope tiene cifras abiertas y tabulares, que alinean los montos por la unidad en las listas, y un dibujo geométrico con personalidad que no es la Inter de plantilla. Ya estaba en el repositorio (dirección Sereno) con su OFL. |

| Rol | Familia y estilo | Peso | Tamaño | Interlínea | Rasgos | Uso y por qué |
|---|---|---|---|---|---|---|
| `saldo` | Manrope (tracking -0.02em) | 800 | 40 sp (tope 11,5 % del ancho) | 1,05 | tnum | Saldo del mes en la tarjeta del mes. La cifra que manda (Von Restorff), 40 sp, con tope por ancho para que un saldo de doce dígitos quepa en 360 dp. |
| `cifra-grande` | Manrope (tracking -0.02em) | 800 | 44 sp (tope 13 % del ancho) | 1,05 | tnum | Monto que se escribe en Registro. El dominante de la pantalla de registro (Tidwell cap. 5, una sola jerarquía). |
| `titular` | Manrope (tracking -0.01em) | 700 | 22 sp | 1,2 | ninguno | Título de pantalla y mes. 22 sp: título claro sin competir con el saldo. |
| `seccion` | Manrope | 700 | 17 sp | 1,3 | ninguno | Título de bloque: En qué se te va, Movimientos. 17 sp: separa bloques sin filetes. |
| `conclusion` | Manrope | 700 | 18 sp | 1,3 | ninguno | Título que concluye en los gráficos. Knaflic cap. 5: el título dice la conclusión ("Mercado se lleva el 42 %"), no solo el tema. |
| `cifra-media` | Manrope | 700 | 18 sp | 1,2 | tnum | Ingresos y gastos del mes. Segundo nivel de cifra dentro de la tarjeta y del resumen. |
| `tecla` | Manrope | 600 | 24 sp | 1 | tnum | Dígitos del teclado propio. Dígitos grandes en teclas grandes (Tidwell cap. 5, calculadora). |
| `cifra` | Manrope | 700 | 16 sp | 1,3 | tnum | Montos de listas, barras y porcentajes. Tabulares para alinear por la unidad (Tidwell cap. 5, números). |
| `cuerpo` | Manrope | 500 | 16 sp | 1,45 | ninguno | Descripciones, avisos y estado vacío. 16 sp en peso 500: legible con brillo alto. |
| `boton` | Manrope | 700 | 16 sp | 1,2 | ninguno | Botones y opciones del selector. Acción en negrita, sin mayúsculas sostenidas. |
| `opcion` | Manrope | 600 | 15 sp | 1,25 | ninguno | Nombre de la categoría en filas, chips y barras. 15 sp: el nombre siempre acompaña al color y al icono. |
| `etiqueta` | Manrope | 500 | 14 sp | 1,3 | ninguno | Rótulos: saldo de octubre, gasto y hora de un movimiento. 14 sp: el mínimo de texto de la app. |
| `nota` | Manrope | 500 | 14 sp | 1,35 | tnum | Texto de apoyo: estado del tope, total del día, avance del mes. Mismo tamaño que la etiqueta, con cifras tabulares. |
| `navegacion` | Manrope | 600 | 13 sp | 1,2 | ninguno | Etiquetas de la barra inferior. 13 sp bajo el icono, como la barra de navegación de Material 3 (12 sp), un punto más para la sans. |

**Escala tipográfica (la que resulta de los roles):** 13, 14, 15, 16, 17, 18, 22, 24, 40, 44 sp.

#### Radios y bordes

| Token | Valor | Por qué |
|---|---|---|
| `radio-tarjeta` | `20px` | Tarjetas redondeadas: la convención de las apps de finanzas y la señal de que un bloque es una unidad. |
| `radio-control` | `16px` | Teclas, botón flotante y campos: un paso menos que la tarjeta. |
| `radio-pildora` | `999px` | Chips de categoría, selector Gasto o Ingreso e indicador activo de la barra inferior. |
| `borde` | `1px` | Solo divisores y el borde de tarjetas en oscuro. |
| `foco-anillo` | `3px` | Anillo de foco de 3 dp en tinta, a 2 dp del control. |

#### Luz y sombra

Estilo plano (Tidwell cap. 5): las tarjetas se separan del fondo por color, sin sombra. La única sombra es la del botón flotante de registrar, porque flota sobre el contenido que se desplaza. En Compose: `shadowElevation` solo en ese botón.

| Token | Valor | Por qué |
|---|---|---|
| `flotante` | `0 6px 16px -4px rgba(15, 74, 56, 0.35)` | Sombra suave y teñida de verde bajo el botón flotante: dice que está por encima de la lista. |

#### Textura

Sin textura: el carácter lo pone la tarjeta del mes. Nada de patrones bajo el texto (Tidwell cap. 5).

#### Densidad y espaciado

Base de 4 dp. Entre objetivos táctiles hay al menos 8 dp (Fitts, Yablonski cap. 2). La lista reserva abajo el alto del botón flotante más 16 dp para que nada quede tapado. Pasos: 4, 8, 12, 16, 24, 32 dp.

| Token | Valor | Por qué |
|---|---|---|
| `margen` | `16px` | Margen lateral de la pantalla. |
| `fila` | `64px` | Alto de un movimiento: icono de 40 dp, dos líneas de texto y aire. |
| `chip` | `40px` | Círculo del icono de categoría en filas y barras. |
| `accion` | `56px` | Alto del botón flotante y del botón Guardar. |
| `barra` | `80px` | Alto de la barra de navegación inferior (Material 3). |
| `tecla` | `56px` | Alto mínimo de una tecla, por encima de 48 dp, con 8 dp entre teclas. Con espacio de sobra crece hasta 64 dp. |

#### Movimiento

Movimiento con propósito y corto, curvas estándar de Material 3. El toque responde al instante (Doherty, menos de 400 ms), las barras del resumen crecen una vez al entrar y el saldo cambia sin animación de conteo. Con reducción de movimiento todo cambia de estado al instante.

| Token | Valor | Con movimiento reducido | Por qué |
|---|---|---|---|
| `toque` | `100ms` | `0ms` | Respuesta del botón y de la tecla al presionar. |
| `corte` | `200ms` | `0ms` | Cambio de mes, de pestaña y de Gasto a Ingreso. |
| `entrada` | `300ms` | `0ms` | La hoja de registro sube; el aviso de guardado entra. |
| `grafico` | `450ms` | `0ms` | Las barras crecen desde cero una sola vez al abrir el resumen. |

| Token | Valor | Por qué |
|---|---|---|
| `estandar` | `cubic-bezier(0.2, 0, 0, 1)` | Curva estándar de Material 3. |
| `entrada` | `cubic-bezier(0.05, 0.7, 0.1, 1)` | Desaceleración enfática de Material 3 para lo que entra. |
| `salida` | `cubic-bezier(0.3, 0, 0.8, 0.15)` | Aceleración enfática de Material 3 para lo que sale. |
<!-- /generado:tokens:cuenta-clara -->
