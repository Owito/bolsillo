package com.owito.bolsillo.dominio

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

/**
 * HU-010, editar o borrar un movimiento (RF-09, D-28): primero un caso por escenario de la historia y
 * después lo que la edición conserva (identificador, instante, día y mes) y lo que deshacer devuelve.
 * El reloj está en el 29 de octubre de 2026 a las 9:48 de Bogotá.
 */
class CorregirMovimientoTest {

    private fun bogota(mes: Int, dia: Int, hora: Int, minuto: Int, nanos: Int = 0): Instant {
        val base = LocalDateTime(2026, mes, dia, hora, minuto).toInstant(ZONA_BOGOTA)
        return Instant.fromEpochSeconds(base.epochSeconds, nanos)
    }

    private val ahora = bogota(10, 29, 9, 48)
    private val octubre = Mes(2026, 10)
    private val repositorio = RepositorioDeMovimientosEnMemoria()
    private var n = 0
    private val registrar = RegistrarMovimiento(repositorio, RepositorioDeTopesEnMemoria(), Reloj { ahora }, GeneradorDeIds { "r${++n}" })
    private val corregir = CorregirMovimiento(repositorio, RepositorioDeTopesEnMemoria(), Reloj { ahora })
    private val consultar = ConsultarMes(repositorio)

    /** Un ingreso de 3.200.000 en octubre para que el saldo no sea solo gastos. */
    private val ingreso = Movimiento("sueldo", TipoDeMovimiento.INGRESO, Dinero(3_200_000), Categoria.OTROS, bogota(10, 1, 8, 0))

    // ---------- Escenarios de HU-010 ----------

    @Test
    fun corregirElMontoDeUnGasto() {
        repositorio.guardar(ingreso)
        // Dado que registré un gasto de $ 18.500 en Transporte hoy
        val gasto = registrar.registrar(TipoDeMovimiento.GASTO, Dinero(18_500), Categoria.TRANSPORTE).movimiento
        assertEquals(3_181_500L, consultar.de(octubre).balance.saldo)

        // Cuando abro ese movimiento y cambio el monto a $ 15.800
        val edicion = corregir.editar(gasto.id, gasto.tipo, Dinero(15_800), gasto.categoria)

        // Entonces el movimiento queda con $ 15.800 y el saldo del mes se recalcula
        assertEquals(gasto.copy(monto = Dinero(15_800)), repositorio.deId(gasto.id))
        assertEquals(edicion.despues, repositorio.deId(gasto.id))
        assertEquals(gasto, edicion.antes)
        assertEquals(15_800L, consultar.de(octubre).balance.gastos)
        assertEquals(3_184_200L, consultar.de(octubre).balance.saldo)
        assertEquals(2, repositorio.todos().size, "Corregir no crea ni quita movimientos")
    }

    @Test
    fun cambiarLaCategoriaOElTipo() {
        // Dado que registré un gasto en Otros que era de Mercado
        val gasto = registrar.registrar(TipoDeMovimiento.GASTO, Dinero(54_300), Categoria.OTROS).movimiento

        // Cuando abro el movimiento y elijo Mercado
        corregir.editar(gasto.id, gasto.tipo, gasto.monto, Categoria.MERCADO)

        // Entonces el movimiento queda en Mercado con su fecha y su monto originales
        val corregido = repositorio.deId(gasto.id)!!
        assertEquals(Categoria.MERCADO, corregido.categoria)
        assertEquals(gasto.instante, corregido.instante)
        assertEquals(gasto.monto, corregido.monto)
        val porCategoria = consultar.de(octubre).porCategoria.associate { it.categoria to it.total }
        assertEquals(54_300L, porCategoria[Categoria.MERCADO])
        assertEquals(0L, porCategoria[Categoria.OTROS])

        // Y el tipo: un gasto que era un ingreso pasa a sumar al saldo en vez de restarle.
        corregir.editar(gasto.id, TipoDeMovimiento.INGRESO, gasto.monto, Categoria.MERCADO)
        assertEquals(TipoDeMovimiento.INGRESO, repositorio.deId(gasto.id)!!.tipo)
        assertEquals(54_300L, consultar.de(octubre).balance.saldo)
        assertEquals(gasto.instante, repositorio.deId(gasto.id)!!.instante)
    }

    @Test
    fun borrarSinConfirmacionYConDeshacer() {
        repositorio.guardar(ingreso)
        // Dado que tengo un movimiento registrado por error
        val error = registrar.registrar(TipoDeMovimiento.GASTO, Dinero(460_000), Categoria.OCIO).movimiento
        assertEquals(2_740_000L, consultar.de(octubre).balance.saldo)

        // Cuando lo borro (una sola llamada: no hay un paso de confirmación)
        val borrado = corregir.borrar(error.id)

        // Entonces desaparece del historial, el saldo se recalcula y queda lo necesario para deshacer
        assertNull(repositorio.deId(error.id))
        assertEquals(listOf(ingreso), consultar.de(octubre).movimientos)
        assertEquals(3_200_000L, consultar.de(octubre).balance.saldo)
        assertEquals(error, borrado.antes)
    }

