package com.owito.bolsillo.datos

import com.owito.bolsillo.dominio.AvisoDado
import com.owito.bolsillo.dominio.Categoria
import com.owito.bolsillo.dominio.ConsultarMes
import com.owito.bolsillo.dominio.Dinero
import com.owito.bolsillo.dominio.FijarTope
import com.owito.bolsillo.dominio.GeneradorDeIds
import com.owito.bolsillo.dominio.Mes
import com.owito.bolsillo.dominio.Movimiento
import com.owito.bolsillo.dominio.RegistrarMovimiento
import com.owito.bolsillo.dominio.Reloj
import com.owito.bolsillo.dominio.RepositorioDeMovimientosEnMemoria
import com.owito.bolsillo.dominio.RepositorioDeTopesEnMemoria
import com.owito.bolsillo.dominio.TipoDeMovimiento
import com.owito.bolsillo.dominio.Tope
import com.owito.bolsillo.dominio.ZONA_BOGOTA
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toInstant
import java.io.File
import java.nio.file.Files
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

/**
 * I-01 contra una base SQLite real en disco, no contra un doble: lo que se quiere saber es si los
 * movimientos sobreviven al viaje por SQLite y a cerrar y reabrir el archivo.
 */
class PersistenciaTest {

    private val carpeta: File = Files.createTempDirectory("bolsillo-datos").toFile()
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

    /** Los diez movimientos de HU-008, con bordes de mes y nanosegundos para que nada se redondee. */
    private fun diezMovimientos() = listOf(
        Movimiento("a1", TipoDeMovimiento.INGRESO, Dinero(3_200_000), Categoria.OTROS, bogota(10, 1, 0, 0)),
        Movimiento("a2", TipoDeMovimiento.GASTO, Dinero(812_400), Categoria.MERCADO, bogota(10, 3, 9, 45, 123_456_789)),
        Movimiento("a3", TipoDeMovimiento.GASTO, Dinero(486_900), Categoria.SERVICIOS, bogota(10, 5, 12, 30)),
        Movimiento("a4", TipoDeMovimiento.GASTO, Dinero(318_000), Categoria.TRANSPORTE, bogota(10, 9, 7, 5, 1)),
        Movimiento("a5", TipoDeMovimiento.GASTO, Dinero(236_000), Categoria.OCIO, bogota(10, 12, 16, 10)),
        Movimiento("a6", TipoDeMovimiento.GASTO, Dinero(150_000), Categoria.OTROS, bogota(10, 20, 21, 5)),
        Movimiento("a7", TipoDeMovimiento.GASTO, Dinero(142_000), Categoria.SALUD, bogota(10, 26, 19, 30)),
        Movimiento("a8", TipoDeMovimiento.GASTO, Dinero(18_500), Categoria.TRANSPORTE, bogota(10, 28, 10, 22, 999_999_999)),
        Movimiento("a9", TipoDeMovimiento.GASTO, Dinero(40_000), Categoria.OCIO, bogota(10, 31, 23, 30)),
        Movimiento("a10", TipoDeMovimiento.GASTO, Dinero(1), Categoria.MERCADO, bogota(11, 1, 0, 30)),
    )

    @Test
    fun loGuardadoSeLeeIgualDespuesDeCerrarYReabrirLaBase() {
        val movimientos = diezMovimientos()
        val primera = abrir()
        val repositorio = RepositorioDeMovimientosRoom(primera)
        movimientos.shuffled(Random(7)).forEach(repositorio::guardar)
        val antes = repositorio.todos()
        primera.close()

        val segunda = RepositorioDeMovimientosRoom(abrir())
        val despues = segunda.todos()
        assertEquals(10, despues.size)
        assertEquals(antes, despues)
        assertEquals(movimientos.sortedByDescending { it.instante }, despues)
    }

