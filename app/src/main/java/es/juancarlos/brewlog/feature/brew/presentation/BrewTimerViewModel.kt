package es.juancarlos.brewlog.feature.brew.presentation

import android.os.SystemClock
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import es.juancarlos.brewlog.feature.brew.domain.model.BrewSession
import es.juancarlos.brewlog.feature.brew.domain.model.DefectType
import es.juancarlos.brewlog.feature.brew.domain.model.ExtractionStatus
import es.juancarlos.brewlog.feature.brew.domain.repository.BrewSessionRepository
import es.juancarlos.brewlog.feature.coffee.domain.model.Coffee
import es.juancarlos.brewlog.feature.coffee.domain.model.CoffeeFormat
import es.juancarlos.brewlog.feature.coffee.domain.repository.CoffeeRepository
import es.juancarlos.brewlog.feature.recipe.domain.model.BrewMethod
import es.juancarlos.brewlog.feature.recipe.domain.model.BrewStage
import es.juancarlos.brewlog.feature.recipe.domain.model.CustomTimerStep
import es.juancarlos.brewlog.feature.recipe.domain.model.Recipe
import es.juancarlos.brewlog.feature.recipe.domain.model.TimerStepKind
import es.juancarlos.brewlog.feature.recipe.domain.model.toBrewStages
import es.juancarlos.brewlog.feature.recipe.domain.model.toCustomTimerSteps
import es.juancarlos.brewlog.feature.recipe.domain.model.totalDurationSeconds
import es.juancarlos.brewlog.feature.recipe.domain.repository.RecipeRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.util.Locale
import javax.inject.Inject

/** Fases visuales y semafóricas del cronómetro de extracción. */
enum class BrewPhase {
    READY,
    BLOOM,
    UNDER_TARGET,
    OPTIMAL,
    OVER_TARGET,
    /** Indica que el cronómetro personalizado alcanzó el punto "Fin" del último tramo. */
    FINISHED
}

/**
 * Estado completo de la pantalla del temporizador y de la evaluación posterior.
 */
