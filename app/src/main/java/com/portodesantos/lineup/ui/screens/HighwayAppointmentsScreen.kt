package com.portodesantos.lineup.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.portodesantos.lineup.data.model.HighwayAppointmentEntry
import com.portodesantos.lineup.data.model.TruckSchedule
import com.portodesantos.lineup.ui.components.SearchWithAddBar
import com.portodesantos.lineup.ui.components.StatusBadge

/**
 * RF022: Lista consolidada e pesquisável de todos os agendamentos rodoviários das 180 docas,
 * sincronizada em tempo real com o Gantt Rodoviário (RF017).
 */
@Composable
fun HighwayAppointmentsScreen(
    appointments: List<HighwayAppointmentEntry>,
    onAddClick: () -> Unit,
    onAppointmentClick: (lineId: String, schedule: TruckSchedule) -> Unit
) {
    var query by remember { mutableStateOf("") }

    val filtered = remember(appointments, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) appointments
        else appointments.filter { entry ->
            entry.schedule.plate.lowercase().contains(q) ||
                entry.schedule.fleetCode.lowercase().contains(q) ||
                entry.schedule.carrier.lowercase().contains(q) ||
                entry.lineCode.lowercase().contains(q) ||
                entry.sectorCode.lowercase().contains(q) ||
                entry.schedule.dischargeCargo.lowercase().contains(q) ||
                entry.schedule.returnCargo.lowercase().contains(q)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SearchWithAddBar(
            query = query,
            onQueryChange = { query = it },
            placeholder = "Buscar placa, frota, doca, setor ou carga...",
            addButtonLabel = "Agendar",
            onAddClick = onAddClick,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )

        Text(
            text = "${filtered.size} agendamento(s) consolidados nas 180 docas",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered, key = { "${it.lineId}_${it.schedule.id}" }) { entry ->
                val s = entry.schedule
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onAppointmentClick(entry.lineId, s) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = Color(s.colorHex).copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = s.plate,
                                        color = Color(s.colorHex),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = "${s.fleetCode} • ${entry.lineCode}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            StatusBadge(label = s.status.label, color = Color(s.status.colorHex))
                        }

                        Text(
                            text = "Dia ${s.day}/30 • ${s.timeWindowLabel} (${s.durationLabel} / ${s.slotCount} slots) • ${entry.sectorCode}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "↓ ${s.dischargeCargo}  |  ↑ ${s.returnCargo}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${s.carrier} • ${s.configuration} • %.1f t".format(s.tonnage),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
