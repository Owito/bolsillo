package com.owito.bolsillo.ui

import com.owito.bolsillo.dominio.Movimiento
import com.owito.bolsillo.dominio.TipoDeMovimiento
import com.owito.bolsillo.dominio.enBogota
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

/**
 * Lo que la app dice de un movimiento ya registrado (HU-010): la hoja de detalle, Registro en modo
 * edición y las confirmaciones con Deshacer. En un solo lugar, como [TextosDeTope].
 */
object TextosDeMovimiento {
    /** Lo que el lector de pantalla dice que pasa al tocar una fila ("Toca dos veces para ver el detalle"). */
    const val VER_DETALLE = "ver el detalle"

    const val TITULO_DE_LA_HOJA = "Movimiento"

    /** Bajo el monto de la hoja, como en el wireframe del documento de diseño. */
    const val EXPLICACION = "Se puede cambiar el monto, el tipo o la categoría; la fecha se conserva."

    const val EDITAR = "Editar"
    const val BORRAR = "Borrar"

    /** La indicación sobre las categorías en modo edición (D-54). */
    const val AYUDA_EDICION = "Toca una categoría y queda guardado; la marcada es la de ahora"

    /** La marca de la categoría que tiene el movimiento que se edita. */
    const val ACTUAL = "Actual"

    const val DESHACER_REGISTRO = "Deshacer el registro"
    const val DESHACER_CAMBIOS = "Deshacer los cambios"
    const val DESHACER_BORRADO = "Deshacer el borrado"

    fun tipo(movimiento: Movimiento): String = if (movimiento.esIngreso) "Ingreso" else "Gasto"

    /** "Editar gasto" o "Editar ingreso": el título de Registro en modo edición. */
    fun tituloDeEdicion(tipo: TipoDeMovimiento): String =
        if (tipo == TipoDeMovimiento.GASTO) "Editar gasto" else "Editar ingreso"

    /** "gasto de $ 18.500 en Transporte". */
    private fun deQue(movimiento: Movimiento): String =
        tipo(movimiento).lowercase() + " de ${Formato.pesos(movimiento.monto.pesos)} en ${movimiento.categoria.nombre}"

    /** "Gasto de $ 18.500 en Transporte guardado.": la confirmación de un registro. */
    fun guardado(movimiento: Movimiento): String =
        tipo(movimiento) + " de ${Formato.pesos(movimiento.monto.pesos)} en ${movimiento.categoria.nombre} guardado."

    /** "Cambios guardados: gasto de $ 15.800 en Transporte.": la confirmación de una edición. */
    fun editado(movimiento: Movimiento): String = "Cambios guardados: ${deQue(movimiento)}."

    /** "Movimiento borrado: gasto de $ 18.500 en Transporte.": la confirmación de un borrado. */
    fun borrado(movimiento: Movimiento): String = "Movimiento borrado: ${deQue(movimiento)}."

    /** "Borrar el gasto de 18.500 pesos en Transporte": lo que oye el lector de pantalla en Borrar. */
    fun borrarHablado(movimiento: Movimiento): String =
        "Borrar el ${tipo(movimiento).lowercase()} de ${Formato.pesosHablados(movimiento.monto.pesos)} en ${movimiento.categoria.nombre}"

    /** "Editar el gasto de 18.500 pesos en Transporte". */
    fun editarHablado(movimiento: Movimiento): String =
        "Editar el ${tipo(movimiento).lowercase()} de ${Formato.pesosHablados(movimiento.monto.pesos)} en ${movimiento.categoria.nombre}"

    /**
     * "Gasto · hoy, jueves 29 de octubre, 9:48": el tipo y cuándo, bajo la categoría en la hoja. Ayer
     * dice "ayer"; un día más viejo, solo la fecha; otro año, también el año.
     */
    fun cuando(movimiento: Movimiento, hoy: LocalDate): String = tipo(movimiento) + " · " + fechaYHora(movimiento, hoy)

    /** "hoy, jueves 29 de octubre, 9:48". */
    fun fechaYHora(movimiento: Movimiento, hoy: LocalDate): String {
        val momento = movimiento.instante.enBogota()
        val fecha = momento.date
        val relativo = when (fecha) {
            hoy -> "hoy, "
            hoy.minus(DatePeriod(days = 1)) -> "ayer, "
            else -> ""
        }
        val anio = if (fecha.year != hoy.year) " de ${fecha.year}" else ""
        return relativo + Formato.fechaLarga(fecha) + anio + ", " + Formato.hora(momento)
    }

    /** "Hoy, 29 oct · 9:48" o "27 oct · 8:15": la fecha que muestra Registro en modo edición. */
    fun fechaCorta(movimiento: Movimiento, hoy: LocalDate): String {
        val momento = movimiento.instante.enBogota()
        val dia = Formato.diaYMesCorto(momento.date) + if (momento.date.year != hoy.year) " ${momento.date.year}" else ""
        return (if (momento.date == hoy) "Hoy, " else "") + dia + " · " + Formato.hora(momento)
    }
}
