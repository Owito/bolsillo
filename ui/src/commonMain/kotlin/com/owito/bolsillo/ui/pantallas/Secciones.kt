package com.owito.bolsillo.ui.pantallas

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.owito.bolsillo.dominio.GastoAcumulado
import com.owito.bolsillo.dominio.Movimiento
import com.owito.bolsillo.dominio.ResumenDelMes
import com.owito.bolsillo.ui.Confirmacion
import com.owito.bolsillo.ui.Formato
import com.owito.bolsillo.ui.Pantalla
import com.owito.bolsillo.ui.componentes.AccionDelMuelle
import com.owito.bolsillo.ui.componentes.BarraDeCategoria
import com.owito.bolsillo.ui.componentes.BotonRegistrar
import com.owito.bolsillo.ui.componentes.CabeceraDePantalla
import com.owito.bolsillo.ui.componentes.ConfirmacionConDeshacer
import com.owito.bolsillo.ui.componentes.EstadoVacio
import com.owito.bolsillo.ui.componentes.FiltroEnChips
import com.owito.bolsillo.ui.componentes.FranjaDeFlujo
import com.owito.bolsillo.ui.componentes.GastoDiaADia
import com.owito.bolsillo.ui.componentes.MarcoDePantalla
import com.owito.bolsillo.ui.componentes.MesDePantalla
import com.owito.bolsillo.ui.componentes.MovimientosPorDia
import com.owito.bolsillo.ui.componentes.OpcionDeFiltro
import com.owito.bolsillo.ui.componentes.SelectorDeMes
import com.owito.bolsillo.ui.componentes.Tarjeta
import com.owito.bolsillo.ui.componentes.bordeSuperior
import com.owito.bolsillo.ui.componentes.conTope
import com.owito.bolsillo.ui.tema.Bolsillo
import com.owito.bolsillo.ui.tema.Medidas
import com.owito.bolsillo.ui.tema.Movimiento as Mov
import com.owito.bolsillo.ui.tema.TipografiaDeBolsillo
import kotlinx.datetime.LocalDate

/** Etiquetas de prueba de las secciones. */
object MarcasDeSecciones {
    const val SALDO_DEL_RESUMEN = "saldo-del-resumen"
    const val BARRAS_DEL_RESUMEN = "barras-del-resumen"
    const val SIN_GASTOS = "resumen-sin-gastos"
}

/**
 * El muelle de Inicio y de las secciones: la confirmación con Deshacer si hay una para esta pantalla,
 * Registrar anclado a la derecha y la barra de navegación.
 */
internal fun MuelleDeSeccion(
    actual: Pantalla,
    alRegistrar: () -> Unit,
    alIr: (Pantalla) -> Unit,
    confirmacion: Confirmacion? = null,
    alDeshacer: () -> Unit = {},
): @Composable ColumnScope.() -> Unit = {
    if (confirmacion != null) {
        ConfirmacionConDeshacer(confirmacion.texto, confirmacion.aviso, alDeshacer, confirmacion.descripcionDeDeshacer)
    }
    AccionDelMuelle { BotonRegistrar(alRegistrar) }
    BarraDeLaApp(actual, alIr)
}

/** El título de una sección y, debajo, el selector del mes que se está mirando (HU-004). */
@Composable
internal fun CabeceraDeSeccion(titulo: String, mes: MesDePantalla) {
    Column {
        CabeceraDePantalla(titulo)
        SelectorDeMes(mes, destacado = false)
    }
}

/** Qué movimientos muestra el Historial. */
enum class FiltroDeHistorial(val rotulo: String) {
    TODOS("Todos"),
    GASTOS("Gastos"),
    INGRESOS("Ingresos"),
}

