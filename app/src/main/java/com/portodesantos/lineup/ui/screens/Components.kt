package com.portodesantos.lineup.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.portodesantos.lineup.data.model.MooringStatus
import java.text.NumberFormat
import java.util.Locale

fun Double.tons(): String = NumberFormat.getNumberInstance(Locale.forLanguageTag("pt-BR")).apply {
    maximumFractionDigits = 1
}.format(this)

@Composable
fun <T> ChoiceMenu(label: String, selected: T, options: List<T>, name: (T) -> String, onSelect: (T) -> Unit,
                   modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text("$label: ${name(selected)} ▾")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.heightIn(max = 360.dp)) {
            options.forEach { item ->
                DropdownMenuItem(text = { Text(name(item)) }, onClick = { expanded = false; onSelect(item) })
            }
        }
    }
}

@Composable
fun SearchField(value: String, onChange: (String) -> Unit, label: String) {
    OutlinedTextField(value, onChange, label = { Text(label) }, singleLine = true, modifier = Modifier.fillMaxWidth())
}

@Composable
fun EmptyState(text: String = "Nenhum resultado para esta busca.") {
    Text(text, Modifier.padding(24.dp), style = MaterialTheme.typography.bodyLarge)
}

@Composable
fun StatusBadge(status: MooringStatus) {
    Surface(color = androidx.compose.ui.graphics.Color(status.colorArgb).copy(alpha = 0.18f), shape = MaterialTheme.shapes.small) {
        Text(status.label, Modifier.padding(horizontal = 10.dp, vertical = 5.dp), style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
fun SettingsScreen() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Ambiente de demonstração", style = MaterialTheme.typography.headlineSmall)
        Text("Modo Local / Mock · 100% offline")
        Text("Dados sintéticos inspirados no Porto de Santos. Nomes, IMOs, pranchas, calados e marés são ilustrativos e não devem orientar operações reais.")
        Text("As alterações ficam em memória durante esta sessão e sobrevivem à rotação de tela. Ao encerrar o processo, o cenário inicial é restaurado.")
        Text("Intervalos: o dia inicial é ocupado e o dia de liberação é exclusivo. A liberação 31 corresponde ao fim do dia 30.")
        Text("Arraste o centro do casco para mover; as extremidades alteram o início ou a liberação. Toque no navio para editar. O formulário também permite todas as alterações sem gestos.")
        Text("As três tábuas usam um horizonte de 30 dias. A ativação de uma tábua é recusada quando suas marés críticas entram em conflito com uma atracação existente.")
        Text("Gêmeo Digital do Porto de Santos · APS\nMódulo Marítimo · Primeira entrega", style = MaterialTheme.typography.labelLarge)
    }
}
