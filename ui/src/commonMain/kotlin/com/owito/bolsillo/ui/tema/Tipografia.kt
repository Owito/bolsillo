package com.owito.bolsillo.ui.tema

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.owito.bolsillo.ui.recursos.Manrope_Bold
import com.owito.bolsillo.ui.recursos.Manrope_ExtraBold
import com.owito.bolsillo.ui.recursos.Manrope_Medium
import com.owito.bolsillo.ui.recursos.Manrope_SemiBold
import com.owito.bolsillo.ui.recursos.Res
import org.jetbrains.compose.resources.Font

/**
 * Los roles tipográficos de cuenta-clara.json: Manrope en toda la app, una sola familia; la
 * jerarquía la hacen el peso y el tamaño. Las cifras llevan `tnum` (tabulares) donde el token lo
 * pide, para que los montos se alineen por la unidad.
 *
 * Compose en Android no lee `.woff2`, así que van los `.ttf` estáticos de Manrope 4.501 de
 * google/fonts en los cuatro pesos que usan los roles (500, 600, 700 y 800), con su licencia SIL
 * OFL 1.1 en `composeResources/files/licencias`.
 */
@Immutable
class TipografiaDeBolsillo(
    val saldo: TextStyle,
    val cifraGrande: TextStyle,
    val titular: TextStyle,
    val seccion: TextStyle,
    val conclusion: TextStyle,
    val cifraMedia: TextStyle,
    val tecla: TextStyle,
    val cifra: TextStyle,
    val cuerpo: TextStyle,
    val boton: TextStyle,
    val opcion: TextStyle,
    val etiqueta: TextStyle,
    val nota: TextStyle,
    val navegacion: TextStyle,
) {
    /** Cada rol con el nombre que tiene en el JSON, para compararlos en las pruebas. */
    fun porRol(): Map<String, TextStyle> = mapOf(
        "saldo" to saldo,
        "cifra-grande" to cifraGrande,
        "titular" to titular,
        "seccion" to seccion,
        "conclusion" to conclusion,
        "cifra-media" to cifraMedia,
        "tecla" to tecla,
        "cifra" to cifra,
        "cuerpo" to cuerpo,
        "boton" to boton,
        "opcion" to opcion,
        "etiqueta" to etiqueta,
        "nota" to nota,
        "navegacion" to navegacion,
    )

    /** Lo que Material usa por defecto, para que ningún texto suelto caiga en otra familia. */
    fun aMaterial(): Typography = Typography(
        displayLarge = saldo,
        displayMedium = cifraGrande,
        headlineSmall = titular,
        titleLarge = titular,
        titleMedium = seccion,
        bodyLarge = cuerpo,
        bodyMedium = cuerpo,
        bodySmall = nota,
        labelLarge = boton,
        labelMedium = navegacion,
        labelSmall = etiqueta,
    )

    companion object {
        /** Tope del saldo por ancho de pantalla (`11.5vw` en el token). */
        const val TOPE_SALDO = 0.115f

        /** Tope del monto que se escribe por ancho de pantalla (`13vw` en el token). */
        const val TOPE_CIFRA_GRANDE = 0.13f
    }
}

private const val TABULARES = "tnum"

/** Los roles con la familia dada. Las pruebas la usan sin cargar la fuente. */
fun tipografiaCon(familia: FontFamily): TipografiaDeBolsillo {
    fun estilo(peso: Int, tamano: Double, interlinea: Double, espaciado: Double = 0.0, tabulares: Boolean = false) =
        TextStyle(
            fontFamily = familia,
            fontWeight = FontWeight(peso),
            fontStyle = FontStyle.Normal,
            fontSize = tamano.sp,
            lineHeight = interlinea.em,
            letterSpacing = espaciado.em,
            fontFeatureSettings = if (tabulares) TABULARES else null,
        )

    return TipografiaDeBolsillo(
        saldo = estilo(800, 40.0, 1.05, espaciado = -0.02, tabulares = true),
        cifraGrande = estilo(800, 44.0, 1.05, espaciado = -0.02, tabulares = true),
        titular = estilo(700, 22.0, 1.2, espaciado = -0.01),
        seccion = estilo(700, 17.0, 1.3),
        conclusion = estilo(700, 18.0, 1.3),
        cifraMedia = estilo(700, 18.0, 1.2, tabulares = true),
        tecla = estilo(600, 24.0, 1.0, tabulares = true),
        cifra = estilo(700, 16.0, 1.3, tabulares = true),
        cuerpo = estilo(500, 16.0, 1.45),
        boton = estilo(700, 16.0, 1.2),
        opcion = estilo(600, 15.0, 1.25),
        etiqueta = estilo(500, 14.0, 1.3),
        nota = estilo(500, 14.0, 1.35, tabulares = true),
        navegacion = estilo(600, 13.0, 1.2),
    )
}

@Composable
fun tipografiaDeBolsillo(): TipografiaDeBolsillo {
    val manrope = FontFamily(
        Font(Res.font.Manrope_Medium, FontWeight(500), FontStyle.Normal),
        Font(Res.font.Manrope_SemiBold, FontWeight(600), FontStyle.Normal),
        Font(Res.font.Manrope_Bold, FontWeight(700), FontStyle.Normal),
        Font(Res.font.Manrope_ExtraBold, FontWeight(800), FontStyle.Normal),
    )
    return tipografiaCon(manrope)
}
