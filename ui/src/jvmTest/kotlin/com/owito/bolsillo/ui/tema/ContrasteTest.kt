package com.owito.bolsillo.ui.tema

import androidx.compose.ui.graphics.Color
import java.io.File
import kotlin.math.pow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Contraste WCAG 2.1 de los pares de texto del tema, en claro y en oscuro.
 *
 * Fórmula de WCAG 2.1 ("relative luminance" y "contrast ratio") con el umbral 0,03928 tal como lo
 * publica la norma, el mismo que usa `docs/diseno/herramientas/wcag.mjs`. Texto normal: 4,5:1 o
 * más (AA). El objetivo propio del diseño es 4,7:1 y también se exige.
 */
class ContrasteTest {

    private fun canal(c: Float): Double {
        val v = c.toDouble()
        return if (v <= 0.03928) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
    }

    private fun luminancia(c: Color): Double = 0.2126 * canal(c.red) + 0.7152 * canal(c.green) + 0.0722 * canal(c.blue)

    private fun contraste(a: Color, b: Color): Double {
        val la = luminancia(a)
        val lb = luminancia(b)
        return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
    }

    private data class Par(val texto: String, val fondo: String, val razon: Double)

    /**
     * Cada texto contra cada fondo sobre el que aparece. La retícula cuenta como fondo porque sus
     * líneas pasan por detrás de todo texto del lienzo: es el peor caso.
     */
    private fun pares(c: ColoresDeBolsillo): List<Par> {
        val fondosDelLienzo = listOf("pliego" to c.pliego, "retícula" to c.reticula)
        val textosDelLienzo = listOf(
            "imprenta" to c.imprenta,
            "menuda" to c.menuda,
            "verde-alza (ingreso)" to c.ingreso,
            "fallo" to c.fallo,
            "minio" to c.minio,
            "sello" to c.sello,
        )
        return textosDelLienzo.flatMap { (t, ct) -> fondosDelLienzo.map { (f, cf) -> Par(t, f, contraste(ct, cf)) } } +
            listOf(
                Par("imprenta", "celda (tecla presionada)", contraste(c.imprenta, c.celda)),
                Par("sobre-señal", "señal (acción principal)", contraste(c.sobreSenal, c.senal)),
                Par("pliego", "imprenta (opción elegida y sección actual)", contraste(c.pliego, c.imprenta)),
            )
    }

    private fun informe(tema: String, pares: List<Par>) =
        pares.joinToString("\n") { "  $tema · ${it.texto} sobre ${it.fondo}: ${"%.2f".format(it.razon)}:1" }

    @Test
    fun todoTextoNormalDelTemaClaroLlegaACuatroComaCinco() {
        val pares = pares(ColoresClaro)
        println(informe("claro", pares))
        pares.forEach { assertTrue(it.razon >= 4.5, "Claro: ${it.texto} sobre ${it.fondo} da ${it.razon}:1") }
    }

    @Test
    fun todoTextoNormalDelTemaOscuroLlegaACuatroComaCinco() {
        val pares = pares(ColoresOscuro)
        println(informe("oscuro", pares))
        pares.forEach { assertTrue(it.razon >= 4.5, "Oscuro: ${it.texto} sobre ${it.fondo} da ${it.razon}:1") }
    }

    @Test
    fun ambosTemasCumplenElObjetivoPropioDeCuatroComaSiete() {
        (pares(ColoresClaro) + pares(ColoresOscuro)).forEach {
            assertTrue(it.razon >= 4.7, "${it.texto} sobre ${it.fondo} da ${it.razon}:1, por debajo del objetivo de 4,7:1")
        }
    }

    @Test
    fun laFormulaDaLosValoresConocidos() {
        assertEquals(21.0, contraste(Color.Black, Color.White), 0.001)
        assertEquals(1.0, contraste(Color.White, Color.White), 0.001)
    }

    @Test
    fun losColoresDelTemaSonLosDeFinalJson() {
        val json = File("../docs/diseno/tokens/final.json").readText()
        val patron = Regex(""""([a-z-]+)": \{ "claro": "(#[0-9A-Fa-f]{6})", "oscuro": "(#[0-9A-Fa-f]{6})"""")
        val tokens = patron.findAll(json).associate { it.groupValues[1] to (it.groupValues[2] to it.groupValues[3]) }
        val delTema = mapOf(
            "pliego" to (ColoresClaro.pliego to ColoresOscuro.pliego),
            "reticula" to (ColoresClaro.reticula to ColoresOscuro.reticula),
            "celda" to (ColoresClaro.celda to ColoresOscuro.celda),
            "imprenta" to (ColoresClaro.imprenta to ColoresOscuro.imprenta),
            "menuda" to (ColoresClaro.menuda to ColoresOscuro.menuda),
            "senal" to (ColoresClaro.senal to ColoresOscuro.senal),
            "sobre-senal" to (ColoresClaro.sobreSenal to ColoresOscuro.sobreSenal),
            "verde-alza" to (ColoresClaro.verdeAlza to ColoresOscuro.verdeAlza),
            "minio" to (ColoresClaro.minio to ColoresOscuro.minio),
            "fallo" to (ColoresClaro.fallo to ColoresOscuro.fallo),
        )
        assertEquals(delTema.keys, tokens.keys, "Los tokens de color de final.json y los del tema no coinciden")
        fun hex(c: Color) = "#%02X%02X%02X".format((c.red * 255).toInt(), (c.green * 255).toInt(), (c.blue * 255).toInt())
        delTema.forEach { (nombre, colores) ->
            val (claro, oscuro) = tokens.getValue(nombre)
            assertEquals(claro.uppercase(), hex(colores.first), "$nombre en claro")
            assertEquals(oscuro.uppercase(), hex(colores.second), "$nombre en oscuro")
        }
    }
}
