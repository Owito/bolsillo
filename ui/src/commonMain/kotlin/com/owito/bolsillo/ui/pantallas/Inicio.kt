package com.owito.bolsillo.ui.pantallas

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.owito.bolsillo.dominio.Movimiento
import com.owito.bolsillo.dominio.ResumenDelMes
import com.owito.bolsillo.dominio.TotalPorCategoria
import com.owito.bolsillo.ui.Formato
import com.owito.bolsillo.ui.Pantalla
import com.owito.bolsillo.ui.componentes.AccionDelMuelle
import com.owito.bolsillo.ui.componentes.BarraApilada
import com.owito.bolsillo.ui.componentes.BarraDeNavegacion
import com.owito.bolsillo.ui.componentes.BotonDeAccion
import com.owito.bolsillo.ui.componentes.Cabeza
import com.owito.bolsillo.ui.componentes.DestinoDeBarra
import com.owito.bolsillo.ui.componentes.ConfirmacionDeRegistro
import com.owito.bolsillo.ui.componentes.FilaDeMovimiento
import com.owito.bolsillo.ui.componentes.Flujo
import com.owito.bolsillo.ui.componentes.Iconos
import com.owito.bolsillo.ui.componentes.MarcoDePantalla
import com.owito.bolsillo.ui.componentes.TituloDeSeccion
import com.owito.bolsillo.ui.componentes.fileteInferior
import com.owito.bolsillo.ui.componentes.fileteSuperior
import com.owito.bolsillo.ui.tema.Bolsillo
import com.owito.bolsillo.ui.tema.Medidas
import kotlinx.datetime.LocalDateTime

/** Etiquetas de prueba de Inicio. */
object MarcasDeInicio {
    const val SALDO = "saldo"
    const val SELLO = "sello"
}

/** Cuántos movimientos recientes se ven en Inicio. */
private const val ULTIMOS = 5

/**
 * Inicio (HU-003): el mes, el saldo grande, el sello de guardado, ingresos y gastos, en qué se te
 * va y los últimos movimientos. Si el mes no tiene movimientos, la invitación a registrar el primero.
 */
@Composable
fun InicioPantalla(
    resumen: ResumenDelMes,
    ahora: LocalDateTime,
    ultimoGuardado: LocalDateTime?,
    confirmacion: Movimiento?,
    alRegistrar: () -> Unit,
    alDeshacer: () -> Unit,
    alIr: (Pantalla) -> Unit,
) {
    val vacio = resumen.movimientos.isEmpty()
    MarcoDePantalla(
        muelle = {
            if (confirmacion != null) ConfirmacionDeRegistro(confirmacion, alDeshacer)
            AccionDelMuelle {
                BotonDeAccion(if (vacio) "Registrar el primero" else "Registrar", Iconos.mas, alRegistrar)
            }
            BarraDeLaApp(Pantalla.INICIO, alIr)
        },
    ) {
        val fecha = ahora.date
        Cabeza(Formato.mes(resumen.mes), "Al ${Formato.diaDeLaSemana(fecha)} ${fecha.day}")
        BloqueDeSaldo(resumen, ultimoGuardado)
        Flujo("Ingresos", resumen.balance.ingresos, "Gastos", resumen.balance.gastos, Modifier.padding(bottom = Medidas.e4))
        if (vacio) {
            Vacio(resumen)
        } else {
            if (resumen.balance.gastos > 0) {
                TituloDeSeccion("En qué se te va", "Resumen") { alIr(Pantalla.RESUMEN) }
                Spacer(Modifier.height(Medidas.e3))
                BarraApilada(resumen.porCategoria)
                Spacer(Modifier.height(Medidas.e2))
                Leyenda(resumen.porCategoria.filter { it.total > 0 })
                Spacer(Modifier.height(Medidas.e4))
            }
            TituloDeSeccion("Últimos movimientos", "Historial") { alIr(Pantalla.HISTORIAL) }
            resumen.movimientos.take(ULTIMOS).forEach { FilaDeMovimiento(it, conDia = true) }
        }
    }
}

