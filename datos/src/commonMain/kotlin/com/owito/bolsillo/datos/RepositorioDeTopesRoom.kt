package com.owito.bolsillo.datos

import com.owito.bolsillo.dominio.AvisoDado
import com.owito.bolsillo.dominio.Categoria
import com.owito.bolsillo.dominio.Dinero
import com.owito.bolsillo.dominio.Mes
import com.owito.bolsillo.dominio.RepositorioDeTopes
import com.owito.bolsillo.dominio.Tope
import kotlinx.coroutines.runBlocking

/**
 * El puerto de los topes sobre Room (HU-006). Como el de movimientos, el `runBlocking` queda en esta
 * capa y hacia afuera solo salen tipos del dominio. La constancia de aviso vive en la misma fila que
 * el tope: sobrevive a cerrar la app y se va con el tope al quitarlo.
 */
class RepositorioDeTopesRoom(base: BaseDeBolsillo) : RepositorioDeTopes {
    private val dao = base.topes()

    override fun guardar(tope: Tope, aviso: AvisoDado?) = runBlocking {
        dao.guardar(
            TopeEntidad(
                categoria = tope.categoria.slug,
                montoPesos = tope.monto.pesos,
                avisoAnio = aviso?.mes?.anio,
                avisoMes = aviso?.mes?.numero,
                avisoMovimiento = aviso?.movimiento,
            ),
        )
    }

    override fun quitar(categoria: Categoria) = runBlocking {
        dao.quitar(categoria.slug)
    }

    override fun todos(): List<Tope> = runBlocking {
        dao.todos().map { it.aTope() }.sortedBy { it.categoria.ordinal }
    }

    override fun de(categoria: Categoria): Tope? = runBlocking {
        dao.de(categoria.slug)?.aTope()
    }

    override fun avisoDe(categoria: Categoria): AvisoDado? = runBlocking {
        dao.de(categoria.slug)?.aAviso()
    }
}

/** Un slug que no se reconoce es un error a la vista, como en los movimientos (I-01). */
internal fun TopeEntidad.aTope() = Tope(
    categoria = Categoria.desdeSlug(categoria) ?: error("Categoría desconocida en la tabla de topes: '$categoria'"),
    monto = Dinero(montoPesos),
)

/** La constancia se escribe completa o vacía; a medias sería un error de esta capa y se dice. */
internal fun TopeEntidad.aAviso(): AvisoDado? = when {
    avisoAnio == null && avisoMes == null && avisoMovimiento == null -> null
    avisoAnio != null && avisoMes != null && avisoMovimiento != null -> AvisoDado(Mes(avisoAnio, avisoMes), avisoMovimiento)
    else -> error("Constancia de aviso incompleta en el tope de '$categoria'")
}
