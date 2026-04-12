package es.juancarlos.brewlog.feature.brew.data.repository

import es.juancarlos.brewlog.feature.brew.data.local.dao.BrewSessionDao
import es.juancarlos.brewlog.feature.brew.data.local.toDomain
import es.juancarlos.brewlog.feature.brew.data.local.toEntity
import es.juancarlos.brewlog.feature.brew.domain.model.BrewSession
import es.juancarlos.brewlog.feature.brew.domain.repository.BrewSessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Implementación del repositorio de sesiones de brew.
 */
class BrewSessionRepositoryImpl @Inject constructor(
    private val brewSessionDao: BrewSessionDao
) : BrewSessionRepository {

    override fun getSessionsByRecipe(recipeId: Long): Flow<List<BrewSession>> =
        brewSessionDao.getSessionsByRecipe(recipeId).map { entities ->
            entities.map { it.toDomain() }
        }

    override fun getAllSessions(): Flow<List<BrewSession>> =
        brewSessionDao.getAllSessions().map { entities ->
            entities.map { it.toDomain() }
        }

    override fun getRecentSessions(limit: Int): Flow<List<BrewSession>> =
        brewSessionDao.getRecentSessions(limit).map { entities ->
            entities.map { it.toDomain() }
        }

    override fun getSessionById(id: Long): Flow<BrewSession?> =
        brewSessionDao.getSessionById(id).map { it?.toDomain() }

    override fun getTotalSessionCount(): Flow<Int> =
        brewSessionDao.getTotalSessionCount()

    override fun getAverageRating(): Flow<Double?> =
        brewSessionDao.getAverageRating()

    override suspend fun saveSession(session: BrewSession): Long {
        return if (session.id == 0L) {
            brewSessionDao.insertSession(session.toEntity())
        } else {
            brewSessionDao.updateSession(session.toEntity())
            session.id
        }
    }

    override suspend fun updateSession(session: BrewSession) =
        brewSessionDao.updateSession(session.toEntity())

    override suspend fun deleteSession(id: Long) =
        brewSessionDao.deleteSession(id)
}