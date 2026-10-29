package com.owito.bolsillo.ui.tema

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Los colores de la dirección final (`docs/diseno/tokens/final.json`), uno por token. Los nombres
 * son los del diseño; los roles (ingreso, gasto, sello, foco) se derivan abajo. Una prueba compara
 * estos valores con el JSON para que no se desvíen.
 */
@Immutable
data class ColoresDeBolsillo(
    /** Fondo. */
    val pliego: Color,
    /** Textura: las columnas de la retícula; peor caso del fondo de todo texto. */
    val reticula: Color,
    /** Contenedor: tecla presionada, pista de la barra de tope. */
    val celda: Color,
    /** Texto, filetes, bordes, opción elegida y foco. */
    val imprenta: Color,
    /** Letra menuda: etiquetas, texto secundario y sello. */
    val menuda: Color,
    /** Acción principal: superficie fija, igual en los dos temas. */
    val senal: Color,
    /** Texto e icono sobre la señal: tinta fija. */
    val sobreSenal: Color,
    /** Ingreso. */
    val verdeAlza: Color,
    /** Alerta de tope. */
    val minio: Color,
    /** Error de validación. */
    val fallo: Color,
) {
    val ingreso: Color get() = verdeAlza
    val gasto: Color get() = imprenta
    val alertaTope: Color get() = minio
    val foco: Color get() = imprenta
    val sello: Color get() = menuda

    /** El esquema de Material 3 según la nota del diseño (`notaMaterial3` en final.json). */
    fun aEsquemaMaterial(oscuro: Boolean): ColorScheme {
        val base = if (oscuro) darkColorScheme() else lightColorScheme()
        return base.copy(
            primary = senal,
            onPrimary = sobreSenal,
            background = pliego,
            onBackground = imprenta,
            surface = pliego,
            onSurface = imprenta,
            onSurfaceVariant = menuda,
            surfaceContainer = celda,
            inverseSurface = imprenta,
            inverseOnSurface = pliego,
            outline = imprenta,
            outlineVariant = reticula,
            error = fallo,
            onError = pliego,
        )
    }
}

val ColoresClaro = ColoresDeBolsillo(
    pliego = Color(0xFFF3F3EF),
    reticula = Color(0xFFDFDFD8),
    celda = Color(0xFFE6E6E0),
    imprenta = Color(0xFF111111),
    menuda = Color(0xFF4B4B47),
    senal = Color(0xFFFFD21F),
    sobreSenal = Color(0xFF111111),
    verdeAlza = Color(0xFF006643),
    minio = Color(0xFFA03C0D),
    fallo = Color(0xFFA61B1B),
)

val ColoresOscuro = ColoresDeBolsillo(
    pliego = Color(0xFF101010),
    reticula = Color(0xFF232321),
    celda = Color(0xFF1D1D1B),
    imprenta = Color(0xFFF1F1EC),
    menuda = Color(0xFFB3B3AC),
    senal = Color(0xFFFFD21F),
    sobreSenal = Color(0xFF111111),
    verdeAlza = Color(0xFF4FD39A),
    minio = Color(0xFFFF8A4C),
    fallo = Color(0xFFFF8F86),
)
