package com.portodesantos.lineup.data.model

import androidx.compose.ui.graphics.Color

/**
 * Categorias operacionais de carga do Porto de Santos (APS).
 */
enum class CargoCategory(
    val displayName: String,
    val badgeColor: Color
) {
    CONTEINERES("Contêineres", Color(0xFF1565C0)),
    GRANEIS_SOLIDOS_VEGETAIS("Granéis Vegetais", Color(0xFF2E7D32)),
    GRANEIS_SOLIDOS_MINERAIS("Granéis Minerais", Color(0xFF6D4C41)),
    GRANEIS_LIQUIDOS("Granéis Líquidos", Color(0xFF00838F)),
    CARGA_GERAL("Carga Geral / Celulose", Color(0xFF6A1B9A)),
    PASSAGEIROS_RORO("Ro-Ro / Passageiros", Color(0xFFD84315))
}

/**
 * Status da atracação conforme RN004 e RN005.
 * - OPERANDO: Vermelho (#E74C3C)
 * - PROGRAMADO: Laranja (#E67E22)
 * - CONFIRMADO: Verde (#2ECC71)
 */
enum class MooringStatus(
    val displayName: String,
    val hullStripeColor: Color
) {
    OPERANDO("Operando", Color(0xFFE74C3C)),
    PROGRAMADO("Programado", Color(0xFFE67E22)),
    CONFIRMADO("Confirmado", Color(0xFF2ECC71))
}
