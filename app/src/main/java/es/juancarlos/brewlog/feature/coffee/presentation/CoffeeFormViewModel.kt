package es.juancarlos.brewlog.feature.coffee.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import es.juancarlos.brewlog.feature.coffee.domain.model.Coffee
import es.juancarlos.brewlog.feature.coffee.domain.model.CoffeeFormat
import es.juancarlos.brewlog.feature.coffee.domain.model.ProcessType
import es.juancarlos.brewlog.feature.coffee.domain.repository.CoffeeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class CoffeeFormUiState(
    val id: Long = 0L,
    val name: String = "",
    val roaster: String = "",
    val origin: String = "",
    val country: String = "",
    val process: ProcessType = ProcessType.WASHED,
    val format: CoffeeFormat = CoffeeFormat.WHOLE_BEAN,
    val roastDate: LocalDate = LocalDate.now(),
    val restDaysIdeal: String = "10",
    val initialWeightGrams: String = "250",
    val remainingWeightGrams: String = "250",
    /** Precio opcional de la bolsa en euros (texto editable). */
    val bagPriceEur: String = "",
    val photoPath: String? = null,
    val tasterNotes: String = "",
    val isActive: Boolean = true,
    val nameError: String? = null,
    val roasterError: String? = null,
    val countryError: String? = null,
    val isEditing: Boolean = false,
    val isSaving: Boolean = false
)

@HiltViewModel
class CoffeeFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val coffeeRepository: CoffeeRepository
) : ViewModel() {

    private val editingId: Long? = savedStateHandle.get<Long>("coffeeId")?.takeIf { it > 0L }

    private val _uiState = MutableStateFlow(CoffeeFormUiState(isEditing = editingId != null))
    val uiState: StateFlow<CoffeeFormUiState> = _uiState.asStateFlow()

    init {
        if (editingId != null) {
            viewModelScope.launch {
                val existing = coffeeRepository.getCoffeeById(editingId).firstOrNull()
                if (existing != null) {
                    _uiState.update {
                        it.copy(
                            id = existing.id,
                            name = existing.name,
                            roaster = existing.roaster,
                            origin = existing.origin,
                            country = existing.country,
                            process = existing.process,
                            format = existing.format,
                            roastDate = existing.roastDate,
                            restDaysIdeal = existing.restDaysIdeal.toString(),
                            initialWeightGrams = existing.initialWeightGrams.toInt().toString(),
                            remainingWeightGrams = existing.remainingWeightGrams.toInt().toString(),
                            bagPriceEur = existing.bagPriceEur?.let {
                                if (it % 1.0 == 0.0) it.toInt().toString() else String.format(java.util.Locale.US, "%.2f", it)
                            }.orEmpty(),
                            photoPath = existing.photoPath,
                            tasterNotes = existing.tasterNotes.orEmpty(),
                            isActive = existing.isActive,
                            isEditing = true
                        )
                    }
                }
            }
        }
    }

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value, nameError = null) }
    fun onRoasterChange(value: String) = _uiState.update { it.copy(roaster = value, roasterError = null) }
    fun onOriginChange(value: String) = _uiState.update { it.copy(origin = value) }
    fun onCountryChange(value: String) = _uiState.update { it.copy(country = value, countryError = null) }
    fun onProcessChange(value: ProcessType) = _uiState.update { it.copy(process = value) }
    fun onFormatChange(value: CoffeeFormat) = _uiState.update { it.copy(format = value) }
    fun onRoastDateChange(value: LocalDate) = _uiState.update { it.copy(roastDate = value) }
    fun onRestDaysChange(value: String) {
        if (value.all { it.isDigit() } && value.length <= 3) {
            _uiState.update { it.copy(restDaysIdeal = value) }
        }
    }
    fun onInitialWeightChange(value: String) {
        if (value.all { it.isDigit() } && value.length <= 5) {
            _uiState.update { state ->
                state.copy(
                    initialWeightGrams = value,
                    remainingWeightGrams = if (!state.isEditing) value else state.remainingWeightGrams
                )
            }
        }
    }
    fun onRemainingWeightChange(value: String) {
        if (value.all { it.isDigit() } && value.length <= 5) {
            _uiState.update { it.copy(remainingWeightGrams = value) }
        }
    }
    /** Actualiza el precio opcional de la bolsa (permite decimales con '.' o ','). */
    fun onBagPriceChange(value: String) {
        if (value.length <= 7 && value.all { it.isDigit() || it == '.' || it == ',' }) {
            _uiState.update { it.copy(bagPriceEur = value) }
        }
    }
    fun onPhotoPathChange(value: String?) = _uiState.update { it.copy(photoPath = value) }
    fun onTasterNotesChange(value: String) = _uiState.update { it.copy(tasterNotes = value) }

    fun save(onSaved: (Long) -> Unit) {
        val state = _uiState.value
        val nameErr = if (state.name.isBlank()) "Introduce el nombre del café" else null
        val roasterErr = if (state.roaster.isBlank()) "Introduce el tostador" else null
        val countryErr = if (state.country.isBlank()) "Introduce el país de origen" else null

        if (nameErr != null || roasterErr != null || countryErr != null) {
            _uiState.update {
                it.copy(nameError = nameErr, roasterError = roasterErr, countryError = countryErr)
            }
            return
        }

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            try {
                val savedId = coffeeRepository.saveCoffee(
                    Coffee(
                        id = state.id,
                        name = state.name.trim(),
                        roaster = state.roaster.trim(),
                        origin = state.origin.trim().ifBlank { state.country.trim() },
                        country = state.country.trim(),
                        process = state.process,
                        format = state.format,
                        roastDate = state.roastDate,
                        restDaysIdeal = state.restDaysIdeal.toIntOrNull()?.coerceIn(0, 90) ?: 10,
                        initialWeightGrams = (state.initialWeightGrams.toDoubleOrNull() ?: 250.0).coerceAtLeast(10.0),
                        remainingWeightGrams = (state.remainingWeightGrams.toDoubleOrNull()
                            ?: state.initialWeightGrams.toDoubleOrNull()
                            ?: 250.0).coerceAtLeast(0.0),
                        bagPriceEur = state.bagPriceEur.replace(',', '.').toDoubleOrNull()?.takeIf { it > 0.0 },
                        photoPath = state.photoPath,
                        tasterNotes = state.tasterNotes.trim().ifBlank { null },
                        isActive = state.isActive
                    )
                )
                _uiState.update { it.copy(isSaving = false) }
                onSaved(savedId)
            } catch (_: Exception) {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }
}
