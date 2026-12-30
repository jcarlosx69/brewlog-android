package es.juancarlos.brewlog.feature.settings.presentation

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import es.juancarlos.brewlog.core.data.BackupImportMode
import es.juancarlos.brewlog.core.data.BackupPreview
import es.juancarlos.brewlog.core.data.CardColorStyle
import es.juancarlos.brewlog.core.data.EquipmentDefaults
import es.juancarlos.brewlog.core.data.ThemeMode
import es.juancarlos.brewlog.core.notifications.BrewLogNotificationHelper
import es.juancarlos.brewlog.core.ui.components.AddGrinderDialog
import es.juancarlos.brewlog.core.ui.components.LabJcLogoBadge
import es.juancarlos.brewlog.core.ui.theme.brewCardBorder
import es.juancarlos.brewlog.core.ui.theme.brewCardColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenGrinderGuide: () -> Unit,
    onOpenProfile: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val prefs by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showAddGrinderDialog by remember { mutableStateOf(false) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }
    var pendingImportJson by remember { mutableStateOf<String?>(null) }
    var pendingImportPreview by remember { mutableStateOf<BackupPreview?>(null) }

    // Petición de permiso POST_NOTIFICATIONS en Android 13+ al activar recordatorios
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.setNotificationsEnabled(true)
            BrewLogNotificationHelper.scheduleDailyReminders(context)
            scope.launch {
                snackbarHostState.showSnackbar("Recordatorios de café activados")
            }
        } else {
            viewModel.setNotificationsEnabled(false)
            scope.launch {
                snackbarHostState.showSnackbar("Permiso de notificaciones denegado")
            }
        }
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        viewModel.exportBackupJson { result ->
            scope.launch {
                result.fold(
                    onSuccess = { json ->
                        val writeRes = withContext(Dispatchers.IO) {
                            runCatching {
                                context.contentResolver.openOutputStream(uri)?.use { out ->
                                    out.write(json.toByteArray(Charsets.UTF_8))
                                } ?: error("No se pudo abrir el archivo de destino")
                            }
                        }
                        snackbarHostState.showSnackbar(
                            if (writeRes.isSuccess) "Copia de seguridad JSON exportada"
                            else "Error al guardar: ${writeRes.exceptionOrNull()?.localizedMessage ?: "desconocido"}"
                        )
                    },
                    onFailure = { err ->
                        snackbarHostState.showSnackbar("Error al exportar: ${err.localizedMessage ?: "desconocido"}")
                    }
                )
            }
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        viewModel.exportSessionsCsv { result ->
            scope.launch {
                result.fold(
                    onSuccess = { csv ->
                        val writeRes = withContext(Dispatchers.IO) {
                            runCatching {
                                context.contentResolver.openOutputStream(uri)?.use { out ->
                                    out.write(csv.toByteArray(Charsets.UTF_8))
                                } ?: error("No se pudo abrir el archivo CSV")
                            }
                        }
                        snackbarHostState.showSnackbar(
                            if (writeRes.isSuccess) "Historial exportado en CSV"
                            else "Error al guardar CSV: ${writeRes.exceptionOrNull()?.localizedMessage ?: "desconocido"}"
                        )
                    },
                    onFailure = { err ->
                        snackbarHostState.showSnackbar("Error al exportar CSV: ${err.localizedMessage ?: "desconocido"}")
                    }
                )
            }
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val readRes = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                        it.readText()
                    } ?: error("No se pudo leer el archivo seleccionado")
                }
            }
            readRes.fold(
                onSuccess = { raw ->
                    // Previsualizamos el archivo para que el usuario elija Fusionar o Reemplazar
                    viewModel.previewBackupJson(raw) { previewRes ->
                        scope.launch {
                            previewRes.fold(
                                onSuccess = { preview ->
                                    pendingImportJson = raw
                                    pendingImportPreview = preview
                                },
                                onFailure = { err ->
                                    snackbarHostState.showSnackbar(
                                        "Archivo JSON no válido: ${err.localizedMessage ?: "formato incorrecto"}"
                                    )
                                }
                            )
                        }
                    }
                },
                onFailure = { err ->
                    snackbarHostState.showSnackbar("No se pudo abrir el archivo: ${err.localizedMessage ?: "error"}")
                }
            )
        }
    }

    // Diálogo para elegir entre Fusionar o Reemplazar todo al importar copia de seguridad
    val importJsonToRun = pendingImportJson
    val importPreview = pendingImportPreview
    if (importJsonToRun != null && importPreview != null) {
        AlertDialog(
            onDismissRequest = {
                pendingImportJson = null
                pendingImportPreview = null
            },
            title = { Text("Importar copia de seguridad") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "El archivo contiene ${importPreview.coffeesCount} cafés, ${importPreview.recipesCount} recetas y ${importPreview.sessionsCount} sesiones."
                    )
                    Text(
                        text = "• Fusionar: añade estos datos manteniendo los que ya tienes.\n• Reemplazar todo: borra los datos actuales y restaura exactamente esta copia.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            val raw = importJsonToRun
                            pendingImportJson = null
                            pendingImportPreview = null
                            viewModel.importBackupJson(raw, BackupImportMode.REPLACE) { importRes ->
                                scope.launch {
                                    importRes.fold(
                                        onSuccess = { stats ->
                                            snackbarHostState.showSnackbar(
                                                "Restaurado (reemplazo): ${stats.coffeesImported} cafés, ${stats.recipesImported} recetas y ${stats.sessionsImported} sesiones"
                                            )
                                        },
                                        onFailure = { err ->
                                            snackbarHostState.showSnackbar(
                                                "Error al restaurar: ${err.localizedMessage ?: "error"}"
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    ) {
                        Text("Reemplazar todo", color = MaterialTheme.colorScheme.error)
                    }
                    TextButton(
                        onClick = {
                            val raw = importJsonToRun
                            pendingImportJson = null
                            pendingImportPreview = null
                            viewModel.importBackupJson(raw, BackupImportMode.MERGE) { importRes ->
                                scope.launch {
                                    importRes.fold(
                                        onSuccess = { stats ->
                                            snackbarHostState.showSnackbar(
                                                "Fusionado: +${stats.coffeesImported} cafés, +${stats.recipesImported} recetas y +${stats.sessionsImported} sesiones"
                                            )
                                        },
                                        onFailure = { err ->
                                            snackbarHostState.showSnackbar(
                                                "Error al fusionar: ${err.localizedMessage ?: "error"}"
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    ) {
                        Text("Fusionar")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        pendingImportJson = null
                        pendingImportPreview = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (showAddGrinderDialog) {
        AddGrinderDialog(
            onDismiss = { showAddGrinderDialog = false },
            onConfirm = { profile ->
                viewModel.addGrinder(profile)
                showAddGrinderDialog = false
            }
        )
    }

    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            title = { Text("¿Restablecer personalización?") },
            text = {
                Text("Se restaurarán el tema, colores de tarjetas, límites de Inicio y tu lista de molinillos por defecto. Tus cafés, recetas e historial no se borran.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirmDialog = false
                        viewModel.resetDefaults()
                        scope.launch {
                            snackbarHostState.showSnackbar("Ajustes restablecidos por defecto")
                        }
                    }
                ) {
                    Text("Restablecer", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Menú y ajustes", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 0. Molino y guía de ajuste + acceso rápido a perfil
            item {
                val activeGrinder = prefs.defaultGrinderProfile
                SettingsSectionCard(title = "Molinillo y equipo") {
                    Text(
                        text = "Mis molinillos (toca para elegir por defecto)",
                        style = MaterialTheme.typography.labelLarge
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        prefs.grinderProfiles.forEach { profile ->
                            FilterChip(
                                selected = prefs.defaultGrinder.equals(profile.name, ignoreCase = true),
                                onClick = { viewModel.setDefaultGrinder(profile.name) },
                                label = { Text(profile.name) },
                                trailingIcon = if (prefs.grinderProfiles.size > 1) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Eliminar ${profile.name}",
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clickable { viewModel.removeGrinder(profile.name) }
                                        )
                                    }
                                } else null
                            )
                        }
                        AssistChip(
                            onClick = { showAddGrinderDialog = true },
                            label = { Text("Añadir") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        )
                    }

                    Text(
                        text = "${activeGrinder.type.displayName} · ${activeGrinder.burrType.displayName} · ${activeGrinder.adjustmentType.displayName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    FilledTonalButton(
                        onClick = onOpenGrinderGuide,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Guía de ajuste: ${activeGrinder.name}")
                    }

                    Text(text = "Cesta preferida", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        EquipmentDefaults.baskets.forEach { basket ->
                            FilterChip(
                                selected = prefs.defaultBasket == basket,
                                onClick = { viewModel.setDefaultBasket(basket) },
                                label = { Text(basket) }
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onOpenProfile,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Editar perfil barista y previsión de café")
                    }
                }
            }

            // 1. Apariencia y color de tarjetas
            item {
                SettingsSectionCard(title = "Apariencia") {
                    Text(
                        text = "Tema",
                        style = MaterialTheme.typography.labelLarge
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = prefs.themeMode == mode,
                                onClick = { viewModel.setThemeMode(mode) },
                                label = { Text(mode.displayName) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Color de las tarjetas",
                        style = MaterialTheme.typography.labelLarge
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CardColorStyle.entries.forEach { style ->
                            val selected = prefs.cardColorStyle == style
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { viewModel.setCardColorStyle(style) }
                                    .padding(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(style.swatchColor)
                                        .border(
                                            width = if (selected) 3.dp else 1.dp,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.outlineVariant
                                            },
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Seleccionado",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = style.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    SettingsSwitchRow(
                        title = "Tarjetas compactas",
                        subtitle = "Reduce el espaciado para ver más contenido en pantalla",
                        checked = prefs.compactCards,
                        onCheckedChange = viewModel::setCompactCards
                    )
                }
            }

            // 2. Cantidad de tarjetas en Inicio
            item {
                SettingsSectionCard(title = "Tarjetas visibles en Inicio") {
                    SettingsSliderRow(
                        label = "Preparar rápido (cafés en rotación)",
                        value = prefs.quickRecipesLimit,
                        range = 2f..10f,
                        onValueChange = viewModel::setQuickRecipesLimit
                    )
                    SettingsSliderRow(
                        label = "Cafés en rotación",
                        value = prefs.activeCoffeesLimit,
                        range = 2f..12f,
                        onValueChange = viewModel::setActiveCoffeesLimit
                    )
                    SettingsSliderRow(
                        label = "Últimas extracciones",
                        value = prefs.recentSessionsLimit,
                        range = 2f..10f,
                        onValueChange = viewModel::setRecentSessionsLimit
                    )

                    SettingsSwitchRow(
                        title = "Mostrar Barista Club y Ruleta",
                        subtitle = "Tarjeta de rango XP e insignias en Inicio",
                        checked = prefs.showBaristaCard,
                        onCheckedChange = viewModel::setShowBaristaCard
                    )
                    SettingsSwitchRow(
                        title = "Mostrar últimas extracciones",
                        subtitle = "Resumen reciente al final de la pantalla de Inicio",
                        checked = prefs.showRecentSessions,
                        onCheckedChange = viewModel::setShowRecentSessions
                    )
                }
            }

            // 3. Experiencia
            item {
                SettingsSectionCard(title = "Experiencia") {
                    SettingsSwitchRow(
                        title = "Vibración en el temporizador",
                        subtitle = "Aviso háptico al terminar el bloom y al alcanzar el tiempo objetivo",
                        checked = prefs.timerHapticsEnabled,
                        onCheckedChange = viewModel::setTimerHapticsEnabled
                    )
                    SettingsSwitchRow(
                        title = "Sonido en el temporizador",
                        subtitle = "Pitido suave al cambiar de fase de infusión y al llegar al rango óptimo",
                        checked = prefs.timerSoundEnabled,
                        onCheckedChange = viewModel::setTimerSoundEnabled
                    )
                    SettingsSwitchRow(
                        title = "Recordatorios locales (notificaciones)",
                        subtitle = "Avisa cuando un café alcanza su reposo óptimo o si tu reserva baja del umbral",
                        checked = prefs.notificationsEnabled,
                        onCheckedChange = { enabled ->
                            if (!enabled) {
                                viewModel.setNotificationsEnabled(false)
                                BrewLogNotificationHelper.cancelDailyReminders(context)
                            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !BrewLogNotificationHelper.hasNotificationPermission(context)
                            ) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                viewModel.setNotificationsEnabled(true)
                                BrewLogNotificationHelper.scheduleDailyReminders(context)
                                scope.launch {
                                    snackbarHostState.showSnackbar("Recordatorios de café activados")
                                }
                            }
                        }
                    )
                    SettingsSwitchRow(
                        title = "Pantalla de bienvenida al abrir",
                        subtitle = "Muestra el splash animado de BrewLog & labjc.es al iniciar",
                        checked = prefs.showSplash,
                        onCheckedChange = viewModel::setShowSplash
                    )
                }
            }

            // 4. Copia de seguridad y exportación
            item {
                SettingsSectionCard(title = "Copia de seguridad y exportación") {
                    Text(
                        text = "Exporta todos tus cafés, recetas e historial a un archivo JSON para restaurarlo cuando quieras, o descarga tus extracciones en CSV para hoja de cálculo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val dateStamp = LocalDate.now().toString()
                    FilledTonalButton(
                        onClick = { exportJsonLauncher.launch("brewlog-backup-$dateStamp.json") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Exportar copia completa (JSON)")
                    }
                    OutlinedButton(
                        onClick = { exportCsvLauncher.launch("brewlog-extracciones-$dateStamp.csv") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Exportar historial (CSV)")
                    }
                    OutlinedButton(
                        onClick = { importJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Importar copia de seguridad (JSON)")
                    }
                }
            }

            // Reset button + labjc.es badge
            item {
                OutlinedButton(
                    onClick = { showResetConfirmDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Restablecer personalización por defecto")
                }
            }

            item {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    LabJcLogoBadge(onDarkSurface = false)
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = brewCardColors(),
        border = brewCardBorder(),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            content()
        }
    }
}

@Composable
private fun SettingsSliderRow(
    label: String,
    value: Int,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Int) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "$value",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.roundToInt()) },
            valueRange = range,
            steps = (range.endInclusive - range.start).toInt() - 1
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
