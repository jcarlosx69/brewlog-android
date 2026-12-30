package es.juancarlos.brewlog.feature.recipe.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import es.juancarlos.brewlog.core.data.GrinderProfile
import es.juancarlos.brewlog.core.data.UserPreferencesRepository
import es.juancarlos.brewlog.feature.coffee.domain.model.Coffee
import es.juancarlos.brewlog.feature.coffee.domain.model.CoffeeFormat
import es.juancarlos.brewlog.feature.coffee.domain.repository.CoffeeRepository
import es.juancarlos.brewlog.feature.recipe.domain.model.BrewMethod
import es.juancarlos.brewlog.feature.recipe.domain.model.CustomTimerStep
import es.juancarlos.brewlog.feature.recipe.domain.model.Recipe
import es.juancarlos.brewlog.feature.recipe.domain.model.TimerStepKind
import es.juancarlos.brewlog.feature.recipe.domain.model.toCustomTimerSteps
import es.juancarlos.brewlog.feature.recipe.domain.model.totalDurationSeconds
import es.juancarlos.brewlog.feature.recipe.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

data class RecipeFormUiState(
    val id: Long = 0L,
    val availableCoffees: List<Coffee> = emptyList(),
    val selectedCoffeeId: Long? = null,
    val method: BrewMethod = BrewMethod.V60,
    val dosageIn: String = BrewMethod.V60.defaultDosageIn.toString(),
    val dosageOut: String = BrewMethod.V60.defaultDosageOut.toString(),
    val waterTemp: String = BrewMethod.V60.defaultWaterTemp.toString(),
    val grindSize: String = BrewMethod.V60.defaultGrindSize,
    val targetMinutes: String = (BrewMethod.V60.defaultTargetTime / 60).toString(),
    val targetSeconds: String = (BrewMethod.V60.defaultTargetTime % 60).toString(),
    val bloomTime: String = BrewMethod.V60.defaultBloomTime?.toString().orEmpty(),
    val notes: String = "",
    val isFavorite: Boolean = false,
    val availableGrinders: List<String> = listOf("Timemore C5 ESP Pro", "DF54"),
    val grinder: String = "Timemore C5 ESP Pro",
    val grindClicks: String = "",
    val basketType: String = "Doble",
    /** Secuencia opcional de tramos personalizados (pausa / continuar) hasta Fin. */
    val customTimerSteps: List<CustomTimerStep> = emptyList(),
    val isEditing: Boolean = false,
    val isSaving: Boolean = false,
    val coffeeError: String? = null,
    val dosageError: String? = null,
    val grindError: String? = null
) {
    val isSelectedCoffeePreGround: Boolean
        get() = availableCoffees.find { it.id == selectedCoffeeId }?.format == CoffeeFormat.PRE_GROUND

    val computedRatioFormatted: String
        get() {
            val dIn = dosageIn.replace(',', '.').toDoubleOrNull() ?: 0.0
            val dOut = dosageOut.replace(',', '.').toDoubleOrNull() ?: 0.0
            if (dIn <= 0.0 || dOut <= 0.0) return "—"
            return "1:${String.format(Locale.US, "%.1f", dOut / dIn)}"
        }
}

