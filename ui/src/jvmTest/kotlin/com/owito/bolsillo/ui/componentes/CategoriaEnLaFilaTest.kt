package com.owito.bolsillo.ui.componentes

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.owito.bolsillo.dominio.Categoria
import com.owito.bolsillo.dominio.Dinero
import com.owito.bolsillo.dominio.Movimiento
import com.owito.bolsillo.dominio.TipoDeMovimiento
import com.owito.bolsillo.ui.pantallas.Datos
import com.owito.bolsillo.ui.tema.ColoresClaro
import com.owito.bolsillo.ui.tema.ColoresDeBolsillo
import com.owito.bolsillo.ui.tema.ColoresOscuro
import com.owito.bolsillo.ui.tema.TemaDeBolsillo
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * I-09: cada categoría se muestra con icono, nombre y color, nunca solo con color. Se dibuja una
 * fila de movimiento por categoría y, en cada una, se comprueba que esté el nombre, que el círculo
 * del icono tenga el tinte de esa categoría y que el icono esté pintado en su color.
 */
@OptIn(ExperimentalTestApi::class)
class CategoriaEnLaFilaTest {

    private val movimientos = Categoria.entries.mapIndexed { i, categoria ->
        Movimiento("m$i", TipoDeMovimiento.GASTO, Dinero(1_000L * (i + 1)), categoria, Datos.bogota(10, 28, 9, i))
    }

    private fun distancia(a: Color, b: Color): Float {
        val r = a.red - b.red
        val g = a.green - b.green
        val bl = a.blue - b.blue
        return sqrt(r * r + g * g + bl * bl)
    }

    private fun ComposeUiTest.revisar(colores: ColoresDeBolsillo) {
        setContent {
            // A densidad 2 el trazo del icono mide casi 4 px: hay píxeles con el color exacto. Dos
            // columnas de tres filas para que las seis quepan en la ventana de la prueba.
            CompositionLocalProvider(LocalDensity provides Density(2f)) {
                TemaDeBolsillo(oscuro = colores.oscuro) {
                    Row {
                        movimientos.chunked(3).forEach { columna ->
                            Column(Modifier.width(240.dp)) { columna.forEach { FilaDeMovimiento(it) } }
                        }
                    }
                }
            }
        }
        movimientos.forEach { movimiento ->
            val categoria = movimiento.categoria
            val esperado = colores.de(categoria)
            // El nombre va en la fila.
            onNodeWithTag(MarcasDePiezas.fila(movimiento)).assertIsDisplayed().assert(hasText(categoria.nombre, substring = false))
            // El icono va en su círculo de tinte, y el icono en el color de la categoría.
            val pixeles = onNodeWithTag(MarcasDePiezas.chip(categoria), useUnmergedTree = true).captureToImage().toPixelMap()
            val tinte = pixeles[pixeles.width / 2, pixeles.height / 10]
            assertTrue(distancia(tinte, esperado.fondo) < 0.02f, "${categoria.nombre}: el círculo es $tinte y debía ser ${esperado.fondo}")
            var masCerca = Float.MAX_VALUE
            for (x in 0 until pixeles.width) for (y in 0 until pixeles.height) {
                masCerca = minOf(masCerca, distancia(pixeles[x, y], esperado.color))
            }
            assertTrue(masCerca < 0.02f, "${categoria.nombre}: ningún píxel del icono tiene el color de la categoría (más cerca: $masCerca)")
        }
    }

    @Test
    fun cadaCategoriaLlevaIconoNombreYColorEnClaro(): Unit = runComposeUiTest { revisar(ColoresClaro) }

    @Test
    fun cadaCategoriaLlevaIconoNombreYColorEnOscuro(): Unit = runComposeUiTest { revisar(ColoresOscuro) }
}
