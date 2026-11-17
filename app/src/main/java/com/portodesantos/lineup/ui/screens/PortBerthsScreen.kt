package com.portodesantos.lineup.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.portodesantos.lineup.data.model.Berth

@Composable
fun PortBerthsScreen(berths: List<Berth>, onAdd: (String) -> Unit) {
    var search by rememberSaveable { mutableStateOf("") }
    val results = berths.filter { it.name.contains(search, true) || it.sectorName.contains(search, true) || it.category.label.contains(search, true) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { SearchField(search, { search = it }, "Buscar berço, setor ou categoria") }
        item { Text("${results.size} de ${berths.size} berços", style = MaterialTheme.typography.titleMedium) }
        if (results.isEmpty()) item { EmptyState() }
        items(results, key = { it.id }) { berth ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(berth.name, style = MaterialTheme.typography.titleMedium)
                    Text(berth.sectorName)
                    Text("${berth.category.label} · Calado ${berth.maxDraft} m")
                    Text("${berth.schedules.size} atracações · ${berth.schedules.sumOf { it.tonnage }.tons()} t")
                    TextButton(onClick = { onAdd(berth.id) }) { Text("+ Atracar neste berço") }
                }
            }
        }
    }
}
