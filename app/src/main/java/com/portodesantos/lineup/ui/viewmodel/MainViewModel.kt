package com.portodesantos.lineup.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.portodesantos.lineup.data.local.SantosPortDefaultData
import com.portodesantos.lineup.data.local.SantosRailDefaultData
import com.portodesantos.lineup.data.model.AmvPosition
import com.portodesantos.lineup.data.model.Berth
import com.portodesantos.lineup.data.model.CargoCategory
import com.portodesantos.lineup.data.model.PortCargoCatalogItem
import com.portodesantos.lineup.data.model.RailAmvSwitch
import com.portodesantos.lineup.data.model.RailArrival
import com.portodesantos.lineup.data.model.RailAxisOrYard
import com.portodesantos.lineup.data.model.RailFacilityStatus
import com.portodesantos.lineup.data.model.RailLocomotive
import com.portodesantos.lineup.data.model.RailMoega
import com.portodesantos.lineup.data.model.RailPeraSlot
import com.portodesantos.lineup.data.model.RailTrainStatus
import com.portodesantos.lineup.data.model.RailWagon
import com.portodesantos.lineup.data.model.RegisteredVessel
import com.portodesantos.lineup.data.model.ShipSchedule
import com.portodesantos.lineup.data.model.TideTable
import com.portodesantos.lineup.data.model.WagonInspectionStatus
import com.portodesantos.lineup.data.model.hasOverlap
import com.portodesantos.lineup.data.remote.RestConnectionTester
import kotlinx.coroutines.launch

/**
 * Representa um item consolidado de atracação para a tela de lista plana.
 */
data class ArrivalEntry(
    val berth: Berth,
    val schedule: ShipSchedule
)

/**
 * Estado da conexão REST para exibição no AppDrawer (RF001) e SettingsScreen (RF002).
 */
enum class ApiConnectionStatus(val label: String) {
    MOCK_LOCAL("Modo Local / Mock"),
    TESTING("Testando Conexão..."),
    CONNECTED("API REST Conectada"),
    ERROR("API Offline / Erro")
}

/**
 * ViewModel principal (MVVM) do Módulo Marítimo / Lineup de Navios.
 * Centraliza todo o estado reativo via SnapshotStateList e mutableStateOf (RN008).
 */
class MainViewModel : ViewModel() {

    companion object {
        const val PAGE_SIZE = 5
        const val TIMELINE_DAYS = 30
        const val DEFAULT_API_URL = "http://10.0.2.2:8080/api/v1"
    }

    val berths = mutableStateListOf<Berth>().apply {
        addAll(SantosPortDefaultData.getInitialBerths())
    }

    val tideTables = mutableStateListOf<TideTable>().apply {
        addAll(SantosPortDefaultData.getTideTables())
    }

    val vesselCatalog = mutableStateListOf<RegisteredVessel>().apply {
        addAll(SantosPortDefaultData.getVesselCatalog())
    }

    val cargoCatalog = mutableStateListOf<PortCargoCatalogItem>().apply {
        addAll(SantosPortDefaultData.getCargoCatalog())
    }

    // =========================================================================
    // Estado Reativo do Módulo Ferroviário (RF010 a RF016)
    // =========================================================================

    val peraSlots = mutableStateListOf<RailPeraSlot>().apply {
        addAll(SantosRailDefaultData.getPeraSlots())
    }

    val moegas = mutableStateListOf<RailMoega>().apply {
        addAll(SantosRailDefaultData.getMoegas())
    }

    val amvSwitches = mutableStateListOf<RailAmvSwitch>().apply {
        addAll(SantosRailDefaultData.getAmvSwitches())
    }

    val axesAndYards = mutableStateListOf<RailAxisOrYard>().apply {
        addAll(SantosRailDefaultData.getAxesAndYards())
    }

    val locomotives = mutableStateListOf<RailLocomotive>().apply {
        addAll(SantosRailDefaultData.getLocomotives())
    }

    val wagons = mutableStateListOf<RailWagon>().apply {
        addAll(SantosRailDefaultData.getWagons())
    }

    val railArrivals = mutableStateListOf<RailArrival>().apply {
        addAll(SantosRailDefaultData.getRailArrivals())
    }

    var searchQuery by mutableStateOf("")
        private set

    var selectedCategory by mutableStateOf<CargoCategory?>(null)
        private set

    var currentPage by mutableIntStateOf(1)
        private set

