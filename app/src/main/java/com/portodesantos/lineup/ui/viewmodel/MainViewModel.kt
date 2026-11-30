package com.portodesantos.lineup.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.portodesantos.lineup.data.local.SantosPortDefaultData
import com.portodesantos.lineup.data.model.Berth
import com.portodesantos.lineup.data.model.CargoCategory
import com.portodesantos.lineup.data.model.PortCargoCatalogItem
import com.portodesantos.lineup.data.model.RegisteredVessel
import com.portodesantos.lineup.data.model.ShipSchedule
import com.portodesantos.lineup.data.model.TideTable
import com.portodesantos.lineup.data.model.hasOverlap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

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
            val result = withContext(Dispatchers.IO) {
                val startTime = System.currentTimeMillis()
                try {
                    val endpoint = "$rawUrl/health"
                    val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 2500
                        readTimeout = 2500
                    }
                    val code = connection.responseCode
                    connection.disconnect()
                    val latency = System.currentTimeMillis() - startTime
                    if (code in 200..399) {
                        Triple(ApiConnectionStatus.CONNECTED, latency, "HTTP $code OK em ${latency}ms ($endpoint)")
                    } else {
                        Triple(ApiConnectionStatus.ERROR, latency, "Servidor respondeu HTTP $code em ${latency}ms")
                    }
                } catch (e: Exception) {
                    val latency = System.currentTimeMillis() - startTime
                    Triple(
                        ApiConnectionStatus.ERROR,
                        null,
                        "Falha de conexão (${e.javaClass.simpleName}): ${e.message ?: "Host inacessível"}"
                    )
                }
            }

            apiStatus = result.first
            apiLastLatencyMs = result.second
            apiLastTestDetail = result.third
            if (result.first == ApiConnectionStatus.CONNECTED) {
                useRemoteApi = true
            }
            feedbackMessage = result.third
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
}
