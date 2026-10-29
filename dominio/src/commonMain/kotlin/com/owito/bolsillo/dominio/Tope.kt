package com.owito.bolsillo.dominio

import kotlin.math.max

/**
 * El tope mensual que la persona le puso a una categoría (HU-006, RF-07). Es el mismo para cada mes
 * hasta que ella lo cambie o lo quite; lo que se cuenta contra él es el gasto de cada mes de Bogotá
 * (I-06). El monto es [Dinero]: pesos enteros mayores que cero (I-03).
 */
data class Tope(val categoria: Categoria, val monto: Dinero)

/**
 * La constancia de que ya se avisó por el tope de una categoría: en qué [mes] y qué gasto
 * ([movimiento], su identificador) dejó la categoría por encima. Se guarda con el tope, así que
 * cerrar la app no repite el aviso, y con el identificador "Deshacer" puede retirarla.
 */
data class AvisoDado(val mes: Mes, val movimiento: String)

/**
 * Cómo va una categoría frente a su [tope] en un [mes]: lo [gastado], lo que falta para llegar
 * ([restante]) o lo que lo pasa ([exceso]), y el [porcentaje] del tope que se lleva. Solo cuentan los
 * gastos de ese mes y esa categoría. "Superar" es pasar estrictamente: llegar justo al tope no lo
 * supera.
 */
data class EstadoDelTope(val tope: Tope, val mes: Mes, val gastado: Long) {
    init {
        require(gastado >= 0) { "Lo gastado no puede ser negativo; llegó $gastado" }
    }

    val categoria: Categoria get() = tope.categoria

    /** Si lo gastado en el mes pasa del tope. */
    val excedido: Boolean get() = gastado > tope.monto.pesos

    /** Lo que falta para llegar al tope; cero si ya llegó o lo pasó. */
    val restante: Long get() = max(0L, tope.monto.pesos - gastado)

    /** Lo que va por encima del tope; cero si no lo pasó. */
    val exceso: Long get() = max(0L, gastado - tope.monto.pesos)

    /**
     * El porcentaje del tope que se lleva, entero y redondeado a la mitad hacia arriba (186.400 de
     * 250.000 es 74,56 % y da 75). Mientras no se llegue al tope no pasa de 99: un "100 %" que todavía
     * no es cierto confunde. Por encima del tope sigue contando (642.300 de 600.000 da 107).
     */
    val porcentaje: Int
        get() {
            val pesos = tope.monto.pesos
            val redondeado = ((gastado * 100 + pesos / 2) / pesos).toInt()
            return if (gastado < pesos) minOf(redondeado, 99) else redondeado
        }

    companion object {
        /** El estado de [tope] en [mes]: suma los gastos de su categoría en ese mes; lo demás no cuenta. */
        fun de(tope: Tope, mes: Mes, movimientos: List<Movimiento>): EstadoDelTope {
            var gastado = 0L
            for (movimiento in movimientos) {
                if (movimiento.esGasto && movimiento.categoria == tope.categoria && mes.contiene(movimiento.instante)) {
                    gastado += movimiento.monto.pesos
                }
            }
            return EstadoDelTope(tope, mes, gastado)
        }
    }
}

/** El estado de cada tope en [mes], por categoría. Las categorías sin tope no aparecen. */
fun estadosDeTopes(topes: List<Tope>, mes: Mes, movimientos: List<Movimiento>): Map<Categoria, EstadoDelTope> =
    topes.associate { it.categoria to EstadoDelTope.de(it, mes, movimientos) }

/**
 * Fijar, ajustar y quitar el tope de una categoría (RF-07). Subir el tope (o fijarlo de nuevo después
 * de quitarlo) reinicia el aviso de ese mes: si el gasto vuelve a pasarlo, se avisa otra vez. Bajarlo o
 * dejarlo igual conserva la constancia: quien ya fue avisado este mes no recibe el mismo aviso por
 * cambiar la cifra hacia abajo.
 */
class FijarTope(private val topes: RepositorioDeTopes) {
    fun fijar(categoria: Categoria, monto: Dinero): Tope {
        val anterior = topes.de(categoria)
        val tope = Tope(categoria, monto)
        val aviso = if (anterior != null && monto <= anterior.monto) topes.avisoDe(categoria) else null
        topes.guardar(tope, aviso)
        return tope
    }

    fun quitar(categoria: Categoria) {
        topes.quitar(categoria)
    }
}

/**
 * Lo que devuelve un registro: el [movimiento] guardado y, si ese gasto dejó su categoría por encima
 * del tope por primera vez en el mes, el [aviso] con cómo quedó (HU-006). El aviso informa; el
 * movimiento ya está guardado antes de mirar ningún tope (I-04).
 */
data class Registro(val movimiento: Movimiento, val aviso: EstadoDelTope? = null)

/** Topes que viven en memoria: para pruebas. Se comporta como el de Room. */
class RepositorioDeTopesEnMemoria(iniciales: List<Tope> = emptyList()) : RepositorioDeTopes {
    private val topes = LinkedHashMap<Categoria, Pair<Tope, AvisoDado?>>()

    init {
        iniciales.forEach { guardar(it, null) }
    }

    override fun guardar(tope: Tope, aviso: AvisoDado?) {
        topes[tope.categoria] = tope to aviso
    }

    override fun quitar(categoria: Categoria) {
        topes.remove(categoria)
    }

    override fun todos(): List<Tope> = topes.values.map { it.first }.sortedBy { it.categoria.ordinal }

    override fun de(categoria: Categoria): Tope? = topes[categoria]?.first

    override fun avisoDe(categoria: Categoria): AvisoDado? = topes[categoria]?.second
}
