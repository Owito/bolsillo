package com.owito.bolsillo.ui.pantallas

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.owito.bolsillo.dominio.Movimiento
import com.owito.bolsillo.ui.Formato
import com.owito.bolsillo.ui.TextosDeMovimiento
import com.owito.bolsillo.ui.componentes.BotonIcono
import com.owito.bolsillo.ui.componentes.BotonPrincipal
import com.owito.bolsillo.ui.componentes.ChipDeCategoria
import com.owito.bolsillo.ui.componentes.Iconos
import com.owito.bolsillo.ui.componentes.conTope
import com.owito.bolsillo.ui.tema.Bolsillo
import com.owito.bolsillo.ui.tema.Medidas
import com.owito.bolsillo.ui.tema.TipografiaDeBolsillo
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

/** Etiquetas de prueba de la hoja del movimiento. */
object MarcasDeMovimiento {
    const val HOJA = "hoja-del-movimiento"
    const val MONTO = "monto-del-movimiento"
    const val EDITAR = "editar-movimiento"
    const val BORRAR = "borrar-movimiento"
}

/**
 * La hoja de detalle de un movimiento (HU-010, RF-09), como el wireframe del documento de diseño: el
 * título "Movimiento" con el cierre, la categoría con su icono, el tipo y cuándo ("Gasto · hoy, jueves 29
 * de octubre, 9:48"), el monto, qué se puede cambiar, "Editar" y, al final y separado, "Borrar" (D-56).
 *
 * Editar baja la hoja y abre Registro con el movimiento cargado. Borrar no pide confirmación: borra,
 * baja la hoja y el aviso con Deshacer queda en el muelle de la pantalla de donde se abrió. Es la misma
 * hoja modal de Material 3 que la del tope (D-48): Atrás y tocar fuera la cierran sin cambiar nada, y el
 * lector de pantalla queda dentro mientras está abierta. Si el texto crece, la hoja se desplaza.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HojaDelMovimiento(
    movimiento: Movimiento,
    hoy: LocalDate,
    alEditar: () -> Unit,
    alBorrar: () -> Unit,
    alCerrar: () -> Unit,
) {
    val colores = Bolsillo.colores
    val tipo = Bolsillo.tipografia
    val estadoDeLaHoja = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val alcance = rememberCoroutineScope()
    // Baja la hoja y, cuando termina, la quita y hace lo que siga (abrir Registro, o nada).
    val bajarY: (() -> Unit) -> Unit = { despues ->
        alcance.launch { estadoDeLaHoja.hide() }.invokeOnCompletion {
            alCerrar()
            despues()
        }
    }
    ModalBottomSheet(
        onDismissRequest = alCerrar,
        sheetState = estadoDeLaHoja,
        containerColor = colores.superficie,
        contentColor = colores.tinta,
        dragHandle = { BottomSheetDefaults.DragHandle(color = colores.barraNeutra) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .testTag(MarcasDeMovimiento.HOJA)
                .verticalScroll(remember { ScrollState(0) })
                .padding(start = Medidas.margen, end = Medidas.margen, bottom = Medidas.e4),
            verticalArrangement = Arrangement.spacedBy(Medidas.e3),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    TextosDeMovimiento.TITULO_DE_LA_HOJA,
                    style = tipo.titular,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                BotonIcono(Iconos.cerrar, "Cerrar el detalle", { bajarY {} })
            }
            Row(
                modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Medidas.e3),
            ) {
                ChipDeCategoria(movimiento.categoria)
                Column(Modifier.weight(1f)) {
                    Text(movimiento.categoria.nombre, style = tipo.opcion)
                    Text(TextosDeMovimiento.cuando(movimiento, hoy), style = tipo.nota, color = colores.tintaSuave)
                }
            }
            Text(
                Formato.pesos(movimiento.monto.pesos),
                style = conTope(tipo.cifraGrande, TipografiaDeBolsillo.TOPE_CIFRA_GRANDE),
                color = colores.tinta,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = Medidas.e2)
                    .testTag(MarcasDeMovimiento.MONTO)
                    .semantics { contentDescription = Formato.hablado(movimiento) },
            )
            Text(
                TextosDeMovimiento.EXPLICACION,
                style = tipo.nota,
                color = colores.tintaSuave,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            BotonPrincipal(
                TextosDeMovimiento.EDITAR,
                alTocar = { bajarY(alEditar) },
                modifier = Modifier.padding(top = Medidas.e2).testTag(MarcasDeMovimiento.EDITAR),
                descripcion = TextosDeMovimiento.editarHablado(movimiento),
            )
            // Fitts: la acción que destruye va lejos de la que no y al final, donde no se toca de paso.
            Spacer(Modifier.height(Medidas.e5))
            BotonPrincipal(
                TextosDeMovimiento.BORRAR,
                alTocar = {
                    alBorrar()
                    bajarY {}
                },
                modifier = Modifier.testTag(MarcasDeMovimiento.BORRAR),
                destructivo = true,
                descripcion = TextosDeMovimiento.borrarHablado(movimiento),
            )
        }
    }
}
