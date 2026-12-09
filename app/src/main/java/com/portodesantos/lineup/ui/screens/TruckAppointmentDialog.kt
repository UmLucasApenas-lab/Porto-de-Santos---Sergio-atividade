package com.portodesantos.lineup.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.portodesantos.lineup.data.model.HighwayCargoItem
import com.portodesantos.lineup.data.model.HighwayLine
import com.portodesantos.lineup.data.model.HighwayTimeUtils
import com.portodesantos.lineup.data.model.RegisteredTruck
import com.portodesantos.lineup.data.model.TruckAppointmentStatus
import com.portodesantos.lineup.data.model.TruckSchedule
import java.util.UUID
import kotlin.math.roundToInt

/**
 * Modal de criação/edição de agendamento rodoviário (RF017 / RF022 / RN016 / RN017 / RN021).
 * Alinha início/fim em slots de 15 minutos e valida sobreposição em tempo real.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TruckAppointmentDialog(
    lines: List<HighwayLine>,
    registeredTrucks: List<RegisteredTruck>,
    cargos: List<HighwayCargoItem>,
    initialLineId: String?,
    initialDay: Int,
    initialStartSlot: Int?,
    editingSchedule: TruckSchedule?,
    onValidate: (lineId: String, day: Int, startSlot: Int, endSlot: Int, ignoreTruckId: String?) -> String?,
    onDismiss: () -> Unit,
    onSave: (targetLineId: String, schedule: TruckSchedule, originalLineId: String?) -> Unit,
    onDelete: (lineId: String, truckId: String) -> Unit
) {
    val isEditing = editingSchedule != null
    val defaultLine = lines.firstOrNull { it.id == initialLineId } ?: lines.first()
    val dischargeCargos = remember(cargos) { cargos.filter { !it.isReturn } }
    val returnCargos = remember(cargos) { cargos.filter { it.isReturn } }

    var selectedLineId by remember { mutableStateOf(defaultLine.id) }
    var selectedDay by remember { mutableIntStateOf(editingSchedule?.day ?: initialDay.coerceIn(1, 30)) }

    val initialTruck = remember(editingSchedule, registeredTrucks) {
        registeredTrucks.firstOrNull { it.plate == editingSchedule?.plate } ?: registeredTrucks.firstOrNull()
    }
    var plate by remember { mutableStateOf(editingSchedule?.plate ?: initialTruck?.plate ?: "BRA2E19") }
    var fleetCode by remember { mutableStateOf(editingSchedule?.fleetCode ?: initialTruck?.fleetCode ?: "FRT-101") }
    var carrier by remember { mutableStateOf(editingSchedule?.carrier ?: initialTruck?.carrier ?: "JSL Logística") }
    var configuration by remember { mutableStateOf(editingSchedule?.configuration ?: initialTruck?.configuration ?: "Rodotrem (74.0 t)") }
    var dischargeCargo by remember {
        mutableStateOf(
            editingSchedule?.dischargeCargo
                ?: initialTruck?.defaultDischargeCargo
                ?: dischargeCargos.firstOrNull()?.name
                ?: "Soja em Grãos (Exportação)"
        )
    }
    var returnCargo by remember {
        mutableStateOf(
            editingSchedule?.returnCargo
                ?: initialTruck?.defaultReturnCargo
                ?: returnCargos.firstOrNull()?.name
                ?: "Retorno Vazio / Sem Carga"
        )
    }
    var tonnageText by remember {
        mutableStateOf(
            editingSchedule?.tonnage?.let { "%.1f".format(it) }
                ?: initialTruck?.let { "%.1f".format(it.pbtcTons * 0.72) }
                ?: "48.0"
        )
    }
    var status by remember { mutableStateOf(editingSchedule?.status ?: TruckAppointmentStatus.AGENDADO) }

    val defaultDwell = cargos.firstOrNull { it.name == dischargeCargo }?.dwellTimeSlots ?: 8
    var startSlot by remember {
        mutableIntStateOf((editingSchedule?.startSlot ?: initialStartSlot ?: 32).coerceIn(0, 92))
    }
    var durationSlots by remember {
        mutableIntStateOf(
            (editingSchedule?.slotCount ?: defaultDwell).coerceIn(1, 96 - startSlot)
        )
    }
    val endSlot = (startSlot + durationSlots).coerceAtMost(96)

    var dockExpanded by remember { mutableStateOf(false) }
    var truckExpanded by remember { mutableStateOf(false) }
    var dischargeExpanded by remember { mutableStateOf(false) }
    var returnExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }

    val selectedLine = lines.firstOrNull { it.id == selectedLineId } ?: defaultLine
    val validationError = onValidate(
        selectedLineId,
        selectedDay,
        startSlot,
        endSlot,
        if (isEditing) editingSchedule?.id else null
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isEditing) "Editar Agendamento Rodoviário" else "Novo Agendamento de Doca",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Seletor de Doca (mostra as 30 docas do setor atual ou busca rápida)
                ExposedDropdownMenuBox(
                    expanded = dockExpanded,
                    onExpandedChange = { dockExpanded = !dockExpanded }
                ) {
                    OutlinedTextField(
                        value = "${selectedLine.code} • ${selectedLine.sectorCode}",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Doca / Linha (180)") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dockExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = dockExpanded,
                        onDismissRequest = { dockExpanded = false }
                    ) {
                        lines.take(30).forEach { line ->
                            DropdownMenuItem(
                                text = { Text("${line.code} — ${line.sectorCode}") },
                                onClick = {
                                    selectedLineId = line.id
                                    dockExpanded = false
                                }
                            )
                        }
                    }
                }

                // Seletor de Caminhão cadastrado (RN019)
                ExposedDropdownMenuBox(
                    expanded = truckExpanded,
                    onExpandedChange = { truckExpanded = !truckExpanded }
                ) {
                    OutlinedTextField(
                        value = "$plate • $fleetCode ($carrier)",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Caminhão / Frota") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = truckExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = truckExpanded,
                        onDismissRequest = { truckExpanded = false }
                    ) {
                        registeredTrucks.forEach { reg ->
                            DropdownMenuItem(
                                text = { Text("${reg.plate} • ${reg.fleetCode} (${reg.configuration})") },
                                onClick = {
                                    plate = reg.plate
                                    fleetCode = reg.fleetCode
                                    carrier = reg.carrier
                                    configuration = reg.configuration
                                    dischargeCargo = reg.defaultDischargeCargo
                                    returnCargo = reg.defaultReturnCargo
                                    tonnageText = "%.1f".format(reg.pbtcTons * 0.72)
                                    val dwell = cargos.firstOrNull { it.name == reg.defaultDischargeCargo }?.dwellTimeSlots
                                    if (dwell != null) {
                                        durationSlots = dwell.coerceIn(1, 96 - startSlot)
                                    }
                                    truckExpanded = false
                                }
                            )
                        }
                    }
                }

                // Dia do mês (1..30)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Dia do Mês: Dia $selectedDay / 30",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { if (selectedDay > 1) selectedDay-- },
                            enabled = selectedDay > 1
                        ) { Text("-1d") }
                        OutlinedButton(
                            onClick = { if (selectedDay < 30) selectedDay++ },
                            enabled = selectedDay < 30
                        ) { Text("+1d") }
                    }
                }

                // Janela de 15 em 15 minutos (RN016)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Início: ${HighwayTimeUtils.slotToTimeLabel(startSlot)}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Término: ${HighwayTimeUtils.slotToTimeLabel(endSlot)}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = startSlot.toFloat(),
                            onValueChange = {
                                val newStart = it.roundToInt().coerceIn(0, 95)
                                startSlot = newStart
                                if (startSlot + durationSlots > 96) {
                                    durationSlots = (96 - startSlot).coerceAtLeast(1)
                                }
                            },
                            valueRange = 0f..95f
                        )
                        Text(
                            text = "Permanência: ${HighwayTimeUtils.slotsToDurationLabel(durationSlots)} ($durationSlots slots de 15 min)",
                            style = MaterialTheme.typography.labelSmall
                        )
                        Slider(
                            value = durationSlots.toFloat(),
                            onValueChange = {
                                durationSlots = it.roundToInt().coerceIn(1, (96 - startSlot).coerceAtLeast(1).coerceAtMost(24))
                            },
                            valueRange = 1f..24f
                        )
                    }
                }

                // Carga de Descarga (↓)
                ExposedDropdownMenuBox(
                    expanded = dischargeExpanded,
                    onExpandedChange = { dischargeExpanded = !dischargeExpanded }
                ) {
                    OutlinedTextField(
                        value = dischargeCargo,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("↓ Carga de Descarga") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dischargeExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = dischargeExpanded,
                        onDismissRequest = { dischargeExpanded = false }
                    ) {
                        dischargeCargos.forEach { item ->
                            DropdownMenuItem(
                                text = { Text("↓ ${item.name} (${item.dwellTimeLabel})") },
                                onClick = {
                                    dischargeCargo = item.name
                                    durationSlots = item.dwellTimeSlots.coerceIn(1, (96 - startSlot).coerceAtLeast(1))
                                    dischargeExpanded = false
                                }
                            )
                        }
                    }
                }

                // Carga de Retorno (↑)
                ExposedDropdownMenuBox(
                    expanded = returnExpanded,
                    onExpandedChange = { returnExpanded = !returnExpanded }
                ) {
                    OutlinedTextField(
                        value = returnCargo,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("↑ Carga de Retorno") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = returnExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = returnExpanded,
                        onDismissRequest = { returnExpanded = false }
                    ) {
                        returnCargos.forEach { item ->
                            DropdownMenuItem(
                                text = { Text("↑ ${item.name}") },
                                onClick = {
                                    returnCargo = item.name
                                    returnExpanded = false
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
                        value = tonnageText,
                        onValueChange = { tonnageText = it },
                        label = { Text("Carga (t)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    ExposedDropdownMenuBox(
                        expanded = statusExpanded,
                        onExpandedChange = { statusExpanded = !statusExpanded },
                        modifier = Modifier.weight(1.3f)
                    ) {
                        OutlinedTextField(
                            value = status.label,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Status") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = statusExpanded,
                            onDismissRequest = { statusExpanded = false }
                        ) {
                            TruckAppointmentStatus.entries.forEach { st ->
                                DropdownMenuItem(
                                    text = { Text(st.label) },
                                    onClick = {
                                        status = st
                                        statusExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                if (validationError != null) {
                    Surface(
                        color = Color(0xFFC62828).copy(alpha = 0.12f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = validationError,
                            color = Color(0xFFC62828),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (isEditing && initialLineId != null && editingSchedule != null) {
                    TextButton(
                        onClick = { onDelete(initialLineId, editingSchedule.id) },
                        colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFC62828))
                    ) {
                        Text("Excluir")
                    }
                }
                Button(
                    enabled = validationError == null,
                    onClick = {
                        val cargoColor = cargos.firstOrNull { it.name == dischargeCargo }?.colorHex
                            ?: selectedLine.sectorColorHex
                        val schedule = TruckSchedule(
                            id = editingSchedule?.id ?: "ag-${UUID.randomUUID().toString().take(8)}",
                            plate = plate.trim().uppercase(),
                            fleetCode = fleetCode.trim(),
                            carrier = carrier.trim(),
                            configuration = configuration.trim(),
                            day = selectedDay,
                            startSlot = startSlot,
                            endSlot = endSlot,
                            dischargeCargo = dischargeCargo,
                            returnCargo = returnCargo,
                            tonnage = tonnageText.replace(",", ".").toDoubleOrNull() ?: 45.0,
                            status = status,
                            colorHex = cargoColor
                        )
                        onSave(selectedLineId, schedule, if (isEditing) initialLineId else null)
                    }
                ) {
                    Text(if (isEditing) "Salvar" else "Agendar")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
