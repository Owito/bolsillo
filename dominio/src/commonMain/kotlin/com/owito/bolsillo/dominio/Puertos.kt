package com.owito.bolsillo.dominio

import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * Dónde viven los movimientos. Lo implementa `datos` con Room.
 *
 * Es síncrono a propósito: el dominio no conoce corrutinas. Quien llama elige en qué hilo corre.
 */
interface RepositorioDeMovimientos {
    /** Guarda un movimiento nuevo. Un identificador repetido es un error. */
    fun guardar(movimiento: Movimiento)

    /** Borra el movimiento con ese identificador; si no existe, no hace nada. */
    fun borrar(id: String)

    /**
     * Reemplaza el movimiento guardado que tiene el mismo identificador (HU-010). Si no existe, es un
     * error: corregir nunca crea un movimiento.
     */
    fun actualizar(movimiento: Movimiento)

    /** El movimiento con ese identificador, o `null` si no existe. */
    fun deId(id: String): Movimiento?

    /** Los movimientos con instante en `[desde, hasta)`, del más reciente al más antiguo. */
    fun entre(desde: Instant, hasta: Instant): List<Movimiento>

    /** Todos los movimientos, del más reciente al más antiguo. */
    fun todos(): List<Movimiento>

    /** El último movimiento guardado (el de instante más reciente), o `null` si no hay ninguno. */
    fun masReciente(): Movimiento?
}

/**
 * Dónde viven los topes mensuales (HU-006) y la constancia de su aviso. Lo implementa `datos` con
 * Room. Es almacenamiento sin reglas: cuándo se avisa y qué reinicia el aviso lo deciden
 * [RegistrarMovimiento] y [FijarTope]. Una instalación nueva no trae topes.
 */
interface RepositorioDeTopes {
    /** Guarda el tope de su categoría con su constancia de aviso; reemplaza lo que hubiera. */
    fun guardar(tope: Tope, aviso: AvisoDado?)

    /** Quita el tope de esa categoría y su constancia; si no tenía, no hace nada. */
    fun quitar(categoria: Categoria)

    /** Todos los topes, en el orden del sistema de las categorías. */
    fun todos(): List<Tope>

    /** El tope de esa categoría, o `null` si no tiene. */
    fun de(categoria: Categoria): Tope?

    /** La constancia de aviso del tope de esa categoría, o `null` si no se ha avisado o no tiene tope. */
    fun avisoDe(categoria: Categoria): AvisoDado?
}

/** La hora actual. Es un puerto para que las pruebas fijen el reloj. */
fun interface Reloj {
    fun ahora(): Instant

    companion object {
        /** El reloj del sistema, truncado al milisegundo como lo guarda la base. */
        val SISTEMA: Reloj = Reloj { Instant.fromEpochMilliseconds(Clock.System.now().toEpochMilliseconds()) }
    }
}

/** De dónde salen los identificadores de los movimientos nuevos. */
fun interface GeneradorDeIds {
    fun nuevo(): String

    companion object {
        /** Identificadores UUID aleatorios: no chocan aunque se registre sin conexión. */
        val ALEATORIO: GeneradorDeIds = GeneradorDeIds { Uuid.random().toString() }
    }
}
