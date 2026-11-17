package com.portodesantos.lineup.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.portodesantos.lineup.data.model.*
import com.portodesantos.lineup.ui.viewmodel.MooringEditor

@Composable
fun ShipMooringDialog(editor: MooringEditor, berths: List<Berth>, vessels: List<RegisteredVessel>,
                      cargos: List<PortCargoCatalogItem>, onDismiss: () -> Unit,
                      onSave: (String, ShipSchedule) -> String?, onDelete: (String) -> Unit) {
    val initial = editor.schedule
    var berthId by rememberSaveable { mutableStateOf(editor.berthId) }
    val defaultVessel = vessels.first { vessel ->
        cargos.first { it.productName == vessel.defaultProduct }.category == berths.first { it.id == berthId }.category
    }
    var imo by rememberSaveable { mutableStateOf(initial?.imoCode ?: defaultVessel.imoCode) }
    var product by rememberSaveable { mutableStateOf(initial?.cargoProduct ?: defaultVessel.defaultProduct) }
    var tonnage by rememberSaveable { mutableStateOf(initial?.tonnage?.toString() ?: defaultVessel.defaultTonnage.toString()) }
    var start by rememberSaveable { mutableStateOf(initial?.startDay?.toString() ?: "1") }
    var end by rememberSaveable { mutableStateOf(initial?.endDay?.toString() ?: "4") }
    var status by rememberSaveable { mutableStateOf(initial?.status ?: MooringStatus.PROGRAMADO) }
    var error by remember { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    val berth = berths.first { it.id == berthId }
    val vessel = vessels.first { it.imoCode == imo }
    val cargo = cargos.first { it.productName == product }

    AlertDialog(onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Atracar navio" else "Editar atracação") },
        text = {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ChoiceMenu("Berço", berth, berths, { it.name }, { berthId = it.id; error = null })
                Text("${berth.category.label} · Calado máximo ${berth.maxDraft} m", style = MaterialTheme.typography.bodySmall)
                ChoiceMenu("Navio", vessel, vessels, { "${it.shipName} · IMO ${it.imoCode}" }, {
                    imo = it.imoCode; product = it.defaultProduct; tonnage = it.defaultTonnage.toString(); error = null
                })
                Text("${vessel.vesselClass} · Calado ${vessel.maxDraft} m", style = MaterialTheme.typography.bodySmall)
                ChoiceMenu("Carga", cargo, cargos, { "${it.productName} · ${it.operationType}" }, { product = it.productName })
                OutlinedTextField(tonnage, { tonnage = it }, label = { Text("Volume (t)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(start, { start = it }, label = { Text("Dia inicial") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(end, { end = it }, label = { Text("Liberação") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                Text("Início incluso; liberação exclusiva (até 31). Nenhum dia ocupado pode ter maré crítica.", style = MaterialTheme.typography.bodySmall)
                ChoiceMenu("Status", status, MooringStatus.entries, { it.label }, { status = it })
                Text("${cargo.operationType} · Prancha ${cargo.dailyRateTon.tons()} t/dia", style = MaterialTheme.typography.bodySmall)
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                if (initial != null) TextButton(onClick = { confirmDelete = true }) { Text("Excluir atracação", color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            Button(onClick = {
                val amount = tonnage.replace(',', '.').toDoubleOrNull()
                val first = start.toIntOrNull()
                val last = end.toIntOrNull()
                if (amount == null || first == null || last == null) {
                    error = "Preencha volume e dias com números válidos."
                } else {
                    error = onSave(berthId, ShipSchedule(initial?.id ?: "", vessel.shipName, imo, product, amount, first, last, status))
                    if (error == null) onDismiss()
                }
            }) { Text("Salvar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
    if (confirmDelete && initial != null) AlertDialog(
        onDismissRequest = { confirmDelete = false }, title = { Text("Excluir ${initial.shipName}?") },
        text = { Text("Esta atracação será removida do planejamento local.") },
        confirmButton = { TextButton(onClick = { onDelete(initial.id) }) { Text("Excluir") } },
        dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Voltar") } },
    )
}
