package com.portodesantos.lineup.data.model

import androidx.compose.runtime.snapshots.SnapshotStateList

data class Berth(
    val id: String,
    val name: String,
    val sectorName: String,
    val maxDraft: Double,
    val category: CargoCategory,
    val schedules: SnapshotStateList<ShipSchedule>,
)

/** RN001: intervalos adjacentes são permitidos, intervalos sobrepostos não. */
fun Berth.hasOverlap(startDay: Int, endDay: Int, shipIdIgnore: String? = null): Boolean =
    schedules.any { it.id != shipIdIgnore && startDay < it.endDay && endDay > it.startDay }
