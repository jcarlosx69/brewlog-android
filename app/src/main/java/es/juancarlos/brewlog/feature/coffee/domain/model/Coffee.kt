package es.juancarlos.brewlog.feature.coffee.domain.model

import java.time.LocalDate

/**
 * Modelo de dominio de un café.
 *
 * Esta clase es lo que ve la UI y los casos de uso.
 * Es independiente de Room — no tiene anotaciones de base de datos.
 * Usamos LocalDate aquí en lugar de Long para trabajar con fechas
 * de forma más natural en la lógica de negocio.
 */
data class Coffee(
    val id: Long = 0,
    val name: String,
    val roaster: String,
    val origin: String,
    val country: String,
    val process: ProcessType,
    val roastDate: LocalDate,
    val restDaysIdeal: Int,
    val photoPath: String? = null,
    val tasterNotes: String? = null,
    val isActive: Boolean = true
) {
    /**
     * Calcula los días transcurridos desde el tueste.
     * Se usa para mostrar el estado de reposo en la UI.
     */
    val daysSinceRoast: Long
        get() = java.time.temporal.ChronoUnit.DAYS.between(roastDate, LocalDate.now())

    /**
     * Indica si el café ha alcanzado su punto óptimo de reposo.
     */
    val isRested: Boolean
        get() = daysSinceRoast >= restDaysIdeal
}