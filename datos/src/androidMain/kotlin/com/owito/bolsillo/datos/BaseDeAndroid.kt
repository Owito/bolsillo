package com.owito.bolsillo.datos

import android.content.Context
import androidx.room.Room

/** Abre (y crea si no existe) la base en la carpeta privada de la app. */
fun abrirBaseDeBolsillo(contexto: Context): BaseDeBolsillo {
    val app = contexto.applicationContext
    return Room.databaseBuilder<BaseDeBolsillo>(
        context = app,
        name = app.getDatabasePath(BaseDeBolsillo.ARCHIVO).absolutePath,
    ).armar()
}
