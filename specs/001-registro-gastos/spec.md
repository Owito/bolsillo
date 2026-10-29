# Especificación de la funcionalidad: registro de gastos sin conexión

**Rama de la funcionalidad**: `001-registro-gastos` (extraída en `spec-driven/extraer-001`)

**Creada**: 2026-10-29

**Estado**: Borrador extraído de lo construido (paso 5 del ciclo); pasa a vigente cuando Carlos la revise

**Entrada**: no es un pedido nuevo. Sale de la intención (`intencion.md`, I-01 a I-09), de la bitácora
(`descubrimiento.md`, D-01 a D-61), de las historias HU-001 a HU-010 del backlog del proyecto y de las pruebas
corridas el 2026-10-29 (`./gradlew :dominio:jvmTest :datos:jvmTest :ui:jvmTest --rerun-tasks`: 203 casos, 0
fallos). Los criterios de aceptación son esas pruebas; la auditoría previa está en `prueba-del-viernes.md`.

## Intención y alcance

Bolsillo registra gastos e ingresos en pocos toques, los guarda solo en el teléfono y muestra cómo va el mes
(saldo, historial, categorías, topes y gráfico), sin cuentas, sin servidor y sin red. Lo que nunca debe pasar y lo
que la app garantiza está en `intencion.md`; las reglas de implementación, en `specs/constitucion.md`.

**Dónde están las evaluaciones.** Cada criterio dice `Evaluación:` con el archivo de prueba y el método, relativos
a estas raíces: `dominio/` = `dominio/src/commonTest/kotlin/com/owito/bolsillo/dominio/`, `datos/` =
`datos/src/jvmTest/kotlin/com/owito/bolsillo/datos/` y `ui/` = `ui/src/jvmTest/kotlin/com/owito/bolsillo/ui/`. Una
captura se cita con su ruta bajo `capturas/`. `❓ falta` quiere decir que ninguna prueba ni captura lo cubre.
El estado de cada evaluación está en `evals.md`.

## Escenarios de usuario y pruebas *(obligatorio)*

La prioridad sale del sprint de cada historia en el backlog: P1 = sprint 01, P2 = sprint 02, P3 = sprint 03.

| Historia | HU | Prioridad | Intención |
|---|---|---|---|
| US1 Registrar un gasto en máximo tres pasos | HU-001 | P1 | I-03, I-05 |
| US2 Registrar un ingreso | HU-002 | P2 | I-03 |
| US3 Ver el balance del mes al abrir la app | HU-003 | P1 | I-03, I-06, I-08 |
| US4 Revisar el historial por mes | HU-004 | P2 | I-06 |
| US5 Clasificar los movimientos por categoría | HU-005 | P2 | I-03 |
| US6 Tope mensual por categoría que avisa sin bloquear | HU-006 | P3 | I-04, I-06 |
| US7 Gráfico del mes por categoría | HU-007 | P3 | I-03, I-06 |
| US8 Datos solo en el teléfono y sin pérdidas | HU-008 | P1 | I-01, I-02 |
| US9 Verse y usarse como una app de finanzas personales | HU-009 | P1 | I-05, I-08, I-09 |
| US10 Editar o borrar un movimiento | HU-010 | P2 | I-01, I-03 |

Los escenarios marcados "(descubierto, D-NN)" no estaban en el Gherkin de la historia: salieron al construir y
tienen su prueba.

### Historia de usuario 1: Registrar un gasto en máximo tres pasos (Prioridad: P1)

**Como** persona que paga cosas pequeñas a lo largo del día, **quiero** registrar un gasto apenas lo hago, en
máximo tres pasos, **para** no olvidarlo y saber de verdad en qué se me va la plata.

**Por qué esta prioridad**: sin registro no hay nada que mostrar; es el hábito que la app protege (I-05).

**Prueba independiente**: con la app vacía, registrar un gasto desde Inicio y ver que el total de gastos cambia.

**Escenarios de aceptación**:

1. **Dado** que estoy en Inicio con las seis categorías disponibles, **Cuando** toco Registrar, escribo 18.500 y toco
   "Transporte", **Entonces** el gasto queda guardado en tres interacciones, sin pedirme más datos. Escribir el monto
   cuenta como una sola interacción, aunque con el teclado propio sean varias teclas: es la decisión D-19 de la
   bitácora, no una regla nueva.
   Evaluación: `ui/pantallas/RegistroEnTresPasosTest.kt`, `unGastoSeRegistraEnTresInteraccionesYElBalanceCambia`, que cuenta así las tres interacciones (`RegistroEnTresPasosTest.kt:50-52`: tocar Registrar, escribir "18500" de una vez y tocar Transporte).
2. **Dado** que el total de gastos de octubre de 2026 es 2.145.300 pesos, **Cuando** registro un gasto de 18.500 el
   28 de octubre, **Entonces** el total de gastos de octubre pasa a 2.163.800 pesos.
   Evaluación: `dominio/BalanceDelMesTest.kt`, `unGastoSumaAlTotalDeGastosDelMes`; `ui/pantallas/RegistroEnTresPasosTest.kt`, `unGastoSeRegistraEnTresInteraccionesYElBalanceCambia`.
3. **Dado** que no escribí un monto o lo dejé en cero, **Cuando** toco una categoría, **Entonces** no se guarda nada y
   la app dice que el monto debe ser mayor que cero.
   Evaluación: `ui/pantallas/PantallasTest.kt`, `sinMontoTocarUnaCategoriaNoGuardaYLoDice`; `dominio/DineroTest.kt`, `rechazaCero`.
4. **Dado** que estoy escribiendo el monto, **Cuando** uso el teclado del monto, **Entonces** solo acepta pesos
   enteros, sin coma decimal, sin ceros a la izquierda y de a lo sumo doce dígitos.
   Evaluación: `ui/LogicaDeInterfazTest.kt`, `elTecladoSoloAceptaPesosEnterosSinCerosALaIzquierda` y `elTecladoNoPasaDeDoceDigitos`.
5. (descubierto, D-06) **Dado** que acabo de registrar un gasto, **Cuando** toco "Deshacer" en la confirmación,
   **Entonces** el movimiento desaparece y el balance vuelve a como estaba.
   Evaluación: `ui/pantallas/PantallasTest.kt`, `deshacerQuitaElMovimientoYDevuelveElBalance`; `dominio/RegistrarMovimientoTest.kt`, `deshacerBorraElMovimientoRecienRegistrado`.
6. (descubierto, D-06) **Dado** que abrí Registro, **Cuando** lo cierro sin tocar una categoría, **Entonces** vuelvo
   a Inicio sin que se guarde nada.
   Evaluación: `ui/pantallas/PantallasTest.kt`, `cerrarElRegistroVuelveSinGuardar`.
7. (FR-003) **Dado** un reloj fijo y un generador de identificadores, **Cuando** registro un gasto, **Entonces** el
   movimiento guardado lleva el instante del reloj y el identificador nuevo.
   Evaluación: `dominio/RegistrarMovimientoTest.kt`, `registraUnGastoConElInstanteDelRelojYLoGuarda` y `elRelojDelSistemaVaAlMilisegundo`.
8. (FR-008, D-19) **Dado** que estoy en Registro, **Cuando** escribo el monto de una vez con la acción de accesibilidad
   de texto, **Entonces** el monto queda con sus dígitos y cuenta como una sola interacción.
   Evaluación: `ui/pantallas/RegistroEnTresPasosTest.kt`, `unGastoSeRegistraEnTresInteraccionesYElBalanceCambia` (`RegistroEnTresPasosTest.kt:51`); `ui/LogicaDeInterfazTest.kt`, `elMontoEscritoDeUnaVezSeQuedaConLosDigitos`.
9. (FR-008, D-19) **Dado** que estoy en Registro con un teclado físico, **Cuando** tecleo el monto, **Entonces** el monto
   queda con sus dígitos.
   Evaluación: ❓ falta (el código lo atiende en `Monto.kt:65`, pero ninguna prueba lo ejercita; T034).

---

### Historia de usuario 2: Registrar un ingreso (Prioridad: P2)

**Como** persona que recibe un sueldo o pagos ocasionales, **quiero** registrar mis ingresos, **para** que el
balance del mes muestre lo que de verdad me queda.

**Por qué esta prioridad**: sin ingresos el saldo solo baja; usa la misma pantalla que US1 con otro tipo.

**Prueba independiente**: registrar un ingreso y ver que el saldo sube y que la fila dice "Ingreso" con "+".

