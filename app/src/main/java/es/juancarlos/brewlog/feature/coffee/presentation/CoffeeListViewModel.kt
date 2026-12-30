package es.juancarlos.brewlog.feature.coffee.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import es.juancarlos.brewlog.feature.coffee.domain.model.Coffee
import es.juancarlos.brewlog.feature.coffee.domain.model.ProcessType
import es.juancarlos.brewlog.feature.coffee.domain.repository.CoffeeRepository
import es.juancarlos.brewlog.feature.recipe.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class CoffeeListItem(
    val coffee: Coffee,
    val recipeCount: Int
)

data class CoffeeListUiState(
    val items: List<CoffeeListItem> = emptyList(),
    val searchQuery: String = "",
    val selectedProcess: ProcessType? = null,
    val showArchived: Boolean = false,
    val isLoading: Boolean = true
)

@HiltViewModel
class CoffeeListViewModel @Inject constructor(
    coffeeRepository: CoffeeRepository,
    recipeRepository: RecipeRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedProcess = MutableStateFlow<ProcessType?>(null)
    private val showArchived = MutableStateFlow(false)

    val uiState: StateFlow<CoffeeListUiState> = combine(
        coffeeRepository.getAllCoffees(),
        recipeRepository.getAllRecipes(),
        searchQuery,
        selectedProcess,
        showArchived
    ) { coffees, recipes, query, process, includeArchived ->
        val recipeCounts = recipes.groupingBy { it.coffeeId }.eachCount()
        val normalizedQuery = query.trim().lowercase()

        val filtered = coffees
            .filter { includeArchived || it.isActive }
            .filter { process == null || it.process == process }
            .filter { coffee ->
                if (normalizedQuery.isEmpty()) {
                    true
                } else {
                    coffee.name.lowercase().contains(normalizedQuery) ||
                        coffee.roaster.lowercase().contains(normalizedQuery) ||
                        coffee.country.lowercase().contains(normalizedQuery) ||
                        coffee.origin.lowercase().contains(normalizedQuery) ||
                        (coffee.tasterNotes?.lowercase()?.contains(normalizedQuery) == true)
                }
            }
            .map { CoffeeListItem(it, recipeCounts[it.id] ?: 0) }

        CoffeeListUiState(
            items = filtered,
            searchQuery = query,
            selectedProcess = process,
            showArchived = includeArchived,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CoffeeListUiState()
    )

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onProcessSelected(process: ProcessType?) {
        selectedProcess.value = if (selectedProcess.value == process) null else process
    }

    fun onToggleShowArchived() {
        showArchived.value = !showArchived.value
    }
}
