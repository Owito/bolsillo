package com.owito.bolsillo.ui

import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateListOf

/**
 * Los destinos de la app. Con el estado vacío de Inicio son las seis pantallas del diseño.
 * Inicio, Historial, Resumen y Categorías son secciones de la barra; Registro se abre encima.
 */
enum class Pantalla(val etiqueta: String) {
    INICIO("Inicio"),
    REGISTRO("Registrar"),
    HISTORIAL("Historial"),
    RESUMEN("Resumen"),
    CATEGORIAS("Categorías"),
}

/**
 * Navegación propia, sin librería: una pila de pantallas. Inicio siempre queda al fondo, así que
 * Atrás desde cualquier sección vuelve a Inicio y desde Registro vuelve a donde se abrió; solo en
 * Inicio Atrás deja salir de la app.
 */
@Stable
class Navegacion(inicial: Pantalla = Pantalla.INICIO) {
    private val pila = mutableStateListOf<Pantalla>().apply {
        add(Pantalla.INICIO)
        if (inicial != Pantalla.INICIO) add(inicial)
    }

    val actual: Pantalla get() = pila.last()

    /** Si Atrás tiene a dónde volver dentro de la app. */
    val puedeVolver: Boolean get() = pila.size > 1

    fun ir(destino: Pantalla) {
        if (destino == actual) return
        when (destino) {
            Pantalla.INICIO -> {
                pila.clear()
                pila.add(Pantalla.INICIO)
            }
            Pantalla.REGISTRO -> pila.add(Pantalla.REGISTRO)
            else -> {
                pila.clear()
                pila.add(Pantalla.INICIO)
                pila.add(destino)
            }
        }
    }

    /** Vuelve a la pantalla anterior. Devuelve `false` si ya está en Inicio. */
    fun volver(): Boolean {
        if (!puedeVolver) return false
        pila.removeAt(pila.lastIndex)
        return true
    }
}
