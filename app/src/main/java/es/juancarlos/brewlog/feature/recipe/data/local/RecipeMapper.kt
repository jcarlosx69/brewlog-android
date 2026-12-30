package es.juancarlos.brewlog.feature.recipe.data.local

import es.juancarlos.brewlog.feature.recipe.data.local.entity.RecipeEntity
import es.juancarlos.brewlog.feature.recipe.domain.model.Recipe
import es.juancarlos.brewlog.feature.recipe.domain.model.deserializeCustomTimerSteps
import es.juancarlos.brewlog.feature.recipe.domain.model.serializeCustomTimerSteps

/** Convierte una entidad Room [RecipeEntity] al modelo de dominio [Recipe]. */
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
    isFavorite = isFavorite,
    grinder = grinder,
    grindClicks = grindClicks,
    basketType = basketType,
    customTimerSteps = deserializeCustomTimerSteps(customTimerSteps)
)

/** Convierte un modelo de dominio [Recipe] a su entidad Room [RecipeEntity]. */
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
    isFavorite = isFavorite,
    grinder = grinder,
    grindClicks = grindClicks,
    basketType = basketType,
    customTimerSteps = serializeCustomTimerSteps(customTimerSteps)
)
