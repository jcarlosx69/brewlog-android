package es.juancarlos.brewlog.core.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Emblema animado de BrewLog (taza de espresso + crema + vapor en movimiento).
 */
@Composable
fun BrewLogEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 112.dp,
    animateSteam: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(label = "steam_transition")
    val steamPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "steam_phase"
    )
    val offsetY = if (animateSteam) -steamPhase * 6f else 0f

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF5C311E), Color(0xFF2B140A))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val scale = w / 108f

            // Subtle decorative ring
            drawCircle(
                color = Color(0x33E3A168),
                radius = 40f * scale,
                style = Stroke(width = 1.4f * scale)
            )

            // Animated steam waves
            val steamAlpha = if (animateSteam) 0.55f + 0.45f * steamPhase else 0.9f
            val steamColor = Color(0xFFE3A168).copy(alpha = steamAlpha)
            listOf(42f to 0f, 53f to -3f, 64f to 0f).forEachIndexed { idx, (xBase, yBase) ->
                val waveShift = if (idx == 1) offsetY * 1.2f else offsetY
                val path = Path().apply {
                    moveTo(xBase * scale, (38f + yBase + waveShift) * scale)
                    cubicTo(
                        (xBase - 3f) * scale, (34f + yBase + waveShift) * scale,
                        (xBase + 3f) * scale, (31f + yBase + waveShift) * scale,
                        xBase * scale, (27f + yBase + waveShift) * scale
                    )
                }
                drawPath(
                    path = path,
                    color = steamColor,
                    style = Stroke(width = 2.8f * scale, cap = StrokeCap.Round)
                )
            }

            // Cup handle
            val handlePath = Path().apply {
                moveTo(71f * scale, 48f * scale)
                lineTo(75f * scale, 48f * scale)
                cubicTo(
                    80f * scale, 48f * scale,
                    82.5f * scale, 51f * scale,
                    82.5f * scale, 55.5f * scale
                )
                cubicTo(
                    82.5f * scale, 60f * scale,
                    80f * scale, 63f * scale,
                    75f * scale, 63f * scale
                )
                lineTo(70f * scale, 63f * scale)
            }
            drawPath(
                path = handlePath,
                color = Color(0xFFFAF3EA),
                style = Stroke(width = 4.2f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Cup body
            val cupPath = Path().apply {
                moveTo(33f * scale, 44f * scale)
                lineTo(73f * scale, 44f * scale)
                lineTo(71f * scale, 62f * scale)
                cubicTo(
                    70f * scale, 69.5f * scale,
                    64f * scale, 74f * scale,
                    53f * scale, 74f * scale
                )
                cubicTo(
                    42f * scale, 74f * scale,
                    36f * scale, 69.5f * scale,
                    35f * scale, 62f * scale
                )
                close()
            }
            drawPath(path = cupPath, color = Color(0xFFFAF3EA))

            // Crema band
            drawRect(
                color = Color(0xFFD48B50),
                topLeft = Offset(35.2f * scale, 46f * scale),
                size = Size(35.6f * scale, 3.6f * scale)
            )

            // Coffee bean emblem inside cup
            drawOval(
                color = Color(0xFF4A2515),
                topLeft = Offset(46f * scale, 53.5f * scale),
                size = Size(14f * scale, 14f * scale)
            )
            val beanCrease = Path().apply {
                moveTo(51.5f * scale, 55f * scale)
                cubicTo(
                    54.5f * scale, 58f * scale,
                    51.5f * scale, 63f * scale,
                    54.5f * scale, 66f * scale
                )
            }
            drawPath(
                path = beanCrease,
                color = Color(0xFFFAF3EA),
                style = Stroke(width = 1.8f * scale, cap = StrokeCap.Round)
            )

            // Saucer
            drawRoundRect(
                color = Color(0xFFE3A168),
                topLeft = Offset(30f * scale, 76f * scale),
                size = Size(46f * scale, 4.6f * scale),
                cornerRadius = CornerRadius(3f * scale, 3f * scale)
            )
        }
    }
}

/**
 * Sello vectorial minimalista de labjc.es.
 */
@Composable
fun LabJcLogoBadge(
    modifier: Modifier = Modifier,
    onDarkSurface: Boolean = false
) {
    val bgColor = if (onDarkSurface) {
        Color(0x1FFAF3EA)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val borderColor = if (onDarkSurface) {
        Color(0x40E3A168)
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    val primaryText = if (onDarkSurface) {
        Color(0xFFFAF3EA)
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val accentColor = if (onDarkSurface) {
        Color(0xFFE3A168)
    } else {
        MaterialTheme.colorScheme.primary
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Minimal geometric lab flask icon
        Canvas(modifier = Modifier.size(16.dp)) {
            val w = size.width
            val h = size.height
            val flask = Path().apply {
                moveTo(w * 0.36f, h * 0.12f)
                lineTo(w * 0.64f, h * 0.12f)
                moveTo(w * 0.42f, h * 0.12f)
                lineTo(w * 0.42f, h * 0.40f)
                lineTo(w * 0.16f, h * 0.84f)
                lineTo(w * 0.84f, h * 0.84f)
                lineTo(w * 0.58f, h * 0.40f)
                lineTo(w * 0.58f, h * 0.12f)
            }
            drawPath(
                path = flask,
                color = accentColor,
                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawCircle(
                color = accentColor,
                radius = w * 0.08f,
                center = Offset(w * 0.50f, h * 0.68f)
            )
        }

        Text(
            text = buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        color = primaryText.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.sp
                    )
                ) {
                    append("by ")
                }
                withStyle(
                    SpanStyle(
                        color = primaryText,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp
                    )
                ) {
                    append("labjc")
                }
                withStyle(
                    SpanStyle(
                        color = accentColor,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp
                    )
                ) {
                    append(".es")
                }
            }
        )
    }
}
