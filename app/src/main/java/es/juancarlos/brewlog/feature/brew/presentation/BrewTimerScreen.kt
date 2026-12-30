package es.juancarlos.brewlog.feature.brew.presentation

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import es.juancarlos.brewlog.core.data.EquipmentDefaults
import es.juancarlos.brewlog.core.ui.components.CustomTimerEditor
import es.juancarlos.brewlog.core.ui.components.ExtractionStatusBadge
import es.juancarlos.brewlog.core.ui.components.MethodBadge
import es.juancarlos.brewlog.core.ui.components.RatingStars
import es.juancarlos.brewlog.core.ui.theme.DefectRed
import es.juancarlos.brewlog.core.ui.theme.FreshOptimal
import es.juancarlos.brewlog.core.ui.theme.FreshResting
import es.juancarlos.brewlog.core.ui.theme.LocalUserPreferences
import es.juancarlos.brewlog.core.ui.theme.StarGold
import es.juancarlos.brewlog.core.ui.theme.brewCardBorder
import es.juancarlos.brewlog.core.ui.theme.brewCardColors
import es.juancarlos.brewlog.feature.brew.domain.model.DefectType
import es.juancarlos.brewlog.feature.flavorwheel.domain.FlavorWheelData
import es.juancarlos.brewlog.feature.recipe.domain.model.formatDurationSeconds
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrewTimerScreen(
    onBack: () -> Unit,
    onSessionSaved: () -> Unit,
    onOpenFlavorWheel: (List<String>) -> Unit = {},
    selectedWheelNotes: List<String>? = null,
    onConsumeWheelNotes: () -> Unit = {},
    viewModel: BrewTimerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current
    val prefs = LocalUserPreferences.current
    val hapticsEnabled = prefs.timerHapticsEnabled
    val soundEnabled = prefs.timerSoundEnabled
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showExitConfirm by remember { mutableStateOf(false) }
    var showCustomTimerSheet by remember { mutableStateOf(false) }

    // Mantiene la pantalla encendida mientras el cronómetro esté en marcha
    DisposableEffect(view, uiState.isRunning) {
        view.keepScreenOn = uiState.isRunning
        onDispose { view.keepScreenOn = false }
    }

    val toneGenerator = remember {
        runCatching { ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75) }.getOrNull()
    }
    DisposableEffect(toneGenerator) {
        onDispose { runCatching { toneGenerator?.release() } }
    }

    val hasActiveTimerProgress = !uiState.isEvaluating && (uiState.isRunning || uiState.elapsedMillis > 0L)
    BackHandler(enabled = hasActiveTimerProgress) {
        showExitConfirm = true
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            title = { Text("¿Salir de la extracción?") },
            text = { Text("El temporizador está en marcha y se perderá el tiempo actual.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitConfirm = false
                        viewModel.pauseTimer()
                        onBack()
                    }
                ) { Text("Salir", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) { Text("Seguir") }
            }
        )
    }

    LaunchedEffect(selectedWheelNotes) {
        if (!selectedWheelNotes.isNullOrEmpty()) {
            viewModel.applyTastingNotesFromWheel(selectedWheelNotes)
            onConsumeWheelNotes()
        }
    }

    // Aviso háptico y sonoro opcional al cambiar de fase/pausa, entrar en zona óptima o llegar a Fin
    LaunchedEffect(uiState.phase, uiState.currentStageIndex) {
        val reachedEnd = uiState.phase == BrewPhase.FINISHED && uiState.elapsedMillis > 0L
        if (uiState.isRunning || reachedEnd) {
            if (hapticsEnabled) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            if (soundEnabled) {
                val tone = when (uiState.phase) {
                    BrewPhase.OPTIMAL, BrewPhase.FINISHED -> ToneGenerator.TONE_PROP_ACK
                    else -> ToneGenerator.TONE_PROP_BEEP
                }
                val duration = if (reachedEnd) 320 else 180
                runCatching { toneGenerator?.startTone(tone, duration) }
            }
        }
    }

    // Hoja inferior para editar sobre la marcha las fases personalizadas (Pausa -> Continuar -> Fin)
    val currentRecipe = uiState.recipe
    if (showCustomTimerSheet && currentRecipe != null && currentRecipe.method.usesTimer) {
        ModalBottomSheet(
            onDismissRequest = { showCustomTimerSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Personalizar fases del cronómetro",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                CustomTimerEditor(
                    method = currentRecipe.method,
                    steps = uiState.customTimerSteps,
                    onAddStep = viewModel::onAddCustomTimerStep,
                    onUpdateStep = viewModel::onUpdateCustomTimerStep,
                    onRemoveStep = viewModel::onRemoveCustomTimerStep,
                    onMoveStep = viewModel::onMoveCustomTimerStep,
                    onLoadMethodPreset = viewModel::onLoadMethodTimerPreset,
                    onClearSteps = viewModel::onClearCustomTimerSteps
                )

                if (uiState.customTimerSteps.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = "Detener automáticamente en Fin",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Para el cronómetro y avisa al acabar el último tramo",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = uiState.autoStopAtEnd,
                            onCheckedChange = viewModel::onAutoStopAtEndChange
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showCustomTimerSheet = false },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Usar ahora")
                    }
                    Button(
                        onClick = {
                            showCustomTimerSheet = false
                            viewModel.saveCustomStepsToRecipe {
                                scope.launch {
                                    snackbarHostState.showSnackbar("Cronómetro guardado en la receta")
                                }
                            }
                        },
                        modifier = Modifier.weight(1.2f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Guardar en receta")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (uiState.isEvaluating) "Registrar extracción" else "Temporizador de extracción"
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            when {
                                uiState.isEvaluating && uiState.recipe?.method?.usesTimer == true ->
                                    viewModel.backToTimer()
                                hasActiveTimerProgress -> showExitConfirm = true
                                else -> onBack()
                            }
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    if (!uiState.isEvaluating && uiState.recipe?.method?.usesTimer == true) {
                        IconButton(onClick = { showCustomTimerSheet = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Personalizar fases del cronómetro"
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        AnimatedContent(
            targetState = uiState.isEvaluating,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            label = "brew_timer_content"
        ) { evaluating ->
            if (!evaluating) {
                TimerStage(
                    uiState = uiState,
                    onToggleTimer = viewModel::toggleTimer,
                    onReset = viewModel::resetTimer,
                    onFinish = viewModel::proceedToEvaluation,
                    onCustomizeTimer = { showCustomTimerSheet = true }
                )
            } else {
                EvaluationStage(
                    uiState = uiState,
                    onActualTimeChange = viewModel::onActualTimeChange,
                    onDosageInChange = viewModel::onDosageInChange,
                    onDosageOutChange = viewModel::onDosageOutChange,
                    onRatingChange = viewModel::onRatingChange,
                    onDefectSelected = viewModel::onDefectSelected,
                    onApplySuggestion = viewModel::applyDefectSuggestion,
                    onAdjustmentNoteChange = viewModel::onAdjustmentNoteChange,
                    onTastingNotesChange = viewModel::onTastingNotesChange,
                    onToggleTastingNote = viewModel::toggleTastingNote,
                    onOpenFlavorWheel = onOpenFlavorWheel,
                    onGrinderChange = viewModel::onGrinderChange,
                    onGrindSettingChange = viewModel::onGrindSettingChange,
                    onBasketTypeChange = viewModel::onBasketTypeChange,
                    onSave = { viewModel.saveSession(onSessionSaved) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TimerStage(
    uiState: BrewTimerUiState,
    onToggleTimer: () -> Unit,
    onReset: () -> Unit,
    onFinish: () -> Unit,
    onCustomizeTimer: () -> Unit
) {
    val recipe = uiState.recipe
    val animatedProgress by animateFloatAsState(
        targetValue = uiState.progress,
        label = "timer_progress"
    )

    val targetPhaseColor = when (uiState.phase) {
        BrewPhase.READY -> MaterialTheme.colorScheme.primary
        BrewPhase.BLOOM -> StarGold
        BrewPhase.UNDER_TARGET -> if (uiState.usesCustomTimer) MaterialTheme.colorScheme.primary else FreshResting
        BrewPhase.OPTIMAL -> FreshOptimal
        BrewPhase.OVER_TARGET -> DefectRed
        BrewPhase.FINISHED -> FreshOptimal
    }
    val phaseColor by animateColorAsState(targetValue = targetPhaseColor, label = "phase_color")

    val phaseLabel = when {
        uiState.phase == BrewPhase.READY -> if (uiState.usesCustomTimer) {
            "Cronómetro personalizado · ${uiState.customTimerSteps.size} tramos"
        } else {
            "Listo para empezar"
        }
        uiState.phase == BrewPhase.FINISHED -> "🏁 ¡Fin del cronómetro!"
        uiState.usesCustomTimer && uiState.isCurrentlyInPause ->
            "⏸ ${uiState.currentStage?.title ?: "Pausa"} · quedan ${formatDurationSeconds(uiState.stageRemainingSeconds)}"
        uiState.usesCustomTimer ->
            "▶ ${uiState.currentStage?.title ?: "Continuar"} · quedan ${formatDurationSeconds(uiState.stageRemainingSeconds)}"
        uiState.isCurrentlyInPause && uiState.phase != BrewPhase.OPTIMAL && uiState.phase != BrewPhase.OVER_TARGET ->
            "⏸ ${uiState.currentStage?.title ?: "Pausa"} · quedan ${formatDurationSeconds(uiState.stageRemainingSeconds)}"
        uiState.phase == BrewPhase.BLOOM -> "⏸ Fase de Bloom · quedan ${formatDurationSeconds(uiState.stageRemainingSeconds)}"
        uiState.phase == BrewPhase.UNDER_TARGET -> "Extracción en curso · ${uiState.currentStage?.title ?: "Subextracción"}"
        uiState.phase == BrewPhase.OPTIMAL -> "Zona óptima · ¡Punto ideal!"
        else -> "Sobreextracción · Corta ya"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Recipe summary header
        if (recipe != null) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = brewCardColors(),
                border = brewCardBorder(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MethodBadge(method = recipe.method)
                        Text(
                            text = "${recipe.waterTemp}°C · ${recipe.grindSize}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = uiState.coffee?.name ?: "Receta",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${uiState.dosageIn}g café → ${uiState.dosageOut}g salida (${uiState.evaluationRatioFormatted}) · Obj: ${recipe.formattedTargetTime}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Phase pill
        Surface(
            color = phaseColor.copy(alpha = 0.14f),
            contentColor = phaseColor,
            shape = RoundedCornerShape(20.dp)
        ) {
            Text(
                text = phaseLabel,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
            )
        }

        // Anillo circular: tramos personalizados (Pausa/Continuar -> Fin) o semáforo estándar
        val bloomColor = StarGold
        val underColor = FreshResting
        val optimalColor = FreshOptimal
        val overColor = DefectRed
        val customContinueColor = MaterialTheme.colorScheme.primary
        Box(
            modifier = Modifier.size(264.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 15.dp.toPx()
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

                if (uiState.usesCustomTimer) {
                    // Dibujo por tramos personalizados: cada pausa en dorado y cada tramo activo en primario
                    val total = uiState.customTotalSeconds.coerceAtLeast(1).toFloat()
                    val prog = animatedProgress
                    uiState.activeStages.forEach { stage ->
                        val segStart = (stage.startSec / total).coerceIn(0f, 1f)
                        val segEnd = (stage.endSec / total).coerceIn(0f, 1f)
                        val segSweep = (segEnd - segStart).coerceAtLeast(0f)
                        val segColor = if (stage.isPause) bloomColor else customContinueColor
                        if (segSweep > 0f) {
                            // Pista de referencia translúcida con ligero hueco entre tramos
                            val gapDeg = if (uiState.activeStages.size > 1) 1.5f else 0f
                            val trackSweep = (360f * segSweep - gapDeg).coerceAtLeast(1f)
                            drawArc(
                                color = segColor.copy(alpha = 0.24f),
                                startAngle = -90f + 360f * segStart,
                                sweepAngle = trackSweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                            )
                            // Progreso activo del tramo actual/completado
                            if (prog > segStart) {
                                val filledEnd = prog.coerceAtMost(segEnd)
                                val filledSweep = ((filledEnd - segStart) * 360f - gapDeg / 2f).coerceAtLeast(0f)
                                if (filledSweep > 0f) {
                                    drawArc(
                                        color = if (uiState.hasReachedCustomEnd) optimalColor else segColor,
                                        startAngle = -90f + 360f * segStart,
                                        sweepAngle = filledSweep,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    val bloomFrac = uiState.bloomFraction
                    val optStartFrac = uiState.optimalStartFraction
                    val optEndFrac = uiState.optimalEndFraction

                    // 1. Pista de referencia semafórica (Bloom -> Ámbar -> Verde -> Rojo)
                    if (bloomFrac > 0f) {
                        drawArc(
                            color = bloomColor.copy(alpha = 0.24f),
                            startAngle = -90f,
                            sweepAngle = 360f * bloomFrac,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                        )
                    }

                    val underStart = bloomFrac
                    val underSweep = (optStartFrac - underStart).coerceAtLeast(0f)
                    if (underSweep > 0f) {
                        drawArc(
                            color = underColor.copy(alpha = 0.22f),
                            startAngle = -90f + 360f * underStart,
                            sweepAngle = 360f * underSweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                        )
                    }

                    val optSweep = (optEndFrac - optStartFrac).coerceAtLeast(0f)
                    if (optSweep > 0f) {
                        drawArc(
                            color = optimalColor.copy(alpha = 0.28f),
                            startAngle = -90f + 360f * optStartFrac,
                            sweepAngle = 360f * optSweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                        )
                    }

                    val overSweep = (1f - optEndFrac).coerceAtLeast(0f)
                    if (overSweep > 0f) {
                        drawArc(
                            color = overColor.copy(alpha = 0.24f),
                            startAngle = -90f + 360f * optEndFrac,
                            sweepAngle = 360f * overSweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                        )
                    }

                    // 2. Progreso segmentado por color de zona
                    val prog = animatedProgress
                    if (prog > 0f) {
                        if (bloomFrac > 0f) {
                            val seg = prog.coerceAtMost(bloomFrac)
                            drawArc(
                                color = bloomColor,
                                startAngle = -90f,
                                sweepAngle = 360f * seg,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                            )
                        }
                        if (prog > underStart) {
                            val segEnd = prog.coerceAtMost(optStartFrac)
                            val segSweep = (segEnd - underStart).coerceAtLeast(0f)
                            if (segSweep > 0f) {
                                drawArc(
                                    color = underColor,
                                    startAngle = -90f + 360f * underStart,
                                    sweepAngle = 360f * segSweep,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                                )
                            }
                        }
                        if (prog > optStartFrac) {
                            val segEnd = prog.coerceAtMost(optEndFrac)
                            val segSweep = (segEnd - optStartFrac).coerceAtLeast(0f)
                            if (segSweep > 0f) {
                                drawArc(
                                    color = optimalColor,
                                    startAngle = -90f + 360f * optStartFrac,
                                    sweepAngle = 360f * segSweep,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                                )
                            }
                        }
                        if (prog > optEndFrac) {
                            val segSweep = (prog - optEndFrac).coerceAtLeast(0f)
                            if (segSweep > 0f) {
                                drawArc(
                                    color = overColor,
                                    startAngle = -90f + 360f * optEndFrac,
                                    sweepAngle = 360f * segSweep,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                                )
                            }
                        }
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = uiState.formattedElapsed,
                    style = MaterialTheme.typography.displayMedium,
                    color = phaseColor
                )
                if (recipe != null) {
                    Text(
                        text = if (uiState.usesCustomTimer) {
                            "Fin en ${formatDurationSeconds(uiState.customTotalSeconds)}"
                        } else {
                            "Óptima ${formatDurationSeconds(uiState.optimalStartSeconds)}–${formatDurationSeconds(uiState.optimalEndSeconds)}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Leyenda de zonas del anillo
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (uiState.usesCustomTimer) {
                TrafficZoneDot(color = StarGold, label = "Pausa")
                TrafficZoneDot(color = MaterialTheme.colorScheme.primary, label = "Continuar")
                TrafficZoneDot(color = FreshOptimal, label = "Fin ${formatDurationSeconds(uiState.customTotalSeconds)}")
            } else {
                TrafficZoneDot(color = FreshResting, label = "<${formatDurationSeconds(uiState.optimalStartSeconds)}")
                TrafficZoneDot(
                    color = FreshOptimal,
                    label = "${formatDurationSeconds(uiState.optimalStartSeconds)}–${formatDurationSeconds(uiState.optimalEndSeconds)}"
                )
                TrafficZoneDot(color = DefectRed, label = ">${formatDurationSeconds(uiState.optimalEndSeconds)}")
            }
        }

        // Play / Pause / Reset controls
        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilledTonalIconButton(
                onClick = onReset,
                modifier = Modifier.size(56.dp),
                shape = CircleShape
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Reiniciar")
            }

            FilledIconButton(
                onClick = onToggleTimer,
                modifier = Modifier.size(76.dp),
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector = if (uiState.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (uiState.isRunning) "Pausar" else "Iniciar",
                    modifier = Modifier.size(36.dp)
                )
            }

            FilledTonalIconButton(
                onClick = onFinish,
                modifier = Modifier.size(56.dp),
                shape = CircleShape
            ) {
                Icon(Icons.Rounded.Check, contentDescription = "Finalizar")
            }
        }

        // Guía en vivo de fases (tramos personalizados o periodos de infusión del método)
        if (recipe != null && (uiState.activeStages.size > 1 || uiState.usesCustomTimer || recipe.method.usesTimer)) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = brewCardColors(),
                border = brewCardBorder(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (uiState.usesCustomTimer) "Cronómetro personalizado" else "Periodos de infusión",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        TextButton(onClick = onCustomizeTimer) {
                            Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (uiState.usesCustomTimer) "Editar" else "Personalizar")
                        }
                    }

                    // Cadena rápida visual cuando hay fases personalizadas
                    if (uiState.usesCustomTimer) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            uiState.customTimerSteps.forEachIndexed { idx, step ->
                                val isDone = uiState.currentStageIndex > idx
                                val isCurrent = uiState.currentStageIndex == idx && (uiState.isRunning || uiState.elapsedMillis > 0L)
                                Surface(
                                    color = when {
                                        isCurrent -> MaterialTheme.colorScheme.primary
                                        isDone -> FreshOptimal.copy(alpha = 0.2f)
                                        step.kind == es.juancarlos.brewlog.feature.recipe.domain.model.TimerStepKind.PAUSE ->
                                            StarGold.copy(alpha = 0.2f)
                                        else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "${if (isDone) "✓ " else ""}${step.compactSummary}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isCurrent) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Surface(
                                color = if (uiState.hasReachedCustomEnd) FreshOptimal else FreshOptimal.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "🏁 Fin",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (uiState.hasReachedCustomEnd) Color.White else FreshOptimal,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    uiState.activeStages.forEachIndexed { idx, stage ->
                        val isCurrent = idx == uiState.currentStageIndex
                        val isCompleted = uiState.currentStageIndex > idx
                        val waterTag = stage.waterTargetPercent?.let { pct ->
                            " · hasta ${(uiState.targetDosageOut * pct / 100.0).toInt()} g"
                        } ?: ""
                        Surface(
                            color = if (isCurrent) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                            } else {
                                Color.Transparent
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(
                                    horizontal = if (isCurrent) 10.dp else 4.dp,
                                    vertical = 6.dp
                                ),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                val statusPrefix = when {
                                    isCompleted -> "✓ "
                                    isCurrent -> "▶ "
                                    else -> ""
                                }
                                val pausePrefix = if (stage.isPause) "⏸ " else ""
                                val activeCountdown = if (isCurrent && (uiState.isRunning || uiState.elapsedMillis > 0L) && uiState.stageRemainingSeconds > 0) {
                                    " · quedan ${formatDurationSeconds(uiState.stageRemainingSeconds)}"
                                } else ""
                                Text(
                                    text = "$statusPrefix$pausePrefix${stage.title} (${formatDurationSeconds(stage.startSec)}–${formatDurationSeconds(stage.endSec)}$waterTag)$activeCountdown",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isCurrent) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                                Text(
                                    text = stage.instruction,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Hito final "Fin" en la lista cuando el usuario definió tramos personalizados
                    if (uiState.usesCustomTimer) {
                        Surface(
                            color = if (uiState.hasReachedCustomEnd) {
                                FreshOptimal.copy(alpha = 0.22f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Flag,
                                    contentDescription = null,
                                    tint = FreshOptimal,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (uiState.hasReachedCustomEnd) {
                                        "Fin alcanzado (${formatDurationSeconds(uiState.customTotalSeconds)}) · Listo para valorar"
                                    } else {
                                        "Fin (${formatDurationSeconds(uiState.customTotalSeconds)})${if (uiState.autoStopAtEnd) " · parada automática" else ""}"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = FreshOptimal
                                )
                            }
                        }
                    }
                }
            }
        }

        if (!recipe?.notes.isNullOrBlank()) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Notas de la receta",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = recipe!!.notes!!,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        Button(
            onClick = onFinish,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Rounded.Check, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Finalizar y valorar taza")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EvaluationStage(
    uiState: BrewTimerUiState,
    onActualTimeChange: (String) -> Unit,
    onDosageInChange: (String) -> Unit,
    onDosageOutChange: (String) -> Unit,
    onRatingChange: (Int) -> Unit,
    onDefectSelected: (DefectType) -> Unit,
    onApplySuggestion: () -> Unit,
    onAdjustmentNoteChange: (String) -> Unit,
    onTastingNotesChange: (String) -> Unit,
    onToggleTastingNote: (String) -> Unit,
    onOpenFlavorWheel: (List<String>) -> Unit,
    onGrinderChange: (String) -> Unit,
    onGrindSettingChange: (String) -> Unit,
    onBasketTypeChange: (String) -> Unit,
    onSave: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Preparation guide for methods without stopwatch (Moka, Cold Brew)
        val recipe = uiState.recipe
        if (recipe != null && !recipe.method.usesTimer && recipe.method.stages.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MethodBadge(method = recipe.method)
                        Text(
                            text = "${recipe.dosageIn}g → ${recipe.dosageOut}g (${recipe.ratioFormatted})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    Text(
                        text = "Guía de preparación (sin temporizador)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    recipe.method.stages.forEachIndexed { idx, stage ->
                        Text(
                            text = "${idx + 1}. ${stage.title}: ${stage.instruction}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        // Rating Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = brewCardColors(),
            border = brewCardBorder(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "¿Cómo ha salido esta taza?",
                    style = MaterialTheme.typography.titleMedium
                )
                RatingStars(
                    rating = uiState.rating,
                    starSize = 38.dp,
                    onRatingChange = onRatingChange
                )
                Text(
                    text = when (uiState.rating) {
                        1 -> "Para olvidar"
                        2 -> "Mejorable"
                        3 -> "Correcta"
                        4 -> "Muy rica"
                        else -> "¡Taza espectacular!"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Actual parameters
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = uiState.actualTimeSeconds,
                onValueChange = onActualTimeChange,
                label = { Text("Tiempo (s)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = uiState.dosageIn,
                onValueChange = onDosageInChange,
                label = { Text("Café (g)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = uiState.dosageOut,
                onValueChange = onDosageOutChange,
                label = { Text("Salida (g)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Ratio ${uiState.evaluationRatioFormatted} · Caudal ${uiState.evaluationFlowRateFormatted}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            uiState.evaluationStatus?.let { ExtractionStatusBadge(status = it) }
        }

        // Grinder & grind setting (hidden for pre-ground coffees)
        if (!uiState.isCoffeePreGround) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = uiState.grindSetting,
                    onValueChange = onGrindSettingChange,
                    label = { Text("Ajuste molienda") },
                    placeholder = { Text("0.6.1 / 4") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = uiState.grinder,
                    onValueChange = onGrinderChange,
                    label = { Text("Molinillo") },
                    singleLine = true,
                    modifier = Modifier.weight(1.3f)
                )
            }
        }

        if (uiState.recipe?.method?.usesBasket == true) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                EquipmentDefaults.baskets.forEach { basket ->
                    FilterChip(
                        selected = uiState.basketType == basket,
                        onClick = { onBasketTypeChange(if (uiState.basketType == basket) "" else basket) },
                        label = { Text("Cesta $basket") }
                    )
                }
            }
        }

        // Defect selector
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "¿Notaste algún defecto? (opcional)",
                style = MaterialTheme.typography.titleSmall
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                DefectType.entries.forEach { defect ->
                    FilterChip(
                        selected = uiState.selectedDefect == defect,
                        onClick = { onDefectSelected(defect) },
                        label = { Text(defect.displayName) }
                    )
                }
            }
        }

        // Dial-in Coach Card when a defect is selected
        uiState.selectedDefect?.let { defect ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Asistente de ajuste · ${defect.cause}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                    Text(
                        text = defect.suggestion,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    TextButton(onClick = onApplySuggestion) {
                        Text("Copiar como nota de ajuste")
                    }
                }
            }
        }

        // Tasting notes chips + SCAA Flavor Wheel access
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Notas de cata percibidas",
                    style = MaterialTheme.typography.titleSmall
                )
                TextButton(
                    onClick = {
                        val currentList = uiState.tastingNotes
                            .split(",", ";", "·")
                            .map { it.trim() }
                            .filter { it.isNotBlank() }
                        onOpenFlavorWheel(currentList)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DonutLarge,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Rueda de sabores")
                }
            }

            val activeNotes = remember(uiState.tastingNotes) {
                uiState.tastingNotes
                    .split(",", ";", "·")
                    .map { it.trim().lowercase() }
                    .filter { it.isNotBlank() }
                    .toSet()
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FlavorWheelData.quickTastingNotes.forEach { note ->
                    FilterChip(
                        selected = note.lowercase() in activeNotes,
                        onClick = { onToggleTastingNote(note) },
                        label = { Text(note) }
                    )
                }
            }

            OutlinedTextField(
                value = uiState.tastingNotes,
                onValueChange = onTastingNotesChange,
                label = { Text("Notas de cata") },
                placeholder = { Text("Ej. Chocolate, avellana, naranja...") },
                minLines = 2,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )
        }

        OutlinedTextField(
            value = uiState.adjustmentNote,
            onValueChange = onAdjustmentNoteChange,
            label = { Text("Nota de ajuste para la próxima") },
            placeholder = { Text("Ej. Cerrar molino 1 click, subir a 94°C...") },
            minLines = 3,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = onSave,
            enabled = !uiState.isSaving,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Guardar extracción")
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun TrafficZoneDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
