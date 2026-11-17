package com.portodesantos.lineup.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.portodesantos.lineup.data.model.TideTable
import java.util.Locale

@Composable
fun PortTidesScreen(tides: List<TideTable>, active: TideTable, onSelect: (String) -> Unit) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { ChoiceMenu("Tábua ativa", active, tides, { it.monthKey }, { onSelect(it.id) }, Modifier.fillMaxWidth()) }
        item {
            Text("${active.dailyHeights.count { it.isCriticalLow }} dias críticos em 30 dias", style = MaterialTheme.typography.titleLarge)
            Text("Alturas diárias sintéticas. Maré baixa crítica bloqueia qualquer ocupação no dia; os demais dias estão liberados no cenário mock.", style = MaterialTheme.typography.bodyMedium)
        }
        items(active.dailyHeights, key = { it.day }) { day ->
            Card(colors = CardDefaults.cardColors(containerColor = if (day.isCriticalLow) Color(0xFFFFE3E3) else Color(0xFFE7F4F4)), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Dia ${day.day.toString().padStart(2, '0')}")
                    Text(String.format(Locale.forLanguageTag("pt-BR"), "%.2f m", day.heightMeters))
                    Text(if (day.isCriticalLow) "Baixa · bloqueado" else "Alta · liberado")
                }
            }
        }
    }
}
