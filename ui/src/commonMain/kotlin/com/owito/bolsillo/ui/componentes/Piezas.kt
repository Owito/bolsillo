package com.owito.bolsillo.ui.componentes

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.owito.bolsillo.dominio.Categoria
import com.owito.bolsillo.dominio.EstadoDelTope
import com.owito.bolsillo.dominio.Mes
import com.owito.bolsillo.dominio.Movimiento
import com.owito.bolsillo.dominio.MovimientosDelDia
import com.owito.bolsillo.dominio.TipoDeMovimiento
import com.owito.bolsillo.dominio.TotalPorCategoria
import com.owito.bolsillo.dominio.agruparPorDia
import com.owito.bolsillo.dominio.enBogota
import com.owito.bolsillo.ui.Formato
import com.owito.bolsillo.ui.TextosDeMovimiento
import com.owito.bolsillo.ui.TextosDeTope
import com.owito.bolsillo.ui.tema.Bolsillo
import com.owito.bolsillo.ui.tema.Formas
import com.owito.bolsillo.ui.tema.Medidas
import com.owito.bolsillo.ui.tema.Movimiento as Mov
import com.owito.bolsillo.ui.tema.TipografiaDeBolsillo
import kotlinx.datetime.LocalDate

/** Etiquetas de prueba de las piezas. */
object MarcasDePiezas {
    const val SALDO = "saldo"
    const val TARJETA_DEL_MES = "tarjeta-del-mes"
    fun chip(categoria: Categoria) = "chip-${categoria.slug}"
    fun fila(movimiento: Movimiento) = "fila-${movimiento.id}"
    fun barraDe(categoria: Categoria) = "grafico-barra-${categoria.slug}"
    fun barraDelTope(categoria: Categoria) = "barra-tope-${categoria.slug}"
    const val AVISO_DE_TOPE = "aviso-de-tope"
    const val CONFIRMACION = "confirmacion"
}

/** Un divisor de 1 dp entre filas de una tarjeta. */
@Composable
fun Divisor(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(Medidas.borde).background(Bolsillo.colores.linea))
}

/** Cabecera de una sección de la barra: título de pantalla y, debajo, el rótulo (el mes). */
@Composable
fun CabeceraDePantalla(titulo: String, subtitulo: String? = null) {
    Column(
        modifier = Modifier.fillMaxWidth().heightIn(min = 72.dp).padding(top = Medidas.e2),
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
    ) {
        Text(titulo, style = Bolsillo.tipografia.titular, modifier = Modifier.semantics { heading() })
        if (subtitulo != null) Text(subtitulo, style = Bolsillo.tipografia.etiqueta, color = Bolsillo.colores.tintaSuave)
    }
}

/** Una flecha del selector de mes: lo que dice al lector de pantalla y si se puede tocar. */
class FlechaDeMes(val descripcion: String, val activa: Boolean, val alTocar: () -> Unit)

/**
 * El mes como cabecera: "Octubre 2026" centrado, con flechas a los lados si se puede cambiar de
 * mes. Con flechas, el título es una región viva: al cambiar de mes, el lector de pantalla lo dice.
 */
@Composable
fun CabeceraDeMes(titulo: String, anterior: FlechaDeMes? = null, siguiente: FlechaDeMes? = null, destacado: Boolean = true) {
    val estilo = if (destacado) Bolsillo.tipografia.titular else Bolsillo.tipografia.seccion
    val conFlechas = anterior != null || siguiente != null
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Medidas.e2),
    ) {
        if (anterior != null) BotonIcono(Iconos.izquierda, anterior.descripcion, anterior.alTocar, anterior.activa)
        Text(
            titulo,
            style = estilo,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f).semantics {
                heading()
                if (conFlechas) liveRegion = LiveRegionMode.Polite
            },
        )
        if (siguiente != null) BotonIcono(Iconos.derecha, siguiente.descripcion, siguiente.alTocar, siguiente.activa)
    }
}

/**
 * El mes que muestra una pantalla, el mes actual de Bogotá y cómo elegir otro (HU-004). Es el mismo
 * para Inicio, Historial, Resumen y Categorías.
 */
class MesDePantalla(val mes: Mes, val actual: Mes, val alElegir: (Mes) -> Unit) {
    val esElActual: Boolean get() = mes == actual

    /** Si hay un mes siguiente al que ir: nunca se pasa del mes actual. */
    val haySiguiente: Boolean get() = mes < actual
}

/**
 * El selector de mes: ‹ Octubre 2026 ›. En el mes actual la flecha de la derecha queda
 * deshabilitada: el lector de pantalla la anuncia desactivada y dice que ese mes todavía no empieza.
 */
