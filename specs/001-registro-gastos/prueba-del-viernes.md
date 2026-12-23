# Prueba del viernes: Bolsillo, registro de gastos sin conexión

Paso 4 del ciclo de software regenerativo (`docs/PLAN.md:37`): auditar lo construido antes de extraer la spec.
La pregunta por componente: si lo borramos hoy, ¿lo regeneramos para el viernes desde la intención
(`intencion.md`), la bitácora (`descubrimiento.md`) y las evaluaciones, sin coordinar cambios en los demás? Si
no, ¿qué estorba?

- **Base:** `main` en `31b734c`, auditado el 2026-10-29 en la rama `spec-driven/extraer-001`.
- **Marcas:** ✅ verificado (comando o `archivo:línea`) · 🟡 inferido (de qué, y qué lo confirmaría) · ❓ no se
  sabe (con el paso que lo averigua).
- **¿Se intentó el borrado real?** No. Este paso es la auditoría; el borrado real es el paso 6 (prueba de
  regeneración), previsto solo para `dominio` (`docs/PLAN.md:44-45`). Los veredictos se leen con ese descuento.

## Evidencia corrida para esta auditoría

| Qué | Comando | Resultado |
|---|---|---|
| Pruebas | `./gradlew :dominio:jvmTest :datos:jvmTest :ui:jvmTest --rerun-tasks --no-daemon --console=plain` | ✅ `BUILD SUCCESSFUL`; los XML de `*/build/test-results/jvmTest/` suman 203 casos, 0 fallos, 0 errores, 0 omitidos: dominio 94, datos 21, ui 88 |
| I-02 | `./gradlew :app:android:assembleDebug :app:android:verificarSinInternetDebug --no-daemon --console=plain` | ✅ `BUILD SUCCESSFUL` y "I-02: el manifiesto final no declara INTERNET (permisos: com.owito.bolsillo.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION)" |
| I-02 en el APK | `aapt2 dump permissions app/android/build/outputs/apk/debug/android-debug.apk` (build-tools 36.0.0) | ✅ solo `com.owito.bolsillo.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` |
| Respaldo del sistema | `aapt2 dump xmltree --file AndroidManifest.xml android-debug.apk` | ✅ el manifiesto final no trae `allowBackup`, `fullBackupContent` ni `dataExtractionRules`; `versionCode=1`, `targetSdkVersion=36` |
| I-07 | `bash scripts/metrica-codigo-comun.sh` | ✅ 4.594 de 4.695 líneas de Kotlin de producción en código común: 97,8 % (meta 85 %) |
| iOS en CI | `gh run view 40945814306 -R Owito/bolsillo` | ✅ workflow "iOS" en `main` (`31b734c`): `success`, con el paso "Pruebas del dominio en el simulador y compilación de datos y ui" en `success`. Es la primera corrida real (D-25 la dejaba ❓) |
| CI en `main` | `gh run view 40945814458 -R Owito/bolsillo` | ✅ `success` en `31b734c` |
| Capturas | se abrieron seis de las 50 capturas del emulador | ✅ ver la sección de obstáculos de la auditoría |

## Resumen

| Componente | Veredicto | Capa | Obstáculos propios |
|---|---|---|---|
| `dominio` | **Reemplazable**, por demostrar con el borrado real del paso 6 | rápida en código; sus reglas son lentas porque cambian por intención, no por implementación | 3 (O-01 resuelto) |
| `datos` | **Reemplazable si se conserva `datos/schemas/`**; el esquema exportado es capa lenta | lenta: el esquema y el archivo viven en los teléfonos instalados | 2 |
| `ui` (pantallas) | **Parece reemplazable** | rápida | 6 |
| tema y tokens (`ui/.../tema`) | **Reemplazable** | rápida: la fuente es `docs/diseno/tokens/cuenta-clara.json` | 1 |
| `app/android` | **Parece reemplazable** | lenta en sus identificadores (`applicationId`, archivo de la base, `versionCode`) | 4 |

**Candidato a la prueba de regeneración (paso 6): `dominio`.** Es el único componente con intención escrita,
frontera declarada como mecanismo, evaluaciones en la frontera que además corren en otra plataforma (simulador
de iOS en CI) y oráculos escritos aparte de la implementación. Lo que le falta antes del paso 6 es el
obstáculo O-02: su contrato público escrito fuera del código.

