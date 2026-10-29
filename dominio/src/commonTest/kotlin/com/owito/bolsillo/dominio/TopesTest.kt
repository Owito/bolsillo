package com.owito.bolsillo.dominio

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

/**
 * HU-006, tope mensual por categoría que avisa sin bloquear (RF-07, I-04): primero un caso por
 * escenario de la historia, después la regla de avisar una sola vez por tope y por mes, y el estado
 * del tope como función pura.
 */
class TopesTest {

    private fun bogota(mes: Int, dia: Int, hora: Int, minuto: Int, anio: Int = 2026): Instant =
        LocalDateTime(anio, mes, dia, hora, minuto).toInstant(ZONA_BOGOTA)

    private var ahora: Instant = bogota(10, 28, 10, 22)
    private val movimientos = RepositorioDeMovimientosEnMemoria()
    private val topes = RepositorioDeTopesEnMemoria()
    private var contador = 0
    private val registrar = RegistrarMovimiento(movimientos, topes, Reloj { ahora }, GeneradorDeIds { "m${++contador}" })
    private val fijarTope = FijarTope(topes)

    private val octubre = Mes(2026, 10)
    private val noviembre = Mes(2026, 11)

    private fun gasto(pesos: Long, categoria: Categoria = Categoria.OCIO): Registro =
        registrar.registrar(TipoDeMovimiento.GASTO, Dinero(pesos), categoria)

    private fun estado(categoria: Categoria, mes: Mes): EstadoDelTope =
        EstadoDelTope.de(assertNotNull(topes.de(categoria)), mes, movimientos.todos())

    // ---------- Escenarios de HU-006 ----------
    // Antecedentes: la categoría Ocio tiene un tope mensual de 200.000 pesos.

    @Test
    fun avisaCuandoElGastoDelMesSuperaElTope() {
        fijarTope.fijar(Categoria.OCIO, Dinero(200_000))
        // Dado que en octubre de 2026 llevo 190.000 pesos en Ocio
        gasto(120_000)
        gasto(70_000)
        assertEquals(190_000L, estado(Categoria.OCIO, octubre).gastado)

        // Cuando registro un gasto de Ocio por 46.000 pesos
        val registro = gasto(46_000)

        // Entonces la app muestra que Ocio va en 236.000 de 200.000 pesos
        val aviso = assertNotNull(registro.aviso, "Pasar el tope devuelve el aviso")
        assertEquals(Categoria.OCIO, aviso.categoria)
        assertEquals(236_000L, aviso.gastado)
        assertEquals(Dinero(200_000), aviso.tope.monto)
        assertEquals(36_000L, aviso.exceso)
        assertEquals(octubre, aviso.mes)
    }

    @Test
    fun superarElTopeNuncaImpideRegistrar() {
        fijarTope.fijar(Categoria.OCIO, Dinero(200_000))
        // Dado que en octubre de 2026 ya superé el tope de Ocio
        gasto(236_000)
        assertTrue(estado(Categoria.OCIO, octubre).excedido)

        // Cuando registro otro gasto de Ocio
        val otro = gasto(15_000)

        // Entonces el gasto se guarda igual que cualquier otro
        assertEquals(otro.movimiento, movimientos.masReciente())
        assertEquals(2, movimientos.todos().size)
        assertEquals(251_000L, estado(Categoria.OCIO, octubre).gastado)
        assertEquals(-251_000L, ConsultarMes(movimientos).de(octubre).balance.saldo)
    }

    @Test
    fun elTopeSeCuentaPorMesCalendario() {
        fijarTope.fijar(Categoria.OCIO, Dinero(200_000))
        // Dado que superé el tope de Ocio en octubre de 2026 (el último, a las 11:30 p. m. del 31)
        gasto(190_000)
        ahora = bogota(10, 31, 23, 30)
        assertNotNull(gasto(46_000).aviso)

        // Cuando consulto Ocio el 1 de noviembre de 2026 sin gastos nuevos
        ahora = bogota(11, 1, 0, 5)
        val enNoviembre = estado(Categoria.OCIO, Mes.de(ahora))

        // Entonces Ocio va en 0 de 200.000 pesos
        assertEquals(noviembre, enNoviembre.mes)
        assertEquals(0L, enNoviembre.gastado)
        assertEquals(Dinero(200_000), enNoviembre.tope.monto)
        assertFalse(enNoviembre.excedido)
        // El gasto de las 11:30 p. m. del 31 cuenta en octubre, no en noviembre (I-06).
        assertEquals(236_000L, estado(Categoria.OCIO, octubre).gastado)
    }

    @Test
    fun unaCategoriaSinTopeNoAvisa() {
        fijarTope.fijar(Categoria.OCIO, Dinero(200_000))
        // Dado que la categoría Mercado no tiene tope
        assertNull(topes.de(Categoria.MERCADO))

        // Cuando registro gastos de Mercado por cualquier valor
        val registros = listOf(1L, 54_300L, 812_400L, Dinero.MAXIMO).map { gasto(it, Categoria.MERCADO) }

        // Entonces la app no muestra ningún aviso de tope para Mercado
        assertTrue(registros.all { it.aviso == null })
        assertEquals(4, movimientos.todos().size)
    }

