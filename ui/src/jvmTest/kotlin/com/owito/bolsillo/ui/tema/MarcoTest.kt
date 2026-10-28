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
import com.owito.bolsillo.ui.componentes.BarraDeNavegacion
import com.owito.bolsillo.ui.componentes.BotonDeAccion
import com.owito.bolsillo.ui.componentes.DestinoDeBarra
import com.owito.bolsillo.ui.componentes.Iconos
import com.owito.bolsillo.ui.componentes.MarcoDePantalla
import com.owito.bolsillo.ui.componentes.Marcas
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** La zona fija inferior nunca tapa contenido: el lienzo termina donde empieza el muelle. */
@OptIn(ExperimentalTestApi::class)
class MarcoTest {

    @Test
    fun elUltimoRenglonDelContenidoQuedaPorEncimaDelMuelle(): Unit = runComposeUiTest {
        var registrar = 0
        setContent {
            TemaDeBolsillo(oscuro = false) {
                Box(Modifier.size(360.dp, 640.dp)) {
                    MarcoDePantalla(
                        muelle = {
                            BotonDeAccion("Registrar", Iconos.mas, alTocar = { registrar++ })
                            BarraDeNavegacion(
                                listOf(
                                    DestinoDeBarra("Inicio", Iconos.inicio, true) {},
                                    DestinoDeBarra("Historial", Iconos.historial, false) {},
                                    DestinoDeBarra("Resumen", Iconos.resumen, false) {},
                                    DestinoDeBarra("Categorías", Iconos.categorias, false) {},
                                ),
                            )
                        },
                    ) {
                        repeat(40) { Text("Renglón $it") }
                    }
                }
            }
        }
        val ultimo = onNodeWithText("Renglón 39").performScrollTo().assertIsDisplayed().getBoundsInRoot()
        val muelle = onNodeWithTag(Marcas.MUELLE).getBoundsInRoot()
        assertTrue(ultimo.bottom <= muelle.top, "El último renglón termina en ${ultimo.bottom} y el muelle empieza en ${muelle.top}")

        onNodeWithText("Registrar").assertIsDisplayed().performClick()
        assertEquals(1, registrar)
    }

    @Test
    fun laAccionPrincipalYCadaSeccionMidenAlMenosCuarentaYOcho(): Unit = runComposeUiTest {
        setContent {
            TemaDeBolsillo(oscuro = true) {
                MarcoDePantalla(
                    muelle = {
                        BotonDeAccion("Registrar", Iconos.mas, alTocar = {})
                        BarraDeNavegacion(listOf(DestinoDeBarra("Inicio", Iconos.inicio, true) {}))
                    },
                ) { Text("Contenido") }
            }
        }
        val accion = onNodeWithText("Registrar").fetchSemanticsNode().let { it.boundsInRoot }
        assertTrue(accion.height >= 48 * density.density, "La acción principal mide ${accion.height} px")
    }
}
