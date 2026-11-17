package com.owito.bolsillo.ui.pantallas

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import com.owito.bolsillo.dominio.Perfil
import com.owito.bolsillo.ui.TextosDePerfil
import com.owito.bolsillo.ui.componentes.AvisoDeMontoInvalido
import com.owito.bolsillo.ui.componentes.BotonPrincipal
import com.owito.bolsillo.ui.componentes.CabeceraDePantalla
import com.owito.bolsillo.ui.componentes.MarcoDePantalla
import com.owito.bolsillo.ui.tema.Bolsillo
import com.owito.bolsillo.ui.tema.Medidas

/** Etiquetas de prueba de la bienvenida. */
object MarcasDeBienvenida {
    const val CAMPO = "bienvenida-nombre"
    const val EMPEZAR = "bienvenida-empezar"
    const val AVISO = "bienvenida-aviso"
}

/**
 * La bienvenida del primer uso (HU-011, RF-USU-01, D-62): la primera vez que se abre Bolsillo en un
 * teléfono, pide un nombre o alias antes de mostrar Inicio. No es una cuenta: el nombre se queda en el
 * teléfono, como los movimientos (I-02), y no hay contraseña que olvidar.
 *
 * "Empezar" (o la tecla de listo del teclado) llama a [alRegistrar] con lo escrito; si devuelve `false`
 * (en blanco), no se sale de aquí y el aviso lo dice en `fallo`, con icono y texto, como Registro con un
 * monto en cero. El campo no deja pasar de [Perfil.NOMBRE_MAXIMO] caracteres. Empezar va en el muelle,
 * sobre la barra de gestos y sobre el teclado del sistema, para que nunca quede tapado (se vio en el
 * emulador: sin el margen de la barra, la línea de inicio caía encima del botón).
 */
@Composable
fun BienvenidaPantalla(alRegistrar: (String) -> Boolean) {
    var nombre by remember { mutableStateOf("") }
    var falta by remember { mutableStateOf(false) }
    val colores = Bolsillo.colores
    val empezar = { falta = !alRegistrar(nombre) }
    MarcoDePantalla(
        muelle = {
            // Sobre la barra de gestos del sistema y, con el teclado abierto, sobre el teclado (lo que sea más alto).
            Column(
                Modifier.fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                    .padding(horizontal = Medidas.margen, vertical = Medidas.e4),
            ) {
                BotonPrincipal(TextosDePerfil.EMPEZAR, alTocar = empezar, modifier = Modifier.testTag(MarcasDeBienvenida.EMPEZAR))
            }
        },
    ) {
        CabeceraDePantalla(TextosDePerfil.TITULO)
        Text(TextosDePerfil.EXPLICACION, style = Bolsillo.tipografia.cuerpo, color = colores.tintaSuave)
        Column {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nuevo ->
                    if (nuevo.length <= Perfil.NOMBRE_MAXIMO) nombre = nuevo
                    falta = false
                },
                modifier = Modifier.fillMaxWidth().testTag(MarcasDeBienvenida.CAMPO),
                label = { Text(TextosDePerfil.ROTULO, style = Bolsillo.tipografia.etiqueta) },
                supportingText = { Text(TextosDePerfil.contador(nombre.length), style = Bolsillo.tipografia.nota) },
                singleLine = true,
                textStyle = Bolsillo.tipografia.cuerpo,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { empezar() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = colores.tinta,
                    unfocusedTextColor = colores.tinta,
                    focusedContainerColor = colores.superficie,
                    unfocusedContainerColor = colores.superficie,
                    focusedBorderColor = colores.accion,
                    unfocusedBorderColor = colores.tintaSuave,
                    focusedLabelColor = colores.tinta,
                    unfocusedLabelColor = colores.tintaSuave,
                    cursorColor = colores.tinta,
                    focusedSupportingTextColor = colores.tintaSuave,
                    unfocusedSupportingTextColor = colores.tintaSuave,
                ),
            )
            if (falta) AvisoDeMontoInvalido(TextosDePerfil.FALTA_NOMBRE, MarcasDeBienvenida.AVISO)
        }
    }
}
