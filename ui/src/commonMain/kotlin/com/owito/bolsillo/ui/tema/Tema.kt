package com.owito.bolsillo.ui.tema

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Medidas de cuenta-clara.json: los pasos de espaciado (base de 4 dp), los nombrados y la forma.
 * Entre objetivos táctiles hay al menos 8 dp y ninguno mide menos de 48 dp.
 */
object Medidas {
    val e1 = 4.dp
    val e2 = 8.dp
    val e3 = 12.dp
    val e4 = 16.dp
    val e5 = 24.dp
    val e6 = 32.dp
    val margen = 16.dp
    val fila = 64.dp
    val chip = 40.dp
    val chipChico = 32.dp
    val accion = 56.dp
    val barra = 80.dp
    val tecla = 56.dp
    /** Con espacio de sobra (pantallas de 860 dp de alto o más) la tecla crece hasta 64 dp. */
    val teclaAlta = 64.dp
    val objetivoTactil = 48.dp
    val icono = 24.dp
    val iconoChico = 20.dp
    val borde = 1.dp
    val focoAnillo = 3.dp
    val focoSeparacion = 2.dp
    val radioTarjeta = 20.dp
    val radioControl = 16.dp
}

/** Las formas de `forma` en cuenta-clara.json. */
object Formas {
    val tarjeta = RoundedCornerShape(Medidas.radioTarjeta)
    val control = RoundedCornerShape(Medidas.radioControl)
    val pildora = CircleShape

    /** El aviso de tope: 12 dp, un paso de espaciado (en el mockup es `border-radius: 12px`, no un token). */
    val aviso = RoundedCornerShape(Medidas.e3)
}

/**
 * La única sombra de la app (`luz.sombras.flotante`): bajo el botón Registrar, teñida con el verde
 * de marca al 35 %. Compose no tiene desplazamiento ni dispersión negativa; se aproxima con la
 * elevación y el color.
 */
object Sombra {
    val elevacion = 6.dp
    val color = Color(0x590F4A38)
}

/**
 * Duraciones y curvas de `movimiento` (Material 3). En Android, Compose escala las duraciones con
 * la escala de animación del sistema, así que "Quitar animaciones" las deja en cero.
 */
object Movimiento {
    const val TOQUE = 100
    const val CORTE = 200
    const val ENTRADA = 300
    const val GRAFICO = 450
    val estandar = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val curvaDeEntrada = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val curvaDeSalida = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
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

/** El tema de Cuenta clara. Sigue el modo del sistema salvo que se fuerce. */
@Composable
fun TemaDeBolsillo(oscuro: Boolean = isSystemInDarkTheme(), contenido: @Composable () -> Unit) {
    val colores = if (oscuro) ColoresOscuro else ColoresClaro
    val tipografia = tipografiaDeBolsillo()
    CompositionLocalProvider(LocalColores provides colores, LocalTipografia provides tipografia) {
        MaterialTheme(colorScheme = colores.aEsquemaMaterial(), typography = tipografia.aMaterial()) {
            CompositionLocalProvider(LocalContentColor provides colores.tinta, content = contenido)
        }
    }
}
