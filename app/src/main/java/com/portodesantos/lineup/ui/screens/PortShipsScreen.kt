package com.portodesantos.lineup.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import com.portodesantos.lineup.data.model.RegisteredVessel
import java.text.NumberFormat
import java.util.Locale

/**
 * Catálogo e gestão de navios mercantes e códigos IMO (RF007).
 */
@Composable
fun PortShipsScreen(
    vesselCatalog: List<RegisteredVessel>,
    onSaveVessel: (vessel: RegisteredVessel, originalImo: String?) -> Boolean,
    onDeleteVessel: (imoCode: String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var editingVessel by remember { mutableStateOf<RegisteredVessel?>(null) }

    val numberFormat = remember { NumberFormat.getNumberInstance(Locale("pt", "BR")) }
    val filtered = remember(vesselCatalog, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) vesselCatalog
        else vesselCatalog.filter {
            it.shipName.lowercase().contains(q) ||
                it.imoCode.lowercase().contains(q) ||
                it.vesselClass.lowercase().contains(q) ||
                it.defaultProduct.lowercase().contains(q)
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
                placeholder = { Text("Buscar navio, IMO ou classe...") },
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
                    editingVessel = null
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
        Text(
            text = "${filtered.size} embarcações cadastradas (toque para editar)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(filtered, key = { it.imoCode }) { vessel ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            editingVessel = vessel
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
                                text = vessel.shipName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${vessel.imoCode} • Classe ${vessel.vesselClass}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Carga padrão: ${vessel.defaultProduct} (${numberFormat.format(vessel.defaultTonnage.toInt())} t)",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${vessel.maxDraft}m",
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        VesselFormDialog(
            editingVessel = editingVessel,
            onDismiss = { showDialog = false },
            onSave = { vessel, originalImo ->
                if (onSaveVessel(vessel, originalImo)) {
                    showDialog = false
                }
            },
            onDelete = { imo ->
                onDeleteVessel(imo)
                showDialog = false
            }
        )
    }
}

@Composable
private fun VesselFormDialog(
    editingVessel: RegisteredVessel?,
    onDismiss: () -> Unit,
    onSave: (RegisteredVessel, String?) -> Unit,
    onDelete: (String) -> Unit
) {
    val isEdit = editingVessel != null
    var imoCode by remember { mutableStateOf(editingVessel?.imoCode ?: "IMO ") }
    var shipName by remember { mutableStateOf(editingVessel?.shipName ?: "") }
    var vesselClass by remember { mutableStateOf(editingVessel?.vesselClass ?: "Panamax") }
    var draftText by remember { mutableStateOf(editingVessel?.maxDraft?.toString() ?: "13.5") }
    var defaultProduct by remember { mutableStateOf(editingVessel?.defaultProduct ?: "Soja em Grão") }
    var tonnageText by remember { mutableStateOf(editingVessel?.defaultTonnage?.toInt()?.toString() ?: "50000") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEdit) "Editar Navio" else "Cadastrar Navio Mercante") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = imoCode,
                    onValueChange = { imoCode = it },
                    label = { Text("Código IMO") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = shipName,
                    onValueChange = { shipName = it },
                    label = { Text("Nome da Embarcação") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = vesselClass,
                    onValueChange = { vesselClass = it },
                    label = { Text("Classe / Porte") },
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
                OutlinedTextField(
                    value = defaultProduct,
                    onValueChange = { defaultProduct = it },
                    label = { Text("Carga Padrão") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tonnageText,
                    onValueChange = { tonnageText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Tonelagem Padrão (t)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val draft = draftText.toDoubleOrNull()
                val tonnage = tonnageText.toDoubleOrNull()
                if (imoCode.trim().isEmpty() || shipName.trim().isEmpty()) {
                    error = "Informe o código IMO e o nome do navio."
                    return@Button
                }
                if (draft == null || draft <= 0.0 || tonnage == null || tonnage <= 0.0) {
                    error = "Informe calado e tonelagem válidos."
                    return@Button
                }
                onSave(
                    RegisteredVessel(
                        imoCode = imoCode.trim(),
                        shipName = shipName.trim(),
                        vesselClass = vesselClass.trim().ifEmpty { "Panamax" },
                        maxDraft = draft,
                        defaultProduct = defaultProduct.trim().ifEmpty { "Carga Geral" },
                        defaultTonnage = tonnage
                    ),
                    editingVessel?.imoCode
                )
            }) {
                Text(if (isEdit) "Salvar" else "Cadastrar")
            }
        },
        dismissButton = {
            Row {
                if (isEdit && editingVessel != null) {
                    TextButton(onClick = { onDelete(editingVessel.imoCode) }) {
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
