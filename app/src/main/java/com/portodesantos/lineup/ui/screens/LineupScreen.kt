package com.portodesantos.lineup.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material.icons.filled.ZoomOutMap
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.portodesantos.lineup.data.model.Berth
import com.portodesantos.lineup.data.model.CargoCategory
import com.portodesantos.lineup.data.model.MooringStatus
import com.portodesantos.lineup.data.model.ShipSchedule
import com.portodesantos.lineup.data.model.TideTable
import com.portodesantos.lineup.ui.theme.CriticalTideRed
import com.portodesantos.lineup.ui.theme.TideWaveBlue
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

private enum class DragMode {
    NONE,
    MOVE_CENTER,
    RESIZE_LEFT,
    RESIZE_RIGHT
}

/**
 * Tela principal do Módulo Marítimo (Lineup de Navios) com KPIs, filtros,
 * paginação de 5 em 5 berços e Canvas interativo de 30 dias.
 */
@Composable
fun LineupScreen(
    pagedBerths: List<Berth>,
    filteredBerthsCount: Int,
    totalBerthsCount: Int,
    filteredShipsCount: Int,
    filteredTotalTonnage: Double,
    tideTables: List<TideTable>,
    activeTide: TideTable,
    searchQuery: String,
    selectedCategory: CargoCategory?,
    currentPage: Int,
    totalPages: Int,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (CargoCategory?) -> Unit,
    onSelectTideTable: (String) -> Unit,
    onPreviousPage: () -> Unit,
    onNextPage: () -> Unit,
    onGoToPage: (Int) -> Unit,
    onAddShipClick: () -> Unit,
    onShipTap: (berthId: String, schedule: ShipSchedule) -> Unit,
    onMoveOrResizeShip: (berthId: String, shipId: String, newStart: Int, newEnd: Int) -> Boolean,
    onValidatePreview: (berth: Berth, startDay: Int, endDay: Int, ignoreShipId: String?) -> String?
) {
    val sharedScrollState = rememberScrollState()
    var panoramicMode by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. KPIs em Cards
        item {
            KpiRow(
                filteredBerthsCount = filteredBerthsCount,
                totalBerthsCount = totalBerthsCount,
                filteredShipsCount = filteredShipsCount,
                filteredTotalTonnage = filteredTotalTonnage
            )
        }

        // 2. Seletor de Tábua de Marés + Botão "+ Atracar Navio"
        item {
            TideAndActionRow(
                tideTables = tideTables,
                activeTide = activeTide,
                onSelectTideTable = onSelectTideTable,
                onAddShipClick = onAddShipClick
            )
        }

        // 3. Busca textual
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Buscar por berço, navio, IMO ou carga...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Limpar busca")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // 4. FilterChips horizontais por CargoCategory
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { onSelectCategory(null) },
                        label = { Text("Todas Categorias") }
                    )
                }
                items(CargoCategory.entries) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { onSelectCategory(category) },
                        label = { Text(category.displayName) },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(category.badgeColor)
                            )
                        }
                    )
                }
            }
        }

        // 5. Legenda de Status (RN004/RN005), Maré (RN002) e Visão Panorâmica (RF003)
        item {
            StatusAndTideLegend(
                panoramicMode = panoramicMode,
                onTogglePanoramic = { panoramicMode = !panoramicMode }
            )
        }

        // 6. Paginação superior
        item {
            PaginationBar(
                currentPage = currentPage,
                totalPages = totalPages,
                onPreviousPage = onPreviousPage,
                onNextPage = onNextPage,
                onGoToPage = onGoToPage
            )
        }

        // 7. Lista de Berços da Página (5 por página)
        if (pagedBerths.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Nenhum berço encontrado para os filtros aplicados.",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Ajuste a busca textual ou limpe o filtro de categoria.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(pagedBerths, key = { it.id }) { berth ->
                BerthTimelineCard(
                    berth = berth,
                    activeTide = activeTide,
                    scrollState = sharedScrollState,
                    panoramicMode = panoramicMode,
                    onShipTap = { schedule -> onShipTap(berth.id, schedule) },
                    onMoveOrResizeShip = { shipId, newStart, newEnd ->
                        onMoveOrResizeShip(berth.id, shipId, newStart, newEnd)
                    },
                    onValidatePreview = { start, end, ignoreId ->
                        onValidatePreview(berth, start, end, ignoreId)
                    }
                )
            }
        }

        // 8. Paginação inferior para comodidade ao rolar
        item {
            PaginationBar(
                currentPage = currentPage,
                totalPages = totalPages,
                onPreviousPage = onPreviousPage,
                onNextPage = onNextPage,
                onGoToPage = onGoToPage
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun KpiRow(
    filteredBerthsCount: Int,
    totalBerthsCount: Int,
    filteredShipsCount: Int,
    filteredTotalTonnage: Double
) {
    val numberFormat = remember { NumberFormat.getNumberInstance(Locale("pt", "BR")) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        KpiCard(
            title = "Berços no Filtro",
            value = "$filteredBerthsCount/$totalBerthsCount",
            modifier = Modifier.weight(1f)
        )
        KpiCard(
            title = "Navios no Filtro",
            value = "$filteredShipsCount",
            modifier = Modifier.weight(1f)
        )
        KpiCard(
            title = "Volume Total (t)",
            value = numberFormat.format(filteredTotalTonnage.roundToInt()),
            modifier = Modifier.weight(1.2f)
        )
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TideAndActionRow(
    tideTables: List<TideTable>,
    activeTide: TideTable,
    onSelectTideTable: (String) -> Unit,
    onAddShipClick: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.weight(1f)) {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Waves,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Maré: ${activeTide.monthKey}",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.weight(1f))
                Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                tideTables.forEach { tide ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = tide.monthKey,
                                fontWeight = if (tide.isActive) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            onSelectTideTable(tide.id)
                            expanded = false
                        }
                    )
                }
            }
        }

        Button(
            onClick = onAddShipClick,
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Atracar Navio")
        }
    }
}

