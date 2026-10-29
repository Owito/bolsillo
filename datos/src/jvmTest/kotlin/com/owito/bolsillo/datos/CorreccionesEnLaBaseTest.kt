package com.owito.bolsillo.datos

import com.owito.bolsillo.dominio.Categoria
import com.owito.bolsillo.dominio.CorregirMovimiento
import com.owito.bolsillo.dominio.Dinero
import com.owito.bolsillo.dominio.FijarTope
import com.owito.bolsillo.dominio.GeneradorDeIds
import com.owito.bolsillo.dominio.Movimiento
import com.owito.bolsillo.dominio.RegistrarMovimiento
import com.owito.bolsillo.dominio.Reloj
import com.owito.bolsillo.dominio.RepositorioDeMovimientos
import com.owito.bolsillo.dominio.RepositorioDeMovimientosEnMemoria
import com.owito.bolsillo.dominio.TipoDeMovimiento
import com.owito.bolsillo.dominio.ZONA_BOGOTA
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toInstant
import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Instant

/**
 * HU-010 contra una base SQLite real en disco (I-01): lo editado se lee igual al reabrir, con el mismo
 * identificador y el mismo instante hasta el nanosegundo; lo borrado y deshecho vuelve idéntico; y Room
 * se comporta como el repositorio en memoria. Sin cambio de esquema: la base sigue en la versión 2.
 */
class CorreccionesEnLaBaseTest {

    private val carpeta: File = Files.createTempDirectory("bolsillo-correcciones").toFile()
    private val archivo = File(carpeta, BaseDeBolsillo.ARCHIVO)
    private val abiertas = mutableListOf<BaseDeBolsillo>()

    private fun abrir(): BaseDeBolsillo = abrirBaseDeBolsillo(archivo).also { abiertas += it }

    @AfterTest
    fun limpiar() {
        abiertas.forEach { it.close() }
        carpeta.deleteRecursively()
    }

    private fun bogota(mes: Int, dia: Int, hora: Int, minuto: Int, nanos: Int = 0): Instant {
        val base = LocalDateTime(2026, mes, dia, hora, minuto).toInstant(ZONA_BOGOTA)
        return Instant.fromEpochSeconds(base.epochSeconds, nanos)
    }

    private val ahora = bogota(10, 29, 9, 48)

    private fun corregir(base: BaseDeBolsillo) =
        CorregirMovimiento(RepositorioDeMovimientosRoom(base), RepositorioDeTopesRoom(base), Reloj { ahora })

    private fun cuatroMovimientos() = listOf(
        Movimiento("a1", TipoDeMovimiento.INGRESO, Dinero(3_200_000), Categoria.OTROS, bogota(10, 1, 0, 0)),
        Movimiento("a2", TipoDeMovimiento.GASTO, Dinero(812_400), Categoria.MERCADO, bogota(10, 3, 9, 45, 123_456_789)),
        Movimiento("a3", TipoDeMovimiento.GASTO, Dinero(18_500), Categoria.TRANSPORTE, bogota(10, 28, 10, 22, 999_999_999)),
        Movimiento("a4", TipoDeMovimiento.GASTO, Dinero(40_000), Categoria.OCIO, bogota(10, 31, 23, 30, 1)),
    )

    @Test
    fun loEditadoSeLeeIgualDespuesDeCerrarYReabrir() {
        val primera = abrir()
        cuatroMovimientos().forEach(RepositorioDeMovimientosRoom(primera)::guardar)
        corregir(primera).editar("a3", TipoDeMovimiento.GASTO, Dinero(15_800), Categoria.TRANSPORTE)
        corregir(primera).editar("a2", TipoDeMovimiento.INGRESO, Dinero(1), Categoria.SALUD)
        primera.close()

        val leidos = RepositorioDeMovimientosRoom(abrir()).todos()
        val esperados = cuatroMovimientos().map {
            when (it.id) {
                "a3" -> it.copy(monto = Dinero(15_800))
                "a2" -> it.copy(tipo = TipoDeMovimiento.INGRESO, monto = Dinero(1), categoria = Categoria.SALUD)
                else -> it
            }
        }.sortedByDescending { it.instante }
        assertEquals(esperados, leidos)
        assertEquals(123_456_789, leidos.single { it.id == "a2" }.instante.nanosecondsOfSecond)
        assertEquals(999_999_999, leidos.single { it.id == "a3" }.instante.nanosecondsOfSecond)
    }

