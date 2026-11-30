package com.portodesantos.lineup.data.model

/**
 * Item do catálogo de cargas movimentadas no Porto de Santos e sua prancha média diária.
 */
data class PortCargoCatalogItem(
    val productCode: String,
    val productName: String,
    val operationType: String,
    val dailyRateTon: Double,
    val category: CargoCategory
)
