package com.owito.bolsillo.dominio

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

/**
 * HU-010 como propiedades, con datos generados (semilla fija, así que una falla se reproduce igual):
 * editar y volver al valor original deja todo igual, borrar y deshacer deja la lista igual, cada
 * corrección mueve el saldo exactamente lo que cambió el movimiento (I-03), y el aviso del tope sigue
 * la regla de D-53 escrita aparte.
 */
class PropiedadesDeLasCorreccionesTest {

    private val semilla = 20261029
    private val casos = 300

    private val septiembre = Mes(2026, 9)
    private val octubre = Mes(2026, 10)
    private val noviembre = Mes(2026, 11)
    private val meses = listOf(septiembre, octubre, noviembre)

    private fun montoAlAzar(azar: Random): Dinero =
        Dinero(if (azar.nextInt(5) == 0) azar.nextLong(1, 2_000_001) else azar.nextLong(1, 120_001))

    private fun categoriaAlAzar(azar: Random): Categoria = Categoria.entries[azar.nextInt(Categoria.entries.size)]

    private fun tipoAlAzar(azar: Random): TipoDeMovimiento =
        if (azar.nextInt(4) == 0) TipoDeMovimiento.INGRESO else TipoDeMovimiento.GASTO

    private fun movimientosAlAzar(azar: Random): List<Movimiento> {
        val desde = septiembre.inicio()
        val hasta = noviembre.fin()
        return List(azar.nextInt(1, 40)) { i ->
            Movimiento(
                id = "p$i",
                tipo = tipoAlAzar(azar),
                monto = montoAlAzar(azar),
                categoria = categoriaAlAzar(azar),
                instante = Instant.fromEpochSeconds(azar.nextLong(desde.epochSeconds, hasta.epochSeconds), azar.nextInt(0, 1_000_000_000)),
            )
        }
    }

    /** Lo que suma un movimiento al saldo de su mes: el ingreso suma, el gasto resta. */
    private fun conSigno(m: Movimiento): Long = if (m.esIngreso) m.monto.pesos else -m.monto.pesos

    private class Mundo(movimientos: List<Movimiento>, topesIniciales: List<Tope>, ahora: Instant) {
        val repositorio = RepositorioDeMovimientosEnMemoria(movimientos)
        val topes = RepositorioDeTopesEnMemoria(topesIniciales)
        val corregir = CorregirMovimiento(repositorio, topes, Reloj { ahora })
        val consultar = ConsultarMes(repositorio)
    }

    private fun topesAlAzar(azar: Random): List<Tope> =
        Categoria.entries.filter { azar.nextBoolean() }.map { Tope(it, montoAlAzar(azar)) }

    private fun foto(mundo: Mundo) = Triple(
        mundo.repositorio.todos(),
        meses.map { mundo.consultar.de(it) },
        Categoria.entries.map { mundo.topes.avisoDe(it) },
    )

    @Test
    fun editarYVolverAlValorOriginalDejaElBalanceIgual() {
        val azar = Random(semilla)
        repeat(casos) {
            val mundo = Mundo(movimientosAlAzar(azar), topesAlAzar(azar), octubre.inicio() + 3.minutes)
            val antes = foto(mundo)
            val original = mundo.repositorio.todos().random(azar)
            val mes = Mes.de(original.instante)
            val saldoAntes = meses.associateWith { mundo.consultar.de(it).balance.saldo }

            val edicion = mundo.corregir.editar(original.id, tipoAlAzar(azar), montoAlAzar(azar), categoriaAlAzar(azar))
            // I-03: el saldo de su mes se mueve exactamente lo que cambió el movimiento; los otros meses, nada.
            meses.forEach { m ->
                val esperado = saldoAntes.getValue(m) + if (m == mes) conSigno(edicion.despues) - conSigno(original) else 0L
                assertEquals(esperado, mundo.consultar.de(m).balance.saldo, "Saldo de $m tras editar $original a ${edicion.despues}")
            }
            assertEquals(antes.first.size, mundo.repositorio.todos().size)
            assertEquals(original.instante, edicion.despues.instante)

            // Volver a los valores originales con otra edición deja los movimientos y los meses igual.
            mundo.corregir.editar(original.id, original.tipo, original.monto, original.categoria)
            assertEquals(antes.first, mundo.repositorio.todos())
            assertEquals(antes.second, meses.map { mundo.consultar.de(it) })
        }
    }

    @Test
    fun editarYDeshacerDejaTodoIgualConLasConstancias() {
        val azar = Random(semilla + 1)
        repeat(casos) {
            val mundo = Mundo(movimientosAlAzar(azar), topesAlAzar(azar), octubre.inicio() + 3.minutes)
            // Una constancia al azar en algunos topes, para que haya algo que reiniciar y devolver.
            mundo.topes.todos().forEach { if (azar.nextBoolean()) mundo.topes.guardar(it, AvisoDado(meses.random(azar), "x")) }
            val antes = foto(mundo)
            val original = mundo.repositorio.todos().random(azar)
            val edicion = mundo.corregir.editar(original.id, tipoAlAzar(azar), montoAlAzar(azar), categoriaAlAzar(azar))
            mundo.corregir.deshacer(edicion)
            assertEquals(antes, foto(mundo))
        }
    }

