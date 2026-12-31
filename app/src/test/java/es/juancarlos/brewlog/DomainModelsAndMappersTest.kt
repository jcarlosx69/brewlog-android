package es.juancarlos.brewlog

import es.juancarlos.brewlog.core.data.AdjustmentType
import es.juancarlos.brewlog.core.data.BurrType
import es.juancarlos.brewlog.core.data.GrinderProfile
import es.juancarlos.brewlog.core.data.GrinderType
import es.juancarlos.brewlog.core.database.Converters
import es.juancarlos.brewlog.feature.brew.data.local.toDomain
import es.juancarlos.brewlog.feature.brew.data.local.toEntity
import es.juancarlos.brewlog.feature.brew.domain.model.BrewSession
import es.juancarlos.brewlog.feature.brew.domain.model.DefectType
import es.juancarlos.brewlog.feature.brew.domain.model.ExtractionStatus
import es.juancarlos.brewlog.feature.gamification.domain.BaristaProfileCalculator
import es.juancarlos.brewlog.feature.gamification.domain.BaristaRank
import es.juancarlos.brewlog.feature.grinder.presentation.timemoreClicksToDial
import es.juancarlos.brewlog.feature.grinder.presentation.timemoreDialToClicks
import es.juancarlos.brewlog.feature.coffee.data.local.toDomain
import es.juancarlos.brewlog.feature.coffee.data.local.toEntity
import es.juancarlos.brewlog.feature.coffee.domain.model.Coffee
import es.juancarlos.brewlog.feature.coffee.domain.model.CoffeeFormat
import es.juancarlos.brewlog.feature.coffee.domain.model.ProcessType
import es.juancarlos.brewlog.feature.flavorwheel.domain.FlavorWheelData
import es.juancarlos.brewlog.feature.recipe.data.local.toDomain
import es.juancarlos.brewlog.feature.recipe.data.local.toEntity
import es.juancarlos.brewlog.feature.recipe.domain.model.BrewMethod
import es.juancarlos.brewlog.feature.recipe.domain.model.Recipe
import es.juancarlos.brewlog.feature.recipe.domain.model.formatDurationSeconds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.TimeZone

class DomainModelsAndMappersTest {

    @Test
    fun coffeeFreshnessAndRestProgressAreComputedCorrectly() {
        val restingCoffee = Coffee(
            name = "Huila",
            roaster = "Hola",
            origin = "Huila",
            country = "Colombia",
            process = ProcessType.WASHED,
            roastDate = LocalDate.now().minusDays(5),
            restDaysIdeal = 10
        )
        assertEquals(5L, restingCoffee.daysSinceRoast)
        assertFalse(restingCoffee.isRested)
        assertEquals(0.5f, restingCoffee.restProgress, 0.01f)
        assertTrue(restingCoffee.freshnessLabel.contains("En reposo"))

        val optimalCoffee = restingCoffee.copy(
            roastDate = LocalDate.now().minusDays(15),
            initialWeightGrams = 250.0,
            remainingWeightGrams = 160.0
        )
        assertTrue(optimalCoffee.isRested)
        assertEquals(1.0f, optimalCoffee.restProgress, 0.01f)
        assertTrue(optimalCoffee.freshnessLabel.contains("Óptimo"))
        assertEquals(0.64f, optimalCoffee.remainingPercent, 0.01f)
        assertEquals(10, optimalCoffee.estimatedCupsLeft(16.0))
        assertEquals(5, optimalCoffee.estimatedDaysLeft(dailyCups = 2, doseGrams = 16.0))
    }

