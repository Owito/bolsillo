package com.owito.bolsillo.ui.pantallas

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.owito.bolsillo.dominio.Categoria
import com.owito.bolsillo.dominio.Dinero
import com.owito.bolsillo.dominio.EstadoDelTope
import com.owito.bolsillo.dominio.Mes
import com.owito.bolsillo.dominio.Movimiento
import com.owito.bolsillo.dominio.TipoDeMovimiento
import com.owito.bolsillo.dominio.Tope
import com.owito.bolsillo.ui.AppBolsillo
import com.owito.bolsillo.ui.Formato
import com.owito.bolsillo.ui.TextosDeTope
import com.owito.bolsillo.ui.componentes.MarcasDePiezas
import com.owito.bolsillo.ui.tema.ColoresClaro
import com.owito.bolsillo.ui.tema.ColoresOscuro
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * HU-006 en pantalla (RF-07, I-04): un caso por escenario de la historia y, después, la hoja del
 * tope, el aviso que sale una sola vez, la barra en naranja con su marca y el lenguaje del aviso. El
 * reloj de las pruebas está en el 28 de octubre de 2026 a las 10:22.
 */
@OptIn(ExperimentalTestApi::class)
class TopesEnPantallaTest {

    private val nbsp = Formato.NBSP

    private fun gasto(id: String, pesos: Long, categoria: Categoria, dia: Int, mes: Int = 10) =
        Movimiento(id, TipoDeMovimiento.GASTO, Dinero(pesos), categoria, Datos.bogota(mes, dia, 12, 0))

    /** Ocio lleva 190.000 en octubre de 2026 y Mercado 54.300. */
    private fun octubreCon190EnOcio() = listOf(
        gasto("o1", 120_000, Categoria.OCIO, 4),
        gasto("o2", 70_000, Categoria.OCIO, 18),
        gasto("m1", 54_300, Categoria.MERCADO, 20),
    )

    private val topeDeOcio = Tope(Categoria.OCIO, Dinero(200_000))