@Composable
fun SelectorDeMes(mes: MesDePantalla, destacado: Boolean) {
    val elMes = mes.mes
    CabeceraDeMes(
        titulo = Formato.mesYAnio(elMes),
        anterior = FlechaDeMes("Mes anterior: ${Formato.mesEnFrase(elMes.anterior())}", activa = true) { mes.alElegir(elMes.anterior()) },
        siguiente = FlechaDeMes(
            "Mes siguiente: ${Formato.mesEnFrase(elMes.siguiente())}" + if (mes.haySiguiente) "" else ", todavía no empieza",
            activa = mes.haySiguiente,
        ) { mes.alElegir(elMes.siguiente()) },
        destacado = destacado,
    )
}

/** Botón redondo de 48 dp con un icono: cerrar, mes anterior y siguiente. */
@Composable
fun BotonIcono(icono: ImageVector, descripcion: String, alTocar: () -> Unit, activo: Boolean = true) {
    val colores = Bolsillo.colores
    Box(
        modifier = Modifier
            .size(Medidas.objetivoTactil)
            .anilloDeFoco(Medidas.objetivoTactil)
            .clip(Formas.pildora)
            .clickable(enabled = activo, role = Role.Button, onClick = alTocar)
            .semantics { contentDescription = descripcion },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icono, contentDescription = null, tint = if (activo) colores.tinta else colores.tintaSuave, modifier = Modifier.size(Medidas.icono))
    }
}

/**
 * Botón de texto en el color de la acción ("Deshacer", "Fijar tope"), de 48 dp de alto como mínimo.
 * Con [descripcion], el lector de pantalla oye algo más preciso que el texto ("Fijar tope de Salud").
 */
@Composable
fun BotonDeTexto(texto: String, alTocar: () -> Unit, modifier: Modifier = Modifier, descripcion: String? = null) {
    Box(
        modifier = modifier
            .heightIn(min = Medidas.objetivoTactil)
            .widthIn(min = Medidas.objetivoTactil)
            .anilloDeFoco(Medidas.objetivoTactil)
            .clip(Formas.pildora)
            .clickable(role = Role.Button, onClick = alTocar)
            .then(if (descripcion != null) Modifier.semantics { contentDescription = descripcion } else Modifier)
            .padding(horizontal = Medidas.e3),
        contentAlignment = Alignment.Center,
    ) {
        Text(texto, style = Bolsillo.tipografia.boton, color = Bolsillo.colores.accion)
    }
}

/**
 * El botón a todo el ancho, de 56 dp y sin sombra: el principal ("Guardar tope", "Editar") en el verde de
 * la acción; con [destructivo] ("Borrar"), con contorno y texto en `fallo` sobre la superficie, para que
 * no se confunda con el principal aunque esté en la misma hoja (D-56). Con [descripcion], el lector de
 * pantalla oye algo más preciso que el texto.
 */
@Composable
fun BotonPrincipal(
    texto: String,
    alTocar: () -> Unit,
    modifier: Modifier = Modifier,
    destructivo: Boolean = false,
    descripcion: String? = null,
) {
    val colores = Bolsillo.colores
    val forma = if (destructivo) {
        Modifier.background(colores.superficie).border(Medidas.borde * 2, colores.fallo, Formas.control)
    } else {
        Modifier.background(colores.accion)
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Medidas.accion)
            .anilloDeFoco(Medidas.radioControl)
            .clip(Formas.control)
            .then(forma)
            .clickable(role = Role.Button, onClick = alTocar)
            .then(if (descripcion != null) Modifier.semantics { contentDescription = descripcion } else Modifier)
            .padding(horizontal = Medidas.e4),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            texto,
            style = Bolsillo.tipografia.boton,
            color = if (destructivo) colores.fallo else colores.sobreAccion,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * El aviso de un tope pasado: tinte naranja suave (`alerta-contenedor`), el icono de aviso en `alerta`
 * y el texto en `sobre-alerta-contenedor`. Informa sin culpa; el texto dice el estado, el color solo
 * acompaña. Es el mismo en la tarjeta de Categorías y en la confirmación tras guardar.
 */
@Composable
fun AvisoDeTope(texto: String, modifier: Modifier = Modifier) {
    val colores = Bolsillo.colores
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag(MarcasDePiezas.AVISO_DE_TOPE)
            .background(colores.alertaContenedor, Formas.aviso)
            .padding(horizontal = Medidas.e3, vertical = Medidas.e2),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(Medidas.e2),
    ) {
        Icon(Iconos.aviso, contentDescription = null, tint = colores.alertaTope, modifier = Modifier.size(Medidas.iconoChico))
        Text(texto, style = Bolsillo.tipografia.nota, color = colores.sobreAlertaContenedor, modifier = Modifier.weight(1f))
    }
}

/**
 * La barra de una categoría hacia su tope, como el mockup de Categorías: pista de 8 dp en
 * `superficie-alta` dentro de una caja de 20 dp. Sin pasar el tope, el lleno va en el color de la
 * categoría y mide lo gastado sobre el tope. Pasado, la barra va llena en `alerta` (naranja, no rojo) y
 * una marca de 3 dp en `tinta`, con un halo de 2 dp del color de la tarjeta, señala dónde quedó el tope.
 * El dato está escrito al lado ("Llevas $ X de $ Y"): la barra no tiene semántica propia.
 */
