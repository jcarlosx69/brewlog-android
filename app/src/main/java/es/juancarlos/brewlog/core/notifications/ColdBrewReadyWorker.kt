package es.juancarlos.brewlog.core.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

/**
 * Worker único que avisa al usuario cuando termina el tiempo de maceración
 * de una receta de Cold Brew en nevera.
 */
class ColdBrewReadyWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val coffeeName = inputData.getString(KEY_COFFEE_NAME).orEmpty().ifBlank { "tu café" }
        val duration = inputData.getString(KEY_DURATION_LABEL).orEmpty()
        val durationPart = if (duration.isNotBlank()) " ($duration)" else ""

        BrewLogNotificationHelper.showNotification(
            context = applicationContext,
            notificationId = 2001,
            title = "🧊 ¡Tu Cold Brew está listo!",
            body = "$coffeeName ha terminado su maceración$durationPart. Ya puedes filtrarlo y registrarlo en BrewLog."
        )
        return Result.success()
    }

    companion object {
        const val KEY_COFFEE_NAME = "coffee_name"
        const val KEY_DURATION_LABEL = "duration_label"
    }
}
