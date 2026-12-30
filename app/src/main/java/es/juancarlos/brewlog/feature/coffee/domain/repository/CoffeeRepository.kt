package es.juancarlos.brewlog.feature.coffee.domain.repository

import es.juancarlos.brewlog.feature.coffee.domain.model.Coffee
import kotlinx.coroutines.flow.Flow

interface CoffeeRepository {
    fun getAllActiveCoffees(): Flow<List<Coffee>>
    fun getAllCoffees(): Flow<List<Coffee>>
    fun getCoffeeById(id: Long): Flow<Coffee?>
    suspend fun saveCoffee(coffee: Coffee): Long
    suspend fun deactivateCoffee(id: Long)
    suspend fun reactivateCoffee(id: Long)
    suspend fun consumeCoffeeGrams(id: Long, grams: Double)
    suspend fun refillCoffeeBag(id: Long, grams: Double)
    suspend fun deleteCoffee(coffee: Coffee)
}
