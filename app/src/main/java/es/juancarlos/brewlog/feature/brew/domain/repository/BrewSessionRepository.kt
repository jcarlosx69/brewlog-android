package es.juancarlos.brewlog.feature.brew.domain.repository

import es.juancarlos.brewlog.feature.brew.domain.model.BrewSession
import kotlinx.coroutines.flow.Flow

/**
 * Contrato que define las operaciones disponibles sobre sesiones de brew.
 */
interface BrewSessionRepository {

    /** Obtiene todas las sesiones de una receta concreta */
    fun getSessionsByRecipe(recipeId: Long): Flow<List<BrewSession>>

    /** Obtiene todo el historial de extracciones */
    fun getAllSessions(): Flow<List<BrewSession>>

    /** Obtiene las N sesiones más recientes */
    fun getRecentSessions(limit: Int): Flow<List<BrewSession>>

    /** Obtiene una sesión concreta por su ID */
    fun getSessionById(id: Long): Flow<BrewSession?>

    /** Total de sesiones registradas */
    fun getTotalSessionCount(): Flow<Int>

    /** Valoración media de todas las sesiones */
    fun getAverageRating(): Flow<Double?>

    /** Guarda una sesión nueva o actualiza una existente. Devuelve el ID */
    suspend fun saveSession(session: BrewSession): Long

    /** Actualiza una sesión existente */
    suspend fun updateSession(session: BrewSession)

    /** Elimina una sesión concreta */
    suspend fun deleteSession(id: Long)
}