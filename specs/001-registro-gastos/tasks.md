---
descripcion: "Tareas de lo que falta del registro de gastos"
---

# Tareas: lo que falta del registro de gastos

**Entrada**: [`plan.md`](plan.md) (F-01 a F-19), [`spec.md`](spec.md) y [`prueba-del-viernes.md`](prueba-del-viernes.md).

**Requisitos previos**: `plan.md` y `spec.md`; `research.md` como procedencia.

**Pruebas**: la constitución pide una prueba por escenario y por invariante (bloque 4), así que cada tarea de
código lleva la suya, escrita primero y vista fallar cuando corrige un defecto.

**Organización**: solo lo que falta, agrupado por historia para que cada una se pueda cerrar y probar sola. Las
historias que no aparecen (US1, US7, US10) no tienen trabajo pendiente.

## Formato: `[Id] [P?] [Historia] Descripción`

- **[P]**: se puede hacer en paralelo (archivos distintos, sin dependencias).
- **[Historia]**: a qué historia sirve (US2, US3...); las transversales no la llevan.
- Cada tarea dice su archivo y su origen (`F-NN` del plan, `O-NN` de la prueba del viernes).

## Convenciones de rutas

Módulos `dominio/`, `datos/`, `ui/`, `app/android/` en la raíz del repositorio; pruebas en
`dominio/src/commonTest/kotlin/com/owito/bolsillo/dominio/`, `datos/src/jvmTest/kotlin/com/owito/bolsillo/datos/` y
`ui/src/jvmTest/kotlin/com/owito/bolsillo/ui/`.

---

## Fase 1: Decisiones que destraban

**Propósito**: las respuestas que bloquean tareas de las fases siguientes. Son de Carlos o del Grupo 7; no se
escribe código hasta tenerlas.

- [ ] T001 Decidir el respaldo y la copia de seguridad del sistema con el Grupo 7 y anotarlo en `specs/001-registro-gastos/intencion.md` (duda 4) y en `descubrimiento.md` (F-06, FR-036, O-13)
- [ ] T002 [P] Confirmar con el Grupo 7 los pesos enteros sin centavos y anotarlo en `intencion.md` (I-03) y en `descubrimiento.md` (F-13, FR-004, O-19)
- [ ] T003 [P] Decidir si Inicio muestra el estado del tope en "En qué se te va" o si pasa a los no objetivos de `spec.md` (F-05, D-52, O-11)
- [ ] T004 [P] Decidir la política de `versionCode` y cómo se firma y comparte el APK de la entrega del 24-nov (F-04, O-15, `docs/PLAN.md:155`)
- [ ] T005 [P] Decidir qué ve la persona si la base no abre y enmendar el bloque 5 de `specs/constitucion.md` (versión 1.1.0) (F-18)

**Punto de control**: con T001 a T005 respondidas, `spec.md` queda sin `NEEDS CLARIFICATION` salvo el de I-08.

---

## Fase 2: Fundamentos

**Propósito**: lo que la prueba de regeneración y cualquier cambio futuro necesitan.

- [ ] T006 Escribir `specs/001-registro-gastos/contracts/dominio.md`: los tipos, casos de uso y puertos que importan `datos` y `ui` (29 símbolos), con sus firmas, invariantes y errores (F-07, O-02)
- [ ] T007 [P] Prueba de caracterización que falle si `BaseDeBolsillo.ARCHIVO` deja de ser `bolsillo.db` en `datos/src/jvmTest/kotlin/com/owito/bolsillo/datos/EsquemaTest.kt` (F-09, O-04)
- [ ] T008 [P] Declarar `applicationId`, el archivo de la base y `datos/schemas/` como capa lenta en `app/AGENTS.md` y `datos/AGENTS.md` (F-09, O-05)

**Punto de control**: el contrato del dominio existe y la capa lenta tiene prueba.

---

## Fase 3: Historia 8, datos solo en el teléfono (Prioridad: P1)

**Meta**: cerrar los escenarios 3 y 6 de US8 y la decisión del respaldo.

**Prueba independiente**: en el emulador, modo avión y reinicio con los datos de siempre.

