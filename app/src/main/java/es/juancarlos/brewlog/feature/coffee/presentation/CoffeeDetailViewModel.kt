package es.juancarlos.brewlog.feature.coffee.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import es.juancarlos.brewlog.feature.coffee.domain.model.Coffee
import es.juancarlos.brewlog.feature.coffee.domain.repository.CoffeeRepository
import es.juancarlos.brewlog.feature.recipe.domain.model.Recipe
import es.juancarlos.brewlog.feature.recipe.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CoffeeDetailUiState(
    val coffee: Coffee? = null,
    val recipes: List<Recipe> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class CoffeeDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val coffeeRepository: CoffeeRepository,
    private val recipeRepository: RecipeRepository
) : ViewModel() {

    private val coffeeId: Long = checkNotNull(savedStateHandle.get<Long>("coffeeId"))

    val uiState: StateFlow<CoffeeDetailUiState> = combine(
        coffeeRepository.getCoffeeById(coffeeId),
        recipeRepository.getRecipesByCoffee(coffeeId)
    ) { coffee, recipes ->
        CoffeeDetailUiState(
            coffee = coffee,
            recipes = recipes,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CoffeeDetailUiState()
    )

    fun toggleArchive() {
        val current = uiState.value.coffee ?: return
        viewModelScope.launch {
            if (current.isActive) {
                coffeeRepository.deactivateCoffee(current.id)
            } else {
                coffeeRepository.reactivateCoffee(current.id)
            }
        }
    }

    fun deleteCoffee(onDeleted: () -> Unit) {
        val current = uiState.value.coffee ?: return
        viewModelScope.launch {
            coffeeRepository.deleteCoffee(current)
            onDeleted()
        }
    }

    fun toggleRecipeFavorite(recipe: Recipe) {
        viewModelScope.launch {
            recipeRepository.setFavorite(recipe.id, !recipe.isFavorite)
        }
    }

    fun refillBag(grams: Double = 250.0) {
        val current = uiState.value.coffee ?: return
        viewModelScope.launch {
            coffeeRepository.refillCoffeeBag(current.id, grams)
        }
    }
}
