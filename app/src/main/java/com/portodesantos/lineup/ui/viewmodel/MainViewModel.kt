package com.portodesantos.lineup.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.ViewModel
import com.portodesantos.lineup.data.local.SantosPortDefaultData
import com.portodesantos.lineup.data.model.*
import com.portodesantos.lineup.ui.navigation.Screen
import java.util.UUID

data class MooringEditor(val berthId: String, val schedule: ShipSchedule?)
data class Arrival(val berth: Berth, val ship: ShipSchedule)

class MainViewModel : ViewModel() {
    val berths = SantosPortDefaultData.berths().toMutableStateList()
    val vesselCatalog = SantosPortDefaultData.vessels
    val cargoCatalog = SantosPortDefaultData.cargos
    val tideTables = SantosPortDefaultData.tides().toMutableStateList()
    val activeTide: TideTable get() = tideTables.first { it.isActive }
    var screen by mutableStateOf<Screen>(Screen.Lineup)
        private set
    var search by mutableStateOf("")
        private set
    var category by mutableStateOf<CargoCategory?>(null)
        private set
    var page by mutableStateOf(0)
        private set
    var editor by mutableStateOf<MooringEditor?>(null)
        private set

    val filteredBerths: List<Berth> get() = berths.filter { berth ->
        (category == null || berth.category == category) &&
            (search.isBlank() || berth.name.contains(search, true) || berth.sectorName.contains(search, true) ||
                berth.schedules.any { it.shipName.contains(search, true) || it.cargoProduct.contains(search, true) })
    }
    val pageCount: Int get() = ((filteredBerths.size + 4) / 5).coerceAtLeast(1)
    val currentBerths: List<Berth> get() = filteredBerths.drop(page * 5).take(5)
    val filteredSchedules: List<ShipSchedule> get() = filteredBerths.flatMap { it.schedules }
    val totalTonnage: Double get() = filteredSchedules.sumOf { it.tonnage }
    val arrivals: List<Arrival> get() = berths.flatMap { b -> b.schedules.map { Arrival(b, it) } }
        .sortedWith(compareBy({ it.ship.startDay }, { it.berth.id }))

    fun navigate(destination: Screen) { screen = destination }
    fun updateSearch(value: String) { search = value; page = 0 }
    fun updateCategory(value: CargoCategory?) { category = value; page = 0 }
    fun goToPage(value: Int) { page = value.coerceIn(0, pageCount - 1) }
    fun openEditor(berthId: String = currentBerths.firstOrNull()?.id ?: berths.first().id, ship: ShipSchedule? = null) {
        editor = MooringEditor(berthId, ship)
    }
    fun closeEditor() { editor = null }

    /** A troca é atômica e recusada se invalidar uma atracação existente. */
    fun selectTide(id: String): String? {
        val candidate = tideTables.firstOrNull { it.id == id } ?: return "Tábua não encontrada."
        if (berths.any { b -> b.schedules.any { candidate.blocks(it.startDay, it.endDay) } }) {
            return "RN002: esta tábua conflita com atracações existentes. Ajuste os intervalos antes de ativá-la."
        }
        Snapshot.withMutableSnapshot {
            tideTables.indices.forEach { index -> tideTables[index] = tideTables[index].copy(isActive = tideTables[index].id == id) }
        }
        return null
    }

    fun addOrUpdateShip(berthId: String, schedule: ShipSchedule): String? {
        val target = berths.firstOrNull { it.id == berthId } ?: return "Berço não encontrado."
        val ship = if (schedule.id.isBlank()) schedule.copy(id = UUID.randomUUID().toString()) else schedule
        MooringRules.validate(target, ship, activeTide, vesselCatalog.firstOrNull { it.imoCode == ship.imoCode })?.let { return it }
        val cargo = cargoCatalog.firstOrNull { it.productName == ship.cargoProduct } ?: return "Selecione uma carga do catálogo."
        if (cargo.category != target.category) return "A categoria da carga é incompatível com o berço."
        Snapshot.withMutableSnapshot {
            berths.forEach { b -> b.schedules.removeAll { it.id == ship.id } }
            target.schedules.add(ship)
        }
        return null
    }

    fun moveOrResizeShip(berthId: String, shipId: String, startDay: Int, endDay: Int): String? {
        val berth = berths.firstOrNull { it.id == berthId } ?: return "Berço não encontrado."
        val ship = berth.schedules.firstOrNull { it.id == shipId } ?: return "Atracação não encontrada."
        // Não permita que um gesto rápido salte uma coluna bloqueada entre dois eventos.
        if (startDay !in 1..30 || endDay !in 2..31 || startDay >= endDay) return "O intervalo deve permanecer entre os dias 1 e 30 (liberação até 31)."
        val startDelta = startDay - ship.startDay
        val endDelta = endDay - ship.endDay
        val steps = maxOf(kotlin.math.abs(startDelta), kotlin.math.abs(endDelta))
        for (step in 1..steps) {
            val intermediate = ship.copy(
                startDay = ship.startDay + (startDelta * step.toDouble() / steps).toInt(),
                endDay = ship.endDay + (endDelta * step.toDouble() / steps).toInt(),
            )
            MooringRules.validate(berth, intermediate, activeTide, vesselCatalog.firstOrNull { it.imoCode == ship.imoCode })?.let { return it }
        }
        return addOrUpdateShip(berthId, ship.copy(startDay = startDay, endDay = endDay))
    }

    fun deleteShip(shipId: String) {
        Snapshot.withMutableSnapshot { berths.forEach { b -> b.schedules.removeAll { it.id == shipId } } }
        closeEditor()
    }
}
