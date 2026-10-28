package com.owito.bolsillo.ui.pantallas

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.owito.bolsillo.dominio.Categoria
import com.owito.bolsillo.dominio.Dinero
import com.owito.bolsillo.dominio.Movimiento
import com.owito.bolsillo.dominio.TipoDeMovimiento
import com.owito.bolsillo.ui.AppBolsillo
import com.owito.bolsillo.ui.Formato
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * I-05: desde Inicio, un gasto queda guardado con a lo sumo tres interacciones (HU-001: abrir el
 * registro, escribir el monto, elegir la categoría) y el balance del mes cambia.
 *
 * Escribir el monto cuenta como una interacción: es un solo acto de escribir, sea con el teclado
 * propio, con el físico o con el lector de pantalla. Aquí se escribe de una vez por la acción de
 * semántica SetText, la misma que usan los servicios de accesibilidad.
 */
@OptIn(ExperimentalTestApi::class)
class RegistroEnTresPasosTest {

    @Test
    fun unGastoSeRegistraEnTresInteraccionesYElBalanceCambia(): Unit = runComposeUiTest {
        val (dependencias, repositorio) = Datos.dependencias()
        // Tamaño de un teléfono (Pixel 6: 412 x 915 dp): todo lo que se toca está a la vista sin desplazar.
        setContent { Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, oscuro = false) } }

        onNodeWithTag(MarcasDeInicio.SALDO).assertTextEquals(Formato.pesos(1_054_700))
        onNodeWithText(Formato.gastos(2_145_300)).assertIsDisplayed()

        var interacciones = 0
        fun interaccion(accion: () -> Unit) {
            accion()
            interacciones++
        }

        interaccion { onNodeWithText("Registrar").assertIsDisplayed().performClick() }
        interaccion { onNodeWithTag(MarcasDeRegistro.MONTO).assertIsDisplayed().performTextReplacement("18500") }
        interaccion { onNodeWithText("Transporte").assertIsDisplayed().performClick() }

        assertEquals(3, interacciones)
        // De vuelta en Inicio: el gasto suma a los gastos del mes y baja el saldo (HU-001 y HU-003).
        onNodeWithText(Formato.gastos(2_163_800)).assertIsDisplayed()
        onNodeWithTag(MarcasDeInicio.SALDO).assertTextEquals(Formato.pesos(1_036_200))
        onNodeWithText("Deshacer").assertIsDisplayed()
        assertEquals(
            Movimiento("nuevo-1", TipoDeMovimiento.GASTO, Dinero(18_500), Categoria.TRANSPORTE, Datos.AHORA),
            repositorio.masReciente(),
        )
    }

    @Test
    fun conElTecladoPropioTambienBastaElegirLaCategoriaParaGuardar(): Unit = runComposeUiTest {
        val (dependencias, repositorio) = Datos.dependencias()
        setContent { Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, oscuro = false) } }

        onNodeWithText("Registrar").performClick()
        listOf("1", "8", "5", "0", "0").forEach { onNodeWithTag("tecla-$it").performClick() }
        onNodeWithTag(MarcasDeRegistro.MONTO).assertTextEquals(Formato.pesos(18_500), includeEditableText = false)
        onNodeWithText("Ingreso").performClick()
        onNodeWithText("Otros").performClick()

        onNodeWithTag(MarcasDeInicio.SALDO).assertTextEquals(Formato.pesos(1_054_700 + 18_500))
        assertEquals(TipoDeMovimiento.INGRESO, repositorio.masReciente()?.tipo)
    }
}
