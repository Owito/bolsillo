package com.owito.bolsillo.ui.pantallas

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.insertTextAtCursor
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.requestFocus
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setText
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.owito.bolsillo.dominio.Categoria
import com.owito.bolsillo.dominio.Dinero
import com.owito.bolsillo.dominio.TipoDeMovimiento
import com.owito.bolsillo.ui.Formato
import com.owito.bolsillo.ui.MontoEnEdicion
import com.owito.bolsillo.ui.componentes.ArribaYCentro
import com.owito.bolsillo.ui.componentes.BotonIcono
import com.owito.bolsillo.ui.componentes.ChipDeCategoria
import com.owito.bolsillo.ui.componentes.Iconos
import com.owito.bolsillo.ui.componentes.MarcoDePantalla
import com.owito.bolsillo.ui.componentes.SelectorDeTipo
import com.owito.bolsillo.ui.componentes.TecladoNumerico
import com.owito.bolsillo.ui.componentes.anilloDeFoco
import com.owito.bolsillo.ui.componentes.conTope
import com.owito.bolsillo.ui.tema.Bolsillo
import com.owito.bolsillo.ui.tema.Formas
import com.owito.bolsillo.ui.tema.Medidas
import com.owito.bolsillo.ui.tema.Movimiento
import com.owito.bolsillo.ui.tema.TipografiaDeBolsillo
import kotlinx.datetime.LocalDate

/** Etiquetas de prueba de Registro. */
object MarcasDeRegistro {
    const val MONTO = "monto"
    const val AVISO = "aviso-monto"
    const val CATEGORIAS = "categorias-registro"
}

/** Lo que se dice cuando se toca una categoría sin un monto válido (HU-001). */
const val AVISO_MONTO = "El monto debe ser mayor que cero. Escríbelo y luego toca la categoría."

/** La indicación sobre las categorías. */
const val AYUDA_CATEGORIA = "Toca la categoría y queda guardado"

/**
 * Registro (HU-001). Tocar una categoría con un monto válido guarda el movimiento (D-06): desde
 * Inicio son tres interacciones, abrir el registro, escribir el monto y elegir la categoría. Sin
 * monto válido, la categoría no guarda nada y lo dice en el lugar de la indicación.
 *
 * Arriba van el cierre, el selector Gasto o Ingreso, el monto y la fecha (hoy); abajo, fijos, las
 * seis categorías y el teclado propio, así que lo que se toca siempre está a la vista.
 */
@Composable
fun RegistroPantalla(
    hoy: LocalDate,
    alGuardar: (TipoDeMovimiento, Dinero, Categoria) -> Unit,
    alCancelar: () -> Unit,
) {
    var tipo by remember { mutableStateOf(TipoDeMovimiento.GASTO) }
    var monto by remember { mutableStateOf(MontoEnEdicion()) }
    var aviso by remember { mutableStateOf(false) }
    // Cada cambio parte del monto vigente, no del que había al componer: dos acciones seguidas
    // (borrar y escribir de una vez) no se pisan.
    val actualizarMonto: ((MontoEnEdicion) -> MontoEnEdicion) -> Unit = { cambio ->
        val nuevo = cambio(monto)
        monto = nuevo
        if (nuevo.dinero != null) aviso = false
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        // Con espacio de sobra las teclas crecen de 56 a 64 dp, como en el mockup.
        val altoDeTecla = if (maxHeight >= 860.dp) Medidas.teclaAlta else Medidas.tecla
        val anchoDelMuelle = maxWidth - Medidas.margen * 2
        MarcoDePantalla(
            disposicion = ArribaYCentro(arriba = 2, espacio = Medidas.e3),
            rellenoInferior = Medidas.e3,
            muelle = {
                Column(
                    Modifier
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(start = Medidas.margen, end = Medidas.margen, top = Medidas.e2, bottom = Medidas.e4),
                ) {
                    if (aviso) AvisoDeMonto() else AyudaDeCategoria()
                    CategoriasDeRegistro(anchoDelMuelle) { categoria ->
                        val dinero = monto.dinero
                        if (dinero == null) aviso = true else alGuardar(tipo, dinero, categoria)
                    }
                    Spacer(Modifier.height(Medidas.e4))
                    TecladoNumerico(
                        alTocar = { tecla -> actualizarMonto { it.tecla(tecla) } },
                        alBorrar = { actualizarMonto { it.borrar() } },
                        altoDeTecla = altoDeTecla,
                    )
                }
            },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Medidas.e1),
            ) {
                // El cierre se alinea ópticamente con el margen: el icono queda donde empieza el texto.
                Box(Modifier.offset(x = (-12).dp)) { BotonIcono(Iconos.cerrar, "Cerrar sin guardar", alCancelar) }
                Text(
                    if (tipo == TipoDeMovimiento.GASTO) "Nuevo gasto" else "Nuevo ingreso",
                    style = Bolsillo.tipografia.titular,
                    modifier = Modifier.offset(x = (-12).dp).semantics { heading() },
                )
            }
            SelectorDeTipo(tipo) { tipo = it }
            LineaDelMonto(monto, actualizarMonto)
            FechaDelRegistro(hoy)
        }
    }
}

