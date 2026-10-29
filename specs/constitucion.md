# Constitución del proyecto: Bolsillo

Reglas que no se discuten en cada cambio. No se inventaron: cada una cita de dónde sale (`AGENTS.md:línea`,
una intención `I-0X` de `specs/001-registro-gastos/intencion.md` o una decisión `D-NN` de
`specs/001-registro-gastos/descubrimiento.md`). Lo que todavía no se sabe va como `[POR DEFINIR: ...]`.

Por encima de esta constitución solo está la intención (`intencion.md`): si una regla de aquí la contradice,
manda la intención y la regla se enmienda.

## 1. Naturaleza del proyecto

- **Qué es:** control de gastos personales para Android e iOS que funciona completo sin internet: se registra
  cada ingreso o gasto en pocos pasos, se asigna a una categoría y se ve el balance del mes. Todo se guarda en el
  teléfono, sin cuentas ni servidor. Fuente: `README.md:3-5`, `AGENTS.md:3-4`.
- **Para quién:** personas que quieren controlar sus gastos y no quieren crear cuentas ni compartir sus datos
  (HU-001, HU-008). Proyecto académico del Grupo 7 en Énfasis en Programación Móvil, Politécnico
  Grancolombiano, 2026 (`AGENTS.md:4`).
- **Entregas:** 10-nov (diseño), 24-nov (navegación completa, al menos 70 % de los requisitos y APK) y 8-dic
  (todo, con video y sustentación). Fuente: `intencion.md`, restricciones duras (`intencion.md:86-87`).

## 2. Stack tecnológico (reglas de implementación)

- **Lenguaje y plataforma:** Kotlin Multiplatform y Compose Multiplatform, aprobados por la tutora el 28-oct-2026
  (`intencion.md:83-84`, D-27). Ionic queda descartado.
- **Versiones (vía A):** Kotlin 2.3.21, Compose Multiplatform 1.11.1, Android Gradle Plugin 8.13.2 con Gradle
  8.14.3, Room 2.8.4, KSP 2.3.11, `androidx.sqlite` empaquetado 2.6.2, `kotlinx-datetime` 0.7.1, lifecycle
  2.10.0; `compileSdk` y `targetSdk` 36, `minSdk` 26, JVM 17. Fuente: D-01, `gradle/libs.versions.toml:5-19`,
  `gradle/wrapper/gradle-wrapper.properties`. Pasar a la vía B (AGP 9) se revisa después del 24-nov o si una
  dependencia lo exige (D-01, condiciones).
- **Targets:** Android es lo que se entrega (APK); iOS se declara solo si el host es macOS y lo compila y prueba
  el CI de macOS; el escritorio JVM es solo para desarrollar y no se entrega (`AGENTS.md:43-47`, D-25).
- **Base de datos:** Room KMP con SQLite empaquetado; el esquema se versiona y se exporta en `datos/schemas/`
  (`datos/AGENTS.md:3`, `:10-11`).
- **Interfaz:** tema de la dirección "Cuenta clara", con `docs/diseno/tokens/cuenta-clara.json` como fuente única
  (`ui/AGENTS.md:3-5`, D-29, D-31); fuente Manrope en `.ttf` estáticos con su licencia OFL (D-30); iconos propios
  como `ImageVector` desde `docs/diseno/mockups/cuenta-clara/iconos.svg`, sin librerías de iconos (D-32).
- **Sin librerías donde no hacen falta:** navegación propia con una pila (D-18); inyección de dependencias manual
  por constructores (`docs/PLAN.md:96`, `app/AGENTS.md:22-23`); gráficos dibujados con `Canvas` de Compose
  (`docs/PLAN.md:97`, D-39).
- **Integración continua:** GitHub Actions; en cada PR, pruebas JVM de `dominio`, `datos` y `ui`, APK de
  depuración y métrica de código común (`.github/workflows/ci.yml:30-41`); iOS solo a mano y al integrar a `main`
  (`.github/workflows/ios.yml:5-8`, D-25).

## 3. Reglas de dominio y lógica de negocio (inmutables)

- **Ningún movimiento se pierde:** después de cerrar la app, reiniciar el teléfono o instalar una versión nueva
  encima, el historial es idéntico (mismos movimientos, montos, categorías e instantes). Fuente: I-01. Por eso
  ninguna migración es destructiva (D-45) y el instante se guarda exacto en dos columnas (D-12).
- **Los datos no salen del teléfono:** la app no hace peticiones de red y el manifiesto final de Android no declara
  `INTERNET`. Fuente: I-02, `AGENTS.md:55`, D-03, D-14.
- **El dinero no se descuadra:** montos en pesos colombianos enteros (`Long`), mayores que cero y de a lo sumo
  doce dígitos (999.999.999.999); nunca `Double`. El balance es exactamente ingresos menos gastos, sin redondeo.
  Fuente: I-03, `AGENTS.md:54`, D-07.
- **Los porcentajes suman 100,0:** el reparto por categoría va en décimas por restos mayores (a igual resto, al
  total mayor y luego al orden del sistema). Fuente: D-10, I-03.
