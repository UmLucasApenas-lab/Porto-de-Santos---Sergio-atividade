package com.portodesantos.lineup.data.model

/**
 * Embarcação cadastrada no catálogo da Autoridade Portuária de Santos (APS).
 */
data class RegisteredVessel(
    val imoCode: String,
    val shipName: String,
    val vesselClass: String,
    val maxDraft: Double,
    val defaultProduct: String,
    val defaultTonnage: Double
)
