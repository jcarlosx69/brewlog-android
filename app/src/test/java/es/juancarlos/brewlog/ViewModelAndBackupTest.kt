package es.juancarlos.brewlog

import androidx.lifecycle.SavedStateHandle
import es.juancarlos.brewlog.core.data.BackupPayload
import es.juancarlos.brewlog.core.data.BackupSerializer
import es.juancarlos.brewlog.core.data.RecipeBackup
import es.juancarlos.brewlog.core.data.SessionBackup
import es.juancarlos.brewlog.core.util.ShareHelper
import es.juancarlos.brewlog.feature.brew.domain.model.BrewSession
import es.juancarlos.brewlog.feature.brew.domain.model.ExtractionStatus
import es.juancarlos.brewlog.feature.brew.domain.repository.BrewSessionRepository
import es.juancarlos.brewlog.feature.brew.presentation.BrewTimerViewModel
import es.juancarlos.brewlog.feature.brew.presentation.HistoryDateRange
import es.juancarlos.brewlog.feature.brew.presentation.HistoryFilter
import es.juancarlos.brewlog.feature.brew.presentation.HistoryViewModel
import es.juancarlos.brewlog.feature.coffee.domain.model.Coffee
import es.juancarlos.brewlog.feature.coffee.domain.model.CoffeeFormat
import es.juancarlos.brewlog.feature.coffee.domain.model.ProcessType
import es.juancarlos.brewlog.feature.coffee.domain.repository.CoffeeRepository
import es.juancarlos.brewlog.feature.recipe.data.local.toDomain
import es.juancarlos.brewlog.feature.recipe.data.local.toEntity
import es.juancarlos.brewlog.feature.recipe.domain.model.BrewMethod
import es.juancarlos.brewlog.feature.recipe.domain.model.CustomTimerStep
import es.juancarlos.brewlog.feature.recipe.domain.model.Recipe
import es.juancarlos.brewlog.feature.recipe.domain.model.TimerStepKind
import es.juancarlos.brewlog.feature.recipe.domain.model.deserializeCustomTimerSteps
import es.juancarlos.brewlog.feature.recipe.domain.model.serializeCustomTimerSteps
import es.juancarlos.brewlog.feature.recipe.domain.model.toBrewStages
import es.juancarlos.brewlog.feature.recipe.domain.model.totalDurationSeconds
import es.juancarlos.brewlog.feature.recipe.domain.repository.RecipeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelAndBackupTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun methodSpecificExtractionEvaluationHandlesEspressoFilterAndTimerless() {
        // Espresso: 24-32s optimal, ratio 1.4-3.2
        assertEquals(ExtractionStatus.OPTIMAL, BrewMethod.ESPRESSO.evaluateExtraction(28, 2.1))
        assertEquals(ExtractionStatus.UNDER_EXTRACTED, BrewMethod.ESPRESSO.evaluateExtraction(19, 2.1))
        assertEquals(ExtractionStatus.OVER_EXTRACTED, BrewMethod.ESPRESSO.evaluateExtraction(36, 2.2))

        // V60: 180-210s optimal
        assertEquals(ExtractionStatus.OPTIMAL, BrewMethod.V60.evaluateExtraction(195, 16.5))
        assertEquals(ExtractionStatus.UNDER_EXTRACTED, BrewMethod.V60.evaluateExtraction(150, 16.5))
        assertEquals(ExtractionStatus.OVER_EXTRACTED, BrewMethod.V60.evaluateExtraction(240, 16.5))

        // Timerless methods return null
        assertNull(BrewMethod.MOKA.evaluateExtraction(180, 10.0))
        assertNull(BrewMethod.COLD_BREW.evaluateExtraction(43200, 12.0))
    }

    @Test
    fun espressoRatioPresetsAreOptimalWithinTimeWindow() {
        BrewMethod.ESPRESSO.ratioPresets.forEach { preset ->
            assertEquals(
                preset.label,
                ExtractionStatus.OPTIMAL,
                BrewMethod.ESPRESSO.evaluateExtraction(28, preset.ratio)
            )
        }
    }

    @Test
    fun backupJsonRoundTripAndCsvExportPreserveSpecialCharacters() {
        val coffee = Coffee(
            id = 10L,
            name = "Santa \"Cecilia\", Honey",
            roaster = "Toma Café",
            origin = "Tarrazú",
            country = "Costa Rica",
            process = ProcessType.HONEY,
            format = CoffeeFormat.WHOLE_BEAN,
            roastDate = LocalDate.of(2026, 4, 10),
            restDaysIdeal = 10,
            tasterNotes = "Miel, caramelo\nNota final",
            isActive = true,
            initialWeightGrams = 250.0,
            remainingWeightGrams = 180.0,
            bagPriceEur = 14.5
        )
        val recipe = Recipe(
            id = 20L,
            coffeeId = 10L,
            method = BrewMethod.V60,
            dosageIn = 15.0,
            dosageOut = 250.0,
            waterTemp = 93,
            grindSize = "Medio-fino",
            targetTime = 180,
            bloomTime = 45,
            notes = "Vertido circular",
            isFavorite = true,
            grinder = "DF54",
            grindClicks = "55",
            basketType = null
        )
        val session = BrewSession(
            id = 30L,
            recipeId = 20L,
            date = LocalDateTime.of(2026, 4, 15, 9, 30),
            actualTime = 195,
            dosageIn = 15.0,
            dosageOut = 250.0,
            rating = 5,
            defect = null,
            adjustmentNote = "Dulce y limpio",
            tastingNotes = "Miel, Cítrico",
            grinder = "DF54",
            grindSetting = "55",
            basketType = null
        )

        val payload = BackupPayload(
            version = 1,
            exportedAt = "2026-04-15T10:00:00",
            coffees = listOf(coffee),
            recipes = listOf(
                RecipeBackup(
                    id = recipe.id,
                    coffeeId = recipe.coffeeId,
                    method = recipe.method,
                    dosageIn = recipe.dosageIn,
                    dosageOut = recipe.dosageOut,
                    waterTemp = recipe.waterTemp,
                    grindSize = recipe.grindSize,
                    targetTime = recipe.targetTime,
                    bloomTime = recipe.bloomTime,
                    notes = recipe.notes,
                    isFavorite = recipe.isFavorite,
                    grinder = recipe.grinder,
                    grindClicks = recipe.grindClicks,
                    basketType = recipe.basketType
                )
            ),
            sessions = listOf(
                SessionBackup(
                    id = session.id,
                    recipeId = session.recipeId,
                    date = session.date,
                    actualTime = session.actualTime,
                    dosageIn = session.dosageIn,
                    dosageOut = session.dosageOut,
                    rating = session.rating,
                    defect = session.defect,
                    photoPath = session.photoPath,
                    adjustmentNote = session.adjustmentNote,
                    tastingNotes = session.tastingNotes,
                    grinder = session.grinder,
                    grindSetting = session.grindSetting,
                    basketType = session.basketType
                )
            )
        )

        val json = BackupSerializer.toJson(payload)
        val restored = BackupSerializer.fromJson(json)
        assertEquals(1, restored.coffees.size)
        assertEquals(coffee, restored.coffees.first())
        assertEquals(1, restored.recipes.size)
        assertEquals(recipe.method, restored.recipes.first().method)
        assertEquals("55", restored.recipes.first().grindClicks)
        assertEquals(1, restored.sessions.size)
        assertEquals("Miel, Cítrico", restored.sessions.first().tastingNotes)

        val csv = BackupSerializer.toSessionsCsv(listOf(coffee), listOf(recipe), listOf(session))
        assertTrue(csv.contains("Fecha,Café,Tostador"))
        assertTrue(csv.contains("\"Santa \"\"Cecilia\"\", Honey\""))
        assertTrue(csv.contains("Óptima"))
    }

    @Test
    fun brewTimerViewModelAppliesScaledDosePreGroundAndDeductsGrams() = runTest {
        val coffeeRepo = FakeCoffeeRepository(
            listOf(
                Coffee(
                    id = 1L,
                    name = "Sidamo Molido",
                    roaster = "Nomad",
                    origin = "Sidama",
                    country = "Etiopía",
                    process = ProcessType.NATURAL,
                    format = CoffeeFormat.PRE_GROUND,
                    roastDate = LocalDate.now().minusDays(12),
                    restDaysIdeal = 10,
                    initialWeightGrams = 250.0,
                    remainingWeightGrams = 200.0
                )
            )
        )
        val recipeRepo = FakeRecipeRepository(
            listOf(
                Recipe(
                    id = 5L,
                    coffeeId = 1L,
                    method = BrewMethod.V60,
                    dosageIn = 15.0,
                    dosageOut = 240.0, // ratio 1:16
                    waterTemp = 93,
                    grindSize = "Premolido",
                    targetTime = 175,
                    grinder = "Timemore C5 ESP Pro",
                    grindClicks = "1.2.0"
                )
            )
        )
        val sessionRepo = FakeBrewSessionRepository()

        val vm = BrewTimerViewModel(
            savedStateHandle = SavedStateHandle(mapOf("recipeId" to 5L, "scaledDose" to 20.0f)),
            recipeRepository = recipeRepo,
            coffeeRepository = coffeeRepo,
            brewSessionRepository = sessionRepo
        )
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals("20", state.dosageIn)
        assertEquals("320", state.dosageOut)
        assertTrue(state.isCoffeePreGround)
        assertEquals("", state.grinder)
        assertEquals("Premolido", state.grindSetting)

        vm.proceedToEvaluation()
        vm.onActualTimeChange("175")
        vm.onTastingNotesChange("Arándano, Floral")
        var saved = false
        vm.saveSession { saved = true }
        advanceUntilIdle()

        assertTrue(saved)
        assertEquals(1, sessionRepo.savedSessions.size)
        val savedSession = sessionRepo.savedSessions.first()
        assertNull(savedSession.grinder)
        assertEquals("Premolido", savedSession.grindSetting)
        assertEquals(20.0, savedSession.dosageIn, 0.01)
        assertEquals(320.0, savedSession.dosageOut, 0.01)
        // 200g - 20g = 180g
        assertEquals(180.0, coffeeRepo.currentCoffee(1L)!!.remainingWeightGrams, 0.01)
    }

    @Test
    fun brewTimerViewModelAutoEntersEvaluationForTimerlessMethod() = runTest {
        val coffeeRepo = FakeCoffeeRepository(
            listOf(
                Coffee(
                    id = 2L,
                    name = "Brasil",
                    roaster = "Toma",
                    origin = "Minas",
                    country = "Brasil",
                    process = ProcessType.NATURAL,
                    roastDate = LocalDate.now().minusDays(15),
                    restDaysIdeal = 10
                )
            )
        )
        val recipeRepo = FakeRecipeRepository(
            listOf(
                Recipe(
                    id = 9L,
                    coffeeId = 2L,
                    method = BrewMethod.MOKA,
                    dosageIn = 18.0,
                    dosageOut = 180.0,
                    waterTemp = 95,
                    grindSize = "Fino-medio",
                    targetTime = 240
                )
            )
        )
        val sessionRepo = FakeBrewSessionRepository()

        val vm = BrewTimerViewModel(
            savedStateHandle = SavedStateHandle(mapOf("recipeId" to 9L)),
            recipeRepository = recipeRepo,
            coffeeRepository = coffeeRepo,
            brewSessionRepository = sessionRepo
        )
        advanceUntilIdle()

        assertTrue(vm.uiState.value.isEvaluating)
        assertFalse(vm.uiState.value.isRunning)
    }

    @Test
    fun historyViewModelFiltersByMethodAwareExtractionAndUpdatesTastingNotes() = runTest {
        val coffee = Coffee(
            id = 1L,
            name = "Huila",
            roaster = "Hola",
            origin = "Huila",
            country = "Colombia",
            process = ProcessType.WASHED,
            roastDate = LocalDate.now().minusDays(14),
            restDaysIdeal = 10
        )
        val v60Recipe = Recipe(
            id = 10L,
            coffeeId = 1L,
            method = BrewMethod.V60,
            dosageIn = 15.0,
            dosageOut = 250.0,
            waterTemp = 93,
            grindSize = "Medio",
            targetTime = 180
        )
        val v60Session = BrewSession(
            id = 100L,
            recipeId = 10L,
            date = LocalDateTime.of(2026, 4, 15, 8, 0),
            actualTime = 195,
            dosageIn = 15.0,
            dosageOut = 250.0,
            rating = 5,
            tastingNotes = "Melocotón"
        )
        val coffeeRepo = FakeCoffeeRepository(listOf(coffee))
        val recipeRepo = FakeRecipeRepository(listOf(v60Recipe))
        val sessionRepo = FakeBrewSessionRepository(listOf(v60Session))

        val vm = HistoryViewModel(sessionRepo, recipeRepo, coffeeRepo)
        val collected = mutableListOf<Int>()
        val job = backgroundScope.launch {
            vm.uiState.collect { collected.add(it.items.size) }
        }
        advanceUntilIdle()

        vm.onFilterSelected(HistoryFilter.OPTIMAL)
        advanceUntilIdle()
        // V60 195s must match OPTIMAL filter (would fail under old espresso-only logic!)
        assertEquals(1, vm.uiState.value.items.size)

        vm.updateSession(
            session = v60Session,
            rating = 4,
            defect = null,
            tastingNotes = "Melocotón, Jazmín",
            adjustmentNote = "Un punto más fino",
            grindSetting = "50",
            basketType = ""
        )
        advanceUntilIdle()
        assertEquals("Melocotón, Jazmín", sessionRepo.savedSessions.first().tastingNotes)
        assertEquals(4, sessionRepo.savedSessions.first().rating)
        job.cancel()
    }

    /**
     * Comprueba la serialización, mapeo Room y cálculo secuencial de tramos
     * personalizados: Pausa 45s -> Continuar 30s -> Pausa 20s -> Fin (95s).
     */
    @Test
    fun customTimerStepsSerializeAndConvertToSequentialStages() {
        val steps = listOf(
            CustomTimerStep(TimerStepKind.PAUSE, 45, "Bloom", waterTargetPercent = 20),
            CustomTimerStep(TimerStepKind.CONTINUE, 30, "Vertido central", waterTargetPercent = 80),
            CustomTimerStep(TimerStepKind.PAUSE, 20, "Reposo final")
        )

        val serialized = serializeCustomTimerSteps(steps)
        val restored = deserializeCustomTimerSteps(serialized)
        assertEquals(steps, restored)
        assertEquals(95, restored.totalDurationSeconds())

        val stages = restored.toBrewStages()
        assertEquals(3, stages.size)
        assertEquals(0, stages[0].startSec)
        assertEquals(45, stages[0].endSec)
        assertTrue(stages[0].isPause)
        assertEquals(45, stages[1].startSec)
        assertEquals(75, stages[1].endSec)
        assertFalse(stages[1].isPause)
        assertEquals(75, stages[2].startSec)
        assertEquals(95, stages[2].endSec)
        assertTrue(stages[2].isPause)

        // Verifica que el mapper de Room conserva los tramos personalizados
        val recipe = Recipe(
            id = 42L,
            coffeeId = 1L,
            method = BrewMethod.V60,
            dosageIn = 15.0,
            dosageOut = 240.0,
            waterTemp = 94,
            grindSize = "Medio-fino",
            targetTime = 95,
            customTimerSteps = steps
        )
        val mapped = recipe.toEntity().toDomain()
        assertEquals(steps, mapped.customTimerSteps)
        assertTrue(mapped.hasCustomTimer)
        assertEquals(3, mapped.effectiveStages.size)
    }

    /**
     * Comprueba que BrewTimerViewModel permite editar y guardar una secuencia
     * personalizada (pausa -> continuar -> pausa -> fin) en la receta.
     */
    @Test
    fun brewTimerViewModelEditsAndPersistsCustomTimerSteps() = runTest {
        val coffeeRepo = FakeCoffeeRepository(
            listOf(
                Coffee(
                    id = 1L,
                    name = "Sidamo",
                    roaster = "Nomad",
                    origin = "Sidama",
                    country = "Etiopía",
                    process = ProcessType.NATURAL,
                    roastDate = LocalDate.now().minusDays(10),
                    restDaysIdeal = 10
                )
            )
        )
        val recipeRepo = FakeRecipeRepository(
            listOf(
                Recipe(
                    id = 7L,
                    coffeeId = 1L,
                    method = BrewMethod.V60,
                    dosageIn = 15.0,
                    dosageOut = 240.0,
                    waterTemp = 94,
                    grindSize = "Medio-fino",
                    targetTime = 195
                )
            )
        )
        val sessionRepo = FakeBrewSessionRepository()

        val vm = BrewTimerViewModel(
            savedStateHandle = SavedStateHandle(mapOf("recipeId" to 7L)),
            recipeRepository = recipeRepo,
            coffeeRepository = coffeeRepo,
            brewSessionRepository = sessionRepo
        )
        advanceUntilIdle()

        assertFalse(vm.uiState.value.usesCustomTimer)
        vm.onAddCustomTimerStep(TimerStepKind.PAUSE)
        vm.onAddCustomTimerStep(TimerStepKind.CONTINUE)
        vm.onAddCustomTimerStep(TimerStepKind.PAUSE)
        vm.onUpdateCustomTimerStep(0, CustomTimerStep(TimerStepKind.PAUSE, 40, "Bloom"))
        vm.onUpdateCustomTimerStep(1, CustomTimerStep(TimerStepKind.CONTINUE, 35, "Vertido"))
        vm.onUpdateCustomTimerStep(2, CustomTimerStep(TimerStepKind.PAUSE, 25, "Drenaje"))

        assertTrue(vm.uiState.value.usesCustomTimer)
        assertEquals(100, vm.uiState.value.customTotalSeconds)
        assertEquals(3, vm.uiState.value.activeStages.size)

        var savedCallback = false
        vm.saveCustomStepsToRecipe { savedCallback = true }
        advanceUntilIdle()

        assertTrue(savedCallback)
        assertEquals(100, vm.uiState.value.recipe?.targetTime)
        assertEquals(3, vm.uiState.value.recipe?.customTimerSteps?.size)
    }

    /**
     * Verifica el cálculo de coste por taza, los filtros de fecha/café y métricas
     * de 30 días en HistoryViewModel, y el formato de texto de ShareHelper.
     */
    @Test
    fun costPerCupHistoryExtendedStatsAndShareHelperWork() = runTest {
        val coffeeA = Coffee(
            id = 1L,
            name = "Worka",
            roaster = "Nomad",
            origin = "Gedeb",
            country = "Etiopía",
            process = ProcessType.NATURAL,
            roastDate = LocalDate.now().minusDays(12),
            restDaysIdeal = 10,
            initialWeightGrams = 250.0,
            remainingWeightGrams = 200.0,
            bagPriceEur = 15.0 // 15€ / 250g * 15g = 0.90 €
        )
        assertEquals(0.90, coffeeA.costPerCupEur(15.0)!!, 0.001)

        val coffeeB = coffeeA.copy(id = 2L, name = "Brasil", bagPriceEur = null)
        val recipeA = Recipe(
            id = 10L,
            coffeeId = 1L,
            method = BrewMethod.V60,
            dosageIn = 15.0,
            dosageOut = 240.0,
            waterTemp = 94,
            grindSize = "Medio-fino",
            targetTime = 195,
            customTimerSteps = listOf(
                CustomTimerStep(TimerStepKind.PAUSE, 45, "Bloom"),
                CustomTimerStep(TimerStepKind.CONTINUE, 60, "Vertido")
            )
        )
        val recipeB = recipeA.copy(id = 20L, coffeeId = 2L, customTimerSteps = emptyList())

        val recentSession = BrewSession(
            id = 1L,
            recipeId = 10L,
            date = LocalDateTime.now().minusDays(2),
            actualTime = 195,
            dosageIn = 15.0,
            dosageOut = 240.0,
            rating = 5,
            tastingNotes = "Jazmín, Melocotón"
        )
        val oldSession = BrewSession(
            id = 2L,
            recipeId = 20L,
            date = LocalDateTime.now().minusDays(60),
            actualTime = 195,
            dosageIn = 18.0,
            dosageOut = 280.0,
            rating = 4
        )

        val vm = HistoryViewModel(
            FakeBrewSessionRepository(listOf(recentSession, oldSession)),
            FakeRecipeRepository(listOf(recipeA, recipeB)),
            FakeCoffeeRepository(listOf(coffeeA, coffeeB))
        )
        val job = backgroundScope.launch { vm.uiState.collect { } }
        advanceUntilIdle()

        assertEquals(15.0, vm.uiState.value.gramsLast30Days, 0.01)
        assertEquals(1, vm.uiState.value.cupsLast30Days)
        assertEquals(0.90, vm.uiState.value.averageCostPerCupEur!!, 0.001)

        vm.onDateRangeSelected(HistoryDateRange.LAST_7_DAYS)
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.items.size)

        vm.onDateRangeSelected(HistoryDateRange.ALL)
        vm.onCoffeeFilterSelected(2L)
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.items.size)
        assertEquals("Brasil", vm.uiState.value.items.first().coffee?.name)
        job.cancel()

        val recipeShare = ShareHelper.buildRecipeShareText(recipeA, coffeeA, bestSession = recentSession)
        assertTrue(recipeShare.contains("Worka"))
        assertTrue(recipeShare.contains("Cronómetro personalizado"))
        assertTrue(recipeShare.contains("labjc.es"))

        val sessionShare = ShareHelper.buildSessionShareText(recentSession, recipeA, coffeeA)
        assertTrue(sessionShare.contains("Jazmín, Melocotón"))
        assertTrue(sessionShare.contains("labjc.es"))
    }
}

