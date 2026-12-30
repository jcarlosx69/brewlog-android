package es.juancarlos.brewlog.core.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import es.juancarlos.brewlog.MainActivity
import es.juancarlos.brewlog.R
import es.juancarlos.brewlog.core.data.UserPreferencesRepository
import es.juancarlos.brewlog.feature.coffee.domain.repository.CoffeeRepository
import es.juancarlos.brewlog.feature.recipe.domain.repository.RecipeRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Punto de entrada Hilt para leer el stock activo y la receta favorita desde el widget.
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface BrewLogWidgetEntryPoint {
    fun coffeeRepository(): CoffeeRepository
    fun recipeRepository(): RecipeRepository
    fun userPreferencesRepository(): UserPreferencesRepository
}

/**
 * Widget de escritorio de BrewLog.
 * Muestra la reserva total de café (gramos y autonomía estimada en días), el café con menos stock
 * y un botón directo para iniciar el temporizador de la receta favorita.
 */
class BrewLogStockWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                updateWidgets(context, appWidgetManager, appWidgetIds)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {

        /** Solicita el refresco de todas las instancias activas del widget. */
        fun requestUpdate(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, BrewLogStockWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isEmpty()) return
            val intent = Intent(context, BrewLogStockWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            }
            context.sendBroadcast(intent)
        }

        private suspend fun updateWidgets(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            val entryPoint = EntryPointAccessors.fromApplication(
                context.applicationContext,
                BrewLogWidgetEntryPoint::class.java
            )
            val prefs = entryPoint.userPreferencesRepository().preferences.first()
            val activeCoffees = entryPoint.coffeeRepository().getAllActiveCoffees().first()
            val recipes = entryPoint.recipeRepository().getAllRecipes().first()

            val totalGrams = activeCoffees.sumOf { it.remainingWeightGrams.coerceAtLeast(0.0) }
            val daysLeft = if (prefs.dailyGramsEstimate > 0.0) {
                (totalGrams / prefs.dailyGramsEstimate).toInt()
            } else 0
            val lowestCoffee = activeCoffees.minByOrNull { it.remainingWeightGrams }

            val favoriteRecipe = prefs.favoriteRecipeId?.let { favId ->
                recipes.firstOrNull { it.id == favId }
            } ?: recipes.firstOrNull { it.isFavorite } ?: recipes.firstOrNull()
            val favCoffeeName = favoriteRecipe?.let { r ->
                activeCoffees.firstOrNull { it.id == r.coffeeId }?.name
            }

            val stockMainText = if (activeCoffees.isEmpty()) {
                "Sin cafés activos"
            } else {
                "Reserva: ${totalGrams.roundToInt()} g (~$daysLeft días)"
            }
            val stockSubText = when {
                lowestCoffee == null -> "Añade un café en rotación"
                daysLeft <= prefs.lowStockAlertDays ->
                    "⚠ Stock bajo · ${lowestCoffee.name}: ${lowestCoffee.remainingWeightGrams.roundToInt()} g"
                else ->
                    "${activeCoffees.size} cafés · menor: ${lowestCoffee.name} (${lowestCoffee.remainingWeightGrams.roundToInt()} g)"
            }
            val favText = if (favoriteRecipe != null) {
                val label = favCoffeeName ?: favoriteRecipe.method.shortName
                "★ $label · ${favoriteRecipe.method.shortName}"
            } else {
                "Crea tu primera receta"
            }

            // Intent para abrir la app normal al tocar la tarjeta
            val openAppIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openAppPending = PendingIntent.getActivity(
                context,
                3001,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Intent para abrir directamente la receta favorita al tocar "Preparar"
            val brewFavIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(MainActivity.EXTRA_SHORTCUT_ACTION, MainActivity.SHORTCUT_BREW_FAVORITE)
            }
            val brewFavPending = PendingIntent.getActivity(
                context,
                3002,
                brewFavIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            for (appWidgetId in appWidgetIds) {
                val views = RemoteViews(context.packageName, R.layout.widget_brewlog_stock).apply {
                    setTextViewText(R.id.widget_stock_main, stockMainText)
                    setTextViewText(R.id.widget_stock_sub, stockSubText)
                    setTextViewText(R.id.widget_fav_recipe, favText)
                    setOnClickPendingIntent(R.id.widget_root, openAppPending)
                    setOnClickPendingIntent(R.id.widget_btn_brew, brewFavPending)
                }
                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        }
    }
}
