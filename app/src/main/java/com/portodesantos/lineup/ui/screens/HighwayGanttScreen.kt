package com.portodesantos.lineup.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.portodesantos.lineup.data.model.HighwayLine
import com.portodesantos.lineup.data.model.HighwayTimeUtils
import com.portodesantos.lineup.data.model.TruckSchedule
import com.portodesantos.lineup.ui.components.SearchWithAddBar

/**
 * RF017: Gantt Rodoviário de 180 Docas (5 docas/página = 36 páginas) com 96 slots de 15 min/dia (RN016).
 */
@Composable
fun HighwayGanttScreen(
    pagedLines: List<HighwayLine>,
    totalDocksCount: Int,
    totalAppointmentsCount: Int,
    dayAppointmentsCount: Int,
    selectedDay: Int,
    currentPage: Int,
    totalPages: Int,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSelectDay: (Int) -> Unit,
    onPreviousPage: () -> Unit,
    onNextPage: () -> Unit,
    onAddClick: (lineId: String?, startSlot: Int?) -> Unit,
    onTruckTap: (lineId: String, schedule: TruckSchedule) -> Unit
) {
    val slotWidthDp = 22.dp
    val canvasWidthDp = slotWidthDp * HighwayTimeUtils.SLOTS_PER_DAY
    val sharedScrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // KPIs do Módulo Rodoviário (RF017)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HighwayKpiCard(
                label = "Docas Físicas",
                value = "$totalDocksCount Docas",
                accent = Color(0xFF1565C0),
                modifier = Modifier.weight(1f)
            )
            HighwayKpiCard(
                label = "Agendamentos",
                value = "$dayAppointmentsCount / $totalAppointmentsCount",
                accent = Color(0xFF2E7D32),
                modifier = Modifier.weight(1f)
            )
            HighwayKpiCard(
                label = "Janela Ativa",
                value = "Dia $selectedDay/30",
                accent = Color(0xFFEF6C00),
                modifier = Modifier.weight(1f)
            )
        }

        // Busca + botão de novo agendamento
        SearchWithAddBar(
            query = searchQuery,
            onQueryChange = onSearchQueryChange,
            placeholder = "Buscar doca, setor, placa ou frota...",
            addButtonLabel = "Agendar",
            onAddClick = { onAddClick(pagedLines.firstOrNull()?.id, 32) },
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )

        // Seletor horizontal de dias D1..D30 (FilterChip)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items((1..HighwayTimeUtils.DAYS_IN_MONTH).toList()) { day ->
                FilterChip(
                    selected = selectedDay == day,
                    onClick = { onSelectDay(day) },
                    label = {
                        Text(
                            text = "D$day",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selectedDay == day) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        // Barra de paginação (5 docas/página -> 1/36 a 36/36)
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Grade 24h • 96 slots (15 min) • Toque na barra para editar",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onPreviousPage, enabled = currentPage > 1) {
                        Icon(Icons.Filled.ChevronLeft, contentDescription = "Página anterior")
                    }
                    Text(
                        text = "$currentPage / $totalPages",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onNextPage, enabled = currentPage < totalPages) {
                        Icon(Icons.Filled.ChevronRight, contentDescription = "Próxima página")
                    }
                }
            }
        }

        // Lista paginada de docas com Canvas 24h (96 slots de 15 min)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(pagedLines, key = { it.id }) { line ->
                val daySchedules = line.trucks.filter { it.day == selectedDay }
                HighwayDockGanttCard(
                    line = line,
                    daySchedules = daySchedules,
                    canvasWidthDp = canvasWidthDp,
                    slotWidthDp = slotWidthDp,
                    scrollState = sharedScrollState,
                    onAddAtSlot = { slot -> onAddClick(line.id, slot) },
                    onTruckTap = { schedule -> onTruckTap(line.id, schedule) }
                )
            }
        }
    }
}

@Composable
private fun HighwayKpiCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = accent
            )
        }
    }
}

