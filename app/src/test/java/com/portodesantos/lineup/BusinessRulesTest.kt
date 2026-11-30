package com.portodesantos.lineup

import androidx.compose.runtime.mutableStateListOf
import com.portodesantos.lineup.data.model.Berth
import com.portodesantos.lineup.data.model.CargoCategory
import com.portodesantos.lineup.data.model.MooringStatus
import com.portodesantos.lineup.data.model.PortCargoCatalogItem
import com.portodesantos.lineup.data.model.RegisteredVessel
import com.portodesantos.lineup.data.model.ShipSchedule
import com.portodesantos.lineup.data.model.hasOverlap
import com.portodesantos.lineup.ui.viewmodel.ApiConnectionStatus
import com.portodesantos.lineup.ui.viewmodel.MainViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BusinessRulesTest {

    @Test
    fun rn001_berthHasOverlap_respectsBoundaryAndIgnoreId() {
        val berth = Berth(
            id = "B-01",
            name = "Berço 01",
            sectorName = "Saboó",
            maxDraft = 14.0,
            category = CargoCategory.CARGA_GERAL,
            schedules = mutableStateListOf(
                ShipSchedule("S1", "NAVIO A", "IMO 1", "Celulose", 10000.0, 2, 6, MooringStatus.OPERANDO)
            )
        )

        assertFalse(berth.hasOverlap(6, 10))
        assertFalse(berth.hasOverlap(1, 2))
        assertTrue(berth.hasOverlap(4, 8))
        assertFalse(berth.hasOverlap(4, 8, shipIdIgnore = "S1"))
    }

    @Test
    fun mockData_has60Berths_15Cargos_3TidesWith48HalfHourReadings() {
        val vm = MainViewModel()
        assertEquals(60, vm.berths.size)
        assertEquals(15, vm.cargoCatalog.size)
        assertEquals(3, vm.tideTables.size)
        assertEquals(12, vm.totalPages)
        assertEquals(5, vm.pagedBerths.size)

        // RF008: 48 leituras (30 em 30 minutos) por dia
        val firstDay = vm.activeTide.dailyHeights.first()
        assertEquals(48, firstDay.halfHourReadings.size)
        assertEquals("00:00", firstDay.halfHourReadings.first().timeLabel)
        assertEquals("23:30", firstDay.halfHourReadings.last().timeLabel)
    }

    @Test
    fun rn002_blocksCriticalLowTideDays() {
        val vm = MainViewModel()
        val berth = vm.berths.first()
        val error = vm.validateSchedule(berth, startDay = 5, endDay = 8, ignoreShipId = null)
        assertNotNull(error)
        assertTrue(error!!.contains("RN002"))

        val freeBerth = vm.berths[5]
        val valid = vm.validateSchedule(freeBerth, startDay = 7, endDay = 10, ignoreShipId = null)
        assertNull(valid)
    }

    @Test
    fun rn008_addMoveAndDeleteShipUpdatesReactively() {
        val vm = MainViewModel()
        val initialShips = vm.filteredShipsCount
        val freeBerth = vm.berths[5]

        val newShip = ShipSchedule(
            id = "TEST-1",
            shipName = "MV TESTE",
            imoCode = "IMO 9999999",
            cargoProduct = "Soja em Grão",
            tonnage = 50000.0,
            startDay = 7,
            endDay = 10,
            status = MooringStatus.PROGRAMADO
        )

        assertTrue(vm.addOrUpdateShip(freeBerth.id, newShip))
        assertEquals(initialShips + 1, vm.filteredShipsCount)

        assertTrue(vm.moveOrResizeShip(freeBerth.id, "TEST-1", 15, 18))
        assertEquals(15, freeBerth.schedules.first { it.id == "TEST-1" }.startDay)

        assertFalse(vm.moveOrResizeShip(freeBerth.id, "TEST-1", 13, 16))
        assertEquals(15, freeBerth.schedules.first { it.id == "TEST-1" }.startDay)

        vm.deleteShip(freeBerth.id, "TEST-1")
        assertEquals(initialShips, vm.filteredShipsCount)
    }

    @Test
    fun rf002_invalidApiUrlSetsErrorStatus_andToggleOffRestoresMock() {
        val vm = MainViewModel()
        vm.updateApiBaseUrl("ftp://invalid")
        vm.testApiConnection()
        assertEquals(ApiConnectionStatus.ERROR, vm.apiStatus)

        vm.toggleRemoteApi(false)
        assertEquals(ApiConnectionStatus.MOCK_LOCAL, vm.apiStatus)
    }

    @Test
    fun rf005_rf006_rf007_crudOperationsWorkCorrectly() {
        val vm = MainViewModel()

        // RF005: Berços
        val newBerth = Berth("BERTH-99", "Berço 99 - Teste", "Saboó", 14.5, CargoCategory.CONTEINERES)
        assertTrue(vm.addOrUpdateBerth(newBerth, isEdit = false))
        assertEquals(61, vm.berths.size)
        // Berço ocupado (index 1 tem navios) não pode ser excluído
        assertFalse(vm.deleteBerth("BERTH-01"))
        assertTrue(vm.deleteBerth("BERTH-99"))
        assertEquals(60, vm.berths.size)

        // RF006: Cargas
        val cargo = PortCargoCatalogItem("CRG-999", "Bauxita", "Embarque", 12000.0, CargoCategory.GRANEIS_SOLIDOS_MINERAIS)
        assertTrue(vm.addOrUpdateCargo(cargo))
        assertEquals(16, vm.cargoCatalog.size)
        vm.deleteCargo("CRG-999")
        assertEquals(15, vm.cargoCatalog.size)

        // RF007: Navios & IMOs
        val vessel = RegisteredVessel("IMO 8888888", "MV NOVO", "Panamax", 13.8, "Soja em Grão", 60000.0)
        assertTrue(vm.addOrUpdateVessel(vessel))
        assertTrue(vm.vesselCatalog.any { it.imoCode == "IMO 8888888" })
        vm.deleteVessel("IMO 8888888")
        assertFalse(vm.vesselCatalog.any { it.imoCode == "IMO 8888888" })
    }
}
