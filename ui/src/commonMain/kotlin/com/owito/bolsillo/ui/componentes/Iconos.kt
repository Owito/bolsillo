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
 * Los iconos de Cuenta clara, copiados de `docs/diseno/mockups/cuenta-clara/iconos.svg`: retícula
 * de 24, trazo de 1,9 con remates y uniones redondos, sin relleno. Nada de librerías de iconos.
 * Cada `path` del SVG va tal cual; los `rect` y `circle` se reescribieron como trazos equivalentes
 * (mismas medidas y radios). Una prueba compara [trazos] con el SVG.
 */
object Iconos {
    /** Los trazos de cada símbolo, con el `id` del SVG sin el prefijo `i-`. */
    val trazos: Map<String, List<String>> = mapOf(
        // Categorías
        "mercado" to listOf(
            "M3.5 10h17",
            "M5.2 10l1.5 8.3a2 2 0 0 0 2 1.7h6.6a2 2 0 0 0 2-1.7l1.5-8.3",
            "M8.2 10l3-5.6M15.8 10l-3-5.6",
            "M10 13.6v3M14 13.6v3",
        ),
        "transporte" to listOf(
            // rect x=5 y=3.5 width=14 height=15 rx=3
            "M8 3.5h8a3 3 0 0 1 3 3v9a3 3 0 0 1-3 3H8a3 3 0 0 1-3-3v-9a3 3 0 0 1 3-3Z",
            "M5 11.5h14M9.5 6.5h5",
            "M8 18.5v2M16 18.5v2",
            "M8.6 15h.01M15.4 15h.01",
        ),
        "servicios" to listOf(
            "M9.3 17.6h5.4M10.4 20.6h3.2",
            "M12 3.4a5.9 5.9 0 0 0-3.5 10.7c.6.5.9 1.1.9 1.8v1.7h5.2v-1.7c0-.7.3-1.3.9-1.8A5.9 5.9 0 0 0 12 3.4Z",
        ),
        "salud" to listOf(
            "M12 20.2 4.8 13.1a4.5 4.5 0 0 1 6.4-6.4l.8.8.8-.8a4.5 4.5 0 0 1 6.4 6.4L12 20.2Z",
            "M12 10.2v4.6M9.7 12.5h4.6",
        ),
        "ocio" to listOf(
            "M4 7.6A1.6 1.6 0 0 1 5.6 6h12.8A1.6 1.6 0 0 1 20 7.6V10a2 2 0 0 0 0 4v2.4a1.6 1.6 0 0 1-1.6 1.6H5.6A1.6 1.6 0 0 1 4 16.4V14a2 2 0 0 0 0-4V7.6Z",
            "M14.5 7.2v1.4M14.5 11.3v1.4M14.5 15.4v1.4",
        ),
        "otros" to listOf(
            // circle cx=12 cy=12 r=8.5
            "M3.5 12a8.5 8.5 0 1 0 17 0a8.5 8.5 0 1 0-17 0Z",
            "M8.4 12h.01M12 12h.01M15.6 12h.01",
        ),
        // Navegación
        "inicio" to listOf("M4 10.4 12 4l8 6.4V19a1.5 1.5 0 0 1-1.5 1.5H15v-5.2H9v5.2H5.5A1.5 1.5 0 0 1 4 19v-8.6Z"),
        "historial" to listOf("M3.8 12a8.2 8.2 0 1 0 2.5-5.9", "M3.6 4.4v3.9h3.9", "M12 7.8v4.5l3 1.9"),
        "resumen" to listOf("M4.5 4.5v13.8a1.2 1.2 0 0 0 1.2 1.2h13.8", "M8.2 15.2l3.4-4 3 2.6 4.4-5.6"),
        "categorias" to listOf(
            // cuatro rect de 6,6 con rx=1,9 en (4,4), (13.4,4), (4,13.4) y (13.4,13.4)
            "M5.9 4h2.8a1.9 1.9 0 0 1 1.9 1.9v2.8a1.9 1.9 0 0 1-1.9 1.9H5.9A1.9 1.9 0 0 1 4 8.7V5.9A1.9 1.9 0 0 1 5.9 4Z",
            "M15.3 4h2.8a1.9 1.9 0 0 1 1.9 1.9v2.8a1.9 1.9 0 0 1-1.9 1.9h-2.8a1.9 1.9 0 0 1-1.9-1.9V5.9A1.9 1.9 0 0 1 15.3 4Z",
            "M5.9 13.4h2.8a1.9 1.9 0 0 1 1.9 1.9v2.8a1.9 1.9 0 0 1-1.9 1.9H5.9A1.9 1.9 0 0 1 4 18.1v-2.8a1.9 1.9 0 0 1 1.9-1.9Z",
            "M15.3 13.4h2.8a1.9 1.9 0 0 1 1.9 1.9v2.8a1.9 1.9 0 0 1-1.9 1.9h-2.8a1.9 1.9 0 0 1-1.9-1.9v-2.8a1.9 1.9 0 0 1 1.9-1.9Z",
        ),
        // Acciones
        "mas" to listOf("M12 5v14M5 12h14"),
        "cerrar" to listOf("M6.5 6.5l11 11M17.5 6.5l-11 11"),
        "borrar" to listOf(
            "M9.2 5.5h10.3A1.5 1.5 0 0 1 21 7v10a1.5 1.5 0 0 1-1.5 1.5H9.2a1.5 1.5 0 0 1-1.1-.5L3 12l5.1-6a1.5 1.5 0 0 1 1.1-.5Z",
            "M12.6 9.6l4.8 4.8M17.4 9.6l-4.8 4.8",
        ),
        "check" to listOf("M5.5 12.5l4.2 4.2L18.5 8"),
        "calendario" to listOf(
            // rect x=4 y=5.5 width=16 height=15 rx=2.6
            "M6.6 5.5h10.8a2.6 2.6 0 0 1 2.6 2.6v9.8a2.6 2.6 0 0 1-2.6 2.6H6.6A2.6 2.6 0 0 1 4 17.9V8.1a2.6 2.6 0 0 1 2.6-2.6Z",
            "M4 10h16M8.5 3.5v4M15.5 3.5v4",
        ),
        // Flujo del dinero: la flecha que entra (ingreso) y la que sale (gasto)
        "entra" to listOf("M17 7 7 17M7 9.6V17h7.4"),
        "sale" to listOf("M7 17 17 7M9.6 7H17v7.4"),
        "senala" to listOf("M7 7l10 10M17 9.6V17H9.6"),
        // Estado
        "candado" to listOf(
            // rect x=5 y=10.5 width=14 height=10 rx=2.6
            "M7.6 10.5h8.8a2.6 2.6 0 0 1 2.6 2.6v4.8a2.6 2.6 0 0 1-2.6 2.6H7.6A2.6 2.6 0 0 1 5 17.9v-4.8a2.6 2.6 0 0 1 2.6-2.6Z",
            "M8.2 10.5V8a3.8 3.8 0 0 1 7.6 0v2.5",
            "M12 14.6v2",
        ),
        "aviso" to listOf(
            // circle cx=12 cy=12 r=8.5
            "M3.5 12a8.5 8.5 0 1 0 17 0a8.5 8.5 0 1 0-17 0Z",
            "M12 7.6v5.2M12 16.3h.01",
        ),
        "izq" to listOf("M14.5 6l-6 6 6 6"),
        "der" to listOf("M9.5 6l6 6-6 6"),
    )

