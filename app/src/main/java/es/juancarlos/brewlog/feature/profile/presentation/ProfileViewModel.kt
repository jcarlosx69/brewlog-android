package es.juancarlos.brewlog.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import es.juancarlos.brewlog.core.data.UserPreferences
import es.juancarlos.brewlog.core.data.UserPreferencesRepository
import es.juancarlos.brewlog.feature.brew.domain.repository.BrewSessionRepository
import es.juancarlos.brewlog.feature.coffee.domain.model.Coffee
import es.juancarlos.brewlog.feature.coffee.domain.repository.CoffeeRepository
import es.juancarlos.brewlog.feature.gamification.domain.BaristaProfile
import es.juancarlos.brewlog.feature.gamification.domain.BaristaProfileCalculator
import es.juancarlos.brewlog.feature.recipe.domain.model.BrewMethod
import es.juancarlos.brewlog.feature.recipe.domain.model.Recipe
import es.juancarlos.brewlog.feature.recipe.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class ProfileRecipeOption(
    val recipe: Recipe,
    val coffeeName: String
)

data class ProfileUiState(
    val prefs: UserPreferences = UserPreferences(),
    val baristaProfile: BaristaProfile = BaristaProfileCalculator.calculate(emptyList(), emptyList(), emptyList()),
    val recipeOptions: List<ProfileRecipeOption> = emptyList(),
    val totalActiveStockGrams: Double = 0.0,
    val activeCoffeesStock: List<Coffee> = emptyList(),
    val activeBagsCount: Int = 0,
    val estimatedDaysRemaining: Int = 0,
    val estimatedRunOutDate: LocalDate? = null,
    val isLowStock: Boolean = false
) {
    val selectedFavoriteRecipe: ProfileRecipeOption?
        get() = recipeOptions.firstOrNull { it.recipe.id == prefs.favoriteRecipeId }
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val preferencesRepository: UserPreferencesRepository,
    coffeeRepository: CoffeeRepository,
    recipeRepository: RecipeRepository,
    brewSessionRepository: BrewSessionRepository
) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = combine(
        preferencesRepository.preferences,
        coffeeRepository.getAllCoffees(),
        recipeRepository.getAllRecipes(),
        brewSessionRepository.getAllSessions()
    ) { prefs, coffees, recipes, sessions ->
        val coffeeMap = coffees.associateBy { it.id }
        val activeCoffees = coffees.filter { it.isActive }
        val totalStock = activeCoffees.sumOf { it.remainingWeightGrams.coerceAtLeast(0.0) }
        val dailyGrams = prefs.dailyGramsEstimate
        val daysLeft = if (dailyGrams > 0.0) (totalStock / dailyGrams).toInt() else 0
        val runOutDate = if (totalStock > 0.0 && dailyGrams > 0.0) {
            LocalDate.now().plusDays(daysLeft.toLong())
        } else null

        val options = recipes.map { recipe ->
            ProfileRecipeOption(
                recipe = recipe,
                coffeeName = coffeeMap[recipe.coffeeId]?.name ?: "Café"
            )
        }

        ProfileUiState(
            prefs = prefs,
            baristaProfile = BaristaProfileCalculator.calculate(coffees, recipes, sessions),
            recipeOptions = options,
            totalActiveStockGrams = totalStock,
            activeCoffeesStock = activeCoffees.sortedBy { it.remainingWeightGrams },
            activeBagsCount = activeCoffees.size,
            estimatedDaysRemaining = daysLeft,
            estimatedRunOutDate = runOutDate,
            isLowStock = activeCoffees.isNotEmpty() && daysLeft <= prefs.lowStockAlertDays
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileUiState()
    )

    fun setUserName(name: String) = viewModelScope.launch { preferencesRepository.setUserName(name) }
    fun setDailyCups(cups: Int) = viewModelScope.launch { preferencesRepository.setDailyCups(cups) }
    fun setAverageDoseGrams(grams: Double) = viewModelScope.launch { preferencesRepository.setAverageDoseGrams(grams) }
    fun setFavoriteMethod(method: BrewMethod) = viewModelScope.launch { preferencesRepository.setFavoriteMethod(method) }
    fun setFavoriteRecipeId(id: Long?) = viewModelScope.launch { preferencesRepository.setFavoriteRecipeId(id) }
    fun setLowStockAlertDays(days: Int) = viewModelScope.launch { preferencesRepository.setLowStockAlertDays(days) }
}
