package com.owito.bolsillo.ui.pantallas

import com.owito.bolsillo.dominio.Categoria
import com.owito.bolsillo.dominio.Dinero
import com.owito.bolsillo.dominio.GeneradorDeIds
import com.owito.bolsillo.dominio.Movimiento
import com.owito.bolsillo.dominio.Perfil
import com.owito.bolsillo.dominio.Reloj
import com.owito.bolsillo.dominio.RepositorioDeMovimientosEnMemoria
import com.owito.bolsillo.dominio.RepositorioDePerfilEnMemoria
import com.owito.bolsillo.dominio.RepositorioDeTopesEnMemoria
import com.owito.bolsillo.dominio.TipoDeMovimiento
import com.owito.bolsillo.dominio.Tope
import com.owito.bolsillo.dominio.ZONA_BOGOTA
import com.owito.bolsillo.ui.DependenciasDeBolsillo
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toInstant
import kotlin.time.Instant

/** Datos de prueba: el octubre de los mockups (ingresos 3.200.000, gastos 2.145.300). */
object Datos {
    fun bogota(mes: Int, dia: Int, hora: Int, minuto: Int): Instant =
        LocalDateTime(2026, mes, dia, hora, minuto).toInstant(ZONA_BOGOTA)

    /** El 28 de octubre de 2026 a las 10:22, hora de Bogotá. */
    val AHORA: Instant = bogota(10, 28, 10, 22)

    fun octubreDelMockup(): List<Movimiento> = listOf(
        Movimiento("i1", TipoDeMovimiento.INGRESO, Dinero(3_200_000), Categoria.OTROS, bogota(10, 27, 8, 15)),
        Movimiento("g1", TipoDeMovimiento.GASTO, Dinero(812_400), Categoria.MERCADO, bogota(10, 3, 9, 45)),
        Movimiento("g2", TipoDeMovimiento.GASTO, Dinero(486_900), Categoria.SERVICIOS, bogota(10, 5, 12, 30)),
        Movimiento("g3", TipoDeMovimiento.GASTO, Dinero(318_000), Categoria.TRANSPORTE, bogota(10, 9, 7, 5)),
        Movimiento("g4", TipoDeMovimiento.GASTO, Dinero(236_000), Categoria.OCIO, bogota(10, 25, 16, 10)),
        Movimiento("g5", TipoDeMovimiento.GASTO, Dinero(150_000), Categoria.OTROS, bogota(10, 20, 21, 5)),
        Movimiento("g6", TipoDeMovimiento.GASTO, Dinero(142_000), Categoria.SALUD, bogota(10, 26, 19, 30)),
    )

    /**
     * Septiembre de 2026 (HU-004): un ingreso de 2.900.000 y tres gastos que suman 125.000. El de las
     * 11:30 p. m. del 30 es de septiembre en Bogotá, aunque en UTC ya sea 1 de octubre (I-06).
     */
    fun septiembre(): List<Movimiento> = listOf(
        Movimiento("s1", TipoDeMovimiento.INGRESO, Dinero(2_900_000), Categoria.OTROS, bogota(9, 5, 8, 0)),
        Movimiento("s2", TipoDeMovimiento.GASTO, Dinero(60_000), Categoria.MERCADO, bogota(9, 12, 10, 40)),
        Movimiento("s3", TipoDeMovimiento.GASTO, Dinero(25_000), Categoria.TRANSPORTE, bogota(9, 12, 18, 5)),
        Movimiento("s4", TipoDeMovimiento.GASTO, Dinero(40_000), Categoria.OCIO, bogota(9, 30, 23, 30)),
    )

    /** Quien usa la app en las pruebas que empiezan en Inicio: ya pasó por la bienvenida (HU-011). */
    val PERFIL = Perfil("Camily")

    /**
     * Las dependencias en memoria, el repositorio de movimientos y el de topes (que empieza con [topes]).
     * Con [perfil] en `null` la app abre en la bienvenida, como una instalación nueva.
     */
    fun dependencias(
        movimientos: List<Movimiento> = octubreDelMockup(),
        ahora: Instant = AHORA,
        topes: List<Tope> = emptyList(),
        perfil: Perfil? = PERFIL,
    ): Triple<DependenciasDeBolsillo, RepositorioDeMovimientosEnMemoria, RepositorioDeTopesEnMemoria> {
        val repositorio = RepositorioDeMovimientosEnMemoria(movimientos)
        val deTopes = RepositorioDeTopesEnMemoria(topes)
        var n = 0
        val dependencias = DependenciasDeBolsillo(
            repositorio, deTopes, RepositorioDePerfilEnMemoria(perfil), Reloj { ahora }, GeneradorDeIds { "nuevo-${++n}" },
        )
        return Triple(dependencias, repositorio, deTopes)
    }
}
