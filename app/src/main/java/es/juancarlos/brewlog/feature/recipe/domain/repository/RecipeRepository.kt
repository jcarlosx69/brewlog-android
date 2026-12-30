package es.juancarlos.brewlog.feature.recipe.domain.repository

import es.juancarlos.brewlog.feature.recipe.domain.model.BrewMethod
import es.juancarlos.brewlog.feature.recipe.domain.model.Recipe
import kotlinx.coroutines.flow.Flow

/**
 * Contrato que define las operaciones disponibles sobre recetas.
 */
interface RecipeRepository {

    /** Obtiene todas las recetas */
    fun getAllRecipes(): Flow<List<Recipe>>

    /** Obtiene todas las recetas de un café concreto */
    fun getRecipesByCoffee(coffeeId: Long): Flow<List<Recipe>>

    /** Obtiene todas las recetas marcadas como favoritas */
    fun getFavoriteRecipes(): Flow<List<Recipe>>

    /** Filtra recetas por método de preparación */
    fun getRecipesByMethod(method: BrewMethod): Flow<List<Recipe>>

    /** Obtiene una receta concreta por su ID */
    fun getRecipeById(id: Long): Flow<Recipe?>

    /** Guarda una receta nueva o actualiza una existente. Devuelve el ID */
    suspend fun saveRecipe(recipe: Recipe): Long

    /** Elimina una receta y sus sesiones vinculadas (CASCADE) */
    suspend fun deleteRecipe(recipe: Recipe)

    /** Alterna el estado de favorito de una receta */
    suspend fun setFavorite(id: Long, isFavorite: Boolean)
}