## `dominio`

### Contrato que promete hoy

- ✅ Entradas y salidas: tipos `Dinero`, `Movimiento`, `Categoria`, `TipoDeMovimiento`, `Mes`, `Tope`, `AvisoDado`,
  `EstadoDelTope`, `Registro`, `Edicion`, `Borrado`, `BalanceDelMes`, `TotalPorCategoria`, `ResumenDelMes`,
  `MovimientosDelDia`, `GastoAcumulado`; casos de uso `RegistrarMovimiento`, `ConsultarMes`, `FijarTope`,
  `CorregirMovimiento`; puertos `RepositorioDeMovimientos`, `RepositorioDeTopes`, `Reloj`, `GeneradorDeIds`
  (`dominio/src/commonMain/kotlin/com/owito/bolsillo/dominio/`). `datos` y `ui` importan 29 símbolos distintos del
  paquete
  (`grep -rh "import com.owito.bolsillo.dominio" datos/src ui/src | sort -u`).
- ✅ Invariantes: monto entero de 1 a 999.999.999.999 (`Dinero.kt:17-18`, `:25`); mes y día siempre en
  America/Bogota, sin zona como parámetro (`Mes.kt:19-22`, D-11); registrar guarda antes de mirar el tope
  (`Casos.kt:30-31`); la regla del aviso vive una sola vez (`Correcciones.kt:104`, `AvisosDeTope` interna).
- ✅ Errores: `require` con mensaje en español (`Dinero.kt:17-18`, `Movimiento.kt:39`, `Mes.kt:27`); corregir un
  movimiento que no existe es un error (`Puertos.kt:19-23`).
- ✅ Rendimiento: puertos síncronos a propósito (`Puertos.kt:10`, D-20). ❓ Nadie depende de un tiempo medido:
  I-08 no tiene umbral.
- ✅ Datos que posee: ninguno; los puertos los implementa `datos`.

### Primitivos

| Primitivo | Estado | Evidencia |
|---|---|---|
| Intención | ✅ | `intencion.md:13-40` (I-01 a I-04) e I-06 (`:51-56`); las pruebas de `dominio/src/commonTest` anclan cada invariante |
| Compilación | ✅ | `dominio/build.gradle.kts:29-34`: el módulo no declara Room, Compose ni corrutinas; solo `kotlinx-datetime` como `api` (D-13) |
| Evaluaciones | ✅ | 94 casos en `dominio/src/commonTest`, en verde hoy; escenarios de HU uno por prueba (D-40, D-51, D-60) y propiedades con semilla 20261029 contra reglas escritas aparte (`PropiedadesDeLosTopesTest`, `PropiedadesDeLasCorreccionesTest`); corren también en el simulador de iOS (run 40945814306). Mutaciones comprobadas a mano en D-45 y D-53 |
| Procedencia | ✅ | cada número tiene su porqué (D-07 doce dígitos, D-10 restos mayores, D-43 cruce estricto, D-46 porcentaje entero); las citas RF-05, RF-07, RF-08 y RF-09 del código (`Tope.kt:6`; `PorDia.kt:8`, `:30`; `Correcciones.kt:41`) son las de la Tabla 3 del documento de diseño de la Entrega 1, fuera del repositorio, y `spec.md` las traza a sus FR (O-01, resuelto) |
| Ritmo | ✅ | capa rápida: sin datos propios; lo lento son sus reglas, que entran por `intencion.md` |
| Borrado | ✅ | los dependientes son `datos` (5 archivos) y `ui` (25 archivos); una dependencia rota se ve al compilar porque son tipos de Kotlin |
| Compactación | ✅ | no arrastra formatos viejos; `ConsultarMes` y los repositorios en memoria se usan en pruebas y en `ui` |

### Dependencias (radio de impacto)

