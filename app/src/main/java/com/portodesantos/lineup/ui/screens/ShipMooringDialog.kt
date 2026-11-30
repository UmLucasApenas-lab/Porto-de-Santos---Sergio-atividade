package com.portodesantos.lineup.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.portodesantos.lineup.data.model.MooringStatus
import com.portodesantos.lineup.data.model.PortCargoCatalogItem
import com.portodesantos.lineup.data.model.RegisteredVessel
import com.portodesantos.lineup.data.model.ShipSchedule
import java.util.UUID

/**
 * Modal (AlertDialog) para cadastro, edição e exclusão de atracação de navio.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShipMooringDialog(
    berths: List<Berth>,
    vesselCatalog: List<RegisteredVessel>,
    cargoCatalog: List<PortCargoCatalogItem>,
    initialBerthId: String?,
    editingSchedule: ShipSchedule?,
    onValidate: (berth: Berth, startDay: Int, endDay: Int, ignoreShipId: String?) -> String?,
    onDismiss: () -> Unit,
    onSave: (targetBerthId: String, schedule: ShipSchedule, originalBerthId: String?) -> Unit,
    onDelete: ((berthId: String, shipId: String) -> Unit)? = null
) {
    val isEdit = editingSchedule != null

    var selectedBerth by remember {
        mutableStateOf(
            berths.firstOrNull { it.id == initialBerthId } ?: berths.first()
        )
    }
    var berthDropdownExpanded by remember { mutableStateOf(false) }

    var shipName by remember { mutableStateOf(editingSchedule?.shipName ?: vesselCatalog.first().shipName) }
    var imoCode by remember { mutableStateOf(editingSchedule?.imoCode ?: vesselCatalog.first().imoCode) }
    var vesselDropdownExpanded by remember { mutableStateOf(false) }

    var cargoProduct by remember { mutableStateOf(editingSchedule?.cargoProduct ?: vesselCatalog.first().defaultProduct) }
    var cargoDropdownExpanded by remember { mutableStateOf(false) }

    var operationType by remember { mutableStateOf(editingSchedule?.operationType ?: "Embarque") }
    var tonnageText by remember {
        mutableStateOf(
            (editingSchedule?.tonnage ?: vesselCatalog.first().defaultTonnage).toInt().toString()
        )
    }

    var startDay by remember { mutableIntStateOf(editingSchedule?.startDay ?: 1) }
    var endDay by remember { mutableIntStateOf(editingSchedule?.endDay ?: 5) }
    var selectedStatus by remember { mutableStateOf(editingSchedule?.status ?: MooringStatus.PROGRAMADO) }

    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isEdit) "Editar Atracação" else "Nova Atracação de Navio",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Seletor de Berço
                Box {
                    OutlinedTextField(
                        value = selectedBerth.name,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Berço de Atracação") },
                        trailingIcon = {
                            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { berthDropdownExpanded = true }
                    )
                    DropdownMenu(
                        expanded = berthDropdownExpanded,
                        onDismissRequest = { berthDropdownExpanded = false }
                    ) {
                        berths.forEach { berth ->
                            DropdownMenuItem(
                                text = {
                                    Text("${berth.name} (${berth.maxDraft}m)")
                                },
                                onClick = {
                                    selectedBerth = berth
                                    berthDropdownExpanded = false
                                    validationError = null
                                }
                            )
                        }
                    }
                }

                // Seletor rápido do catálogo de navios
                Box {
                    OutlinedTextField(
                        value = shipName,
                        onValueChange = { shipName = it },
                        label = { Text("Nome do Navio (ou selecione do catálogo)") },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Filled.ArrowDropDown,
                                contentDescription = "Selecionar navio cadastrado",
                                modifier = Modifier.clickable { vesselDropdownExpanded = true }
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    DropdownMenu(
                        expanded = vesselDropdownExpanded,
                        onDismissRequest = { vesselDropdownExpanded = false }
                    ) {
                        vesselCatalog.forEach { vessel ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(vessel.shipName, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            "${vessel.imoCode} • ${vessel.vesselClass} • Calado ${vessel.maxDraft}m",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                },
                                onClick = {
                                    shipName = vessel.shipName
                                    imoCode = vessel.imoCode
                                    cargoProduct = vessel.defaultProduct
                                    tonnageText = vessel.defaultTonnage.toInt().toString()
                                    vesselDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = imoCode,
                    onValueChange = { imoCode = it },
                    label = { Text("Código IMO") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Seletor de Carga (Catálogo de 15 produtos)
                Box {
                    OutlinedTextField(
                        value = cargoProduct,
                        onValueChange = { cargoProduct = it },
                        label = { Text("Carga / Produto") },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Filled.ArrowDropDown,
                                contentDescription = "Selecionar carga",
                                modifier = Modifier.clickable { cargoDropdownExpanded = true }
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    DropdownMenu(
                        expanded = cargoDropdownExpanded,
                        onDismissRequest = { cargoDropdownExpanded = false }
                    ) {
                        cargoCatalog.forEach { item ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(item.productName, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            "${item.operationType} • Prancha ${item.dailyRateTon.toInt()} t/dia",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                },
                                onClick = {
                                    cargoProduct = item.productName
                                    operationType = item.operationType
                                    cargoDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = operationType,
                        onValueChange = { operationType = it },
                        label = { Text("Operação") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = tonnageText,
                        onValueChange = { tonnageText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Tonelagem (t)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Seletor de Dias (Início e Fim)
                Text(
                    text = "Janela na Timeline (Dias 01 a 30)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DayStepper(
                        label = "Dia Início",
                        value = startDay,
                        min = 1,
                        max = 30,
                        onValueChange = { newStart ->
                            startDay = newStart
                            if (endDay <= startDay) {
                                endDay = (startDay + 1).coerceAtMost(31)
                            }
                            validationError = null
                        },
                        modifier = Modifier.weight(1f)
                    )
                    DayStepper(
                        label = "Dia Saída",
                        value = endDay,
                        min = (startDay + 1).coerceAtMost(31),
                        max = 31,
                        onValueChange = { newEnd ->
                            endDay = newEnd
                            validationError = null
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Status (RN004 & RN005)
                Text(
                    text = "Status da Atracação",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MooringStatus.entries.forEach { status ->
                        FilterChip(
                            selected = selectedStatus == status,
                            onClick = { selectedStatus = status },
                            label = { Text(status.displayName) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(status.hullStripeColor)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = status.hullStripeColor.copy(alpha = 0.16f)
                            )
                        )
                    }
                }

                if (validationError != null) {
                    Text(
                        text = validationError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.error.copy(alpha = 0.08f),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmedName = shipName.trim()
                    if (trimmedName.isEmpty()) {
                        validationError = "Informe o nome do navio."
                        return@Button
                    }
                    val tonnage = tonnageText.toDoubleOrNull() ?: 0.0
                    if (tonnage <= 0.0) {
                        validationError = "Informe uma tonelagem válida."
                        return@Button
                    }

                    val ignoreId = if (isEdit) editingSchedule?.id else null
                    val error = onValidate(selectedBerth, startDay, endDay, ignoreId)
                    if (error != null) {
                        validationError = error
                        return@Button
                    }

                    val schedule = ShipSchedule(
                        id = editingSchedule?.id ?: "SCH-${UUID.randomUUID().toString().take(8)}",
                        shipName = trimmedName,
                        imoCode = imoCode.trim().ifEmpty { "IMO N/D" },
                        cargoProduct = cargoProduct.trim().ifEmpty { "Carga Geral" },
                        tonnage = tonnage,
                        startDay = startDay,
                        endDay = endDay,
                        status = selectedStatus,
                        operationType = operationType.trim().ifEmpty { "Embarque" }
                    )
                    onSave(selectedBerth.id, schedule, if (isEdit) initialBerthId else null)
                }
            ) {
                Text(if (isEdit) "Salvar Alterações" else "Confirmar Atracação")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (isEdit && onDelete != null && initialBerthId != null && editingSchedule != null) {
                    TextButton(
                        onClick = { onDelete(initialBerthId, editingSchedule.id) }
                    ) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = "Excluir",
                            tint = Color(0xFFD32F2F),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Excluir", color = Color(0xFFD32F2F))
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancelar")
                }
            }
        }
    )
}

@Composable
private fun DayStepper(
    label: String,
    value: Int,
    min: Int,
    max: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(text = label, style = MaterialTheme.typography.labelSmall)
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = { if (value > min) onValueChange(value - 1) },
                enabled = value > min,
                modifier = Modifier.size(36.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
            ) {
                Text("-", fontWeight = FontWeight.Bold)
            }
            Text(
                text = "Dia ${value.toString().padStart(2, '0')}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            OutlinedButton(
                onClick = { if (value < max) onValueChange(value + 1) },
                enabled = value < max,
                modifier = Modifier.size(36.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
            ) {
                Text("+", fontWeight = FontWeight.Bold)
            }
        }
    }
}
