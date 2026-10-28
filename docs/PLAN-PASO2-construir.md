# Plan del paso 2: construir para descubrir

Paso 2 del ciclo de `docs/PLAN.md` (con el paso 3, evaluaciones durables, en paralelo). Cubre las tres
historias del Sprint 01 y el armazón de navegación de las cinco pantallas, con la dirección visual final
(`docs/diseno/tokens/final.json`). Marcas: ✅ verificado · 🟡 inferido · ❓ por averiguar.

## 1. Qué sale y cuándo

- **Ventana:** 29-oct a 4-nov de 2026 (Sprint 01 cierra el 10-nov con el documento de diseño).
- **Historias:** HU-001 registrar un gasto en máximo tres pasos (ADS 578), HU-003 balance del mes al abrir
  (ADS 580), HU-008 datos solo en el teléfono y sin pérdidas (ADS 585).
- **Sale cuando:** en el emulador `Pixel_6_API_35` (✅ existe en esta máquina) se registra un gasto en tres
  pasos, el balance del mes cambia y los datos siguen ahí después de cerrar la app; las evaluaciones de
  I-01, I-02, I-03, I-05, I-06 e I-07 corren en verde en el CI; la bitácora `descubrimiento.md` está al día.
- **No entra:** HU-002, 004, 005, 006 y 007 (Sprints 02 y 03), el pulido final, la app de iOS completa (en
  este paso solo se compila el código común para iOS).

## 2. Decisión de versiones (a validar)

✅ Consultado en Maven Central y en el repositorio de Google el 28-oct-2026:

| Pieza | Vía A: la de `owito-kmp` (compila junta en esta máquina) | Vía B: estable hoy |
|---|---|---|
| Kotlin | 2.3.21 | 2.4.21 |
| Compose Multiplatform | 1.11.1 | 1.12.2 |
| Android Gradle Plugin | 8.13.2 (Gradle 8.14.3) | 9.4.1 (Gradle 9) |
| lifecycle (CMP) | 2.10.0 | 2.11.0 |
| Room / KSP | 2.8.4 / 2.3.11 | 2.8.5 / 2.3.12 |
| navegación (CMP) | ❓ la compatible con 1.11 (Context7 en S0) | 2.10.0 |

**Recomendación: vía A.** Compose Multiplatform 1.12 y lifecycle 2.11 exigen AGP 9, y AGP 9 registra su
propia extensión `kotlin` que choca con el plugin multiplataforma (gotcha 8 de `owito-kmp`, pagado con
horas). Con entregas el 10 y el 24-nov, descubrir el producto vale más que descubrir el toolchain. La
migración a la vía B queda como registro de decisión con condición: revisarla después del Proyecto 2.

## 3. Tajadas

Cada tajada es un commit (o varios) con su evaluación y su criterio de salida. Ninguna se da por cerrada
sin correr su prueba.

| | Qué | Evaluación | Sale cuando |
|---|---|---|---|
| S0 | Esqueleto Gradle: módulos `dominio`, `datos`, `ui`, `app/android`, `app/escritorio`; targets de iOS declarados solo si el host es macOS; `.gitattributes` con `gradlew` en LF y bit de ejecución; `AGENTS.md` en la raíz y por módulo; CI en Ubuntu (pruebas JVM + APK de depuración como artefacto) | el CI corre | CI en verde en el PR |
| S1 | Dominio en Kotlin puro: `Dinero` (pesos enteros, mayor que cero), `Movimiento` (gasto o ingreso, categoría, instante), `Categoria` (las seis del sistema), `Mes` en America/Bogota, `BalanceDelMes`; puertos síncronos | I-03 y I-06: propiedades (balance = ingresos menos gastos con datos generados; el 31 a las 11:30 p. m. de Bogotá cae en su mes) | pruebas en verde |
| S2 | Datos con Room KMP y SQLite empaquetado: esquema v1 exportado, repositorio que implementa el puerto, siembra de categorías idempotente | I-01: lo guardado se lee igual tras cerrar y reabrir la base; I-02: prueba que falla si el manifiesto final de Android declara `INTERNET` | pruebas en verde |
| S3 | Tema desde `final.json`: colores por rol en claro y oscuro (pliego, imprenta, señal, verde-alza, minio), Newsreader y JetBrains Mono en `.ttf` (los `.woff2` del diseño no sirven para Compose en Android 🟡), formas; la zona fija inferior (acción principal y navegación) como `Scaffold` | contraste de los pares del tema calculado en una prueba con la fórmula WCAG | prueba en verde |
| S4 | Pantallas: Inicio (saldo, ingresos, gastos, sello de guardado) y Registro (teclado propio, gasto o ingreso, categorías, guardar); navegación entre las cinco pantallas, con Historial, Categorías y Resumen mostrando datos reales sin pulir | I-05: prueba de interfaz que cuenta las interacciones de inicio a guardado (máximo 3) | prueba en verde |
| S5 | Corrida en el emulador: registrar, cerrar, reabrir, capturas | escenarios de HU-001, HU-003 y HU-008 vistos en pantalla | capturas en la bitácora |
| S6 | CI con macOS a mano (`workflow_dispatch`): compilar el código común para iOS y correr sus pruebas | el job corre | verde, o ❓ anotado si faltan minutos |
| S7 | I-07: métrica de código común (líneas en `commonMain` sobre el total), impresa por un script en el CI | el script corre | valor medido en la bitácora |