@Composable
fun BarraDelTope(estado: EstadoDelTope) {
    val colores = Bolsillo.colores
    val lleno = if (estado.excedido) colores.alertaTope else colores.de(estado.categoria).color
    val fraccion = if (estado.excedido) 1f else estado.gastado.toFloat() / estado.tope.monto.pesos
    val marca = if (estado.excedido) estado.tope.monto.pesos.toFloat() / estado.gastado else null
    val pista = colores.superficieAlta
    val halo = colores.superficie
    val tinta = colores.tinta
    Box(
        Modifier
            .fillMaxWidth()
            .height(20.dp)
            .testTag(MarcasDePiezas.barraDelTope(estado.categoria))
            .drawBehind {
                val alto = 8.dp.toPx()
                val arriba = (size.height - alto) / 2
                val radio = CornerRadius(alto / 2)
                drawRoundRect(pista, topLeft = Offset(0f, arriba), size = Size(size.width, alto), cornerRadius = radio)
                val ancho = size.width * fraccion.coerceIn(0f, 1f)
                if (ancho > 0f) drawRoundRect(lleno, topLeft = Offset(0f, arriba), size = Size(ancho, alto), cornerRadius = radio)
                if (marca != null) {
                    val grosor = 3.dp.toPx()
                    val borde = 2.dp.toPx()
                    val x = size.width * marca.coerceIn(0f, 1f)
                    drawRoundRect(
                        halo,
                        topLeft = Offset(x - grosor / 2 - borde, 0f),
                        size = Size(grosor + 2 * borde, size.height),
                        cornerRadius = CornerRadius(2.dp.toPx() + borde),
                    )
                    drawRoundRect(
                        tinta,
                        topLeft = Offset(x - grosor / 2, 0f),
                        size = Size(grosor, size.height),
                        cornerRadius = CornerRadius(2.dp.toPx()),
                    )
                }
            },
    )
}

/** Título de bloque ("En qué se te va") con un enlace a la derecha ("Ver resumen ›"). */
@Composable
fun CabeceraDeBloque(titulo: String, enlace: String? = null, alTocarEnlace: () -> Unit = {}) {
    val colores = Bolsillo.colores
    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(bottom = Medidas.e2),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            titulo,
            style = Bolsillo.tipografia.seccion,
            modifier = Modifier.heightIn(min = Medidas.objetivoTactil).padding(vertical = 12.dp).semantics { heading() },
        )
        if (enlace != null) {
            Row(
                modifier = Modifier
                    .heightIn(min = Medidas.objetivoTactil)
                    .anilloDeFoco(Medidas.objetivoTactil)
                    .clip(Formas.pildora)
                    .clickable(role = Role.Button, onClick = alTocarEnlace)
                    .padding(start = Medidas.e3, end = Medidas.e1),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(enlace, style = Bolsillo.tipografia.boton, color = colores.accion)
                Icon(Iconos.derecha, contentDescription = null, tint = colores.accion, modifier = Modifier.size(Medidas.iconoChico))
            }
        }
    }
}

/**
 * El icono de una categoría: un círculo con el tinte de su color y el icono en su color. Siempre
 * va con el nombre de la categoría al lado; el color nunca es la única pista.
 */
@Composable
fun ChipDeCategoria(categoria: Categoria, tamano: Dp = Medidas.chip, tamanoIcono: Dp = Medidas.icono) {
    val color = Bolsillo.colores.de(categoria)
    Box(
        modifier = Modifier.size(tamano).background(color.fondo, Formas.pildora).testTag(MarcasDePiezas.chip(categoria)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Iconos.de(categoria), contentDescription = null, tint = color.color, modifier = Modifier.size(tamanoIcono))
    }
}

/**
 * El tamaño de un texto con tope por ancho de pantalla, como `min(2.5rem, 11.5vw)` del mockup: con
 * la letra del sistema grande, el saldo deja de crecer cuando llega al tope y no se recorta.
 */
@Composable
fun conTope(estilo: TextStyle, proporcion: Float): TextStyle {
    val anchoDePantalla = LocalAnchoDelLienzo.current + Medidas.margen * 2
    val tope: TextUnit = with(LocalDensity.current) { (anchoDePantalla * proporcion).toSp() }
    return if (tope.value < estilo.fontSize.value) estilo.copy(fontSize = tope) else estilo
}

/**
 * Cómo se acomodan Ingresos y Gastos dentro de la tarjeta y Entró y Salió en las franjas, según
 * el ancho del lienzo medido en "rem" (16 sp, que crecen con el tamaño de letra del sistema): lado
 * a lado si caben, una fila por concepto si no, y el rótulo sobre la cifra con letra muy grande.
 */
private enum class Acomodo { LADO_A_LADO, FILAS, APILADO }

