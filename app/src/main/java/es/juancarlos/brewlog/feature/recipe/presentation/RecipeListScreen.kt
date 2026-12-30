package es.juancarlos.brewlog.feature.recipe.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import es.juancarlos.brewlog.core.ui.components.EmptyStateView
import es.juancarlos.brewlog.core.ui.components.MethodBadge
import es.juancarlos.brewlog.core.ui.theme.StarGold
import es.juancarlos.brewlog.core.ui.theme.brewCardBorder
import es.juancarlos.brewlog.core.ui.theme.brewCardColors
import es.juancarlos.brewlog.core.ui.theme.brewCardPadding
import es.juancarlos.brewlog.feature.recipe.domain.model.BrewMethod
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeListScreen(
    onRecipeClick: (Long) -> Unit,
    onAddRecipeClick: () -> Unit,
    onAddCoffeeClick: () -> Unit,
    onStartBrew: (Long) -> Unit,
    viewModel: RecipeListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recetas", fontWeight = FontWeight.Bold) }
            )
        },
        floatingActionButton = {
            if (uiState.hasAnyCoffee) {
                FloatingActionButton(
                    onClick = onAddRecipeClick,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Nueva receta")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                placeholder = { Text("Buscar por café, método, molienda...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Limpiar")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = uiState.onlyFavorites,
                        onClick = viewModel::onToggleFavorites,
                        label = { Text("Favoritas") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }
                items(BrewMethod.entries) { method ->
                    FilterChip(
                        selected = uiState.selectedMethod == method,
                        onClick = { viewModel.onMethodSelected(method) },
                        label = { Text(method.shortName) }
                    )
                }
            }

            if (uiState.availableGrinders.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = uiState.selectedGrinder == null,
                            onClick = { viewModel.onGrinderSelected(null) },
                            label = { Text("Todos los molinos") }
                        )
                    }
                    items(uiState.availableGrinders) { grinder ->
                        FilterChip(
                            selected = uiState.selectedGrinder == grinder,
                            onClick = { viewModel.onGrinderSelected(grinder) },
                            label = { Text(grinder) }
                        )
                    }
                }
            }

            if (!uiState.isLoading && uiState.items.isEmpty()) {
                val isFiltered = uiState.searchQuery.isNotBlank() ||
                    uiState.selectedMethod != null ||
                    uiState.selectedGrinder != null ||
                    uiState.onlyFavorites
                EmptyStateView(
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    title = when {
                        isFiltered -> "No hay recetas con estos filtros"
                        !uiState.hasAnyCoffee -> "Primero añade un café"
                        else -> "Aún no tienes recetas"
                    },
                    subtitle = when {
                        isFiltered -> "Prueba a quitar algún filtro o buscar otro término."
                        !uiState.hasAnyCoffee -> "Cada receta se vincula a uno de tus cafés para llevar el registro perfecto."
                        else -> "Crea tu primera receta con dosis, temperatura, molienda y tiempo objetivo."
                    },
                    primaryActionLabel = when {
                        isFiltered -> null
                        !uiState.hasAnyCoffee -> "Añadir café"
                        else -> "Crear receta"
                    },
                    onPrimaryAction = if (!uiState.hasAnyCoffee) onAddCoffeeClick else onAddRecipeClick
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 4.dp,
                        bottom = 88.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.items, key = { it.recipe.id }) { item ->
                        RecipeCard(
                            item = item,
                            onClick = { onRecipeClick(item.recipe.id) },
                            onToggleFavorite = { viewModel.toggleFavorite(item.recipe) },
                            onStartBrew = { onStartBrew(item.recipe.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecipeCard(
    item: RecipeListItem,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onStartBrew: () -> Unit
) {
    val recipe = item.recipe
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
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
                    if (item.averageRating != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = StarGold,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = String.format(Locale.US, "%.1f", item.averageRating),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (recipe.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = "Favorita",
                            tint = if (recipe.isFavorite) StarGold else MaterialTheme.colorScheme.outline
                        )
                    }
                    FilledTonalIconButton(
                        onClick = onStartBrew,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Preparar",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = item.coffee?.name ?: "Café desconocido",
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (item.coffee != null) {
                    Text(
                        text = item.coffee.roaster,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${recipe.dosageIn}g → ${recipe.dosageOut}g · ${recipe.waterTemp}°C",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = recipe.formattedTargetTime,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            val clicksPart = recipe.grindClicks?.let { " ($it clics)" } ?: ""
            val grinderPart = recipe.grinder?.let { " · $it" } ?: ""
            Text(
                text = "Molienda: ${recipe.grindSize}$clicksPart$grinderPart",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