data class BrewTimerUiState(
    val recipe: Recipe? = null,
    val coffee: Coffee? = null,
    val elapsedMillis: Long = 0L,
    val isRunning: Boolean = false,
    val isEvaluating: Boolean = false,
    val isSaving: Boolean = false,
    /** Secuencia personalizada activa (pausa X s -> continuar X s -> ... -> fin). */
    val customTimerSteps: List<CustomTimerStep> = emptyList(),
    /** Si es true, el cronómetro se detiene automáticamente al alcanzar "Fin". */
    val autoStopAtEnd: Boolean = true,
    // Campos de evaluación tras la extracción
    val actualTimeSeconds: String = "",
    val dosageIn: String = "",
    val dosageOut: String = "",
    val rating: Int = 4,
    val selectedDefect: DefectType? = null,
    val adjustmentNote: String = "",
    val tastingNotes: String = "",
    val grinder: String = "",
    val grindSetting: String = "",
    val basketType: String = ""
) {
    /** Segundos enteros transcurridos en el cronómetro. */
    val elapsedSeconds: Int
        get() = (elapsedMillis / 1000L).toInt()

    /** Indica si esta extracción usa tramos personalizados (pausa / continuar / fin). */
    val usesCustomTimer: Boolean
        get() = recipe?.method?.usesTimer == true && customTimerSteps.isNotEmpty()

    /** Duración total en segundos del cronómetro personalizado (0 si no aplica). */
    val customTotalSeconds: Int
        get() = customTimerSteps.totalDurationSeconds()

    /** Indica si se ha alcanzado el final del último tramo personalizado. */
    val hasReachedCustomEnd: Boolean
        get() = usesCustomTimer && customTotalSeconds > 0 && elapsedMillis >= customTotalSeconds * 1000L

    /** Lista de fases activas a mostrar en pantalla (personalizadas o estándar del método). */
    val activeStages: List<BrewStage>
        get() = if (usesCustomTimer) customTimerSteps.toBrewStages() else recipe?.method?.stages.orEmpty()

    /** Tiempo formateado con décimas (mm:ss.d). */
    val formattedElapsed: String
        get() {
            val totalSeconds = (elapsedMillis / 1000L).toInt()
            val minutes = totalSeconds / 60
            val seconds = totalSeconds % 60
            val tenths = ((elapsedMillis % 1000L) / 100L).toInt()
            return String.format(Locale.US, "%02d:%02d.%d", minutes, seconds, tenths)
        }

    val optimalStartSeconds: Int
        get() {
            if (usesCustomTimer) return (customTotalSeconds - 5).coerceAtLeast(1)
            val r = recipe ?: return 24
            return r.method.optimalTimeMinSec
        }

    val optimalEndSeconds: Int
        get() {
            if (usesCustomTimer) return customTotalSeconds
            val r = recipe ?: return 32
            return r.method.optimalTimeMaxSec.coerceAtLeast(r.targetTime)
        }

    val ringMaxSeconds: Int
        get() {
            if (usesCustomTimer) return customTotalSeconds.coerceAtLeast(1)
            val r = recipe ?: return 40
            return if (r.method == BrewMethod.ESPRESSO) {
                optimalEndSeconds + 8
            } else {
                (optimalEndSeconds * 1.15).toInt().coerceAtLeast(optimalEndSeconds + 10)
            }
        }

    /** Índice de la fase actualmente en curso dentro de [activeStages]. */
    val currentStageIndex: Int
        get() {
            val stages = activeStages
            if (stages.isEmpty()) return -1
            if (elapsedMillis == 0L && !isRunning) return 0
            if (hasReachedCustomEnd) return stages.size
            val idx = stages.indexOfFirst { elapsedSeconds in it.startSec until it.endSec }
            return if (idx >= 0) idx else stages.lastIndex
        }

    /** Fase actualmente activa (o null si ya se alcanzó "Fin"). */
    val currentStage: BrewStage?
        get() = activeStages.getOrNull(currentStageIndex)

    /** Indica si el tramo actual es una pausa activa. */
    val isCurrentlyInPause: Boolean
        get() = (isRunning || elapsedMillis > 0L) && currentStage?.isPause == true

    /** Segundos restantes del tramo actual. */
    val stageRemainingSeconds: Int
        get() {
            val stage = currentStage ?: return 0
            if (stage.endSec <= 0) return 0
            return (stage.endSec - elapsedSeconds).coerceAtLeast(0)
        }

    val progress: Float
        get() {
            val maxSec = ringMaxSeconds
            if (maxSec <= 0) return 0f
            return (elapsedMillis.toFloat() / (maxSec * 1000f)).coerceIn(0f, 1f)
        }

    val bloomFraction: Float
        get() {
            if (usesCustomTimer) return 0f
            val bloom = recipe?.bloomTime?.takeIf { it > 0 } ?: return 0f
            return (bloom.toFloat() / ringMaxSeconds.toFloat()).coerceIn(0f, 1f)
        }

    val optimalStartFraction: Float
        get() = (optimalStartSeconds.toFloat() / ringMaxSeconds.toFloat()).coerceIn(0f, 1f)

    val optimalEndFraction: Float
        get() = (optimalEndSeconds.toFloat() / ringMaxSeconds.toFloat()).coerceIn(0f, 1f)

    /** Fase global actual para colorear el indicador y disparar avisos. */
    val phase: BrewPhase
        get() {
            val r = recipe ?: return BrewPhase.READY
            if (elapsedMillis == 0L && !isRunning) return BrewPhase.READY
            if (hasReachedCustomEnd) return BrewPhase.FINISHED
            if (usesCustomTimer) {
                return if (currentStage?.isPause == true) BrewPhase.BLOOM else BrewPhase.UNDER_TARGET
            }
            val bloom = r.bloomTime?.takeIf { it > 0 }
            return when {
                bloom != null && elapsedSeconds < bloom -> BrewPhase.BLOOM
                elapsedSeconds < optimalStartSeconds -> BrewPhase.UNDER_TARGET
                elapsedSeconds <= optimalEndSeconds -> BrewPhase.OPTIMAL
                else -> BrewPhase.OVER_TARGET
            }
        }

    val evaluationRatioFormatted: String
        get() {
            val dIn = dosageIn.replace(',', '.').toDoubleOrNull() ?: 0.0
            val dOut = dosageOut.replace(',', '.').toDoubleOrNull() ?: 0.0
            if (dIn <= 0.0 || dOut <= 0.0) return "—"
            return "1:${String.format(Locale.US, "%.2f", dOut / dIn)}"
        }

    val evaluationFlowRateFormatted: String
        get() {
            val secs = actualTimeSeconds.toIntOrNull() ?: 0
            val dOut = dosageOut.replace(',', '.').toDoubleOrNull() ?: 0.0
            if (secs <= 0 || dOut <= 0.0) return "—"
            return "${String.format(Locale.US, "%.2f", dOut / secs)} g/s"
        }

    val isCoffeePreGround: Boolean
        get() = coffee?.format == CoffeeFormat.PRE_GROUND

    val targetDosageIn: Double
        get() = dosageIn.replace(',', '.').toDoubleOrNull() ?: recipe?.dosageIn ?: 0.0

    val targetDosageOut: Double
        get() = dosageOut.replace(',', '.').toDoubleOrNull() ?: recipe?.dosageOut ?: 0.0

    val evaluationStatus: ExtractionStatus?
        get() {
            val method = recipe?.method ?: return null
            val secs = actualTimeSeconds.toIntOrNull() ?: return null
            val dIn = dosageIn.replace(',', '.').toDoubleOrNull() ?: return null
            val dOut = dosageOut.replace(',', '.').toDoubleOrNull() ?: return null
            if (dIn <= 0.0 || dOut <= 0.0) return null
            return method.evaluateExtraction(secs, dOut / dIn)
        }
}