**Escenarios de aceptación**:

1. **Dado** que estoy en Registro, **Cuando** elijo "Ingreso", escribo el monto y toco una categoría, **Entonces** el
   movimiento queda guardado como ingreso y no como gasto.
   Evaluación: `ui/pantallas/RegistroEnTresPasosTest.kt`, `conElTecladoPropioTambienBastaElegirLaCategoriaParaGuardar` (guarda y comprueba que el tipo es ingreso). Complementaria: `ui/pantallas/PantallasTest.kt`, `elSelectorCambiaElTituloYMarcaLaOpcionElegida` (solo el selector).
2. **Dado** que el saldo de octubre de 2026 es 1.054.700 pesos, **Cuando** registro un ingreso de 500.000 el 28 de
   octubre, **Entonces** el saldo de octubre pasa a 1.554.700 pesos.
   Evaluación: ❓ falta un caso con estas cifras; la regla la cubre `dominio/PropiedadesDelDineroTest.kt`, `elBalanceEsIngresosMenosGastos`.
3. **Dado** que tengo un ingreso y un gasto registrados, **Cuando** los veo en una lista, **Entonces** cada uno
   muestra signo y palabra ("+" con "Ingreso", "−" con "Gasto") además del color.
   Evaluación: `ui/pantallas/HistorialPorMesTest.kt`, `listaLosMovimientosDelMesDelMasRecienteAlMasAntiguo`; captura `capturas/cuenta-clara/historial-texto-130-claro.png`.

---

### Historia de usuario 3: Ver el balance del mes al abrir la app (Prioridad: P1)

**Como** persona que quiere saber cómo va con su plata, **quiero** ver el balance del mes apenas abro la app,
**para** saber de un vistazo cuánto entró, cuánto salió y cuánto me queda.

**Por qué esta prioridad**: es lo primero que se ve (I-08) y lo que da sentido a registrar.

**Prueba independiente**: con movimientos guardados, abrir la app y leer saldo, ingresos y gastos del mes.

**Escenarios de aceptación**:

1. **Dado** que en octubre de 2026 tengo ingresos por 3.200.000 y gastos por 2.145.300 pesos, **Cuando** abro la app
   en octubre, **Entonces** veo un saldo de 1.054.700 pesos junto con los ingresos y los gastos del mes.
   Evaluación: `dominio/BalanceDelMesTest.kt`, `muestraIngresosGastosYSaldoDelMes`; `ui/pantallas/RegistroEnTresPasosTest.kt`, `unGastoSeRegistraEnTresInteraccionesYElBalanceCambia` (parte del saldo 1.054.700).
2. **Dado** que registré un gasto el 31 de octubre de 2026 a las 11:30 p. m. de Bogotá, **Cuando** consulto el
   balance de octubre, **Entonces** ese gasto está en octubre y no en noviembre.
   Evaluación: `dominio/MesDeBogotaTest.kt`, `elGastoDeLaUltimaNocheDelMesCuentaEnEseMesYNoEnElSiguiente`.
3. **Dado** que no he registrado nada en noviembre de 2026, **Cuando** abro la app en noviembre, **Entonces** veo un
   saldo de 0 pesos y una invitación a registrar el primer movimiento.
   Evaluación: `ui/pantallas/PantallasTest.kt`, `unMesSinMovimientosMuestraSaldoCeroYElEstadoVacio`; `dominio/BalanceDelMesTest.kt`, `unMesSinMovimientosTieneSaldoCero`.
4. **Dado** que mis gastos del mes superan mis ingresos en 120.000 pesos, **Cuando** abro la app, **Entonces** veo el
   saldo como menos 120.000 pesos, con su signo.
   Evaluación: `ui/pantallas/PantallasTest.kt`, `unSaldoNegativoSeMuestraConSuSigno`; `dominio/BalanceDelMesTest.kt`, `unSaldoNegativoConservaSuSigno`.
5. **Dado** que tengo movimientos guardados, **Cuando** abro la app en el teléfono de pruebas, **Entonces** el saldo
   del mes aparece dentro del umbral de SC-007.
   Evaluación: ❓ falta; el umbral no existe todavía (ver SC-007).

---

### Historia de usuario 4: Revisar el historial por mes (Prioridad: P2)

**Como** persona que quiere entender sus gastos, **quiero** ver mis movimientos agrupados por mes, del más reciente
al más antiguo, **para** encontrar en qué gasté.

**Por qué esta prioridad**: sin historial no se puede revisar ni corregir lo registrado.

**Prueba independiente**: con movimientos en dos meses, abrir el Historial y pasar de un mes al otro.

**Escenarios de aceptación**:

1. **Dado** que tengo tres movimientos en octubre de 2026, **Cuando** abro el historial de octubre, **Entonces** veo
   los tres, del más reciente al más antiguo, con fecha, categoría y monto.
   Evaluación: `ui/pantallas/HistorialPorMesTest.kt`, `listaLosMovimientosDelMesDelMasRecienteAlMasAntiguo`.
2. **Dado** que tengo movimientos en septiembre y en octubre de 2026, **Cuando** paso del historial de octubre al de
   septiembre, **Entonces** veo solo los movimientos de septiembre.
   Evaluación: `ui/pantallas/HistorialPorMesTest.kt`, `alCambiarDeMesSoloAparecenLosDeEseMes`.
3. **Dado** que no registré nada en agosto de 2026, **Cuando** abro el historial de agosto, **Entonces** veo un
   mensaje que dice que ese mes no tiene movimientos.
   Evaluación: `ui/pantallas/HistorialPorMesTest.kt`, `unMesSinMovimientosLoDice`.
4. (descubierto, D-35) **Dado** un día con un ingreso y varios gastos, **Cuando** veo su cabecera en el Historial,
   **Entonces** dice por separado lo que entró y lo que salió entre las filas visibles, nunca el neto.
   Evaluación: `ui/pantallas/HistorialPorMesTest.kt`, `elTotalDelDiaSeparaLoQueEntroDeLoQueSalioYSigueAlFiltro`; `dominio/PorDiaTest.kt`, `elDiaSumaPorSeparadoLoQueEntroYLoQueSalio`.
5. (descubierto, D-36) **Dado** que miro el mes actual, **Cuando** toco la flecha del mes siguiente, **Entonces** no
   avanza: la flecha está deshabilitada y dice que ese mes todavía no empieza.
   Evaluación: `ui/pantallas/HistorialPorMesTest.kt`, `laFlechaSiguienteNoPasaDelMesActual`.
6. (descubierto, D-36) **Dado** que elegí septiembre en el Historial, **Cuando** paso a Resumen o a Categorías,
   **Entonces** esas secciones muestran septiembre.
   Evaluación: `ui/pantallas/HistorialPorMesTest.kt`, `elMesElegidoSeConservaAlCambiarDeSeccion`.
7. (descubierto, D-36) **Dado** que dejé elegido un mes anterior, **Cuando** abro la app de nuevo, **Entonces** se
   muestra el mes actual.
   Evaluación: `ui/pantallas/HistorialPorMesTest.kt`, `alAbrirLaAppDeNuevoVuelveAlMesActual`.
8. (descubierto, D-37) **Dado** que miro un mes anterior, **Cuando** registro un movimiento, **Entonces** la app vuelve
   al mes actual y muestra el cambio.
   Evaluación: `ui/pantallas/HistorialPorMesTest.kt`, `registrarDesdeUnMesAnteriorVuelveAlActualYMuestraElCambio`; `ui/LogicaDeInterfazTest.kt`, `registrarDesdeUnMesAnteriorVuelveAlActual`.
9. (FR-014) **Dado** que tengo movimientos en varios días de octubre de 2026, **Cuando** abro el Historial, **Entonces**
   los veo agrupados por día de Bogotá, del más reciente al más antiguo, cada fila con su categoría, la palabra Gasto o
   Ingreso con la hora y el monto con signo.
   Evaluación: `ui/pantallas/PantallasTest.kt`, `elHistorialAgrupaPorDiaConSuTotalYFiltra`; `dominio/PorDiaTest.kt`, `agrupaDelDiaMasRecienteAlMasAntiguoYDentroDelDiaTambien`; `ui/componentes/CategoriaEnLaFilaTest.kt`, `cadaCategoriaLlevaIconoNombreYColorEnClaro`.
