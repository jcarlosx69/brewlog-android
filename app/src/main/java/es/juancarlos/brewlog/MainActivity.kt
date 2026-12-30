package es.juancarlos.brewlog

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import es.juancarlos.brewlog.core.data.UserPreferencesRepository
import es.juancarlos.brewlog.core.navigation.BrewLogApp
import es.juancarlos.brewlog.core.ui.theme.BrewLogTheme
import es.juancarlos.brewlog.core.widget.BrewLogStockWidgetProvider
import es.juancarlos.brewlog.feature.recipe.domain.repository.RecipeRepository
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var userPreferencesRepository: UserPreferencesRepository

    @Inject
    lateinit var recipeRepository: RecipeRepository

    /** Acción pendiente recibida desde un acceso directo o desde el widget de escritorio. */
    private val pendingShortcutAction = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingShortcutAction.value = intent?.getStringExtra(EXTRA_SHORTCUT_ACTION)
        enableEdgeToEdge()
        setContent {
            val prefs by userPreferencesRepository.preferences.collectAsStateWithLifecycle(initialValue = null)
            val recipes by recipeRepository.getAllRecipes().collectAsStateWithLifecycle(initialValue = emptyList())
            val currentPrefs = prefs
            if (currentPrefs == null) {
                // Fondo oscuro tostado mientras DataStore lee las preferencias (evita saltos visuales)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF1A0D07))
                )
            } else {
                val action = pendingShortcutAction.value
                val targetFavRecipeId = currentPrefs.favoriteRecipeId?.takeIf { favId ->
                    recipes.any { it.id == favId }
                } ?: recipes.firstOrNull { it.isFavorite }?.id ?: recipes.firstOrNull()?.id

                BrewLogTheme(userPreferences = currentPrefs) {
                    BrewLogApp(
                        showSplashOnStart = currentPrefs.showSplash && action == null,
                        shortcutAction = action,
                        favoriteRecipeId = targetFavRecipeId,
                        onConsumeShortcutAction = { pendingShortcutAction.value = null }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val action = intent.getStringExtra(EXTRA_SHORTCUT_ACTION)
        if (!action.isNullOrBlank()) {
            pendingShortcutAction.value = action
        }
    }

    override fun onStop() {
        super.onStop()
        // Mantiene sincronizado el widget de escritorio al salir de la app
        BrewLogStockWidgetProvider.requestUpdate(this)
    }

    companion object {
        const val EXTRA_SHORTCUT_ACTION = "shortcut_action"
        const val SHORTCUT_BREW_FAVORITE = "brew_favorite"
        const val SHORTCUT_ADD_COFFEE = "add_coffee"
        const val SHORTCUT_FLAVOR_WHEEL = "flavor_wheel"
    }
}