@Composable
private fun HighwayDockGanttCard(
    line: HighwayLine,
    daySchedules: List<TruckSchedule>,
    canvasWidthDp: androidx.compose.ui.unit.Dp,
    slotWidthDp: androidx.compose.ui.unit.Dp,
    scrollState: androidx.compose.foundation.ScrollState,
    onAddAtSlot: (Int) -> Unit,
    onTruckTap: (TruckSchedule) -> Unit
) {
    val density = LocalDensity.current
    val slotWidthPx = with(density) { slotWidthDp.toPx() }
    val sectorColor = Color(line.sectorColorHex)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = sectorColor.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = line.code,
                            color = sectorColor,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "${line.sectorCode} • ${line.cargoProfile}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                        Text(
                            text = "${daySchedules.size} agendamento(s) no dia",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = { onAddAtSlot(32) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Agendar nesta doca",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Canvas 24h com 96 slots de 15 minutos + detectTapGestures
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState)
            ) {
                Canvas(
                    modifier = Modifier
                        .width(canvasWidthDp)
                        .height(66.dp)
                        .pointerInput(daySchedules) {
                            detectTapGestures { offset ->
                                val tappedSlot = (offset.x / slotWidthPx)
                                    .toInt()
                                    .coerceIn(0, HighwayTimeUtils.SLOTS_PER_DAY - 1)
                                val hit = daySchedules.firstOrNull {
                                    tappedSlot in it.startSlot until it.endSlot
                                }
                                if (hit != null) {
                                    onTruckTap(hit)
                                } else {
                                    onAddAtSlot(tappedSlot)
                                }
                            }
                        }
                ) {
                    val headerHeight = 18.dp.toPx()
                    val trackTop = headerHeight + 4.dp.toPx()
                    val trackHeight = size.height - trackTop - 4.dp.toPx()

                    // Fundo da grade
                    drawRect(
                        color = Color(0xFFF4F6F9),
                        topLeft = Offset(0f, trackTop),
                        size = Size(size.width, trackHeight)
                    )

                    val labelPaint = android.graphics.Paint().apply {
                        color = android.graphics.Color.DKGRAY
                        textSize = 9.dp.toPx()
                        isAntiAlias = true
                    }

                    // Linhas verticais dos 96 slots (15 min) com marcação horária (:00 e :30)
                    for (slot in 0..HighwayTimeUtils.SLOTS_PER_DAY) {
                        val x = slot * slotWidthPx
                        val isHour = slot % 4 == 0
                        val isHalfHour = slot % 2 == 0
                        drawLine(
                            color = when {
                                isHour -> Color(0xFFB0BEC5)
                                isHalfHour -> Color(0xFFCFD8DC)
                                else -> Color(0xFFE0E5EC)
                            },
                            start = Offset(x, if (isHour) 0f else trackTop),
                            end = Offset(x, size.height),
                            strokeWidth = if (isHour) 1.5f else 1f
                        )
                        if (isHour && slot < HighwayTimeUtils.SLOTS_PER_DAY) {
                            drawContext.canvas.nativeCanvas.drawText(
                                HighwayTimeUtils.slotToTimeLabel(slot),
                                x + 3f,
                                12.dp.toPx(),
                                labelPaint
                            )
                        }
                    }

                    // Blocos de agendamentos de caminhões
                    val barTextPaint = android.graphics.Paint().apply {
                        color = android.graphics.Color.WHITE
                        textSize = 10.dp.toPx()
                        isFakeBoldText = true
                        isAntiAlias = true
                    }
                    val subTextPaint = android.graphics.Paint().apply {
                        color = android.graphics.Color.WHITE
                        textSize = 8.5.dp.toPx()
                        isAntiAlias = true
                    }

                    daySchedules.forEach { truck ->
                        val left = truck.startSlot * slotWidthPx + 2f
                        val width = ((truck.endSlot - truck.startSlot) * slotWidthPx - 4f).coerceAtLeast(16f)
                        drawRoundRect(
                            color = Color(truck.colorHex),
                            topLeft = Offset(left, trackTop + 3f),
                            size = Size(width, trackHeight - 6f),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                        if (width > 42f) {
                            drawContext.canvas.nativeCanvas.drawText(
                                truck.plate,
                                left + 6f,
                                trackTop + 17.dp.toPx(),
                                barTextPaint
                            )
                            drawContext.canvas.nativeCanvas.drawText(
                                truck.timeWindowLabel,
                                left + 6f,
                                trackTop + 30.dp.toPx(),
                                subTextPaint
                            )
                        }
                    }
                }
            }
        }
    }
}
