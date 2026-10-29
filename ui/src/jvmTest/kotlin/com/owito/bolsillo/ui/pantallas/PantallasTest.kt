package com.owito.bolsillo.ui.pantallas

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onAllNodesWithContentDescription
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
import com.owito.bolsillo.ui.componentes.Marcas
import com.owito.bolsillo.ui.componentes.MarcasDePiezas
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Escenarios de HU-001, HU-003 y HU-009 vistos en la interfaz, y las secciones con datos reales. */
@OptIn(ExperimentalTestApi::class)
class PantallasTest {

    private val nbsp = Formato.NBSP

    @Test
    fun unMesSinMovimientosMuestraSaldoCeroYElEstadoVacio(): Unit = runComposeUiTest {
        // HU-003: nada registrado en noviembre de 2026 y se abre la app en noviembre.
        val (dependencias, _) = Datos.dependencias(ahora = Datos.bogota(11, 1, 9, 10))
        setContent { Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, oscuro = false) } }

        onNodeWithText("Noviembre 2026").assertIsDisplayed()
        onNodeWithTag(MarcasDeInicio.SALDO).assertTextEquals(Formato.pesos(0))
        onNodeWithText("Saldo de noviembre").assertIsDisplayed()
        onNodeWithText("Noviembre empieza en limpio").assertIsDisplayed()
        onNodeWithText("Día 1 de 30").assertIsDisplayed()
        onNodeWithText("Todavía no hay movimientos").assertIsDisplayed()
        onNodeWithText("Registrar").assertIsDisplayed()
    }

    @Test
    fun unSaldoNegativoSeMuestraConSuSigno(): Unit = runComposeUiTest {
        val movimientos = listOf(
            Movimiento("i", TipoDeMovimiento.INGRESO, Dinero(500_000), Categoria.OTROS, Datos.bogota(10, 2, 9, 0)),
            Movimiento("g", TipoDeMovimiento.GASTO, Dinero(620_000), Categoria.SERVICIOS, Datos.bogota(10, 3, 9, 0)),
        )
        val (dependencias, _) = Datos.dependencias(movimientos)
        setContent { Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, oscuro = false) } }

        onNodeWithTag(MarcasDeInicio.SALDO).assertTextEquals("${Formato.MENOS}$nbsp$$nbsp" + "120.000")
        onNodeWithText("Saldo de octubre").assertIsDisplayed()
    }

    @Test
    fun laTarjetaDelMesDiceElAvanceYQueSeGuardaEnElTelefono(): Unit = runComposeUiTest {
        val (dependencias, _) = Datos.dependencias()
        setContent { Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, oscuro = false) } }
        // El reloj de las pruebas está en el 28 de octubre de 2026.
        onNodeWithText("Octubre 2026").assertIsDisplayed()
        onNodeWithText("Día 28 de 31").assertIsDisplayed()
        onNodeWithText("Guardado solo en este teléfono").assertIsDisplayed()
        val enLaTarjeta = hasAnyAncestor(hasTestTag(MarcasDePiezas.TARJETA_DEL_MES))
        onNode(hasText(Formato.ingresos(3_200_000)) and enLaTarjeta).assertIsDisplayed()
        onNode(hasText(Formato.gastos(2_145_300)) and enLaTarjeta).assertIsDisplayed()
    }

    @Test
    fun inicioMuestraLasTresCategoriasMayoresYLosMovimientosPorDia(): Unit = runComposeUiTest {
        val (dependencias, _) = Datos.dependencias()
        setContent { Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, oscuro = false) } }

        onNodeWithText("En qué se te va").assertIsDisplayed()
        onNodeWithContentDescription("Mercado: 812.400 pesos, 37,9 % de tus gastos").assertIsDisplayed()
        onNodeWithContentDescription("Servicios: 486.900 pesos, 22,7 % de tus gastos").assertIsDisplayed()
        onNodeWithContentDescription("Transporte: 318.000 pesos, 14,8 % de tus gastos").performScrollTo().assertIsDisplayed()
        assertEquals(0, onAllNodesWithContentDescription("Ocio: 236.000 pesos, 11,0 % de tus gastos").fetchSemanticsNodes().size)

        // Los cinco movimientos más recientes: el 27 (ayer), el 26, el 25, el 20 y el 9.
        onNodeWithContentDescription("Ayer, martes 27 de octubre").performScrollTo().assertIsDisplayed()
        onNodeWithText("Lunes 26").performScrollTo().assertIsDisplayed()
        onNodeWithText("Viernes 9").performScrollTo().assertIsDisplayed()
        onNodeWithText("Ingreso · 8:15").performScrollTo().assertIsDisplayed()
        assertEquals(0, onAllNodesWithText("Gasto · 9:45").fetchSemanticsNodes().size, "El del 3 de octubre no es de los cinco últimos")
    }

    @Test
    fun sinMontoTocarUnaCategoriaNoGuardaYLoDice(): Unit = runComposeUiTest {
        // HU-001: "no guarda un gasto en cero".
        val (dependencias, repositorio) = Datos.dependencias()
        setContent { Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, oscuro = false) } }

        onNodeWithText("Registrar").performClick()
        onNodeWithText(AYUDA_CATEGORIA).assertIsDisplayed()
        onNodeWithText("Mercado").performClick()
        onNodeWithTag(MarcasDeRegistro.AVISO).assertIsDisplayed()
        onNodeWithText(AVISO_MONTO).assertIsDisplayed()
        assertEquals(7, repositorio.todos().size)

        onNodeWithTag("tecla-0").performClick()
        onNodeWithTag("tecla-000").performClick()
        onNodeWithText("Mercado").performClick()
        assertEquals(7, repositorio.todos().size, "Un monto de ceros no es un monto")
        onNodeWithText("Nuevo gasto").assertIsDisplayed()
    }

    @Test
    fun elSelectorCambiaElTituloYMarcaLaOpcionElegida(): Unit = runComposeUiTest {
        val (dependencias, _) = Datos.dependencias()
        setContent { Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, oscuro = false) } }

        onNodeWithText("Registrar").performClick()
        onNodeWithText("Gasto").assertIsSelected()
        onNodeWithText("Hoy, 28 oct").assertIsDisplayed()
        onNodeWithText("Ingreso").performClick()
        onNodeWithText("Ingreso").assertIsSelected()
        onNodeWithText("Nuevo ingreso").assertIsDisplayed()
    }

    @Test
    fun deshacerQuitaElMovimientoYDevuelveElBalance(): Unit = runComposeUiTest {
        val (dependencias, repositorio) = Datos.dependencias()
        setContent { Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, oscuro = false) } }

        onNodeWithText("Registrar").performClick()
        onNodeWithTag(MarcasDeRegistro.MONTO).performTextReplacement("18500")
        onNodeWithText("Transporte").performClick()
        onNodeWithText("Gasto de ${Formato.pesos(18_500)} en Transporte guardado.").assertIsDisplayed()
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
        onNodeWithContentDescription("Cerrar sin guardar").performClick()
        assertEquals(Pantalla.INICIO, navegacion.actual)
        assertEquals(7, repositorio.todos().size)
    }

    @Test
    fun elHistorialAgrupaPorDiaConSuTotalYFiltra(): Unit = runComposeUiTest {
        val (dependencias, _) = Datos.dependencias()
        setContent { Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, oscuro = false) } }

        onNodeWithTag("barra-Historial").performClick()
        onNodeWithTag("barra-Historial").assertIsSelected()
        onNode(hasText("Historial") and isHeading()).assertIsDisplayed()
        onNodeWithText("Octubre 2026").assertIsDisplayed()
        onNodeWithText("Entró").assertIsDisplayed()
        onNodeWithText("Salió").assertIsDisplayed()
        onNodeWithContentDescription("Mes siguiente: noviembre de 2026, todavía no empieza").assertIsNotEnabled()
        onNodeWithText("Ayer · martes 27").assertIsDisplayed()
        onNodeWithContentDescription("Ingresos del día: 3.200.000 pesos").assertIsDisplayed()
        onNodeWithText("Domingo 25").performScrollTo().assertIsDisplayed()
        onNodeWithContentDescription("Gastos del día: 236.000 pesos").performScrollTo().assertIsDisplayed()

        onNodeWithText("Todos").assertIsSelected()
        onNodeWithText("Gastos").performClick()
        onNodeWithText("Gastos").assertIsSelected()
        assertEquals(0, onAllNodesWithText("Ingreso · 8:15").fetchSemanticsNodes().size, "El filtro de gastos esconde el ingreso")
        onNodeWithText("Ingresos").performClick()
        onNodeWithText("Ingreso · 8:15").assertIsDisplayed()
        assertEquals(0, onAllNodesWithText("Lunes 26").fetchSemanticsNodes().size, "El filtro de ingresos esconde los gastos")
    }

    @Test
    fun enElHistorialLaUltimaFilaQuedaPorEncimaDeRegistrar(): Unit = runComposeUiTest {
        val (dependencias, _) = Datos.dependencias()
        setContent { Box(Modifier.size(360.dp, 640.dp)) { AppBolsillo(dependencias, oscuro = false) } }

        onNodeWithTag("barra-Historial").performClick()
        // El movimiento más antiguo del mes es el mercado del 3 de octubre.
        val ultima = onNodeWithTag(MarcasDePiezas.fila(Datos.octubreDelMockup().first { it.id == "g1" }))
            .performScrollTo().assertIsDisplayed().getBoundsInRoot()
        val registrar = onNodeWithTag(Marcas.REGISTRAR).getBoundsInRoot()
        val muelle = onNodeWithTag(Marcas.MUELLE).getBoundsInRoot()
        assertTrue(ultima.bottom <= registrar.top && ultima.bottom <= muelle.top, "La última fila (${ultima.bottom}) queda bajo Registrar (${registrar.top})")
    }

    @Test
    fun categoriasMuestraCadaUnaSinTopeConLoQueLlevaYComoFijarlo(): Unit = runComposeUiTest {
        // Una instalación nueva no trae topes: cada categoría dice lo que lleva y ofrece fijar el suyo.
        val (dependencias, _) = Datos.dependencias()
        setContent { Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, oscuro = false) } }

        onNodeWithTag("barra-Categorías").performClick()
        onNode(hasText("Categorías") and isHeading()).assertIsDisplayed()
        onNodeWithText("Sin tope · ${Formato.pesos(812_400)} este mes").assertIsDisplayed()
        onNodeWithText("Sin tope · ${Formato.pesos(142_000)} este mes").performScrollTo().assertIsDisplayed()
        assertEquals(6, onAllNodesWithText("Fijar tope").fetchSemanticsNodes().size, "Una por categoría")
        onNodeWithContentDescription("Fijar tope de Salud").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun elResumenConcluyeConLaCategoriaMayor(): Unit = runComposeUiTest {
        val (dependencias, _) = Datos.dependencias()
        setContent { Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, oscuro = false) } }

        onNodeWithTag("barra-Resumen").performClick()
        onNodeWithText("Te quedan").assertIsDisplayed()
        onNodeWithTag(MarcasDeSecciones.SALDO_DEL_RESUMEN).assertTextEquals(Formato.pesos(1_054_700))
        onNodeWithText("Gastaste el 67$nbsp% de lo que entró.").assertIsDisplayed()
        // 812.400 de 2.145.300 es 37,9 %: el título lo redondea a 38 %.
        onNodeWithText("Mercado se lleva el 38$nbsp% de tus gastos").performScrollTo().assertIsDisplayed()
        onNodeWithContentDescription("Salud: 142.000 pesos, 6,6 % de tus gastos").performScrollTo().assertIsDisplayed()

        onNodeWithTag("barra-Inicio").performClick()
        onNodeWithTag(MarcasDeInicio.SALDO).assertIsDisplayed()
    }
}
