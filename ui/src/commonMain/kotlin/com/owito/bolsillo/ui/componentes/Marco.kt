package com.owito.bolsillo.ui.componentes

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.owito.bolsillo.ui.tema.Bolsillo
import com.owito.bolsillo.ui.tema.Medidas
import com.owito.bolsillo.ui.tema.reticula

/** Etiquetas de prueba de la estructura. */
object Marcas {
    const val MUELLE = "muelle"
    const val LIENZO = "lienzo"
}

/**
 * La estructura de cada pantalla: un `Scaffold` cuya barra inferior es el muelle (acción principal
 * y navegación, o el teclado en Registro) y cuyo contenido se desplaza solo en el espacio de
 * arriba. Así nada queda debajo de la acción principal ni de la barra (invariante de `ui`).
 */
@Composable
fun MarcoDePantalla(
    muelle: @Composable ColumnScope.() -> Unit,
    desplazamiento: ScrollState = rememberScrollState(),
    muelleConFilete: Boolean = true,
    contenido: @Composable ColumnScope.() -> Unit,
) {
    val colores = Bolsillo.colores
    Scaffold(
        modifier = Modifier.fillMaxSize().background(colores.pliego).reticula(colores.reticula),
        containerColor = Color.Transparent,
        contentColor = colores.imprenta,
        bottomBar = { Muelle(conFilete = muelleConFilete, contenido = muelle) },
    ) { relleno ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(relleno)
                .testTag(Marcas.LIENZO)
                .verticalScroll(desplazamiento)
                .padding(start = Medidas.margen, end = Medidas.margen, bottom = Medidas.e4),
            content = contenido,
        )
    }
}

/** La zona fija inferior. Pinta su propio fondo y respeta la barra de navegación del sistema. */
@Composable
private fun Muelle(conFilete: Boolean, contenido: @Composable ColumnScope.() -> Unit) {
    val colores = Bolsillo.colores
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(Marcas.MUELLE)
            .then(if (conFilete) Modifier.background(colores.pliego).fileteSuperior(Medidas.bordeEstructura, colores.imprenta) else Modifier)
            .windowInsetsPadding(WindowInsets.navigationBars),
        content = contenido,
    )
}

/** Un filete en el borde de arriba, del grosor y el color dados. */
fun Modifier.fileteSuperior(grosor: Dp, color: Color): Modifier = drawBehind {
    drawRect(color, size = Size(size.width, grosor.toPx()))
}

/** Un filete en el borde de abajo. */
fun Modifier.fileteInferior(grosor: Dp, color: Color): Modifier = drawBehind {
    val g = grosor.toPx()
    drawRect(color, topLeft = Offset(0f, size.height - g), size = Size(size.width, g))
}

/** Anillo de foco de imprenta de 3 dp: visible para quien navega con teclado. */
fun Modifier.anilloDeFoco(): Modifier = composed {
    var enfocado by remember { mutableStateOf(false) }
    val color = Bolsillo.colores.foco
    onFocusChanged { enfocado = it.isFocused }
        .then(if (enfocado) Modifier.border(Medidas.focoAnillo, color) else Modifier)
}

/**
 * La acción principal: bloque amarillo de señal con borde de imprenta y sombra dura. Al pulsar,
 * el bloque baja 4 dp y la sombra se cierra (el "golpe" de final.json).
 */
@Composable
fun BotonDeAccion(texto: String, icono: ImageVector?, alTocar: () -> Unit, modifier: Modifier = Modifier) {
    val colores = Bolsillo.colores
    val interaccion = remember { MutableInteractionSource() }
    val presionado by interaccion.collectIsPressedAsState()
    val sombra = Medidas.sombraBloque
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(end = sombra, bottom = sombra)
            .drawBehind {
                if (!presionado) {
                    val d = sombra.toPx()
                    drawRect(colores.imprenta, topLeft = Offset(d, d), size = size)
                }
            }
            .offset(x = if (presionado) sombra else 0.dp, y = if (presionado) sombra else 0.dp)
            .anilloDeFoco()
            .clickable(interactionSource = interaccion, indication = null, role = Role.Button, onClick = alTocar)
            .background(colores.senal)
            .border(Medidas.bordeEstructura, colores.imprenta)
            .heightIn(min = Medidas.accion)
            .padding(horizontal = Medidas.e3, vertical = Medidas.e2),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Medidas.e3)) {
            if (icono != null) Icon(icono, contentDescription = null, tint = colores.sobreSenal, modifier = Modifier.size(24.dp))
            Text(texto, style = Bolsillo.tipografia.boton, color = colores.sobreSenal)
        }
    }
}

/** Una sección de la barra de navegación. */
class DestinoDeBarra(val etiqueta: String, val icono: ImageVector, val elegido: Boolean, val alTocar: () -> Unit)

/**
 * La barra de navegación: cuatro secciones con icono y etiqueta siempre visibles. La sección
 * actual se invierte (relleno de imprenta, texto de pliego), como la opción elegida.
 */
@Composable
fun BarraDeNavegacion(destinos: List<DestinoDeBarra>) {
    val colores = Bolsillo.colores
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .fileteSuperior(Medidas.bordeReticula, colores.imprenta),
    ) {
        destinos.forEachIndexed { i, destino ->
            if (i > 0) Spacer(Modifier.width(Medidas.bordeReticula).fillMaxHeight().background(colores.imprenta))
            val fondo = if (destino.elegido) colores.imprenta else Color.Transparent
            val tinta = if (destino.elegido) colores.pliego else colores.menuda
            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = Medidas.barra)
                    .testTag("barra-${destino.etiqueta}")
                    .background(fondo)
                    .anilloDeFoco()
                    .clickable(role = Role.Tab, onClick = destino.alTocar)
                    .semantics { selected = destino.elegido }
                    .padding(vertical = 6.dp, horizontal = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
            ) {
                Icon(destino.icono, contentDescription = null, tint = tinta, modifier = Modifier.size(22.dp))
                Text(destino.etiqueta, style = Bolsillo.tipografia.navegacion, color = tinta, maxLines = 1)
            }
        }
    }
}

/** El contenedor de la acción principal dentro del muelle, con el aire del mockup. */
@Composable
fun ColumnScope.AccionDelMuelle(contenido: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(start = Medidas.margen, end = Medidas.margen, top = 12.dp, bottom = Medidas.e3),
        content = contenido,
    )
}