| Tipo | Quién depende | Evidencia | ¿Cómo nos enteraríamos? |
|---|---|---|---|
| Interfaz | `datos`, `ui` | 29 símbolos importados | compilación de `:datos` y `:ui` |
| Comportamiento | `ui` (aviso del tope, deshacer), `datos` (contrato del repositorio en memoria) | `PersistenciaTest.seComportaComoElRepositorioEnMemoria`, `TopesEnPantallaTest` | pruebas de `datos` y `ui` |
| Datos | ninguno directo; el slug de `Categoria` sí se persiste | `RegistrarMovimientoTest.losSlugsDeLasCategoriasSonEstablesYUnicos` | esa prueba |
| Operativa | ninguna | no hay servidor ni registros | no aplica |
| Humana | la persona que usa la app: saldo, aviso del tope | `intencion.md` | pruebas de `ui` y el emulador |

### Estado oculto

- ✅ `Reloj.SISTEMA` trunca al milisegundo (`Puertos.kt:65-66`) y `GeneradorDeIds.ALEATORIO` usa UUID
  (`Puertos.kt:75-76`): cubiertos por `RegistrarMovimientoTest.elRelojDelSistemaVaAlMilisegundo`.
- Ninguno más: el dominio no guarda nada.

### Obstáculos

1. **O-01** · procedencia · ✅ resuelto el 2026-10-29. RF-05, RF-07, RF-08 y RF-09 son los de la Tabla 3
   ("Requerimientos Funcionales", RF-01 a RF-11) del documento de diseño de la Entrega 1
   (`C:/Users/fgogu/poli-pm-proyecto1/Bolsillo_Proyecto1_Documento_de_diseno.docx`, generado por
   `build_proyecto1.py`, `TABLA_RF` en sus líneas 488 a 513). Como ese documento vive fuera del repositorio, la
   sección "Trazabilidad con el documento de diseño" de `spec.md` es su copia versionada: RF, FR, historia y HU.
   Dueño: Carlos.
2. **O-02** · frontera · el contrato público (29 símbolos que importan `datos` y `ui`) solo existe en el código →
   escribir `contracts/dominio.md` antes del paso 6; sin eso, regenerar obliga a adivinar nombres y firmas.
   Dueño: Carlos.
3. **O-03** · evaluación · las pruebas están en Kotlin contra esa API: sobreviven a otra implementación en
   Kotlin, no a otro lenguaje. Los escenarios de la spec (con su `Evaluación`) son la versión portable. Se acepta
   así para el paso 6. Dueño: Carlos.

## `datos`

### Contrato que promete hoy

- ✅ Implementa `RepositorioDeMovimientos` y `RepositorioDeTopes` con Room KMP y SQLite empaquetado
  (`RepositorioDeMovimientosRoom.kt`, `RepositorioDeTopesRoom.kt`); es dueño del esquema (versión 2: `movimiento` y
  `tope`, `BaseDeBolsillo.kt:29`).
- ✅ Invariantes: lo guardado se lee igual al reabrir (I-01); instante en dos columnas, segundos y nanosegundos
  (D-12); tipo y categoría como slugs; migración 1 a 2 escrita a mano y nunca destructiva
  (`BaseDeBolsillo.kt:53-68`, D-45); una base de versión desconocida no se abre ni se borra
  (`MigracionTest.kt:181`).
- ✅ Errores: `actualizar` de un id que no existe es un error y no crea nada (D-55); id repetido no reemplaza.
- ✅ Datos que posee: el archivo `bolsillo.db` (`BaseDeBolsillo.kt:38`) en la carpeta privada de la app
  (`BaseDeAndroid.kt:11`) y el esquema exportado en `datos/schemas/`.

### Primitivos

| Primitivo | Estado | Evidencia |
|---|---|---|
| Intención | ✅ | I-01 (`intencion.md:13-18`) y HU-008 |
| Compilación | ✅ | entidades y DAO `internal` (D-13); `room-runtime` como `api` porque las apps abren la base (`datos/build.gradle.kts:36-37`) |
| Evaluaciones | ✅ | 21 casos en `datos/src/jvmTest` sobre SQLite real en disco; `MigracionTest` valida contra `schemas/.../2.json` con `MigrationTestHelper`; contrato contra el repositorio en memoria |
| Procedencia | ✅ | D-09, D-12, D-13, D-44, D-45, D-55 |
| Ritmo | ✅ | capa lenta: el esquema vive en teléfonos instalados; un cambio exige versión, exportación y migración (D-45, `EsquemaTest`, `MigracionTest`) |
| Borrado | ⚠️ | si se borra el módulo con `schemas/`, se pierde el contrato con las bases ya instaladas: `schemas/` no se regenera desde la spec, se conserva |
| Compactación | ✅ | una sola migración; sin tablas sin uso |

