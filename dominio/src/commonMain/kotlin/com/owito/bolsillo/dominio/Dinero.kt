package com.owito.bolsillo.dominio

import kotlin.jvm.JvmInline

/**
 * Un monto en pesos colombianos enteros, siempre mayor que cero (intención I-03).
 *
 * Se guarda en `Long` y nunca en `Double`: la aritmética binaria con decimales descuadra y un
 * resumen que no cuadra pierde la confianza de quien lo lee. El signo no vive aquí: si un
 * movimiento suma o resta lo dice su [TipoDeMovimiento].
 *
 * El tope [MAXIMO] existe para que ninguna suma razonable de montos desborde un `Long`.
 */
@JvmInline
value class Dinero(val pesos: Long) : Comparable<Dinero> {
    init {
        require(pesos > 0) { "El monto debe ser mayor que cero; llegó $pesos" }
        require(pesos <= MAXIMO) { "El monto no puede pasar de $MAXIMO pesos; llegó $pesos" }
    }

    override fun compareTo(other: Dinero): Int = pesos.compareTo(other.pesos)

    companion object {
        /** Novecientos noventa y nueve mil millones: doce dígitos. */
        const val MAXIMO: Long = 999_999_999_999L

        /** Cuántos dígitos admite el teclado del monto. */
        const val DIGITOS_MAXIMOS: Int = 12

        /** El monto si es válido, o `null` si es cero, negativo o pasa del máximo. */
        fun siEsValido(pesos: Long): Dinero? = if (pesos in 1..MAXIMO) Dinero(pesos) else null
    }
}
