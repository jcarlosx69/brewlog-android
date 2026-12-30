package es.juancarlos.brewlog.core.data

enum class GrinderType(val displayName: String) {
    MANUAL("Manual"),
    ELECTRIC_SINGLE_DOSE("Eléctrico monodosis"),
    ELECTRIC_HOPPER("Eléctrico con tolva"),
    BLADE("Cuchillas")
}

enum class BurrType(val displayName: String) {
    CONICAL("Muelas cónicas"),
    FLAT("Muelas planas"),
    BLADE("Cuchillas")
}

enum class AdjustmentType(val displayName: String) {
    STEPPED("Por clics / pasos"),
    STEPLESS("Continuo (stepless)")
}

data class GrinderProfile(
    val name: String,
    val type: GrinderType = GrinderType.MANUAL,
    val burrType: BurrType = BurrType.CONICAL,
    val adjustmentType: AdjustmentType = AdjustmentType.STEPPED
) {
    val shortLabel: String
        get() = when {
            name.contains("Timemore", ignoreCase = true) -> "Timemore C5"
            name.length <= 12 -> name
            else -> name.take(11) + "…"
        }

    fun serialize(): String =
        listOf(
            name.replace("|", "").replace(";", ""),
            type.name,
            burrType.name,
            adjustmentType.name
        ).joinToString(";")

    companion object {
        fun deserialize(raw: String): GrinderProfile? {
            val parts = raw.split(";")
            val name = parts.getOrNull(0)?.trim().orEmpty()
            if (name.isBlank()) return null
            val type = parts.getOrNull(1)
                ?.let { runCatching { GrinderType.valueOf(it) }.getOrNull() }
                ?: GrinderType.MANUAL
            val burr = parts.getOrNull(2)
                ?.let { runCatching { BurrType.valueOf(it) }.getOrNull() }
                ?: BurrType.CONICAL
            val adj = parts.getOrNull(3)
                ?.let { runCatching { AdjustmentType.valueOf(it) }.getOrNull() }
                ?: AdjustmentType.STEPPED
            return GrinderProfile(name, type, burr, adj)
        }
    }
}

object EquipmentDefaults {
    val grinderProfiles = listOf(
        GrinderProfile(
            name = "Timemore C5 ESP Pro",
            type = GrinderType.MANUAL,
            burrType = BurrType.CONICAL,
            adjustmentType = AdjustmentType.STEPPED
        ),
        GrinderProfile(
            name = "DF54",
            type = GrinderType.ELECTRIC_SINGLE_DOSE,
            burrType = BurrType.FLAT,
            adjustmentType = AdjustmentType.STEPLESS
        )
    )

    val grinders: List<String> = grinderProfiles.map { it.name }

    val baskets = listOf(
        "Doble",
        "Doble (precisión)",
        "Simple",
        "Presurizada"
    )
}
