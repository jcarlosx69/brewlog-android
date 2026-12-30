package es.juancarlos.brewlog.feature.grinder.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import es.juancarlos.brewlog.core.ui.theme.DefectRed
import es.juancarlos.brewlog.core.ui.theme.FreshOptimal
import es.juancarlos.brewlog.core.ui.theme.FreshResting
import es.juancarlos.brewlog.core.ui.theme.LocalUserPreferences
import es.juancarlos.brewlog.core.ui.theme.brewCardBorder
import es.juancarlos.brewlog.core.ui.theme.brewCardColors
import kotlin.math.roundToInt

enum class GrindCategory(val label: String) {
    ALL("Todos"),
    ESPRESSO("Espresso"),
    FILTER("Filtro"),
    COLD_BREW("Cold Brew")
}

data class GrinderReferenceRowData(
    val setting: String,
    val detailSubtitle: String,
    val recommendedUse: String,
    val notes: String?,
    val category: GrindCategory,
    val highlight: GrindHighlight = GrindHighlight.NORMAL
)

enum class GrindHighlight {
    NORMAL,
    SWEET_SPOT,
    CAUTION
}

val timemoreC5EspProGuide = listOf(
    GrinderReferenceRowData("0.4.0", "20 clics · ~300 µm", "Espresso muy fino", "Lavados de alta densidad", GrindCategory.ESPRESSO),
    GrinderReferenceRowData("0.5.0", "25 clics · ~375 µm", "Espresso fino", "Referencia inicio espresso", GrindCategory.ESPRESSO),
    GrinderReferenceRowData("0.5.9", "29 clics · ~435 µm", "Espresso fino-medio", "Atasco con Amor Perfecto 16g", GrindCategory.ESPRESSO, GrindHighlight.CAUTION),
    GrinderReferenceRowData("0.6.0", "30 clics · ~450 µm", "Espresso medio", "Zona diana para lavados", GrindCategory.ESPRESSO, GrindHighlight.SWEET_SPOT),
    GrinderReferenceRowData("0.6.1", "31 clics · ~465 µm", "Espresso medio", "Primera óptima Amor Perfecto (24s/39g)", GrindCategory.ESPRESSO, GrindHighlight.SWEET_SPOT),
    GrinderReferenceRowData("0.6.2", "32 clics · ~480 µm", "Espresso medio", "19s con Amor Perfecto — demasiado rápido", GrindCategory.ESPRESSO),
    GrinderReferenceRowData("0.6.3", "33 clics · ~495 µm", "Espresso medio", "Punto de prueba pendiente", GrindCategory.ESPRESSO),
    GrinderReferenceRowData("0.7.0", "35 clics · ~525 µm", "Espresso grueso / filtro fino", "15s con Amor Perfecto — demasiado grueso", GrindCategory.ESPRESSO, GrindHighlight.CAUTION),
    GrinderReferenceRowData("0.8.0", "40 clics · ~600 µm", "Filtro fino (V60)", null, GrindCategory.FILTER),
    GrinderReferenceRowData("1.0.0", "50 clics · ~750 µm", "Filtro medio", "Cafetera de goteo", GrindCategory.FILTER),
    GrinderReferenceRowData("1.2.0", "60 clics · ~900 µm", "Filtro grueso", "Prensa francesa / Cold Brew", GrindCategory.COLD_BREW),
    GrinderReferenceRowData("1.5.0", "75 clics · ~1125 µm", "Cold Brew", "Inmersión 12-18h", GrindCategory.COLD_BREW)
)

val df54ReferenceGuide = listOf(
    GrinderReferenceRowData("7 – 10", "110 – 220 µm", "Espresso (tueste claro)", "Granos densos requieren punto más fino.", GrindCategory.ESPRESSO),
    GrinderReferenceRowData("10 – 15", "200 – 280 µm", "Espresso (tueste medio)", "Zona diana habitual para espresso equilibrado.", GrindCategory.ESPRESSO, GrindHighlight.SWEET_SPOT),
    GrinderReferenceRowData("15 – 22", "260 – 330 µm", "Espresso (tueste oscuro)", "Evita sobreextracción y amargor en tuestes oscuros.", GrindCategory.ESPRESSO),
    GrinderReferenceRowData("20 – 40", "300 – 450 µm", "AeroPress / Moka", "Ajustar según tiempo de inmersión o tamaño de moka.", GrindCategory.FILTER),
    GrinderReferenceRowData("45 – 60", "450 – 650 µm", "V60 / Pour-over", "Punto de partida ideal: 55 para tueste medio.", GrindCategory.FILTER, GrindHighlight.SWEET_SPOT),
    GrinderReferenceRowData("60 – 75", "600 – 750 µm", "Chemex / Filtro grueso", "Taza limpia con filtro de papel grueso.", GrindCategory.FILTER),
    GrinderReferenceRowData("75 – 85", "700 – 850 µm", "Prensa Francesa", "Reduce sedimentos en inmersiones de 4 min.", GrindCategory.COLD_BREW),
    GrinderReferenceRowData("80 – 95", "800 – 950 µm", "Cold Brew", "Inmersión en frío 12–18 horas.", GrindCategory.COLD_BREW)
)

