package com.portodesantos.lineup.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.portodesantos.lineup.data.model.*
import com.portodesantos.lineup.ui.theme.color

@Composable
fun LineupScreen(
    berths: List<Berth>, filteredCount: Int, totalBerths: Int, shipCount: Int, tonnage: Double,
    tides: List<TideTable>, activeTide: TideTable, search: String, category: CargoCategory?,
    page: Int, pageCount: Int,
    onSearch: (String) -> Unit, onCategory: (CargoCategory?) -> Unit, onPage: (Int) -> Unit,
    onTide: (String) -> Unit, onAdd: () -> Unit, onEdit: (String, ShipSchedule) -> Unit,
    onMove: (String, String, Int, Int) -> String?, onMessage: (String) -> Unit,
    cargoCatalog: List<PortCargoCatalogItem>,
) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("O porto em movimento", style = MaterialTheme.typography.headlineSmall)
            Text("Planejamento marítimo · horizonte de 30 dias", style = MaterialTheme.typography.bodyMedium)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Berços no filtro" to "$filteredCount/$totalBerths", "Navios no filtro" to "$shipCount", "Volume total (t)" to tonnage.tons()).forEach { (label, value) ->
                    ElevatedCard(Modifier.weight(1f)) {
                        Column(Modifier.padding(12.dp)) {
                            Text(label, style = MaterialTheme.typography.labelSmall)
                            Text(value, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }
        item { ChoiceMenu("Tábua", activeTide, tides, { it.monthKey }, { onTide(it.id) }, Modifier.fillMaxWidth()) }
        item { SearchField(search, onSearch, "Buscar berço, setor, navio ou carga") }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { FilterChip(selected = category == null, onClick = { onCategory(null) }, label = { Text("Todas") }) }
                items(CargoCategory.entries) { option ->
                    FilterChip(selected = category == option, onClick = { onCategory(if (category == option) null else option) }, label = { Text(option.label) })
                }
            }
        }
        item {
            Button(onClick = onAdd, modifier = Modifier.fillMaxWidth()) { Text("+ Atracar navio") }
            Spacer(Modifier.height(8.dp))
            Text("Toque para editar · arraste o centro para mover · arraste as bordas para redimensionar.", style = MaterialTheme.typography.bodySmall)
            Text("Áreas sombreadas: maré baixa crítica. Dia de liberação exclusivo.", style = MaterialTheme.typography.bodySmall)
            Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MooringStatus.entries.forEach { StatusBadge(it) }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onPage(page - 1) }, enabled = page > 0) { Text("Anterior") }
                ChoiceMenu("Página", page, (0 until pageCount).toList(), { "${it + 1}/$pageCount" }, onPage, Modifier.weight(1f))
                OutlinedButton(onClick = { onPage(page + 1) }, enabled = page < pageCount - 1) { Text("Próximo") }
            }
        }
        if (berths.isEmpty()) item { EmptyState() }
        items(berths, key = { it.id }) { berth ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(berth.name, style = MaterialTheme.typography.titleMedium)
                    Text("${berth.sectorName} · Calado ${berth.maxDraft} m", style = MaterialTheme.typography.bodySmall)
                    Surface(color = berth.category.color().copy(alpha = 0.12f), shape = MaterialTheme.shapes.small) {
                        Text(berth.category.label, Modifier.padding(6.dp), color = berth.category.color(), style = MaterialTheme.typography.labelMedium)
                    }
                    BerthTimeline(berth, activeTide, { onEdit(berth.id, it) },
                        { id, start, end -> onMove(berth.id, id, start, end) }, onMessage,
                        cargoCatalog.associate { it.productName to it.operationType })
                    // Alternativa acessível ao toque em coordenadas no Canvas.
                    berth.schedules.sortedBy { it.startDay }.forEach { ship ->
                        TextButton(onClick = { onEdit(berth.id, ship) }) {
                            Text("Editar ${ship.shipName} · ${ship.startDay}–${ship.endDay} · ${ship.tonnage.tons()} t")
                        }
                    }
                    if (berth.schedules.isEmpty()) Text("Sem atracações neste berço.")
                }
            }
        }
    }
}
