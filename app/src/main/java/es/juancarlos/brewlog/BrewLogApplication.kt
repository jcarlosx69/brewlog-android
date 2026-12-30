package es.juancarlos.brewlog

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import es.juancarlos.brewlog.core.data.UserPreferencesRepository
import es.juancarlos.brewlog.core.notifications.BrewLogNotificationHelper
import es.juancarlos.brewlog.core.widget.BrewLogStockWidgetProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Clase Application de BrewLog.
 * Inicializa el canal de notificaciones, programa recordatorios diarios si el usuario
 * los tiene activados y sincroniza el widget de escritorio.
 */
@HiltAndroidApp
class BrewLogApplication : Application() {

    @Inject
    lateinit var userPreferencesRepository: UserPreferencesRepository

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        BrewLogNotificationHelper.ensureChannel(this)
        appScope.launch {
            val prefs = userPreferencesRepository.preferences.first()
            if (prefs.notificationsEnabled) {
                BrewLogNotificationHelper.scheduleDailyReminders(this@BrewLogApplication)
            }
            BrewLogStockWidgetProvider.requestUpdate(this@BrewLogApplication)
        }
    }
}
