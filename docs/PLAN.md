# Plan de trabajo: Bolsillo

App móvil de control de gastos personales sin conexión, para Android e iOS, con Kotlin Multiplatform.
Proyecto del Grupo 7 en Énfasis en Programación Móvil (Politécnico Grancolombiano, segundo bloque de
2026). "Bolsillo" es nombre de trabajo.

Marcas: ✅ verificado (con fuente) · 🟡 inferido (de qué) · ❓ no se sabe (y cómo averiguarlo).

## 1. Qué exige el curso

| Entrega | Fecha | Qué se sube |
|---|---|---|
| Foro de Ideación | ✅ publicado el 28-oct | sinopsis, 3 apps de referencia, objetivos SMART, justificación |
| Proyecto 1 (150 p) | 10-nov 11:55 p. m. | documento de diseño: justificación, objetivos, requisitos funcionales y no funcionales, flujo de navegación como diagrama, mockups o wireframes |
| Proyecto 2 (150 p) | 24-nov 11:55 p. m. | documento ajustado, `.zip` del proyecto, enlace de descarga del APK; navegación completa y al menos 70 % de los requisitos |
| Final + sustentación (200 p) | 8-dic 11:55 p. m. | documento final con conclusiones, APK, video de demostración, análisis de monetización y publicación |

Fuente: ✅ `poli-bloque2-material/PM_enunciado_proyecto.txt` (enunciado del curso) y fechas de Canvas
verificadas por API el 9-sep. Las tres entregas aún no tienen descripción ni rúbrica en Canvas (✅ API,
28-oct). ⚠ El enunciado dice "sobre el framework Ionic": el 28-oct se le pidió a la tutora aceptar
Kotlin Multiplatform (Canvas, conversación 52897203). ❓ Su respuesta.

## 2. Orden de trabajo: primero la intención, después la spec

Se sigue el modo `ciclo` de `/software-regenerativo` (regla desde el 15-oct-2026). Límites del libro
revisados: no hay certificación ni norma que exija la spec antes del código, el proyecto admite fallar
en desarrollo y la intención está escrita en el aporte del foro. Ningún límite aplica, así que la spec
se extrae después de construir.

| Paso | Qué | Cuándo | Sale cuando |
|---|---|---|---|
| 0. Gestión | Espacio `poli-pm-bolsillo` en `D:\gestion`, área "Programacion Movil" del proyecto ADS "Universidad"; épica y primeras HU con `requerimiento:` y `spec: specs/001-registro-gastos/` | al validar este plan | épica y HU en ADS |
| 1. Intención | `specs/001-registro-gastos/intencion.md` (este PR) | 28-oct | Carlos la revisa y resuelve las dudas ❓ |
| 1b. Diseño moderno | dirección visual validada por Carlos antes de programar pantallas (ver §2.2); sus mockups son los del Proyecto 1 | 29 a 31-oct | Carlos elige una dirección y quedan los tokens del tema |
| 2. Construir para descubrir | esqueleto KMP, dominio, almacenamiento local, las 5 pantallas navegables sin arte final, CI; bitácora `descubrimiento.md` con cada decisión, su porqué y lo descartado | 29-oct a 4-nov | la app corre en el emulador Android y las pruebas pasan en CI |
| 3. Evaluaciones durables | pruebas en la frontera de cada intención (I-01 a I-07) | junto con el paso 2 | ✅ en verde, con la salida del comando |
| 4. Prueba del viernes | auditar lo construido | 5-nov | lista de obstáculos con dueño |
| 5. Extraer la spec | Spec Kit: constitución, `spec.md` (Given-When-Then), `research.md` desde la bitácora | 5 a 7-nov | spec revisada, sin drift contra el código |
| Proyecto 1 | documento de diseño APA: justificación y objetivos del foro, requisitos sacados de la spec, diagrama de navegación de lo construido, wireframes = capturas sin arte final | 7 a 10-nov | el grupo lo revisa y un integrante lo sube |
| Proyecto 2 | navegación completa, al menos 70 % de los requisitos, APK y `.zip` | hasta 24-nov | APK instalado y probado en un teléfono Android |
| Final | 100 % de los requisitos, arte final (`/ui-con-caracter`, `/usabilidad`, `/accesibilidad`), video, monetización y publicación | hasta 8-dic | sustentación lista |
| 7. Cierre | evidencias y tiempos reales en cada HU de ADS | después de cada entrega | HU cerrada con evidencia |

El paso 6 (regenerar desde la spec en un worktree aparte) se hace solo para `dominio`, después del
Proyecto 2, si hay tiempo.

### 2.1 Historias de usuario (borrador para el paso 0)

