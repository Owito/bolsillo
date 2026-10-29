# Evaluaciones: registro de gastos sin conexión

Una fila por escenario de aceptación de [`spec.md`](spec.md), por caso de borde y por los requisitos que se
verifican fuera de las pruebas. El estado solo se marca después de ejecutar:

- ✅ la prueba corrió y pasó en la corrida de esta fecha, o la captura citada muestra lo esperado (se abrió).
- ❌ se ejecutó y no da lo esperado.
- ❓ no se pudo ejecutar aquí (emulador, teléfono, TalkBack) o no hay evaluación; lleva el paso exacto que lo resuelve.

## Corrida del 2026-10-29

```sh
./gradlew :dominio:jvmTest :datos:jvmTest :ui:jvmTest --rerun-tasks --no-daemon --console=plain
```

`BUILD SUCCESSFUL`. Conteo leído de los XML de `*/build/test-results/jvmTest/` (atributos `tests`, `failures`,
`errors` y `skipped` de cada `testsuite`):

| Módulo | Clases | Casos | Fallos | Errores | Omitidos |
|---|---:|---:|---:|---:|---:|
| `dominio` | 12 | 94 | 0 | 0 | 0 |
| `datos` | 4 | 21 | 0 | 0 | 0 |
| `ui` | 13 | 88 | 0 | 0 | 0 |
| **Total** | **29** | **203** | **0** | **0** | **0** |

Por clase. `dominio`: AplicacionTest 1, BalanceDelMesTest 9, CorregirMovimientoTest 10, DineroTest 6, MesDeBogotaTest 6,
PorDiaTest 15, PropiedadesDeLasCorreccionesTest 4, PropiedadesDeLosTopesTest 2, PropiedadesDelDineroTest 5,
RegistrarMovimientoTest 6, TopesAlCorregirTest 11, TopesTest 19. `datos`: CorreccionesEnLaBaseTest 6, EsquemaTest 2,
MigracionTest 3, PersistenciaTest 10. `ui`: LogicaDeInterfazTest 15, CategoriaEnLaFilaTest 2, IconosTest 1,
EditarYBorrarTest 10, GraficoDelMesTest 9, HistorialPorMesTest 9, PantallasTest 12, RecrearLaActividadTest 1,
RegistroEnTresPasosTest 2, TopesEnPantallaTest 13, ContrasteTest 6, MarcoTest 2, TokensTest 6.

Al compilar las pruebas de `ui` salieron 60 avisos de API obsoleta (59 de `runComposeUiTest` y 1 de
`runDesktopComposeUiTest`); no fallan, quedan en `tasks.md` (T028).

Además se corrió:

```sh
./gradlew :app:android:assembleDebug :app:android:verificarSinInternetDebug --no-daemon --console=plain
aapt2 dump permissions app/android/build/outputs/apk/debug/android-debug.apk     # build-tools 36.0.0
bash scripts/metrica-codigo-comun.sh
gh run view 40945814306 -R Owito/bolsillo       # workflow iOS en main
gh run view 40945814458 -R Owito/bolsillo       # workflow CI en main
```

Las rutas de prueba son relativas a `dominio/src/commonTest/kotlin/com/owito/bolsillo/dominio/` (`dominio/`),
`datos/src/jvmTest/kotlin/com/owito/bolsillo/datos/` (`datos/`) y `ui/src/jvmTest/kotlin/com/owito/bolsillo/ui/` (`ui/`).

## Tabla de evaluaciones

