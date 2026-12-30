package es.juancarlos.brewlog.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import es.juancarlos.brewlog.core.ui.theme.FreshOptimal
import es.juancarlos.brewlog.core.ui.theme.StarGold
import es.juancarlos.brewlog.core.ui.theme.brewCardBorder
import es.juancarlos.brewlog.core.ui.theme.brewCardColors
import es.juancarlos.brewlog.feature.recipe.domain.model.BrewMethod
import es.juancarlos.brewlog.feature.recipe.domain.model.CustomTimerStep
import es.juancarlos.brewlog.feature.recipe.domain.model.TimerStepKind
import es.juancarlos.brewlog.feature.recipe.domain.model.formatDurationSeconds
import es.juancarlos.brewlog.feature.recipe.domain.model.totalDurationSeconds

/**
 * Editor reutilizable de secuencias de cronómetro personalizado:
 * permite encadenar tramos de **Pausa (X s)** y **Continuar (X s)** hasta **Fin**.
 *
 * Se utiliza tanto en el formulario de creación/edición de receta como en la hoja
 * de ajuste rápido dentro de la pantalla del temporizador.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomTimerEditor(
    method: BrewMethod,
    steps: List<CustomTimerStep>,
    onAddStep: (TimerStepKind) -> Unit,
    onUpdateStep: (index: Int, updated: CustomTimerStep) -> Unit,
    onRemoveStep: (index: Int) -> Unit,
    onMoveStep: (fromIndex: Int, toIndex: Int) -> Unit,
    onLoadMethodPreset: () -> Unit,
    onClearSteps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalSeconds = steps.totalDurationSeconds()

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = brewCardColors(),
        border = brewCardBorder(),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Cabecera con título y duración total resultante
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Cronómetro personalizado",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (steps.isEmpty()) {
                            "Opcional: crea tramos de Pausa → Continuar → Fin"
                        } else {
                            "${steps.size} tramos · Total hasta Fin: ${formatDurationSeconds(totalSeconds)}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (steps.isNotEmpty()) {
                    IconButton(onClick = onClearSteps) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = "Volver al cronómetro estándar"
                        )
                    }
                }
            }

            // Cadena visual resumida: Pausa Xs -> Continuar Xs -> ... -> Fin
            if (steps.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    steps.forEachIndexed { idx, step ->
                        val isPause = step.kind == TimerStepKind.PAUSE
                        val pillColor = if (isPause) {
                            StarGold.copy(alpha = 0.22f)
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                color = pillColor,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = step.compactSummary,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "→",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            // Si es el último tramo, mostramos la pastilla de "Fin"
                            if (idx == steps.lastIndex) {
                                Surface(
                                    color = FreshOptimal.copy(alpha = 0.20f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "🏁 Fin (${formatDurationSeconds(totalSeconds)})",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = FreshOptimal,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Lista editable de cada tramo
            steps.forEachIndexed { index, step ->
                CustomTimerStepRow(
                    index = index,
                    totalCount = steps.size,
                    step = step,
                    onUpdate = { onUpdateStep(index, it) },
                    onRemove = { onRemoveStep(index) },
                    onMoveUp = { if (index > 0) onMoveStep(index, index - 1) },
                    onMoveDown = { if (index < steps.lastIndex) onMoveStep(index, index + 1) }
                )
            }

            // Botones rápidos para añadir tramos o cargar la plantilla del método
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = { onAddStep(TimerStepKind.PAUSE) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Pause, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("+ Pausa")
                }
                FilledTonalButton(
                    onClick = { onAddStep(TimerStepKind.CONTINUE) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("+ Continuar")
                }
            }

            // Acción para precargar las fases recomendadas del método actual
            if (method.stages.isNotEmpty()) {
                OutlinedButton(
                    onClick = onLoadMethodPreset,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cargar fases base de ${method.shortName}")
                }
            }

            // Pie informativo indicando el punto de finalización automático
            if (steps.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Flag,
                        contentDescription = null,
                        tint = FreshOptimal,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Fin automático tras el último tramo (${formatDurationSeconds(totalSeconds)}).",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * Fila editable para un tramo individual del cronómetro personalizado.
 */
@Composable
private fun CustomTimerStepRow(
    index: Int,
    totalCount: Int,
    step: CustomTimerStep,
    onUpdate: (CustomTimerStep) -> Unit,
    onRemove: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Línea superior: índice, alternador Pausa/Continuar y acciones de orden/borrado
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${index + 1}.",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    FilterChip(
                        selected = step.kind == TimerStepKind.PAUSE,
                        onClick = { onUpdate(step.copy(kind = TimerStepKind.PAUSE)) },
                        label = { Text("Pausa") }
                    )
                    FilterChip(
                        selected = step.kind == TimerStepKind.CONTINUE,
                        onClick = { onUpdate(step.copy(kind = TimerStepKind.CONTINUE)) },
                        label = { Text("Continuar") }
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (index > 0) {
                        IconButton(onClick = onMoveUp, modifier = Modifier.size(30.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowUpward,
                                contentDescription = "Subir tramo",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    if (index < totalCount - 1) {
                        IconButton(onClick = onMoveDown, modifier = Modifier.size(30.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowDownward,
                                contentDescription = "Bajar tramo",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    IconButton(onClick = onRemove, modifier = Modifier.size(30.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Eliminar tramo",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Línea de duración en segundos (-5s / campo numérico / +5s) y etiqueta opcional
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalIconButton(
                    onClick = {
                        onUpdate(step.copy(durationSeconds = (step.durationSeconds - 5).coerceAtLeast(1)))
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Restar 5 segundos", modifier = Modifier.size(16.dp))
                }

                OutlinedTextField(
                    value = step.durationSeconds.toString(),
                    onValueChange = { raw ->
                        if (raw.all { it.isDigit() } && raw.length <= 4) {
                            val parsed = raw.toIntOrNull()?.coerceIn(1, 3600) ?: 1
                            onUpdate(step.copy(durationSeconds = parsed))
                        }
                    },
                    label = { Text("Seg.") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.width(78.dp)
                )

                FilledTonalIconButton(
                    onClick = {
                        onUpdate(step.copy(durationSeconds = (step.durationSeconds + 5).coerceAtMost(3600)))
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Sumar 5 segundos", modifier = Modifier.size(16.dp))
                }

                OutlinedTextField(
                    value = step.label,
                    onValueChange = { onUpdate(step.copy(label = it)) },
                    label = { Text("Nombre (opc.)") },
                    placeholder = {
                        Text(if (step.kind == TimerStepKind.PAUSE) "Ej. Bloom / Pausa" else "Ej. 1.er vertido")
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