10. (FR-016) **Dado** que el mes tiene ingresos y gastos, **Cuando** elijo el filtro Gastos y después Ingresos,
    **Entonces** el Historial muestra solo los movimientos de ese tipo.
    Evaluación: `ui/pantallas/PantallasTest.kt`, `elHistorialAgrupaPorDiaConSuTotalYFiltra`.

---

### Historia de usuario 5: Clasificar los movimientos por categoría (Prioridad: P2)

**Como** persona que quiere ordenar sus gastos, **quiero** que cada gasto tenga una categoría y ver cuánto llevo en
cada una, **para** saber en qué se me va la plata.

**Por qué esta prioridad**: los topes (US6) y el gráfico (US7) se apoyan en los totales por categoría.

**Prueba independiente**: registrar gastos en dos categorías y ver el total de cada una en Categorías.

**Escenarios de aceptación**:

1. **Dado** que acabo de instalar la app, **Cuando** registro mi primer gasto, **Entonces** puedo elegir entre Mercado,
   Transporte, Servicios, Salud, Ocio y Otros.
   Evaluación: captura `capturas/cuenta-clara/registro-claro.png` (Registro con las seis, cada una con icono y nombre). Ninguna prueba de interfaz las enumera en Registro.
2. **Dado** que en octubre de 2026 registré dos gastos de Mercado por 84.500 y 120.000 pesos, **Cuando** veo las
   categorías de octubre, **Entonces** Mercado suma 204.500 pesos.
   Evaluación: ❓ falta un caso con estas cifras; la regla la cubre `dominio/PropiedadesDelDineroTest.kt`, `laSumaPorCategoriaEsElTotalDeGastos`.
3. **Dado** que en el mes tengo gastos en varias categorías, **Cuando** sumo los totales de todas las categorías,
   **Entonces** el resultado es igual al total de gastos del mes.
   Evaluación: `dominio/PropiedadesDelDineroTest.kt`, `laSumaPorCategoriaEsElTotalDeGastos`.
4. (descubierto, D-08) **Dado** que registré un ingreso con categoría, **Cuando** veo los totales por categoría,
   **Entonces** el ingreso no suma y las categorías sin gastos aparecen en cero.
   Evaluación: `dominio/BalanceDelMesTest.kt`, `lasCategoriasSinGastosAparecenEnCeroYLosIngresosNoCuentan`.

---

### Historia de usuario 6: Tope mensual por categoría que avisa sin bloquear (Prioridad: P3)

**Como** persona que quiere controlar un tipo de gasto, **quiero** fijar un tope mensual por categoría y ver cuándo
lo paso, **para** corregir a tiempo sin que la app me impida anotar.

**Por qué esta prioridad**: suma control, pero la app sirve sin topes; depende de los totales de US5.

**Prueba independiente**: fijar un tope, registrar un gasto que lo pase y ver el aviso y la tarjeta en Categorías.

**Antecedente común**: la categoría Ocio tiene un tope mensual de 200.000 pesos.

**Escenarios de aceptación**:

1. **Dado** que en octubre de 2026 llevo 190.000 pesos en Ocio, **Cuando** registro un gasto de Ocio por 46.000,
   **Entonces** la app muestra que Ocio va en 236.000 de 200.000 pesos.
   Evaluación: `dominio/TopesTest.kt`, `avisaCuandoElGastoDelMesSuperaElTope`; `ui/pantallas/TopesEnPantallaTest.kt`, `avisaCuandoElGastoDelMesSuperaElTope`.
2. **Dado** que en octubre ya superé el tope de Ocio, **Cuando** registro otro gasto de Ocio, **Entonces** el gasto se
   guarda igual que cualquier otro.
   Evaluación: `dominio/TopesTest.kt`, `superarElTopeNuncaImpideRegistrar`; `ui/pantallas/TopesEnPantallaTest.kt`, `superarElTopeNuncaImpideRegistrar`.
3. **Dado** que superé el tope de Ocio en octubre, **Cuando** consulto Ocio el 1 de noviembre sin gastos nuevos,
   **Entonces** Ocio va en 0 de 200.000 pesos.
   Evaluación: `dominio/TopesTest.kt`, `elTopeSeCuentaPorMesCalendario`; `ui/pantallas/TopesEnPantallaTest.kt`, `elTopeSeCuentaPorMesCalendario`.
4. **Dado** que Mercado no tiene tope, **Cuando** registro gastos de Mercado por cualquier valor, **Entonces** no
   aparece ningún aviso de tope para Mercado.
   Evaluación: `dominio/TopesTest.kt`, `unaCategoriaSinTopeNoAvisa`; `ui/pantallas/TopesEnPantallaTest.kt`, `unaCategoriaSinTopeNoAvisa`.
5. (descubierto, D-43) **Dado** que el tope de Ocio ya avisó en octubre, **Cuando** registro más gastos de Ocio en
   octubre, **Entonces** no se repite el aviso.
   Evaluación: `dominio/TopesTest.kt`, `tresGastosSeguidosPorEncimaDelTopeProducenUnSoloAviso`; `ui/pantallas/TopesEnPantallaTest.kt`, `tresGastosSeguidosPorEncimaDelTopeDanUnSoloAviso`; `dominio/PropiedadesDeLosTopesTest.kt`, `registrarSiempreGuardaYElAvisoSaleUnaSolaVezPorTopeYPorMes`.
6. (descubierto, D-43) **Dado** que el tope de Ocio ya avisó en octubre, **Cuando** subo el tope o lo quito y lo
   vuelvo a fijar, **Entonces** el siguiente gasto que lo pase vuelve a avisar.
   Evaluación: `dominio/TopesTest.kt`, `subirElTopeReiniciaElAvisoDelMes` y `quitarElTopeYVolverAFijarloReiniciaElAvisoDelMes`.
7. (descubierto, D-43) **Dado** que el tope de Ocio ya avisó en octubre, **Cuando** lo bajo o lo dejo igual,
   **Entonces** no vuelve a avisar ese mes.
   Evaluación: `dominio/TopesTest.kt`, `bajarElTopeODejarloIgualConservaLaConstancia`.
8. (descubierto, D-43) **Dado** que un gasto acaba de dar el aviso, **Cuando** toco Deshacer, **Entonces** el gasto se
   quita y el siguiente que pase el tope vuelve a avisar.
   Evaluación: `dominio/TopesTest.kt`, `deshacerElGastoQueDioElAvisoRetiraLaConstancia`.
9. (descubierto, D-44) **Dado** que el tope de Ocio ya avisó en octubre, **Cuando** cierro y reabro la app y registro
   otro gasto de Ocio, **Entonces** no se repite el aviso.
   Evaluación: `datos/PersistenciaTest.kt`, `elAvisoDelMesNoSeRepiteDespuesDeCerrarYReabrir`.
10. (descubierto, D-48) **Dado** que abro la hoja del tope, **Cuando** toco "Guardar tope" sin un monto mayor que cero,
    **Entonces** no se guarda y la hoja dice por qué.
    Evaluación: `ui/pantallas/TopesEnPantallaTest.kt`, `guardarSinMontoNoGuardaYLoDice`.
11. (descubierto, D-49) **Dado** cualquier estado de un tope, **Cuando** la app lo describe, **Entonces** ningún texto
    dice "te pasaste", "pasaste", "fallaste", "cuidado", "mal", "excediste" ni "alerta", ni exclama.
    Evaluación: `ui/pantallas/TopesEnPantallaTest.kt`, `losTextosDelAvisoNoCulpan`.
12. (descubierto, D-47) **Dado** que miro Categorías de un mes ya terminado, **Cuando** veo una tarjeta con tope,
    **Entonces** compara con el tope de hoy y lo dice.
    Evaluación: `ui/pantallas/TopesEnPantallaTest.kt`, `enUnMesAnteriorSeComparaConElTopeDeHoyYLoDice`.
13. (FR-021) **Dado** que Servicios no tiene tope, **Cuando** abro su hoja, escribo 500.000 con el teclado propio y toco
    "Guardar tope", **Entonces** Servicios queda con un tope de 500.000.
    Evaluación: `ui/pantallas/TopesEnPantallaTest.kt`, `fijarUnTopeDesdeLaHojaConElTecladoPropio`.
14. (FR-021) **Dado** que Mercado tiene un tope de 600.000, **Cuando** lo ajusto a 900.000 y después lo quito,
    **Entonces** primero queda en 900.000 y después vuelve a "Sin tope".
    Evaluación: `ui/pantallas/TopesEnPantallaTest.kt`, `ajustarEmpiezaConElTopeDeHoyYQuitarloVuelveASinTope`.

