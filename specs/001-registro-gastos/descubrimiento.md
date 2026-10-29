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
- Mockups medidos: texto normal mínimo 4,87:1 en claro y 5,10:1 en oscuro; gráficos 4,20:1 y 3,92:1;
  0 fallas en 24 combinaciones (`herramientas/resultados/*-cuenta-clara.json`).

