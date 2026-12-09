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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.portodesantos.lineup.data.model.RegisteredTruck
import com.portodesantos.lineup.ui.components.SearchWithAddBar
import java.util.UUID

/**
 * RF020 / RN019: Cadastro, pesquisa e gestão de Caminhões & Frotas (30+ veículos Mercosul).
 */
@Composable
fun HighwayTrucksScreen(
    trucks: List<RegisteredTruck>,
    onSaveTruck: (RegisteredTruck, Boolean) -> Boolean,
    onDeleteTruck: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var editingTruck by remember { mutableStateOf<RegisteredTruck?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val filtered = remember(trucks, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) trucks
        else trucks.filter {
            it.plate.lowercase().contains(q) ||
                it.fleetCode.lowercase().contains(q) ||
                it.carrier.lowercase().contains(q) ||
                it.configuration.lowercase().contains(q)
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
            placeholder = "Buscar placa Mercosul, frota ou transportadora...",
            addButtonLabel = "Frota",
            onAddClick = { showCreateDialog = true },
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered, key = { it.id }) { truck ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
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
                                    color = Color(0xFF0D47A1).copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = truck.plate,
                                        color = Color(0xFF0D47A1),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = "${truck.fleetCode} • ${truck.carrier}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Row {
                                IconButton(onClick = { editingTruck = truck }) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Editar frota")
                                }
                                IconButton(onClick = { onDeleteTruck(truck.id) }) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = "Remover frota",
                                        tint = Color(0xFFC62828)
                                    )
                                }
                            }
                        }

                        Text(
                            text = "Configuração: ${truck.configuration} • PBTC %.1f t".format(truck.pbtcTons),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "↓ ${truck.defaultDischargeCargo}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF1565C0),
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "↑ ${truck.defaultReturnCargo}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFEF6C00),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog || editingTruck != null) {
        RegisteredTruckFormDialog(
            initial = editingTruck,
            onDismiss = {
                showCreateDialog = false
                editingTruck = null
            },
            onSave = { truck, isEdit ->
                if (onSaveTruck(truck, isEdit)) {
                    showCreateDialog = false
                    editingTruck = null
                }
            }
        )
    }
}

@Composable
private fun RegisteredTruckFormDialog(
    initial: RegisteredTruck?,
    onDismiss: () -> Unit,
    onSave: (RegisteredTruck, Boolean) -> Unit
) {
    val isEdit = initial != null
    var plate by remember { mutableStateOf(initial?.plate ?: "") }
    var fleetCode by remember { mutableStateOf(initial?.fleetCode ?: "FRT-200") }
    var carrier by remember { mutableStateOf(initial?.carrier ?: "") }
    var config by remember { mutableStateOf(initial?.configuration ?: "Rodotrem (74.0 t)") }
    var pbtcText by remember { mutableStateOf(initial?.pbtcTons?.toString() ?: "74.0") }
    var discharge by remember { mutableStateOf(initial?.defaultDischargeCargo ?: "Soja em Grãos (Exportação)") }
    var ret by remember { mutableStateOf(initial?.defaultReturnCargo ?: "Fertilizante NPK / Ureia") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEdit) "Editar Caminhão / Frota" else "Cadastrar Caminhão") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = plate,
                    onValueChange = { plate = it.uppercase() },
                    label = { Text("Placa Mercosul (ex: BRA2E19)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = fleetCode,
                    onValueChange = { fleetCode = it },
                    label = { Text("Código da Frota") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = carrier,
                    onValueChange = { carrier = it },
                    label = { Text("Transportadora") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = config,
                    onValueChange = { config = it },
                    label = { Text("Configuração (Rodotrem / Bitrem / LS)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pbtcText,
                    onValueChange = { pbtcText = it },
                    label = { Text("PBTC (toneladas)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = discharge,
                    onValueChange = { discharge = it },
                    label = { Text("↓ Descarga Padrão") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ret,
                    onValueChange = { ret = it },
                    label = { Text("↑ Retorno Padrão") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = plate.trim().length >= 7 && carrier.isNotBlank(),
                onClick = {
                    val item = RegisteredTruck(
                        id = initial?.id ?: "trk-${UUID.randomUUID().toString().take(8)}",
                        plate = plate.trim().uppercase(),
                        fleetCode = fleetCode.trim(),
                        carrier = carrier.trim(),
                        configuration = config.trim(),
                        pbtcTons = pbtcText.replace(",", ".").toDoubleOrNull() ?: 57.0,
                        defaultDischargeCargo = discharge.trim(),
                        defaultReturnCargo = ret.trim()
                    )
                    onSave(item, isEdit)
                }
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