---

### Historia de usuario 7: Gráfico del mes por categoría (Prioridad: P3)

**Como** persona que no quiere hacer cuentas, **quiero** ver un gráfico de los gastos del mes por categoría,
**para** entender de un vistazo dónde se concentra el gasto.

**Por qué esta prioridad**: ayuda a entender, pero el saldo y las categorías ya dan el dato; depende de US5.

**Prueba independiente**: con gastos en varias categorías, abrir Resumen y leer barras, montos y porcentajes.

**Escenarios de aceptación**:

1. **Dado** que en octubre de 2026 tengo gastos en cuatro categorías, **Cuando** abro el resumen de octubre,
   **Entonces** cada categoría aparece con su total en pesos y su porcentaje del gasto del mes.
   Evaluación: `ui/pantallas/GraficoDelMesTest.kt`, `elGraficoMuestraElTotalYElPorcentajeDeCadaCategoria`.
2. **Dado** que en el mes tengo gastos en varias categorías, **Cuando** abro el resumen, **Entonces** los porcentajes
   mostrados suman exactamente 100,0 %.
   Evaluación: `ui/pantallas/GraficoDelMesTest.kt`, `losPorcentajesMostradosSumanCien` y `tresGastosIgualesTambienSumanCien`; `dominio/PropiedadesDelDineroTest.kt`, `losPorcentajesSumanCienYCadaUnoQuedaAMenosDeUnaDecima`.
3. **Dado** que tengo gastos en varias categorías, **Cuando** abro el resumen, **Entonces** cada barra muestra el
   nombre de la categoría, su monto y su porcentaje en texto.
   Evaluación: `ui/pantallas/GraficoDelMesTest.kt`, `elGraficoSeEntiendeSinDistinguirColores`.
4. **Dado** que no tengo gastos en el mes, **Cuando** abro el resumen, **Entonces** veo un mensaje en lugar del gráfico.
   Evaluación: `ui/pantallas/GraficoDelMesTest.kt`, `unMesSinGastosNoMuestraUnGraficoVacio`.
5. (descubierto, D-39) **Dado** que tengo gastos en el mes actual, **Cuando** abro el resumen, **Entonces** el gasto
   día a día acumula hasta hoy y tiene su texto para el lector de pantalla.
   Evaluación: `ui/pantallas/GraficoDelMesTest.kt`, `elGastoDiaADiaAcumulaHastaHoyYLoDiceEnTexto`; `dominio/PorDiaTest.kt`, `elUltimoPuntoDeLaSerieEsElTotalDeGastosDelMes`.
6. (descubierto, D-38) **Dado** que entro al resumen, **Cuando** pasan 450 ms, **Entonces** las barras crecieron una
   sola vez hasta su ancho final.
   Evaluación: `ui/pantallas/GraficoDelMesTest.kt`, `lasBarrasCrecenUnaSolaVezAlEntrar`.
7. (descubierto, D-38) **Dado** que la escala de animación del sistema está en cero, **Cuando** entro al resumen,
   **Entonces** las barras aparecen completas.
   Evaluación: `ui/pantallas/GraficoDelMesTest.kt`, `conQuitarAnimacionesLasBarrasAparecenCompletas`.

---

### Historia de usuario 8: Datos solo en el teléfono y sin pérdidas (Prioridad: P1)

**Como** persona que cuida su privacidad, **quiero** que mis registros se queden solo en mi teléfono y no se pierdan,
**para** confiar en la app sin crear cuentas ni compartir mis gastos.

**Por qué esta prioridad**: es la promesa del proyecto (I-01, I-02); una pérdida destruye el hábito.

**Prueba independiente**: registrar movimientos, cerrar o instalar encima y comparar; revisar los permisos del APK.

**Escenarios de aceptación**:

1. **Dado** que tengo 10 movimientos registrados, **Cuando** cierro la app por completo y la vuelvo a abrir,
   **Entonces** veo los mismos 10 movimientos con sus montos, categorías y fechas.
   Evaluación: `datos/PersistenciaTest.kt`, `loGuardadoSeLeeIgualDespuesDeCerrarYReabrirLaBase` y `cientosDeMovimientosGeneradosSobrevivenAlCierre`.
2. **Dado** que tengo movimientos registrados, **Cuando** instalo una versión nueva encima de la anterior,
   **Entonces** conservo todos los movimientos.
   Evaluación: migración de la base, no instalación real en un teléfono: `datos/MigracionTest.kt`, `conElAyudanteDeRoomLaV1MigraALaV2YValidaElEsquema` y `unaBaseArmadaConElSqlDelEsquema1SeAbreConLaVersion2SinPerderNada`. La instalación encima en un teléfono queda ❓ (E-048 de `evals.md`).
3. **Dado** que el teléfono está en modo avión, **Cuando** registro un gasto y consulto el balance, **Entonces** todo
   funciona igual que con conexión.
   Evaluación: ❓ falta (nunca se corrió; `descubrimiento.md:228-229`).
4. **Dado** el APK de la app, **Cuando** reviso los permisos del manifiesto final, **Entonces** el permiso `INTERNET`
   no aparece.
   Evaluación: tarea `./gradlew :app:android:verificarSinInternetDebug` (definida en `app/android/build.gradle.kts:63-99`) y `aapt2 dump permissions` sobre el APK.
5. (descubierto, D-45) **Dado** una base de una versión que la app no conoce, **Cuando** la app intenta abrirla,
   **Entonces** no se abre y no se borra.
   Evaluación: `datos/MigracionTest.kt`, `unaBaseDeUnaVersionQueLaAppNoConoceNoSeBorra`.
6. (intención I-01) **Dado** que tengo movimientos registrados, **Cuando** reinicio el teléfono, **Entonces** el
   historial es idéntico.
   Evaluación: ❓ falta (nunca se corrió; `descubrimiento.md:228`).

---

### Historia de usuario 9: Verse y usarse como una app de finanzas personales (Prioridad: P1)

**Como** persona que ya usa apps de bancos y billeteras, **quiero** que Bolsillo se vea y se maneje como una app de
finanzas personales, **para** entenderla sin aprender un estilo nuevo.

**Por qué esta prioridad**: sus mockups y su tema son los de la entrega del 10-nov; toca todas las pantallas.

**Prueba independiente**: recorrer las cinco pantallas en claro, en oscuro y con la letra al 130 %.

**Escenarios de aceptación**:

1. **Dado** que tengo ingresos y gastos en el mes, **Cuando** abro la app en un teléfono de 360 dp de ancho,
   **Entonces** veo el saldo del mes en una tarjeta destacada, con ingresos y gastos, sin desplazar la pantalla.
   Evaluación: ❓ falta a 360 dp; a 411 dp lo muestra la captura `capturas/cuenta-clara/inicio-texto-130-claro.png`.
2. **Dado** que tengo gastos en varias categorías, **Cuando** veo la lista de movimientos, el resumen o las
   categorías, **Entonces** cada categoría aparece con icono, nombre y color, nunca solo con el color.
   Evaluación: `ui/componentes/CategoriaEnLaFilaTest.kt`, `cadaCategoriaLlevaIconoNombreYColorEnClaro` y `cadaCategoriaLlevaIconoNombreYColorEnOscuro`.
3. **Dado** que tengo gastos en varias categorías, **Cuando** abro el resumen, **Entonces** veo nombre, valor en pesos
   y porcentaje de cada categoría en texto.
   Evaluación: `ui/pantallas/GraficoDelMesTest.kt`, `elGraficoSeEntiendeSinDistinguirColores`.
4. **Dado** el tema de la app, **Cuando** se mide el contraste de cada texto y cada elemento gráfico necesario contra
   su fondo, **Entonces** todo texto llega a 4,5:1 y todo gráfico a 3:1, en claro y en oscuro.
   Evaluación: `ui/tema/ContrasteTest.kt`, `todoTextoDelTemaClaroLlegaACuatroComaCinco`, `todoTextoDelTemaOscuroLlegaACuatroComaCinco`, `losGraficosDelTemaClaroLleganATres` y `losGraficosDelTemaOscuroLleganATres`.
5. **Dado** que estoy en Inicio, **Cuando** registro un gasto, **Entonces** queda guardado en máximo tres
   interacciones, como antes del rediseño.
   Evaluación: `ui/pantallas/RegistroEnTresPasosTest.kt`, `unGastoSeRegistraEnTresInteraccionesYElBalanceCambia`.