@Composable
private fun StatusAndTideLegend(
    panoramicMode: Boolean,
    onTogglePanoramic: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilterChip(
            selected = panoramicMode,
            onClick = onTogglePanoramic,
            label = { Text("Visão Panorâmica", style = MaterialTheme.typography.labelSmall) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.ZoomOutMap,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        )
        MooringStatus.entries.forEach { status ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(status.hullStripeColor)
                )
                Text(
                    text = status.displayName,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(CriticalTideRed.copy(alpha = 0.35f), RoundedCornerShape(2.dp))
            )
            Text(
                text = "Maré Baixa Crítica (Bloqueio)",
                style = MaterialTheme.typography.labelSmall,
                color = CriticalTideRed
            )
        }
    }
}

@Composable
private fun PaginationBar(
    currentPage: Int,
    totalPages: Int,
    onPreviousPage: () -> Unit,
    onNextPage: () -> Unit,
    onGoToPage: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick = onPreviousPage,
                enabled = currentPage > 1,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Icon(Icons.Filled.ChevronLeft, contentDescription = "Anterior", modifier = Modifier.size(18.dp))
                Text("Anterior", style = MaterialTheme.typography.labelSmall)
            }

            LazyRow(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)
            ) {
                items((1..totalPages).toList()) { page ->
                    val isSelected = page == currentPage
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .border(
                                width = 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                shape = RoundedCornerShape(6.dp)
                            )
                            .clickable { onGoToPage(page) }
                    ) {
                        Text(
                            text = page.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onNextPage,
                enabled = currentPage < totalPages,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("Próximo", style = MaterialTheme.typography.labelSmall)
                Icon(Icons.Filled.ChevronRight, contentDescription = "Próximo", modifier = Modifier.size(18.dp))
            }
        }
    }
}

/**
 * Card de um Berço contendo cabeçalho técnico e Canvas horizontal de 30 dias
 * com curva de maré, sombreamento de maré baixa crítica e navios interativos.
 */
