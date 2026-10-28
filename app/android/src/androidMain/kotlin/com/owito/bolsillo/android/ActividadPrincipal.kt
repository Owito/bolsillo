package com.owito.bolsillo.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.owito.bolsillo.ui.AppBolsillo

class ActividadPrincipal : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Android 15 fuerza borde a borde (targetSdk 35+): la interfaz pinta el fondo completo
        // y aplica los márgenes del sistema solo al contenido.
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { AppBolsillo() }
    }
}
