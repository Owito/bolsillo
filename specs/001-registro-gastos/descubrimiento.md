# Bitácora de descubrimiento: registro de gastos

Paso 2 del ciclo (construir para descubrir). Aquí queda lo que se decidió, por qué y qué se descartó,
los supuestos que se cayeron y lo que empujó de vuelta. Es la procedencia que después pasa a
`research.md` cuando se extraiga la spec.

## 2026-10-28 · S0, esqueleto

### D-01 · Toolchain: vía A

```yaml
decision: toolchain/versiones
valor: Kotlin 2.3.21, AGP 8.13.2 (Gradle 8.14.3), Compose Multiplatform 1.11.1, lifecycle 2.10.0, Room 2.8.4, KSP 2.3.11
detonante: elección de Carlos el 28-oct-2026 ("Vía A, arranca con S0") sobre docs/PLAN-PASO2-construir.md §2
alternativas:
  - vía B, estable el 28-oct (Kotlin 2.4.21, AGP 9.4.1, CMP 1.12.2, lifecycle 2.11.0)   # diferida: AGP 9 choca con el plugin multiplataforma (gotcha pagado en owito-kmp)
evidencia: las mismas versiones compilan juntas en owito-kmp en esta máquina; versiones nuevas consultadas en Maven el 28-oct
invariante: llegar a las entregas del 10 y 24-nov sin pelear con el toolchain
condiciones: revisar después del Proyecto 2 (24-nov) o si una dependencia necesaria exige AGP 9
no_se_sabia: qué versión de la navegación de Compose Multiplatform es compatible con 1.11.1
aprobado_por: Carlos
fecha: 2026-10-28
```

### D-02 · Identificadores

- `applicationId` y paquetes bajo `com.owito.bolsillo` (dominio, datos, ui, android, escritorio). El
  prefijo es el del autor en GitHub; "Bolsillo" sigue siendo nombre de trabajo.

### D-03 · Sin permiso de internet desde el primer día

- El manifiesto no declara `INTERNET` (I-02). Descartado: declararlo "por si acaso" y quitarlo después;
  un permiso que nunca existió no se puede olvidar quitar.

### D-04 · La copia de seguridad del sistema queda sin decidir

- Se escribió `android:allowBackup="false"` y se quitó antes del primer commit: decidía en silencio la
  duda de intención 4 (¿la copia de seguridad del sistema choca con I-02?). Queda el valor por defecto
  de Android hasta que Carlos la resuelva.

### D-05 · Guía versionada en `AGENTS.md`

- La guía del repo y la de cada módulo van en `AGENTS.md` (Context Architecture). Ningún archivo
  versionado menciona herramientas de terceros que generen código.

## 2026-10-28 · S1 a S5, dominio, datos, tema, pantallas y emulador

### D-06 · Tocar la categoría guarda: gana la historia sobre el mockup

```yaml
decision: registro/interacciones
valor: con un monto válido, tocar una categoría guarda el movimiento, vuelve a Inicio y muestra una confirmación con "Deshacer"; sin monto válido, tocar una categoría no guarda nada y lo dice
detonante: HU-001 dice que un gasto queda guardado con abrir el registro, escribir el monto y elegir la categoría; el mockup final muestra además un botón Guardar como paso 3, que sumaría una cuarta interacción e incumpliría I-05
alternativas:
  - botón Guardar del mockup   # descartado: cuarta interacción desde Inicio
  - guardar al elegir la categoría y quedarse en Registro   # descartado: no se ve el balance que cambió
evidencia: RegistroEnTresPasosTest (ui/src/jvmTest) registra un gasto de 18.500 en Transporte con tres interacciones desde Inicio y comprueba que los gastos pasan de 2.145.300 a 2.163.800 y el saldo de 1.054.700 a 1.036.200
invariante: I-05, un gasto en máximo tres interacciones desde Inicio
condiciones: si el grupo o la tutora piden revisar antes de guardar, la salida es "Deshacer", no un paso más
aprobado_por: Carlos (decisión dada con el encargo de S1 a S5)
fecha: 2026-10-28
```

- La confirmación no se va sola: queda hasta la siguiente acción (navegar o registrar otro). Un
  aviso con "Deshacer" que desaparece por tiempo deja fuera a quien lee despacio (WCAG 2.2.1).

### D-07 · Un monto tiene a lo sumo doce dígitos

- `Dinero` acepta de 1 a 999.999.999.999 pesos y el teclado admite doce dígitos. Con ese tope,
  ninguna suma razonable de un mes desborda un `Long`. Descartado: `Long` sin tope (una suma de
  montos absurdos daría la vuelta a negativo sin aviso).

### D-08 · Los ingresos llevan categoría, pero solo los gastos se reparten

- Mientras la duda de intención 2 siga abierta, un ingreso se registra con una de las seis
  categorías (la misma pantalla sirve para los dos tipos). Los totales por categoría y sus
  porcentajes solo suman gastos: "en qué se te va" no tiene sentido para lo que entra.

### D-09 · Las categorías son un enum con slug estable, sin tabla

- Las seis del sistema viven en `Categoria` y la base guarda su slug (`mercado`, `transporte`,
  ...). La "siembra de categorías idempotente" del plan (§3, S2) no hace falta mientras sean fijas;
  si HU-005 permite crear categorías, entra una tabla con su migración. Renombrar un slug exige
  migración; cambiar el nombre visible, no.

### D-10 · Porcentajes en décimas por restos mayores

- Cada categoría recibe el piso de su cuota exacta en décimas y las que faltan para 1000 van a los
  restos mayores (a igual resto, al total mayor y luego al orden del sistema). Así el pie del
  resumen siempre dice 100,0 %. Descartado: redondear cada porcentaje por separado (puede sumar
  99,9 o 100,1). Los números del mockup (37,9; 22,7; 14,8; 11,0; 7,0; 6,6) salen iguales.

### D-11 · La zona no es un parámetro

- `Mes.de(instante)` no recibe zona: siempre es America/Bogota (I-06). Si fuera un parámetro,
  alguien acabaría pasándole la del teléfono.

### D-12 · El instante se guarda exacto, en dos columnas

- La tabla `movimiento` guarda `instante_segundos` y `instante_nanos`, y la consulta por intervalo
  compara los dos. Así lo que se lee es exactamente lo que se guardó (I-01), sin redondear al
  milisegundo. El reloj del sistema igual entrega milisegundos. Descartado: una sola columna en
  milisegundos (perdía precisión si un instante traía nanosegundos) o texto ISO (ordenar y filtrar
  por texto es frágil).

### D-13 · Entidad y DAO internos; la base es pública

