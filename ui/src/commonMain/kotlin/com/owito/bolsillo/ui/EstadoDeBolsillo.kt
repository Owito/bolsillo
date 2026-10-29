package com.owito.bolsillo.ui

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.owito.bolsillo.dominio.Categoria
import com.owito.bolsillo.dominio.ConsultarMes
import com.owito.bolsillo.dominio.Dinero
import com.owito.bolsillo.dominio.EstadoDelTope
import com.owito.bolsillo.dominio.FijarTope
import com.owito.bolsillo.dominio.GastoAcumulado
import com.owito.bolsillo.dominio.GeneradorDeIds
import com.owito.bolsillo.dominio.Mes
import com.owito.bolsillo.dominio.Movimiento
import com.owito.bolsillo.dominio.RegistrarMovimiento
import com.owito.bolsillo.dominio.Registro
import com.owito.bolsillo.dominio.Reloj
import com.owito.bolsillo.dominio.RepositorioDeMovimientos
import com.owito.bolsillo.dominio.RepositorioDeTopes
import com.owito.bolsillo.dominio.ResumenDelMes
import com.owito.bolsillo.dominio.TipoDeMovimiento
import com.owito.bolsillo.dominio.Tope
import com.owito.bolsillo.dominio.enBogota
import kotlinx.datetime.LocalDateTime

/**
 * Lo que la interfaz necesita de afuera. Las apps lo arman (inyección manual). Los topes no tienen
 * valor por defecto a propósito: si una app olvidara pasar los de la base, se perderían al cerrarla.
 */
class DependenciasDeBolsillo(
    val repositorio: RepositorioDeMovimientos,
    val topes: RepositorioDeTopes,
    val reloj: Reloj = Reloj.SISTEMA,
    val ids: GeneradorDeIds = GeneradorDeIds.ALEATORIO,
)

/**
 * El estado de la app: registra, deshace, entrega el resumen de cualquier mes, fija y quita topes
 * (HU-006) y guarda el mes que se está mirando, uno solo para Inicio y las secciones (HU-004). Las
 * lecturas y escrituras son síncronas sobre los puertos (una base local pequeña); cada cambio sube
 * [version] para que las pantallas vuelvan a leer.
 *
 * El mes elegido vive en memoria, como la navegación: al abrir la app de nuevo se vuelve al mes
 * actual (D-36).
 */
@Stable
class EstadoDeBolsillo(private val dependencias: DependenciasDeBolsillo) {
    private val registrarMovimiento = RegistrarMovimiento(dependencias.repositorio, dependencias.topes, dependencias.reloj, dependencias.ids)
    private val consultarMes = ConsultarMes(dependencias.repositorio)
    private val fijarTope = FijarTope(dependencias.topes)

    /** Sube con cada registro, deshacer o cambio de tope. */
    var version by mutableIntStateOf(0)
        private set

    /**
     * El registro recién hecho, mientras se ofrece "Deshacer": el movimiento y, si pasó el tope de su
     * categoría por primera vez en el mes, el aviso que se muestra con la confirmación.
     */
    var confirmacion by mutableStateOf<Registro?>(null)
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

    /**
     * Registra con la hora del reloj, así que el movimiento cae en el mes actual: si se estaba
     * mirando un mes anterior, se vuelve al actual para que se vea lo que cambió (D-37).
     */
    fun registrar(tipo: TipoDeMovimiento, monto: Dinero, categoria: Categoria): Movimiento {
        val registro = registrarMovimiento.registrar(tipo, monto, categoria)
        confirmacion = registro
        elegido = null
        version++
        return registro.movimiento
    }

    fun deshacer() {
        val recien = confirmacion ?: return
        registrarMovimiento.deshacer(recien.movimiento)
        confirmacion = null
        version++
    }

    fun descartarConfirmacion() {
        confirmacion = null
    }
}