    @Test
    fun elBalanceDelMesEsElMismoDespuesDeReabrir() {
        val primera = abrir()
        diezMovimientos().forEach(RepositorioDeMovimientosRoom(primera)::guardar)
        val octubreAntes = ConsultarMes(RepositorioDeMovimientosRoom(primera)).de(Mes(2026, 10))
        primera.close()

        val octubre = ConsultarMes(RepositorioDeMovimientosRoom(abrir())).de(Mes(2026, 10))
        assertEquals(octubreAntes, octubre)
        assertEquals(3_200_000L, octubre.balance.ingresos)
        // Los seis del mockup (2.145.300) más 18.500 y los 40.000 de la última noche de octubre.
        assertEquals(2_203_800L, octubre.balance.gastos)
        assertEquals(9, octubre.movimientos.size)
    }

    @Test
    fun cientosDeMovimientosGeneradosSobrevivenAlCierre() {
        val azar = Random(20261028)
        val desde = Mes(2026, 1).inicio().epochSeconds
        val hasta = Mes(2026, 12).fin().epochSeconds
        val movimientos = List(300) { i ->
            Movimiento(
                id = "g$i",
                tipo = TipoDeMovimiento.entries[azar.nextInt(2)],
                monto = Dinero(azar.nextLong(1, Dinero.MAXIMO + 1)),
                categoria = Categoria.entries[azar.nextInt(Categoria.entries.size)],
                instante = Instant.fromEpochSeconds(azar.nextLong(desde, hasta), azar.nextInt(0, 1_000_000_000)),
            )
        }
        val primera = abrir()
        movimientos.forEach(RepositorioDeMovimientosRoom(primera)::guardar)
        primera.close()

        val leidos = RepositorioDeMovimientosRoom(abrir()).todos()
        assertEquals(movimientos.sortedWith(compareByDescending<Movimiento> { it.instante }.thenByDescending { it.id }), leidos)
    }

    @Test
    fun seComportaComoElRepositorioEnMemoria() {
        // Contrato del puerto: las mismas operaciones dan los mismos resultados en Room y en memoria.
        val room = RepositorioDeMovimientosRoom(abrir())
        val memoria = RepositorioDeMovimientosEnMemoria()
        val movimientos = diezMovimientos()
        movimientos.forEach { room.guardar(it); memoria.guardar(it) }
        listOf("a3", "a10", "no-existe").forEach { room.borrar(it); memoria.borrar(it) }

        assertEquals(memoria.todos(), room.todos())
        assertEquals(memoria.masReciente(), room.masReciente())
        for (mes in listOf(Mes(2026, 9), Mes(2026, 10), Mes(2026, 11))) {
            assertEquals(memoria.entre(mes.inicio(), mes.fin()), room.entre(mes.inicio(), mes.fin()))
        }
        // Bordes con nanosegundos: [desde, hasta) incluye el primero y excluye el último.
        val desde = movimientos[1].instante
        val hasta = movimientos[7].instante
        assertEquals(memoria.entre(desde, hasta), room.entre(desde, hasta))
        assertTrue(room.entre(desde, hasta).any { it.id == "a2" })
        assertTrue(room.entre(desde, hasta).none { it.id == "a8" })
    }

    @Test
    fun unIdentificadorRepetidoNoReemplazaLoGuardado() {
        val repositorio = RepositorioDeMovimientosRoom(abrir())
        val original = diezMovimientos().first()
        repositorio.guardar(original)
        assertFails { repositorio.guardar(original.copy(monto = Dinero(1))) }
        assertEquals(listOf(original), repositorio.todos())
    }

    @Test
    fun unaBaseNuevaEstaVacia() {
        val repositorio = RepositorioDeMovimientosRoom(abrir())
        assertTrue(repositorio.todos().isEmpty())
        assertNull(repositorio.masReciente())
    }

    // ---------- Topes (HU-006) ----------