- `MovimientoEntidad` y `MovimientoDao` son `internal`: fuera de `datos` solo salen tipos del
  dominio. `BaseDeBolsillo` sí es pública (las apps la abren y la cierran), por eso `room-runtime`
  va como `api`. `ui` no depende de `datos`, así que la interfaz nunca ve Room.
- `kotlinx-datetime` pasa a `api` en el dominio: `Mes` y `enBogota()` exponen sus tipos.

### D-14 · I-02 como tarea de Gradle sobre el manifiesto fusionado

- `verificarSinInternet<Variante>` lee el manifiesto final (el que sale de fusionar el propio con
  el de cada dependencia) y falla si declara `android.permission.INTERNET`. Va enganchada a
  `assemble<Variante>` y a `check`, así que el CI la corre con `assembleDebug` sin tocar el
  workflow. Se comprobó que falla: con el permiso agregado a mano al manifiesto, `assembleDebug`
  terminó en `BUILD FAILED` con el mensaje de I-02; el cambio no se versionó. Descartado: buscar el
  texto en el manifiesto propio (una librería puede traer el permiso por la fusión).

### D-15 · Fuentes: `.ttf` estáticos del historial de google/fonts

- Supuesto que se cayó: en la rama principal de google/fonts ya no hay estáticos de Newsreader ni de
  JetBrains Mono, solo las variables (`Newsreader[opsz,wght].ttf`). Los estáticos se quitaron en el
  commit `70b0fc8a` (16-ago-2021, "Remove static fonts for unhinted variable font families") y se
  bajaron de su padre, `10a708073179c32928eb894e53465fca8106772f`, con su `OFL.txt`.
- Van siete cortes de Newsreader: Regular, Italic, Medium, MediumItalic, SemiBold y Bold de 16 pt
  para la lectura, y SemiBold de 72 pt para el saldo y el monto que se escribe (el eje de tamaño
  óptico aproximado con dos cortes). De JetBrains Mono va el Medium, porque el sello pide peso 500.
  El peso 650 de los botones cae en el Bold con la regla de coincidencia de CSS que sigue Compose.
- Las licencias van en `ui/src/commonMain/composeResources/files/licencias/`, dentro del APK.
- SHA-256 de lo empaquetado: Newsreader16pt-Regular `0636887c...c75036`, Newsreader16pt-Italic
  `292646cb...a33181d`, Newsreader16pt-Medium `ee2f66ee...18b1aed`, Newsreader16pt-MediumItalic
  `a7e93b7f...2e2276`, Newsreader16pt-SemiBold `9e29bad1...4ba1c8f`, Newsreader16pt-Bold
  `9e3d4852...46aea7`, Newsreader72pt-SemiBold `5b751eeb...f746f1b`, JetBrainsMono-Medium
  `0a76fc33...2253324`.
- Descartado: las variables con `FontVariation` (no se comprobó que el escritorio aplique los ejes)
  y los `.woff2` del diseño (Compose en Android no los lee).

### D-16 · Iconos propios como `ImageVector`

- Los trazos de `docs/diseno/mockups/iconos.svg` pasan tal cual a `ImageVector` con el acabado de
  Cartel (trazo 2,2, remates cuadrados); los `rect` y `circle` se reescribieron como trazos
  equivalentes. Sin librerías de iconos, como en el diseño.

### D-17 · Contraste medido también contra la retícula

- La prueba de contraste mide cada texto contra el pliego y contra la retícula (las líneas pasan por
  detrás de todo texto), además de la tecla presionada, la acción principal y la opción elegida. El
  par más justo es minio sobre retícula en claro, 4,98:1; verde-alza sobre retícula da 5,26:1, igual
  que la medición de `contrastes.mjs` en el navegador.

### D-18 · Navegación propia con una pila

- Sin librería de navegación: `Navegacion` guarda una pila de `Pantalla` con Inicio siempre al fondo.
  Las secciones de la barra (Historial, Resumen, Categorías) no se apilan entre sí; Registro se abre
  encima de donde se esté. En Android, `BackHandler` solo se activa si la pila tiene a dónde volver:
  desde Registro vuelve, desde una sección va a Inicio y solo desde Inicio Android cierra la app.
  Descartado: la navegación de Compose Multiplatform (la versión compatible con 1.11.1 quedó sin
  averiguar en D-01 y cinco destinos no la justifican).

### D-19 · Escribir el monto es una sola interacción

- El monto se escribe con el teclado propio (dígitos, 000 y borrar; sin coma decimal) y también de
  una vez: la línea del monto acepta las acciones de accesibilidad `SetText` e `InsertTextAtCursor`
  y el teclado físico. La prueba I-05 escribe "18500" de una vez con esa acción; otra prueba hace lo
  mismo tecla por tecla. Supuesto que se cayó: `performTextReplacement` no basta con `SetText`,
  también exige `InsertTextAtCursor`.

### D-20 · Lecturas y escrituras síncronas en el hilo de la interfaz

- La interfaz llama al puerto síncrono directamente (Room hace el trabajo en su propio hilo y el
  `runBlocking` del repositorio espera). Con una base local de pocos cientos de filas no se notó
  demora en el emulador. Condición: si la medición de I-08 muestra que abrir la app tarda por la
  lectura, las consultas pasan a un despachador de fondo.

### D-21 · Los movimientos no tienen descripción

- El mockup muestra descripciones ("Mercado del barrio", "Pasaje de bus") que ni HU-001 ni el modelo
  piden. Cada fila muestra la categoría y debajo "Gasto · 10:22" o "Ingreso · 8:15". Ingreso y gasto
  se distinguen con signo e icono, no solo con color. Si el grupo quiere descripción, es un campo
  nuevo con su migración.

### D-22 · Sin topes en esta tajada

- Los topes (I-04, HU-006) son del Sprint 03: Inicio no muestra el aviso de tope y Categorías muestra
  el porcentaje de los gastos en vez del estado del tope.

### D-23 · Cursor fijo y confirmación sin temporizador

- El cursor de bloque del monto no parpadea (como con reducción de movimiento) y la confirmación con
  "Deshacer" no tiene temporizador: ninguna animación ni espera infinita en la interfaz, y nada
  desaparece antes de que alguien lo lea.

### D-24 · Las barras del sistema siguen al tema

- Defecto visto en el emulador: la actividad maneja el cambio de modo claro u oscuro sin recrearse
  (`configChanges` con `uiMode`) y `enableEdgeToEdge` calcula el color de los iconos de las barras
  solo al arrancar; al pasar a claro con la app abierta, el reloj quedaba blanco sobre el pliego.
  `ActividadPrincipal` ahora ajusta los iconos en cada cambio de tema. Comprobado de nuevo en el
  emulador: en claro salen oscuros y en oscuro salen claros. La ventana de arranque usa el pliego de
  cada modo (`values` y `values-night`) para que no destelle en blanco.

