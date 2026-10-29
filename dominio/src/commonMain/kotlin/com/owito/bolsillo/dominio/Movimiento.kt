package com.owito.bolsillo.dominio

import kotlin.time.Instant

/** Si el movimiento suma al mes (ingreso) o le resta (gasto). */
enum class TipoDeMovimiento { GASTO, INGRESO }

/**
 * Las seis categorías del sistema. El [slug] es estable: es lo que se guarda en la base, así
 * que cambiar el nombre visible no toca los datos. Renombrar un slug exige una migración.
 */
enum class Categoria(val slug: String, val nombre: String) {
    MERCADO("mercado", "Mercado"),
    TRANSPORTE("transporte", "Transporte"),
    SERVICIOS("servicios", "Servicios"),
    SALUD("salud", "Salud"),
    OCIO("ocio", "Ocio"),
    OTROS("otros", "Otros"),
    ;

    companion object {
        /** La categoría de ese slug, o `null` si no existe. */
        fun desdeSlug(slug: String): Categoria? = entries.firstOrNull { it.slug == slug }
    }
}

/**
 * Un ingreso o un gasto ya registrado. El [instante] es absoluto (UTC); el mes al que pertenece
 * se calcula siempre en Bogotá con [Mes.de], nunca en la zona del teléfono (intención I-06).
 */
data class Movimiento(
    val id: String,
    val tipo: TipoDeMovimiento,
    val monto: Dinero,
    val categoria: Categoria,
    val instante: Instant,
) {
    init {
        require(id.isNotBlank()) { "Un movimiento necesita identificador" }
    }

    val esIngreso: Boolean get() = tipo == TipoDeMovimiento.INGRESO
    val esGasto: Boolean get() = tipo == TipoDeMovimiento.GASTO
}
