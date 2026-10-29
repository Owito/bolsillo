package com.owito.bolsillo.dominio

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Instant

/**
 * HU-010 con los topes de HU-006 (D-53): qué pasa con el aviso al editar o borrar un gasto. Bajar o
 * borrar un gasto que deja la categoría en su tope o por debajo reinicia el aviso del mes; si sigue por
 * encima, no se repite. Subir un gasto del mes actual que pasa el tope avisa una vez, como registrar.
 * Corregir un mes que ya terminó no avisa. Deshacer deja la constancia como estaba.
 */
class TopesAlCorregirTest {

    private fun bogota(mes: Int, dia: Int, hora: Int, minuto: Int): Instant =
        LocalDateTime(2026, mes, dia, hora, minuto).toInstant(ZONA_BOGOTA)

    private var ahora: Instant = bogota(10, 28, 10, 22)
    private val movimientos = RepositorioDeMovimientosEnMemoria()
    private val topes = RepositorioDeTopesEnMemoria(listOf(Tope(Categoria.OCIO, Dinero(200_000))))
    private var n = 0
    private val registrar = RegistrarMovimiento(movimientos, topes, Reloj { ahora }, GeneradorDeIds { "m${++n}" })
    private val corregir = CorregirMovimiento(movimientos, topes, Reloj { ahora })
    private val octubre = Mes(2026, 10)

    private fun gasto(pesos: Long, categoria: Categoria = Categoria.OCIO): Registro =
        registrar.registrar(TipoDeMovimiento.GASTO, Dinero(pesos), categoria)

    private fun editar(m: Movimiento, pesos: Long, categoria: Categoria = m.categoria, tipo: TipoDeMovimiento = m.tipo): Edicion =
        corregir.editar(m.id, tipo, Dinero(pesos), categoria)

    private fun gastadoEnOcio(): Long = EstadoDelTope.de(topes.de(Categoria.OCIO)!!, octubre, movimientos.todos()).gastado

    @Test
    fun bajarUnGastoHastaElTopeReiniciaElAvisoDelMes() {
        val grande = gasto(190_000).movimiento
        val elQuePaso = gasto(46_000)
        assertNotNull(elQuePaso.aviso)
        // Era 4.600, no 46.000: con 194.600 Ocio queda dentro del tope.
        val edicion = editar(elQuePaso.movimiento, 4_600)
        assertNull(edicion.aviso)
        assertNull(topes.avisoDe(Categoria.OCIO), "Volvió a quedar dentro: la constancia se retira")
        // El gasto que de verdad lo pasa avisa.
        assertNotNull(gasto(10_000).aviso)
        assertEquals(204_600L, gastadoEnOcio())
        // Llegar justo al tope también cuenta como dentro.
        editar(grande, 185_400)
        assertNull(topes.avisoDe(Categoria.OCIO), "200.000 de 200.000 no supera el tope")
    }

    @Test
    fun bajarUnGastoQueSigueEncimaDelTopeNoRepiteElAviso() {
        gasto(190_000)
        val elQuePaso = gasto(46_000)
        val constancia = topes.avisoDe(Categoria.OCIO)
        // 46.000 a 20.000: 210.000, todavía por encima.
        assertNull(editar(elQuePaso.movimiento, 20_000).aviso, "Ya se avisó este mes")
        assertEquals(constancia, topes.avisoDe(Categoria.OCIO))
        assertNull(gasto(5_000).aviso)
    }

    @Test
    fun borrarUnGastoQueDejaLaCategoriaDentroReiniciaElAviso() {
        val equivocado = gasto(190_000).movimiento
        assertNotNull(gasto(46_000).aviso)
        corregir.borrar(equivocado.id)
        assertEquals(46_000L, gastadoEnOcio())
        assertNull(topes.avisoDe(Categoria.OCIO))
        val siguiente = assertNotNull(gasto(160_000).aviso, "206.000 de 200.000: avisa otra vez")
        assertEquals(206_000L, siguiente.gastado)
    }

    @Test
    fun borrarUnGastoSinVolverAlTopeConservaLaConstancia() {
        gasto(150_000)
        val elQuePaso = gasto(60_000).movimiento
        val pequeno = gasto(30_000).movimiento
        val constancia = AvisoDado(octubre, elQuePaso.id)
        assertEquals(constancia, topes.avisoDe(Categoria.OCIO))
        corregir.borrar(pequeno.id)
        assertEquals(constancia, topes.avisoDe(Categoria.OCIO), "210.000: sigue por encima")
        corregir.borrar(elQuePaso.id)
        assertNull(topes.avisoDe(Categoria.OCIO), "150.000: dentro")
    }

    @Test
    fun subirUnGastoDelMesQuePasaElTopeAvisaUnaSolaVez() {
        gasto(190_000)
        val pequeno = gasto(5_000).movimiento
        // Era 46.000, no 5.000.
        val aviso = assertNotNull(editar(pequeno, 46_000).aviso)
        assertEquals(236_000L, aviso.gastado)
        assertEquals(AvisoDado(octubre, pequeno.id), topes.avisoDe(Categoria.OCIO))
        assertNull(editar(pequeno, 50_000).aviso, "Una vez por tope y por mes")
        assertNull(gasto(1_000).aviso)
    }