    @Test
    fun recipeRatioAndDurationFormattingWork() {
        val espresso = Recipe(
            coffeeId = 1L,
            method = BrewMethod.ESPRESSO,
            dosageIn = 18.0,
            dosageOut = 36.0,
            waterTemp = 93,
            grindSize = "Fino",
            targetTime = 28
        )
        assertEquals(2.0, espresso.ratio, 0.001)
        assertEquals("1:2.0", espresso.ratioFormatted)
        assertEquals("28s", espresso.formattedTargetTime)

        assertEquals("2:45", formatDurationSeconds(165))
        assertEquals("12h 0m", formatDurationSeconds(43200))

        assertTrue(BrewMethod.ESPRESSO.usesBasket)
        assertFalse(BrewMethod.V60.usesBasket)
        assertFalse(BrewMethod.COLD_BREW.usesTimer)
        assertFalse(BrewMethod.MOKA.usesTimer)
        assertTrue(BrewMethod.V60.usesTimer)
        assertTrue(BrewMethod.V60.stages.size > 1)
        assertTrue(BrewMethod.V60.suggestedGrindFor("DF54").contains("DF54"))
        assertTrue(BrewMethod.ESPRESSO.suggestedGrindFor("Timemore C5 ESP Pro").contains("Timemore"))
    }

    @Test
    fun brewSessionRatioFlowRateAndStatusWork() {
        val optimal = BrewSession(
            recipeId = 1L,
            date = LocalDateTime.of(2026, 4, 12, 11, 53),
            actualTime = 27,
            dosageIn = 15.0,
            dosageOut = 34.0,
            rating = 5,
            grinder = "Sunya MCG-02",
            grindSetting = "4",
            basketType = "Doble"
        )
        assertFalse(optimal.hasDefect)
        assertEquals("1:2.27", optimal.ratioFormatted)
        assertEquals("1.26 g/s", optimal.flowRateFormatted)
        assertEquals(ExtractionStatus.OPTIMAL, optimal.extractionStatus)

        val under = optimal.copy(actualTime = 19, defect = DefectType.SOUR)
        assertTrue(under.hasDefect)
        assertEquals(ExtractionStatus.UNDER_EXTRACTED, under.extractionStatus)

        val over = optimal.copy(actualTime = 35, dosageOut = 40.0)
        assertEquals(ExtractionStatus.OVER_EXTRACTED, over.extractionStatus)

        val coldBrew = optimal.copy(actualTime = 50400, dosageIn = 50.0, dosageOut = 600.0)
        assertNull(coldBrew.extractionStatus)

        assertEquals("0.6.1", timemoreClicksToDial(31))
        assertEquals(31, timemoreDialToClicks("0.6.1"))
        assertEquals(301, timemoreDialToClicks("6.0.1"))
        assertEquals("1.0.0", timemoreClicksToDial(50))
        assertEquals("1.5.0", timemoreClicksToDial(75))

        val df54 = GrinderProfile("DF54", GrinderType.ELECTRIC_SINGLE_DOSE, BurrType.FLAT, AdjustmentType.STEPLESS)
        assertEquals(df54, GrinderProfile.deserialize(df54.serialize()))

        DefectType.entries.forEach { defect ->
            assertTrue(defect.displayName.isNotBlank())
            assertTrue(defect.suggestion.isNotBlank())
        }
    }

    @Test
    fun convertersHandleLegacyEnumNamesSafely() {
        val converters = Converters()
        assertEquals(ProcessType.WASHED, converters.toProcessType("WHASHED"))
        assertEquals(ProcessType.WASHED, converters.toProcessType("WASHED"))
        assertEquals(BrewMethod.ESPRESSO, converters.toBrewMethod("EXPRESSO"))
        assertEquals(BrewMethod.ESPRESSO, converters.toBrewMethod("ESPRESSO"))
        assertNull(converters.toDefectType(null))
        assertEquals(DefectType.BITTER, converters.toDefectType("BITTER"))
        assertEquals(CoffeeFormat.WHOLE_BEAN, converters.toCoffeeFormat(null))
        assertEquals(CoffeeFormat.PRE_GROUND, converters.toCoffeeFormat("PRE_GROUND"))
    }

