package com.owito.bolsillo.datos

import androidx.room.ColumnInfo
import androidx.room.ConstructedBy
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.Update
import androidx.room.Upsert
import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL

/**
 * La base local de Bolsillo: la única copia de los movimientos (intención I-01). Cada cambio de
 * esquema sube [Database.version], se exporta en `schemas/` y lleva su migración en [MIGRACIONES];
 * nunca se recrea la base para salir del paso (nada de migración destructiva).
 *
 * Versión 1: `movimiento`. Versión 2: además `tope` (HU-006). Versión 3: además `perfil`, el registro
 * local del primer uso (HU-011, D-62).
 */
@Database(entities = [MovimientoEntidad::class, TopeEntidad::class, PerfilEntidad::class], version = 3, exportSchema = true)
@ConstructedBy(BaseDeBolsilloConstructor::class)
abstract class BaseDeBolsillo : RoomDatabase() {
    internal abstract fun movimientos(): MovimientoDao

    internal abstract fun topes(): TopeDao

    internal abstract fun perfil(): PerfilDao

    companion object {
        /** El nombre del archivo; cada plataforma decide la carpeta. */
        const val ARCHIVO: String = "bolsillo.db"
    }
}

/** Room genera el `actual` en cada target; no se escribe a mano. */
@Suppress("NO_ACTUAL_FOR_EXPECT", "KotlinNoActualForExpect")
expect object BaseDeBolsilloConstructor : RoomDatabaseConstructor<BaseDeBolsillo> {
    override fun initialize(): BaseDeBolsillo
}

/**
 * De la versión 1 a la 2 (HU-006): solo se agrega la tabla de topes; `movimiento` no se toca, así que
 * los movimientos siguen exactamente iguales (I-01). El SQL es el `createSql` del esquema 2 exportado,
 * y `MigracionTest` comprueba las dos cosas contra una base real en la versión 1.
 */
internal val MIGRACION_1_A_2 = object : Migration(1, 2) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `tope` (`categoria` TEXT NOT NULL, `monto_pesos` INTEGER NOT NULL, " +
                "`aviso_anio` INTEGER, `aviso_mes` INTEGER, `aviso_movimiento` TEXT, PRIMARY KEY(`categoria`))",
        )
    }
}

/**
 * De la versión 2 a la 3 (HU-011, D-62): solo se agrega la tabla del perfil, vacía; `movimiento` y
 * `tope` no se tocan (I-01). Quien actualiza la app sin haberse registrado ve la bienvenida una vez y
 * después sus mismos movimientos. El SQL es el `createSql` del esquema 3 exportado (`MigracionTest`).
 */
internal val MIGRACION_2_A_3 = object : Migration(2, 3) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `perfil` (`id` INTEGER NOT NULL, `nombre` TEXT NOT NULL, PRIMARY KEY(`id`))",
        )
    }
}

/** Todas las migraciones, en orden. La app y las pruebas usan la misma lista. */
internal val MIGRACIONES: List<Migration> = listOf(MIGRACION_1_A_2, MIGRACION_2_A_3)

/** El mismo driver en todas las plataformas: SQLite empaquetado en la librería, y las migraciones. */
internal fun RoomDatabase.Builder<BaseDeBolsillo>.armar(): BaseDeBolsillo =
    setDriver(BundledSQLiteDriver())
        .addMigrations(*MIGRACIONES.toTypedArray())
        .build()

/**
 * Un movimiento tal como queda en SQLite. El instante va en dos columnas (segundos desde la época
 * y nanosegundos del segundo) para que la lectura devuelva exactamente el mismo instante. El tipo
 * y la categoría van como slugs estables, nunca como el nombre de un enum de Kotlin.
 */
@Entity(tableName = "movimiento", indices = [Index(value = ["instante_segundos"])])
internal data class MovimientoEntidad(
    @PrimaryKey val id: String,
    val tipo: String,
    @ColumnInfo(name = "monto_pesos") val montoPesos: Long,
    val categoria: String,
    @ColumnInfo(name = "instante_segundos") val instanteSegundos: Long,
    @ColumnInfo(name = "instante_nanos") val instanteNanos: Int,
)

