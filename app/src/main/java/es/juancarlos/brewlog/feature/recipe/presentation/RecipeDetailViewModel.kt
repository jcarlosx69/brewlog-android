package es.juancarlos.brewlog.feature.recipe.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import es.juancarlos.brewlog.core.data.UserPreferencesRepository
import es.juancarlos.brewlog.feature.brew.domain.model.BrewSession
import es.juancarlos.brewlog.feature.brew.domain.repository.BrewSessionRepository
import es.juancarlos.brewlog.feature.coffee.domain.model.Coffee
import es.juancarlos.brewlog.feature.coffee.domain.repository.CoffeeRepository
import es.juancarlos.brewlog.feature.recipe.domain.model.Recipe
import es.juancarlos.brewlog.feature.recipe.domain.repository.RecipeRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RecipeDetailUiState(
    val recipe: Recipe? = null,
    val coffee: Coffee? = null,
    val sessions: List<BrewSession> = emptyList(),
    val scaledDosageIn: Double? = null,
    val availableGrinders: List<String> = emptyList(),
    val isLoading: Boolean = true
) {
    val activeDosageIn: Double
        get() = scaledDosageIn ?: recipe?.dosageIn ?: 0.0

    val activeDosageOut: Double
        get() {
            val r = recipe ?: return 0.0
            return if (scaledDosageIn != null && r.dosageIn > 0) {
                scaledDosageIn * r.ratio
            } else {
                r.dosageOut
            }
        }

    val isScaled: Boolean
        get() = scaledDosageIn != null && recipe != null && scaledDosageIn != recipe.dosageIn

    val averageRating: Double?
        get() = sessions.takeIf { it.isNotEmpty() }?.map { it.rating }?.average()
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class RecipeDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val recipeRepository: RecipeRepository,
    coffeeRepository: CoffeeRepository,
    brewSessionRepository: BrewSessionRepository,
    preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val recipeId: Long = checkNotNull(savedStateHandle.get<Long>("recipeId"))
    private val scaledDosageIn = MutableStateFlow<Double?>(null)

    private val recipeFlow = recipeRepository.getRecipeById(recipeId)
    private val coffeeFlow = recipeFlow.flatMapLatest { recipe ->
        if (recipe != null) coffeeRepository.getCoffeeById(recipe.coffeeId) else flowOf(null)
    }

    val uiState: StateFlow<RecipeDetailUiState> = combine(
        recipeFlow,
        coffeeFlow,
        brewSessionRepository.getSessionsByRecipe(recipeId),
        scaledDosageIn,
        preferencesRepository.preferences
    ) { recipe, coffee, sessions, scaled, prefs ->
        RecipeDetailUiState(
            recipe = recipe,
            coffee = coffee,
            sessions = sessions,
            scaledDosageIn = scaled,
            availableGrinders = prefs.grinders,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RecipeDetailUiState()
    )

    fun adjustScaledDose(delta: Double) {
        val current = uiState.value.activeDosageIn
        val next = (current + delta).coerceIn(5.0, 120.0)
        val rounded = kotlin.math.round(next * 10.0) / 10.0
        scaledDosageIn.value = rounded
    }

    fun resetScale() {
        scaledDosageIn.value = null
    }

    fun toggleFavorite() {
        val recipe = uiState.value.recipe ?: return
        viewModelScope.launch {
            recipeRepository.setFavorite(recipe.id, !recipe.isFavorite)
        }
    }

    fun cloneRecipeForGrinder(targetGrinder: String, onCloned: (Long) -> Unit) {
        val recipe = uiState.value.recipe ?: return
        viewModelScope.launch {
            val baseNote = recipe.notes?.takeIf { it.isNotBlank() }
            val cloneHint = "Clonada para $targetGrinder · ${recipe.method.suggestedGrindFor(targetGrinder)}"
            val mergedNotes = listOfNotNull(baseNote, cloneHint).joinToString("\n")
            val newId = recipeRepository.saveRecipe(
                recipe.copy(
                    id = 0L,
                    grinder = targetGrinder,
                    grindClicks = null,
                    isFavorite = false,
                    notes = mergedNotes
                )
            )
            onCloned(newId)
        }
    }

    fun deleteRecipe(onDeleted: () -> Unit) {
        val recipe = uiState.value.recipe ?: return
        viewModelScope.launch {
            recipeRepository.deleteRecipe(recipe)
            onDeleted()
        }
    }
}