    var feedbackMessage by mutableStateOf<String?>(null)
        private set

    // RF001 & RF002: Estado da API REST
    var apiBaseUrl by mutableStateOf(DEFAULT_API_URL)
        private set

    var useRemoteApi by mutableStateOf(false)
        private set

    var apiStatus by mutableStateOf(ApiConnectionStatus.MOCK_LOCAL)
        private set

    var apiLastLatencyMs by mutableStateOf<Long?>(null)
        private set

    var apiLastTestDetail by mutableStateOf("Operando em modo offline com repositório local mockado.")
        private set

    /**
     * Tábua de marés atualmente ativa na timeline.
     */
    val activeTide: TideTable
        get() = tideTables.firstOrNull { it.isActive } ?: tideTables.first()

    /**
     * Lista de berços filtrada por categoria e busca textual (berço, setor, navio ou carga).
     */
    val filteredBerths: List<Berth>
        get() {
            val query = searchQuery.trim().lowercase()
            return berths.filter { berth ->
                val matchesCategory = selectedCategory == null || berth.category == selectedCategory
                val matchesQuery = if (query.isEmpty()) {
                    true
                } else {
                    berth.name.lowercase().contains(query) ||
                        berth.sectorName.lowercase().contains(query) ||
                        berth.schedules.any { ship ->
                            ship.shipName.lowercase().contains(query) ||
                                ship.cargoProduct.lowercase().contains(query) ||
                                ship.imoCode.lowercase().contains(query)
                        }
                }
                matchesCategory && matchesQuery
            }
        }

    val totalPages: Int
        get() = ((filteredBerths.size + PAGE_SIZE - 1) / PAGE_SIZE).coerceAtLeast(1)

    val pagedBerths: List<Berth>
        get() {
            val safePage = currentPage.coerceIn(1, totalPages)
            val fromIndex = (safePage - 1) * PAGE_SIZE
            val toIndex = (fromIndex + PAGE_SIZE).coerceAtMost(filteredBerths.size)
            return if (fromIndex < filteredBerths.size) {
                filteredBerths.subList(fromIndex, toIndex)
            } else {
                emptyList()
            }
        }

    // KPIs reativos (RN008)
    val filteredBerthsCount: Int
        get() = filteredBerths.size

    val totalBerthsCount: Int
        get() = berths.size

    val filteredShipsCount: Int
        get() = filteredBerths.sumOf { it.schedules.size }

    val filteredTotalTonnage: Double
        get() = filteredBerths.sumOf { berth ->
            berth.schedules.sumOf { it.tonnage }
        }

    /**
     * Lista consolidada de todas as atracações ordenadas por dia de início e nome do berço.
     */
    val allArrivals: List<ArrivalEntry>
        get() = berths.flatMap { berth ->
            berth.schedules.map { schedule -> ArrivalEntry(berth, schedule) }
        }.sortedWith(compareBy({ it.schedule.startDay }, { it.berth.name }))

    fun updateSearchQuery(query: String) {
        searchQuery = query
        currentPage = 1
    }

    fun selectCategory(category: CargoCategory?) {
        selectedCategory = if (selectedCategory == category) null else category
        currentPage = 1
    }

    fun goToPage(page: Int) {
        currentPage = page.coerceIn(1, totalPages)
    }

    fun nextPage() {
        if (currentPage < totalPages) currentPage++
    }

    fun previousPage() {
        if (currentPage > 1) currentPage--
    }

    fun selectTideTable(tideId: String) {
        for (i in tideTables.indices) {
            val current = tideTables[i]
            tideTables[i] = current.copy(isActive = current.id == tideId)
        }
        feedbackMessage = "Tábua de marés alterada para ${activeTide.monthKey}"
    }

    fun consumeFeedbackMessage() {
        feedbackMessage = null
    }

    fun showMessage(message: String) {
        feedbackMessage = message
    }

    // =========================================================================
    // RF001 & RF002: Configuração Dinâmica de Endereço REST e Teste de Conexão
    // =========================================================================

    fun updateApiBaseUrl(url: String) {
        apiBaseUrl = url
    }

    fun resetDefaultApiUrl() {
        apiBaseUrl = DEFAULT_API_URL
        feedbackMessage = "Endereço REST restaurado para o padrão."
    }

