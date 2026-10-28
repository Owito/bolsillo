package com.owito.bolsillo.ui

import com.owito.bolsillo.dominio.Dinero

/**
 * El monto mientras se escribe con el teclado propio: solo dígitos (pesos enteros, sin decimales),
 * sin ceros a la izquierda y con a lo sumo [Dinero.DIGITOS_MAXIMOS] dígitos.
 */
data class MontoEnEdicion(val digitos: String = "") {
    init {
        require(digitos.all { it in '0'..'9' }) { "Solo dígitos" }
        require(digitos.length <= Dinero.DIGITOS_MAXIMOS) { "A lo sumo ${Dinero.DIGITOS_MAXIMOS} dígitos" }
        require(!digitos.startsWith('0')) { "Sin ceros a la izquierda" }
    }

    val pesos: Long get() = digitos.toLongOrNull() ?: 0L

    /** El monto si es válido (mayor que cero), o `null`. */
    val dinero: Dinero? get() = Dinero.siEsValido(pesos)

    val vacio: Boolean get() = digitos.isEmpty()

    /** Agrega lo de una tecla ("0" a "9" o "000"). Si no cabe entero, la tecla no hace nada. */
    fun tecla(valor: String): MontoEnEdicion {
        require(valor.isNotEmpty() && valor.all { it in '0'..'9' }) { "Tecla inválida: $valor" }
        val nuevo = (digitos + valor).trimStart('0')
        return if (nuevo.length > Dinero.DIGITOS_MAXIMOS) this else MontoEnEdicion(nuevo)
    }

    fun borrar(): MontoEnEdicion = MontoEnEdicion(digitos.dropLast(1))

    companion object {
        /**
         * Un monto escrito de una vez (teclado físico, lector de pantalla o pegar): se quedan los
         * dígitos y se recortan los que sobran por la derecha.
         */
        fun desdeTexto(texto: String): MontoEnEdicion =
            MontoEnEdicion(texto.filter { it in '0'..'9' }.trimStart('0').take(Dinero.DIGITOS_MAXIMOS))
    }
}