- **El mes es el de Bogotá:** todo mes y todo día se calcula en `America/Bogota`, sin importar la zona del
  teléfono, y la zona no es un parámetro. Fuente: I-06, `AGENTS.md:54`, D-11.
- **Superar un tope nunca impide registrar:** el movimiento se guarda antes de mirar ningún tope, al registrar y
  al corregir. Fuente: I-04, D-43, D-53.
- **El aviso del tope sale una vez por tope y por mes:** avisa el gasto que deja la categoría estrictamente por
  encima del tope en un mes sin aviso; subir, quitar o volver a fijar el tope, deshacer el gasto que avisó o una
  corrección que deja la categoría en su tope o por debajo reinician la regla; bajar el tope o dejarlo igual la
  conservan; editar avisa solo en el mes actual y borrar nunca avisa. La regla vive una sola vez en el dominio.
  Fuente: D-43, D-53, `dominio/AGENTS.md:17-29`.
- **Registrar cuesta a lo sumo tres interacciones desde Inicio:** abrir el registro, escribir el monto, tocar la
  categoría, que guarda. Una revisión antes de guardar entra como "Deshacer", nunca como un paso más. Fuente: I-05,
  D-06.
- **Deshacer antes que confirmar:** registrar, editar y borrar no piden confirmación; ofrecen Deshacer, que devuelve
  el movimiento idéntico. Nada desaparece por tiempo. Fuente: D-06, D-23, D-28, D-57.
- **Categorías y moneda fijas en esta versión:** seis categorías del sistema con slug estable (Mercado, Transporte,
  Servicios, Salud, Ocio, Otros) y solo pesos colombianos; los ingresos llevan categoría pero solo los gastos se
  reparten. Fuente: D-08, D-09, D-28 (decisión tomada, revisable).
- **Una app de finanzas que se reconoce y se lee:** saldo del mes en una tarjeta arriba, movimientos por día con el
  icono de su categoría, barra inferior con las cuatro secciones y Registrar siempre a la vista; cada categoría con
  icono, nombre y color, nunca solo color; todo texto a 4,5:1 y todo gráfico necesario a 3:1, en claro y en oscuro.
  Fuente: I-09.
- **Sin culpa ni presión:** los textos de los topes nunca dicen "te pasaste", "fallaste", "cuidado" ni "mal"; sin
  gamificación ni rachas. Fuente: `ui/AGENTS.md:34`, D-49, backlog del proyecto (no objetivos).
- **Una sola base de código:** al menos 85 % de las líneas de Kotlin de producción en código común en cada
  entrega; se mide, no detiene el build. Fuente: I-07, D-26.
- **Autenticación y roles:** no hay cuentas, roles ni servidor; una sola persona por teléfono. Fuente:
  `intencion.md:85`.

## 4. Estructura y estilo de código

- **Módulos y sentido de las dependencias:** `app/* -> ui -> dominio` y `app/* -> datos -> dominio`, nunca al
  revés (`AGENTS.md:35-36`). Cada módulo tiene su `AGENTS.md` con lo que vive ahí, sus invariantes ancladas a una
  prueba y lo que no se hace (`AGENTS.md:36`, `docs/PLAN.md:116-117`).
- **Fronteras como mecanismo:** `dominio` es Kotlin puro en `commonMain` y no declara Room, Compose ni corrutinas,
  así que importarlos no compila (`dominio/AGENTS.md:3`, `:47`; `dominio/build.gradle.kts:29-30`). Sus puertos son
  síncronos y quien llama elige el hilo (`dominio/AGENTS.md:48`, D-20).
- **`datos` es dueño del esquema** y no expone entidades de Room: hacia afuera solo salen tipos del dominio; el
  `runBlocking` vive en el repositorio (`datos/AGENTS.md:3`, `:35-37`, D-13). Un cambio de esquema sube la versión,
  se exporta en `schemas/` y lleva su migración (`datos/AGENTS.md:10-11`). `datos/schemas/`, el nombre del archivo
  de la base (`bolsillo.db`) y el `applicationId` (`com.owito.bolsillo`) son capa lenta: viven en teléfonos
  instalados y no se cambian sin migración (D-02, D-45, `001-registro-gastos/prueba-del-viernes.md` O-04 y O-05).
- **`ui` no ve `datos`:** ve el dominio y los puertos; las apps cablean (`ui/AGENTS.md:72`). Los colores, la
  tipografía y las formas salen del tema, nada de valores sueltos (`ui/AGENTS.md:73`). Una sola implementación por
  pieza: las variantes van por parámetro, no por copia (`ui/AGENTS.md:74-75`, D-32).
- **`app/*` sin lógica de negocio:** solo construcción de dependencias y la ventana o actividad (`app/AGENTS.md:22-23`).
- **Idioma y nombres:** código, comentarios, pruebas y commits en español, con nombres de tipo en español
  (`AGENTS.md:51`).
