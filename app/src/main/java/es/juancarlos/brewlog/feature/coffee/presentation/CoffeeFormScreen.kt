package es.juancarlos.brewlog.feature.coffee.presentation

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import es.juancarlos.brewlog.core.util.DateFormatters
import es.juancarlos.brewlog.core.util.PhotoStorageHelper
import es.juancarlos.brewlog.feature.coffee.domain.model.CoffeeFormat
import es.juancarlos.brewlog.feature.coffee.domain.model.ProcessType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CoffeeFormScreen(
    onBack: () -> Unit,
    onSaved: (Long) -> Unit,
    viewModel: CoffeeFormViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showDatePicker by remember { mutableStateOf(false) }

    // Al elegir una foto, la copiamos a almacenamiento interno para que nunca se pierda
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val previousPath = uiState.photoPath
            scope.launch {
                val copiedPath = withContext(Dispatchers.IO) {
                    PhotoStorageHelper.copyPhotoToInternalStorage(context, uri)
                }
                if (copiedPath != null) {
                    withContext(Dispatchers.IO) {
                        PhotoStorageHelper.deleteInternalPhotoIfOwned(context, previousPath)
                    }
                    viewModel.onPhotoPathChange(copiedPath)
                } else {
                    runCatching {
                        context.contentResolver.takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    }
                    viewModel.onPhotoPathChange(uri.toString())
                }
            }
        }
    }

    if (showDatePicker) {
        val initialMillis = uiState.roastDate
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val selected = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            viewModel.onRoastDateChange(selected)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (uiState.isEditing) "Editar café" else "Nuevo café") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver")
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
            // Optional photo picker
            if (!uiState.photoPath.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    AsyncImage(
                        model = uiState.photoPath,
                        contentDescription = "Foto de la bolsa",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    IconButton(
                        onClick = { viewModel.onPhotoPathChange(null) },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .background(
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                RoundedCornerShape(12.dp)
                            )
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Quitar foto")
                    }
                }
            } else {
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Añadir foto de la bolsa (opcional)")
                }
            }

            OutlinedTextField(
                value = uiState.name,
                onValueChange = viewModel::onNameChange,
                label = { Text("Nombre del café *") },
                placeholder = { Text("Ej. Yirgacheffe Worka") },
                isError = uiState.nameError != null,
                supportingText = uiState.nameError?.let { { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.roaster,
                onValueChange = viewModel::onRoasterChange,
                label = { Text("Tostador *") },
                placeholder = { Text("Ej. Nomad Coffee, Hola Coffee...") },
                isError = uiState.roasterError != null,
                supportingText = uiState.roasterError?.let { { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = uiState.country,
                    onValueChange = viewModel::onCountryChange,
                    label = { Text("País *") },
                    placeholder = { Text("Etiopía") },
                    isError = uiState.countryError != null,
                    supportingText = uiState.countryError?.let { { Text(it) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = uiState.origin,
                    onValueChange = viewModel::onOriginChange,
                    label = { Text("Región / Finca") },
                    placeholder = { Text("Huila") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.weight(1f)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Formato del café",
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CoffeeFormat.entries.forEach { format ->
                        FilterChip(
                            selected = uiState.format == format,
                            onClick = { viewModel.onFormatChange(format) },
                            label = { Text(format.displayName) }
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Proceso",
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ProcessType.entries.forEach { process ->
                        FilterChip(
                            selected = uiState.process == process,
                            onClick = { viewModel.onProcessChange(process) },
                            label = { Text(process.displayName) }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(modifier = Modifier.weight(1.3f)) {
                    OutlinedTextField(
                        value = uiState.roastDate.format(DateFormatters.dayMonthYear),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Fecha de tueste") },
                        trailingIcon = {
                            Icon(Icons.Rounded.CalendarToday, contentDescription = "Elegir fecha")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { showDatePicker = true }
                    )
                }

                OutlinedTextField(
                    value = uiState.restDaysIdeal,
                    onValueChange = viewModel::onRestDaysChange,
                    label = { Text("Reposo (días)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(0.9f)
                )
            }

            // Bag weight (for automatic stock deduction)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Peso de la bolsa (para control de reserva)",
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("250", "500", "1000").forEach { preset ->
                        FilterChip(
                            selected = uiState.initialWeightGrams == preset,
                            onClick = { viewModel.onInitialWeightChange(preset) },
                            label = { Text(if (preset == "1000") "1 kg" else "$preset g") }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.initialWeightGrams,
                        onValueChange = viewModel::onInitialWeightChange,
                        label = { Text("Peso inicial (g)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    if (uiState.isEditing) {
                        OutlinedTextField(
                            value = uiState.remainingWeightGrams,
                            onValueChange = viewModel::onRemainingWeightChange,
                            label = { Text("Restante (g)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Precio opcional de la bolsa para calcular el coste por taza
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = uiState.bagPriceEur,
                        onValueChange = viewModel::onBagPriceChange,
                        label = { Text("Precio bolsa (€, opc.)") },
                        placeholder = { Text("Ej. 14.50") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    val parsedPrice = uiState.bagPriceEur.replace(',', '.').toDoubleOrNull()
                    val parsedWeight = uiState.initialWeightGrams.toDoubleOrNull()
                    if (parsedPrice != null && parsedPrice > 0.0 && parsedWeight != null && parsedWeight > 0.0) {
                        val perCup = parsedPrice * (16.0 / parsedWeight)
                        Text(
                            text = "≈ ${String.format(Locale.US, "%.2f", perCup)} €/taza\n(base 16 g)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            OutlinedTextField(
                value = uiState.tasterNotes,
                onValueChange = viewModel::onTasterNotesChange,
                label = { Text("Notas de cata (bolsa / tostador)") },
                placeholder = { Text("Ej. Jazmín, melocotón blanco, caramelo...") },
                minLines = 3,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = { viewModel.save(onSaved) },
                enabled = !uiState.isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(if (uiState.isEditing) "Guardar cambios" else "Guardar café")
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
