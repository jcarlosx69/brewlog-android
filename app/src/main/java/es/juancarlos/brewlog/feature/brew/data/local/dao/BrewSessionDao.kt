package es.juancarlos.brewlog.feature.brew.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import es.juancarlos.brewlog.feature.brew.data.local.entity.BrewSessionEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO para operaciones de base de datos sobre la tabla de sesiones de brew.
 */
@Dao
interface BrewSessionDao {

    /**
     * Obtiene todas las sesiones de una receta concreta,
     * ordenadas de más reciente a más antigua.
     */
    @Query("SELECT * FROM brew_sessions WHERE recipeId = :recipeId ORDER BY date DESC")
    fun getSessionsByRecipe(recipeId: Long): Flow<List<BrewSessionEntity>>

    /**
     * Obtiene todas las sesiones de todos los tiempos,
     * ordenadas de más reciente a más antigua.
     * Se usa en la pantalla de historial general.
     */
    @Query("SELECT * FROM brew_sessions ORDER BY date DESC")
    fun getAllSessions(): Flow<List<BrewSessionEntity>>

    /**
     * Obtiene las N sesiones más recientes.
     * Se usa en la pantalla de estadísticas y en el widget de inicio.
     */
    @Query("SELECT * FROM brew_sessions ORDER BY date DESC LIMIT :limit")
    fun getRecentSessions(limit: Int): Flow<List<BrewSessionEntity>>

    /**
     * Obtiene una sesión concreta por su ID.
     */
    @Query("SELECT * FROM brew_sessions WHERE id = :id")
    fun getSessionById(id: Long): Flow<BrewSessionEntity?>

    /**
     * Cuenta el total de sesiones registradas.
     * Se usa en estadísticas.
     */
    @Query("SELECT COUNT(*) FROM brew_sessions")
    fun getTotalSessionCount(): Flow<Int>

    /**
     * Calcula la valoración media de todas las sesiones.
     * Devuelve null si no hay sesiones.
     */
    @Query("SELECT AVG(rating) FROM brew_sessions")
    fun getAverageRating(): Flow<Double?>

    /**
     * Inserta una sesión nueva.
     * Devuelve el ID generado.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: BrewSessionEntity): Long

    /**
     * Actualiza una sesión existente.
     * Se usa si el usuario edita notas o valoración después del brew.
     */
    @Update
    suspend fun updateSession(session: BrewSessionEntity)

    /**
     * Elimina una sesión concreta.
     */
    @Query("DELETE FROM brew_sessions WHERE id = :id")
    suspend fun deleteSession(id: Long)

    /** Elimina todas las sesiones (usado al restaurar copia de seguridad en modo Reemplazar). */
    @Query("DELETE FROM brew_sessions")
    suspend fun deleteAll()
}