## 4. Evaluaciones durables (paso 3)

Escritas como comportamiento, para que sigan valiendo si la cáscara cambia (por ejemplo, si la tutora exige
Ionic):

| Intención | Prueba | Tipo | Corre en |
|---|---|---|---|
| I-01 nada se pierde | guardar, cerrar y reabrir la base: mismos movimientos | contrato | JVM (CI) |
| I-02 sin red | el manifiesto final no declara `INTERNET` | caracterización | Android (CI) |
| I-03 el dinero cuadra | monto mayor que cero; balance exacto con datos generados; la suma por categoría es el total | propiedad | JVM (CI) |
| I-04 el tope no bloquea | (Sprint 03, HU-006) | | |
| I-05 tres pasos | conteo de interacciones de inicio a guardado | interfaz | JVM (CI) |
| I-06 mes de Bogotá | bordes de medianoche y fin de mes | propiedad | JVM (CI) |
| I-07 código común | proporción de líneas comunes | métrica | CI |

## 5. Fronteras como mecanismo

- `dominio` no declara Room, Compose ni corrutinas: si alguien los importa, no compila.
- `datos` depende de `dominio`; `ui` depende de `dominio` y del puerto, no de Room; las apps cablean todo
  con inyección manual.
- Cada `AGENTS.md` dice qué vive en el módulo, sus invariantes con el enlace a la prueba que las ancla y
  qué no se hace ahí.

## 6. Ramas, PR y gestión

- Worktree `D:\proyectos\bolsillo-worktrees\app-descubrimiento-base`, rama `app/descubrimiento-base`,
  creada desde `diseno/direcciones-visuales`. PR en borrador apilado sobre el PR 2. Orden de integración
  (lo decide Carlos): PR 1, luego PR 2, luego este.
- Bitácora `specs/001-registro-gastos/descubrimiento.md` desde la primera decisión: supuestos que se
  cayeron, lo que empujó de vuelta, cada decisión con su porqué y lo descartado.
- ADS: al empezar S1, HU-001, HU-003 y HU-008 pasan a Active con `inicio_real`; al cerrar, evidencias y
  `cierre_real` (`cerrar-hu.ps1`).

## 7. Riesgos y preguntas

| | | Cómo se resuelve |
|---|---|---|
| ❓ | Respuesta de la tutora sobre Kotlin Multiplatform | bandeja de Canvas; las evaluaciones de §4 sobreviven a un cambio a Ionic |
| ❓ | Versión de la navegación de Compose Multiplatform compatible con 1.11.1 | Context7 y compilación en S0 |
| 🟡 | Proton VPN bloquea Maven Central cuando está conectado (el 28-oct respondió 200) | si una dependencia da 403, desconectarlo para sincronizar |
| ❓ | Minutos de macOS en la cuenta de GitHub | S6 a mano; si no alcanzan, se anota |
| 🟡 | Fuentes: Compose en Android necesita `.ttf` u `.otf` | traer los `.ttf` OFL de google/fonts con su licencia |