6. **Dado** que el tamaño de letra del sistema está al 130 %, **Cuando** recorro las cinco pantallas, **Entonces**
   ningún texto queda recortado ni tapado y todo control mide al menos 48 x 48 dp.
   Evaluación: capturas `capturas/cuenta-clara/inicio-texto-130-claro.png`, `capturas/cuenta-clara/registro-texto-130-claro.png`, `capturas/cuenta-clara/historial-texto-130-claro.png`, `capturas/topes/categorias-texto-130-claro.png` y `capturas/historias/resumen-octubre-texto-130-claro.png`; `ui/tema/MarcoTest.kt`, `registrarYCadaDestinoMidenAlMenosCuarentaYOcho`; `ui/pantallas/EditarYBorrarTest.kt`, `conLetraAl130LaHojaYRegistroEnEdicionNoRecortan`; `ui/pantallas/TopesEnPantallaTest.kt`, `conLetraGrandeLosBotonesDelTopeQuedanALaDerecha`.
7. (descubierto, D-32) **Dado** cualquier pantalla con contenido largo, **Cuando** la desplazo hasta el final,
   **Entonces** la última fila queda por encima de Registrar y de la barra.
   Evaluación: `ui/tema/MarcoTest.kt`, `elUltimoRenglonDelContenidoQuedaPorEncimaDelMuelle`; `ui/pantallas/PantallasTest.kt`, `enElHistorialLaUltimaFilaQuedaPorEncimaDeRegistrar`.
8. (descubierto, D-42) **Dado** que cambio el tamaño de letra con la app abierta, **Cuando** la actividad se recrea,
   **Entonces** ninguna pantalla abre desplazada.
   Evaluación: `ui/pantallas/RecrearLaActividadTest.kt`, `despuesDeRecrearNingunaPantallaAbreDesplazada`.
9. (descubierto, D-31) **Dado** la definición única del tema (ver `plan.md`), **Cuando** se compara con el tema de la
   app, **Entonces** colores, roles, tipografía, medidas y movimiento son iguales.
   Evaluación: `ui/tema/TokensTest.kt` (6 métodos); `ui/componentes/IconosTest.kt`, `cadaSimboloDelSvgEstaEnLaAppConSusTrazos`.
10. (intención I-09) **Dado** que TalkBack está activo, **Cuando** recorro las cinco pantallas, **Entonces** cada
    control, monto y gráfico se anuncia con su texto.
    Evaluación: ❓ falta (TalkBack nunca se corrió; D-34, D-61).

---

### Historia de usuario 10: Editar o borrar un movimiento (Prioridad: P2)

**Como** persona que anota rápido y a veces se equivoca, **quiero** corregir o borrar un movimiento ya registrado,
**para** que el saldo y el resumen del mes digan la verdad.

**Por qué esta prioridad**: un error de digitación no debe arruinar el mes; usa Registro y el Historial existentes.

**Prueba independiente**: abrir un movimiento del Historial, cambiar el monto, borrarlo y deshacer.

**Escenarios de aceptación**:

1. **Dado** que registré hoy un gasto de $ 18.500 en Transporte, **Cuando** lo abro desde el historial y cambio el
   monto a $ 15.800, **Entonces** el movimiento queda en $ 15.800 y el saldo del mes se recalcula.
   Evaluación: `dominio/CorregirMovimientoTest.kt`, `corregirElMontoDeUnGasto`; `ui/pantallas/EditarYBorrarTest.kt`, `corregirElMontoDeUnGasto`.
2. **Dado** que registré en Otros un gasto que era de Mercado, **Cuando** abro el movimiento y elijo Mercado,
   **Entonces** queda en Mercado con su fecha y su monto originales.
   Evaluación: `dominio/CorregirMovimientoTest.kt`, `cambiarLaCategoriaOElTipo`; `ui/pantallas/EditarYBorrarTest.kt`, `cambiarLaCategoriaOElTipo`.
3. **Dado** que tengo un movimiento registrado por error, **Cuando** lo borro, **Entonces** desaparece del historial,
   el saldo se recalcula y veo un aviso con Deshacer, sin confirmación previa.
   Evaluación: `dominio/CorregirMovimientoTest.kt`, `borrarSinConfirmacionYConDeshacer`; `ui/pantallas/EditarYBorrarTest.kt`, `borrarSinConfirmacionYConDeshacer`.
4. **Dado** que acabo de borrar un movimiento, **Cuando** toco Deshacer, **Entonces** el movimiento vuelve con el mismo
   monto, categoría, tipo y fecha.
   Evaluación: `dominio/CorregirMovimientoTest.kt`, `deshacerUnBorrado`; `datos/CorreccionesEnLaBaseTest.kt`, `borrarYDeshacerDevuelveLaFilaIdenticaAunqueSeReabraEnMedio`; `ui/pantallas/EditarYBorrarTest.kt`, `deshacerUnBorrado`.
5. **Dado** que estoy editando un movimiento, **Cuando** dejo el monto vacío y toco una categoría, **Entonces** no se
   guarda y la app explica que el monto debe ser mayor que cero.
   Evaluación: `dominio/CorregirMovimientoTest.kt`, `laEdicionRespetaLasReglasDelDinero`; `ui/pantallas/EditarYBorrarTest.kt`, `laEdicionRespetaLasReglasDelDinero`.
6. (descubierto, D-56) **Dado** que estoy en Inicio, **Cuando** toco una de las filas de "Movimientos", **Entonces**
   se abre la misma hoja de detalle y la confirmación queda en Inicio.
   Evaluación: `ui/pantallas/EditarYBorrarTest.kt`, `desdeInicioLaFilaAbreLaMismaHojaYLaConfirmacionQuedaEnInicio`.
7. (descubierto, D-54) **Dado** que abrí la hoja o Registro en modo edición, **Cuando** cierro sin guardar,
   **Entonces** nada cambia.
   Evaluación: `ui/pantallas/EditarYBorrarTest.kt`, `cerrarLaHojaORegistroSinGuardarNoCambiaNada`.
8. (descubierto, D-53) **Dado** un tope de Ocio sin aviso este mes, **Cuando** subo un gasto de Ocio de este mes y
   la categoría pasa el tope, **Entonces** avisa una sola vez.
   Evaluación: `dominio/TopesAlCorregirTest.kt`, `subirUnGastoDelMesQuePasaElTopeAvisaUnaSolaVez`; `ui/pantallas/EditarYBorrarTest.kt`, `subirUnGastoQueCruzaElTopeAvisaYBorrarUnoReiniciaElAviso`.
9. (descubierto, D-53; FR-041) **Dado** un gasto de un mes ya terminado, **Cuando** lo corrijo, **Entonces** no avisa ni toca
   la constancia del mes actual.
   Evaluación: `dominio/TopesAlCorregirTest.kt`, `corregirUnMesQueYaTerminoNoAvisaNiTocaLaConstanciaDelActual`.
10. (descubierto, D-55) **Dado** un movimiento editado, **Cuando** cierro y reabro la base, **Entonces** se lee igual,
    con el mismo identificador y el mismo instante hasta el nanosegundo.
    Evaluación: `datos/CorreccionesEnLaBaseTest.kt`, `loEditadoSeLeeIgualDespuesDeCerrarYReabrir`; `dominio/CorregirMovimientoTest.kt`, `editarConservaElIdentificadorYElInstanteExacto`.
11. (FR-040) **Dado** que corregí el gasto de Ocio que había dado el aviso del mes, **Cuando** toco Deshacer tras la
    edición o tras el borrado, **Entonces** el movimiento vuelve idéntico y la constancia del aviso queda como estaba.
    Evaluación: `dominio/TopesAlCorregirTest.kt`, `deshacerLaEdicionODelBorradoDejaLaConstanciaComoEstaba`; `dominio/CorregirMovimientoTest.kt`, `deshacerUnaEdicionDevuelveElMovimientoIdentico`; `dominio/PropiedadesDeLasCorreccionesTest.kt`, `editarYDeshacerDejaTodoIgualConLasConstancias` y `borrarYDeshacerDejaLaListaIgual`; `datos/CorreccionesEnLaBaseTest.kt`, `deshacerUnaEdicionDejaLaFilaComoEstaba`.