private class FakeCoffeeRepository(initial: List<Coffee> = emptyList()) : CoffeeRepository {
    private val store = MutableStateFlow(initial)
    private var nextId = (initial.maxOfOrNull { it.id } ?: 0L) + 1L

    fun currentCoffee(id: Long): Coffee? = store.value.find { it.id == id }

    override fun getAllActiveCoffees(): Flow<List<Coffee>> = store.map { list -> list.filter { it.isActive } }
    override fun getAllCoffees(): Flow<List<Coffee>> = store
    override fun getCoffeeById(id: Long): Flow<Coffee?> = store.map { list -> list.find { it.id == id } }

    override suspend fun saveCoffee(coffee: Coffee): Long {
        val assignedId = if (coffee.id == 0L) nextId++ else coffee.id
        val saved = coffee.copy(id = assignedId)
        store.value = store.value.filterNot { it.id == assignedId } + saved
        return assignedId
    }

    override suspend fun deactivateCoffee(id: Long) {
        store.value = store.value.map { if (it.id == id) it.copy(isActive = false) else it }
    }

    override suspend fun reactivateCoffee(id: Long) {
        store.value = store.value.map { if (it.id == id) it.copy(isActive = true) else it }
    }

    override suspend fun consumeCoffeeGrams(id: Long, grams: Double) {
        store.value = store.value.map {
            if (it.id == id) it.copy(remainingWeightGrams = (it.remainingWeightGrams - grams).coerceAtLeast(0.0))
            else it
        }
    }