    @Test
    fun unaBaseNuevaNoTraeTopes() {
        val topes = RepositorioDeTopesRoom(abrir())
        assertTrue(topes.todos().isEmpty())
        Categoria.entries.forEach {
            assertNull(topes.de(it))
            assertNull(topes.avisoDe(it))
        }
    }

    @Test
    fun losTopesYSuConstanciaSobrevivenAlCierre() {
        val primera = abrir()
        val topes = RepositorioDeTopesRoom(primera)
        topes.guardar(Tope(Categoria.OCIO, Dinero(200_000)), AvisoDado(Mes(2026, 10), "a9"))
        topes.guardar(Tope(Categoria.MERCADO, Dinero(Dinero.MAXIMO)), null)
        primera.close()

        val segunda = RepositorioDeTopesRoom(abrir())
        assertEquals(listOf(Tope(Categoria.MERCADO, Dinero(Dinero.MAXIMO)), Tope(Categoria.OCIO, Dinero(200_000))), segunda.todos())
        assertEquals(AvisoDado(Mes(2026, 10), "a9"), segunda.avisoDe(Categoria.OCIO))
        assertNull(segunda.avisoDe(Categoria.MERCADO))
    }

    @Test
    fun losTopesSeComportanComoLosDeMemoria() {
        // Contrato del puerto: las mismas operaciones dan lo mismo en Room y en memoria.
        val room = RepositorioDeTopesRoom(abrir())
        val memoria = RepositorioDeTopesEnMemoria()
        val pasos: List<(com.owito.bolsillo.dominio.RepositorioDeTopes) -> Unit> = listOf(
            { it.guardar(Tope(Categoria.SALUD, Dinero(90_000)), null) },
            { it.guardar(Tope(Categoria.MERCADO, Dinero(600_000)), AvisoDado(Mes(2026, 10), "x")) },
            { it.guardar(Tope(Categoria.MERCADO, Dinero(650_000)), null) },
            { it.guardar(Tope(Categoria.OCIO, Dinero(1)), AvisoDado(Mes(2026, 11), "y")) },
            { it.quitar(Categoria.SALUD) },
            { it.quitar(Categoria.TRANSPORTE) },
        )
        pasos.forEach { paso ->
            paso(room)
            paso(memoria)
            assertEquals(memoria.todos(), room.todos())
            Categoria.entries.forEach {
                assertEquals(memoria.de(it), room.de(it))
                assertEquals(memoria.avisoDe(it), room.avisoDe(it))
            }
        }
    }

    @Test
    fun elAvisoDelMesNoSeRepiteDespuesDeCerrarYReabrir() {
        // La constancia de "ya avisé" es persistente: cerrar la app no hace que el siguiente gasto
        // del mismo mes vuelva a avisar.
        val ahora = bogota(10, 29, 9, 48)
        var n = 0
        val ids = GeneradorDeIds { "r${++n}" }
        val primera = abrir()
        FijarTope(RepositorioDeTopesRoom(primera)).fijar(Categoria.SERVICIOS, Dinero(100_000))
        val registrar = RegistrarMovimiento(RepositorioDeMovimientosRoom(primera), RepositorioDeTopesRoom(primera), Reloj { ahora }, ids)
        assertNull(registrar.registrar(TipoDeMovimiento.GASTO, Dinero(98_000), Categoria.SERVICIOS).aviso)
        val aviso = assertNotNull(registrar.registrar(TipoDeMovimiento.GASTO, Dinero(5_000), Categoria.SERVICIOS).aviso)
        assertEquals(103_000L, aviso.gastado)
        primera.close()

        val segunda = abrir()
        val otraVez = RegistrarMovimiento(RepositorioDeMovimientosRoom(segunda), RepositorioDeTopesRoom(segunda), Reloj { ahora }, ids)
        assertNull(otraVez.registrar(TipoDeMovimiento.GASTO, Dinero(2_000), Categoria.SERVICIOS).aviso, "Ya se avisó en octubre")
        assertEquals(3, RepositorioDeMovimientosRoom(segunda).todos().size)
    }
}