/**
 * Historial (HU-004, RF-05): el mes con sus flechas, cuánto entró y salió, el filtro Todos, Gastos o
 * Ingresos y los movimientos del mes agrupados por día de Bogotá, del más reciente al más antiguo.
 * Cada día dice lo que entró y lo que salió entre las filas que se ven (D-35): con el filtro de
 * gastos, solo lo que salió. Un mes sin movimientos lo dice.
 *
 * Tocar un movimiento abre su hoja de detalle para editarlo o borrarlo (HU-010); después de editar o
 * borrar se vuelve aquí, con la confirmación y Deshacer en el muelle.
 */
@Composable
fun HistorialPantalla(
    resumen: ResumenDelMes,
    mes: MesDePantalla,
    hoy: LocalDate,
    alRegistrar: () -> Unit,
    alIr: (Pantalla) -> Unit,
    confirmacion: Confirmacion? = null,
    alDeshacer: () -> Unit = {},
    alEditar: (Movimiento) -> Unit = {},
    alBorrar: (Movimiento) -> Unit = {},
) {
    var filtro by remember { mutableStateOf(FiltroDeHistorial.TODOS) }
    var detalleDe by remember { mutableStateOf<Movimiento?>(null) }
    MarcoDePantalla(muelle = MuelleDeSeccion(Pantalla.HISTORIAL, alRegistrar, alIr, confirmacion, alDeshacer)) {
        val colores = Bolsillo.colores
        CabeceraDeSeccion("Historial", mes)
        Tarjeta {
            FranjaDeFlujo(resumen.balance.ingresos, resumen.balance.gastos, PaddingValues(horizontal = Medidas.e4, vertical = Medidas.e3))
        }
        FiltroEnChips(FiltroDeHistorial.entries.map { OpcionDeFiltro(it, it.rotulo) }, filtro) { filtro = it }
        val visibles = when (filtro) {
            FiltroDeHistorial.TODOS -> resumen.movimientos
            FiltroDeHistorial.GASTOS -> resumen.movimientos.filter { it.esGasto }
            FiltroDeHistorial.INGRESOS -> resumen.movimientos.filter { it.esIngreso }
        }
        if (visibles.isEmpty()) {
            val que = when (filtro) {
                FiltroDeHistorial.TODOS -> "movimientos"
                FiltroDeHistorial.GASTOS -> "gastos"
                FiltroDeHistorial.INGRESOS -> "ingresos"
            }
            Text("No hay $que en ${Formato.mesEnFrase(resumen.mes)}.", style = Bolsillo.tipografia.cuerpo, color = colores.tintaSuave)
        } else {
            MovimientosPorDia(visibles, hoy, conDiaDeLaSemana = true, conTotal = true, alTocar = { detalleDe = it })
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

/**
 * Resumen (HU-007, RF-08): cuánto te queda con lo que entró y salió y la frase del porcentaje;
 * debajo, la tarjeta cuyo título dice la conclusión ("Mercado se lleva el 45 % de tus gastos") con las
 * barras ordenadas, la mayor en su color y las demás en gris, cada una con su monto y su porcentaje
 * escritos, y la tarjeta del gasto día a día ([serie], la línea del gasto acumulado).
 *
 * Las barras crecen una sola vez al entrar a la pantalla, con el token `grafico` (450 ms) y la curva
 * `estandar`; cambiar de mes dentro del Resumen ya no las anima. Con "Quitar animaciones" del sistema
 * la escala de duración es cero y aparecen completas al instante (D-38). Un mes sin gastos muestra un
 * mensaje en lugar de los dos gráficos.
 */
@Composable
fun ResumenPantalla(
    resumen: ResumenDelMes,
    serie: GastoAcumulado,
    mes: MesDePantalla,
    alRegistrar: () -> Unit,
    alIr: (Pantalla) -> Unit,
) {
    val crecimiento = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        crecimiento.animateTo(1f, tween(Mov.GRAFICO, easing = Mov.estandar))
    }
    MarcoDePantalla(muelle = MuelleDeSeccion(Pantalla.RESUMEN, alRegistrar, alIr)) {
        val colores = Bolsillo.colores
        val tipo = Bolsillo.tipografia
        val balance = resumen.balance
        val enFrase = Formato.mesEnFrase(resumen.mes)
        CabeceraDeSeccion("Resumen", mes)
        Tarjeta(relleno = PaddingValues(Medidas.e4)) {
            val rotulo = if (balance.saldo < 0) "Saldo del mes" else "Te quedan"
            Text(rotulo, style = tipo.etiqueta, color = colores.tintaSuave, modifier = Modifier.semantics { heading() })
            Text(
                Formato.pesos(balance.saldo),
                style = conTope(tipo.saldo, TipografiaDeBolsillo.TOPE_SALDO),
                color = colores.tinta,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier
                    .padding(top = Medidas.e1)
                    .testTag(MarcasDeSecciones.SALDO_DEL_RESUMEN)
                    .semantics { contentDescription = "$rotulo: ${Formato.pesosHablados(balance.saldo)}" },
            )
            Column(Modifier.padding(top = Medidas.e3).fillMaxWidth().bordeSuperior(colores.linea)) {
                FranjaDeFlujo(balance.ingresos, balance.gastos, PaddingValues(top = Medidas.e3, bottom = Medidas.e2))
            }
            val proporcion = when {
                balance.ingresos > 0 -> {
                    val porciento = (balance.gastos * 100 + balance.ingresos / 2) / balance.ingresos
                    "Gastaste el $porciento${Formato.NBSP}% de lo que entró."
                }
                balance.gastos > 0 && mes.esElActual -> "Este mes no has registrado ingresos."
                balance.gastos > 0 -> "En $enFrase no registraste ingresos."
                mes.esElActual -> "Todavía no hay movimientos en $enFrase."
                else -> "No hubo movimientos en $enFrase."
            }
            Text(proporcion, style = tipo.nota, color = colores.tintaSuave, modifier = Modifier.padding(top = Medidas.e2))
        }
        val conGastos = resumen.porCategoria.filter { it.total > 0 }
        if (conGastos.isEmpty()) {
            // HU-007: un mes sin gastos no muestra un gráfico vacío.
            EstadoVacio(
                titulo = "Sin gastos en $enFrase",
                texto = if (mes.esElActual) {
                    "Cuando registres un gasto, aquí verás en qué categorías se te va el dinero y cómo crece día a día."
                } else {
                    "Ese mes no tuvo gastos, así que no hay nada que graficar."
                },
                senalaRegistrar = mes.esElActual,
                modifier = Modifier.testTag(MarcasDeSecciones.SIN_GASTOS),
            )
        } else {
            val mayor = conGastos.first()
            Tarjeta(modifier = Modifier.testTag(MarcasDeSecciones.BARRAS_DEL_RESUMEN), relleno = PaddingValues(Medidas.e4)) {
                Text(
                    "${mayor.categoria.nombre} se lleva el ${Formato.porcentajeEntero(mayor.decimas)} de tus gastos",
                    style = tipo.conclusion,
                    modifier = Modifier.padding(bottom = Medidas.e3).semantics { heading() },
                )
                conGastos.forEachIndexed { i, total ->
                    // Las barras se miden contra la mayor, que llena el ancho.
                    BarraDeCategoria(
                        total,
                        proporcion = total.total.toFloat() / mayor.total,
                        destacada = i == 0,
                        conPorcentaje = true,
                        chipChico = true,
                        crecimiento = { crecimiento.value },
                    )
                }
            }
            Tarjeta(relleno = PaddingValues(Medidas.e4)) {
                Text(
                    "Gasto día a día",
                    style = tipo.conclusion,
                    modifier = Modifier.padding(bottom = Medidas.e3).semantics { heading() },
                )
                GastoDiaADia(serie, esElMesActual = mes.esElActual)
            }
        }
    }
}
