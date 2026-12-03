package com.owito.bolsillo.datos

import com.owito.bolsillo.dominio.Perfil
import com.owito.bolsillo.dominio.RepositorioDePerfil
import kotlinx.coroutines.runBlocking

/**
 * El puerto del perfil sobre Room (HU-011). Como los otros repositorios, el `runBlocking` queda en esta
 * capa y hacia afuera solo sale el tipo del dominio. Un nombre guardado que no valga como perfil es un
 * error a la vista, como un slug desconocido (D-13).
 */
class RepositorioDePerfilRoom(base: BaseDeBolsillo) : RepositorioDePerfil {
    private val dao = base.perfil()

    override fun leer(): Perfil? = runBlocking {
        dao.leer()?.let { Perfil.desde(it.nombre) ?: error("Nombre de perfil inválido en la base: '${it.nombre}'") }
    }

    override fun guardar(perfil: Perfil) = runBlocking {
        dao.guardar(PerfilEntidad(nombre = perfil.nombre))
    }
}
