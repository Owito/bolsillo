package com.owito.bolsillo.dominio

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Instant

/**
 * I-03 como propiedades: con datos generados (semilla fija, así que una falla se reproduce igual),
 * el balance es ingresos menos gastos, la suma por categoría es el total de gastos y los
 * porcentajes suman exactamente 100,0.
 */
class PropiedadesDelDineroTest {

    private val semilla = 20261028
    private val casos = 500

    private val septiembre = Mes(2026, 9)
    private val octubre = Mes(2026, 10)
    private val noviembre = Mes(2026, 11)

    /** Movimientos repartidos entre septiembre y noviembre, con montos de 1 peso a 5 millones. */
    private fun generar(azar: Random): List<Movimiento> {
        val desde = septiembre.inicio().toEpochMilliseconds()
        val hasta = noviembre.fin().toEpochMilliseconds()
        return List(azar.nextInt(0, 60)) { i ->
            Movimiento(
                id = "p$i",
                tipo = if (azar.nextInt(4) == 0) TipoDeMovimiento.INGRESO else TipoDeMovimiento.GASTO,
                monto = Dinero(if (azar.nextBoolean()) azar.nextLong(1, 100_000) else azar.nextLong(1, 5_000_001)),
                categoria = Categoria.entries[azar.nextInt(Categoria.entries.size)],
                instante = Instant.fromEpochMilliseconds(azar.nextLong(desde, hasta)),
            )
        }
    }

    /** El mes calculado sin el dominio: el instante contra los bordes del intervalo. */
    private fun enMes(m: Movimiento, mes: Mes) = m.instante >= mes.inicio() && m.instante < mes.fin()

    @Test
    fun elBalanceEsIngresosMenosGastos() {
        val azar = Random(semilla)
        repeat(casos) {
            val movimientos = generar(azar)
            for (mes in listOf(septiembre, octubre, noviembre)) {
                val ingresos = movimientos.filter { it.esIngreso && enMes(it, mes) }.sumOf { it.monto.pesos }
                val gastos = movimientos.filter { it.esGasto && enMes(it, mes) }.sumOf { it.monto.pesos }
                val balance = BalanceDelMes.de(mes, movimientos)
                assertEquals(ingresos, balance.ingresos)
                assertEquals(gastos, balance.gastos)
                assertEquals(ingresos - gastos, balance.saldo)
            }
        }
    }

    @Test
    fun cadaMovimientoCuentaEnUnSoloMes() {
        val azar = Random(semilla)
        repeat(casos) {
            val movimientos = generar(azar)
            val meses = listOf(septiembre, octubre, noviembre)
            val suma = meses.sumOf { BalanceDelMes.de(it, movimientos).saldo }
            val directo = movimientos.sumOf { if (it.esIngreso) it.monto.pesos else -it.monto.pesos }
            assertEquals(directo, suma)
        }
    }

    @Test
    fun laSumaPorCategoriaEsElTotalDeGastos() {
        val azar = Random(semilla)
        repeat(casos) {
            val movimientos = generar(azar)
            for (mes in listOf(septiembre, octubre, noviembre)) {
                val totales = totalesPorCategoria(mes, movimientos)
                assertEquals(Categoria.entries.toSet(), totales.map { it.categoria }.toSet())
                assertEquals(BalanceDelMes.de(mes, movimientos).gastos, totales.sumOf { it.total })
            }
        }
    }

    @Test
    fun losPorcentajesSumanCienYCadaUnoQuedaAMenosDeUnaDecima() {
        val azar = Random(semilla)
        repeat(casos) {
            val movimientos = generar(azar)
            for (mes in listOf(septiembre, octubre, noviembre)) {
                val totales = totalesPorCategoria(mes, movimientos)
                val gastos = totales.sumOf { it.total }
                if (gastos == 0L) {
                    assertTrue(totales.all { it.decimas == 0 })
                } else {
                    assertEquals(1000, totales.sumOf { it.decimas }, "Los porcentajes deben sumar 100,0")
                    for (t in totales) {
                        // |décimas - cuota exacta| < 1, multiplicado por el total para no dividir.
                        val diferencia = t.decimas * gastos - t.total * 1000
                        assertTrue(diferencia > -gastos && diferencia < gastos, "Fuera de la cuota: $t de $gastos")
                    }
                }
            }
        }
    }

    @Test
    fun elRepartoSumaMilConCualquierCantidadDePartes() {
        val azar = Random(semilla)
        repeat(casos) {
            val valores = List(azar.nextInt(1, 12)) { azar.nextLong(0, 10_000_000) }
            val decimas = repartirEnDecimas(valores)
            if (valores.sum() == 0L) assertTrue(decimas.all { it == 0 }) else assertEquals(1000, decimas.sum())
        }
    }
}
