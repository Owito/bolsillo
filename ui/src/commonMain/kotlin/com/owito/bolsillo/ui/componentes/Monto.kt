package com.owito.bolsillo.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.insertTextAtCursor
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.requestFocus
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setText
import androidx.compose.ui.unit.dp
import com.owito.bolsillo.ui.Formato
import com.owito.bolsillo.ui.MontoEnEdicion
import com.owito.bolsillo.ui.tema.Bolsillo
import com.owito.bolsillo.ui.tema.Formas
import com.owito.bolsillo.ui.tema.Medidas
import com.owito.bolsillo.ui.tema.TipografiaDeBolsillo

/**
 * El monto que se escribe, centrado y con el cursor fijo (D-23: no parpadea): el de Registro y el de
 * la hoja del tope. Acepta además que se escriba de una vez (teclado físico, lector de pantalla o
 * pegar): eso es una sola interacción. [rotulo] es lo que oye el lector ("Monto", "Tope") y [marca]
 * la etiqueta de prueba.
 */
@Composable
fun LineaDelMonto(
    monto: MontoEnEdicion,
    rotulo: String,
    marca: String,
    alActualizar: ((MontoEnEdicion) -> MontoEnEdicion) -> Unit,
) {
    val colores = Bolsillo.colores
    val foco = remember { FocusRequester() }
    val estilo = conTope(Bolsillo.tipografia.cifraGrande, TipografiaDeBolsillo.TOPE_CIFRA_GRANDE)
    val altoDelCursor = with(LocalDensity.current) { estilo.fontSize.toDp() }
    Box(Modifier.fillMaxWidth().heightIn(min = 64.dp), contentAlignment = Alignment.Center) {
        Row(
            modifier = Modifier
                .testTag(marca)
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
                    contentDescription = if (monto.vacio) "$rotulo: sin escribir" else "$rotulo: ${Formato.miles(monto.pesos)} pesos"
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

/**
 * El aviso de un monto que no vale (cero o sin escribir): en el lugar de la indicación, con icono y
 * texto en `fallo`, no solo color. Lo usan Registro y la hoja del tope.
 */
@Composable
fun AvisoDeMontoInvalido(texto: String, marca: String) {
    val colores = Bolsillo.colores
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = Medidas.e3)
            .testTag(marca)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Assertive },
        horizontalArrangement = Arrangement.spacedBy(Medidas.e2, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Iconos.aviso, contentDescription = null, tint = colores.fallo, modifier = Modifier.size(Medidas.iconoChico))
        Text(texto, style = Bolsillo.tipografia.nota, color = colores.fallo)
    }
}

private val DIGITOS = mapOf(
    Key.Zero to "0", Key.One to "1", Key.Two to "2", Key.Three to "3", Key.Four to "4",
    Key.Five to "5", Key.Six to "6", Key.Seven to "7", Key.Eight to "8", Key.Nine to "9",
    Key.NumPad0 to "0", Key.NumPad1 to "1", Key.NumPad2 to "2", Key.NumPad3 to "3", Key.NumPad4 to "4",
    Key.NumPad5 to "5", Key.NumPad6 to "6", Key.NumPad7 to "7", Key.NumPad8 to "8", Key.NumPad9 to "9",
)
