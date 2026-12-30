package es.juancarlos.brewlog.core.data

import androidx.compose.ui.graphics.Color
import es.juancarlos.brewlog.feature.recipe.domain.model.BrewMethod

enum class ThemeMode(val displayName: String) {
    SYSTEM("Sistema"),
    LIGHT("Claro"),
    DARK("Oscuro")
}

enum class CardColorStyle(
    val displayName: String,
    val lightContainer: Color,
    val darkContainer: Color,
    val swatchColor: Color,
    val useBorder: Boolean = false
) {
    PARCHMENT(
        displayName = "Pergamino",
        lightContainer = Color(0xFFF5EFE8),
        darkContainer = Color(0xFF1E1815),
        swatchColor = Color(0xFFE7D8C9)
    ),
    CREMA(
        displayName = "Crema",
        lightContainer = Color(0xFFF5E6D8),
        darkContainer = Color(0xFF2B201A),
        swatchColor = Color(0xFFD9B291)
    ),
    COPPER(
        displayName = "Cobre",
        lightContainer = Color(0xFFFBE5D4),
        darkContainer = Color(0xFF332117),
        swatchColor = Color(0xFFC97B4B)
    ),
    BOTANICAL(
        displayName = "Botánico",
        lightContainer = Color(0xFFE7F2EB),
        darkContainer = Color(0xFF1C2821),
        swatchColor = Color(0xFF5D8A6E)
    ),
    SLATE(
        displayName = "Pizarra",
        lightContainer = Color(0xFFECEFF1),
        darkContainer = Color(0xFF202428),
        swatchColor = Color(0xFF788692)
    ),
    HIGH_CONTRAST(
        displayName = "Contraste",
        lightContainer = Color(0xFFFFFFFF),
        darkContainer = Color(0xFF120E0C),
        swatchColor = Color(0xFF4E2A1E),
        useBorder = true
    )
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val cardColorStyle: CardColorStyle = CardColorStyle.PARCHMENT,
    val compactCards: Boolean = false,
    val quickRecipesLimit: Int = 5,
    val activeCoffeesLimit: Int = 6,
    val recentSessionsLimit: Int = 5,
    val showBaristaCard: Boolean = true,
    val showRecentSessions: Boolean = true,
    val showSplash: Boolean = true,
    val timerHapticsEnabled: Boolean = true,
    val timerSoundEnabled: Boolean = false,
    /** Activa los recordatorios diarios de reposo óptimo y reserva baja. */
    val notificationsEnabled: Boolean = false,
    val grinderProfiles: List<GrinderProfile> = EquipmentDefaults.grinderProfiles,
    val defaultGrinder: String = EquipmentDefaults.grinderProfiles.first().name,
    val defaultBasket: String = "Doble",
    // Perfil de usuario
    val userName: String = "",
    val dailyCups: Int = 2,
    val averageDoseGrams: Double = 16.0,
    val favoriteMethod: BrewMethod = BrewMethod.ESPRESSO,
    val favoriteRecipeId: Long? = null,
    val lowStockAlertDays: Int = 5
) {
    val grinders: List<String>
        get() = grinderProfiles.map { it.name }

    val defaultGrinderProfile: GrinderProfile
        get() = grinderProfiles.firstOrNull { it.name.equals(defaultGrinder, ignoreCase = true) }
            ?: grinderProfiles.first()

    val dailyGramsEstimate: Double
        get() = dailyCups * averageDoseGrams
}