### Estado oculto

- ✅ El nombre del archivo `bolsillo.db` (`BaseDeBolsillo.kt:38`): las tres pruebas de `datos` lo toman de la misma
  constante (`PersistenciaTest.kt:39`, `MigracionTest.kt:34`, `CorreccionesEnLaBaseTest.kt:35`), así que
  renombrarlo no rompería ninguna prueba y dejaría atrás los datos de cada teléfono.
- ✅ La apertura en Android (`BaseDeAndroid.kt:7-13`) no tiene prueba automática: se vio funcionar en el emulador
  (instalar encima en S5, S10 y S11, `descubrimiento.md:221`, `:765-771`, `:945-947`).

### Obstáculos

4. **O-04** · estado oculto · nada fija el nombre del archivo de la base → prueba de caracterización que exija
   `bolsillo.db` y una línea en la constitución que lo declare capa lenta. Dueño: Carlos.
5. **O-05** · frontera · `schemas/` es parte del contrato, no del código regenerable → declararlo en la
   constitución y en el plan del paso 6 (no se borra con el módulo). Dueño: Carlos.

## `ui` (pantallas, estado y piezas)

### Contrato que promete hoy

- ✅ Cinco pantallas (Inicio, Registro, Historial, Categorías, Resumen) más las hojas del tope y del movimiento
  (`ui/src/commonMain/kotlin/com/owito/bolsillo/ui/pantallas/`); ve el dominio y los puertos, nunca `datos`
  (`ui/build.gradle.kts:29`).
- ✅ Invariantes: I-05 en tres interacciones, nada tapado por Registrar, I-09 contraste e icono con nombre, un
  solo mes para toda la app, textos de topes sin culpa (`RegistroEnTresPasosTest`, `MarcoTest`, `ContrasteTest`,
  `CategoriaEnLaFilaTest`, `HistorialPorMesTest`, `TopesEnPantallaTest`).
- ✅ Estado en memoria a propósito: navegación, mes elegido, confirmación y movimiento en edición
  (`EstadoDeBolsillo.kt:92-104`; D-18, D-36, D-42).

### Primitivos

| Primitivo | Estado | Evidencia |
|---|---|---|
| Intención | ✅ | I-05, I-08, I-09 (`intencion.md:44-79`) y HU-001 a HU-010 |
| Compilación | ✅ | `ui/build.gradle.kts:29` solo declara `:dominio`; las apps cablean (`docs/PLAN-PASO2-construir.md:70-71`) |
| Evaluaciones | ⚠️ | 88 casos en `ui/src/jvmTest` con `runComposeUiTest` en escritorio; ubican nodos por 131 usos de marcas de prueba (`onNodeWithTag`) y 234 por texto o descripción: una interfaz regenerada debe conservar las marcas (`Marcas*`) o reescribir esas pruebas. Sin lector de pantalla real ni 360 dp para el saldo |
| Procedencia | ✅ | D-06, D-19, D-21, D-23, D-29 a D-42, D-46 a D-59 |
| Ritmo | ✅ | capa rápida |
| Borrado | ✅ | nadie importa `ui` salvo `app/android` y `app/escritorio` |
| Compactación | ⚠️ | 60 avisos de API obsoleta al compilar las pruebas (59 de `runComposeUiTest` y 1 de `runDesktopComposeUiTest`, contados en la salida del comando de pruebas) |

### Obstáculos

6. **O-06** · evaluación · TalkBack nunca se corrió (D-34, D-41, D-52, D-59, D-61); la semántica está probada, no
   oída → recorrido con TalkBack en el emulador. Dueño: Carlos.
7. **O-07** · evaluación · HU-009 "el saldo se ve primero, sin desplazar" a 360 dp no tiene prueba ni captura
   (`descubrimiento.md:993`) → prueba con `runDesktopComposeUiTest(360, 640)`. Dueño: Carlos.
8. **O-08** · evaluación · las 131 marcas de prueba son contrato de prueba no escrito → listarlas en el plan o
   preferir texto y semántica en pruebas nuevas. Dueño: Carlos.
