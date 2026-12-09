package com.portodesantos.lineup.data.local

import com.portodesantos.lineup.data.model.HighwayCargoItem
import com.portodesantos.lineup.data.model.HighwayLine
import com.portodesantos.lineup.data.model.HighwaySector
import com.portodesantos.lineup.data.model.RegisteredTruck
import com.portodesantos.lineup.data.model.TruckAppointmentStatus
import com.portodesantos.lineup.data.model.TruckSchedule

/**
 * Massa de dados padrão do Módulo Rodoviário do Porto de Santos (RF017-RF022):
 * - 6 setores rodoviários + Ecopátio Regulador Cubatão/Imigrantes (ECO-01)
 * - 180 docas físicas (LINHA-001 a LINHA-180, 30 docas por setor)
 * - 30 caminhões/frotas com placas Mercosul e PBTC
 * - 11 perfis de carga (↓ Descarga e ↑ Retorno) com tempo padrão em slots de 15 min
 * - Agendamentos iniciais sem sobreposição distribuídos nos dias 1..30
 */
object SantosHighwayDefaultData {

    fun defaultSectors(): List<HighwaySector> = listOf(
        HighwaySector(
            id = "sec-01",
            code = "SET-01",
            name = "Outeirinhos • T39 / TES",
            accessHighway = "Rod. Anchieta (SP-150) → Av. Perimetral",
            dockRangeLabel = "LINHA-001 a LINHA-030",
            totalDocks = 30,
            operationalStatus = "Operação Normal",
            colorHex = 0xFF1565C0,
            description = "Corredor de grãos vegetais (soja, milho, farelo) com tombadores hidráulicos."
        ),
        HighwaySector(
            id = "sec-02",
            code = "SET-02",
            name = "Macuco / Ponta da Praia",
            accessHighway = "Rod. Imigrantes (SP-160) → Av. Mário Covas",
            dockRangeLabel = "LINHA-031 a LINHA-060",
            totalDocks = 30,
            operationalStatus = "Fluxo Intenso",
            colorHex = 0xFF2E7D32,
            description = "Terminais açucareiros e granéis sólidos de exportação (Rumo / Copersucar)."
        ),
        HighwaySector(
            id = "sec-03",
            code = "SET-03",
            name = "Alemoa • Químicos / Tanques",
            accessHighway = "Rod. Anchieta (SP-150) → Viaduto Alemoa",
            dockRangeLabel = "LINHA-061 a LINHA-090",
            totalDocks = 30,
            operationalStatus = "Operação Normal",
            colorHex = 0xFFC62828,
            description = "Granéis líquidos, combustíveis, etanol, soda cáustica e químicos perigosos."
        ),
        HighwaySector(
            id = "sec-04",
            code = "SET-04",
            name = "Saboó / Valongo • BTP / Ecoporto",
            accessHighway = "Rod. Anchieta (SP-150) → Gate Saboó",
            dockRangeLabel = "LINHA-091 a LINHA-120",
            totalDocks = 30,
            operationalStatus = "Operação Normal",
            colorHex = 0xFF00695C,
            description = "Movimentação de contêineres 20'/40' reefers e secos com gates OCR."
        ),
        HighwaySector(
            id = "sec-05",
            code = "SET-05",
            name = "Outeirinhos • Celulose T14 / T15",
            accessHighway = "Rod. Imigrantes (SP-160) → Perimetral Direita",
            dockRangeLabel = "LINHA-121 a LINHA-150",
            totalDocks = 30,
            operationalStatus = "Operação Normal",
            colorHex = 0xFF6A1B9A,
            description = "Descarga de fardos de celulose branqueada e carga geral paletizada."
        ),
        HighwaySector(
            id = "sec-06",
            code = "SET-06",
            name = "Margem Esquerda • Guarujá / TGG",
            accessHighway = "Rod. Cônego Domênico Rangoni (SP-055)",
            dockRangeLabel = "LINHA-151 a LINHA-180",
            totalDocks = 30,
            operationalStatus = "Fluxo Controlado",
            colorHex = 0xFFEF6C00,
            description = "Terminais da Margem Esquerda (TGG, Santos Brasil, DP World) e fertilizantes."
        ),
        HighwaySector(
            id = "eco-01",
            code = "ECO-01",
            name = "Ecopátio Regulador Cubatão / Imigrantes",
            accessHighway = "Rod. Imigrantes (SP-160) km 55 / Cônego Rangoni",
            dockRangeLabel = "Triagem Pré-Gate (1.200 vagas)",
            totalDocks = 0,
            operationalStatus = "Triagem Ativa",
            colorHex = 0xFF37474F,
            description = "Pátio regulador de agendamento obrigatório para evitar filas na Serra do Mar.",
            isEcopatio = true
        )
    )

