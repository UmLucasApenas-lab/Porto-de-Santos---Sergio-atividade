package com.portodesantos.lineup.data.local

import androidx.compose.runtime.mutableStateListOf
import com.portodesantos.lineup.data.model.Berth
import com.portodesantos.lineup.data.model.CargoCategory
import com.portodesantos.lineup.data.model.MooringStatus
import com.portodesantos.lineup.data.model.PortCargoCatalogItem
import com.portodesantos.lineup.data.model.RegisteredVessel
import com.portodesantos.lineup.data.model.ShipSchedule
import com.portodesantos.lineup.data.model.TideDayStatus
import com.portodesantos.lineup.data.model.TideHalfHourReading
import com.portodesantos.lineup.data.model.TideTable
import kotlin.math.PI
import kotlin.math.sin

/**
 * Repositório mock local com dados realistas do Porto de Santos (APS)
 * para operação 100% offline na primeira entrega do Gêmeo Digital.
 */
object SantosPortDefaultData {

    /**
     * Catálogo de 15 tipos de carga movimentados no Porto de Santos.
     */
    fun getCargoCatalog(): List<PortCargoCatalogItem> = listOf(
        PortCargoCatalogItem("CRG-001", "Soja em Grão", "Embarque", 28500.0, CargoCategory.GRANEIS_SOLIDOS_VEGETAIS),
        PortCargoCatalogItem("CRG-002", "Milho a Granel", "Embarque", 24000.0, CargoCategory.GRANEIS_SOLIDOS_VEGETAIS),
        PortCargoCatalogItem("CRG-003", "Açúcar VHP", "Embarque", 18500.0, CargoCategory.GRANEIS_SOLIDOS_VEGETAIS),
        PortCargoCatalogItem("CRG-004", "Farelo de Soja", "Embarque", 16000.0, CargoCategory.GRANEIS_SOLIDOS_VEGETAIS),
        PortCargoCatalogItem("CRG-005", "Contêineres (TEUs)", "Embarque/Descarga", 32000.0, CargoCategory.CONTEINERES),
        PortCargoCatalogItem("CRG-006", "Contêineres Refrigerados", "Embarque", 19500.0, CargoCategory.CONTEINERES),
        PortCargoCatalogItem("CRG-007", "Celulose Branqueada", "Embarque", 14500.0, CargoCategory.CARGA_GERAL),
        PortCargoCatalogItem("CRG-008", "Bobinas de Papel / Aço", "Embarque/Descarga", 11000.0, CargoCategory.CARGA_GERAL),
        PortCargoCatalogItem("CRG-009", "Fertilizantes (NPK/Ureia)", "Descarga", 15000.0, CargoCategory.GRANEIS_SOLIDOS_MINERAIS),
        PortCargoCatalogItem("CRG-010", "Sal Marinho", "Descarga", 12500.0, CargoCategory.GRANEIS_SOLIDOS_MINERAIS),
        PortCargoCatalogItem("CRG-011", "Enxofre a Granel", "Descarga", 13000.0, CargoCategory.GRANEIS_SOLIDOS_MINERAIS),
        PortCargoCatalogItem("CRG-012", "Trigo a Granel", "Descarga", 14000.0, CargoCategory.GRANEIS_SOLIDOS_VEGETAIS),
        PortCargoCatalogItem("CRG-013", "Etanol / Biocombustível", "Embarque", 21000.0, CargoCategory.GRANEIS_LIQUIDOS),
        PortCargoCatalogItem("CRG-014", "Óleo Diesel / Derivados", "Descarga", 23000.0, CargoCategory.GRANEIS_LIQUIDOS),
        PortCargoCatalogItem("CRG-015", "Veículos (Ro-Ro)", "Embarque/Descarga", 6500.0, CargoCategory.PASSAGEIROS_RORO)
    )

