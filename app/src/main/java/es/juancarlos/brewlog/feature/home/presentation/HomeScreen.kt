package es.juancarlos.brewlog.feature.home.presentation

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import es.juancarlos.brewlog.core.ui.components.DefectBadge
import es.juancarlos.brewlog.core.ui.components.EmptyStateView
import es.juancarlos.brewlog.core.ui.components.ExtractionStatusBadge
import es.juancarlos.brewlog.core.ui.components.FreshnessChip
import es.juancarlos.brewlog.core.ui.components.LabJcLogoBadge
import es.juancarlos.brewlog.core.ui.components.MethodBadge
import es.juancarlos.brewlog.core.ui.components.RatingStars
import es.juancarlos.brewlog.core.ui.theme.DefectRed
import es.juancarlos.brewlog.core.ui.theme.FreshOptimal
import es.juancarlos.brewlog.core.ui.theme.StarGold
import es.juancarlos.brewlog.core.ui.theme.brewCardBorder
import es.juancarlos.brewlog.core.ui.theme.brewCardColors
import es.juancarlos.brewlog.core.ui.theme.brewCardPadding
import es.juancarlos.brewlog.core.util.DateFormatters
import es.juancarlos.brewlog.feature.coffee.domain.model.Coffee
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    onAddCoffee: () -> Unit,
    onAddRecipe: () -> Unit,
    onCoffeeClick: (Long) -> Unit,
    onRecipeClick: (Long) -> Unit,
    onStartBrew: (Long) -> Unit,
    onSeeAllCoffees: () -> Unit,
    onSeeAllRecipes: () -> Unit,
    onSeeAllHistory: () -> Unit,
    onOpenFlavorWheel: () -> Unit,
    onOpenBaristaHub: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenProfile: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalCafe,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text("BrewLog", fontWeight = FontWeight.Bold)
                    }
                },
                actions = {
                    IconButton(onClick = onOpenProfile) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = "Mi perfil"
                        )
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Menú y ajustes"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        if (uiState.isEmpty) {
            EmptyStateView(
                icon = Icons.Rounded.LocalCafe,
                title = "Bienvenido a BrewLog",
                subtitle = "Tu diario de café de especialidad. Guarda tus bolsas, ajusta tus recetas con el temporizador y registra cada taza.",
                primaryActionLabel = "Añadir mi primer café",
                onPrimaryAction = onAddCoffee,
                secondaryActionLabel = "Rueda de sabores",
                onSecondaryAction = onOpenFlavorWheel,
                modifier = Modifier.padding(innerPadding)
            )
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Hero summary card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = uiState.greeting,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            QuickStatPill(
                                label = "Cafés activos",
                                value = uiState.totalActiveCoffees.toString()
                            )
                            QuickStatPill(
                                label = "Extracciones",
                                value = uiState.totalSessions.toString()
                            )
                            uiState.averageRating?.let { avg ->
                                QuickStatPill(
                                    label = "Media",
                                    value = "★ ${String.format(Locale.US, "%.1f", avg)}"
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FilledTonalButton(onClick = onAddCoffee) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Café")
                            }
                            if (uiState.activeCoffees.isNotEmpty()) {
                                FilledTonalButton(onClick = onAddRecipe) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Receta")
                                }
                            }
                            FilledTonalButton(onClick = onOpenFlavorWheel) {
                                Icon(Icons.Rounded.DonutLarge, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Rueda", maxLines = 1)
                            }
                        }

                        // Coffee stock / reserve card (total + per-coffee breakdown)
                        if (uiState.totalActiveCoffees > 0) {
                            val stockColor = if (uiState.isLowStock) DefectRed else FreshOptimal
                            Surface(
                                color = stockColor.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onOpenProfile)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (uiState.isLowStock) {
                                            Icon(
                                                imageVector = Icons.Rounded.WarningAmber,
                                                contentDescription = null,
                                                tint = stockColor,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Text(
                                            text = if (uiState.isLowStock) {
                                                "¡Poco café! Total: ${uiState.totalStockGrams.toInt()} g (~${uiState.estimatedDaysLeft} días)"
                                            } else {
                                                "Reserva total: ${uiState.totalStockGrams.toInt()} g (~${uiState.estimatedDaysLeft} días)"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = stockColor,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        uiState.activeCoffeesStock.forEach { bag ->
                                            val bagLow = bag.remainingWeightGrams <= 80.0
                                            Surface(
                                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = "${bag.name}: ${bag.remainingWeightGrams.toInt()} g",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (bagLow) DefectRed else MaterialTheme.colorScheme.onSurface,
                                                    fontWeight = if (bagLow) FontWeight.Bold else FontWeight.Medium,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Barista Club & Coffee Roulette banner
            if (uiState.showBaristaCard) {
                item {
                    val profile = uiState.baristaProfile
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clickable(onClick = onOpenBaristaHub),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                        ),
                        border = brewCardBorder()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = brewCardPadding()),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(text = profile.rank.badgeSymbol, fontSize = 26.sp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile.rank.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${profile.xp} XP · ${profile.unlockedBadgesCount}/${profile.badges.size} insignias · Ruleta",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Casino,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Ruleta",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Brew Recipes
            if (uiState.quickRecipes.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Preparar rápido",
                        actionLabel = "Ver todas",
                        onAction = onSeeAllRecipes
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.quickRecipes, key = { it.recipe.id }) { item ->
                            QuickRecipeCard(
                                item = item,
                                onClick = { onRecipeClick(item.recipe.id) },
                                onStartBrew = { onStartBrew(item.recipe.id) }
                            )
                        }
                    }
                }
            }

            // Active Coffees in rotation
            if (uiState.activeCoffees.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Cafés en rotación",
                        actionLabel = "Ver todos",
                        onAction = onSeeAllCoffees
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.activeCoffees, key = { it.id }) { coffee ->
                            ActiveCoffeeMiniCard(
                                coffee = coffee,
                                onClick = { onCoffeeClick(coffee.id) }
                            )
                        }
                    }
                }
            }

            // Recent Brew Sessions
            if (uiState.showRecentSessions && uiState.recentSessions.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Últimas extracciones",
                        actionLabel = "Historial",
                        onAction = onSeeAllHistory
                    )
                }

                items(uiState.recentSessions, key = { it.session.id }) { item ->
                    RecentSessionCard(
                        item = item,
                        onClick = { item.recipe?.let { onRecipeClick(it.id) } },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LabJcLogoBadge(onDarkSurface = false)
                }
            }
        }
    }
}

