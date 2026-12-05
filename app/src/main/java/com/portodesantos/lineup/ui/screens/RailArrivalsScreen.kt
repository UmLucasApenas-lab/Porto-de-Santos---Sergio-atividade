package com.portodesantos.lineup.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.portodesantos.lineup.data.model.RailArrival
import com.portodesantos.lineup.data.model.RailArrivalStatus
import com.portodesantos.lineup.ui.components.SearchWithAddBar
import com.portodesantos.lineup.ui.components.StatusBadge
import java.text.NumberFormat
import java.util.Locale
import java.util.UUID

/**
 * Programação de Chegada de Locomotivas e Composições (RF016).
 */
@Composable
fun RailArrivalsScreen(
    railArrivals: List<RailArrival>,
    onSaveRailArrival: (arrival: RailArrival, isEdit: Boolean) -> Boolean,
    onDeleteRailArrival: (arrivalId: String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf<RailArrivalStatus?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    var editingArrival by remember { mutableStateOf<RailArrival?>(null) }

    val numberFormat = remember { NumberFormat.getNumberInstance(Locale("pt", "BR")) }
    val filtered = remember(railArrivals, query, selectedStatus) {
        val q = query.trim().lowercase()
        railArrivals.filter { item ->
            val matchesStatus = selectedStatus == null || item.status == selectedStatus
            val matchesQuery = q.isEmpty() ||
                item.compositionCode.lowercase().contains(q) ||
                item.locomotivePrefix.lowercase().contains(q) ||
                item.cargoProduct.lowercase().contains(q) ||
                item.destinationFacility.lowercase().contains(q)
            matchesStatus && matchesQuery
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
            placeholder = "Buscar composição, locomotiva ou moega...",
            onQueryChange = { query = it },
            addButtonLabel = "Nova",
            onAddClick = {
                editingArrival = null
                showDialog = true
            }
        )

        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = selectedStatus == null,
                    onClick = { selectedStatus = null },
                    label = { Text("Todas (${railArrivals.size})") }
                )
            }
            items(RailArrivalStatus.entries) { status ->
                FilterChip(
                    selected = selectedStatus == status,
                    onClick = {
                        selectedStatus = if (selectedStatus == status) null else status
                    },
                    label = { Text(status.displayName) },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(status.color)
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "${filtered.size} chegadas programadas (toque para editar)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(filtered, key = { it.id }) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            editingArrival = item
                            showDialog = true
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
                                text = "${item.etaWindow} • ${item.compositionCode}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            StatusBadge(
                                label = item.status.displayName,
                                color = item.status.color
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Locomotiva ${item.locomotivePrefix} • Origem: ${item.originAxis}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Destino: ${item.destinationFacility}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${item.cargoProduct} • ${item.wagonCount} vagões (${numberFormat.format(item.tonnage.toInt())} t)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }

    if (showDialog) {
        RailArrivalFormDialog(
            editingArrival = editingArrival,
            onDismiss = { showDialog = false },
            onSave = { arrival, isEdit ->
                if (onSaveRailArrival(arrival, isEdit)) {
                    showDialog = false
                }
            },
            onDelete = { id ->
                onDeleteRailArrival(id)
                showDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RailArrivalFormDialog(
    editingArrival: RailArrival?,
    onDismiss: () -> Unit,
    onSave: (RailArrival, Boolean) -> Unit,
    onDelete: (String) -> Unit
) {
    val isEdit = editingArrival != null
    var compCode by remember { mutableStateOf(editingArrival?.compositionCode ?: "COMP-SOJ-901") }
    var locoPrefix by remember { mutableStateOf(editingArrival?.locomotivePrefix ?: "MRS-7104") }
    var originAxis by remember { mutableStateOf(editingArrival?.originAxis ?: "Eixo Cremalheira (Raiz da Serra)") }
    var destination by remember { mutableStateOf(editingArrival?.destinationFacility ?: "Moega Subterrânea TGG-01") }
    var cargo by remember { mutableStateOf(editingArrival?.cargoProduct ?: "Soja em Grão") }
    var wagonsText by remember { mutableStateOf(editingArrival?.wagonCount?.toString() ?: "80") }
    var tonnageText by remember { mutableStateOf(editingArrival?.tonnage?.toInt()?.toString() ?: "7600") }
    var eta by remember { mutableStateOf(editingArrival?.etaWindow ?: "20:00") }
    var status by remember { mutableStateOf(editingArrival?.status ?: RailArrivalStatus.EM_TRANSITO) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEdit) "Editar Chegada Ferroviária" else "Programar Chegada") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = compCode,
                    onValueChange = { compCode = it },
                    label = { Text("Código da Composição") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = locoPrefix,
                    onValueChange = { locoPrefix = it },
                    label = { Text("Locomotiva") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = originAxis,
                    onValueChange = { originAxis = it },
                    label = { Text("Eixo / Pátio de Origem") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = destination,
                    onValueChange = { destination = it },
                    label = { Text("Destino (Moega / Pátio)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = cargo,
                    onValueChange = { cargo = it },
                    label = { Text("Carga") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = wagonsText,
                        onValueChange = { wagonsText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Vagões") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = tonnageText,
                        onValueChange = { tonnageText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Toneladas") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = eta,
                        onValueChange = { eta = it },
                        label = { Text("ETA") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RailArrivalStatus.entries.forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(st.displayName) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    RailArrival(
                        id = editingArrival?.id ?: "RAR-${UUID.randomUUID().toString().take(5)}",
                        compositionCode = compCode.trim().ifEmpty { "COMP-001" },
                        locomotivePrefix = locoPrefix.trim().ifEmpty { "MRS-7104" },
                        originAxis = originAxis.trim().ifEmpty { "Serra" },
                        destinationFacility = destination.trim().ifEmpty { "Pátio Saboó" },
                        cargoProduct = cargo.trim().ifEmpty { "Soja" },
                        wagonCount = wagonsText.toIntOrNull() ?: 60,
                        tonnage = tonnageText.toDoubleOrNull() ?: 5000.0,
                        etaWindow = eta.trim().ifEmpty { "12:00" },
                        status = status
                    ),
                    isEdit
                )
            }) { Text(if (isEdit) "Salvar" else "Programar") }
        },
        dismissButton = {
            Row {
                if (isEdit && editingArrival != null) {
                    TextButton(onClick = { onDelete(editingArrival.id) }) {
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
