package com.owito.bolsillo.ui.pantallas

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.owito.bolsillo.dominio.Categoria
import com.owito.bolsillo.dominio.Dinero
import com.owito.bolsillo.dominio.EstadoDelTope
import com.owito.bolsillo.dominio.ResumenDelMes
import com.owito.bolsillo.dominio.Tope
import com.owito.bolsillo.dominio.TotalPorCategoria
import com.owito.bolsillo.ui.Formato
import com.owito.bolsillo.ui.MontoEnEdicion
import com.owito.bolsillo.ui.Pantalla
import com.owito.bolsillo.ui.TextosDeTope
import com.owito.bolsillo.ui.componentes.AvisoDeMontoInvalido
import com.owito.bolsillo.ui.componentes.AvisoDeTope
import com.owito.bolsillo.ui.componentes.BarraDelTope
import com.owito.bolsillo.ui.componentes.BotonDeTexto
import com.owito.bolsillo.ui.componentes.BotonIcono
import com.owito.bolsillo.ui.componentes.BotonPrincipal
import com.owito.bolsillo.ui.componentes.ChipDeCategoria
import com.owito.bolsillo.ui.componentes.Iconos
import com.owito.bolsillo.ui.componentes.LineaDelMonto
import com.owito.bolsillo.ui.componentes.MarcoDePantalla
import com.owito.bolsillo.ui.componentes.MesDePantalla
import com.owito.bolsillo.ui.componentes.Tarjeta
import com.owito.bolsillo.ui.componentes.TecladoNumerico
import com.owito.bolsillo.ui.tema.Bolsillo
import com.owito.bolsillo.ui.tema.Medidas
import kotlinx.coroutines.launch

/** Etiquetas de prueba de Categorías y de la hoja del tope. */
object MarcasDeCategorias {
    fun tarjeta(categoria: Categoria) = "tarjeta-${categoria.slug}"
    const val HOJA = "hoja-del-tope"
    const val MONTO_DEL_TOPE = "monto-del-tope"
    const val AVISO_DEL_MONTO = "aviso-monto-del-tope"
}

/**
 * Categorías (HU-005 y HU-006, RF-07): una tarjeta por categoría con su icono y su nombre, de la que
 * más lleva en el mes elegido a la que menos, como el mockup `categorias.html`:
 *
 * - con tope: "Llevas $ X de $ Y", el porcentaje y la barra hacia el tope en el color de la categoría;
 *   si lo pasó, la barra en naranja con la marca del tope, "$ N por encima del tope" en el contenedor
 *   de alerta y, en vez del porcentaje, solo el texto. Debajo, "Ajustar tope".
 * - sin tope: "Sin tope · $ X este mes" y "Fijar tope".
 *
 * Fijar y ajustar abren la hoja del tope con el teclado propio; guardar o quitar vuelve a Categorías.
 * El tope es el mismo cada mes: en un mes que ya terminó se compara con el tope de hoy y lo dice.
 */
@Composable
fun CategoriasPantalla(
    resumen: ResumenDelMes,
    topes: Map<Categoria, EstadoDelTope>,
    mes: MesDePantalla,
    alFijarTope: (Categoria, Dinero) -> Unit,
    alQuitarTope: (Categoria) -> Unit,
    alRegistrar: () -> Unit,
    alIr: (Pantalla) -> Unit,
) {
    var hojaDe by remember { mutableStateOf<Categoria?>(null) }
    val cuando = if (mes.esElActual) "este mes" else "en ${Formato.nombreDelMes(resumen.mes)}"
    MarcoDePantalla(muelle = MuelleDeSeccion(Pantalla.CATEGORIAS, alRegistrar, alIr)) {
        CabeceraDeSeccion("Categorías", mes)
        Column(verticalArrangement = Arrangement.spacedBy(Medidas.e3)) {
            if (!mes.esElActual) {
                Text(TextosDeTope.COMPARADO_CON_HOY, style = Bolsillo.tipografia.nota, color = Bolsillo.colores.tintaSuave)
            }
            resumen.porCategoria.forEach { total ->
                TarjetaDeCategoria(total, topes[total.categoria], mes.esElActual, cuando) { hojaDe = total.categoria }
            }
        }
    }
    val categoria = hojaDe
    if (categoria != null) {
        val gastado = resumen.porCategoria.first { it.categoria == categoria }.total
        HojaDelTope(
            categoria = categoria,
            tope = topes[categoria]?.tope,
            loQueLleva = TextosDeTope.loQueLleva(gastado, mes.esElActual, cuando),
            alGuardar = { alFijarTope(categoria, it) },
            alQuitar = { alQuitarTope(categoria) },
            alCerrar = { hojaDe = null },
        )
    }
}

