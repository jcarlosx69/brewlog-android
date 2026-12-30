package es.juancarlos.brewlog.feature.coffee.domain.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Modelo de dominio de un café.
 */
data class Coffee(
    val id: Long = 0,
    val name: String,
    val roaster: String,
    val origin: String,
    val country: String,
    val process: ProcessType,
    val format: CoffeeFormat = CoffeeFormat.WHOLE_BEAN,
    val roastDate: LocalDate,
    val restDaysIdeal: Int,
    val photoPath: String? = null,
    val tasterNotes: String? = null,
    val isActive: Boolean = true,
    val initialWeightGrams: Double = 250.0,
    val remainingWeightGrams: Double = 250.0,
    /** Precio opcional de la bolsa en euros para calcular el coste por taza. */
    val bagPriceEur: Double? = null
) {
    /** Días transcurridos desde el tueste. */
    val daysSinceRoast: Long
        get() = ChronoUnit.DAYS.between(roastDate, LocalDate.now()).coerceAtLeast(0L)

    /** Indica si el café ha alcanzado su punto óptimo de reposo. */
    val isRested: Boolean
        get() = daysSinceRoast >= restDaysIdeal

    /** Progreso de reposo entre 0f y 1f. */
    val restProgress: Float
        get() = if (restDaysIdeal <= 0) 1f else (daysSinceRoast.toFloat() / restDaysIdeal).coerceIn(0f, 1f)

    /** Porcentaje de bolsa restante entre 0f y 1f. */
    val remainingPercent: Float
        get() = if (initialWeightGrams <= 0.0) 0f else (remainingWeightGrams / initialWeightGrams).toFloat().coerceIn(0f, 1f)

    /** Tazas aproximadas restantes según la dosis media. */
    fun estimatedCupsLeft(doseGrams: Double): Int =
        if (doseGrams <= 0.0) 0 else (remainingWeightGrams / doseGrams).toInt().coerceAtLeast(0)

    /** Días aproximados restantes según cafés diarios y dosis media. */
    fun estimatedDaysLeft(dailyCups: Int, doseGrams: Double): Int {
        val dailyGrams = dailyCups * doseGrams
        return if (dailyGrams <= 0.0) 0 else (remainingWeightGrams / dailyGrams).toInt().coerceAtLeast(0)
    }

    /** Coste estimado en euros de una taza según el precio de la bolsa y la dosis usada. */
    fun costPerCupEur(doseGrams: Double): Double? {
        val price = bagPriceEur ?: return null
        if (price <= 0.0 || initialWeightGrams <= 0.0 || doseGrams <= 0.0) return null
        return price * (doseGrams / initialWeightGrams)
    }

    /** Etiqueta legible del estado de frescura/reposo. */
    val freshnessLabel: String
        get() = when {
            !isActive -> "Archivado"
            daysSinceRoast < restDaysIdeal -> "En reposo · ${daysSinceRoast}/${restDaysIdeal} d"
            daysSinceRoast <= 45 -> "Óptimo · ${daysSinceRoast} d"
            else -> "Veterano · ${daysSinceRoast} d"
        }
}