@Composable
private fun acomodo(ladoALadoDesde: Float, filasDesde: Float): Acomodo {
    val rem = 16f * LocalDensity.current.fontScale
    val enRem = LocalAnchoDelLienzo.current.value / rem
    return when {
        enRem >= ladoALadoDesde -> Acomodo.LADO_A_LADO
        enRem >= filasDesde -> Acomodo.FILAS
        else -> Acomodo.APILADO
    }
}

/** Los arcos de la tarjeta del mes: dos arcos concéntricos de 1 dp, decorativos, sin texto encima. */
private val ARCOS: ImageVector = ImageVector.Builder(
    name = "arcos",
    defaultWidth = 64.dp,
    defaultHeight = 52.dp,
    viewportWidth = 64f,
    viewportHeight = 52f,
).apply {
    listOf("M31.55 0A80 80 0 0 0 64 24.16", "M1.67 0A105 105 0 0 0 64 50.62").forEach {
        addPath(pathData = addPathNodes(it), fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1f)
    }
}.build()

/**
 * La tarjeta del mes, el único bloque de color fuerte de la app: el saldo, Ingresos y Gastos en
 * paneles, la cinta del avance del mes ([avance]: "Día 29 de 31", o "Terminó el 30 de septiembre"
 * con la cinta llena en un mes anterior) y la promesa de privacidad con el candado.
 * Los dos arcos de la esquina son decorativos y quedan en una caja donde no hay texto.
 */
@Composable
fun TarjetaDelMes(
    rotulo: String,
    saldo: Long,
    ingresos: Long,
    gastos: Long,
    avance: String,
    fraccionDelMes: Float,
    frase: String? = null,
) {
    val colores = Bolsillo.colores
    val tipo = Bolsillo.tipografia
    Box(
        Modifier
            .fillMaxWidth()
            .clip(Formas.tarjeta)
            .background(colores.tarjetaMes)
            .testTag(MarcasDePiezas.TARJETA_DEL_MES),
    ) {
        Icon(
            ARCOS,
            contentDescription = null,
            tint = colores.sobreTarjetaMesSuave.copy(alpha = 0.55f),
            modifier = Modifier.align(Alignment.TopEnd).size(64.dp, 52.dp),
        )
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            Text(rotulo, style = tipo.etiqueta, color = colores.sobreTarjetaMesSuave, modifier = Modifier.semantics { heading() })
            Text(
                Formato.pesos(saldo),
                style = conTope(tipo.saldo, TipografiaDeBolsillo.TOPE_SALDO),
                color = colores.sobreTarjetaMes,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier
                    .padding(top = Medidas.e2)
                    .testTag(MarcasDePiezas.SALDO)
                    .semantics { contentDescription = "$rotulo: ${Formato.pesosHablados(saldo)}" },
            )
            if (frase != null) {
                Text(frase, style = tipo.cuerpo, color = colores.sobreTarjetaMesSuave, modifier = Modifier.padding(top = Medidas.e1))
            }
            PanelesDelMes(ingresos, gastos, acomodo(ladoALadoDesde = 21f, filasDesde = 19f))
            Text(
                avance,
                style = tipo.nota,
                color = colores.sobreTarjetaMesSuave,
                modifier = Modifier.padding(top = Medidas.e4),
            )
            // La cinta del avance del mes: el mismo dato que el texto de arriba, en gráfico.
            Box(
                Modifier
                    .padding(top = Medidas.e2)
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(Formas.pildora)
                    .background(colores.pistaDeCinta)
                    .clearAndSetSemantics {},
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(fraccionDelMes.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(Formas.pildora)
                        .background(colores.sobreTarjetaMesSuave),
                )
            }
            Row(
                modifier = Modifier.padding(top = Medidas.e3),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Medidas.e2),
            ) {
                Icon(Iconos.candado, contentDescription = null, tint = colores.sobreTarjetaMesSuave, modifier = Modifier.size(Medidas.iconoChico))
                Text("Guardado solo en este teléfono", style = tipo.nota, color = colores.sobreTarjetaMesSuave)
            }
        }
    }
}

private class Panel(val rotulo: String, val cifra: String, val hablado: String, val icono: ImageVector)

@Composable
private fun PanelesDelMes(ingresos: Long, gastos: Long, acomodo: Acomodo) {
    val paneles = listOf(
        Panel("Ingresos", Formato.ingresos(ingresos), Formato.pesosHablados(ingresos), Iconos.entra),
        Panel("Gastos", Formato.gastos(gastos), Formato.pesosHablados(gastos), Iconos.sale),
    )
    if (acomodo == Acomodo.LADO_A_LADO) {
        Row(Modifier.padding(top = Medidas.e4).height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Medidas.e2)) {
            paneles.forEach { PanelDelMes(it, acomodo, Modifier.weight(1f).fillMaxHeight()) }
        }
    } else {
        Column(Modifier.padding(top = Medidas.e4), verticalArrangement = Arrangement.spacedBy(Medidas.e2)) {
            paneles.forEach { PanelDelMes(it, acomodo, Modifier.fillMaxWidth()) }
        }
    }
}

