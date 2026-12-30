package es.juancarlos.brewlog.feature.flavorwheel.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.DeviceThermostat
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import es.juancarlos.brewlog.core.ui.theme.brewCardBorder
import es.juancarlos.brewlog.core.ui.theme.brewCardColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TastingGuideScreen(
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cómo identificar sabores", fontWeight = FontWeight.Bold) },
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                GuideSectionCard(
                    icon = Icons.Rounded.Air,
                    title = "1. Prepara tus sentidos",
                    bullets = listOf(
                        "Aspira con aire (slurp): sorber el café con un poco de aire pulveriza el líquido en el paladar y lleva los aromas volátiles por vía retronasal.",
                        "Retén 2–3 segundos antes de tragar para percibir dulzor, acidez, amargor y textura.",
                        "Cata sin azúcar ni leche cuando quieras evaluar el perfil real del grano."
                    )
                )
            }

            item {
                GuideSectionCard(
                    icon = Icons.Rounded.WaterDrop,
                    title = "2. Los 4 pilares de la cata",
                    bullets = listOf(
                        "Fragancia (seco) y Aroma (húmedo): huele el café recién molido antes de añadir agua y de nuevo justo tras la extracción; gran parte del sabor es olfato.",
                        "Acidez: en café de especialidad es un atributo positivo (brillo y frescura tipo manzana verde, naranja o frutos rojos), distinta de lo agrio por subextracción.",
                        "Cuerpo (sensación en boca): pregúntate si se siente ligero como un té, medio como leche o denso y cremoso como sirope.",
                        "Retrogusto (postgusto): observa si el sabor que queda tras tragar es dulce y limpio o seco/amargo."
                    )
                )
            }

            item {
                GuideSectionCard(
                    icon = Icons.Rounded.DeviceThermostat,
                    title = "3. Evolución con la temperatura",
                    bullets = listOf(
                        "Caliente (~70 °C): predominan notas tostadas, cacao y amargor; es difícil distinguir frutas delicadas.",
                        "Templado (~55 °C — punto dulce): es el mejor momento para identificar acidez compleja, flores y frutas.",
                        "Frío (~25 °C): aparece el dulzor real del grano y también salen a la luz posibles defectos de extracción."
                    )
                )
            }

            item {
                GuideSectionCard(
                    icon = Icons.Rounded.DonutLarge,
                    title = "4. Navega la Rueda SCAA del centro hacia fuera",
                    bullets = listOf(
                        "Anillo interior (Familia): empieza por lo más amplio. ¿Sabe más a Afrutado, Dulce, Frutos secos/Cacao, Floral o Tostado?",
                        "Anillo medio (Subcategoría): afina un paso. Si es Afrutado, ¿recuerda a Bayas, Cítricos o Fruta de hueso?",
                        "Anillo exterior (Descriptor): concreta la nota exacta (ej. Afrutado → Cítricos → Naranja o Pomelo)."
                    )
                )
            }

            item {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Psychology,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Trucos para entrenar el paladar",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                        Text(
                            text = "• Catas lado a lado: prueba dos orígenes muy distintos a la vez (por ejemplo un Etiopía lavado frente a un Brasil natural). El contraste hace que las notas salten al instante.\n" +
                                "• Memoria sensorial: presta atención consciente al comer chocolate negro, avellanas, miel o fruta fresca para ampliar tu vocabulario de cata.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideSectionCard(
    icon: ImageVector,
    title: String,
    bullets: List<String>
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = brewCardColors(),
        border = brewCardBorder(),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            bullets.forEach { line ->
                Text(
                    text = "• $line",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
