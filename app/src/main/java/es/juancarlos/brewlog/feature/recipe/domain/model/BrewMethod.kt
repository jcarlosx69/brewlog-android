package es.juancarlos.brewlog.feature.recipe.domain.model

import es.juancarlos.brewlog.feature.brew.domain.model.ExtractionStatus

data class RatioPreset(
    val label: String,
    val ratio: Double
)

data class BrewStage(
    val title: String,
    val startSec: Int,
    val endSec: Int,
    val instruction: String,
    val waterTargetPercent: Int? = null,
    val isPause: Boolean = false
)

enum class BrewMethod(
    val displayName: String,
    val shortName: String,
    val defaultDosageIn: Double,
    val defaultDosageOut: Double,
    val defaultWaterTemp: Int,
    val defaultTargetTime: Int,
    val optimalTimeMinSec: Int,
    val optimalTimeMaxSec: Int,
    val defaultBloomTime: Int?,
    val defaultGrindSize: String,
    val supportsBloom: Boolean,
    val usesBasket: Boolean,
    val usesTimer: Boolean,
    val optimalRatioMin: Double,
    val optimalRatioMax: Double,
    val recommendedRatioRange: String,
    val ratioPresets: List<RatioPreset>,
    val stages: List<BrewStage>
) {
    ESPRESSO(
        displayName = "Espresso",
        shortName = "Espresso",
        defaultDosageIn = 18.0,
        defaultDosageOut = 36.0,
        defaultWaterTemp = 93,
        defaultTargetTime = 28,
        optimalTimeMinSec = 24,
        optimalTimeMaxSec = 32,
        defaultBloomTime = null,
        defaultGrindSize = "Fino",
        supportsBloom = false,
        usesBasket = true,
        usesTimer = true,
        optimalRatioMin = 1.8,
        optimalRatioMax = 2.5,
        recommendedRatioRange = "1:2.0 – 1:2.5 (Normale)",
        ratioPresets = listOf(
            RatioPreset("Ristretto 1:1.5", 1.5),
            RatioPreset("Normale 1:2.0", 2.0),
            RatioPreset("Moderno 1:2.3", 2.3),
            RatioPreset("Lungo 1:3.0", 3.0)
        ),
        stages = listOf(
            BrewStage(
                title = "Extracción continua",
                startSec = 0,
                endSec = 32,
                instruction = "Flujo constante con textura de miel. Ventana óptima entre 24 y 32 s.",
                waterTargetPercent = 100
            )
        )
    ),
    V60(
        displayName = "V60",
        shortName = "V60",
        defaultDosageIn = 15.0,
        defaultDosageOut = 240.0,
        defaultWaterTemp = 94,
        defaultTargetTime = 195,
        optimalTimeMinSec = 180,
        optimalTimeMaxSec = 210,
        defaultBloomTime = 45,
        defaultGrindSize = "Medio-fino",
        supportsBloom = true,
        usesBasket = false,
        usesTimer = true,
        optimalRatioMin = 14.0,
        optimalRatioMax = 18.0,
        recommendedRatioRange = "1:15 – 1:17",
        ratioPresets = listOf(
            RatioPreset("Intenso 1:15", 15.0),
            RatioPreset("Equilibrado 1:16", 16.0),
            RatioPreset("Ligero 1:17", 17.0)
        ),
        stages = listOf(
            BrewStage(
                title = "Bloom (pausa de desgasificación)",
                startSec = 0,
                endSec = 45,
                instruction = "Vierte ~2–3× el peso del café, agita suavemente y haz pausa hasta 0:45.",
                waterTargetPercent = 20,
                isPause = true
            ),
            BrewStage(
                title = "1.er vertido en espiral",
                startSec = 45,
                endSec = 75,
                instruction = "Vierte en círculos suaves hasta alcanzar el 60 % del agua total.",
                waterTargetPercent = 60,
                isPause = false
            ),
            BrewStage(
                title = "2.º vertido final",
                startSec = 75,
                endSec = 105,
                instruction = "Completa hasta el 100 % del agua con flujo constante y suave remolino.",
                waterTargetPercent = 100,
                isPause = false
            ),
            BrewStage(
                title = "Pausa / Filtrado final",
                startSec = 105,
                endSec = 210,
                instruction = "Deja drenar sin tocar sobre una cama plana (óptimo 3:00–3:30).",
                waterTargetPercent = 100,
                isPause = true
            )
        )
    ),
    AEROPRESS(
        displayName = "AeroPress",
        shortName = "AeroPress",
        defaultDosageIn = 15.0,
        defaultDosageOut = 210.0,
        defaultWaterTemp = 90,
        defaultTargetTime = 110,
        optimalTimeMinSec = 90,
        optimalTimeMaxSec = 120,
        defaultBloomTime = 30,
        defaultGrindSize = "Medio-fino",
        supportsBloom = true,
        usesBasket = false,
        usesTimer = true,
        optimalRatioMin = 7.0,
        optimalRatioMax = 17.0,
        recommendedRatioRange = "1:12 – 1:15 (Estándar)",
        ratioPresets = listOf(
            RatioPreset("Concentrado 1:8", 8.0),
            RatioPreset("Intenso 1:12", 12.0),
            RatioPreset("Estándar 1:14", 14.0),
            RatioPreset("Suave 1:16", 16.0)
        ),
        stages = listOf(
            BrewStage(
                title = "Vertido y agitación",
                startSec = 0,
                endSec = 30,
                instruction = "Vierte toda el agua y remueve 10 s para saturar bien la molienda.",
                waterTargetPercent = 100,
                isPause = false
            ),
            BrewStage(
                title = "Pausa · Infusión sellada",
                startSec = 30,
                endSec = 75,
                instruction = "Coloca el émbolo ligeramente para sellar y espera 45 s antes de prensar.",
                waterTargetPercent = 100,
                isPause = true
            ),
            BrewStage(
                title = "Prensado suave",
                startSec = 75,
                endSec = 115,
                instruction = "Presiona despacio durante ~30 s y detente al escuchar el silbido de aire.",
                waterTargetPercent = 100,
                isPause = false
            )
        )
    ),
    CHEMEX(
        displayName = "Chemex",
        shortName = "Chemex",
        defaultDosageIn = 24.0,
        defaultDosageOut = 384.0,
        defaultWaterTemp = 94,
        defaultTargetTime = 255,
        optimalTimeMinSec = 240,
        optimalTimeMaxSec = 270,
        defaultBloomTime = 45,
        defaultGrindSize = "Medio-grueso",
        supportsBloom = true,
        usesBasket = false,
        usesTimer = true,
        optimalRatioMin = 14.0,
        optimalRatioMax = 18.0,
        recommendedRatioRange = "1:15 – 1:17",
        ratioPresets = listOf(
            RatioPreset("Intenso 1:15", 15.0),
            RatioPreset("Clásico 1:16", 16.0),
            RatioPreset("Limpio 1:17", 17.0)
        ),
        stages = listOf(
            BrewStage(
                title = "Pausa · Bloom",
                startSec = 0,
                endSec = 45,
                instruction = "Satura con ~2–3× el peso del café y haz pausa de 45 s para desgasificar.",
                waterTargetPercent = 20,
                isPause = true
            ),
            BrewStage(
                title = "1.er vertido",
                startSec = 45,
                endSec = 110,
                instruction = "Vierte en espiral lenta hasta el 55 % del agua total.",
                waterTargetPercent = 55,
                isPause = false
            ),
            BrewStage(
                title = "2.º vertido",
                startSec = 110,
                endSec = 180,
                instruction = "Completa en pulsos suaves hasta el 100 % manteniendo el nivel estable.",
                waterTargetPercent = 100,
                isPause = false
            ),
            BrewStage(
                title = "Pausa · Drenado final",
                startSec = 180,
                endSec = 270,
                instruction = "Espera sin agitar hasta el drenado completo (4:00–4:30).",
                waterTargetPercent = 100,
                isPause = true
            )
        )
    ),
    MOKA(
        displayName = "Cafetera Moka",
        shortName = "Moka",
        defaultDosageIn = 16.0,
        defaultDosageOut = 128.0,
        defaultWaterTemp = 95,
        defaultTargetTime = 240,
        optimalTimeMinSec = 180,
        optimalTimeMaxSec = 300,
        defaultBloomTime = null,
        defaultGrindSize = "Fino-medio",
        supportsBloom = false,
        usesBasket = false,
        usesTimer = false,
        optimalRatioMin = 6.5,
        optimalRatioMax = 11.0,
        recommendedRatioRange = "1:7 – 1:10",
        ratioPresets = listOf(
            RatioPreset("Fuerte 1:7", 7.0),
            RatioPreset("Clásico 1:8", 8.0),
            RatioPreset("Suave 1:10", 10.0)
        ),
        stages = listOf(
            BrewStage(
                title = "Preparación en caliente",
                startSec = 0,
                endSec = 0,
                instruction = "Llena la base con agua precalentada hasta justo debajo de la válvula y nivela el café sin prensar."
            ),
            BrewStage(
                title = "Fuego medio-bajo",
                startSec = 0,
                endSec = 0,
                instruction = "Calienta con la tapa abierta hasta que el café salga continuo y cremoso."
            ),
            BrewStage(
                title = "Corte inmediato",
                startSec = 0,
                endSec = 0,
                instruction = "Retira del fuego en cuanto blanquee o borbotee y enfría la base con un paño húmedo."
            )
        )
    ),
    FRENCH_PRESS(
        displayName = "Prensa Francesa",
        shortName = "Prensa",
        defaultDosageIn = 20.0,
        defaultDosageOut = 300.0,
        defaultWaterTemp = 94,
        defaultTargetTime = 420,
        optimalTimeMinSec = 300,
        optimalTimeMaxSec = 480,
        defaultBloomTime = null,
        defaultGrindSize = "Grueso",
        supportsBloom = false,
        usesBasket = false,
        usesTimer = true,
        optimalRatioMin = 13.0,
        optimalRatioMax = 17.0,
        recommendedRatioRange = "1:14 – 1:16",
        ratioPresets = listOf(
            RatioPreset("Cuerpo alto 1:14", 14.0),
            RatioPreset("Equilibrado 1:15", 15.0),
            RatioPreset("Ligero 1:16", 16.0)
        ),
        stages = listOf(
            BrewStage(
                title = "Vertido inicial",
                startSec = 0,
                endSec = 30,
                instruction = "Vierte toda el agua mojando el café de forma uniforme sin remover.",
                waterTargetPercent = 100,
                isPause = false
            ),
            BrewStage(
                title = "Pausa · Infusión",
                startSec = 30,
                endSec = 240,
                instruction = "Deja reposar sin tocar hasta el minuto 4:00 para que se forme la costra.",
                waterTargetPercent = 100,
                isPause = true
            ),
            BrewStage(
                title = "Romper costra",
                startSec = 240,
                endSec = 270,
                instruction = "Remueve la capa superior con una cuchara y retira la espuma flotante.",
                waterTargetPercent = 100,
                isPause = false
            ),
            BrewStage(
                title = "Pausa · Reposo y decantado",
                startSec = 270,
                endSec = 480,
                instruction = "Espera ~3 min para que decanten los finos y sirve despacio sin bajar el émbolo hasta el fondo.",
                waterTargetPercent = 100,
                isPause = true
            )
        )
    ),
    COLD_BREW(
        displayName = "Cold Brew",
        shortName = "Cold Brew",
        defaultDosageIn = 50.0,
        defaultDosageOut = 500.0,
        defaultWaterTemp = 20,
        defaultTargetTime = 54000,
        optimalTimeMinSec = 43200,
        optimalTimeMaxSec = 64800,
        defaultBloomTime = null,
        defaultGrindSize = "Muy grueso",
        supportsBloom = false,
        usesBasket = false,
        usesTimer = false,
        optimalRatioMin = 5.0,
        optimalRatioMax = 14.0,
        recommendedRatioRange = "1:6 (Conc.) · 1:10–1:12 (Listo)",
        ratioPresets = listOf(
            RatioPreset("Concentrado 1:6", 6.0),
            RatioPreset("Fuerte 1:8", 8.0),
            RatioPreset("Listo 1:10", 10.0),
            RatioPreset("Suave 1:12", 12.0)
        ),
        stages = listOf(
            BrewStage(
                title = "Mezcla inicial",
                startSec = 0,
                endSec = 0,
                instruction = "Combina café molido muy grueso con agua fría filtrada y remueve bien."
            ),
            BrewStage(
                title = "Infusión larga (12–18 h)",
                startSec = 0,
                endSec = 0,
                instruction = "Deja macerar 12–16 h a temperatura ambiente o 18–24 h en nevera; remueve a las 3–4 h."
            ),
            BrewStage(
                title = "Filtrado",
                startSec = 0,
                endSec = 0,
                instruction = "Filtra con papel o malla fina para detener la extracción y conservar limpio en nevera."
            )
        )
    );

    /**
     * Evalúa el estado de extracción usando la ventana óptima propia de cada método.
     * Los métodos sin temporizador (Moka, Cold Brew) devuelven null.
     */
    fun evaluateExtraction(actualTimeSec: Int, ratio: Double): ExtractionStatus? {
        if (!usesTimer || actualTimeSec <= 0 || ratio <= 0.0) return null
        return when {
            actualTimeSec in optimalTimeMinSec..optimalTimeMaxSec &&
                ratio in optimalRatioMin..optimalRatioMax -> ExtractionStatus.OPTIMAL
            actualTimeSec < optimalTimeMinSec || ratio < optimalRatioMin -> ExtractionStatus.UNDER_EXTRACTED
            else -> ExtractionStatus.OVER_EXTRACTED
        }
    }

    /**
     * Devuelve la sugerencia de ajuste de molienda adaptada al molino elegido.
     */
    fun suggestedGrindFor(grinderName: String?): String {
        val g = grinderName.orEmpty()
        return when {
            g.contains("Timemore", ignoreCase = true) -> when (this) {
                ESPRESSO -> "Timemore C5: 0.5.0 – 0.6.6 (25–33 clics · 375–495 µm)"
                V60 -> "Timemore C5: 0.8.0 – 0.9.0 (40–45 clics · 600–675 µm)"
                AEROPRESS -> "Timemore C5: 0.7.0 – 0.8.0 (35–40 clics · 525–600 µm)"
                CHEMEX -> "Timemore C5: 1.0.0 – 1.1.0 (50–55 clics · 750–825 µm)"
                MOKA -> "Timemore C5: 0.7.0 (35 clics · ~525 µm)"
                FRENCH_PRESS -> "Timemore C5: 1.2.0 (60 clics · ~900 µm)"
                COLD_BREW -> "Timemore C5: 1.5.0 – 2.4.0 (75+ clics · >1100 µm)"
            }
            g.contains("DF54", ignoreCase = true) -> when (this) {
                ESPRESSO -> "DF54: dial 8 – 20 (inicio 12–15)"
                V60 -> "DF54: dial 45 – 60 (inicio 55)"
                AEROPRESS -> "DF54: dial 20 – 35"
                CHEMEX -> "DF54: dial 60 – 75"
                MOKA -> "DF54: dial 25 – 40"
                FRENCH_PRESS -> "DF54: dial 75 – 85"
                COLD_BREW -> "DF54: dial 80 – 95"
            }
            else -> when (this) {
                ESPRESSO -> "Fino (150 – 300 µm)"
                V60 -> "Medio-fino tipo sal de mesa (450 – 650 µm)"
                AEROPRESS -> "Medio-fino (350 – 500 µm)"
                CHEMEX -> "Medio-grueso (600 – 750 µm)"
                MOKA -> "Fino-medio (300 – 450 µm)"
                FRENCH_PRESS -> "Grueso tipo sal marina (750 – 900 µm)"
                COLD_BREW -> "Muy grueso (850 – 1150 µm)"
            }
        }
    }
}