12. (FR-041) **Dado** que Ocio pasó su tope este mes, **Cuando** borro un gasto de Ocio, **Entonces** no aparece ningún
    aviso de tope.
    Evaluación: `ui/pantallas/EditarYBorrarTest.kt`, `subirUnGastoQueCruzaElTopeAvisaYBorrarUnoReiniciaElAviso` (ningún aviso después de borrar); `dominio/TopesAlCorregirTest.kt`, `borrarUnGastoSinVolverAlTopeConservaLaConstancia`.

### Casos de borde

- Un gasto a las 11:30 p. m. del último día del mes en Bogotá (en UTC ya es el mes siguiente) cuenta en su mes y
  en su día. Evaluación: `dominio/MesDeBogotaTest.kt`, `las1130PmDel31DeOctubreEnBogotaCaenEnOctubre`; `dominio/PorDiaTest.kt`, `elGastoDeLas1130PmDelUltimoDiaCaeEseDiaAunqueEnUtcYaSeaElSiguiente`.
- El último instante de un mes y el primero del siguiente; diciembre a enero. Evaluación: `dominio/MesDeBogotaTest.kt`, `elUltimoInstanteDeOctubreEsDeOctubreYElSiguienteDeNoviembre` y `diciembreSigueConEneroDelAnioSiguienteYAlReves`.
- Montos en el límite: 0, negativos, 1 y 999.999.999.999; nada por encima. Evaluación: `dominio/DineroTest.kt` (6 métodos).
- Llegar justo al tope no avisa; el siguiente peso sí. Evaluación: `dominio/TopesTest.kt`, `llegarJustoAlTopeNoAvisaYElSiguientePesoSi`.
- Un tope fijado por debajo de lo ya gastado avisa con el siguiente gasto. Evaluación: `dominio/TopesTest.kt`, `unTopeFijadoPorDebajoDeLoGastadoAvisaConElSiguienteGasto`.
- Los ingresos no cuentan para el tope ni avisan. Evaluación: `dominio/TopesTest.kt`, `losIngresosNoCuentanNiAvisan`.
- Tres gastos iguales: los porcentajes dan 33,4; 33,3 y 33,3. Evaluación: `ui/pantallas/GraficoDelMesTest.kt`, `tresGastosIgualesTambienSumanCien`; `dominio/BalanceDelMesTest.kt`, `tresTerciosSumanCienYElEmpateSeLoLlevaElPrimero`.
- Reloj del teléfono atrasado (gastos con fecha posterior a hoy): la serie del gasto día a día llega hasta el último
  gasto para que cuadre con el total. Evaluación: `dominio/PorDiaTest.kt`, `siElRelojSeAtrasoLaSerieLlegaHastaElUltimoGastoParaQueCuadreElTotal`.
- Un mes con ingresos y sin gastos no muestra gráfico. Evaluación: `dominio/PorDiaTest.kt`, `unMesSinGastosDaUnaSerieEnCeroAunqueHayaIngresos`; `ui/pantallas/GraficoDelMesTest.kt`, `unMesSinGastosNoMuestraUnGraficoVacio`.
- Identificador repetido al guardar: es un error y no reemplaza lo guardado. Evaluación: `dominio/RegistrarMovimientoTest.kt`, `unIdentificadorRepetidoEsUnError`; `datos/PersistenciaTest.kt`, `unIdentificadorRepetidoNoReemplazaLoGuardado`.
- Corregir un movimiento que no existe: error, no crea nada. Evaluación: `dominio/CorregirMovimientoTest.kt`, `corregirUnMovimientoQueNoExisteEsUnErrorYNoCreaNada`; `datos/CorreccionesEnLaBaseTest.kt`, `actualizarUnoQueNoExisteEsUnErrorYNoCreaNada`.
- Guardar una edición sin cambios no escribe nada. Evaluación: `dominio/CorregirMovimientoTest.kt`, `guardarSinCambiosNoEscribeNada`.
- Un ingreso que pasa a gasto al editarlo y cruza el tope avisa. Evaluación: `dominio/TopesAlCorregirTest.kt`, `unIngresoQuePasaAGastoYCruzaElTopeAvisa`.
- Modo avión, reinicio del teléfono y lector de pantalla real: sin evaluación (❓, ver `evals.md`).
- Cambiar entre claro y oscuro con la app abierta: los iconos de las barras del sistema siguen al tema. Solo se
  verificó a mano en el emulador (D-24); sin prueba automática.
- La descripción para el lector de un día que no es Hoy ni Ayer no debe repetir la fecha. 🟡 Hoy la repite (D-41,
  `prueba-del-viernes.md` O-09); sin prueba.

## Requisitos *(obligatorio)*

### Requisitos funcionales

Registro (US1, US2):

- **FR-001**: El sistema debe guardar un gasto cuando, desde Inicio, la persona toca Registrar, escribe un monto
  válido y toca una categoría, sin pedir otro dato ni otra confirmación. Escribir el monto cuenta como una sola
  interacción, sea de una vez o tecla por tecla. (I-05; HU-001; D-06, D-19)
- **FR-002**: El sistema debe registrar un ingreso por el mismo flujo cuando la persona elige "Ingreso" antes de tocar
  la categoría. (I-03; HU-002; D-08)
- **FR-003**: El sistema debe asignar a cada movimiento nuevo el instante del reloj del teléfono y un identificador
  único generado sin red. (I-01, I-06; HU-001; D-12)
- **FR-004**: El sistema debe aceptar solo montos enteros en pesos colombianos, de 1 a 999.999.999.999, con un teclado
  propio sin coma decimal. (I-03; HU-001; D-07, D-19, D-28) [NEEDS CLARIFICATION: pesos enteros sin centavos es
  supuesto del equipo (`intencion.md:31-33`); ¿lo confirma el Grupo 7?]
- **FR-005**: Si el monto está vacío o en cero cuando se toca una categoría, el sistema debe no guardar nada y decir,
  encima de las categorías, que el monto debe ser mayor que cero. (I-03; HU-001, HU-010; D-33)
- **FR-006**: Después de guardar, el sistema debe volver a Inicio y mostrar una confirmación con Deshacer que no
  desaparece por tiempo y se descarta con la siguiente acción. (I-05; HU-001; D-06, D-23, D-57)
- **FR-007**: Cuando la persona toca Deshacer tras registrar, el sistema debe quitar ese movimiento y devolver el
  balance a como estaba. (HU-001; D-06)
- **FR-008**: El sistema debe aceptar el monto escrito de una vez (acción de accesibilidad o teclado físico) como una
  sola interacción. (I-05; D-19)

Balance e historial (US3, US4):

- **FR-009**: Al abrir la app, el sistema debe mostrar en Inicio, sin otra acción, el saldo del mes actual de Bogotá
  con sus ingresos y sus gastos. (I-08; HU-003; D-20)
- **FR-010**: El sistema debe calcular el saldo del mes como la suma exacta de los ingresos menos la suma exacta de los
  gastos, en enteros y sin redondeo. (I-03; HU-003)
- **FR-011**: El sistema debe asignar cada movimiento al mes y al día calendario de `America/Bogota`, sin importar la
  zona horaria del teléfono. (I-06; HU-003, HU-004; D-11)
- **FR-012**: Mientras el mes elegido no tenga movimientos, el sistema debe mostrar saldo $ 0 y, si es el mes actual,
  invitar a registrar el primero. (HU-003, HU-004; D-36)
- **FR-013**: Si los gastos del mes superan los ingresos, el sistema debe mostrar el saldo con signo negativo. (HU-003)
- **FR-014**: El sistema debe listar los movimientos del mes elegido del más reciente al más antiguo, agrupados por día
  de Bogotá, cada uno con icono y nombre de su categoría, la palabra Gasto o Ingreso con la hora y el monto con signo.
  (HU-004, HU-002; I-09; D-21, D-33)
- **FR-015**: El sistema debe mostrar en la cabecera de cada día lo que entró y lo que salió por separado, entre las
  filas visibles según el filtro, y nunca el neto. (I-03; HU-004; D-35)
- **FR-016**: El sistema debe permitir filtrar el Historial por Todos, Gastos o Ingresos. (HU-004; D-33)
- **FR-017**: El sistema debe usar un solo mes elegido para Inicio, Historial, Resumen y Categorías, conservarlo al
  cambiar de sección, impedir pasar del mes actual de Bogotá y volver al mes actual al abrir la app o al registrar.
  (I-06; HU-004; D-36, D-37)

Categorías (US5):

