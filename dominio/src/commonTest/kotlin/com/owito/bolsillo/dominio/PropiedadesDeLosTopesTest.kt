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
 * HU-006 como propiedades, con datos generados (semilla fija, así que una falla se reproduce igual):
 * el estado del tope suma exacto (I-03), registrar siempre guarda (I-04) y el aviso sale una sola vez
 * por tope y por mes, ni más ni menos.
 */
class PropiedadesDeLosTopesTest {

    private val semilla = 20261029
    private val casos = 300

    private val septiembre = Mes(2026, 9)
    private val noviembre = Mes(2026, 11)

    private fun montoAlAzar(azar: Random): Dinero =
        Dinero(if (azar.nextInt(5) == 0) azar.nextLong(1, 2_000_001) else azar.nextLong(1, 120_001))

    @Test
    fun elEstadoDelTopeSumaExactoYCuadraConElTope() {
        val azar = Random(semilla)
        val desde = septiembre.inicio().toEpochMilliseconds()
        val hasta = noviembre.fin().toEpochMilliseconds()
        repeat(casos) {
            val movimientos = List(azar.nextInt(0, 60)) { i ->
                Movimiento(
                    id = "p$i",
                    tipo = if (azar.nextInt(4) == 0) TipoDeMovimiento.INGRESO else TipoDeMovimiento.GASTO,
                    monto = montoAlAzar(azar),
                    categoria = Categoria.entries[azar.nextInt(Categoria.entries.size)],
                    instante = Instant.fromEpochMilliseconds(azar.nextLong(desde, hasta)),
                )
            }
            val tope = Tope(Categoria.entries[azar.nextInt(Categoria.entries.size)], montoAlAzar(azar))
            for (mes in listOf(septiembre, Mes(2026, 10), noviembre)) {
                val estado = EstadoDelTope.de(tope, mes, movimientos)
                // Lo gastado, calculado sin el dominio: el instante contra los bordes del intervalo.
                val directo = movimientos
                    .filter { it.esGasto && it.categoria == tope.categoria && it.instante >= mes.inicio() && it.instante < mes.fin() }
                    .sumOf { it.monto.pesos }
                assertEquals(directo, estado.gastado)
                // Lo gastado por categoría cuadra con los totales del mes (la misma suma de HU-005).
                assertEquals(totalesPorCategoria(mes, movimientos).first { it.categoria == tope.categoria }.total, estado.gastado)
                val pesos = tope.monto.pesos
                assertEquals(estado.gastado > pesos, estado.excedido)
                if (estado.excedido) {
                    assertEquals(estado.gastado, pesos + estado.exceso)
                    assertEquals(0L, estado.restante)
                    assertTrue(estado.porcentaje >= 100)
                } else {
                    assertEquals(pesos, estado.gastado + estado.restante)
                    assertEquals(0L, estado.exceso)
                    assertTrue(estado.porcentaje in 0..100)
                    if (estado.gastado < pesos) assertTrue(estado.porcentaje <= 99, "Sin llegar no dice 100 %: $estado")
                }
            }
        }
    }

