package es.juancarlos.brewlog.feature.brew.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import es.juancarlos.brewlog.feature.brew.domain.model.BrewSession
import es.juancarlos.brewlog.feature.brew.domain.model.DefectType
import es.juancarlos.brewlog.feature.brew.domain.model.ExtractionStatus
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
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject

enum class HistoryFilter(val label: String) {
    ALL("Todas"),
    OPTIMAL("Óptimas"),
    UNDER("Subextracción"),
    OVER("Sobreextracción"),
    TOP_RATED("5 ★"),
    WITH_DEFECTS("Con defectos")
}

/** Rango temporal para filtrar las extracciones del historial. */
enum class HistoryDateRange(val label: String) {
    ALL("Todo"),
    LAST_7_DAYS("7 días"),
    LAST_30_DAYS("30 días"),
    THIS_YEAR("Este año")
}

data class HistorySessionItem(
    val session: BrewSession,
    val recipe: Recipe?,
    val coffee: Coffee?
)

data class HistoryUiState(
    val items: List<HistorySessionItem> = emptyList(),
    val totalSessions: Int = 0,
    val averageRating: Double? = null,
    val topMethod: BrewMethod? = null,
    val topDefect: DefectType? = null,
    /** Gramos de café consumidos en los últimos 30 días. */
    val gramsLast30Days: Double = 0.0,
    /** Número de tazas registradas en los últimos 30 días. */
    val cupsLast30Days: Int = 0,
    /** Coste medio estimado por taza (€) entre los cafés con precio definido. */
    val averageCostPerCupEur: Double? = null,
    val filter: HistoryFilter = HistoryFilter.ALL,
    val dateRange: HistoryDateRange = HistoryDateRange.ALL,
    val selectedCoffeeId: Long? = null,
    val coffeeOptions: List<Coffee> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val brewSessionRepository: BrewSessionRepository,
    recipeRepository: RecipeRepository,
    coffeeRepository: CoffeeRepository
) : ViewModel() {

    private val selectedFilter = MutableStateFlow(HistoryFilter.ALL)
    private val selectedDateRange = MutableStateFlow(HistoryDateRange.ALL)
    private val selectedCoffeeId = MutableStateFlow<Long?>(null)

    private val filterParams = combine(
        selectedFilter,
        selectedDateRange,
        selectedCoffeeId
    ) { filter, dateRange, coffeeId ->
        Triple(filter, dateRange, coffeeId)
    }

    val uiState: StateFlow<HistoryUiState> = combine(
        brewSessionRepository.getAllSessions(),
        recipeRepository.getAllRecipes(),
        coffeeRepository.getAllCoffees(),
        filterParams
    ) { sessions, recipes, coffees, (filter, dateRange, coffeeIdFilter) ->
        val recipeMap = recipes.associateBy { it.id }
        val coffeeMap = coffees.associateBy { it.id }

        val enriched = sessions.map { session ->
            val recipe = recipeMap[session.recipeId]
            val coffee = recipe?.let { coffeeMap[it.coffeeId] }
            HistorySessionItem(session, recipe, coffee)
        }

        val topMethod = enriched
            .mapNotNull { it.recipe?.method }
            .groupingBy { it }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key

        val topDefect = sessions
            .mapNotNull { it.defect }
            .groupingBy { it }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key

        // Estadísticas de los últimos 30 días y coste medio por taza
        val cutoff30 = LocalDateTime.now().minusDays(30)
        val last30 = enriched.filter { !it.session.date.isBefore(cutoff30) }
        val grams30 = last30.sumOf { it.session.dosageIn }
        val cupCosts = enriched.mapNotNull { item ->
            item.coffee?.costPerCupEur(item.session.dosageIn)
        }
        val avgCost = cupCosts.takeIf { it.isNotEmpty() }?.average()

        // Aplicar filtros encadenados: estado, rango de fechas y café
        val dateThreshold = when (dateRange) {
            HistoryDateRange.ALL -> null
            HistoryDateRange.LAST_7_DAYS -> LocalDateTime.now().minusDays(7)
            HistoryDateRange.LAST_30_DAYS -> cutoff30
            HistoryDateRange.THIS_YEAR -> LocalDate.now().withDayOfYear(1).atStartOfDay()
        }

        val filtered = enriched
            .filter { item ->
                dateThreshold == null || !item.session.date.isBefore(dateThreshold)
            }
            .filter { item ->
                coffeeIdFilter == null || item.coffee?.id == coffeeIdFilter
            }
            .filter { item ->
                when (filter) {
                    HistoryFilter.ALL -> true
                    HistoryFilter.OPTIMAL -> item.session.extractionStatusFor(item.recipe?.method) == ExtractionStatus.OPTIMAL
                    HistoryFilter.UNDER -> item.session.extractionStatusFor(item.recipe?.method) == ExtractionStatus.UNDER_EXTRACTED
                    HistoryFilter.OVER -> item.session.extractionStatusFor(item.recipe?.method) == ExtractionStatus.OVER_EXTRACTED
                    HistoryFilter.TOP_RATED -> item.session.rating == 5
                    HistoryFilter.WITH_DEFECTS -> item.session.hasDefect
                }
            }

        val coffeesWithSessions = enriched
            .mapNotNull { it.coffee }
            .distinctBy { it.id }
            .sortedBy { it.name }

        val avgRating = sessions.takeIf { it.isNotEmpty() }?.map { it.rating }?.average()

        HistoryUiState(
            items = filtered,
            totalSessions = sessions.size,
            averageRating = avgRating,
            topMethod = topMethod,
            topDefect = topDefect,
            gramsLast30Days = grams30,
            cupsLast30Days = last30.size,
            averageCostPerCupEur = avgCost,
            filter = filter,
            dateRange = dateRange,
            selectedCoffeeId = coffeeIdFilter,
            coffeeOptions = coffeesWithSessions,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HistoryUiState()
    )

    fun onFilterSelected(filter: HistoryFilter) {
        selectedFilter.value = filter
    }

    /** Selecciona el rango temporal del historial. */
    fun onDateRangeSelected(range: HistoryDateRange) {
        selectedDateRange.value = range
    }

    /** Filtra el historial por un café concreto (o null para ver todos). */
    fun onCoffeeFilterSelected(coffeeId: Long?) {
        selectedCoffeeId.value = if (selectedCoffeeId.value == coffeeId) null else coffeeId
    }

    fun updateSession(
        session: BrewSession,
        rating: Int,
        defect: DefectType?,
        tastingNotes: String,
        adjustmentNote: String,
        grindSetting: String,
        basketType: String
    ) {
        viewModelScope.launch {
            brewSessionRepository.updateSession(
                session.copy(
                    rating = rating,
                    defect = defect,
                    tastingNotes = tastingNotes.trim().ifBlank { null },
                    adjustmentNote = adjustmentNote.trim().ifBlank { null },
                    grindSetting = grindSetting.trim().ifBlank { null },
                    basketType = basketType.trim().ifBlank { null }
                )
            )
        }
    }

    fun deleteSession(id: Long) {
        viewModelScope.launch {
            brewSessionRepository.deleteSession(id)
        }
    }
}
