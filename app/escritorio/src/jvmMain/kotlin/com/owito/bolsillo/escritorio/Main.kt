package com.owito.bolsillo.escritorio

import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.owito.bolsillo.datos.BaseDeBolsillo
import com.owito.bolsillo.datos.RepositorioDeMovimientosRoom
import com.owito.bolsillo.datos.RepositorioDePerfilRoom
import com.owito.bolsillo.datos.RepositorioDeTopesRoom
import com.owito.bolsillo.datos.abrirBaseDeBolsillo
import com.owito.bolsillo.dominio.Aplicacion
import com.owito.bolsillo.ui.AppBolsillo
import com.owito.bolsillo.ui.DependenciasDeBolsillo
import java.io.File

// Ventana del tamaño de un teléfono (412 x 915 dp): el escritorio es solo para desarrollar rápido.
// La base va en la carpeta del usuario, aparte de la del teléfono.
fun main() = application {
    val base = remember { abrirBaseDeBolsillo(File(System.getProperty("user.home"), ".bolsillo/${BaseDeBolsillo.ARCHIVO}")) }
    val dependencias = remember { DependenciasDeBolsillo(RepositorioDeMovimientosRoom(base), RepositorioDeTopesRoom(base), RepositorioDePerfilRoom(base)) }
    Window(
        onCloseRequest = {
            base.close()
            exitApplication()
        },
        title = Aplicacion.NOMBRE,
        state = rememberWindowState(width = 412.dp, height = 915.dp),
    ) {
        AppBolsillo(dependencias)
    }
}
