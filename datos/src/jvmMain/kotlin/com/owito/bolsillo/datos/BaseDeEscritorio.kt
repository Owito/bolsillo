package com.owito.bolsillo.datos

import androidx.room.Room
import java.io.File

/** Abre (y crea si no existe) la base en ese archivo. */
fun abrirBaseDeBolsillo(archivo: File): BaseDeBolsillo {
    archivo.absoluteFile.parentFile?.mkdirs()
    return Room.databaseBuilder<BaseDeBolsillo>(name = archivo.absolutePath).armar()
}
