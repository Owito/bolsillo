package com.owito.bolsillo.ui

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.owito.bolsillo.dominio.Categoria
import com.owito.bolsillo.dominio.ConsultarMes
import com.owito.bolsillo.dominio.Dinero
import com.owito.bolsillo.dominio.GeneradorDeIds
import com.owito.bolsillo.dominio.Mes
import com.owito.bolsillo.dominio.Movimiento
import com.owito.bolsillo.dominio.RegistrarMovimiento
import com.owito.bolsillo.dominio.Reloj
import com.owito.bolsillo.dominio.RepositorioDeMovimientos
import com.owito.bolsillo.dominio.ResumenDelMes
import com.owito.bolsillo.dominio.TipoDeMovimiento
import com.owito.bolsillo.dominio.enBogota
import kotlinx.datetime.LocalDateTime
import kotlin.time.Instant

/** Lo que la interfaz necesita de afuera. Las apps lo arman (inyección manual). */
class DependenciasDeBolsillo(
    val repositorio: RepositorioDeMovimientos,
    val reloj: Reloj = Reloj.SISTEMA,
    val ids: GeneradorDeIds = GeneradorDeIds.ALEATORIO,
)

/**
 * El estado de la app: registra, deshace y entrega el resumen de cualquier mes. Las lecturas y
 * escrituras son síncronas sobre el puerto (una base local pequeña); cada cambio sube [version]
 * para que las pantallas vuelvan a leer.
 */
@Stable
class EstadoDeBolsillo(private val dependencias: DependenciasDeBolsillo) {
    private val registrarMovimiento = RegistrarMovimiento(dependencias.repositorio, dependencias.reloj, dependencias.ids)
    private val consultarMes = ConsultarMes(dependencias.repositorio)

    /** Sube con cada registro o deshacer. */
    var version by mutableIntStateOf(0)
        private set

    /** El movimiento recién registrado, mientras se ofrece "Deshacer". */
    var confirmacion by mutableStateOf<Movimiento?>(null)
        private set

    fun ahora(): LocalDateTime = dependencias.reloj.ahora().enBogota()

    fun mesActual(): Mes = Mes.de(dependencias.reloj.ahora())

    fun resumen(mes: Mes): ResumenDelMes = consultarMes.de(mes)

    /** El instante del último movimiento guardado: lo que dice el sello de Inicio. */
    fun ultimoGuardado(): Instant? = dependencias.repositorio.masReciente()?.instante

    fun registrar(tipo: TipoDeMovimiento, monto: Dinero, categoria: Categoria): Movimiento {
        val movimiento = registrarMovimiento.registrar(tipo, monto, categoria)
        confirmacion = movimiento
        version++
        return movimiento
    }

    fun deshacer() {
        val recien = confirmacion ?: return
        registrarMovimiento.deshacer(recien)
        confirmacion = null
        version++
    }

    fun descartarConfirmacion() {
        confirmacion = null
    }
}
