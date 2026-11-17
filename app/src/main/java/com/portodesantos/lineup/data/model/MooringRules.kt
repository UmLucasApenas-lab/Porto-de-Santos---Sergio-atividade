package com.portodesantos.lineup.data.model

/** Única validação para criação, edição, transferência, arraste e redimensionamento. */
object MooringRules {
    fun validate(berth: Berth, ship: ShipSchedule, tide: TideTable, vessel: RegisteredVessel?): String? = when {
        ship.shipName.isBlank() -> "Informe o nome do navio."
        vessel == null -> "Selecione um navio cadastrado."
        !ship.tonnage.isFinite() || ship.tonnage <= 0 -> "Informe um volume positivo e finito."
        ship.startDay !in 1..30 || ship.endDay !in 2..31 || ship.startDay >= ship.endDay ->
            "Use início de 1 a 30 e liberação de 2 a 31, após o início."
        berth.hasOverlap(ship.startDay, ship.endDay, ship.id) -> "RN001: o intervalo já está ocupado neste berço."
        tide.blocks(ship.startDay, ship.endDay) -> "RN002: o intervalo contém dia de maré baixa crítica."
        vessel.maxDraft > berth.maxDraft -> "O calado do navio excede o limite do berço."
        else -> null
    }
}
