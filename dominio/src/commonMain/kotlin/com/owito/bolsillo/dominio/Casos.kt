package com.owito.bolsillo.dominio

import kotlin.time.Instant

/**
 * Registrar un ingreso o un gasto (HU-001). El instante es el del reloj: el movimiento queda en
 * el mes de Bogotá en que se registró.
 */
class RegistrarMovimiento(
    private val repositorio: RepositorioDeMovimientos,
    private val reloj: Reloj,
    private val ids: GeneradorDeIds,
) {
    fun registrar(tipo: TipoDeMovimiento, monto: Dinero, categoria: Categoria): Movimiento {
        val movimiento = Movimiento(
            id = ids.nuevo(),
            tipo = tipo,
            monto = monto,
            categoria = categoria,
            instante = reloj.ahora(),
        )
        repositorio.guardar(movimiento)
        return movimiento
    }

    /** Deshace un registro recién hecho: el movimiento se borra como si no hubiera existido. */
    fun deshacer(movimiento: Movimiento) {
        repositorio.borrar(movimiento.id)
    }
}

/** Consultar un mes completo: balance, totales por categoría y movimientos (HU-003). */
class ConsultarMes(private val repositorio: RepositorioDeMovimientos) {
    fun de(mes: Mes): ResumenDelMes = ResumenDelMes.de(mes, repositorio.entre(mes.inicio(), mes.fin()))
}

/**
 * Un repositorio que vive en memoria: para pruebas y para mirar las pantallas sin base. Se
 * comporta como el de Room (mismo orden, mismo rechazo de identificadores repetidos).
 */
class RepositorioDeMovimientosEnMemoria(iniciales: List<Movimiento> = emptyList()) : RepositorioDeMovimientos {
    private val movimientos = LinkedHashMap<String, Movimiento>()

    init {
        iniciales.forEach(::guardar)
    }

    override fun guardar(movimiento: Movimiento) {
        require(movimiento.id !in movimientos) { "Ya existe un movimiento con id ${movimiento.id}" }
        movimientos[movimiento.id] = movimiento
    }

    override fun borrar(id: String) {
        movimientos.remove(id)
    }

    override fun entre(desde: Instant, hasta: Instant): List<Movimiento> =
        ordenados().filter { it.instante >= desde && it.instante < hasta }

    override fun todos(): List<Movimiento> = ordenados()

    override fun masReciente(): Movimiento? = ordenados().firstOrNull()

    private fun ordenados(): List<Movimiento> =
        movimientos.values.sortedWith(compareByDescending<Movimiento> { it.instante }.thenByDescending { it.id })
}
