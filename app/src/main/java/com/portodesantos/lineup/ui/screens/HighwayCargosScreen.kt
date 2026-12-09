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
import androidx.compose.material3.Switch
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
import com.portodesantos.lineup.data.model.HighwayCargoItem
import com.portodesantos.lineup.ui.components.SearchWithAddBar
import com.portodesantos.lineup.ui.components.StatusBadge
import java.util.UUID

/**
 * RF021 / RN018: Catálogo de perfis de carga rodoviária (↓ Descarga azul vs ↑ Retorno laranja)
 * com equipamento de operação e tempo padrão em slots de 15 minutos.
 */
@Composable
fun HighwayCargosScreen(
    cargos: List<HighwayCargoItem>,
    onSaveCargo: (HighwayCargoItem, Boolean) -> Boolean,
    onDeleteCargo: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var editingCargo by remember { mutableStateOf<HighwayCargoItem?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val filtered = remember(cargos, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) cargos
        else cargos.filter {
            it.name.lowercase().contains(q) ||
                it.code.lowercase().contains(q) ||
                it.equipment.lowercase().contains(q) ||
                it.flowTag.lowercase().contains(q)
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
            placeholder = "Buscar carga, equipamento, descarga ou retorno...",
            addButtonLabel = "Carga",
            onAddClick = { showCreateDialog = true },
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered, key = { it.id }) { cargo ->
                val flowColor = if (cargo.isReturn) Color(0xFFEF6C00) else Color(0xFF1565C0)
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
                                StatusBadge(label = cargo.flowTag, color = flowColor)
                                Text(
                                    text = cargo.code,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row {
                                IconButton(onClick = { editingCargo = cargo }) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Editar carga")
                                }
                                IconButton(onClick = { onDeleteCargo(cargo.id) }) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = "Remover carga",
                                        tint = Color(0xFFC62828)
                                    )
                                }
                            }
                        }

                        Text(
                            text = cargo.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Equipamento: ${cargo.equipment}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Tempo padrão de doca: ${cargo.dwellTimeLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = flowColor
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog || editingCargo != null) {
        HighwayCargoFormDialog(
            initial = editingCargo,
            onDismiss = {
                showCreateDialog = false
                editingCargo = null
            },
            onSave = { item, isEdit ->
                if (onSaveCargo(item, isEdit)) {
                    showCreateDialog = false
                    editingCargo = null
                }
            }
        )
    }
}

@Composable
private fun HighwayCargoFormDialog(
    initial: HighwayCargoItem?,
    onDismiss: () -> Unit,
    onSave: (HighwayCargoItem, Boolean) -> Unit
) {
    val isEdit = initial != null
    var code by remember { mutableStateOf(initial?.code ?: "") }
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var isReturn by remember { mutableStateOf(initial?.isReturn ?: false) }
    var equipment by remember { mutableStateOf(initial?.equipment ?: "Tombador Hidráulico") }
    var dwellSlotsText by remember { mutableStateOf(initial?.dwellTimeSlots?.toString() ?: "8") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEdit) "Editar Carga Rodoviária" else "Nova Carga Rodoviária") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it.uppercase() },
                    label = { Text("Código (ex: SOJA-D)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Descrição da Carga") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = equipment,
                    onValueChange = { equipment = it },
                    label = { Text("Equipamento (Tombador / Moega / RTG)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dwellSlotsText,
                    onValueChange = { dwellSlotsText = it },
                    label = { Text("Permanência Padrão (slots de 15 min)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isReturn) "Fluxo: ↑ Retorno (Importação)" else "Fluxo: ↓ Descarga (Exportação)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Switch(checked = isReturn, onCheckedChange = { isReturn = it })
                }
            }
        },
        confirmButton = {
            Button(
                enabled = code.isNotBlank() && name.isNotBlank(),
                onClick = {
                    val slots = (dwellSlotsText.toIntOrNull() ?: 8).coerceIn(1, 48)
                    val item = HighwayCargoItem(
                        id = initial?.id ?: "hc-${UUID.randomUUID().toString().take(8)}",
                        code = code.trim().uppercase(),
                        name = name.trim(),
                        isReturn = isReturn,
                        equipment = equipment.trim(),
                        dwellTimeSlots = slots,
                        colorHex = if (isReturn) 0xFFEF6C00 else 0xFF1565C0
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