- **Commits y ramas:** Conventional Commits en español, sin trailers de atribución (`AGENTS.md:52`); ningún archivo
  versionado menciona herramientas de terceros que generen código (`AGENTS.md:53`, D-05); un worktree por frente en
  `D:\proyectos\bolsillo-worktrees\` y `main` solo recibe PR; el merge lo decide Carlos (`AGENTS.md:56`,
  `docs/PLAN.md:126-127`).
- **Pruebas:** cada invariante y cada escenario de una HU tiene su prueba, una por escenario (`dominio/AGENTS.md:6`,
  D-40, D-51, D-60); las propiedades usan datos generados con semilla fija (20261029) y se comparan contra una regla
  escrita aparte (D-43, D-53); las pruebas se cuentan con `--rerun-tasks` y desde los XML de resultados
  (`AGENTS.md:18-19`, S11 en la bitácora). Un defecto visto en el emulador entra con una prueba que falla antes del
  arreglo (D-42, D-50).

## 5. Manejo de errores y validaciones

- **Validar en el dominio:** los tipos rechazan valores imposibles con un mensaje en español (monto de 0 o de más de
  doce dígitos, mes fuera de 1 a 12, movimiento sin identificador). Fuente: `Dinero.kt:17-18`, `Mes.kt:27`,
  `Movimiento.kt:39` (en `dominio/src/commonMain/kotlin/com/owito/bolsillo/dominio/`), I-03.
- **Corregir nunca crea:** actualizar un movimiento que no existe es un error y no inserta nada; un identificador
  repetido es un error y no reemplaza lo guardado. Fuente: D-55, `Puertos.kt:13-23`.
- **La base no se pierde por un error:** una base de una versión que la app no conoce no se abre y no se borra; un
  slug desconocido o una constancia de aviso a medias son errores a la vista, no datos silenciosos. Fuente:
  `datos/AGENTS.md:12-16`, D-44, D-45.
- **En la interfaz, decir por qué:** sin monto válido, tocar una categoría no guarda y el aviso (icono y texto en
  el color de fallo) aparece donde está la vista, encima de las categorías; nunca un botón deshabilitado que no
  explica. Fuente: D-33, D-48.
- **Nada bloquea:** ningún diálogo detiene el registro ni el aviso del tope; los avisos van en la confirmación con
  Deshacer, como región viva para el lector de pantalla. Fuente: D-49, I-04.
- **Sin errores de red:** la app no usa la red (I-02), así que no hay estados de "sin conexión".
- **Nunca un rastro técnico al usuario:** [POR DEFINIR: no hay una regla escrita ni una prueba sobre qué ve la
  persona si la base falla al abrir; se decide en el plan de lo que falta].

## 6. Comportamiento de quien implementa (persona o agente)

- **Fuente de la verdad, en orden:** `intencion.md` > esta constitución > `spec.md` de la funcionalidad > `plan.md`
  y `tasks.md` > el código. Si una instrucción contradice un artefacto más alto o se detecta una falla lógica, se
  detiene el trabajo, se muestra la contradicción y se actualiza ese artefacto antes de tocar código. Fuente:
  `AGENTS.md:9-10` ("cada cambio se justifica contra una intención I-0X"), `docs/PLAN.md:38`.
- **Cero código sombra:** se construye solo lo que está en `spec.md`; nada "por si acaso". Lo que se descubra al
  construir entra primero en la bitácora con su porqué y lo descartado, y de ahí a la spec. Fuente:
  `descubrimiento.md:3-5`, D-21 y D-33 (lo que el mockup traía y la historia no pedía se dejó fuera y se anotó).
- **Un cambio entra por el artefacto más alto que toca:** intención (qué debe seguir siendo cierto), constitución
  (stack, reglas, estructura), spec (comportamiento) o plan (cómo); desde ahí baja a tareas, código y pruebas.
  Fuente: el orden del ciclo en `docs/PLAN.md:30-42` y la definición de hecho del backlog ("sin spec drift: la spec
  describe lo que el código hace").
- **Evidencia:** nada se reporta en verde sin haberlo corrido; lo inferido se marca 🟡 y lo que no se sabe ❓, con el
  paso que lo averigua. Ningún umbral se inventa antes de medir. Fuente: `docs/PLAN.md:7`, `:128-129`,
  `intencion.md:66-67` (I-08).
- **Decisiones con procedencia:** toda decisión que sería cara de revertir o parecería arbitraria va a la bitácora
  (o a `research.md`) con su porqué, lo descartado y su condición de revisión. Fuente: `descubrimiento.md:3-5`,
  plantilla de D-01.

## Gobierno

- Esta constitución prevalece sobre cualquier otra práctica del repositorio, salvo la intención.
- **Enmiendas:** por PR a `main`, con la regla nueva y su fuente; versión semántica (MAJOR si se quita o se redefine
  una regla, MINOR si se agrega una, PATCH si solo cambia la redacción). Cada enmienda se propaga a las specs, planes
  y tareas que la tocan y se anota con su fecha aquí abajo.
- **Revisión de cumplimiento:** cada plan lleva su verificación de la constitución; cada PR responde "¿por qué, y qué
  se descartó?".

**Versión:** 1.0.0 · **Fecha:** 2026-10-29 · **Ratificación:** al integrarse a `main` por PR (la decide Carlos) ·
**Última enmienda:** ninguna.
