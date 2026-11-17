package com.portodesantos.lineup.data.model

/** Intervalo semiaberto: startDay é ocupado; endDay é a liberação (até 31). */
data class ShipSchedule(
    val id: String,
    val shipName: String,
    val imoCode: String,
    val cargoProduct: String,
    val tonnage: Double,
    val startDay: Int,
    val endDay: Int,
    val status: MooringStatus,
)
