package com.owito.bolsillo.dominio

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RegistrarMovimientoTest {

    private val ahora = LocalDateTime(2026, 10, 28, 10, 22).toInstant(ZONA_BOGOTA)
    private val repositorio = RepositorioDeMovimientosEnMemoria()
    private var contador = 0
    private val registrar = RegistrarMovimiento(repositorio, RepositorioDeTopesEnMemoria(), Reloj { ahora }, GeneradorDeIds { "id-${++contador}" })

    @Test
    fun registraUnGastoConElInstanteDelRelojYLoGuarda() {
        val movimiento = registrar.registrar(TipoDeMovimiento.GASTO, Dinero(18_500), Categoria.TRANSPORTE).movimiento
        assertEquals(Movimiento("id-1", TipoDeMovimiento.GASTO, Dinero(18_500), Categoria.TRANSPORTE, ahora), movimiento)
        assertEquals(listOf(movimiento), repositorio.todos())
    }

    @Test
    fun elGastoRegistradoCambiaElBalanceDelMes() {
        val consultar = ConsultarMes(repositorio)
        assertTrue(consultar.de(Mes(2026, 10)).balance.vacio)
        registrar.registrar(TipoDeMovimiento.GASTO, Dinero(18_500), Categoria.TRANSPORTE)
        assertEquals(-18_500L, consultar.de(Mes(2026, 10)).balance.saldo)
    }

    @Test
    fun deshacerBorraElMovimientoRecienRegistrado() {
        val movimiento = registrar.registrar(TipoDeMovimiento.INGRESO, Dinero(3_200_000), Categoria.OTROS).movimiento
        registrar.deshacer(movimiento)
        assertTrue(repositorio.todos().isEmpty())
        assertNull(repositorio.masReciente())
    }

    @Test
    fun unIdentificadorRepetidoEsUnError() {
        val repetido = RegistrarMovimiento(repositorio, RepositorioDeTopesEnMemoria(), Reloj { ahora }, GeneradorDeIds { "mismo" })
        repetido.registrar(TipoDeMovimiento.GASTO, Dinero(1), Categoria.OTROS)
        assertFailsWith<IllegalArgumentException> {
            repetido.registrar(TipoDeMovimiento.GASTO, Dinero(2), Categoria.OTROS)
        }
    }

    @Test
    fun losSlugsDeLasCategoriasSonEstablesYUnicos() {
        assertEquals(
            listOf("mercado", "transporte", "servicios", "salud", "ocio", "otros"),
            Categoria.entries.map { it.slug },
        )
        Categoria.entries.forEach { assertEquals(it, Categoria.desdeSlug(it.slug)) }
        assertNull(Categoria.desdeSlug("viajes"))
    }

    @Test
    fun elRelojDelSistemaVaAlMilisegundo() {
        val instante = Reloj.SISTEMA.ahora()
        assertEquals(0, instante.nanosecondsOfSecond % 1_000_000)
    }
}
