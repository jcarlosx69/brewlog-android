package es.juancarlos.brewlog.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import es.juancarlos.brewlog.core.data.AdjustmentType
import es.juancarlos.brewlog.core.data.BurrType
import es.juancarlos.brewlog.core.data.GrinderProfile
import es.juancarlos.brewlog.core.data.GrinderType

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddGrinderDialog(
    onDismiss: () -> Unit,
    onConfirm: (GrinderProfile) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(GrinderType.MANUAL) }
    var burrType by remember { mutableStateOf(BurrType.CONICAL) }
    var adjustmentType by remember { mutableStateOf(AdjustmentType.STEPPED) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Añadir molinillo") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre del molinillo *") },
                    placeholder = { Text("Ej. DF54, Niche Zero, Comandante...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Tipo de molino", style = MaterialTheme.typography.labelMedium)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        GrinderType.entries.forEach { t ->
                            FilterChip(
                                selected = type == t,
                                onClick = {
                                    type = t
                                    if (t == GrinderType.BLADE) burrType = BurrType.BLADE
                                    else if (burrType == BurrType.BLADE) burrType = BurrType.CONICAL
                                },
                                label = { Text(t.displayName) }
                            )
                        }
                    }
                }

                if (type != GrinderType.BLADE) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Tipo de muelas", style = MaterialTheme.typography.labelMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(BurrType.CONICAL, BurrType.FLAT).forEach { b ->
                                FilterChip(
                                    selected = burrType == b,
                                    onClick = { burrType = b },
                                    label = { Text(b.displayName) }
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Sistema de ajuste", style = MaterialTheme.typography.labelMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            AdjustmentType.entries.forEach { adj ->
                                FilterChip(
                                    selected = adjustmentType == adj,
                                    onClick = { adjustmentType = adj },
                                    label = { Text(adj.displayName) }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = {
                    onConfirm(
                        GrinderProfile(
                            name = name.trim(),
                            type = type,
                            burrType = burrType,
                            adjustmentType = adjustmentType
                        )
                    )
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