9. **O-09** · defecto sin prueba · la descripción para el lector de un día que no es Hoy ni Ayer repite la fecha
   (D-41, D-52). 🟡 Sigue en el código: `Piezas.kt:625` concatena `Formato.tituloDeDia` ("Martes 27",
   `Formato.kt:86-93`) con `Formato.fechaLarga` ("martes 27 de octubre", `Formato.kt:80`); lo confirmaría una
   prueba de semántica sobre `MovimientosPorDia`. Dueño: Carlos.
10. **O-10** · compactación · migrar las pruebas a la API v2 (`androidx.compose.ui.test.v2.runComposeUiTest`); ojo:
    la v2 usa `StandardTestDispatcher` por defecto, según el mismo aviso. Dueño: Carlos.
11. **O-11** · evaluación · Inicio no muestra el estado del tope en "En qué se te va" (D-52) aunque la subtarea de
    HU-006 dice "Aviso en inicio y en categorías" (backlog, fuera del repo): decidir si entra o pasa a no
    objetivo. Dueño: Carlos.

## Tema y tokens

- ✅ Contrato: el tema es igual a `docs/diseno/tokens/cuenta-clara.json` (29 colores, 18 roles de Material 3, 8
  propios, 14 roles tipográficos, medidas y movimiento; D-31). `TokensTest` lee el JSON (`TokensTest.kt:19`),
  `ContrasteTest` calcula los pares desde el tema e `IconosTest` compara con el SVG (`IconosTest.kt:17`).
- ✅ Primitivos: intención I-09; compilación (una sola fuente, D-31); evaluaciones (`TokensTest` 6,
  `ContrasteTest` 6, `IconosTest` 1, `CategoriaEnLaFilaTest` 2, en verde hoy); procedencia D-29 a D-32 y
  `docs/diseno/cuenta-clara.md`; ritmo rápido; borrado: lo usan las pantallas; compactación: los tokens de las
  direcciones anteriores siguen en `docs/diseno/tokens/` como registro (`cuenta-clara.md:5-6`).
- ⚠️ Lo que no se regenera desde el JSON: los cuatro `.ttf` de Manrope (binarios con su SHA-256 en D-30) y las
  composiciones al 8, 14 y 18 % de los paneles (D-31, cubiertas por
  `ContrasteTest.losPanelesDeLaTarjetaSonLaComposicionQueMidioElDiseno`).

12. **O-12** · procedencia · ninguna prueba compara el SHA-256 de las fuentes empaquetadas con D-30 → script o
    prueba que lo haga. Dueño: Carlos. Prioridad baja.

## `app/android`

### Contrato que promete hoy

- ✅ Sin permiso `INTERNET`, verificado sobre el manifiesto final con cada `assemble` (`app/android/build.gradle.kts:63-99`).
- ✅ Abre la base una vez por proceso y arma las dependencias (`ActividadPrincipal.kt:22-27`); Atrás del sistema
  conectado a la navegación (`:40`); iconos de las barras que siguen al tema (`:45-51`, D-24).
- ✅ Identificadores: `applicationId = "com.owito.bolsillo"`, `versionCode = 1`, `versionName = "0.1.0"`
  (`app/android/build.gradle.kts:38-42`); `release` sin firma propia (`:50-54`).

### Primitivos

| Primitivo | Estado | Evidencia |
|---|---|---|
| Intención | ✅ | I-02 (`intencion.md:20-25`) |
| Compilación | ✅ | sin lógica de negocio (`docs/PLAN-PASO2-construir.md:70-71`) |
| Evaluaciones | ⚠️ | I-02 automática (tarea de Gradle, corrida hoy); lo demás solo se verificó a mano en el emulador (S5, S8 a S11); no hay pruebas instrumentadas (no existe `androidTest`) |
| Procedencia | ✅ | D-02, D-03, D-04, D-14, D-24 |
| Ritmo | ⚠️ | `applicationId`, nombre del archivo y `versionCode` son capa lenta y no están declarados como tal |
| Borrado | ✅ | nadie depende de `app/android` |
| Compactación | ✅ | 52 líneas no vacías en `ActividadPrincipal.kt` |

