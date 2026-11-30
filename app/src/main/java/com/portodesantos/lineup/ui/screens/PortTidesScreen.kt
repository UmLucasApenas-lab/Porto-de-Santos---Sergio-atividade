package com.portodesantos.lineup.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.portodesantos.lineup.data.model.TideHalfHourReading
import com.portodesantos.lineup.data.model.TideTable
import com.portodesantos.lineup.ui.theme.CriticalTideRed
import com.portodesantos.lineup.ui.theme.TideWaveBlue

/**
 * Tábuas de Marés Astronômicas de 30 em 30 Minutos (RF008) com curva diária em Canvas
 * e grade das 48 leituras (00:00 a 23:30).
 */
@Composable
fun PortTidesScreen(
    tideTables: List<TideTable>,
    activeTide: TideTable,
    onSelectTideTable: (String) -> Unit
) {
    var selectedDay by remember(activeTide.id) { mutableIntStateOf(1) }
    val dayStatus = activeTide.dailyHeights.firstOrNull { it.day == selectedDay }
        ?: activeTide.dailyHeights.first()
    val criticalCount = activeTide.dailyHeights.count { it.isCriticalLowTide }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "Tábua de Marés Astronômica",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tideTables, key = { it.id }) { tide ->
                    FilterChip(
                        selected = tide.id == activeTide.id,
                        onClick = { onSelectTideTable(tide.id) },
                        label = { Text(tide.monthKey) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${activeTide.monthKey} • $criticalCount dias com maré baixa crítica (RN002)",
                style = MaterialTheme.typography.labelSmall,
                color = CriticalTideRed,
                fontWeight = FontWeight.SemiBold
            )
        }

        // Seletor horizontal dos 30 dias do mês
        item {
            Text(
                text = "Selecione o Dia para Inspeção (30 em 30 min)",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(activeTide.dailyHeights, key = { it.day }) { status ->
                    val isSelected = status.day == selectedDay
                    val bgColor = when {
                        isSelected -> MaterialTheme.colorScheme.primary
                        status.isCriticalLowTide -> CriticalTideRed.copy(alpha = 0.14f)
                        else -> MaterialTheme.colorScheme.surface
                    }
                    val textColor = when {
                        isSelected -> MaterialTheme.colorScheme.onPrimary
                        status.isCriticalLowTide -> CriticalTideRed
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = bgColor,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .border(
                                width = 1.dp,
                                color = if (status.isCriticalLowTide) CriticalTideRed else MaterialTheme.colorScheme.outline,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { selectedDay = status.day }
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = status.day.toString().padStart(2, '0'),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = textColor
                            )
                            Text(
                                text = "${status.lowTideMeters}m",
                                style = MaterialTheme.typography.labelSmall,
                                color = textColor
                            )
                        }
                    }
                }
            }
        }

        // Card de Resumo do Dia + Gráfico Astrônomico de 30 em 30 min em Canvas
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
                        Column {
                            Text(
                                text = "Dia ${dayStatus.day.toString().padStart(2, '0')} — ${activeTide.monthKey}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Preamar: ${dayStatus.highTideMeters}m • Baixa-mar: ${dayStatus.lowTideMeters}m",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TideWaveBlue
                            )
                        }
                        Surface(
                            color = if (dayStatus.isCriticalLowTide) CriticalTideRed else Color(0xFF2E7D32),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = if (dayStatus.isCriticalLowTide) "BLOQUEADO (RN002)" else "OPERACIONAL",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HalfHourTideCanvas(readings = dayStatus.halfHourReadings)
                }
            }
        }

        // Grade das 48 leituras de 30 em 30 minutos (em pares de 2 colunas)
        item {
            Text(
                text = "Série Temporal de 30 em 30 Minutos (48 leituras)",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        val rows = dayStatus.halfHourReadings.chunked(2)
        items(rows) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pair.forEach { reading ->
                    HalfHourReadingCard(
                        reading = reading,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun HalfHourTideCanvas(readings: List<TideHalfHourReading>) {
    val textMeasurer = rememberTextMeasurer()

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp))
    ) {
        if (readings.isEmpty()) return@Canvas

        val padLeft = 12.dp.toPx()
        val padRight = 12.dp.toPx()
        val padTop = 14.dp.toPx()
        val padBottom = 22.dp.toPx()
        val chartW = (size.width - padLeft - padRight).coerceAtLeast(10f)
        val chartH = (size.height - padTop - padBottom).coerceAtLeast(10f)

        val maxHeight = 2.0
        val minHeight = 0.0
        val criticalThreshold = 0.35

        // Linha limite crítica (0.35m)
        val critNorm = ((criticalThreshold - minHeight) / (maxHeight - minHeight)).toFloat()
        val critY = padTop + chartH * (1f - critNorm)
        drawLine(
            color = CriticalTideRed.copy(alpha = 0.65f),
            start = Offset(padLeft, critY),
            end = Offset(padLeft + chartW, critY),
            strokeWidth = 1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
        )

        val points = readings.mapIndexed { idx, reading ->
            val x = padLeft + (idx.toFloat() / (readings.size - 1).coerceAtLeast(1)) * chartW
            val norm = ((reading.heightMeters - minHeight) / (maxHeight - minHeight))
                .toFloat()
                .coerceIn(0f, 1f)
            val y = padTop + chartH * (1f - norm)
            Offset(x, y)
        }

        val curvePath = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 0 until points.lastIndex) {
                val p0 = points[i]
                val p1 = points[i + 1]
                val midX = (p0.x + p1.x) / 2f
                cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
            }
        }

        drawPath(
            path = curvePath,
            color = TideWaveBlue,
            style = Stroke(width = 2.5.dp.toPx())
        )

        // Pontos críticos em vermelho
        readings.forEachIndexed { idx, reading ->
            if (reading.isCriticalLow) {
                drawCircle(
                    color = CriticalTideRed,
                    radius = 3.dp.toPx(),
                    center = points[idx]
                )
            }
        }

        // Rótulos de horário no eixo X (00:00, 06:00, 12:00, 18:00, 23:30)
        val markerSlots = listOf(0, 12, 24, 36, 47)
        markerSlots.forEach { slot ->
            val reading = readings.getOrNull(slot) ?: return@forEach
            val x = points[slot].x
            drawText(
                textMeasurer = textMeasurer,
                text = reading.timeLabel,
                topLeft = Offset((x - 14.dp.toPx()).coerceIn(0f, size.width - 34.dp.toPx()), size.height - 18.dp.toPx()),
                style = TextStyle(fontSize = 9.sp, color = Color(0xFF475569), fontWeight = FontWeight.Medium)
            )
        }
    }
}

@Composable
private fun HalfHourReadingCard(
    reading: TideHalfHourReading,
    modifier: Modifier = Modifier
) {
    val bgColor = if (reading.isCriticalLow) {
        CriticalTideRed.copy(alpha = 0.08f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = reading.timeLabel,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            Box(contentAlignment = Alignment.CenterEnd) {
                Text(
                    text = "${reading.heightMeters}m",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (reading.isCriticalLow) CriticalTideRed else TideWaveBlue
                )
            }
        }
    }
}
