package com.owito.bolsillo.ui.pantallas

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.owito.bolsillo.dominio.Categoria
import com.owito.bolsillo.dominio.Dinero
import com.owito.bolsillo.dominio.Movimiento
import com.owito.bolsillo.dominio.RepositorioDeMovimientosEnMemoria
import com.owito.bolsillo.dominio.RepositorioDeTopesEnMemoria
import com.owito.bolsillo.dominio.TipoDeMovimiento
import com.owito.bolsillo.dominio.Tope
import com.owito.bolsillo.ui.AppBolsillo
import com.owito.bolsillo.ui.Formato
import com.owito.bolsillo.ui.TextosDeMovimiento
import com.owito.bolsillo.ui.componentes.MarcasDePiezas
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * HU-010 en pantalla (RF-09, D-28): un caso por escenario de la historia y, después, la misma hoja desde
 * Inicio, cerrar sin cambiar nada, el aviso del tope al editar y al borrar (D-53), la accesibilidad de la
 * hoja (48 dp, Borrar separado de Editar, semántica) y la letra al 130 % sin recortes. El reloj de las
 * pruebas está en el 28 de octubre de 2026 a las 10:22.
 */
@OptIn(ExperimentalTestApi::class)
class EditarYBorrarTest {

    /** El gasto de $ 18.500 en Transporte de hoy, sobre el octubre del mockup. */
    private val transporte = Movimiento("t1", TipoDeMovimiento.GASTO, Dinero(18_500), Categoria.TRANSPORTE, Datos.AHORA)