### Obstáculos

13. **O-13** · decisión sin registro · copia de seguridad del sistema: el manifiesto no declara `allowBackup`
    (✅ `aapt2 dump xmltree`), así que rige el valor por defecto de Android sin que nadie lo haya decidido (D-04,
    duda 4 de `intencion.md:101-102`). ❓ Qué copia Android por defecto con `targetSdkVersion=36` no se verificó en
    esta sesión; se averigua en la documentación de Auto Backup y con `adb shell bmgr backupnow com.owito.bolsillo`
    en el emulador. Dueño: Grupo 7 (lo lleva Carlos).
14. **O-14** · evaluación · HU-008 en modo avión nunca se corrió y reiniciar el teléfono tampoco
    (`descubrimiento.md:228-229`) → `adb shell cmd connectivity airplane-mode enable`, registrar un gasto, ver el
    balance; `adb reboot` y comparar el volcado de Inicio. Dueño: Carlos.
15. **O-15** · estado oculto · `versionCode` en 1 (D-52, D-61) y `release` sin firma: instalar encima funciona con
    `adb install -r`, pero la entrega del APK del 24-nov necesita una política de versión y un APK que la tutora
    pueda instalar (`docs/PLAN.md:155`). Dueño: Carlos.
16. **O-16** · evaluación · Atrás del sistema, iconos de las barras y apertura única de la base solo tienen
    verificación manual → pasos de `adb` en `evals.md`. Dueño: Carlos.

## Transversal

17. **O-17** · procedencia · documentos que ya no dicen la verdad: `README.md:10-13` ("En planeación");
    `docs/PLAN.md:20-21` (la respuesta de la tutora sigue ❓, resuelta en D-27); `docs/PLAN-PASO2-construir.md:5`
    (apunta a `final.json`, reemplazado en D-29); `settings.gradle.kts:30` dice "app/* -> ui -> datos -> dominio"
    cuando `ui` no depende de `datos` (`ui/build.gradle.kts:29`, `docs/PLAN-PASO2-construir.md:70`); las capturas
    `capturas/cuenta-clara/historial-*.png` muestran el total del día como neto ("− $ 56.200"), anterior a D-35.
    Dueño: Carlos.
18. **O-18** · intención · I-08 sin umbral; hay datos del emulador, no del teléfono (1.501 a 11.118 ms de
    `TotalTime`, `descubrimiento.md:224-227`, `:776-777`, `:961-962`). Dueño: Carlos con el teléfono de pruebas.
19. **O-19** · intención · pesos enteros sin centavos sigue sin confirmar con el grupo (`intencion.md:31-33`,
    `descubrimiento.md:235`). Dueño: Grupo 7 (lo lleva Carlos).
20. **O-20** · humana · el backlog fuera del repositorio sigue con HU-002, HU-004 y HU-005 en borrador y las HU
    sin `spec_lista` ni `fr` (`descubrimiento.md:746-747`, `:926-927`) → actualizarlo al cerrar este paso.
    Dueño: Carlos.

## 🧱 Obstáculos de la auditoría

- No se intentó el borrado real de ningún componente (es el paso 6). Los veredictos "Reemplazable" se calculan
  descontando eso.
- No se corrió el emulador ni un teléfono: lo que depende de ellos se toma de la bitácora (🟡 insumo, no hecho de
  esta sesión) y queda ❓ en `evals.md` con su paso.
- De las 50 capturas se abrieron seis (`cuenta-clara/registro-claro.png`, `cuenta-clara/registro-texto-130-claro.png`,
  `cuenta-clara/inicio-texto-130-claro.png`, `cuenta-clara/historial-texto-130-claro.png`,
  `topes/categorias-texto-130-claro.png`, `historias/resumen-octubre-texto-130-claro.png`); de las demás se usa lo
  que anota la bitácora.
- Durante la auditoría no se encontró dónde se definieron RF-05, RF-07, RF-08 y RF-09 (ni en el repositorio ni en
  su historial). ✅ Resuelto después: son los de la Tabla 3 del documento de diseño de la Entrega 1, leídos en
  `build_proyecto1.py:488-513` (O-01).
- Qué hace Android con el respaldo por defecto (O-13) no se verificó en esta sesión.
