package es.juancarlos.brewlog.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import es.juancarlos.brewlog.core.data.UserPreferences
import es.juancarlos.brewlog.core.data.UserPreferencesRepository
import es.juancarlos.brewlog.feature.brew.domain.model.BrewSession
import es.juancarlos.brewlog.feature.brew.domain.repository.BrewSessionRepository
import es.juancarlos.brewlog.feature.coffee.domain.model.Coffee
import es.juancarlos.brewlog.feature.coffee.domain.repository.CoffeeRepository
import es.juancarlos.brewlog.feature.gamification.domain.BaristaProfile
import es.juancarlos.brewlog.feature.gamification.domain.BaristaProfileCalculator
import es.juancarlos.brewlog.feature.recipe.domain.model.Recipe
import es.juancarlos.brewlog.feature.recipe.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalTime
import javax.inject.Inject

data class HomeFavoriteRecipe(
    val recipe: Recipe,
    val coffee: Coffee?
)

data class HomeRecentSession(
    val session: BrewSession,
    val recipe: Recipe?,
    val coffee: Coffee?
)

data class HomeUiState(
    val greeting: String = "¿Qué preparamos hoy?",
    val totalActiveCoffees: Int = 0,
    val activeCoffees: List<Coffee> = emptyList(),
    val activeCoffeesStock: List<Coffee> = emptyList(),
    val quickRecipes: List<HomeFavoriteRecipe> = emptyList(),
    val recentSessions: List<HomeRecentSession> = emptyList(),
    val totalSessions: Int = 0,
    val averageRating: Double? = null,
    val baristaProfile: BaristaProfile = BaristaProfileCalculator.calculate(emptyList(), emptyList(), emptyList()),
    val showBaristaCard: Boolean = true,
    val showRecentSessions: Boolean = true,
    val totalStockGrams: Double = 0.0,
    val estimatedDaysLeft: Int = 0,
    val isLowStock: Boolean = false,
    val isLoading: Boolean = true
) {
    val isEmpty: Boolean
        get() = !isLoading && totalActiveCoffees == 0 && quickRecipes.isEmpty() && totalSessions == 0
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    coffeeRepository: CoffeeRepository,
    recipeRepository: RecipeRepository,
    brewSessionRepository: BrewSessionRepository,
    preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        coffeeRepository.getAllCoffees(),
        recipeRepository.getAllRecipes(),
        brewSessionRepository.getAllSessions(),
        preferencesRepository.preferences
    ) { coffees, recipes, sessions, prefs ->
        val coffeeMap = coffees.associateBy { it.id }
        val recipeMap = recipes.associateBy { it.id }
        val activeCoffees = coffees.filter { it.isActive }
        val activeCoffeeIds = activeCoffees.map { it.id }.toSet()

        // Solo sugerir recetas de cafés que estén actualmente en rotación (activos),
        // priorizando el molino por defecto y luego favoritas.
        val defaultGrinderName = prefs.defaultGrinder
        val activeRecipes = recipes.filter { it.coffeeId in activeCoffeeIds }
        val sortedQuick = activeRecipes
            .sortedWith(
                compareByDescending<Recipe> { it.grinder.equals(defaultGrinderName, ignoreCase = true) }
                    .thenByDescending { it.isFavorite }
            )
            .take(prefs.quickRecipesLimit)
            .map { HomeFavoriteRecipe(it, coffeeMap[it.coffeeId]) }

        val recent = sessions
            .take(prefs.recentSessionsLimit)
            .map { session ->
                val recipe = recipeMap[session.recipeId]
                val coffee = recipe?.let { coffeeMap[it.coffeeId] }
                HomeRecentSession(session, recipe, coffee)
            }

        val avgRating = sessions.takeIf { it.isNotEmpty() }?.map { it.rating }?.average()
        val profile = BaristaProfileCalculator.calculate(coffees, recipes, sessions)
        val totalStock = activeCoffees.sumOf { it.remainingWeightGrams.coerceAtLeast(0.0) }
        val daysLeft = if (prefs.dailyGramsEstimate > 0.0) {
            (totalStock / prefs.dailyGramsEstimate).toInt()
        } else 0

        HomeUiState(
            greeting = dailyGreeting(prefs.userName),
            totalActiveCoffees = activeCoffees.size,
            activeCoffees = activeCoffees.take(prefs.activeCoffeesLimit),
            activeCoffeesStock = activeCoffees.sortedBy { it.remainingWeightGrams },
            quickRecipes = sortedQuick,
            recentSessions = recent,
            totalSessions = sessions.size,
            averageRating = avgRating,
            baristaProfile = profile,
            showBaristaCard = prefs.showBaristaCard,
            showRecentSessions = prefs.showRecentSessions,
            totalStockGrams = totalStock,
            estimatedDaysLeft = daysLeft,
            isLowStock = activeCoffees.isNotEmpty() && daysLeft <= prefs.lowStockAlertDays,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    private fun dailyGreeting(userName: String): String {
        val namePart = userName.trim().takeIf { it.isNotBlank() }?.let { ", $it" } ?: ""
        return when (LocalTime.now().hour) {
            in 5..11 -> "Buenos días$namePart ☕"
            in 12..15 -> "¿Un espresso de sobremesa$namePart?"
            in 16..20 -> "Tarde de especialidad$namePart"
            else -> "¿Cold Brew para mañana$namePart?"
        }
    }
}
