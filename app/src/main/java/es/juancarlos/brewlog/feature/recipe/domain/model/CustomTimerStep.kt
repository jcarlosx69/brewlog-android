package es.juancarlos.brewlog.feature.recipe.domain.model

/**
 * Tipo de tramo dentro de un cronómetro personalizado por fases.
 * - [CONTINUE]: fase activa (vertido, agitación, infusión activa o extracción).
 * - [PAUSE]: fase de pausa o espera (bloom, reposo o drenaje).
 */
enum class TimerStepKind(
    val displayName: String,
    val shortLabel: String,
    val symbol: String
) {
    CONTINUE(displayName = "Continuar / Vertido", shortLabel = "Continuar", symbol = "▶"),
    PAUSE(displayName = "Pausa", shortLabel = "Pausa", symbol = "⏸")
}

/**
 * Tramo individual configurable del cronómetro personalizado de una receta.
 * Los tramos se encadenan secuencialmente hasta alcanzar el estado "Fin".
 *
 * @property kind Indica si el tramo es de acción continua o de pausa.
 * @property durationSeconds Duración del tramo en segundos (mínimo 1 s).
 * @property label Nombre descriptivo opcional (ej. "Bloom", "2.º vertido", "Reposo").
 * @property waterTargetPercent Porcentaje acumulado de agua objetivo opcional (0..100).
 */
data class CustomTimerStep(
    val kind: TimerStepKind,
    val durationSeconds: Int,
    val label: String = "",
    val waterTargetPercent: Int? = null
) {
    /** Etiqueta visible del tramo, con texto por defecto si el usuario la deja vacía. */
    val resolvedTitle: String
        get() = label.trim().ifBlank {
            if (kind == TimerStepKind.PAUSE) "Pausa" else "Continuar"
        }

    /** Resumen compacto del tramo (ej. "⏸ Pausa 30s" o "▶ Continuar 45s"). */
    val compactSummary: String
        get() = "${kind.symbol} $resolvedTitle ${formatDurationSeconds(durationSeconds.coerceAtLeast(1))}"
}

/**
 * Convierte una lista de tramos personalizados [CustomTimerStep] en fases cronológicas [BrewStage]
 * listas para ser consumidas por el temporizador y el detalle de la receta.
 */
fun List<CustomTimerStep>.toBrewStages(): List<BrewStage> {
    if (isEmpty()) return emptyList()
    var cursor = 0
    return mapIndexed { index, step ->
        val safeDuration = step.durationSeconds.coerceAtLeast(1)
        val start = cursor
        val end = cursor + safeDuration
        cursor = end

        val title = step.label.trim().ifBlank {
            if (step.kind == TimerStepKind.PAUSE) {
                "Pausa ${index + 1}"
            } else {
                "Continuar ${index + 1}"
            }
        }
        val instruction = if (step.kind == TimerStepKind.PAUSE) {
            "Mantén pausa durante ${formatDurationSeconds(safeDuration)} antes de pasar al siguiente tramo."
        } else {
            val waterInfo = step.waterTargetPercent?.let { " hasta el $it % del agua" }.orEmpty()
            "Continúa el vertido/extracción durante ${formatDurationSeconds(safeDuration)}$waterInfo."
        }

        BrewStage(
            title = title,
            startSec = start,
            endSec = end,
            instruction = instruction,
            waterTargetPercent = step.waterTargetPercent,
            isPause = step.kind == TimerStepKind.PAUSE
        )
    }
}

/**
 * Duración total en segundos de una secuencia de tramos personalizados.
 */
fun List<CustomTimerStep>.totalDurationSeconds(): Int =
    sumOf { it.durationSeconds.coerceAtLeast(1) }

/**
 * Convierte las fases predefinidas de un [BrewMethod] en tramos editables [CustomTimerStep]
 * para usarlas como plantilla inicial en el editor personalizado.
 */
fun List<BrewStage>.toCustomTimerSteps(): List<CustomTimerStep> =
    mapNotNull { stage ->
        val duration = (stage.endSec - stage.startSec).coerceAtLeast(0)
        if (duration <= 0) return@mapNotNull null
        CustomTimerStep(
            kind = if (stage.isPause) TimerStepKind.PAUSE else TimerStepKind.CONTINUE,
            durationSeconds = duration,
            label = stage.title,
            waterTargetPercent = stage.waterTargetPercent
        )
    }

/**
 * Serializa la lista de tramos personalizados a una cadena compacta para almacenar en Room o JSON.
 * Formato por tramo: `KIND;DURACION;ETIQUETA_ESCAPADA;PORCENTAJE_AGUA`, unidos por `|`.
 */
fun serializeCustomTimerSteps(steps: List<CustomTimerStep>): String? {
    if (steps.isEmpty()) return null
    return steps.joinToString("|") { step ->
        val safeLabel = step.label
            .replace("|", " ")
            .replace(";", ",")
            .replace("\n", " ")
            .trim()
        val water = step.waterTargetPercent?.coerceIn(0, 100)?.toString().orEmpty()
        "${step.kind.name};${step.durationSeconds.coerceAtLeast(1)};$safeLabel;$water"
    }
}

/**
 * Deserializa la cadena almacenada en Room/JSON de vuelta a una lista de [CustomTimerStep].
 * Ignora fragmentos corruptos o vacíos para evitar fallos en tiempo de ejecución.
 */
fun deserializeCustomTimerSteps(raw: String?): List<CustomTimerStep> {
    if (raw.isNullOrBlank()) return emptyList()
    return raw.split("|").mapNotNull { chunk ->
        val parts = chunk.split(";")
        if (parts.size < 2) return@mapNotNull null
        val kind = runCatching { TimerStepKind.valueOf(parts[0].trim()) }.getOrNull()
            ?: return@mapNotNull null
        val duration = parts[1].trim().toIntOrNull()?.coerceAtLeast(1) ?: return@mapNotNull null
        val label = parts.getOrNull(2)?.trim().orEmpty()
        val water = parts.getOrNull(3)?.trim()?.toIntOrNull()?.coerceIn(0, 100)
        CustomTimerStep(
            kind = kind,
            durationSeconds = duration,
            label = label,
            waterTargetPercent = water
        )
    }
}