@HiltViewModel
class BrewTimerViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val recipeRepository: RecipeRepository,
    private val coffeeRepository: CoffeeRepository,
    private val brewSessionRepository: BrewSessionRepository
) : ViewModel() {

    private val recipeId: Long = checkNotNull(savedStateHandle.get<Long>("recipeId"))
    private val initialScaledDose: Double? = savedStateHandle.get<Float>("scaledDose")
        ?.takeIf { it > 0f }
        ?.toDouble()

    private val _uiState = MutableStateFlow(BrewTimerUiState())
    val uiState: StateFlow<BrewTimerUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var accumulatedMillis: Long = 0L
    private var startedAtMillis: Long = 0L

    init {
        viewModelScope.launch {
            val recipe = recipeRepository.getRecipeById(recipeId).firstOrNull()
            val coffee = recipe?.let { coffeeRepository.getCoffeeById(it.coffeeId).firstOrNull() }
            if (recipe != null) {
                val effectiveIn = initialScaledDose ?: recipe.dosageIn
                val effectiveOut = if (initialScaledDose != null && recipe.dosageIn > 0.0) {
                    kotlin.math.round(initialScaledDose * recipe.ratio * 10.0) / 10.0
                } else {
                    recipe.dosageOut
                }
                val isPreGround = coffee?.format == CoffeeFormat.PRE_GROUND
                _uiState.update {
                    it.copy(
                        recipe = recipe,
                        coffee = coffee,
                        isEvaluating = !recipe.method.usesTimer,
                        customTimerSteps = if (recipe.method.usesTimer) recipe.customTimerSteps else emptyList(),
                        dosageIn = formatDecimal(effectiveIn),
                        dosageOut = formatDecimal(effectiveOut),
                        actualTimeSeconds = recipe.targetTime.toString(),
                        grinder = if (isPreGround) "" else recipe.grinder.orEmpty(),
                        grindSetting = if (isPreGround) "Premolido" else recipe.grindSize,
                        basketType = if (recipe.method.usesBasket) recipe.basketType.orEmpty() else ""
                    )
                }
            }
        }
    }

    private fun formatDecimal(value: Double): String =
        if (value % 1.0 == 0.0) value.toInt().toString() else String.format(Locale.US, "%.1f", value)

    private fun monotonicNowMillis(): Long = runCatching { SystemClock.elapsedRealtime() }
        .getOrElse { System.nanoTime() / 1_000_000L }

    fun toggleTimer() {
        if (_uiState.value.isRunning) {
            pauseTimer()
        } else {
            startTimer()
        }
    }

    private fun startTimer() {
        val current = _uiState.value
        if (current.isRunning) return
        // Si ya llegó al "Fin" del cronómetro personalizado con parada automática, reinicia desde 0
        if (current.usesCustomTimer && current.autoStopAtEnd && current.hasReachedCustomEnd) {
            accumulatedMillis = 0L
            _uiState.update { it.copy(elapsedMillis = 0L) }
        }
        startedAtMillis = monotonicNowMillis()
        _uiState.update { it.copy(isRunning = true) }
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive) {
                val now = monotonicNowMillis()
                val total = accumulatedMillis + (now - startedAtMillis)
                val state = _uiState.value
                val customEndMillis = state.customTotalSeconds * 1000L
                if (state.usesCustomTimer && state.autoStopAtEnd && customEndMillis > 0L && total >= customEndMillis) {
                    // Alcanzó el hito "Fin": fijamos el tiempo exacto y detenemos automáticamente
                    accumulatedMillis = customEndMillis
                    _uiState.update { it.copy(isRunning = false, elapsedMillis = customEndMillis) }
                    timerJob?.cancel()
                    break
                } else {
                    _uiState.update { it.copy(elapsedMillis = total) }
                }
                delay(100L)
            }
        }
    }

    /** Añade un tramo de pausa o continuación en el cronómetro en vivo. */
    fun onAddCustomTimerStep(kind: TimerStepKind) {
        _uiState.update { state ->
            state.copy(customTimerSteps = state.customTimerSteps + CustomTimerStep(kind = kind, durationSeconds = 30))
        }
    }

    /** Modifica un tramo concreto del cronómetro en vivo. */
    fun onUpdateCustomTimerStep(index: Int, updated: CustomTimerStep) {
        _uiState.update { state ->
            if (index !in state.customTimerSteps.indices) return@update state
            val next = state.customTimerSteps.toMutableList().apply { this[index] = updated }
            state.copy(customTimerSteps = next)
        }
    }

    /** Elimina un tramo del cronómetro en vivo. */
    fun onRemoveCustomTimerStep(index: Int) {
        _uiState.update { state ->
            if (index !in state.customTimerSteps.indices) return@update state
            val next = state.customTimerSteps.toMutableList().apply { removeAt(index) }
            state.copy(customTimerSteps = next)
        }
    }

    /** Reordena un tramo moviéndolo de [fromIndex] a [toIndex]. */
    fun onMoveCustomTimerStep(fromIndex: Int, toIndex: Int) {
        _uiState.update { state ->
            if (fromIndex !in state.customTimerSteps.indices || toIndex !in state.customTimerSteps.indices) {
                return@update state
            }
            val next = state.customTimerSteps.toMutableList().apply {
                val moved = removeAt(fromIndex)
                add(toIndex, moved)
            }
            state.copy(customTimerSteps = next)
        }
    }

    /** Precarga las fases recomendadas del método actual para editarlas fácilmente. */
    fun onLoadMethodTimerPreset() {
        _uiState.update { state ->
            val stages = state.recipe?.method?.stages.orEmpty()
            state.copy(customTimerSteps = stages.toCustomTimerSteps())
        }
    }

    /** Vuelve al cronómetro estándar del método eliminando los tramos personalizados. */
    fun onClearCustomTimerSteps() {
        _uiState.update { it.copy(customTimerSteps = emptyList()) }
    }

    /** Activa o desactiva la parada automática al completar el último tramo ("Fin"). */
    fun onAutoStopAtEndChange(enabled: Boolean) {
        _uiState.update { it.copy(autoStopAtEnd = enabled) }
    }

    /** Persiste los tramos personalizados actuales dentro de la receta en Room. */
    fun saveCustomStepsToRecipe(onSaved: () -> Unit = {}) {
        val state = _uiState.value
        val recipe = state.recipe ?: return
        val steps = if (recipe.method.usesTimer) state.customTimerSteps else emptyList()
        val newTargetTime = if (steps.isNotEmpty()) steps.totalDurationSeconds() else recipe.targetTime
        viewModelScope.launch {
            val updated = recipe.copy(
                customTimerSteps = steps,
                targetTime = newTargetTime
            )
            recipeRepository.saveRecipe(updated)
            _uiState.update { it.copy(recipe = updated) }
            onSaved()
        }
    }

    fun pauseTimer() {
        if (!_uiState.value.isRunning) return
        timerJob?.cancel()
        accumulatedMillis += monotonicNowMillis() - startedAtMillis
        _uiState.update { it.copy(isRunning = false, elapsedMillis = accumulatedMillis) }
    }

    fun resetTimer() {
        timerJob?.cancel()
        accumulatedMillis = 0L
        startedAtMillis = 0L
        _uiState.update { it.copy(isRunning = false, elapsedMillis = 0L) }
    }

    fun proceedToEvaluation() {
        pauseTimer()
        val state = _uiState.value
        val recordedSeconds = if (state.elapsedSeconds > 0) {
            state.elapsedSeconds
        } else {
            state.recipe?.targetTime ?: 0
        }
        _uiState.update {
            it.copy(
                isEvaluating = true,
                actualTimeSeconds = recordedSeconds.toString()
            )
        }
    }

    fun backToTimer() {
        _uiState.update { it.copy(isEvaluating = false) }
    }

    fun onActualTimeChange(value: String) {
        if (value.all { it.isDigit() } && value.length <= 5) {
            _uiState.update { it.copy(actualTimeSeconds = value) }
        }
    }

    fun onDosageInChange(value: String) = _uiState.update { it.copy(dosageIn = value) }
    fun onDosageOutChange(value: String) = _uiState.update { it.copy(dosageOut = value) }
    fun onRatingChange(rating: Int) = _uiState.update { it.copy(rating = rating.coerceIn(1, 5)) }
    fun onDefectSelected(defect: DefectType) {
        _uiState.update { state ->
            state.copy(selectedDefect = if (state.selectedDefect == defect) null else defect)
        }
    }
    fun onAdjustmentNoteChange(value: String) = _uiState.update { it.copy(adjustmentNote = value) }
    fun onTastingNotesChange(value: String) = _uiState.update { it.copy(tastingNotes = value) }
    fun toggleTastingNote(note: String) {
        _uiState.update { state ->
            val current = state.tastingNotes
                .split(",", ";", "·")
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .toMutableList()
            val idx = current.indexOfFirst { it.equals(note, ignoreCase = true) }
            if (idx >= 0) current.removeAt(idx) else current.add(note)
            state.copy(tastingNotes = current.joinToString(", "))
        }
    }
    fun applyTastingNotesFromWheel(notes: List<String>) {
        _uiState.update { state ->
            val merged = state.tastingNotes
                .split(",", ";", "·")
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .toMutableList()
            notes.forEach { n ->
                if (merged.none { it.equals(n, ignoreCase = true) }) merged.add(n)
            }
            state.copy(tastingNotes = merged.joinToString(", "))
        }
    }
    fun onGrinderChange(value: String) = _uiState.update { it.copy(grinder = value) }
    fun onGrindSettingChange(value: String) = _uiState.update { it.copy(grindSetting = value) }
    fun onBasketTypeChange(value: String) = _uiState.update { it.copy(basketType = value) }

    fun applyDefectSuggestion() {
        val suggestion = _uiState.value.selectedDefect?.suggestion ?: return
        _uiState.update { it.copy(adjustmentNote = suggestion) }
    }

    fun saveSession(onSaved: () -> Unit) {
        val state = _uiState.value
        val recipe = state.recipe ?: return
        val dIn = state.dosageIn.replace(',', '.').toDoubleOrNull() ?: recipe.dosageIn
        val dOut = state.dosageOut.replace(',', '.').toDoubleOrNull() ?: recipe.dosageOut
        val actualSec = state.actualTimeSeconds.toIntOrNull() ?: state.elapsedSeconds.coerceAtLeast(1)

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            try {
                brewSessionRepository.saveSession(
                    BrewSession(
                        recipeId = recipe.id,
                        date = LocalDateTime.now(),
                        actualTime = actualSec,
                        dosageIn = dIn,
                        dosageOut = dOut,
                        rating = state.rating,
                        defect = state.selectedDefect,
                        adjustmentNote = state.adjustmentNote.trim().ifBlank { null },
                        tastingNotes = state.tastingNotes.trim().ifBlank { null },
                        grinder = if (state.isCoffeePreGround) null else state.grinder.trim().ifBlank { null },
                        grindSetting = if (state.isCoffeePreGround) "Premolido" else state.grindSetting.trim().ifBlank { null },
                        basketType = if (recipe.method.usesBasket) state.basketType.trim().ifBlank { null } else null
                    )
                )
                // Descontar automáticamente los gramos consumidos de la bolsa de café
                coffeeRepository.consumeCoffeeGrams(recipe.coffeeId, dIn)
                _uiState.update { it.copy(isSaving = false) }
                onSaved()
            } catch (_: Exception) {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
