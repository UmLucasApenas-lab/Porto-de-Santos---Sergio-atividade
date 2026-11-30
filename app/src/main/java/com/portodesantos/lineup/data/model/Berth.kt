package com.portodesantos.lineup.data.model

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList

/**
 * Representa um berço de atracação do Porto de Santos.
 *
 * @property id Identificador único do berço.
 * @property name Nome formatado do berço (ex.: "Berço 01 - Berço 12A").
 * @property sectorName Setor/margem portuária (ex.: "Margem Direita - Saboó").
 * @property maxDraft Calado máximo operacional em metros.
 * @property category Categoria predominante de carga atendida pelo berço.
 * @property schedules Lista reativa de atracações programadas/ativas neste berço.
 */
data class Berth(
    val id: String,
    val name: String,
    val sectorName: String,
    val maxDraft: Double,
    val category: CargoCategory,
    val schedules: SnapshotStateList<ShipSchedule> = mutableStateListOf()
)

/**
 * RN001 (Anti-Sobreposição de Berço):
 * Dois navios não podem ocupar o mesmo berço no mesmo intervalo de dias:
 * (fimA <= inicioB) || (fimB <= inicioA) indica ausência de conflito.
 *
 * @param startDay Dia inicial desejado.
 * @param endDay Dia final desejado.
 * @param shipIdIgnore ID do navio ignorado (usado na edição/movimentação do próprio navio).
 * @return true se houver sobreposição com outra atracação existente no berço.
 */
fun Berth.hasOverlap(
    startDay: Int,
    endDay: Int,
    shipIdIgnore: String? = null
): Boolean {
    return schedules.any { existing ->
        if (shipIdIgnore != null && existing.id == shipIdIgnore) {
            false
        } else {
            val noOverlap = (endDay <= existing.startDay) || (existing.endDay <= startDay)
            !noOverlap
        }
    }
}