- [ ] T009 [US8] Correr en el emulador `adb shell cmd connectivity airplane-mode enable`, registrar un gasto, ver el balance y volver a desactivarlo; resultado y captura en `descubrimiento.md` y en `evals.md` (F-01, O-14)
- [ ] T010 [US8] Con datos guardados, `adb reboot` y comparar el volcado de Inicio de antes y después (`uiautomator dump`); resultado en `descubrimiento.md` y en `evals.md` (F-01, I-01)
- [ ] T011 [US8] Según T001: declarar el respaldo de forma explícita en `app/android/src/androidMain/AndroidManifest.xml` y sostenerlo con una verificación como `verificarSinInternet` en `app/android/build.gradle.kts`; actualizar FR-036 en `spec.md` (F-06)

**Punto de control**: US8 queda con sus seis escenarios evaluados.

---

## Fase 4: Historia 9, apariencia de app de finanzas (Prioridad: P1)

**Meta**: cerrar el escenario 1 (360 dp) y el 10 (TalkBack) de US9.

**Prueba independiente**: la prueba a 360 dp en escritorio y el recorrido con TalkBack en el emulador.

- [ ] T012 [P] [US9] Prueba con `runDesktopComposeUiTest(360, 640)` que compruebe que la tarjeta del saldo, con ingresos y gastos, queda dentro del lienzo sin desplazar, en `ui/src/jvmTest/kotlin/com/owito/bolsillo/ui/pantallas/PantallasTest.kt` (F-02, O-07)
- [ ] T013 [US9] Recorrido con TalkBack en el emulador por las cinco pantallas, las dos hojas y las confirmaciones; hallazgos en `descubrimiento.md`, cada defecto con su prueba de semántica (F-03, O-06)

**Punto de control**: US9 sin `❓ falta`.

---

## Fase 5: Historia 3, balance del mes (Prioridad: P1)

**Meta**: fijar el umbral de I-08 con una medición real.

- [ ] T014 [US3] Medir con `adb shell am start -W -n com.owito.bolsillo/com.owito.bolsillo.android.ActividadPrincipal` en el teléfono de pruebas (arranque en frío, al menos cinco veces) y anotar la serie en `descubrimiento.md` (F-12, O-18)
- [ ] T015 [US3] Con esa serie, fijar el umbral en `intencion.md` (I-08) y en SC-007 de `spec.md`, y quitar su `NEEDS CLARIFICATION` (F-12; depende de T014)

---

## Fase 6: Historias 1, 2 y 5, evaluaciones que faltan (Prioridad: P1 y P2)

- [ ] T016 [P] [US2] Caso con saldo 1.054.700 más un ingreso de 500.000 el 28 de octubre que da 1.554.700 en `dominio/src/commonTest/kotlin/com/owito/bolsillo/dominio/BalanceDelMesTest.kt` (F-11)
- [ ] T017 [P] [US5] Caso con Mercado 84.500 más 120.000 que da 204.500 en `dominio/src/commonTest/kotlin/com/owito/bolsillo/dominio/BalanceDelMesTest.kt` (F-11)
- [ ] T034 [P] [US1] Prueba que teclee el monto con un teclado físico (eventos de tecla sobre la línea del monto, `ui/src/commonMain/kotlin/com/owito/bolsillo/ui/componentes/Monto.kt:65`) y compruebe los dígitos, en `ui/src/jvmTest/kotlin/com/owito/bolsillo/ui/pantallas/PantallasTest.kt` (FR-008, spec US1 escenario 9)

---

## Fase 7: Historia 4, historial (Prioridad: P2)

- [ ] T018 [US4] Prueba de semántica que falle porque la descripción de un día que no es Hoy ni Ayer repite la fecha, en `ui/src/jvmTest/kotlin/com/owito/bolsillo/ui/pantallas/HistorialPorMesTest.kt` (F-10, O-09)
- [ ] T019 [US4] Corregir la descripción en `ui/src/commonMain/kotlin/com/owito/bolsillo/ui/componentes/Piezas.kt:625` hasta que T018 pase (F-10; depende de T018)

---

## Fase 8: Historia 6, topes (Prioridad: P3)

- [ ] T020 [US6] Según T003: diseñar el estado del tope en "En qué se te va" (mockup y contraste), construirlo con su prueba en `ui/src/jvmTest/kotlin/com/owito/bolsillo/ui/pantallas/TopesEnPantallaTest.kt`, o moverlo a los no objetivos de `spec.md` (F-05)

---

## Fase 9: Prueba de regeneración del dominio (paso 6)

**Propósito**: demostrar que `dominio` se borra y se regenera desde la spec. Sigue la sección F-08 de `plan.md`.

