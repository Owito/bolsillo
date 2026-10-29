package com.owito.bolsillo.ui.pantallas

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.owito.bolsillo.ui.AppBolsillo
import com.owito.bolsillo.ui.componentes.MarcasDePiezas
import kotlin.test.Test

/**
 * D-41: al recrear la actividad (por ejemplo, al cambiar el tamaño de letra), la navegación vuelve a
 * Inicio porque vive en memoria (D-18, D-36); ninguna pantalla debe abrir desplazada por un estado
 * que se guardó en otra. La recreación se simula como la hace Android: se guarda el registro de estado
 * (`performSave`), se descarta la composición y se compone de nuevo con lo guardado.
 */
@OptIn(ExperimentalTestApi::class)
class RecrearLaActividadTest {

    @Test
    fun despuesDeRecrearNingunaPantallaAbreDesplazada(): Unit = runComposeUiTest {
        val (dependencias, _) = Datos.dependencias()
        var registro by mutableStateOf(SaveableStateRegistry(null) { true })
        var compuesta by mutableStateOf(true)
        setContent {
            if (compuesta) {
                CompositionLocalProvider(LocalSaveableStateRegistry provides registro) {
                    Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, oscuro = false) }
                }
            }
        }

        // El Resumen, desplazado hasta el gasto día a día: el título ya no se ve.
        onNodeWithTag("barra-Resumen").performClick()
        onNodeWithText("Gasto día a día").performScrollTo().assertIsDisplayed()
        onNode(hasText("Resumen") and isHeading()).assertIsNotDisplayed()

        // Se recrea la actividad.
        val guardado = registro.performSave()
        compuesta = false
        waitForIdle()
        registro = SaveableStateRegistry(guardado) { true }
        compuesta = true
        waitForIdle()

        // Vuelve a Inicio, arriba, y el Resumen también abre arriba.
        onNodeWithTag(MarcasDePiezas.TARJETA_DEL_MES).assertIsDisplayed()
        onNodeWithTag("barra-Resumen").performClick()
        onNode(hasText("Resumen") and isHeading()).assertIsDisplayed()
        onNodeWithText("Te quedan").assertIsDisplayed()
    }
}
