package com.owito.bolsillo.ui

import com.owito.bolsillo.dominio.Categoria
import com.owito.bolsillo.dominio.Dinero
import com.owito.bolsillo.dominio.Mes
import com.owito.bolsillo.dominio.Movimiento
import com.owito.bolsillo.dominio.TipoDeMovimiento
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

/** El teclado del monto, la navegación propia y el formato de cifras y fechas. */
class LogicaDeInterfazTest {

    @Test
    fun elTecladoSoloAceptaPesosEnterosSinCerosALaIzquierda() {
        // HU-001: "el teclado del monto no permite decimales" (no hay tecla de coma).
        var monto = MontoEnEdicion()
        listOf("0", "000", "1", "8", "5", "000").forEach { monto = monto.tecla(it) }
        assertEquals("185000", monto.digitos)
        monto = monto.borrar().borrar()
        assertEquals(Dinero(1_850), monto.dinero)
        assertNull(MontoEnEdicion().dinero, "Sin monto no hay dinero")
        assertNull(MontoEnEdicion().tecla("0").tecla("000").dinero, "Ceros no son un monto")
    }

    @Test
    fun elTecladoNoPasaDeDoceDigitos() {
        var monto = MontoEnEdicion()
        repeat(4) { monto = monto.tecla("999") }
        assertEquals(12, monto.digitos.length)
        assertEquals(monto, monto.tecla("1"), "Un dígito de más no entra")
        assertEquals(monto, monto.tecla("000"))
        assertEquals(Dinero.MAXIMO, monto.pesos)
    }

    @Test
    fun elMontoEscritoDeUnaVezSeQuedaConLosDigitos() {
        assertEquals("18500", MontoEnEdicion.desdeTexto("$ 18.500").digitos)
        assertEquals("", MontoEnEdicion.desdeTexto("0,00").digitos)
        assertEquals(12, MontoEnEdicion.desdeTexto("1234567890123456").digitos.length)
    }

    @Test
    fun atrasDesdeRegistroVuelveYDesdeInicioDejaSalir() {
        val navegacion = Navegacion()
        assertFalse(navegacion.puedeVolver)
        navegacion.ir(Pantalla.HISTORIAL)
        navegacion.ir(Pantalla.REGISTRO)
        assertTrue(navegacion.volver())
        assertEquals(Pantalla.HISTORIAL, navegacion.actual)
        assertTrue(navegacion.volver())
        assertEquals(Pantalla.INICIO, navegacion.actual)
        assertFalse(navegacion.volver(), "Desde Inicio, Atrás es del sistema")
    }

    @Test
    fun lasSeccionesNoSeApilanEntreSi() {
        val navegacion = Navegacion()
        navegacion.ir(Pantalla.HISTORIAL)
        navegacion.ir(Pantalla.RESUMEN)
        navegacion.ir(Pantalla.CATEGORIAS)
        assertTrue(navegacion.volver())
        assertEquals(Pantalla.INICIO, navegacion.actual)
    }

    @Test
    fun losMontosSeEscribenComoEnLosMockups() {
        val nbsp = Formato.NBSP
        val menos = Formato.MENOS
        assertEquals("$${nbsp}1.054.700", Formato.pesos(1_054_700))
        assertEquals("$${nbsp}0", Formato.pesos(0))
        assertEquals("$menos$nbsp$${nbsp}120.000", Formato.pesos(-120_000))
        assertEquals("+$nbsp$${nbsp}3.200.000", Formato.ingresos(3_200_000))
        assertEquals("$menos$nbsp$${nbsp}2.145.300", Formato.gastos(2_145_300))
        assertEquals("37,9${nbsp}%", Formato.porcentaje(379))
        assertEquals("100,0${nbsp}%", Formato.porcentaje(1000))
        assertEquals("999.999.999.999", Formato.miles(Dinero.MAXIMO))
        val gasto = Movimiento("x", TipoDeMovimiento.GASTO, Dinero(84_500), Categoria.MERCADO, Instant.parse("2026-10-28T15:22:00Z"))
        assertEquals("$menos$nbsp$${nbsp}84.500", Formato.conSigno(gasto))
        assertEquals("Gasto de 84.500 pesos", Formato.hablado(gasto))
    }

    @Test
    fun lasFechasSeEscribenEnEspanol() {
        assertEquals("Octubre de 2026", Formato.mes(Mes(2026, 10)))
        assertEquals("Octubre 2026", Formato.mesYAnio(Mes(2026, 10)))
        assertEquals("noviembre de 2026", Formato.mesEnFrase(Mes(2026, 11)))
        val momento = LocalDateTime(2026, 10, 28, 7, 5)
        assertEquals("miércoles", Formato.diaDeLaSemana(momento.date))
        assertEquals("7:05", Formato.hora(momento))
        assertEquals("28 oct", Formato.diaYMesCorto(momento.date))
        assertEquals("miércoles 28 de octubre", Formato.fechaLarga(momento.date))
    }

    @Test
    fun losDiasSeTitulanComoEnLosMockups() {
        val hoy = LocalDate(2026, 10, 29)
        assertEquals("Hoy", Formato.tituloDeDia(hoy, hoy))
        assertEquals("Ayer", Formato.tituloDeDia(LocalDate(2026, 10, 28), hoy))
        assertEquals("Martes 27", Formato.tituloDeDia(LocalDate(2026, 10, 27), hoy))
        assertEquals("Hoy · jueves 29", Formato.tituloDeDia(hoy, hoy, conDia = true))
        assertEquals("Ayer · miércoles 28", Formato.tituloDeDia(LocalDate(2026, 10, 28), hoy, conDia = true))
        // Ayer también cruza el cambio de mes.
        assertEquals("Ayer", Formato.tituloDeDia(LocalDate(2026, 10, 31), LocalDate(2026, 11, 1)))
    }

    @Test
    fun losDiasDelMesYLosTotalesSalenBien() {
        assertEquals(31, Formato.diasDelMes(Mes(2026, 10)))
        assertEquals(30, Formato.diasDelMes(Mes(2026, 11)))
        assertEquals(28, Formato.diasDelMes(Mes(2026, 2)))
        assertEquals(29, Formato.diasDelMes(Mes(2028, 2)))
        val nbsp = Formato.NBSP
        assertEquals("45$nbsp%", Formato.porcentajeEntero(450))
        assertEquals("38$nbsp%", Formato.porcentajeEntero(379))
        assertEquals("+$nbsp$$nbsp" + "3.150.000", Formato.neto(3_150_000))
        assertEquals("${Formato.MENOS}$nbsp$$nbsp" + "72.800", Formato.neto(-72_800))
        assertEquals("$${nbsp}0", Formato.neto(0))
        assertEquals("menos 120.000 pesos", Formato.pesosHablados(-120_000))
    }
}
