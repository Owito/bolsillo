package com.owito.bolsillo.ui.tema

import androidx.compose.ui.graphics.Color
import com.owito.bolsillo.dominio.Categoria
import kotlin.math.abs
import kotlin.math.pow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Contraste WCAG 2.1 de los pares de texto y fondo y de los elementos gráficos de Cuenta clara,
 * calculado desde los colores del tema (no copiado de los mockups), en claro y en oscuro.
 *
 * Fórmula de WCAG 2.1 ("relative luminance" y "contrast ratio") con el umbral 0,03928 tal como lo
 * publica la norma, el mismo que usa `docs/diseno/herramientas/wcag.mjs`. Texto normal: 4,5:1 o más;
 * elementos gráficos necesarios para entender (iconos de categoría, barra destacada, opción
 * elegida, cinta del mes, anillo de foco): 3:1 o más (I-09).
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

    private data class Par(val que: String, val razon: Double, val minimo: Double)

    private fun texto(que: String, texto: Color, fondo: Color) = Par(que, contraste(texto, fondo), 4.5)
    private fun grafico(que: String, color: Color, fondo: Color) = Par(que, contraste(color, fondo), 3.0)

    /** Cada texto contra cada fondo sobre el que aparece en las seis pantallas. */
    private fun textos(c: ColoresDeBolsillo): List<Par> = listOf(
        texto("tinta sobre fondo (títulos, En qué se te va)", c.tinta, c.fondo),
        texto("tinta-suave sobre fondo (Hoy, Ayer, Octubre 2026)", c.tintaSuave, c.fondo),
        texto("acción sobre fondo (Ver resumen, Ver todo)", c.accion, c.fondo),
        texto("fallo sobre fondo (aviso de monto en cero)", c.fallo, c.fondo),
        texto("tinta sobre superficie (categoría y montos de las filas)", c.tinta, c.superficie),
        texto("tinta-suave sobre superficie (Gasto · 9:48, Sin tope, etiquetas de la barra)", c.tintaSuave, c.superficie),
        texto("ingreso sobre superficie (+ $ 3.200.000)", c.ingreso, c.superficie),
        texto("acción sobre superficie (Deshacer)", c.accion, c.superficie),
        texto("tinta sobre superficie-alta (teclas, categoría presionada)", c.tinta, c.superficieAlta),
        texto("tinta sobre línea (tecla presionada)", c.tinta, c.linea),
        texto("tinta-suave sobre superficie-alta (opción no elegida del selector)", c.tintaSuave, c.superficieAlta),
        texto("sobre-acción sobre acción (Registrar, opción y filtro elegidos)", c.sobreAccion, c.accion),
        texto("sobre-marca sobre marca (saldo de la tarjeta del mes)", c.sobreMarca, c.marca),
        texto("sobre-marca-suave sobre marca (Saldo de octubre, Día 29 de 31, candado)", c.sobreMarcaSuave, c.marca),
        texto("sobre-marca sobre el panel compuesto (cifras de Ingresos y Gastos)", c.sobreMarca, c.panelDeTarjeta),
        texto("sobre-marca-suave sobre el panel compuesto (Ingresos, Gastos)", c.sobreMarcaSuave, c.panelDeTarjeta),
        texto("sobre-alerta-contenedor sobre alerta-contenedor (aviso de tope)", c.sobreAlertaContenedor, c.alertaContenedor),
        // HU-006: la hoja del tope es `superficie`; su aviso de monto va en `fallo`.
        texto("fallo sobre superficie (aviso de monto en la hoja del tope)", c.fallo, c.superficie),
        texto("tinta-suave sobre superficie (75 %, Sin tope, explicación de la hoja)", c.tintaSuave, c.superficie),
        texto("acción sobre superficie (Fijar tope, Ajustar tope, Quitar tope)", c.accion, c.superficie),
        // HU-010: la hoja del movimiento es `superficie`; Borrar va en `fallo` y "Actual" en `acción`.
        texto("fallo sobre superficie (Borrar en la hoja del movimiento)", c.fallo, c.superficie),
        texto("sobre-acción sobre acción (Editar en la hoja del movimiento)", c.sobreAccion, c.accion),
        texto("acción sobre superficie (Actual, en la categoría que se edita)", c.accion, c.superficie),
    )

    /** Los elementos gráficos que hacen falta para entender o usar la pantalla. */
    private fun graficos(c: ColoresDeBolsillo): List<Par> =
        Categoria.entries.flatMap { categoria ->
            val cc = c.de(categoria)
            listOf(
                grafico("icono de ${categoria.nombre} contra su tinte", cc.color, cc.fondo),
                grafico("barra destacada de ${categoria.nombre} sobre superficie", cc.color, c.superficie),
                grafico("barra de ${categoria.nombre} hacia su tope sobre su pista (superficie-alta)", cc.color, c.superficieAlta),
            )
        } + listOf(
            grafico("opción elegida del selector (acción) sobre superficie-alta", c.accion, c.superficieAlta),
            grafico("filtro elegido y Registrar (acción) sobre fondo", c.accion, c.fondo),
            grafico("cursor del monto (acción) sobre fondo", c.accion, c.fondo),
            grafico("check de la confirmación (acción) sobre superficie", c.accion, c.superficie),
            grafico("icono del aviso (fallo) sobre fondo", c.fallo, c.fondo),
            grafico("cinta del avance del mes sobre su pista", c.sobreMarcaSuave, c.pistaDeCinta),
            grafico("flecha de Ingresos y Gastos (sobre-marca) sobre su burbuja", c.sobreMarca, c.burbujaDeTarjeta),
            grafico("anillo de foco (tinta) sobre fondo", c.foco, c.fondo),
            grafico("anillo de foco (tinta) sobre superficie", c.foco, c.superficie),
            grafico("anillo de foco (tinta) sobre superficie-alta", c.foco, c.superficieAlta),
            grafico("línea del gasto acumulado (gasto) sobre superficie", c.gasto, c.superficie),
            grafico("línea del gasto acumulado (gasto) sobre su área (superficie-alta)", c.gasto, c.superficieAlta),
            grafico("marcas de los días (tinta-suave) sobre superficie", c.tintaSuave, c.superficie),
            // HU-006: la barra que pasó el tope, su marca y el icono del aviso.
            grafico("barra que pasó el tope (alerta) sobre su pista (superficie-alta)", c.alertaTope, c.superficieAlta),
            grafico("barra que pasó el tope (alerta) sobre la tarjeta (superficie)", c.alertaTope, c.superficie),
            grafico("marca del tope (tinta) sobre su halo (superficie)", c.tinta, c.superficie),
            grafico("icono del aviso de tope (alerta) sobre alerta-contenedor", c.alertaTope, c.alertaContenedor),
            grafico("icono del aviso de monto en la hoja (fallo) sobre superficie", c.fallo, c.superficie),
            grafico("cursor del monto en la hoja (acción) sobre superficie", c.accion, c.superficie),
            // HU-010: el contorno de Borrar y el de la categoría actual al editar (por dentro y por fuera).
            grafico("contorno de Borrar (fallo) sobre superficie", c.fallo, c.superficie),
            grafico("contorno de la categoría actual (acción) sobre superficie", c.accion, c.superficie),
            grafico("contorno de la categoría actual (acción) sobre fondo", c.accion, c.fondo),
        )

    private fun informe(tema: String, pares: List<Par>) =
        pares.joinToString("\n") { "  $tema · ${it.que}: ${"%.2f".format(it.razon)}:1 (exige ${it.minimo})" }

    private fun revisar(tema: String, pares: List<Par>) {
        println(informe(tema, pares))
        val minimo = pares.minBy { it.razon }
        println("  $tema · mínimo: ${minimo.que}, ${"%.2f".format(minimo.razon)}:1")
        pares.forEach { assertTrue(it.razon >= it.minimo, "$tema: ${it.que} da ${"%.2f".format(it.razon)}:1, exige ${it.minimo}:1") }
    }

    @Test
    fun todoTextoDelTemaClaroLlegaACuatroComaCinco() = revisar("claro, texto", textos(ColoresClaro))

    @Test
    fun todoTextoDelTemaOscuroLlegaACuatroComaCinco() = revisar("oscuro, texto", textos(ColoresOscuro))

    @Test
    fun losGraficosDelTemaClaroLleganATres() = revisar("claro, gráficos", graficos(ColoresClaro))

    @Test
    fun losGraficosDelTemaOscuroLleganATres() = revisar("oscuro, gráficos", graficos(ColoresOscuro))

    @Test
    fun losPanelesDeLaTarjetaSonLaComposicionQueMidioElDiseno() {
        // cuenta-clara.md, sección 5: el panel de Ingresos y Gastos se midió compuesto como #225848
        // en claro y #2A644E en oscuro. Se admite una unidad de diferencia por canal (redondeo).
        fun cerca(esperado: Long, real: Color) {
            val e = Color(esperado)
            listOf(e.red to real.red, e.green to real.green, e.blue to real.blue).forEach { (a, b) ->
                assertTrue(abs(a - b) * 255 <= 1.01f, "Esperado ${hex(e)}, quedó ${hex(real)}")
            }
        }
        cerca(0xFF225848, ColoresClaro.panelDeTarjeta)
        cerca(0xFF2A644E, ColoresOscuro.panelDeTarjeta)
    }

    @Test
    fun laFormulaDaLosValoresConocidos() {
        assertEquals(21.0, contraste(Color.Black, Color.White), 0.001)
        assertEquals(1.0, contraste(Color.White, Color.White), 0.001)
    }

    private fun hex(c: Color) = "#%02X%02X%02X".format((c.red * 255).toInt(), (c.green * 255).toInt(), (c.blue * 255).toInt())
}
