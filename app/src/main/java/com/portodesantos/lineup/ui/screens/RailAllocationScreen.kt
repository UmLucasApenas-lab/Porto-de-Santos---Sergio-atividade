package com.portodesantos.lineup.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.portodesantos.lineup.data.model.RailLocomotive
import com.portodesantos.lineup.data.model.RailWagon

/**
 * Alocação de Vagões em Composições / Locomotivas (RF015).
 */
@Composable
fun RailAllocationScreen(
    locomotives: List<RailLocomotive>,
    wagons: List<RailWagon>,
    onToggleWagonAllocation: (wagonId: String, targetLocomotiveId: String) -> Boolean
) {
    var selectedLocoId by remember(locomotives) {
        mutableStateOf(locomotives.firstOrNull()?.id ?: "")
    }
    val selectedLoco = locomotives.firstOrNull { it.id == selectedLocoId } ?: locomotives.firstOrNull()
    val allocatedToSelected = wagons.filter { it.assignedLocomotiveId == selectedLoco?.id }
    val totalCapacity = allocatedToSelected.sumOf { it.capacityTons }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(12.dp)
    ) {
        Text(
            text = "Selecione a Locomotiva / Composição",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(locomotives, key = { it.id }) { loco ->
                FilterChip(
                    selected = loco.id == selectedLoco?.id,
                    onClick = { selectedLocoId = loco.id },
                    label = { Text(loco.prefix) }
                )
            }
        }

        if (selectedLoco != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${selectedLoco.prefix} • ${selectedLoco.model}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Vagões alocados: ${allocatedToSelected.size} • Capacidade: ${totalCapacity.toInt()} t",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Frota de Vagões Disponíveis e Alocados",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(6.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(wagons, key = { it.id }) { wagon ->
                val isAllocatedHere = selectedLoco != null && wagon.assignedLocomotiveId == selectedLoco.id
                val otherLocoPrefix = if (!isAllocatedHere && wagon.assignedLocomotiveId != null) {
                    locomotives.firstOrNull { it.id == wagon.assignedLocomotiveId }?.prefix
                } else null

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = wagon.wagonCode,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    color = wagon.inspectionStatus.color.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = wagon.inspectionStatus.displayName,
                                        color = wagon.inspectionStatus.color,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "${wagon.wagonType} • ${wagon.capacityTons.toInt()} t",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (otherLocoPrefix != null) {
                                Text(
                                    text = "Alocado em: $otherLocoPrefix",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        if (selectedLoco != null) {
                            if (isAllocatedHere) {
                                OutlinedButton(
                                    onClick = { onToggleWagonAllocation(wagon.id, selectedLoco.id) }
                                ) {
                                    Text("Desalocar")
                                }
                            } else {
                                Button(
                                    onClick = { onToggleWagonAllocation(wagon.id, selectedLoco.id) },
                                    enabled = otherLocoPrefix == null
                                ) {
                                    Text("Alocar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
