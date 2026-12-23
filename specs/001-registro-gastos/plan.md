# Plan de implementación: lo que falta del registro de gastos

**Rama**: `spec-driven/extraer-001` | **Fecha**: 2026-10-29 | **Spec**: [`spec.md`](spec.md)

**Entrada**: la spec extraída, la prueba del viernes ([`prueba-del-viernes.md`](prueba-del-viernes.md)) y la tabla
"Estado de las historias al cerrar S11" (`descubrimiento.md:978-994`).

**Nota**: la app ya está construida (pasos 2 y 3 del ciclo). Este plan no repite lo hecho: cubre solo lo que falta
según la tabla de S11, los obstáculos de la prueba del viernes y los `❓ falta` y `NEEDS CLARIFICATION` de la spec.

## Resumen

De las diez historias, ocho están hechas y dos parciales (`descubrimiento.md:985-994`): HU-008 sin modo avión y
HU-009 sin el saldo a 360 dp. Además quedan tres decisiones de intención abiertas (respaldo, centavos, umbral de I-08),
un pendiente de diseño (estado del tope en Inicio), evaluaciones que solo existen a mano o no existen (TalkBack,
reinicio del teléfono, pasos de `app/android`), la capa lenta sin pruebas que la fijen, el contrato del dominio sin
escribir y la prueba de regeneración del dominio (paso 6). El enfoque: primero las decisiones que destraban, después
las evaluaciones que faltan, luego el contrato del dominio y la regeneración, y al final la limpieza.

## Contexto técnico

**Lenguaje y versión**: Kotlin 2.3.21 multiplataforma, JVM 17 (`gradle/libs.versions.toml:5`).

**Dependencias principales**: Compose Multiplatform 1.11.1 con Material 3, Room 2.8.4 con SQLite empaquetado 2.6.2,
`kotlinx-datetime` 0.7.1 (`gradle/libs.versions.toml:5-19`).

**Almacenamiento**: SQLite local con Room, esquema versión 2 (`movimiento` y `tope`), archivo `bolsillo.db` en la
carpeta privada de la app (`BaseDeBolsillo.kt:29`, `:38`).

**Pruebas**: `kotlin-test`; pruebas de interfaz de Compose en escritorio (`runComposeUiTest`); `room-testing` con
`MigrationTestHelper`; propiedades con semilla 20261029. Hoy: 203 casos en verde (dominio 94, datos 21, ui 88).

**Plataforma objetivo**: Android entregable (`minSdk` 26, `targetSdk` 36); iOS compilado y dominio probado en el
simulador en CI; escritorio solo para desarrollar.

**Tipo de proyecto**: app móvil multiplataforma, sin servidor.

**Metas de rendimiento**: I-08, tiempo hasta ver el balance; umbral `NEEDS CLARIFICATION` (spec, SC-007).

**Restricciones**: sin red ni permiso `INTERNET` (I-02); al menos 85 % de código común (I-07, hoy 97,8 %); registro en
tres interacciones (I-05).

**Escala**: una persona por teléfono, una base de pocos cientos de filas (supuesto de D-20), cinco pantallas y dos
hojas modales.

## Verificación de la constitución

*Compuerta: se revisa antes de empezar las tareas y otra vez antes de cerrar la funcionalidad.*