    // ---------- Un solo aviso por tope y por mes ----------

    @Test
    fun tresGastosSeguidosPorEncimaDelTopeProducenUnSoloAviso() {
        fijarTope.fijar(Categoria.OCIO, Dinero(200_000))
        val registros = listOf(210_000L, 5_000L, 30_000L).map { gasto(it) }
        assertEquals(1, registros.count { it.aviso != null })
        assertNotNull(registros.first().aviso)
        assertEquals(3, movimientos.todos().size, "Los tres quedan guardados")
    }

    @Test
    fun laConstanciaDelAvisoEsLaDelMesYElGastoQueLoDio() {
        fijarTope.fijar(Categoria.OCIO, Dinero(200_000))
        gasto(150_000)
        val elQuePaso = gasto(60_000)
        assertEquals(AvisoDado(octubre, elQuePaso.movimiento.id), topes.avisoDe(Categoria.OCIO))
    }

    @Test
    fun llegarJustoAlTopeNoAvisaYElSiguientePesoSi() {
        fijarTope.fijar(Categoria.OCIO, Dinero(200_000))
        assertNull(gasto(200_000).aviso, "Llegar justo no supera el tope")
        assertFalse(estado(Categoria.OCIO, octubre).excedido)
        assertNotNull(gasto(1).aviso)
    }

    @Test
    fun losIngresosNoCuentanNiAvisan() {
        fijarTope.fijar(Categoria.OCIO, Dinero(200_000))
        val ingreso = registrar.registrar(TipoDeMovimiento.INGRESO, Dinero(500_000), Categoria.OCIO)
        assertNull(ingreso.aviso)
        assertEquals(0L, estado(Categoria.OCIO, octubre).gastado)
    }

    @Test
    fun elAvisoDeOctubreNoImpideElDeNoviembre() {
        fijarTope.fijar(Categoria.OCIO, Dinero(200_000))
        assertNotNull(gasto(250_000).aviso)
        ahora = bogota(11, 3, 9, 0)
        assertNull(gasto(150_000).aviso, "En noviembre lleva 150.000 de 200.000")
        assertNotNull(gasto(60_000).aviso, "Noviembre tiene su propio aviso")
        assertEquals(noviembre, topes.avisoDe(Categoria.OCIO)?.mes)
    }

    @Test
    fun quitarElTopeYVolverAFijarloReiniciaElAvisoDelMes() {
        fijarTope.fijar(Categoria.OCIO, Dinero(200_000))
        assertNotNull(gasto(210_000).aviso)
        fijarTope.quitar(Categoria.OCIO)
        assertNull(topes.de(Categoria.OCIO))
        assertNull(topes.avisoDe(Categoria.OCIO))
        assertNull(gasto(10_000).aviso, "Sin tope no hay aviso")

        fijarTope.fijar(Categoria.OCIO, Dinero(200_000))
        assertNotNull(gasto(1_000).aviso, "Con el tope fijado de nuevo, el gasto que lo pasa avisa otra vez")
    }

    @Test
    fun subirElTopeReiniciaElAvisoDelMes() {
        fijarTope.fijar(Categoria.OCIO, Dinero(200_000))
        assertNotNull(gasto(210_000).aviso)
        fijarTope.fijar(Categoria.OCIO, Dinero(300_000))
        assertNull(topes.avisoDe(Categoria.OCIO))
        assertNull(gasto(50_000).aviso, "260.000 de 300.000")
        assertNotNull(gasto(50_000).aviso, "310.000 de 300.000: pasa el tope nuevo")
    }

    @Test
    fun bajarElTopeODejarloIgualConservaLaConstancia() {
        fijarTope.fijar(Categoria.OCIO, Dinero(200_000))
        val primero = gasto(210_000)
        assertNotNull(primero.aviso)
        fijarTope.fijar(Categoria.OCIO, Dinero(200_000))
        fijarTope.fijar(Categoria.OCIO, Dinero(150_000))
        assertEquals(Dinero(150_000), topes.de(Categoria.OCIO)?.monto)
        assertEquals(AvisoDado(octubre, primero.movimiento.id), topes.avisoDe(Categoria.OCIO))
        assertNull(gasto(5_000).aviso, "Ya se avisó este mes")
        assertEquals(215_000L, estado(Categoria.OCIO, octubre).gastado)
    }

    @Test
    fun unTopeFijadoPorDebajoDeLoGastadoAvisaConElSiguienteGasto() {
        gasto(300_000)
        fijarTope.fijar(Categoria.OCIO, Dinero(250_000))
        assertTrue(estado(Categoria.OCIO, octubre).excedido)
        val siguiente = assertNotNull(gasto(20_000).aviso)
        assertEquals(320_000L, siguiente.gastado)
        assertNull(gasto(20_000).aviso)
    }

