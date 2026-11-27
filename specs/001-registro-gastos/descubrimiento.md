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

## 2026-10-29 · S10, tope mensual por categoría (HU-006) y el arreglo de D-41

### D-42 · El desplazamiento del marco vive en memoria, como la navegación

```yaml
decision: marco/desplazamiento
valor: MarcoDePantalla usa remember { ScrollState(0) } en vez de rememberScrollState(); al recrear la actividad ninguna pantalla abre desplazada
detonante: D-41 (después de cambiar el tamaño de letra, el Resumen abrió ya desplazado) y la orden de S10
alternativas:
  - guardar también la navegación (rememberSaveable) para que el desplazamiento guardado caiga en la misma pantalla   # descartado: D-18 y D-36 decidieron que la navegación y el mes viven en memoria
  - un SaveableStateHolder por pantalla   # descartado: guarda por pantalla algo que nadie pidió conservar y suma una pieza para un defecto de una línea
evidencia: la posición guardada por rememberScrollState se restaura en la primera composición que la pide con la misma llave, aunque sea en otra apertura de la pantalla
invariante: lo que se ve al abrir una sección no depende de lo que se hizo antes de recrear la actividad
verificacion: RecrearLaActividadTest (guarda el registro de estado con performSave, descarta la composición y la rehace con lo guardado) falló antes del arreglo ("Resumen" no visible) y pasa después; en el emulador, Resumen desplazado hasta "Gasto día a día", font_scale 1.3, la app volvió a Inicio y el Resumen abrió arriba (título en y = 188 px, "Te quedan" visible)
fecha: 2026-10-29
```

### D-43 · Cuándo avisa un tope: el primer gasto del mes que lo deja por encima

```yaml
decision: topes/regla-del-aviso
valor: al registrar un gasto, si con él lo gastado del mes en su categoría pasa estrictamente el tope y en ese mes todavía no se había avisado por ese tope, el registro devuelve el aviso; los siguientes del mismo mes no. Reinician la regla del mes subir el tope, quitarlo (o fijarlo de nuevo) y deshacer el gasto que avisó; bajarlo o dejarlo igual conserva la constancia
detonante: RF-07 ("avisa una vez") y la orden de S10 ("el gasto que hace cruzar el tope por primera vez en ese mes"; "quitar o subir el tope reinicia la regla")
alternativas:
  - cruce estricto (antes <= tope < después)   # descartado: con un tope fijado por debajo de lo ya gastado nunca avisaría ese mes; el caso común (cruzar) da lo mismo
  - avisar en cada gasto por encima del tope   # descartado: RF-07 dice una vez; repetirlo es presión (Wendel cap. 9)
  - que bajar el tope también reinicie   # descartado: quien ya fue avisado este mes recibiría el mismo aviso por mover la cifra hacia abajo
evidencia: "supera" en HU-006 es pasar (236.000 de 200.000); llegar justo al tope no avisa
invariante: I-04 (el movimiento se guarda antes de mirar ningún tope) y RF-07 (una vez por tope y por mes)
verificacion: TopesTest (19 casos, uno por escenario de HU-006 y cada reinicio), PropiedadesDeLosTopesTest (300 secuencias al azar con semilla 20261029 contra la regla escrita aparte: 690 avisos dados y 507 gastos por encima del tope que no repitieron el aviso), TopesEnPantallaTest.tresGastosSeguidosPorEncimaDelTopeDanUnSoloAviso (avisos [1, 0, 0]) y, en el emulador, un segundo gasto de Servicios del mismo mes se guardó sin aviso
fecha: 2026-10-29
```

- El dominio devuelve un `Registro` (el movimiento y, si toca, el `EstadoDelTope` como aviso). `RegistrarMovimiento`
  guarda primero y después lee el tope: superarlo no tiene forma de impedir el registro.

### D-44 · La constancia del aviso va en la fila del tope, con el gasto que la dio

- La tabla `tope` tiene una fila por categoría: `categoria` (slug), `monto_pesos` y la constancia `aviso_anio`,
  `aviso_mes` y `aviso_movimiento`, vacía mientras no se avise. Es persistente (cerrar la app no repite el aviso) y
  se va con el tope al quitarlo. El identificador del gasto permite que "Deshacer" retire exactamente la constancia
  que ese gasto dejó. Una constancia a medias es un error a la vista, como un slug desconocido (D-13).
- Descartado: una tabla aparte de avisos (otra tabla para un valor opcional por categoría), guardarla en memoria (la
  orden pide que sobreviva a cerrar la app) y guardar solo el mes (Deshacer no sabría si fue ese gasto el que avisó).
- `RepositorioDeTopes` es almacenamiento sin reglas (guardar con su constancia, quitar, todos, de una categoría y la
  constancia); las reglas viven en `RegistrarMovimiento` y `FijarTope`.
- Verificación: `PersistenciaTest.elAvisoDelMesNoSeRepiteDespuesDeCerrarYReabrir` (Room en disco, cierra y reabre),
  `losTopesYSuConstanciaSobrevivenAlCierre` y `losTopesSeComportanComoLosDeMemoria`.

### D-45 · Migración de la versión 1 a la 2 escrita a mano, nunca destructiva

```yaml
decision: datos/migracion-1-a-2
valor: BaseDeBolsillo pasa a la versión 2; MIGRACION_1_A_2 solo crea la tabla tope con el createSql del esquema 2 exportado; MIGRACIONES es la misma lista para la app y las pruebas; sin fallbackToDestructiveMigration
detonante: HU-006 necesita guardar topes; I-01 exige que instalar encima no pierda movimientos
alternativas:
  - AutoMigration de Room   # no se eligió: igual de válida, pero el SQL queda en código generado; a mano queda a la vista y la prueba lo valida igual
  - migración destructiva   # prohibida por I-01 y por la orden
evidencia: el createSql de tope en schemas/.../2.json es idéntico al de la migración; la tabla movimiento es la misma en 1.json y 2.json (EsquemaTest)
invariante: I-01
verificacion: MigracionTest con MigrationTestHelper de room-testing 2.8.4 (crea la v1, migra y valida contra 2.json, y la app lee los diez movimientos conocidos tal cual), con una v1 armada con el SQL de 1.json más 300 movimientos generados (abierta con abrirBaseDeBolsillo) y con una base de versión 3 que no se abre ni se borra
fecha: 2026-10-29
```

