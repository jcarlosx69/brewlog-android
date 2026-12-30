package es.juancarlos.brewlog.feature.gamification.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import es.juancarlos.brewlog.feature.brew.domain.repository.BrewSessionRepository
import es.juancarlos.brewlog.feature.coffee.domain.model.Coffee
import es.juancarlos.brewlog.feature.coffee.domain.repository.CoffeeRepository
import es.juancarlos.brewlog.feature.gamification.domain.BaristaProfile
import es.juancarlos.brewlog.feature.gamification.domain.BaristaProfileCalculator
import es.juancarlos.brewlog.feature.recipe.domain.model.Recipe
import es.juancarlos.brewlog.feature.recipe.domain.repository.RecipeRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RouletteOption(
    val recipe: Recipe,
    val coffee: Coffee
)

data class RouletteState(
    val isSpinning: Boolean = false,
    val displayed: RouletteOption? = null,
    val winner: RouletteOption? = null,
    val challenge: String? = null
)

data class BaristaHubUiState(
    val profile: BaristaProfile = BaristaProfileCalculator.calculate(emptyList(), emptyList(), emptyList()),
    val candidates: List<RouletteOption> = emptyList(),
    val roulette: RouletteState = RouletteState(),
    val isLoading: Boolean = true
)

@HiltViewModel
class BaristaHubViewModel @Inject constructor(
    coffeeRepository: CoffeeRepository,
    recipeRepository: RecipeRepository,
    brewSessionRepository: BrewSessionRepository
) : ViewModel() {

    private val rouletteState = MutableStateFlow(RouletteState())
    private var spinJob: Job? = null

    val uiState: StateFlow<BaristaHubUiState> = combine(
        coffeeRepository.getAllCoffees(),
        recipeRepository.getAllRecipes(),
        brewSessionRepository.getAllSessions(),
        rouletteState
    ) { coffees, recipes, sessions, rState ->
        val coffeeMap = coffees.associateBy { it.id }
        val candidates = recipes.mapNotNull { recipe ->
            val coffee = coffeeMap[recipe.coffeeId]?.takeIf { it.isActive }
            coffee?.let { RouletteOption(recipe, it) }
        }
        val profile = BaristaProfileCalculator.calculate(coffees, recipes, sessions)

        BaristaHubUiState(
            profile = profile,
            candidates = candidates,
            roulette = rState,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BaristaHubUiState()
    )

    fun spinRoulette() {
        val candidates = uiState.value.candidates
        if (candidates.isEmpty() || rouletteState.value.isSpinning) return

        spinJob?.cancel()
        spinJob = viewModelScope.launch {
            rouletteState.update {
                it.copy(isSpinning = true, winner = null, challenge = null)
            }
            val totalSteps = 16
            var currentIndex = (candidates.indices).random()
            for (step in 0 until totalSteps) {
                currentIndex = (currentIndex + 1) % candidates.size
                rouletteState.update { it.copy(displayed = candidates[currentIndex]) }
                val stepDelay = 50L + (step * step * 1L)
                delay(stepDelay)
            }
            val winner = candidates.random()
            val challenge = BaristaProfileCalculator.dailyChallenges.random()
            rouletteState.update {
                RouletteState(
                    isSpinning = false,
                    displayed = winner,
                    winner = winner,
                    challenge = challenge
                )
            }
        }
    }
}
