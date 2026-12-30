package es.juancarlos.brewlog.feature.brew.domain.model

enum class DefectType(
    val displayName: String,
    val cause: String,
    val suggestion: String
) {
    SOUR(
        displayName = "Ácido / Agrio",
        cause = "Subextracción",
        suggestion = "Muele más fino, sube la temperatura 1-2 °C o alarga el tiempo de extracción."
    ),
    BITTER(
        displayName = "Amargo",
        cause = "Sobreextracción",
        suggestion = "Muele más grueso, baja la temperatura 1-2 °C o reduce el tiempo de extracción."
    ),
    SALTY(
        displayName = "Salado",
        cause = "Subextracción severa",
        suggestion = "Muele más fino, revisa la distribución para evitar canalización y aumenta el ratio."
    ),
    FLAT(
        displayName = "Plano / Sin vida",
        cause = "Extracción desequilibrada o tueste antiguo",
        suggestion = "Prueba agua más blanda, sube ligeramente la dosis o aumenta la agitación en el bloom."
    ),
    ASTRINGENT(
        displayName = "Astringente / Seco",
        cause = "Canalización o sobreextracción local",
        suggestion = "Mejora el nivelado/vertido, evita agitar de más al final y muele un punto más grueso."
    ),
    WATERY(
        displayName = "Aguado / Débil",
        cause = "Ratio demasiado largo o dosis baja",
        suggestion = "Aumenta los gramos de café o reduce el agua total para acortar el ratio."
    )
}