    override suspend fun refillCoffeeBag(id: Long, grams: Double) {
        store.value = store.value.map {
            if (it.id == id) it.copy(remainingWeightGrams = it.remainingWeightGrams + grams)
            else it
        }
    }

    override suspend fun deleteCoffee(coffee: Coffee) {
        store.value = store.value.filterNot { it.id == coffee.id }
    }
}

private class FakeRecipeRepository(initial: List<Recipe> = emptyList()) : RecipeRepository {
    private val store = MutableStateFlow(initial)
    private var nextId = (initial.maxOfOrNull { it.id } ?: 0L) + 1L

    override fun getAllRecipes(): Flow<List<Recipe>> = store
    override fun getRecipesByCoffee(coffeeId: Long): Flow<List<Recipe>> = store.map { l -> l.filter { it.coffeeId == coffeeId } }
    override fun getFavoriteRecipes(): Flow<List<Recipe>> = store.map { l -> l.filter { it.isFavorite } }
    override fun getRecipesByMethod(method: BrewMethod): Flow<List<Recipe>> = store.map { l -> l.filter { it.method == method } }
    override fun getRecipeById(id: Long): Flow<Recipe?> = store.map { l -> l.find { it.id == id } }

    override suspend fun saveRecipe(recipe: Recipe): Long {
        val assignedId = if (recipe.id == 0L) nextId++ else recipe.id
        val saved = recipe.copy(id = assignedId)
        store.value = store.value.filterNot { it.id == assignedId } + saved
        return assignedId
    }