    /**
     * Una secuencia al azar de lo que la persona puede hacer en tres meses: registrar gastos e ingresos,
     * deshacer lo recién registrado, fijar, subir, bajar y quitar topes, y dejar pasar el tiempo. Cada
     * paso se compara con lo que dice la regla, escrita aparte con un mapa: avisa si y solo si es un
     * gasto, su categoría tiene tope, con él lo gastado del mes pasa el tope y en ese mes no se había
     * avisado desde el último reinicio (fijarlo de nuevo, subirlo, quitarlo o deshacer el gasto que avisó).
     */
    @Test
    fun registrarSiempreGuardaYElAvisoSaleUnaSolaVezPorTopeYPorMes() {
        val azar = Random(semilla)
        var avisos = 0
        var callados = 0
        repeat(casos) {
            var ahora = septiembre.inicio()
            val movimientos = RepositorioDeMovimientosEnMemoria()
            val topes = RepositorioDeTopesEnMemoria()
            var n = 0
            val registrar = RegistrarMovimiento(movimientos, topes, Reloj { ahora }, GeneradorDeIds { "r${n++}" })
            val fijar = FijarTope(topes)
            // La regla escrita aparte: el mes y el gasto del último aviso de cada categoría.
            val avisado = mutableMapOf<Categoria, Pair<Mes, String>>()
            val guardados = mutableListOf<Movimiento>()
            var ultimo: Registro? = null

            repeat(azar.nextInt(10, 60)) {
                when (azar.nextInt(10)) {
                    in 0..4 -> {
                        val categoria = Categoria.entries[azar.nextInt(Categoria.entries.size)]
                        val tipo = if (azar.nextInt(5) == 0) TipoDeMovimiento.INGRESO else TipoDeMovimiento.GASTO
                        val registro = registrar.registrar(tipo, montoAlAzar(azar), categoria)
                        val m = registro.movimiento
                        guardados += m
                        // I-04: el movimiento queda guardado, pase lo que pase con el tope.
                        assertEquals(guardados.sortedWith(compareByDescending<Movimiento> { it.instante }.thenByDescending { it.id }), movimientos.todos())

                        val mes = Mes.de(m.instante)
                        val tope = topes.de(categoria)
                        val gastado = guardados.filter { it.esGasto && it.categoria == categoria && mes.contiene(it.instante) }.sumOf { it.monto.pesos }
                        val debeAvisar = m.esGasto && tope != null && gastado > tope.monto.pesos && avisado[categoria]?.first != mes
                        if (debeAvisar) {
                            val aviso = assertNotNull(registro.aviso, "Debía avisar: $m con $tope y $gastado gastados")
                            assertEquals(gastado, aviso.gastado)
                            assertEquals(tope, aviso.tope)
                            assertEquals(mes, aviso.mes)
                            avisado[categoria] = mes to m.id
                            avisos++
                        } else {
                            if (m.esGasto && tope != null && gastado > tope.monto.pesos) callados++
                            assertNull(registro.aviso, "No debía avisar: $m con $tope, $gastado gastados y aviso ${avisado[categoria]}")
                        }
                        ultimo = registro
                    }
                    5 -> {
                        // Deshacer solo existe justo después de registrar, como en la pantalla.
                        val registro = ultimo
                        if (registro != null) {
                            registrar.deshacer(registro.movimiento)
                            guardados.remove(registro.movimiento)
                            if (avisado[registro.movimiento.categoria]?.second == registro.movimiento.id) avisado.remove(registro.movimiento.categoria)
                        }
                        ultimo = null
                    }
                    6, 7 -> {
                        val categoria = Categoria.entries[azar.nextInt(Categoria.entries.size)]
                        val anterior = topes.de(categoria)
                        val monto = montoAlAzar(azar)
                        fijar.fijar(categoria, monto)
                        if (anterior == null || monto > anterior.monto) avisado.remove(categoria)
                        ultimo = null
                    }
                    8 -> {
                        val categoria = Categoria.entries[azar.nextInt(Categoria.entries.size)]
                        fijar.quitar(categoria)
                        avisado.remove(categoria)
                        ultimo = null
                    }
                    else -> {
                        // El tiempo avanza hasta tres días, sin pasar del 30 de noviembre.
                        val siguiente = ahora + azar.nextLong(1, 3 * 24 * 60).minutes
                        if (siguiente < noviembre.fin()) ahora = siguiente
                        ultimo = null
                    }
                }
                // La constancia guardada coincide con la regla escrita aparte.
                Categoria.entries.forEach { c ->
                    assertEquals(avisado[c]?.let { (mes, id) -> AvisoDado(mes, id) }, topes.avisoDe(c), "Constancia de $c")
                }
            }
        }
        // Que la propiedad no pase en vacío: hubo avisos y gastos por encima del tope que ya no avisaron.
        println("Topes al azar: $avisos avisos dados y $callados gastos por encima del tope sin repetir el aviso")
        assertTrue(avisos > casos, "Pocos avisos: $avisos")
        assertTrue(callados > casos, "Pocos gastos callados: $callados")
    }
}