    private fun ComposeUiTest.abrir(
        movimientos: List<Movimiento>,
        topes: List<Tope> = listOf(topeDeOcio),
        ahora: kotlin.time.Instant = Datos.AHORA,
        oscuro: Boolean = false,
    ) = Datos.dependencias(movimientos, ahora, topes).also { (dependencias, _, _) ->
        setContent { Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, oscuro = oscuro) } }
    }

    /** Registrar un gasto en tres interacciones, como `RegistroEnTresPasosTest`. */
    private fun ComposeUiTest.registrar(pesos: Long, categoria: Categoria) {
        onNodeWithText("Registrar").performClick()
        onNodeWithTag(MarcasDeRegistro.MONTO).performTextReplacement(pesos.toString())
        onNodeWithText(categoria.nombre).performClick()
    }

    private fun ComposeUiTest.avisosEnPantalla() = onAllNodesWithTag(MarcasDePiezas.AVISO_DE_TOPE, useUnmergedTree = true).fetchSemanticsNodes().size

    private fun ComposeUiTest.aCategorias() = onNodeWithTag("barra-Categorías").performClick()

    // ---------- Escenarios de HU-006 ----------
    // Antecedentes: la categoría Ocio tiene un tope mensual de 200.000 pesos.

    @Test
    fun avisaCuandoElGastoDelMesSuperaElTope(): Unit = runComposeUiTest {
        // Dado que en octubre de 2026 llevo 190.000 pesos en Ocio
        abrir(octubreCon190EnOcio())
        aCategorias()
        onNodeWithText("Llevas ${Formato.pesos(190_000)} de ${Formato.pesos(200_000)}").assertIsDisplayed()
        onNodeWithTag("barra-Inicio").performClick()

        // Cuando registro un gasto de Ocio por 46.000 pesos
        registrar(46_000, Categoria.OCIO)

        // Entonces la app muestra que Ocio va en 236.000 de 200.000 pesos: tras guardar, con Deshacer
        onNodeWithText("Gasto de ${Formato.pesos(46_000)} en Ocio guardado.").assertIsDisplayed()
        onNodeWithText("Ocio: llevas ${Formato.pesos(236_000)} de ${Formato.pesos(200_000)}").assertIsDisplayed()
        onNodeWithText("Deshacer").assertIsDisplayed()
        // y en Categorías, con lo que va por encima del tope.
        aCategorias()
        onNodeWithText("Llevas ${Formato.pesos(236_000)} de ${Formato.pesos(200_000)}").performScrollTo().assertIsDisplayed()
        onNodeWithText("${Formato.pesos(36_000)} por encima del tope").performScrollTo().assertIsDisplayed()
        onNodeWithContentDescription("Ajustar tope de Ocio").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun superarElTopeNuncaImpideRegistrar(): Unit = runComposeUiTest {
        // Dado que en octubre de 2026 ya superé el tope de Ocio
        val (_, repositorio, _) = abrir(octubreCon190EnOcio() + gasto("o3", 46_000, Categoria.OCIO, 25))
        aCategorias()
        onNodeWithText("${Formato.pesos(36_000)} por encima del tope").performScrollTo().assertIsDisplayed()
        onNodeWithTag("barra-Inicio").performClick()
        onNodeWithTag(MarcasDeInicio.SALDO).assertTextEquals(Formato.pesos(-290_300))

        // Cuando registro otro gasto de Ocio (dos, en realidad: el primero avisa y el segundo ya no)
        registrar(15_000, Categoria.OCIO)
        registrar(9_000, Categoria.OCIO)

        // Entonces el gasto se guarda igual que cualquier otro: sin diálogo, de vuelta en Inicio
        assertEquals(6, repositorio.todos().size)
        assertEquals(Movimiento("nuevo-2", TipoDeMovimiento.GASTO, Dinero(9_000), Categoria.OCIO, Datos.AHORA), repositorio.masReciente())
        onNodeWithTag(MarcasDeInicio.SALDO).assertTextEquals(Formato.pesos(-314_300))
        onNodeWithText("Gasto de ${Formato.pesos(9_000)} en Ocio guardado.").assertIsDisplayed()
        onNodeWithText("Registrar").assertIsDisplayed()
    }

    @Test
    fun elTopeSeCuentaPorMesCalendario(): Unit = runComposeUiTest {
        // Dado que superé el tope de Ocio en octubre de 2026
        // Cuando consulto Ocio el 1 de noviembre de 2026 sin gastos nuevos
        abrir(octubreCon190EnOcio() + gasto("o3", 46_000, Categoria.OCIO, 31), ahora = Datos.bogota(11, 1, 9, 10))
        aCategorias()

        // Entonces Ocio va en 0 de 200.000 pesos
        onNodeWithText("Noviembre 2026").assertIsDisplayed()
        onNodeWithText("Llevas ${Formato.pesos(0)} de ${Formato.pesos(200_000)}").performScrollTo().assertIsDisplayed()
        onNodeWithText("0$nbsp%").performScrollTo().assertIsDisplayed()
        assertEquals(0, avisosEnPantalla(), "En noviembre Ocio no ha pasado su tope")
        // Y octubre sigue diciendo lo que pasó en octubre.
        onNodeWithContentDescription("Mes anterior: octubre de 2026").performScrollTo().performClick()
        onNodeWithText("Gastaste ${Formato.pesos(236_000)} de ${Formato.pesos(200_000)}").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun unaCategoriaSinTopeNoAvisa(): Unit = runComposeUiTest {
        // Dado que la categoría Mercado no tiene tope
        abrir(octubreCon190EnOcio())
        // Cuando registro gastos de Mercado por cualquier valor
        listOf(1L, 812_400L, Dinero.MAXIMO).forEach { pesos ->
            registrar(pesos, Categoria.MERCADO)
            onNodeWithText("Gasto de ${Formato.pesos(pesos)} en Mercado guardado.").assertIsDisplayed()
            // Entonces la app no muestra ningún aviso de tope para Mercado
            assertEquals(0, avisosEnPantalla())
        }
        aCategorias()
        onNodeWithContentDescription("Fijar tope de Mercado").performScrollTo().assertIsDisplayed()
        assertEquals(0, onAllNodesWithText("Mercado:", substring = true).fetchSemanticsNodes().size)
    }

    // ---------- Un solo aviso por tope y por mes ----------

    @Test
    fun tresGastosSeguidosPorEncimaDelTopeDanUnSoloAviso(): Unit = runComposeUiTest {
        abrir(octubreCon190EnOcio())
        val avisos = listOf(46_000L, 5_000L, 30_000L).map { pesos ->
            registrar(pesos, Categoria.OCIO)
            onNodeWithText("Gasto de ${Formato.pesos(pesos)} en Ocio guardado.").assertIsDisplayed()
            avisosEnPantalla()
        }
        assertEquals(listOf(1, 0, 0), avisos)
    }

    // ---------- La hoja del tope ----------

    @Test
    fun fijarUnTopeDesdeLaHojaConElTecladoPropio(): Unit = runComposeUiTest {
        val (_, _, topes) = abrir(Datos.octubreDelMockup(), topes = emptyList())
        aCategorias()
        onNodeWithText("Sin tope · ${Formato.pesos(486_900)} este mes").performScrollTo().assertIsDisplayed()
        onNodeWithContentDescription("Fijar tope de Servicios").performScrollTo().performClick()

        onNodeWithText("Tope de Servicios").assertIsDisplayed()
        onNodeWithText("Llevas ${Formato.pesos(486_900)} este mes").assertIsDisplayed()
        onNodeWithText(TextosDeTope.EXPLICACION).assertIsDisplayed()
        assertEquals(0, onAllNodesWithText(TextosDeTope.QUITAR).fetchSemanticsNodes().size, "Sin tope no hay nada que quitar")
        listOf("5", "000", "0", "0").forEach { onNodeWithTag("tecla-$it").performClick() }
        onNodeWithTag(MarcasDeCategorias.MONTO_DEL_TOPE).assertTextEquals(Formato.pesos(500_000), includeEditableText = false)
        onNodeWithText(TextosDeTope.GUARDAR).performClick()

        // De vuelta en Categorías, con el tope guardado.
        waitForIdle()
        assertEquals(0, onAllNodesWithTag(MarcasDeCategorias.HOJA).fetchSemanticsNodes().size, "La hoja se cerró")
        assertEquals(Tope(Categoria.SERVICIOS, Dinero(500_000)), topes.de(Categoria.SERVICIOS))
        onNodeWithText("Llevas ${Formato.pesos(486_900)} de ${Formato.pesos(500_000)}").performScrollTo().assertIsDisplayed()
        onNodeWithText("97$nbsp%").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun ajustarEmpiezaConElTopeDeHoyYQuitarloVuelveASinTope(): Unit = runComposeUiTest {
        val (_, _, topes) = abrir(Datos.octubreDelMockup(), topes = listOf(Tope(Categoria.MERCADO, Dinero(600_000))))
        aCategorias()
        // 812.400 de 600.000: pasado, con el exceso escrito.
        onNodeWithText("Llevas ${Formato.pesos(812_400)} de ${Formato.pesos(600_000)}").assertIsDisplayed()
        onNodeWithText("${Formato.pesos(212_400)} por encima del tope").assertIsDisplayed()
        onNodeWithContentDescription("Ajustar tope de Mercado").performClick()

        onNodeWithTag(MarcasDeCategorias.MONTO_DEL_TOPE).assertTextEquals(Formato.pesos(600_000), includeEditableText = false)
        onNodeWithText(TextosDeTope.QUITAR).assertIsDisplayed()
        // La primera tecla reemplaza el tope de hoy en vez de sumarle dígitos.
        listOf("9", "000", "0", "0").forEach { onNodeWithTag("tecla-$it").performClick() }
        onNodeWithTag(MarcasDeCategorias.MONTO_DEL_TOPE).assertTextEquals(Formato.pesos(900_000), includeEditableText = false)
        onNodeWithText(TextosDeTope.GUARDAR).performClick()
        waitForIdle()
        assertEquals(Dinero(900_000), topes.de(Categoria.MERCADO)?.monto)
        onNodeWithText("Llevas ${Formato.pesos(812_400)} de ${Formato.pesos(900_000)}").assertIsDisplayed()
        onNodeWithText("90$nbsp%").assertIsDisplayed()

        onNodeWithContentDescription("Ajustar tope de Mercado").performClick()
        onNodeWithContentDescription("Quitar tope de Mercado").performClick()
        waitForIdle()
        assertNull(topes.de(Categoria.MERCADO))
        onNodeWithText("Sin tope · ${Formato.pesos(812_400)} este mes").assertIsDisplayed()
    }

    @Test
    fun guardarSinMontoNoGuardaYLoDice(): Unit = runComposeUiTest {
        val (_, _, topes) = abrir(Datos.octubreDelMockup(), topes = emptyList())
        aCategorias()
        onNodeWithContentDescription("Fijar tope de Salud").performScrollTo().performClick()
        onNodeWithTag("tecla-0").performClick()
        onNodeWithText(TextosDeTope.GUARDAR).performClick()
        onNodeWithText(TextosDeTope.AVISO_MONTO).assertIsDisplayed()
        onNodeWithText("Tope de Salud").assertIsDisplayed()
        assertTrue(topes.todos().isEmpty())
        // Con un monto válido, el aviso se va y guarda.
        listOf("9", "0", "000").forEach { onNodeWithTag("tecla-$it").performClick() }
        assertEquals(0, onAllNodesWithText(TextosDeTope.AVISO_MONTO).fetchSemanticsNodes().size)
        onNodeWithText(TextosDeTope.GUARDAR).performClick()
        waitForIdle()
        assertEquals(Dinero(90_000), topes.de(Categoria.SALUD)?.monto)
    }

    @Test
    fun cerrarLaHojaNoGuardaNada(): Unit = runComposeUiTest {
        val (_, _, topes) = abrir(Datos.octubreDelMockup(), topes = emptyList())
        aCategorias()
        onNodeWithContentDescription("Fijar tope de Ocio").performScrollTo().performClick()
        listOf("2", "000", "0").forEach { onNodeWithTag("tecla-$it").performClick() }
        onNodeWithContentDescription("Cerrar sin guardar").performClick()
        waitForIdle()
        assertEquals(0, onAllNodesWithTag(MarcasDeCategorias.HOJA).fetchSemanticsNodes().size)
        assertTrue(topes.todos().isEmpty())
        onNodeWithText("Sin tope · ${Formato.pesos(236_000)} este mes").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun enUnMesAnteriorSeComparaConElTopeDeHoyYLoDice(): Unit = runComposeUiTest {
        abrir(Datos.octubreDelMockup() + Datos.septiembre())
        aCategorias()
        assertEquals(0, onAllNodesWithText(TextosDeTope.COMPARADO_CON_HOY).fetchSemanticsNodes().size)
        onNodeWithContentDescription("Mes anterior: septiembre de 2026").performClick()
        onNodeWithText(TextosDeTope.COMPARADO_CON_HOY).assertIsDisplayed()
        onNodeWithText("Gastaste ${Formato.pesos(40_000)} de ${Formato.pesos(200_000)}").performScrollTo().assertIsDisplayed()
        onNodeWithText("Sin tope · ${Formato.pesos(60_000)} en septiembre").performScrollTo().assertIsDisplayed()
    }

    /**
     * Con la letra al 130 % en un teléfono de 360 dp, "Fijar tope" baja a la línea siguiente y queda a
     * la derecha, alineado con "Ajustar tope", como en el mockup; nada se sale de su tarjeta.
     */
    @Test
    fun conLetraGrandeLosBotonesDelTopeQuedanALaDerecha(): Unit = runComposeUiTest {
        val (dependencias, _, _) = Datos.dependencias(Datos.octubreDelMockup(), topes = listOf(Tope(Categoria.MERCADO, Dinero(600_000))))
        setContent {
            val base = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(base.density, fontScale = 1.3f)) {
                Box(Modifier.size(360.dp, 800.dp)) { AppBolsillo(dependencias, oscuro = false) }
            }
        }
        aCategorias()
        listOf(Categoria.MERCADO to "Ajustar tope de Mercado", Categoria.SALUD to "Fijar tope de Salud").forEach { (categoria, boton) ->
            val tarjeta = onNodeWithTag(MarcasDeCategorias.tarjeta(categoria)).performScrollTo().getBoundsInRoot()
            val limites = onNodeWithContentDescription(boton).performScrollTo().assertIsDisplayed().getBoundsInRoot()
            // 16 dp de relleno de la tarjeta, menos los 8 dp que el botón se corre para alinear su texto.
            val esperado = tarjeta.right - 8.dp
            assertTrue(abs((limites.right - esperado).value) < 1f, "$boton termina en ${limites.right}; se esperaba $esperado")
            assertTrue(limites.left > tarjeta.left && limites.bottom <= tarjeta.bottom, "$boton se sale de su tarjeta")
        }
    }

    // ---------- La barra y el lenguaje ----------

    /** La barra pasada es naranja (`alerta`), nunca roja (`fallo`), y lleva la marca del tope en `tinta`. */
    @Test
    fun laBarraPasadaVaEnNaranjaConLaMarcaDelTope(): Unit = runComposeUiTest {
        var oscuro by mutableStateOf(false)
        val (dependencias, _, _) = Datos.dependencias(
            Datos.octubreDelMockup(),
            topes = listOf(Tope(Categoria.MERCADO, Dinero(600_000)), Tope(Categoria.SERVICIOS, Dinero(1_000_000))),
        )
        setContent { Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, oscuro = oscuro) } }
        aCategorias()
        for (tema in listOf(false, true)) {
            oscuro = tema
            waitForIdle()
            val colores = if (tema) ColoresOscuro else ColoresClaro
            fun cuenta(categoria: Categoria, color: Color): Int {
                val pixeles = onNodeWithTag(MarcasDePiezas.barraDelTope(categoria), useUnmergedTree = true).captureToImage().toPixelMap()
                var n = 0
                for (x in 0 until pixeles.width) for (y in 0 until pixeles.height) if (parecido(pixeles[x, y], color)) n++
                return n
            }
            assertTrue(cuenta(Categoria.MERCADO, colores.alerta) > 100, "La barra de Mercado (pasada) va en alerta")
            assertTrue(cuenta(Categoria.MERCADO, colores.tinta) > 10, "La marca del tope va en tinta")
            assertEquals(0, cuenta(Categoria.MERCADO, colores.fallo), "Nunca en el rojo de fallo")
            assertTrue(cuenta(Categoria.SERVICIOS, colores.catServicios) > 100, "Sin pasar, la barra va en el color de la categoría")
            assertEquals(0, cuenta(Categoria.SERVICIOS, colores.alerta), "Sin pasar, nada de naranja")
        }
    }

    private fun parecido(a: Color, b: Color) =
        abs(a.red - b.red) < 0.02f && abs(a.green - b.green) < 0.02f && abs(a.blue - b.blue) < 0.02f

    /**
     * Lo que dice la app de los topes informa sin culpa: nunca "te pasaste", "fallaste", "cuidado" ni
     * "mal" (Wendel cap. 9, `cuenta-clara.md`). Se revisan todos los textos que arma [TextosDeTope] con
     * estados dentro y fuera del tope, y los textos que quedan en pantalla tras el aviso y en Categorías.
     */
    @Test
    fun losTextosDelAvisoNoCulpan(): Unit = runComposeUiTest {
        val prohibidas = listOf("te pasaste", "pasaste", "fallaste", "cuidado", "mal", "excediste", "alerta")
        fun revisar(texto: String) {
            val minusculas = texto.lowercase()
            prohibidas.forEach { palabra ->
                assertTrue(!Regex("\\b${Regex.escape(palabra)}\\b").containsMatchIn(minusculas), "\"$texto\" dice \"$palabra\"")
            }
            assertTrue('!' !in texto && '¡' !in texto, "\"$texto\" exclama")
        }
        val estados = listOf(
            EstadoDelTope(Tope(Categoria.MERCADO, Dinero(600_000)), Mes(2026, 10), 642_300),
            EstadoDelTope(Tope(Categoria.TRANSPORTE, Dinero(250_000)), Mes(2026, 10), 186_400),
            EstadoDelTope(Tope(Categoria.OCIO, Dinero(200_000)), Mes(2026, 10), 200_000),
        )
        val generados = estados.flatMap { e ->
            listOf(
                TextosDeTope.aviso(e), TextosDeTope.porEncima(e), TextosDeTope.porcentaje(e),
                TextosDeTope.llevasDe(e, true), TextosDeTope.llevasDe(e, false),
                TextosDeTope.hablado(e, true), TextosDeTope.hablado(e, false),
            )
        } + Categoria.entries.flatMap { c ->
            listOf(
                TextosDeTope.accion(c, true), TextosDeTope.accion(c, false), TextosDeTope.tituloDeLaHoja(c),
                TextosDeTope.habladoSinTope(c, 98_000, "este mes"), TextosDeTope.sinTope(98_000, "en septiembre"),
            )
        } + listOf(
            TextosDeTope.EXPLICACION, TextosDeTope.AVISO_MONTO, TextosDeTope.COMPARADO_CON_HOY,
            TextosDeTope.FIJAR, TextosDeTope.AJUSTAR, TextosDeTope.GUARDAR, TextosDeTope.QUITAR,
            TextosDeTope.loQueLleva(642_300, true, "este mes"), TextosDeTope.loQueLleva(60_000, false, "en septiembre"),
        )
        generados.forEach(::revisar)
        assertEquals("Mercado: llevas ${Formato.pesos(642_300)} de ${Formato.pesos(600_000)}", TextosDeTope.aviso(estados[0]))

        // Y lo que de verdad queda en pantalla: la confirmación con el aviso y Categorías con un tope pasado.
        abrir(octubreCon190EnOcio())
        registrar(46_000, Categoria.OCIO)
        val enInicio = textosEnPantalla()
        assertTrue(enInicio.any { "llevas" in it }, "El aviso está en pantalla: $enInicio")
        enInicio.forEach(::revisar)
        aCategorias()
        textosEnPantalla().forEach(::revisar)
    }

    private fun ComposeUiTest.textosEnPantalla(): List<String> =
        onAllNodes(isRoot()).fetchSemanticsNodes().flatMap { raiz ->
            fun recorrer(n: androidx.compose.ui.semantics.SemanticsNode): List<String> =
                (n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } +
                    n.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()) + n.children.flatMap(::recorrer)
            recorrer(raiz)
        }
}
