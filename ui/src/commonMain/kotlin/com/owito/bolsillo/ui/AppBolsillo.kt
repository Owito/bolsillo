package com.owito.bolsillo.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.owito.bolsillo.ui.componentes.MesDePantalla
import com.owito.bolsillo.ui.pantallas.CategoriasPantalla
import com.owito.bolsillo.ui.pantallas.HistorialPantalla
import com.owito.bolsillo.ui.pantallas.InicioPantalla
import com.owito.bolsillo.ui.pantallas.RegistroPantalla
import com.owito.bolsillo.ui.pantallas.ResumenPantalla
import com.owito.bolsillo.ui.tema.TemaDeBolsillo

/**
 * Raíz de la interfaz compartida por Android, iOS y escritorio. Recibe sus dependencias ya armadas
 * (las apps cablean la base) y la navegación, para que Android conecte el Atrás del sistema.
 *
 * Inicio, Historial, Resumen y Categorías miran el mismo mes (HU-004): el que se elige con las flechas
 * en cualquiera de ellas se conserva al cambiar de sección.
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
    val hoy = remember(version, actual) { estado.ahora().date }
    val mes = estado.mesElegido(mesActual)
    val mesDePantalla = MesDePantalla(mes, mesActual, estado::elegirMes)
    val resumen = remember(version, mes) { estado.resumen(mes) }
    val irA: (Pantalla) -> Unit = { navegacion.ir(it) }
    val registrar = { irA(Pantalla.REGISTRO) }

    // La confirmación con "Deshacer" acompaña solo al Inicio al que se vuelve después de guardar.
    LaunchedEffect(actual) {
        if (actual != Pantalla.INICIO) estado.descartarConfirmacion()
    }

    TemaDeBolsillo(oscuro = oscuro) {
        when (actual) {
            Pantalla.INICIO -> InicioPantalla(
                resumen = resumen,
                mes = mesDePantalla,
                hoy = hoy,
                confirmacion = estado.confirmacion,
                alRegistrar = registrar,
                alDeshacer = estado::deshacer,
                alIr = irA,
            )
            Pantalla.REGISTRO -> RegistroPantalla(
                hoy = hoy,
                alGuardar = { tipo, monto, categoria ->
                    estado.registrar(tipo, monto, categoria)
                    navegacion.ir(Pantalla.INICIO)
                },
                alCancelar = { navegacion.volver() },
            )
            Pantalla.HISTORIAL -> HistorialPantalla(resumen, mesDePantalla, hoy, registrar, irA)
            Pantalla.RESUMEN -> ResumenPantalla(
                resumen = resumen,
                serie = remember(resumen, hoy) { estado.gastoAcumulado(resumen) },
                mes = mesDePantalla,
                alRegistrar = registrar,
                alIr = irA,
            )
            Pantalla.CATEGORIAS -> CategoriasPantalla(
                resumen = resumen,
                // La versión va en la llave: cambiar un tope no cambia los movimientos, así que el
                // resumen sale igual (data class) y sin ella quedarían los estados de antes.
                topes = remember(version, resumen) { estado.estadosDeTopes(resumen) },
                mes = mesDePantalla,
                alFijarTope = { categoria, monto -> estado.fijarTope(categoria, monto) },
                alQuitarTope = estado::quitarTope,
                alRegistrar = registrar,
                alIr = irA,
            )
        }
    }
}
