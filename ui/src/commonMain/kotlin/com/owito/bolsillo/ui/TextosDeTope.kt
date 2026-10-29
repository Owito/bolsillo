package com.owito.bolsillo.ui

import com.owito.bolsillo.dominio.Categoria
import com.owito.bolsillo.dominio.EstadoDelTope

/**
 * Todo lo que la app dice de los topes (HU-006), en un solo lugar para que una prueba los revise.
 * Informan sin culpa: dicen cuánto se lleva y cuánto es el tope, nunca "te pasaste" ni "cuidado"
 * (Wendel, cap. 9: castigar hace abandonar; `cuenta-clara.md`, color `alerta`). El naranja acompaña;
 * el estado siempre va escrito.
 */
object TextosDeTope {
    /** La explicación de la hoja del tope, como en el wireframe del documento de diseño. */
    const val EXPLICACION = "Tope mensual. Al pasarlo, la app te avisa una vez; nunca te impide registrar."

    /** Lo que se dice si se toca "Guardar tope" sin un monto mayor que cero. */
    const val AVISO_MONTO = "El tope debe ser mayor que cero. Escríbelo con el teclado y toca Guardar tope."

    /** Bajo el selector, en un mes que ya terminó: no hay historia de topes, se compara con el de hoy. */
    const val COMPARADO_CON_HOY = "Comparado con los topes que tienes hoy."

    const val FIJAR = "Fijar tope"
    const val AJUSTAR = "Ajustar tope"
    const val GUARDAR = "Guardar tope"
    const val QUITAR = "Quitar tope"

    /** "Fijar tope de Servicios" o "Ajustar tope de Mercado": lo que oye el lector de pantalla. */
    fun accion(categoria: Categoria, tieneTope: Boolean): String =
        (if (tieneTope) AJUSTAR else FIJAR) + " de ${categoria.nombre}"

    /** "Tope de Mercado": el título de la hoja. */
    fun tituloDeLaHoja(categoria: Categoria): String = "Tope de ${categoria.nombre}"

    /** "Llevas $ 642.300 este mes", o "Gastaste $ 60.000 en septiembre" si el mes ya terminó. */
    fun loQueLleva(gastado: Long, esElActual: Boolean, cuando: String): String =
        (if (esElActual) "Llevas " else "Gastaste ") + Formato.pesos(gastado) + " " + cuando

    /** "Llevas $ 642.300 de $ 600.000", o "Gastaste ... de ..." en un mes que ya terminó. */
    fun llevasDe(estado: EstadoDelTope, esElActual: Boolean): String =
        (if (esElActual) "Llevas " else "Gastaste ") + Formato.pesos(estado.gastado) + " de " + Formato.pesos(estado.tope.monto.pesos)

    /** "$ 42.300 por encima del tope". */
    fun porEncima(estado: EstadoDelTope): String = Formato.pesos(estado.exceso) + " por encima del tope"

    /** "75 %": el porcentaje del tope que se lleva, mientras no se pasa. */
    fun porcentaje(estado: EstadoDelTope): String = "${estado.porcentaje}${Formato.NBSP}%"

    /** "Sin tope · $ 298.000 este mes". */
    fun sinTope(total: Long, cuando: String): String = "Sin tope · ${Formato.pesos(total)} $cuando"

    /** El aviso tras guardar el gasto que pasó el tope: "Mercado: llevas $ 642.300 de $ 600.000". */
    fun aviso(estado: EstadoDelTope): String =
        "${estado.categoria.nombre}: llevas ${Formato.pesos(estado.gastado)} de ${Formato.pesos(estado.tope.monto.pesos)}"

    /**
     * La tarjeta de una categoría con tope, como la oye el lector de pantalla: "Mercado: llevas 642.300
     * de 600.000 pesos, 42.300 pesos por encima del tope" o "Transporte: llevas 186.400 de 250.000
     * pesos, 75 % del tope".
     */
    fun hablado(estado: EstadoDelTope, esElActual: Boolean): String {
        val verbo = if (esElActual) "llevas" else "gastaste"
        val base = "${estado.categoria.nombre}: $verbo ${Formato.miles(estado.gastado)} de ${Formato.pesosHablados(estado.tope.monto.pesos)}"
        return if (estado.excedido) {
            "$base, ${Formato.pesosHablados(estado.exceso)} por encima del tope"
        } else {
            "$base, ${estado.porcentaje} % del tope"
        }
    }

    /** "Ocio: sin tope, 236.000 pesos este mes". */
    fun habladoSinTope(categoria: Categoria, total: Long, cuando: String): String =
        "${categoria.nombre}: sin tope, ${Formato.pesosHablados(total)} $cuando"
}
