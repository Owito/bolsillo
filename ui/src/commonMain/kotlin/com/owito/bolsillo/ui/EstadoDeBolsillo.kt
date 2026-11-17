package com.owito.bolsillo.ui

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.owito.bolsillo.dominio.Borrado
import com.owito.bolsillo.dominio.Categoria
import com.owito.bolsillo.dominio.ConsultarMes
import com.owito.bolsillo.dominio.CorregirMovimiento
import com.owito.bolsillo.dominio.Dinero
import com.owito.bolsillo.dominio.Edicion
import com.owito.bolsillo.dominio.EstadoDelTope
import com.owito.bolsillo.dominio.FijarTope
import com.owito.bolsillo.dominio.GastoAcumulado
import com.owito.bolsillo.dominio.GeneradorDeIds
import com.owito.bolsillo.dominio.Mes
import com.owito.bolsillo.dominio.Movimiento
import com.owito.bolsillo.dominio.Perfil
import com.owito.bolsillo.dominio.RegistrarPerfil
import com.owito.bolsillo.dominio.RegistrarMovimiento
import com.owito.bolsillo.dominio.Registro
import com.owito.bolsillo.dominio.Reloj
import com.owito.bolsillo.dominio.RepositorioDeMovimientos
import com.owito.bolsillo.dominio.RepositorioDePerfil
import com.owito.bolsillo.dominio.RepositorioDeTopes
import com.owito.bolsillo.dominio.ResumenDelMes
import com.owito.bolsillo.dominio.TipoDeMovimiento
import com.owito.bolsillo.dominio.Tope
import com.owito.bolsillo.dominio.enBogota
import kotlinx.datetime.LocalDateTime

/**
 * Lo que la interfaz necesita de afuera. Las apps lo arman (inyección manual). Los topes y el perfil no
 * tienen valor por defecto a propósito: si una app olvidara pasar los de la base, se perderían al
 * cerrarla (y la bienvenida saldría cada vez que se abre).
 */
class DependenciasDeBolsillo(
    val repositorio: RepositorioDeMovimientos,
    val topes: RepositorioDeTopes,
    val perfil: RepositorioDePerfil,
    val reloj: Reloj = Reloj.SISTEMA,
    val ids: GeneradorDeIds = GeneradorDeIds.ALEATORIO,
)

/**
 * Lo que se acaba de hacer y todavía se puede deshacer: registrar (D-06), editar o borrar un movimiento
 * (HU-010). Se muestra en el muelle de la pantalla [en] (Inicio tras registrar; Inicio o Historial, de
 * donde se abrió el movimiento, tras editar o borrar) y se descarta al ir a otra (D-23, D-57).
 */
sealed interface Confirmacion {
    val en: Pantalla
    val texto: String
    val descripcionDeDeshacer: String

    /** Si un gasto pasó el tope de su categoría por primera vez en el mes: el aviso que acompaña. */
    val aviso: EstadoDelTope?

    data class DeRegistro(val registro: Registro) : Confirmacion {
        override val en: Pantalla get() = Pantalla.INICIO
        override val texto: String get() = TextosDeMovimiento.guardado(registro.movimiento)
        override val descripcionDeDeshacer: String get() = TextosDeMovimiento.DESHACER_REGISTRO
        override val aviso: EstadoDelTope? get() = registro.aviso
    }

    data class DeEdicion(val edicion: Edicion, override val en: Pantalla) : Confirmacion {
        override val texto: String get() = TextosDeMovimiento.editado(edicion.despues)
        override val descripcionDeDeshacer: String get() = TextosDeMovimiento.DESHACER_CAMBIOS
        override val aviso: EstadoDelTope? get() = edicion.aviso
    }

    data class DeBorrado(val borrado: Borrado, override val en: Pantalla) : Confirmacion {
        override val texto: String get() = TextosDeMovimiento.borrado(borrado.antes)
        override val descripcionDeDeshacer: String get() = TextosDeMovimiento.DESHACER_BORRADO
        override val aviso: EstadoDelTope? get() = null
    }
}

/**
 * El estado de la app: registra, corrige (edita y borra, HU-010), deshace, entrega el resumen de
 * cualquier mes, fija y quita topes (HU-006) y guarda el mes que se está mirando, uno solo para Inicio
 * y las secciones (HU-004). Las lecturas y escrituras son síncronas sobre los puertos (una base local
 * pequeña); cada cambio sube [version] para que las pantallas vuelvan a leer.
 *
 * El mes elegido vive en memoria, como la navegación: al abrir la app de nuevo se vuelve al mes
 * actual (D-36).
 */
@Stable
class EstadoDeBolsillo(private val dependencias: DependenciasDeBolsillo) {
    private val registrarMovimiento = RegistrarMovimiento(dependencias.repositorio, dependencias.topes, dependencias.reloj, dependencias.ids)
    private val corregirMovimiento = CorregirMovimiento(dependencias.repositorio, dependencias.topes, dependencias.reloj)
    private val consultarMes = ConsultarMes(dependencias.repositorio)
    private val fijarTope = FijarTope(dependencias.topes)
    private val registrarPerfil = RegistrarPerfil(dependencias.perfil)