    fun toggleRemoteApi(enabled: Boolean) {
        useRemoteApi = enabled
        if (!enabled) {
            apiStatus = ApiConnectionStatus.MOCK_LOCAL
            apiLastLatencyMs = null
            apiLastTestDetail = "Operando em modo offline com repositório local mockado."
            feedbackMessage = "Modo Local / Mock ativado."
        } else {
            testApiConnection()
        }
    }

    fun testApiConnection() {
        val rawUrl = apiBaseUrl.trim().trimEnd('/')
        if (!rawUrl.startsWith("http://") && !rawUrl.startsWith("https://")) {
            apiStatus = ApiConnectionStatus.ERROR
            apiLastLatencyMs = null
            apiLastTestDetail = "URL inválida: utilize prefixo http:// ou https://"
            feedbackMessage = apiLastTestDetail
            return
        }

        apiStatus = ApiConnectionStatus.TESTING
        apiLastTestDetail = "Verificando disponibilidade de $rawUrl..."

        viewModelScope.launch {
            val result = RestConnectionTester.checkHealth(rawUrl)
            apiStatus = result.status
            apiLastLatencyMs = result.latencyMs
            apiLastTestDetail = result.detail
            if (result.status == ApiConnectionStatus.CONNECTED) {
                useRemoteApi = true
            }
            feedbackMessage = result.detail
        }
    }

    // =========================================================================
    // RN001 & RN002: Validação e Operações de Lineup (RF003 / RF004 / RF009)
    // =========================================================================

    fun getCriticalLowTideDaysInRange(startDay: Int, endDay: Int): List<Int> {
        val occupiedDays = if (endDay > startDay) startDay until endDay else startDay..startDay
        return activeTide.dailyHeights
            .filter { it.isCriticalLowTide && it.day in occupiedDays }
            .map { it.day }
    }

    fun validateSchedule(
        berth: Berth,
        startDay: Int,
        endDay: Int,
        ignoreShipId: String? = null
    ): String? {
        if (startDay < 1 || endDay > TIMELINE_DAYS + 1 || startDay >= endDay) {
            return "Intervalo inválido: o dia inicial deve ser menor que o dia final dentro da janela de 30 dias."
        }

        val blockedDays = getCriticalLowTideDaysInRange(startDay, endDay)
        if (blockedDays.isNotEmpty()) {
            val daysLabel = blockedDays.joinToString(", ") { it.toString().padStart(2, '0') }
            return "Bloqueio (RN002): Maré baixa crítica no(s) dia(s) $daysLabel (${activeTide.monthKey})."
        }

        if (berth.hasOverlap(startDay, endDay, shipIdIgnore = ignoreShipId)) {
            return "Conflito (RN001): ${berth.name} já possui navio programado neste intervalo."
        }

        return null
    }

    fun addOrUpdateShip(
        targetBerthId: String,
        schedule: ShipSchedule,
        originalBerthId: String? = null
    ): Boolean {
        val targetBerth = berths.firstOrNull { it.id == targetBerthId } ?: return false
        val ignoreId = if (originalBerthId != null) schedule.id else null

        val error = validateSchedule(
            berth = targetBerth,
            startDay = schedule.startDay,
            endDay = schedule.endDay,
            ignoreShipId = ignoreId
        )
        if (error != null) {
            feedbackMessage = error
            return false
        }

        if (originalBerthId != null && originalBerthId != targetBerthId) {
            berths.firstOrNull { it.id == originalBerthId }
                ?.schedules
                ?.removeAll { it.id == schedule.id }
            targetBerth.schedules.add(schedule)
        } else {
            val existingIndex = targetBerth.schedules.indexOfFirst { it.id == schedule.id }
            if (existingIndex >= 0) {
                targetBerth.schedules[existingIndex] = schedule
            } else {
                targetBerth.schedules.add(schedule)
            }
        }

        feedbackMessage = if (originalBerthId != null) {
            "Atracação de ${schedule.shipName} atualizada."
        } else {
            "Navio ${schedule.shipName} atracado em ${targetBerth.name}."
        }
        return true
    }

