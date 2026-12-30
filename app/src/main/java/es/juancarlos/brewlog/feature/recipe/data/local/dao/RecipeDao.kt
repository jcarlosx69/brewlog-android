package es.juancarlos.brewlog.feature.recipe.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import es.juancarlos.brewlog.feature.recipe.data.local.entity.RecipeEntity
import es.juancarlos.brewlog.feature.recipe.domain.model.BrewMethod
import kotlinx.coroutines.flow.Flow

/**
 * DAO para operaciones de base de datos sobre la tabla de recetas.
 */
@Dao
interface RecipeDao {

    @Query("SELECT * FROM recipes ORDER BY isFavorite DESC, id DESC")
    fun getAllRecipes(): Flow<List<RecipeEntity>>

    /**
     * Obtiene todas las recetas de un café concreto.
     * Las favoritas aparecen primero, luego ordenadas por ID descendente (más recientes primero).
     */
    @Query("""
        SELECT * FROM recipes 
        WHERE coffeeId = :coffeeId 
        ORDER BY isFavorite DESC, id DESC
    """)
    fun getRecipesByCoffee(coffeeId: Long): Flow<List<RecipeEntity>>

    /**
     * Obtiene todas las recetas marcadas como favoritas.
     */
    @Query("SELECT * FROM recipes WHERE isFavorite = 1 ORDER BY id DESC")
    fun getFavoriteRecipes(): Flow<List<RecipeEntity>>

    /**
     * Filtra recetas por método de preparación.
     */
    @Query("SELECT * FROM recipes WHERE method = :method ORDER BY id DESC")
    fun getRecipesByMethod(method: BrewMethod): Flow<List<RecipeEntity>>

    /**
     * Obtiene una receta concreta por su ID.
     */
    @Query("SELECT * FROM recipes WHERE id = :id")
    fun getRecipeById(id: Long): Flow<RecipeEntity?>

    /**
     * Inserta una receta nueva.
     * Devuelve el ID generado.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipe(recipe: RecipeEntity): Long

    /**
     * Actualiza una receta existente.
     */
    @Update
    suspend fun updateRecipe(recipe: RecipeEntity)

    /**
     * Elimina una receta. Las sesiones de brew vinculadas
     * se eliminan automáticamente por el CASCADE definido en la entidad.
     */
    @Delete
    suspend fun deleteRecipe(recipe: RecipeEntity)

    /**
     * Alterna el estado de favorito de una receta.
     */
    @Query("UPDATE recipes SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: Long, isFavorite: Boolean)

    /** Elimina todas las recetas (usado al restaurar copia de seguridad en modo Reemplazar). */
    @Query("DELETE FROM recipes")
    suspend fun deleteAll()
}