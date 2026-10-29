package com.owito.bolsillo.dominio

import kotlinx.datetime.LocalDate
import kotlin.math.max
import kotlin.time.Instant

/**
 * Los movimientos de un día de Bogotá con lo que entró y lo que salió ese día (RF-05, HU-004).
 *
 * Las dos sumas van separadas y nunca se restan entre sí: un neto mezclaría el sueldo con el
 * mercado y un día de pago diría "+ $ 3.145.700" en vez de decir que se gastaron $ 54.300 (D-35).
 */
data class MovimientosDelDia(val fecha: LocalDate, val movimientos: List<Movimiento>) {
    val ingresos: Long = movimientos.filter { it.esIngreso }.sumOf { it.monto.pesos }
    val gastos: Long = movimientos.filter { it.esGasto }.sumOf { it.monto.pesos }
}

/**
 * Agrupa [movimientos] por su día en Bogotá (I-06), del día más reciente al más antiguo; dentro de
 * cada día, del movimiento más reciente al más antiguo. Cada movimiento queda en un solo día y las
 * sumas de los días dan exactamente las del conjunto (I-03).
 */
fun agruparPorDia(movimientos: List<Movimiento>): List<MovimientosDelDia> =
    movimientos
        .sortedWith(compareByDescending<Movimiento> { it.instante }.thenByDescending { it.id })
        .groupBy { it.instante.enBogota().date }
        .map { (fecha, delDia) -> MovimientosDelDia(fecha, delDia) }

/**
 * El gasto acumulado de un mes, día por día (RF-08, HU-007): [acumulados] tiene un valor por día,
 * del 1 al [ultimoDia], y el del día d es todo lo gastado del 1 al d, en pesos exactos (I-03). Los
 * ingresos no cuentan. El día de cada gasto es el de Bogotá (I-06).
 */
data class GastoAcumulado(val mes: Mes, val acumulados: List<Long>) {
    init {
        require(acumulados.size <= mes.dias()) { "El mes tiene ${mes.dias()} días; llegaron ${acumulados.size}" }
        require(acumulados.zipWithNext().all { (a, b) -> a <= b }) { "Un acumulado de gastos no baja" }
    }

    /** El último día de la serie: hoy en el mes actual, el último del mes en los anteriores. */
    val ultimoDia: Int get() = acumulados.size

    /** Lo gastado en el mes hasta [ultimoDia]: el último punto de la serie. */
    val total: Long get() = acumulados.lastOrNull() ?: 0L

    val sinGastos: Boolean get() = total == 0L

    /** Lo acumulado del día 1 al [dia], con [dia] entre 1 y [ultimoDia]. */
    fun hasta(dia: Int): Long {
        require(dia in 1..ultimoDia) { "El día va de 1 a $ultimoDia; llegó $dia" }
        return acumulados[dia - 1]
    }

    companion object {
        /**
         * La serie de [mes] vista en el instante [ahora]: un mes anterior al de [ahora] va completo,
         * el mes de [ahora] llega hasta hoy (en Bogotá) y uno posterior no tiene días.
         *
         * Si hay gastos con fecha posterior a ese día (el reloj del teléfono se atrasó), la serie se
         * alarga hasta el último de ellos: así el último punto siempre es el total de gastos del mes.
         */
        fun de(mes: Mes, movimientos: List<Movimiento>, ahora: Instant): GastoAcumulado {
            val porDia = LongArray(mes.dias())
            for (movimiento in movimientos) {
                if (movimiento.esGasto && mes.contiene(movimiento.instante)) {
                    porDia[movimiento.instante.enBogota().date.day - 1] += movimiento.monto.pesos
                }
            }
            val actual = Mes.de(ahora)
            val hastaHoy = when {
                mes < actual -> porDia.size
                mes == actual -> ahora.enBogota().date.day
                else -> 0
            }
            val dias = max(hastaHoy, porDia.indexOfLast { it > 0 } + 1)
            var suma = 0L
            return GastoAcumulado(mes, List(dias) { dia -> suma += porDia[dia]; suma })
        }
    }
}
