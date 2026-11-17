package com.portodesantos.lineup.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.portodesantos.lineup.data.model.ShipSchedule
import com.portodesantos.lineup.ui.viewmodel.Arrival

@Composable
fun PortArrivalsScreen(arrivals: List<Arrival>, onEdit: (String, ShipSchedule) -> Unit) {
    var search by rememberSaveable { mutableStateOf("") }
    val results = arrivals.filter { row -> listOf(row.ship.shipName, row.ship.imoCode, row.ship.cargoProduct, row.berth.name, row.ship.status.label).any { it.contains(search, true) } }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { SearchField(search, { search = it }, "Buscar navio, IMO, carga, berço ou status") }
        item { Text("${results.size} atracações · ${results.sumOf { it.ship.tonnage }.tons()} t", style = MaterialTheme.typography.titleMedium) }
        if (results.isEmpty()) item { EmptyState("Nenhuma atracação encontrada.") }
        items(results, key = { it.ship.id }) { (berth, ship) ->
            Card(onClick = { onEdit(berth.id, ship) }, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(ship.shipName, style = MaterialTheme.typography.titleLarge)
                    Text("IMO ${ship.imoCode} · ${berth.name}")
                    Text("Dia ${ship.startDay} → liberação ${ship.endDay}")
                    Text("${ship.cargoProduct} · ${ship.tonnage.tons()} t")
                    StatusBadge(ship.status)
                    Text("Toque para editar", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}