    fun moveOrResizeShip(
        berthId: String,
        shipId: String,
        newStartDay: Int,
        newEndDay: Int
    ): Boolean {
        val berth = berths.firstOrNull { it.id == berthId } ?: return false
        val index = berth.schedules.indexOfFirst { it.id == shipId }
        if (index < 0) return false

        val current = berth.schedules[index]
        if (current.startDay == newStartDay && current.endDay == newEndDay) {
            return true
        }

        val error = validateSchedule(
            berth = berth,
            startDay = newStartDay,
            endDay = newEndDay,
            ignoreShipId = shipId
        )
        if (error != null) {
            feedbackMessage = error
            return false
        }

        berth.schedules[index] = current.copy(
            startDay = newStartDay,
            endDay = newEndDay
        )
        return true
    }

    fun deleteShip(berthId: String, shipId: String) {
        val berth = berths.firstOrNull { it.id == berthId } ?: return
        val removed = berth.schedules.firstOrNull { it.id == shipId }
        berth.schedules.removeAll { it.id == shipId }
        if (removed != null) {
            feedbackMessage = "Atracação de ${removed.shipName} removida."
        }
    }

    // =========================================================================
    // RF005: Cadastro e Gestão dos Berços Portuários
    // =========================================================================

    fun addOrUpdateBerth(berth: Berth, isEdit: Boolean): Boolean {
        val existingIndex = berths.indexOfFirst { it.id == berth.id }
        if (isEdit && existingIndex >= 0) {
            val existingSchedules = berths[existingIndex].schedules
            berths[existingIndex] = berth.copy(schedules = existingSchedules)
            feedbackMessage = "${berth.name} atualizado."
            return true
        }
        if (!isEdit) {
            berths.add(0, berth)
            feedbackMessage = "${berth.name} cadastrado."
            return true
        }
        return false
    }

    fun deleteBerth(berthId: String): Boolean {
        val berth = berths.firstOrNull { it.id == berthId } ?: return false
        if (berth.schedules.isNotEmpty()) {
            feedbackMessage = "Não é possível excluir ${berth.name}: existem ${berth.schedules.size} atracação(ões) vinculada(s)."
            return false
        }
        berths.removeAll { it.id == berthId }
        currentPage = currentPage.coerceIn(1, totalPages)
        feedbackMessage = "${berth.name} removido."
        return true
    }

    // =========================================================================
    // RF006: Catálogo de Cargas Portuárias
    // =========================================================================

    fun addOrUpdateCargo(item: PortCargoCatalogItem, originalCode: String? = null): Boolean {
        val normalizedCode = item.productCode.trim()
        val conflict = cargoCatalog.any {
            it.productCode.equals(normalizedCode, ignoreCase = true) &&
                !it.productCode.equals(originalCode, ignoreCase = true)
        }
        if (conflict) {
            feedbackMessage = "Já existe uma carga com o código $normalizedCode."
            return false
        }
        val index = if (originalCode != null) {
            cargoCatalog.indexOfFirst { it.productCode == originalCode }
        } else {
            -1
        }
        if (index >= 0) {
            cargoCatalog[index] = item
            feedbackMessage = "Carga ${item.productName} atualizada."
        } else {
            cargoCatalog.add(0, item)
            feedbackMessage = "Carga ${item.productName} cadastrada."
        }
        return true
    }

    fun deleteCargo(productCode: String) {
        val removed = cargoCatalog.firstOrNull { it.productCode == productCode }
        cargoCatalog.removeAll { it.productCode == productCode }
        if (removed != null) {
            feedbackMessage = "Carga ${removed.productName} removida."
        }
    }

    // =========================================================================
    // RF007: Catálogo de Navios Mercantes e Códigos IMO
    // =========================================================================

    fun addOrUpdateVessel(vessel: RegisteredVessel, originalImo: String? = null): Boolean {
        val normalizedImo = vessel.imoCode.trim()
        val conflict = vesselCatalog.any {
            it.imoCode.equals(normalizedImo, ignoreCase = true) &&
                !it.imoCode.equals(originalImo, ignoreCase = true)
        }
        if (conflict) {
            feedbackMessage = "Já existe um navio cadastrado com $normalizedImo."
            return false
        }
        val index = if (originalImo != null) {
            vesselCatalog.indexOfFirst { it.imoCode == originalImo }
        } else {
            -1
        }
        if (index >= 0) {
            vesselCatalog[index] = vessel
            feedbackMessage = "Navio ${vessel.shipName} atualizado."
        } else {
            vesselCatalog.add(0, vessel)
            feedbackMessage = "Navio ${vessel.shipName} cadastrado."
        }
        return true
    }