/** La tarjeta de una categoría en Categorías: con su tope y su estado, o sin tope. */
@Composable
private fun TarjetaDeCategoria(
    total: TotalPorCategoria,
    estado: EstadoDelTope?,
    esElActual: Boolean,
    cuando: String,
    alAbrirHoja: () -> Unit,
) {
    val colores = Bolsillo.colores
    val tipo = Bolsillo.tipografia
    val categoria = total.categoria
    val hablado = if (estado != null) TextosDeTope.hablado(estado, esElActual) else TextosDeTope.habladoSinTope(categoria, total.total, cuando)
    Tarjeta(
        modifier = Modifier
            .testTag(MarcasDeCategorias.tarjeta(categoria))
            .semantics(mergeDescendants = true) { contentDescription = hablado },
        relleno = PaddingValues(start = Medidas.e4, end = Medidas.e4, top = Medidas.e4, bottom = Medidas.e3),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(Medidas.e3)) {
            ChipDeCategoria(categoria)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Medidas.e2)) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth().heightIn(min = Medidas.chip),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        categoria.nombre,
                        style = tipo.opcion,
                        modifier = Modifier.padding(end = Medidas.e2).alignByBaseline().semantics { heading() },
                    )
                    if (estado != null && !estado.excedido) {
                        Text(TextosDeTope.porcentaje(estado), style = tipo.cifra, color = colores.tintaSuave, maxLines = 1, softWrap = false, modifier = Modifier.alignByBaseline())
                    }
                }
                if (estado != null) {
                    Text(TextosDeTope.llevasDe(estado, esElActual), style = tipo.cuerpo, color = colores.tinta)
                    BarraDelTope(estado)
                    if (estado.excedido) AvisoDeTope(TextosDeTope.porEncima(estado))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        BotonDeTexto(
                            TextosDeTope.AJUSTAR,
                            alAbrirHoja,
                            modifier = Modifier.offset(x = Medidas.e2),
                            descripcion = TextosDeTope.accion(categoria, tieneTope = true),
                        )
                    }
                } else {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            TextosDeTope.sinTope(total.total, cuando),
                            style = tipo.nota,
                            color = colores.tintaSuave,
                            modifier = Modifier.padding(end = Medidas.e2).align(Alignment.CenterVertically),
                        )
                        // Ocupa lo que sobra de la fila y deja el botón a la derecha, también cuando baja
                        // a la línea siguiente con la letra grande (`margin-left: auto` en el mockup).
                        Box(
                            modifier = Modifier.weight(1f).align(Alignment.CenterVertically),
                            contentAlignment = Alignment.CenterEnd,
                        ) {
                            BotonDeTexto(
                                TextosDeTope.FIJAR,
                                alAbrirHoja,
                                modifier = Modifier.offset(x = Medidas.e2),
                                descripcion = TextosDeTope.accion(categoria, tieneTope = false),
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * La hoja del tope, como el wireframe del documento de diseño: "Tope de Mercado" con el cierre, el
 * icono y lo que lleva la categoría, el monto con el teclado propio (pesos enteros, sin coma), la
 * explicación ("al pasarlo, la app te avisa una vez; nunca te impide registrar"), "Guardar tope" y,
 * solo si ya existe, "Quitar tope". Guardar, quitar o cerrar vuelven a Categorías.
 *
 * Al ajustar, el monto empieza con el tope de hoy como si estuviera seleccionado: la primera tecla lo
 * reemplaza y borrar lo vacía, para no terminar en "$ 6.000.007" por sumar dígitos al de antes. Sin un
 * monto mayor que cero, "Guardar tope" no guarda y lo dice en el lugar de la explicación.
 *
 * Es una hoja modal de Material 3: en Android, Atrás y tocar fuera la cierran sin guardar, y el lector
 * de pantalla queda dentro de ella mientras está abierta.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HojaDelTope(
    categoria: Categoria,
    tope: Tope?,
    loQueLleva: String,
    alGuardar: (Dinero) -> Unit,
    alQuitar: () -> Unit,
    alCerrar: () -> Unit,
) {
    val colores = Bolsillo.colores
    val tipo = Bolsillo.tipografia
    val estadoDeLaHoja = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val alcance = rememberCoroutineScope()
    var monto by remember { mutableStateOf(tope?.let { MontoEnEdicion(it.monto.pesos.toString()) } ?: MontoEnEdicion()) }
    var intacto by remember { mutableStateOf(tope != null) }
    var aviso by remember { mutableStateOf(false) }
    // El de hoy cuenta como seleccionado: cualquier cambio parte de cero mientras no se haya tocado.
    val actualizar: ((MontoEnEdicion) -> MontoEnEdicion) -> Unit = { cambio ->
        val nuevo = cambio(if (intacto) MontoEnEdicion() else monto)
        monto = nuevo
        intacto = false
        if (nuevo.dinero != null) aviso = false
    }
    // Primero se hace lo que se pidió y después baja la hoja; al terminar, vuelve a Categorías.
    val yCerrar: (() -> Unit) -> Unit = { accion ->
        accion()
        alcance.launch { estadoDeLaHoja.hide() }.invokeOnCompletion { alCerrar() }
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
                .testTag(MarcasDeCategorias.HOJA)
                .verticalScroll(remember { ScrollState(0) })
                .padding(start = Medidas.margen, end = Medidas.margen, bottom = Medidas.e4),
            verticalArrangement = Arrangement.spacedBy(Medidas.e3),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    TextosDeTope.tituloDeLaHoja(categoria),
                    style = tipo.titular,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                BotonIcono(Iconos.cerrar, "Cerrar sin guardar", { yCerrar {} })
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Medidas.e3)) {
                ChipDeCategoria(categoria)
                Column {
                    Text(categoria.nombre, style = tipo.opcion)
                    Text(loQueLleva, style = tipo.nota, color = colores.tintaSuave)
                }
            }
            LineaDelMonto(monto, rotulo = "Tope", marca = MarcasDeCategorias.MONTO_DEL_TOPE, alActualizar = actualizar)
            if (aviso) {
                AvisoDeMontoInvalido(TextosDeTope.AVISO_MONTO, MarcasDeCategorias.AVISO_DEL_MONTO)
            } else {
                Text(
                    TextosDeTope.EXPLICACION,
                    style = tipo.nota,
                    color = colores.tintaSuave,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = Medidas.e1),
                )
            }
            TecladoNumerico(
                alTocar = { tecla -> actualizar { it.tecla(tecla) } },
                alBorrar = { actualizar { it.borrar() } },
            )
            BotonPrincipal(TextosDeTope.GUARDAR, alTocar = {
                val dinero = monto.dinero
                if (dinero == null) aviso = true else yCerrar { alGuardar(dinero) }
            }, modifier = Modifier.padding(top = Medidas.e2))
            if (tope != null) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    BotonDeTexto(TextosDeTope.QUITAR, { yCerrar(alQuitar) }, descripcion = "${TextosDeTope.QUITAR} de ${categoria.nombre}")
                }
            }
        }
    }
}