- La prueba se comprobó con mutaciones que se revirtieron sin versionarse: quitar `aviso_movimiento` del SQL hizo
  fallar las dos pruebas de migración ("Migration didn't properly handle: tope"); agregar a la migración un `DELETE`
  de dos movimientos las hizo fallar por conteo y por igualdad; agregar `fallbackToDestructiveMigration(true)` hizo
  fallar la de la versión 3 (la base quedó vacía).
- `room-testing` entra solo en `jvmTest` de `datos`.

### D-46 · El porcentaje del tope es entero y no dice 100 % antes de llegar

- `EstadoDelTope.porcentaje` redondea a la mitad hacia arriba (186.400 de 250.000 da 75; 164.900 de 200.000 da 82,
  como el mockup) y, mientras lo gastado sea menor que el tope, no pasa de 99. Por encima sigue contando (642.300 de
  600.000 da 107), pero la tarjeta pasada no lo muestra: dice lo que va por encima, como el mockup.
- Descartado: décimas como el Resumen (el mockup usa enteros) y el piso (74,56 daría 74, distinto del mockup).

### D-47 · En un mes anterior se compara con el tope de hoy, y se dice

- No hay historia de topes: el tope es el mismo cada mes hasta que se cambie. En un mes que ya terminó, Categorías
  dice "Comparado con los topes que tienes hoy." bajo el selector y cada tarjeta "Gastaste $ X de $ Y".
- Descartado: una tabla con la historia de los topes (ninguna HU la pide y es otra migración) y ocultar los topes en
  meses anteriores (se pierde la comparación). 🟡 Revisable con el grupo.

### D-48 · La hoja del tope es una hoja modal de Material 3

- `ModalBottomSheet` (Material 3 1.9.0 de Compose Multiplatform): Atrás y tocar fuera cierran sin guardar y el
  lector de pantalla queda dentro mientras está abierta. Funciona en las pruebas de escritorio (`runComposeUiTest`
  encuentra sus nodos). Sigue el wireframe del documento de diseño: "Tope de Mercado" con el cierre, icono y lo que
  lleva, el monto con el teclado propio, la explicación, "Guardar tope" y "Quitar tope" solo si existe.
- Al ajustar, el monto empieza con el tope de hoy como si estuviera seleccionado: la primera tecla lo reemplaza y
  borrar lo vacía (si no, teclear 7 sobre $ 600.000 daría $ 6.000.007). Sin un monto mayor que cero, "Guardar tope"
  no guarda y lo dice en `fallo` en el lugar de la explicación, igual que Registro.
- La línea del monto y su aviso pasaron de Registro a `componentes/Monto.kt` con el rótulo como parámetro (una sola
  implementación por pieza).
- Descartado: una capa propia o un destino de la navegación (habría que conectar Atrás y ocultar el fondo al lector a
  mano) y un "Guardar tope" deshabilitado (no dice por qué no guarda).
- Los textos del arrastre y del fondo son de Material y siguen el idioma del sistema: el emulador está en en-US
  (`ro.product.locale`) y dijo "Close sheet" y "Drag handle". ✅ El APK trae "Cerrar hoja" para `close_sheet` en `es`
  y `es-rUS` (`aapt2 dump resources`). ❓ No se buscó la traducción de "Drag handle"; se averigua con
  `aapt2 dump resources android-debug.apk | grep -A40 m3c_bottom_sheet_drag_handle_description`.

### D-49 · El aviso tras guardar va en la confirmación con Deshacer, sin culpa

- La confirmación de siempre ("Gasto de $ 5.000 en Servicios guardado." con Deshacer) lleva debajo el aviso en el
  contenedor de alerta: icono de aviso en `alerta` y "Servicios: llevas $ 103.000 de $ 100.000" en
  `sobre-alerta-contenedor`. Es la misma pieza (`AvisoDeTope`) que "$ N por encima del tope" en la tarjeta. Es región
  viva: el lector dice las dos cosas. Ningún diálogo.
- Todos los textos de los topes están en `TextosDeTope`. `TopesEnPantallaTest.losTextosDelAvisoNoCulpan` revisa los
  generados (estados dentro, justo y por encima del tope, mes actual y anterior, las seis categorías) y los que quedan
  en pantalla tras el aviso y en Categorías: ninguno dice "te pasaste", "pasaste", "fallaste", "cuidado", "mal",
  "excediste" ni "alerta", ni exclama.
- La barra pasada va en `alerta` y nunca en `fallo`: `laBarraPasadaVaEnNaranjaConLaMarcaDelTope` cuenta píxeles en claro
  y en oscuro (naranja y marca en tinta en la pasada; color de la categoría y nada de naranja en la que no).
- Contraste desde el tema (`ContrasteTest`, pares nuevos): la barra pasada sobre su pista 4,50:1 en claro y 7,02:1 en
  oscuro; sobre la tarjeta 5,38:1 y 8,18:1; la marca (tinta sobre su halo) 16,81:1 y 14,42:1; el icono del aviso sobre
  `alerta-contenedor` 4,57:1 y 7,12:1; las seis barras hacia el tope sobre su pista, mínimo 4,94:1 (Ocio) en claro y
  7,04:1 (Salud) en oscuro; el aviso de monto de la hoja (`fallo` sobre `superficie`) 6,57:1 y 7,44:1. El texto del
  aviso (`sobre-alerta-contenedor`) ya estaba: 10,36:1 y 11,25:1. Los mínimos de la app no cambian (texto 4,87:1 y
  5,14:1; gráficos 4,18:1 y 3,94:1).

### D-50 · Dos defectos que salieron al construir

