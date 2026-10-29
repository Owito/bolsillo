package com.owito.bolsillo.ui.pantallas

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.owito.bolsillo.dominio.Categoria
import com.owito.bolsillo.dominio.Dinero
import com.owito.bolsillo.dominio.GastoAcumulado
import com.owito.bolsillo.dominio.Mes
import com.owito.bolsillo.dominio.Movimiento
import com.owito.bolsillo.dominio.ResumenDelMes
import com.owito.bolsillo.dominio.TipoDeMovimiento
import com.owito.bolsillo.ui.AppBolsillo
import com.owito.bolsillo.ui.Formato
import com.owito.bolsillo.ui.componentes.MarcasDelGrafico
import com.owito.bolsillo.ui.componentes.MarcasDePiezas
import com.owito.bolsillo.ui.componentes.MesDePantalla
import com.owito.bolsillo.ui.tema.ColoresClaro
import com.owito.bolsillo.ui.tema.TemaDeBolsillo
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * HU-007, el gráfico del mes (RF-08): un escenario por criterio de aceptación, el gasto día a día y el
 * crecimiento de las barras con el token `grafico`, también con "Quitar animaciones". El reloj de las
 * pruebas está en el 28 de octubre de 2026 a las 10:22.
 */
@OptIn(ExperimentalTestApi::class)
class GraficoDelMesTest {

    private val nbsp = Formato.NBSP

