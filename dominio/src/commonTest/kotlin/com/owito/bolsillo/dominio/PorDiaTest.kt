package com.owito.bolsillo.dominio

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlin.time.Instant

/**
 * Los movimientos por día del Historial (RF-05, HU-004) y el gasto acumulado del Resumen (RF-08,
 * HU-007): casos con los bordes de Bogotá (I-06) y propiedades con datos generados (I-03).
 */
class PorDiaTest {

    private fun bogota(anio: Int, mes: Int, dia: Int, hora: Int, minuto: Int): Instant =
        LocalDateTime(anio, mes, dia, hora, minuto).toInstant(ZONA_BOGOTA)

    private var siguienteId = 0

    private fun gasto(pesos: Long, instante: Instant, categoria: Categoria = Categoria.OTROS) =
        Movimiento("g${siguienteId++}", TipoDeMovimiento.GASTO, Dinero(pesos), categoria, instante)

    private fun ingreso(pesos: Long, instante: Instant) =
        Movimiento("i${siguienteId++}", TipoDeMovimiento.INGRESO, Dinero(pesos), Categoria.OTROS, instante)

    private val octubre = Mes(2026, 10)
    private val noviembre = Mes(2026, 11)

    // ---------- Días del mes ----------

    @Test
    fun cadaMesTieneSusDias() {
        assertEquals(31, Mes(2026, 10).dias())
        assertEquals(30, Mes(2026, 11).dias())
        assertEquals(28, Mes(2026, 2).dias())
        assertEquals(29, Mes(2028, 2).dias())
        assertEquals(31, Mes(2026, 12).dias())
    }

    // ---------- Agrupar por día ----------

    @Test
    fun agrupaDelDiaMasRecienteAlMasAntiguoYDentroDelDiaTambien() {
        val temprano = gasto(54_300, bogota(2026, 10, 29, 9, 48))
        val tarde = gasto(18_500, bogota(2026, 10, 29, 13, 15))
        val antes = gasto(32_000, bogota(2026, 10, 28, 20, 30))
        val dias = agruparPorDia(listOf(antes, temprano, tarde))
        assertEquals(listOf(LocalDate(2026, 10, 29), LocalDate(2026, 10, 28)), dias.map { it.fecha })
        assertEquals(listOf(tarde, temprano), dias[0].movimientos)
        assertEquals(listOf(antes), dias[1].movimientos)
    }

    @Test
    fun elGastoDeLas1130PmDelUltimoDiaCaeEseDiaAunqueEnUtcYaSeaElSiguiente() {
        val noche = gasto(40_000, bogota(2026, 10, 31, 23, 30))
        // En UTC ya es 1 de noviembre.
        assertEquals(LocalDate(2026, 11, 1), noche.instante.toLocalDateTime(TimeZone.UTC).date)
        assertEquals(LocalDate(2026, 10, 31), agruparPorDia(listOf(noche)).single().fecha)
    }

    @Test
    fun elDiaSumaPorSeparadoLoQueEntroYLoQueSalio() {
        // Día de pago: entra el sueldo y sale el mercado. El total del día no es el neto (D-35).
        val dia = agruparPorDia(
            listOf(
                ingreso(3_200_000, bogota(2026, 10, 27, 8, 15)),
                gasto(54_300, bogota(2026, 10, 27, 13, 15)),
                gasto(23_700, bogota(2026, 10, 27, 18, 40)),
            ),
        ).single()
        assertEquals(3_200_000L, dia.ingresos)
        assertEquals(78_000L, dia.gastos)
    }

    @Test
    fun sinMovimientosNoHayDias() {
        assertTrue(agruparPorDia(emptyList()).isEmpty())
    }

    // ---------- Gasto acumulado ----------

    @Test
    fun laSerieDelMockupAcumulaDiaADiaYTerminaHoy() {
        // Los cinco puntos que nombra resumen.html: 86.200 el 1, 377.400 el 8, 645.200 el 15,
        // 876.200 el 22 y 1.427.800 el 29 (hoy).
        val gastos = listOf(
            gasto(86_200, bogota(2026, 10, 1, 12, 0)),
            gasto(291_200, bogota(2026, 10, 8, 12, 0)),
            gasto(267_800, bogota(2026, 10, 15, 12, 0)),
            gasto(231_000, bogota(2026, 10, 22, 12, 0)),
            gasto(551_600, bogota(2026, 10, 29, 9, 0)),
            ingreso(3_200_000, bogota(2026, 10, 27, 8, 15)),
        )
        val serie = GastoAcumulado.de(octubre, gastos, ahora = bogota(2026, 10, 29, 13, 20))
        assertEquals(29, serie.ultimoDia)
        assertEquals(listOf(86_200L, 377_400L, 645_200L, 876_200L, 1_427_800L), listOf(1, 8, 15, 22, 29).map(serie::hasta))
        assertEquals(1_427_800L, serie.total)
        assertEquals(86_200L, serie.hasta(7), "Los días sin gastos repiten lo acumulado")
    }

    @Test
    fun unMesAnteriorVaCompletoHastaSuUltimoDia() {
        val serie = GastoAcumulado.de(octubre, listOf(gasto(10_000, bogota(2026, 10, 3, 9, 0))), ahora = bogota(2026, 11, 2, 9, 0))
        assertEquals(31, serie.ultimoDia)
        assertEquals(10_000L, serie.total)
    }