    /**
     * Catálogo de embarcações cadastradas com IMO, classe e calado máximo.
     */
    fun getVesselCatalog(): List<RegisteredVessel> = listOf(
        RegisteredVessel("IMO 9482104", "MSC SANTOS EXPRESS", "Post-Panamax", 14.5, "Contêineres (TEUs)", 54000.0),
        RegisteredVessel("IMO 9395412", "MAERSK LAPA", "Post-Panamax", 14.2, "Contêineres (TEUs)", 48500.0),
        RegisteredVessel("IMO 9712340", "CMA CGM GUARUJÁ", "New-Panamax", 14.8, "Contêineres Refrigerados", 42000.0),
        RegisteredVessel("IMO 9521890", "MV SERRA DO MAR", "Panamax", 13.6, "Soja em Grão", 68000.0),
        RegisteredVessel("IMO 9634011", "MV ATLÂNTICO SUL", "Kamsarmax", 14.1, "Milho a Granel", 74000.0),
        RegisteredVessel("IMO 9418723", "MV PONTAL DA PRAIA", "Handymax", 12.4, "Açúcar VHP", 46000.0),
        RegisteredVessel("IMO 9559012", "MV CAIÇARA", "Supramax", 12.9, "Farelo de Soja", 52000.0),
        RegisteredVessel("IMO 9687431", "STAR PARANÁ", "Open Hatch", 12.6, "Celulose Branqueada", 38000.0),
        RegisteredVessel("IMO 9321098", "NORDIC FERTILIZER", "Supramax", 12.8, "Fertilizantes (NPK/Ureia)", 49000.0),
        RegisteredVessel("IMO 9440129", "MT ALAMOA BAY", "MR Tanker", 12.2, "Etanol / Biocombustível", 34000.0),
        RegisteredVessel("IMO 9581120", "MT BERTIOGA", "MR Tanker", 12.5, "Óleo Diesel / Derivados", 37000.0),
        RegisteredVessel("IMO 9704412", "GRANDE SANTOS", "PCTC Ro-Ro", 10.8, "Veículos (Ro-Ro)", 14500.0),
        RegisteredVessel("IMO 9498831", "HAPAG-LLOYD ITAPEMA", "Post-Panamax", 14.4, "Contêineres (TEUs)", 51000.0),
        RegisteredVessel("IMO 9612398", "MV PORTO SEGURO", "Panamax", 13.4, "Trigo a Granel", 41000.0),
        RegisteredVessel("IMO 9377210", "MV CUBATÃO STAR", "Handysize", 11.8, "Sal Marinho", 29000.0)
    )

    /**
     * Tábuas de maré de referência (Novembro/2026 ativa por padrão, Junho/2026 e Setembro/2026).
     */
    fun getTideTables(): List<TideTable> {
        return listOf(
            buildTideTable(
                id = "TIDE-2026-11",
                monthKey = "Novembro/2026",
                isActive = true,
                criticalDays = setOf(6, 14, 21, 28),
                phaseShift = 0.0
            ),
            buildTideTable(
                id = "TIDE-2026-06",
                monthKey = "Junho/2026",
                isActive = false,
                criticalDays = setOf(4, 12, 19, 26),
                phaseShift = 1.2
            ),
            buildTideTable(
                id = "TIDE-2026-09",
                monthKey = "Setembro/2026",
                isActive = false,
                criticalDays = setOf(3, 10, 18, 25),
                phaseShift = 2.1
            )
        )
    }

    private fun buildTideTable(
        id: String,
        monthKey: String,
        isActive: Boolean,
        criticalDays: Set<Int>,
        phaseShift: Double
    ): TideTable {
        val days = (1..30).map { day ->
            val wave = sin((day / 30.0) * 4.0 * PI + phaseShift)
            val isCritical = day in criticalDays
            val lowTide = if (isCritical) {
                0.15 + ((day % 3) * 0.04)
            } else {
                0.42 + (wave + 1.0) * 0.16
            }
            val highTide = 1.18 + (wave + 1.0) * 0.22
            val meanLevel = (highTide + lowTide) / 2.0
            val amplitude = (highTide - lowTide) / 2.0
            val halfHourReadings = (0 until 48).map { slot ->
                val hour = slot / 2
                val minute = if (slot % 2 == 0) 0 else 30
                val timeLabel = "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"
                // Curva astronômica semidiurna (~12h25m por ciclo) para o Porto de Santos
                val angle = (slot / 48.0) * 4.0 * PI + phaseShift + (day * 0.35)
                val height = (meanLevel + amplitude * sin(angle)).coerceAtLeast(0.05)
                val roundedHeight = String.format("%.2f", height).replace(',', '.').toDouble()
                TideHalfHourReading(
                    slotIndex = slot,
                    timeLabel = timeLabel,
                    heightMeters = roundedHeight,
                    isCriticalLow = roundedHeight < 0.35
                )
            }
            TideDayStatus(
                day = day,
                highTideMeters = String.format("%.2f", highTide).replace(',', '.').toDouble(),
                lowTideMeters = String.format("%.2f", lowTide).replace(',', '.').toDouble(),
                isCriticalLowTide = isCritical,
                halfHourReadings = halfHourReadings
            )
        }
        return TideTable(
            id = id,
            monthKey = monthKey,
            isActive = isActive,
            dailyHeights = days
        )
    }