- **FR-018**: El sistema debe ofrecer desde la instalación seis categorías fijas (Mercado, Transporte, Servicios, Salud,
  Ocio y Otros), cada una con un identificador estable que no cambia si cambia su nombre visible. (HU-005; D-09, D-28)
- **FR-019**: El sistema debe sumar por categoría solo los gastos del mes; los ingresos llevan categoría pero no entran
  en el reparto. (I-03; HU-005; D-08)
- **FR-020**: El sistema debe mostrar cada categoría con icono, nombre y color, nunca solo con color. (I-09; HU-009)

Topes (US6):

- **FR-021**: El sistema debe permitir fijar, ajustar y quitar un tope mensual en pesos por categoría con el teclado
  propio, exigiendo un monto mayor que cero. (I-04; HU-006; D-48)
- **FR-022**: El sistema debe guardar cada movimiento antes de evaluar cualquier tope, al registrar y al corregir.
  (I-04; HU-006, HU-010; D-43, D-53)
- **FR-023**: Cuando un gasto deja lo gastado del mes en su categoría estrictamente por encima del tope y en ese mes no
  se había avisado por ese tope, el sistema debe mostrar el aviso en la confirmación con Deshacer, una sola vez por
  tope y por mes, sin diálogos que bloqueen. (I-04; HU-006; D-43, D-49)
- **FR-024**: El sistema debe reiniciar el aviso del mes cuando se sube, se quita o se vuelve a fijar el tope, cuando se
  deshace el gasto que avisó y cuando una corrección deja la categoría en su tope o por debajo; debe conservarlo cuando
  el tope baja o queda igual. (HU-006, HU-010; D-43, D-53)
- **FR-025**: El sistema debe conservar la constancia del aviso al cerrar y reabrir la app. (I-01; HU-006; D-44)
- **FR-026**: El sistema debe contar cada tope por mes calendario de Bogotá y, en un mes ya terminado, comparar con el
  tope de hoy y decirlo. (I-06; HU-006; D-47)
- **FR-027**: El sistema debe mostrar en Categorías, por cada tope, lo gastado frente al tope y un porcentaje entero que
  no llega a 100 antes de alcanzarlo; si se pasó, debe decir en texto cuánto va por encima y marcar en la barra dónde
  está el tope. Cómo se ve, en `plan.md`. (HU-006; D-46, D-49)
- **FR-028**: El sistema debe redactar los textos de los topes sin culpa: nunca "te pasaste", "fallaste", "cuidado",
  "mal", "excediste" ni "alerta", y sin exclamaciones. (HU-006; D-49)

Gráfico (US7):

- **FR-029**: El sistema debe mostrar en el Resumen las categorías con gasto en barras horizontales ordenadas de mayor
  a menor, cada una con nombre, monto y porcentaje en texto, con porcentajes en décimas que suman exactamente 100,0.
  (I-03; HU-007; D-10)
- **FR-030**: El sistema debe mostrar el gasto acumulado del mes día a día, con su texto equivalente para el lector de
  pantalla. (HU-007; D-39)
- **FR-031**: Mientras el mes elegido no tenga gastos, el sistema debe mostrar un mensaje en lugar de los gráficos.
  (HU-007)
- **FR-032**: El sistema debe hacer crecer las barras una sola vez al entrar al Resumen y mostrarlas completas cuando la
  escala de animación del sistema está en cero. (HU-007; D-38)

Persistencia y privacidad (US8):

- **FR-033**: El sistema debe guardar los datos solo en el almacenamiento local del teléfono y leer, después de cerrar,
  reiniciar o instalar encima, exactamente los mismos movimientos (montos, tipos, categorías e instantes). (I-01;
  HU-008; D-12)
- **FR-034**: El sistema debe migrar el esquema de la base entre versiones sin perder datos ni usar migraciones
  destructivas, y debe dejar sin abrir y sin borrar una base de una versión que no conoce. (I-01; HU-008; D-45)
- **FR-035**: El sistema debe funcionar completo sin red, y su manifiesto final de Android debe carecer del permiso
  `INTERNET`. (I-02; HU-008; D-03, D-14)
- **FR-036**: El sistema debe tratar la copia de seguridad de sus datos según [NEEDS CLARIFICATION: ¿entra un respaldo
  por archivo exportado y se permite la copia de seguridad del sistema operativo, o choca con I-02? Duda 4 de
  `intencion.md:101-102`, D-04, D-28; hoy el manifiesto no declara nada y rige el valor por defecto de Android].
  (I-01, I-02; HU-008)

Edición (US10):

- **FR-037**: Cuando la persona toca un movimiento en Historial o en Inicio, el sistema debe abrir una hoja de detalle
  con Editar y, al final y separado, Borrar. (HU-010; D-56)
- **FR-038**: El sistema debe permitir editar monto, tipo y categoría conservando el identificador y el instante; tocar
  una categoría guarda (la actual va marcada) y vuelve a la pantalla de origen con confirmación y Deshacer. (I-01,
  I-03; HU-010; D-28, D-54)
- **FR-039**: Cuando la persona toca Borrar, el sistema debe borrar sin pedir confirmación y ofrecer Deshacer.
  (HU-010; D-28)
- **FR-040**: Cuando la persona toca Deshacer tras editar o borrar, el sistema debe devolver el movimiento idéntico y
  las constancias de aviso como estaban. (I-01; HU-010; D-57)
- **FR-041**: Al editar, el sistema debe aplicar la regla de FR-023 solo si el movimiento es del mes actual de Bogotá;
  borrar nunca avisa. (HU-010; D-53)

Apariencia y accesibilidad (US9):

- **FR-042**: El sistema debe seguir la estructura de una app de finanzas personales: el saldo del mes es lo primero
  de Inicio, los movimientos van agrupados por día con su categoría reconocible, las cuatro secciones están siempre a
  un toque y la acción de registrar está siempre a la vista sin tapar contenido. Cómo se ve, en `plan.md`. (I-09;
  HU-009; D-29, D-32)
- **FR-043**: El sistema debe ofrecer tema claro y tema oscuro, según el ajuste del teléfono, con una sola definición
  de colores, tipografía, medidas y movimiento para toda la app. De dónde sale esa definición, en `plan.md`. (I-09;
  HU-009; D-31)
- **FR-044**: El sistema debe mantener un contraste de al menos 4,5:1 en todo texto y 3:1 en todo elemento gráfico
  necesario, en claro y en oscuro. (I-09; HU-009; D-32)
- **FR-045**: Con la letra del sistema al 130 %, el sistema debe mostrar todo texto sin recortes ni tapado y todo
  control con al menos 48 x 48 dp. (HU-009)
- **FR-046**: El sistema debe distinguir ingreso y gasto con signo y palabra además del color. (I-09; HU-002; D-21)
- **FR-047**: Después de recrear la actividad, el sistema debe abrir cada pantalla desde arriba. (D-41, D-42)

### Restricciones

Las del stack, la estructura y los errores están en `specs/constitucion.md` (bloques 2, 4 y 5). Las que tocan esta
funcionalidad: sin red (I-02), pesos enteros en `Long` (I-03), mes de Bogotá (I-06), al menos 85 % de código común
(I-07) y entregas del 10-nov, 24-nov y 8-dic (`intencion.md:86-87`).

### Trazabilidad con el documento de diseño

Fuente: Tabla 3, "Requerimientos Funcionales", del documento de diseño de la Entrega 1
(`C:/Users/fgogu/poli-pm-proyecto1/Bolsillo_Proyecto1_Documento_de_diseno.docx`, fuera del repositorio). La tabla la
genera `build_proyecto1.py` en esa misma carpeta: `TABLA_RF` en sus líneas 488 a 513 y `tabla_apa(doc, 3, ...)` en la
846. Los RF-NN que citan el código y las guías del repositorio son los de esa tabla; esta es su copia versionada.