@Composable
private fun PanelDelMes(panel: Panel, acomodo: Acomodo, modifier: Modifier) {
    val rotulo = panel.rotulo
    val cifra = panel.cifra
    val hablado = panel.hablado
    val icono = panel.icono
    val colores = Bolsillo.colores
    val tipo = Bolsillo.tipografia
    val burbuja = @Composable {
        Box(Modifier.size(Medidas.chipChico).background(colores.burbujaDeTarjeta, Formas.pildora), contentAlignment = Alignment.Center) {
            Icon(icono, contentDescription = null, tint = colores.sobreTarjetaMes, modifier = Modifier.size(Medidas.iconoChico))
        }
    }
    val textoDelRotulo = @Composable { m: Modifier -> Text(rotulo, style = tipo.etiqueta, color = colores.sobreTarjetaMesSuave, modifier = m) }
    val textoDeLaCifra = @Composable {
        Text(
            cifra,
            style = tipo.cifraMedia,
            color = colores.sobreTarjetaMes,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.semantics { contentDescription = "$rotulo: $hablado" },
        )
    }
    val base = modifier.background(colores.panelDeTarjeta, Formas.control).padding(Medidas.e3)
    when (acomodo) {
        Acomodo.LADO_A_LADO -> Column(base, verticalArrangement = Arrangement.spacedBy(Medidas.e2)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Medidas.e3)) {
                burbuja()
                textoDelRotulo(Modifier)
            }
            textoDeLaCifra()
        }
        Acomodo.FILAS -> Row(base, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Medidas.e3)) {
            burbuja()
            textoDelRotulo(Modifier.weight(1f))
            textoDeLaCifra()
        }
        Acomodo.APILADO -> Row(base, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Medidas.e3)) {
            burbuja()
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                textoDelRotulo(Modifier)
                textoDeLaCifra()
            }
        }
    }
}

/**
 * Un movimiento: el icono de su categoría, el nombre, "Gasto · 9:48" debajo y el monto a la
 * derecha con su signo. El ingreso va en verde con +; el gasto en tinta con −. El color nunca va
 * solo: el signo y la palabra dicen lo mismo.
 *
 * Con [alTocar] toda la fila (64 dp de alto) es un botón que abre el detalle del movimiento (HU-010); el
 * lector de pantalla la lee entera y dice qué hace al tocarla.
 */
@Composable
fun FilaDeMovimiento(movimiento: Movimiento, alTocar: (() -> Unit)? = null) {
    val colores = Bolsillo.colores
    val tipo = Bolsillo.tipografia
    val rotulo = (if (movimiento.esIngreso) "Ingreso" else "Gasto") + " · " + Formato.hora(movimiento.instante.enBogota())
    val alTocarla = if (alTocar != null) {
        Modifier
            .anilloDeFoco(Medidas.radioControl)
            .clip(Formas.control)
            .clickable(role = Role.Button, onClickLabel = TextosDeMovimiento.VER_DETALLE, onClick = alTocar)
    } else {
        Modifier.semantics(mergeDescendants = true) {}
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Medidas.fila)
            .testTag(MarcasDePiezas.fila(movimiento))
            .then(alTocarla)
            .padding(vertical = Medidas.e2),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Medidas.e3),
    ) {
        ChipDeCategoria(movimiento.categoria)
        Column(Modifier.weight(1f)) {
            Text(movimiento.categoria.nombre, style = tipo.opcion)
            Text(rotulo, style = tipo.etiqueta, color = colores.tintaSuave)
        }
        Text(
            Formato.conSigno(movimiento),
            style = tipo.cifra,
            color = if (movimiento.esIngreso) colores.ingreso else colores.gasto,
            textAlign = TextAlign.End,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.semantics { contentDescription = Formato.hablado(movimiento) },
        )
    }
}

/**
 * Los movimientos agrupados por día de Bogotá, del más reciente al más antiguo (`agruparPorDia`):
 * la cabecera del día ("Hoy", "Ayer", "Martes 27") y una tarjeta con sus filas. Con [conTotal] la
 * cabecera lleva lo que entró y lo que salió ese día entre las filas que se ven, nunca el neto (D-35).
 * Con [alTocar], tocar una fila abre el detalle de ese movimiento (HU-010).
 */
@Composable
fun MovimientosPorDia(
    movimientos: List<Movimiento>,
    hoy: LocalDate,
    conDiaDeLaSemana: Boolean = false,
    conTotal: Boolean = false,
    alTocar: ((Movimiento) -> Unit)? = null,
) {
    Column(verticalArrangement = Arrangement.spacedBy(Medidas.e4)) {
        agruparPorDia(movimientos).forEach { dia ->
            Column {
                CabeceraDeDia(
                    titulo = Formato.tituloDeDia(dia.fecha, hoy, conDiaDeLaSemana),
                    descripcion = Formato.tituloDeDia(dia.fecha, hoy) + ", " + Formato.fechaLarga(dia.fecha),
                    totales = if (conTotal) dia else null,
                )
                Tarjeta(relleno = PaddingValues(horizontal = Medidas.e4, vertical = Medidas.e1)) {
                    dia.movimientos.forEachIndexed { i, movimiento ->
                        if (i > 0) Divisor()
                        FilaDeMovimiento(movimiento, alTocar?.let { { it(movimiento) } })
                    }
                }
            }
        }
    }
}