    @Test
    fun borrarYDeshacerDevuelveLaFilaIdenticaAunqueSeReabraEnMedio() {
        val primera = abrir()
        cuatroMovimientos().forEach(RepositorioDeMovimientosRoom(primera)::guardar)
        val antes = RepositorioDeMovimientosRoom(primera).todos()
        val borrado = corregir(primera).borrar("a3")
        primera.close()

        val segunda = abrir()
        assertNull(RepositorioDeMovimientosRoom(segunda).deId("a3"), "Lo borrado no vuelve solo al reabrir")
        assertEquals(3, RepositorioDeMovimientosRoom(segunda).todos().size)
        corregir(segunda).deshacer(borrado)
        segunda.close()

        assertEquals(antes, RepositorioDeMovimientosRoom(abrir()).todos())
    }

    @Test
    fun deshacerUnaEdicionDejaLaFilaComoEstaba() {
        val base = abrir()
        cuatroMovimientos().forEach(RepositorioDeMovimientosRoom(base)::guardar)
        val antes = RepositorioDeMovimientosRoom(base).todos()
        val edicion = corregir(base).editar("a4", TipoDeMovimiento.INGRESO, Dinero(Dinero.MAXIMO), Categoria.MERCADO)
        corregir(base).deshacer(edicion)
        assertEquals(antes, RepositorioDeMovimientosRoom(base).todos())
    }

    @Test
    fun actualizarYBuscarPorIdSeComportanComoEnMemoria() {
        val room = RepositorioDeMovimientosRoom(abrir())
        val memoria = RepositorioDeMovimientosEnMemoria()
        cuatroMovimientos().forEach { room.guardar(it); memoria.guardar(it) }
        val pasos: List<(RepositorioDeMovimientos) -> Unit> = listOf(
            { it.actualizar(it.deId("a2")!!.copy(monto = Dinero(54_300))) },
            { it.actualizar(it.deId("a1")!!.copy(tipo = TipoDeMovimiento.GASTO, categoria = Categoria.OCIO)) },
            { it.borrar("a4") },
        )
        pasos.forEach { paso ->
            paso(room)
            paso(memoria)
            assertEquals(memoria.todos(), room.todos())
            listOf("a1", "a2", "a3", "a4", "no-existe").forEach { assertEquals(memoria.deId(it), room.deId(it)) }
        }
    }

    @Test
    fun actualizarUnoQueNoExisteEsUnErrorYNoCreaNada() {
        val repositorio = RepositorioDeMovimientosRoom(abrir())
        cuatroMovimientos().take(2).forEach(repositorio::guardar)
        val nuevo = cuatroMovimientos()[2]
        assertFails { repositorio.actualizar(nuevo) }
        assertNull(repositorio.deId(nuevo.id))
        assertEquals(2, repositorio.todos().size)
    }

    @Test
    fun elAvisoQueReiniciaUnaCorreccionSigueReiniciadoAlReabrir() {
        var n = 0
        val ids = GeneradorDeIds { "r${++n}" }
        val primera = abrir()
        FijarTope(RepositorioDeTopesRoom(primera)).fijar(Categoria.SERVICIOS, Dinero(100_000))
        val registrar = RegistrarMovimiento(RepositorioDeMovimientosRoom(primera), RepositorioDeTopesRoom(primera), Reloj { ahora }, ids)
        registrar.registrar(TipoDeMovimiento.GASTO, Dinero(98_000), Categoria.SERVICIOS)
        val elQuePaso = registrar.registrar(TipoDeMovimiento.GASTO, Dinero(5_000), Categoria.SERVICIOS)
        assertNotNull(elQuePaso.aviso)
        // Eran 1.000, no 5.000: 99.000 de 100.000, la constancia se retira.
        corregir(primera).editar(elQuePaso.movimiento.id, TipoDeMovimiento.GASTO, Dinero(1_000), Categoria.SERVICIOS)
        primera.close()

        val segunda = abrir()
        assertNull(RepositorioDeTopesRoom(segunda).avisoDe(Categoria.SERVICIOS))
        val otraVez = RegistrarMovimiento(RepositorioDeMovimientosRoom(segunda), RepositorioDeTopesRoom(segunda), Reloj { ahora }, ids)
        val aviso = assertNotNull(otraVez.registrar(TipoDeMovimiento.GASTO, Dinero(2_000), Categoria.SERVICIOS).aviso)
        assertEquals(101_000L, aviso.gastado)
    }
}
