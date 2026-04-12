package es.juancarlos.brewlog.feature.brew.domain.model

import java.time.LocalDateTime

/**
 * Modelo de dominio de una sesión de brew.
 *
 * Cada vez que el usuario prepara un café se crea una BrewSession.
 * Guarda sus propios parámetros de extracción para no modificar
 * la receta base — así podemos hacer ajustes puntuales.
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
    val adjustmentNote: String? = null
) {
    /**
     * Ratio real de esta extracción concreta.
     */
    val ratio: Double
        get() = if (dosageIn > 0) dosageOut / dosageIn else 0.0

    /**
     * Indica si la sesión tiene algún defecto registrado.
     */
    val hasDefect: Boolean
        get() = defect != null
}