@Composable
private fun QuickStatPill(label: String, value: String) {
    Column {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
        )
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge
        )
        TextButton(onClick = onAction) {
            Text(actionLabel)
        }
    }
}

@Composable
private fun QuickRecipeCard(
    item: HomeFavoriteRecipe,
    onClick: () -> Unit,
    onStartBrew: () -> Unit
) {
    val recipe = item.recipe
    Card(
        modifier = Modifier
            .width(235.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = brewCardColors(),
        border = brewCardBorder()
    ) {
        Column(
            modifier = Modifier.padding(brewCardPadding()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MethodBadge(method = recipe.method)
                if (recipe.isFavorite) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = "Favorita",
                        tint = StarGold,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = item.coffee?.name ?: "Café",
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${recipe.dosageIn}g → ${recipe.dosageOut}g · ${recipe.ratioFormatted}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                recipe.grinder?.let { grinder ->
                    Text(
                        text = grinder,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            FilledTonalButton(
                onClick = onStartBrew,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Preparar · ${recipe.formattedTargetTime}")
            }
        }
    }
}

@Composable
private fun ActiveCoffeeMiniCard(
    coffee: Coffee,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(195.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = brewCardColors(),
        border = brewCardBorder()
    ) {
        Column(
            modifier = Modifier.padding(brewCardPadding()),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Coffee,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .padding(6.dp)
                            .size(18.dp)
                    )
                }
                FreshnessChip(coffee = coffee)
            }

            Text(
                text = coffee.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${coffee.roaster} · ${coffee.format.displayName} · ${coffee.remainingWeightGrams.toInt()} g",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RecentSessionCard(
    item: HomeRecentSession,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val session = item.session
    val extractionStatus = session.extractionStatusFor(item.recipe?.method)
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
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
                    text = item.coffee?.name ?: "Extracción",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                RatingStars(rating = session.rating, starSize = 15.dp)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val flowPart = session.flowRateFormatted?.let { " · $it" } ?: ""
                val grindPart = session.grindSetting?.let { " · $it" } ?: ""
                Text(
                    text = "${item.recipe?.method?.shortName ?: ""} · ${session.ratioFormatted} · ${session.formattedActualTime}$flowPart$grindPart",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = session.date.format(DateFormatters.dayMonthTime),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                extractionStatus?.let { ExtractionStatusBadge(status = it) }
                session.defect?.let { DefectBadge(defect = it) }
            }
        }
    }
}