- `remember(resumen)` compara por igualdad y `ResumenDelMes` es una data class: al cambiar un tope los movimientos no
  cambian, así que Categorías seguía mostrando el estado anterior. Los estados de los topes se recuerdan con la
  versión en la llave. Lo encontró `ajustarEmpiezaConElTopeDeHoyYQuitarloVuelveASinTope` (no aparecía "Llevas
  $ 812.400 de $ 900.000") y pasa después.
- Visto en el emulador al 130 %: "Fijar tope" bajaba a la línea siguiente pegado a la izquierda; el mockup lo deja a
  la derecha (`margin-left: auto`). Ahora ocupa lo que sobra de la fila y se alinea al final.
  `conLetraGrandeLosBotonesDelTopeQuedanALaDerecha` (360 dp, letra al 130 %) falló antes ("termina en 210 dp; se
  esperaba 336 dp") y pasa después; la captura `categorias-texto-130-final-claro.png` es la del APK corregido.

### D-51 · Los escenarios de HU-006, uno por prueba

| Escenario | Dominio | Pantalla |
|---|---|---|
| avisa cuando el gasto del mes supera el tope | `TopesTest.avisaCuandoElGastoDelMesSuperaElTope` | `TopesEnPantallaTest.avisaCuandoElGastoDelMesSuperaElTope` (aviso tras guardar con Deshacer y la tarjeta con "$ 36.000 por encima del tope") |
| superar el tope nunca impide registrar | `TopesTest.superarElTopeNuncaImpideRegistrar` | `TopesEnPantallaTest.superarElTopeNuncaImpideRegistrar` (dos gastos más, guardados, saldo de − $ 290.300 a − $ 314.300) |
| el tope se cuenta por mes calendario | `TopesTest.elTopeSeCuentaPorMesCalendario` (incluye el gasto de las 11:30 p. m. del 31) | `TopesEnPantallaTest.elTopeSeCuentaPorMesCalendario` (1 de noviembre: "Llevas $ 0 de $ 200.000", 0 %) |
| una categoría sin tope no avisa | `TopesTest.unaCategoriaSinTopeNoAvisa` | `TopesEnPantallaTest.unaCategoriaSinTopeNoAvisa` (1, 812.400 y 999.999.999.999 pesos en Mercado) |

### D-52 · Lo que queda

- Inicio no muestra el estado del tope en "En qué se te va": el mockup de Inicio no lo trae y no es trivial (habría que
  diseñar cómo se ve en la barra compartida con el Resumen). Pendiente para otra orden.
- HU-010 (editar y borrar movimientos) no se tocó.
- El archivo de la historia (`D:\gestion\poli-pm-bolsillo\backlog\historias\HU-006-tope-mensual.md`) está fuera de
  este repositorio y no se actualizó (estado, fechas reales, subtareas).
- ❓ TalkBack sigue sin correrse (D-34): las descripciones de las tarjetas y la región viva del aviso están en las
  pruebas de semántica, no oídas.
- 🟡 `versionCode` sigue en 1: `adb install -r` instala encima con el mismo código, pero una tienda exigiría subirlo.
- Hallazgo de S9 que sigue sin corregir: la descripción de un día que no es Hoy ni Ayer repite la fecha.

### S10 · Verificación (29-oct)

- Pruebas: `./gradlew :dominio:jvmTest :datos:jvmTest :ui:jvmTest --rerun-tasks --no-daemon --console=plain` da
  `BUILD SUCCESSFUL`: 160 pruebas, 0 fallos (dominio 69, datos 15, ui 76; eran 48, 7 y 62 al empezar).
  `RegistroEnTresPasosTest` pasa (2 casos) sin cambios. Nuevas: `TopesTest` 19, `PropiedadesDeLosTopesTest` 2,
  `MigracionTest` 3, `PersistenciaTest` 4 más, `EsquemaTest` 1 más, `TopesEnPantallaTest` 13 y
  `RecrearLaActividadTest` 1.
- `./gradlew :app:android:assembleDebug :app:android:verificarSinInternetDebug :app:escritorio:compileKotlinJvm --no-daemon --console=plain`:
  `BUILD SUCCESSFUL`. `aapt2 dump permissions` (build-tools 36.0.0) sobre `android-debug.apk` no muestra `INTERNET`.
- I-07: `scripts/metrica-codigo-comun.sh` da 4.002 de 4.103 líneas en código común, 97,5 %.
- Emulador `Pixel_6_API_35`. Estado al arrancar: `font_scale` 1.0, modo noche "no", `animator_duration_scale` sin
  fijar, hora automática activa, zona America/Bogota; instalada la app de S9.
- Migración real (I-01): con la versión de S9, Inicio decía saldo $ 3.125.300, ingresos + $ 3.450.000 y gastos
  − $ 324.700, y el Historial de octubre y de septiembre sus días y montos (volcados de `uiautomator`). Con
  `adb root` se sacó la base (`bolsillo.db`, `-wal` y `-shm`) y un script de Python con `sqlite3` leyó versión 1 y 14
  movimientos (gastos 449.700, ingresos 6.350.000). Después `adb install -r` del APK nuevo, sin borrar datos: los
  textos de Inicio y de los dos Historiales salieron idénticos (`diff` sin diferencias) y la base sacada de nuevo
  quedó en la versión 2 con las tablas `movimiento`, `room_master_table` y `tope`, los 14 movimientos idénticos en
  todas sus columnas (incluidos los nanosegundos), el SQL de `movimiento` igual y `tope` vacía.
- Topes: Categorías mostró las seis "Sin tope". Desde la hoja se fijó Servicios en 100.000 (llevaba 98.000: "98 %") y
  Mercado en 150.000 ("52 %"). Un gasto de Servicios por 5.000 con el teclado propio volvió a Inicio con
  "Gasto de $ 5.000 en Servicios guardado.", Deshacer y "Servicios: llevas $ 103.000 de $ 100.000"; el saldo bajó a
  $ 3.120.300. Un segundo gasto de 2.000 se guardó sin aviso y se deshizo (el saldo volvió a $ 3.120.300).
- Arranque, dato para I-08 y no umbral: `am start -W` dio `TotalTime` 11.118 ms en el primer arranque tras encender el
  emulador (versión de S9) y 6.755 ms en el primero tras instalar la nueva. 🟡 Es el emulador, no el teléfono de pruebas.
- Capturas en `capturas/topes/` (7, de 1080 x 2400), revisadas una por una:

| Captura | Qué se revisó |
|---|---|
| `hoja-fijar-tope-servicios-claro.png` | la hoja sobre Categorías oscurecida: "Tope de Servicios", el icono y "Llevas $ 98.000 este mes", $ 100.000 escrito con el teclado propio, la explicación, "Guardar tope" y sin "Quitar tope" |
| `hoja-ajustar-tope-servicios-oscuro.png` | al ajustar: el tope de hoy ($ 100.000) precargado, "Llevas $ 103.000 este mes", "Guardar tope" y "Quitar tope" |
| `inicio-aviso-de-tope-claro.png` | la confirmación con Deshacer y debajo el aviso en el contenedor naranja suave, icono y texto, sin rojo; saldo $ 3.120.300 y gastos − $ 329.700 |
| `categorias-claro.png`, `categorias-oscuro.png` | Servicios pasado (barra naranja con la marca del tope cerca del 97 %, "$ 3.000 por encima del tope", "Ajustar tope"), Mercado al 52 % en su color, Salud sin tope con "Fijar tope" |
| `categorias-texto-130-claro.png`, `categorias-texto-130-final-claro.png` | con `font_scale` 1.3: "Llevas $ 103.000 de $ 100.000" en una línea, el aviso sin recortes, y "Fijar tope" bajo "Sin tope · …" alineado a la derecha (después del arreglo de D-50) |

- Las capturas del aviso y de las dos hojas salieron del primer APK; el arreglo de D-50 solo cambió la fila de las
  tarjetas sin tope, que no aparece en ellas. Las de Categorías se repitieron con el APK corregido.
- Al terminar: `font_scale` 1.0, modo noche "no" (como al arrancar), `animator_duration_scale` sin tocar, hora
  automática activa, `adb unroot` y el emulador apagado con `adb emu kill` (`adb devices` quedó vacío). En su base
  quedan los topes de Servicios (100.000) y Mercado (150.000) y el gasto de Servicios por 5.000.

## 2026-10-29 · S11, editar o borrar un movimiento (HU-010, RF-09)

### D-53 · El aviso del tope al editar o borrar: se reinicia si la categoría vuelve a quedar dentro

```yaml
decision: topes/aviso-al-corregir
valor: una corrección (editar o borrar) que deja una categoría en su tope o por debajo, en el mes del movimiento, retira la constancia de aviso de ese mes; si sigue por encima, la constancia se queda y no se repite el aviso. Editar aplica la regla de D-43 al movimiento corregido (un gasto que deja su categoría por encima del tope en un mes sin aviso avisa una vez), pero solo si el movimiento es del mes actual de Bogotá. Borrar nunca avisa. Deshacer una edición o un borrado devuelve el movimiento y las constancias de las categorías tocadas como estaban
detonante: la orden de S11 ("define con argumento qué pasa con el aviso del tope al editar o borrar un gasto, coherente con D-43")
alternativas:
  - retirar la constancia solo si se borra o se edita el gasto que la dio (como el Deshacer de D-43)   # descartado: con 190.000 + 46.000 (avisó el de 46.000), borrar el de 190.000 deja 46.000 de 200.000 y la constancia seguía; el gasto que de verdad pasara el tope ese mes ya no avisaría
  - no tocar la constancia al corregir   # descartado: el mismo caso; el aviso se basó en un dato que la persona acaba de corregir
  - avisar también al corregir un mes que ya terminó   # descartado: el aviso dice "llevas" (mes en curso) y la constancia es una por tope (D-44), así que avisar por septiembre borraría la de octubre y octubre avisaría dos veces
  - avisar solo si la edición sube lo gastado   # descartado: una regla aparte para editar; con la misma regla de registrar, subir un gasto que cruza el tope avisa una vez y bajar uno que sigue por encima no repite (ya hay constancia)
evidencia: TopesTest de D-43 sigue igual (registrar y su Deshacer no cambian); la regla vive una sola vez en AvisosDeTope (dominio) para registrar y corregir
invariante: I-04 (corregir nunca se bloquea: el movimiento se guarda antes de mirar el tope) y RF-07 (una vez por tope y por mes, mientras la categoría siga por encima)
verificacion: TopesAlCorregirTest (11 casos), PropiedadesDeLasCorreccionesTest.elAvisoDelTopeSigueLaReglaAlCorregir (300 secuencias al azar con semilla 20261029 contra la regla escrita aparte con un mapa; en la corrida final 162 avisos al editar, 184 reinicios y 170 ediciones por encima del tope sin aviso, 56 de ellas de meses terminados) y EditarYBorrarTest.subirUnGastoQueCruzaElTopeAvisaYBorrarUnoReiniciaElAviso
fecha: 2026-10-29
```

- Las pruebas se comprobaron con dos mutaciones que se revirtieron sin versionarse. Quitar la condición del mes
  actual hizo fallar `TopesAlCorregirTest.corregirUnMesQueYaTerminoNoAvisaNiTocaLaConstanciaDelActual`; la propiedad
  no la detectó en su primera versión, porque el reloj al azar casi nunca salía de septiembre (avanzaba hasta 3 días
  por paso desde el 1). Ahora empieza en cualquier día de septiembre y avanza hasta 12 días por paso, cuenta las
  ediciones de meses terminados y exige que haya alguna; con eso la misma mutación también la hace fallar. Quitar el
  reinicio al editar hizo fallar cinco pruebas (la propiedad y cuatro de `TopesAlCorregirTest`).
- 🟡 Revisable con el grupo: corregir un gasto de un mes que ya terminó no avisa aunque ese mes pase su tope;
  Categorías de ese mes sí muestra la barra en naranja y lo que va por encima (D-47).

### D-54 · Al editar, tocar la categoría guarda, como al registrar; la actual va marcada

```yaml
decision: registro/modo-edicion
valor: Editar abre la misma pantalla de Registro con "Editar gasto" o "Editar ingreso", el tipo y el monto cargados (el monto seleccionado, D-58), la fecha y la hora del movimiento como dato que no cambia ("Hoy, 29 oct · 11:11") y la categoría actual con contorno de 2 dp en acción y la palabra "Actual". Tocar una categoría guarda (D-06): la marcada si solo cambió el monto o el tipo, otra para cambiarla. La indicación dice "Toca una categoría y queda guardado; la marcada es la de ahora". Al guardar vuelve a la pantalla de donde se abrió el movimiento (Historial o Inicio) con "Cambios guardados: ..." y Deshacer
detonante: la orden pide decidir entre que tocar la categoría guarde (D-06) o un botón Guardar si tocar la categoría no basta para distinguir el cambio de monto
alternativas:
  - un botón Guardar solo en modo edición   # descartado: dos maneras de guardar en la misma pantalla según de dónde se llegó (modelo mental partido, Norman), y el flujo entregado en el documento de diseño (tabla de transiciones) ya dice "Registro, tocar una categoría con monto mayor que cero: guarda; si se estaba editando, vuelve a Historial"
  - editar dentro de la hoja de detalle   # descartado: copiaría el selector, el monto y el teclado de Registro (una sola implementación por pieza) y el wireframe manda Editar a Registro
  - guardar en cada tecla   # descartado: guardaría montos a medias y no habría una unidad que deshacer
evidencia: el problema de "cambiar solo el monto" se resuelve con la marca: la categoría que se toca para conservarla está a la vista y dicha en texto; el riesgo de tocar la equivocada lo cubre Deshacer, como en el registro (D-06, D-23)
invariante: I-05 no aplica a editar (cuenta registrar desde Inicio), pero el mismo gesto mantiene un solo modelo; RegistroEnTresPasosTest pasa sin cambios
verificacion: EditarYBorrarTest.corregirElMontoDeUnGasto y cambiarLaCategoriaOElTipo (la categoría actual dice "Actual" y está seleccionada para el lector), y en el emulador el paso de Transporte de 12.000 a 15.800 y de Otros a Mercado
fecha: 2026-10-29
```

- La fecha no se puede cambiar al editar (D-28 dice monto, tipo y categoría; cambiar la fecha sigue fuera, D-34).
- Registrar después de cerrar una edición sin guardar abre un registro nuevo: Registrar limpia lo que se estaba
  editando (`EditarYBorrarTest.cerrarLaHojaORegistroSinGuardarNoCambiaNada`).

### D-55 · Actualizar por identificador, sin cambiar el esquema

- El puerto de movimientos suma `actualizar(movimiento)` (reemplaza el que tiene el mismo id; si no existe es un
  error, corregir nunca crea) y `deId(id)`. Room los implementa con `@Update` (un `UPDATE ... WHERE id = ?` que
  devuelve las filas cambiadas; el repositorio exige 1) y una consulta por la clave primaria. La base sigue en la
  versión 2: `git diff -- datos/schemas` quedó vacío después de compilar y `EsquemaTest` y `MigracionTest` pasan sin
  cambios.
- El identificador y el instante los conserva el dominio (`copy` de tipo, monto y categoría) y `Edicion` exige que
  sean iguales antes y después.
- Descartado: `@Upsert` (corregir un movimiento que no existe lo crearía en silencio) y un `UPDATE` de tres columnas
  (protegería el instante también en la capa de datos, pero el puerto tendría una forma distinta a la de guardar
  para algo que el dominio ya garantiza y prueba).
- Verificación: `CorreccionesEnLaBaseTest` (SQLite real en disco: lo editado se lee igual al reabrir con los
  nanosegundos 123.456.789 y 999.999.999, borrar y deshacer devuelve la fila idéntica aunque se cierre la base en
  medio, Room igual que el repositorio en memoria, y la constancia retirada por una corrección sigue retirada al
  reabrir).

### D-56 · La hoja del movimiento: Editar arriba, Borrar al final y separado

- Es una hoja modal de Material 3, como la del tope (D-48): Atrás y tocar fuera la cierran sin cambiar nada y el
  lector de pantalla queda dentro. Sigue el wireframe de detalle del documento de diseño: "Movimiento" con el
  cierre, la categoría con su icono, "Gasto · hoy, jueves 29 de octubre, 9:48", el monto, "Se puede cambiar el
  monto, el tipo o la categoría; la fecha se conserva.", Editar (el botón principal en verde) y Borrar.
- Fitts: Borrar va al final, con 24 dp de espacio además de los 12 dp entre elementos (48 dp entre los dos botones:
  127 px en el emulador a densidad 420), con contorno de 2 dp y texto en `fallo` (el rol `error` de Material).
  Cada botón mide 56 dp de alto y el lector oye qué hace: "Borrar el gasto de 12.000 pesos en Transporte".
- Desde Inicio es la misma pieza (`FilaDeMovimiento` en `MovimientosPorDia`), así que tocar una de las cinco filas
  de "Movimientos" abre la misma hoja; la confirmación queda en Inicio. La fila es un botón de 64 dp de alto con la
  acción "ver el detalle".
- Descartado: la nota punteada del wireframe ("Borrar no pide confirmación...") como texto de la app (es una
  anotación del wireframe), un diálogo de confirmación (D-28), Borrar lleno en rojo (competiría con Editar) e
  icono de papelera (no está en `iconos.svg`).
- Contraste desde el tema (`ContrasteTest`, pares nuevos con nombre propio; los valores ya estaban medidos): `fallo`
  sobre `superficie` 6,57:1 en claro y 7,44:1 en oscuro (D-49), y el contorno de la categoría actual en `acción`.
  Los mínimos de la app no cambian.

### D-57 · La confirmación con Deshacer va en la pantalla donde se hizo

- `ConfirmacionDeRegistro` pasa a `ConfirmacionConDeshacer` (texto, aviso del tope y Deshacer), y el estado guarda
  una `Confirmacion` con la pantalla en la que se muestra: Inicio tras registrar (como antes) e Inicio o Historial,
  de donde se abrió el movimiento, tras editar o borrar. Ir a otra pantalla la descarta (D-23 sin cambios).
- Textos: "Cambios guardados: gasto de $ 15.800 en Transporte." y "Movimiento borrado: gasto de $ 23.700 en
  Mercado." (empieza con el "Movimiento borrado" del documento de diseño y dice qué se borró). El lector oye "Deshacer
  los cambios" o "Deshacer el borrado".
- Deshacer de un registro sigue igual (D-43); el de una edición o un borrado devuelve el movimiento idéntico (mismo
  id, tipo, monto, categoría e instante) y las constancias del tope de antes.

### D-58 · El monto cargado como seleccionado vive en MontoEnEdicion

- La hoja del tope guardaba en un estado local si el monto seguía "intacto" (D-48). Editar necesita lo mismo
  (18.500 cargado y 1, 5, 8, 0, 0 debe dar 15.800, no 1.850.015.800), así que `MontoEnEdicion` sabe estar
  seleccionado: la primera tecla lo reemplaza, borrar lo vacía y escribir de una vez también lo reemplaza. Una sola
  implementación para las dos (commit aparte, `refactor(ui)`); las pruebas de la hoja del tope pasan sin cambios.

### D-59 · Lo que salió al probar

- `hasVisualOverflow` del resultado de texto que entrega la semántica no sirve para buscar recortes: compara con el
  ancho máximo que se le ofreció al texto, no con el que ocupa, y marcó "Transporte" como recortado (103 px de
  ancho, máximo 556 px). La prueba de letra al 130 % mira en cambio si el texto cabe en el ancho de su nodo o bajó de
  línea, si se corta por abajo y si termina en puntos suspensivos; se comprobó que detecta un recorte forzando la
  explicación de la hoja a una línea (falló con "no cabe en 328 px y no bajó de línea") y se revirtió.
- La hoja modal es una ventana emergente del tamaño de la ventana de la prueba, no de la caja de 360 dp: con la
  ventana por defecto el título de la hoja ocupó 560 px, más que la caja entera. La prueba de 130 % corre con
  `runDesktopComposeUiTest(360, 800)` y comprueba que la hoja mida 360 dp o menos.
- En el volcado de `uiautomator`, el botón clicable es el nodo padre y la descripción y el rol salen como hijos sin
  clic: son los nodos que Compose agrega para el lector cuando un nodo que fusiona a sus hijos tiene descripción y
  rol. No es un defecto; tocar por coordenadas funciona. ❓ Cómo lo lee TalkBack no se oyó (D-34).

### D-60 · Los escenarios de HU-010, uno por prueba

| Escenario | Dominio y datos | Pantalla |
|---|---|---|
| corregir el monto de un gasto | `CorregirMovimientoTest.corregirElMontoDeUnGasto` | `EditarYBorrarTest.corregirElMontoDeUnGasto` (Historial, hoja, Editar, 1-5-8-0-0, Transporte; saldo de Inicio de 1.036.200 a 1.038.900) |
| cambiar la categoría o el tipo | `CorregirMovimientoTest.cambiarLaCategoriaOElTipo` | `EditarYBorrarTest.cambiarLaCategoriaOElTipo` (de Otros a Mercado con su fecha y su monto, y de gasto a ingreso) |
| borrar sin confirmación y con deshacer | `CorregirMovimientoTest.borrarSinConfirmacionYConDeshacer` | `EditarYBorrarTest.borrarSinConfirmacionYConDeshacer` (un toque, sin otra hoja ni diálogo, Salió de 2.163.800 a 2.145.300 y el aviso con Deshacer) |
| deshacer un borrado | `CorregirMovimientoTest.deshacerUnBorrado` (con nanosegundos) y `CorreccionesEnLaBaseTest.borrarYDeshacerDevuelveLaFilaIdenticaAunqueSeReabraEnMedio` | `EditarYBorrarTest.deshacerUnBorrado` (el movimiento igual al original) |
| la edición respeta las reglas del dinero | `CorregirMovimientoTest.laEdicionRespetaLasReglasDelDinero` (`Dinero(0)` no se puede construir) | `EditarYBorrarTest.laEdicionRespetaLasReglasDelDinero` (borrar vacía el monto, tocar la categoría no guarda y dice "El monto debe ser mayor que cero...") |

- Propiedades (`PropiedadesDeLasCorreccionesTest`, 300 casos cada una, semilla 20261029): editar y volver a los
  valores originales deja movimientos y meses iguales, y cada edición mueve el saldo de su mes exactamente lo que
  cambió el movimiento; editar y deshacer, y borrar y deshacer, dejan movimientos, meses y constancias iguales.

### D-61 · Lo que queda

- El archivo de la historia (`D:\gestion\poli-pm-bolsillo\backlog\historias\HU-010-editar-o-borrar-movimiento.md`)
  está fuera de este repositorio y no se actualizó (estado, fechas reales, subtareas).
- ❓ TalkBack sigue sin correrse (D-34): la fila, la hoja y las confirmaciones están probadas en la semántica.
- Cambiar la fecha de un movimiento sigue fuera (D-34). Corregir un mes terminado no avisa (D-53, revisable).
- 🟡 `versionCode` sigue en 1 (D-52).

### S11 · Verificación (29-oct)

- Pruebas: `./gradlew :dominio:jvmTest :datos:jvmTest :ui:jvmTest --rerun-tasks --no-daemon --console=plain` da
  `BUILD SUCCESSFUL`: 203 pruebas, 0 fallos (dominio 94, datos 21, ui 88; eran 69, 15 y 76 al empezar, contadas de
  los XML de resultados). `RegistroEnTresPasosTest` pasa (2 casos) sin cambios. Nuevas: `CorregirMovimientoTest` 10,
  `TopesAlCorregirTest` 11, `PropiedadesDeLasCorreccionesTest` 4, `CorreccionesEnLaBaseTest` 6, `EditarYBorrarTest`
  10 y 2 más en `LogicaDeInterfazTest`.
- `./gradlew :app:android:assembleDebug :app:android:verificarSinInternetDebug :app:escritorio:compileKotlinJvm --no-daemon --console=plain`:
  `BUILD SUCCESSFUL`. `aapt2 dump permissions` (build-tools 36.0.0) sobre `android-debug.apk` no muestra `INTERNET`
  (solo `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`).
- I-07: `scripts/metrica-codigo-comun.sh` da 4.594 de 4.695 líneas en código común, 97,8 %.
- Emulador `Pixel_6_API_35` (1080 x 2400, densidad 420). Estado al arrancar: `font_scale` 1.0, modo noche "no",
  `animator_duration_scale` sin fijar, hora automática activa, zona America/Bogota, sin root; instalada la app de S10.
- Instalar encima (I-01): con la versión de S10, Inicio decía saldo $ 3.120.300, ingresos + $ 3.450.000 y gastos
  − $ 329.700. Después de `adb install -r` del APK nuevo, sin borrar datos, el volcado de Inicio salió idéntico
  (`diff` sin diferencias).
- Editar un monto: en el Historial, Transporte de las 11:11 (12.000) abrió la hoja; Editar abrió "Editar gasto" con
  $ 12.000, "Hoy, 29 oct · 11:11" y Transporte "Actual"; 1-5-8-0-0 dejó "Monto: 15.800 pesos" y tocar Transporte
  volvió al Historial con la fila en − $ 15.800, Salió de − $ 329.700 a − $ 333.500, el día de − $ 311.200 a
  − $ 315.000 y "Cambios guardados: gasto de $ 15.800 en Transporte." con Deshacer. Inicio: saldo de $ 3.120.300 a
  $ 3.116.500 (−3.800).
- Cambiar la categoría: el gasto de Otros de las 11:12 (41.200) pasó a Mercado con la misma hora; Salió siguió en
  − $ 333.500 y en Inicio Mercado pasó de 78.000 a 119.200 con el saldo igual.
- Borrar y deshacer: Mercado de las 11:11 (23.700) se borró con un toque en Borrar: la fila desapareció, Salió bajó a
  − $ 309.800 y el día a − $ 291.300, con "Movimiento borrado: gasto de $ 23.700 en Mercado." y Deshacer. Con el
  sistema en oscuro el aviso siguió ahí; Deshacer devolvió la fila (Mercado, Gasto · 11:11, − $ 23.700) y Salió a
  − $ 333.500.
- Para dejar los datos como estaban, Transporte se editó de vuelta a 12.000 (desde la hoja con la letra al 130 %) y
  el gasto de 41.200 volvió a Otros: el volcado de Inicio salió idéntico al de antes de instalar y Salió − $ 329.700.
- Arranque, dato para I-08 y no umbral: `am start -W` dio `TotalTime` 2.580 ms con la versión de S10 en el primer
  arranque tras encender y 1.768 ms en el primero tras instalar. 🟡 Es el emulador, no el teléfono de pruebas.
- Capturas en `capturas/editar-borrar/` (6, de 1080 x 2400), revisadas una por una:

| Captura | Qué se revisó |
|---|---|
| `hoja-detalle-transporte-claro.png` | la hoja sobre el Historial oscurecido: "Movimiento" y el cierre, el icono de Transporte, "Gasto · hoy, jueves 29 de octubre, 11:11", $ 12.000, la explicación, Editar en verde y, más abajo y separado, Borrar con contorno y texto en rojo |
| `registro-modo-edicion-claro.png` | "Editar gasto", Gasto elegido, $ 12.000 con el cursor, "Hoy, 29 oct · 11:11", la indicación de edición y Transporte con contorno verde y "Actual" |
| `historial-tras-editar-claro.png` | Salió − $ 333.500, la fila de Transporte en − $ 15.800 y "Cambios guardados: gasto de $ 15.800 en Transporte." con Deshacer sobre Registrar |
| `aviso-borrado-deshacer-claro.png`, `aviso-borrado-deshacer-oscuro.png` | sin la fila de 23.700, Salió − $ 309.800 y "Movimiento borrado: gasto de $ 23.700 en Mercado." con Deshacer, en claro y en oscuro |
| `hoja-detalle-texto-130-claro.png` | con `font_scale` 1.3: la franja en filas detrás, la línea de la fecha baja la hora a otro renglón, el monto, la explicación en dos líneas y Editar y Borrar completos, sin recortes y sin desplazar la hoja |

- Al terminar: `font_scale` 1.0, modo noche "no" (como al arrancar), `animator_duration_scale` sin tocar, hora
  automática activa, sin root (no se usó), y el emulador apagado con `adb emu kill` (`adb devices` quedó vacío).
- 🟡 En el emulador no se sacó la base para comparar las filas columna por columna (se usó la pantalla); que el
  instante se conserve hasta el nanosegundo lo prueba `CorreccionesEnLaBaseTest` sobre SQLite real.

## Estado de las historias al cerrar S11

Leído del código, de las pruebas y de las capturas de este repositorio; el estado del backlog en `D:\gestion` no
se tocó.

| Historia | Estado | Lo que lo respalda |
|---|---|---|
| HU-001 Registrar un gasto | hecho | `RegistroEnTresPasosTest` (tres interacciones y el total de gastos de 2.145.300 a 2.163.800), `PantallasTest.sinMontoTocarUnaCategoriaNoGuardaYLoDice`, `LogicaDeInterfazTest.elTecladoSoloAceptaPesosEnterosSinCerosALaIzquierda`; captura `02-registro.png` |
| HU-002 Registrar un ingreso | hecho en el código (en el backlog sigue en borrador) | `RegistroEnTresPasosTest.conElTecladoPropioTambienBastaElegirLaCategoriaParaGuardar` (guarda como ingreso y el saldo sube), `PantallasTest.elSelectorCambiaElTituloYMarcaLaOpcionElegida`, `HistorialPorMesTest.listaLosMovimientosDelMesDelMasRecienteAlMasAntiguo` ("Ingreso · 8:15" con +); 🟡 ninguna prueba usa las cifras del escenario 2 (1.054.700 + 500.000) |
| HU-003 Balance del mes | hecho | `BalanceDelMesTest`, `MesDeBogotaTest.elGastoDeLaUltimaNocheDelMesCuentaEnEseMesYNoEnElSiguiente`, `PantallasTest.unMesSinMovimientosMuestraSaldoCeroYElEstadoVacio` y `unSaldoNegativoSeMuestraConSuSigno`; captura `03-inicio.png` |
| HU-004 Historial por mes | hecho | `HistorialPorMesTest` (un caso por escenario, D-40); capturas `historias/historial-*` |
| HU-005 Clasificar por categoría | hecho en el código, con las seis categorías fijas de D-28 (en el backlog sigue en borrador) | `RegistrarMovimientoTest.losSlugsDeLasCategoriasSonEstablesYUnicos`, `PropiedadesDelDineroTest.laSumaPorCategoriaEsElTotalDeGastos`, `BalanceDelMesTest.lasCategoriasSinGastosAparecenEnCeroYLosIngresosNoCuentan`; captura `cuenta-clara/categorias-claro.png`; 🟡 ninguna prueba usa las cifras del escenario 2 (84.500 + 120.000) |
| HU-006 Tope mensual | hecho | `TopesTest`, `PropiedadesDeLosTopesTest`, `TopesEnPantallaTest` (D-51); capturas `topes/` |
| HU-007 Gráfico del mes | hecho | `GraficoDelMesTest` (un caso por escenario, D-40); capturas `historias/resumen-*` |
| HU-008 Datos solo en el teléfono | parcial | `PersistenciaTest` (diez movimientos tras cerrar), `MigracionTest` e instalar encima en el emulador en S5, S10 y S11, `verificarSinInternetDebug` y `aapt2` sin `INTERNET`; ❓ el escenario "funciona igual sin conexión" (modo avión) nunca se corrió: se averigua con `adb shell cmd connectivity airplane-mode enable`, registrar un gasto y ver el balance |
| HU-009 Apariencia de app de finanzas | parcial | `ContrasteTest`, `TokensTest`, `CategoriaEnLaFilaTest`, `GraficoDelMesTest.elGraficoSeEntiendeSinDistinguirColores`, `RegistroEnTresPasosTest`, `MarcoTest.registrarYCadaDestinoMidenAlMenosCuarentaYOcho`; capturas al 130 % de las cinco pantallas (`cuenta-clara/`, `historias/`, `topes/`); ❓ "el saldo se ve primero, sin desplazar" en 360 dp no tiene prueba ni captura (las capturas son a 411 dp): lo resolvería una prueba en `runDesktopComposeUiTest(360, 640)` que mire que el saldo y los paneles están dentro del lienzo sin desplazar |
| HU-010 Editar o borrar un movimiento | hecho | `CorregirMovimientoTest`, `TopesAlCorregirTest`, `PropiedadesDeLasCorreccionesTest`, `CorreccionesEnLaBaseTest`, `EditarYBorrarTest` (D-60); capturas `editar-borrar/` |


## 2026-11-17 · S12, registro del primer uso (HU-011, RF-USU-01)

### D-62 · Registro local del primer uso: un nombre o alias que no sale del teléfono

```yaml
decision: usuario/registro-primer-uso
valor: la primera vez que se abre la app sin perfil, la pantalla Bienvenida pide un nombre o alias (1 a 30 caracteres, sin espacios a los lados) y lo guarda en la tabla perfil de la base local (una sola fila); con perfil, la app abre en Inicio, que saluda "Hola, <nombre>". Sin contraseña ni PIN, sin servidor y sin permiso INTERNET
detonante: retroalimentación de la Entrega 1 (docente, 12-nov-2026): "cuando se ingresa a un aplicativo, el sistema pide que se registre si es la primera vez que entra" y "No veo los requerimientos de USUARIO"; opción A recomendada en C:\Users\fgogu\poli-pm-proyecto1\RETRO_P1_2026-11-12.md §3.1 (D1)
alternativas:
  - B, no registrar y justificarlo en el documento   # descartada: contradice una instrucción explícita de la docente
  - cuenta con usuario y contraseña en un servidor   # prohibida por I-02 y por la arquitectura standalone del enunciado
  - registro local con PIN para entrar (RF-USU-02 de la propuesta)   # no se adoptó: sin servidor, un PIN olvidado no se recupera sin borrar los datos; queda como decisión del grupo
  - guardar el nombre en preferencias del sistema y no en Room   # descartada: una sola fuente de verdad local y la misma regla de migraciones que los movimientos (I-01)
evidencia: la propuesta de la retroalimentación (§3.1, opción A y D2) y las restricciones de intencion.md (sin servidor, sin cuentas en un servidor)
invariante: I-01 (migrar a la versión 3 no toca movimiento ni tope), I-02 (nada sale del teléfono; el manifiesto sigue sin INTERNET)
verificacion: RegistrarPerfilTest (6), PerfilEnLaBaseTest (4, SQLite real en disco), EsquemaTest.elEsquemaV3AgregaLaTablaDelPerfilYDejaIgualesLasOtras, MigracionTest.conElAyudanteDeRoomLaV2MigraALaV3SinTocarMovimientosNiTopes, BienvenidaTest (7)
aprobado_por: supuesto pendiente de confirmar con Carlos y el grupo (la retroalimentación lo deja abierto en D1)
fecha: 2026-11-17
```

- Actor (D2 de la propuesta): un solo actor humano, el usuario. "Usuario nuevo" es quien abre la app por primera vez
  en ese teléfono y solo ve Bienvenida; "usuario registrado", todo lo demás. No hay administrador porque no hay
  servidor ni cuentas compartidas.
- "Registro" ya es el nombre de la pantalla para anotar movimientos: la nueva se llama Bienvenida para no
  confundirlas.
- Base de datos versión 3: `MIGRACION_2_A_3` solo crea `perfil` con el `createSql` del esquema 3 exportado. Quien
  actualiza desde la versión 2 conserva movimientos y topes, no tiene perfil y ve la bienvenida una vez.
- El aviso de nombre en blanco reutiliza `AvisoDeMontoInvalido` (icono y texto en `fallo`, región viva): una sola
  implementación por pieza.
- Empezar va en el muelle con el margen de la barra de gestos unido al del teclado (`navigationBars.union(ime)`): en el emulador, sin él, la línea de inicio caía sobre el botón.
- Fuera del repositorio y sin tocar: la historia HU-011 en `D:\gestion\poli-pm-bolsillo\backlog\historias\` y el
  "para" de HU-008 ("sin crear cuentas" debería decir "sin crear cuentas en internet"). Lo decide el grupo.


## 2026-11-26 · Entrega final: ícono y versión 1.0.0

### D-63 · Ícono adaptable propio y versión 1.0.0 para el APK de la entrega final

```yaml
decision: app/icono-y-version
valor: ícono adaptable (mipmap-anydpi-v26) con fondo `marca` claro (#0F4A38), primer plano vectorial de un bolsillo blanco con una moneda en `accion` oscuro (#4CC994) y capa monocroma para los íconos con tema; versionName 1.0.0 y versionCode 2. Fuente del dibujo en docs/diseno/marca/icono.svg y versión de 512 x 512 para la ficha de la tienda en docs/diseno/marca/icono-play-512.png
detonante: el enunciado de la entrega final pide implementar la aplicación "teniendo en cuenta aspectos de diseño que no la hagan ver como un prototipo sino como un producto"; el APK de la Entrega 2 no declaraba ícono (aapt2: icon='') y salía como 0.1.0
alternativas:
  - íconos PNG por densidad (mdpi a xxxhdpi)   # innecesarios: minSdk 26, todos los teléfonos soportan el ícono adaptable
  - conservar versionCode 1   # adb install -r lo acepta, pero la versión final debe poder distinguirse de la de avance
  - firma de lanzamiento con llave propia   # fuera de esta decisión: la llave no puede ir en el repositorio y el enunciado pide un APK funcional, no publicado
  - pantalla de privacidad o "Acerca de"   # la exige Google Play para publicar, no el enunciado; queda en el análisis de publicación
evidencia: aapt2 dump badging del APK nuevo (icon='res/mipmap-anydpi-v26/ic_launcher.xml', versionCode='2', versionName='1.0.0'); vista previa del dibujo a 512 y 144 px
invariante: I-02 (el manifiesto final sigue sin INTERNET: verificarSinInternetDebug pasa)
verificacion: :dominio:jvmTest :datos:jvmTest :ui:jvmTest con --rerun-tasks, 222 pruebas sin fallas; :app:android:assembleDebug
aprobado_por: supuesto pendiente de confirmar con Carlos y el grupo
fecha: 2026-11-26
```

- Todo el dibujo cabe en el círculo de 66 dp del centro del lienzo de 108 dp, que ninguna máscara recorta.
- El fondo del ícono no cambia con el tema oscuro: `icono_fondo` solo existe en `values/`.
- La moneda y el bolsillo están separados 2 unidades para que la capa monocroma se lea como dos formas.