    private fun ComposeUiTest.abrir(
        movimientos: List<Movimiento> = Datos.octubreDelMockup() + transporte,
        topes: List<Tope> = emptyList(),
        escala: Float = 1f,
        ancho: Dp = 412.dp,
        alto: Dp = 915.dp,
    ): Pair<RepositorioDeMovimientosEnMemoria, RepositorioDeTopesEnMemoria> {
        val (dependencias, repositorio, deTopes) = Datos.dependencias(movimientos, topes = topes)
        setContent {
            val base = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(base.density, fontScale = escala)) {
                Box(Modifier.size(ancho, alto)) { AppBolsillo(dependencias, oscuro = false) }
            }
        }
        return repositorio to deTopes
    }

    private fun ComposeUiTest.alHistorial() = onNodeWithTag("barra-Historial").performClick()

    private fun ComposeUiTest.abrirDetalle(movimiento: Movimiento) {
        onNodeWithTag(MarcasDePiezas.fila(movimiento)).performScrollTo().performClick()
        waitForIdle()
        onNodeWithTag(MarcasDeMovimiento.HOJA).assertIsDisplayed()
    }

    private fun ComposeUiTest.editar(movimiento: Movimiento) {
        abrirDetalle(movimiento)
        onNodeWithTag(MarcasDeMovimiento.EDITAR).performScrollTo().performClick()
        waitForIdle()
    }

    private fun ComposeUiTest.borrar(movimiento: Movimiento) {
        abrirDetalle(movimiento)
        onNodeWithTag(MarcasDeMovimiento.BORRAR).performScrollTo().performClick()
        waitForIdle()
    }

    private fun ComposeUiTest.teclear(vararg teclas: String) = teclas.forEach { onNodeWithTag("tecla-$it").performClick() }

    private fun ComposeUiTest.tocarCategoria(categoria: Categoria) {
        onNodeWithTag(MarcasDeRegistro.categoria(categoria)).performClick()
        waitForIdle()
    }

    private fun ComposeUiTest.cuantos(etiqueta: String) = onAllNodesWithTag(etiqueta).fetchSemanticsNodes().size

    // ---------- Escenarios de HU-010 ----------

    @Test
    fun corregirElMontoDeUnGasto(): Unit = runComposeUiTest {
        // Dado que registré un gasto de $ 18.500 en Transporte hoy
        val (repositorio, _) = abrir()
        onNodeWithTag(MarcasDeInicio.SALDO).assertTextEquals(Formato.pesos(1_036_200))

        // Cuando abro ese movimiento desde el historial y cambio el monto a $ 15.800
        alHistorial()
        abrirDetalle(transporte)
        onNodeWithText(TextosDeMovimiento.TITULO_DE_LA_HOJA).assertIsDisplayed()
        onNodeWithText("Gasto · hoy, miércoles 28 de octubre, 10:22").assertIsDisplayed()
        onNodeWithTag(MarcasDeMovimiento.MONTO).assertTextEquals(Formato.pesos(18_500))
        onNodeWithText(TextosDeMovimiento.EXPLICACION).assertIsDisplayed()
        onNodeWithTag(MarcasDeMovimiento.EDITAR).performClick()
        waitForIdle()
        onNodeWithText("Editar gasto").assertIsDisplayed()
        onNodeWithTag(MarcasDeRegistro.MONTO).assertTextEquals(Formato.pesos(18_500), includeEditableText = false)
        // El monto llega seleccionado: la primera tecla lo reemplaza.
        teclear("1", "5", "8", "0", "0")
        onNodeWithTag(MarcasDeRegistro.MONTO).assertTextEquals(Formato.pesos(15_800), includeEditableText = false)
        tocarCategoria(Categoria.TRANSPORTE)

        // Entonces el movimiento queda con $ 15.800 y el saldo del mes se recalcula
        assertEquals(transporte.copy(monto = Dinero(15_800)), repositorio.deId("t1"))
        onNodeWithText("Cambios guardados: gasto de ${Formato.pesos(15_800)} en Transporte.").assertIsDisplayed()
        onNodeWithText("Deshacer").assertIsDisplayed()
        onNodeWithTag(MarcasDePiezas.fila(transporte)).performScrollTo().assert(hasText(Formato.gastos(15_800)))
        onNodeWithText(Formato.gastos(2_161_100)).assertIsDisplayed()
        onNodeWithTag("barra-Inicio").performClick()
        onNodeWithTag(MarcasDeInicio.SALDO).assertTextEquals(Formato.pesos(1_038_900))
    }

    @Test
    fun cambiarLaCategoriaOElTipo(): Unit = runComposeUiTest {
        // Dado que registré un gasto en Otros que era de Mercado
        val otros = Movimiento("x1", TipoDeMovimiento.GASTO, Dinero(54_300), Categoria.OTROS, Datos.bogota(10, 27, 18, 40))
        val (repositorio, _) = abrir(Datos.octubreDelMockup() + otros)
        alHistorial()

        // Cuando abro el movimiento y elijo Mercado
        editar(otros)
        onNodeWithTag(MarcasDeRegistro.categoria(Categoria.OTROS))
            .assert(hasText(TextosDeMovimiento.ACTUAL))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Selected, true))
        onNodeWithText("27 oct · 18:40").assertIsDisplayed()
        tocarCategoria(Categoria.MERCADO)

        // Entonces el movimiento queda en Mercado con su fecha y su monto originales
        assertEquals(otros.copy(categoria = Categoria.MERCADO), repositorio.deId("x1"))
        onNodeWithTag(MarcasDePiezas.fila(otros)).performScrollTo().assert(hasText("Mercado")).assert(hasText("Gasto · 18:40"))

        // Y el tipo: era un ingreso.
        editar(otros)
        onNodeWithText("Ingreso").performClick()
        onNodeWithText("Editar ingreso").assertIsDisplayed()
        tocarCategoria(Categoria.MERCADO)
        assertEquals(otros.copy(categoria = Categoria.MERCADO, tipo = TipoDeMovimiento.INGRESO), repositorio.deId("x1"))
        onNodeWithTag(MarcasDePiezas.fila(otros)).performScrollTo().assert(hasText(Formato.ingresos(54_300)))
        onNodeWithTag("barra-Inicio").performClick()
        onNodeWithTag(MarcasDeInicio.SALDO).assertTextEquals(Formato.pesos(3_254_300 - 2_145_300))
    }

    @Test
    fun borrarSinConfirmacionYConDeshacer(): Unit = runComposeUiTest {
        // Dado que tengo un movimiento registrado por error
        val (repositorio, _) = abrir()
        alHistorial()
        onNodeWithText(Formato.gastos(2_163_800)).assertIsDisplayed()

        // Cuando lo borro: un toque en Borrar, sin diálogo que confirme
        borrar(transporte)

        // Entonces desaparece del historial, el saldo se recalcula y veo un aviso con Deshacer
        assertEquals(0, cuantos(MarcasDeMovimiento.HOJA), "La hoja se cerró y no apareció otra")
        assertEquals(0, cuantos(MarcasDePiezas.fila(transporte)))
        assertNull(repositorio.deId("t1"))
        onNodeWithText(Formato.gastos(2_145_300)).assertIsDisplayed()
        onNodeWithText("Movimiento borrado: gasto de ${Formato.pesos(18_500)} en Transporte.").assertIsDisplayed()
        onNodeWithContentDescription(TextosDeMovimiento.DESHACER_BORRADO).assertIsDisplayed()
    }

    @Test
    fun deshacerUnBorrado(): Unit = runComposeUiTest {
        // Dado que acabo de borrar un movimiento
        val (repositorio, _) = abrir()
        alHistorial()
        borrar(transporte)
        assertNull(repositorio.deId("t1"))

        // Cuando toco Deshacer en el aviso
        onNodeWithText("Deshacer").performClick()

        // Entonces el movimiento vuelve con el mismo monto, categoría, tipo y fecha
        assertEquals(transporte, repositorio.deId("t1"))
        onNodeWithTag(MarcasDePiezas.fila(transporte)).performScrollTo()
            .assert(hasText("Transporte")).assert(hasText(Formato.gastos(18_500))).assert(hasText("Gasto · 10:22"))
        onNodeWithText(Formato.gastos(2_163_800)).assertIsDisplayed()
        assertEquals(0, cuantos(MarcasDePiezas.CONFIRMACION))
    }

    @Test
    fun laEdicionRespetaLasReglasDelDinero(): Unit = runComposeUiTest {
        // Dado que estoy editando un movimiento
        val (repositorio, _) = abrir()
        alHistorial()
        editar(transporte)

        // Cuando dejo el monto en cero (borrar vacía el monto cargado; un cero no es un monto)
        teclear("borrar")
        onNodeWithTag(MarcasDeRegistro.MONTO).assertTextEquals(Formato.pesos(0), includeEditableText = false)
        tocarCategoria(Categoria.TRANSPORTE)

        // Entonces no se guarda y la app explica que el monto debe ser mayor que cero
        onNodeWithTag(MarcasDeRegistro.AVISO).assertIsDisplayed()
        onNodeWithText(AVISO_MONTO).assertIsDisplayed()
        onNodeWithText("Editar gasto").assertIsDisplayed()
        assertEquals(transporte, repositorio.deId("t1"))
        teclear("0", "000")
        tocarCategoria(Categoria.MERCADO)
        assertEquals(transporte, repositorio.deId("t1"), "Ceros no son un monto")
        onNodeWithText(AVISO_MONTO).assertIsDisplayed()
        // Con un monto válido, el aviso se va y guarda.
        teclear("9")
        assertEquals(0, onAllNodesWithText(AVISO_MONTO).fetchSemanticsNodes().size)
        tocarCategoria(Categoria.TRANSPORTE)
        assertEquals(transporte.copy(monto = Dinero(9)), repositorio.deId("t1"))
    }

    // ---------- La misma hoja desde Inicio, y cerrar sin cambiar nada ----------

    @Test
    fun desdeInicioLaFilaAbreLaMismaHojaYLaConfirmacionQuedaEnInicio(): Unit = runComposeUiTest {
        val (repositorio, _) = abrir()
        borrar(transporte)
        onNodeWithTag(MarcasDeInicio.SALDO).assertTextEquals(Formato.pesos(1_054_700))
        onNodeWithText("Movimiento borrado: gasto de ${Formato.pesos(18_500)} en Transporte.").assertIsDisplayed()
        onNodeWithText("Deshacer").performClick()
        onNodeWithTag(MarcasDeInicio.SALDO).assertTextEquals(Formato.pesos(1_036_200))

        editar(transporte)
        teclear("2", "000", "0")
        tocarCategoria(Categoria.TRANSPORTE)
        onNodeWithTag(MarcasDeInicio.SALDO).assertTextEquals(Formato.pesos(1_034_700))
        onNodeWithText("Cambios guardados: gasto de ${Formato.pesos(20_000)} en Transporte.").assertIsDisplayed()
        onNodeWithContentDescription(TextosDeMovimiento.DESHACER_CAMBIOS).performClick()
        assertEquals(transporte, repositorio.deId("t1"))
        onNodeWithTag(MarcasDeInicio.SALDO).assertTextEquals(Formato.pesos(1_036_200))
    }

    @Test
    fun cerrarLaHojaORegistroSinGuardarNoCambiaNada(): Unit = runComposeUiTest {
        val (repositorio, _) = abrir()
        alHistorial()
        abrirDetalle(transporte)
        onNodeWithContentDescription("Cerrar el detalle").performClick()
        waitForIdle()
        assertEquals(0, cuantos(MarcasDeMovimiento.HOJA))

        editar(transporte)
        teclear("9")
        onNodeWithContentDescription("Cerrar sin guardar").performClick()
        waitForIdle()
        assertEquals(transporte, repositorio.deId("t1"))
        assertEquals(0, cuantos(MarcasDePiezas.CONFIRMACION))
        onNodeWithTag(MarcasDePiezas.fila(transporte)).performScrollTo().assert(hasText(Formato.gastos(18_500)))
        // Registrar después de cancelar una edición abre un registro nuevo, no la edición de antes.
        onNodeWithText("Registrar").performClick()
        onNodeWithText("Nuevo gasto").assertIsDisplayed()
        onNodeWithTag(MarcasDeRegistro.MONTO).assertTextEquals(Formato.pesos(0), includeEditableText = false)
    }

    // ---------- El aviso del tope al editar y al borrar (D-53) ----------

    @Test
    fun subirUnGastoQueCruzaElTopeAvisaYBorrarUnoReiniciaElAviso(): Unit = runComposeUiTest {
        fun ocio(id: String, pesos: Long, dia: Int) = Movimiento(id, TipoDeMovimiento.GASTO, Dinero(pesos), Categoria.OCIO, Datos.bogota(10, dia, 12, 0))
        val grande = ocio("o1", 120_000, 4)
        val pequeno = ocio("o3", 5_000, 27)
        abrir(listOf(grande, ocio("o2", 70_000, 18), pequeno), topes = listOf(Tope(Categoria.OCIO, Dinero(200_000))))
        alHistorial()

        // Eran 46.000, no 5.000: con la corrección Ocio pasa su tope y la confirmación lo dice.
        editar(pequeno)
        teclear("4", "6", "000")
        tocarCategoria(Categoria.OCIO)
        onNodeWithText("Cambios guardados: gasto de ${Formato.pesos(46_000)} en Ocio.").assertIsDisplayed()
        onNodeWithText("Ocio: llevas ${Formato.pesos(236_000)} de ${Formato.pesos(200_000)}").assertIsDisplayed()

        // Borrar el de 120.000 deja Ocio en 116.000: dentro del tope, sin aviso al borrar.
        borrar(grande)
        onNodeWithText("Movimiento borrado: gasto de ${Formato.pesos(120_000)} en Ocio.").assertIsDisplayed()
        assertEquals(0, onAllNodesWithTag(MarcasDePiezas.AVISO_DE_TOPE, useUnmergedTree = true).fetchSemanticsNodes().size)

        // Y como volvió a quedar dentro, el gasto que lo pasa de nuevo avisa otra vez.
        onNodeWithText("Registrar").performClick()
        onNodeWithTag(MarcasDeRegistro.MONTO).assertTextEquals(Formato.pesos(0), includeEditableText = false)
        teclear("9", "0", "000")
        tocarCategoria(Categoria.OCIO)
        onNodeWithText("Ocio: llevas ${Formato.pesos(206_000)} de ${Formato.pesos(200_000)}").assertIsDisplayed()
    }

    // ---------- Accesibilidad ----------

    /**
     * La fila es un botón de 48 dp o más que dice qué hace; en la hoja, cerrar, Editar y Borrar miden
     * 48 dp o más, y Borrar va al final, separado de Editar por 24 dp o más (Fitts), con su propio contorno
     * y una descripción que dice qué borra.
     */
    @Test
    fun laFilaYLaHojaTienenObjetivosDe48dpYBorrarVaSeparado(): Unit = runComposeUiTest {
        abrir()
        alHistorial()
        val fila = onNodeWithTag(MarcasDePiezas.fila(transporte)).performScrollTo()
        fila.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
        assertEquals(TextosDeMovimiento.VER_DETALLE, fila.fetchSemanticsNode().config[SemanticsActions.OnClick].label)
        assertTrue(fila.getBoundsInRoot().let { it.bottom - it.top } >= 48.dp)

        abrirDetalle(transporte)
        onNodeWithText(TextosDeMovimiento.TITULO_DE_LA_HOJA).assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        val cerrar = onNodeWithContentDescription("Cerrar el detalle").getBoundsInRoot()
        assertTrue(cerrar.right - cerrar.left >= 48.dp && cerrar.bottom - cerrar.top >= 48.dp, "Cerrar: $cerrar")
        val editar = onNodeWithTag(MarcasDeMovimiento.EDITAR).performScrollTo().getBoundsInRoot()
        val borrar = onNodeWithTag(MarcasDeMovimiento.BORRAR).performScrollTo().getBoundsInRoot()
        assertTrue(editar.bottom - editar.top >= 48.dp, "Editar: $editar")
        assertTrue(borrar.bottom - borrar.top >= 48.dp, "Borrar: $borrar")
        assertTrue(borrar.top - editar.bottom >= 24.dp, "Entre Editar y Borrar hay ${borrar.top - editar.bottom}")
        onNodeWithTag(MarcasDeMovimiento.BORRAR)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assertContentDescriptionEquals("Borrar el gasto de 18.500 pesos en Transporte")
        onNodeWithTag(MarcasDeMovimiento.EDITAR).assertContentDescriptionEquals("Editar el gasto de 18.500 pesos en Transporte")
        onNodeWithTag(MarcasDeMovimiento.MONTO).assertContentDescriptionEquals("Gasto de 18.500 pesos")
    }

    /**
     * Con la letra al 130 % en un teléfono de 360 dp, ningún texto de la hoja ni de Registro en modo
     * edición se recorta y Borrar se alcanza desplazando la hoja. La ventana de la prueba mide 360 x 800
     * (densidad 1): la hoja es una ventana emergente del ancho de la ventana, no de la caja.
     */
    @Test
    fun conLetraAl130LaHojaYRegistroEnEdicionNoRecortan(): Unit = runDesktopComposeUiTest(360, 800) {
        abrir(escala = 1.3f, ancho = 360.dp, alto = 800.dp)
        alHistorial()
        abrirDetalle(transporte)
        val hoja = onNodeWithTag(MarcasDeMovimiento.HOJA).getBoundsInRoot()
        assertTrue(hoja.right - hoja.left <= 360.dp, "La hoja mide ${hoja.right - hoja.left}")
        val enLaHoja = textosSinRecorte(hasAnyAncestor(hasTestTag(MarcasDeMovimiento.HOJA)))
        assertTrue(enLaHoja.containsAll(listOf("Movimiento", "Transporte", TextosDeMovimiento.EXPLICACION, "Editar", "Borrar")), "$enLaHoja")
        onNodeWithTag(MarcasDeMovimiento.BORRAR).performScrollTo().assertIsDisplayed()

        onNodeWithTag(MarcasDeMovimiento.EDITAR).performScrollTo().performClick()
        waitForIdle()
        val enRegistro = textosSinRecorte(SemanticsMatcher("cualquiera") { true })
        assertTrue(enRegistro.containsAll(listOf("Editar gasto", TextosDeMovimiento.ACTUAL, TextosDeMovimiento.AYUDA_EDICION)), "$enRegistro")
    }

    /**
     * Los textos que cumplen [donde], comprobando que ninguno se recorta: o cabe en una línea dentro del
     * ancho de su nodo, o bajó a más líneas; no se corta por abajo ni termina en puntos suspensivos.
     * (`hasVisualOverflow` del resultado semántico no sirve aquí: compara con el ancho máximo que se le
     * ofreció al texto, no con el que ocupa, y marca como recortado un texto corto que no lo está.)
     */
    private fun ComposeUiTest.textosSinRecorte(donde: SemanticsMatcher): List<String> {
        val nodos = onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult) and donde, useUnmergedTree = true)
            .fetchSemanticsNodes()
        assertTrue(nodos.isNotEmpty())
        return nodos.flatMap { nodo ->
            val resultados = mutableListOf<TextLayoutResult>()
            nodo.config[SemanticsActions.GetTextLayoutResult].action?.invoke(resultados)
            val texto = nodo.config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString { it.text }
            val r = resultados.single()
            val cabeEnUnaLinea = r.multiParagraph.intrinsics.maxIntrinsicWidth <= nodo.size.width + 1f
            assertTrue(cabeEnUnaLinea || r.lineCount > 1, "\"$texto\" no cabe en ${nodo.size.width} px y no bajó de línea")
            assertFalse(r.didOverflowHeight, "\"$texto\" se corta por abajo")
            assertTrue((0 until r.lineCount).none { r.isLineEllipsized(it) }, "\"$texto\" termina en puntos suspensivos")
            nodo.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }
        }
    }
}