| Regla (`specs/constitucion.md`) | Lo construido | Evidencia | Lo toca este plan |
|---|---|---|---|
| Bloque 2, stack y versiones | ✅ cumple | `gradle/libs.versions.toml:5-19`; CI e iOS en verde en `31b734c` | no |
| I-01 nada se pierde | ✅ al cerrar, migrar e instalar encima; ❓ al reiniciar el teléfono | `PersistenciaTest`, `MigracionTest`; `descubrimiento.md:228` | sí: F-01 |
| I-02 sin red | ✅ manifiesto sin `INTERNET`; ❓ modo avión | `verificarSinInternetDebug` corrida hoy | sí: F-01, F-06 |
| I-03 el dinero cuadra | ✅ | `DineroTest`, `BalanceDelMesTest`, `PropiedadesDelDineroTest` | sí: F-11 (cifras de HU-002 y HU-005), F-13 |
| I-04 el tope no bloquea | ✅ | `TopesTest`, `PropiedadesDeLosTopesTest`, `TopesAlCorregirTest` | no |
| I-05 tres interacciones | ✅ | `RegistroEnTresPasosTest` | no |
| I-06 mes de Bogotá | ✅ | `MesDeBogotaTest`, `PorDiaTest` | no |
| I-07 código común | ✅ 97,8 % | `scripts/metrica-codigo-comun.sh` | no |
| I-08 balance primero | ❓ sin umbral | `intencion.md:64-68` | sí: F-12 |
| I-09 app de finanzas legible | ✅ contraste, icono y nombre, 130 %; ❓ 360 dp y TalkBack | `ContrasteTest`, `CategoriaEnLaFilaTest`, capturas al 130 % | sí: F-02, F-03 |
| Bloque 4, fronteras entre módulos | ✅ | `dominio/build.gradle.kts:29-30`, `ui/build.gradle.kts:29` | sí: F-07 (escribir el contrato del dominio) |
| Bloque 4, capa lenta (`schemas/`, `bolsillo.db`, `applicationId`) | ⚠️ declarada, sin prueba que la fije | `prueba-del-viernes.md` O-04, O-05 | sí: F-09 |
| Bloque 5, rastro técnico al usuario | ❓ `[POR DEFINIR]` | constitución, bloque 5 | sí: F-18 |
| Bloque 6, cero código sombra y fuente de la verdad | ✅ este plan solo trae lo que piden la spec y la auditoría | este documento | sí: todas las tareas citan su origen |

**Resultado de la compuerta**: pasa. Ninguna regla se viola; los ❓ y ⚠️ son trabajo de este plan, no excepciones.

## Qué falta

