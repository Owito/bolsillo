package com.owito.bolsillo.android

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.owito.bolsillo.datos.RepositorioDeMovimientosRoom
import com.owito.bolsillo.datos.RepositorioDePerfilRoom
import com.owito.bolsillo.datos.RepositorioDeTopesRoom
import com.owito.bolsillo.datos.abrirBaseDeBolsillo
import com.owito.bolsillo.ui.AppBolsillo
import com.owito.bolsillo.ui.DependenciasDeBolsillo
import com.owito.bolsillo.ui.Navegacion

/** Construye las dependencias una sola vez por proceso (inyección manual, sin librería). */
class AplicacionBolsillo : Application() {
    val dependencias: DependenciasDeBolsillo by lazy {
        val base = abrirBaseDeBolsillo(this)
        DependenciasDeBolsillo(
            repositorio = RepositorioDeMovimientosRoom(base),
            topes = RepositorioDeTopesRoom(base),
            perfil = RepositorioDePerfilRoom(base),
        )
    }
}

class ActividadPrincipal : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Android 15 fuerza borde a borde (targetSdk 35+): la interfaz pinta el fondo completo
        // y aplica los márgenes del sistema solo al contenido.
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val dependencias = (application as AplicacionBolsillo).dependencias
        setContent {
            val navegacion = remember { Navegacion() }
            // Atrás del sistema: desde Registro o una sección vuelve dentro de la app; solo desde
            // Inicio deja que Android cierre la actividad.
            BackHandler(enabled = navegacion.puedeVolver) { navegacion.volver() }
            // La actividad maneja el cambio de modo claro u oscuro sin recrearse, así que el color
            // de los iconos de las barras del sistema se ajusta aquí en cada cambio de tema. Sin
            // esto, al pasar a claro con la app abierta el reloj quedaba blanco sobre el fondo claro
            // (se vio en el emulador).
            val oscuro = isSystemInDarkTheme()
            val vista = LocalView.current
            SideEffect {
                val barras = WindowCompat.getInsetsController(window, vista)
                barras.isAppearanceLightStatusBars = !oscuro
                barras.isAppearanceLightNavigationBars = !oscuro
            }
            AppBolsillo(dependencias, navegacion, oscuro)
        }
    }
}
