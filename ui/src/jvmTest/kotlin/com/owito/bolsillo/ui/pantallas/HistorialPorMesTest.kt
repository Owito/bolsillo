package com.owito.bolsillo.ui.pantallas

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.owito.bolsillo.dominio.Categoria
import com.owito.bolsillo.dominio.Dinero
import com.owito.bolsillo.dominio.Movimiento
import com.owito.bolsillo.dominio.TipoDeMovimiento
import com.owito.bolsillo.ui.AppBolsillo
import com.owito.bolsillo.ui.Formato
import com.owito.bolsillo.ui.componentes.MarcasDePiezas
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * HU-004, revisar el historial por mes (RF-05): un escenario por criterio de aceptación y, después, el
 * mes único de la app (flechas en Inicio y en las secciones, que no pasan del mes actual de Bogotá) y
 * el total de cada día. El reloj de las pruebas está en el 28 de octubre de 2026 a las 10:22.
 */
@OptIn(ExperimentalTestApi::class)
class HistorialPorMesTest {

    private fun ComposeUiTest.abrir(movimientos: List<Movimiento>) {
        val (dependencias, _) = Datos.dependencias(movimientos)
        setContent { Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, oscuro = false) } }
    }

    private fun ComposeUiTest.cuantos(etiqueta: String) = onAllNodesWithTag(etiqueta).fetchSemanticsNodes().size

    private fun ComposeUiTest.alMesAnterior(mes: String) = onNodeWithContentDescription("Mes anterior: $mes").performClick()

    // ---------- Escenarios de HU-004 ----------

    @Test
    fun listaLosMovimientosDelMesDelMasRecienteAlMasAntiguo(): Unit = runComposeUiTest {
        // Dado que tengo tres movimientos registrados en octubre de 2026
        val mercado = Movimiento("a", TipoDeMovimiento.GASTO, Dinero(54_300), Categoria.MERCADO, Datos.bogota(10, 3, 9, 45))
        val transporte = Movimiento("b", TipoDeMovimiento.GASTO, Dinero(18_500), Categoria.TRANSPORTE, Datos.bogota(10, 15, 7, 10))
        val ingreso = Movimiento("c", TipoDeMovimiento.INGRESO, Dinero(3_200_000), Categoria.OTROS, Datos.bogota(10, 27, 8, 15))
        abrir(listOf(mercado, ingreso, transporte))

        // Cuando abro el historial de octubre de 2026
        onNodeWithTag("barra-Historial").performClick()
        onNodeWithText("Octubre 2026").assertIsDisplayed()

        // Entonces veo los tres, del más reciente al más antiguo, con fecha, categoría y monto
        val filas = listOf(ingreso, transporte, mercado).map { onNodeWithTag(MarcasDePiezas.fila(it)).performScrollTo().assertIsDisplayed() }
        val arribas = listOf(ingreso, transporte, mercado).map { onNodeWithTag(MarcasDePiezas.fila(it)).getBoundsInRoot().top }
        assertTrue(arribas.zipWithNext().all { (a, b) -> a < b }, "Orden en pantalla: $arribas")
        filas[0].assert(hasText("Otros")).assert(hasText(Formato.ingresos(3_200_000))).assert(hasText("Ingreso · 8:15"))
        filas[1].assert(hasText("Transporte")).assert(hasText(Formato.gastos(18_500))).assert(hasText("Gasto · 7:10"))
        filas[2].assert(hasText("Mercado")).assert(hasText(Formato.gastos(54_300))).assert(hasText("Gasto · 9:45"))
        onNodeWithText("Ayer · martes 27").performScrollTo().assertIsDisplayed()
        onNodeWithText("Jueves 15").performScrollTo().assertIsDisplayed()
        onNodeWithText("Sábado 3").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun alCambiarDeMesSoloAparecenLosDeEseMes(): Unit = runComposeUiTest {
        // Dado que tengo movimientos en septiembre y en octubre de 2026
        val octubre = Datos.octubreDelMockup()
        val septiembre = Datos.septiembre()
        abrir(octubre + septiembre)
        onNodeWithTag("barra-Historial").performClick()
        assertTrue(octubre.all { cuantos(MarcasDePiezas.fila(it)) == 1 })
        assertTrue(septiembre.none { cuantos(MarcasDePiezas.fila(it)) == 1 })

        // Cuando paso del historial de octubre al de septiembre
        alMesAnterior("septiembre de 2026")

        // Entonces veo solo los movimientos de septiembre
        onNodeWithText("Septiembre 2026").assertIsDisplayed()
        septiembre.forEach { onNodeWithTag(MarcasDePiezas.fila(it)).performScrollTo().assertIsDisplayed() }
        assertTrue(octubre.none { cuantos(MarcasDePiezas.fila(it)) == 1 }, "Quedó un movimiento de octubre en septiembre")
        // La franja Entró y Salió también es la de septiembre.
        onNode(hasText("Entró") and hasText(Formato.ingresos(2_900_000))).assertIsDisplayed()
        onNode(hasText("Salió") and hasText(Formato.gastos(125_000))).assertIsDisplayed()
        // El de las 11:30 p. m. del 30 de septiembre en Bogotá es de septiembre (I-06).
        onNodeWithText("Miércoles 30").performScrollTo().assertIsDisplayed()
        onNodeWithText("Gasto · 23:30").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun unMesSinMovimientosLoDice(): Unit = runComposeUiTest {
        // Dado que no registré nada en agosto de 2026
        abrir(Datos.octubreDelMockup() + Datos.septiembre())
        onNodeWithTag("barra-Historial").performClick()

        // Cuando abro el historial de agosto de 2026
        alMesAnterior("septiembre de 2026")
        alMesAnterior("agosto de 2026")

        // Entonces veo un mensaje que dice que ese mes no tiene movimientos
        onNodeWithText("Agosto 2026").assertIsDisplayed()
        onNodeWithText("No hay movimientos en agosto de 2026.").assertIsDisplayed()
        assertTrue((Datos.octubreDelMockup() + Datos.septiembre()).none { cuantos(MarcasDePiezas.fila(it)) == 1 })
    }

    // ---------- Un solo mes para toda la app ----------

    @Test
    fun laFlechaSiguienteNoPasaDelMesActual(): Unit = runComposeUiTest {
        abrir(Datos.octubreDelMockup() + Datos.septiembre())
        // En Inicio, en el mes actual, la flecha siguiente está deshabilitada y dice por qué.
        onNodeWithContentDescription("Mes siguiente: noviembre de 2026, todavía no empieza").assertIsNotEnabled()
        alMesAnterior("septiembre de 2026")
        onNodeWithText("Septiembre 2026").assertIsDisplayed()
        onNodeWithContentDescription("Mes siguiente: octubre de 2026").assertIsEnabled().performClick()
        onNodeWithText("Octubre 2026").assertIsDisplayed()
        onNodeWithContentDescription("Mes siguiente: noviembre de 2026, todavía no empieza").assertIsNotEnabled().performClick()
        onNodeWithText("Octubre 2026").assertIsDisplayed()
        assertEquals(0, onAllNodesWithText("Noviembre 2026").fetchSemanticsNodes().size)
    }

    @Test
    fun elMesElegidoSeConservaAlCambiarDeSeccion(): Unit = runComposeUiTest {
        abrir(Datos.octubreDelMockup() + Datos.septiembre())
        onNodeWithTag("barra-Historial").performClick()
        alMesAnterior("septiembre de 2026")

        onNodeWithTag("barra-Resumen").performClick()
        onNodeWithText("Septiembre 2026").assertIsDisplayed()
        onNodeWithTag(MarcasDeSecciones.SALDO_DEL_RESUMEN).assertTextEquals(Formato.pesos(2_775_000))

        onNodeWithTag("barra-Categorías").performClick()
        onNodeWithText("Septiembre 2026").assertIsDisplayed()
        onNodeWithText("Sin tope · ${Formato.pesos(60_000)} en septiembre").assertIsDisplayed()

        onNodeWithTag("barra-Inicio").performClick()
        onNodeWithText("Septiembre 2026").assertIsDisplayed()
        onNodeWithText("Saldo de septiembre").assertIsDisplayed()
        onNodeWithTag(MarcasDeInicio.SALDO).assertTextEquals(Formato.pesos(2_775_000))
        // Un mes que ya terminó: la cinta va llena y lo dice.
        onNodeWithText("Terminó el 30 de septiembre").assertIsDisplayed()
    }

    @Test
    fun alAbrirLaAppDeNuevoVuelveAlMesActual(): Unit = runComposeUiTest {
        val (dependencias, _) = Datos.dependencias(Datos.octubreDelMockup() + Datos.septiembre())
        var apertura by mutableIntStateOf(0)
        setContent { key(apertura) { Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, oscuro = false) } } }
        alMesAnterior("septiembre de 2026")
        onNodeWithText("Septiembre 2026").assertIsDisplayed()

        // Cerrar y volver a abrir: una composición nueva con la misma base.
        apertura++
        waitForIdle()
        onNodeWithText("Octubre 2026").assertIsDisplayed()
        onNodeWithText("Saldo de octubre").assertIsDisplayed()
    }

    @Test
    fun inicioDeUnMesAnteriorSinMovimientosNoInvitaAEmpezar(): Unit = runComposeUiTest {
        abrir(Datos.octubreDelMockup())
        alMesAnterior("septiembre de 2026")
        alMesAnterior("agosto de 2026")
        onNodeWithText("Saldo de agosto").assertIsDisplayed()
        onNodeWithTag(MarcasDeInicio.SALDO).assertTextEquals(Formato.pesos(0))
        onNodeWithText("Agosto no tuvo movimientos").assertIsDisplayed()
        onNodeWithText("Terminó el 31 de agosto").assertIsDisplayed()
        onNodeWithText("Sin movimientos en agosto de 2026").assertIsDisplayed()
        onNodeWithText("octubre de 2026", substring = true).assertIsDisplayed()
        assertEquals(0, onAllNodesWithText("empieza en limpio", substring = true).fetchSemanticsNodes().size)
        assertEquals(0, onAllNodesWithText("Todavía no hay movimientos").fetchSemanticsNodes().size)
    }

    @Test
    fun registrarDesdeUnMesAnteriorVuelveAlActualYMuestraElCambio(): Unit = runComposeUiTest {
        val (dependencias, _) = Datos.dependencias(Datos.octubreDelMockup() + Datos.septiembre())
        setContent { Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, oscuro = false) } }
        alMesAnterior("septiembre de 2026")
        onNodeWithText("Registrar").performClick()
        onNodeWithTag(MarcasDeRegistro.MONTO).performTextReplacement("18500")
        onNodeWithText("Transporte").performClick()

        onNodeWithText("Octubre 2026").assertIsDisplayed()
        onNodeWithTag(MarcasDeInicio.SALDO).assertTextEquals(Formato.pesos(1_054_700 - 18_500))
        onNodeWithText("Deshacer").assertIsDisplayed()
    }

    // ---------- El total de cada día ----------

    @Test
    fun elTotalDelDiaSeparaLoQueEntroDeLoQueSalioYSigueAlFiltro(): Unit = runComposeUiTest {
        // El 27 entra el sueldo y sale un mercado: el día no se resume en un neto (D-35).
        val mercado = Movimiento("g7", TipoDeMovimiento.GASTO, Dinero(54_300), Categoria.MERCADO, Datos.bogota(10, 27, 13, 15))
        abrir(Datos.octubreDelMockup() + mercado)
        onNodeWithTag("barra-Historial").performClick()

        onNodeWithContentDescription("Ingresos del día: 3.200.000 pesos").assertIsDisplayed()
        onNodeWithContentDescription("Gastos del día: 54.300 pesos").assertIsDisplayed()
        assertEquals(0, onAllNodesWithContentDescription("Total del día", substring = true).fetchSemanticsNodes().size)

        onNodeWithText("Gastos").performClick()
        onNodeWithContentDescription("Gastos del día: 54.300 pesos").assertIsDisplayed()
        assertEquals(0, onAllNodesWithContentDescription("Ingresos del día", substring = true).fetchSemanticsNodes().size)

        onNodeWithText("Ingresos").performClick()
        onNodeWithContentDescription("Ingresos del día: 3.200.000 pesos").assertIsDisplayed()
        assertEquals(0, onAllNodesWithContentDescription("Gastos del día", substring = true).fetchSemanticsNodes().size)
    }
}