/** El saldo con su tope por ancho (17 % de la pantalla, como en el mockup) y el sello. */
@Composable
private fun BloqueDeSaldo(resumen: ResumenDelMes, ultimoGuardado: LocalDateTime?) {
    val colores = Bolsillo.colores
    val tipo = Bolsillo.tipografia
    val saldo = resumen.balance.saldo
    Column(Modifier.padding(vertical = Medidas.e2)) {
        Text(
            if (saldo < 0 || resumen.movimientos.isEmpty()) "Saldo del mes" else "Te quedan",
            style = tipo.etiqueta,
            color = colores.menuda,
        )
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val tope: TextUnit = with(LocalDensity.current) { (maxWidth * 0.17f).toSp() }
            val tamano = if (tope.value < 72f) tope else 72.sp
            Text(
                Formato.pesos(saldo),
                style = tipo.saldo.copy(fontSize = tamano),
                maxLines = 1,
                softWrap = false,
                modifier = Modifier
                    .padding(top = 10.dp, bottom = Medidas.e2)
                    .testTag(MarcasDeInicio.SALDO)
                    .semantics { contentDescription = "Saldo del mes: ${if (saldo < 0) "menos " else ""}${Formato.miles(kotlin.math.abs(saldo))} pesos" },
            )
        }
        if (ultimoGuardado != null) {
            // El sello: única monoespaciada de la app, enmarcado como un sello de caucho.
            Column(
                Modifier
                    .border(Medidas.bordeReticula, colores.sello)
                    .padding(horizontal = Medidas.e2, vertical = 5.dp)
                    .testTag(MarcasDeInicio.SELLO)
                    .semantics(mergeDescendants = true) {},
            ) {
                Text("guardado en este teléfono ·", style = tipo.sello, color = colores.sello)
                Text(Formato.sello(ultimoGuardado), style = tipo.sello, color = colores.sello)
            }
        }
    }
}

/** El ranking de "en qué se te va", en dos columnas. */
@Composable
private fun Leyenda(totales: List<TotalPorCategoria>) {
    val colores = Bolsillo.colores
    Column(Modifier.fillMaxWidth().fileteSuperior(Medidas.bordeReticula, colores.imprenta)) {
        totales.chunked(2).forEachIndexed { fila, par ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Medidas.e3)) {
                par.forEachIndexed { columna, total ->
                    EntradaDeLeyenda(fila * 2 + columna + 1, total, Modifier.weight(1f))
                }
                if (par.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun EntradaDeLeyenda(puesto: Int, total: TotalPorCategoria, modifier: Modifier) {
    val colores = Bolsillo.colores
    val tipo = Bolsillo.tipografia
    Row(
        modifier = modifier
            .fileteInferior(Medidas.bordeReticula, colores.imprenta)
            .padding(vertical = 6.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Medidas.e2),
    ) {
        Text("$puesto", style = tipo.indice, modifier = Modifier.width(28.dp))
        Column(Modifier.weight(1f)) {
            Text(total.categoria.nombre, style = tipo.cuerpo, maxLines = 1)
            Row {
                Text(Formato.pesos(total.total), style = tipo.cifra, maxLines = 1, modifier = Modifier.weight(1f))
                Text(Formato.porcentaje(total.decimas), style = tipo.cifra, color = colores.menuda, textAlign = TextAlign.End, maxLines = 1)
            }
        }
    }
}

/** El mes sin movimientos (HU-003): saldo cero y la invitación con los tres pasos. */
@Composable
private fun Vacio(resumen: ResumenDelMes) {
    val colores = Bolsillo.colores
    val tipo = Bolsillo.tipografia
    TituloDeSeccion("${Formato.nombreDelMes(resumen.mes).replaceFirstChar { it.uppercase() }} todavía no tiene movimientos")
    Text(
        "Cuando gastes o recibas plata, anótalo aquí. Son tres pasos y queda guardado solo en este teléfono.",
        style = tipo.cuerpo,
        modifier = Modifier.padding(top = 12.dp, bottom = Medidas.e3),
    )
    val pasos = listOf(
        "Toca Registrar" to "aquí abajo, en amarillo",
        "Escribe el monto" to "con el teclado de la app",
        "Elige la categoría" to "y queda guardado; aquí verás cuánto te queda",
    )
    Column(Modifier.fileteSuperior(Medidas.bordeReticula, colores.imprenta)) {
        pasos.forEachIndexed { i, (paso, detalle) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Medidas.fila)
                    .fileteInferior(Medidas.bordeReticula, colores.imprenta)
                    .padding(vertical = 10.dp)
                    .semantics(mergeDescendants = true) {},
                horizontalArrangement = Arrangement.spacedBy(Medidas.e2),
            ) {
                Text("${i + 1}", style = tipo.indice, modifier = Modifier.width(28.dp))
                Column {
                    Text(paso, style = tipo.cuerpo)
                    Text(detalle, style = tipo.nota, color = colores.menuda)
                }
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