/**
 * La cabecera de un día: el título a la izquierda y, con [totales], lo que entró ("+ $ 3.200.000")
 * y lo que salió ("− $ 54.300") ese día a la derecha, cada uno con su signo y solo si no es cero. Si
 * no caben junto al título, bajan a la línea siguiente.
 */
@Composable
fun CabeceraDeDia(titulo: String, descripcion: String, totales: MovimientosDelDia? = null) {
    val colores = Bolsillo.colores
    val tipo = Bolsillo.tipografia
    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(start = Medidas.e1, end = Medidas.e1, bottom = Medidas.e2),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            titulo,
            style = tipo.etiqueta,
            color = colores.tintaSuave,
            modifier = Modifier.alignByBaseline().padding(end = Medidas.e2).semantics {
                heading()
                contentDescription = descripcion
            },
        )
        if (totales != null) {
            Row(Modifier.alignByBaseline(), horizontalArrangement = Arrangement.spacedBy(Medidas.e2)) {
                listOf(
                    Triple(totales.ingresos, Formato.ingresos(totales.ingresos), "Ingresos del día"),
                    Triple(totales.gastos, Formato.gastos(totales.gastos), "Gastos del día"),
                ).filter { it.first > 0 }.forEach { (pesos, texto, rotulo) ->
                    Text(
                        texto,
                        style = tipo.nota,
                        color = colores.tintaSuave,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.alignByBaseline().semantics { contentDescription = "$rotulo: ${Formato.pesosHablados(pesos)}" },
                    )
                }
            }
        }
    }
}

/**
 * Una categoría en barra horizontal: icono, nombre, monto (y porcentaje) escritos y la barra. La
 * mayor va en el color de su categoría y las demás en `barra-neutra`: el dato se lee en el texto,
 * la barra solo lo acompaña.
 *
 * [crecimiento] (de 0 a 1) recorta la barra desde la izquierda, como el `clip-path` del mockup: la
 * caja medida es siempre la final y solo cambia lo que se dibuja, así que crecer no mueve nada más.
 * Se lee al dibujar, no al componer.
 */
@Composable
fun BarraDeCategoria(
    total: TotalPorCategoria,
    proporcion: Float,
    destacada: Boolean,
    conPorcentaje: Boolean,
    chipChico: Boolean = false,
    crecimiento: () -> Float = { 1f },
) {
    val colores = Bolsillo.colores
    val tipo = Bolsillo.tipografia
    val porcentaje = Formato.porcentaje(total.decimas)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = if (chipChico) 10.dp else 14.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "${total.categoria.nombre}: ${Formato.pesosHablados(total.total)}, ${porcentaje.replace(Formato.NBSP, ' ')} de tus gastos"
            },
        verticalAlignment = if (chipChico) Alignment.Top else Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Medidas.e3),
    ) {
        if (chipChico) ChipDeCategoria(total.categoria, Medidas.chipChico, Medidas.iconoChico) else ChipDeCategoria(total.categoria)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(if (chipChico) 6.dp else Medidas.e2)) {
            FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(total.categoria.nombre, style = tipo.opcion, modifier = Modifier.padding(end = Medidas.e2))
                Row(horizontalArrangement = Arrangement.spacedBy(Medidas.e1), verticalAlignment = Alignment.Bottom) {
                    Text(Formato.pesos(total.total), style = tipo.cifra, maxLines = 1, softWrap = false)
                    if (conPorcentaje) Text(porcentaje, style = tipo.nota, color = colores.tintaSuave, maxLines = 1, softWrap = false)
                }
            }
            val alto = if (chipChico) 10.dp else 8.dp
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(alto)
                    .testTag(MarcasDePiezas.barraDe(total.categoria))
                    .drawWithContent {
                        clipRect(right = size.width * crecimiento().coerceIn(0f, 1f)) { this@drawWithContent.drawContent() }
                    },
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(proporcion.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .background(if (destacada) colores.de(total.categoria).color else colores.barraNeutra, Formas.pildora),
                )
            }
        }
    }
}

/**
 * Entró y Salió del mes: lado a lado con un divisor si caben (20 rem), o una fila por concepto.
 * Lo que entra va en verde con +; lo que sale en tinta con −.
 */