    private fun ComposeUiTest.abrirResumen(movimientos: List<Movimiento>, ahora: kotlin.time.Instant = Datos.AHORA) {
        val (dependencias, _) = Datos.dependencias(movimientos, ahora)
        setContent { Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, oscuro = false) } }
        onNodeWithTag("barra-Resumen").performClick()
    }

    private fun ComposeUiTest.cuantos(etiqueta: String) = onAllNodesWithTag(etiqueta).fetchSemanticsNodes().size

    /** Los textos que se ven dentro de la tarjeta de las barras, en el árbol sin fusionar. */
    private fun ComposeUiTest.textosDeLasBarras(): List<String> =
        onAllNodes(hasAnyAncestor(hasTestTag(MarcasDeSecciones.BARRAS_DEL_RESUMEN)), useUnmergedTree = true)
            .fetchSemanticsNodes()
            .flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty().map { texto -> texto.text } }

    private fun gasto(id: String, pesos: Long, categoria: Categoria, dia: Int) =
        Movimiento(id, TipoDeMovimiento.GASTO, Dinero(pesos), categoria, Datos.bogota(10, dia, 12, 0))

    // ---------- Escenarios de HU-007 ----------

    @Test
    fun elGraficoMuestraElTotalYElPorcentajeDeCadaCategoria(): Unit = runComposeUiTest {
        // Dado que en octubre de 2026 tengo gastos en cuatro categorías
        abrirResumen(
            listOf(
                gasto("a", 642_300, Categoria.MERCADO, 3),
                gasto("b", 298_000, Categoria.SERVICIOS, 5),
                gasto("c", 186_400, Categoria.TRANSPORTE, 9),
                gasto("d", 95_000, Categoria.SALUD, 20),
            ),
        )
        // Cuando abro el resumen de octubre de 2026
        onNodeWithText("Octubre 2026").assertIsDisplayed()
        // Entonces cada categoría aparece con su total en pesos y su porcentaje del gasto del mes
        // (restos mayores sobre 1.221.700: 52,6 + 24,4 + 15,2 + 7,8).
        listOf(
            "Mercado: 642.300 pesos, 52,6 % de tus gastos",
            "Servicios: 298.000 pesos, 24,4 % de tus gastos",
            "Transporte: 186.400 pesos, 15,2 % de tus gastos",
            "Salud: 95.000 pesos, 7,8 % de tus gastos",
        ).forEach { onNodeWithContentDescription(it).performScrollTo().assertIsDisplayed() }
        assertEquals(0, onAllNodesWithContentDescription("Ocio:", substring = true).fetchSemanticsNodes().size, "Sin gastos, Ocio no lleva barra")
        onNodeWithText("Mercado se lleva el 53$nbsp% de tus gastos").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun losPorcentajesMostradosSumanCien(): Unit = runComposeUiTest {
        // Dado que en el mes tengo gastos en varias categorías (las seis del mockup)
        abrirResumen(Datos.octubreDelMockup())
        // Cuando abro el resumen del mes, entonces los porcentajes mostrados suman exactamente 100 %
        val patron = Regex("""^(\d+),(\d)$nbsp%$""")
        val decimas = textosDeLasBarras().mapNotNull { patron.find(it) }.map { it.groupValues[1].toInt() * 10 + it.groupValues[2].toInt() }
        assertEquals(listOf(379, 227, 148, 110, 70, 66), decimas)
        assertEquals(1000, decimas.sum())
    }

    @Test
    fun tresGastosIgualesTambienSumanCien(): Unit = runComposeUiTest {
        // El caso que el redondeo por separado deja en 99,9: un tercio cada uno.
        abrirResumen(listOf(gasto("a", 10_000, Categoria.MERCADO, 2), gasto("b", 10_000, Categoria.OCIO, 3), gasto("c", 10_000, Categoria.SALUD, 4)))
        val patron = Regex("""^(\d+),(\d)$nbsp%$""")
        val decimas = textosDeLasBarras().mapNotNull { patron.find(it) }.map { it.groupValues[1].toInt() * 10 + it.groupValues[2].toInt() }
        assertEquals(listOf(334, 333, 333), decimas)
    }

    @Test
    fun elGraficoSeEntiendeSinDistinguirColores(): Unit = runComposeUiTest {
        // Dado que tengo gastos en varias categorías, cuando abro el resumen del mes,
        abrirResumen(Datos.octubreDelMockup())
        // entonces cada porción muestra el nombre de la categoría y su valor en texto.
        val textos = textosDeLasBarras()
        val esperadas = listOf(
            Triple("Mercado", 812_400L, 379),
            Triple("Servicios", 486_900L, 227),
            Triple("Transporte", 318_000L, 148),
            Triple("Ocio", 236_000L, 110),
            Triple("Otros", 150_000L, 70),
            Triple("Salud", 142_000L, 66),
        )
        esperadas.forEach { (nombre, pesos, decimas) ->
            assertTrue(nombre in textos, "Falta el nombre $nombre en las barras")
            assertTrue(Formato.pesos(pesos) in textos, "Falta el monto de $nombre")
            assertTrue(Formato.porcentaje(decimas) in textos, "Falta el porcentaje de $nombre")
        }
        // Y el gasto día a día dice su valor en texto, con una descripción para el lector de pantalla.
        onNode(hasText("Hoy") and hasText(Formato.pesos(2_145_300))).performScrollTo().assertIsDisplayed()
        onNodeWithTag(MarcasDelGrafico.DIA_A_DIA).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun unMesSinGastosNoMuestraUnGraficoVacio(): Unit = runComposeUiTest {
        // Dado que no tengo gastos en el mes (noviembre, con solo un ingreso)
        val ingreso = Movimiento("i", TipoDeMovimiento.INGRESO, Dinero(2_000_000), Categoria.OTROS, Datos.bogota(11, 1, 8, 0))
        abrirResumen(Datos.octubreDelMockup() + ingreso, ahora = Datos.bogota(11, 1, 9, 10))
        // Cuando abro el resumen del mes, entonces veo un mensaje en lugar del gráfico
        onNodeWithText("Noviembre 2026").assertIsDisplayed()
        onNodeWithTag(MarcasDeSecciones.SIN_GASTOS).performScrollTo().assertIsDisplayed()
        onNodeWithText("Sin gastos en noviembre de 2026").assertIsDisplayed()
        assertEquals(0, cuantos(MarcasDeSecciones.BARRAS_DEL_RESUMEN))
        assertEquals(0, cuantos(MarcasDelGrafico.DIA_A_DIA))
        // En un mes anterior sin gastos el mensaje no invita a registrar: lo de hoy va al mes actual.
        onNodeWithContentDescription("Mes anterior: octubre de 2026").performScrollTo().performClick()
        onNodeWithTag(MarcasDelGrafico.DIA_A_DIA).performScrollTo().assertIsDisplayed()
        onNodeWithContentDescription("Mes anterior: septiembre de 2026").performScrollTo().performClick()
        onNodeWithText("Ese mes no tuvo gastos, así que no hay nada que graficar.").performScrollTo().assertIsDisplayed()
        assertEquals(0, cuantos(MarcasDelGrafico.DIA_A_DIA))
    }

    // ---------- Gasto día a día ----------

    @Test
    fun elGastoDiaADiaAcumulaHastaHoyYLoDiceEnTexto(): Unit = runComposeUiTest {
        abrirResumen(Datos.octubreDelMockup())
        onNode(hasText("Hoy") and hasText(Formato.pesos(2_145_300))).performScrollTo().assertIsDisplayed()
        onNodeWithContentDescription(
            "Gasto acumulado de octubre de 2026: 0 pesos el día 1, 1.299.300 pesos el día 8, 1.617.300 pesos el día 15, " +
                "1.767.300 pesos el día 22 y 2.145.300 pesos hoy, día 28.",
        ).performScrollTo().assertIsDisplayed()
        // La línea está dibujada: hay píxeles del color del gasto sobre la tarjeta.
        val pixeles = onNodeWithTag(MarcasDelGrafico.DIA_A_DIA).captureToImage().toPixelMap()
        var conLinea = 0
        for (x in 0 until pixeles.width) for (y in 0 until pixeles.height) if (distancia(pixeles[x, y], ColoresClaro.gasto) < 0.05f) conLinea++
        assertTrue(conLinea > pixeles.width, "La línea del gasto acumulado no se ve ($conLinea píxeles)")
    }

    @Test
    fun enUnMesAnteriorLaEtiquetaDiceTotalYLaSerieVaHastaElUltimoDia(): Unit = runComposeUiTest {
        abrirResumen(Datos.octubreDelMockup() + Datos.septiembre())
        onNodeWithContentDescription("Mes anterior: septiembre de 2026").performClick()
        onNode(hasText("Total") and hasText(Formato.pesos(125_000))).performScrollTo().assertIsDisplayed()
        // El gasto de las 11:30 p. m. del 30 cuenta el día 30 de septiembre (I-06).
        onNodeWithContentDescription(
            "Gasto acumulado de septiembre de 2026: 0 pesos el día 1, 0 pesos el día 8, 85.000 pesos el día 15, " +
                "85.000 pesos el día 22 y 125.000 pesos al cierre del mes, día 30.",
        ).performScrollTo().assertIsDisplayed()
    }

    // ---------- Las barras crecen una sola vez al entrar ----------

    private fun distancia(a: Color, b: Color): Float {
        val r = a.red - b.red
        val g = a.green - b.green
        val bl = a.blue - b.blue
        return sqrt(r * r + g * g + bl * bl)
    }

    /** Qué parte del ancho de la barra de [categoria] está pintada en su color (la destacada). */
    private fun ComposeUiTest.pintado(categoria: Categoria): Float {
        val pixeles = onNodeWithTag(MarcasDePiezas.barraDe(categoria), useUnmergedTree = true).captureToImage().toPixelMap()
        val fila = pixeles.height / 2
        val color = ColoresClaro.de(categoria).color
        return (0 until pixeles.width).count { distancia(pixeles[it, fila], color) < 0.08f }.toFloat() / pixeles.width
    }

    private fun ComposeUiTest.mostrarResumen(inicial: ResumenDelMes): (ResumenDelMes) -> Unit {
        var resumen by mutableStateOf(inicial)
        setContent {
            TemaDeBolsillo(oscuro = false) {
                Box(Modifier.size(412.dp, 915.dp)) {
                    ResumenPantalla(
                        resumen = resumen,
                        serie = GastoAcumulado.de(resumen.mes, resumen.movimientos, Datos.AHORA),
                        mes = MesDePantalla(resumen.mes, Mes(2026, 10)) {},
                        alRegistrar = {},
                        alIr = {},
                    )
                }
            }
        }
        return { resumen = it }
    }

    @Test
    fun lasBarrasCrecenUnaSolaVezAlEntrar(): Unit = runComposeUiTest {
        mainClock.autoAdvance = false
        val cambiar = mostrarResumen(ResumenDelMes.de(Mes(2026, 10), Datos.octubreDelMockup()))
        val alEntrar = pintado(Categoria.MERCADO)
        mainClock.advanceTimeBy(48)
        val alPrincipio = pintado(Categoria.MERCADO)
        // 450 ms del token `grafico` y un cuadro más.
        mainClock.advanceTimeBy(450)
        val alFinal = pintado(Categoria.MERCADO)
        assertTrue(alEntrar < 0.02f, "Al entrar la barra empieza vacía ($alEntrar)")
        assertTrue(alPrincipio > 0.02f && alPrincipio < 0.8f, "A los 48 ms va creciendo ($alPrincipio)")
        assertTrue(alFinal > 0.97f, "A los 450 ms la barra mayor llena el ancho ($alFinal)")

        // Cambiar de mes dentro del Resumen no la vuelve a animar.
        cambiar(ResumenDelMes.de(Mes(2026, 9), Datos.septiembre()))
        mainClock.advanceTimeByFrame()
        assertTrue(pintado(Categoria.MERCADO) > 0.97f, "Al cambiar de mes las barras no vuelven a crecer")
    }

    @Test
    fun conQuitarAnimacionesLasBarrasAparecenCompletas(): Unit = runComposeUiTest(
        // "Quitar animaciones" de Android deja la escala de duración en cero; Compose la lee de aquí.
        effectContext = object : MotionDurationScale {
            override val scaleFactor: Float = 0f
        },
    ) {
        mainClock.autoAdvance = false
        mostrarResumen(ResumenDelMes.de(Mes(2026, 10), Datos.octubreDelMockup()))
        mainClock.advanceTimeByFrame()
        mainClock.advanceTimeByFrame()
        val pintada = pintado(Categoria.MERCADO)
        assertTrue(pintada > 0.97f, "Con la escala en cero, en el primer cuadro la barra ya está completa ($pintada)")
    }
}
