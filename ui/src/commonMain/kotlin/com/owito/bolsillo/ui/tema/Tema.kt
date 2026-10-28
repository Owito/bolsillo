package com.owito.bolsillo.ui.tema

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Medidas de final.json: espaciado, bordes y alturas mínimas. Esquinas rectas en todo (radio 0). */
object Medidas {
    val e1 = 4.dp
    val e2 = 8.dp
    val e3 = 16.dp
    val e4 = 24.dp
    val e5 = 32.dp
    val margen = 16.dp
    val medianil = 8.dp
    val fila = 56.dp
    val accion = 56.dp
    val barra = 64.dp
    val tecla = 52.dp
    val objetivoTactil = 48.dp
    val bordeEstructura = 2.dp
    val bordeReticula = 1.dp
    val bordeEnfasis = 8.dp
    val focoAnillo = 3.dp
    /** La sombra dura de la acción principal: 4 dp a la derecha y abajo, sin desenfoque. */
    val sombraBloque = 4.dp
}

private val LocalColores = staticCompositionLocalOf { ColoresClaro }
private val LocalTipografia = staticCompositionLocalOf<TipografiaDeBolsillo> {
    error("La tipografía de Bolsillo solo existe dentro de TemaDeBolsillo")
}

/** Acceso a los tokens desde cualquier pantalla: `Bolsillo.colores`, `Bolsillo.tipografia`. */
object Bolsillo {
    val colores: ColoresDeBolsillo
        @Composable @ReadOnlyComposable get() = LocalColores.current
    val tipografia: TipografiaDeBolsillo
        @Composable @ReadOnlyComposable get() = LocalTipografia.current
}

/** El tema de la dirección final. Sigue el modo del sistema salvo que se fuerce. */
@Composable
fun TemaDeBolsillo(oscuro: Boolean = isSystemInDarkTheme(), contenido: @Composable () -> Unit) {
    val colores = if (oscuro) ColoresOscuro else ColoresClaro
    val tipografia = tipografiaDeBolsillo()
    CompositionLocalProvider(LocalColores provides colores, LocalTipografia provides tipografia) {
        MaterialTheme(colorScheme = colores.aEsquemaMaterial(oscuro), typography = tipografia.aMaterial()) {
            CompositionLocalProvider(LocalContentColor provides colores.imprenta, content = contenido)
        }
    }
}

/**
 * La textura de Cartel: las cuatro columnas de la retícula dibujadas con líneas de 1 dp detrás del
 * contenido. La retícula queda quieta; lo que se desplaza pasa por encima.
 */
fun Modifier.reticula(color: Color): Modifier = drawBehind {
    val margen = Medidas.margen.toPx()
    val columna = (size.width - 2 * margen) / 4
    val grosor = Medidas.bordeReticula.toPx()
    for (i in 0..4) {
        val x = margen + i * columna
        drawLine(color, Offset(x, 0f), Offset(x, size.height), strokeWidth = grosor)
    }
}