| Id | Qué | Origen | Depende de | Sale cuando |
|---|---|---|---|---|
| F-01 | HU-008 en modo avión y tras reiniciar el teléfono | `descubrimiento.md:228-229`, `:992`; spec US8 escenarios 3 y 6; O-14 | emulador | registrar y ver el balance en modo avión funciona igual, y el volcado de Inicio sale idéntico tras `adb reboot`; resultado y capturas en la bitácora |
| F-02 | HU-009: el saldo se ve sin desplazar a 360 dp | `descubrimiento.md:993`; spec US9 escenario 1; O-07 | nada | prueba en `runDesktopComposeUiTest(360, 640)` que comprueba saldo, ingresos y gastos dentro del lienzo sin desplazar, en verde |
| F-03 | Recorrido con TalkBack | D-34, D-41, D-52, D-59, D-61; spec US9 escenario 10; O-06 | emulador | las cinco pantallas, las dos hojas y las confirmaciones recorridas con TalkBack; hallazgos en la bitácora, cada defecto con su prueba |
| F-04 | `versionCode` y un APK que la tutora pueda instalar | D-52, D-61; O-15; `docs/PLAN.md:155` | decisión de Carlos | política de versión escrita y aplicada; APK de la entrega instalable encima de la anterior |
| F-05 | Estado del tope en Inicio ("En qué se te va") | D-52; O-11 | decisión de Carlos | o se diseña y se construye con su prueba, o pasa a los no objetivos de la spec |
| F-06 | Respaldo y copia de seguridad del sistema | spec FR-036 (`NEEDS CLARIFICATION`); D-04; O-13 | decisión del Grupo 7 | la decisión entra en `intencion.md` y en FR-036; el manifiesto la declara explícita y una prueba o tarea de Gradle la sostiene |
| F-07 | Contrato público del dominio escrito fuera del código | O-02 | nada | `contracts/dominio.md` con los tipos, casos de uso y puertos que importan `datos` y `ui`, sus firmas y sus invariantes |
| F-08 | Prueba de regeneración del dominio (paso 6) | `docs/PLAN.md:44-45`; prueba del viernes | F-07 | ver la sección siguiente |
| F-09 | Fijar la capa lenta con pruebas | O-04, O-05 | nada | una prueba falla si cambia el nombre del archivo de la base; `docs/PLAN.md` (sección 3) declara `applicationId`, archivo y `schemas/` como capa lenta |
| F-10 | La descripción de un día repite la fecha | D-41, D-52; O-09 | nada | prueba de semántica que falla con el código de hoy y pasa después del arreglo en `Piezas.kt:625` |
| F-11 | Escenarios de HU-002 y HU-005 con sus cifras | `descubrimiento.md:986`, `:989`; spec US2 escenario 2 y US5 escenario 2 | nada | casos con 1.054.700 + 500.000 = 1.554.700 y 84.500 + 120.000 = 204.500, en verde |
| F-12 | Umbral de I-08 | spec SC-007 (`NEEDS CLARIFICATION`); O-18 | teléfono de pruebas | medición con `am start -W` en el teléfono, umbral escrito en `intencion.md` y en SC-007 |
| F-13 | Pesos sin centavos | spec FR-004 (`NEEDS CLARIFICATION`); O-19 | Grupo 7 | respuesta del grupo anotada en `intencion.md` (I-03) y en la bitácora |
| F-14 | Documentos que ya no dicen la verdad | O-17 (O-01 resuelto) | nada | `README.md`, `docs/PLAN.md`, `docs/PLAN-PASO2-construir.md` y `settings.gradle.kts:30` al día; capturas viejas del Historial marcadas como históricas; las citas RF-NN del código coinciden con la trazabilidad de `spec.md` |
| F-15 | API obsoleta en las pruebas de `ui` | O-10 | nada | 0 avisos de obsolescencia al compilar las pruebas y las 88 de `ui` en verde |
| F-16 | Huella de las fuentes empaquetadas | O-12 | nada | una prueba compara el SHA-256 de los cuatro `.ttf` con D-30 |
| F-17 | Pasos manuales de `app/android` como evaluaciones repetibles | O-16 | emulador | Atrás del sistema, iconos de las barras al cambiar de tema y una sola apertura de la base, con sus pasos de `adb` y su resultado en `evals.md` |
| F-18 | Qué ve la persona si la base no abre | constitución, bloque 5 (`[POR DEFINIR]`) | decisión de Carlos | regla escrita en la constitución (enmienda MINOR) y su prueba |
| F-19 | Backlog fuera del repositorio al día | O-20 | esta spec integrada | HU-002, HU-004 y HU-005 fuera de borrador; `spec_lista` y `fr` llenos en las diez HU |

## Prueba de regeneración del dominio (F-08, paso 6)

- **Dónde:** worktree aparte (`spec-driven/regenerar-dominio`), desde `main` con esta spec ya integrada.
- **Entrada permitida:** `intencion.md`, `specs/constitucion.md`, `spec.md`, `research.md` y `contracts/dominio.md`.
  No se lee el código borrado (ni con `git show`): si el código viejo es el único que sabe qué es correcto, ese es el
  hallazgo.
- **Qué se borra:** `dominio/src/commonMain/`; se conservan `dominio/src/commonTest/`, `datos/` y `ui/`.
- **Oráculo:** `./gradlew :dominio:jvmTest --rerun-tasks` (94 casos), después `:datos:jvmTest :ui:jvmTest` (21 y 88)
  sin tocar esas pruebas, y el workflow de iOS a mano.
- **Sale cuando:** los 203 casos pasan con el dominio regenerado. Si no, se anota qué le faltó a la spec o al contrato,
  se corrige ese artefacto (nunca las pruebas) y se repite.
- **Límite:** es un experimento; el dominio regenerado no se integra a `main` sin que Carlos lo decida.

## Detalle de diseño que sostiene FR-027, FR-042 y FR-043

La spec dice el comportamiento; aquí queda cómo se ve hoy, para que un cambio de diseño no obligue a tocar los FR.

