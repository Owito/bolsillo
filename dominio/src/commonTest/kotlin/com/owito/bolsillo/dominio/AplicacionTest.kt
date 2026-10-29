package com.owito.bolsillo.dominio

import kotlin.test.Test
import kotlin.test.assertEquals

class AplicacionTest {
    @Test
    fun elNombreDeLaAppEsBolsillo() {
        assertEquals("Bolsillo", Aplicacion.NOMBRE)
    }
}
