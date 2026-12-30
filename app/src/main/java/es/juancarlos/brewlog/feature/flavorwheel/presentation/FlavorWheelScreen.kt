package es.juancarlos.brewlog.feature.flavorwheel.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import es.juancarlos.brewlog.core.ui.theme.brewCardBorder
import es.juancarlos.brewlog.core.ui.theme.brewCardColors
import es.juancarlos.brewlog.feature.flavorwheel.domain.FlavorCategory
import es.juancarlos.brewlog.feature.flavorwheel.domain.FlavorWheelData
import kotlin.math.atan2
import kotlin.math.hypot

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FlavorWheelScreen(
    onBack: () -> Unit,
    onOpenTastingGuide: () -> Unit = {},
    initialNotes: List<String> = emptyList(),
    onApplyNotes: ((List<String>) -> Unit)? = null
) {
    val categories = FlavorWheelData.categories
    var selectedCategoryIndex by remember { mutableIntStateOf(1) } // Default: Afrutado
    val selectedNotes = remember {
        mutableStateListOf<String>().apply { addAll(initialNotes) }
    }
    val selectedCategory = categories[selectedCategoryIndex]

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Rueda de sabores SCAA", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    TextButton(onClick = onOpenTastingGuide) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Guía")
                    }
                }
            )
        },
        bottomBar = {
            if (onApplyNotes != null) {
                Surface(
                    tonalElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = { onApplyNotes(selectedNotes.toList()) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null)
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            if (selectedNotes.isEmpty()) {
                                "Volver sin notas"
                            } else {
                                "Aplicar ${selectedNotes.size} ${if (selectedNotes.size == 1) "nota" else "notas"}"
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Toca cualquier sector de la rueda para explorar familias y seleccionar notas de cata.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Interactive 3-ring SCAA Flavor Wheel Canvas
            item {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    InteractiveFlavorWheelCanvas(
                        categories = categories,
                        selectedIndex = selectedCategoryIndex,
                        onSelectCategory = { selectedCategoryIndex = it }
                    )
                }
            }

            // Family selector pills
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(categories) { index, cat ->
                        FilterChip(
                            selected = index == selectedCategoryIndex,
                            onClick = { selectedCategoryIndex = index },
                            label = { Text(cat.name) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(cat.color)
                                )
                            }
                        )
                    }
                }
            }

            // Selected family detail & selectable flavor chips
            item {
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(selectedCategory.color)
                            )
                            Text(
                                text = selectedCategory.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        selectedCategory.subCategories.forEach { sub ->
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = sub.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = sub.color
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    sub.notes.forEach { note ->
                                        val isSelected = selectedNotes.any { it.equals(note, ignoreCase = true) }
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = {
                                                if (isSelected) {
                                                    selectedNotes.removeAll { it.equals(note, ignoreCase = true) }
                                                } else {
                                                    selectedNotes.add(note)
                                                }
                                            },
                                            label = { Text(note) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = sub.color.copy(alpha = 0.22f),
                                                selectedLabelColor = MaterialTheme.colorScheme.onSurface
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Summary of currently selected notes
            if (selectedNotes.isNotEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = brewCardColors(),
                        border = brewCardBorder(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Notas seleccionadas (${selectedNotes.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = selectedNotes.joinToString(", "),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InteractiveFlavorWheelCanvas(
    categories: List<FlavorCategory>,
    selectedIndex: Int,
    onSelectCategory: (Int) -> Unit
) {
    val bgCenter = MaterialTheme.colorScheme.background
    val separatorColor = MaterialTheme.colorScheme.background
    val sweepPerCategory = 360f / categories.size

    Box(
        modifier = Modifier.size(284.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(categories) {
                    detectTapGestures { tapOffset ->
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val dx = tapOffset.x - cx
                        val dy = tapOffset.y - cy
                        val dist = hypot(dx, dy)
                        if (dist > size.width * 0.14f) {
                            // Angle relative to -90 deg (top)
                            val deg = (Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())) + 90.0 + 360.0) % 360.0
                            val idx = (deg / sweepPerCategory).toInt().coerceIn(0, categories.lastIndex)
                            onSelectCategory(idx)
                        }
                    }
                }
        ) {
            val canvasSize = size.minDimension
            val center = Offset(size.width / 2f, size.height / 2f)

            val outerStroke = canvasSize * 0.14f
            val midStroke = canvasSize * 0.13f
            val innerStroke = canvasSize * 0.11f

            val outerRadius = canvasSize * 0.41f
            val midRadius = canvasSize * 0.27f
            val innerRadius = canvasSize * 0.15f

            categories.forEachIndexed { index, cat ->
                val startAngle = -90f + index * sweepPerCategory
                val isSelected = index == selectedIndex
                val alpha = if (isSelected) 1f else 0.78f

                // Inner ring (Primary family)
                drawArc(
                    color = cat.color.copy(alpha = alpha),
                    startAngle = startAngle + 0.8f,
                    sweepAngle = sweepPerCategory - 1.6f,
                    useCenter = false,
                    topLeft = Offset(center.x - innerRadius, center.y - innerRadius),
                    size = Size(innerRadius * 2f, innerRadius * 2f),
                    style = Stroke(width = innerStroke)
                )

                // Middle & outer rings (Sub-categories & individual notes)
                val subCount = cat.subCategories.size.coerceAtLeast(1)
                val subSweep = (sweepPerCategory - 1.6f) / subCount
                cat.subCategories.forEachIndexed { subIdx, sub ->
                    val subStart = startAngle + 0.8f + subIdx * subSweep
                    drawArc(
                        color = sub.color.copy(alpha = alpha),
                        startAngle = subStart + 0.4f,
                        sweepAngle = (subSweep - 0.8f).coerceAtLeast(1f),
                        useCenter = false,
                        topLeft = Offset(center.x - midRadius, center.y - midRadius),
                        size = Size(midRadius * 2f, midRadius * 2f),
                        style = Stroke(width = midStroke)
                    )

                    val noteCount = sub.notes.size.coerceAtLeast(1)
                    val noteSweep = (subSweep - 0.8f) / noteCount
                    sub.notes.forEachIndexed { nIdx, _ ->
                        val noteStart = subStart + 0.4f + nIdx * noteSweep
                        val shadeFactor = 0.78f + (nIdx % 3) * 0.11f
                        val outerColor = Color(
                            red = (sub.color.red * shadeFactor).coerceIn(0f, 1f),
                            green = (sub.color.green * shadeFactor).coerceIn(0f, 1f),
                            blue = (sub.color.blue * shadeFactor).coerceIn(0f, 1f),
                            alpha = alpha
                        )
                        drawArc(
                            color = outerColor,
                            startAngle = noteStart + 0.25f,
                            sweepAngle = (noteSweep - 0.5f).coerceAtLeast(0.6f),
                            useCenter = false,
                            topLeft = Offset(center.x - outerRadius, center.y - outerRadius),
                            size = Size(outerRadius * 2f, outerRadius * 2f),
                            style = Stroke(width = outerStroke)
                        )
                    }
                }

                // Highlight ring for selected wedge
                if (isSelected) {
                    val highlightRadius = canvasSize * 0.49f
                    drawArc(
                        color = cat.color,
                        startAngle = startAngle + 0.8f,
                        sweepAngle = sweepPerCategory - 1.6f,
                        useCenter = false,
                        topLeft = Offset(center.x - highlightRadius, center.y - highlightRadius),
                        size = Size(highlightRadius * 2f, highlightRadius * 2f),
                        style = Stroke(width = 4.dp.toPx())
                    )
                }
            }

            // Clean center circle
            drawCircle(
                color = bgCenter,
                radius = canvasSize * 0.115f,
                center = center
            )
            drawCircle(
                color = separatorColor,
                radius = canvasSize * 0.115f,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )
        }

        // Center label showing currently selected family
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(categories[selectedIndex].color)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "SCAA",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