Épica: **Bolsillo, control de gastos sin conexión** (Grupo 7, Programación Móvil). Aquí van en
Connextra y enlazadas a la intención. El Gherkin, la tabla INVEST y el work item se escriben en
`D:\gestion\poli-pm-bolsillo\backlog\historias\` al crear el espacio. Sin puntos: se miden tiempos reales.

| HU | Como / quiero / para | Intención | Pantalla |
|---|---|---|---|
| HU-01 | Como persona que gasta en el día a día, quiero registrar un gasto en máximo tres pasos, para anotarlo en el momento y no olvidarlo | I-03, I-05 | Registro |
| HU-02 | Como persona que recibe ingresos, quiero registrar un ingreso, para que el balance del mes sea real | I-03 | Registro |
| HU-03 | Como usuario, quiero ver el balance del mes apenas abro la app, para saber de un vistazo cómo voy | I-06, I-08 | Inicio |
| HU-04 | Como usuario, quiero revisar el historial de movimientos por mes, para encontrar en qué gasté | I-06 | Historial |
| HU-05 | Como usuario, quiero clasificar mis movimientos por categoría, para saber en qué se me va la plata | I-03 | Categorías |
| HU-06 | Como usuario que quiere controlarse, quiero fijar un tope mensual por categoría y ver cuándo lo paso, sin que me impida registrar | I-04, I-06 | Categorías |
| HU-07 | Como usuario, quiero ver un gráfico del mes por categoría, para entender mis gastos sin hacer cuentas | I-03, I-06 | Resumen |
| HU-08 | Como persona que cuida su privacidad, quiero que mis datos se queden solo en el teléfono y no se pierdan al cerrar o actualizar la app | I-01, I-02 | todas |

Fuera de las HU, como tareas de entrega: documento de diseño (10-nov), análisis de monetización y
publicación y video de demostración (8-dic). Las dudas ❓ de `intencion.md` pueden partir o sumar
historias (por ejemplo, editar y borrar movimientos, o exportar un respaldo).

### 2.2 Diseño moderno (paso 1b)

Se valida antes de programar pantallas, para no pulir dos veces. "Moderno" se vuelve concreto así:

1. **Insumos:** las 5 pantallas de las HU, las 3 apps de referencia del foro y la regla de no verse
   "de plantilla" (`/ui-con-caracter`), sin perder lo que exige `/usabilidad` (Nielsen y diseño para
   neurodivergencia) y `/accesibilidad` (WCAG 2.1 AA: contraste medido, objetivos táctiles de al menos
   48 dp, texto que respeta el tamaño de letra del sistema).
2. **Tres direcciones** distintas (paleta, tipografía, forma, densidad y movimiento), cada una
   aplicada a las mismas 2 pantallas clave (Inicio y Registro), en anchos reales de teléfono (360 y
   412 dp), en claro y oscuro.
3. **Carlos elige** una dirección o pide una mezcla. De ahí salen los tokens del tema (color, tipo,
   espaciado, radios, movimiento según `/motion-ui`) y los mockups de las 5 pantallas.
4. Los mockups se renderizan en local y se entregan como imágenes (sin publicar nada); sirven tal cual
   para la sección de mockups del Proyecto 1.

La dirección visual (paleta, tipografía, espaciado, componentes) es portable: si la tutora exige
Ionic, los mismos tokens pasan a variables CSS. Lo que no se porta es la implementación en Compose.

## 3. Arquitectura propuesta

| Decisión | Por qué | Descartado |
|---|---|---|
| Kotlin Multiplatform + Compose Multiplatform, interfaz compartida | una sola base de código para la lógica y la interfaz (objetivo 3); Compose para iOS es estable desde la 1.8.0 (JetBrains, 6-may-2025) | Ionic (lo pide el enunciado; queda como plan B, ver §6); interfaz nativa por plataforma (duplica las pantallas) |
| Targets: Android (se entrega), iOS (se compila y prueba en CI con macOS), escritorio JVM (solo para desarrollo rápido, no se entrega) | nadie del grupo tiene Mac confirmado (❓); el escritorio da un ciclo de prueba sin emulador, como en `owito-kmp` | iOS sin compilar nunca (incumpliría el objetivo 5 del foro) |
| Room KMP con SQLite empaquetado | la documentación oficial lo soporta en Android, iOS y JVM; ya probado en `owito-kmp` | archivos JSON (sin consultas ni migraciones); SQLDelight (otra herramienta que aprender) |
| Montos como `Long` de pesos enteros | I-03: sin redondeos | `Double` o `Float` |
| Fechas con zona `America/Bogota` para agrupar por mes | I-06 | agrupar en UTC |
| Inyección de dependencias manual (constructores) | app pequeña; una librería menos | Koin (sirve, pero no hace falta todavía) |
| Gráficos dibujados con `Canvas` de Compose | dos gráficos simples; sin dependencias ni licencias | librerías de gráficos (peso, compatibilidad con iOS por verificar) |
| Versiones de partida = las verificadas en `owito-kmp` (Kotlin 2.3.21, AGP 8.13.2, Compose Multiplatform 1.11.1, Room 2.8.4, KSP 2.3.11) | ya compilan juntas en esta máquina | Compose Multiplatform 1.12 (exige AGP 9 y Gradle 9, deuda conocida). 🟡 Se revisan con Context7 y Maven al empezar el paso 2 |

**Estructura (Context Architecture):** módulos por frontera de compilación y paquetes por dominio
adentro. La regla "el dominio no conoce la plataforma" queda como mecanismo: `dominio` no puede
importar Room ni Compose porque su módulo no los declara.

```
bolsillo/
  AGENTS.md                 guía para quien llegue sin contexto (humano o agente)
  dominio/                  Kotlin puro: movimientos, categorías, resumen (balance, topes); puertos
  datos/                    Room KMP: implementa los puertos del dominio
  ui/                       Compose compartido: inicio, registro, historial, categorías, resumen
  app/android/  app/ios/  app/escritorio/
  specs/001-registro-gastos/   intencion.md, descubrimiento.md, después spec.md y research.md
  docs/                     este plan y lo que necesite el documento de diseño
  .github/workflows/        CI