@Composable
fun FranjaDeFlujo(ingresos: Long, gastos: Long, relleno: PaddingValues) {
    val colores = Bolsillo.colores
    val tipo = Bolsillo.tipografia
    Box(Modifier.fillMaxWidth()) {
        val lado = acomodo(ladoALadoDesde = 20f, filasDesde = 0f) == Acomodo.LADO_A_LADO
        val conceptos = listOf(
            Triple("Entró", Formato.ingresos(ingresos), if (ingresos > 0) colores.ingreso else colores.tinta),
            Triple("Salió", Formato.gastos(gastos), colores.gasto),
        )
        if (lado) {
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(relleno)) {
                conceptos.forEachIndexed { i, (rotulo, cifra, color) ->
                    if (i > 0) Spacer(Modifier.width(Medidas.borde).fillMaxHeight().background(colores.linea))
                    Column(
                        modifier = Modifier.weight(1f).padding(start = if (i > 0) Medidas.e4 else 0.dp).semantics(mergeDescendants = true) {},
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(rotulo, style = tipo.etiqueta, color = colores.tintaSuave)
                        Text(cifra, style = tipo.cifraMedia, color = color, maxLines = 1, softWrap = false)
                    }
                }
            }
        } else {
            Column(Modifier.fillMaxWidth().padding(relleno)) {
                conceptos.forEachIndexed { i, (rotulo, cifra, color) ->
                    if (i > 0) Divisor()
                    FlowRow(
                        modifier = Modifier.fillMaxWidth().padding(vertical = Medidas.e2).semantics(mergeDescendants = true) {},
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(rotulo, style = tipo.etiqueta, color = colores.tintaSuave, modifier = Modifier.padding(end = Medidas.e2))
                        Text(cifra, style = tipo.cifraMedia, color = color, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}

/** El selector Gasto o Ingreso en píldora: la opción elegida en el verde de la acción. */
@Composable
fun SelectorDeTipo(elegido: TipoDeMovimiento, alElegir: (TipoDeMovimiento) -> Unit) {
    val colores = Bolsillo.colores
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colores.superficieAlta, Formas.pildora)
            .padding(Medidas.e1)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(Medidas.e2),
    ) {
        listOf(
            Triple(TipoDeMovimiento.GASTO, "Gasto", Iconos.sale),
            Triple(TipoDeMovimiento.INGRESO, "Ingreso", Iconos.entra),
        ).forEach { (opcion, rotulo, icono) ->
            val activo = opcion == elegido
            val fondo by animateColorAsState(if (activo) colores.accion else colores.superficieAlta, tween(Mov.CORTE, easing = Mov.estandar))
            val tinta by animateColorAsState(if (activo) colores.sobreAccion else colores.tintaSuave, tween(Mov.CORTE, easing = Mov.estandar))
            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = Medidas.objetivoTactil)
                    .anilloDeFoco(Medidas.objetivoTactil)
                    .clip(Formas.pildora)
                    .background(fondo)
                    .selectable(selected = activo, role = Role.RadioButton, onClick = { alElegir(opcion) }),
                horizontalArrangement = Arrangement.spacedBy(Medidas.e2, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(icono, contentDescription = null, tint = tinta, modifier = Modifier.size(Medidas.iconoChico))
                Text(rotulo, style = Bolsillo.tipografia.boton, color = tinta)
            }
        }
    }
}

/** Una opción de un filtro en chips. */
class OpcionDeFiltro<T>(val valor: T, val rotulo: String)

/**
 * Filtro en chips (Todos, Gastos, Ingresos): el elegido en el verde de la acción y con una marca
 * de check, así que no depende solo del color. Cada chip mide 48 dp de alto para tocarlo.
 */
@Composable
fun <T> FiltroEnChips(opciones: List<OpcionDeFiltro<T>>, elegido: T, alElegir: (T) -> Unit) {
    val colores = Bolsillo.colores
    FlowRow(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(Medidas.e2)) {
        opciones.forEach { opcion ->
            val activo = opcion.valor == elegido
            Box(
                modifier = Modifier
                    .heightIn(min = Medidas.objetivoTactil)
                    .anilloDeFoco(Medidas.objetivoTactil)
                    .clip(Formas.pildora)
                    .selectable(selected = activo, role = Role.RadioButton, onClick = { alElegir(opcion.valor) })
                    .padding(vertical = Medidas.e1),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .background(if (activo) colores.accion else colores.superficie, Formas.pildora)
                        .border(Medidas.borde, if (activo) Color.Transparent else colores.linea, Formas.pildora)
                        .padding(start = if (activo) Medidas.e3 else Medidas.e4, end = Medidas.e4),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (activo) Icon(Iconos.check, contentDescription = null, tint = colores.sobreAccion, modifier = Modifier.size(18.dp))
                    Text(opcion.rotulo, style = Bolsillo.tipografia.boton, color = if (activo) colores.sobreAccion else colores.tinta)
                }
            }
        }
    }
}

/** La tecla de borrar del teclado propio. */
const val TECLA_BORRAR = "borrar"

/**
 * El teclado numérico propio: pesos enteros, sin coma decimal, con 000 y borrar. Teclas de
 * [altoDeTecla] (56 dp, o 64 con espacio de sobra) con 8 dp entre ellas.
 */
@Composable
fun TecladoNumerico(alTocar: (String) -> Unit, alBorrar: () -> Unit, altoDeTecla: Dp = Medidas.tecla) {
    val filas = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("000", "0", TECLA_BORRAR))
    Column(verticalArrangement = Arrangement.spacedBy(Medidas.e2)) {
        filas.forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(Medidas.e2)) {
                fila.forEach { tecla ->
                    Tecla(tecla, altoDeTecla, Modifier.weight(1f)) { if (tecla == TECLA_BORRAR) alBorrar() else alTocar(tecla) }
                }
            }
        }
    }
}

