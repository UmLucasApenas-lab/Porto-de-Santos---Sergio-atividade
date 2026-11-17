package com.portodesantos.lineup.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.portodesantos.lineup.data.model.PortCargoCatalogItem

@Composable
fun PortCargosScreen(cargos: List<PortCargoCatalogItem>) {
    var search by rememberSaveable { mutableStateOf("") }
    val results = cargos.filter { it.productName.contains(search, true) || it.category.label.contains(search, true) || it.productCode.contains(search, true) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { SearchField(search, { search = it }, "Buscar carga, código ou categoria") }
        item { Text("${results.size} produtos · Pranchas de referência mock", style = MaterialTheme.typography.titleMedium) }
        if (results.isEmpty()) item { EmptyState() }
        items(results, key = { it.productCode }) { cargo ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${cargo.productCode} · ${cargo.productName}", style = MaterialTheme.typography.titleMedium)
                    Text(cargo.category.label)
                    Text(cargo.operationType)
                    Text("${cargo.dailyRateTon.tons()} t/dia", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}
