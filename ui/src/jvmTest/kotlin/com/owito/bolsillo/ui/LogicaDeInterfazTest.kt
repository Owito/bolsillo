package com.owito.bolsillo.ui

import com.owito.bolsillo.dominio.Categoria
import com.owito.bolsillo.dominio.Dinero
import com.owito.bolsillo.dominio.Mes
import com.owito.bolsillo.dominio.Movimiento
import com.owito.bolsillo.dominio.Reloj
import com.owito.bolsillo.dominio.RepositorioDeMovimientosEnMemoria
import com.owito.bolsillo.dominio.TipoDeMovimiento
import com.owito.bolsillo.dominio.ZONA_BOGOTA
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

/**
 * El teclado del monto, la navegación propia, el formato de cifras y fechas y el mes elegido
 * (HU-004).
 */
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
    fun losPorcentajesEnterosYLosMontosHabladosSalenBien() {
        val nbsp = Formato.NBSP
        assertEquals("45$nbsp%", Formato.porcentajeEntero(450))
        assertEquals("38$nbsp%", Formato.porcentajeEntero(379))
        assertEquals("menos 120.000 pesos", Formato.pesosHablados(-120_000))
    }

    @Test
    fun elMesElegidoNoPasaDelActualYSinElegirSigueAlReloj() {
        // HU-004: un solo mes para toda la app; la flecha siguiente nunca lleva más allá del mes actual.
        var ahora = LocalDateTime(2026, 10, 29, 9, 0).toInstant(ZONA_BOGOTA)
        val estado = EstadoDeBolsillo(DependenciasDeBolsillo(RepositorioDeMovimientosEnMemoria(), Reloj { ahora }))
        val octubre = Mes(2026, 10)
        assertEquals(octubre, estado.mesElegido())
        estado.elegirMes(Mes(2026, 8))
        assertEquals(Mes(2026, 8), estado.mesElegido())
        estado.elegirMes(Mes(2026, 12))
        assertEquals(octubre, estado.mesElegido(), "Un mes posterior al actual vuelve al actual")
        // Sin elegir nada, el mes sigue al reloj: pasada la medianoche del 31 es noviembre.
        ahora = LocalDateTime(2026, 11, 1, 0, 5).toInstant(ZONA_BOGOTA)
        assertEquals(Mes(2026, 11), estado.mesElegido())
    }

    @Test
    fun registrarDesdeUnMesAnteriorVuelveAlActual() {
        val ahora = LocalDateTime(2026, 10, 29, 9, 0).toInstant(ZONA_BOGOTA)
        val estado = EstadoDeBolsillo(DependenciasDeBolsillo(RepositorioDeMovimientosEnMemoria(), Reloj { ahora }))
        estado.elegirMes(Mes(2026, 9))
        estado.registrar(TipoDeMovimiento.GASTO, Dinero(18_500), Categoria.TRANSPORTE)
        assertEquals(Mes(2026, 10), estado.mesElegido())
    }
}