    @Test
    fun entityMappersRoundTripCorrectly() {
        val coffee = Coffee(
            id = 7L,
            name = "Worka",
            roaster = "Nomad",
            origin = "Gedeb",
            country = "Etiopía",
            process = ProcessType.NATURAL,
            format = CoffeeFormat.PRE_GROUND,
            roastDate = LocalDate.of(2026, 4, 1),
            restDaysIdeal = 12,
            tasterNotes = "Jazmín"
        )
        assertEquals(coffee, coffee.toEntity().toDomain())

        val recipe = Recipe(
            id = 3L,
            coffeeId = 7L,
            method = BrewMethod.V60,
            dosageIn = 15.0,
            dosageOut = 250.0,
            waterTemp = 94,
            grindSize = "0.8.0",
            targetTime = 165,
            bloomTime = 45,
            notes = "Dos vertidos",
            isFavorite = true,
            grinder = "Timemore C5 ESP Pro",
            grindClicks = "0.6.1",
            basketType = "Doble (precisión)"
        )
        assertEquals(recipe, recipe.toEntity().toDomain())
        assertEquals(9, FlavorWheelData.categories.size)
        assertTrue(FlavorWheelData.quickTastingNotes.isNotEmpty())

        val session = BrewSession(
            id = 11L,
            recipeId = 3L,
            date = LocalDateTime.of(2026, 4, 12, 10, 15),
            actualTime = 26,
            dosageIn = 16.0,
            dosageOut = 38.0,
            rating = 5,
            defect = null,
            adjustmentNote = "Perfecta",
            tastingNotes = "Chocolate, Naranja",
            grinder = "Timemore C5 ESP Pro",
            grindSetting = "0.6.1",
            basketType = "Doble"
        )
        assertEquals(session, session.toEntity().toDomain())
    }

    @Test
    fun baristaProfileCalculatesXpRankAndStreaks() {
        val baseTime = LocalDateTime.of(2026, 9, 1, 9, 0)
        val sessions = listOf(
            BrewSession(id = 1, recipeId = 1, date = baseTime, actualTime = 26, dosageIn = 16.0, dosageOut = 38.0, rating = 5, adjustmentNote = "Nota 1", grinder = "Timemore C5 ESP Pro"),
            BrewSession(id = 2, recipeId = 1, date = baseTime.plusHours(2), actualTime = 27, dosageIn = 16.0, dosageOut = 37.0, rating = 5, grinder = "Timemore C5 ESP Pro"),
            BrewSession(id = 3, recipeId = 1, date = baseTime.plusHours(4), actualTime = 28, dosageIn = 16.0, dosageOut = 36.0, rating = 5, grinder = "Timemore C5 ESP Pro"),
            BrewSession(id = 4, recipeId = 1, date = baseTime.plusHours(6), actualTime = 18, dosageIn = 16.0, dosageOut = 38.0, rating = 3, grinder = "Timemore C5 ESP Pro")
        )
        val profile = BaristaProfileCalculator.calculate(emptyList(), emptyList(), sessions)
        // 4*10 + 3*15 + 1*5 = 90 XP
        assertEquals(90, profile.xp)
        assertEquals(BaristaRank.APPRENTICE, profile.rank)
        assertEquals(3, profile.bestOptimalStreak)
        assertEquals(75, profile.optimalRatePercent)
        assertTrue(profile.badges.first { it.id == "first_cup" }.unlocked)
        assertTrue(profile.badges.first { it.id == "precision_streak" }.unlocked)
        assertFalse(profile.badges.first { it.id == "fifty_shots" }.unlocked)
    }

    @Test
    fun roastDateSurvivesTimeZoneChanges() {
        val original = TimeZone.getDefault()
        val roastDate = LocalDate.of(2026, 12, 1)
        val coffee = Coffee(
            name = "Huila",
            roaster = "Hola",
            origin = "Huila",
            country = "Colombia",
            process = ProcessType.WASHED,
            roastDate = roastDate,
            restDaysIdeal = 10
        )
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("Europe/Madrid"))
            val saved = coffee.toEntity()
            // Formato antiguo: medianoche de la Península
            val legacy = saved.copy(
                roastDate = roastDate.atStartOfDay(ZoneId.of("Europe/Madrid"))
                    .toInstant()
                    .toEpochMilli()
            )

            TimeZone.setDefault(TimeZone.getTimeZone("Atlantic/Canary"))
            assertEquals(roastDate, saved.toDomain().roastDate)
            assertEquals(roastDate, legacy.toDomain().roastDate)
        } finally {
            TimeZone.setDefault(original)
        }
    }
}
