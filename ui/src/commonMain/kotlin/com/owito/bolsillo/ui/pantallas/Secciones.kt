package com.owito.bolsillo.ui.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.owito.bolsillo.dominio.Mes
import com.owito.bolsillo.dominio.ResumenDelMes
import com.owito.bolsillo.dominio.enBogota
import com.owito.bolsillo.ui.Formato
import com.owito.bolsillo.ui.Pantalla
import com.owito.bolsillo.ui.componentes.AccionDelMuelle
import com.owito.bolsillo.ui.componentes.BarraApilada
import com.owito.bolsillo.ui.componentes.BotonCuadro
import com.owito.bolsillo.ui.componentes.BotonDeAccion
import com.owito.bolsillo.ui.componentes.Cabeza
import com.owito.bolsillo.ui.componentes.FilaDeMovimiento
import com.owito.bolsillo.ui.componentes.Flujo
import com.owito.bolsillo.ui.componentes.Iconos
import com.owito.bolsillo.ui.componentes.MarcoDePantalla
import com.owito.bolsillo.ui.componentes.TituloDeSeccion
import com.owito.bolsillo.ui.componentes.fileteInferior
import com.owito.bolsillo.ui.componentes.fileteSuperior
import com.owito.bolsillo.ui.tema.Bolsillo
import com.owito.bolsillo.ui.tema.Medidas

/** El muelle de las secciones: acción principal y barra de navegación. */
private fun MuelleDeSeccion(actual: Pantalla, alRegistrar: () -> Unit, alIr: (Pantalla) -> Unit): @Composable ColumnScope.() -> Unit = {
    AccionDelMuelle { BotonDeAccion("Registrar", Iconos.mas, alRegistrar) }
    BarraDeLaApp(actual, alIr)
}

/** Historial (HU-004, sin pulir): los movimientos de un mes por día, del más reciente al más antiguo. */
@Composable
fun HistorialPantalla(
    resumen: ResumenDelMes,
    mesActual: Mes,
    alCambiarMes: (Mes) -> Unit,
    alRegistrar: () -> Unit,
    alIr: (Pantalla) -> Unit,
) {
    MarcoDePantalla(muelle = MuelleDeSeccion(Pantalla.HISTORIAL, alRegistrar, alIr)) {
        val colores = Bolsillo.colores
        val tipo = Bolsillo.tipografia
        val mes = resumen.mes
        Cabeza("Historial", "Del más reciente al más antiguo")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .fileteInferior(Medidas.bordeEstructura, colores.imprenta)
                .padding(vertical = Medidas.e2),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Medidas.e2),
        ) {
            BotonCuadro(Iconos.izquierda, "Mes anterior: ${Formato.mesEnFrase(mes.anterior())}", { alCambiarMes(mes.anterior()) })
            Text(Formato.mes(mes), style = tipo.boton, textAlign = TextAlign.Center, modifier = Modifier.weight(1f).semantics { heading() })
            val hayDespues = mes < mesActual
            BotonCuadro(
                Iconos.derecha,
                if (hayDespues) "Mes siguiente: ${Formato.mesEnFrase(mes.siguiente())}" else "Mes siguiente: ${Formato.mesEnFrase(mes.siguiente())}, todavía no empieza",
                { alCambiarMes(mes.siguiente()) },
                activo = hayDespues,
            )
        }
        Flujo("Ingresos del mes", resumen.balance.ingresos, "Gastos del mes", resumen.balance.gastos, Modifier.padding(top = Medidas.e3, bottom = Medidas.e2))
        if (resumen.movimientos.isEmpty()) {
            Text("No hay movimientos en ${Formato.mesEnFrase(mes)}.", style = tipo.cuerpo, color = colores.menuda, modifier = Modifier.padding(top = Medidas.e4))
        }
        resumen.movimientos.groupBy { it.instante.enBogota().date }.forEach { (fecha, delDia) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .fileteInferior(Medidas.bordeEstructura, colores.imprenta)
                    .padding(top = Medidas.e4, bottom = 6.dp + Medidas.bordeEstructura)
                    .semantics(mergeDescendants = true) { heading() },
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(Medidas.e2),
            ) {
                Text("${fecha.day}", style = tipo.indice)
                Text(Formato.diaDeLaSemana(fecha), style = tipo.etiqueta, color = colores.menuda)
            }
            delDia.forEach { FilaDeMovimiento(it, conDia = false) }
        }
    }
}

