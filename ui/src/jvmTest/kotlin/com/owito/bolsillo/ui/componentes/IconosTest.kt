package com.owito.bolsillo.ui.componentes

import androidx.compose.ui.graphics.vector.PathParser
import java.io.File
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Los iconos de la app son los de `docs/diseno/mockups/cuenta-clara/iconos.svg`: los mismos
 * símbolos, cada `path` copiado tal cual, y cada `rect` o `circle` reescrito como un trazo que ocupa
 * exactamente la misma caja.
 */
class IconosTest {

    private val svg = File("../docs/diseno/mockups/cuenta-clara/iconos.svg").readText()

    private fun atributo(elemento: String, nombre: String): Float =
        Regex("""\b$nombre="([0-9.]+)"""").find(elemento)!!.groupValues[1].toFloat()

    @Test
    fun cadaSimboloDelSvgEstaEnLaAppConSusTrazos() {
        val simbolos = Regex("""<symbol id="i-([a-z]+)"[^>]*>(.*?)</symbol>""").findAll(svg)
            .associate { it.groupValues[1] to it.groupValues[2] }
        assertEquals(simbolos.keys, Iconos.trazos.keys, "Símbolos del SVG y de la app")
        simbolos.forEach { (nombre, cuerpo) ->
            val elementos = Regex("""<(path|rect|circle)\b[^>]*/>""").findAll(cuerpo).map { it.value }.toList()
            val trazos = Iconos.trazos.getValue(nombre)
            assertEquals(elementos.size, trazos.size, "$nombre: cantidad de trazos")
            elementos.zip(trazos).forEach { (elemento, trazo) ->
                val caja = PathParser().parsePathString(trazo).toPath().getBounds()
                when {
                    elemento.startsWith("<path") -> {
                        val d = Regex("""d="([^"]+)"""").find(elemento)!!.groupValues[1]
                        assertEquals(d, trazo, "$nombre: el path cambió")
                    }
                    elemento.startsWith("<rect") -> {
                        val x = atributo(elemento, "x")
                        val y = atributo(elemento, "y")
                        val ancho = atributo(elemento, "width")
                        val alto = atributo(elemento, "height")
                        listOf(caja.left to x, caja.top to y, caja.right to x + ancho, caja.bottom to y + alto).forEach { (real, esperado) ->
                            assertTrue(abs(real - esperado) < 0.01f, "$nombre: el rect $elemento quedó en $caja")
                        }
                    }
                    else -> {
                        val cx = atributo(elemento, "cx")
                        val cy = atributo(elemento, "cy")
                        val r = atributo(elemento, "r")
                        listOf(caja.left to cx - r, caja.top to cy - r, caja.right to cx + r, caja.bottom to cy + r).forEach { (real, esperado) ->
                            assertTrue(abs(real - esperado) < 0.01f, "$nombre: el círculo $elemento quedó en $caja")
                        }
                    }
                }
            }
        }
        println("  ${simbolos.size} iconos iguales al SVG")
    }
}
