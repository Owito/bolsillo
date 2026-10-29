package com.owito.bolsillo.ui.tema

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.owito.bolsillo.ui.componentes.AccionDelMuelle
import com.owito.bolsillo.ui.componentes.BarraDeNavegacion
import com.owito.bolsillo.ui.componentes.BotonRegistrar
import com.owito.bolsillo.ui.componentes.DestinoDeBarra
import com.owito.bolsillo.ui.componentes.Iconos
import com.owito.bolsillo.ui.componentes.MarcoDePantalla
import com.owito.bolsillo.ui.componentes.Marcas
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * La zona fija inferior nunca tapa contenido: el lienzo termina donde empieza el muelle, que lleva
 * Registrar anclado sobre la barra (la forma del botón flotante, sin flotar sobre la lista).
 */
@OptIn(ExperimentalTestApi::class)
class MarcoTest {

    private val destinos = listOf(
        DestinoDeBarra("Inicio", Iconos.inicio, true) {},
        DestinoDeBarra("Historial", Iconos.historial, false) {},
        DestinoDeBarra("Resumen", Iconos.resumen, false) {},
        DestinoDeBarra("Categorías", Iconos.categorias, false) {},
    )

    @Test
    fun elUltimoRenglonDelContenidoQuedaPorEncimaDelMuelle(): Unit = runComposeUiTest {
        var registrar = 0
        setContent {
            TemaDeBolsillo(oscuro = false) {
                Box(Modifier.size(360.dp, 640.dp)) {
                    MarcoDePantalla(
                        muelle = {
                            AccionDelMuelle { BotonRegistrar(alTocar = { registrar++ }) }
                            BarraDeNavegacion(destinos)
                        },
                    ) {
                        repeat(40) { Text("Renglón $it") }
                    }
                }
            }
        }
        val ultimo = onNodeWithText("Renglón 39").performScrollTo().assertIsDisplayed().getBoundsInRoot()
        val muelle = onNodeWithTag(Marcas.MUELLE).getBoundsInRoot()
        val registrarCaja = onNodeWithTag(Marcas.REGISTRAR).getBoundsInRoot()
        assertTrue(ultimo.bottom <= muelle.top, "El último renglón termina en ${ultimo.bottom} y el muelle empieza en ${muelle.top}")
        assertTrue(ultimo.bottom <= registrarCaja.top, "Registrar tapa el último renglón")

        onNodeWithText("Registrar").assertIsDisplayed().performClick()
        assertEquals(1, registrar)
    }

    @Test
    fun registrarYCadaDestinoMidenAlMenosCuarentaYOcho(): Unit = runComposeUiTest {
        setContent {
            TemaDeBolsillo(oscuro = true) {
                Box(Modifier.size(360.dp, 640.dp)) {
                    MarcoDePantalla(
                        muelle = {
                            AccionDelMuelle { BotonRegistrar(alTocar = {}) }
                            BarraDeNavegacion(destinos)
                        },
                    ) { Text("Contenido") }
                }
            }
        }
        // getBoundsInRoot da dp.
        val accion = onNodeWithTag(Marcas.REGISTRAR).getBoundsInRoot()
        assertTrue(accion.height.value >= 56f, "Registrar mide ${accion.height} de alto; el token pide 56 dp")
        destinos.forEach { destino ->
            val caja = onNodeWithTag("barra-${destino.etiqueta}").assertIsDisplayed().getBoundsInRoot()
            assertTrue(caja.height.value >= 48 && caja.width.value >= 48, "${destino.etiqueta} mide ${caja.width} x ${caja.height}")
        }
    }
}