    @Test
    fun deshacerUnBorrado() {
        repositorio.guardar(ingreso)
        val gasto = Movimiento("g1", TipoDeMovimiento.GASTO, Dinero(18_500), Categoria.TRANSPORTE, bogota(10, 28, 10, 22, 123_456_789))
        repositorio.guardar(gasto)
        val antes = repositorio.todos()
        // Dado que acabo de borrar un movimiento
        val borrado = corregir.borrar(gasto.id)

        // Cuando toco Deshacer en el aviso
        corregir.deshacer(borrado)

        // Entonces el movimiento vuelve con el mismo monto, categoría, tipo y fecha (y el mismo identificador)
        val devuelto = repositorio.deId(gasto.id)
        assertEquals(gasto, devuelto)
        assertEquals(123_456_789, devuelto!!.instante.nanosecondsOfSecond)
        assertEquals(antes, repositorio.todos())
    }

    @Test
    fun laEdicionRespetaLasReglasDelDinero() {
        val gasto = registrar.registrar(TipoDeMovimiento.GASTO, Dinero(18_500), Categoria.TRANSPORTE).movimiento
        // Dado que estoy editando un movimiento
        // Cuando dejo el monto en cero: no hay Dinero que pasarle a editar (I-03)
        assertNull(Dinero.siEsValido(0))
        assertNull(Dinero.siEsValido(-15_800))
        assertFailsWith<IllegalArgumentException> { corregir.editar(gasto.id, gasto.tipo, Dinero(0), gasto.categoria) }
        // Entonces no se guarda: el movimiento sigue como estaba
        assertEquals(gasto, repositorio.deId(gasto.id))
        assertEquals(18_500L, consultar.de(octubre).balance.gastos)
    }

    // ---------- Lo que la edición conserva ----------

    @Test
    fun editarConservaElIdentificadorYElInstanteExacto() {
        val gasto = Movimiento("g1", TipoDeMovimiento.GASTO, Dinero(18_500), Categoria.TRANSPORTE, bogota(10, 3, 9, 45, 999_999_999))
        repositorio.guardar(gasto)
        val edicion = corregir.editar("g1", TipoDeMovimiento.INGRESO, Dinero(1), Categoria.SALUD)
        assertEquals(Movimiento("g1", TipoDeMovimiento.INGRESO, Dinero(1), Categoria.SALUD, gasto.instante), edicion.despues)
        assertEquals(edicion.despues, repositorio.deId("g1"))
        assertEquals(1, repositorio.todos().size)
    }

    @Test
    fun elMovimientoEditadoSigueEnSuDiaYSuMesDeBogota() {
        // El de las 11:30 p. m. del 31 de octubre es de octubre en Bogotá (en UTC ya es 1 de noviembre).
        val noche = Movimiento("noche", TipoDeMovimiento.GASTO, Dinero(40_000), Categoria.OCIO, bogota(10, 31, 23, 30))
        repositorio.guardar(noche)
        corregir.editar("noche", TipoDeMovimiento.GASTO, Dinero(45_000), Categoria.OCIO)
        assertEquals(45_000L, consultar.de(octubre).balance.gastos)
        assertTrue(consultar.de(Mes(2026, 11)).movimientos.isEmpty())
        assertEquals(31, agruparPorDia(consultar.de(octubre).movimientos).single().fecha.day)
    }

    @Test
    fun deshacerUnaEdicionDevuelveElMovimientoIdentico() {
        val gasto = registrar.registrar(TipoDeMovimiento.GASTO, Dinero(18_500), Categoria.TRANSPORTE).movimiento
        val edicion = corregir.editar(gasto.id, TipoDeMovimiento.INGRESO, Dinero(15_800), Categoria.MERCADO)
        corregir.deshacer(edicion)
        assertEquals(gasto, repositorio.deId(gasto.id))
        assertEquals(listOf(gasto), repositorio.todos())
    }

    @Test
    fun guardarSinCambiosNoEscribeNada() {
        val gasto = registrar.registrar(TipoDeMovimiento.GASTO, Dinero(18_500), Categoria.TRANSPORTE).movimiento
        val edicion = corregir.editar(gasto.id, gasto.tipo, gasto.monto, gasto.categoria)
        assertTrue(edicion.sinCambios)
        assertNull(edicion.aviso)
        assertEquals(listOf(gasto), repositorio.todos())
        corregir.deshacer(edicion)
        assertEquals(listOf(gasto), repositorio.todos())
        assertFalse(corregir.editar(gasto.id, gasto.tipo, Dinero(18_501), gasto.categoria).sinCambios)
    }

    @Test
    fun corregirUnMovimientoQueNoExisteEsUnErrorYNoCreaNada() {
        assertFailsWith<NoSuchElementException> { corregir.editar("no-existe", TipoDeMovimiento.GASTO, Dinero(1), Categoria.OTROS) }
        assertFailsWith<NoSuchElementException> { corregir.borrar("no-existe") }
        assertTrue(repositorio.todos().isEmpty())
        assertFailsWith<IllegalArgumentException> { repositorio.actualizar(ingreso) }
        assertTrue(repositorio.todos().isEmpty())
    }
}
