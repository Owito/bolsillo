package com.owito.bolsillo.ui.tema

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import com.owito.bolsillo.dominio.Categoria

/** El color de una categoría y el tinte del círculo de su icono. */
@Immutable
data class ColorDeCategoria(val color: Color, val fondo: Color)

/**
 * Los colores de la dirección Cuenta clara (`docs/diseno/tokens/cuenta-clara.json`), uno por token
 * y con su nombre. Los roles de Material 3 salen del bloque `material3` del JSON y los propios
 * (ingreso, gasto, tarjeta del mes...) del bloque `propios`. Una prueba compara todo con el JSON.
 */
@Immutable
data class ColoresDeBolsillo(
    val oscuro: Boolean,
    /** Fondo de pantalla. */
    val fondo: Color,
    /** Tarjetas, filas y hojas. */
    val superficie: Color,
    /** Tecla en reposo, pista de las barras, chip neutro y selector. */
    val superficieAlta: Color,
    /** Divisores entre filas y borde de tarjeta en oscuro. */
    val linea: Color,
    /** Texto principal, gasto y foco. */
    val tinta: Color,
    /** Texto secundario: rótulos, horas, notas. */
    val tintaSuave: Color,
    /** Barras de las categorías que no se destacan. */
    val barraNeutra: Color,
    /** Fondo de la tarjeta del mes. */
    val marca: Color,
    /** Saldo y textos fuertes sobre la tarjeta del mes. */
    val sobreMarca: Color,
    /** Rótulos sobre la tarjeta del mes. */
    val sobreMarcaSuave: Color,
    /** Acción principal: Registrar, opción elegida. */
    val accion: Color,
    /** Texto e icono sobre la acción. */
    val sobreAccion: Color,
    /** Montos de ingreso (siempre con signo +). */
    val ingreso: Color,
    /** Tope superado. */
    val alerta: Color,
    val alertaContenedor: Color,
    val sobreAlertaContenedor: Color,
    /** Error de validación. */
    val fallo: Color,
    val catMercado: Color,
    val catMercadoFondo: Color,
    val catTransporte: Color,
    val catTransporteFondo: Color,
    val catServicios: Color,
    val catServiciosFondo: Color,
    val catSalud: Color,
    val catSaludFondo: Color,
    val catOcio: Color,
    val catOcioFondo: Color,
    val catOtros: Color,
    val catOtrosFondo: Color,
) {
    // Roles propios (`propios` en cuenta-clara.json).
    val gasto: Color get() = tinta
    val alertaTope: Color get() = alerta
    val foco: Color get() = tinta
    val tarjetaMes: Color get() = marca
    val sobreTarjetaMes: Color get() = sobreMarca
    val sobreTarjetaMesSuave: Color get() = sobreMarcaSuave

    /** Borde de tarjeta: invisible en claro (la tarjeta se separa por color) y `linea` en oscuro. */
    val bordeDeTarjeta: Color get() = if (oscuro) linea else Color.Transparent

    /**
     * Los paneles de Ingresos y Gastos dentro de la tarjeta del mes: `sobre-marca` al 8 % sobre la
     * marca. No es un token: es la composición que midió el diseño (`#225848` en claro).
     */
    val panelDeTarjeta: Color get() = sobreMarca.copy(alpha = 0.08f).compositeOver(marca)

    /** El círculo del icono dentro de cada panel: `sobre-marca` al 14 % sobre el panel. */
    val burbujaDeTarjeta: Color get() = sobreMarca.copy(alpha = 0.14f).compositeOver(panelDeTarjeta)

    /** La pista de la cinta del avance del mes: `sobre-marca` al 18 % sobre la marca. */
    val pistaDeCinta: Color get() = sobreMarca.copy(alpha = 0.18f).compositeOver(marca)

    fun de(categoria: Categoria): ColorDeCategoria = when (categoria) {
        Categoria.MERCADO -> ColorDeCategoria(catMercado, catMercadoFondo)
        Categoria.TRANSPORTE -> ColorDeCategoria(catTransporte, catTransporteFondo)
        Categoria.SERVICIOS -> ColorDeCategoria(catServicios, catServiciosFondo)
        Categoria.SALUD -> ColorDeCategoria(catSalud, catSaludFondo)
        Categoria.OCIO -> ColorDeCategoria(catOcio, catOcioFondo)
        Categoria.OTROS -> ColorDeCategoria(catOtros, catOtrosFondo)
    }

    /** El esquema de Material 3 con el mapeo de `material3` en cuenta-clara.json. */
    fun aEsquemaMaterial(): ColorScheme {
        val base = if (oscuro) darkColorScheme() else lightColorScheme()
        return base.copy(
            primary = accion,
            onPrimary = sobreAccion,
            primaryContainer = marca,
            onPrimaryContainer = sobreMarca,
            background = fondo,
            onBackground = tinta,
            surface = fondo,
            onSurface = tinta,
            onSurfaceVariant = tintaSuave,
            surfaceContainerLowest = superficie,
            surfaceContainerHigh = superficieAlta,
            outline = tintaSuave,
            outlineVariant = linea,
            tertiary = alerta,
            tertiaryContainer = alertaContenedor,
            onTertiaryContainer = sobreAlertaContenedor,
            error = fallo,
            onError = superficie,
        )
    }
}

