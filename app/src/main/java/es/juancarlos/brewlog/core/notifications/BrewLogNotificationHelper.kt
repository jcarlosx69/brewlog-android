package es.juancarlos.brewlog.core.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import es.juancarlos.brewlog.MainActivity
import es.juancarlos.brewlog.R
import java.util.concurrent.TimeUnit

/**
 * Centraliza la creación del canal de notificaciones, la emisión de avisos locales
 * y la programación de trabajos con WorkManager (reposo de café, stock bajo y Cold Brew).
 */
object BrewLogNotificationHelper {

    const val CHANNEL_ID = "brewlog_reminders"
    private const val DAILY_WORK_NAME = "brewlog_daily_coffee_reminders"
    private const val COLD_BREW_WORK_PREFIX = "brewlog_cold_brew_"

    /** Crea el canal de notificaciones en Android 8+ (idempotente). */
    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Recordatorios de café BrewLog",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Avisos de reposo óptimo del tueste, reserva baja y fin de maceración en Cold Brew."
        }
        manager.createNotificationChannel(channel)
    }

    /** Comprueba si la app tiene permiso para mostrar notificaciones. */
    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    /** Muestra una notificación local que al tocarla abre BrewLog. */
    fun showNotification(
        context: Context,
        notificationId: Int,
        title: String,
        body: String
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (_: SecurityException) {
            // Permiso revocado en tiempo de ejecución; se ignora sin interrumpir al usuario
        }
    }

    /** Programa la comprobación periódica diaria (reposo óptimo y reserva baja). */
    fun scheduleDailyReminders(context: Context) {
        ensureChannel(context)
        val request = PeriodicWorkRequestBuilder<BrewLogReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(1, TimeUnit.HOURS)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            DAILY_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    /** Cancela los recordatorios periódicos diarios. */
    fun cancelDailyReminders(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(DAILY_WORK_NAME)
    }

    /**
     * Programa una notificación única cuando finalice la maceración de un Cold Brew.
     *
     * @param recipeId ID de la receta (para evitar duplicar avisos del mismo Cold Brew).
     * @param coffeeName Nombre del café en maceración.
     * @param delaySeconds Duración de la maceración en segundos (mínimo 60 s).
     * @param durationLabel Texto legible de la duración (ej. "14h 0m").
     */
    fun scheduleColdBrewReady(
        context: Context,
        recipeId: Long,
        coffeeName: String,
        delaySeconds: Int,
        durationLabel: String
    ) {
        ensureChannel(context)
        val safeSeconds = delaySeconds.coerceAtLeast(60).toLong()
        val input = Data.Builder()
            .putString(ColdBrewReadyWorker.KEY_COFFEE_NAME, coffeeName)
            .putString(ColdBrewReadyWorker.KEY_DURATION_LABEL, durationLabel)
            .build()

        val request = OneTimeWorkRequestBuilder<ColdBrewReadyWorker>()
            .setInitialDelay(safeSeconds, TimeUnit.SECONDS)
            .setInputData(input)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "$COLD_BREW_WORK_PREFIX$recipeId",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
}
