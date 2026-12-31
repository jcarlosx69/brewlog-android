package es.juancarlos.brewlog.feature.coffee.presentation

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import es.juancarlos.brewlog.core.ui.components.ConfirmDeleteDialog
import es.juancarlos.brewlog.core.ui.components.FreshnessChip
import es.juancarlos.brewlog.core.ui.components.MethodBadge
import es.juancarlos.brewlog.core.ui.theme.LocalUserPreferences
import es.juancarlos.brewlog.core.ui.theme.StarGold
import es.juancarlos.brewlog.core.ui.theme.brewCardBorder
import es.juancarlos.brewlog.core.ui.theme.brewCardColors
import es.juancarlos.brewlog.core.ui.theme.brewCardPadding
import es.juancarlos.brewlog.core.util.DateFormatters
import es.juancarlos.brewlog.feature.recipe.domain.model.Recipe
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CoffeeDetailScreen(
    onBack: () -> Unit,
    onEditCoffee: (Long) -> Unit,
    onAddRecipe: (Long) -> Unit,
    onRecipeClick: (Long) -> Unit,
    onStartBrew: (Long) -> Unit,
    viewModel: CoffeeDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val coffee = uiState.coffee

    if (showDeleteDialog && coffee != null) {
        ConfirmDeleteDialog(
            title = "Eliminar café",
            message = "Se eliminarán también todas sus recetas y sesiones asociadas. ¿Quieres continuar?",
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteCoffee(onDeleted = onBack)
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(coffee?.name ?: "Detalle del café", maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    if (coffee != null) {
                        IconButton(onClick = { onEditCoffee(coffee.id) }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Editar")
                        }
                        IconButton(
                            onClick = {
                                val wasActive = coffee.isActive
                                viewModel.toggleArchive()
                                scope.launch {
                                    val result = snackbarHostState.showSnackbar(
                                        message = if (wasActive) "Café archivado" else "Café restaurado a rotación",
                                        actionLabel = "Deshacer",
                                        duration = SnackbarDuration.Short
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        viewModel.toggleArchive()
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (coffee.isActive) Icons.Rounded.Archive else Icons.Rounded.Unarchive,
                                contentDescription = if (coffee.isActive) "Archivar" else "Restaurar"
                            )
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Eliminar")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (coffee != null) {
                FloatingActionButton(
                    onClick = { onAddRecipe(coffee.id) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Nueva receta")
                }
            }
        }
    ) { innerPadding ->
        if (coffee == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Cargando café...")
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!coffee.photoPath.isNullOrBlank()) {
                item {
                    AsyncImage(
                        model = coffee.photoPath,
                        contentDescription = coffee.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(20.dp))
                    )
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = brewCardColors(),
                    border = brewCardBorder()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(brewCardPadding()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = coffee.roaster,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = coffee.name,
                                    style = MaterialTheme.typography.headlineSmall
                                )
                            }
                            FreshnessChip(coffee = coffee)
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "${coffee.origin}, ${coffee.country}",
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = coffee.process.displayName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = coffee.format.displayName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Tueste: ${coffee.roastDate.format(DateFormatters.dayMonthYear)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Reposo ideal: ${coffee.restDaysIdeal} días",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            LinearProgressIndicator(
                                progress = { coffee.restProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                        }

                        // Barra de stock restante + recarga rápida + precio/coste por taza
                        val userPrefs = LocalUserPreferences.current
                        val cupsLeft = coffee.estimatedCupsLeft(userPrefs.averageDoseGrams)
                        val costPerCup = coffee.costPerCupEur(userPrefs.averageDoseGrams)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Bolsa: ${coffee.remainingWeightGrams.toInt()} g · bolsa de ${coffee.initialWeightGrams.toInt()} g (~$cupsLeft tazas)",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium
                                )
                                TextButton(
                                    onClick = {
                                        viewModel.refillBag(250.0)
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                message = "Añadidos 250 g a la bolsa",
                                                duration = SnackbarDuration.Short
                                            )
                                        }
                                    }
                                ) {
                                    Text("+250 g")
                                }
                            }
                            LinearProgressIndicator(
                                progress = { coffee.remainingPercent },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                            if (coffee.bagPriceEur != null && costPerCup != null) {
                                Text(
                                    text = "Precio bolsa: ${String.format(Locale.US, "%.2f", coffee.bagPriceEur)} € · Coste estimado: ${String.format(Locale.US, "%.2f", costPerCup)} €/taza",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        if (!coffee.tasterNotes.isNullOrBlank()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainer)
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Notas de cata",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = coffee.tasterNotes,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recetas (${uiState.recipes.size})",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }

            if (uiState.recipes.isEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Sin recetas todavía",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Pulsa el botón + para guardar tu primera receta con este café.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(uiState.recipes, key = { it.id }) { recipe ->
                    CoffeeRecipeRow(
                        recipe = recipe,
                        onClick = { onRecipeClick(recipe.id) },
                        onToggleFavorite = { viewModel.toggleRecipeFavorite(recipe) },
                        onStartBrew = { onStartBrew(recipe.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CoffeeRecipeRow(
    recipe: Recipe,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onStartBrew: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = brewCardColors(),
        border = brewCardBorder()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(brewCardPadding()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MethodBadge(method = recipe.method)
                    Text(
                        text = recipe.ratioFormatted,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = "${recipe.dosageIn}g → ${recipe.dosageOut}g · ${recipe.waterTemp}°C · ${recipe.formattedTargetTime}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Molienda: ${recipe.grindSize}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (recipe.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                    contentDescription = "Favorita",
                    tint = if (recipe.isFavorite) StarGold else MaterialTheme.colorScheme.outline
                )
            }

            FilledTonalIconButton(onClick = onStartBrew) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = "Preparar")
            }
        }
    }
}
