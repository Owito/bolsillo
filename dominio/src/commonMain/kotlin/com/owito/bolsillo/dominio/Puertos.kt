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

    /** Los movimientos con instante en `[desde, hasta)`, del más reciente al más antiguo. */
    fun entre(desde: Instant, hasta: Instant): List<Movimiento>

    /** Todos los movimientos, del más reciente al más antiguo. */
    fun todos(): List<Movimiento>

    /** El último movimiento guardado (el de instante más reciente), o `null` si no hay ninguno. */
    fun masReciente(): Movimiento?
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
