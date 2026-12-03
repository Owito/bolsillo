package com.owito.bolsillo.datos

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * El esquema versionado es parte del contrato de I-01: una versión nueva de la app tiene que saber
 * migrar desde la anterior, y para eso el esquema de cada versión queda exportado en el repo.
 */
class EsquemaTest {

    private val carpeta = File("schemas/com.owito.bolsillo.datos.BaseDeBolsillo")

    @Test
    fun elEsquemaV1EstaExportadoConLaTablaDeMovimientos() {
        val v1 = File(carpeta, "1.json")
        assertTrue(v1.isFile, "Falta el esquema exportado en ${v1.absolutePath}")
        val texto = v1.readText()
        assertTrue("\"version\": 1" in texto)
        assertTrue("\"tableName\": \"movimiento\"" in texto)
        listOf("id", "tipo", "monto_pesos", "categoria", "instante_segundos", "instante_nanos").forEach {
            assertTrue("\"columnName\": \"$it\"" in texto, "Falta la columna $it en el esquema v1")
        }
    }

    @Test
    fun elEsquemaV2AgregaLaTablaDeTopesYDejaIgualLaDeMovimientos() {
        val v1 = File(carpeta, "1.json").readText()
        val v2 = File(carpeta, "2.json")
        assertTrue(v2.isFile, "Falta el esquema exportado en ${v2.absolutePath}")
        val texto = v2.readText()
        assertTrue("\"version\": 2" in texto)
        assertTrue("\"tableName\": \"tope\"" in texto)
        listOf("categoria", "monto_pesos", "aviso_anio", "aviso_mes", "aviso_movimiento").forEach {
            assertTrue("\"columnName\": \"$it\"" in texto, "Falta la columna $it en el esquema v2")
        }
        // La tabla de movimientos es la misma en las dos versiones: la migración no la toca.
        fun crearMovimiento(esquema: String) = esquema.lines().single { "createSql" in it && "`id` TEXT NOT NULL" in it }.trim()
        assertEquals(crearMovimiento(v1), crearMovimiento(texto))
    }

    @Test
    fun elEsquemaV3AgregaLaTablaDelPerfilYDejaIgualesLasOtras() {
        val v2 = File(carpeta, "2.json").readText()
        val v3 = File(carpeta, "3.json")
        assertTrue(v3.isFile, "Falta el esquema exportado en ${v3.absolutePath}")
        val texto = v3.readText()
        assertTrue("\"version\": 3" in texto)
        assertTrue("\"tableName\": \"perfil\"" in texto)
        listOf("id", "nombre").forEach {
            assertTrue("\"columnName\": \"$it\"" in texto, "Falta la columna $it en el esquema v3")
        }
        // El perfil es solo un nombre (D-62): ninguna columna para claves ni nada que sirva para entrar a otro lado.
        val crearPerfil = texto.lines().single { "createSql" in it && "`nombre` TEXT NOT NULL" in it }
        listOf("clave", "contrasena", "pin", "correo", "token").forEach {
            assertTrue("`$it`" !in crearPerfil, "La tabla del perfil no guarda $it")
        }
        // Movimientos y topes son los mismos en las dos versiones: la migración no los toca.
        // En el esquema exportado el nombre de la tabla va como ${TABLE_NAME}: cada una se ubica por una columna suya.
        fun crear(esquema: String, columna: String) = esquema.lines().single { "createSql" in it && "CREATE TABLE" in it && columna in it }.trim()
        assertEquals(crear(v2, "`instante_nanos`"), crear(texto, "`instante_nanos`"))
        assertEquals(crear(v2, "`aviso_movimiento`"), crear(texto, "`aviso_movimiento`"))
    }
}
