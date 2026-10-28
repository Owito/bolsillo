package com.owito.bolsillo.escritorio

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.owito.bolsillo.dominio.Aplicacion
import com.owito.bolsillo.ui.AppBolsillo

// Ventana del tamaño de un teléfono (412 x 915 dp): el escritorio es solo para desarrollar rápido.
fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = Aplicacion.NOMBRE,
        state = rememberWindowState(width = 412.dp, height = 915.dp),
    ) {
        AppBolsillo()
    }
}