    @Test
    fun borrarYDeshacerDejaLaListaIgual() {
        val azar = Random(semilla + 2)
        repeat(casos) {
            val mundo = Mundo(movimientosAlAzar(azar), topesAlAzar(azar), octubre.inicio() + 3.minutes)
            mundo.topes.todos().forEach { if (azar.nextBoolean()) mundo.topes.guardar(it, AvisoDado(meses.random(azar), "x")) }
            val antes = foto(mundo)
            val quitado = mundo.repositorio.todos().random(azar)
            val mes = Mes.de(quitado.instante)
            val saldoAntes = mundo.consultar.de(mes).balance.saldo

            val borrado = mundo.corregir.borrar(quitado.id)
            assertEquals(quitado, borrado.antes)
            assertNull(mundo.repositorio.deId(quitado.id))
            assertEquals(antes.first - quitado, mundo.repositorio.todos())
            assertEquals(saldoAntes - conSigno(quitado), mundo.consultar.de(mes).balance.saldo)

            mundo.corregir.deshacer(borrado)
            assertEquals(antes, foto(mundo))
        }
    }

    /**
     * Una secuencia al azar de lo que la persona puede hacer en tres meses: registrar, editar y borrar
     * cualquier movimiento, deshacer lo último, fijar y quitar topes y dejar pasar el tiempo. Cada paso
     * se compara con la regla escrita aparte con un mapa (D-43 y D-53):
     * - registrar avisa si es un gasto, su categoría tiene tope, lo gastado del mes lo pasa y en ese mes
     *   no se había avisado;
     * - editar o borrar retira la constancia de cada categoría tocada si es del mes del movimiento y la
     *   categoría quedó en su tope o por debajo; editar avisa como registrar, pero solo en el mes actual;
     * - deshacer una corrección deja las constancias como estaban.
     */
    @Test
    fun elAvisoDelTopeSigueLaReglaAlCorregir() {
        val azar = Random(semilla)
        var avisosAlEditar = 0
        var reinicios = 0
        var callados = 0
        var deMesesTerminados = 0
        repeat(casos) {
            // Empieza en cualquier día de septiembre y el tiempo avanza hasta doce días por paso, así que
            // muchas secuencias corrigen movimientos de un mes que ya terminó.
            var ahora = septiembre.inicio() + azar.nextLong(0, 29 * 24 * 60).minutes
            val movimientos = RepositorioDeMovimientosEnMemoria()
            val topes = RepositorioDeTopesEnMemoria()
            var n = 0
            val registrar = RegistrarMovimiento(movimientos, topes, Reloj { ahora }, GeneradorDeIds { "r${n++}" })
            val corregir = CorregirMovimiento(movimientos, topes, Reloj { ahora })
            val fijar = FijarTope(topes)
            // La regla escrita aparte: el mes y el gasto del último aviso de cada categoría.
            val avisado = mutableMapOf<Categoria, Pair<Mes, String>>()
            val guardados = mutableListOf<Movimiento>()
            // Lo último que se puede deshacer, con la foto de la regla para devolverla.
            var ultimoRegistro: Registro? = null
            var ultimaCorreccion: Pair<Correccion, Map<Categoria, Pair<Mes, String>?>>? = null

            fun gastado(c: Categoria, mes: Mes) = guardados.filter { it.esGasto && it.categoria == c && mes.contiene(it.instante) }.sumOf { it.monto.pesos }
            fun excedido(c: Categoria, mes: Mes) = topes.de(c)?.let { gastado(c, mes) > it.monto.pesos } ?: false
            fun reiniciar(c: Categoria, mes: Mes) {
                if (topes.de(c) != null && avisado[c]?.first == mes && !excedido(c, mes)) {
                    avisado.remove(c)
                    reinicios++
                }
            }
            fun fotoDeLaRegla(tocadas: Set<Categoria>) = tocadas.filter { topes.de(it) != null }.associateWith { avisado[it] }

            repeat(azar.nextInt(10, 60)) {
                val paso = azar.nextInt(12)
                if (paso !in 0..2 && paso != 7) ultimoRegistro = null
                if (paso != 7) ultimaCorreccion = null
                when (paso) {
                    in 0..2 -> {
                        val categoria = categoriaAlAzar(azar)
                        val registro = registrar.registrar(tipoAlAzar(azar), montoAlAzar(azar), categoria)
                        val m = registro.movimiento
                        guardados += m
                        val mes = Mes.de(m.instante)
                        val debeAvisar = m.esGasto && excedido(categoria, mes) && avisado[categoria]?.first != mes
                        if (debeAvisar) {
                            assertNotNull(registro.aviso, "Registrar $m debía avisar")
                            avisado[categoria] = mes to m.id
                        } else {
                            assertNull(registro.aviso, "Registrar $m no debía avisar")
                        }
                        ultimoRegistro = registro
                    }
                    3, 4, 5 -> if (guardados.isNotEmpty()) {
                        val antes = guardados.random(azar)
                        // La mitad de las veces la categoría se queda: corregir solo el monto o el tipo.
                        val categoria = if (azar.nextBoolean()) antes.categoria else categoriaAlAzar(azar)
                        val despues = antes.copy(tipo = tipoAlAzar(azar), monto = montoAlAzar(azar), categoria = categoria)
                        val tocadas = setOf(antes.categoria, despues.categoria)
                        val foto = fotoDeLaRegla(tocadas)
                        val edicion = corregir.editar(antes.id, despues.tipo, despues.monto, despues.categoria)
                        assertEquals(despues, edicion.despues)
                        if (despues != antes) {
                            guardados[guardados.indexOf(antes)] = despues
                            val mes = Mes.de(despues.instante)
                            tocadas.forEach { reiniciar(it, mes) }
                            val debeAvisar = despues.esGasto && mes == Mes.de(ahora) && excedido(categoria, mes) && avisado[categoria]?.first != mes
                            if (debeAvisar) {
                                val aviso = assertNotNull(edicion.aviso, "Editar $antes a $despues debía avisar")
                                assertEquals(gastado(categoria, mes), aviso.gastado)
                                avisado[categoria] = mes to despues.id
                                avisosAlEditar++
                            } else {
                                if (despues.esGasto && excedido(categoria, mes)) callados++
                                if (despues.esGasto && excedido(categoria, mes) && mes < Mes.de(ahora) && avisado[categoria]?.first != mes) deMesesTerminados++
                                assertNull(edicion.aviso, "Editar $antes a $despues no debía avisar")
                            }
                        } else {
                            assertNull(edicion.aviso)
                        }
                        ultimaCorreccion = edicion to foto
                    }
                    6 -> if (guardados.isNotEmpty()) {
                        val quitado = guardados.random(azar)
                        val foto = fotoDeLaRegla(setOf(quitado.categoria))
                        val borrado = corregir.borrar(quitado.id)
                        guardados.remove(quitado)
                        reiniciar(quitado.categoria, Mes.de(quitado.instante))
                        ultimaCorreccion = borrado to foto
                    }
                    7 -> {
                        // Deshacer solo existe justo después de lo que se hizo, como en la pantalla.
                        val registro = ultimoRegistro
                        val correccion = ultimaCorreccion
                        if (registro != null) {
                            registrar.deshacer(registro.movimiento)
                            guardados.remove(registro.movimiento)
                            if (avisado[registro.movimiento.categoria]?.second == registro.movimiento.id) avisado.remove(registro.movimiento.categoria)
                        } else if (correccion != null) {
                            val (hecha, foto) = correccion
                            corregir.deshacer(hecha)
                            when (hecha) {
                                is Edicion -> guardados[guardados.indexOfFirst { it.id == hecha.antes.id }] = hecha.antes
                                is Borrado -> guardados += hecha.antes
                            }
                            foto.forEach { (c, a) -> if (a == null) avisado.remove(c) else avisado[c] = a }
                        }
                        ultimoRegistro = null
                        ultimaCorreccion = null
                    }
                    8, 9 -> {
                        val categoria = categoriaAlAzar(azar)
                        val anterior = topes.de(categoria)
                        val monto = montoAlAzar(azar)
                        fijar.fijar(categoria, monto)
                        if (anterior == null || monto > anterior.monto) avisado.remove(categoria)
                    }
                    10 -> {
                        val categoria = categoriaAlAzar(azar)
                        fijar.quitar(categoria)
                        avisado.remove(categoria)
                    }
                    else -> {
                        // El tiempo avanza hasta doce días, sin pasar del 30 de noviembre.
                        val siguiente = ahora + azar.nextLong(1, 12 * 24 * 60).minutes
                        if (siguiente < noviembre.fin()) ahora = siguiente
                    }
                }
                // Los movimientos y las constancias guardadas coinciden con la regla escrita aparte.
                assertEquals(guardados.sortedWith(compareByDescending<Movimiento> { it.instante }.thenByDescending { it.id }), movimientos.todos())
                Categoria.entries.forEach { c ->
                    assertEquals(avisado[c]?.let { (mes, id) -> AvisoDado(mes, id) }, topes.avisoDe(c), "Constancia de $c")
                }
            }
        }
        // Que la propiedad no pase en vacío: hubo avisos al editar, reinicios, ediciones por encima del tope
        // que callaron y, entre ellas, ediciones de meses terminados que habrían avisado en el mes actual.
        println(
            "Correcciones al azar: $avisosAlEditar avisos al editar, $reinicios reinicios, $callados ediciones por encima " +
                "del tope sin aviso ($deMesesTerminados de meses terminados)",
        )
        assertTrue(avisosAlEditar > 0, "Ningún aviso al editar")
        assertTrue(reinicios > 0, "Ningún reinicio")
        assertTrue(callados > 0, "Ninguna edición callada")
        assertTrue(deMesesTerminados > 0, "Ninguna edición de un mes terminado")
    }
}
