package es.juancarlos.brewlog.core.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import dagger.hilt.android.qualifiers.ApplicationContext
import es.juancarlos.brewlog.feature.recipe.domain.model.BrewMethod
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("pref_theme_mode")
        val CARD_COLOR_STYLE = stringPreferencesKey("pref_card_color_style")
        val COMPACT_CARDS = booleanPreferencesKey("pref_compact_cards")
        val QUICK_RECIPES_LIMIT = intPreferencesKey("pref_quick_recipes_limit")
        val ACTIVE_COFFEES_LIMIT = intPreferencesKey("pref_active_coffees_limit")
        val RECENT_SESSIONS_LIMIT = intPreferencesKey("pref_recent_sessions_limit")
        val SHOW_BARISTA_CARD = booleanPreferencesKey("pref_show_barista_card")
        val SHOW_RECENT_SESSIONS = booleanPreferencesKey("pref_show_recent_sessions")
        val SHOW_SPLASH = booleanPreferencesKey("pref_show_splash")
        val TIMER_HAPTICS = booleanPreferencesKey("pref_timer_haptics")
        val TIMER_SOUND = booleanPreferencesKey("pref_timer_sound")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("pref_notifications_enabled")
        val GRINDERS = stringPreferencesKey("pref_grinders_list")
        val DEFAULT_GRINDER = stringPreferencesKey("pref_default_grinder")
        val DEFAULT_BASKET = stringPreferencesKey("pref_default_basket")
        val USER_NAME = stringPreferencesKey("pref_user_name")
        val DAILY_CUPS = intPreferencesKey("pref_daily_cups")
        val AVG_DOSE_GRAMS = doublePreferencesKey("pref_avg_dose_grams")
        val FAVORITE_METHOD = stringPreferencesKey("pref_favorite_method")
        val FAVORITE_RECIPE_ID = longPreferencesKey("pref_favorite_recipe_id")
        val LOW_STOCK_ALERT_DAYS = intPreferencesKey("pref_low_stock_alert_days")
    }

    val preferences: Flow<UserPreferences> = context.brewLogDataStore.data.map { prefs ->
        val savedProfiles = prefs[Keys.GRINDERS]
            ?.split("|")
            ?.mapNotNull { GrinderProfile.deserialize(it) }
            ?.takeIf { it.isNotEmpty() }
            ?: EquipmentDefaults.grinderProfiles
        val savedDefault = prefs[Keys.DEFAULT_GRINDER]
            ?.let { name -> savedProfiles.firstOrNull { it.name.equals(name, ignoreCase = true) }?.name }
            ?: savedProfiles.first().name

        UserPreferences(
            themeMode = prefs[Keys.THEME_MODE]
                ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM,
            cardColorStyle = prefs[Keys.CARD_COLOR_STYLE]
                ?.let { runCatching { CardColorStyle.valueOf(it) }.getOrNull() }
                ?: CardColorStyle.PARCHMENT,
            compactCards = prefs[Keys.COMPACT_CARDS] ?: false,
            quickRecipesLimit = (prefs[Keys.QUICK_RECIPES_LIMIT] ?: 5).coerceIn(2, 10),
            activeCoffeesLimit = (prefs[Keys.ACTIVE_COFFEES_LIMIT] ?: 6).coerceIn(2, 12),
            recentSessionsLimit = (prefs[Keys.RECENT_SESSIONS_LIMIT] ?: 5).coerceIn(2, 10),
            showBaristaCard = prefs[Keys.SHOW_BARISTA_CARD] ?: true,
            showRecentSessions = prefs[Keys.SHOW_RECENT_SESSIONS] ?: true,
            showSplash = prefs[Keys.SHOW_SPLASH] ?: true,
            timerHapticsEnabled = prefs[Keys.TIMER_HAPTICS] ?: true,
            timerSoundEnabled = prefs[Keys.TIMER_SOUND] ?: false,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: false,
            grinderProfiles = savedProfiles,
            defaultGrinder = savedDefault,
            defaultBasket = prefs[Keys.DEFAULT_BASKET] ?: "Doble",
            userName = prefs[Keys.USER_NAME] ?: "",
            dailyCups = (prefs[Keys.DAILY_CUPS] ?: 2).coerceIn(1, 10),
            averageDoseGrams = (prefs[Keys.AVG_DOSE_GRAMS] ?: 16.0).coerceIn(8.0, 30.0),
            favoriteMethod = prefs[Keys.FAVORITE_METHOD]
                ?.let { runCatching { BrewMethod.valueOf(it) }.getOrNull() }
                ?: BrewMethod.ESPRESSO,
            favoriteRecipeId = prefs[Keys.FAVORITE_RECIPE_ID]?.takeIf { it > 0L },
            lowStockAlertDays = (prefs[Keys.LOW_STOCK_ALERT_DAYS] ?: 5).coerceIn(1, 14)
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.brewLogDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setCardColorStyle(style: CardColorStyle) {
        context.brewLogDataStore.edit { it[Keys.CARD_COLOR_STYLE] = style.name }
    }

    suspend fun setCompactCards(compact: Boolean) {
        context.brewLogDataStore.edit { it[Keys.COMPACT_CARDS] = compact }
    }

    suspend fun setQuickRecipesLimit(limit: Int) {
        context.brewLogDataStore.edit { it[Keys.QUICK_RECIPES_LIMIT] = limit.coerceIn(2, 10) }
    }

    suspend fun setActiveCoffeesLimit(limit: Int) {
        context.brewLogDataStore.edit { it[Keys.ACTIVE_COFFEES_LIMIT] = limit.coerceIn(2, 12) }
    }

    suspend fun setRecentSessionsLimit(limit: Int) {
        context.brewLogDataStore.edit { it[Keys.RECENT_SESSIONS_LIMIT] = limit.coerceIn(2, 10) }
    }

    suspend fun setShowBaristaCard(show: Boolean) {
        context.brewLogDataStore.edit { it[Keys.SHOW_BARISTA_CARD] = show }
    }

    suspend fun setShowRecentSessions(show: Boolean) {
        context.brewLogDataStore.edit { it[Keys.SHOW_RECENT_SESSIONS] = show }
    }

    suspend fun setShowSplash(show: Boolean) {
        context.brewLogDataStore.edit { it[Keys.SHOW_SPLASH] = show }
    }

    suspend fun setTimerHapticsEnabled(enabled: Boolean) {
        context.brewLogDataStore.edit { it[Keys.TIMER_HAPTICS] = enabled }
    }

    suspend fun setTimerSoundEnabled(enabled: Boolean) {
        context.brewLogDataStore.edit { it[Keys.TIMER_SOUND] = enabled }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.brewLogDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setDefaultGrinder(grinder: String) {
        val clean = grinder.trim().replace("|", "").replace(";", "")
        if (clean.isBlank()) return
        context.brewLogDataStore.edit { prefs ->
            val current = prefs[Keys.GRINDERS]
                ?.split("|")
                ?.mapNotNull { GrinderProfile.deserialize(it) }
                ?.takeIf { it.isNotEmpty() }
                ?: EquipmentDefaults.grinderProfiles
            if (current.none { it.name.equals(clean, ignoreCase = true) }) {
                val updated = current + GrinderProfile(name = clean)
                prefs[Keys.GRINDERS] = updated.joinToString("|") { it.serialize() }
            }
            prefs[Keys.DEFAULT_GRINDER] = clean
        }
    }

    suspend fun addGrinder(
        profile: GrinderProfile,
        makeDefault: Boolean = true
    ) {
        val cleanName = profile.name.trim().replace("|", "").replace(";", "")
        if (cleanName.isBlank()) return
        val cleanProfile = profile.copy(name = cleanName)
        context.brewLogDataStore.edit { prefs ->
            val current = prefs[Keys.GRINDERS]
                ?.split("|")
                ?.mapNotNull { GrinderProfile.deserialize(it) }
                ?.takeIf { it.isNotEmpty() }
                ?: EquipmentDefaults.grinderProfiles
            val updated = if (current.any { it.name.equals(cleanName, ignoreCase = true) }) {
                current.map { if (it.name.equals(cleanName, ignoreCase = true)) cleanProfile else it }
            } else {
                current + cleanProfile
            }
            prefs[Keys.GRINDERS] = updated.joinToString("|") { it.serialize() }
            if (makeDefault) {
                prefs[Keys.DEFAULT_GRINDER] = cleanName
            }
        }
    }

    suspend fun removeGrinder(name: String) {
        context.brewLogDataStore.edit { prefs ->
            val current = prefs[Keys.GRINDERS]
                ?.split("|")
                ?.mapNotNull { GrinderProfile.deserialize(it) }
                ?.takeIf { it.isNotEmpty() }
                ?: EquipmentDefaults.grinderProfiles
            val updated = current.filterNot { it.name.equals(name, ignoreCase = true) }
            if (updated.isEmpty()) return@edit
            prefs[Keys.GRINDERS] = updated.joinToString("|") { it.serialize() }
            val currentDefault = prefs[Keys.DEFAULT_GRINDER]
            if (currentDefault == null || currentDefault.equals(name, ignoreCase = true)) {
                prefs[Keys.DEFAULT_GRINDER] = updated.first().name
            }
        }
    }

    suspend fun setDefaultBasket(basket: String) {
        context.brewLogDataStore.edit { it[Keys.DEFAULT_BASKET] = basket }
    }

    suspend fun setUserName(name: String) {
        context.brewLogDataStore.edit { it[Keys.USER_NAME] = name.trim() }
    }

    suspend fun setDailyCups(cups: Int) {
        context.brewLogDataStore.edit { it[Keys.DAILY_CUPS] = cups.coerceIn(1, 10) }
    }

    suspend fun setAverageDoseGrams(grams: Double) {
        context.brewLogDataStore.edit { it[Keys.AVG_DOSE_GRAMS] = grams.coerceIn(8.0, 30.0) }
    }

    suspend fun setFavoriteMethod(method: BrewMethod) {
        context.brewLogDataStore.edit { it[Keys.FAVORITE_METHOD] = method.name }
    }

    suspend fun setFavoriteRecipeId(recipeId: Long?) {
        context.brewLogDataStore.edit { prefs ->
            if (recipeId == null || recipeId <= 0L) {
                prefs.remove(Keys.FAVORITE_RECIPE_ID)
            } else {
                prefs[Keys.FAVORITE_RECIPE_ID] = recipeId
            }
        }
    }

    suspend fun setLowStockAlertDays(days: Int) {
        context.brewLogDataStore.edit { it[Keys.LOW_STOCK_ALERT_DAYS] = days.coerceIn(1, 14) }
    }

    suspend fun resetDefaults() {
        context.brewLogDataStore.edit { prefs ->
            prefs.remove(Keys.THEME_MODE)
            prefs.remove(Keys.CARD_COLOR_STYLE)
            prefs.remove(Keys.COMPACT_CARDS)
            prefs.remove(Keys.QUICK_RECIPES_LIMIT)
            prefs.remove(Keys.ACTIVE_COFFEES_LIMIT)
            prefs.remove(Keys.RECENT_SESSIONS_LIMIT)
            prefs.remove(Keys.SHOW_BARISTA_CARD)
            prefs.remove(Keys.SHOW_RECENT_SESSIONS)
            prefs.remove(Keys.SHOW_SPLASH)
            prefs.remove(Keys.TIMER_HAPTICS)
            prefs.remove(Keys.TIMER_SOUND)
            prefs.remove(Keys.GRINDERS)
            prefs.remove(Keys.DEFAULT_GRINDER)
            prefs.remove(Keys.DEFAULT_BASKET)
        }
    }
}
