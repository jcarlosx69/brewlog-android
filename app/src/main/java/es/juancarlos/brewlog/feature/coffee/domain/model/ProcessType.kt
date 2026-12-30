package es.juancarlos.brewlog.feature.coffee.domain.model

enum class ProcessType(val displayName: String) {
    NATURAL("Natural"),
    WASHED("Lavado"),
    HONEY("Honey"),
    ANAEROBIC("Anaeróbico"),
    WET_HULLED("Wet Hulled"),
    UNKNOWN("Desconocido")
}
