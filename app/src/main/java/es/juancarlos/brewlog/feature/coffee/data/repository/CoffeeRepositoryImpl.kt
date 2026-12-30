package es.juancarlos.brewlog.feature.coffee.data.repository

import es.juancarlos.brewlog.feature.coffee.data.local.dao.CoffeeDao
import es.juancarlos.brewlog.feature.coffee.data.local.toDomain
import es.juancarlos.brewlog.feature.coffee.data.local.toEntity
import es.juancarlos.brewlog.feature.coffee.domain.model.Coffee
import es.juancarlos.brewlog.feature.coffee.domain.repository.CoffeeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CoffeeRepositoryImpl @Inject constructor(
    private val coffeeDao: CoffeeDao
) : CoffeeRepository {

    override fun getAllActiveCoffees(): Flow<List<Coffee>> =
        coffeeDao.getAllActiveCoffees().map { entities -> entities.map { it.toDomain() } }

    override fun getAllCoffees(): Flow<List<Coffee>> =
        coffeeDao.getAllCoffees().map { entities -> entities.map { it.toDomain() } }

    override fun getCoffeeById(id: Long): Flow<Coffee?> =
        coffeeDao.getCoffeeById(id).map { it?.toDomain() }

    override suspend fun saveCoffee(coffee: Coffee): Long {
        return if (coffee.id == 0L) {
            coffeeDao.insertCoffee(coffee.toEntity())
        } else {
            coffeeDao.updateCoffee(coffee.toEntity())
            coffee.id
        }
    }

    override suspend fun deactivateCoffee(id: Long) = coffeeDao.deactivateCoffee(id)

    override suspend fun reactivateCoffee(id: Long) = coffeeDao.reactivateCoffee(id)

    override suspend fun consumeCoffeeGrams(id: Long, grams: Double) =
        coffeeDao.consumeCoffeeGrams(id, grams.coerceAtLeast(0.0))

    override suspend fun refillCoffeeBag(id: Long, grams: Double) =
        coffeeDao.refillCoffeeBag(id, grams.coerceAtLeast(0.0))

    override suspend fun deleteCoffee(coffee: Coffee) = coffeeDao.deleteCoffee(coffee.toEntity())
}