    @Test
    fun cambiarDeCategoriaAvisaEnLaNuevaYReiniciaLaDeAntes() {
        topes.guardar(Tope(Categoria.MERCADO, Dinero(50_000)), null)
        gasto(190_000)
        gasto(30_000, Categoria.MERCADO)
        val mal = gasto(46_000, Categoria.MERCADO)
        assertNotNull(mal.aviso, "Mercado llevaba 76.000 de 50.000")
        // Los 46.000 eran de Ocio.
        val edicion = editar(mal.movimiento, 46_000, Categoria.OCIO)
        assertEquals(Categoria.OCIO, assertNotNull(edicion.aviso).categoria)
        assertNull(topes.avisoDe(Categoria.MERCADO), "Mercado volvió a 30.000 de 50.000")
        assertEquals(AvisoDado(octubre, mal.movimiento.id), topes.avisoDe(Categoria.OCIO))
        assertEquals(setOf(Categoria.MERCADO, Categoria.OCIO), edicion.constancias.keys)
    }

    @Test
    fun unIngresoQuePasaAGastoYCruzaElTopeAvisa() {
        gasto(190_000)
        val ingreso = registrar.registrar(TipoDeMovimiento.INGRESO, Dinero(46_000), Categoria.OCIO).movimiento
        assertNull(topes.avisoDe(Categoria.OCIO))
        assertNotNull(editar(ingreso, 46_000, tipo = TipoDeMovimiento.GASTO).aviso)
        // Y un gasto que pasa a ingreso solo baja lo gastado: 190.000 de 200.000, se reinicia.
        assertNull(editar(ingreso, 46_000, tipo = TipoDeMovimiento.INGRESO).aviso)
        assertNull(topes.avisoDe(Categoria.OCIO))
    }

    @Test
    fun corregirUnMesQueYaTerminoNoAvisaNiTocaLaConstanciaDelActual() {
        val deOctubre = gasto(190_000).movimiento
        ahora = bogota(11, 3, 9, 0)
        val deNoviembre = gasto(210_000)
        val constanciaDeNoviembre = AvisoDado(Mes(2026, 11), deNoviembre.movimiento.id)
        assertEquals(constanciaDeNoviembre, topes.avisoDe(Categoria.OCIO))
        // En noviembre se corrige el gasto de octubre: 250.000 de 200.000 en un mes que ya terminó.
        assertNull(editar(deOctubre, 250_000).aviso)
        assertEquals(constanciaDeNoviembre, topes.avisoDe(Categoria.OCIO), "Noviembre no vuelve a avisar")
        assertNull(gasto(1_000).aviso)
        // Borrarlo tampoco toca la de noviembre.
        corregir.borrar(deOctubre.id)
        assertEquals(constanciaDeNoviembre, topes.avisoDe(Categoria.OCIO))
    }

    @Test
    fun deshacerLaEdicionODelBorradoDejaLaConstanciaComoEstaba() {
        gasto(190_000)
        val elQuePaso = gasto(46_000).movimiento
        val constancia = topes.avisoDe(Categoria.OCIO)

        val edicion = editar(elQuePaso, 4_600)
        assertNull(topes.avisoDe(Categoria.OCIO))
        corregir.deshacer(edicion)
        assertEquals(elQuePaso, movimientos.deId(elQuePaso.id))
        assertEquals(constancia, topes.avisoDe(Categoria.OCIO))

        val borrado = corregir.borrar(elQuePaso.id)
        assertNull(topes.avisoDe(Categoria.OCIO))
        corregir.deshacer(borrado)
        assertEquals(elQuePaso, movimientos.deId(elQuePaso.id))
        assertEquals(constancia, topes.avisoDe(Categoria.OCIO))
        assertNull(gasto(1_000).aviso, "Todo como antes: ya se había avisado en octubre")
    }

    @Test
    fun deshacerLaEdicionQueAvisoRetiraEseAviso() {
        gasto(190_000)
        val pequeno = gasto(5_000).movimiento
        val edicion = editar(pequeno, 46_000)
        assertNotNull(edicion.aviso)
        corregir.deshacer(edicion)
        assertNull(topes.avisoDe(Categoria.OCIO))
        assertNotNull(gasto(10_000).aviso, "205.000: el gasto que de verdad lo pasa avisa")
    }

    @Test
    fun corregirUnaCategoriaSinTopeNoAvisaNiGuardaConstancias() {
        val mercado = gasto(54_300, Categoria.MERCADO).movimiento
        val edicion = editar(mercado, Dinero.MAXIMO)
        assertNull(edicion.aviso)
        assertEquals(emptyMap(), edicion.constancias)
        assertNull(topes.de(Categoria.MERCADO))
    }
}
