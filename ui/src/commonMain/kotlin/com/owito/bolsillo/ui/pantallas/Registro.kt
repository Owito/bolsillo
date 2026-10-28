package com.owito.bolsillo.ui.pantallas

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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setText
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.owito.bolsillo.dominio.Categoria
import com.owito.bolsillo.dominio.Dinero
import com.owito.bolsillo.dominio.TipoDeMovimiento
import com.owito.bolsillo.ui.Formato
import com.owito.bolsillo.ui.MontoEnEdicion
import com.owito.bolsillo.ui.componentes.BotonCuadro
import com.owito.bolsillo.ui.componentes.Iconos
import com.owito.bolsillo.ui.componentes.MarcoDePantalla
import com.owito.bolsillo.ui.componentes.anilloDeFoco
import com.owito.bolsillo.ui.componentes.fileteInferior
import com.owito.bolsillo.ui.tema.Bolsillo
import com.owito.bolsillo.ui.tema.Medidas

/** Etiquetas de prueba de Registro. */
object MarcasDeRegistro {
    const val MONTO = "monto"
    const val AVISO = "aviso-monto"
}

/** Lo que se dice cuando se toca una categoría sin un monto válido (HU-001). */
const val AVISO_MONTO = "El monto debe ser mayor que cero. Escríbelo y luego toca la categoría."

/**
 * Registro (HU-001). Tocar una categoría con un monto válido guarda el movimiento (D-06): desde
 * Inicio son tres interacciones, abrir el registro, escribir el monto y elegir la categoría. Sin
 * monto válido, la categoría no guarda nada y lo dice.
 */
@Composable
fun RegistroPantalla(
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

    MarcoDePantalla(
        muelleConFilete = false,
        muelle = {
            Teclado(
                alTocar = { tecla -> actualizarMonto { it.tecla(tecla) } },
                alBorrar = { actualizarMonto { it.borrar() } },
            )
        },
    ) {
        val colores = Bolsillo.colores
        val tipografia = Bolsillo.tipografia
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .fileteInferior(Medidas.bordeEstructura, colores.imprenta)
                .padding(top = Medidas.e2, bottom = Medidas.e2 + Medidas.bordeEstructura),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Registrar", style = tipografia.titular, modifier = Modifier.semantics { heading() })
            BotonCuadro(Iconos.cerrar, "Cancelar y volver a Inicio", alCancelar)
        }
        SelectorDeTipo(tipo) { tipo = it }

        TituloDePaso(1, "Monto")
        LineaDelMonto(monto, actualizarMonto)

        TituloDePaso(2, "Categoría", "Al tocarla, queda guardado.")
        OpcionesDeCategoria { categoria ->
            val dinero = monto.dinero
            if (dinero == null) aviso = true else alGuardar(tipo, dinero, categoria)
        }
        if (aviso) {
            Row(
                modifier = Modifier
                    .padding(top = 12.dp)
                    .height(IntrinsicSize.Min)
                    .testTag(MarcasDeRegistro.AVISO)
                    .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Assertive },
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Spacer(Modifier.width(Medidas.bordeEnfasis).fillMaxHeight().background(colores.fallo))
                Text(AVISO_MONTO, style = tipografia.cuerpo, color = colores.fallo)
            }
        }
    }
}

@Composable
private fun SelectorDeTipo(elegido: TipoDeMovimiento, alElegir: (TipoDeMovimiento) -> Unit) {
    val colores = Bolsillo.colores
    Row(
        modifier = Modifier
            .padding(vertical = 12.dp)
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .border(Medidas.bordeEstructura, colores.imprenta),
    ) {
        listOf(TipoDeMovimiento.GASTO to ("Gasto" to Iconos.gasto), TipoDeMovimiento.INGRESO to ("Ingreso" to Iconos.ingreso))
            .forEachIndexed { i, (opcion, rotulo) ->
                if (i > 0) Spacer(Modifier.width(Medidas.bordeEstructura).fillMaxHeight().background(colores.imprenta))
                val activo = opcion == elegido
                val tinta = if (activo) colores.pliego else colores.imprenta
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = Medidas.objetivoTactil)
                        .background(if (activo) colores.imprenta else Color.Transparent)
                        .anilloDeFoco()
                        .clickable(role = Role.RadioButton) { alElegir(opcion) }
                        .semantics { selected = activo },
                    horizontalArrangement = Arrangement.spacedBy(Medidas.e2, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(rotulo.second, contentDescription = null, tint = tinta, modifier = Modifier.size(20.dp))
                    Text(rotulo.first, style = Bolsillo.tipografia.boton, color = tinta)
                }
            }
    }
}

@Composable
private fun TituloDePaso(numero: Int, titulo: String, nota: String? = null) {
    Row(
        modifier = Modifier.padding(top = Medidas.e2),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(Medidas.e2),
    ) {
        Text("$numero", style = Bolsillo.tipografia.indice)
        Text(titulo, style = Bolsillo.tipografia.boton, modifier = Modifier.semantics { heading() })
        if (nota != null) Text(nota, style = Bolsillo.tipografia.nota, color = Bolsillo.colores.menuda)
    }
}

