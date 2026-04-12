package es.juancarlos.brewlog.feature.coffee.data.repository

import es.juancarlos.brewlog.feature.coffee.data.local.dao.CoffeeDao
import es.juancarlos.brewlog.feature.coffee.data.local.toDomain
import es.juancarlos.brewlog.feature.coffee.data.local.toEntity
import es.juancarlos.brewlog.feature.coffee.domain.model.Coffee
import es.juancarlos.brewlog.feature.coffee.domain.repository.CoffeeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Implementación del repositorio de cafés.
 *
 * @Inject constructor permite a Hilt crear esta clase automáticamente
 * e inyectar el CoffeeDao que necesita.
 *
 * Esta clase es la única que conoce tanto el DAO (capa de datos)
 * como el mapper — actúa de puente entre Room y el dominio.
 */
class CoffeeRepositoryImpl @Inject constructor(
    private val coffeeDao: CoffeeDao
) : CoffeeRepository {

    /**
     * Mapea cada lista de entidades que emite el Flow a modelos de dominio.
     * Cada vez que cambia la BD, la UI recibe automáticamente la lista actualizada.
     */
    override fun getAllActiveCoffees(): Flow<List<Coffee>> =
        coffeeDao.getAllActiveCoffees().map { entities ->
            entities.map { it.toDomain() }
        }

    override fun getCoffeeById(id: Long): Flow<Coffee?> =
        coffeeDao.getCoffeeById(id).map { it?.toDomain() }

    /**
     * Si el café tiene id=0 es nuevo (INSERT), si tiene id>0 es una actualización (UPDATE).
     */
    override suspend fun saveCoffee(coffee: Coffee): Long {
        return if (coffee.id == 0L) {
            coffeeDao.insertCoffee(coffee.toEntity())
        } else {
            coffeeDao.updateCoffee(coffee.toEntity())
            coffee.id
        }
    }

    override suspend fun deactivateCoffee(id: Long) =
        coffeeDao.deactivateCoffee(id)

    override suspend fun deleteCoffee(coffee: Coffee) =
        coffeeDao.deleteCoffee(coffee.toEntity())
}