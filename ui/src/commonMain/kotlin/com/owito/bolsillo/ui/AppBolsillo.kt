package com.owito.bolsillo.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.owito.bolsillo.dominio.Movimiento
import com.owito.bolsillo.ui.componentes.MesDePantalla
import com.owito.bolsillo.ui.pantallas.BienvenidaPantalla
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
 *
 * Editar o borrar un movimiento (HU-010) empieza en su hoja de detalle, desde Inicio o el Historial.
 * Editar abre Registro con el movimiento cargado y, al guardar, vuelve a esa pantalla; borrar se queda
 * en ella. En las dos, la confirmación con Deshacer va en el muelle de esa pantalla.
 *
 * La primera vez que se abre en un teléfono no hay perfil: antes de todo va la bienvenida, que pide un
 * nombre o alias y lo guarda solo en el teléfono (HU-011, D-62). Con el perfil guardado se sigue a
 * Inicio, que lo saluda; las siguientes veces la app abre directo en Inicio.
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
    val registrar = {
        estado.abrirRegistro(null)
        irA(Pantalla.REGISTRO)
    }
    val editar: (Movimiento) -> Unit = {
        estado.abrirRegistro(it)
        irA(Pantalla.REGISTRO)
    }
    val borrar: (Movimiento) -> Unit = { estado.borrar(it, en = navegacion.actual) }
    // La confirmación con "Deshacer" solo acompaña a la pantalla donde se hizo lo que deshace.
    val confirmacion = estado.confirmacion?.takeIf { it.en == actual }

    LaunchedEffect(actual) {
        if (estado.confirmacion?.en != actual) estado.descartarConfirmacion()
    }

    TemaDeBolsillo(oscuro = oscuro) {
        val perfil = estado.perfil
        if (perfil == null) BienvenidaPantalla(alRegistrar = estado::registrarPerfil) else when (actual) {
            Pantalla.INICIO -> InicioPantalla(
                resumen = resumen,
                saludo = TextosDePerfil.saludo(perfil),
                mes = mesDePantalla,
                hoy = hoy,
                confirmacion = confirmacion,
                alRegistrar = registrar,
                alDeshacer = estado::deshacer,
                alIr = irA,
                alEditar = editar,
                alBorrar = borrar,
            )
            Pantalla.REGISTRO -> RegistroPantalla(
                hoy = hoy,
                editando = estado.editando,
                alGuardar = { tipo, monto, categoria ->
                    if (estado.editando != null) {
                        // Vuelve a donde se abrió el movimiento y deja ahí la confirmación.
                        navegacion.volver()
                        estado.guardarEdicion(tipo, monto, categoria, en = navegacion.actual)
                    } else {
                        estado.registrar(tipo, monto, categoria)
                        navegacion.ir(Pantalla.INICIO)
                    }
                },
                alCancelar = { navegacion.volver() },
            )
            Pantalla.HISTORIAL -> HistorialPantalla(
                resumen = resumen,
                mes = mesDePantalla,
                hoy = hoy,
                alRegistrar = registrar,
                alIr = irA,
                confirmacion = confirmacion,
                alDeshacer = estado::deshacer,
                alEditar = editar,
                alBorrar = borrar,
            )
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