    fun defaultCargos(): List<HighwayCargoItem> = listOf(
        HighwayCargoItem("hc-01", "SOJA-D", "Soja em Grãos (Exportação)", false, "Tombador Hidráulico", 8, 0xFF2E7D32),
        HighwayCargoItem("hc-02", "MILHO-D", "Milho Granel", false, "Tombador / Moega", 8, 0xFF558B2F),
        HighwayCargoItem("hc-03", "ACUCAR-D", "Açúcar VHP Granel", false, "Moega Subterrânea", 6, 0xFF1565C0),
        HighwayCargoItem("hc-04", "CELUL-D", "Celulose Branqueada (Fardos)", false, "Empilhadeira Clamp", 10, 0xFF6A1B9A),
        HighwayCargoItem("hc-05", "CONT-D", "Contêiner 40' Cheio (Exportação)", false, "RTG / Reach Stacker", 4, 0xFF00695C),
        HighwayCargoItem("hc-06", "ETANOL-D", "Etanol Anidro / Hidratado", false, "Braço de Carregamento", 6, 0xFFC62828),
        HighwayCargoItem("hc-07", "FARELO-D", "Farelo de Soja", false, "Moega Rodoviária", 8, 0xFF0277BD),
        HighwayCargoItem("hc-08", "FERT-R", "Fertilizante NPK / Ureia", true, "Pá Carregadeira / Tulha", 12, 0xFFEF6C00),
        HighwayCargoItem("hc-09", "CONT-R", "Contêiner 40' Importação", true, "RTG / Reach Stacker", 4, 0xFFE65100),
        HighwayCargoItem("hc-10", "SAL-R", "Sal Marinho / Trigo Importado", true, "Moega de Expedição", 10, 0xFFD84315),
        HighwayCargoItem("hc-11", "VAZIO-R", "Retorno Vazio / Sem Carga", true, "Gate de Saída Livre", 2, 0xFF546E7A)
    )

    fun defaultRegisteredTrucks(): List<RegisteredTruck> {
        val carriers = listOf(
            "JSL Logística", "Rumo Rodoviário", "Transmagnabosco", "Amaggi Transportes",
            "Tora Transportes", "Tegma Gestão Logística", "Coopercarga", "Rodonaves Portuária",
            "Transzero", "VLI Multimodal"
        )
        val configs = listOf(
            "Rodotrem (74.0 t)" to 74.0,
            "Bitrem (57.0 t)" to 57.0,
            "Carreta LS (45.0 t)" to 45.0,
            "Bitrem Tanque (57.0 t)" to 57.0,
            "Porta-Contêiner (48.5 t)" to 48.5
        )
        val dischargeCargos = listOf(
            "Soja em Grãos (Exportação)",
            "Açúcar VHP Granel",
            "Etanol Anidro / Hidratado",
            "Contêiner 40' Cheio (Exportação)",
            "Celulose Branqueada (Fardos)",
            "Milho Granel"
        )
        val returnCargos = listOf(
            "Fertilizante NPK / Ureia",
            "Retorno Vazio / Sem Carga",
            "Contêiner 40' Importação",
            "Sal Marinho / Trigo Importado"
        )
        val plates = listOf(
            "BRA2E19", "SAN4G82", "GUA7H15", "CUB3J44", "PTS9K21",
            "RDO5M67", "LOG8N03", "FIP1P90", "APS6Q58", "MRE2R73",
            "TGG4S12", "BTP7T39", "TES3U84", "ECO9V61", "VLI5W27",
            "JSL8X45", "COP2Y18", "RUM6Z92", "AMG1A34", "TOR4B76",
            "TEG7C50", "COO3D88", "ROD9E11", "TRZ5F63", "OUT8G29",
            "MAC2H74", "ALE6J19", "SAB1K85", "VAL4L32", "CEL7M96"
        )

        return plates.mapIndexed { index, plate ->
            val (config, pbtc) = configs[index % configs.size]
            RegisteredTruck(
                id = "trk-%02d".format(index + 1),
                plate = plate,
                fleetCode = "FRT-%03d".format(101 + index),
                carrier = carriers[index % carriers.size],
                configuration = config,
                pbtcTons = pbtc,
                defaultDischargeCargo = dischargeCargos[index % dischargeCargos.size],
                defaultReturnCargo = returnCargos[index % returnCargos.size]
            )
        }
    }

