package com.owito.bolsillo.dominio

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

/**
 * La zona de todos los cálculos por mes (intención I-06). Es fija a propósito: si dependiera de
 * la zona del teléfono, un gasto de las 11:30 p. m. del 31 se iría al mes siguiente en cuanto el
 * teléfono estuviera en otra zona, o en UTC.
 */
val ZONA_BOGOTA: TimeZone = TimeZone.of("America/Bogota")

/** La fecha y la hora de Bogotá en ese instante. */
fun Instant.enBogota(): LocalDateTime = toLocalDateTime(ZONA_BOGOTA)

/** Un mes calendario de Colombia: año y número de mes (1 a 12). */
data class Mes(val anio: Int, val numero: Int) : Comparable<Mes> {
    init {
        require(numero in 1..12) { "El mes va de 1 a 12; llegó $numero" }
    }

    fun siguiente(): Mes = if (numero == 12) Mes(anio + 1, 1) else Mes(anio, numero + 1)

    fun anterior(): Mes = if (numero == 1) Mes(anio - 1, 12) else Mes(anio, numero - 1)

    /** La medianoche del día 1 en Bogotá: el primer instante del mes. */
    fun inicio(): Instant = LocalDate(anio, numero, 1).atStartOfDayIn(ZONA_BOGOTA)

    /** El primer instante del mes siguiente: el mes es el intervalo `[inicio, fin)`. */
    fun fin(): Instant = siguiente().inicio()

    fun contiene(instante: Instant): Boolean = de(instante) == this

    /** Cuántos días tiene: 31 para octubre, 29 para febrero de un año bisiesto. */
    fun dias(): Int = LocalDate(anio, numero, 1).plus(DatePeriod(months = 1)).minus(DatePeriod(days = 1)).day

    override fun compareTo(other: Mes): Int = compareValuesBy(this, other, Mes::anio, Mes::numero)

    companion object {
        /** El mes de Bogotá al que pertenece ese instante. */
        fun de(instante: Instant): Mes {
            val fecha = instante.enBogota().date
            return Mes(fecha.year, fecha.month.number)
        }
    }
}
