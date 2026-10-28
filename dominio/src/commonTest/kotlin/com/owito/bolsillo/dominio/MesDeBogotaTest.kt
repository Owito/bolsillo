package com.owito.bolsillo.dominio

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Instant

/** I-06: el mes de un movimiento se calcula en America/Bogota, no en UTC ni en la zona del teléfono. */
class MesDeBogotaTest {

    private fun bogota(anio: Int, mes: Int, dia: Int, hora: Int, minuto: Int): Instant =
        LocalDateTime(anio, mes, dia, hora, minuto).toInstant(ZONA_BOGOTA)

    @Test
    fun las1130PmDel31DeOctubreEnBogotaCaenEnOctubre() {
        val instante = bogota(2026, 10, 31, 23, 30)
        // En UTC ese instante ya es 1 de noviembre: si el cálculo usara UTC, caería en noviembre.
        assertEquals(Instant.parse("2026-11-01T04:30:00Z"), instante)
        assertEquals(11, instante.toLocalDateTime(TimeZone.UTC).month.number)
        assertEquals(Mes(2026, 10), Mes.de(instante))
    }

    @Test
    fun las1230AmDel1DeNoviembreEnBogotaCaenEnNoviembre() {
        val instante = bogota(2026, 11, 1, 0, 30)
        assertEquals(Instant.parse("2026-11-01T05:30:00Z"), instante)
        assertEquals(Mes(2026, 11), Mes.de(instante))
    }

    @Test
    fun elUltimoInstanteDeOctubreEsDeOctubreYElSiguienteDeNoviembre() {
        val octubre = Mes(2026, 10)
        val fin = octubre.fin()
        assertEquals(Instant.parse("2026-11-01T05:00:00Z"), fin)
        assertTrue(octubre.contiene(Instant.fromEpochMilliseconds(fin.toEpochMilliseconds() - 1)))
        assertFalse(octubre.contiene(fin))
        assertEquals(Mes(2026, 11), Mes.de(fin))
    }

    @Test
    fun elMesEmpiezaALaMedianocheDeBogota() {
        assertEquals(Instant.parse("2026-10-01T05:00:00Z"), Mes(2026, 10).inicio())
        assertEquals(Instant.parse("2027-01-01T05:00:00Z"), Mes(2026, 12).fin())
    }

    @Test
    fun diciembreSigueConEneroDelAnioSiguienteYAlReves() {
        assertEquals(Mes(2027, 1), Mes(2026, 12).siguiente())
        assertEquals(Mes(2026, 12), Mes(2027, 1).anterior())
        assertTrue(Mes(2026, 12) < Mes(2027, 1))
    }

    @Test
    fun elGastoDeLaUltimaNocheDelMesCuentaEnEseMesYNoEnElSiguiente() {
        // HU-003, escenario "un gasto de la última noche del mes cuenta en ese mes".
        val gasto = Movimiento("g", TipoDeMovimiento.GASTO, Dinero(40_000), Categoria.OCIO, bogota(2026, 10, 31, 23, 30))
        assertEquals(40_000L, BalanceDelMes.de(Mes(2026, 10), listOf(gasto)).gastos)
        assertEquals(0L, BalanceDelMes.de(Mes(2026, 11), listOf(gasto)).gastos)
    }
}