@Composable
private fun AyudaDeCategoria() {
    Text(
        AYUDA_CATEGORIA,
        style = Bolsillo.tipografia.nota,
        color = Bolsillo.colores.tintaSuave,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(bottom = Medidas.e3),
    )
}

/** El aviso de monto inválido: en el lugar de la indicación, con icono y texto, no solo color. */
@Composable
private fun AvisoDeMonto() {
    val colores = Bolsillo.colores
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = Medidas.e3)
            .testTag(MarcasDeRegistro.AVISO)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Assertive },
        horizontalArrangement = Arrangement.spacedBy(Medidas.e2, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Iconos.aviso, contentDescription = null, tint = colores.fallo, modifier = Modifier.size(Medidas.iconoChico))
        Text(AVISO_MONTO, style = Bolsillo.tipografia.nota, color = colores.fallo)
    }
}

/**
 * El monto que se escribe, centrado y con el cursor fijo (D-23: no parpadea). Acepta además que
 * se escriba de una vez (teclado físico, lector de pantalla o pegar): eso es una sola interacción.
 */
@Composable
private fun LineaDelMonto(monto: MontoEnEdicion, alActualizar: ((MontoEnEdicion) -> MontoEnEdicion) -> Unit) {
    val colores = Bolsillo.colores
    val foco = remember { FocusRequester() }
    val estilo = conTope(Bolsillo.tipografia.cifraGrande, TipografiaDeBolsillo.TOPE_CIFRA_GRANDE)
    val altoDelCursor = with(LocalDensity.current) { estilo.fontSize.toDp() }
    Box(Modifier.fillMaxWidth().heightIn(min = 64.dp), contentAlignment = Alignment.Center) {
        Row(
            modifier = Modifier
                .testTag(MarcasDeRegistro.MONTO)
                .focusRequester(foco)
                .onKeyEvent { evento ->
                    if (evento.type != KeyEventType.KeyDown) return@onKeyEvent false
                    val digito = DIGITOS[evento.key]
                    when {
                        digito != null -> { alActualizar { it.tecla(digito) }; true }
                        evento.key == Key.Backspace -> { alActualizar { it.borrar() }; true }
                        else -> false
                    }
                }
                .anilloDeFoco(Medidas.radioControl)
                .focusable()
                .semantics(mergeDescendants = true) {
                    contentDescription = if (monto.vacio) "Monto: sin escribir" else "Monto: ${Formato.miles(monto.pesos)} pesos"
                    liveRegion = LiveRegionMode.Polite
                    setText { texto ->
                        alActualizar { MontoEnEdicion.desdeTexto(texto.text) }
                        true
                    }
                    insertTextAtCursor { texto ->
                        alActualizar { MontoEnEdicion.desdeTexto(it.digitos + texto.text) }
                        true
                    }
                    requestFocus {
                        foco.requestFocus()
                        true
                    }
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                Formato.pesos(monto.pesos),
                style = estilo,
                color = if (monto.vacio) colores.tintaSuave else colores.tinta,
                maxLines = 1,
                softWrap = false,
            )
            Box(Modifier.size(width = 3.dp, height = altoDelCursor).clip(Formas.control).background(colores.accion))
        }
    }
}