@Composable
private fun BerthTimelineCard(
    berth: Berth,
    activeTide: TideTable,
    scrollState: ScrollState,
    panoramicMode: Boolean,
    onShipTap: (ShipSchedule) -> Unit,
    onMoveOrResizeShip: (shipId: String, newStart: Int, newEnd: Int) -> Boolean,
    onValidatePreview: (startDay: Int, endDay: Int, ignoreShipId: String?) -> String?
) {
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val scope = rememberCoroutineScope()

    val dayCount = 30
    val dayWidthDp = if (panoramicMode) 24.dp else 44.dp
    val totalWidthDp = dayWidthDp * dayCount
    val canvasHeightDp = 112.dp
    val dayWidthPx = with(density) { dayWidthDp.toPx() }
    val handleWidthPx = with(density) { 14.dp.toPx() }
    val headerHeightPx = with(density) { 22.dp.toPx() }

    // Estado transitório de arraste no Canvas
    var draggedShip by remember(berth.id) { mutableStateOf<ShipSchedule?>(null) }
    var dragMode by remember(berth.id) { mutableStateOf(DragMode.NONE) }
    var accumulatedDeltaX by remember(berth.id) { mutableFloatStateOf(0f) }
    var previewStartDay by remember(berth.id) { mutableIntStateOf(1) }
    var previewEndDay by remember(berth.id) { mutableIntStateOf(2) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Cabeçalho do Card do Berço
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = berth.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${berth.sectorName} • Calado ${berth.maxDraft}m",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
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

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

            // Canvas Horizontal rolável de 30 dias
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState)
            ) {
                Canvas(
                    modifier = Modifier
                        .width(totalWidthDp)
                        .height(canvasHeightDp)
                        .pointerInput(berth.id, berth.schedules.toList()) {
                            detectTapGestures { offset ->
                                val tappedShip = findShipAtOffset(
                                    offset = offset,
                                    schedules = berth.schedules,
                                    dayWidthPx = dayWidthPx,
                                    headerHeightPx = headerHeightPx,
                                    canvasHeightPx = size.height.toFloat()
                                )
                                if (tappedShip != null) {
                                    onShipTap(tappedShip)
                                }
                            }
                        }
                        .pointerInput(berth.id, berth.schedules.toList()) {
                            detectDragGestures(
                                onDragStart = { startOffset ->
                                    val hitShip = findShipAtOffset(
                                        offset = startOffset,
                                        schedules = berth.schedules,
                                        dayWidthPx = dayWidthPx,
                                        headerHeightPx = headerHeightPx,
                                        canvasHeightPx = size.height.toFloat()
                                    )
                                    if (hitShip != null) {
                                        val shipLeft = (hitShip.startDay - 1) * dayWidthPx
                                        val shipRight = (hitShip.endDay - 1) * dayWidthPx
                                        draggedShip = hitShip
                                        accumulatedDeltaX = 0f
                                        previewStartDay = hitShip.startDay
                                        previewEndDay = hitShip.endDay
                                        dragMode = when {
                                            startOffset.x <= shipLeft + handleWidthPx -> DragMode.RESIZE_LEFT
                                            startOffset.x >= shipRight - handleWidthPx -> DragMode.RESIZE_RIGHT
                                            else -> DragMode.MOVE_CENTER
                                        }
                                    } else {
                                        draggedShip = null
                                        dragMode = DragMode.NONE
                                    }
                                },
                                onDrag = { change, dragAmount ->
                                    val activeShip = draggedShip
                                    if (activeShip == null || dragMode == DragMode.NONE) {
                                        // Arraste em área vazia rola a timeline horizontalmente
                                        scope.launch {
                                            scrollState.dispatchRawDelta(-dragAmount.x)
                                        }
                                        return@detectDragGestures
                                    }
                                    change.consume()
                                    accumulatedDeltaX += dragAmount.x
                                    val deltaDays = (accumulatedDeltaX / dayWidthPx).roundToInt()
                                    val duration = activeShip.durationDays

                                    when (dragMode) {
                                        DragMode.MOVE_CENTER -> {
                                            val newStart = (activeShip.startDay + deltaDays)
                                                .coerceIn(1, (dayCount + 1) - duration)
                                            previewStartDay = newStart
                                            previewEndDay = newStart + duration
                                        }
                                        DragMode.RESIZE_LEFT -> {
                                            val newStart = (activeShip.startDay + deltaDays)
                                                .coerceIn(1, activeShip.endDay - 1)
                                            previewStartDay = newStart
                                            previewEndDay = activeShip.endDay
                                        }
                                        DragMode.RESIZE_RIGHT -> {
                                            val newEnd = (activeShip.endDay + deltaDays)
                                                .coerceIn(activeShip.startDay + 1, dayCount + 1)
                                            previewStartDay = activeShip.startDay
                                            previewEndDay = newEnd
                                        }
                                        DragMode.NONE -> Unit
                                    }
                                },
                                onDragEnd = {
                                    val activeShip = draggedShip
                                    if (activeShip != null && dragMode != DragMode.NONE) {
                                        onMoveOrResizeShip(
                                            activeShip.id,
                                            previewStartDay,
                                            previewEndDay
                                        )
                                    }
                                    draggedShip = null
                                    dragMode = DragMode.NONE
                                    accumulatedDeltaX = 0f
                                },
                                onDragCancel = {
                                    draggedShip = null
                                    dragMode = DragMode.NONE
                                    accumulatedDeltaX = 0f
                                }
                            )
                        }
                ) {
                    val canvasHeight = size.height
                    val canvasWidth = size.width

                    // 1. Fundo do cabeçalho dos dias
                    drawRect(
                        color = Color(0xFFF1F5F9),
                        topLeft = Offset.Zero,
                        size = Size(canvasWidth, headerHeightPx)
                    )

                    // 2. Colunas verticais (01..30) e sombreamento de maré baixa crítica (RN002)
                    activeTide.dailyHeights.forEach { dayStatus ->
                        val colLeft = (dayStatus.day - 1) * dayWidthPx
                        if (dayStatus.isCriticalLowTide) {
                            drawRect(
                                color = CriticalTideRed.copy(alpha = 0.16f),
                                topLeft = Offset(colLeft, headerHeightPx),
                                size = Size(dayWidthPx, canvasHeight - headerHeightPx)
                            )
                        }
                        // Linha vertical divisória
                        drawLine(
                            color = Color(0xFFCBD5E1),
                            start = Offset(colLeft, 0f),
                            end = Offset(colLeft, canvasHeight),
                            strokeWidth = 1f
                        )
                        // Rótulo do dia ("01", "02", ...)
                        val dayLabel = dayStatus.day.toString().padStart(2, '0')
                        val labelColor = if (dayStatus.isCriticalLowTide) CriticalTideRed else Color(0xFF334155)
                        drawText(
                            textMeasurer = textMeasurer,
                            text = dayLabel,
                            topLeft = Offset(colLeft + dayWidthPx * 0.28f, 3.dp.toPx()),
                            style = TextStyle(
                                fontSize = 10.sp,
                                fontWeight = if (dayStatus.isCriticalLowTide) FontWeight.Bold else FontWeight.Medium,
                                color = labelColor
                            )
                        )
                    }

                    // 3. Curva suave em azul representando a oscilação da maré ao fundo
                    drawTideWaveCurve(
                        tideTable = activeTide,
                        dayWidthPx = dayWidthPx,
                        topY = headerHeightPx + 6.dp.toPx(),
                        bottomY = canvasHeight - 6.dp.toPx()
                    )

                    // 4. Renderização dos Navios na Timeline
                    berth.schedules.forEach { ship ->
                        val isBeingDragged = draggedShip?.id == ship.id
                        val drawStart = if (isBeingDragged) previewStartDay else ship.startDay
                        val drawEnd = if (isBeingDragged) previewEndDay else ship.endDay
                        val hasPreviewError = if (isBeingDragged) {
                            onValidatePreview(drawStart, drawEnd, ship.id) != null
                        } else {
                            false
                        }

                        drawStylizedShip(
                            ship = ship,
                            startDay = drawStart,
                            endDay = drawEnd,
                            dayWidthPx = dayWidthPx,
                            topY = headerHeightPx + 10.dp.toPx(),
                            bottomY = canvasHeight - 8.dp.toPx(),
                            textMeasurer = textMeasurer,
                            isDragging = isBeingDragged,
                            hasConflictPreview = hasPreviewError
                        )
                    }
                }
            }
        }
    }
}

