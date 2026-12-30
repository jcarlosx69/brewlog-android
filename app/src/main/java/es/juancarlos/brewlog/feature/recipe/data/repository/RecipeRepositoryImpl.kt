package es.juancarlos.brewlog.feature.recipe.data.repository

import es.juancarlos.brewlog.feature.recipe.data.local.dao.RecipeDao
import es.juancarlos.brewlog.feature.recipe.data.local.toDomain
import es.juancarlos.brewlog.feature.recipe.data.local.toEntity
import es.juancarlos.brewlog.feature.recipe.domain.model.BrewMethod
import es.juancarlos.brewlog.feature.recipe.domain.model.Recipe
import es.juancarlos.brewlog.feature.recipe.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Implementación del repositorio de recetas.
 */
class RecipeRepositoryImpl @Inject constructor(
    private val recipeDao: RecipeDao
) : RecipeRepository {

    override fun getAllRecipes(): Flow<List<Recipe>> =
        recipeDao.getAllRecipes().map { entities ->
            entities.map { it.toDomain() }
        }

    override fun getRecipesByCoffee(coffeeId: Long): Flow<List<Recipe>> =
        recipeDao.getRecipesByCoffee(coffeeId).map { entities ->
            entities.map { it.toDomain() }
        }

    override fun getFavoriteRecipes(): Flow<List<Recipe>> =
        recipeDao.getFavoriteRecipes().map { entities ->
            entities.map { it.toDomain() }
        }

    override fun getRecipesByMethod(method: BrewMethod): Flow<List<Recipe>> =
        recipeDao.getRecipesByMethod(method).map { entities ->
            entities.map { it.toDomain() }
        }

    override fun getRecipeById(id: Long): Flow<Recipe?> =
        recipeDao.getRecipeById(id).map { it?.toDomain() }

    override suspend fun saveRecipe(recipe: Recipe): Long {
        return if (recipe.id == 0L) {
            recipeDao.insertRecipe(recipe.toEntity())
        } else {
            recipeDao.updateRecipe(recipe.toEntity())
            recipe.id
        }
    }

    override suspend fun deleteRecipe(recipe: Recipe) =
        recipeDao.deleteRecipe(recipe.toEntity())

    override suspend fun setFavorite(id: Long, isFavorite: Boolean) =
        recipeDao.setFavorite(id, isFavorite)
}