/** Categorías (HU-005, sin pulir): las seis, ordenadas por lo gastado en el mes. */
@Composable
fun CategoriasPantalla(resumen: ResumenDelMes, alRegistrar: () -> Unit, alIr: (Pantalla) -> Unit) {
    MarcoDePantalla(muelle = MuelleDeSeccion(Pantalla.CATEGORIAS, alRegistrar, alIr)) {
        val colores = Bolsillo.colores
        val tipo = Bolsillo.tipografia
        Cabeza("Categorías", Formato.mes(resumen.mes))
        Text(
            "Ordenadas por lo que llevas gastado este mes.",
            style = tipo.nota,
            color = colores.menuda,
            modifier = Modifier.padding(top = 12.dp, bottom = Medidas.e1),
        )
        Column(Modifier.padding(top = Medidas.e2).fileteSuperior(Medidas.bordeEstructura, colores.imprenta)) {
            resumen.porCategoria.forEachIndexed { i, total ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .fileteInferior(Medidas.bordeReticula, colores.imprenta)
                        .padding(vertical = 12.dp)
                        .semantics(mergeDescendants = true) {},
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("${i + 1}", style = tipo.indice, modifier = Modifier.width(28.dp))
                    Icon(Iconos.de(total.categoria), contentDescription = null, modifier = Modifier.size(24.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(total.categoria.nombre, style = tipo.opcion)
                        Text(
                            if (total.total == 0L) "Sin gastos este mes" else "${Formato.porcentaje(total.decimas)} de tus gastos",
                            style = tipo.nota,
                            color = colores.menuda,
                        )
                    }
                    Text(Formato.pesos(total.total), style = tipo.cifra, textAlign = TextAlign.End)
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .fileteInferior(Medidas.bordeEstructura, colores.imprenta)
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text("Total de gastos", style = tipo.boton)
            Text(Formato.pesos(resumen.balance.gastos), style = tipo.cifraMedia)
        }
    }
}

/** Resumen (HU-007, sin pulir): ingresos, gastos y el reparto de los gastos por categoría. */
@Composable
fun ResumenPantalla(resumen: ResumenDelMes, alRegistrar: () -> Unit, alIr: (Pantalla) -> Unit) {
    MarcoDePantalla(muelle = MuelleDeSeccion(Pantalla.RESUMEN, alRegistrar, alIr)) {
        val colores = Bolsillo.colores
        val tipo = Bolsillo.tipografia
        val balance = resumen.balance
        Cabeza("Resumen", Formato.mes(resumen.mes))
        Flujo("Ingresos del mes", balance.ingresos, "Gastos del mes", balance.gastos, Modifier.padding(top = Medidas.e3, bottom = Medidas.e3))
        val proporcion = when {
            balance.ingresos > 0 -> {
                val porciento = (balance.gastos * 100 + balance.ingresos / 2) / balance.ingresos
                "Gastaste el $porciento${Formato.NBSP}% de lo que entró este mes; " +
                    (if (balance.saldo >= 0) "te quedan ${Formato.pesos(balance.saldo)}." else "el saldo es ${Formato.pesos(balance.saldo)}.")
            }
            balance.gastos > 0 -> "Este mes no has registrado ingresos."
            else -> "Todavía no hay movimientos en ${Formato.mesEnFrase(resumen.mes)}."
        }
        Text(proporcion, style = tipo.nota, color = colores.menuda, modifier = Modifier.padding(bottom = Medidas.e4))
        if (balance.gastos > 0) {
            TituloDeSeccion("Gastos por categoría")
            Spacer(Modifier.height(Medidas.e3))
            BarraApilada(resumen.porCategoria, alto = 44)
            Spacer(Modifier.height(Medidas.e3))
            Column(Modifier.fileteSuperior(Medidas.bordeReticula, colores.imprenta)) {
                resumen.porCategoria.filter { it.total > 0 }.forEachIndexed { i, total ->
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .fileteInferior(Medidas.bordeReticula, colores.imprenta)
                            .padding(top = 10.dp, bottom = 12.dp)
                            .semantics(mergeDescendants = true) {},
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Bottom) {
                            Text("${i + 1}", style = tipo.indice, modifier = Modifier.width(28.dp))
                            Text(total.categoria.nombre, style = tipo.opcion, modifier = Modifier.weight(1f))
                            Text(Formato.pesos(total.total), style = tipo.cifra)
                            Text(Formato.porcentaje(total.decimas), style = tipo.cifra, textAlign = TextAlign.End, maxLines = 1, softWrap = false, modifier = Modifier.widthIn(min = 64.dp))
                        }
                        Row {
                            Spacer(Modifier.width(40.dp))
                            Box(Modifier.weight(1f)) {
                                Box(
                                    Modifier
                                        .fillMaxWidth(total.decimas / 1000f)
                                        .height(10.dp)
                                        .background(colores.gasto),
                                )
                            }
                        }
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .fileteInferior(Medidas.bordeEstructura, colores.imprenta)
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Text("Total", style = tipo.boton)
                Text("${Formato.pesos(balance.gastos)} · ${Formato.porcentaje(1000)}", style = tipo.cifra)
            }
        }
    }
}
