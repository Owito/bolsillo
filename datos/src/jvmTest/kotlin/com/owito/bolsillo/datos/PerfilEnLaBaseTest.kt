package com.owito.bolsillo.datos

import com.owito.bolsillo.dominio.Perfil
import com.owito.bolsillo.dominio.RegistrarPerfil
import com.owito.bolsillo.dominio.RepositorioDePerfil
import com.owito.bolsillo.dominio.RepositorioDePerfilEnMemoria
import kotlinx.coroutines.runBlocking
import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * HU-011 (D-62) sobre SQLite real en disco: el perfil del primer uso sobrevive a cerrar la app (si no,
 * la bienvenida saldría cada vez) y el de Room se comporta igual que el de memoria.
 */
class PerfilEnLaBaseTest {

    private val carpeta: File = Files.createTempDirectory("bolsillo-perfil").toFile()
    private val archivo = File(carpeta, BaseDeBolsillo.ARCHIVO)
    private val abiertas = mutableListOf<BaseDeBolsillo>()

    @AfterTest
    fun limpiar() {
        abiertas.forEach { it.close() }
        carpeta.deleteRecursively()
    }

    private fun abrir(): BaseDeBolsillo = abrirBaseDeBolsillo(archivo).also { abiertas += it }

    private fun cerrar(base: BaseDeBolsillo) {
        base.close()
        abiertas.remove(base)
    }

    @Test
    fun unaBaseNuevaNoTienePerfil() {
        assertNull(RepositorioDePerfilRoom(abrir()).leer())
    }

    @Test
    fun elPerfilSobreviveACerrarYReabrir() {
        val base = abrir()
        RegistrarPerfil(RepositorioDePerfilRoom(base)).registrar("  Carlos  ")
        cerrar(base)

        assertEquals(Perfil("Carlos"), RepositorioDePerfilRoom(abrir()).leer())
    }

    @Test
    fun guardarOtroReemplazaElAnteriorYQuedaUnaSolaFila() {
        val base = abrir()
        val repositorio = RepositorioDePerfilRoom(base)
        repositorio.guardar(Perfil("Wilmer"))
        repositorio.guardar(Perfil("Arneth"))
        cerrar(base)

        val otra = abrir()
        assertEquals(Perfil("Arneth"), RepositorioDePerfilRoom(otra).leer())
        assertEquals(PerfilEntidad(PerfilEntidad.UNICO, "Arneth"), runBlocking { otra.perfil().leer() })
    }

    @Test
    fun elDeRoomSeComportaComoElDeMemoria() {
        fun recorrido(repositorio: RepositorioDePerfil): List<Perfil?> {
            val registrar = RegistrarPerfil(repositorio)
            return listOf(
                registrar.actual(),
                registrar.registrar(" "),
                registrar.actual(),
                registrar.registrar("Camily"),
                registrar.registrar("a".repeat(Perfil.NOMBRE_MAXIMO + 1)),
                registrar.actual(),
            )
        }
        assertEquals(recorrido(RepositorioDePerfilEnMemoria()), recorrido(RepositorioDePerfilRoom(abrir())))
    }
}
