package es.juancarlos.brewlog.feature.gamification.domain

import es.juancarlos.brewlog.feature.brew.domain.model.BrewSession
import es.juancarlos.brewlog.feature.brew.domain.model.ExtractionStatus
import es.juancarlos.brewlog.feature.coffee.domain.model.Coffee
import es.juancarlos.brewlog.feature.recipe.domain.model.BrewMethod
import es.juancarlos.brewlog.feature.recipe.domain.model.Recipe
import kotlin.math.roundToInt

enum class BaristaRank(
    val title: String,
    val minXp: Int,
    val badgeSymbol: String
) {
    APPRENTICE("Aprendiz de Molino", 0, "☕"),
    CURIOUS_TASTER("Catador Curioso", 150, "🌱"),
    DIAL_TAMER("Domador de Dial", 400, "⚙️"),
    SPECIALTY_BARISTA("Barista de Especialidad", 800, "🎯"),
    ESPRESSO_ALCHEMIST("Alquimista del Espresso", 1300, "⚗️"),
    ROAST_MASTER("Maestro Barista", 2000, "👑")
}

data class BaristaBadge(
    val id: String,
    val title: String,
    val description: String,
    val symbol: String,
    val unlocked: Boolean,
    val progressLabel: String
)

data class BaristaProfile(
    val xp: Int,
    val rank: BaristaRank,
    val nextRank: BaristaRank?,
    val rankProgress: Float,
    val totalSessions: Int,
    val optimalCount: Int,
    val optimalRatePercent: Int,
    val bestOptimalStreak: Int,
    val badges: List<BaristaBadge>
) {
    val unlockedBadgesCount: Int
        get() = badges.count { it.unlocked }
}

object BaristaProfileCalculator {

    val dailyChallenges = listOf(
        "Clava el tiempo objetivo con ±1 segundo de margen.",
        "Busca un caudal constante entre 1.20 y 1.50 g/s.",
        "Cata la taza en caliente y cuando temple 5 min: anota el cambio.",
        "Ajusta el molinillo 1 punto respecto a tu última taza y compara.",
        "Registra la extracción con valoración y nota de cata detallada.",
        "Intenta lograr un ratio clavado entre 1:2.0 y 1:2.3.",
        "Precalienta bien taza y portafiltro antes de pulsar el cronómetro."
    )

    fun calculate(
        coffees: List<Coffee>,
        recipes: List<Recipe>,
        sessions: List<BrewSession>
    ): BaristaProfile {
        val recipeById = recipes.associateBy { it.id }

        val optimalSessions = sessions.filter {
            it.extractionStatusFor(recipeById[it.recipeId]?.method) == ExtractionStatus.OPTIMAL
        }
        val notedSessions = sessions.count { !it.adjustmentNote.isNullOrBlank() }
        val timemoreSessions = sessions.count {
            it.grinder?.contains("Timemore", ignoreCase = true) == true
        }
        val coldBrewSessions = sessions.count {
            recipeById[it.recipeId]?.method == BrewMethod.COLD_BREW
        }
        val distinctCountries = coffees
            .map { it.country.trim().lowercase() }
            .filter { it.isNotBlank() && it != "sin especificar" }
            .toSet()
            .size

        // XP calculation: 10 per brew + 15 bonus per optimal + 5 bonus per note
        val xp = sessions.size * 10 + optimalSessions.size * 15 + notedSessions * 5

        val ranks = BaristaRank.entries
        val rank = ranks.lastOrNull { xp >= it.minXp } ?: BaristaRank.APPRENTICE
        val nextRank = ranks.getOrNull(ranks.indexOf(rank) + 1)
        val rankProgress = if (nextRank == null) {
            1f
        } else {
            val span = (nextRank.minXp - rank.minXp).coerceAtLeast(1)
            ((xp - rank.minXp).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        }

        // Best consecutive optimal streak (ordered chronologically)
        val chronological = sessions.sortedBy { it.date }
        var currentStreak = 0
        var bestStreak = 0
        for (session in chronological) {
            val status = session.extractionStatusFor(recipeById[session.recipeId]?.method)
            if (status == ExtractionStatus.OPTIMAL) {
                currentStreak++
                if (currentStreak > bestStreak) bestStreak = currentStreak
            } else if (status != null) {
                currentStreak = 0
            }
        }

        val espressoEvaluated = sessions.count {
            it.extractionStatusFor(recipeById[it.recipeId]?.method) != null
        }
        val optimalRate = if (espressoEvaluated > 0) {
            ((optimalSessions.size.toDouble() / espressoEvaluated.toDouble()) * 100.0).roundToInt()
        } else 0

        val badges = listOf(
            BaristaBadge(
                id = "first_cup",
                title = "Primera Taza",
                description = "Registra tu primera extracción en BrewLog.",
                symbol = "☕",
                unlocked = sessions.isNotEmpty(),
                progressLabel = "${sessions.size.coerceAtMost(1)}/1"
            ),
            BaristaBadge(
                id = "fifty_shots",
                title = "Medio Centenar",
                description = "Alcanza 50 extracciones registradas.",
                symbol = "🔥",
                unlocked = sessions.size >= 50,
                progressLabel = "${sessions.size.coerceAtMost(50)}/50"
            ),
            BaristaBadge(
                id = "sniper_optimal",
                title = "Francotirador Óptimo",
                description = "Consigue al menos 15 extracciones óptimas.",
                symbol = "🎯",
                unlocked = optimalSessions.size >= 15,
                progressLabel = "${optimalSessions.size.coerceAtMost(15)}/15"
            ),
            BaristaBadge(
                id = "precision_streak",
                title = "Racha de Precisión",
                description = "Encadena 3 extracciones óptimas seguidas.",
                symbol = "⚡",
                unlocked = bestStreak >= 3,
                progressLabel = "${bestStreak.coerceAtMost(3)}/3"
            ),
            BaristaBadge(
                id = "origin_explorer",
                title = "Explorador de Orígenes",
                description = "Prueba cafés de 5 países diferentes.",
                symbol = "🌍",
                unlocked = distinctCountries >= 5,
                progressLabel = "${distinctCountries.coerceAtMost(5)}/5"
            ),
            BaristaBadge(
                id = "cold_brew_king",
                title = "Rey del Cold Brew",
                description = "Prepara 3 lotes de Cold Brew.",
                symbol = "🧊",
                unlocked = coldBrewSessions >= 3,
                progressLabel = "${coldBrewSessions.coerceAtMost(3)}/3"
            ),
            BaristaBadge(
                id = "timemore_tamer",
                title = "Domador de Timemore",
                description = "Registra 20 extracciones con el Timemore C5 ESP Pro.",
                symbol = "⚙️",
                unlocked = timemoreSessions >= 20,
                progressLabel = "${timemoreSessions.coerceAtMost(20)}/20"
            ),
            BaristaBadge(
                id = "coffee_scientist",
                title = "Científico del Café",
                description = "Anota observaciones en 20 extracciones.",
                symbol = "🧪",
                unlocked = notedSessions >= 20,
                progressLabel = "${notedSessions.coerceAtMost(20)}/20"
            )
        )

        return BaristaProfile(
            xp = xp,
            rank = rank,
            nextRank = nextRank,
            rankProgress = rankProgress,
            totalSessions = sessions.size,
            optimalCount = optimalSessions.size,
            optimalRatePercent = optimalRate,
            bestOptimalStreak = bestStreak,
            badges = badges
        )
    }
}