```

Cada módulo lleva su `AGENTS.md`: qué vive ahí, sus invariantes enlazadas a la prueba que las ancla y
qué no se hace.

## 4. Convenciones (las de los proyectos personales)

- Código, comentarios, pruebas y commits en español; nombres de tipo en español (`Movimiento`,
  `Categoria`, `Dinero`).
- Conventional Commits en español (`feat(registro): ...`); PR con contexto, cambios y verificación.
- Identidad `Carloswar <fgoguerra@gmail.com>`. Ninguna mención a herramientas de IA en commits, PR,
  código ni archivos versionados; la guía para agentes va en `AGENTS.md`.
- Un worktree por frente (`<frente>/<asunto>`) en `D:\proyectos\bolsillo-worktrees\`; `main` solo
  recibe PR; el merge lo decide Carlos.
- Context7 antes de usar una librería; validar antes y después de cada cambio; nada se reporta en
  verde sin haberlo corrido.
- Gotchas ya pagados en `owito-kmp`: `gradlew` con bit de ejecución y fin de línea LF; los targets de
  Apple se declaran solo si el host es macOS; los DAO de Room KMP son `suspend`; el CI usa
  `checkout@v7`, `setup-java@v6`, `setup-gradle@v6`; con Proton VPN puesto, Maven Central responde 403.

## 5. CI

- Job en Ubuntu en cada PR: pruebas de `dominio` y `datos` en JVM, compilación del APK de depuración y
  APK como artefacto.
- Job en macOS: pruebas de iOS en simulador y compilación del framework. En un repo privado los minutos
  de macOS cuentan con multiplicador (🟡 10x según la documentación de GitHub; ❓ cuántos minutos tiene la
  cuenta). Por eso corre solo a mano y al integrar a `main`.
- `concurrency` con `cancel-in-progress` y `timeout-minutes` en todos los jobs.

## 6. Plan B si la tutora exige Ionic

La intención (I-01 a I-06), las evaluaciones escritas como comportamiento y la spec no dependen del
framework. Con un "no", se reescribe la cáscara (pantallas y almacenamiento) en Ionic con Capacitor y
SQLite, y las mismas evaluaciones validan el reemplazo. Lo que se pierde es la implementación de la
interfaz, no los requisitos ni la dirección de diseño (§2.2).

## 7. Riesgos y preguntas abiertas

| | Riesgo o pregunta | Cómo se resuelve |
|---|---|---|
| ❓ | Respuesta de la tutora sobre Kotlin Multiplatform | bandeja de Canvas; Carlos avisa |
| ❓ | El enlace del APK debe abrirlo la tutora, y un release de un repo privado no se puede descargar sin acceso | decidir antes del 24-nov: carpeta pública de Drive o Firebase App Distribution |
| ❓ | Rol de Wilmer, Camily y Arneth; si se los invita al repo (falta su usuario de GitHub) | Carlos con el grupo |
| ❓ | Minutos de macOS disponibles en la cuenta | Settings, Billing de GitHub |
| 🟡 | Proton VPN bloquea Maven Central | desconectarlo o usar túnel dividido en la primera sincronización de Gradle |
| 🟡 | Integración Continua (mismo bloque, mismas fechas) pide un proyecto en GitHub con Docker y CI | decidir si este repo sirve también como caso de ese curso |