/**
 * El monto que se escribe, con el cursor de bloque (fijo, como con reducción de movimiento).
 * Acepta además que se escriba de una vez (teclado físico, lector de pantalla o pegar): eso es
 * una sola interacción.
 */
@Composable
private fun LineaDelMonto(monto: MontoEnEdicion, alActualizar: ((MontoEnEdicion) -> MontoEnEdicion) -> Unit) {
    val colores = Bolsillo.colores
    val foco = remember { FocusRequester() }
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .fileteInferior(Medidas.bordeEstructura, colores.imprenta)
            .padding(top = 2.dp, bottom = Medidas.e2 + Medidas.bordeEstructura),
    ) {
        val tope: TextUnit = with(LocalDensity.current) { (maxWidth * 0.15f).toSp() }
        val tamano = if (tope.value < 56f) tope else 56.sp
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
                .anilloDeFoco()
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
                style = Bolsillo.tipografia.cifraGrande.copy(fontSize = tamano),
                color = if (monto.vacio) colores.menuda else colores.imprenta,
                maxLines = 1,
                softWrap = false,
            )
            Box(Modifier.size(width = (tamano.value * 0.3f).dp, height = (tamano.value * 0.74f).dp).background(colores.imprenta))
        }
    }
}

private val DIGITOS = mapOf(
    Key.Zero to "0", Key.One to "1", Key.Two to "2", Key.Three to "3", Key.Four to "4",
    Key.Five to "5", Key.Six to "6", Key.Seven to "7", Key.Eight to "8", Key.Nine to "9",
    Key.NumPad0 to "0", Key.NumPad1 to "1", Key.NumPad2 to "2", Key.NumPad3 to "3", Key.NumPad4 to "4",
    Key.NumPad5 to "5", Key.NumPad6 to "6", Key.NumPad7 to "7", Key.NumPad8 to "8", Key.NumPad9 to "9",
)

/** Las seis categorías en una cuadrícula de tres columnas con filetes de 2 dp. */
@Composable
private fun OpcionesDeCategoria(alTocar: (Categoria) -> Unit) {
    val colores = Bolsillo.colores
    Column(
        Modifier
            .padding(top = Medidas.e1)
            .border(Medidas.bordeEstructura, colores.imprenta),
    ) {
        Categoria.entries.chunked(3).forEachIndexed { fila, grupo ->
            if (fila > 0) Spacer(Modifier.fillMaxWidth().height(Medidas.bordeEstructura).background(colores.imprenta))
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                grupo.forEachIndexed { i, categoria ->
                    if (i > 0) Spacer(Modifier.width(Medidas.bordeEstructura).fillMaxHeight().background(colores.imprenta))
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = Medidas.fila)
                            .anilloDeFoco()
                            .clickable(role = Role.Button) { alTocar(categoria) }
                            .padding(start = 12.dp, end = Medidas.e2, top = 6.dp, bottom = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                    ) {
                        Icon(Iconos.de(categoria), contentDescription = null, modifier = Modifier.size(20.dp))
                        Text(categoria.nombre, style = Bolsillo.tipografia.opcion, maxLines = 1)
                    }
                }
            }
        }
    }
}

/** El teclado numérico propio: pesos enteros, sin coma decimal, con 000 y borrar. */
@Composable
private fun Teclado(alTocar: (String) -> Unit, alBorrar: () -> Unit) {
    val colores = Bolsillo.colores
    val filas = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("000", "0", BORRAR))
    Column(
        Modifier
            .padding(start = Medidas.margen, end = Medidas.margen, bottom = Medidas.e3)
            .border(Medidas.bordeReticula, colores.imprenta),
    ) {
        filas.forEachIndexed { f, fila ->
            if (f > 0) Spacer(Modifier.fillMaxWidth().height(Medidas.bordeReticula).background(colores.imprenta))
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                fila.forEachIndexed { i, tecla ->
                    if (i > 0) Spacer(Modifier.width(Medidas.bordeReticula).fillMaxHeight().background(colores.imprenta))
                    Tecla(tecla, Modifier.weight(1f)) { if (tecla == BORRAR) alBorrar() else alTocar(tecla) }
                }
            }
        }
    }
}

private const val BORRAR = "borrar"

@Composable
private fun Tecla(tecla: String, modifier: Modifier, alTocar: () -> Unit) {
    val colores = Bolsillo.colores
    val interaccion = remember { MutableInteractionSource() }
    val presionada by interaccion.collectIsPressedAsState()
    Box(
        modifier = modifier
            .heightIn(min = 60.dp)
            .testTag("tecla-$tecla")
            .background(if (presionada) colores.celda else colores.pliego)
            .anilloDeFoco()
            .clickable(interactionSource = interaccion, indication = null, role = Role.Button, onClick = alTocar)
            .then(if (tecla == BORRAR) Modifier.semantics { contentDescription = "Borrar el último dígito" } else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        if (tecla == BORRAR) {
            Icon(Iconos.borrar, contentDescription = null, modifier = Modifier.size(24.dp))
        } else {
            Text(tecla, style = Bolsillo.tipografia.tecla.copy(lineHeight = 1.em))
        }
    }
}
