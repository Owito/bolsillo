package com.owito.bolsillo.ui

import com.owito.bolsillo.dominio.Mes
import com.owito.bolsillo.dominio.Movimiento
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.number
import kotlin.math.abs

/**
 * Cómo se escriben los montos y las fechas en pantalla, igual que en los mockups: "$ 1.054.700",
 * "+ $ 3.200.000", "− $ 84.500". El signo menos es el carácter matemático U+2212 (no un guion) y
 * va unido a la cifra con espacios no separables, para que no se parta cuando el texto crece.
 */
object Formato {
    const val NBSP = ' '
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

    /** El monto de un movimiento con el signo de su tipo. */
    fun conSigno(movimiento: Movimiento): String =
        if (movimiento.esIngreso) ingresos(movimiento.monto.pesos) else gastos(movimiento.monto.pesos)

    /** Lo que lee un lector de pantalla: "Gasto de 84.500 pesos". */
    fun hablado(movimiento: Movimiento): String =
        (if (movimiento.esIngreso) "Ingreso" else "Gasto") + " de ${miles(movimiento.monto.pesos)} pesos"

    /** 379 décimas dan "37,9 %". */
    fun porcentaje(decimas: Int): String = "${decimas / 10},${decimas % 10}$NBSP%"

    /** "Octubre de 2026". */
    fun mes(mes: Mes): String = MESES[mes.numero - 1].replaceFirstChar { it.uppercase() } + " de ${mes.anio}"

    /** "octubre de 2026", para dentro de una frase. */
    fun mesEnFrase(mes: Mes): String = MESES[mes.numero - 1] + " de ${mes.anio}"

    /** "octubre", sin año. */
    fun nombreDelMes(mes: Mes): String = MESES[mes.numero - 1]

    fun diaDeLaSemana(fecha: LocalDate): String = DIAS[fecha.dayOfWeek.isoDayNumber - 1]

    /** "10:22" o "7:05". */
    fun hora(momento: LocalDateTime): String = "${momento.hour}:${momento.minute.toString().padStart(2, '0')}"

    /** La fecha y la hora del sello: "28.10.2026 10:22". */
    fun sello(momento: LocalDateTime): String {
        fun dos(n: Int) = n.toString().padStart(2, '0')
        val fecha = momento.date
        return "${dos(fecha.day)}.${dos(fecha.month.number)}.${fecha.year} ${dos(momento.hour)}:${dos(momento.minute)}"
    }
}
