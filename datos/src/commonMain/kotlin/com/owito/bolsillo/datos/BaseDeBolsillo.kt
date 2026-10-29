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
import androidx.sqlite.driver.bundled.BundledSQLiteDriver

/**
 * La base local de Bolsillo: la única copia de los movimientos (intención I-01). Cada cambio de
 * esquema sube [Database.version], se exporta en `schemas/` y lleva su migración.
 */
@Database(entities = [MovimientoEntidad::class], version = 1, exportSchema = true)
@ConstructedBy(BaseDeBolsilloConstructor::class)
abstract class BaseDeBolsillo : RoomDatabase() {
    internal abstract fun movimientos(): MovimientoDao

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

/** El mismo driver en todas las plataformas: SQLite empaquetado en la librería. */
internal fun RoomDatabase.Builder<BaseDeBolsillo>.armar(): BaseDeBolsillo =
    setDriver(BundledSQLiteDriver()).build()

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
