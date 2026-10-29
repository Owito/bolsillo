package com.owito.bolsillo.ui.pantallas

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.owito.bolsillo.dominio.Categoria
import com.owito.bolsillo.dominio.Dinero
import com.owito.bolsillo.dominio.TipoDeMovimiento
import com.owito.bolsillo.ui.Formato
import com.owito.bolsillo.ui.MontoEnEdicion
import com.owito.bolsillo.ui.componentes.ArribaYCentro
import com.owito.bolsillo.ui.componentes.AvisoDeMontoInvalido
import com.owito.bolsillo.ui.componentes.BotonIcono
import com.owito.bolsillo.ui.componentes.ChipDeCategoria
import com.owito.bolsillo.ui.componentes.Iconos
import com.owito.bolsillo.ui.componentes.LineaDelMonto
import com.owito.bolsillo.ui.componentes.MarcoDePantalla
import com.owito.bolsillo.ui.componentes.SelectorDeTipo
import com.owito.bolsillo.ui.componentes.TecladoNumerico
import com.owito.bolsillo.ui.componentes.anilloDeFoco
import com.owito.bolsillo.ui.tema.Bolsillo
import com.owito.bolsillo.ui.tema.Formas
import com.owito.bolsillo.ui.tema.Medidas
import com.owito.bolsillo.ui.tema.Movimiento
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
                    if (aviso) AvisoDeMontoInvalido(AVISO_MONTO, MarcasDeRegistro.AVISO) else AyudaDeCategoria()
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
            LineaDelMonto(monto, rotulo = "Monto", marca = MarcasDeRegistro.MONTO, alActualizar = actualizarMonto)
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