| Id | Origen | Evaluación | Esperado | Real | Estado |
|---|---|---|---|---|---|
| E-001 | US1 · 1, FR-001 | `ui/pantallas/RegistroEnTresPasosTest.kt`, `unGastoSeRegistraEnTresInteraccionesYElBalanceCambia` | gasto guardado con tres interacciones desde Inicio; escribir el monto cuenta como una (D-19) | pasó; cuenta tocar Registrar, escribir "18500" y tocar Transporte (`RegistroEnTresPasosTest.kt:50-52`) | ✅ |
| E-002 | US1 · 2 | `dominio/BalanceDelMesTest.kt`, `unGastoSumaAlTotalDeGastosDelMes`; `ui/pantallas/RegistroEnTresPasosTest.kt`, `unGastoSeRegistraEnTresInteraccionesYElBalanceCambia` | gastos de octubre de 2.145.300 a 2.163.800 | pasaron | ✅ |
| E-003 | US1 · 3 | `ui/pantallas/PantallasTest.kt`, `sinMontoTocarUnaCategoriaNoGuardaYLoDice`; `dominio/DineroTest.kt`, `rechazaCero` | no guarda y dice que el monto debe ser mayor que cero | pasaron | ✅ |
| E-004 | US1 · 4 | `ui/LogicaDeInterfazTest.kt`, `elTecladoSoloAceptaPesosEnterosSinCerosALaIzquierda` y `elTecladoNoPasaDeDoceDigitos` | solo enteros, sin ceros a la izquierda, hasta doce dígitos | pasaron | ✅ |
| E-005 | US1 · 5 | `ui/pantallas/PantallasTest.kt`, `deshacerQuitaElMovimientoYDevuelveElBalance`; `dominio/RegistrarMovimientoTest.kt`, `deshacerBorraElMovimientoRecienRegistrado` | Deshacer quita el movimiento y devuelve el balance | pasaron | ✅ |
| E-006 | US1 · 6 | `ui/pantallas/PantallasTest.kt`, `cerrarElRegistroVuelveSinGuardar` | cerrar Registro no guarda | pasó | ✅ |
| E-007 | US2 · 1 | `ui/pantallas/RegistroEnTresPasosTest.kt`, `conElTecladoPropioTambienBastaElegirLaCategoriaParaGuardar` (principal: guarda y comprueba el tipo); complementaria `ui/pantallas/PantallasTest.kt`, `elSelectorCambiaElTituloYMarcaLaOpcionElegida` | guardado como ingreso | pasaron | ✅ |
| E-008 | US2 · 2 | ❓ falta un caso con las cifras; la regla: `dominio/PropiedadesDelDineroTest.kt`, `elBalanceEsIngresosMenosGastos` | saldo de 1.054.700 a 1.554.700 con un ingreso de 500.000 | la propiedad pasó; el caso con esas cifras no existe | ❓ T016 |
| E-009 | US2 · 3 | `ui/pantallas/HistorialPorMesTest.kt`, `listaLosMovimientosDelMesDelMasRecienteAlMasAntiguo`; captura `capturas/cuenta-clara/historial-texto-130-claro.png` | signo y palabra además del color | pasó; la captura muestra "Ingreso · 11:12" con "+" y "Gasto · 11:12" con "−" | ✅ |
| E-010 | US3 · 1 | `dominio/BalanceDelMesTest.kt`, `muestraIngresosGastosYSaldoDelMes`; `ui/pantallas/RegistroEnTresPasosTest.kt`, `unGastoSeRegistraEnTresInteraccionesYElBalanceCambia` | saldo 1.054.700 con ingresos 3.200.000 y gastos 2.145.300 | pasaron | ✅ |
| E-011 | US3 · 2 | `dominio/MesDeBogotaTest.kt`, `elGastoDeLaUltimaNocheDelMesCuentaEnEseMesYNoEnElSiguiente` | el gasto de las 11:30 p. m. del 31 queda en octubre | pasó | ✅ |
| E-012 | US3 · 3 | `ui/pantallas/PantallasTest.kt`, `unMesSinMovimientosMuestraSaldoCeroYElEstadoVacio`; `dominio/BalanceDelMesTest.kt`, `unMesSinMovimientosTieneSaldoCero` | saldo $ 0 e invitación a registrar | pasaron | ✅ |
| E-013 | US3 · 4 | `ui/pantallas/PantallasTest.kt`, `unSaldoNegativoSeMuestraConSuSigno`; `dominio/BalanceDelMesTest.kt`, `unSaldoNegativoConservaSuSigno` | saldo −120.000 con su signo | pasaron | ✅ |
| E-014 | US3 · 5, SC-007 | ❓ falta: `adb shell am start -W -n com.owito.bolsillo/com.owito.bolsillo.android.ActividadPrincipal` en el teléfono de pruebas | por debajo del umbral de I-08 | el umbral no existe (`NEEDS CLARIFICATION`); 🟡 la bitácora trae datos del emulador, no del teléfono | ❓ T014, T015 |
| E-015 | US4 · 1 | `ui/pantallas/HistorialPorMesTest.kt`, `listaLosMovimientosDelMesDelMasRecienteAlMasAntiguo` | del más reciente al más antiguo, con fecha, categoría y monto | pasó | ✅ |
| E-016 | US4 · 2 | `ui/pantallas/HistorialPorMesTest.kt`, `alCambiarDeMesSoloAparecenLosDeEseMes` | solo los de septiembre | pasó | ✅ |
| E-017 | US4 · 3 | `ui/pantallas/HistorialPorMesTest.kt`, `unMesSinMovimientosLoDice` | mensaje de mes sin movimientos | pasó | ✅ |
| E-018 | US4 · 4 | `ui/pantallas/HistorialPorMesTest.kt`, `elTotalDelDiaSeparaLoQueEntroDeLoQueSalioYSigueAlFiltro`; `dominio/PorDiaTest.kt`, `elDiaSumaPorSeparadoLoQueEntroYLoQueSalio` | entró y salió por separado, nunca el neto | pasaron | ✅ |
| E-019 | US4 · 5 | `ui/pantallas/HistorialPorMesTest.kt`, `laFlechaSiguienteNoPasaDelMesActual` | flecha siguiente deshabilitada en el mes actual | pasó | ✅ |
| E-020 | US4 · 6 | `ui/pantallas/HistorialPorMesTest.kt`, `elMesElegidoSeConservaAlCambiarDeSeccion` | el mes elegido sigue al cambiar de sección | pasó | ✅ |
| E-021 | US4 · 7 | `ui/pantallas/HistorialPorMesTest.kt`, `alAbrirLaAppDeNuevoVuelveAlMesActual` | vuelve al mes actual | pasó | ✅ |
| E-022 | US4 · 8 | `ui/pantallas/HistorialPorMesTest.kt`, `registrarDesdeUnMesAnteriorVuelveAlActualYMuestraElCambio`; `ui/LogicaDeInterfazTest.kt`, `registrarDesdeUnMesAnteriorVuelveAlActual` | registrar vuelve al mes actual | pasaron | ✅ |
| E-023 | US5 · 1 | captura `capturas/cuenta-clara/registro-claro.png` | las seis categorías disponibles en Registro | la captura muestra Mercado, Transporte, Servicios, Salud, Ocio y Otros con icono y nombre; ninguna prueba de interfaz las enumera en Registro | ✅ |
| E-024 | US5 · 2 | ❓ falta un caso con las cifras; la regla: `dominio/PropiedadesDelDineroTest.kt`, `laSumaPorCategoriaEsElTotalDeGastos` | Mercado suma 204.500 | la propiedad pasó; el caso con esas cifras no existe | ❓ T017 |
| E-025 | US5 · 3 | `dominio/PropiedadesDelDineroTest.kt`, `laSumaPorCategoriaEsElTotalDeGastos` | la suma por categoría es el total de gastos | pasó | ✅ |
| E-026 | US5 · 4 | `dominio/BalanceDelMesTest.kt`, `lasCategoriasSinGastosAparecenEnCeroYLosIngresosNoCuentan` | los ingresos no suman; las categorías sin gasto en cero | pasó | ✅ |
| E-027 | US6 · 1 | `dominio/TopesTest.kt` y `ui/pantallas/TopesEnPantallaTest.kt`, `avisaCuandoElGastoDelMesSuperaElTope` | Ocio en 236.000 de 200.000 | pasaron | ✅ |
| E-028 | US6 · 2 | `dominio/TopesTest.kt` y `ui/pantallas/TopesEnPantallaTest.kt`, `superarElTopeNuncaImpideRegistrar` | se guarda igual | pasaron | ✅ |
| E-029 | US6 · 3 | `dominio/TopesTest.kt` y `ui/pantallas/TopesEnPantallaTest.kt`, `elTopeSeCuentaPorMesCalendario` | 1 de noviembre: 0 de 200.000 | pasaron | ✅ |
| E-030 | US6 · 4 | `dominio/TopesTest.kt` y `ui/pantallas/TopesEnPantallaTest.kt`, `unaCategoriaSinTopeNoAvisa` | ningún aviso para Mercado | pasaron | ✅ |
| E-031 | US6 · 5 | `dominio/TopesTest.kt`, `tresGastosSeguidosPorEncimaDelTopeProducenUnSoloAviso`; `ui/pantallas/TopesEnPantallaTest.kt`, `tresGastosSeguidosPorEncimaDelTopeDanUnSoloAviso`; `dominio/PropiedadesDeLosTopesTest.kt`, `registrarSiempreGuardaYElAvisoSaleUnaSolaVezPorTopeYPorMes` | un solo aviso por tope y por mes | pasaron | ✅ |
| E-032 | US6 · 6 | `dominio/TopesTest.kt`, `subirElTopeReiniciaElAvisoDelMes` y `quitarElTopeYVolverAFijarloReiniciaElAvisoDelMes` | subir o volver a fijar reinicia el aviso | pasaron | ✅ |
| E-033 | US6 · 7 | `dominio/TopesTest.kt`, `bajarElTopeODejarloIgualConservaLaConstancia` | bajar o dejar igual no reinicia | pasó | ✅ |
| E-034 | US6 · 8 | `dominio/TopesTest.kt`, `deshacerElGastoQueDioElAvisoRetiraLaConstancia` | deshacer el gasto que avisó reinicia | pasó | ✅ |
| E-035 | US6 · 9 | `datos/PersistenciaTest.kt`, `elAvisoDelMesNoSeRepiteDespuesDeCerrarYReabrir` | la constancia sobrevive al cierre | pasó | ✅ |
| E-036 | US6 · 10 | `ui/pantallas/TopesEnPantallaTest.kt`, `guardarSinMontoNoGuardaYLoDice` | la hoja no guarda sin monto y dice por qué | pasó | ✅ |
| E-037 | US6 · 11 | `ui/pantallas/TopesEnPantallaTest.kt`, `losTextosDelAvisoNoCulpan` | ningún texto de culpa ni exclamación | pasó | ✅ |
| E-038 | US6 · 12 | `ui/pantallas/TopesEnPantallaTest.kt`, `enUnMesAnteriorSeComparaConElTopeDeHoyYLoDice` | compara con el tope de hoy y lo dice | pasó | ✅ |
| E-039 | US7 · 1 | `ui/pantallas/GraficoDelMesTest.kt`, `elGraficoMuestraElTotalYElPorcentajeDeCadaCategoria` | total y porcentaje de cada categoría | pasó | ✅ |
| E-040 | US7 · 2 | `ui/pantallas/GraficoDelMesTest.kt`, `losPorcentajesMostradosSumanCien` y `tresGastosIgualesTambienSumanCien`; `dominio/PropiedadesDelDineroTest.kt`, `losPorcentajesSumanCienYCadaUnoQuedaAMenosDeUnaDecima` | suman exactamente 100,0 % | pasaron | ✅ |
| E-041 | US7 · 3 | `ui/pantallas/GraficoDelMesTest.kt`, `elGraficoSeEntiendeSinDistinguirColores` | nombre, monto y porcentaje en texto | pasó | ✅ |
| E-042 | US7 · 4 | `ui/pantallas/GraficoDelMesTest.kt`, `unMesSinGastosNoMuestraUnGraficoVacio` | mensaje en lugar del gráfico | pasó | ✅ |
| E-043 | US7 · 5 | `ui/pantallas/GraficoDelMesTest.kt`, `elGastoDiaADiaAcumulaHastaHoyYLoDiceEnTexto`; `dominio/PorDiaTest.kt`, `elUltimoPuntoDeLaSerieEsElTotalDeGastosDelMes` | acumulado hasta hoy, con texto para el lector | pasaron | ✅ |
| E-044 | US7 · 6 | `ui/pantallas/GraficoDelMesTest.kt`, `lasBarrasCrecenUnaSolaVezAlEntrar` | las barras crecen una vez | pasó | ✅ |
| E-045 | US7 · 7 | `ui/pantallas/GraficoDelMesTest.kt`, `conQuitarAnimacionesLasBarrasAparecenCompletas` | completas con la escala en cero | pasó | ✅ |
| E-046 | US8 · 1 | `datos/PersistenciaTest.kt`, `loGuardadoSeLeeIgualDespuesDeCerrarYReabrirLaBase` y `cientosDeMovimientosGeneradosSobrevivenAlCierre` | los mismos movimientos tras cerrar y reabrir | pasaron | ✅ |
| E-047 | US8 · 2 (migración de la base) | `datos/MigracionTest.kt`, `conElAyudanteDeRoomLaV1MigraALaV2YValidaElEsquema` y `unaBaseArmadaConElSqlDelEsquema1SeAbreConLaVersion2SinPerderNada` | la base pasa de la versión 1 a la 2 sin perder nada; no es una instalación real en un teléfono (ver E-048) | pasaron | ✅ |
| E-048 | US8 · 2 en el teléfono | ❓ `adb install -r app/android/build/outputs/apk/debug/android-debug.apk` sobre una instalación con datos y `diff` del volcado de Inicio (`adb shell uiautomator dump`) | volcado idéntico | no se corrió hoy; 🟡 la bitácora lo reporta idéntico en S5, S10 y S11 (`descubrimiento.md:221`, `:765-771`, `:945-947`) | ❓ |
| E-049 | US8 · 3, SC-003 (0 peticiones) | ❓ falta: `adb shell cmd connectivity airplane-mode enable`, registrar un gasto, ver el balance, `adb shell cmd connectivity airplane-mode disable` | funciona igual sin conexión | nunca se corrió | ❓ T009 |
| E-050 | US8 · 4, FR-035, SC-003 (sin permiso de red) | `./gradlew :app:android:verificarSinInternetDebug`; `aapt2 dump permissions` | sin `INTERNET` | "I-02: el manifiesto final no declara INTERNET"; `aapt2` solo lista `com.owito.bolsillo.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` | ✅ |
| E-051 | US8 · 5 | `datos/MigracionTest.kt`, `unaBaseDeUnaVersionQueLaAppNoConoceNoSeBorra` | no se abre ni se borra | pasó | ✅ |
| E-052 | US8 · 6 | ❓ falta: con datos guardados, `adb reboot` y comparar el volcado de Inicio de antes y después | historial idéntico tras reiniciar | nunca se corrió | ❓ T010 |
| E-053 | US9 · 1 | ❓ falta a 360 dp: prueba con `runDesktopComposeUiTest(360, 640)`; captura `capturas/cuenta-clara/inicio-texto-130-claro.png` | tarjeta del saldo con ingresos y gastos sin desplazar a 360 dp | la captura (411 dp, letra al 130 %) muestra la tarjeta completa sin desplazar; a 360 dp no hay evidencia | ❓ T012 |
| E-054 | US9 · 2 | `ui/componentes/CategoriaEnLaFilaTest.kt`, `cadaCategoriaLlevaIconoNombreYColorEnClaro` y `cadaCategoriaLlevaIconoNombreYColorEnOscuro` | icono, nombre y color, en claro y en oscuro | pasaron | ✅ |
| E-055 | US9 · 3 | `ui/pantallas/GraficoDelMesTest.kt`, `elGraficoSeEntiendeSinDistinguirColores` | nombre, valor y porcentaje en texto | pasó | ✅ |
| E-056 | US9 · 4, FR-044, SC-009 | `ui/tema/ContrasteTest.kt`, `todoTextoDelTemaClaroLlegaACuatroComaCinco`, `todoTextoDelTemaOscuroLlegaACuatroComaCinco`, `losGraficosDelTemaClaroLleganATres`, `losGraficosDelTemaOscuroLleganATres` | texto ≥ 4,5:1 y gráficos ≥ 3:1 | pasaron | ✅ |
| E-057 | US9 · 5, SC-001 (con D-19) | `ui/pantallas/RegistroEnTresPasosTest.kt`, `unGastoSeRegistraEnTresInteraccionesYElBalanceCambia` | tres interacciones como antes del rediseño | pasó | ✅ |
| E-058 | US9 · 6, SC-010 | capturas `capturas/cuenta-clara/inicio-texto-130-claro.png`, `registro-texto-130-claro.png`, `historial-texto-130-claro.png`, `capturas/topes/categorias-texto-130-claro.png`, `capturas/historias/resumen-octubre-texto-130-claro.png`; `ui/tema/MarcoTest.kt`, `registrarYCadaDestinoMidenAlMenosCuarentaYOcho`; `ui/pantallas/EditarYBorrarTest.kt`, `conLetraAl130LaHojaYRegistroEnEdicionNoRecortan`; `ui/pantallas/TopesEnPantallaTest.kt`, `conLetraGrandeLosBotonesDelTopeQuedanALaDerecha` | sin recortes al 130 % y controles de 48 dp o más | las cinco capturas se abrieron y no muestran recortes en la parte visible; las tres pruebas pasaron | ✅ |
| E-059 | US9 · 7 | `ui/tema/MarcoTest.kt`, `elUltimoRenglonDelContenidoQuedaPorEncimaDelMuelle`; `ui/pantallas/PantallasTest.kt`, `enElHistorialLaUltimaFilaQuedaPorEncimaDeRegistrar` | nada tapado por Registrar ni la barra | pasaron | ✅ |
| E-060 | US9 · 8, FR-047 | `ui/pantallas/RecrearLaActividadTest.kt`, `despuesDeRecrearNingunaPantallaAbreDesplazada` | ninguna pantalla abre desplazada | pasó | ✅ |
| E-061 | US9 · 9, FR-043 | `ui/tema/TokensTest.kt` (6 métodos); `ui/componentes/IconosTest.kt`, `cadaSimboloDelSvgEstaEnLaAppConSusTrazos` | tema igual al JSON e iconos iguales al SVG | pasaron los 7 | ✅ |
| E-062 | US9 · 10 | ❓ falta: activar TalkBack en el emulador (`adb shell settings put secure enabled_accessibility_services com.google.android.marvin.talkback/com.google.android.marvin.talkback.TalkBackService` si la imagen lo trae, o desde Ajustes) y recorrer las cinco pantallas | cada control, monto y gráfico se anuncia | nunca se corrió | ❓ T013 |
| E-063 | US10 · 1 | `dominio/CorregirMovimientoTest.kt` y `ui/pantallas/EditarYBorrarTest.kt`, `corregirElMontoDeUnGasto` | queda en $ 15.800 y el saldo se recalcula | pasaron | ✅ |
| E-064 | US10 · 2 | `dominio/CorregirMovimientoTest.kt` y `ui/pantallas/EditarYBorrarTest.kt`, `cambiarLaCategoriaOElTipo` | Mercado con su fecha y su monto | pasaron | ✅ |
| E-065 | US10 · 3 | `dominio/CorregirMovimientoTest.kt` y `ui/pantallas/EditarYBorrarTest.kt`, `borrarSinConfirmacionYConDeshacer` | desaparece, saldo recalculado, aviso con Deshacer | pasaron | ✅ |
| E-066 | US10 · 4 | `dominio/CorregirMovimientoTest.kt` y `ui/pantallas/EditarYBorrarTest.kt`, `deshacerUnBorrado`; `datos/CorreccionesEnLaBaseTest.kt`, `borrarYDeshacerDevuelveLaFilaIdenticaAunqueSeReabraEnMedio` | vuelve idéntico | pasaron | ✅ |
| E-067 | US10 · 5 | `dominio/CorregirMovimientoTest.kt` y `ui/pantallas/EditarYBorrarTest.kt`, `laEdicionRespetaLasReglasDelDinero` | no guarda con monto vacío y lo explica | pasaron | ✅ |
| E-068 | US10 · 6 | `ui/pantallas/EditarYBorrarTest.kt`, `desdeInicioLaFilaAbreLaMismaHojaYLaConfirmacionQuedaEnInicio` | misma hoja desde Inicio | pasó | ✅ |
| E-069 | US10 · 7 | `ui/pantallas/EditarYBorrarTest.kt`, `cerrarLaHojaORegistroSinGuardarNoCambiaNada` | cerrar sin guardar no cambia nada | pasó | ✅ |
| E-070 | US10 · 8 | `dominio/TopesAlCorregirTest.kt`, `subirUnGastoDelMesQuePasaElTopeAvisaUnaSolaVez`; `ui/pantallas/EditarYBorrarTest.kt`, `subirUnGastoQueCruzaElTopeAvisaYBorrarUnoReiniciaElAviso` | avisa una sola vez | pasaron | ✅ |
| E-071 | US10 · 9 | `dominio/TopesAlCorregirTest.kt`, `corregirUnMesQueYaTerminoNoAvisaNiTocaLaConstanciaDelActual` | no avisa ni toca la constancia actual | pasó | ✅ |
| E-072 | US10 · 10 | `datos/CorreccionesEnLaBaseTest.kt`, `loEditadoSeLeeIgualDespuesDeCerrarYReabrir`; `dominio/CorregirMovimientoTest.kt`, `editarConservaElIdentificadorYElInstanteExacto` | mismo id e instante hasta el nanosegundo | pasaron | ✅ |
| E-073 | borde · 11:30 p. m. | `dominio/MesDeBogotaTest.kt`, `las1130PmDel31DeOctubreEnBogotaCaenEnOctubre`; `dominio/PorDiaTest.kt`, `elGastoDeLas1130PmDelUltimoDiaCaeEseDiaAunqueEnUtcYaSeaElSiguiente` | cae en su mes y en su día | pasaron | ✅ |
| E-074 | borde · cambio de mes y de año | `dominio/MesDeBogotaTest.kt`, `elUltimoInstanteDeOctubreEsDeOctubreYElSiguienteDeNoviembre` y `diciembreSigueConEneroDelAnioSiguienteYAlReves` | bordes exactos | pasaron | ✅ |
| E-075 | borde · montos límite | `dominio/DineroTest.kt` (6 métodos) | 0 y negativos rechazados; de 1 a 999.999.999.999 aceptados | pasaron los 6 | ✅ |
| E-076 | borde · justo en el tope | `dominio/TopesTest.kt`, `llegarJustoAlTopeNoAvisaYElSiguientePesoSi` | justo no avisa; un peso más sí | pasó | ✅ |
| E-077 | borde · tope bajo lo gastado | `dominio/TopesTest.kt`, `unTopeFijadoPorDebajoDeLoGastadoAvisaConElSiguienteGasto` | avisa con el siguiente gasto | pasó | ✅ |
| E-078 | borde · ingresos y tope | `dominio/TopesTest.kt`, `losIngresosNoCuentanNiAvisan` | no cuentan ni avisan | pasó | ✅ |
| E-079 | borde · tres gastos iguales | `ui/pantallas/GraficoDelMesTest.kt`, `tresGastosIgualesTambienSumanCien`; `dominio/BalanceDelMesTest.kt`, `tresTerciosSumanCienYElEmpateSeLoLlevaElPrimero` | 33,4; 33,3; 33,3 | pasaron | ✅ |
| E-080 | borde · reloj atrasado | `dominio/PorDiaTest.kt`, `siElRelojSeAtrasoLaSerieLlegaHastaElUltimoGastoParaQueCuadreElTotal` | la serie cuadra con el total | pasó | ✅ |
| E-081 | borde · mes con ingresos sin gastos | `dominio/PorDiaTest.kt`, `unMesSinGastosDaUnaSerieEnCeroAunqueHayaIngresos`; `ui/pantallas/GraficoDelMesTest.kt`, `unMesSinGastosNoMuestraUnGraficoVacio` | sin gráfico | pasaron | ✅ |
| E-082 | borde · id repetido | `dominio/RegistrarMovimientoTest.kt`, `unIdentificadorRepetidoEsUnError`; `datos/PersistenciaTest.kt`, `unIdentificadorRepetidoNoReemplazaLoGuardado` | error y no reemplaza | pasaron | ✅ |
| E-083 | borde · corregir lo que no existe | `dominio/CorregirMovimientoTest.kt`, `corregirUnMovimientoQueNoExisteEsUnErrorYNoCreaNada`; `datos/CorreccionesEnLaBaseTest.kt`, `actualizarUnoQueNoExisteEsUnErrorYNoCreaNada` | error y no crea | pasaron | ✅ |
| E-084 | borde · guardar sin cambios | `dominio/CorregirMovimientoTest.kt`, `guardarSinCambiosNoEscribeNada` | no escribe | pasó | ✅ |
| E-085 | borde · ingreso que pasa a gasto | `dominio/TopesAlCorregirTest.kt`, `unIngresoQuePasaAGastoYCruzaElTopeAvisa` | avisa | pasó | ✅ |
| E-086 | borde · descripción del día | ❓ falta: prueba de semántica sobre `MovimientosPorDia` con un día que no es Hoy ni Ayer | la descripción no repite la fecha | 🟡 el código la repite (`Piezas.kt:625` con `Formato.kt:80` y `:91`), como anotó D-41; no se ejecutó | ❓ T018 |
| E-087 | borde · claro y oscuro con la app abierta | ❓ `adb shell cmd uimode night yes` y `no` con la app abierta, captura de las barras del sistema | iconos de las barras siguen al tema | 🟡 la bitácora lo reporta corregido (D-24); no se corrió hoy | ❓ T030 |
| E-088 | borde · Atrás del sistema | ❓ `adb shell input keyevent KEYCODE_BACK` desde Registro, desde una sección y desde Inicio; la lógica de la pila la cubre `ui/LogicaDeInterfazTest.kt`, `atrasDesdeRegistroVuelveYDesdeInicioDejaSalir` | vuelve dentro de la app; solo desde Inicio sale | la prueba de la pila pasó; el cableado de Android no se corrió hoy (🟡 S5, `descubrimiento.md:222`) | ❓ T030 |
| E-089 | FR-036 · respaldo | ❓ sin decisión; `aapt2 dump xmltree --file AndroidManifest.xml android-debug.apk` | según lo que decida el Grupo 7 | el manifiesto final no declara `allowBackup` ni reglas de respaldo | ❓ T001, T011 |
| E-090 | I-07, SC-008 | `bash scripts/metrica-codigo-comun.sh` | al menos 85 % en código común | 4.594 de 4.695 líneas: 97,8 % | ✅ |
| E-091 | I-07 en iOS | `gh run view 40945814306 -R Owito/bolsillo` (workflow iOS en `main`, `31b734c`) | el código común compila para iOS y las pruebas del dominio corren en el simulador | `success`, con el paso de pruebas y compilación en `success` | ✅ |
| E-092 | I-07, la app en iOS | ❓ no existe `app/ios`; verlo pediría un módulo de iOS y un Mac con Xcode | la interfaz corre en un iPhone o simulador | sin verificar; fuera del alcance de entrega (no objetivo de la spec) | ❓ |
| E-093 | CI en `main` | `gh run view 40945814458 -R Owito/bolsillo` | pruebas JVM y APK de depuración en verde | `success` en `31b734c` | ✅ |
| E-094 | US1 · 7, FR-003 | `dominio/RegistrarMovimientoTest.kt`, `registraUnGastoConElInstanteDelRelojYLoGuarda` y `elRelojDelSistemaVaAlMilisegundo` | el movimiento lleva el instante del reloj y el identificador nuevo | pasaron | ✅ |
| E-095 | US1 · 8, FR-008 | `ui/pantallas/RegistroEnTresPasosTest.kt`, `unGastoSeRegistraEnTresInteraccionesYElBalanceCambia` (`RegistroEnTresPasosTest.kt:51`); `ui/LogicaDeInterfazTest.kt`, `elMontoEscritoDeUnaVezSeQuedaConLosDigitos` | el monto escrito de una vez queda con sus dígitos y cuenta como una interacción | pasaron | ✅ |
| E-096 | US1 · 9, FR-008 | ❓ falta: prueba con eventos de tecla sobre la línea del monto (`Monto.kt:65`) | el teclado físico escribe el monto | sin prueba | ❓ T034 |
| E-097 | US4 · 9, FR-014 | `ui/pantallas/PantallasTest.kt`, `elHistorialAgrupaPorDiaConSuTotalYFiltra`; `dominio/PorDiaTest.kt`, `agrupaDelDiaMasRecienteAlMasAntiguoYDentroDelDiaTambien`; `ui/componentes/CategoriaEnLaFilaTest.kt`, `cadaCategoriaLlevaIconoNombreYColorEnClaro` | agrupado por día de Bogotá, cada fila con categoría, palabra, hora y monto con signo | pasaron | ✅ |
| E-098 | US4 · 10, FR-016 | `ui/pantallas/PantallasTest.kt`, `elHistorialAgrupaPorDiaConSuTotalYFiltra` | el filtro Gastos esconde los ingresos y el filtro Ingresos esconde los gastos | pasó | ✅ |
| E-099 | US6 · 13, FR-021 | `ui/pantallas/TopesEnPantallaTest.kt`, `fijarUnTopeDesdeLaHojaConElTecladoPropio` | Servicios queda con un tope de 500.000 | pasó | ✅ |
| E-100 | US6 · 14, FR-021 | `ui/pantallas/TopesEnPantallaTest.kt`, `ajustarEmpiezaConElTopeDeHoyYQuitarloVuelveASinTope` | ajustar a 900.000 y quitar vuelve a "Sin tope" | pasó | ✅ |
| E-101 | US10 · 11, FR-040 | `dominio/TopesAlCorregirTest.kt`, `deshacerLaEdicionODelBorradoDejaLaConstanciaComoEstaba`; `dominio/CorregirMovimientoTest.kt`, `deshacerUnaEdicionDevuelveElMovimientoIdentico`; `dominio/PropiedadesDeLasCorreccionesTest.kt`, `editarYDeshacerDejaTodoIgualConLasConstancias` y `borrarYDeshacerDejaLaListaIgual`; `datos/CorreccionesEnLaBaseTest.kt`, `deshacerUnaEdicionDejaLaFilaComoEstaba` | movimiento idéntico y constancia como estaba | pasaron | ✅ |
| E-102 | US10 · 12, FR-041 | `ui/pantallas/EditarYBorrarTest.kt`, `subirUnGastoQueCruzaElTopeAvisaYBorrarUnoReiniciaElAviso`; `dominio/TopesAlCorregirTest.kt`, `borrarUnGastoSinVolverAlTopeConservaLaConstancia` | borrar no muestra ningún aviso de tope | pasaron (cero avisos después de borrar) | ✅ |

## Resumen

| Estado | Filas |
|---|---:|
| ✅ | 88 |
| ❌ | 0 |
| ❓ | 14 |
| **Total** | **102** |

Los ❓ son: E-008 y E-024 (cifras de HU-002 y HU-005), E-014 (umbral de I-08), E-048, E-049 y E-052 (instalar encima,
modo avión y reinicio en el teléfono), E-053 (360 dp), E-062 (TalkBack), E-086 (descripción del día), E-087 y E-088
(barras y Atrás en Android), E-089 (respaldo sin decidir), E-092 (la app en iOS) y E-096 (teclado físico). Cada uno tiene su tarea en
`tasks.md`, salvo E-048 (se repite con la sesión de emulador de T009 y T010) y E-092 (fuera del alcance).

No hay ❌: ninguna evaluación ejecutada contradice la spec. E-086 se espera ❌ cuando exista su prueba (🟡 por el código).
