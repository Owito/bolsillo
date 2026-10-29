package com.owito.bolsillo.ui.pantallas

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import com.owito.bolsillo.dominio.Movimiento
import com.owito.bolsillo.dominio.ResumenDelMes
import com.owito.bolsillo.ui.Formato
import com.owito.bolsillo.ui.Pantalla
import com.owito.bolsillo.ui.componentes.AccionDelMuelle
import com.owito.bolsillo.ui.componentes.BarraDeCategoria
import com.owito.bolsillo.ui.componentes.BarraDeNavegacion
import com.owito.bolsillo.ui.componentes.BotonRegistrar
import com.owito.bolsillo.ui.componentes.CabeceraDeBloque
import com.owito.bolsillo.ui.componentes.CabeceraDeMes
import com.owito.bolsillo.ui.componentes.ConfirmacionDeRegistro
import com.owito.bolsillo.ui.componentes.DestinoDeBarra
import com.owito.bolsillo.ui.componentes.Divisor
import com.owito.bolsillo.ui.componentes.EstadoVacio
import com.owito.bolsillo.ui.componentes.Iconos
import com.owito.bolsillo.ui.componentes.MarcasDePiezas
import com.owito.bolsillo.ui.componentes.MarcoDePantalla
import com.owito.bolsillo.ui.componentes.MovimientosPorDia
import com.owito.bolsillo.ui.componentes.Tarjeta
import com.owito.bolsillo.ui.componentes.TarjetaDelMes
import com.owito.bolsillo.ui.tema.Medidas
import kotlinx.datetime.LocalDate

/** Etiquetas de prueba de Inicio. */
object MarcasDeInicio {
    const val SALDO = MarcasDePiezas.SALDO
}

/** Cuántos movimientos recientes se ven en Inicio. */
private const val ULTIMOS = 5

/** Cuántas categorías muestra "En qué se te va": las tres mayores. */
private const val MAYORES = 3

/**
 * Inicio (HU-003 y HU-009): el mes, la tarjeta del mes con el saldo, en qué se te va (las tres
 * categorías mayores) y los últimos movimientos agrupados por día. Si el mes no tiene movimientos,
 * la tarjeta en cero y el estado vacío que señala Registrar.
 *
 * El mes va sin flechas: cambiar de mes desde Inicio es de HU-004 y todavía no existe.
 */
@Composable
fun InicioPantalla(
    resumen: ResumenDelMes,
    hoy: LocalDate,
    confirmacion: Movimiento?,
    alRegistrar: () -> Unit,
    alDeshacer: () -> Unit,
    alIr: (Pantalla) -> Unit,
) {
    val vacio = resumen.movimientos.isEmpty()
    val mes = resumen.mes
    val nombreDelMes = Formato.nombreDelMes(mes)
    MarcoDePantalla(
        muelle = {
            if (confirmacion != null) ConfirmacionDeRegistro(confirmacion, alDeshacer)
            AccionDelMuelle { BotonRegistrar(alRegistrar) }
            BarraDeLaApp(Pantalla.INICIO, alIr)
        },
    ) {
        CabeceraDeMes(Formato.mesYAnio(mes))
        TarjetaDelMes(
            rotulo = "Saldo de $nombreDelMes",
            saldo = resumen.balance.saldo,
            ingresos = resumen.balance.ingresos,
            gastos = resumen.balance.gastos,
            dia = hoy.day,
            diasDelMes = Formato.diasDelMes(mes),
            frase = if (vacio) "${nombreDelMes.replaceFirstChar { it.uppercase() }} empieza en limpio" else null,
        )
        if (vacio) {
            EstadoVacio(
                titulo = "Todavía no hay movimientos",
                texto = "Toca Registrar, abajo a la derecha, para anotar tu primer gasto o ingreso: el monto, la categoría y queda guardado.",
            )
        } else {
            val conGastos = resumen.porCategoria.filter { it.total > 0 }.take(MAYORES)
            if (conGastos.isNotEmpty()) {
                Column {
                    CabeceraDeBloque("En qué se te va", "Ver resumen") { alIr(Pantalla.RESUMEN) }
                    Tarjeta(relleno = PaddingValues(horizontal = Medidas.e4, vertical = Medidas.e1)) {
                        conGastos.forEachIndexed { i, total ->
                            if (i > 0) Divisor()
                            // La barra mide la parte del total de gastos del mes; la mayor va en su color.
                            BarraDeCategoria(total, proporcion = total.decimas / 1000f, destacada = i == 0, conPorcentaje = false)
                        }
                    }
                }
            }
            Column {
                CabeceraDeBloque("Movimientos", "Ver todo") { alIr(Pantalla.HISTORIAL) }
                MovimientosPorDia(resumen.movimientos.take(ULTIMOS), hoy)
            }
        }
    }
}

/** La barra de navegación con las cuatro secciones de la app. */
@Composable
fun BarraDeLaApp(actual: Pantalla, alIr: (Pantalla) -> Unit) {
    val secciones = listOf(
        Pantalla.INICIO to Iconos.inicio,
        Pantalla.HISTORIAL to Iconos.historial,
        Pantalla.RESUMEN to Iconos.resumen,
        Pantalla.CATEGORIAS to Iconos.categorias,
    )
    BarraDeNavegacion(
        secciones.map { (pantalla, icono) ->
            DestinoDeBarra(pantalla.etiqueta, icono, pantalla == actual) { alIr(pantalla) }
        },
    )
}
