package com.owito.bolsillo.ui.pantallas

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.owito.bolsillo.dominio.GeneradorDeIds
import com.owito.bolsillo.dominio.Perfil
import com.owito.bolsillo.dominio.Reloj
import com.owito.bolsillo.dominio.RepositorioDeMovimientosEnMemoria
import com.owito.bolsillo.dominio.RepositorioDePerfilEnMemoria
import com.owito.bolsillo.dominio.RepositorioDeTopesEnMemoria
import com.owito.bolsillo.ui.AppBolsillo
import com.owito.bolsillo.ui.DependenciasDeBolsillo
import com.owito.bolsillo.ui.TextosDePerfil
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * HU-011 (RF-USU-01, D-62): la primera vez que se abre Bolsillo en un teléfono, la app pide un nombre o
 * alias antes de Inicio y lo guarda solo en el teléfono. Un caso por regla.
 */
@OptIn(ExperimentalTestApi::class)
class BienvenidaTest {

    /** Una instalación nueva: sin movimientos, sin topes y, si no se dice otra cosa, sin perfil. */
    private fun nueva(perfil: Perfil? = null): Pair<DependenciasDeBolsillo, RepositorioDePerfilEnMemoria> {
        val dePerfil = RepositorioDePerfilEnMemoria(perfil)
        var n = 0
        val dependencias = DependenciasDeBolsillo(
            RepositorioDeMovimientosEnMemoria(), RepositorioDeTopesEnMemoria(), dePerfil,
            Reloj { Datos.AHORA }, GeneradorDeIds { "nuevo-${++n}" },
        )
        return dependencias to dePerfil
    }

    @Test
    fun unaInstalacionNuevaAbreEnLaBienvenidaYNoEnInicio(): Unit = runComposeUiTest {
        val (dependencias) = nueva()
        setContent { Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, oscuro = false) } }

        onNodeWithText(TextosDePerfil.TITULO).assertIsDisplayed()
        onNodeWithText(TextosDePerfil.EXPLICACION).assertIsDisplayed()
        onNodeWithTag(MarcasDeBienvenida.CAMPO).assertIsDisplayed()
        onNodeWithText(TextosDePerfil.EMPEZAR).assertIsDisplayed()
        // Nada de Inicio todavía: ni el saldo ni Registrar.
        onNodeWithTag(MarcasDeInicio.SALDO).assertDoesNotExist()
        onNodeWithText("Registrar").assertDoesNotExist()
    }

    @Test
    fun sinNombreEmpezarNoRegistraYLoDice(): Unit = runComposeUiTest {
        val (dependencias, dePerfil) = nueva()
        setContent { Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, oscuro = false) } }

        onNodeWithTag(MarcasDeBienvenida.CAMPO).performTextReplacement("   ")
        onNodeWithText(TextosDePerfil.EMPEZAR).performClick()

        onNodeWithTag(MarcasDeBienvenida.AVISO).assertIsDisplayed()
        onNodeWithText(TextosDePerfil.FALTA_NOMBRE).assertIsDisplayed()
        onNodeWithText(TextosDePerfil.TITULO).assertIsDisplayed()
        assertNull(dePerfil.leer(), "Un nombre en blanco no se guarda")

        // Al volver a escribir, el aviso se va.
        onNodeWithTag(MarcasDeBienvenida.CAMPO).performTextReplacement("W")
        onNodeWithTag(MarcasDeBienvenida.AVISO).assertDoesNotExist()
    }

    @Test
    fun conNombreEmpezarGuardaElPerfilYLlevaAInicioQueSaluda(): Unit = runComposeUiTest {
        val (dependencias, dePerfil) = nueva()
        setContent { Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, oscuro = false) } }

        onNodeWithTag(MarcasDeBienvenida.CAMPO).performTextReplacement("  Camily ")
        onNodeWithText(TextosDePerfil.EMPEZAR).performClick()

        assertEquals(Perfil("Camily"), dePerfil.leer())
        onNodeWithTag(MarcasDeInicio.SALUDO).assertIsDisplayed()
        onNodeWithText("Hola, Camily").assertIsDisplayed()
        // Primer uso: después de la bienvenida va Inicio sin movimientos (RF-CON-02).
        onNodeWithText("Todavía no hay movimientos").assertIsDisplayed()
        onNodeWithText(TextosDePerfil.TITULO).assertDoesNotExist()
    }

    @Test
    fun laTeclaDeListoDelTecladoTambienEmpieza(): Unit = runComposeUiTest {
        val (dependencias, dePerfil) = nueva()
        setContent { Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, oscuro = false) } }

        onNodeWithTag(MarcasDeBienvenida.CAMPO).performTextReplacement("Arneth")
        onNodeWithTag(MarcasDeBienvenida.CAMPO).performImeAction()

        assertEquals(Perfil("Arneth"), dePerfil.leer())
        onNodeWithText("Hola, Arneth").assertIsDisplayed()
    }

    @Test
    fun conPerfilLaAppAbreDirectoEnInicio(): Unit = runComposeUiTest {
        val (dependencias) = nueva(Perfil("Wilmer"))
        setContent { Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, oscuro = false) } }

        onNodeWithText("Hola, Wilmer").assertIsDisplayed()
        onNodeWithTag(MarcasDeInicio.SALDO).assertIsDisplayed()
        onNodeWithText(TextosDePerfil.TITULO).assertDoesNotExist()
    }

    @Test
    fun elCampoNoDejaPasarDelMaximoYCuentaLosCaracteres(): Unit = runComposeUiTest {
        val (dependencias, dePerfil) = nueva()
        setContent { Box(Modifier.size(412.dp, 915.dp)) { AppBolsillo(dependencias, oscuro = false) } }

        onNodeWithText(TextosDePerfil.contador(0)).assertIsDisplayed()
        val treinta = "b".repeat(Perfil.NOMBRE_MAXIMO)
        onNodeWithTag(MarcasDeBienvenida.CAMPO).performTextReplacement(treinta)
        onNodeWithText(TextosDePerfil.contador(Perfil.NOMBRE_MAXIMO)).assertIsDisplayed()
        // Un carácter más no entra: el campo se queda con los treinta.
        onNodeWithTag(MarcasDeBienvenida.CAMPO).performTextReplacement(treinta + "c")
        onNodeWithText(TextosDePerfil.contador(Perfil.NOMBRE_MAXIMO)).assertIsDisplayed()
        onNodeWithText(TextosDePerfil.EMPEZAR).performClick()
        assertEquals(Perfil(treinta), dePerfil.leer())
    }

    @Test
    fun empezarYElCampoMidenAlMenosCuarentaYOchoAunEnUnTelefonoAngosto(): Unit = runComposeUiTest {
        val (dependencias) = nueva()
        // 360 x 640 dp, el teléfono más chico de las pruebas de I-09: Empezar sigue a la vista.
        setContent { Box(Modifier.size(360.dp, 640.dp)) { AppBolsillo(dependencias, oscuro = true) } }

        val empezar = onNodeWithTag(MarcasDeBienvenida.EMPEZAR).assertIsDisplayed().getBoundsInRoot()
        val campo = onNodeWithTag(MarcasDeBienvenida.CAMPO).assertIsDisplayed().getBoundsInRoot()
        assertTrue(empezar.bottom - empezar.top >= 48.dp, "Empezar: $empezar")
        assertTrue(campo.bottom - campo.top >= 48.dp, "Campo: $campo")
        assertTrue(campo.bottom <= empezar.top, "El campo no queda debajo de Empezar")
    }
}
