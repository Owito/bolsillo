package com.owito.bolsillo.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.owito.bolsillo.dominio.Aplicacion

/** Raíz de la interfaz compartida por Android, iOS y escritorio. */
@Composable
fun AppBolsillo() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Box(contentAlignment = Alignment.Center) {
                Text(Aplicacion.NOMBRE)
            }
        }
    }
}
