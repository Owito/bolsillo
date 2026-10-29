package com.owito.bolsillo.ui.componentes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.owito.bolsillo.dominio.GastoAcumulado
import com.owito.bolsillo.ui.Formato
import com.owito.bolsillo.ui.tema.Bolsillo
import com.owito.bolsillo.ui.tema.Medidas
import kotlin.math.abs
import kotlin.math.max

/** Etiquetas de prueba del gasto día a día. */
object MarcasDelGrafico {
    const val DIA_A_DIA = "grafico-dia-a-dia"
}

/** Los días con marca fija en el eje, como en el mockup: una por semana desde el 1. */
private val MARCAS_FIJAS = listOf(1, 8, 15, 22)

/** Una marca fija a menos de estos días de la del último día se quita: los números se enciman. */
private const val SEPARACION_MINIMA = 3

/**
 * Los días que llevan marca y número bajo el eje: 1, 8, 15 y 22 (los que caben en el mes) y el
 * [ultimoDia] de la serie. Una marca fija a menos de tres días del último se quita, para que "22" y
 * "23" no se encimen; las que caen después del último día se quedan, porque el eje es el mes entero.
 */
fun marcasDelEje(ultimoDia: Int, diasDelMes: Int): List<Int> {
    require(ultimoDia in 1..diasDelMes) { "El último día va de 1 a $diasDelMes; llegó $ultimoDia" }
    val fijas = MARCAS_FIJAS.filter { it <= diasDelMes && abs(it - ultimoDia) >= SEPARACION_MINIMA }
    return (fijas + ultimoDia).sorted()
}

/**
 * Lo que dice el lector de pantalla en lugar del gráfico, con los mismos días de las marcas:
 * "Gasto acumulado de octubre de 2026: 86.200 pesos el día 1, …, y 1.427.800 pesos hoy, día 29."
 * En un mes anterior el último punto es el cierre del mes.
 */
fun descripcionDelGastoAcumulado(serie: GastoAcumulado, esElMesActual: Boolean): String {
    val ultimo = serie.ultimoDia
    val anteriores = marcasDelEje(ultimo, serie.mes.dias())
        .filter { it < ultimo }
        .map { "${Formato.pesosHablados(serie.hasta(it))} el día $it" }
    val final = Formato.pesosHablados(serie.total) + if (esElMesActual) " hoy, día $ultimo" else " al cierre del mes, día $ultimo"
    val partes = if (anteriores.isEmpty()) final else anteriores.joinToString(", ") + " y " + final
    return "Gasto acumulado de ${Formato.mesEnFrase(serie.mes)}: $partes."
}

/**
 * El gasto día a día (RF-08, HU-007): la línea del gasto ACUMULADO del mes, sin cuadrícula ni
 * leyenda, con la etiqueta solo al final ("Hoy $ X" en el mes actual, "Total $ X" en uno anterior),
 * el área bajo la línea en `superficie-alta`, el punto del último día y las marcas de los días 1, 8,
 * 15, 22 y el último, como `mockups/cuenta-clara/resumen.html` (Knaflic, caps. 2 y 4).
 *
 * El eje es el mes entero: en el mes actual la línea se detiene en hoy. Como en el mockup, la etiqueta
 * se lee como texto ("Hoy, $ 1.427.800") y el dibujo con sus marcas es un solo nodo con
 * [descripcionDelGastoAcumulado] para el lector de pantalla. No se dibuja si no hay gastos: la
 * pantalla muestra un mensaje en su lugar.
 */
@Composable
fun GastoDiaADia(serie: GastoAcumulado, esElMesActual: Boolean) {
    require(!serie.sinGastos) { "Sin gastos va un mensaje, no un gráfico vacío" }
    val colores = Bolsillo.colores
    val tipo = Bolsillo.tipografia
    val diasDelMes = serie.mes.dias()
    val ultimo = serie.ultimoDia
    val marcas = marcasDelEje(ultimo, diasDelMes)
    val descripcion = descripcionDelGastoAcumulado(serie, esElMesActual)
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = Medidas.e2).semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
    ) {
        Text(if (esElMesActual) "Hoy" else "Total", style = tipo.nota, color = colores.tintaSuave, modifier = Modifier.alignByBaseline())
        Text(Formato.pesos(serie.total), style = tipo.cifra, color = colores.tinta, maxLines = 1, softWrap = false, modifier = Modifier.alignByBaseline())
    }
    Column(
        Modifier
            .fillMaxWidth()
            .testTag(MarcasDelGrafico.DIA_A_DIA)
            .clearAndSetSemantics { contentDescription = descripcion },
    ) {
        Canvas(Modifier.fillMaxWidth().height(ALTO)) {
            val ancho = size.width
            val base = BASE.toPx()
            val tope = TOPE.toPx()
            val borde = base + Medidas.borde.toPx() / 2
            fun x(dia: Int) = ancho * dia / diasDelMes
            // Proporción para dibujar, no aritmética de dinero: los montos siguen en Long.
            fun y(pesos: Long) = base - (base - tope) * (pesos.toDouble() / serie.total).toFloat()
            val trazo = Path().apply {
                moveTo(0f, base)
                for (dia in 1..ultimo) lineTo(x(dia), y(serie.hasta(dia)))
            }
            val area = Path().apply {
                addPath(trazo)
                lineTo(x(ultimo), base)
                close()
            }
            drawPath(area, colores.superficieAlta)
            drawLine(colores.linea, Offset(0f, borde), Offset(ancho, borde), strokeWidth = Medidas.borde.toPx())
            marcas.forEach { dia ->
                drawLine(colores.tintaSuave, Offset(x(dia), borde), Offset(x(dia), borde + LARGO_DE_MARCA.toPx()), strokeWidth = Medidas.borde.toPx())
            }
            drawPath(trazo, colores.gasto, style = Stroke(width = GROSOR.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            val fin = Offset(x(ultimo), y(serie.total))
            drawCircle(colores.superficie, radius = RADIO_DEL_PUNTO.toPx() + ANILLO_DEL_PUNTO.toPx(), center = fin)
            drawCircle(colores.gasto, radius = RADIO_DEL_PUNTO.toPx(), center = fin)
        }
        // Los números de las marcas, centrados bajo su día sin salirse del ancho.
        Layout(
            content = { marcas.forEach { Text("$it", style = tipo.nota, color = colores.tintaSuave, maxLines = 1, softWrap = false) } },
            modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
        ) { medibles, restricciones ->
            val ancho = restricciones.maxWidth
            val numeros = medibles.map { it.measure(Constraints()) }
            layout(ancho, numeros.maxOfOrNull { it.height } ?: 0) {
                numeros.forEachIndexed { i, numero ->
                    val centro = ancho * marcas[i] / diasDelMes
                    numero.place((centro - numero.width / 2).coerceIn(0, max(0, ancho - numero.width)), 0)
                }
            }
        }
    }
}

/** Medidas del mockup (`viewBox` de 124 de alto): base en 118, el máximo en 13, marcas de 4,5. */
private val ALTO = 124.dp
private val BASE = 118.dp
private val TOPE = 13.dp
private val LARGO_DE_MARCA = 4.5.dp
private val GROSOR = 2.5.dp
private val RADIO_DEL_PUNTO = 5.dp
private val ANILLO_DEL_PUNTO = 3.dp
