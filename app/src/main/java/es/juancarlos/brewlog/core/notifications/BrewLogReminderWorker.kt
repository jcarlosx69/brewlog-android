package es.juancarlos.brewlog.core.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import es.juancarlos.brewlog.core.data.UserPreferencesRepository
import es.juancarlos.brewlog.feature.coffee.domain.repository.CoffeeRepository
import kotlinx.coroutines.flow.first
import kotlin.math.roundToInt

/**
 * Punto de entrada Hilt para acceder a repositorios singleton desde los Workers de WorkManager.
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface BrewLogWorkerEntryPoint {
    fun coffeeRepository(): CoffeeRepository
    fun userPreferencesRepository(): UserPreferencesRepository
}

/**
 * Worker periódico diario que revisa dos hitos útiles para el usuario:
 * 1. Cafés activos que acaban de alcanzar su punto óptimo de reposo tras el tueste.
 * 2. Reserva total de café por debajo del umbral de días configurado en el perfil.
 */
class BrewLogReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val entryPoint = EntryPointAccessors.fromApplication(
            applicationContext,
            BrewLogWorkerEntryPoint::class.java
        )
        val prefs = entryPoint.userPreferencesRepository().preferences.first()
        if (!prefs.notificationsEnabled) return Result.success()

        val activeCoffees = entryPoint.coffeeRepository().getAllActiveCoffees().first()
        if (activeCoffees.isEmpty()) return Result.success()

        // 1. Avisar si algún café acaba de alcanzar hoy su reposo ideal
        val justRested = activeCoffees.filter { coffee ->
            coffee.restDaysIdeal > 0 && coffee.daysSinceRoast == coffee.restDaysIdeal.toLong()
        }
        if (justRested.isNotEmpty()) {
            val names = justRested.joinToString(", ") { it.name }
            BrewLogNotificationHelper.showNotification(
                context = applicationContext,
                notificationId = 1001,
                title = "☕ ¡Café listo tras el reposo!",
                body = "$names ha alcanzado sus días ideales de desgasificación. ¡Hora de abrir la bolsa!"
            )
        }

        // 2. Avisar si la reserva total activa está por debajo del umbral de días configurado
        val totalStockGrams = activeCoffees.sumOf { it.remainingWeightGrams.coerceAtLeast(0.0) }
        val dailyGrams = prefs.dailyGramsEstimate
        if (dailyGrams > 0.0) {
            val daysLeft = (totalStockGrams / dailyGrams).toInt()
            if (daysLeft <= prefs.lowStockAlertDays) {
                BrewLogNotificationHelper.showNotification(
                    context = applicationContext,
                    notificationId = 1002,
                    title = "📦 Reserva de café baja",
                    body = "Te quedan ${totalStockGrams.roundToInt()} g activos (~$daysLeft días al ritmo de ${prefs.dailyCups} cafés/día)."
                )
            }
        }

        return Result.success()
    }
}