@Composable
private fun Tecla(tecla: String, alto: Dp, modifier: Modifier, alTocar: () -> Unit) {
    val colores = Bolsillo.colores
    val interaccion = remember { MutableInteractionSource() }
    val presionada by interaccion.collectIsPressedAsState()
    val fondo by animateColorAsState(if (presionada) colores.linea else colores.superficieAlta, tween(Mov.TOQUE, easing = Mov.estandar))
    val descripcion = when (tecla) {
        TECLA_BORRAR -> "Borrar el último dígito"
        "000" -> "Tres ceros"
        else -> null
    }
    Box(
        modifier = modifier
            .heightIn(min = alto)
            .testTag("tecla-$tecla")
            .anilloDeFoco(Medidas.radioControl)
            .clip(Formas.control)
            .background(fondo)
            .clickable(interactionSource = interaccion, indication = null, role = Role.Button, onClick = alTocar)
            .then(if (descripcion != null) Modifier.semantics { contentDescription = descripcion } else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        if (tecla == TECLA_BORRAR) {
            Icon(Iconos.borrar, contentDescription = null, tint = colores.tinta, modifier = Modifier.size(Medidas.icono))
        } else {
            Text(tecla, style = Bolsillo.tipografia.tecla, color = colores.tinta)
        }
    }
}

/**
 * Estado vacío: un título, el texto que dice qué hacer y, si [senalaRegistrar], la flecha que señala
 * Registrar (solo cuando registrar cambia lo que se está mirando, es decir, en el mes actual).
 */
@Composable
fun EstadoVacio(titulo: String, texto: String, senalaRegistrar: Boolean = true, modifier: Modifier = Modifier) {
    val colores = Bolsillo.colores
    Tarjeta(modifier = modifier, relleno = PaddingValues(start = Medidas.e4, end = Medidas.e4, top = Medidas.e5, bottom = Medidas.e4)) {
        Text(titulo, style = Bolsillo.tipografia.seccion, modifier = Modifier.semantics { heading() })
        Row(horizontalArrangement = Arrangement.spacedBy(Medidas.e3), verticalAlignment = Alignment.Bottom) {
            Text(texto, style = Bolsillo.tipografia.cuerpo, color = colores.tintaSuave, modifier = Modifier.weight(1f).padding(top = Medidas.e2))
            if (senalaRegistrar) Icon(Iconos.senala, contentDescription = null, tint = colores.accion, modifier = Modifier.size(Medidas.e6))
        }
    }
}

/**
 * La confirmación con "Deshacer" de lo que se acaba de hacer: registrar (D-06), editar o borrar un
 * movimiento (HU-010). No se va sola: queda hasta la siguiente acción (D-23), para que nadie se quede sin
 * tiempo de leerla. Si un gasto pasó el tope de su categoría por primera vez en el mes, debajo va el
 * [aviso] ("Mercado: llevas $ 642.300 de $ 600.000"): el gasto ya está guardado, el aviso solo informa y
 * no pide nada (I-04). Todo es una región viva, así que el lector de pantalla dice las dos cosas; con
 * [descripcionDeDeshacer] oye además qué deshace ("Deshacer el borrado").
 */
@Composable
fun ConfirmacionConDeshacer(texto: String, aviso: EstadoDelTope?, alDeshacer: () -> Unit, descripcionDeDeshacer: String? = null) {
    val colores = Bolsillo.colores
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = Medidas.margen, end = Medidas.margen, top = Medidas.e2)
            .testTag(MarcasDePiezas.CONFIRMACION)
            .background(colores.superficie, Formas.control)
            .border(Medidas.borde, colores.linea, Formas.control)
            .padding(start = Medidas.e4, end = Medidas.e1, top = Medidas.e1, bottom = Medidas.e1)
            .semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Medidas.e3),
        ) {
            Icon(Iconos.check, contentDescription = null, tint = colores.accion, modifier = Modifier.size(Medidas.iconoChico))
            Text(texto, style = Bolsillo.tipografia.cuerpo, color = colores.tinta, modifier = Modifier.weight(1f).padding(vertical = Medidas.e2))
            BotonDeTexto("Deshacer", alDeshacer, descripcion = descripcionDeDeshacer)
        }
        if (aviso != null) {
            AvisoDeTope(TextosDeTope.aviso(aviso), Modifier.padding(end = Medidas.e3, bottom = Medidas.e2))
        }
    }
}