- **FR-027 (topes en Categorías):** con tope, "Llevas $ X de $ Y", el porcentaje y una barra hacia el tope en el color
  de la categoría; pasado el tope, la barra va en el rol `alerta` (naranja) con la marca del tope en `tinta`, y
  "$ N por encima del tope" en el contenedor de alerta; nunca en `fallo` (D-49, `TopesEnPantallaTest`). Piezas:
  `BarraDelTope` y `AvisoDeTope` (`Piezas.kt:277`, `:253`).
- **FR-042 (estructura de app de finanzas):** Inicio con la tarjeta del mes arriba (saldo, ingresos, gastos, cinta del
  avance del mes y candado "Guardado solo en este teléfono"), "Movimientos" agrupado por día con el icono de la
  categoría en un círculo de su tinte, la barra de navegación inferior con Inicio, Historial, Resumen y Categorías, y
  Registrar con la forma del botón flotante extendido anclado en el muelle de `MarcoDePantalla` (un `Scaffold` con el
  muelle como barra inferior), así que el contenido termina encima (D-32, `MarcoTest`,
  `docs/diseno/cuenta-clara.md:65`).
- **FR-043 (una sola definición del tema):** la definición es `docs/diseno/tokens/cuenta-clara.json`, de la dirección
  "Cuenta clara" (`docs/diseno/cuenta-clara.md`); el tema de Compose (`ColoresDeBolsillo`, `TipografiaDeBolsillo` con
  Manrope, `Medidas`, `Formas`, `Movimiento` y `TemaDeBolsillo`, en
  `ui/src/commonMain/kotlin/com/owito/bolsillo/ui/tema/`) la copia, y `TokensTest` la
  compara (D-30, D-31).

## Estructura del proyecto

### Documentación (esta funcionalidad)

```text
specs/
├── constitucion.md            # reglas del proyecto (versión 1.0.0)
└── 001-registro-gastos/
    ├── intencion.md           # paso 1: I-01 a I-09
    ├── descubrimiento.md      # paso 2: bitácora D-01 a D-61
    ├── prueba-del-viernes.md  # paso 4: auditoría por componente
    ├── spec.md                # paso 5: historias, FR, SC, no objetivos
    ├── research.md            # paso 5: decisiones por tema
    ├── plan.md                # este archivo: solo lo que falta
    ├── tasks.md               # tareas de este plan
    ├── evals.md               # estado de cada evaluación
    ├── contracts/
    │   └── dominio.md         # por crear (F-07)
    └── capturas/              # evidencia del emulador
```

No hay `data-model.md` (las entidades están en la spec y en `datos/schemas/`) ni `quickstart.md` (los comandos están en
`README.md:23-41`).

### Código fuente (raíz del repositorio)

```text
dominio/      Kotlin puro (commonMain) y sus pruebas (commonTest)
datos/        Room KMP; schemas/ con el esquema exportado (capa lenta); pruebas en jvmTest
ui/           Compose compartido: tema/, componentes/, pantallas/; pruebas en jvmTest
app/android/  la app que se entrega (APK) y la tarea de I-02
app/escritorio/  solo para desarrollar
scripts/      métrica de I-07
.github/workflows/  ci.yml (cada PR) e ios.yml (a mano y en main)
```

**Decisión de estructura**: la existente (`docs/PLAN.md:100-113`). Este plan no agrega módulos; F-07 agrega un documento y
F-08 trabaja en un worktree aparte.

## Seguimiento de complejidad

Sin violaciones de la constitución que justificar.

## Riesgos

| | Riesgo | Cómo se maneja |
|---|---|---|
| 🟡 | F-06 puede cambiar el manifiesto (respaldo) y tocar I-02 | la decisión entra primero por `intencion.md`; después FR-036, el manifiesto y su verificación |
| 🟡 | F-15 cambia el despachador de las pruebas (la API v2 usa `StandardTestDispatcher`) y puede volver inestables las que miden animación | migrar por archivo y correr `--rerun-tasks` en cada paso |
| ❓ | Teléfono de pruebas para F-12: cuál y cuándo | Carlos con el grupo |
| ❓ | Respuestas del Grupo 7 para F-06 y F-13 | Carlos con el grupo |
