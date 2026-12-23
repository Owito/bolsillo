package com.owito.bolsillo.dominio

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

/** El registro local del primer uso (HU-011, RF-USU-01, D-62), un caso por regla. */
class RegistrarPerfilTest {

    @Test
    fun unaInstalacionNuevaNoTienePerfil() {
        assertNull(RegistrarPerfil(RepositorioDePerfilEnMemoria()).actual())
    }

    @Test
    fun registrarGuardaElNombreSinLosEspaciosDeLosLados() {
        val repositorio = RepositorioDePerfilEnMemoria()
        val perfil = RegistrarPerfil(repositorio).registrar("  Camily  ")
        assertEquals(Perfil("Camily"), perfil)
        assertEquals(Perfil("Camily"), repositorio.leer())
    }

    @Test
    fun unNombreEnBlancoNoSeRegistra() {
        val repositorio = RepositorioDePerfilEnMemoria()
        val registrar = RegistrarPerfil(repositorio)
        listOf("", " ", "\t \n").forEach { assertNull(registrar.registrar(it), "'$it' no es un nombre") }
        assertNull(repositorio.leer())
    }

    @Test
    fun elNombreMideComoMaximoTreintaCaracteres() {
        val registrar = RegistrarPerfil(RepositorioDePerfilEnMemoria())
        val treinta = "a".repeat(Perfil.NOMBRE_MAXIMO)
        assertEquals(Perfil(treinta), registrar.registrar(treinta))
        assertNull(registrar.registrar(treinta + "b"))
        assertEquals(Perfil(treinta), registrar.actual(), "Lo que no vale no reemplaza al perfil guardado")
    }

    @Test
    fun registrarOtraVezReemplazaElPerfil() {
        val registrar = RegistrarPerfil(RepositorioDePerfilEnMemoria(Perfil("Wilmer")))
        registrar.registrar("Arneth")
        assertEquals(Perfil("Arneth"), registrar.actual())
    }

    @Test
    fun unPerfilNoSeArmaConUnNombreInvalido() {
        assertFailsWith<IllegalArgumentException> { Perfil("") }
        assertFailsWith<IllegalArgumentException> { Perfil(" Ana") }
        assertFailsWith<IllegalArgumentException> { Perfil("a".repeat(Perfil.NOMBRE_MAXIMO + 1)) }
    }
}
