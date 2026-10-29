package com.owito.bolsillo.ui.componentes

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.owito.bolsillo.ui.tema.Bolsillo
import com.owito.bolsillo.ui.tema.Formas
import com.owito.bolsillo.ui.tema.Medidas
import com.owito.bolsillo.ui.tema.Movimiento
import com.owito.bolsillo.ui.tema.Sombra
import kotlin.math.max
import kotlin.math.min

/** Etiquetas de prueba de la estructura. */
object Marcas {
    const val MUELLE = "muelle"
    const val LIENZO = "lienzo"
    const val REGISTRAR = "registrar"
}

/**
 * La estructura de cada pantalla: un `Scaffold` cuya barra inferior es el muelle (Registrar y la
 * barra de navegación, o las categorías y el teclado en Registro) y cuyo contenido se desplaza solo
 * en el espacio de arriba. Así nada queda debajo de Registrar ni de la barra (invariante de `ui`).
 *
 * El lienzo mide al menos el alto disponible, para que [disposicion] pueda repartir el sobrante
 * (Registro centra el monto); si el contenido no cabe, se desplaza.
 *
 * El desplazamiento vive en memoria y no se guarda al recrear la actividad (D-41, D-42): la
 * navegación tampoco se guarda y vuelve a Inicio, así que un desplazamiento guardado terminaba
 * aplicado a otra apertura (el Resumen abría ya desplazado tras cambiar el tamaño de letra).
 */
@Composable
fun MarcoDePantalla(
    muelle: @Composable ColumnScope.() -> Unit,
    desplazamiento: ScrollState = remember { ScrollState(0) },
    disposicion: Arrangement.Vertical = Arrangement.spacedBy(Medidas.e5),
    rellenoInferior: Dp = Medidas.e5,
    contenido: @Composable ColumnScope.() -> Unit,
) {
    val colores = Bolsillo.colores
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = colores.fondo,
        contentColor = colores.tinta,
        bottomBar = {
            Column(
                modifier = Modifier.fillMaxWidth().testTag(Marcas.MUELLE).background(colores.fondo),
                content = muelle,
            )
        },
    ) { relleno ->
        BoxWithConstraints(Modifier.fillMaxSize().padding(relleno)) {
            val alto = maxHeight
            CompositionLocalProvider(LocalAnchoDelLienzo provides maxWidth - Medidas.margen * 2) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(Marcas.LIENZO)
                        .verticalScroll(desplazamiento)
                        .heightIn(min = alto)
                        .padding(start = Medidas.margen, end = Medidas.margen, bottom = rellenoInferior),
                    verticalArrangement = disposicion,
                    content = contenido,
                )
            }
        }
    }
}

/**
 * El ancho útil del lienzo (la pantalla menos los márgenes). Es lo que miden las consultas de
 * contenedor del mockup (`@container` sobre `.lienzo`) para acomodar paneles y franjas, y de ahí sale
 * el tope por ancho del saldo. Fuera de un marco vale lo de un Pixel 6 (412 dp menos márgenes).
 */
val LocalAnchoDelLienzo = staticCompositionLocalOf { 380.dp }

/**
 * Los primeros [arriba] hijos van arriba, uno tras otro; el resto se centra en el alto que sobra.
 * Es lo que hace Registro con el monto y la fecha (`margin: auto` en el mockup).
 */
class ArribaYCentro(private val arriba: Int, private val espacio: Dp) : Arrangement.Vertical {
    override val spacing: Dp get() = espacio

    override fun Density.arrange(totalSize: Int, sizes: IntArray, outPositions: IntArray) {
        val hueco = espacio.roundToPx()
        var y = 0
        val primeros = min(arriba, sizes.size)
        for (i in 0 until primeros) {
            outPositions[i] = y
            y += sizes[i] + hueco
        }
        val resto = primeros until sizes.size
        if (resto.isEmpty()) return
        val altoDelResto = resto.sumOf { sizes[it] } + hueco * (resto.count() - 1)
        var inicio = y + max(0, (totalSize - y - altoDelResto) / 2)
        for (i in resto) {
            outPositions[i] = inicio
            inicio += sizes[i] + hueco
        }
    }
}

/** Un filete de 1 dp en el borde de arriba. */
fun Modifier.bordeSuperior(color: Color, grosor: Dp = Medidas.borde): Modifier = drawBehind {
    drawRect(color, size = Size(size.width, grosor.toPx()))
}

/**
 * Anillo de foco de 3 dp en tinta, a [separacion] del control (2 dp por fuera, como en el mockup;
 * negativo lo mete por dentro, para los controles pegados al borde de la pantalla).
 */
