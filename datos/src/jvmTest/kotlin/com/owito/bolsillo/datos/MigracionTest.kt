package com.owito.bolsillo.datos

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.owito.bolsillo.dominio.Categoria
import com.owito.bolsillo.dominio.Dinero
import com.owito.bolsillo.dominio.Mes
import com.owito.bolsillo.dominio.Movimiento
import com.owito.bolsillo.dominio.TipoDeMovimiento
import com.owito.bolsillo.dominio.Tope
import com.owito.bolsillo.dominio.ZONA_BOGOTA
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toInstant
import java.io.File
import java.nio.file.Files
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

/**
 * I-01 al instalar una versión nueva encima: una base en la versión 1 (la de S5 a S9, solo con
 * `movimiento`) pasa a la 2 (con `tope`, HU-006) y conserva exactamente los mismos movimientos:
 * montos, categorías, tipos e instantes con sus nanosegundos. Se prueba de dos maneras, con el
 * `MigrationTestHelper` de Room contra los esquemas exportados y con una base v1 armada a mano con el
 * SQL de `schemas/.../1.json`, abierta después con la misma función que usa la app.
 */
class MigracionTest {

    private val carpeta: File = Files.createTempDirectory("bolsillo-migracion").toFile()
    private val archivo = File(carpeta, BaseDeBolsillo.ARCHIVO)
    private val esquemas = File("schemas")
    private val abiertas = mutableListOf<BaseDeBolsillo>()
    private val conexiones = mutableListOf<SQLiteConnection>()

    @AfterTest
    fun limpiar() {
        conexiones.forEach { runCatching { it.close() } }
        abiertas.forEach { it.close() }
        carpeta.deleteRecursively()
    }

    private fun bogota(mes: Int, dia: Int, hora: Int, minuto: Int, nanos: Int = 0): Instant {
        val base = LocalDateTime(2026, mes, dia, hora, minuto).toInstant(ZONA_BOGOTA)
        return Instant.fromEpochSeconds(base.epochSeconds, nanos)
    }

    /** Los movimientos que ya tenía la app: los dos tipos, las seis categorías, bordes de mes y nanosegundos. */
    private fun conocidos() = listOf(
        Movimiento("s1", TipoDeMovimiento.INGRESO, Dinero(2_900_000), Categoria.OTROS, bogota(9, 5, 8, 0)),
        Movimiento("s2", TipoDeMovimiento.GASTO, Dinero(60_000), Categoria.MERCADO, bogota(9, 12, 10, 40)),
        Movimiento("s3", TipoDeMovimiento.GASTO, Dinero(25_000), Categoria.TRANSPORTE, bogota(9, 12, 18, 5)),
        Movimiento("s4", TipoDeMovimiento.GASTO, Dinero(40_000), Categoria.OCIO, bogota(9, 30, 23, 30)),
        Movimiento("o1", TipoDeMovimiento.INGRESO, Dinero(3_200_000), Categoria.OTROS, bogota(10, 1, 0, 0)),
        Movimiento("o2", TipoDeMovimiento.GASTO, Dinero(98_000), Categoria.SERVICIOS, bogota(10, 29, 9, 48, 123_456_789)),
        Movimiento("o3", TipoDeMovimiento.GASTO, Dinero(45_000), Categoria.SALUD, bogota(10, 29, 9, 50, 1)),
        Movimiento("o4", TipoDeMovimiento.GASTO, Dinero(18_500), Categoria.TRANSPORTE, bogota(10, 28, 10, 22, 999_999_999)),
        Movimiento("o5", TipoDeMovimiento.GASTO, Dinero(Dinero.MAXIMO), Categoria.OTROS, bogota(10, 31, 23, 59)),
        Movimiento("o6", TipoDeMovimiento.GASTO, Dinero(1), Categoria.MERCADO, bogota(11, 1, 0, 0)),
    )

    private fun ordenados(lista: List<Movimiento>) =
        lista.sortedWith(compareByDescending<Movimiento> { it.instante }.thenByDescending { it.id })

    /** Inserta como lo hacía la versión 1: slugs, monto en pesos y el instante en dos columnas. */
    private fun SQLiteConnection.insertar(movimientos: List<Movimiento>) {
        movimientos.forEach { m ->
            prepare(
                "INSERT INTO movimiento (id, tipo, monto_pesos, categoria, instante_segundos, instante_nanos) VALUES (?, ?, ?, ?, ?, ?)",
            ).use { sentencia ->
                sentencia.bindText(1, m.id)
                sentencia.bindText(2, if (m.esIngreso) "ingreso" else "gasto")
                sentencia.bindLong(3, m.monto.pesos)
                sentencia.bindText(4, m.categoria.slug)
                sentencia.bindLong(5, m.instante.epochSeconds)
                sentencia.bindLong(6, m.instante.nanosecondsOfSecond.toLong())
                sentencia.step()
            }
        }
    }

