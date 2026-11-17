package com.portodesantos.lineup.data.model

data class RegisteredVessel(
    val imoCode: String,
    val shipName: String,
    val vesselClass: String,
    val maxDraft: Double,
    val defaultProduct: String,
    val defaultTonnage: Double,
)
