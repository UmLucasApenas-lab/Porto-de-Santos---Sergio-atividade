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
import com.portodesantos.lineup.data.model.Berth
import com.portodesantos.lineup.data.model.CargoCategory
import java.util.UUID

/**
 * Cadastro e Gestão dos 60 Berços Portuários (RF005).
 */
@Composable
fun PortBerthsScreen(
    berths: List<Berth>,
    onSaveBerth: (berth: Berth, isEdit: Boolean) -> Boolean,
    onDeleteBerth: (berthId: String) -> Boolean
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<CargoCategory?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    var editingBerth by remember { mutableStateOf<Berth?>(null) }

    val filtered = remember(berths, query, selectedCategory) {
        val q = query.trim().lowercase()
        berths.filter { berth ->
            val matchesCat = selectedCategory == null || berth.category == selectedCategory
            val matchesQuery = q.isEmpty() ||
                berth.name.lowercase().contains(q) ||
                berth.sectorName.lowercase().contains(q) ||
                berth.category.displayName.lowercase().contains(q)
            matchesCat && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Buscar berço ou setor...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Limpar")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    editingBerth = null
                    showDialog = true
                },
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Novo")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("Todos") }
                )
            }
            items(CargoCategory.entries) { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = {
                        selectedCategory = if (selectedCategory == category) null else category
                    },
                    label = { Text(category.displayName) }
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Exibindo ${filtered.size} de ${berths.size} berços (toque para editar)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(filtered, key = { it.id }) { berth ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            editingBerth = berth
                            showDialog = true
                        },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = berth.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = berth.sectorName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Calado máx.: ${berth.maxDraft}m • Navios agendados: ${berth.schedules.size}",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        Surface(
                            color = berth.category.badgeColor.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = berth.category.displayName,
                                color = berth.category.badgeColor,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        BerthFormDialog(
            editingBerth = editingBerth,
            onDismiss = { showDialog = false },
            onSave = { berth, isEdit ->
                if (onSaveBerth(berth, isEdit)) {
                    showDialog = false
                }
            },
            onDelete = { berthId ->
                if (onDeleteBerth(berthId)) {
                    showDialog = false
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BerthFormDialog(
    editingBerth: Berth?,
    onDismiss: () -> Unit,
    onSave: (Berth, Boolean) -> Unit,
    onDelete: (String) -> Unit
) {
    val isEdit = editingBerth != null
    var name by remember { mutableStateOf(editingBerth?.name ?: "") }
    var sector by remember { mutableStateOf(editingBerth?.sectorName ?: "Margem Direita - Saboó") }
    var draftText by remember { mutableStateOf(editingBerth?.maxDraft?.toString() ?: "14.0") }
    var category by remember { mutableStateOf(editingBerth?.category ?: CargoCategory.CARGA_GERAL) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEdit) "Editar Berço" else "Cadastrar Novo Berço") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome do Berço") },
                    placeholder = { Text("Ex.: Berço 61 - Terminal Norte") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = sector,
                    onValueChange = { sector = it },
                    label = { Text("Setor / Margem") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = draftText,
                    onValueChange = { draftText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Calado Máximo (m)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Categoria Predominante", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CargoCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.displayName) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(cat.badgeColor)
                                )
                            }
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
                val trimmedName = name.trim()
                val draft = draftText.toDoubleOrNull()
                if (trimmedName.isEmpty()) {
                    error = "Informe o nome do berço."
                    return@Button
                }
                if (draft == null || draft <= 0.0) {
                    error = "Informe um calado válido."
                    return@Button
                }
                val berth = Berth(
                    id = editingBerth?.id ?: "BERTH-${UUID.randomUUID().toString().take(6)}",
                    name = trimmedName,
                    sectorName = sector.trim().ifEmpty { "Porto de Santos" },
                    maxDraft = draft,
                    category = category
                )
                onSave(berth, isEdit)
            }) {
                Text(if (isEdit) "Salvar" else "Cadastrar")
            }
        },
        dismissButton = {
            Row {
                if (isEdit && editingBerth != null) {
                    TextButton(onClick = { onDelete(editingBerth.id) }) {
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
