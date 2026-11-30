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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.portodesantos.lineup.data.model.CargoCategory
import com.portodesantos.lineup.data.model.PortCargoCatalogItem
import java.text.NumberFormat
import java.util.Locale

/**
 * Catálogo e gestão de cargas portuárias e pranchas diárias (RF006).
 */
@Composable
fun PortCargosScreen(
    cargoCatalog: List<PortCargoCatalogItem>,
    onSaveCargo: (item: PortCargoCatalogItem, originalCode: String?) -> Boolean,
    onDeleteCargo: (productCode: String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<CargoCategory?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    var editingCargo by remember { mutableStateOf<PortCargoCatalogItem?>(null) }

    val numberFormat = remember { NumberFormat.getNumberInstance(Locale("pt", "BR")) }
    val filtered = remember(cargoCatalog, query, selectedCategory) {
        val q = query.trim().lowercase()
        cargoCatalog.filter { item ->
            val matchesCat = selectedCategory == null || item.category == selectedCategory
            val matchesQuery = q.isEmpty() ||
                item.productName.lowercase().contains(q) ||
                item.productCode.lowercase().contains(q) ||
                item.category.displayName.lowercase().contains(q)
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
                placeholder = { Text("Buscar produto ou código...") },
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
                    editingCargo = null
                    showDialog = true
                },
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Nova")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("Todas") }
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
            text = "${filtered.size} cargas no catálogo (toque para editar)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(filtered, key = { it.productCode }) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            editingCargo = item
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
                                text = "${item.productCode} • ${item.productName}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Operação: ${item.operationType} • Prancha: ${numberFormat.format(item.dailyRateTon.toInt())} t/dia",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = item.category.badgeColor.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = item.category.displayName,
                                color = item.category.badgeColor,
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
        CargoFormDialog(
            editingCargo = editingCargo,
            onDismiss = { showDialog = false },
            onSave = { item, originalCode ->
                if (onSaveCargo(item, originalCode)) {
                    showDialog = false
                }
            },
            onDelete = { code ->
                onDeleteCargo(code)
                showDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CargoFormDialog(
    editingCargo: PortCargoCatalogItem?,
    onDismiss: () -> Unit,
    onSave: (PortCargoCatalogItem, String?) -> Unit,
    onDelete: (String) -> Unit
) {
    val isEdit = editingCargo != null
    var code by remember { mutableStateOf(editingCargo?.productCode ?: "CRG-016") }
    var name by remember { mutableStateOf(editingCargo?.productName ?: "") }
    var operationType by remember { mutableStateOf(editingCargo?.operationType ?: "Embarque") }
    var rateText by remember { mutableStateOf(editingCargo?.dailyRateTon?.toInt()?.toString() ?: "15000") }
    var category by remember { mutableStateOf(editingCargo?.category ?: CargoCategory.CARGA_GERAL) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEdit) "Editar Carga" else "Nova Carga Portuária") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("Código") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome do Produto") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = operationType,
                    onValueChange = { operationType = it },
                    label = { Text("Tipo de Operação") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = rateText,
                    onValueChange = { rateText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Prancha Média Diária (t/dia)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Categoria", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CargoCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.displayName) }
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
                val rate = rateText.toDoubleOrNull()
                if (code.trim().isEmpty() || name.trim().isEmpty()) {
                    error = "Informe código e nome do produto."
                    return@Button
                }
                if (rate == null || rate <= 0.0) {
                    error = "Informe uma prancha diária válida."
                    return@Button
                }
                onSave(
                    PortCargoCatalogItem(
                        productCode = code.trim(),
                        productName = name.trim(),
                        operationType = operationType.trim().ifEmpty { "Embarque" },
                        dailyRateTon = rate,
                        category = category
                    ),
                    editingCargo?.productCode
                )
            }) {
                Text(if (isEdit) "Salvar" else "Cadastrar")
            }
        },
        dismissButton = {
            Row {
                if (isEdit && editingCargo != null) {
                    TextButton(onClick = { onDelete(editingCargo.productCode) }) {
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
