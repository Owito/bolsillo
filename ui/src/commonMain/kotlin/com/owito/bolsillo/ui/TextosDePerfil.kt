package com.owito.bolsillo.ui

import com.owito.bolsillo.dominio.Perfil

/**
 * Los textos del registro del primer uso (HU-011, D-62). Dicen lo que es (un nombre que se queda en el
 * teléfono) y lo que no es (una cuenta con contraseña o algo que sale a internet), sin tecnicismos.
 */
object TextosDePerfil {
    const val TITULO = "Te damos la bienvenida a Bolsillo"
    const val EXPLICACION =
        "Antes de empezar, escribe tu nombre o un alias. Se guarda solo en este teléfono: no es una cuenta, " +
            "no lleva contraseña y no sale a internet."
    const val ROTULO = "Tu nombre o alias"
    const val EMPEZAR = "Empezar"
    const val FALTA_NOMBRE = "Escribe tu nombre o un alias para empezar."

    /** Cuántos caracteres lleva el campo, para quien se acerca al máximo. */
    fun contador(escritos: Int): String = "$escritos de ${Perfil.NOMBRE_MAXIMO}"

    /** El saludo de Inicio. */
    fun saludo(perfil: Perfil): String = "Hola, ${perfil.nombre}"
}
