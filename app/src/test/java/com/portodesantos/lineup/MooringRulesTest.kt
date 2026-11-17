package com.portodesantos.lineup

import androidx.compose.runtime.toMutableStateList
import com.portodesantos.lineup.data.local.SantosPortDefaultData
import com.portodesantos.lineup.data.model.*
import com.portodesantos.lineup.ui.viewmodel.MainViewModel
import org.junit.Assert.*
import org.junit.Test

class MooringRulesTest {
    private fun ship(id: String = "ship", start: Int = 2, end: Int = 5) =
        ShipSchedule(id, "Navio teste", "9901000", "Soja", 20000.0, start, end, MooringStatus.PROGRAMADO)
    private fun berth() = Berth("test", "Berço teste", "Santos", 14.0, CargoCategory.GRANEL_SOLIDO,
        listOf(ship()).toMutableStateList())
    private val tide = TideTable("test", "Teste", true, (1..30).map { TideDayStatus(it, 1.0, it == 7) })
    private val vessel = RegisteredVessel("9901000", "Navio teste", "Graneleiro", 12.0, "Soja", 20000.0)

    @Test fun adjacentIntervalsDoNotOverlap() {
        assertFalse(berth().hasOverlap(1, 2))
        assertFalse(berth().hasOverlap(5, 8))
    }
    @Test fun partialAndContainedIntervalsOverlap() {
        assertTrue(berth().hasOverlap(1, 3))
        assertTrue(berth().hasOverlap(3, 4))
        assertTrue(berth().hasOverlap(1, 8))
    }
    @Test fun editingIgnoresOnlyItsOwnId() {
        assertFalse(berth().hasOverlap(2, 5, "ship"))
        assertTrue(berth().hasOverlap(2, 5, "other"))
    }
    @Test fun lowTideUsesExclusiveEnd() {
        assertFalse(tide.blocks(5, 7))
        assertTrue(tide.blocks(7, 8))
        assertTrue(tide.blocks(6, 9))
    }
    @Test fun invalidBoundsAndZeroDurationAreRejected() {
        listOf(ship(start = 0), ship(end = 32), ship(start = 5, end = 5), ship(start = 8, end = 3)).forEach {
            assertNotNull(MooringRules.validate(berth(), it, tide, vessel))
        }
    }
    @Test fun entireOccupiedRangeIsCheckedForTide() {
        assertTrue(MooringRules.validate(berth(), ship(start = 6, end = 9), tide, vessel)!!.contains("RN002"))
    }
    @Test fun invalidTonnageAndExcessiveDraftAreRejected() {
        listOf(Double.NaN, Double.POSITIVE_INFINITY, 0.0, -1.0).forEach {
            assertNotNull(MooringRules.validate(berth(), ship().copy(tonnage = it), tide, vessel))
        }
        assertNotNull(MooringRules.validate(berth(), ship(), tide, vessel.copy(maxDraft = 15.0)))
    }
    @Test fun lastDayCanBeOccupiedUntil31() {
        assertNull(MooringRules.validate(berth(), ship(start = 30, end = 31), tide, vessel))
    }
    @Test fun mocksHaveRequiredCountsAndValidIntervals() {
        val vm = MainViewModel()
        assertEquals(60, vm.berths.size)
        assertEquals(15, vm.cargoCatalog.size)
        assertEquals(3, vm.tideTables.size)
        assertEquals(1, vm.tideTables.count { it.isActive })
        assertEquals(12, vm.pageCount)
        assertEquals(5, vm.currentBerths.size)
        vm.tideTables.forEach { table ->
            assertEquals(30, table.dailyHeights.size)
            vm.berths.forEach { b -> b.schedules.forEach { s ->
                assertNull(MooringRules.validate(b, s, table, vm.vesselCatalog.first { it.imoCode == s.imoCode }))
            } }
        }
    }
    @Test fun createEditAndDeleteUpdateAllDerivedViews() {
        val vm = MainViewModel()
        val b = vm.berths.first()
        val original = b.schedules.first()
        val count = vm.arrivals.size
        val volume = vm.totalTonnage
        val added = original.copy(id = "new", startDay = 8, endDay = 10, tonnage = 100.0)
        assertNull(vm.addOrUpdateShip(b.id, added))
        assertEquals(count + 1, vm.arrivals.size)
        assertEquals(volume + 100, vm.totalTonnage, 0.01)
        assertNull(vm.addOrUpdateShip(b.id, added.copy(tonnage = 200.0)))
        assertEquals(count + 1, vm.arrivals.size)
        assertEquals(volume + 200, vm.totalTonnage, 0.01)
        vm.deleteShip("new")
        assertEquals(count, vm.arrivals.size)
        assertEquals(volume, vm.totalTonnage, 0.01)
    }
    @Test fun rejectedEditDoesNotMutateData() {
        val vm = MainViewModel()
        val b = vm.berths.first()
        val before = b.schedules.toList()
        val original = before.first()
        assertNotNull(vm.addOrUpdateShip(b.id, original.copy(startDay = 6, endDay = 9)))
        assertEquals(before, b.schedules.toList())
        assertNotNull(vm.addOrUpdateShip(b.id, original.copy(startDay = 15, endDay = 18)))
        assertEquals(before, b.schedules.toList())
    }
    @Test fun dragAndResizeAreReactiveAndCannotJumpBlockedDays() {
        val vm = MainViewModel()
        val b = vm.berths.first()
        val original = b.schedules.first()
        assertNull(vm.moveOrResizeShip(b.id, original.id, 2, 5))
        assertEquals(2, vm.arrivals.first { it.ship.id == original.id }.ship.startDay)
        assertNull(vm.moveOrResizeShip(b.id, original.id, 2, 7))
        assertNotNull(vm.moveOrResizeShip(b.id, original.id, 2, 8))
        assertNotNull(vm.moveOrResizeShip(b.id, original.id, 8, 13))
        assertEquals(2, b.schedules.first { it.id == original.id }.startDay)
        assertEquals(7, b.schedules.first { it.id == original.id }.endDay)
    }
    @Test fun transferringBetweenCompatibleBerthsIsAtomic() {
        val vm = MainViewModel()
        val source = vm.berths[0]
        val target = vm.berths[5]
        val original = source.schedules.first()
        val count = vm.arrivals.size
        assertNull(vm.addOrUpdateShip(target.id, original.copy(startDay = 8, endDay = 10)))
        assertFalse(source.schedules.any { it.id == original.id })
        assertTrue(target.schedules.any { it.id == original.id })
        assertEquals(count, vm.arrivals.size)
    }
    @Test fun incompatibleCargoIsRejectedWithoutRemovingSource() {
        val vm = MainViewModel()
        val ship = vm.berths[0].schedules.first()
        assertNotNull(vm.addOrUpdateShip(vm.berths[1].id, ship.copy(startDay = 8, endDay = 10)))
        assertTrue(vm.berths[0].schedules.any { it.id == ship.id })
    }
    @Test fun changingTideCannotInvalidateSchedules() {
        val vm = MainViewModel()
        assertNull(vm.selectTide("2026-06"))
        val b = vm.berths.first()
        val ship = b.schedules.first().copy(id = "extra", startDay = 7, endDay = 9)
        assertNull(vm.addOrUpdateShip(b.id, ship))
        assertNotNull(vm.selectTide("2026-11"))
        assertEquals("2026-06", vm.activeTide.id)
        assertEquals(1, vm.tideTables.count { it.isActive })
    }
    @Test fun filtersResetPaginationAndClampPages() {
        val vm = MainViewModel()
        vm.goToPage(11)
        assertEquals(5, vm.currentBerths.size)
        vm.updateCategory(CargoCategory.VEICULOS)
        assertEquals(0, vm.page)
        assertEquals(12, vm.filteredBerths.size)
        vm.goToPage(99)
        assertEquals(2, vm.page)
        assertEquals(2, vm.currentBerths.size)
        vm.updateSearch("inexistente")
        assertTrue(vm.currentBerths.isEmpty())
        assertEquals(0, vm.page)
        assertEquals(1, vm.pageCount)
    }
}