    @Test
    fun deshacerElGastoQueDioElAvisoRetiraLaConstancia() {
        fijarTope.fijar(Categoria.OCIO, Dinero(200_000))
        gasto(190_000)
        val equivocado = gasto(460_000)
        assertNotNull(equivocado.aviso)
        registrar.deshacer(equivocado.movimiento)
        assertNull(topes.avisoDe(Categoria.OCIO), "Deshacer deja todo como si el gasto no hubiera existido")
        assertEquals(Dinero(200_000), topes.de(Categoria.OCIO)?.monto, "El tope sigue")
        assertNotNull(gasto(46_000).aviso, "El gasto correcto avisa")
    }

    @Test
    fun deshacerUnGastoQueNoDioElAvisoLoConserva() {
        fijarTope.fijar(Categoria.OCIO, Dinero(200_000))
        val primero = gasto(210_000)
        val segundo = gasto(5_000)
        registrar.deshacer(segundo.movimiento)
        assertEquals(AvisoDado(octubre, primero.movimiento.id), topes.avisoDe(Categoria.OCIO))
    }

    @Test
    fun unaInstalacionNuevaNoTraeTopes() {
        assertTrue(RepositorioDeTopesEnMemoria().todos().isEmpty())
        Categoria.entries.forEach { assertNull(RepositorioDeTopesEnMemoria().de(it)) }
    }

    @Test
    fun elTopeEsElMismoCadaMesHastaQueSeCambie() {
        fijarTope.fijar(Categoria.MERCADO, Dinero(600_000))
        ahora = bogota(12, 15, 12, 0)
        assertEquals(Dinero(600_000), topes.de(Categoria.MERCADO)?.monto)
        assertEquals(listOf(Tope(Categoria.MERCADO, Dinero(600_000))), topes.todos())
    }

    // ---------- Estado del tope ----------

    @Test
    fun elEstadoDiceLoGastadoLoQueFaltaOLoQuePasaYElPorcentaje() {
        fun estadoCon(gastado: Long, tope: Long) = EstadoDelTope(Tope(Categoria.TRANSPORTE, Dinero(tope)), octubre, gastado)
        // Los números del mockup de Categorías.
        val transporte = estadoCon(186_400, 250_000)
        assertFalse(transporte.excedido)
        assertEquals(63_600L, transporte.restante)
        assertEquals(0L, transporte.exceso)
        assertEquals(75, transporte.porcentaje, "74,56 % redondea a 75")
        assertEquals(82, estadoCon(164_900, 200_000).porcentaje, "82,45 % redondea a 82")
        val mercado = estadoCon(642_300, 600_000)
        assertTrue(mercado.excedido)
        assertEquals(42_300L, mercado.exceso)
        assertEquals(0L, mercado.restante)
        assertEquals(107, mercado.porcentaje)
        // Sin llegar al tope no dice 100 %.
        assertEquals(99, estadoCon(199_999, 200_000).porcentaje)
        assertEquals(100, estadoCon(200_000, 200_000).porcentaje)
        assertEquals(0, estadoCon(0, 200_000).porcentaje)
        assertFailsWith<IllegalArgumentException> { estadoCon(-1, 200_000) }
    }

    @Test
    fun elEstadoSoloSumaLosGastosDeSuCategoriaYSuMes() {
        val tope = Tope(Categoria.OCIO, Dinero(200_000))
        val lista = listOf(
            Movimiento("a", TipoDeMovimiento.GASTO, Dinero(40_000), Categoria.OCIO, bogota(9, 30, 23, 30)),
            Movimiento("b", TipoDeMovimiento.GASTO, Dinero(46_000), Categoria.OCIO, bogota(10, 1, 0, 0)),
            Movimiento("c", TipoDeMovimiento.GASTO, Dinero(90_000), Categoria.MERCADO, bogota(10, 2, 9, 0)),
            Movimiento("d", TipoDeMovimiento.INGRESO, Dinero(500_000), Categoria.OCIO, bogota(10, 3, 9, 0)),
            Movimiento("e", TipoDeMovimiento.GASTO, Dinero(30_000), Categoria.OCIO, bogota(10, 31, 23, 59)),
            Movimiento("f", TipoDeMovimiento.GASTO, Dinero(1), Categoria.OCIO, bogota(11, 1, 0, 0)),
        )
        assertEquals(76_000L, EstadoDelTope.de(tope, octubre, lista).gastado)
        assertEquals(40_000L, EstadoDelTope.de(tope, Mes(2026, 9), lista).gastado)
        assertEquals(1L, EstadoDelTope.de(tope, noviembre, lista).gastado)
        val estados = estadosDeTopes(listOf(tope, Tope(Categoria.MERCADO, Dinero(50_000))), octubre, lista)
        assertEquals(setOf(Categoria.OCIO, Categoria.MERCADO), estados.keys)
        assertTrue(estados.getValue(Categoria.MERCADO).excedido)
    }
}
