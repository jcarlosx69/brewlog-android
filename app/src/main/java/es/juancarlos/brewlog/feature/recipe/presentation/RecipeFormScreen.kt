package es.juancarlos.brewlog.feature.recipe.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import es.juancarlos.brewlog.core.data.EquipmentDefaults
import es.juancarlos.brewlog.core.ui.components.AddGrinderDialog
import es.juancarlos.brewlog.core.ui.components.CustomTimerEditor
import es.juancarlos.brewlog.feature.grinder.presentation.timemoreClicksToDial
import es.juancarlos.brewlog.feature.grinder.presentation.timemoreDialToClicks
import es.juancarlos.brewlog.feature.recipe.domain.model.BrewMethod

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecipeFormScreen(
    onBack: () -> Unit,
    onSaved: (Long) -> Unit,
    onOpenGrinderGuide: () -> Unit,
    viewModel: RecipeFormViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var coffeeDropdownExpanded by remember { mutableStateOf(false) }
    var showAddGrinderDialog by remember { mutableStateOf(false) }

    if (showAddGrinderDialog) {
        AddGrinderDialog(
            onDismiss = { showAddGrinderDialog = false },
            onConfirm = { profile ->
                viewModel.onAddGrinder(profile)
                showAddGrinderDialog = false
            }
        )
    }

    val selectedCoffee = uiState.availableCoffees.find { it.id == uiState.selectedCoffeeId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (uiState.isEditing) "Editar receta" else "Nueva receta") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = onOpenGrinderGuide) {
                        Icon(Icons.Rounded.Tune, contentDescription = "Guía Timemore C5")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Coffee Dropdown
            ExposedDropdownMenuBox(
                expanded = coffeeDropdownExpanded,
                onExpandedChange = { coffeeDropdownExpanded = !coffeeDropdownExpanded }
            ) {
                OutlinedTextField(
                    value = selectedCoffee?.let { "${it.name} (${it.roaster})" } ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Café *") },
                    placeholder = { Text("Selecciona un café") },
                    isError = uiState.coffeeError != null,
                    supportingText = uiState.coffeeError?.let { { Text(it) } },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = coffeeDropdownExpanded)
                    },
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = coffeeDropdownExpanded,
                    onDismissRequest = { coffeeDropdownExpanded = false }
                ) {
                    uiState.availableCoffees.forEach { coffee ->
                        DropdownMenuItem(
                            text = { Text("${coffee.name} · ${coffee.roaster}") },
                            onClick = {
                                viewModel.onCoffeeSelected(coffee.id)
                                coffeeDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            // Brew Method chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Método de preparación",
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    BrewMethod.entries.forEach { method ->
                        FilterChip(
                            selected = uiState.method == method,
                            onClick = { viewModel.onMethodSelected(method) },
                            label = { Text(method.displayName) }
                        )
                    }
                }
            }

            // Dosage In / Out + Live Ratio
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = uiState.dosageIn,
                    onValueChange = viewModel::onDosageInChange,
                    label = { Text("Café (g) *") },
                    singleLine = true,
                    isError = uiState.dosageError != null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = uiState.dosageOut,
                    onValueChange = viewModel::onDosageOutChange,
                    label = { Text("Agua / Salida (g) *") },
                    singleLine = true,
                    isError = uiState.dosageError != null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }

            uiState.dosageError?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Ratio (${uiState.computedRatioFormatted})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Recomendado ${uiState.method.shortName}: ${uiState.method.recommendedRatioRange}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            val step = if (uiState.method == BrewMethod.ESPRESSO) 0.1 else 0.5
                            FilledTonalIconButton(
                                onClick = { viewModel.onAdjustRatio(-step) },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Acortar ratio", modifier = Modifier.size(18.dp))
                            }
                            FilledTonalIconButton(
                                onClick = { viewModel.onAdjustRatio(step) },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Alargar ratio", modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        uiState.method.ratioPresets.forEach { preset ->
                            AssistChip(
                                onClick = { viewModel.onApplyRatio(preset.ratio) },
                                label = { Text(preset.label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            }

            // Water Temp + (Grind Size + Clicks + Grinder ONLY if whole bean)
            if (uiState.isSelectedCoffeePreGround) {
                OutlinedTextField(
                    value = uiState.waterTemp,
                    onValueChange = viewModel::onWaterTempChange,
                    label = { Text("Temperatura del agua (°C)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Café molido: no se aplican ajustes de molinillo ni clics.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.waterTemp,
                        onValueChange = viewModel::onWaterTempChange,
                        label = { Text("Temp (°C)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.75f)
                    )
                    OutlinedTextField(
                        value = uiState.grindSize,
                        onValueChange = viewModel::onGrindSizeChange,
                        label = { Text("Ajuste *") },
                        placeholder = { Text("0.6.1 / 15") },
                        isError = uiState.grindError != null,
                        supportingText = uiState.grindError?.let { { Text(it) } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        modifier = Modifier.weight(1.1f)
                    )
                    OutlinedTextField(
                        value = uiState.grindClicks,
                        onValueChange = viewModel::onGrindClicksChange,
                        label = { Text("Clics / Dial") },
                        placeholder = { Text("0.6.1 / 31") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                        modifier = Modifier.weight(0.85f)
                    )
                }

                if (uiState.grinder.contains("Timemore", ignoreCase = true) && uiState.grindClicks.isNotBlank()) {
                    val intClicks = uiState.grindClicks.toIntOrNull()
                    val dialClicks = timemoreDialToClicks(uiState.grindClicks)
                    val helperText = when {
                        intClicks != null && intClicks > 0 ->
                            "Timemore C5 ESP Pro: $intClicks clics ≈ dial ${timemoreClicksToDial(intClicks)} (~${intClicks * 15} µm)"
                        dialClicks != null && dialClicks > 0 ->
                            "Timemore C5 ESP Pro: dial ${uiState.grindClicks} ≈ $dialClicks clics (~${dialClicks * 15} µm)"
                        else -> null
                    }
                    if (helperText != null) {
                        Text(
                            text = helperText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Grinder suggestion for selected method + grinder
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Sugerencia para ${uiState.method.shortName} · ${uiState.method.suggestedGrindFor(uiState.grinder)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }

                // Grinder selector (uses default selected, allows adding/removing)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Molinillo (el seleccionado queda por defecto)",
                        style = MaterialTheme.typography.labelLarge
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        uiState.availableGrinders.forEach { grinderName ->
                            FilterChip(
                                selected = uiState.grinder == grinderName,
                                onClick = { viewModel.onGrinderChange(grinderName) },
                                label = { Text(grinderName) },
                                trailingIcon = if (uiState.availableGrinders.size > 1) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Eliminar $grinderName",
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clickable { viewModel.onRemoveGrinder(grinderName) }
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
                }
            }

            // Basket selector (ONLY applies to Espresso)
            if (uiState.method.usesBasket) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = "Cesta / Filtro (opcional)", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        EquipmentDefaults.baskets.forEach { basket ->
                            FilterChip(
                                selected = uiState.basketType == basket,
                                onClick = {
                                    viewModel.onBasketTypeChange(
                                        if (uiState.basketType == basket) "" else basket
                                    )
                                },
                                label = { Text(basket) }
                            )
                        }
                    }
                }
            }

            // Target Time + Bloom Time (disabled/hidden for timerless methods like Moka & Cold Brew)
            if (uiState.method.usesTimer) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.targetMinutes,
                        onValueChange = viewModel::onTargetMinutesChange,
                        label = { Text("Minutos") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = uiState.targetSeconds,
                        onValueChange = viewModel::onTargetSecondsChange,
                        label = { Text("Segundos") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    if (uiState.method.supportsBloom) {
                        OutlinedTextField(
                            value = uiState.bloomTime,
                            onValueChange = viewModel::onBloomTimeChange,
                            label = { Text("Bloom (s)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Editor de cronómetro personalizado por fases (Pausa X s -> Continuar X s -> Fin)
                CustomTimerEditor(
                    method = uiState.method,
                    steps = uiState.customTimerSteps,
                    onAddStep = viewModel::onAddCustomTimerStep,
                    onUpdateStep = viewModel::onUpdateCustomTimerStep,
                    onRemoveStep = viewModel::onRemoveCustomTimerStep,
                    onMoveStep = viewModel::onMoveCustomTimerStep,
                    onLoadMethodPreset = viewModel::onLoadMethodTimerPreset,
                    onClearSteps = viewModel::onClearCustomTimerSteps
                )
            } else {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${uiState.method.displayName}: no requiere temporizador ni bloom (se mostrará la guía paso a paso).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            OutlinedTextField(
                value = uiState.notes,
                onValueChange = viewModel::onNotesChange,
                label = { Text("Notas / Vertidos") },
                placeholder = { Text("Ej. Bloom de 45 g, 2 vertidos circulares...") },
                minLines = 3,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Marcar como favorita",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "Aparecerá destacada en Inicio para preparar rápido",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = uiState.isFavorite,
                    onCheckedChange = viewModel::onFavoriteChange
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = { viewModel.save(onSaved) },
                enabled = !uiState.isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(if (uiState.isEditing) "Guardar cambios" else "Guardar receta")
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