@HiltViewModel
class RecipeFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val recipeRepository: RecipeRepository,
    private val coffeeRepository: CoffeeRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val editingRecipeId: Long? = savedStateHandle.get<Long>("recipeId")?.takeIf { it > 0L }
    private val preselectedCoffeeId: Long? = savedStateHandle.get<Long>("coffeeId")?.takeIf { it > 0L }

    private val _uiState = MutableStateFlow(
        RecipeFormUiState(
            selectedCoffeeId = preselectedCoffeeId,
            isEditing = editingRecipeId != null
        )
    )
    val uiState: StateFlow<RecipeFormUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                _uiState.update { state ->
                    val shouldApplyDefaults = !state.isEditing && state.id == 0L
                    state.copy(
                        availableGrinders = prefs.grinders,
                        grinder = if (shouldApplyDefaults && state.grinder !in prefs.grinders) {
                            prefs.defaultGrinder
                        } else if (shouldApplyDefaults && state.grinder.isBlank()) {
                            prefs.defaultGrinder
                        } else {
                            state.grinder
                        },
                        basketType = if (shouldApplyDefaults && state.basketType.isBlank()) {
                            prefs.defaultBasket
                        } else {
                            state.basketType
                        }
                    )
                }
            }
        }

        if (editingRecipeId == null) {
            viewModelScope.launch {
                val prefs = preferencesRepository.preferences.firstOrNull()
                if (prefs != null) {
                    _uiState.update {
                        it.copy(
                            availableGrinders = prefs.grinders,
                            grinder = prefs.defaultGrinder,
                            basketType = prefs.defaultBasket
                        )
                    }
                }
            }
        }

        viewModelScope.launch {
            coffeeRepository.getAllActiveCoffees().collect { coffees ->
                _uiState.update { state ->
                    val defaultSelection = state.selectedCoffeeId
                        ?: coffees.firstOrNull()?.id
                    state.copy(
                        availableCoffees = coffees,
                        selectedCoffeeId = defaultSelection
                    )
                }
            }
        }

        if (editingRecipeId != null) {
            viewModelScope.launch {
                val existing = recipeRepository.getRecipeById(editingRecipeId).firstOrNull()
                if (existing != null) {
                    _uiState.update {
                        it.copy(
                            id = existing.id,
                            selectedCoffeeId = existing.coffeeId,
                            method = existing.method,
                            dosageIn = existing.dosageIn.toString(),
                            dosageOut = existing.dosageOut.toString(),
                            waterTemp = existing.waterTemp.toString(),
                            grindSize = existing.grindSize,
                            targetMinutes = (existing.targetTime / 60).toString(),
                            targetSeconds = (existing.targetTime % 60).toString(),
                            bloomTime = existing.bloomTime?.toString().orEmpty(),
                            notes = existing.notes.orEmpty(),
                            isFavorite = existing.isFavorite,
                            grinder = existing.grinder.orEmpty(),
                            grindClicks = existing.grindClicks?.toString().orEmpty(),
                            basketType = existing.basketType.orEmpty(),
                            customTimerSteps = existing.customTimerSteps,
                            isEditing = true
                        )
                    }
                }
            }
        }
    }

    fun onCoffeeSelected(coffeeId: Long) {
        _uiState.update { state ->
            val coffee = state.availableCoffees.find { it.id == coffeeId }
            val suggestedGrind = if (!state.isEditing && coffee?.format == CoffeeFormat.PRE_GROUND) {
                "Premolido (${state.method.shortName})"
            } else {
                state.grindSize
            }
            state.copy(
                selectedCoffeeId = coffeeId,
                grindSize = suggestedGrind,
                coffeeError = null
            )
        }
    }

    fun onMethodSelected(method: BrewMethod) {
        _uiState.update { state ->
            if (!state.isEditing) {
                state.copy(
                    method = method,
                    dosageIn = method.defaultDosageIn.toString(),
                    dosageOut = method.defaultDosageOut.toString(),
                    waterTemp = method.defaultWaterTemp.toString(),
                    grindSize = if (state.isSelectedCoffeePreGround) "Premolido" else method.defaultGrindSize,
                    targetMinutes = (method.defaultTargetTime / 60).toString(),
                    targetSeconds = (method.defaultTargetTime % 60).toString(),
                    bloomTime = method.defaultBloomTime?.toString().orEmpty(),
                    basketType = if (method.usesBasket) state.basketType else "",
                    customTimerSteps = emptyList()
                )
            } else {
                // Al editar y cambiar de método, limpiar/desactivar los ajustes que no apliquen
                state.copy(
                    method = method,
                    bloomTime = if (method.supportsBloom) {
                        state.bloomTime.ifBlank { method.defaultBloomTime?.toString().orEmpty() }
                    } else "",
                    basketType = if (method.usesBasket) state.basketType else "",
                    targetMinutes = if (method.usesTimer) state.targetMinutes else (method.defaultTargetTime / 60).toString(),
                    targetSeconds = if (method.usesTimer) state.targetSeconds else (method.defaultTargetTime % 60).toString(),
                    customTimerSteps = if (method.usesTimer) state.customTimerSteps else emptyList()
                )
            }
        }
    }

    fun onDosageInChange(value: String) = _uiState.update { it.copy(dosageIn = value, dosageError = null) }
    fun onDosageOutChange(value: String) = _uiState.update { it.copy(dosageOut = value, dosageError = null) }
    fun onWaterTempChange(value: String) {
        if (value.all { it.isDigit() } && value.length <= 3) {
            _uiState.update { it.copy(waterTemp = value) }
        }
    }
    fun onGrindSizeChange(value: String) = _uiState.update { it.copy(grindSize = value, grindError = null) }
    fun onTargetMinutesChange(value: String) {
        if (value.all { it.isDigit() } && value.length <= 3) {
            _uiState.update { it.copy(targetMinutes = value) }
        }
    }
    fun onTargetSecondsChange(value: String) {
        if (value.all { it.isDigit() } && value.length <= 2) {
            _uiState.update { it.copy(targetSeconds = value) }
        }
    }
    fun onBloomTimeChange(value: String) {
        if (value.all { it.isDigit() } && value.length <= 3) {
            _uiState.update { it.copy(bloomTime = value) }
        }
    }
    fun onNotesChange(value: String) = _uiState.update { it.copy(notes = value) }
    fun onFavoriteChange(value: Boolean) = _uiState.update { it.copy(isFavorite = value) }
    fun onGrinderChange(value: String) {
        _uiState.update { it.copy(grinder = value) }
        if (value in _uiState.value.availableGrinders) {
            viewModelScope.launch { preferencesRepository.setDefaultGrinder(value) }
        }
    }
    fun onAddGrinder(profile: GrinderProfile) {
        val clean = profile.name.trim()
        if (clean.isBlank()) return
        _uiState.update { it.copy(grinder = clean) }
        viewModelScope.launch { preferencesRepository.addGrinder(profile, makeDefault = true) }
    }
    fun onRemoveGrinder(name: String) {
        viewModelScope.launch { preferencesRepository.removeGrinder(name) }
    }
    fun onGrindClicksChange(value: String) {
        if (value.length <= 12 && value.all { it.isDigit() || it == '.' || it == ',' || it == '-' || it == '/' }) {
            _uiState.update { it.copy(grindClicks = value) }
        }
    }
    fun onApplyRatio(targetRatio: Double) {
        _uiState.update { state ->
            val dIn = state.dosageIn.replace(',', '.').toDoubleOrNull()
                ?.takeIf { it > 0.0 } ?: state.method.defaultDosageIn
            val newOut = kotlin.math.round(dIn * targetRatio * 10.0) / 10.0
            val formattedOut = if (newOut % 1.0 == 0.0) newOut.toInt().toString() else String.format(Locale.US, "%.1f", newOut)
            state.copy(dosageOut = formattedOut, dosageError = null)
        }
    }
    fun onAdjustRatio(delta: Double) {
        val state = _uiState.value
        val dIn = state.dosageIn.replace(',', '.').toDoubleOrNull() ?: return
        val dOut = state.dosageOut.replace(',', '.').toDoubleOrNull() ?: return
        if (dIn <= 0.0) return
        val currentRatio = dOut / dIn
        val nextRatio = (currentRatio + delta).coerceIn(1.0, 25.0)
        onApplyRatio(nextRatio)
    }
    fun onBasketTypeChange(value: String) = _uiState.update { it.copy(basketType = value) }

    /** Añade un nuevo tramo de pausa o continuación y actualiza el tiempo total objetivo. */
    fun onAddCustomTimerStep(kind: TimerStepKind) {
        _uiState.update { state ->
            val defaultSec = if (kind == TimerStepKind.PAUSE) 30 else 30
            val next = state.customTimerSteps + CustomTimerStep(kind = kind, durationSeconds = defaultSec)
            syncCustomSteps(state, next)
        }
    }

    /** Actualiza los datos de un tramo concreto del cronómetro personalizado. */
    fun onUpdateCustomTimerStep(index: Int, updated: CustomTimerStep) {
        _uiState.update { state ->
            if (index !in state.customTimerSteps.indices) return@update state
            val next = state.customTimerSteps.toMutableList().apply { this[index] = updated }
            syncCustomSteps(state, next)
        }
    }

    /** Elimina un tramo de la secuencia personalizada. */
    fun onRemoveCustomTimerStep(index: Int) {
        _uiState.update { state ->
            if (index !in state.customTimerSteps.indices) return@update state
            val next = state.customTimerSteps.toMutableList().apply { removeAt(index) }
            syncCustomSteps(state, next)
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
            syncCustomSteps(state, next)
        }
    }

    /** Carga como plantilla editable las fases recomendadas del método seleccionado. */
    fun onLoadMethodTimerPreset() {
        _uiState.update { state ->
            val preset = state.method.stages.toCustomTimerSteps()
            syncCustomSteps(state, preset)
        }
    }

    /** Limpia los tramos personalizados para volver al comportamiento estándar del método. */
    fun onClearCustomTimerSteps() {
        _uiState.update { it.copy(customTimerSteps = emptyList()) }
    }

    /** Sincroniza el tiempo objetivo (minutos/segundos) con la suma total de los tramos. */
    private fun syncCustomSteps(state: RecipeFormUiState, steps: List<CustomTimerStep>): RecipeFormUiState {
        if (steps.isEmpty()) return state.copy(customTimerSteps = emptyList())
        val total = steps.totalDurationSeconds()
        return state.copy(
            customTimerSteps = steps,
            targetMinutes = (total / 60).toString(),
            targetSeconds = (total % 60).toString()
        )
    }

    fun save(onSaved: (Long) -> Unit) {
        val state = _uiState.value
        val coffeeId = state.selectedCoffeeId
        val dIn = state.dosageIn.replace(',', '.').toDoubleOrNull()
        val dOut = state.dosageOut.replace(',', '.').toDoubleOrNull()

        val isPreGround = state.isSelectedCoffeePreGround
        val coffeeErr = if (coffeeId == null) "Selecciona un café" else null
        val dosageErr = if (dIn == null || dIn <= 0 || dOut == null || dOut <= 0) {
            "Introduce dosis y salida válidas (> 0)"
        } else null
        val grindErr = if (!isPreGround && state.grindSize.isBlank()) "Indica la molienda" else null

        if (coffeeErr != null || dosageErr != null || grindErr != null) {
            _uiState.update {
                it.copy(coffeeError = coffeeErr, dosageError = dosageErr, grindError = grindErr)
            }
            return
        }

        val mins = state.targetMinutes.toIntOrNull() ?: 0
        val secs = (state.targetSeconds.toIntOrNull() ?: 0).coerceIn(0, 59)
        val totalTime = (mins * 60 + secs).coerceAtLeast(1)
        val temp = (state.waterTemp.toIntOrNull() ?: state.method.defaultWaterTemp).coerceIn(1, 100)
        val bloom = state.bloomTime.toIntOrNull()?.takeIf { it > 0 }

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            try {
                val savedId = recipeRepository.saveRecipe(
                    Recipe(
                        id = state.id,
                        coffeeId = coffeeId!!,
                        method = state.method,
                        dosageIn = dIn!!,
                        dosageOut = dOut!!,
                        waterTemp = temp,
                        grindSize = if (isPreGround) "Premolido" else state.grindSize.trim(),
                        targetTime = totalTime,
                        bloomTime = if (state.method.supportsBloom) bloom else null,
                        notes = state.notes.trim().ifBlank { null },
                        isFavorite = state.isFavorite,
                        grinder = if (isPreGround) null else state.grinder.trim().ifBlank { null },
                        grindClicks = if (isPreGround) null else state.grindClicks.trim().ifBlank { null },
                        basketType = if (state.method.usesBasket) state.basketType.trim().ifBlank { null } else null,
                        customTimerSteps = if (state.method.usesTimer) state.customTimerSteps else emptyList()
                    )
                )
                _uiState.update { it.copy(isSaving = false) }
                onSaved(savedId)
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        coffeeError = "No se pudo guardar la receta. Verifica el café seleccionado."
                    )
                }
            }
        }
    }
}
