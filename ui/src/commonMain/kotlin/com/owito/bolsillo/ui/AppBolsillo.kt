package com.owito.bolsillo.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.owito.bolsillo.dominio.enBogota
import com.owito.bolsillo.ui.pantallas.CategoriasPantalla
import com.owito.bolsillo.ui.pantallas.HistorialPantalla
import com.owito.bolsillo.ui.pantallas.InicioPantalla
import com.owito.bolsillo.ui.pantallas.RegistroPantalla
import com.owito.bolsillo.ui.pantallas.ResumenPantalla
import com.owito.bolsillo.ui.tema.TemaDeBolsillo

/**
 * Raíz de la interfaz compartida por Android, iOS y escritorio. Recibe sus dependencias ya armadas
 * (las apps cablean la base) y la navegación, para que Android conecte el Atrás del sistema.
 */
@Composable
fun AppBolsillo(
    dependencias: DependenciasDeBolsillo,
    navegacion: Navegacion = remember { Navegacion() },
    oscuro: Boolean = isSystemInDarkTheme(),
) {
    val estado = remember(dependencias) { EstadoDeBolsillo(dependencias) }
    val actual = navegacion.actual
    val version = estado.version
    val mesActual = remember(version, actual) { estado.mesActual() }
    var mesDelHistorial by remember { mutableStateOf(mesActual) }
    val irA: (Pantalla) -> Unit = { destino ->
        if (destino == Pantalla.HISTORIAL) mesDelHistorial = mesActual
        navegacion.ir(destino)
    }
    val registrar = { irA(Pantalla.REGISTRO) }

    // La confirmación con "Deshacer" acompaña solo al Inicio al que se vuelve después de guardar.
    LaunchedEffect(actual) {
        if (actual != Pantalla.INICIO) estado.descartarConfirmacion()
    }

    TemaDeBolsillo(oscuro = oscuro) {
        when (actual) {
            Pantalla.INICIO -> {
                val resumen = remember(version, mesActual) { estado.resumen(mesActual) }
                val ultimo = remember(version) { estado.ultimoGuardado()?.enBogota() }
                InicioPantalla(
                    resumen = resumen,
                    ahora = remember(version, actual) { estado.ahora() },
                    ultimoGuardado = ultimo,
                    confirmacion = estado.confirmacion,
                    alRegistrar = registrar,
                    alDeshacer = estado::deshacer,
                    alIr = irA,
                )
            }
            Pantalla.REGISTRO -> RegistroPantalla(
                alGuardar = { tipo, monto, categoria ->
                    estado.registrar(tipo, monto, categoria)
                    navegacion.ir(Pantalla.INICIO)
                },
                alCancelar = { navegacion.volver() },
            )
            Pantalla.HISTORIAL -> HistorialPantalla(
                resumen = remember(version, mesDelHistorial) { estado.resumen(mesDelHistorial) },
                mesActual = mesActual,
                alCambiarMes = { mesDelHistorial = it },
                alRegistrar = registrar,
                alIr = irA,
            )
            Pantalla.RESUMEN -> ResumenPantalla(remember(version, mesActual) { estado.resumen(mesActual) }, registrar, irA)
            Pantalla.CATEGORIAS -> CategoriasPantalla(remember(version, mesActual) { estado.resumen(mesActual) }, registrar, irA)
        }
    }
}
