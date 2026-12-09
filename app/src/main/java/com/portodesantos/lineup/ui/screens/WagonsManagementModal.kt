package com.portodesantos.lineup.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.portodesantos.lineup.data.model.RailLocomotive
import com.portodesantos.lineup.data.model.RailWagon
import com.portodesantos.lineup.data.model.WagonInspectionStatus
import java.util.UUID

/**
 * Modal de Cadastro e Inspeção de Vagões Ferroviários (RF014).
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun WagonsManagementModal(
    wagons: List<RailWagon>,
    filterLocomotiveId: String?,
    filterLocomotivePrefix: String?,
    locomotives: List<RailLocomotive> = emptyList(),
    onSaveWagon: (wagon: RailWagon, isEdit: Boolean) -> Boolean,
    onDeleteWagon: (wagonId: String) -> Unit,
    onDismiss: () -> Unit
) {
    var editingWagon by remember { mutableStateOf<RailWagon?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var selectedLocoId by remember(filterLocomotiveId) { mutableStateOf(filterLocomotiveId) }
    var locoDropdownExpanded by remember { mutableStateOf(false) }

    val activeLocoPrefix = remember(selectedLocoId, filterLocomotivePrefix, locomotives) {
        if (selectedLocoId == null) null
        else locomotives.firstOrNull { it.id == selectedLocoId }?.prefix ?: filterLocomotivePrefix
    }

    var wagonCode by remember { mutableStateOf("HPT-441200") }
    var wagonType by remember { mutableStateOf("Hopper Fechado") }
    var capacityText by remember { mutableStateOf("95") }
    var inspectionStatus by remember { mutableStateOf(WagonInspectionStatus.APROVADO) }
    var inspectionDate by remember { mutableStateOf("04/12/2026") }

    val visibleWagons = remember(wagons, selectedLocoId) {
        if (selectedLocoId == null) wagons
        else wagons.filter { it.assignedLocomotiveId == selectedLocoId }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (activeLocoPrefix != null) {
                    "Vagões & Inspeção ($activeLocoPrefix)"
                } else {
                    "Cadastro e Inspeção de Vagões"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (locomotives.isNotEmpty()) {
                    ExposedDropdownMenuBox(
                        expanded = locoDropdownExpanded,
                        onExpandedChange = { locoDropdownExpanded = !locoDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = activeLocoPrefix ?: "Todas as Locomotivas",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Filtrar por Locomotiva") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = locoDropdownExpanded)
                            },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = locoDropdownExpanded,
                            onDismissRequest = { locoDropdownExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Todas as Locomotivas (${wagons.size} vagões)") },
                                onClick = {
                                    selectedLocoId = null
                                    locoDropdownExpanded = false
                                }
                            )
                            locomotives.forEach { loco ->
                                DropdownMenuItem(
                                    text = { Text("${loco.prefix} • ${loco.model}") },
                                    onClick = {
                                        selectedLocoId = loco.id
                                        locoDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${visibleWagons.size} vagões listados",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            editingWagon = null
                            wagonCode = "HPT-${(441100..441999).random()}"
                            wagonType = "Hopper Fechado"
                            capacityText = "95"
                            inspectionStatus = WagonInspectionStatus.APROVADO
                            showForm = !showForm
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (showForm) "Fechar" else "Novo Vagão", style = MaterialTheme.typography.labelSmall)
                    }
                }

                if (showForm) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = wagonCode,
                                onValueChange = { wagonCode = it },
                                label = { Text("Código do Vagão") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedTextField(
                                    value = wagonType,
                                    onValueChange = { wagonType = it },
                                    label = { Text("Tipo") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1.2f)
                                )
                                OutlinedTextField(
                                    value = capacityText,
                                    onValueChange = { capacityText = it.filter { ch -> ch.isDigit() } },
                                    label = { Text("Cap. (t)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(0.8f)
                                )
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                WagonInspectionStatus.entries.forEach { st ->
                                    FilterChip(
                                        selected = inspectionStatus == st,
                                        onClick = { inspectionStatus = st },
                                        label = { Text(st.displayName) },
                                        leadingIcon = {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(st.color)
                                            )
                                        }
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    val cap = capacityText.toDoubleOrNull() ?: 90.0
                                    val wagon = RailWagon(
                                        id = editingWagon?.id ?: "WAG-${UUID.randomUUID().toString().take(5)}",
                                        wagonCode = wagonCode.trim(),
                                        wagonType = wagonType.trim().ifEmpty { "Hopper" },
                                        capacityTons = cap,
                                        inspectionStatus = inspectionStatus,
                                        lastInspectionDate = inspectionDate,
                                        assignedLocomotiveId = editingWagon?.assignedLocomotiveId ?: selectedLocoId
                                    )
                                    if (onSaveWagon(wagon, editingWagon != null)) {
                                        showForm = false
                                        editingWagon = null
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (editingWagon != null) "Atualizar Vagão" else "Salvar Vagão")
                            }
                        }
                    }
                    HorizontalDivider()
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(visibleWagons, key = { it.id }) { wagon ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    editingWagon = wagon
                                    wagonCode = wagon.wagonCode
                                    wagonType = wagon.wagonType
                                    capacityText = wagon.capacityTons.toInt().toString()
                                    inspectionStatus = wagon.inspectionStatus
                                    inspectionDate = wagon.lastInspectionDate
                                    showForm = true
                                },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(wagon.wagonCode, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "${wagon.wagonType} • ${wagon.capacityTons.toInt()}t • Insp.: ${wagon.lastInspectionDate}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    color = wagon.inspectionStatus.color.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = wagon.inspectionStatus.displayName,
                                        color = wagon.inspectionStatus.color,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                IconButton(onClick = { onDeleteWagon(wagon.id) }) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = "Remover vagão",
                                        tint = Color(0xFFD32F2F),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Fechar") }
        }
    )
}