private val DIGITOS = mapOf(
    Key.Zero to "0", Key.One to "1", Key.Two to "2", Key.Three to "3", Key.Four to "4",
    Key.Five to "5", Key.Six to "6", Key.Seven to "7", Key.Eight to "8", Key.Nine to "9",
    Key.NumPad0 to "0", Key.NumPad1 to "1", Key.NumPad2 to "2", Key.NumPad3 to "3", Key.NumPad4 to "4",
    Key.NumPad5 to "5", Key.NumPad6 to "6", Key.NumPad7 to "7", Key.NumPad8 to "8", Key.NumPad9 to "9",
)

/**
 * La fecha del movimiento: hoy, como dato. En el mockup es un botón para cambiarla, pero esa función
 * no existe todavía; aquí se muestra sin forma de botón para no prometer un control que no hace nada.
 */
@Composable
private fun FechaDelRegistro(hoy: LocalDate) {
    val colores = Bolsillo.colores
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Medidas.objetivoTactil)
            .semantics(mergeDescendants = true) { contentDescription = "Fecha: hoy, ${Formato.fechaLarga(hoy)}" },
        horizontalArrangement = Arrangement.spacedBy(Medidas.e2, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Iconos.calendario, contentDescription = null, tint = colores.tintaSuave, modifier = Modifier.size(Medidas.iconoChico))
        Text("Hoy, ${Formato.diaYMesCorto(hoy)}", style = Bolsillo.tipografia.boton, color = colores.tintaSuave)
    }
}

/**
 * Las seis categorías: tres columnas con el icono arriba; si el texto crece y no caben (menos de
 * 20 rem de ancho), dos columnas con el icono al lado. Tocar una guarda el movimiento.
 */
@Composable
private fun CategoriasDeRegistro(anchoDelMuelle: Dp, alTocar: (Categoria) -> Unit) {
    val rem = 16f * LocalDensity.current.fontScale
    val tresColumnas = anchoDelMuelle.value / rem >= 20f
    val columnas = if (tresColumnas) 3 else 2
    Column(Modifier.testTag(MarcasDeRegistro.CATEGORIAS), verticalArrangement = Arrangement.spacedBy(Medidas.e2)) {
        Categoria.entries.chunked(columnas).forEach { fila ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Medidas.e2)) {
                fila.forEach { categoria ->
                    BotonDeCategoria(categoria, tresColumnas, Modifier.weight(1f).fillMaxHeight()) { alTocar(categoria) }
                }
                repeat(columnas - fila.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun BotonDeCategoria(categoria: Categoria, iconoArriba: Boolean, modifier: Modifier, alTocar: () -> Unit) {
    val colores = Bolsillo.colores
    val interaccion = remember { MutableInteractionSource() }
    val presionado by interaccion.collectIsPressedAsState()
    val fondo by animateColorAsState(if (presionado) colores.superficieAlta else colores.superficie, tween(Movimiento.TOQUE, easing = Movimiento.estandar))
    val base = modifier
        .heightIn(min = 56.dp)
        .anilloDeFoco(Medidas.radioControl)
        .clip(Formas.control)
        .background(fondo)
        .border(Medidas.borde, colores.bordeDeTarjeta, Formas.control)
        .clickable(interactionSource = interaccion, indication = null, role = Role.Button, onClick = alTocar)
    if (iconoArriba) {
        Column(
            modifier = base.padding(horizontal = Medidas.e1, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
        ) {
            ChipDeCategoria(categoria)
            Text(categoria.nombre, style = Bolsillo.tipografia.opcion, color = colores.tinta, textAlign = TextAlign.Center)
        }
    } else {
        Row(
            modifier = base.padding(Medidas.e2),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Medidas.e2),
        ) {
            ChipDeCategoria(categoria, Medidas.chipChico, Medidas.iconoChico)
            Text(categoria.nombre, style = Bolsillo.tipografia.opcion, color = colores.tinta)
        }
    }
}
