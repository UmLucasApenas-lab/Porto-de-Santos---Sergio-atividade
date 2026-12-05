package com.portodesantos.lineup.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.portodesantos.lineup.data.model.LocomotiveStatus
import com.portodesantos.lineup.data.model.RailLocomotive
import com.portodesantos.lineup.data.model.RailWagon
import com.portodesantos.lineup.ui.components.SearchWithAddBar
import com.portodesantos.lineup.ui.components.StatusBadge
import java.util.UUID

/**
 * Cadastro e Gestão de Locomotivas (RF013) com acesso ao modal de Vagões (RF014).
 */
@Composable
fun RailLocomotivesScreen(
    locomotives: List<RailLocomotive>,
    wagons: List<RailWagon>,
    onSaveLocomotive: (loco: RailLocomotive, isEdit: Boolean) -> Boolean,
    onDeleteLocomotive: (locoId: String) -> Unit,
    onSaveWagon: (wagon: RailWagon, isEdit: Boolean) -> Boolean,
    onDeleteWagon: (wagonId: String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var showLocoDialog by remember { mutableStateOf(false) }
    var editingLoco by remember { mutableStateOf<RailLocomotive?>(null) }

    var wagonsModalLoco by remember { mutableStateOf<RailLocomotive?>(null) }
    var showAllWagonsModal by remember { mutableStateOf(false) }

    val filtered = remember(locomotives, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) locomotives
        else locomotives.filter {
            it.prefix.lowercase().contains(q) ||
                it.model.lowercase().contains(q) ||
                it.operatorName.lowercase().contains(q)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(12.dp)
    ) {
        SearchWithAddBar(
            query = query,
            placeholder = "Buscar prefixo, modelo ou operadora...",
            onQueryChange = { query = it },
            addButtonLabel = "Nova",
            onAddClick = {
                editingLoco = null
                showLocoDialog = true
            }
        )

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${filtered.size} locomotivas cadastradas",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(
                onClick = { showAllWagonsModal = true },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Inspecionar Frota de Vagões (${wagons.size})", style = MaterialTheme.typography.labelSmall)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(filtered, key = { it.id }) { loco ->
                val attachedCount = wagons.count { it.assignedLocomotiveId == loco.id }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            editingLoco = loco
                            showLocoDialog = true
                        },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${loco.prefix} • ${loco.model}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            StatusBadge(
                                label = loco.status.displayName,
                                color = loco.status.color
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Operadora: ${loco.operatorName} • Potência: ${loco.horsepower} HP",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Vagões vinculados: $attachedCount",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            OutlinedButton(
                                onClick = { wagonsModalLoco = loco },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                            ) {
                                Text("Vagões & Inspeção", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLocoDialog) {
        LocomotiveFormDialog(
            editingLoco = editingLoco,
            onDismiss = { showLocoDialog = false },
            onSave = { loco, isEdit ->
                if (onSaveLocomotive(loco, isEdit)) {
                    showLocoDialog = false
                }
            },
            onDelete = { id ->
                onDeleteLocomotive(id)
                showLocoDialog = false
            }
        )
    }

    if (showAllWagonsModal || wagonsModalLoco != null) {
        WagonsManagementModal(
            wagons = wagons,
            filterLocomotiveId = wagonsModalLoco?.id,
            filterLocomotivePrefix = wagonsModalLoco?.prefix,
            onSaveWagon = onSaveWagon,
            onDeleteWagon = onDeleteWagon,
            onDismiss = {
                showAllWagonsModal = false
                wagonsModalLoco = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LocomotiveFormDialog(
    editingLoco: RailLocomotive?,
    onDismiss: () -> Unit,
    onSave: (RailLocomotive, Boolean) -> Unit,
    onDelete: (String) -> Unit
) {
    val isEdit = editingLoco != null
    var prefix by remember { mutableStateOf(editingLoco?.prefix ?: "MRS-") }
    var model by remember { mutableStateOf(editingLoco?.model ?: "GE AC44i") }
    var operatorName by remember { mutableStateOf(editingLoco?.operatorName ?: "MRS Logística") }
    var hpText by remember { mutableStateOf(editingLoco?.horsepower?.toString() ?: "4400") }
    var status by remember { mutableStateOf(editingLoco?.status ?: LocomotiveStatus.ATIVA) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEdit) "Editar Locomotiva" else "Cadastrar Locomotiva") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = prefix,
                    onValueChange = { prefix = it },
                    label = { Text("Prefixo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = model,
                    onValueChange = { model = it },
                    label = { Text("Modelo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = operatorName,
                    onValueChange = { operatorName = it },
                    label = { Text("Operadora") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = hpText,
                    onValueChange = { hpText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Potência (HP)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LocomotiveStatus.entries.forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(st.displayName) }
                        )
                    }
                }
                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val hp = hpText.toIntOrNull()
                if (prefix.trim().isEmpty() || hp == null || hp <= 0) {
                    error = "Informe prefixo e potência válidos."
                    return@Button
                }
                onSave(
                    RailLocomotive(
                        id = editingLoco?.id ?: "LOC-${UUID.randomUUID().toString().take(5)}",
                        prefix = prefix.trim(),
                        model = model.trim().ifEmpty { "GE AC44i" },
                        operatorName = operatorName.trim().ifEmpty { "FIPS" },
                        horsepower = hp,
                        status = status
                    ),
                    isEdit
                )
            }) { Text(if (isEdit) "Salvar" else "Cadastrar") }
        },
        dismissButton = {
            Row {
                if (isEdit && editingLoco != null) {
                    TextButton(onClick = { onDelete(editingLoco.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = null, tint = Color(0xFFD32F2F), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Excluir", color = Color(0xFFD32F2F))
                    }
                }
                TextButton(onClick = onDismiss) { Text("Cancelar") }
            }
        }
    )
}
