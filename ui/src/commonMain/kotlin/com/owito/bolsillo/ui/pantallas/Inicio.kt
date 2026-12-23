package com.owito.bolsillo.ui.pantallas

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.owito.bolsillo.dominio.Movimiento
import com.owito.bolsillo.dominio.ResumenDelMes
import com.owito.bolsillo.ui.Confirmacion
import com.owito.bolsillo.ui.Formato
import com.owito.bolsillo.ui.Pantalla
import com.owito.bolsillo.ui.componentes.BarraDeCategoria
import com.owito.bolsillo.ui.componentes.BarraDeNavegacion
import com.owito.bolsillo.ui.componentes.CabeceraDeBloque
import com.owito.bolsillo.ui.componentes.DestinoDeBarra
import com.owito.bolsillo.ui.componentes.Divisor
import com.owito.bolsillo.ui.componentes.EstadoVacio
import com.owito.bolsillo.ui.componentes.Iconos
import com.owito.bolsillo.ui.componentes.MarcasDePiezas
import com.owito.bolsillo.ui.componentes.MarcoDePantalla
import com.owito.bolsillo.ui.componentes.MesDePantalla
import com.owito.bolsillo.ui.componentes.MovimientosPorDia
import com.owito.bolsillo.ui.componentes.SelectorDeMes
import com.owito.bolsillo.ui.componentes.Tarjeta
import com.owito.bolsillo.ui.componentes.TarjetaDelMes
import com.owito.bolsillo.ui.tema.Bolsillo
import com.owito.bolsillo.ui.tema.Medidas
import kotlinx.datetime.LocalDate

/** Etiquetas de prueba de Inicio. */
object MarcasDeInicio {
    const val SALDO = MarcasDePiezas.SALDO
    const val SALUDO = "inicio-saludo"
}

/** Cuántos movimientos recientes se ven en Inicio. */
private const val ULTIMOS = 5

/** Cuántas categorías muestra "En qué se te va": las tres mayores. */
private const val MAYORES = 3

/**
 * Inicio (HU-003, HU-004 y HU-009): el mes con sus flechas (‹ Octubre 2026 ›), la tarjeta del mes con
 * el saldo, en qué se te va (las tres categorías mayores) y los últimos movimientos agrupados por día.
 * Si el mes no tiene movimientos, la tarjeta en cero y un estado vacío: en el mes actual señala
 * Registrar; en uno anterior dice que ese mes quedó sin movimientos y que lo de hoy va al actual.
 *
 * Tocar uno de los últimos movimientos abre su hoja de detalle para editarlo o borrarlo (HU-010), la
 * misma que en el Historial; la confirmación con Deshacer queda aquí, en el muelle.
 *
 * Arriba de todo, el [saludo] con el nombre del perfil del primer uso (HU-011), si lo hay.
 */
@Composable
fun InicioPantalla(
    resumen: ResumenDelMes,
    mes: MesDePantalla,
    hoy: LocalDate,
    confirmacion: Confirmacion?,
    alRegistrar: () -> Unit,
    alDeshacer: () -> Unit,
    alIr: (Pantalla) -> Unit,
    alEditar: (Movimiento) -> Unit = {},
    alBorrar: (Movimiento) -> Unit = {},
    saludo: String? = null,
) {
    var detalleDe by remember { mutableStateOf<Movimiento?>(null) }
    val vacio = resumen.movimientos.isEmpty()
    val elMes = resumen.mes
    val nombreDelMes = Formato.nombreDelMes(elMes)
    val conMayuscula = nombreDelMes.replaceFirstChar { it.uppercase() }
    val dias = elMes.dias()
    MarcoDePantalla(muelle = MuelleDeSeccion(Pantalla.INICIO, alRegistrar, alIr, confirmacion, alDeshacer)) {
        if (saludo != null) {
            Text(saludo, style = Bolsillo.tipografia.seccion, color = Bolsillo.colores.tinta, modifier = Modifier.testTag(MarcasDeInicio.SALUDO))
        }
        SelectorDeMes(mes, destacado = true)
        TarjetaDelMes(
            rotulo = "Saldo de $nombreDelMes",
            saldo = resumen.balance.saldo,
            ingresos = resumen.balance.ingresos,
            gastos = resumen.balance.gastos,
            // Un mes anterior ya terminó: la cinta va llena y lo dice con la fecha.
            avance = if (mes.esElActual) "Día ${hoy.day} de $dias" else "Terminó el $dias de $nombreDelMes",
            fraccionDelMes = if (mes.esElActual) hoy.day.toFloat() / dias else 1f,
            frase = when {
                !vacio -> null
                mes.esElActual -> "$conMayuscula empieza en limpio"
                else -> "$conMayuscula no tuvo movimientos"
            },
        )
        if (vacio && mes.esElActual) {
            EstadoVacio(
                titulo = "Todavía no hay movimientos",
                texto = "Toca Registrar, abajo a la derecha, para anotar tu primer gasto o ingreso: el monto, la categoría y queda guardado.",
            )
        } else if (vacio) {
            EstadoVacio(
                titulo = "Sin movimientos en ${Formato.mesEnFrase(elMes)}",
                texto = "Lo que registres hoy queda en ${Formato.mesEnFrase(mes.actual)}. " +
                    "Con la flecha de la derecha, junto al mes, vuelves a ${Formato.nombreDelMes(mes.actual)}.",
                senalaRegistrar = false,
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
                MovimientosPorDia(resumen.movimientos.take(ULTIMOS), hoy, alTocar = { detalleDe = it })
            }
        }
    }
    detalleDe?.let { movimiento ->
        HojaDelMovimiento(
            movimiento = movimiento,
            hoy = hoy,
            alEditar = { alEditar(movimiento) },
            alBorrar = { alBorrar(movimiento) },
            alCerrar = { detalleDe = null },
        )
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