- [ ] T021 Crear el worktree `spec-driven/regenerar-dominio` desde `main` con esta spec integrada (F-08; depende de T006)
- [ ] T022 Borrar `dominio/src/commonMain/` en ese worktree y regenerarlo solo desde `intencion.md`, `specs/constitucion.md`, `spec.md`, `research.md` y `contracts/dominio.md`, sin leer el código borrado (F-08)
- [ ] T023 Correr `./gradlew :dominio:jvmTest :datos:jvmTest :ui:jvmTest --rerun-tasks --no-daemon --console=plain` sin tocar las pruebas y contar los casos desde los XML (F-08)
- [ ] T024 Anotar en `descubrimiento.md` qué le faltó a la spec o al contrato, corregir ese artefacto y repetir T022 y T023 hasta que pasen los 203 casos (F-08)

---

## Fase 10: Limpieza y transversales

- [ ] T025 [P] Aplicar la política de T004 en `app/android/build.gradle.kts:41` y dejar el APK de la entrega instalable encima de la anterior (F-04; depende de T004)
- [ ] T026 [P] Poner al día `README.md:10-13`, `docs/PLAN.md:20-21`, `docs/PLAN-PASO2-construir.md:5` y el comentario de `settings.gradle.kts:30`; marcar como históricas las capturas `specs/001-registro-gastos/capturas/cuenta-clara/historial-*.png` (F-14, O-17)
- [ ] T027 [P] Comprobar que cada cita RF-NN de los comentarios de `dominio/` y `ui/` y de `dominio/AGENTS.md` y `ui/AGENTS.md` coincide con la sección "Trazabilidad con el documento de diseño" de `spec.md` (F-14, O-01 resuelto)
- [ ] T028 [P] Migrar las pruebas de `ui/src/jvmTest` a `androidx.compose.ui.test.v2.runComposeUiTest` archivo por archivo, con `--rerun-tasks` en cada paso, hasta 0 avisos de obsolescencia (F-15, O-10)
- [ ] T029 [P] Prueba que compare el SHA-256 de los cuatro `.ttf` de `ui/src/commonMain/composeResources/font/` con los de D-30 (F-16, O-12)
- [ ] T030 [P] Escribir en `evals.md` los pasos de `adb` para Atrás del sistema, iconos de las barras al cambiar de tema y apertura única de la base, correrlos en el emulador y anotar el resultado (F-17, O-16)
- [ ] T031 Prueba de lo decidido en T005 (qué ve la persona si la base no abre) en `datos/src/jvmTest` o `ui/src/jvmTest` según dónde viva (F-18; depende de T005)
- [ ] T032 Actualizar el backlog fuera del repositorio: HU-002, HU-004 y HU-005 fuera de borrador, y `spec_lista` y `fr` en las diez HU (F-19, O-20)
- [ ] T033 Volver a correr las pruebas con `--rerun-tasks`, actualizar `evals.md` y revisar que `spec.md` no tenga drift contra el código antes de cerrar la funcionalidad

---

## Dependencias y orden de ejecución

### Entre fases

- **Fase 1 (decisiones)**: no depende de nada; bloquea T011, T020, T025 y T031.
- **Fase 2 (fundamentos)**: no depende de la fase 1; T006 bloquea la fase 9.
- **Fases 3 a 8 (historias)**: independientes entre sí; cada una puede cerrarse sola.
- **Fase 9 (regeneración)**: depende de T006 y de que esta spec esté integrada a `main`.
- **Fase 10**: T033 va al final; las demás pueden ir en cualquier momento.

### Dentro de cada historia

- La prueba va primero y se ve fallar cuando la tarea corrige un defecto (T018 antes de T019).
- Lo que necesita emulador (T009, T010, T013, T030) se agrupa en una sola sesión de emulador.

### Oportunidades en paralelo

- T002 a T005 en paralelo con T001.
- T007, T008, T012, T016, T017, T026 a T029 tocan archivos distintos.

---

## Notas

- Las tareas nacen sin marcar y se marcan al cerrarse con su evidencia (comando, captura o `archivo:línea`).
- Ninguna tarea cambia el comportamiento sin pasar antes por `spec.md`; si una tarea descubre algo nuevo, entra
  primero en `descubrimiento.md` y en la spec.
- Commits en Conventional Commits en español, sin trailers de atribución (`AGENTS.md:52`).
