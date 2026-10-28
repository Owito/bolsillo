package com.owito.bolsillo.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.owito.bolsillo.dominio.Movimiento
import com.owito.bolsillo.dominio.TotalPorCategoria
import com.owito.bolsillo.dominio.enBogota
import com.owito.bolsillo.ui.Formato
import com.owito.bolsillo.ui.tema.Bolsillo
import com.owito.bolsillo.ui.tema.Medidas

/** Cabeza de pantalla: titular a la izquierda, rótulo a la derecha, filete de 2 dp debajo. */
@Composable
fun Cabeza(titular: String, rotulo: String?) {
    val colores = Bolsillo.colores
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .fileteInferior(Medidas.bordeEstructura, colores.imprenta)
            .padding(top = Medidas.e3, bottom = Medidas.e2 + Medidas.bordeEstructura),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        Text(titular, style = Bolsillo.tipografia.titular, modifier = Modifier.semantics { heading() })
        if (rotulo != null) Text(rotulo, style = Bolsillo.tipografia.etiqueta, color = colores.menuda)
    }
}

/** Ingresos y gastos lado a lado, entre filetes. */
@Composable
fun Flujo(
    rotuloIngresos: String,
    ingresos: Long,
    rotuloGastos: String,
    gastos: Long,
    modifier: Modifier = Modifier,
) {
    val colores = Bolsillo.colores
    val tipo = Bolsillo.tipografia
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .fileteSuperior(Medidas.bordeEstructura, colores.imprenta)
            .fileteInferior(Medidas.bordeEstructura, colores.imprenta),
    ) {
        Column(Modifier.weight(1f).padding(top = Medidas.e2, bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(rotuloIngresos, style = tipo.etiqueta, color = colores.menuda)
            Text(
                Formato.ingresos(ingresos),
                style = tipo.cifraMedia,
                color = if (ingresos > 0) colores.ingreso else colores.imprenta,
                maxLines = 1,
                modifier = Modifier.semantics { contentDescription = "${Formato.miles(ingresos)} pesos" },
            )
        }
        Spacer(Modifier.width(Medidas.bordeEstructura).fillMaxHeight().background(colores.imprenta))
        Column(
            Modifier.weight(1f).padding(start = Medidas.e3, top = Medidas.e2, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(rotuloGastos, style = tipo.etiqueta, color = colores.menuda)
            Text(
                Formato.gastos(gastos),
                style = tipo.cifraMedia,
                maxLines = 1,
                modifier = Modifier.semantics { contentDescription = "${Formato.miles(gastos)} pesos" },
            )
        }
    }
}

/** Título de sección con filete y, si hay, un enlace a la derecha ("Resumen ›"). */
@Composable
fun TituloDeSeccion(titulo: String, enlace: String? = null, alTocarEnlace: () -> Unit = {}) {
    val colores = Bolsillo.colores
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Medidas.objetivoTactil)
            .fileteInferior(Medidas.bordeEstructura, colores.imprenta),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(titulo, style = Bolsillo.tipografia.boton, modifier = Modifier.weight(1f).semantics { heading() })
        if (enlace != null) {
            Row(
                modifier = Modifier
                    .heightIn(min = Medidas.objetivoTactil)
                    .widthIn(min = Medidas.objetivoTactil)
                    .anilloDeFoco()
                    .clickable(role = Role.Button, onClick = alTocarEnlace),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
            ) {
                Text(enlace, style = Bolsillo.tipografia.nota)
                Icon(Iconos.derecha, contentDescription = null, modifier = Modifier.size(20.dp))
            }
        }
    }
}

/**
 * La barra apilada numerada de Cartel: un tramo por categoría con gastos, de ancho proporcional
 * y con su puesto escrito dentro. Es decorativa: la misma información va en la lista de al lado.
 */
