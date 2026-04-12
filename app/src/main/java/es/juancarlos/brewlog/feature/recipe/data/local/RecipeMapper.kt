package es.juancarlos.brewlog.feature.recipe.data.local

import es.juancarlos.brewlog.feature.recipe.data.local.entity.RecipeEntity
import es.juancarlos.brewlog.feature.recipe.domain.model.Recipe

/**
 * Convierte una entidad de Room al modelo de dominio.
 * El ratio no se mapea desde la BD — se calcula en el modelo de dominio
 * a partir de dosageIn y dosageOut para garantizar consistencia.
 */
fun RecipeEntity.toDomain(): Recipe = Recipe(
    id = id,
    coffeeId = coffeeId,
    method = method,
    dosageIn = dosageIn,
    dosageOut = dosageOut,
    waterTemp = waterTemp,
    grindSize = grindSize,
    targetTime = targetTime,
    bloomTime = bloomTime,
    notes = notes,
    isFavorite = isFavorite
)

/**
 * Convierte un modelo de dominio a entidad de Room.
 * Calculamos el ratio aquí para persistirlo y poder consultarlo
 * directamente desde SQL sin lógica en las queries.
 */
fun Recipe.toEntity(): RecipeEntity = RecipeEntity(
    id = id,
    coffeeId = coffeeId,
    method = method,
    dosageIn = dosageIn,
    dosageOut = dosageOut,
    ratio = ratio,
    waterTemp = waterTemp,
    grindSize = grindSize,
    targetTime = targetTime,
    bloomTime = bloomTime,
    notes = notes,
    isFavorite = isFavorite
)