    fun deleteVessel(imoCode: String) {
        val removed = vesselCatalog.firstOrNull { it.imoCode == imoCode }
        vesselCatalog.removeAll { it.imoCode == imoCode }
        if (removed != null) {
            feedbackMessage = "Navio ${removed.shipName} removido do catálogo."
        }
    }

    // =========================================================================
    // RF010: Topologia da Pera Ferroviária FIPS e Grade Horária
    // =========================================================================

    fun advancePeraSlotStatus(slotId: String) {
        val idx = peraSlots.indexOfFirst { it.id == slotId }
        if (idx < 0) return
        val current = peraSlots[idx]
        val nextStatus = when (current.status) {
            RailTrainStatus.PROGRAMADO -> RailTrainStatus.EM_PERA
            RailTrainStatus.EM_PERA -> RailTrainStatus.DESCARREGANDO
            RailTrainStatus.DESCARREGANDO -> RailTrainStatus.CONCLUIDO
            RailTrainStatus.CONCLUIDO -> RailTrainStatus.PROGRAMADO
        }
        val nextProgress = when (nextStatus) {
            RailTrainStatus.PROGRAMADO -> 0.85f
            RailTrainStatus.EM_PERA -> 0.50f
            RailTrainStatus.DESCARREGANDO -> 0.25f
            RailTrainStatus.CONCLUIDO -> 0.05f
        }
        peraSlots[idx] = current.copy(status = nextStatus, loopProgress = nextProgress)
        feedbackMessage = "${current.compositionCode} agora está: ${nextStatus.displayName}."
    }

    fun addPeraSlot(slot: RailPeraSlot) {
        peraSlots.add(0, slot)
        feedbackMessage = "Composição ${slot.compositionCode} adicionada à Grade da Pera FIPS."
    }

    // =========================================================================
    // RF011: Moegas Subterrâneas e Comutação de Chaves AMV
    // =========================================================================

    fun toggleAmvSwitch(switchId: String): Boolean {
        val idx = amvSwitches.indexOfFirst { it.id == switchId }
        if (idx < 0) return false
        val current = amvSwitches[idx]
        if (current.isLocked) {
            feedbackMessage = "Bloqueio de Segurança: ${current.code} está travada para manutenção."
            return false
        }
        val nextPos = if (current.position == AmvPosition.VIA_PRINCIPAL) {
            AmvPosition.DESVIO_MOEGA
        } else {
            AmvPosition.VIA_PRINCIPAL
        }
        amvSwitches[idx] = current.copy(position = nextPos)
        feedbackMessage = "${current.code} comutada para ${nextPos.displayName}."
        return true
    }

    fun cycleMoegaStatus(moegaId: String) {
        val idx = moegas.indexOfFirst { it.id == moegaId }
        if (idx < 0) return
        val current = moegas[idx]
        val next = when (current.status) {
            RailFacilityStatus.DISPONIVEL -> RailFacilityStatus.OPERANDO
            RailFacilityStatus.OPERANDO -> RailFacilityStatus.CONGESTIONADO
            RailFacilityStatus.CONGESTIONADO -> RailFacilityStatus.MANUTENCAO
            RailFacilityStatus.MANUTENCAO -> RailFacilityStatus.DISPONIVEL
        }
        moegas[idx] = current.copy(status = next)
        feedbackMessage = "${current.name}: ${next.displayName}."
    }

    // =========================================================================
    // RF012: Eixos Ferroviários da Serra e Pátios de Triagem
    // =========================================================================

    fun updateAxisOccupiedTracks(axisId: String, delta: Int) {
        val idx = axesAndYards.indexOfFirst { it.id == axisId }
        if (idx < 0) return
        val current = axesAndYards[idx]
        val updated = (current.occupiedTracks + delta).coerceIn(0, current.totalTracks)
        axesAndYards[idx] = current.copy(occupiedTracks = updated)
    }

    fun addOrUpdateAxisOrYard(item: RailAxisOrYard, isEdit: Boolean): Boolean {
        val idx = axesAndYards.indexOfFirst { it.id == item.id }
        if (isEdit && idx >= 0) {
            axesAndYards[idx] = item
            feedbackMessage = "${item.name} atualizado."
            return true
        }
        axesAndYards.add(0, item)
        feedbackMessage = "${item.name} cadastrado."
        return true
    }

    // =========================================================================
    // RF013: Cadastro e Gestão de Locomotivas
    // =========================================================================

