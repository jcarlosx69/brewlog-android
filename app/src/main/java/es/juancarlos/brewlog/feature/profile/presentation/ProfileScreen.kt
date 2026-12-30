package es.juancarlos.brewlog.feature.profile.presentation

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import es.juancarlos.brewlog.core.ui.components.LabJcLogoBadge
import es.juancarlos.brewlog.core.ui.theme.DefectRed
import es.juancarlos.brewlog.core.ui.theme.FreshOptimal
import es.juancarlos.brewlog.core.ui.theme.brewCardBorder
import es.juancarlos.brewlog.core.ui.theme.brewCardColors
import es.juancarlos.brewlog.core.util.DateFormatters
import es.juancarlos.brewlog.feature.recipe.domain.model.BrewMethod
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onStartBrew: (Long) -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val prefs = uiState.prefs

    var nameInput by remember { mutableStateOf("") }
    var hasSyncedInitialName by remember { mutableStateOf(false) }
    var recipeDropdownExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(prefs.userName) {
        if (!hasSyncedInitialName && prefs.userName.isNotEmpty()) {
            nameInput = prefs.userName
            hasSyncedInitialName = true
        }
    }

    LaunchedEffect(nameInput) {
        if (!hasSyncedInitialName && nameInput.isEmpty()) return@LaunchedEffect
        hasSyncedInitialName = true
        delay(350L)
        if (nameInput.trim() != prefs.userName) {
            viewModel.setUserName(nameInput)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi perfil barista", fontWeight = FontWeight.Bold) },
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
            // Profile Header Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        val initial = prefs.userName.firstOrNull()?.uppercaseChar()?.toString()
                            ?: uiState.baristaProfile.rank.badgeSymbol
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initial,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = prefs.userName.ifBlank { "Barista BrewLog" },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "${uiState.baristaProfile.rank.badgeSymbol} ${uiState.baristaProfile.rank.title} · ${uiState.baristaProfile.xp} XP",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                            Text(
                                text = "${prefs.dailyCups} ${if (prefs.dailyCups == 1) "café" else "cafés"}/día · ${prefs.favoriteMethod.displayName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
                            )
                        }
                    }
                }
            }

            // Consumption & Stock Forecast Card
            item {
                val stockTint = if (uiState.isLowStock) DefectRed else FreshOptimal
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = brewCardColors(),
                    border = brewCardBorder(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (uiState.isLowStock) Icons.Rounded.WarningAmber else Icons.Rounded.Inventory2,
                                contentDescription = null,
                                tint = stockTint
                            )
                            Text(
                                text = "Previsión de reserva de café",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ForecastStat("Stock activo", "${uiState.totalActiveStockGrams.roundToInt()} g")
                            ForecastStat("Consumo/día", "${prefs.dailyGramsEstimate.roundToInt()} g")
                            ForecastStat("Autonomía", "~${uiState.estimatedDaysRemaining} d")
                        }

                        Surface(
                            color = stockTint.copy(alpha = 0.13f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val forecastText = when {
                                uiState.activeBagsCount == 0 -> "No tienes cafés activos en rotación."
                                uiState.estimatedRunOutDate != null && uiState.isLowStock ->
                                    "¡Stock bajo! Te queda café aprox. hasta el ${uiState.estimatedRunOutDate!!.format(DateFormatters.dayMonth)} (${uiState.estimatedDaysRemaining} días). Hora de pedir grano."
                                uiState.estimatedRunOutDate != null ->
                                    "Al ritmo actual (${prefs.dailyCups} cafés/día) tienes café aprox. hasta el ${uiState.estimatedRunOutDate!!.format(DateFormatters.dayMonth)}."
                                else -> "Añade peso a tus bolsas para calcular la previsión."
                            }
                            Text(
                                text = forecastText,
                                style = MaterialTheme.typography.bodySmall,
                                color = stockTint,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }

                        Text(
                            text = "Consumo estimado: ${(prefs.dailyGramsEstimate * 7).roundToInt()} g/semana · ${(prefs.dailyGramsEstimate * 30).roundToInt()} g/mes",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (uiState.activeCoffeesStock.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Desglose por café",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                uiState.activeCoffeesStock.forEach { bag ->
                                    val cups = bag.estimatedCupsLeft(prefs.averageDoseGrams)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = bag.name,
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "${bag.remainingWeightGrams.roundToInt()} g (~$cups tazas)",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (bag.remainingWeightGrams <= 80.0) DefectRed else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Personal data & favorite recipe
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = brewCardColors(),
                    border = brewCardBorder(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Datos personales",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = {
                                hasSyncedInitialName = true
                                nameInput = it
                            },
                            label = { Text("Tu nombre (para el saludo inicial)") },
                            placeholder = { Text("Ej. Carlos") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text("Método favorito", style = MaterialTheme.typography.labelLarge)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            BrewMethod.entries.forEach { method ->
                                FilterChip(
                                    selected = prefs.favoriteMethod == method,
                                    onClick = { viewModel.setFavoriteMethod(method) },
                                    label = { Text(method.shortName) }
                                )
                            }
                        }

                        if (uiState.recipeOptions.isNotEmpty()) {
                            ExposedDropdownMenuBox(
                                expanded = recipeDropdownExpanded,
                                onExpandedChange = { recipeDropdownExpanded = !recipeDropdownExpanded }
                            ) {
                                OutlinedTextField(
                                    value = uiState.selectedFavoriteRecipe?.let {
                                        "${it.coffeeName} · ${it.recipe.method.shortName} (${it.recipe.ratioFormatted})"
                                    } ?: "Sin seleccionar",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Receta favorita") },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = recipeDropdownExpanded)
                                    },
                                    modifier = Modifier
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                        .fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = recipeDropdownExpanded,
                                    onDismissRequest = { recipeDropdownExpanded = false }
                                ) {
                                    uiState.recipeOptions.forEach { opt ->
                                        DropdownMenuItem(
                                            text = {
                                                Text("${opt.coffeeName} · ${opt.recipe.method.shortName} (${opt.recipe.dosageIn}g → ${opt.recipe.dosageOut}g)")
                                            },
                                            onClick = {
                                                viewModel.setFavoriteRecipeId(opt.recipe.id)
                                                recipeDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            uiState.selectedFavoriteRecipe?.let { fav ->
                                FilledTonalButton(
                                    onClick = { onStartBrew(fav.recipe.id) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Preparar mi receta favorita")
                                }
                            }
                        }
                    }
                }
            }

            // Daily consumption sliders
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = brewCardColors(),
                    border = brewCardBorder(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Ritmo de consumo y alertas",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        ProfileSlider(
                            label = "Cafés diarios",
                            valueText = "${prefs.dailyCups} / día",
                            value = prefs.dailyCups.toFloat(),
                            range = 1f..10f,
                            steps = 8,
                            onValueChange = { viewModel.setDailyCups(it.roundToInt()) }
                        )

                        ProfileSlider(
                            label = "Dosis media por café",
                            valueText = "${prefs.averageDoseGrams.roundToInt()} g",
                            value = prefs.averageDoseGrams.toFloat(),
                            range = 10f..24f,
                            steps = 13,
                            onValueChange = { viewModel.setAverageDoseGrams(it.roundToInt().toDouble()) }
                        )

                        ProfileSlider(
                            label = "Avisar antes de quedarme sin café",
                            valueText = "${prefs.lowStockAlertDays} días",
                            value = prefs.lowStockAlertDays.toFloat(),
                            range = 1f..14f,
                            steps = 12,
                            onValueChange = { viewModel.setLowStockAlertDays(it.roundToInt()) }
                        )
                    }
                }
            }

            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    LabJcLogoBadge(onDarkSurface = false)
                }
            }
        }
    }
}

@Composable
private fun ForecastStat(label: String, value: String) {
    Column {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ProfileSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            steps = steps
        )
    }
}