private fun findShipAtOffset(
    offset: Offset,
    schedules: List<ShipSchedule>,
    dayWidthPx: Float,
    headerHeightPx: Float,
    canvasHeightPx: Float
): ShipSchedule? {
    if (offset.y < headerHeightPx || offset.y > canvasHeightPx) return null
    return schedules.firstOrNull { ship ->
        val left = (ship.startDay - 1) * dayWidthPx
        val right = (ship.endDay - 1) * dayWidthPx
        offset.x in left..right
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawTideWaveCurve(
    tideTable: TideTable,
    dayWidthPx: Float,
    topY: Float,
    bottomY: Float
) {
    val heights = tideTable.dailyHeights
    if (heights.isEmpty()) return

    val minTide = 0.0
    val maxTide = 2.0
    val availableHeight = (bottomY - topY).coerceAtLeast(10f)

    val points = heights.map { status ->
        val x = (status.day - 0.5f) * dayWidthPx
        val normalized = ((status.highTideMeters - minTide) / (maxTide - minTide)).toFloat().coerceIn(0f, 1f)
        val y = bottomY - (normalized * availableHeight * 0.7f)
        Offset(x, y)
    }

    val wavePath = Path().apply {
        moveTo(points.first().x, points.first().y)
        for (i in 0 until points.lastIndex) {
            val p0 = points[i]
            val p1 = points[i + 1]
            val midX = (p0.x + p1.x) / 2f
            cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
        }
    }

    drawPath(
        path = wavePath,
        color = TideWaveBlue.copy(alpha = 0.45f),
        style = Stroke(width = 2.5.dp.toPx())
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawStylizedShip(
    ship: ShipSchedule,
    startDay: Int,
    endDay: Int,
    dayWidthPx: Float,
    topY: Float,
    bottomY: Float,
    textMeasurer: TextMeasurer,
    isDragging: Boolean,
    hasConflictPreview: Boolean
) {
    val left = (startDay - 1) * dayWidthPx + 2.dp.toPx()
    val right = (endDay - 1) * dayWidthPx - 2.dp.toPx()
    val width = (right - left).coerceAtLeast(dayWidthPx * 0.6f)
    val totalHeight = bottomY - topY

    val hullTop = topY + totalHeight * 0.28f
    val hullHeight = totalHeight * 0.72f
    val bowWidth = (width * 0.12f).coerceAtMost(14.dp.toPx())

    // Casaria (ponte de comando) e mastro no topo do navio
    val cabinWidth = (width * 0.22f).coerceIn(10.dp.toPx(), 26.dp.toPx())
    val cabinLeft = left + 4.dp.toPx()
    val cabinHeight = totalHeight * 0.24f
    drawRoundRect(
        color = Color(0xFFE2E8F0),
        topLeft = Offset(cabinLeft, topY + 4.dp.toPx()),
        size = Size(cabinWidth, cabinHeight),
        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
    )
    // Mastro
    val mastX = cabinLeft + cabinWidth * 0.5f
    drawLine(
        color = Color(0xFF475569),
        start = Offset(mastX, topY),
        end = Offset(mastX, topY + 6.dp.toPx()),
        strokeWidth = 1.5.dp.toPx()
    )

    // Casco estilizado com proa chanfrada
    val hullPath = Path().apply {
        moveTo(left, hullTop)
        lineTo(left + width - bowWidth, hullTop)
        lineTo(left + width, hullTop + hullHeight * 0.45f)
        lineTo(left + width - bowWidth * 0.6f, hullTop + hullHeight)
        lineTo(left, hullTop + hullHeight)
        close()
    }

    val hullBaseColor = Color(0xFF1E293B)
    drawPath(
        path = hullPath,
        color = if (isDragging) hullBaseColor.copy(alpha = 0.88f) else hullBaseColor
    )

    // Faixa horizontal de cor do status (RN004 / RN005)
    val stripeHeight = 5.dp.toPx()
    drawRect(
        color = ship.status.hullStripeColor,
        topLeft = Offset(left + 2.dp.toPx(), hullTop + 3.dp.toPx()),
        size = Size((width - bowWidth - 4.dp.toPx()).coerceAtLeast(8f), stripeHeight)
    )

    // Alças visuais de redimensionamento nas extremidades esquerda/direita (RF004)
    val gripColor = Color.White.copy(alpha = 0.55f)
    val gripTop = hullTop + hullHeight * 0.25f
    val gripBottom = hullTop + hullHeight * 0.78f
    drawLine(
        color = gripColor,
        start = Offset(left + 3.dp.toPx(), gripTop),
        end = Offset(left + 3.dp.toPx(), gripBottom),
        strokeWidth = 2.dp.toPx()
    )
    drawLine(
        color = gripColor,
        start = Offset(left + width - bowWidth - 3.dp.toPx(), gripTop),
        end = Offset(left + width - bowWidth - 3.dp.toPx(), gripBottom),
        strokeWidth = 2.dp.toPx()
    )

    // Borda de feedback durante arraste
    if (isDragging) {
        drawPath(
            path = hullPath,
            color = if (hasConflictPreview) Color(0xFFFF1744) else Color(0xFF00E676),
            style = Stroke(width = 2.5.dp.toPx())
        )
    }

    // Rótulos internos: Nome do navio, intervalo (ex: "Dia 2–10") e carga
    val textMaxWidth = (width - bowWidth - 8.dp.toPx()).toInt().coerceAtLeast(24)
    val nameResult = textMeasurer.measure(
        text = ship.shipName,
        style = TextStyle(
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        constraints = androidx.compose.ui.unit.Constraints(maxWidth = textMaxWidth)
    )
    drawText(
        textLayoutResult = nameResult,
        topLeft = Offset(left + 5.dp.toPx(), hullTop + stripeHeight + 5.dp.toPx())
    )

    val infoText = "Dia $startDay–$endDay • ${ship.operationType}: ${ship.cargoProduct}"
    val infoResult = textMeasurer.measure(
        text = infoText,
        style = TextStyle(
            color = Color(0xFFCBD5E1),
            fontSize = 9.sp,
            fontWeight = FontWeight.Normal
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        constraints = androidx.compose.ui.unit.Constraints(maxWidth = textMaxWidth)
    )
    drawText(
        textLayoutResult = infoResult,
        topLeft = Offset(left + 5.dp.toPx(), hullTop + stripeHeight + 19.dp.toPx())
    )
}