val genericGrinderGuide = listOf(
    GrinderReferenceRowData("Fino", "150 – 350 µm", "Espresso", "Textura similar a sal muy fina o azúcar glas grueso.", GrindCategory.ESPRESSO, GrindHighlight.SWEET_SPOT),
    GrinderReferenceRowData("Fino-medio", "350 – 500 µm", "Moka / AeroPress", "Un punto más grueso que espresso para evitar atascos.", GrindCategory.FILTER),
    GrinderReferenceRowData("Medio-fino", "500 – 700 µm", "V60 / Pour-over", "Textura similar a sal de mesa.", GrindCategory.FILTER, GrindHighlight.SWEET_SPOT),
    GrinderReferenceRowData("Medio-grueso", "700 – 850 µm", "Chemex / Goteo", "Arena fina, flujo fluido y limpio.", GrindCategory.FILTER),
    GrinderReferenceRowData("Grueso", "850 – 1150 µm", "Prensa / Cold Brew", "Sal marina gruesa para inmersiones largas.", GrindCategory.COLD_BREW)
)

fun timemoreClicksToDial(clicks: Int): String {
    val safe = clicks.coerceAtLeast(0)
    val turns = safe / 50
    val rem = safe % 50
    val major = rem / 5
    val micro = rem % 5
    return "$turns.$major.$micro"
}

/**
 * Convierte un ajuste tipo "0.6.1" del Timemore C5 ESP Pro a clics totales aproximados.
 */
fun timemoreDialToClicks(dial: String): Int? {
    val parts = dial.trim().split(".")
    if (parts.size != 3) return null
    val turns = parts[0].toIntOrNull() ?: return null
    val major = parts[1].toIntOrNull() ?: return null
    val micro = parts[2].toIntOrNull() ?: return null
    if (turns < 0 || major < 0 || micro < 0) return null
    return turns * 50 + major * 5 + micro
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrinderGuideScreen(
    onBack: () -> Unit
) {
    val prefs = LocalUserPreferences.current
    var selectedGrinderName by remember(prefs.defaultGrinder) { mutableStateOf(prefs.defaultGrinder) }
    val activeProfile = prefs.grinderProfiles.firstOrNull {
        it.name.equals(selectedGrinderName, ignoreCase = true)
    } ?: prefs.defaultGrinderProfile
    val isTimemore = activeProfile.name.contains("Timemore", ignoreCase = true)
    val isDf54 = activeProfile.name.contains("DF54", ignoreCase = true)

    var selectedCategory by remember { mutableStateOf(GrindCategory.ALL) }
    var sliderClicks by remember { mutableFloatStateOf(30f) }

    val clicksInt = sliderClicks.roundToInt()
    val microns = clicksInt * 15
    val dialLabel = timemoreClicksToDial(clicksInt)

    val rows = remember(activeProfile.name) {
        when {
            isTimemore -> timemoreC5EspProGuide
            isDf54 -> df54ReferenceGuide
            else -> genericGrinderGuide
        }
    }

    val filtered = remember(selectedCategory, rows) {
        if (selectedCategory == GrindCategory.ALL) rows else rows.filter { it.category == selectedCategory }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(activeProfile.name, fontWeight = FontWeight.Bold) },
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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Switch between user's grinders right in the guide
            if (prefs.grinderProfiles.size > 1) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(prefs.grinderProfiles, key = { it.name }) { profile ->
                            FilterChip(
                                selected = activeProfile.name.equals(profile.name, ignoreCase = true),
                                onClick = { selectedGrinderName = profile.name },
                                label = { Text(profile.name) }
                            )
                        }
                    }
                }
            }

            // Grinder specs pill strip
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { GrinderSpecChip(activeProfile.type.displayName) }
                    item { GrinderSpecChip(activeProfile.burrType.displayName) }
                    item { GrinderSpecChip(activeProfile.adjustmentType.displayName) }
                }
            }

            // Timemore converter OR DF54 tips card
            if (isTimemore) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Conversor de dial y micras",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column {
                                    Text(
                                        text = dialLabel,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "Ajuste (X.Y.Z)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "$clicksInt",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "clics",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "~$microns µm",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "15 µm / clic",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                                    )
                                }
                            }

                            Slider(
                                value = sliderClicks,
                                onValueChange = { sliderClicks = it },
                                valueRange = 15f..120f
                            )
                        }
                    }
                }
            } else if (isDf54) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lightbulb,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Text(
                                    text = "Consejos clave del DF54",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                            Text(
                                text = "• Ajusta siempre hacia más fino con el motor en marcha para proteger las muelas planas.\n" +
                                    "• Busca tu True Zero (el punto donde las muelas rozan suavemente) como referencia real del dial.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }

            // Category filter chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(GrindCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.label) }
                        )
                    }
                }
            }

            items(filtered, key = { "${it.setting}_${it.recommendedUse}" }) { ref ->
                GrindReferenceRow(ref = ref)
            }
        }
    }
}

@Composable
private fun GrinderSpecChip(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        shape = RoundedCornerShape(10.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun GrinderBadge(text: String, tint: Color) {
    Surface(
        color = tint.copy(alpha = 0.14f),
        contentColor = tint,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun GrindReferenceRow(ref: GrinderReferenceRowData) {
    val badgeColor = when (ref.highlight) {
        GrindHighlight.SWEET_SPOT -> FreshOptimal
        GrindHighlight.CAUTION -> DefectRed
        GrindHighlight.NORMAL -> MaterialTheme.colorScheme.primary
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = brewCardColors(),
        border = brewCardBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = badgeColor.copy(alpha = 0.16f),
                        contentColor = badgeColor,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = ref.setting,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Column {
                        Text(
                            text = ref.recommendedUse,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = ref.detailSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                when (ref.highlight) {
                    GrindHighlight.SWEET_SPOT -> GrinderBadge("Zona óptima", FreshOptimal)
                    GrindHighlight.CAUTION -> GrinderBadge("Atención", FreshResting)
                    GrindHighlight.NORMAL -> Unit
                }
            }

            if (!ref.notes.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = ref.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
