package com.portodesantos.lineup.data.model

data class TideDayStatus(val day: Int, val heightMeters: Double, val isCriticalLow: Boolean)

data class TideTable(
    val id: String,
    val monthKey: String,
    val isActive: Boolean,
    val dailyHeights: List<TideDayStatus>,
) {
    fun blocks(startDay: Int, endDay: Int): Boolean =
        dailyHeights.any { it.isCriticalLow && it.day >= startDay && it.day < endDay }
}
