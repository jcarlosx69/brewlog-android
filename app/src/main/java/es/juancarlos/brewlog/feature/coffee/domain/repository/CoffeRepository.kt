package es.juancarlos.brewlog.feature.coffee.domain.repository

import es.juancarlos.brewlog.feature.coffee.domain.model.Coffee
import kotlinx.coroutines.flow.Flow

/**
 * Contrato que define las operaciones disponibles sobre cafés.
 *
 * La capa de dominio solo conoce esta interfaz, nunca la implementación.
 * Esto nos permite cambiar la fuente de datos (Room, API, mock para tests)
 * sin tocar los casos de uso ni la UI.
 */
interface CoffeeRepository {

    /** Obtiene todos los cafés activos como stream reactivo */
    fun getAllActiveCoffees(): Flow<List<Coffee>>

    /** Obtiene un café concreto por su ID */
    fun getCoffeeById(id: Long): Flow<Coffee?>

    /** Guarda un café nuevo o actualiza uno existente. Devuelve el ID */
    suspend fun saveCoffee(coffee: Coffee): Long

    /** Borrado lógico: mantiene el historial de extracciones */
    suspend fun deactivateCoffee(id: Long)

    /** Borrado físico permanente */
    suspend fun deleteCoffee(coffee: Coffee)
}