@Composable
fun BarraApilada(totales: List<TotalPorCategoria>, alto: Int = 32) {
    val colores = Bolsillo.colores
    val conGastos = totales.filter { it.total > 0 }
    Row(
        modifier = Modifier.fillMaxWidth().height(alto.dp).clearAndSetSemantics {},
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        conGastos.forEachIndexed { i, total ->
            Box(
                modifier = Modifier.weight(maxOf(total.decimas, 1).toFloat()).fillMaxHeight().background(colores.imprenta),
                contentAlignment = Alignment.Center,
            ) {
                Text("${i + 1}", style = Bolsillo.tipografia.navegacion.copy(fontStyle = Bolsillo.tipografia.indice.fontStyle), color = colores.pliego, maxLines = 1)
            }
        }
    }
}

/** Una fila de movimiento: día (opcional), icono que entra o sale, categoría, rótulo y monto con signo. */
@Composable
fun FilaDeMovimiento(movimiento: Movimiento, conDia: Boolean) {
    val colores = Bolsillo.colores
    val tipo = Bolsillo.tipografia
    val momento = movimiento.instante.enBogota()
    val tinta = if (movimiento.esIngreso) colores.ingreso else colores.gasto
    val rotulo = (if (movimiento.esIngreso) "Ingreso" else "Gasto") + " · " + Formato.hora(momento)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Medidas.fila)
            .fileteInferior(Medidas.bordeReticula, colores.imprenta)
            .padding(vertical = Medidas.e2)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (conDia) Text("${momento.date.day}", style = tipo.indice, modifier = Modifier.width(32.dp))
        Icon(if (movimiento.esIngreso) Iconos.ingreso else Iconos.gasto, contentDescription = null, tint = tinta, modifier = Modifier.size(24.dp))
        Column(Modifier.weight(1f)) {
            Text(movimiento.categoria.nombre, style = tipo.cuerpo, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(rotulo, style = tipo.etiqueta, color = colores.menuda)
        }
        Text(
            Formato.conSigno(movimiento),
            style = tipo.cifra,
            color = tinta,
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier.semantics { contentDescription = Formato.hablado(movimiento) },
        )
    }
}

/** Botón cuadrado de 48 dp con borde de 2 dp (cerrar, mes anterior y siguiente). */
@Composable
fun BotonCuadro(icono: ImageVector, descripcion: String, alTocar: () -> Unit, activo: Boolean = true) {
    val colores = Bolsillo.colores
    val tinta = if (activo) colores.imprenta else colores.menuda
    Box(
        modifier = Modifier
            .size(Medidas.objetivoTactil)
            .border(Medidas.bordeEstructura, tinta)
            .anilloDeFoco()
            .clickable(enabled = activo, role = Role.Button, onClick = alTocar)
            .semantics { contentDescription = descripcion },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icono, contentDescription = null, tint = tinta, modifier = Modifier.size(24.dp))
    }
}

/**
 * La confirmación de un registro con "Deshacer" (D-06). No se va sola: queda hasta la siguiente
 * acción, para que nadie se quede sin tiempo de leerla.
 */
@Composable
fun ConfirmacionDeRegistro(movimiento: Movimiento, alDeshacer: () -> Unit) {
    val colores = Bolsillo.colores
    val tipo = Bolsillo.tipografia
    val texto = (if (movimiento.esIngreso) "Ingreso" else "Gasto") +
        " de ${Formato.pesos(movimiento.monto.pesos)} en ${movimiento.categoria.nombre} guardado."
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .fileteInferior(Medidas.bordeReticula, colores.imprenta)
            .padding(start = Medidas.margen, end = Medidas.margen, top = Medidas.e2, bottom = Medidas.e2)
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Medidas.e3),
    ) {
        Icon(Iconos.check, contentDescription = null, modifier = Modifier.size(20.dp))
        Text(texto, style = tipo.cuerpo, modifier = Modifier.weight(1f))
        Box(
            modifier = Modifier
                .heightIn(min = Medidas.objetivoTactil)
                .border(Medidas.bordeEstructura, colores.imprenta)
                .anilloDeFoco()
                .clickable(role = Role.Button, onClick = alDeshacer)
                .padding(horizontal = Medidas.e3),
            contentAlignment = Alignment.Center,
        ) {
            Text("Deshacer", style = tipo.boton)
        }
    }
}