    override suspend fun deleteRecipe(recipe: Recipe) {
        store.value = store.value.filterNot { it.id == recipe.id }
    }

    override suspend fun setFavorite(id: Long, isFavorite: Boolean) {
        store.value = store.value.map { if (it.id == id) it.copy(isFavorite = isFavorite) else it }
    }
}

private class FakeBrewSessionRepository(initial: List<BrewSession> = emptyList()) : BrewSessionRepository {
    private val store = MutableStateFlow(initial)
    private var nextId = (initial.maxOfOrNull { it.id } ?: 0L) + 1L
    val savedSessions: List<BrewSession> get() = store.value

    override fun getSessionsByRecipe(recipeId: Long): Flow<List<BrewSession>> = store.map { l -> l.filter { it.recipeId == recipeId } }
    override fun getAllSessions(): Flow<List<BrewSession>> = store
    override fun getRecentSessions(limit: Int): Flow<List<BrewSession>> = store.map { it.take(limit) }
    override fun getSessionById(id: Long): Flow<BrewSession?> = store.map { l -> l.find { it.id == id } }
    override fun getTotalSessionCount(): Flow<Int> = store.map { it.size }
    override fun getAverageRating(): Flow<Double?> = store.map { l -> l.takeIf { it.isNotEmpty() }?.map { it.rating }?.average() }

    override suspend fun saveSession(session: BrewSession): Long {
        val assignedId = if (session.id == 0L) nextId++ else session.id
        val saved = session.copy(id = assignedId)
        store.value = store.value.filterNot { it.id == assignedId } + saved
        return assignedId
    }

    override suspend fun updateSession(session: BrewSession) {
        store.value = store.value.map { if (it.id == session.id) session else it }
    }

    override suspend fun deleteSession(id: Long) {
        store.value = store.value.filterNot { it.id == id }
    }
}
