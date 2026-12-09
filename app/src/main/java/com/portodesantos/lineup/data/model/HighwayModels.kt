package com.portodesantos.lineup.data.model

/**
 * Status operacional de um agendamento rodoviário (RF017 / RF022).
 */
enum class TruckAppointmentStatus(val label: String, val colorHex: Long) {
    AGENDADO("Agendado", 0xFF1565C0),
    NO_ECOPATIO("No Ecopátio", 0xFFEF6C00),
    EM_DESCARGA("Em Operação", 0xFF2E7D32),
    CONCLUIDO("Concluído", 0xFF546E7A)
}

/**
 * Utilitários da grade temporal rodoviária: 24h divididas em 96 slots de 15 minutos (RN016).
 */
object HighwayTimeUtils {
    const val SLOTS_PER_DAY = 96
    const val MINUTES_PER_SLOT = 15
    const val DAYS_IN_MONTH = 30
    const val DOCKS_PER_PAGE = 5

    fun slotToTimeLabel(slot: Int): String {
        val clamped = slot.coerceIn(0, SLOTS_PER_DAY)
        val totalMinutes = clamped * MINUTES_PER_SLOT
        val hour = totalMinutes / 60
        val minute = totalMinutes % 60
        return "%02d:%02d".format(hour, minute)
    }

    fun slotsToDurationLabel(slotCount: Int): String {
        val safeSlots = slotCount.coerceAtLeast(1)
        val totalMinutes = safeSlots * MINUTES_PER_SLOT
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return if (minutes == 0) "${hours}h00" else "%dh%02d".format(hours, minutes)
    }
}

/**
 * Agendamento de caminhão/carreta em uma doca rodoviária (RF017 / RF022 / RN016 / RN017).
 * [startSlot] em 0..95 e [endSlot] em 1..96 (cada slot = 15 minutos).
 */
data class TruckSchedule(
    val id: String,
    val plate: String,
    val fleetCode: String,
    val carrier: String,
    val configuration: String,
    val day: Int,
    val startSlot: Int,
    val endSlot: Int,
    val dischargeCargo: String,
    val returnCargo: String,
    val tonnage: Double,
    val status: TruckAppointmentStatus = TruckAppointmentStatus.AGENDADO,
    val colorHex: Long = 0xFF1565C0
) {
    val slotCount: Int
        get() = (endSlot - startSlot).coerceAtLeast(1)

    val timeWindowLabel: String
        get() = "${HighwayTimeUtils.slotToTimeLabel(startSlot)} – ${HighwayTimeUtils.slotToTimeLabel(endSlot)}"

    val durationLabel: String
        get() = HighwayTimeUtils.slotsToDurationLabel(slotCount)
}

/**
 * Doca / Linha física de atendimento rodoviário — 180 unidades (LINHA-001 a LINHA-180) (RF017 / RF018).
 */
data class HighwayLine(
    val id: String,
    val code: String,
    val name: String,
    val dockNumber: Int,
    val sectorCode: String,
    val sectorName: String,
    val cargoProfile: String,
    val sectorColorHex: Long,
    val trucks: List<TruckSchedule> = emptyList()
) {
    /**
     * RN017: Impede sobreposição de janelas de 15 minutos na mesma doca e mesmo dia.
     */
    fun hasOverlap(
        startSlot: Int,
        endSlot: Int,
        day: Int,
        ignoreTruckId: String? = null
    ): Boolean {
        return trucks.any { existing ->
            existing.day == day &&
                existing.id != ignoreTruckId &&
                startSlot < existing.endSlot &&
                endSlot > existing.startSlot
        }
    }
}

/**
 * Setor rodoviário do Porto de Santos ou Ecopátio Regulador (RF019).
 */
data class HighwaySector(
    val id: String,
    val code: String,
    val name: String,
    val accessHighway: String,
    val dockRangeLabel: String,
    val totalDocks: Int,
    val operationalStatus: String,
    val colorHex: Long,
    val description: String,
    val isEcopatio: Boolean = false
)

/**
 * Cadastro de caminhão / frota rodoviária (RF020 / RN019).
 */
data class RegisteredTruck(
    val id: String,
    val plate: String,
    val fleetCode: String,
    val carrier: String,
    val configuration: String,
    val pbtcTons: Double,
    val defaultDischargeCargo: String,
    val defaultReturnCargo: String
)

/**
 * Catálogo de perfis de carga rodoviária com distinção Descarga (↓) vs Retorno (↑) (RF021 / RN018).
 */
data class HighwayCargoItem(
    val id: String,
    val code: String,
    val name: String,
    val isReturn: Boolean,
    val equipment: String,
    val dwellTimeSlots: Int,
    val colorHex: Long
) {
    val flowTag: String
        get() = if (isReturn) "↑ Retorno" else "↓ Descarga"

    val dwellTimeLabel: String
        get() = "${HighwayTimeUtils.slotsToDurationLabel(dwellTimeSlots)} ($dwellTimeSlots slots)"
}

/**
 * Visão consolidada de um agendamento rodoviário associado à sua doca (RF022).
 */
data class HighwayAppointmentEntry(
    val lineId: String,
    val lineCode: String,
    val lineName: String,
    val sectorCode: String,
    val sectorName: String,
    val schedule: TruckSchedule
)
