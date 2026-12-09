package com.portodesantos.lineup.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import kotlin.math.roundToInt
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.portodesantos.lineup.data.model.RailPeraSlot
import com.portodesantos.lineup.data.model.RailTrainStatus
import java.util.UUID
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Topologia da Pera Ferroviária FIPS e Grade Horária (RF010).
 */
@Composable
fun RailPeraScreen(
    peraSlots: List<RailPeraSlot>,
    selectedHour: Int = 10,
    onSelectHour: (Int) -> Unit = {},
    onStepHour: (Int) -> Unit = {},
    onAdvanceStatus: (slotId: String) -> Unit,
    onAddPeraSlot: (RailPeraSlot) -> Unit
) {
    var selectedStatus by remember { mutableStateOf<RailTrainStatus?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val filtered = remember(peraSlots, selectedStatus) {
        if (selectedStatus == null) peraSlots
        else peraSlots.filter { it.status == selectedStatus }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Topologia da Pera Ferroviária (FIPS)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Circuito de retorno e descarga contínua",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = { showAddDialog = true },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Grade")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    PeraTopologyCanvas(slots = peraSlots, selectedHour = selectedHour)
                    Spacer(modifier = Modifier.height(8.dp))

                    // Controles de simulação horária (RN011: -1h, +1h, Slider 00h..23h)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Simulação Horária: %02d:00".format(selectedHour),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { onStepHour(-1) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                            ) { Text("-1h", style = MaterialTheme.typography.labelSmall) }
                            OutlinedButton(
                                onClick = { onStepHour(1) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                            ) { Text("+1h", style = MaterialTheme.typography.labelSmall) }
                        }
                    }
                    Slider(
                        value = selectedHour.toFloat(),
                        onValueChange = { onSelectHour(it.roundToInt()) },
                        valueRange = 0f..23f,
                        steps = 22
                    )
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedStatus == null,
                        onClick = { selectedStatus = null },
                        label = { Text("Todas (${peraSlots.size})") }
                    )
                }
                items(RailTrainStatus.entries) { status ->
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
        }

        item {
            Text(
                text = "Grade Horária da Pera FIPS (toque para avançar estágio)",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        items(filtered, key = { it.id }) { slot ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onAdvanceStatus(slot.id) },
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
                            text = "${slot.timeWindow} • ${slot.compositionCode}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            color = slot.status.color.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = slot.status.displayName,
                                color = slot.status.color,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Locomotiva ${slot.locomotivePrefix} (${slot.operatorName}) • ${slot.wagonCount} vagões",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Carga: ${slot.cargoProduct}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        OutlinedButton(
                            onClick = { onAdvanceStatus(slot.id) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Icon(Icons.Filled.Autorenew, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Avançar", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddPeraSlotDialog(
            onDismiss = { showAddDialog = false },
            onSave = { slot ->
                onAddPeraSlot(slot)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun PeraTopologyCanvas(
    slots: List<RailPeraSlot>,
    selectedHour: Int
) {
    val textMeasurer = rememberTextMeasurer()

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .background(Color(0xFFF1F5F9), RoundedCornerShape(10.dp))
    ) {
        val w = size.width
        val h = size.height
        val centerY = h * 0.52f
        val loopCenterX = w * 0.64f
        val radiusX = w * 0.27f
        val radiusY = h * 0.34f

        // Eixos da Serra (MRS Cremalheira / Rumo Mairinque)
        drawLine(
            color = Color(0xFF1565C0),
            start = Offset(12.dp.toPx(), centerY - 20.dp.toPx()),
            end = Offset(loopCenterX - radiusX + 6.dp.toPx(), centerY - 6.dp.toPx()),
            strokeWidth = 4.dp.toPx()
        )
        drawLine(
            color = Color(0xFFEF6C00),
            start = Offset(12.dp.toPx(), centerY + 20.dp.toPx()),
            end = Offset(loopCenterX - radiusX + 6.dp.toPx(), centerY + 6.dp.toPx()),
            strokeWidth = 4.dp.toPx()
        )
        drawText(
            textMeasurer = textMeasurer,
            text = "MRS Cremalheira",
            topLeft = Offset(10.dp.toPx(), centerY - 36.dp.toPx()),
            style = TextStyle(fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1565C0))
        )
        drawText(
            textMeasurer = textMeasurer,
            text = "Rumo Mairinque",
            topLeft = Offset(10.dp.toPx(), centerY + 24.dp.toPx()),
            style = TextStyle(fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFFEF6C00))
        )

        // Anel da Pera Ferroviária
        val loopPath = Path().apply {
            val steps = 48
            for (i in 0..steps) {
                val angle = (i.toFloat() / steps) * 2f * PI.toFloat()
                val x = loopCenterX + radiusX * cos(angle)
                val y = centerY + radiusY * sin(angle)
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        drawPath(
            path = loopPath,
            color = Color(0xFF334155),
            style = Stroke(width = 5.dp.toPx())
        )

        // Setas direcionais anti-horárias (RN009)
        listOf(0.15f, 0.45f, 0.75f).forEach { frac ->
            val a = -frac * 2f * PI.toFloat()
            val ax = loopCenterX + radiusX * cos(a)
            val ay = centerY + radiusY * sin(a)
            val tangentX = sin(a)
            val tangentY = -cos(a)
            val arrowLen = 7.dp.toPx()
            drawLine(
                color = Color(0xFF0284C7),
                start = Offset(ax, ay),
                end = Offset(ax - tangentX * arrowLen + tangentY * 4f, ay - tangentY * arrowLen - tangentX * 4f),
                strokeWidth = 2.dp.toPx()
            )
            drawLine(
                color = Color(0xFF0284C7),
                start = Offset(ax, ay),
                end = Offset(ax - tangentX * arrowLen - tangentY * 4f, ay - tangentY * arrowLen + tangentX * 4f),
                strokeWidth = 2.dp.toPx()
            )
        }

        drawText(
            textMeasurer = textMeasurer,
            text = "ANEL FIPS (↺)",
            topLeft = Offset(loopCenterX - 34.dp.toPx(), centerY - 12.dp.toPx()),
            style = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
        )
        drawText(
            textMeasurer = textMeasurer,
            text = "%02d:00".format(selectedHour),
            topLeft = Offset(loopCenterX - 16.dp.toPx(), centerY + 2.dp.toPx()),
            style = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
        )

        // Composições posicionadas sobre a Pera (deslocamento anti-horário conforme hora simulada)
        val hourPhase = (selectedHour / 24f)
        slots.forEach { slot ->
            val effectiveProgress = (slot.loopProgress + hourPhase) % 1f
            val angle = -effectiveProgress * 2f * PI.toFloat()
            val tx = loopCenterX + radiusX * cos(angle)
            val ty = centerY + radiusY * sin(angle)
            drawCircle(
                color = slot.status.color,
                radius = 7.dp.toPx(),
                center = Offset(tx, ty)
            )
            drawCircle(
                color = Color.White,
                radius = 3.dp.toPx(),
                center = Offset(tx, ty)
            )
            drawText(
                textMeasurer = textMeasurer,
                text = slot.locomotivePrefix,
                topLeft = Offset((tx - 24.dp.toPx()).coerceIn(4f, w - 70.dp.toPx()), (ty - 19.dp.toPx()).coerceAtLeast(2f)),
                style = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
            )
        }
    }
}

@Composable
private fun AddPeraSlotDialog(
    onDismiss: () -> Unit,
    onSave: (RailPeraSlot) -> Unit
) {
    var compCode by remember { mutableStateOf("COMP-SOJ-501") }
    var locoPrefix by remember { mutableStateOf("MRS-7104") }
    var cargo by remember { mutableStateOf("Soja em Grão") }
    var timeWindow by remember { mutableStateOf("21:00 - 23:30") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Programar na Grade FIPS") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = compCode,
                    onValueChange = { compCode = it },
                    label = { Text("Código da Composição") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = locoPrefix,
                    onValueChange = { locoPrefix = it },
                    label = { Text("Prefixo da Locomotiva") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = cargo,
                    onValueChange = { cargo = it },
                    label = { Text("Carga") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = timeWindow,
                    onValueChange = { timeWindow = it },
                    label = { Text("Janela Horária") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    RailPeraSlot(
                        id = "PERA-${UUID.randomUUID().toString().take(5)}",
                        compositionCode = compCode.trim().ifEmpty { "COMP-NOVA" },
                        locomotivePrefix = locoPrefix.trim().ifEmpty { "MRS-7104" },
                        operatorName = "FIPS",
                        cargoProduct = cargo.trim().ifEmpty { "Granéis" },
                        wagonCount = 72,
                        timeWindow = timeWindow.trim().ifEmpty { "21:00 - 23:30" },
                        loopProgress = 0.85f,
                        status = RailTrainStatus.PROGRAMADO
                    )
                )
            }) { Text("Adicionar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
