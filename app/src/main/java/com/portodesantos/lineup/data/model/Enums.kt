package com.portodesantos.lineup.data.model

enum class CargoCategory(val label: String) {
    CONTEINERES("Contêineres"), GRANEL_SOLIDO("Granel sólido"),
    GRANEL_LIQUIDO("Granel líquido"), CARGA_GERAL("Carga geral"), VEICULOS("Veículos")
}

enum class MooringStatus(val label: String, val colorArgb: Long) {
    OPERANDO("Operando", 0xFFE74C3C), CONFIRMADO("Confirmado", 0xFF2ECC71),
    PROGRAMADO("Programado", 0xFFE67E22)
}