    fun defaultLines(): List<HighwayLine> {
        val physicalSectors = defaultSectors().filter { !it.isEcopatio }
        val trucks = defaultRegisteredTrucks()
        val cargos = defaultCargos()
        val dischargeCargos = cargos.filter { !it.isReturn }
        val returnCargos = cargos.filter { it.isReturn }
        val statuses = TruckAppointmentStatus.entries

        val sectorProfiles = mapOf(
            "SET-01" to "Grãos Vegetais (Soja / Milho / Farelo)",
            "SET-02" to "Açúcar VHP & Granéis Sólidos",
            "SET-03" to "Granéis Líquidos & Químicos",
            "SET-04" to "Contêineres 20'/40' & Reefers",
            "SET-05" to "Celulose & Carga Geral",
            "SET-06" to "Fertilizantes, Grãos & Contêineres"
        )

        var scheduleCounter = 1
        return (1..180).map { dockNumber ->
            val sectorIndex = (dockNumber - 1) / 30
            val sector = physicalSectors[sectorIndex.coerceIn(0, physicalSectors.lastIndex)]
            val code = "LINHA-%03d".format(dockNumber)

            val initialSchedules = mutableListOf<TruckSchedule>()

            // Popula agendamentos realistas sem sobreposição nas docas (maior densidade no Dia 1..5)
            val daysToPopulate = when {
                dockNumber <= 15 -> listOf(1, 2, 3, 5)
                dockNumber % 3 == 0 -> listOf(1, 4, 10)
                dockNumber % 5 == 0 -> listOf(2, 7, 15)
                else -> listOf((dockNumber % 10) + 1)
            }

            daysToPopulate.forEach { day ->
                // 2 a 3 faixas não sobrepostas por dia para docas iniciais; 1 a 2 nas demais
                val slotsForDay = if (dockNumber <= 10 && day == 1) {
                    listOf(
                        4 + (dockNumber % 4) * 2 to 12,
                        28 + (dockNumber % 3) * 4 to 8,
                        56 + (dockNumber % 4) * 3 to 10
                    )
                } else {
                    listOf(
                        8 + ((dockNumber + day) % 12) * 2 to 8,
                        48 + ((dockNumber * 3 + day) % 10) * 2 to 8
                    )
                }

                slotsForDay.forEachIndexed { idx, (startSlot, duration) ->
                    val endSlot = (startSlot + duration).coerceAtMost(96)
                    val overlap = initialSchedules.any {
                        it.day == day && startSlot < it.endSlot && endSlot > it.startSlot
                    }
                    if (!overlap && endSlot > startSlot) {
                        val regTruck = trucks[(dockNumber + day + idx) % trucks.size]
                        val disCargo = dischargeCargos[(sectorIndex + idx) % dischargeCargos.size]
                        val retCargo = returnCargos[(dockNumber + idx) % returnCargos.size]
                        val status = statuses[(dockNumber + day + idx) % statuses.size]
                        initialSchedules.add(
                            TruckSchedule(
                                id = "ag-%04d".format(scheduleCounter++),
                                plate = regTruck.plate,
                                fleetCode = regTruck.fleetCode,
                                carrier = regTruck.carrier,
                                configuration = regTruck.configuration,
                                day = day,
                                startSlot = startSlot,
                                endSlot = endSlot,
                                dischargeCargo = disCargo.name,
                                returnCargo = retCargo.name,
                                tonnage = (regTruck.pbtcTons * 0.72),
                                status = status,
                                colorHex = disCargo.colorHex
                            )
                        )
                    }
                }
            }

            HighwayLine(
                id = "line-%03d".format(dockNumber),
                code = code,
                name = "Doca #$dockNumber • ${sector.code}",
                dockNumber = dockNumber,
                sectorCode = sector.code,
                sectorName = sector.name,
                cargoProfile = sectorProfiles[sector.code] ?: "Carga Geral",
                sectorColorHex = sector.colorHex,
                trucks = initialSchedules.sortedWith(compareBy({ it.day }, { it.startSlot }))
            )
        }
    }
}
