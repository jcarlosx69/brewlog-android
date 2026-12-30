package es.juancarlos.brewlog.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import es.juancarlos.brewlog.core.data.BackupImportMode
import es.juancarlos.brewlog.core.data.BackupImportResult
import es.juancarlos.brewlog.core.data.BackupManager
import es.juancarlos.brewlog.core.data.BackupPreview
import es.juancarlos.brewlog.core.data.CardColorStyle
import es.juancarlos.brewlog.core.data.GrinderProfile
import es.juancarlos.brewlog.core.data.ThemeMode
import es.juancarlos.brewlog.core.data.UserPreferences
import es.juancarlos.brewlog.core.data.UserPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: UserPreferencesRepository,
    private val backupManager: BackupManager
) : ViewModel() {

    val uiState: StateFlow<UserPreferences> = preferencesRepository.preferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserPreferences()
    )

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    fun setCardColorStyle(style: CardColorStyle) = viewModelScope.launch { preferencesRepository.setCardColorStyle(style) }
    fun setCompactCards(compact: Boolean) = viewModelScope.launch { preferencesRepository.setCompactCards(compact) }
    fun setQuickRecipesLimit(limit: Int) = viewModelScope.launch { preferencesRepository.setQuickRecipesLimit(limit) }
    fun setActiveCoffeesLimit(limit: Int) = viewModelScope.launch { preferencesRepository.setActiveCoffeesLimit(limit) }
    fun setRecentSessionsLimit(limit: Int) = viewModelScope.launch { preferencesRepository.setRecentSessionsLimit(limit) }
    fun setShowBaristaCard(show: Boolean) = viewModelScope.launch { preferencesRepository.setShowBaristaCard(show) }
    fun setShowRecentSessions(show: Boolean) = viewModelScope.launch { preferencesRepository.setShowRecentSessions(show) }
    fun setShowSplash(show: Boolean) = viewModelScope.launch { preferencesRepository.setShowSplash(show) }
    fun setTimerHapticsEnabled(enabled: Boolean) = viewModelScope.launch { preferencesRepository.setTimerHapticsEnabled(enabled) }
    fun setTimerSoundEnabled(enabled: Boolean) = viewModelScope.launch { preferencesRepository.setTimerSoundEnabled(enabled) }
    fun setNotificationsEnabled(enabled: Boolean) = viewModelScope.launch { preferencesRepository.setNotificationsEnabled(enabled) }
    fun setDefaultGrinder(grinder: String) = viewModelScope.launch { preferencesRepository.setDefaultGrinder(grinder) }
    fun addGrinder(profile: GrinderProfile) = viewModelScope.launch { preferencesRepository.addGrinder(profile, makeDefault = true) }
    fun removeGrinder(name: String) = viewModelScope.launch { preferencesRepository.removeGrinder(name) }
    fun setDefaultBasket(basket: String) = viewModelScope.launch { preferencesRepository.setDefaultBasket(basket) }
    fun resetDefaults() = viewModelScope.launch { preferencesRepository.resetDefaults() }

    fun exportBackupJson(onResult: (Result<String>) -> Unit) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { backupManager.exportToJson() }
            }
            onResult(result)
        }
    }

    fun exportSessionsCsv(onResult: (Result<String>) -> Unit) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { backupManager.exportSessionsToCsv() }
            }
            onResult(result)
        }
    }

    /** Valida un JSON de backup y devuelve el recuento previo antes de importar. */
    fun previewBackupJson(rawJson: String, onResult: (Result<BackupPreview>) -> Unit) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { backupManager.previewJson(rawJson) }
            }
            onResult(result)
        }
    }

    /** Importa un backup JSON usando el modo elegido (Fusionar o Reemplazar todo). */
    fun importBackupJson(
        rawJson: String,
        mode: BackupImportMode,
        onResult: (Result<BackupImportResult>) -> Unit
    ) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { backupManager.importFromJson(rawJson, mode) }
            }
            onResult(result)
        }
    }
}
