package com.portodesantos.lineup.data.model

/**
 * Representa uma atracação (janela de ocupação de berço) na timeline de 30 dias.
 *
 * @property id Identificador único da programação.
 * @property shipName Nome da embarcação.
 * @property imoCode Código IMO da embarcação.
 * @property cargoProduct Produto/carga movimentada.
 * @property tonnage Volume previsto em toneladas.
 * @property startDay Dia inicial de ocupação (1..29).
 * @property endDay Dia final/saída da ocupação (startDay + 1..31).
 * @property status Status operacional da atracação (RN004/RN005).
 * @property operationType Tipo de operação (Embarque ou Descarga).
 */
data class ShipSchedule(
    val id: String,
    val shipName: String,
    val imoCode: String,
    val cargoProduct: String,
    val tonnage: Double,
    val startDay: Int,
    val endDay: Int,
    val status: MooringStatus,
    val operationType: String = "Embarque"
) {
    val durationDays: Int
        get() = (endDay - startDay).coerceAtLeast(1)
}
