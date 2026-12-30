package es.juancarlos.brewlog.feature.coffee.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import es.juancarlos.brewlog.feature.coffee.data.local.entity.CoffeeEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO para operaciones de base de datos sobre la tabla de cafés.
 * Room genera automáticamente la implementación de esta interfaz.
 * Usamos Flow para que la UI se actualice automáticamente cuando cambian los datos.
 */
@Dao
interface CoffeeDao {

    /**
     * Obtiene todos los cafés activos ordenados por nombre.
     * Flow emite una nueva lista cada vez que la tabla cambia.
     */
    @Query("SELECT * FROM coffees WHERE isActive = 1 ORDER BY name ASC")
    fun getAllActiveCoffees(): Flow<List<CoffeeEntity>>

    @Query("SELECT * FROM coffees ORDER BY isActive DESC, name ASC")
    fun getAllCoffees(): Flow<List<CoffeeEntity>>

    /**
     * Obtiene un café concreto por su ID.
     * Devuelve null si no existe.
     */
    @Query("SELECT * FROM coffees WHERE id = :id")
    fun getCoffeeById(id: Long): Flow<CoffeeEntity?>

    /**
     * Inserta un café nuevo. Si ya existe uno con el mismo ID lo reemplaza.
     * Devuelve el ID generado por la base de datos.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCoffee(coffee: CoffeeEntity): Long

    /**
     * Actualiza los datos de un café existente.
     */
    @Update
    suspend fun updateCoffee(coffee: CoffeeEntity)

    /**
     * Borrado lógico: marca el café como inactivo en lugar de eliminarlo.
     * Así conservamos el historial de extracciones vinculadas.
     */
    @Query("UPDATE coffees SET isActive = 0 WHERE id = :id")
    suspend fun deactivateCoffee(id: Long)

    @Query("UPDATE coffees SET isActive = 1 WHERE id = :id")
    suspend fun reactivateCoffee(id: Long)

    @Query("UPDATE coffees SET remainingWeightGrams = MAX(0.0, remainingWeightGrams - :grams) WHERE id = :id")
    suspend fun consumeCoffeeGrams(id: Long, grams: Double)

    @Query("UPDATE coffees SET remainingWeightGrams = remainingWeightGrams + :grams, initialWeightGrams = MAX(initialWeightGrams, remainingWeightGrams + :grams) WHERE id = :id")
    suspend fun refillCoffeeBag(id: Long, grams: Double)

    /**
     * Borrado físico. Solo se usa en tests o si el usuario lo confirma explícitamente.
     */
    @Delete
    suspend fun deleteCoffee(coffee: CoffeeEntity)

    /** Elimina todos los cafés (usado al restaurar copia de seguridad en modo Reemplazar). */
    @Query("DELETE FROM coffees")
    suspend fun deleteAll()
}