### S5 · Corrida en el emulador `Pixel_6_API_35` (28-oct, 9:46 a 9:52)

El APK de depuración de S4 en el emulador (Android 15, API 35, 1080 x 2400, densidad 420, modo del
sistema oscuro), con la app sin datos (`pm clear`). Los toques se hicieron con `adb shell input tap`
sobre los nodos encontrados por texto con `uiautomator dump`, y lo que se lee en pantalla se comparó
con los textos del mismo volcado.

| Paso | Qué se vio | Captura |
|---|---|---|
| Abrir sin datos | Octubre de 2026, saldo $ 0, "Octubre todavía no tiene movimientos", "Registrar el primero" | `capturas/01-inicio-vacio.png` |
| Ingreso | Se tecleó 3, 2, 000, 000 por error (32.000.000); "Deshacer" lo quitó y el saldo volvió a $ 0 con el estado vacío. Luego 3, 2, 000, 0, 0 en Otros: saldo 3.200.000 | |
| Gasto (HU-001) | Registrar, 1-8-5-0-0 con el teclado propio ("Monto: 18.500 pesos"), tocar Transporte | `capturas/02-registro.png` |
| Inicio después de guardar | "Te quedan $ 3.181.500", ingresos + $ 3.200.000, gastos − $ 18.500, sello "28.10.2026 09:48", Transporte 100,0 %, confirmación con "Deshacer" | `capturas/03-inicio.png` |
| Cerrar y reabrir (HU-008) | `am force-stop` (pid 4451, después ninguno), arranque en frío (pid 5300): los 36 textos de Inicio idénticos a los de antes, salvo la confirmación con "Deshacer", que vive en memoria | `capturas/04-inicio-tras-reabrir.png` |
| Secciones | Historial (28, miércoles, los dos movimientos), Categorías (Transporte 100,0 % de tus gastos, total $ 18.500), Resumen (total $ 18.500 · 100,0 %) | `capturas/05-historial.png`, `capturas/06-categorias.png`, `capturas/07-resumen.png` |
| Tema claro | Modo del sistema en claro con la app abierta (y vuelto a oscuro al terminar): mismo Inicio en pliego claro; aquí apareció el defecto de D-24, corregido y vuelto a capturar | `capturas/08-inicio-claro.png` |
| Versión nueva encima (HU-008) | `adb install -r` con la corrección de D-24: los textos de Inicio idénticos a los de antes de instalar | |
| Atrás del sistema | Desde Registro vuelve a Inicio y la actividad sigue al frente; desde Inicio queda el launcher | |

- Arranque (dato para I-08, no umbral): `am start -W` dio `TotalTime` de 1.611 ms tras `pm clear`,
  1.501 ms en frío tras `force-stop` y 5.371 ms en el primer arranque después de instalar. Ese tiempo
  llega hasta el primer cuadro dibujado, que ya trae el balance porque la lectura es síncrona (D-20).
  🟡 Es el emulador en un computador, no el teléfono de pruebas: el umbral de I-08 sigue sin fijar.
- ❓ No se probó en modo avión (escenario 3 de HU-008) ni reiniciando el teléfono. Con I-02 la app no
  puede usar la red, pero eso no reemplaza correrlo.
- La verificación de I-05 en el teléfono fue con el teclado propio (cinco toques para el monto); la
  cuenta de tres interacciones la sostiene `RegistroEnTresPasosTest`, que escribe el monto de una vez.

## Supuestos por confirmar

- ❓ Pesos enteros sin centavos (I-03) con el grupo.
- ❓ Las cinco dudas de `intencion.md`.

## 2026-10-28 · S6 y S7, iOS en CI y métrica de código común

### D-25 · iOS solo a mano y al integrar a main

- `.github/workflows/ios.yml` corre en macOS: pruebas del dominio en el simulador y compilación de datos y
  ui para iOS. Descartado: correrlo en cada PR, porque en un repo privado los minutos de macOS cuentan con
  multiplicador. ❓ Un workflow con `workflow_dispatch` solo se puede lanzar a mano cuando ya existe en la
  rama por defecto: la primera corrida real será al integrar a `main`.

### D-26 · I-07 se mide, no detiene el build

- `scripts/metrica-codigo-comun.sh` cuenta líneas no vacías de Kotlin de producción y escribe la proporción
  en el resumen del CI. Medido en local al cerrar S5 (commit `0b73c60`): 2.244 de 2.342 líneas en
  `commonMain` = 95,8 % (meta 85 %). Con el esqueleto de S0 era 44,8 %.

### Verificación al cerrar el paso 2 (corrida local con `--rerun-tasks`)

- 63 pruebas, 0 fallos: dominio 33, datos 7, ui 23. `verificarSinInternetDebug` pasa y `aapt2 dump
  permissions` no muestra `INTERNET`. `RegistroEnTresPasosTest` pasa (2 casos).

## 2026-10-29 · Rediseño y decisiones para terminar la app

### D-27 · Kotlin aprobado: el plan B en Ionic se descarta

- La tutora respondió el 28-oct-2026 a las 4:24 p. m. que no hay inconveniente en hacer el proyecto con
  Kotlin (Canvas, conversación 52897203; verificado por API el 29-oct). El documento de diseño explica
  por qué es multiplataforma con compilación nativa y no híbrida.

### D-28 · Dudas de intención 1, 3 y 5: decisión tomada, revisable

- **Editar y borrar (duda 1):** sí. Se edita monto, tipo y categoría; borrar no pide confirmación y
  ofrece Deshacer, igual que el registro (D-06, D-23). Fricción solo donde previene errores y mejor
  deshacer que confirmar (Yablonski, cap. 10; lo segundo es inferencia, el libro no lo dice).
- **Categorías (duda 3):** las seis fijas de D-09 en esta versión; crear categorías propias queda fuera
  del alcance de las entregas.
- **Moneda (duda 5):** solo pesos colombianos (COP), enteros (I-03).
- **Respaldo (duda 4):** sigue ❓ para el grupo, con D-04.
- Descartado: esperar la respuesta del grupo antes de seguir; las tres se pueden revertir sin tocar
  datos guardados.

### D-29 · Dirección visual "Cuenta clara" en lugar de `final`

