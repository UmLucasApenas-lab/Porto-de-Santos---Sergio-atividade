package com.portodesantos.lineup.data.model

/**
 * Leitura astronômica da tábua de marés em intervalo de 30 em 30 minutos (RF008).
 *
 * @property slotIndex Índice do intervalo no dia (0..47).
 * @property timeLabel Horário formatado ("00:00", "00:30", ..., "23:30").
 * @property heightMeters Altura prevista da maré em metros.
 * @property isCriticalLow Indica se a altura está abaixo do limite crítico operacional (< 0.35m).
 */
data class TideHalfHourReading(
    val slotIndex: Int,
    val timeLabel: String,
    val heightMeters: Double,
    val isCriticalLow: Boolean
)

/**
 * Condição diária da tábua de marés para um dia específico do mês (1..30).
 *
 * @property day Dia do mês (1 a 30).
 * @property highTideMeters Altura máxima da preamar em metros.
 * @property lowTideMeters Altura mínima da baixa-mar em metros.
 * @property isCriticalLowTide Indica se o dia possui maré baixa crítica que bloqueia atracações (RN002).
 * @property halfHourReadings Série astronômica de 48 leituras (30 em 30 minutos).
 */
data class TideDayStatus(
    val day: Int,
    val highTideMeters: Double,
    val lowTideMeters: Double,
    val isCriticalLowTide: Boolean,
    val halfHourReadings: List<TideHalfHourReading> = emptyList()
)

/**
 * Tábua de marés mensal do canal de acesso ao Porto de Santos.
 */
data class TideTable(
    val id: String,
    val monthKey: String,
    val isActive: Boolean,
    val dailyHeights: List<TideDayStatus>
)