    private fun SQLiteConnection.entero(sql: String): Long = prepare(sql).use { it.step(); it.getLong(0) }

    private fun SQLiteConnection.textos(sql: String): List<String> = prepare(sql).use { s ->
        buildList { while (s.step()) add(s.getText(0)) }
    }

    private fun abrirComoLaApp(): BaseDeBolsillo = abrirBaseDeBolsillo(archivo).also { abiertas += it }

    @Test
    fun conElAyudanteDeRoomLaV1MigraALaV2YValidaElEsquema() {
        val ayudante = MigrationTestHelper(
            schemaDirectoryPath = esquemas.toPath(),
            databasePath = archivo.toPath(),
            driver = BundledSQLiteDriver(),
            databaseClass = BaseDeBolsillo::class,
            databaseFactory = { BaseDeBolsilloConstructor.initialize() },
        )
        val movimientos = conocidos()

        // La base en la versión 1, con los movimientos de antes de los topes.
        val v1 = ayudante.createDatabase(1).also { conexiones += it }
        v1.insertar(movimientos.shuffled(Random(7)))
        assertEquals(1L, v1.entero("PRAGMA user_version"))
        v1.close()

        // La migración corre y Room compara la base resultante con schemas/.../2.json.
        val v2 = ayudante.runMigrationsAndValidate(2, MIGRACIONES).also { conexiones += it }
        assertEquals(2L, v2.entero("PRAGMA user_version"))
        assertEquals(movimientos.size.toLong(), v2.entero("SELECT COUNT(*) FROM movimiento"))
        assertEquals(0L, v2.entero("SELECT COUNT(*) FROM tope"), "Migrar no inventa topes")
        v2.close()

        // Y la app la abre y lee exactamente lo mismo que se guardó en la versión 1.
        val base = abrirComoLaApp()
        assertEquals(ordenados(movimientos), RepositorioDeMovimientosRoom(base).todos())
        assertTrue(RepositorioDeTopesRoom(base).todos().isEmpty())
    }

    /**
     * Sin depender del ayudante: la base v1 se arma con el SQL tal como quedó exportado en
     * `schemas/.../1.json` (tabla, índice y la tabla maestra de Room con su hash) y `user_version` 1,
     * con trescientos movimientos generados más los conocidos; después se abre con la versión 2.
     */
    @Test
    fun unaBaseArmadaConElSqlDelEsquema1SeAbreConLaVersion2SinPerderNada() {
        val v1 = File(esquemas, "com.owito.bolsillo.datos.BaseDeBolsillo/1.json").readText()
        val crear = Regex("\"createSql\": \"(.*?)\"").findAll(v1).map { it.groupValues[1].replace("\${TABLE_NAME}", "movimiento") }.toList()
        val preparar = Regex("\"setupQueries\": \\[(.*?)]", RegexOption.DOT_MATCHES_ALL).find(v1)!!.groupValues[1]
            .let { Regex("\"((?:[^\"\\\\]|\\\\.)*)\"").findAll(it).map { m -> m.groupValues[1] }.toList() }
        assertEquals(2, crear.size, "Tabla e índice de la versión 1")
        assertEquals(2, preparar.size, "Tabla maestra de Room y su hash")

        val azar = Random(20261029)
        val desde = bogota(1, 1, 0, 0).epochSeconds
        val hasta = bogota(12, 31, 23, 59).epochSeconds
        val generados = List(300) { i ->
            Movimiento(
                id = "g$i",
                tipo = TipoDeMovimiento.entries[azar.nextInt(2)],
                monto = Dinero(azar.nextLong(1, Dinero.MAXIMO + 1)),
                categoria = Categoria.entries[azar.nextInt(Categoria.entries.size)],
                instante = Instant.fromEpochSeconds(azar.nextLong(desde, hasta), azar.nextInt(0, 1_000_000_000)),
            )
        }
        val todos = conocidos() + generados

        val conexion = BundledSQLiteDriver().open(archivo.absolutePath).also { conexiones += it }
        (crear + preparar).forEach { conexion.execSQL(it) }
        conexion.execSQL("PRAGMA user_version = 1")
        conexion.insertar(todos)
        val sqlDeMovimientoAntes = conexion.textos("SELECT sql FROM sqlite_master WHERE name = 'movimiento'")
        conexion.close()

        val base = abrirComoLaApp()
        assertEquals(ordenados(todos), RepositorioDeMovimientosRoom(base).todos())
        assertTrue(RepositorioDeTopesRoom(base).todos().isEmpty(), "Una base migrada no trae topes")
        base.close()
        abiertas.remove(base)

        // Después de migrar: la versión actual (3), la tabla de movimientos intacta y las de topes y
        // perfil creadas (las dos migraciones corren en orden: 1 a 2 y 2 a 3).
        val despues = BundledSQLiteDriver().open(archivo.absolutePath).also { conexiones += it }
        assertEquals(3L, despues.entero("PRAGMA user_version"))
        assertEquals(sqlDeMovimientoAntes, despues.textos("SELECT sql FROM sqlite_master WHERE name = 'movimiento'"))
        assertEquals(listOf("tope"), despues.textos("SELECT name FROM sqlite_master WHERE type = 'table' AND name = 'tope'"))
        assertEquals(listOf("perfil"), despues.textos("SELECT name FROM sqlite_master WHERE type = 'table' AND name = 'perfil'"))
        despues.close()

        // Abrir otra vez (ya en la versión 3) no cambia nada.
        assertEquals(ordenados(todos), RepositorioDeMovimientosRoom(abrirComoLaApp()).todos())
    }

