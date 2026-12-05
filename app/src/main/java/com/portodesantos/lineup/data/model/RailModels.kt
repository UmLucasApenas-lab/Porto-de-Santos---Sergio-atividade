package com.portodesantos.lineup.data.model

import androidx.compose.ui.graphics.Color

/**
 * Status operacional de uma composição na Pera Ferroviária FIPS (RF010).
 */
enum class RailTrainStatus(
    val displayName: String,
    val color: Color
) {
    DESCARREGANDO("Descarregando", Color(0xFFE74C3C)),
    EM_PERA("Na Pera FIPS", Color(0xFFE67E22)),
    PROGRAMADO("Programado", Color(0xFF1565C0)),
    CONCLUIDO("Concluído", Color(0xFF2ECC71))
}

/**
 * Posição da Chave AMV (Aparelho de Mudança de Via) (RF011).
 */
enum class AmvPosition(val displayName: String) {
    VIA_PRINCIPAL("Via Principal (Normal)"),
    DESVIO_MOEGA("Desvio Moega (Reversa)")
}

/**
 * Status operacional de Moega Subterrânea ou Pátio/Eixo (RF011 / RF012).
 */
enum class RailFacilityStatus(
    val displayName: String,
    val color: Color
) {
    OPERANDO("Operando", Color(0xFF2ECC71)),
    DISPONIVEL("Disponível", Color(0xFF1565C0)),
    CONGESTIONADO("Congestionado", Color(0xFFE67E22)),
    MANUTENCAO("Manutenção", Color(0xFFE74C3C))
}

/**
 * Status de Locomotiva (RF013).
 */
enum class LocomotiveStatus(
    val displayName: String,
    val color: Color
) {
    ATIVA("Ativa", Color(0xFF2ECC71)),
    RESERVA("Reserva", Color(0xFF1565C0)),
    MANUTENCAO("Manutenção", Color(0xFFE74C3C))
}

/**
 * Status de inspeção de Vagão Ferroviário (RF014).
 */
enum class WagonInspectionStatus(
    val displayName: String,
    val color: Color
) {
    APROVADO("Aprovado", Color(0xFF2ECC71)),
    PENDENTE("Pendente", Color(0xFFE67E22)),
    RETIDO("Retido", Color(0xFFE74C3C))
}

/**
 * Status de chegada/trânsito de composição ferroviária (RF016).
 */
enum class RailArrivalStatus(
    val displayName: String,
    val color: Color
) {
    EM_TRANSITO("Em Trânsito", Color(0xFF1565C0)),
    PATIO("No Pátio", Color(0xFFE67E22)),
    DESCARREGANDO("Descarregando", Color(0xFFE74C3C)),
    CONCLUIDO("Concluído", Color(0xFF2ECC71))
}

/**
 * Composição ferroviária programada na Grade Horária e Topologia da Pera FIPS (RF010).
 */
data class RailPeraSlot(
    val id: String,
    val compositionCode: String,
    val locomotivePrefix: String,
    val operatorName: String,
    val cargoProduct: String,
    val wagonCount: Int,
    val timeWindow: String,
    val loopProgress: Float, // 0.0..1.0 na topologia da Pera
    val status: RailTrainStatus
)

/**
 * Moega subterrânea de descarga ferroviária (RF011).
 */
data class RailMoega(
    val id: String,
    val name: String,
    val terminalName: String,
    val cargoType: String,
    val rateTonsPerHour: Int,
    val occupancyPercent: Int,
    val status: RailFacilityStatus
)

/**
 * Chave AMV (Aparelho de Mudança de Via) comutável (RF011).
 */
data class RailAmvSwitch(
    val id: String,
    val code: String,
    val location: String,
    val targetMoegaName: String,
    val position: AmvPosition,
    val isLocked: Boolean = false
)

/**
 * Eixo ferroviário da Serra ou Pátio de Triagem (RF012).
 */
data class RailAxisOrYard(
    val id: String,
    val name: String,
    val kind: String, // "Eixo da Serra" ou "Pátio de Triagem"
    val operatorName: String,
    val occupiedTracks: Int,
    val totalTracks: Int,
    val tractionNote: String,
    val status: RailFacilityStatus
)

/**
 * Locomotiva cadastrada na malha portuária (RF013).
 */
data class RailLocomotive(
    val id: String,
    val prefix: String,
    val model: String,
    val operatorName: String,
    val horsepower: Int,
    val status: LocomotiveStatus
)

/**
 * Vagão ferroviário para inspeção (RF014) e alocação em composições (RF015).
 */
data class RailWagon(
    val id: String,
    val wagonCode: String,
    val wagonType: String,
    val capacityTons: Double,
    val inspectionStatus: WagonInspectionStatus,
    val lastInspectionDate: String,
    val assignedLocomotiveId: String? = null
)

/**
 * Programação de chegada de locomotiva/composição no Porto de Santos (RF016).
 */
data class RailArrival(
    val id: String,
    val compositionCode: String,
    val locomotivePrefix: String,
    val originAxis: String,
    val destinationFacility: String,
    val cargoProduct: String,
    val wagonCount: Int,
    val tonnage: Double,
    val etaWindow: String,
    val status: RailArrivalStatus
)
