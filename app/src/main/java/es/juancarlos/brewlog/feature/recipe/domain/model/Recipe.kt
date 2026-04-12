package es.juancarlos.brewlog.feature.recipe.domain.model

/**
 * Modelo de dominio de una receta.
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
    val isFavorite: Boolean = false
) {
    /**
     * Ratio calculado automáticamente a partir de dosis entrada/salida.
     * Un espresso típico tiene ratio 1:2 (dosageIn=18g, dosageOut=36g → ratio=2.0)
     */
    val ratio: Double
        get() = if (dosageIn > 0) dosageOut / dosageIn else 0.0

    /**
     * Representación legible del ratio para mostrar en la UI.
     * Ejemplo: "1:2.1"
     */
    val ratioFormatted: String
        get() = "1:${"%.1f".format(ratio)}"
}