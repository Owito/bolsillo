package com.owito.bolsillo.datos

import com.owito.bolsillo.dominio.Categoria
import com.owito.bolsillo.dominio.Dinero
import com.owito.bolsillo.dominio.Movimiento
import com.owito.bolsillo.dominio.RepositorioDeMovimientos
import com.owito.bolsillo.dominio.TipoDeMovimiento
import kotlinx.coroutines.runBlocking
import kotlin.time.Instant

/**
 * El puerto del dominio sobre Room. Hacia afuera solo salen tipos del dominio.
 *
 * El `runBlocking` es deliberado y queda acotado a esta capa: Room exige DAO `suspend` en KMP y
 * el puerto es síncrono porque el dominio no conoce corrutinas.
 */
class RepositorioDeMovimientosRoom(base: BaseDeBolsillo) : RepositorioDeMovimientos {
    private val dao = base.movimientos()

    override fun guardar(movimiento: Movimiento) = runBlocking {
        dao.insertar(movimiento.aEntidad())
    }

    override fun borrar(id: String) = runBlocking {
        dao.borrar(id)
    }

    override fun actualizar(movimiento: Movimiento) = runBlocking {
        val cambiadas = dao.actualizar(movimiento.aEntidad())
        require(cambiadas == 1) { "No existe un movimiento con id ${movimiento.id}" }
    }

    override fun deId(id: String): Movimiento? = runBlocking {
        dao.deId(id)?.aDominio()
    }

    override fun entre(desde: Instant, hasta: Instant): List<Movimiento> = runBlocking {
        dao.entre(desde.epochSeconds, desde.nanosecondsOfSecond, hasta.epochSeconds, hasta.nanosecondsOfSecond)
            .map { it.aDominio() }
    }

    override fun todos(): List<Movimiento> = runBlocking {
        dao.todos().map { it.aDominio() }
    }

    override fun masReciente(): Movimiento? = runBlocking {
        dao.masReciente()?.aDominio()
    }
}

/** Los slugs del tipo en la base. Estables: cambiarlos exige migración. */
private const val GASTO = "gasto"
private const val INGRESO = "ingreso"

internal fun Movimiento.aEntidad() = MovimientoEntidad(
    id = id,
    tipo = when (tipo) {
        TipoDeMovimiento.GASTO -> GASTO
        TipoDeMovimiento.INGRESO -> INGRESO
    },
    montoPesos = monto.pesos,
    categoria = categoria.slug,
    instanteSegundos = instante.epochSeconds,
    instanteNanos = instante.nanosecondsOfSecond,
)

/**
 * De la base al dominio. Un valor que no se reconoce es un error a la vista: convertirlo en otra
 * cosa en silencio cambiaría lo que la persona registró (I-01).
 */
internal fun MovimientoEntidad.aDominio() = Movimiento(
    id = id,
    tipo = when (tipo) {
        GASTO -> TipoDeMovimiento.GASTO
        INGRESO -> TipoDeMovimiento.INGRESO
        else -> error("Tipo de movimiento desconocido en la base: '$tipo' (id $id)")
    },
    monto = Dinero(montoPesos),
    categoria = Categoria.desdeSlug(categoria)
        ?: error("Categoría desconocida en la base: '$categoria' (id $id)"),
    instante = Instant.fromEpochSeconds(instanteSegundos, instanteNanos),
)