- Pedido del 29-oct-2026 (HU-009, ADS #586): que la app se sienta como una app de finanzas personales.
  `final` pasaba contraste y verificaciones pero se leía como un periódico. Nueva intención I-09.
- Dirección, fuentes (Yablonski, Tidwell, Knaflic y Wendel en O'Reilly Learning) y lo descartado:
  `docs/diseno/cuenta-clara.md`; tokens `docs/diseno/tokens/cuenta-clara.json`.
- Mockups medidos (cifras como las publica `contrastes.mjs`, truncadas a dos decimales): texto normal
  mínimo 4,86:1 en claro y 5,09:1 en oscuro; gráficos 4,19:1 y 3,92:1;
  0 fallas en 24 combinaciones (`herramientas/resultados/*-cuenta-clara.json`).

## 2026-10-29 · S8, Cuenta clara en la app (HU-009, I-09)

### D-30 · Fuentes: Manrope estática de google/fonts, no derivada del woff2

```yaml
decision: tema/fuentes
valor: Manrope 4.501 en .ttf estáticos Medium, SemiBold, Bold y ExtraBold (500, 600, 700 y 800), de google/fonts en el commit 10a708073179c32928eb894e53465fca8106772f, con su OFL.txt
detonante: la orden pedía derivar los estáticos del woff2 del repo con fontTools y, si no estaba, bajarlos de google/fonts o del repo del autor
alternativas:
  - derivar de docs/diseno/fuentes/manrope/manrope-latin-wght-normal.woff2 con fontTools   # no se pudo: "import fontTools" y "import brotli" dan ModuleNotFoundError en el Python 3.14.5 de la máquina; no se instaló nada en el entorno
  - sharanda/manrope (repo del autor)   # la API de GitHub responde 404; según upstream_info.md de google/fonts, el desarrollo siguió en aaronbell/manrope
  - la variable Manrope[wght].ttf con FontVariation   # mismo motivo que D-15: no se comprobó que el escritorio aplique los ejes
evidencia: blobs de git iguales a los que lista la API para ofl/manrope/static en 10a70807; un script propio (lee cmap y GSUB sin fontTools) confirmó usWeightClass 500/600/700/800, el rasgo tnum y los glifos de la app (tildes, ñ, ¿, ¡, ·, U+2212 y U+00A0)
invariante: I-09 (una sola familia, cifras tabulares) sin depender del navegador
condiciones: si se necesita el peso 400 o cursiva, sale del mismo commit
fecha: 2026-10-29
```

- Igual que con Newsreader (D-15), la rama principal de google/fonts solo tiene la variable: los estáticos
  se quitaron en `70b0fc8a` y se bajaron de su padre.
- SHA-256 de lo empaquetado: Manrope-Medium `ce723a0caf038ff3d485977393089708e0a355bf6b7bc57250df0cc88088d3ae`,
  Manrope-SemiBold `590a24ea5ab38be6ac9e1e97077c759d9f30e3e0413d0ac63d70f3226077353a`, Manrope-Bold
  `30b8080a7e723b37fac3a0f15fb61148b6dacd904aeac9ce85c4913f349ec4c1`, Manrope-ExtraBold
  `82bf5a0a29936bff5e538b0c288ce2511e89661676d350b60e24ef1db87c90c3`, OFL-Manrope.txt
  `538144f4fe6c0271ebd9fe895ccddd4ce52b838f7ad288b0366590a1bb22940d`.
- Salen del APK los siete cortes de Newsreader, JetBrains Mono Medium y sus dos licencias.

### D-31 · El tema es `cuenta-clara.json`, y una prueba lo sostiene

- `ColoresDeBolsillo` tiene un campo por token (29, con los doce de categoría), el esquema de Material 3
  sigue el bloque `material3` (18 roles) y los roles propios el bloque `propios` (8). `TokensTest` lee el
  JSON y compara colores, roles, los 14 roles tipográficos (peso, tamaño, interlínea, espaciado y `tnum`),
  los topes por ancho del saldo (11,5 %) y del monto (13 %), las medidas nombradas, los pasos de
  espaciado y las cuatro duraciones. Reemplaza a la comparación con `final.json`.
- Los paneles de Ingresos y Gastos (blanco al 8 %), su burbuja (14 %) y la pista de la cinta (18 %) no
  son tokens: se componen en el tema igual que en el mockup. La prueba comprueba que el panel da
  `#225848` en claro y `#2A644E` en oscuro, como lo midió el diseño.
- Sin retícula ni sombra dura. La única sombra es la de Registrar: elevación de 6 dp teñida con la marca
  al 35 %. 🟡 Compose no tiene desplazamiento ni dispersión negativa como el `box-shadow` del token; es una
  aproximación que se vio parecida en el emulador, no medida.
- Movimiento: presión de Registrar, teclas y categorías con `toque` (100 ms); selector, filtro e indicador
  de la barra con `corte` (200 ms). ✅ Compose ui-android 1.11.2 lee la escala de animación del sistema
  (clases `WindowRecomposer_androidKt.getAnimationScaleFlowFor` y `MotionDurationScaleImpl` en el `.aar`).
  ❓ No se probó en el emulador con "Quitar animaciones"; se averigua con
  `adb shell settings put global animator_duration_scale 0`.
- Descartado por ahora: que las barras del Resumen crezcan al abrir (token `grafico`): queda definido y sin
  uso, para que las capturas y las pruebas no dependan del momento.

### D-32 · Piezas por rol, una sola implementación

- En `componentes/`: `TarjetaDelMes`, `ChipDeCategoria`, `FilaDeMovimiento`, `MovimientosPorDia` con
  `CabeceraDeDia`, `BarraDeCategoria`, `FranjaDeFlujo`, `SelectorDeTipo`, `FiltroEnChips`,
  `TecladoNumerico`, `EstadoVacio`, `ConfirmacionDeRegistro`, `BotonRegistrar`, `BarraDeNavegacion`,
  `Tarjeta`, cabeceras y botones. Las variantes van por parámetro (chip de 40 o 32 dp, barra con o sin
  porcentaje), no por copia.
- Los iconos son los 22 símbolos de `mockups/cuenta-clara/iconos.svg` como `ImageVector` (trazo 1,9,
  remates redondos). `IconosTest` compara cada `path` con el SVG y cada `rect` o `circle` por su caja.
- Las consultas de contenedor del mockup (`@container` sobre el lienzo, en rem) se traducen con el ancho
  del lienzo que publica `MarcoDePantalla` en un `CompositionLocal`, medido en sp por el tamaño de letra del
  sistema: paneles lado a lado desde 21 rem, en filas desde 19 rem y apilados por debajo; franja Entró y
  Salió lado a lado desde 20 rem; categorías de Registro en tres columnas desde 20 rem y en dos con el icono
  al lado por debajo.
- Registrar tiene la forma del botón flotante extendido pero va anclado en el muelle, como decidió el
  mockup (`cuenta-clara.md`, sección 5): la lista termina encima. La confirmación con Deshacer va en el
  muelle sobre Registrar, como un aviso de Material, y sigue sin temporizador (D-23).
- Contraste calculado desde el tema (`ContrasteTest`): 17 pares de texto (4,5:1) y 22 elementos gráficos
  (3:1) por tema, incluidos los seis iconos contra su tinte, las seis barras destacadas sobre la
  superficie, la opción elegida, la cinta del mes y el anillo de foco. Mínimos: texto 4,87:1 en claro
  (acción sobre fondo) y 5,14:1 en oscuro (sobre-marca-suave sobre el panel); gráficos 4,18:1 y 3,94:1 (la
  cinta). Los mockups midieron 4,86, 5,09, 4,19 y 3,92: la prueba redondea a dos decimales y la
  herramienta trunca; el panel compuesto puede diferir en una unidad por canal.
- I-09, nunca solo color: `CategoriaEnLaFilaTest` dibuja una fila por categoría en claro y en oscuro y
  comprueba el nombre, el tinte del círculo y que el icono tenga píxeles del color de su categoría.

### D-33 · Lo que se apartó de los mockups en las pantallas, y por qué

- Inicio: el mes va sin flechas, porque cambiar de mes desde Inicio es de HU-004. Muestra los cinco
  movimientos más recientes agrupados por día ("Hoy", "Ayer", "Martes 27") y las tres categorías mayores.
- La fila dice "Gasto · 9:48" y no solo la hora (D-21): la palabra acompaña al signo y al color.
- El sello "guardado en este teléfono · fecha" de `final` se reemplaza por el candado con "Guardado solo
  en este teléfono" de la tarjeta; se quitaron `ultimoGuardado` y `Formato.sello`, que quedaban sin uso.
- Historial: se conservan las flechas de mes que ya existían (no se quita una función), en una fila bajo
  el título; el mockup no las trae y el selector definitivo es de HU-004. El filtro Todos, Gastos o
  Ingresos entró porque era trivial: un estado local sobre la lista que ya había. El total del día es el
  neto (lo que entró menos lo que salió) con su signo; 🟡 en un día con ingreso y gastos el neto puede
  leerse como "lo que gasté hoy": queda revisable con el grupo. No hay "Mostrar del 1 al 24": se ve el mes
  completo.
- Categorías: sin topes (HU-006), cada tarjeta dice "Sin tope · $ X este mes" y no hay botón; el rótulo
  es el mes ("Octubre 2026") y no "Topes de octubre".
- Resumen: "Te quedan" (o "Saldo del mes" si es negativo), la frase "Gastaste el N % de lo que entró." y
  el título que concluye con el porcentaje redondeado a entero (37,9 da 38). Las barras se miden contra la
  mayor y solo van las categorías con gastos. Sin "Gasto día a día" (HU-007).
- Registro: las categorías y el teclado van fijos en el muelle; el monto y la fecha se centran en lo que
  sobra. Sin monto válido, el aviso (icono y texto en `fallo`) reemplaza la indicación encima de las
  categorías, donde siempre está a la vista. La fecha ("Hoy, 29 oct") se muestra como dato, sin forma de
  botón: cambiarla no existe y un control que no hace nada promete de más. Teclas de 64 dp si la pantalla
  mide 860 dp de alto o más, como el mockup.
- La ventana de arranque de Android usa el `fondo` de Cuenta clara en claro y en oscuro.

### D-34 · Lo que queda para órdenes posteriores

- HU-004: cambiar de mes desde Inicio y el selector de mes definitivo del Historial.
- HU-006: topes (tarjeta con barra hacia el tope, naranja de alerta, "Fijar tope" y "Ajustar tope").
- HU-007: el gasto día a día y el crecer de las barras con el token `grafico`.
- Editar y borrar movimientos (D-28) y cambiar la fecha de un registro.
- ❓ TalkBack: no se corrió un lector de pantalla; las descripciones están en las pruebas de semántica.

### S8 · Verificación (29-oct)

- Pruebas: `./gradlew :dominio:jvmTest :datos:jvmTest :ui:jvmTest --rerun-tasks --no-daemon --console=plain`
  da `BUILD SUCCESSFUL`: 80 pruebas, 0 fallos (dominio 33, datos 7, ui 40; en ui eran 23 al cerrar el
  paso 2). `RegistroEnTresPasosTest` pasa (2 casos) sin cambios.
- `./gradlew :app:android:assembleDebug :app:android:verificarSinInternetDebug :app:escritorio:compileKotlinJvm --no-daemon --console=plain`:
  `BUILD SUCCESSFUL`. `aapt2 dump permissions` (build-tools 36.0.0) sobre `android-debug.apk` no muestra
  `INTERNET` (I-02).
- Emulador `Pixel_6_API_35` (Android 15, 1080 x 2400, densidad 420), con la app instalada encima de la de
  S5 (`adb install -r`, sin borrar sus datos: el ingreso de 3.200.000 y el gasto de 18.500 del 28-oct). Se
  registraron con el teclado propio, tocando los nodos encontrados con `uiautomator dump`, siete gastos
  (Mercado 54.300 y 23.700, Servicios 98.000, Ocio 32.000, Salud 45.000, Transporte 12.000 y Otros 41.200)
  y un ingreso de 250.000 en Otros. La app mostró ingresos 3.450.000, gastos 324.700 y saldo 3.125.300,
  que cuadran con la suma a mano.
- Capturas en `capturas/cuenta-clara/` (17, de 1080 x 2400), revisadas una por una:

| Captura | Qué se revisó |
|---|---|
| `inicio-oscuro.png`, `inicio-claro.png` | tarjeta del mes con paneles lado a lado, cinta "Día 29 de 31", candado, arcos sin texto encima, tres categorías mayores (la mayor en su color, las demás en gris) |
| `inicio-con-deshacer-oscuro.png` | la confirmación con Deshacer sobre Registrar; la lista termina encima |
| `inicio-final-de-la-lista-oscuro.png`, `-claro.png` | la última fila termina en y = 1821 px y Registrar empieza en y = 1993 px (volcado de uiautomator): nada tapado |
| `registro-oscuro.png`, `registro-claro.png` | selector en píldora, monto con cursor fijo, fecha como dato, seis categorías en tres columnas, teclas de 64 dp con 8 dp entre ellas |
| `historial-oscuro.png`, `historial-claro.png` | franja Entró y Salió, filtro con Todos elegido y su check, "Hoy · jueves 29" con el total del día, ingreso en verde con + y gastos en tinta con − |
| `categorias-oscuro.png`, `categorias-claro.png` | una tarjeta por categoría con icono, nombre y "Sin tope · $ X este mes", sin botón |
| `resumen-oscuro.png`, `resumen-claro.png` | "Te quedan", "Gastaste el 9 % de lo que entró.", "Servicios se lleva el 30 % de tus gastos" con la barra mayor en violeta y el resto en gris |
| `inicio-texto-130-claro.png`, `inicio-texto-130-final-de-la-lista-claro.png` | con `font_scale` 1.3: paneles apilados, el saldo en su tope sin recortarse, la barra con "Categorías" entera y la última fila sobre Registrar |
| `registro-texto-130-claro.png`, `historial-texto-130-claro.png` | categorías en dos columnas con el icono al lado y la franja en filas, sin recortes |

- Supuesto que se cayó al capturar: el primer toque después de `cmd uimode night no` se perdió mientras la
  app cambiaba de tema, y la primera captura "de Inicio en claro" salió con el Resumen. Se repitieron todas
  las de claro comprobando en el volcado de la interfaz el texto de la pantalla antes de cada captura.
- Al terminar: `font_scale` vuelve a 1.0 y el modo del sistema a oscuro (como estaba al arrancar), y el
  emulador se apagó con `adb emu kill`.
- ❓ No se probó a 360 dp en el emulador (el Pixel 6 mide 411 dp); a 360 x 640 lo cubren `MarcoTest` y
  `PantallasTest` en escritorio.

## 2026-10-29 · S9, historial por mes (HU-004) y gráfico del mes (HU-007)

### D-35 · El total de un día separa lo que entró de lo que salió; nunca es el neto

```yaml
decision: historial/total-del-dia
valor: la cabecera de cada día dice lo que entró ("+ $ 250.000") y lo que salió ("− $ 306.200") entre las filas que se ven, cada uno solo si no es cero; el lector de pantalla oye "Ingresos del día" y "Gastos del día"
detonante: D-33 dejó el total del día como neto con signo y lo marcó revisable (🟡 "puede leerse como lo que gasté hoy")
alternativas:
  - neto con signo (lo que había)   # descartado: un día de pago esconde el gasto; en el emulador el 29-oct habría dicho "− $ 56.200" cuando salieron $ 306.200
  - solo el gasto del día   # descartado: con el filtro Ingresos la cabecera quedaría vacía o en "$ 0" y dejaría de cuadrar con lo que se ve
  - neto y, entre paréntesis, el gasto   # descartado: dos cifras que se restan entre sí obligan a hacer cuentas, lo contrario de la HU ("encontrar en qué gasté")
evidencia: el mockup del Historial solo muestra días con gastos ("− $ 72.800"), y la franja de arriba ya separa Entró y Salió; separar en el día repite esa lectura
invariante: I-03 (cada suma exacta, sin restar una de otra) y coherencia con el filtro (el total es el de las filas visibles)
verificacion: PorDiaTest.elDiaSumaPorSeparadoLoQueEntroYLoQueSalio, PorDiaTest.cadaMovimientoQuedaEnUnSoloDiaYLasSumasCuadran (400 casos con semilla 20261029) y HistorialPorMesTest.elTotalDelDiaSeparaLoQueEntroDeLoQueSalioYSigueAlFiltro (Todos, Gastos e Ingresos)
condiciones: si el grupo prefiere el neto, cambia la cabecera (CabeceraDeDia), no el dominio
fecha: 2026-10-29
```

- La agrupación por día pasó al dominio (`agruparPorDia` y `MovimientosDelDia`): ordena por instante, agrupa por
  la fecha de Bogotá y suma por tipo. `Formato.neto` quedó sin uso y se quitó.

### D-36 · Un solo mes para toda la app, en memoria y siguiendo al reloj

- `EstadoDeBolsillo` guarda el mes elegido; Inicio, Historial, Resumen y Categorías lo leen, así que el mes se
  conserva al cambiar de sección. Sin elegir nada (`null`) el mes es el actual y sigue al reloj: pasada la
  medianoche del último día, el mes que se mira es el nuevo (se recalcula al navegar o al registrar, como el
  mes actual desde S5; la prueba lo comprueba sobre el estado, no en pantalla a medianoche). `elegirMes` no deja pasar del mes actual de Bogotá
  (un mes igual o posterior vuelve a `null`) y la flecha siguiente queda deshabilitada (`clickable(enabled =
  false)`, que el lector anuncia como desactivada) con la descripción "…, todavía no empieza".
- Vive en memoria, como la navegación (D-18): al abrir la app de nuevo se vuelve al mes actual. Descartado:
  `rememberSaveable`, porque al recrear la actividad (cambio del tamaño de letra) la navegación vuelve a Inicio
  y el mes quedaría en uno anterior sin que nadie lo hubiera pedido en esa apertura; también descartado
  guardarlo en disco.
- Hacia atrás no hay tope: un mes sin movimientos dice que no los tiene. Descartado: detenerse en el mes del
  primer movimiento (la HU no lo pide y la flecha deshabilitada sin razón visible confunde).
- Las secciones llevan el título y, debajo, la fila ‹ mes › (como ya tenía el Historial en S8); Inicio lleva la
  fila como cabecera, igual que el mockup. El título del mes es región viva: al cambiar, el lector lo dice.
- Inicio de un mes anterior: "Terminó el 30 de septiembre" con la cinta llena; si está vacío, "Septiembre no tuvo
  movimientos" y un estado vacío que dice que lo de hoy va al mes actual, sin la flecha que señala Registrar.
  Categorías dice "en septiembre" en vez de "este mes".
- Verificación: `HistorialPorMesTest` (laFlechaSiguienteNoPasaDelMesActual, elMesElegidoSeConservaAlCambiarDeSeccion,
  alAbrirLaAppDeNuevoVuelveAlMesActual, inicioDeUnMesAnteriorSinMovimientosNoInvitaAEmpezar) y
  `LogicaDeInterfazTest.elMesElegidoNoPasaDelActualYSinElegirSigueAlReloj`.

### D-37 · Registrar desde un mes anterior vuelve al mes actual

- Registrar usa la hora del reloj, así que el movimiento cae en el mes actual. Si se quedara mirando septiembre,
  la confirmación con Deshacer hablaría de un movimiento que no se ve. `EstadoDeBolsillo.registrar` vuelve al
  mes actual. Verificación: `HistorialPorMesTest.registrarDesdeUnMesAnteriorVuelveAlActualYMuestraElCambio` y
  `LogicaDeInterfazTest.registrarDesdeUnMesAnteriorVuelveAlActual`.

### D-38 · Las barras del Resumen crecen una sola vez al entrar, y no con "Quitar animaciones"

```yaml
decision: resumen/movimiento-de-las-barras
valor: Animatable de 0 a 1 en LaunchedEffect(Unit) de ResumenPantalla con tween(Movimiento.GRAFICO = 450 ms, Movimiento.estandar); la barra recorta su dibujo desde la izquierda (clipRect en drawWithContent), así que su caja medida es siempre la final y el progreso se lee al dibujar, no al componer
detonante: D-31 dejó el token grafico sin uso; la orden de S9 lo pide con curvas.estandar y respetando "Quitar animaciones"
alternativas:
  - curva entrada, como el CSS del mockup (animation crecer ... var(--curva-entrada))   # no se siguió: la orden pide estandar y cuenta-clara.md dice "curvas estándar de Material 3"; queda anotada la diferencia
  - animar el ancho (fillMaxWidth con el progreso)   # descartado: recompone y vuelve a medir en cada cuadro y mueve lo que hay alrededor
  - volver a animar al cambiar de mes dentro del Resumen   # descartado: "una sola vez al entrar"; el cambio de mes muestra las barras nuevas completas
evidencia: GraficoDelMesTest.lasBarrasCrecenUnaSolaVezAlEntrar mide en píxeles la barra mayor (vacía al entrar, parcial a los 48 ms, más del 97 % del ancho tras 450 ms, y completa en el primer cuadro después de cambiar de mes); conQuitarAnimacionesLasBarrasAparecenCompletas corre con MotionDurationScale en 0 y la barra está completa en el segundo cuadro
invariante: D-23 (ninguna animación infinita) y WCAG 2.3.3 por la vía del sistema
fecha: 2026-10-29
```

- ✅ Resuelve el ❓ de D-31 en el emulador: con `dumpsys gfxinfo com.owito.bolsillo` (puesto en cero antes de cada
  toque, contado 2 s después), entrar al Resumen dibujó 25, 25 y 24 cuadros con la escala de animación del
  sistema por defecto, y 2, 2 y 2 con `settings put global animator_duration_scale 0`; entrar al Historial dibujó
  1 cuadro en los seis intentos. La diferencia es el crecimiento de las barras (unos 450 ms a 60 Hz).
- 🟡 Se probó la escala que lee Compose (`animator_duration_scale`); el interruptor "Quitar animaciones" de
  Accesibilidad pone esa y las otras dos escalas en cero, pero no se tocó el interruptor mismo. Lo
  confirmaría repetir la medición con el interruptor activado en Ajustes, Accesibilidad.
- Supuesto que se cayó: `adb shell screenrecord` en el emulador grabó solo 5 cuadros en 3 s, así que no sirve
  para ver el crecimiento; por eso se contaron cuadros.

### D-39 · El gasto día a día: acumulado, el mes entero de eje y la etiqueta solo al final

- `GastoAcumulado` (dominio) da un valor por día del 1 al último día de la serie: hoy en el mes actual, el último
  del mes en uno anterior, ninguno en uno posterior. Si hay gastos con fecha después de hoy (reloj atrasado), la
  serie se alarga hasta el último: así su último punto siempre es el total de gastos del mes. Propiedades con
  400 casos y semilla 20261029: el último punto es el total de gastos y la suma por categoría, y cada paso es el
  gasto de ese día en Bogotá; casos: los cinco puntos del mockup (86.200, 377.400, 645.200, 876.200 y
  1.427.800) y el gasto de las 11:30 p. m. del 31 de octubre, que suma el día 31 y no toca noviembre.
- `GastoDiaADia` (Canvas): el eje es el mes entero y la línea se detiene en hoy, como el mockup (viewBox de 31
  días con la línea hasta el 29). Sin cuadrícula ni leyenda; área en `superficie-alta`, línea de 2,5 dp en `gasto`,
  punto final de 5 dp con anillo de 3 dp en `superficie`. Etiqueta "Hoy $ X" o "Total $ X" arriba a la derecha.
- Marcas: 1, 8, 15 y 22 (las que caben en el mes) y el último día; una fija a menos de tres días del último se
  quita para que "22" y "23" no se encimen (`marcasDelEje`). Los números se centran bajo su día sin salirse del
  ancho.
- Para el lector de pantalla, como el mockup: la etiqueta se lee como texto y el dibujo es un solo nodo con
  "Gasto acumulado de octubre de 2026: 86.200 pesos el día 1, … y 1.427.800 pesos hoy, día 29." (en un mes
  anterior, "al cierre del mes, día 30").
- Un mes sin gastos (aunque tenga ingresos) muestra "Sin gastos en noviembre de 2026" en lugar de los dos
  gráficos; en el mes actual señala Registrar y en uno anterior dice que no hay nada que graficar.
- Contraste (`ContrasteTest`, tres pares nuevos por tema, exige 3:1): la línea sobre `superficie` 16,81:1 en
  claro y 14,42:1 en oscuro; sobre su área (`superficie-alta`) 14,04:1 y 12,38:1; las marcas (`tinta-suave`)
  sobre `superficie` 7,05:1 y 8,06:1. El mínimo de gráficos sigue siendo la cinta del mes (4,18:1 y 3,94:1).
- Descartado: barras diarias (30 barras finas, ya descartadas en `cuenta-clara.md`), marcadores en cada punto,
  cuadrícula y animar la línea (la orden solo pide el crecimiento de las barras).
- Verificación: `GraficoDelMesTest` (elGastoDiaADiaAcumulaHastaHoyYLoDiceEnTexto, que además busca los píxeles de
  la línea, y enUnMesAnteriorLaEtiquetaDiceTotalYLaSerieVaHastaElUltimoDia) y `LogicaDeInterfazTest`
  (marcas y texto).

### D-40 · Los escenarios de HU-004 y HU-007, uno por prueba

| Escenario | Prueba |
|---|---|
| HU-004 · lista los movimientos del mes del más reciente al más antiguo | `HistorialPorMesTest.listaLosMovimientosDelMesDelMasRecienteAlMasAntiguo` (orden por posición en pantalla, fecha, categoría y monto) |
| HU-004 · al cambiar de mes solo aparecen los de ese mes | `HistorialPorMesTest.alCambiarDeMesSoloAparecenLosDeEseMes` (incluye el gasto de las 11:30 p. m. del 30 de septiembre) |
| HU-004 · un mes sin movimientos lo dice | `HistorialPorMesTest.unMesSinMovimientosLoDice` |
| HU-007 · el gráfico muestra el total y el porcentaje de cada categoría | `GraficoDelMesTest.elGraficoMuestraElTotalYElPorcentajeDeCadaCategoria` (cuatro categorías: 52,6; 24,4; 15,2; 7,8) |
| HU-007 · los porcentajes mostrados suman cien | `GraficoDelMesTest.losPorcentajesMostradosSumanCien` (lee los textos de la pantalla) y `tresGastosIgualesTambienSumanCien` (33,4; 33,3; 33,3) |
| HU-007 · el gráfico se entiende sin distinguir colores | `GraficoDelMesTest.elGraficoSeEntiendeSinDistinguirColores` (nombre, monto y porcentaje en texto en cada barra; etiqueta y descripción del día a día) |
| HU-007 · un mes sin gastos no muestra un gráfico vacío | `GraficoDelMesTest.unMesSinGastosNoMuestraUnGraficoVacio` (mes actual y mes anterior) |

### D-41 · Lo que queda y lo que se vio de paso

- Siguen para órdenes posteriores: HU-006 (topes) y HU-010 (editar y borrar), sin tocar en S9.
- Hallazgo, sin corregir (no es de esta orden): después de recrear la actividad por el tamaño de letra, el
  Resumen abrió ya desplazado. La navegación vuelve a Inicio (memoria), pero el desplazamiento de
  `MarcoDePantalla` usa `rememberScrollState`, que se guarda y se restaura en la primera pantalla que lo pide en
  esa posición. Arreglo posible: `remember { ScrollState(0) }` en el marco; se vio en la captura y se repitió
  desplazando arriba.
- Hallazgo, sin corregir: la descripción del día que no es Hoy ni Ayer repite la fecha ("Sábado 12, sábado 12 de
  septiembre"); viene de S8 (`MovimientosPorDia`).
- ❓ TalkBack sigue sin correrse (D-34): la región viva del mes y el texto del gráfico están probados en la
  semántica, no oídos.
- ❓ A 360 dp con letra al 130 % la cabecera de un día con ingreso y gasto debería bajar los totales a la línea
  siguiente (`FlowRow`); no se probó en el emulador ni con una prueba a ese tamaño.

### S9 · Verificación (29-oct)

- Pruebas: `./gradlew :dominio:jvmTest :datos:jvmTest :ui:jvmTest --rerun-tasks --no-daemon --console=plain` da
  `BUILD SUCCESSFUL`: 117 pruebas, 0 fallos (dominio 48, datos 7, ui 62; eran 33, 7 y 40 al empezar).
  `RegistroEnTresPasosTest` pasa (2 casos) sin cambios. El commit de solo HU-004 (`2313f53`) se verificó aparte
  con `:ui:jvmTest :app:escritorio:compileKotlinJvm --rerun-tasks`: 51 pruebas de ui, 0 fallos.
- `./gradlew :app:android:assembleDebug :app:android:verificarSinInternetDebug :app:escritorio:compileKotlinJvm --no-daemon --console=plain`:
  `BUILD SUCCESSFUL`. `aapt2 dump permissions` (build-tools 36.0.0) sobre `android-debug.apk` no muestra
  `INTERNET` (I-02).
- Emulador `Pixel_6_API_35` (Android 15, imagen Google APIs), con la app instalada encima (`adb install -r`, sin
  borrar datos: siguió el saldo de 3.125.300 de S8). Estado al arrancar: `font_scale` 1.0, modo noche "no",
  `animator_duration_scale` sin fijar, hora automática activa, zona America/Bogota.
- Dos meses con movimientos: el registro solo usa la fecha de hoy, así que se cambió el reloj del emulador
  (`adb root`, `settings put global auto_time 0`, `date -u`) y se registró con el teclado propio: un ingreso de
  2.900.000 el 5 de septiembre a las 8:00, Mercado 60.000 el 12 a las 10:40, Transporte 25.000 el 12 a las 18:05 y
  Ocio 40.000 el 30 a las 23:30 de Bogotá (en UTC, 1 de octubre a las 4:30). La app, con el reloj en esa noche,
  mostró septiembre con gastos 125.000 y saldo 2.775.000, y el de las 23:30 bajo "Hoy · miércoles 30": I-06 en el
  teléfono. Después se puso el reloj en la hora del computador (`date -u` con la UTC del host) y `auto_time` en 1.
- Capturas en `capturas/historias/` (12, de 1080 x 2400), revisadas una por una:

| Captura | Qué se revisó |
|---|---|
| `historial-30-sep-23-30-claro.png` | con el reloj en el 30 de septiembre a las 11:30 p. m.: "Septiembre 2026", el gasto de Ocio a las 23:30 bajo "Hoy · miércoles 30" y Salió − $ 125.000 |
| `historial-octubre-claro.png` | flecha siguiente inactiva en el mes actual (volcado: `enabled=false`), "Hoy · jueves 29" con "+ $ 250.000" y "− $ 306.200" (D-35) |
| `historial-septiembre-claro.png` | después de tocar ‹: Entró + $ 2.900.000 y Salió − $ 125.000, días 30, 12 y 5 con su total, la flecha siguiente activa |
| `historial-octubre-texto-130-claro.png` | con letra al 130 %: franja en filas, filtros enteros y los dos totales del día en la misma línea que el título |
| `resumen-octubre-claro.png`, `resumen-octubre-oscuro.png` | el selector bajo el título, "Te quedan $ 3.125.300", "Servicios se lleva el 30 % de tus gastos" con la mayor en violeta |
| `resumen-octubre-dia-a-dia-claro.png`, `-oscuro.png` | "Hoy $ 324.700", la línea plana hasta el 27 y la subida del 28 y el 29 (los datos reales del emulador), eje del mes entero con marcas 1, 8, 15, 22 y 29, punto final con su anillo |
| `resumen-septiembre-dia-a-dia-claro.png`, `-oscuro.png` | el mes elegido se conservó al pasar del Historial al Resumen; "Total $ 125.000", subida el 12 y el 30, marca final "30" pegada al borde sin salirse |
| `resumen-octubre-texto-130-claro.png`, `resumen-octubre-dia-a-dia-texto-130-claro.png` | con letra al 130 %: la conclusión en dos líneas, montos y porcentajes enteros, etiqueta y números del eje sin encimarse, el gráfico termina encima de Registrar |

- Los porcentajes de octubre en el emulador (30,2; 24,0; 13,9; 12,7; 9,8; 9,4) suman 100,0, sumados a mano
  desde la captura.
- Al terminar: `animator_duration_scale` borrado (como estaba), `font_scale` 1.0, modo noche "no", hora automática
  activa con la hora del computador, `adb unroot`, y el emulador apagado con `adb emu kill` (`adb devices` quedó
  vacío). Quedan en su base los cuatro movimientos de septiembre.