    @Test
    fun elGastoDeLas1130PmDelUltimoDiaCaeEnEseDiaYEnEseMes() {
        // I-06 en la serie: el gasto de la última noche de octubre suma el 31 de octubre y no toca noviembre.
        val noche = gasto(40_000, bogota(2026, 10, 31, 23, 30))
        val ahora = bogota(2026, 11, 1, 10, 0)
        val deOctubre = GastoAcumulado.de(octubre, listOf(noche), ahora)
        assertEquals(0L, deOctubre.hasta(30))
        assertEquals(40_000L, deOctubre.hasta(31))
        val deNoviembre = GastoAcumulado.de(noviembre, listOf(noche), ahora)
        assertEquals(1, deNoviembre.ultimoDia)
        assertTrue(deNoviembre.sinGastos)
    }

    @Test
    fun unMesSinGastosDaUnaSerieEnCeroAunqueHayaIngresos() {
        val serie = GastoAcumulado.de(octubre, listOf(ingreso(3_200_000, bogota(2026, 10, 2, 8, 0))), ahora = bogota(2026, 10, 12, 8, 0))
        assertEquals(12, serie.ultimoDia)
        assertTrue(serie.sinGastos)
        assertTrue(serie.acumulados.all { it == 0L })
    }

    @Test
    fun unMesQueTodaviaNoEmpiezaNoTieneDias() {
        val serie = GastoAcumulado.de(noviembre, emptyList(), ahora = bogota(2026, 10, 29, 9, 0))
        assertEquals(0, serie.ultimoDia)
        assertEquals(0L, serie.total)
    }

    @Test
    fun siElRelojSeAtrasoLaSerieLlegaHastaElUltimoGastoParaQueCuadreElTotal() {
        val delFuturo = gasto(5_000, bogota(2026, 10, 20, 9, 0))
        val serie = GastoAcumulado.de(octubre, listOf(delFuturo), ahora = bogota(2026, 10, 18, 9, 0))
        assertEquals(20, serie.ultimoDia)
        assertEquals(5_000L, serie.total)
    }

    @Test
    fun unaSerieQueBajaOQuePasaDelMesNoExiste() {
        assertFailsWith<IllegalArgumentException> { GastoAcumulado(octubre, listOf(10L, 5L)) }
        assertFailsWith<IllegalArgumentException> { GastoAcumulado(noviembre, List(31) { 0L }) }
    }

    // ---------- Propiedades (semilla fija: una falla se reproduce igual) ----------

    private val semilla = 20261029
    private val casos = 400

    private fun generar(azar: Random): List<Movimiento> {
        val desde = Mes(2026, 9).inicio().toEpochMilliseconds()
        val hasta = noviembre.fin().toEpochMilliseconds()
        return List(azar.nextInt(0, 60)) { i ->
            Movimiento(
                id = "p$i",
                tipo = if (azar.nextInt(4) == 0) TipoDeMovimiento.INGRESO else TipoDeMovimiento.GASTO,
                monto = Dinero(azar.nextLong(1, 5_000_001)),
                categoria = Categoria.entries[azar.nextInt(Categoria.entries.size)],
                instante = Instant.fromEpochMilliseconds(azar.nextLong(desde, hasta)),
            )
        }
    }

    @Test
    fun cadaMovimientoQuedaEnUnSoloDiaYLasSumasCuadran() {
        val azar = Random(semilla)
        repeat(casos) {
            val movimientos = generar(azar)
            val dias = agruparPorDia(movimientos)
            assertEquals(movimientos.size, dias.sumOf { it.movimientos.size })
            assertEquals(movimientos.map { it.id }.toSet(), dias.flatMap { d -> d.movimientos.map { it.id } }.toSet())
            assertEquals(movimientos.filter { it.esGasto }.sumOf { it.monto.pesos }, dias.sumOf { it.gastos })
            assertEquals(movimientos.filter { it.esIngreso }.sumOf { it.monto.pesos }, dias.sumOf { it.ingresos })
            dias.forEach { dia -> assertTrue(dia.movimientos.all { it.instante.enBogota().date == dia.fecha }) }
            assertTrue(dias.zipWithNext().all { (a, b) -> a.fecha > b.fecha }, "Los días van del más reciente al más antiguo")
        }
    }

    @Test
    fun elUltimoPuntoDeLaSerieEsElTotalDeGastosDelMes() {
        val azar = Random(semilla)
        repeat(casos) {
            val movimientos = generar(azar)
            // "Ahora" en cualquier momento de octubre o noviembre.
            val ahora = Instant.fromEpochMilliseconds(azar.nextLong(octubre.inicio().toEpochMilliseconds(), noviembre.fin().toEpochMilliseconds()))
            for (mes in listOf(Mes(2026, 9), octubre, noviembre)) {
                val serie = GastoAcumulado.de(mes, movimientos, ahora)
                assertEquals(BalanceDelMes.de(mes, movimientos).gastos, serie.total, "Serie de $mes vista el $ahora")
                assertEquals(totalesPorCategoria(mes, movimientos).sumOf { it.total }, serie.total)
            }
        }
    }

    @Test
    fun cadaPasoDeLaSerieEsElGastoDeEseDiaEnBogota() {
        val azar = Random(semilla)
        repeat(casos) {
            val movimientos = generar(azar)
            val serie = GastoAcumulado.de(octubre, movimientos, ahora = noviembre.inicio())
            assertEquals(31, serie.ultimoDia)
            for (dia in 1..serie.ultimoDia) {
                val delDia = movimientos
                    .filter { it.esGasto && it.instante.enBogota().date == LocalDate(2026, 10, dia) }
                    .sumOf { it.monto.pesos }
                val anterior = if (dia == 1) 0L else serie.hasta(dia - 1)
                assertEquals(delDia, serie.hasta(dia) - anterior, "Día $dia")
            }
        }
    }
}
