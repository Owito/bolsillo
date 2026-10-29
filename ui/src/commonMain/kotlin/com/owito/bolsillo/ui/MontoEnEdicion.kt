package com.owito.bolsillo.ui

import com.owito.bolsillo.dominio.Dinero

/**
 * El monto mientras se escribe con el teclado propio: solo dígitos (pesos enteros, sin decimales),
 * sin ceros a la izquierda y con a lo sumo [Dinero.DIGITOS_MAXIMOS] dígitos.
 *
 * Un monto que llega cargado (el tope de hoy al ajustarlo, el de un movimiento al editarlo) empieza
 * [seleccionado], como un texto seleccionado: la primera tecla lo reemplaza y borrar lo vacía, para no
 * terminar en "$ 1.850.015.800" por sumarle dígitos al de antes (D-48, D-58).
 */
data class MontoEnEdicion(val digitos: String = "", val seleccionado: Boolean = false) {
    init {
        require(digitos.all { it in '0'..'9' }) { "Solo dígitos" }
        require(digitos.length <= Dinero.DIGITOS_MAXIMOS) { "A lo sumo ${Dinero.DIGITOS_MAXIMOS} dígitos" }
        require(!digitos.startsWith('0')) { "Sin ceros a la izquierda" }
    }

    val pesos: Long get() = digitos.toLongOrNull() ?: 0L

    /** El monto si es válido (mayor que cero), o `null`. */
    val dinero: Dinero? get() = Dinero.siEsValido(pesos)

    val vacio: Boolean get() = digitos.isEmpty()

    /** Lo que queda al escribir encima: nada si estaba seleccionado, los dígitos si no. */
    private val base: String get() = if (seleccionado) "" else digitos

    /**
     * Agrega lo de una tecla ("0" a "9" o "000"); si estaba seleccionado, lo reemplaza. Si no cabe
     * entero, la tecla no hace nada.
     */
    fun tecla(valor: String): MontoEnEdicion {
        require(valor.isNotEmpty() && valor.all { it in '0'..'9' }) { "Tecla inválida: $valor" }
        val nuevo = (base + valor).trimStart('0')
        return if (nuevo.length > Dinero.DIGITOS_MAXIMOS) this else MontoEnEdicion(nuevo)
    }

    /** Quita el último dígito; si estaba seleccionado, lo vacía. */
    fun borrar(): MontoEnEdicion = MontoEnEdicion(base.dropLast(1))

    /** Agrega un texto escrito de una vez donde está el cursor; si estaba seleccionado, lo reemplaza. */
    fun insertar(texto: String): MontoEnEdicion = desdeTexto(base + texto)

    companion object {
        /**
         * Un monto escrito de una vez (teclado físico, lector de pantalla o pegar): se quedan los
         * dígitos y se recortan los que sobran por la derecha.
         */
        fun desdeTexto(texto: String): MontoEnEdicion =
            MontoEnEdicion(texto.filter { it in '0'..'9' }.trimStart('0').take(Dinero.DIGITOS_MAXIMOS))

        /** Un monto ya guardado, cargado como seleccionado. */
        fun cargado(dinero: Dinero): MontoEnEdicion = MontoEnEdicion(dinero.pesos.toString(), seleccionado = true)
    }
}
