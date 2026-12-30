package es.juancarlos.brewlog.feature.recipe.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import es.juancarlos.brewlog.core.data.UserPreferencesRepository
import es.juancarlos.brewlog.feature.brew.domain.repository.BrewSessionRepository
import es.juancarlos.brewlog.feature.coffee.domain.model.Coffee
import es.juancarlos.brewlog.feature.coffee.domain.repository.CoffeeRepository
import es.juancarlos.brewlog.feature.recipe.domain.model.BrewMethod
import es.juancarlos.brewlog.feature.recipe.domain.model.Recipe
import es.juancarlos.brewlog.feature.recipe.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RecipeListItem(
    val recipe: Recipe,
    val coffee: Coffee?,
    val sessionCount: Int,
    val averageRating: Double?
)

data class RecipeListUiState(
    val items: List<RecipeListItem> = emptyList(),
    val hasAnyCoffee: Boolean = false,
    val availableGrinders: List<String> = emptyList(),
    val selectedGrinder: String? = null,
    val searchQuery: String = "",
    val selectedMethod: BrewMethod? = null,
    val onlyFavorites: Boolean = false,
    val isLoading: Boolean = true
)

@HiltViewModel
class RecipeListViewModel @Inject constructor(
    private val recipeRepository: RecipeRepository,
    coffeeRepository: CoffeeRepository,
    brewSessionRepository: BrewSessionRepository,
    preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedMethod = MutableStateFlow<BrewMethod?>(null)
    private val selectedGrinder = MutableStateFlow<String?>(null)
    private val onlyFavorites = MutableStateFlow(false)

    val uiState: StateFlow<RecipeListUiState> = combine(
        recipeRepository.getAllRecipes(),
        coffeeRepository.getAllCoffees(),
        brewSessionRepository.getAllSessions(),
        preferencesRepository.preferences,
        combine(searchQuery, selectedMethod, selectedGrinder, onlyFavorites) { q, m, g, fav ->
            listOf(q, m, g, fav)
        }
    ) { recipes, coffees, sessions, prefs, filters ->
        val query = filters[0] as String
        val method = filters[1] as BrewMethod?
        val grinderFilter = filters[2] as String?
        val favOnly = filters[3] as Boolean

        val coffeeMap = coffees.associateBy { it.id }
        val sessionsByRecipe = sessions.groupBy { it.recipeId }
        val normalizedQuery = query.trim().lowercase()

        val allGrinders = (prefs.grinders + recipes.mapNotNull { it.grinder })
            .distinct()

        val filtered = recipes
            .filter { !favOnly || it.isFavorite }
            .filter { method == null || it.method == method }
            .filter { grinderFilter == null || it.grinder.equals(grinderFilter, ignoreCase = true) }
            .map { recipe ->
                val recipeSessions = sessionsByRecipe[recipe.id].orEmpty()
                val avg = recipeSessions.takeIf { it.isNotEmpty() }?.map { it.rating }?.average()
                RecipeListItem(
                    recipe = recipe,
                    coffee = coffeeMap[recipe.coffeeId],
                    sessionCount = recipeSessions.size,
                    averageRating = avg
                )
            }
            .filter { item ->
                if (normalizedQuery.isEmpty()) {
                    true
                } else {
                    item.coffee?.name?.lowercase()?.contains(normalizedQuery) == true ||
                        item.coffee?.roaster?.lowercase()?.contains(normalizedQuery) == true ||
                        item.recipe.method.displayName.lowercase().contains(normalizedQuery) ||
                        item.recipe.grindSize.lowercase().contains(normalizedQuery) ||
                        (item.recipe.grinder?.lowercase()?.contains(normalizedQuery) == true) ||
                        (item.recipe.notes?.lowercase()?.contains(normalizedQuery) == true)
                }
            }

        RecipeListUiState(
            items = filtered,
            hasAnyCoffee = coffees.any { it.isActive },
            availableGrinders = allGrinders,
            selectedGrinder = grinderFilter,
            searchQuery = query,
            selectedMethod = method,
            onlyFavorites = favOnly,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RecipeListUiState()
    )

    fun onSearchQueryChange(value: String) {
        searchQuery.value = value
    }

    fun onMethodSelected(method: BrewMethod?) {
        selectedMethod.value = if (selectedMethod.value == method) null else method
    }

    fun onGrinderSelected(grinder: String?) {
        selectedGrinder.value = if (selectedGrinder.value == grinder) null else grinder
    }

    fun onToggleFavorites() {
        onlyFavorites.value = !onlyFavorites.value
    }

    fun toggleFavorite(recipe: Recipe) {
        viewModelScope.launch {
            recipeRepository.setFavorite(recipe.id, !recipe.isFavorite)
        }
    }
}
