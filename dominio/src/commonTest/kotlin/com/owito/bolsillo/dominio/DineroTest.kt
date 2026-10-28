package com.owito.bolsillo.dominio

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

/** I-03: un monto es un `Long` de pesos mayor que cero. */
class DineroTest {

    @Test
    fun rechazaCero() {
        assertFailsWith<IllegalArgumentException> { Dinero(0) }
    }

    @Test
    fun rechazaNegativos() {
        assertFailsWith<IllegalArgumentException> { Dinero(-1) }
        assertFailsWith<IllegalArgumentException> { Dinero(-18_500) }
        assertFailsWith<IllegalArgumentException> { Dinero(Long.MIN_VALUE) }
    }

    @Test
    fun rechazaLoQuePasaDelMaximo() {
        assertFailsWith<IllegalArgumentException> { Dinero(Dinero.MAXIMO + 1) }
    }

    @Test
    fun aceptaDesdeUnPesoHastaElMaximo() {
        assertEquals(1L, Dinero(1).pesos)
        assertEquals(18_500L, Dinero(18_500).pesos)
        assertEquals(Dinero.MAXIMO, Dinero(Dinero.MAXIMO).pesos)
    }

    @Test
    fun elMaximoCabeEnLosDigitosDelTeclado() {
        assertEquals(Dinero.DIGITOS_MAXIMOS, Dinero.MAXIMO.toString().length)
    }

    @Test
    fun siEsValidoDevuelveNuloEnVezDeFallar() {
        assertNull(Dinero.siEsValido(0))
        assertNull(Dinero.siEsValido(-5))
        assertNull(Dinero.siEsValido(Dinero.MAXIMO + 1))
        assertEquals(Dinero(18_500), Dinero.siEsValido(18_500))
    }
}
