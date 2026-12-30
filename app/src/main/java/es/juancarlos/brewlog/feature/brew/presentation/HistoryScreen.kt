package es.juancarlos.brewlog.feature.brew.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CoffeeMaker
import androidx.compose.material.icons.rounded.Euro
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import es.juancarlos.brewlog.core.data.EquipmentDefaults
import es.juancarlos.brewlog.core.ui.components.ConfirmDeleteDialog
import es.juancarlos.brewlog.core.ui.components.DefectBadge
import es.juancarlos.brewlog.core.ui.components.EmptyStateView
import es.juancarlos.brewlog.core.ui.components.ExtractionStatusBadge
import es.juancarlos.brewlog.core.ui.components.MethodBadge
import es.juancarlos.brewlog.core.ui.components.MetricTile
import es.juancarlos.brewlog.core.ui.components.RatingStars
import es.juancarlos.brewlog.core.ui.theme.brewCardBorder
import es.juancarlos.brewlog.core.ui.theme.brewCardColors
import es.juancarlos.brewlog.core.ui.theme.brewCardPadding
import es.juancarlos.brewlog.core.util.DateFormatters
import es.juancarlos.brewlog.core.util.ShareHelper
import es.juancarlos.brewlog.feature.brew.domain.model.DefectType
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HistoryScreen(
    onRecipeClick: (Long) -> Unit,
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var editingItem by remember { mutableStateOf<HistorySessionItem?>(null) }
    var deletingId by remember { mutableStateOf<Long?>(null) }

    if (deletingId != null) {
        ConfirmDeleteDialog(
            title = "Eliminar extracción",
            message = "¿Seguro que quieres borrar esta sesión del historial?",
            onConfirm = {
                viewModel.deleteSession(deletingId!!)
                deletingId = null
                editingItem = null
            },
            onDismiss = { deletingId = null }
        )
    }

    editingItem?.let { item ->
        var rating by remember(item.session.id) { mutableIntStateOf(item.session.rating) }
        var defect by remember(item.session.id) { mutableStateOf(item.session.defect) }
        var tastingNotes by remember(item.session.id) { mutableStateOf(item.session.tastingNotes.orEmpty()) }
        var note by remember(item.session.id) { mutableStateOf(item.session.adjustmentNote.orEmpty()) }
        var grindSetting by remember(item.session.id) { mutableStateOf(item.session.grindSetting.orEmpty()) }
        var basketType by remember(item.session.id) { mutableStateOf(item.session.basketType.orEmpty()) }

        ModalBottomSheet(
            onDismissRequest = { editingItem = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = item.coffee?.name ?: "Editar extracción",
                    style = MaterialTheme.typography.titleLarge
                )
                val flowText = item.session.flowRateFormatted?.let { " · $it" } ?: ""
                Text(
                    text = "${item.session.dosageIn}g → ${item.session.dosageOut}g (${item.session.ratioFormatted}) · ${item.session.formattedActualTime}$flowText",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                RatingStars(
                    rating = rating,
                    starSize = 34.dp,
                    onRatingChange = { rating = it }
                )

                OutlinedTextField(
                    value = grindSetting,
                    onValueChange = { grindSetting = it },
                    label = { Text("Ajuste molienda") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (item.recipe?.method?.usesBasket == true) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        EquipmentDefaults.baskets.forEach { b ->
                            FilterChip(
                                selected = basketType == b,
                                onClick = { basketType = if (basketType == b) "" else b },
                                label = { Text("Cesta $b") }
                            )
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    DefectType.entries.forEach { d ->
                        FilterChip(
                            selected = defect == d,
                            onClick = { defect = if (defect == d) null else d },
                            label = { Text(d.displayName) }
                        )
                    }
                }

                OutlinedTextField(
                    value = tastingNotes,
                    onValueChange = { tastingNotes = it },
                    label = { Text("Notas de cata") },
                    placeholder = { Text("Ej. Chocolate, cítrico, caramelo...") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Nota de ajuste") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { deletingId = item.session.id },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Eliminar", color = MaterialTheme.colorScheme.error)
                    }
                    Button(
                        onClick = {
                            viewModel.updateSession(
                                session = item.session,
                                rating = rating,
                                defect = defect,
                                tastingNotes = tastingNotes,
                                adjustmentNote = note,
                                grindSetting = grindSetting,
                                basketType = basketType
                            )
                            editingItem = null
                        },
                        modifier = Modifier.weight(1.4f)
                    ) {
                        Text("Guardar")
                    }
                }

                OutlinedButton(
                    onClick = {
                        val text = ShareHelper.buildSessionShareText(
                            session = item.session,
                            recipe = item.recipe,
                            coffee = item.coffee
                        )
                        ShareHelper.shareText(
                            context = context,
                            subject = "Ficha de cata · ${item.coffee?.name ?: "BrewLog"}",
                            text = text
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Compartir ficha de cata")
                }

                if (item.recipe != null) {
                    OutlinedButton(
                        onClick = {
                            val rId = item.recipe.id
                            editingItem = null
                            onRecipeClick(rId)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Ver receta asociada")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Historial y estadísticas", fontWeight = FontWeight.Bold) }
            )
        }
    ) { innerPadding ->
        if (!uiState.isLoading && uiState.totalSessions == 0) {
            EmptyStateView(
                icon = Icons.Rounded.History,
                title = "Sin extracciones registradas",
                subtitle = "Abre cualquiera de tus recetas e inicia el temporizador para empezar a registrar tus tazas y estadísticas.",
                modifier = Modifier.padding(innerPadding)
            )
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Stats Summary Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricTile(
                            label = "Extracciones",
                            value = uiState.totalSessions.toString(),
                            icon = Icons.Rounded.LocalCafe,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            label = "Valoración media",
                            value = uiState.averageRating?.let {
                                "${String.format(Locale.US, "%.1f", it)} / 5"
                            } ?: "—",
                            icon = Icons.Rounded.Star,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricTile(
                            label = "Método favorito",
                            value = uiState.topMethod?.shortName ?: "—",
                            icon = Icons.Rounded.CoffeeMaker,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            label = "Defecto más común",
                            value = uiState.topDefect?.displayName ?: "Ninguno",
                            icon = Icons.Rounded.WarningAmber,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricTile(
                            label = "Últimos 30 días",
                            value = "${uiState.gramsLast30Days.toInt()} g (${uiState.cupsLast30Days})",
                            icon = Icons.Rounded.Scale,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            label = "Coste medio/taza",
                            value = uiState.averageCostPerCupEur?.let {
                                "${String.format(Locale.US, "%.2f", it)} €"
                            } ?: "Sin precio",
                            icon = Icons.Rounded.Euro,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Filtros: estado de extracción, rango temporal y café
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(HistoryFilter.entries) { filter ->
                            FilterChip(
                                selected = uiState.filter == filter,
                                onClick = { viewModel.onFilterSelected(filter) },
                                label = { Text(filter.label) }
                            )
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(HistoryDateRange.entries) { range ->
                            FilterChip(
                                selected = uiState.dateRange == range,
                                onClick = { viewModel.onDateRangeSelected(range) },
                                label = { Text(range.label) }
                            )
                        }
                    }
                    if (uiState.coffeeOptions.size > 1) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = uiState.selectedCoffeeId == null,
                                    onClick = { viewModel.onCoffeeFilterSelected(null) },
                                    label = { Text("Todos los cafés") }
                                )
                            }
                            items(uiState.coffeeOptions, key = { it.id }) { coffee ->
                                FilterChip(
                                    selected = uiState.selectedCoffeeId == coffee.id,
                                    onClick = { viewModel.onCoffeeFilterSelected(coffee.id) },
                                    label = { Text(coffee.name) }
                                )
                            }
                        }
                    }
                }
            }

            if (uiState.items.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Rounded.History,
                        title = "Nada por aquí",
                        subtitle = "No hay extracciones que coincidan con este filtro."
                    )
                }
            } else {
                items(uiState.items, key = { it.session.id }) { item ->
                    HistorySessionCard(
                        item = item,
                        onClick = { editingItem = item }
                    )
                }
            }
        }
    }
}

@Composable
private fun HistorySessionCard(
    item: HistorySessionItem,
    onClick: () -> Unit
) {
    val session = item.session
    val extractionStatus = session.extractionStatusFor(item.recipe?.method)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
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
                if (item.recipe != null) {
                    MethodBadge(method = item.recipe.method)
                }
                Text(
                    text = session.date.format(DateFormatters.dayMonthYearTime),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.coffee?.name ?: "Café eliminado",
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (item.coffee != null) {
                        Text(
                            text = item.coffee.roaster,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                RatingStars(rating = session.rating, starSize = 16.dp)
            }

            val flowText = session.flowRateFormatted?.let { " · $it" } ?: ""
            Text(
                text = "${session.dosageIn}g → ${session.dosageOut}g (${session.ratioFormatted}) · ${session.formattedActualTime}$flowText",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )

            val equipInfo = buildList {
                session.grinder?.let { add(it) }
                session.grindSetting?.let { add("Ajuste $it") }
                if (item.recipe?.method?.usesBasket == true) {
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