    fun addOrUpdateLocomotive(loco: RailLocomotive, isEdit: Boolean): Boolean {
        val conflict = locomotives.any {
            it.prefix.equals(loco.prefix.trim(), ignoreCase = true) && it.id != loco.id
        }
        if (conflict) {
            feedbackMessage = "Já existe locomotiva com o prefixo ${loco.prefix}."
            return false
        }
        val idx = locomotives.indexOfFirst { it.id == loco.id }
        if (isEdit && idx >= 0) {
            locomotives[idx] = loco
            feedbackMessage = "Locomotiva ${loco.prefix} atualizada."
        } else {
            locomotives.add(0, loco)
            feedbackMessage = "Locomotiva ${loco.prefix} cadastrada."
        }
        return true
    }

    fun deleteLocomotive(locoId: String) {
        val removed = locomotives.firstOrNull { it.id == locoId }
        // Desaloca vagões vinculados à locomotiva removida
        for (i in wagons.indices) {
            if (wagons[i].assignedLocomotiveId == locoId) {
                wagons[i] = wagons[i].copy(assignedLocomotiveId = null)
            }
        }
        locomotives.removeAll { it.id == locoId }
        if (removed != null) {
            feedbackMessage = "Locomotiva ${removed.prefix} removida."
        }
    }

    // =========================================================================
    // RF014 & RF015: Inspeção, Cadastro e Alocação de Vagões
    // =========================================================================

    fun addOrUpdateWagon(wagon: RailWagon, isEdit: Boolean): Boolean {
        val conflict = wagons.any {
            it.wagonCode.equals(wagon.wagonCode.trim(), ignoreCase = true) && it.id != wagon.id
        }
        if (conflict) {
            feedbackMessage = "Já existe vagão cadastrado com código ${wagon.wagonCode}."
            return false
        }
        val idx = wagons.indexOfFirst { it.id == wagon.id }
        if (isEdit && idx >= 0) {
            wagons[idx] = wagon
            feedbackMessage = "Vagão ${wagon.wagonCode} atualizado."
        } else {
            wagons.add(0, wagon)
            feedbackMessage = "Vagão ${wagon.wagonCode} cadastrado."
        }
        return true
    }

    fun deleteWagon(wagonId: String) {
        val removed = wagons.firstOrNull { it.id == wagonId }
        wagons.removeAll { it.id == wagonId }
        if (removed != null) {
            feedbackMessage = "Vagão ${removed.wagonCode} removido."
        }
    }

    fun toggleWagonAllocation(wagonId: String, targetLocomotiveId: String): Boolean {
        val idx = wagons.indexOfFirst { it.id == wagonId }
        if (idx < 0) return false
        val current = wagons[idx]
        if (current.assignedLocomotiveId == targetLocomotiveId) {
            wagons[idx] = current.copy(assignedLocomotiveId = null)
            feedbackMessage = "Vagão ${current.wagonCode} desalocado da composição."
            return true
        }
        if (current.inspectionStatus == WagonInspectionStatus.RETIDO) {
            feedbackMessage = "Bloqueio (RF014/RF015): Vagão ${current.wagonCode} está RETIDO na inspeção."
            return false
        }
        wagons[idx] = current.copy(assignedLocomotiveId = targetLocomotiveId)
        val locoPrefix = locomotives.firstOrNull { it.id == targetLocomotiveId }?.prefix ?: targetLocomotiveId
        feedbackMessage = "Vagão ${current.wagonCode} alocado em $locoPrefix."
        return true
    }

    // =========================================================================
    // RF016: Programação de Chegada de Locomotivas
    // =========================================================================

    fun addOrUpdateRailArrival(arrival: RailArrival, isEdit: Boolean): Boolean {
        val idx = railArrivals.indexOfFirst { it.id == arrival.id }
        if (isEdit && idx >= 0) {
            railArrivals[idx] = arrival
            feedbackMessage = "Chegada ${arrival.compositionCode} atualizada."
        } else {
            railArrivals.add(0, arrival)
            feedbackMessage = "Chegada ${arrival.compositionCode} programada."
        }
        return true
    }

    fun deleteRailArrival(arrivalId: String) {
        val removed = railArrivals.firstOrNull { it.id == arrivalId }
        railArrivals.removeAll { it.id == arrivalId }
        if (removed != null) {
            feedbackMessage = "Chegada ${removed.compositionCode} removida."
        }
    }
}