val ColoresClaro = ColoresDeBolsillo(
    oscuro = false,
    fondo = Color(0xFFF2F5F3),
    superficie = Color(0xFFFFFFFF),
    superficieAlta = Color(0xFFE6ECE9),
    linea = Color(0xFFD5DDD9),
    tinta = Color(0xFF13201A),
    tintaSuave = Color(0xFF4D5C55),
    barraNeutra = Color(0xFFBCC8C2),
    marca = Color(0xFF0F4A38),
    sobreMarca = Color(0xFFFFFFFF),
    sobreMarcaSuave = Color(0xFFBFDCCF),
    accion = Color(0xFF0D7A55),
    sobreAccion = Color(0xFFFFFFFF),
    ingreso = Color(0xFF0A7347),
    alerta = Color(0xFFB34A0B),
    alertaContenedor = Color(0xFFFCE9DC),
    sobreAlertaContenedor = Color(0xFF5C2504),
    fallo = Color(0xFFB42318),
    catMercado = Color(0xFF8A5A00),
    catMercadoFondo = Color(0xFFFFF0CC),
    catTransporte = Color(0xFF1F5BB8),
    catTransporteFondo = Color(0xFFDDE8FC),
    catServicios = Color(0xFF6A42BF),
    catServiciosFondo = Color(0xFFECE4FC),
    catSalud = Color(0xFFB0224F),
    catSaludFondo = Color(0xFFFCE2EA),
    catOcio = Color(0xFF0B6E7F),
    catOcioFondo = Color(0xFFD6F1F5),
    catOtros = Color(0xFF4B5660),
    catOtrosFondo = Color(0xFFE6E9EC),
)

val ColoresOscuro = ColoresDeBolsillo(
    oscuro = true,
    fondo = Color(0xFF0D1311),
    superficie = Color(0xFF161E1B),
    superficieAlta = Color(0xFF212B27),
    linea = Color(0xFF2C3833),
    tinta = Color(0xFFE7EEEA),
    tintaSuave = Color(0xFFA7B6AF),
    barraNeutra = Color(0xFF4A5852),
    marca = Color(0xFF17563F),
    sobreMarca = Color(0xFFFFFFFF),
    sobreMarcaSuave = Color(0xFFC6E3D6),
    accion = Color(0xFF4CC994),
    sobreAccion = Color(0xFF062619),
    ingreso = Color(0xFF5ED3A1),
    alerta = Color(0xFFFF9B5E),
    alertaContenedor = Color(0xFF3A2214),
    sobreAlertaContenedor = Color(0xFFFFD9C2),
    fallo = Color(0xFFFF8A80),
    catMercado = Color(0xFFF2C25B),
    catMercadoFondo = Color(0xFF3A2C0C),
    catTransporte = Color(0xFF8EB8FF),
    catTransporteFondo = Color(0xFF142540),
    catServicios = Color(0xFFC3A8FF),
    catServiciosFondo = Color(0xFF281C42),
    catSalud = Color(0xFFFF94B3),
    catSaludFondo = Color(0xFF3E1522),
    catOcio = Color(0xFF6FD6E6),
    catOcioFondo = Color(0xFF0F3238),
    catOtros = Color(0xFFB6C0C9),
    catOtrosFondo = Color(0xFF262C31),
)