    /**
     * Gera os 60 berços do Porto de Santos com suas atracações iniciais distribuídas
     * sem conflito com sobreposição (RN001) ou maré baixa crítica de Novembro/2026 (RN002).
     * Dias críticos de Novembro/2026: 6, 14, 21, 28.
     */
    fun getInitialBerths(): List<Berth> {
        val sectorConfigs = listOf(
            Triple("Margem Direita - Saboó", CargoCategory.CARGA_GERAL, 13.2),
            Triple("Margem Direita - Valongo", CargoCategory.GRANEIS_SOLIDOS_MINERAIS, 12.8),
            Triple("Margem Direita - Paquetá", CargoCategory.CARGA_GERAL, 12.5),
            Triple("Margem Direita - Outeirinhos", CargoCategory.PASSAGEIROS_RORO, 11.8),
            Triple("Margem Direita - Macuco", CargoCategory.GRANEIS_SOLIDOS_VEGETAIS, 14.0),
            Triple("Margem Direita - Ponta da Praia", CargoCategory.GRANEIS_SOLIDOS_VEGETAIS, 14.5),
            Triple("Margem Direita - BTP / Alemoa", CargoCategory.CONTEINERES, 15.0),
            Triple("Margem Direita - Alamoa Líquidos", CargoCategory.GRANEIS_LIQUIDOS, 12.6),
            Triple("Margem Esquerda - Santos Brasil", CargoCategory.CONTEINERES, 15.0),
            Triple("Margem Esquerda - Conceiçãozinho", CargoCategory.GRANEIS_SOLIDOS_VEGETAIS, 14.2),
            Triple("Margem Esquerda - DP World", CargoCategory.CONTEINERES, 14.8),
            Triple("Margem Esquerda - Ilha Barnabé", CargoCategory.GRANEIS_LIQUIDOS, 12.4)
        )

        val berthCodes = listOf(
            "12A", "12B", "13", "14", "15",
            "16", "17", "18", "19", "20",
            "21", "22", "23", "24", "25",
            "26", "27", "28", "29", "30",
            "31", "32", "33", "34", "35",
            "36", "37", "38", "39", "40",
            "BTP-01", "BTP-02", "BTP-03", "ALA-01", "ALA-02",
            "ALA-03", "ALA-04", "TEV-01", "TEV-02", "TEG-01",
            "TEAG-01", "TGG-01", "SB-01", "SB-02", "SB-03",
            "SB-04", "CON-01", "CON-02", "CON-03", "CON-04",
            "DPW-01", "DPW-02", "DPW-03", "DPW-04", "BAR-01",
            "BAR-02", "BAR-03", "BAR-04", "CUT-01", "CUT-02"
        )

        val berths = berthCodes.mapIndexed { index, code ->
            val sectorIndex = (index / 5).coerceAtMost(sectorConfigs.lastIndex)
            val (sector, category, baseDraft) = sectorConfigs[sectorIndex]
            val numberFormatted = (index + 1).toString().padStart(2, '0')
            val draftVariation = ((index % 3) * 0.2)
            Berth(
                id = "BERTH-$numberFormatted",
                name = "Berço $numberFormatted - Berço $code",
                sectorName = sector,
                maxDraft = String.format("%.1f", baseDraft + draftVariation).replace(',', '.').toDouble(),
                category = category,
                schedules = mutableStateListOf()
            )
        }

        // Atracações iniciais livres dos dias críticos (6, 14, 21, 28) em Novembro/2026:
        // Lembrete: um navio [startDay, endDay] ocupa visualmente [startDay .. endDay - 1].
        val initialAssignments: Map<Int, List<ShipSchedule>> = mapOf(
            0 to listOf(
                ShipSchedule("SCH-001", "STAR PARANÁ", "IMO 9687431", "Celulose Branqueada", 38000.0, 1, 5, MooringStatus.OPERANDO, "Embarque"),
                ShipSchedule("SCH-002", "MV CAIÇARA", "IMO 9559012", "Bobinas de Papel / Aço", 22000.0, 8, 13, MooringStatus.CONFIRMADO, "Embarque"),
                ShipSchedule("SCH-003", "GRANDE SANTOS", "IMO 9704412", "Bobinas de Papel / Aço", 19500.0, 22, 27, MooringStatus.PROGRAMADO, "Descarga")
            ),
            1 to listOf(
                ShipSchedule("SCH-004", "MSC SANTOS EXPRESS", "IMO 9482104", "Contêineres (TEUs)", 54000.0, 2, 6, MooringStatus.OPERANDO, "Embarque/Descarga"),
                ShipSchedule("SCH-005", "MAERSK LAPA", "IMO 9395412", "Contêineres (TEUs)", 48500.0, 15, 20, MooringStatus.PROGRAMADO, "Embarque/Descarga")
            ),
            2 to listOf(
                ShipSchedule("SCH-006", "NORDIC FERTILIZER", "IMO 9321098", "Fertilizantes (NPK/Ureia)", 49000.0, 7, 12, MooringStatus.CONFIRMADO, "Descarga"),
                ShipSchedule("SCH-007", "MV CUBATÃO STAR", "IMO 9377210", "Sal Marinho", 29000.0, 16, 20, MooringStatus.PROGRAMADO, "Descarga")
            ),
            3 to listOf(
                ShipSchedule("SCH-008", "MV SERRA DO MAR", "IMO 9521890", "Soja em Grão", 68000.0, 1, 4, MooringStatus.OPERANDO, "Embarque"),
                ShipSchedule("SCH-009", "MV ATLÂNTICO SUL", "IMO 9634011", "Milho a Granel", 74000.0, 9, 14, MooringStatus.CONFIRMADO, "Embarque"),
                ShipSchedule("SCH-010", "MV PONTAL DA PRAIA", "IMO 9418723", "Açúcar VHP", 46000.0, 23, 28, MooringStatus.PROGRAMADO, "Embarque")
            ),
            4 to listOf(
                ShipSchedule("SCH-011", "MT ALAMOA BAY", "IMO 9440129", "Etanol / Biocombustível", 34000.0, 7, 11, MooringStatus.OPERANDO, "Embarque"),
                ShipSchedule("SCH-012", "MT BERTIOGA", "IMO 9581120", "Óleo Diesel / Derivados", 37000.0, 15, 19, MooringStatus.CONFIRMADO, "Descarga")
            ),
            6 to listOf(
                ShipSchedule("SCH-013", "NORDIC FERTILIZER", "IMO 9321098", "Enxofre a Granel", 33000.0, 2, 5, MooringStatus.CONFIRMADO, "Descarga")
            ),
            15 to listOf(
                ShipSchedule("SCH-014", "GRANDE SANTOS", "IMO 9704412", "Veículos (Ro-Ro)", 14500.0, 8, 12, MooringStatus.OPERANDO, "Embarque/Descarga")
            ),
            20 to listOf(
                ShipSchedule("SCH-015", "MV SERRA DO MAR", "IMO 9521890", "Soja em Grão", 71000.0, 7, 13, MooringStatus.CONFIRMADO, "Embarque"),
                ShipSchedule("SCH-016", "MV PORTO SEGURO", "IMO 9612398", "Trigo a Granel", 41000.0, 22, 26, MooringStatus.PROGRAMADO, "Descarga")
            ),
            25 to listOf(
                ShipSchedule("SCH-017", "MV PONTAL DA PRAIA", "IMO 9418723", "Açúcar VHP", 47500.0, 1, 5, MooringStatus.OPERANDO, "Embarque")
            ),
            30 to listOf(
                ShipSchedule("SCH-018", "CMA CGM GUARUJÁ", "IMO 9712340", "Contêineres Refrigerados", 42000.0, 7, 11, MooringStatus.OPERANDO, "Embarque"),
                ShipSchedule("SCH-019", "HAPAG-LLOYD ITAPEMA", "IMO 9498831", "Contêineres (TEUs)", 51000.0, 15, 20, MooringStatus.CONFIRMADO, "Embarque/Descarga")
            ),
            42 to listOf(
                ShipSchedule("SCH-020", "MSC SANTOS EXPRESS", "IMO 9482104", "Contêineres (TEUs)", 56000.0, 8, 13, MooringStatus.CONFIRMADO, "Embarque/Descarga")
            ),
            50 to listOf(
                ShipSchedule("SCH-021", "MAERSK LAPA", "IMO 9395412", "Contêineres (TEUs)", 49000.0, 22, 27, MooringStatus.PROGRAMADO, "Embarque/Descarga")
            )
        )

        initialAssignments.forEach { (berthIndex, list) ->
            berths.getOrNull(berthIndex)?.schedules?.addAll(list)
        }

        return berths
    }
}
