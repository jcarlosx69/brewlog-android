package es.juancarlos.brewlog.feature.recipe.presentation

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeviceThermostat
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import es.juancarlos.brewlog.core.notifications.BrewLogNotificationHelper
import es.juancarlos.brewlog.core.ui.components.ConfirmDeleteDialog
import es.juancarlos.brewlog.core.ui.components.DefectBadge
import es.juancarlos.brewlog.core.ui.components.DialInTrendChart
import es.juancarlos.brewlog.core.ui.components.ExtractionStatusBadge
import es.juancarlos.brewlog.core.ui.components.MethodBadge
import es.juancarlos.brewlog.core.ui.components.MetricTile
import es.juancarlos.brewlog.core.ui.components.RatingStars
import es.juancarlos.brewlog.core.ui.theme.StarGold
import es.juancarlos.brewlog.core.ui.theme.brewCardBorder
import es.juancarlos.brewlog.core.ui.theme.brewCardColors
import es.juancarlos.brewlog.core.ui.theme.brewCardPadding
import es.juancarlos.brewlog.core.util.DateFormatters
import es.juancarlos.brewlog.core.util.ShareHelper
import es.juancarlos.brewlog.feature.brew.domain.model.BrewSession
import es.juancarlos.brewlog.feature.coffee.domain.model.CoffeeFormat
import es.juancarlos.brewlog.feature.recipe.domain.model.BrewMethod
import es.juancarlos.brewlog.feature.recipe.domain.model.formatDurationSeconds
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(
    onBack: () -> Unit,
    onEditRecipe: (Long) -> Unit,
    onCoffeeClick: (Long) -> Unit,
    onStartBrew: (Long, Double?) -> Unit,
    onRecipeCloned: (Long) -> Unit,
    viewModel: RecipeDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showCloneDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val recipe = uiState.recipe

    // Permiso para programar aviso local de fin de maceración en Cold Brew
    val coldBrewPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val current = uiState.recipe
        if (granted && current != null) {
            BrewLogNotificationHelper.scheduleColdBrewReady(
                context = context,
                recipeId = current.id,
                coffeeName = uiState.coffee?.name ?: "Cold Brew",
                delaySeconds = current.targetTime,
                durationLabel = current.formattedTargetTime
            )
            scope.launch {
                snackbarHostState.showSnackbar("Aviso programado: te notificaremos en ${current.formattedTargetTime}")
            }
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Permiso de notificaciones necesario para el aviso de Cold Brew")
            }
        }
    }
    val canCloneForGrinder = recipe != null &&
        uiState.coffee?.format != CoffeeFormat.PRE_GROUND &&
        uiState.availableGrinders.isNotEmpty()

    if (showDeleteDialog && recipe != null) {
        ConfirmDeleteDialog(
            title = "Eliminar receta",
            message = "Se eliminará esta receta y todo su historial de extracciones. ¿Continuar?",
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteRecipe(onDeleted = onBack)
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    if (showCloneDialog && recipe != null) {
        AlertDialog(
            onDismissRequest = { showCloneDialog = false },
            title = { Text("Clonar para otro molino") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Elige el molino destino. Se creará una copia de esta receta lista para calibrar sus clics.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    uiState.availableGrinders.forEach { grinderName ->
                        val isSame = grinderName.equals(recipe.grinder, ignoreCase = true)
                        Surface(
                            color = if (isSame) {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            } else {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showCloneDialog = false
                                    viewModel.cloneRecipeForGrinder(grinderName) { newId ->
                                        onRecipeCloned(newId)
                                    }
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = if (isSame) "$grinderName (actual)" else grinderName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = recipe.method.suggestedGrindFor(grinderName),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showCloneDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(recipe?.method?.displayName ?: "Receta") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    if (recipe != null) {
                        IconButton(
                            onClick = {
                                val nextFav = !recipe.isFavorite
                                viewModel.toggleFavorite()
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (nextFav) "Añadida a recetas favoritas" else "Quitada de favoritas"
                                    )
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (recipe.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = "Favorita",
                                tint = if (recipe.isFavorite) StarGold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (canCloneForGrinder) {
                            IconButton(onClick = { showCloneDialog = true }) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Clonar para otro molino")
                            }
                        }
                        IconButton(
                            onClick = {
                                val best = uiState.sessions.maxByOrNull { it.rating }
                                val text = ShareHelper.buildRecipeShareText(
                                    recipe = recipe,
                                    coffee = uiState.coffee,
                                    dosageIn = uiState.activeDosageIn,
                                    dosageOut = uiState.activeDosageOut,
                                    bestSession = best
                                )
                                ShareHelper.shareText(
                                    context = context,
                                    subject = "Receta ${recipe.method.displayName} · ${uiState.coffee?.name ?: "BrewLog"}",
                                    text = text
                                )
                            }
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = "Compartir receta")
                        }
                        IconButton(onClick = { onEditRecipe(recipe.id) }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Editar")
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Eliminar")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (recipe == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Cargando receta...")
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Coffee header
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = uiState.coffee != null) {
                            uiState.coffee?.let { onCoffeeClick(it.id) }
                        },
                    shape = RoundedCornerShape(20.dp),
                    colors = brewCardColors(),
                    border = brewCardBorder()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(brewCardPadding()),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            MethodBadge(method = recipe.method)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = uiState.coffee?.name ?: "Café",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            uiState.coffee?.let { coffee ->
                                Text(
                                    text = "${coffee.roaster} · ${coffee.country} · ${coffee.process.displayName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        uiState.averageRating?.let { avg ->
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = StarGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = String.format(Locale.US, "%.1f", avg),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = "${uiState.sessions.size} brews",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Primary CTA: Start Brew Timer OR direct Register for timerless methods (Moka / Cold Brew)
            item {
                val scaledParam = uiState.activeDosageIn.takeIf { uiState.isScaled }
                Button(
                    onClick = { onStartBrew(recipe.id, scaledParam) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when {
                            !recipe.method.usesTimer -> "Ver pasos y registrar extracción"
                            uiState.isScaled -> "Iniciar (${String.format(Locale.US, "%.1f", uiState.activeDosageIn)} g → ${String.format(Locale.US, "%.0f", uiState.activeDosageOut)} g)"
                            else -> "Iniciar extracción con temporizador"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                // Aviso opcional de fin de maceración para recetas de Cold Brew
                if (recipe.method == BrewMethod.COLD_BREW) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !BrewLogNotificationHelper.hasNotificationPermission(context)
                            ) {
                                coldBrewPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                BrewLogNotificationHelper.scheduleColdBrewReady(
                                    context = context,
                                    recipeId = recipe.id,
                                    coffeeName = uiState.coffee?.name ?: "Cold Brew",
                                    delaySeconds = recipe.targetTime,
                                    durationLabel = recipe.formattedTargetTime
                                )
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        "Aviso programado: te notificaremos en ${recipe.formattedTargetTime}"
                                    )
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Avisarme al terminar maceración (${recipe.formattedTargetTime})")
                    }
                }
            }

            // Parameters Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricTile(
                            label = "Dosis café",
                            value = "${String.format(Locale.US, "%.1f", uiState.activeDosageIn)} g",
                            icon = Icons.Rounded.Coffee,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            label = "Agua / Salida",
                            value = "${String.format(Locale.US, "%.0f", uiState.activeDosageOut)} g",
                            icon = Icons.Rounded.WaterDrop,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            label = "Ratio",
                            value = recipe.ratioFormatted,
                            icon = Icons.Rounded.Scale,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricTile(
                            label = "Temperatura",
                            value = "${recipe.waterTemp} °C",
                            icon = Icons.Rounded.DeviceThermostat,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            label = "Tiempo obj.",
                            value = recipe.formattedTargetTime,
                            icon = Icons.Rounded.Timer,
                            modifier = Modifier.weight(1f)
                        )
                        if (recipe.bloomTime != null && recipe.bloomTime > 0) {
                            MetricTile(
                                label = "Bloom",
                                value = formatDurationSeconds(recipe.bloomTime),
                                icon = Icons.Rounded.WaterDrop,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    val grindSubtitle = buildList {
                        add(recipe.grindSize)
                        recipe.grindClicks?.let { add("$it clics") }
                        recipe.grinder?.let { add(it) }
                        if (recipe.method.usesBasket) {
                            recipe.basketType?.let { add("Cesta: $it") }
                        }
                    }.joinToString(" · ")
                    MetricTile(
                        label = "Molienda y equipo",
                        value = grindSubtitle,
                        icon = Icons.Rounded.Grain,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (uiState.coffee?.format != CoffeeFormat.PRE_GROUND) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Sugerencia de molino · ${recipe.method.suggestedGrindFor(recipe.grinder)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Guía de fases: cronómetro personalizado de la receta o periodos recomendados del método
            val stagesToShow = recipe.effectiveStages
            if (stagesToShow.size > 1 || recipe.hasCustomTimer) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = brewCardColors(),
                        border = brewCardBorder(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = when {
                                    recipe.hasCustomTimer ->
                                        "Cronómetro personalizado (${stagesToShow.size} tramos · Fin ${recipe.formattedTargetTime})"
                                    recipe.method.usesTimer ->
                                        "Periodos de infusión (${stagesToShow.size} fases)"
                                    else ->
                                        "Pasos de preparación (${recipe.method.shortName})"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            stagesToShow.forEachIndexed { idx, stage ->
                                val timeTag = if (recipe.method.usesTimer && stage.endSec > 0) {
                                    "${formatDurationSeconds(stage.startSec)}–${formatDurationSeconds(stage.endSec)}"
                                } else {
                                    "Paso ${idx + 1}"
                                }
                                val waterTag = stage.waterTargetPercent?.let { pct ->
                                    val grams = (uiState.activeDosageOut * pct / 100.0).toInt()
                                    " · hasta $grams g"
                                } ?: ""
                                val pausePrefix = if (stage.isPause) "⏸ " else "▶ "
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "$pausePrefix${stage.title} ($timeTag$waterTag)",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = stage.instruction,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (recipe.hasCustomTimer) {
                                Text(
                                    text = "🏁 Fin automático en ${formatDurationSeconds(stagesToShow.last().endSec)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // Interactive Ratio / Dose Scaler
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Escalador de dosis",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Mantiene el ratio ${recipe.ratioFormatted} automáticamente",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (uiState.isScaled) {
                                TextButton(onClick = viewModel::resetScale) {
                                    Icon(
                                        Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Original")
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                FilledTonalIconButton(onClick = { viewModel.adjustScaledDose(-1.0) }) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "Reducir dosis")
                                }
                                Text(
                                    text = "${String.format(Locale.US, "%.1f", uiState.activeDosageIn)} g",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                FilledTonalIconButton(onClick = { viewModel.adjustScaledDose(1.0) }) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Aumentar dosis")
                                }
                            }

                            Text(
                                text = "→ ${String.format(Locale.US, "%.0f", uiState.activeDosageOut)} g",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Recipe Notes
            if (!recipe.notes.isNullOrBlank()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = brewCardColors(),
                        border = brewCardBorder()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(brewCardPadding()),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Notas y pasos",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = recipe.notes,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            // Dial-In Trend Chart (when >= 2 timed sessions)
            if (recipe.method.usesTimer && uiState.sessions.count { it.actualTime > 0 } >= 2) {
                item {
                    DialInTrendChart(
                        sessions = uiState.sessions,
                        method = recipe.method
                    )
                }
            }

            // Past Sessions for this Recipe
            item {
                Text(
                    text = "Extracciones registradas (${uiState.sessions.size})",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            if (uiState.sessions.isEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Todavía no has registrado ninguna extracción con esta receta. ¡Pulsa \"Iniciar extracción\" para cronometrar la primera!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(uiState.sessions, key = { it.id }) { session ->
                    RecipeSessionItem(session = session, method = recipe.method)
                }
            }
        }
    }
}

@Composable
private fun RecipeSessionItem(session: BrewSession, method: BrewMethod) {
    val extractionStatus = session.extractionStatusFor(method)
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = brewCardColors(),
        border = brewCardBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(brewCardPadding()),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = session.date.format(DateFormatters.dayMonthTime),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                RatingStars(rating = session.rating, starSize = 16.dp)
            }

            val flowStr = session.flowRateFormatted?.let { " · $it" } ?: ""
            Text(
                text = "${session.dosageIn}g → ${session.dosageOut}g (${session.ratioFormatted}) · ${session.formattedActualTime}$flowStr",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )

            val equipInfo = buildList {
                session.grinder?.let { add(it) }
                session.grindSetting?.let { add("Ajuste $it") }
                if (method.usesBasket) {
                    session.basketType?.let { add("Cesta $it") }
                }
            }.joinToString(" · ")
            if (equipInfo.isNotBlank()) {
                Text(
                    text = equipInfo,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                extractionStatus?.let { ExtractionStatusBadge(status = it) }
                session.defect?.let { DefectBadge(defect = it) }
            }

            if (!session.tastingNotes.isNullOrBlank()) {
                Text(
                    text = "Cata: ${session.tastingNotes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (!session.adjustmentNote.isNullOrBlank()) {
                Text(
                    text = session.adjustmentNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
