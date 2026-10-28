package com.owito.bolsillo.datos

import java.io.File
import kotlin.test.Test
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
}