    /** Quien usa la app (HU-011); `null` mientras no se haya registrado: la app muestra la bienvenida. */
    var perfil by mutableStateOf(registrarPerfil.actual())
        private set

    /** Sube con cada registro, corrección, deshacer o cambio de tope. */
    var version by mutableIntStateOf(0)
        private set

    /** Lo recién hecho, mientras se ofrece "Deshacer", con el aviso del tope si lo hubo. */
    var confirmacion by mutableStateOf<Confirmacion?>(null)
        private set

    /** El movimiento que Registro está editando; `null` cuando Registro es para uno nuevo. */
    var editando by mutableStateOf<Movimiento?>(null)
        private set

    /** El mes anterior al actual que se eligió con las flechas; `null` es el mes actual. */
    private var elegido by mutableStateOf<Mes?>(null)

    fun ahora(): LocalDateTime = dependencias.reloj.ahora().enBogota()

    fun mesActual(): Mes = Mes.de(dependencias.reloj.ahora())

    /**
     * El mes que se está mirando, dado el [actual]: el elegido si es anterior; si no, el actual.
     * Sin elegir nada sigue al reloj, así que al cambiar de mes con la app abierta pasa solo al nuevo.
     */
    fun mesElegido(actual: Mes = mesActual()): Mes = elegido?.takeIf { it < actual } ?: actual

    /** Elige [mes]. No se pasa del mes actual de Bogotá: uno igual o posterior vuelve al actual. */
    fun elegirMes(mes: Mes) {
        elegido = mes.takeIf { it < mesActual() }
    }

    fun resumen(mes: Mes): ResumenDelMes = consultarMes.de(mes)

    /** El estado de cada tope en el mes de [resumen]; las categorías sin tope no aparecen. */
    fun estadosDeTopes(resumen: ResumenDelMes): Map<Categoria, EstadoDelTope> =
        com.owito.bolsillo.dominio.estadosDeTopes(dependencias.topes.todos(), resumen.mes, resumen.movimientos)

    /** Fija o ajusta el tope de [categoria] (RF-07). Subirlo reinicia el aviso del mes. */
    fun fijarTope(categoria: Categoria, monto: Dinero): Tope {
        val tope = fijarTope.fijar(categoria, monto)
        version++
        return tope
    }

    /** Quita el tope de [categoria] y su aviso. */
    fun quitarTope(categoria: Categoria) {
        fijarTope.quitar(categoria)
        version++
    }

    /** El gasto acumulado día a día de [resumen], hasta hoy si es el mes actual (HU-007). */
    fun gastoAcumulado(resumen: ResumenDelMes): GastoAcumulado =
        GastoAcumulado.de(resumen.mes, resumen.movimientos, dependencias.reloj.ahora())

    /** Prepara Registro: para un movimiento nuevo ([movimiento] `null`) o para editar [movimiento]. */
    fun abrirRegistro(movimiento: Movimiento?) {
        editando = movimiento
    }

    /**
     * Registra con la hora del reloj, así que el movimiento cae en el mes actual: si se estaba
     * mirando un mes anterior, se vuelve al actual para que se vea lo que cambió (D-37).
     */
    fun registrar(tipo: TipoDeMovimiento, monto: Dinero, categoria: Categoria): Movimiento {
        val registro = registrarMovimiento.registrar(tipo, monto, categoria)
        confirmacion = Confirmacion.DeRegistro(registro)
        elegido = null
        version++
        return registro.movimiento
    }

    /**
     * Guarda la edición del movimiento que Registro tenía cargado (HU-010). El movimiento conserva su
     * instante, así que sigue en su mes: el mes que se mira no cambia. La confirmación va en [en].
     */
    fun guardarEdicion(tipo: TipoDeMovimiento, monto: Dinero, categoria: Categoria, en: Pantalla) {
        val original = editando ?: return
        val edicion = corregirMovimiento.editar(original.id, tipo, monto, categoria)
        editando = null
        confirmacion = Confirmacion.DeEdicion(edicion, en)
        version++
    }

    /** Borra [movimiento] sin pedir confirmación (D-28) y ofrece Deshacer en el muelle de [en]. */
    fun borrar(movimiento: Movimiento, en: Pantalla) {
        confirmacion = Confirmacion.DeBorrado(corregirMovimiento.borrar(movimiento.id), en)
        version++
    }

    /** Deshace lo recién hecho: quita el registro, devuelve el movimiento editado o el borrado, idéntico. */
    fun deshacer() {
        when (val hecha = confirmacion ?: return) {
            is Confirmacion.DeRegistro -> registrarMovimiento.deshacer(hecha.registro.movimiento)
            is Confirmacion.DeEdicion -> corregirMovimiento.deshacer(hecha.edicion)
            is Confirmacion.DeBorrado -> corregirMovimiento.deshacer(hecha.borrado)
        }
        confirmacion = null
        version++
    }

    fun descartarConfirmacion() {
        confirmacion = null
    }

    /**
     * Registra a quien usa la app con lo que escribió en la bienvenida (RF-USU-01). Devuelve `false` si
     * no queda un nombre válido: no se guarda nada y la bienvenida sigue ahí.
     */
    fun registrarPerfil(texto: String): Boolean {
        val nuevo: Perfil = registrarPerfil.registrar(texto) ?: return false
        perfil = nuevo
        return true
    }
}