| RF | Requerimiento (Tabla 3, resumido) | Origen en la Tabla 3 | FR de esta spec | Historia | HU |
|---|---|---|---|---|---|
| RF-01 | registrar un gasto en pesos enteros con una categoría, en máximo tres interacciones desde Inicio | HU-001; I-05; D-06 | FR-001, FR-003, FR-004, FR-005, FR-008 | US1 | HU-001 |
| RF-02 | registrar un ingreso desde la misma pantalla, con el selector Gasto o Ingreso | HU-002; D-08 | FR-002, FR-046 | US2 | HU-002 |
| RF-03 | deshacer el último registro desde el aviso de guardado, que se mantiene hasta la siguiente acción | D-06; D-23 | FR-006, FR-007 | US1 | HU-001 |
| RF-04 | ver el saldo del mes al abrir, con ingresos y gastos; un mes sin movimientos en cero, con invitación a registrar | HU-003; I-08 | FR-009 a FR-013 | US3 | HU-003 |
| RF-05 | revisar el historial del mes agrupado por día, con el total de cada día, el filtro y el cambio de mes | HU-004; I-06 | FR-014 a FR-017 | US4 | HU-004 |
| RF-06 | clasificar cada movimiento en una de seis categorías fijas, cada una con icono, nombre y color | HU-005; D-09; D-28 | FR-018 a FR-020 | US5 | HU-005 |
| RF-07 | fijar, ajustar y quitar un tope mensual por categoría que avisa una vez y nunca impide registrar | HU-006; I-04 | FR-021 a FR-028 | US6 | HU-006 |
| RF-08 | ver el resumen del mes: entró y salió, barras por categoría con monto y porcentaje, gasto día a día | HU-007; I-03 | FR-029 a FR-032 | US7 | HU-007 |
| RF-09 | editar monto, tipo o categoría de un movimiento, o borrarlo, con Deshacer | HU-010; D-28 | FR-037 a FR-041 | US10 | HU-010 |
| RF-10 | guardar movimientos y topes solo en el teléfono, sin cuentas ni conexión | HU-008; I-01; I-02 | FR-033 a FR-036 | US8 | HU-008 |
| RF-11 | estructura de app de finanzas personales, en tema claro y oscuro | HU-009; I-09 | FR-042 a FR-045, FR-047 | US9 | HU-009 |

Los 47 FR de esta spec quedan en algún RF; ninguno de los once RF queda sin FR.

### Entidades clave

- **Dinero**: un monto en pesos colombianos enteros, de 1 a 999.999.999.999. No existe un Dinero de cero ni
  negativo; los totales que pueden ser cero o negativos (saldo, gastado) son enteros aparte.
- **Movimiento**: un ingreso o un gasto con identificador único, tipo (gasto o ingreso), monto (Dinero), categoría e
  instante exacto. Editar cambia tipo, monto y categoría; nunca el identificador ni el instante.
- **Categoria**: una de las seis del sistema, con slug estable (`mercado`, `transporte`, `servicios`, `salud`, `ocio`,
  `otros`), nombre visible, icono y color. La lleva todo movimiento; solo los gastos se reparten.
- **Mes**: un año y un mes calendario de `America/Bogota`, con su inicio a la medianoche de Bogotá y sus días.
  Agrupa balance, historial, totales, topes y gráficos.
- **Tope**: el límite mensual en pesos (Dinero) que la persona fija para una categoría; es el mismo cada mes hasta
  que se cambie. Lleva la **constancia del aviso** (mes y movimiento que avisó), que hace que el aviso salga una sola
  vez por mes. Su **estado** en un mes dice lo gastado, lo que falta o lo que pasa, y el porcentaje.

## Criterios de éxito *(obligatorio)*

### Resultados medibles

- **SC-001**: Un gasto queda guardado en máximo 3 interacciones desde Inicio: tocar Registrar, escribir el monto y
  tocar la categoría. Escribir el monto cuenta como una interacción aunque sean varias teclas (D-19), y así lo mide
  `RegistroEnTresPasosTest.kt:50-52`. (I-05)
- **SC-002**: El 100 % de los movimientos guardados se lee idéntico (monto, tipo, categoría e instante) después de
  cerrar y reabrir, de migrar de versión y de instalar encima. (I-01)
- **SC-003**: La app no declara el permiso de red: el manifiesto final de Android tiene 0 permisos `INTERNET`, y lo
  sostiene la tarea `verificarSinInternet` con cada compilación. Que haga 0 peticiones de red no tiene un mecanismo
  propio que lo mida: queda ❓ hasta la prueba en modo avión (T009, E-049). (I-02)
- **SC-004**: El saldo mostrado difiere en 0 pesos de la suma de ingresos menos gastos del mes, y los porcentajes del
  Resumen suman exactamente 100,0 %. (I-03)
- **SC-005**: Superar un tope bloquea 0 registros y 0 correcciones; el aviso sale a lo sumo 1 vez por tope y por mes.
  (I-04)
- **SC-006**: El 100 % de los movimientos hechos el último día del mes en Bogotá, hasta su último instante, cuenta en
  ese mes y no en el siguiente, sea cual sea la zona del teléfono. (I-06)
- **SC-007**: El tiempo desde abrir la app hasta ver el balance del mes, medido en el teléfono de pruebas, queda por
  debajo de [NEEDS CLARIFICATION: umbral de I-08; se fija después de medir en el teléfono de pruebas
  (`intencion.md:66-67`). Hay datos del emulador, no del teléfono: `TotalTime` de 1.501 a 11.118 ms en
  `descubrimiento.md:224-227`, `:776-777` y `:961-962`]. (I-08)
- **SC-008**: Al menos 85 % de las líneas de Kotlin de producción están en código común en cada entrega. (I-07)
- **SC-009**: Todo texto tiene al menos 4,5:1 de contraste y todo elemento gráfico necesario al menos 3:1, en claro y
  en oscuro. (I-09)
- **SC-010**: Con la letra al 130 %, 0 textos recortados o tapados en las cinco pantallas y 0 controles de menos de
  48 x 48 dp. (HU-009)
- **SC-011**: Deshacer un registro, una edición o un borrado devuelve el estado anterior en el 100 % de los casos.
  (HU-001, HU-010)

## No objetivos

En esta funcionalidad y en las entregas del curso, Bolsillo **no** tendrá:

- Servidor, cuentas de usuario, sincronización entre dispositivos ni conexión con bancos (`intencion.md:85`, backlog:
  alcance).
- Gamificación, rachas, puntos ni presión para registrar (backlog: alcance; `docs/diseno/cuenta-clara.md:26`).
- Publicación real en las tiendas: se analiza la ruta, no se publica (backlog: alcance).
- Categorías propias creadas por la persona (D-28).
- Varias monedas: solo pesos colombianos (D-28).
- Descripción o nota en los movimientos (D-21).
- Cambiar la fecha de un movimiento, al registrar o al editar (D-33, D-54, D-61).
- Historia de los topes por mes: un mes terminado se compara con el tope de hoy (D-47).
- Una app de iOS que se entregue: el código común se compila para iOS y el dominio se prueba en el simulador en CI,
  pero no hay módulo `app/ios` ni interfaz probada en iOS (`AGENTS.md:46-47`, backlog: alcance).
- La app de escritorio como entregable: es solo para desarrollar (`AGENTS.md:44`).

## Supuestos

Revisados uno por uno contra la bitácora; cada uno dice si es decisión, supuesto abierto o dato:

- **Pesos enteros sin centavos.** Supuesto del equipo, sin confirmar con el grupo (`intencion.md:31-33`,
  `descubrimiento.md:235`). Abierto: queda en FR-004 como `NEEDS CLARIFICATION`.
- **Ingresos con categoría.** Decisión tomada (D-08); duda 2 de la intención cerrada.
- **Editar y borrar con Deshacer, categorías fijas y solo COP.** Decisiones tomadas y revisables (D-28); se pueden
  revertir sin tocar datos guardados.
- **El momento del movimiento es el del reloj del teléfono.** Decisión (FR-003); si el reloj está atrasado, el
  gráfico se alarga para cuadrar (D-39).
- **Volumen de datos.** Una base local de pocos cientos de filas; las lecturas son síncronas en el hilo de la
  interfaz (D-20). Condición: si la medición de I-08 muestra demora, pasan a un despachador de fondo.
- **Teléfono de referencia.** El emulador `Pixel_6_API_35` (411 dp, Android 15); 360 dp solo se cubre en pruebas de
  escritorio (`descubrimiento.md:428-429`). Sin teléfono físico medido todavía.
- **Una persona por teléfono.** Sin cuentas ni perfiles (`intencion.md:85`).
- **Idioma.** La interfaz está en español; los textos propios de Material (hoja modal) siguen el idioma del sistema
  (D-48).
- **Plataforma entregable.** Android (APK); iOS compilado y probado en CI (backlog: alcance; D-25). La primera
  corrida de iOS en `main` pasó el 2026-10-29 (run 40945814306).
- **Respaldo.** Sin decidir (D-04): queda en FR-036 como `NEEDS CLARIFICATION`.