    /**
     * La app nunca borra la base para salir del paso: una base de una versión que no conoce (la 4,
     * como si se instalara una versión vieja encima de una nueva) no se abre, y sus movimientos siguen
     * ahí. Con una migración destructiva, Room la habría vaciado.
     */
    @Test
    fun unaBaseDeUnaVersionQueLaAppNoConoceNoSeBorra() {
        val conexion = BundledSQLiteDriver().open(archivo.absolutePath).also { conexiones += it }
        conexion.execSQL(
            "CREATE TABLE IF NOT EXISTS `movimiento` (`id` TEXT NOT NULL, `tipo` TEXT NOT NULL, `monto_pesos` INTEGER NOT NULL, " +
                "`categoria` TEXT NOT NULL, `instante_segundos` INTEGER NOT NULL, `instante_nanos` INTEGER NOT NULL, PRIMARY KEY(`id`))",
        )
        conexion.insertar(conocidos())
        conexion.execSQL("PRAGMA user_version = 4")
        conexion.close()

        assertFails { RepositorioDeMovimientosRoom(abrirComoLaApp()).todos() }

        val despues = BundledSQLiteDriver().open(archivo.absolutePath).also { conexiones += it }
        assertEquals(conocidos().size.toLong(), despues.entero("SELECT COUNT(*) FROM movimiento"))
        assertEquals(4L, despues.entero("PRAGMA user_version"))
    }

    /**
     * HU-011 (D-62): quien ya usaba la versión 2 (movimientos y topes, con la constancia de un aviso)
     * instala la 3 encima. La migración solo agrega la tabla del perfil, vacía, y Room la valida contra
     * `schemas/.../3.json`; los movimientos y los topes se leen exactamente igual y no hay perfil, así que
     * la app muestra la bienvenida una vez.
     */
    @Test
    fun conElAyudanteDeRoomLaV2MigraALaV3SinTocarMovimientosNiTopes() {
        val ayudante = MigrationTestHelper(
            schemaDirectoryPath = esquemas.toPath(),
            databasePath = archivo.toPath(),
            driver = BundledSQLiteDriver(),
            databaseClass = BaseDeBolsillo::class,
            databaseFactory = { BaseDeBolsilloConstructor.initialize() },
        )
        val movimientos = conocidos()

        val v2 = ayudante.createDatabase(2).also { conexiones += it }
        v2.insertar(movimientos.shuffled(Random(11)))
        v2.execSQL("INSERT INTO tope (categoria, monto_pesos, aviso_anio, aviso_mes, aviso_movimiento) VALUES ('mercado', 50000, 2026, 9, 's2')")
        v2.execSQL("INSERT INTO tope (categoria, monto_pesos, aviso_anio, aviso_mes, aviso_movimiento) VALUES ('ocio', 300000, NULL, NULL, NULL)")
        assertEquals(2L, v2.entero("PRAGMA user_version"))
        v2.close()

        val v3 = ayudante.runMigrationsAndValidate(3, MIGRACIONES).also { conexiones += it }
        assertEquals(3L, v3.entero("PRAGMA user_version"))
        assertEquals(movimientos.size.toLong(), v3.entero("SELECT COUNT(*) FROM movimiento"))
        assertEquals(2L, v3.entero("SELECT COUNT(*) FROM tope"))
        assertEquals(0L, v3.entero("SELECT COUNT(*) FROM perfil"), "Migrar no inventa un perfil")
        v3.close()

        val base = abrirComoLaApp()
        assertEquals(ordenados(movimientos), RepositorioDeMovimientosRoom(base).todos())
        val topes = RepositorioDeTopesRoom(base)
        assertEquals(listOf(Tope(Categoria.MERCADO, Dinero(50_000)), Tope(Categoria.OCIO, Dinero(300_000))), topes.todos())
        assertEquals(Mes(2026, 9), topes.avisoDe(Categoria.MERCADO)?.mes)
        assertEquals("s2", topes.avisoDe(Categoria.MERCADO)?.movimiento)
        assertNull(RepositorioDePerfilRoom(base).leer())
    }
}
