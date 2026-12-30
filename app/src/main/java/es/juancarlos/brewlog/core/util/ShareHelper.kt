package es.juancarlos.brewlog.core.util

import android.content.Context
import android.content.Intent
import es.juancarlos.brewlog.feature.brew.domain.model.BrewSession
import es.juancarlos.brewlog.feature.coffee.domain.model.Coffee
import es.juancarlos.brewlog.feature.recipe.domain.model.Recipe
import es.juancarlos.brewlog.feature.recipe.domain.model.formatDurationSeconds
import java.util.Locale

/**
 * Genera fichas de texto formateadas para compartir recetas y extracciones
 * por WhatsApp, Telegram u otras apps mediante el selector nativo de Android.
 */
object ShareHelper {

    /**
     * Construye el texto legible de una receta completa con sus parámetros,
     * molinillo, fases personalizadas (si tiene) y notas de cata.
     */
    fun buildRecipeShareText(
        recipe: Recipe,
        coffee: Coffee?,
        dosageIn: Double = recipe.dosageIn,
        dosageOut: Double = recipe.dosageOut,
        bestSession: BrewSession? = null
    ): String {
        val sb = StringBuilder()
        sb.appendLine("☕ Receta BrewLog · ${recipe.method.displayName}")
        if (coffee != null) {
            sb.appendLine("${coffee.name} (${coffee.roaster})")
            sb.appendLine("Origen: ${coffee.origin}, ${coffee.country} · ${coffee.process.displayName}")
        }
        sb.appendLine()
        val ratioStr = if (dosageIn > 0) "1:${String.format(Locale.US, "%.1f", dosageOut / dosageIn)}" else recipe.ratioFormatted
        sb.appendLine("• Dosis: ${String.format(Locale.US, "%.1f", dosageIn)} g → ${String.format(Locale.US, "%.0f", dosageOut)} g ($ratioStr)")
        sb.appendLine("• Temperatura: ${recipe.waterTemp} °C · Tiempo obj.: ${recipe.formattedTargetTime}")
        val grindDetails = buildList {
            add(recipe.grindSize)
            recipe.grindClicks?.takeIf { it.isNotBlank() }?.let { add("$it clics") }
            recipe.grinder?.takeIf { it.isNotBlank() }?.let { add(it) }
            if (recipe.method.usesBasket) {
                recipe.basketType?.takeIf { it.isNotBlank() }?.let { add("Cesta $it") }
            }
        }.joinToString(" · ")
        sb.appendLine("• Molienda: $grindDetails")

        if (recipe.hasCustomTimer) {
            sb.appendLine()
            sb.appendLine("⏱ Cronómetro personalizado:")
            recipe.effectiveStages.forEach { stage ->
                val icon = if (stage.isPause) "⏸" else "▶"
                sb.appendLine("  $icon ${stage.title} (${formatDurationSeconds(stage.startSec)}–${formatDurationSeconds(stage.endSec)})")
            }
            sb.appendLine("  🏁 Fin en ${formatDurationSeconds(recipe.effectiveStages.last().endSec)}")
        }

        if (!recipe.notes.isNullOrBlank()) {
            sb.appendLine()
            sb.appendLine("📝 Notas: ${recipe.notes}")
        }

        if (bestSession != null) {
            sb.appendLine()
            val stars = "★".repeat(bestSession.rating.coerceIn(1, 5))
            sb.appendLine("🏆 Mejor extracción: $stars (${bestSession.formattedActualTime} · ${bestSession.ratioFormatted})")
            if (!bestSession.tastingNotes.isNullOrBlank()) {
                sb.appendLine("🎯 Notas de cata: ${bestSession.tastingNotes}")
            }
        }

        sb.appendLine()
        sb.append("Registrado con BrewLog · labjc.es")
        return sb.toString()
    }

    /**
     * Construye una ficha de cata para compartir una extracción concreta del historial.
     */
    fun buildSessionShareText(
        session: BrewSession,
        recipe: Recipe?,
        coffee: Coffee?
    ): String {
        val sb = StringBuilder()
        val stars = "★".repeat(session.rating.coerceIn(1, 5))
        sb.appendLine("☕ Ficha de cata BrewLog · $stars")
        if (coffee != null) {
            sb.appendLine("${coffee.name} (${coffee.roaster})")
        }
        if (recipe != null) {
            sb.appendLine("Método: ${recipe.method.displayName}")
        }
        val flowStr = session.flowRateFormatted?.let { " · $it" }.orEmpty()
        sb.appendLine("Extracción: ${session.dosageIn} g → ${session.dosageOut} g (${session.ratioFormatted}) en ${session.formattedActualTime}$flowStr")
        val equip = buildList {
            session.grinder?.let { add(it) }
            session.grindSetting?.let { add("Ajuste $it") }
            if (recipe?.method?.usesBasket == true) session.basketType?.let { add("Cesta $it") }
        }.joinToString(" · ")
        if (equip.isNotBlank()) sb.appendLine("Equipo: $equip")
        session.extractionStatusFor(recipe?.method)?.let {
            sb.appendLine("Resultado: ${it.displayName}")
        }
        if (!session.tastingNotes.isNullOrBlank()) {
            sb.appendLine("Notas de cata: ${session.tastingNotes}")
        }
        if (!session.adjustmentNote.isNullOrBlank()) {
            sb.appendLine("Ajuste: ${session.adjustmentNote}")
        }
        sb.appendLine()
        sb.append("Registrado con BrewLog · labjc.es")
        return sb.toString()
    }

    /** Abre el selector nativo de Android para compartir un texto. */
    fun shareText(context: Context, subject: String, text: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(sendIntent, "Compartir con…"))
    }
}
