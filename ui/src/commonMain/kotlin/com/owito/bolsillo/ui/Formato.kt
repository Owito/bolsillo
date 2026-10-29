package com.owito.bolsillo.ui

import com.owito.bolsillo.dominio.Mes
import com.owito.bolsillo.dominio.Movimiento
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlin.math.abs

/**
 * Cómo se escriben los montos y las fechas en pantalla, igual que en los mockups: "$ 1.772.200",
 * "+ $ 3.200.000", "− $ 54.300". El signo menos es el carácter matemático U+2212 (no un guion) y
 * va unido a la cifra con espacios no separables, para que no se parta cuando el texto crece.
 */
object Formato {
    const val NBSP = ' '
    const val MENOS = '−'

    private val MESES = listOf(
        "enero", "febrero", "marzo", "abril", "mayo", "junio",
        "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre",
    )
    private val DIAS = listOf("lunes", "martes", "miércoles", "jueves", "viernes", "sábado", "domingo")

    /** 1054700 da "1.054.700". */
    fun miles(valor: Long): String {
        require(valor >= 0) { "miles() recibe valores sin signo" }
        val digitos = valor.toString()
        val grupos = digitos.reversed().chunked(3).joinToString(".").reversed()
        return grupos
    }

    /** Un monto con su signo solo si es negativo: "$ 1.054.700" o "− $ 120.000". */
    fun pesos(valor: Long): String = (if (valor < 0) "$MENOS$NBSP" else "") + "$$NBSP" + miles(abs(valor))

    /** Total de ingresos: con + salvo que sea cero. */
    fun ingresos(valor: Long): String = if (valor == 0L) pesos(0) else "+$NBSP" + pesos(valor)

    /** Total de gastos: con − salvo que sea cero. */
    fun gastos(valor: Long): String = if (valor == 0L) pesos(0) else "$MENOS$NBSP" + pesos(valor)

    /** Una suma que puede ir a cualquier lado (el total de un día): + si entra, − si sale. */
    fun neto(valor: Long): String = if (valor >= 0) ingresos(valor) else gastos(-valor)

    /** El monto de un movimiento con el signo de su tipo. */
    fun conSigno(movimiento: Movimiento): String =
        if (movimiento.esIngreso) ingresos(movimiento.monto.pesos) else gastos(movimiento.monto.pesos)

    /** Lo que lee un lector de pantalla: "Gasto de 84.500 pesos". */
    fun hablado(movimiento: Movimiento): String =
        (if (movimiento.esIngreso) "Ingreso" else "Gasto") + " de ${miles(movimiento.monto.pesos)} pesos"

    /** Un monto leído en voz alta: "1.772.200 pesos" o "menos 120.000 pesos". */
    fun pesosHablados(valor: Long): String = (if (valor < 0) "menos " else "") + "${miles(abs(valor))} pesos"

    /** 379 décimas dan "37,9 %". */
    fun porcentaje(decimas: Int): String = "${decimas / 10},${decimas % 10}$NBSP%"

    /** 379 décimas dan "38 %": para los títulos que concluyen. */
    fun porcentajeEntero(decimas: Int): String = "${(decimas + 5) / 10}$NBSP%"

    /** "Octubre de 2026". */
    fun mes(mes: Mes): String = nombreDelMes(mes).replaceFirstChar { it.uppercase() } + " de ${mes.anio}"

    /** "Octubre 2026", como en las cabeceras de los mockups. */
    fun mesYAnio(mes: Mes): String = nombreDelMes(mes).replaceFirstChar { it.uppercase() } + " ${mes.anio}"

    /** "octubre de 2026", para dentro de una frase. */
    fun mesEnFrase(mes: Mes): String = MESES[mes.numero - 1] + " de ${mes.anio}"

    /** "octubre", sin año. */
    fun nombreDelMes(mes: Mes): String = MESES[mes.numero - 1]

    fun diaDeLaSemana(fecha: LocalDate): String = DIAS[fecha.dayOfWeek.isoDayNumber - 1]

    /** "29 oct": la fecha corta del registro. */
    fun diaYMesCorto(fecha: LocalDate): String = "${fecha.day} ${MESES[fecha.month.number - 1].take(3)}"

    /** "jueves 29 de octubre": la fecha completa para el lector de pantalla. */
    fun fechaLarga(fecha: LocalDate): String = "${diaDeLaSemana(fecha)} ${fecha.day} de ${MESES[fecha.month.number - 1]}"

    /**
     * El título de un día en una lista de movimientos: "Hoy", "Ayer" o "Martes 27". Con [conDia],
     * Hoy y Ayer llevan además el día de la semana ("Hoy · jueves 29"), como en el Historial.
     */
    fun tituloDeDia(fecha: LocalDate, hoy: LocalDate, conDia: Boolean = false): String {
        val semana = "${diaDeLaSemana(fecha)} ${fecha.day}"
        return when (fecha) {
            hoy -> if (conDia) "Hoy · $semana" else "Hoy"
            hoy.minus(DatePeriod(days = 1)) -> if (conDia) "Ayer · $semana" else "Ayer"
            else -> semana.replaceFirstChar { it.uppercase() }
        }
    }

    /** "10:22" o "7:05". */
    fun hora(momento: LocalDateTime): String = "${momento.hour}:${momento.minute.toString().padStart(2, '0')}"

    /** Cuántos días tiene el mes: 31 para octubre, 29 para febrero de un año bisiesto. */
    fun diasDelMes(mes: Mes): Int =
        LocalDate(mes.anio, mes.numero, 1).plus(DatePeriod(months = 1)).minus(DatePeriod(days = 1)).day
}
