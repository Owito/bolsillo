package com.owito.bolsillo.ui.pantallas

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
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
import com.owito.bolsillo.ui.Navegacion
import com.owito.bolsillo.ui.Pantalla
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Escenarios de HU-001 y HU-003 vistos en la interfaz, y las secciones con datos reales. */
@OptIn(ExperimentalTestApi::class)
class PantallasTest {

    @Test
    fun unMesSinMovimientosMuestraSaldoCeroYLaInvitacion(): Unit = runComposeUiTest {
        // HU-003: nada registrado en noviembre de 2026 y se abre la app en noviembre.
        val (dependencias, _) = Datos.dependencias(ahora = Datos.bogota(11, 1, 9, 10))
        setContent { Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, oscuro = false) } }

        onNodeWithText("Noviembre de 2026").assertIsDisplayed()
        onNodeWithTag(MarcasDeInicio.SALDO).assertTextEquals(Formato.pesos(0))
        onNodeWithText("Noviembre todavía no tiene movimientos").assertIsDisplayed()
        onNodeWithText("Registrar el primero").assertIsDisplayed()
    }

    @Test
    fun unSaldoNegativoSeMuestraConSuSigno(): Unit = runComposeUiTest {
        val movimientos = listOf(
            Movimiento("i", TipoDeMovimiento.INGRESO, Dinero(500_000), Categoria.OTROS, Datos.bogota(10, 2, 9, 0)),
            Movimiento("g", TipoDeMovimiento.GASTO, Dinero(620_000), Categoria.SERVICIOS, Datos.bogota(10, 3, 9, 0)),
        )
        val (dependencias, _) = Datos.dependencias(movimientos)
        setContent { Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, oscuro = false) } }

        onNodeWithTag(MarcasDeInicio.SALDO).assertTextEquals("${Formato.MENOS}${Formato.NBSP}$${Formato.NBSP}120.000")
        onNodeWithText("Saldo del mes").assertIsDisplayed()
    }

    @Test
    fun elSelloDiceCuandoSeGuardoPorUltimaVez(): Unit = runComposeUiTest {
        val (dependencias, _) = Datos.dependencias()
        setContent { Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, oscuro = false) } }
        // El último movimiento del mockup es la nómina del 27 a las 8:15.
        onNodeWithText("guardado en este teléfono ·").assertIsDisplayed()
        onNodeWithText("27.10.2026 08:15").assertIsDisplayed()
    }

    @Test
    fun sinMontoTocarUnaCategoriaNoGuardaYLoDice(): Unit = runComposeUiTest {
        // HU-001: "no guarda un gasto en cero".
        val (dependencias, repositorio) = Datos.dependencias()
        setContent { Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, oscuro = false) } }

        onNodeWithText("Registrar").performClick()
        onNodeWithText("Mercado").performClick()
        onNodeWithTag(MarcasDeRegistro.AVISO).assertIsDisplayed()
        onNodeWithText(AVISO_MONTO).assertIsDisplayed()
        assertEquals(7, repositorio.todos().size)

        onNodeWithTag("tecla-0").performClick()
        onNodeWithTag("tecla-000").performClick()
        onNodeWithText("Mercado").performClick()
        assertEquals(7, repositorio.todos().size, "Un monto de ceros no es un monto")
        onNodeWithText("Registrar").assertIsDisplayed()
    }

    @Test
    fun deshacerQuitaElMovimientoYDevuelveElBalance(): Unit = runComposeUiTest {
        val (dependencias, repositorio) = Datos.dependencias()
        setContent { Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, oscuro = false) } }

        onNodeWithText("Registrar").performClick()
        onNodeWithTag(MarcasDeRegistro.MONTO).performTextReplacement("18500")
        onNodeWithText("Transporte").performClick()
        onNodeWithText("Deshacer").performClick()

        onNodeWithTag(MarcasDeInicio.SALDO).assertTextEquals(Formato.pesos(1_054_700))
        assertEquals(0, onAllNodesWithText("Deshacer").fetchSemanticsNodes().size)
        assertEquals(7, repositorio.todos().size)
    }

    @Test
    fun cerrarElRegistroVuelveSinGuardar(): Unit = runComposeUiTest {
        val (dependencias, repositorio) = Datos.dependencias()
        val navegacion = Navegacion()
        setContent { Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, navegacion, oscuro = false) } }

        onNodeWithText("Registrar").performClick()
        onNodeWithTag(MarcasDeRegistro.MONTO).performTextReplacement("5000")
        assertTrue(navegacion.puedeVolver, "Desde Registro, Atrás debe quedarse en la app")
        onNodeWithContentDescription("Cancelar y volver a Inicio").performClick()
        assertEquals(Pantalla.INICIO, navegacion.actual)
        assertEquals(7, repositorio.todos().size)
    }

    @Test
    fun lasSeccionesMuestranLosDatosDelMes(): Unit = runComposeUiTest {
        val (dependencias, _) = Datos.dependencias()
        setContent { Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, oscuro = false) } }

        onNodeWithTag("barra-Historial").performClick()
        onNodeWithText("Del más reciente al más antiguo").assertIsDisplayed()
        onNodeWithText("Octubre de 2026").assertIsDisplayed()
        onNodeWithText("domingo").assertIsDisplayed()

        onNodeWithTag("barra-Categorías").performClick()
        onNodeWithText("Ordenadas por lo que llevas gastado este mes.").assertIsDisplayed()
        onNodeWithText("37,9${Formato.NBSP}% de tus gastos").assertIsDisplayed()
        onNodeWithText("Total de gastos").performScrollTo().assertIsDisplayed()

        onNodeWithTag("barra-Resumen").performClick()
        onNodeWithText("Gastaste el 67${Formato.NBSP}% de lo que entró este mes; te quedan ${Formato.pesos(1_054_700)}.").assertIsDisplayed()
        onNodeWithText("${Formato.pesos(2_145_300)} · ${Formato.porcentaje(1000)}").performScrollTo().assertIsDisplayed()

        onNodeWithTag("barra-Inicio").performClick()
        onNodeWithTag(MarcasDeInicio.SALDO).assertIsDisplayed()
    }
}
