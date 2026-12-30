package es.juancarlos.brewlog.feature.recipe.domain.model

import java.util.Locale

/**
 * Modelo de dominio de una receta de café.
 * Incluye parámetros de preparación, molinillo y, opcionalmente, una secuencia
 * de tramos personalizados ([customTimerSteps]) de pausa y continuación.
 */
data class Recipe(
    val id: Long = 0,
    val coffeeId: Long,
    val method: BrewMethod,
    val dosageIn: Double,
    val dosageOut: Double,
    val waterTemp: Int,
    val grindSize: String,
    val targetTime: Int,
    val bloomTime: Int? = null,
    val notes: String? = null,
    val isFavorite: Boolean = false,
    val grinder: String? = null,
    val grindClicks: String? = null,
    val basketType: String? = null,
    val customTimerSteps: List<CustomTimerStep> = emptyList()
) {
    /** Ratio calculado a partir de dosis entrada/salida. */
    val ratio: Double
        get() = if (dosageIn > 0) dosageOut / dosageIn else 0.0

    /** Representación legible del ratio (ej. "1:2.0" o "1:16.7"). */
    val ratioFormatted: String
        get() = "1:${String.format(Locale.US, "%.1f", ratio)}"

    /** Tiempo objetivo formateado en mm:ss o Xh Ym si supera la hora. */
    val formattedTargetTime: String
        get() = formatDurationSeconds(targetTime)

    /** Indica si esta receta tiene fases personalizadas activas y aplicables al método. */
    val hasCustomTimer: Boolean
        get() = method.usesTimer && customTimerSteps.isNotEmpty()

    /** Fases efectivas a mostrar y cronometrar: personalizadas si existen, o las del método. */
    val effectiveStages: List<BrewStage>
        get() = if (hasCustomTimer) customTimerSteps.toBrewStages() else method.stages
}

fun formatDurationSeconds(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val hours = safe / 3600
    val minutes = (safe % 3600) / 60
    val seconds = safe % 60
    return when {
        hours > 0 -> "${hours}h ${minutes}m"
        minutes > 0 -> String.format(Locale.US, "%d:%02d", minutes, seconds)
        else -> "${seconds}s"
    }
}
