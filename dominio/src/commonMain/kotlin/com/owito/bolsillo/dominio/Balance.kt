package com.owito.bolsillo.dominio

/**
 * Ingresos, gastos y saldo de un mes (intención I-03). El saldo es exactamente la suma de los
 * ingresos menos la de los gastos, sin redondeos, y puede ser negativo.
 */
data class BalanceDelMes(val mes: Mes, val ingresos: Long, val gastos: Long) {
    val saldo: Long = ingresos - gastos

    val vacio: Boolean get() = ingresos == 0L && gastos == 0L

    companion object {
        /** El balance de [mes]; los movimientos de otros meses no cuentan. */
        fun de(mes: Mes, movimientos: List<Movimiento>): BalanceDelMes {
            var ingresos = 0L
            var gastos = 0L
            for (movimiento in movimientos) {
                if (!mes.contiene(movimiento.instante)) continue
                when (movimiento.tipo) {
                    TipoDeMovimiento.INGRESO -> ingresos += movimiento.monto.pesos
                    TipoDeMovimiento.GASTO -> gastos += movimiento.monto.pesos
                }
            }
            return BalanceDelMes(mes, ingresos, gastos)
        }
    }
}

/**
 * Lo gastado en una categoría durante el mes y su parte del total, en décimas de porcentaje
 * (379 es 37,9 %). Solo cuentan los gastos.
 */
data class TotalPorCategoria(val categoria: Categoria, val total: Long, val decimas: Int)

/**
 * Los gastos del mes repartidos en las seis categorías, de la que más lleva a la que menos (a
 * igual total, en el orden del sistema). Las categorías sin gastos aparecen con cero.
 *
 * Los porcentajes suman exactamente 100,0 cuando hay gastos: se reparten con el método de restos
 * mayores sobre décimas, así que nunca se ve un "99,9 %" o un "100,1 %" al pie de un resumen.
 */
fun totalesPorCategoria(mes: Mes, movimientos: List<Movimiento>): List<TotalPorCategoria> {
    val totales = LongArray(Categoria.entries.size)
    for (movimiento in movimientos) {
        if (movimiento.esGasto && mes.contiene(movimiento.instante)) {
            totales[movimiento.categoria.ordinal] += movimiento.monto.pesos
        }
    }
    val decimas = repartirEnDecimas(totales.toList())
    return Categoria.entries
        .map { TotalPorCategoria(it, totales[it.ordinal], decimas[it.ordinal]) }
        .sortedWith(compareByDescending<TotalPorCategoria> { it.total }.thenBy { it.categoria.ordinal })
}

/**
 * Reparte 1000 décimas (100,0 %) en proporción a [valores] con el método de restos mayores:
 * cada parte recibe el piso de su cuota exacta y las décimas que faltan van, una a una, a los
 * restos más grandes (a igual resto, al valor más grande y luego al que va primero).
 *
 * Si todos los valores son cero, todas las partes son cero. Cada parte queda a menos de una
 * décima de su cuota exacta.
 */
fun repartirEnDecimas(valores: List<Long>): List<Int> {
    require(valores.all { it >= 0 }) { "No se reparten valores negativos" }
    val total = valores.sum()
    if (total == 0L) return valores.map { 0 }
    val pisos = valores.map { (it * DECIMAS_DEL_TODO) / total }
    val restos = valores.map { (it * DECIMAS_DEL_TODO) % total }
    val faltan = (DECIMAS_DEL_TODO - pisos.sum()).toInt()
    val ganadores = valores.indices
        .sortedWith(
            compareByDescending<Int> { restos[it] }
                .thenByDescending { valores[it] }
                .thenBy { it },
        )
        .take(faltan)
        .toSet()
    return valores.indices.map { (pisos[it] + if (it in ganadores) 1 else 0).toInt() }
}

private const val DECIMAS_DEL_TODO = 1000L

/** Todo lo que las pantallas necesitan de un mes, ya calculado. */
data class ResumenDelMes(
    val mes: Mes,
    val balance: BalanceDelMes,
    val porCategoria: List<TotalPorCategoria>,
    /** Los movimientos del mes, del más reciente al más antiguo. */
    val movimientos: List<Movimiento>,
) {
    companion object {
        fun de(mes: Mes, movimientos: List<Movimiento>): ResumenDelMes {
            val delMes = movimientos
                .filter { mes.contiene(it.instante) }
                .sortedWith(compareByDescending<Movimiento> { it.instante }.thenByDescending { it.id })
            return ResumenDelMes(
                mes = mes,
                balance = BalanceDelMes.de(mes, delMes),
                porCategoria = totalesPorCategoria(mes, delMes),
                movimientos = delMes,
            )
        }
    }
}
