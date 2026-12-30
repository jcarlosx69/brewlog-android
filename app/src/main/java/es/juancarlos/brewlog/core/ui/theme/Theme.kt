package es.juancarlos.brewlog.core.ui.theme

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import es.juancarlos.brewlog.core.data.ThemeMode
import es.juancarlos.brewlog.core.data.UserPreferences

val LocalUserPreferences = staticCompositionLocalOf { UserPreferences() }
val LocalIsDarkTheme = staticCompositionLocalOf { false }

private val DarkColorScheme = darkColorScheme(
    primary = CremaPrimaryDark,
    onPrimary = OnCremaPrimaryDark,
    primaryContainer = EspressoContainerDark,
    onPrimaryContainer = OnEspressoContainerDark,
    secondary = CaramelSecondaryDark,
    onSecondary = OnCaramelSecondaryDark,
    secondaryContainer = CaramelContainerDark,
    onSecondaryContainer = OnCaramelContainerDark,
    tertiary = BotanicalTertiaryDark,
    onTertiary = OnBotanicalTertiaryDark,
    tertiaryContainer = BotanicalContainerDark,
    onTertiaryContainer = OnBotanicalContainerDark,
    background = DeepRoastBackground,
    onBackground = OnDeepRoast,
    surface = DeepRoastSurface,
    onSurface = OnDeepRoast,
    surfaceVariant = DeepRoastSurfaceVariant,
    onSurfaceVariant = OnDeepRoastSurfaceVariant,
    outline = DeepRoastOutline,
    outlineVariant = DeepRoastOutlineVariant,
    surfaceContainerLow = DeepRoastContainerLow,
    surfaceContainer = DeepRoastContainer,
    surfaceContainerHigh = DeepRoastContainerHigh
)

private val LightColorScheme = lightColorScheme(
    primary = EspressoPrimary,
    onPrimary = OnEspressoPrimary,
    primaryContainer = EspressoContainer,
    onPrimaryContainer = OnEspressoContainer,
    secondary = CaramelSecondary,
    onSecondary = OnCaramelSecondary,
    secondaryContainer = CaramelContainer,
    onSecondaryContainer = OnCaramelContainer,
    tertiary = BotanicalTertiary,
    onTertiary = OnBotanicalTertiary,
    tertiaryContainer = BotanicalContainer,
    onTertiaryContainer = OnBotanicalContainer,
    background = ParchmentBackground,
    onBackground = OnParchment,
    surface = WarmSurface,
    onSurface = OnParchment,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = OnWarmSurfaceVariant,
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant,
    surfaceContainerLow = WarmSurfaceContainerLow,
    surfaceContainer = WarmSurfaceContainer,
    surfaceContainerHigh = WarmSurfaceContainerHigh
)

@Composable
fun brewCardColors(): CardColors {
    val style = LocalUserPreferences.current.cardColorStyle
    val isDark = LocalIsDarkTheme.current
    val container = if (isDark) style.darkContainer else style.lightContainer
    return CardDefaults.cardColors(containerColor = container)
}

@Composable
fun brewCardBorder(): BorderStroke? {
    val style = LocalUserPreferences.current.cardColorStyle
    return if (style.useBorder) {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    } else null
}

@Composable
fun brewCardPadding(): Dp {
    return if (LocalUserPreferences.current.compactCards) 10.dp else 14.dp
}

@Composable
fun BrewLogTheme(
    userPreferences: UserPreferences = UserPreferences(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (userPreferences.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    CompositionLocalProvider(
        LocalUserPreferences provides userPreferences,
        LocalIsDarkTheme provides darkTheme
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
