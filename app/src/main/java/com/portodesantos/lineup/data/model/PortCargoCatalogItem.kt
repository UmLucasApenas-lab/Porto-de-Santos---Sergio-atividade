package com.portodesantos.lineup.data.model

data class PortCargoCatalogItem(
    val productCode: String,
    val productName: String,
    val operationType: String,
    val dailyRateTon: Double,
    val category: CargoCategory,
)
