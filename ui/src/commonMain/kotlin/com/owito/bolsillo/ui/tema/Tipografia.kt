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
import com.owito.bolsillo.ui.recursos.JetBrainsMono_Medium
import com.owito.bolsillo.ui.recursos.Newsreader16pt_Bold
import com.owito.bolsillo.ui.recursos.Newsreader16pt_Italic
import com.owito.bolsillo.ui.recursos.Newsreader16pt_Medium
import com.owito.bolsillo.ui.recursos.Newsreader16pt_MediumItalic
import com.owito.bolsillo.ui.recursos.Newsreader16pt_Regular
import com.owito.bolsillo.ui.recursos.Newsreader16pt_SemiBold
import com.owito.bolsillo.ui.recursos.Newsreader72pt_SemiBold
import com.owito.bolsillo.ui.recursos.Res
import org.jetbrains.compose.resources.Font

/**
 * Los roles tipográficos de final.json. Newsreader en toda la interfaz; JetBrains Mono solo en el
 * sello de guardado (el elemento de tensión).
 *
 * Los `.woff2` del diseño no sirven para Compose en Android, así que van los `.ttf` estáticos de
 * google/fonts (SIL OFL 1.1, licencias en `composeResources/files/licencias`). El eje de tamaño
 * óptico se aproxima con dos cortes: el de 16 pt para la lectura y el de 72 pt para las cifras
 * gigantes, que es lo que el navegador hace solo con la fuente variable.
 */
@Immutable
class TipografiaDeBolsillo(
    val saldo: TextStyle,
    val cifraGrande: TextStyle,
    val titular: TextStyle,
    val cifraMedia: TextStyle,
    val indice: TextStyle,
    val tecla: TextStyle,
    val cifra: TextStyle,
    val cuerpo: TextStyle,
    val boton: TextStyle,
    val opcion: TextStyle,
    val etiqueta: TextStyle,
    val nota: TextStyle,
    val navegacion: TextStyle,
    val sello: TextStyle,
) {
    /** Lo que Material usa por defecto, para que ningún texto suelto caiga en otra familia. */
    fun aMaterial(): Typography = Typography(
        displayLarge = saldo,
        displayMedium = cifraGrande,
        headlineSmall = titular,
        titleLarge = titular,
        titleMedium = boton,
        bodyLarge = cuerpo,
        bodyMedium = cuerpo,
        bodySmall = nota,
        labelLarge = boton,
        labelMedium = navegacion,
        labelSmall = etiqueta,
    )
}

private const val TABULARES = "tnum"
private const val PROPORCIONALES = "pnum"

/** El peso de los botones: 650 sobre el 400 del cuerpo. Con cortes estáticos cae en el Bold. */
private val PESO_BOTON = FontWeight(650)

@Composable
fun tipografiaDeBolsillo(): TipografiaDeBolsillo {
    val newsreader = FontFamily(
        Font(Res.font.Newsreader16pt_Regular, FontWeight.Normal, FontStyle.Normal),
        Font(Res.font.Newsreader16pt_Italic, FontWeight.Normal, FontStyle.Italic),
        Font(Res.font.Newsreader16pt_Medium, FontWeight.Medium, FontStyle.Normal),
        Font(Res.font.Newsreader16pt_MediumItalic, FontWeight.Medium, FontStyle.Italic),
        Font(Res.font.Newsreader16pt_SemiBold, FontWeight.SemiBold, FontStyle.Normal),
        Font(Res.font.Newsreader16pt_Bold, FontWeight.Bold, FontStyle.Normal),
    )
    val titularDePrimeraPlana = FontFamily(Font(Res.font.Newsreader72pt_SemiBold, FontWeight.SemiBold, FontStyle.Normal))
    val mono = FontFamily(Font(Res.font.JetBrainsMono_Medium, FontWeight.Medium, FontStyle.Normal))

    fun estilo(
        familia: FontFamily = newsreader,
        peso: FontWeight,
        tamano: Double,
        interlinea: Double,
        italica: Boolean = false,
        espaciado: Double = 0.0,
        rasgos: String? = null,
    ) = TextStyle(
        fontFamily = familia,
        fontWeight = peso,
        fontStyle = if (italica) FontStyle.Italic else FontStyle.Normal,
        fontSize = tamano.sp,
        lineHeight = interlinea.em,
        letterSpacing = espaciado.em,
        fontFeatureSettings = rasgos,
    )

    return TipografiaDeBolsillo(
        saldo = estilo(titularDePrimeraPlana, FontWeight.SemiBold, 72.0, 0.95, espaciado = -0.02, rasgos = PROPORCIONALES),
        cifraGrande = estilo(titularDePrimeraPlana, FontWeight.SemiBold, 56.0, 1.0, espaciado = -0.01, rasgos = TABULARES),
        titular = estilo(peso = FontWeight.SemiBold, tamano = 24.0, interlinea = 1.15, espaciado = -0.01),
        cifraMedia = estilo(peso = FontWeight.SemiBold, tamano = 24.0, interlinea = 1.1, rasgos = TABULARES),
        indice = estilo(peso = FontWeight.Medium, tamano = 24.0, interlinea = 1.0, italica = true, rasgos = TABULARES),
        tecla = estilo(peso = FontWeight.Medium, tamano = 24.0, interlinea = 1.0, rasgos = TABULARES),
        cifra = estilo(peso = FontWeight.SemiBold, tamano = 16.0, interlinea = 1.3, rasgos = TABULARES),
        cuerpo = estilo(peso = FontWeight.Normal, tamano = 16.0, interlinea = 1.4),
        boton = estilo(peso = PESO_BOTON, tamano = 16.0, interlinea = 1.2),
        opcion = estilo(peso = FontWeight.SemiBold, tamano = 16.0, interlinea = 1.15),
        etiqueta = estilo(peso = FontWeight.Normal, tamano = 14.0, interlinea = 1.3, italica = true),
        nota = estilo(peso = FontWeight.Normal, tamano = 14.0, interlinea = 1.35, rasgos = TABULARES),
        navegacion = estilo(peso = FontWeight.Medium, tamano = 14.0, interlinea = 1.2),
        sello = estilo(mono, FontWeight.Medium, 13.0, 1.45),
    )
}
