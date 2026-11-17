package com.portodesantos.lineup.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.portodesantos.lineup.data.model.RegisteredVessel

@Composable
fun PortShipsScreen(vessels: List<RegisteredVessel>) {
    var search by rememberSaveable { mutableStateOf("") }
    val results = vessels.filter { it.shipName.contains(search, true) || it.imoCode.contains(search) || it.vesselClass.contains(search, true) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { SearchField(search, { search = it }, "Buscar navio, IMO ou classe") }
        item { Text("${results.size} navios cadastrados · Frota ilustrativa", style = MaterialTheme.typography.titleMedium) }
        if (results.isEmpty()) item { EmptyState() }
        items(results, key = { it.imoCode }) { vessel ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(vessel.shipName, style = MaterialTheme.typography.titleLarge)
                    Text("IMO ${vessel.imoCode} · ${vessel.vesselClass}")
                    Text("Calado ${vessel.maxDraft} m")
                    Text("Carga padrão: ${vessel.defaultProduct} · ${vessel.defaultTonnage.tons()} t")
                }
            }
        }
    }
}
