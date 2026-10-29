package com.owito.bolsillo.ui.componentes

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp
import com.owito.bolsillo.dominio.Categoria

/**
 * Los iconos propios de `docs/diseno/mockups/iconos.svg`, dibujados en una retícula de 24 con el
 * acabado de Cartel: trazo de 2,2 con remates cuadrados y uniones en ángulo. Nada de librerías de
 * iconos. Los `rect` y `circle` del SVG se pasaron a trazos equivalentes.
 */
object Iconos {
    val mercado = icono("mercado", "M5 8.5h14l-1.2 11a1 1 0 0 1-1 .9H7.2a1 1 0 0 1-1-.9L5 8.5Z", "M9 8.5V7a3 3 0 0 1 6 0v1.5")
    val transporte = icono(
        "transporte",
        "M7.5 3.5h9a2.5 2.5 0 0 1 2.5 2.5v9a2.5 2.5 0 0 1-2.5 2.5h-9a2.5 2.5 0 0 1-2.5-2.5v-9a2.5 2.5 0 0 1 2.5-2.5Z",
        "M5 11h14M8 17.5V20M16 17.5V20M8.5 14.25h.01M15.5 14.25h.01",
    )
    val servicios = icono(
        "servicios",
        "M9.6 17h4.8M10.4 20.5h3.2",
        "M12 3.5a5.5 5.5 0 0 0-3.2 10c.5.4.8.9.8 1.5V17h4.8v-2c0-.6.3-1.1.8-1.5A5.5 5.5 0 0 0 12 3.5Z",
    )
    val salud = icono("salud", "M3.5 12a8.5 8.5 0 1 0 17 0a8.5 8.5 0 1 0-17 0Z", "M12 8v8M8 12h8")
    val ocio = icono("ocio", "M3.5 7.5h17v3a1.5 1.5 0 0 0 0 3v3h-17v-3a1.5 1.5 0 0 0 0-3v-3Z", "M14.5 8.5v1.5M14.5 11.25v1.5M14.5 14v1.5")
    val otros = icono("otros", "M7 4h10a3 3 0 0 1 3 3v10a3 3 0 0 1-3 3H7a3 3 0 0 1-3-3V7a3 3 0 0 1 3-3Z", "M8.5 12h.01M12 12h.01M15.5 12h.01")
    val ingreso = icono("ingreso", "M5 10v3.5a7 7 0 0 0 14 0V10", "M12 2.5v11M8.5 10l3.5 3.5 3.5-3.5")
    val gasto = icono("gasto", "M5 10v3.5a7 7 0 0 0 14 0V10", "M12 14V3M8.5 6.5 12 3l3.5 3.5")
    val borrar = icono("borrar", "M9 5.5h10a1.5 1.5 0 0 1 1.5 1.5v10a1.5 1.5 0 0 1-1.5 1.5H9L3.5 12 9 5.5Z", "M12.5 9.5l5 5M17.5 9.5l-5 5")
    val cerrar = icono("cerrar", "M6 6l12 12M18 6 6 18")
    val mas = icono("mas", "M12 5v14M5 12h14")
    val inicio = icono("inicio", "M4 10.5 12 4l8 6.5V20h-5.5v-5.5h-5V20H4v-9.5Z")
    val historial = icono("historial", "M9 7h11M9 12h11M9 17h11M4.5 7h.01M4.5 12h.01M4.5 17h.01")
    val resumen = icono("resumen", "M5 20v-8M10 20V5M15 20v-6M20 20v-3")
    val categorias = icono("categorias", "M3.5 12.5v-8a1 1 0 0 1 1-1h8l8 8-9 9-8-8Z", "M8 8h.01")
    val check = icono("check", "M5 12.5l4.5 4.5L19 7.5")
    val izquierda = icono("izq", "M14.5 6l-6 6 6 6")
    val derecha = icono("der", "M9.5 6l6 6-6 6")

    fun de(categoria: Categoria): ImageVector = when (categoria) {
        Categoria.MERCADO -> mercado
        Categoria.TRANSPORTE -> transporte
        Categoria.SERVICIOS -> servicios
        Categoria.SALUD -> salud
        Categoria.OCIO -> ocio
        Categoria.OTROS -> otros
    }

    private fun icono(nombre: String, vararg trazos: String): ImageVector {
        val constructor = ImageVector.Builder(
            name = nombre,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        )
        trazos.forEach { trazo ->
            constructor.addPath(
                pathData = addPathNodes(trazo),
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Square,
                strokeLineJoin = StrokeJoin.Miter,
            )
        }
        return constructor.build()
    }
}
