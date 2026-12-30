package es.juancarlos.brewlog.feature.brew.domain.model

import es.juancarlos.brewlog.feature.recipe.domain.model.BrewMethod
import es.juancarlos.brewlog.feature.recipe.domain.model.formatDurationSeconds
import java.time.LocalDateTime
import java.util.Locale

enum class ExtractionStatus(val displayName: String) {
    OPTIMAL("Óptima"),
    UNDER_EXTRACTED("Subextracción"),
    OVER_EXTRACTED("Sobreextracción")
}

/**
 * Modelo de dominio de una sesión de brew.
 */
data class BrewSession(
    val id: Long = 0,
    val recipeId: Long,
    val date: LocalDateTime,
    val actualTime: Int,
    val dosageIn: Double,
    val dosageOut: Double,
    val rating: Int,
    val defect: DefectType? = null,
    val photoPath: String? = null,
    val adjustmentNote: String? = null,
    val tastingNotes: String? = null,
    val grinder: String? = null,
    val grindSetting: String? = null,
    val basketType: String? = null
) {
    /** Ratio real de esta extracción concreta (1:X). */
    val ratio: Double
        get() = if (dosageIn > 0 && dosageOut > 0) dosageOut / dosageIn else 0.0

    /** Representación legible del ratio. */
    val ratioFormatted: String
        get() = if (ratio > 0) "1:${String.format(Locale.US, "%.2f", ratio)}" else "—"

    /** Caudal medio en gramos por segundo (g/s). */
    val flowRate: Double?
        get() = if (actualTime > 0 && dosageOut > 0) dosageOut / actualTime.toDouble() else null

    /** Caudal formateado (ej. "1.35 g/s"). */
    val flowRateFormatted: String?
        get() = flowRate?.let { "${String.format(Locale.US, "%.2f", it)} g/s" }

    /**
     * Estado automático adaptado al método de la receta.
     * Si no se conoce el método, aplica la regla de espresso solo para tiempos <= 60 s.
     */
    fun extractionStatusFor(method: BrewMethod?): ExtractionStatus? {
        if (method != null) return method.evaluateExtraction(actualTime, ratio)
        if (actualTime <= 0 || actualTime > 60 || ratio <= 0.0) return null
        return BrewMethod.ESPRESSO.evaluateExtraction(actualTime, ratio)
    }

    /** Estado por defecto (compatible con espresso <= 60s). */
    val extractionStatus: ExtractionStatus?
        get() = extractionStatusFor(null)

    /** Tiempo real formateado. */
    val formattedActualTime: String
        get() = if (actualTime > 0) formatDurationSeconds(actualTime) else "—"

    /** Indica si la sesión tiene algún defecto registrado. */
    val hasDefect: Boolean
        get() = defect != null
}
