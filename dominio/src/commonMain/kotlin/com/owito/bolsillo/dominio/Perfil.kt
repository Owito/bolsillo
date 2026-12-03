package com.owito.bolsillo.dominio

/**
 * El registro local de quien usa Bolsillo (HU-011, D-62): el nombre o alias con que la app lo saluda.
 * No es una cuenta: no hay contraseña, ni servidor, ni nada que salga del teléfono (I-02). Se pide una
 * sola vez, la primera vez que se abre la app, y se guarda junto a los movimientos.
 *
 * El nombre llega sin espacios a los lados y mide de 1 a [NOMBRE_MAXIMO] caracteres.
 */
data class Perfil(val nombre: String) {
    init {
        require(nombre == nombre.trim()) { "El nombre del perfil no puede tener espacios a los lados" }
        require(nombre.length in 1..NOMBRE_MAXIMO) { "El nombre del perfil mide de 1 a $NOMBRE_MAXIMO caracteres" }
    }

    companion object {
        /** Lo que cabe en el saludo de Inicio sin cortarse a 360 dp con la letra al 130 %. */
        const val NOMBRE_MAXIMO = 30

        /**
         * El perfil para lo que se escribió, sin los espacios de los lados, o `null` si no queda nada o
         * pasa de [NOMBRE_MAXIMO]: lo que no vale no se registra y la pantalla lo dice.
         */
        fun desde(texto: String): Perfil? = texto.trim().takeIf { it.length in 1..NOMBRE_MAXIMO }?.let(::Perfil)
    }
}

/**
 * Dónde vive el perfil. Lo implementa `datos` con Room. Hay a lo sumo uno: una instalación nueva no
 * trae ninguno y guardar otro reemplaza el anterior.
 */
interface RepositorioDePerfil {
    /** El perfil registrado, o `null` si todavía no se ha registrado nadie en este teléfono. */
    fun leer(): Perfil?

    /** Guarda [perfil]; reemplaza el que hubiera. */
    fun guardar(perfil: Perfil)
}

/**
 * Registrar a quien usa la app la primera vez que la abre (RF-USU-01). Lo que se escribió se recorta;
 * si no queda un nombre válido no se guarda nada y se devuelve `null`.
 */
class RegistrarPerfil(private val repositorio: RepositorioDePerfil) {
    /** El perfil registrado, o `null` si hay que mostrar la bienvenida. */
    fun actual(): Perfil? = repositorio.leer()

    fun registrar(texto: String): Perfil? {
        val perfil = Perfil.desde(texto) ?: return null
        repositorio.guardar(perfil)
        return perfil
    }
}

/** Un perfil que vive en memoria: para pruebas y para mirar las pantallas sin base. */
class RepositorioDePerfilEnMemoria(inicial: Perfil? = null) : RepositorioDePerfil {
    private var perfil: Perfil? = inicial

    override fun leer(): Perfil? = perfil

    override fun guardar(perfil: Perfil) {
        this.perfil = perfil
    }
}