/*
 * Todo es `suspend` porque Room lo exige fuera de Android. El puerto del dominio es síncrono, así
 * que el puente (runBlocking) vive en el repositorio de esta capa.
 */
@Dao
internal interface MovimientoDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(movimiento: MovimientoEntidad)

    @Query("DELETE FROM movimiento WHERE id = :id")
    suspend fun borrar(id: String)

    /**
     * Reemplaza la fila con la misma clave primaria (HU-010) y devuelve cuántas cambió: 0 si no existe.
     * Es un `UPDATE ... WHERE id = ?`: nunca inserta, y el esquema no cambia (sigue en la versión 2).
     */
    @Update
    suspend fun actualizar(movimiento: MovimientoEntidad): Int

    @Query("SELECT * FROM movimiento WHERE id = :id")
    suspend fun deId(id: String): MovimientoEntidad?

    @Query(
        """
        SELECT * FROM movimiento
        WHERE (instante_segundos > :desdeSegundos OR (instante_segundos = :desdeSegundos AND instante_nanos >= :desdeNanos))
          AND (instante_segundos < :hastaSegundos OR (instante_segundos = :hastaSegundos AND instante_nanos < :hastaNanos))
        ORDER BY instante_segundos DESC, instante_nanos DESC, id DESC
        """,
    )
    suspend fun entre(desdeSegundos: Long, desdeNanos: Int, hastaSegundos: Long, hastaNanos: Int): List<MovimientoEntidad>

    @Query("SELECT * FROM movimiento ORDER BY instante_segundos DESC, instante_nanos DESC, id DESC")
    suspend fun todos(): List<MovimientoEntidad>

    @Query("SELECT * FROM movimiento ORDER BY instante_segundos DESC, instante_nanos DESC, id DESC LIMIT 1")
    suspend fun masReciente(): MovimientoEntidad?
}

/**
 * El tope de una categoría tal como queda en SQLite (HU-006): una fila por categoría, con su slug
 * estable, el monto en pesos y la constancia de aviso (año y mes de Bogotá y el identificador del
 * gasto que avisó), vacía mientras no se haya avisado. Al quitar el tope se borra la fila con todo.
 */
@Entity(tableName = "tope")
internal data class TopeEntidad(
    @PrimaryKey val categoria: String,
    @ColumnInfo(name = "monto_pesos") val montoPesos: Long,
    @ColumnInfo(name = "aviso_anio") val avisoAnio: Int?,
    @ColumnInfo(name = "aviso_mes") val avisoMes: Int?,
    @ColumnInfo(name = "aviso_movimiento") val avisoMovimiento: String?,
)

@Dao
internal interface TopeDao {
    /** Crea la fila de la categoría o la reemplaza entera (monto y constancia). */
    @Upsert
    suspend fun guardar(tope: TopeEntidad)

    @Query("DELETE FROM tope WHERE categoria = :categoria")
    suspend fun quitar(categoria: String)

    @Query("SELECT * FROM tope")
    suspend fun todos(): List<TopeEntidad>

    @Query("SELECT * FROM tope WHERE categoria = :categoria")
    suspend fun de(categoria: String): TopeEntidad?
}

/**
 * El perfil tal como queda en SQLite (HU-011): una sola fila, siempre con [PerfilEntidad.UNICO] como
 * clave, así que guardar otro reemplaza el anterior. Solo el nombre: sin contraseña ni nada que sirva
 * para entrar a otro lado (D-62).
 */
@Entity(tableName = "perfil")
internal data class PerfilEntidad(
    @PrimaryKey val id: Int = UNICO,
    val nombre: String,
) {
    companion object {
        const val UNICO = 1
    }
}

@Dao
internal interface PerfilDao {
    /** Crea la única fila o la reemplaza. */
    @Upsert
    suspend fun guardar(perfil: PerfilEntidad)

    @Query("SELECT * FROM perfil WHERE id = 1")
    suspend fun leer(): PerfilEntidad?
}