fun Modifier.anilloDeFoco(radio: Dp, separacion: Dp = Medidas.focoSeparacion): Modifier = composed {
    var enfocado by remember { mutableStateOf(false) }
    val color = Bolsillo.colores.foco
    onFocusChanged { enfocado = it.isFocused }
        .drawWithContent {
            drawContent()
            if (enfocado) {
                val grosor = Medidas.focoAnillo.toPx()
                val afuera = separacion.toPx() + grosor / 2
                val ancho = size.width + 2 * afuera
                val alto = size.height + 2 * afuera
                val esquina = min(radio.toPx() + afuera, min(ancho, alto) / 2).coerceAtLeast(0f)
                drawRoundRect(
                    color = color,
                    topLeft = Offset(-afuera, -afuera),
                    size = Size(ancho, alto),
                    cornerRadius = CornerRadius(esquina),
                    style = Stroke(grosor),
                )
            }
        }
}

/**
 * Una tarjeta: superficie con radio de 20 dp, sin sombra (estilo plano). En oscuro lleva un borde
 * de `linea`; en claro se separa del fondo solo por color.
 */
@Composable
fun Tarjeta(
    modifier: Modifier = Modifier,
    relleno: PaddingValues = PaddingValues(0.dp),
    contenido: @Composable ColumnScope.() -> Unit,
) {
    val colores = Bolsillo.colores
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colores.superficie, Formas.tarjeta)
            .border(Medidas.borde, colores.bordeDeTarjeta, Formas.tarjeta)
            .padding(relleno),
        content = contenido,
    )
}

/** La fila del muelle donde se ancla Registrar: abajo a la derecha, sobre la barra. */
@Composable
fun AccionDelMuelle(contenido: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = Medidas.margen, end = Medidas.margen, top = Medidas.e2, bottom = Medidas.e3),
        horizontalArrangement = Arrangement.End,
        content = contenido,
    )
}

/**
 * Registrar con la forma del botón flotante extendido de Material 3: 56 dp de alto, radio 16,
 * icono y texto, la única sombra de la app. Va anclado en el muelle, así que la lista termina
 * encima y nada queda tapado. Al presionar se encoge un poco y pierde la sombra.
 */
@Composable
fun BotonRegistrar(alTocar: () -> Unit, modifier: Modifier = Modifier, texto: String = "Registrar") {
    val colores = Bolsillo.colores
    val interaccion = remember { MutableInteractionSource() }
    val presionado by interaccion.collectIsPressedAsState()
    val escala by animateFloatAsState(
        targetValue = if (presionado) 0.97f else 1f,
        animationSpec = tween(Movimiento.TOQUE, easing = Movimiento.estandar),
    )
    Row(
        modifier = modifier
            .testTag(Marcas.REGISTRAR)
            .graphicsLayer {
                scaleX = escala
                scaleY = escala
            }
            .shadow(
                elevation = if (presionado) 0.dp else Sombra.elevacion,
                shape = Formas.control,
                ambientColor = Sombra.color,
                spotColor = Sombra.color,
            )
            .anilloDeFoco(Medidas.radioControl)
            .clip(Formas.control)
            .background(colores.accion)
            .clickable(interactionSource = interaccion, indication = null, role = Role.Button, onClick = alTocar)
            .heightIn(min = Medidas.accion)
            .padding(start = Medidas.e4, end = Medidas.e5),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Medidas.e3),
    ) {
        Icon(Iconos.mas, contentDescription = null, tint = colores.sobreAccion, modifier = Modifier.size(Medidas.icono))
        Text(texto, style = Bolsillo.tipografia.boton, color = colores.sobreAccion)
    }
}

/** Una sección de la barra de navegación. */
class DestinoDeBarra(val etiqueta: String, val icono: ImageVector, val elegido: Boolean, val alTocar: () -> Unit)

/**
 * La barra de navegación de Material 3: 80 dp, cuatro destinos con icono y etiqueta siempre
 * visibles. El activo lleva el indicador en píldora (`superficie-alta`) y va en tinta; los demás en
 * tinta suave. El color no va solo: el activo también se anuncia como seleccionado.
 */
@Composable
fun BarraDeNavegacion(destinos: List<DestinoDeBarra>) {
    val colores = Bolsillo.colores
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colores.superficie)
            .bordeSuperior(colores.linea)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .heightIn(min = Medidas.barra)
            .selectableGroup(),
    ) {
        destinos.forEach { destino ->
            val tinta = if (destino.elegido) colores.tinta else colores.tintaSuave
            val indicador by animateColorAsState(
                targetValue = if (destino.elegido) colores.superficieAlta else colores.superficie,
                animationSpec = tween(Movimiento.CORTE, easing = Movimiento.estandar),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = Medidas.barra)
                    .testTag("barra-${destino.etiqueta}")
                    .anilloDeFoco(Medidas.radioControl, separacion = (-4).dp)
                    .selectable(selected = destino.elegido, role = Role.Tab, onClick = destino.alTocar)
                    .padding(top = Medidas.e3, bottom = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Medidas.e1),
            ) {
                Box(
                    modifier = Modifier.size(width = 64.dp, height = 32.dp).background(indicador, Formas.pildora),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(destino.icono, contentDescription = null, tint = tinta, modifier = Modifier.size(Medidas.icono))
                }
                Text(destino.etiqueta, style = Bolsillo.tipografia.navegacion, color = tinta, maxLines = 1, softWrap = false)
            }
        }
    }
}
