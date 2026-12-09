package com.portodesantos.lineup

import androidx.compose.runtime.mutableStateListOf
import com.portodesantos.lineup.data.model.AmvPosition
import com.portodesantos.lineup.data.model.Berth
import com.portodesantos.lineup.data.model.CargoCategory
import com.portodesantos.lineup.data.model.HighwayCargoItem
import com.portodesantos.lineup.data.model.HighwayLine
import com.portodesantos.lineup.data.model.HighwayTimeUtils
import com.portodesantos.lineup.data.model.LocomotiveStatus
import com.portodesantos.lineup.data.model.MooringStatus
import com.portodesantos.lineup.data.model.PortCargoCatalogItem
import com.portodesantos.lineup.data.model.RailArrival
import com.portodesantos.lineup.data.model.RailArrivalStatus
import com.portodesantos.lineup.data.model.RailLocomotive
import com.portodesantos.lineup.data.model.RailTrainStatus
import com.portodesantos.lineup.data.model.RegisteredTruck
import com.portodesantos.lineup.data.model.RegisteredVessel
import com.portodesantos.lineup.data.model.ShipSchedule
import com.portodesantos.lineup.data.model.TruckSchedule
import com.portodesantos.lineup.data.model.hasOverlap
import com.portodesantos.lineup.data.remote.BackendConfig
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

    @Test
    fun rf010_to_rf016_railModuleOperationsWorkCorrectly() {
        val vm = MainViewModel()

        // RF010: Pera FIPS avança status
        val firstSlot = vm.peraSlots.first()
        assertEquals(RailTrainStatus.DESCARREGANDO, firstSlot.status)
        vm.advancePeraSlotStatus(firstSlot.id)
        assertEquals(RailTrainStatus.CONCLUIDO, vm.peraSlots.first().status)

        // RF011: Chave AMV destravada comuta; travada bloqueia
        val unlockedAmv = vm.amvSwitches.first { !it.isLocked }
        val initialPos = unlockedAmv.position
        assertTrue(vm.toggleAmvSwitch(unlockedAmv.id))
        assertEquals(
            if (initialPos == AmvPosition.VIA_PRINCIPAL) AmvPosition.DESVIO_MOEGA else AmvPosition.VIA_PRINCIPAL,
            vm.amvSwitches.first { it.id == unlockedAmv.id }.position
        )
        val lockedAmv = vm.amvSwitches.first { it.isLocked }
        assertFalse(vm.toggleAmvSwitch(lockedAmv.id))

        // RF012: Eixos & Pátios ocupação
        val axis = vm.axesAndYards.first()
        val beforeTracks = axis.occupiedTracks
        vm.updateAxisOccupiedTracks(axis.id, +1)
        assertEquals(beforeTracks + 1, vm.axesAndYards.first().occupiedTracks)

        // RF013 & RF014 & RF015: Locomotiva + Vagão RETIDO bloqueado na alocação
        val newLoco = RailLocomotive("LOC-99", "MRS-9999", "GE AC44i", "MRS", 4400, LocomotiveStatus.ATIVA)
        assertTrue(vm.addOrUpdateLocomotive(newLoco, isEdit = false))
        val retainedWagon = vm.wagons.first { it.wagonCode == "TNQ-719004" }
        assertFalse(vm.toggleWagonAllocation(retainedWagon.id, "LOC-99"))
        val approvedFreeWagon = vm.wagons.first { it.wagonCode == "HPT-441099" }
        assertTrue(vm.toggleWagonAllocation(approvedFreeWagon.id, "LOC-99"))
        assertEquals("LOC-99", vm.wagons.first { it.id == approvedFreeWagon.id }.assignedLocomotiveId)
        vm.deleteLocomotive("LOC-99")
        assertNull(vm.wagons.first { it.id == approvedFreeWagon.id }.assignedLocomotiveId)

        // RF016: Chegada de locomotivas
        val arrival = RailArrival("RAR-99", "COMP-TEST", "MRS-7104", "Serra", "Moega TGG-01", "Soja", 70, 6500.0, "22:00", RailArrivalStatus.EM_TRANSITO)
        assertTrue(vm.addOrUpdateRailArrival(arrival, isEdit = false))
        assertTrue(vm.railArrivals.any { it.id == "RAR-99" })
        vm.deleteRailArrival("RAR-99")
        assertFalse(vm.railArrivals.any { it.id == "RAR-99" })

        // RN011: Simulação horária da Pera FIPS (00h..23h)
        vm.setPeraHour(23)
        vm.stepPeraHour(1)
        assertEquals(0, vm.selectedPeraHour)
        vm.stepPeraHour(-1)
        assertEquals(23, vm.selectedPeraHour)
    }

    @Test
    fun rf017_to_rf022_highwayModuleAndBusinessRulesWorkCorrectly() {
        val vm = MainViewModel()

        // 180 docas físicas, 5 docas/página = 36 páginas
        assertEquals(180, vm.highwayLines.size)
        assertEquals(36, vm.highwayTotalPages)
        assertEquals(5, vm.pagedHighwayLines.size)
        assertEquals("LINHA-001", vm.highwayLines.first().code)
        assertEquals("LINHA-180", vm.highwayLines.last().code)

        // 6 setores + 1 Ecopátio Cubatão (ECO-01)
        assertEquals(7, vm.highwaySectors.size)
        assertTrue(vm.highwaySectors.any { it.code == "ECO-01" && it.isEcopatio })

        // 30 caminhões e 11 perfis de carga (↓ Descarga / ↑ Retorno)
        assertEquals(30, vm.registeredTrucks.size)
        assertEquals(11, vm.highwayCargos.size)
        assertTrue(vm.highwayCargos.any { !it.isReturn })
        assertTrue(vm.highwayCargos.any { it.isReturn })

        // RN016: Grade de 96 slots de 15 minutos
        assertEquals("00:00", HighwayTimeUtils.slotToTimeLabel(0))
        assertEquals("00:15", HighwayTimeUtils.slotToTimeLabel(1))
        assertEquals("24:00", HighwayTimeUtils.slotToTimeLabel(96))
        assertEquals("3h00", HighwayTimeUtils.slotsToDurationLabel(12))

        // RN017: Bloqueio de sobreposição na mesma doca e mesmo dia
        val line = HighwayLine(
            id = "L-TEST",
            code = "LINHA-999",
            name = "Doca Teste",
            dockNumber = 999,
            sectorCode = "SET-01",
            sectorName = "Outeirinhos",
            cargoProfile = "Soja",
            sectorColorHex = 0xFF1565C0,
            trucks = listOf(
                TruckSchedule(
                    id = "T-1",
                    plate = "BRA2E19",
                    fleetCode = "FRT-101",
                    carrier = "JSL",
                    configuration = "Rodotrem (74.0 t)",
                    day = 10,
                    startSlot = 16,
                    endSlot = 24,
                    dischargeCargo = "Soja",
                    returnCargo = "Vazio",
                    tonnage = 50.0
                )
            )
        )
        assertFalse(line.hasOverlap(24, 32, day = 10))
        assertFalse(line.hasOverlap(16, 24, day = 11))
        assertTrue(line.hasOverlap(20, 28, day = 10))
        assertFalse(line.hasOverlap(20, 28, day = 10, ignoreTruckId = "T-1"))

        // Agendamento via ViewModel + validação de sobreposição + exclusão
        val targetLine = vm.highwayLines.last()
        val sched = TruckSchedule(
            id = "AG-TEST-1",
            plate = "TST1A23",
            fleetCode = "FRT-999",
            carrier = "Teste Logística",
            configuration = "Bitrem (57.0 t)",
            day = 28,
            startSlot = 40,
            endSlot = 48,
            dischargeCargo = "Soja em Grãos (Exportação)",
            returnCargo = "Fertilizante NPK / Ureia",
            tonnage = 42.0
        )
        assertTrue(vm.addOrUpdateTruck(targetLine.id, sched))
        val overlapSched = sched.copy(id = "AG-TEST-2", startSlot = 44, endSlot = 52)
        assertFalse(vm.addOrUpdateTruck(targetLine.id, overlapSched))
        vm.deleteTruck(targetLine.id, "AG-TEST-1")
        assertFalse(vm.allHighwayAppointments.any { it.schedule.id == "AG-TEST-1" })

        // RF020: CRUD Caminhões
        val newTruck = RegisteredTruck("trk-99", "ABC1D23", "FRT-900", "Porto Express", "Rodotrem (74.0 t)", 74.0, "Soja", "NPK")
        assertTrue(vm.addOrUpdateRegisteredTruck(newTruck, isEdit = false))
        assertEquals(31, vm.registeredTrucks.size)
        vm.deleteRegisteredTruck("trk-99")
        assertEquals(30, vm.registeredTrucks.size)

        // RF021: CRUD Cargas Rodoviárias
        val newCargo = HighwayCargoItem("hc-99", "CAF-D", "Café em Sacas", false, "Empilhadeira", 6, 0xFF1565C0)
        assertTrue(vm.addOrUpdateHighwayCargo(newCargo, isEdit = false))
        assertEquals(12, vm.highwayCargos.size)
        vm.deleteHighwayCargo("hc-99")
        assertEquals(11, vm.highwayCargos.size)
    }

    @Test
    fun backendConfig_normalizesAndValidatesUrls() {
        assertEquals("http://10.0.2.2:8080", BackendConfig.normalizeUrl("  http://10.0.2.2:8080/  "))
        assertTrue(BackendConfig.isValidHttpUrl(BackendConfig.PRESET_WIFI))
        assertTrue(BackendConfig.isValidHttpUrl(BackendConfig.PRESET_EMULATOR))
        assertTrue(BackendConfig.isValidHttpUrl(BackendConfig.PRESET_LOCAL))
        assertFalse(BackendConfig.isValidHttpUrl("ftp://invalid"))

        BackendConfig.setBaseUrl(BackendConfig.PRESET_WIFI)
        assertEquals(BackendConfig.PRESET_WIFI, BackendConfig.getBaseUrl())
        BackendConfig.resetDefault()
        assertEquals(BackendConfig.DEFAULT_BASE_URL, BackendConfig.getBaseUrl())
    }
}