    val mercado = icono("mercado")
    val transporte = icono("transporte")
    val servicios = icono("servicios")
    val salud = icono("salud")
    val ocio = icono("ocio")
    val otros = icono("otros")
    val inicio = icono("inicio")
    val historial = icono("historial")
    val resumen = icono("resumen")
    val categorias = icono("categorias")
    val mas = icono("mas")
    val cerrar = icono("cerrar")
    val borrar = icono("borrar")
    val check = icono("check")
    val calendario = icono("calendario")
    val entra = icono("entra")
    val sale = icono("sale")
    val senala = icono("senala")
    val candado = icono("candado")
    val aviso = icono("aviso")
    val izquierda = icono("izq")
    val derecha = icono("der")

    fun de(categoria: Categoria): ImageVector = when (categoria) {
        Categoria.MERCADO -> mercado
        Categoria.TRANSPORTE -> transporte
        Categoria.SERVICIOS -> servicios
        Categoria.SALUD -> salud
        Categoria.OCIO -> ocio
        Categoria.OTROS -> otros
    }

    private fun icono(nombre: String): ImageVector {
        val constructor = ImageVector.Builder(
            name = nombre,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        )
        trazos.getValue(nombre).forEach { trazo ->
            constructor.addPath(
                pathData = addPathNodes(trazo),
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
        return constructor.build()
    }
}
