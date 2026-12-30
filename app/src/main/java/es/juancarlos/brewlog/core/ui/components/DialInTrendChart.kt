package es.juancarlos.brewlog.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import es.juancarlos.brewlog.core.ui.theme.DefectRed
import es.juancarlos.brewlog.core.ui.theme.FreshOptimal
import es.juancarlos.brewlog.core.ui.theme.FreshResting
import es.juancarlos.brewlog.core.ui.theme.brewCardBorder
import es.juancarlos.brewlog.core.ui.theme.brewCardColors
import es.juancarlos.brewlog.core.ui.theme.brewCardPadding
import es.juancarlos.brewlog.feature.brew.domain.model.BrewSession
import es.juancarlos.brewlog.feature.brew.domain.model.ExtractionStatus
import es.juancarlos.brewlog.feature.recipe.domain.model.BrewMethod
import es.juancarlos.brewlog.feature.recipe.domain.model.formatDurationSeconds
import kotlin.math.max
import kotlin.math.min

/**
 * Gráfico de tendencia de calibrado (Dial-In) para las últimas sesiones de una receta.
 * Muestra el tiempo de extracción de cada intento sobre la franja verde óptima del método.
 */
@Composable
fun DialInTrendChart(
    sessions: List<BrewSession>,
    method: BrewMethod,
    modifier: Modifier = Modifier
) {
    val timedSessions = remember(sessions) {
        sessions
            .filter { it.actualTime > 0 }
            .sortedBy { it.date }
            .takeLast(10)
    }
    if (!method.usesTimer || timedSessions.size < 2) return

    val optMin = method.optimalTimeMinSec
    val optMax = method.optimalTimeMaxSec
    val dataMin = timedSessions.minOf { it.actualTime }
    val dataMax = timedSessions.maxOf { it.actualTime }
    val pad = max(4, ((optMax - optMin) * 0.35).toInt())
    val yMin = max(0, min(dataMin, optMin) - pad)
    val yMax = max(dataMax, optMax) + pad
    val yRange = (yMax - yMin).coerceAtLeast(1)

    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = brewCardColors(),
        border = brewCardBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(brewCardPadding()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Evolución del calibrado",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Óptimo: ${formatDurationSeconds(optMin)}–${formatDurationSeconds(optMax)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = FreshOptimal,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.height(110.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatDurationSeconds(yMax),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatDurationSeconds((optMin + optMax) / 2),
                        style = MaterialTheme.typography.labelSmall,
                        color = FreshOptimal
                    )
                    Text(
                        text = formatDurationSeconds(yMin),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .height(110.dp)
                ) {
                    val horizontalPad = 10.dp.toPx()
                    val verticalPad = 8.dp.toPx()
                    val plotW = (size.width - horizontalPad * 2).coerceAtLeast(1f)
                    val plotH = (size.height - verticalPad * 2).coerceAtLeast(1f)

                    fun yFor(sec: Int): Float {
                        val norm = (sec - yMin).toFloat() / yRange.toFloat()
                        return verticalPad + plotH * (1f - norm.coerceIn(0f, 1f))
                    }

                    // Optimal band
                    val topOptY = yFor(optMax)
                    val botOptY = yFor(optMin)
                    drawRect(
                        color = FreshOptimal.copy(alpha = 0.16f),
                        topLeft = Offset(horizontalPad, topOptY),
                        size = Size(plotW, (botOptY - topOptY).coerceAtLeast(2f))
                    )

                    // Dashed optimal boundary lines
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                    drawLine(
                        color = FreshOptimal.copy(alpha = 0.5f),
                        start = Offset(horizontalPad, topOptY),
                        end = Offset(horizontalPad + plotW, topOptY),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dashEffect
                    )
                    drawLine(
                        color = FreshOptimal.copy(alpha = 0.5f),
                        start = Offset(horizontalPad, botOptY),
                        end = Offset(horizontalPad + plotW, botOptY),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dashEffect
                    )

                    // Subtle baseline
                    drawLine(
                        color = gridColor.copy(alpha = 0.5f),
                        start = Offset(horizontalPad, verticalPad + plotH),
                        end = Offset(horizontalPad + plotW, verticalPad + plotH),
                        strokeWidth = 1.dp.toPx()
                    )

                    val stepX = plotW / (timedSessions.size - 1).coerceAtLeast(1)
                    val points = timedSessions.mapIndexed { idx, s ->
                        Offset(
                            x = horizontalPad + idx * stepX,
                            y = yFor(s.actualTime)
                        )
                    }

                    val path = Path().apply {
                        points.forEachIndexed { idx, pt ->
                            if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = lineColor.copy(alpha = 0.75f),
                        style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                    )

                    points.forEachIndexed { idx, pt ->
                        val status = timedSessions[idx].extractionStatusFor(method)
                        val dotColor: Color = when (status) {
                            ExtractionStatus.OPTIMAL -> FreshOptimal
                            ExtractionStatus.UNDER_EXTRACTED -> FreshResting
                            ExtractionStatus.OVER_EXTRACTED -> DefectRed
                            null -> lineColor
                        }
                        drawCircle(
                            color = dotColor,
                            radius = 4.8.dp.toPx(),
                            center = pt
                        )
                    }
                }
            }

            val latest = timedSessions.last()
            val latestStatus = latest.extractionStatusFor(method)?.displayName ?: "Registrada"
            Text(
                text = "Últimas ${timedSessions.size} extracciones · Más reciente: ${latest.formattedActualTime} ($latestStatus)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
