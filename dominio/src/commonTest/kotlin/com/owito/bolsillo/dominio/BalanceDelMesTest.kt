package com.owito.bolsillo.dominio

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** I-03 con los escenarios de HU-001 y HU-003, y los números de los mockups. */
class BalanceDelMesTest {

    private val octubre = Mes(2026, 10)
    private var siguienteId = 0

    private fun mov(tipo: TipoDeMovimiento, pesos: Long, categoria: Categoria = Categoria.OTROS, dia: Int = 15) =
        Movimiento(
            id = "m${siguienteId++}",
            tipo = tipo,
            monto = Dinero(pesos),
            categoria = categoria,
            instante = LocalDateTime(2026, 10, dia, 12, 0).toInstant(ZONA_BOGOTA),
        )

    private fun gasto(pesos: Long, categoria: Categoria = Categoria.OTROS, dia: Int = 15) =
        mov(TipoDeMovimiento.GASTO, pesos, categoria, dia)

    private fun ingreso(pesos: Long, dia: Int = 15) = mov(TipoDeMovimiento.INGRESO, pesos, Categoria.OTROS, dia)

    /** Los gastos de octubre de los mockups: suman 2.145.300. */
    private fun gastosDelMockup() = listOf(
        gasto(812_400, Categoria.MERCADO),
        gasto(486_900, Categoria.SERVICIOS),
        gasto(318_000, Categoria.TRANSPORTE),
        gasto(236_000, Categoria.OCIO),
        gasto(150_000, Categoria.OTROS),
        gasto(142_000, Categoria.SALUD),
    )

    @Test
    fun muestraIngresosGastosYSaldoDelMes() {
        // HU-003: ingresos 3.200.000 y gastos 2.145.300 dan saldo 1.054.700.
        val balance = BalanceDelMes.de(octubre, gastosDelMockup() + ingreso(3_200_000))
        assertEquals(3_200_000L, balance.ingresos)
        assertEquals(2_145_300L, balance.gastos)
        assertEquals(1_054_700L, balance.saldo)
    }

    @Test
    fun unGastoSumaAlTotalDeGastosDelMes() {
        // HU-001: 2.145.300 más un gasto de 18.500 el 28 de octubre da 2.163.800.
        val antes = gastosDelMockup()
        assertEquals(2_145_300L, BalanceDelMes.de(octubre, antes).gastos)
        val despues = antes + gasto(18_500, Categoria.TRANSPORTE, dia = 28)
        assertEquals(2_163_800L, BalanceDelMes.de(octubre, despues).gastos)
    }

    @Test
    fun unMesSinMovimientosTieneSaldoCero() {
        val balance = BalanceDelMes.de(Mes(2026, 11), gastosDelMockup())
        assertEquals(0L, balance.saldo)
        assertTrue(balance.vacio)
    }

    @Test
    fun unSaldoNegativoConservaSuSigno() {
        val balance = BalanceDelMes.de(octubre, listOf(ingreso(500_000), gasto(620_000)))
        assertEquals(-120_000L, balance.saldo)
    }

    @Test
    fun losPorcentajesDelMockupSonLosQueSeVenEnPantalla() {
        val totales = totalesPorCategoria(octubre, gastosDelMockup() + ingreso(3_200_000))
        assertEquals(
            listOf(
                Categoria.MERCADO to 379,
                Categoria.SERVICIOS to 227,
                Categoria.TRANSPORTE to 148,
                Categoria.OCIO to 110,
                Categoria.OTROS to 70,
                Categoria.SALUD to 66,
            ),
            totales.map { it.categoria to it.decimas },
        )
        assertEquals(1000, totales.sumOf { it.decimas })
    }

    @Test
    fun lasCategoriasSinGastosAparecenEnCeroYLosIngresosNoCuentan() {
        val totales = totalesPorCategoria(octubre, listOf(gasto(10_000, Categoria.SALUD), ingreso(900_000)))
        assertEquals(6, totales.size)
        assertEquals(Categoria.SALUD, totales.first().categoria)
        assertEquals(1000, totales.first().decimas)
        assertTrue(totales.drop(1).all { it.total == 0L && it.decimas == 0 })
    }

    @Test
    fun sinGastosTodosLosPorcentajesSonCero() {
        assertEquals(listOf(0, 0, 0), repartirEnDecimas(listOf(0, 0, 0)))
    }

    @Test
    fun tresTerciosSumanCienYElEmpateSeLoLlevaElPrimero() {
        // 333,33... cada uno: sobra una décima y va a la primera parte.
        assertEquals(listOf(334, 333, 333), repartirEnDecimas(listOf(1, 1, 1)))
    }

    @Test
    fun elResumenOrdenaLosMovimientosDelMasRecienteAlMasAntiguo() {
        val primero = gasto(1_000, dia = 2)
        val ultimo = gasto(2_000, dia = 28)
        val resumen = ResumenDelMes.de(octubre, listOf(primero, ultimo))
        assertEquals(listOf(ultimo, primero), resumen.movimientos)
    }
}
