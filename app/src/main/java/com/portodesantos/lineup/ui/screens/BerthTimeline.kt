package com.portodesantos.lineup.ui.screens

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.portodesantos.lineup.data.model.*
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class DragEdge { START, END, MOVE }

@Composable
fun BerthTimeline(berth: Berth, tide: TideTable, onEdit: (ShipSchedule) -> Unit,
                  onMove: (String, Int, Int) -> String?, onMessage: (String) -> Unit,
                  cargoOperations: Map<String, String>) {
    val density = LocalDensity.current
    val dayPx = with(density) { 72.dp.toPx() }
    val shipTop = with(density) { 65.dp.toPx() }
    val shipBottom = with(density) { 146.dp.toPx() }
    val edgePx = with(density) { 18.dp.toPx() }
    val latestShips by rememberUpdatedState(berth.schedules.toList())
    val edit by rememberUpdatedState(onEdit)
    val move by rememberUpdatedState(onMove)
    val message by rememberUpdatedState(onMessage)
    val scrollState = rememberScrollState()
    val labelPaint = remember(density) { Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = with(density) { 11.dp.toPx() }; color = android.graphics.Color.rgb(51, 75, 92)
    } }
    val shipPaint = remember(density) { Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = with(density) { 12.dp.toPx() }; color = android.graphics.Color.WHITE
    } }

    fun hit(point: Offset): ShipSchedule? = if (point.y in shipTop..shipBottom) latestShips.lastOrNull {
        point.x >= (it.startDay - 1) * dayPx && point.x <= (it.endDay - 1) * dayPx
    } else null

    Box(Modifier.fillMaxWidth().horizontalScroll(scrollState)) {
        Canvas(Modifier.width((30 * 72).dp).height(184.dp)
            .semantics { contentDescription = "Timeline de ${berth.name}. 30 dias; use os botões Editar para alterar atracações sem arrastar." }
            .pointerInput(berth.id, dayPx) {
                detectTapGestures { point -> hit(point)?.let { edit(it) } }
            }
            .pointerInput(berth.id, dayPx) {
                var selected: ShipSchedule? = null
                var edge = DragEdge.MOVE
                var distance = 0f
                var lastStep = 0
                var rejected = false
                detectDragGestures(
                    onDragStart = { point ->
                        selected = hit(point); distance = 0f; lastStep = 0; rejected = false
                        selected?.let { ship ->
                            edge = when {
                                abs(point.x - (ship.startDay - 1) * dayPx) < edgePx -> DragEdge.START
                                abs(point.x - (ship.endDay - 1) * dayPx) < edgePx -> DragEdge.END
                                else -> DragEdge.MOVE
                            }
                        }
                    },
                    onDragEnd = { selected = null }, onDragCancel = { selected = null },
                    onDrag = { change, amount ->
                        if (selected == null) {
                            change.consume()
                            scrollState.dispatchRawDelta(-amount.x)
                        }
                        selected?.let { ship ->
                            change.consume()
                            if (!rejected) {
                                distance += amount.x
                                val step = (distance / dayPx).roundToInt()
                                if (step != lastStep) {
                                    lastStep = step
                                    val start = ship.startDay + if (edge == DragEdge.END) 0 else step
                                    val end = ship.endDay + if (edge == DragEdge.START) 0 else step
                                    move(ship.id, start, end)?.let { reason -> rejected = true; message(reason) }
                                }
                            }
                        }
                    },
                )
            }) {
            drawRect(Color(0xFFF0F7FB))
            tide.dailyHeights.forEach { day ->
                val x = (day.day - 1) * dayPx
                if (day.isCriticalLow) drawRect(Color(0x28C63D45), Offset(x, 0f), Size(dayPx, size.height))
                drawLine(Color(0xFFD5E1E8), Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
                drawContext.canvas.nativeCanvas.drawText(day.day.toString().padStart(2, '0'), x + 9.dp.toPx(), 22.dp.toPx(), labelPaint)
                if (day.isCriticalLow) drawContext.canvas.nativeCanvas.drawText("BAIXA", x + 9.dp.toPx(), 40.dp.toPx(), labelPaint)
            }
            // Interpolação cúbica entre alturas diárias produz uma curva suave ao fundo.
            val tidePoints = tide.dailyHeights.map { day ->
                Offset((day.day - 0.5f) * dayPx, size.height - (day.heightMeters * 24).dp.toPx())
            }
            val wave = Path().apply {
                moveTo(tidePoints.first().x, tidePoints.first().y)
                tidePoints.zipWithNext().forEach { (a, b) ->
                    val middle = (a.x + b.x) / 2
                    cubicTo(middle, a.y, middle, b.y, b.x, b.y)
                }
            }
            drawPath(wave, Color(0xFF4D9FC4), style = androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
            latestShips.forEach { ship ->
                val left = (ship.startDay - 1) * dayPx + 2.dp.toPx()
                val right = (ship.endDay - 1) * dayPx - 2.dp.toPx()
                val width = right - left
                val hullY = 94.dp.toPx()
                val bottom = 143.dp.toPx()
                val hull = Path().apply {
                    moveTo(left, hullY); lineTo(right - 14.dp.toPx(), hullY)
                    lineTo(right, hullY + 16.dp.toPx()); lineTo(right - 16.dp.toPx(), bottom)
                    lineTo(left + 12.dp.toPx(), bottom); close()
                }
                drawRoundRect(Color(0xFFD9E6EC), Offset(left + 8.dp.toPx(), 76.dp.toPx()), Size((width * 0.18f).coerceAtMost(42.dp.toPx()), 19.dp.toPx()), CornerRadius(3.dp.toPx()))
                drawLine(Color(0xFF29485D), Offset(left + 28.dp.toPx(), 76.dp.toPx()), Offset(left + 28.dp.toPx(), shipTop), 2.dp.toPx())
                drawPath(hull, Color(0xFF163D56))
                drawLine(Color(ship.status.colorArgb), Offset(left + 8.dp.toPx(), 134.dp.toPx()), Offset(right - 14.dp.toPx(), 134.dp.toPx()), 6.dp.toPx())
                clipRect(left + 6.dp.toPx(), shipTop, right - 6.dp.toPx(), bottom) {
                    val canvas = drawContext.canvas.nativeCanvas
                    canvas.drawText(ship.shipName, left + 9.dp.toPx(), 109.dp.toPx(), shipPaint)
                    val cargo = "${ship.startDay}–${ship.endDay} · ${ship.cargoProduct}"
                    canvas.drawText(cargo, left + 9.dp.toPx(), 125.dp.toPx(), shipPaint)
                }
                clipRect(left, bottom, right, size.height) {
                    drawContext.canvas.nativeCanvas.drawText(
                        "${cargoOperations[ship.cargoProduct].orEmpty()} · ${ship.tonnage.tons()} t",
                        left + 4.dp.toPx(), 166.dp.toPx(), labelPaint,
                    )
                }
                drawLine(Color.White.copy(alpha = 0.65f), Offset(left + 5.dp.toPx(), 104.dp.toPx()), Offset(left + 5.dp.toPx(), 122.dp.toPx()), 2.dp.toPx())
                drawLine(Color.White.copy(alpha = 0.65f), Offset(right - 10.dp.toPx(), 104.dp.toPx()), Offset(right - 10.dp.toPx(), 122.dp.toPx()), 2.dp.toPx())
            }
        }
    }
}
