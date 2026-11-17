package com.portodesantos.lineup.data.local

import androidx.compose.runtime.toMutableStateList
import com.portodesantos.lineup.data.model.*
import kotlin.math.sin

/** Cenário didático sintético inspirado nos terminais de Santos; sem valor operacional. */
object SantosPortDefaultData {
    val cargos = listOf(
        PortCargoCatalogItem("C01", "Contêineres", "Embarque / descarga", 18000.0, CargoCategory.CONTEINERES),
        PortCargoCatalogItem("C02", "Soja", "Embarque", 22000.0, CargoCategory.GRANEL_SOLIDO),
        PortCargoCatalogItem("C03", "Milho", "Embarque", 20000.0, CargoCategory.GRANEL_SOLIDO),
        PortCargoCatalogItem("C04", "Açúcar a granel", "Embarque", 16000.0, CargoCategory.GRANEL_SOLIDO),
        PortCargoCatalogItem("C05", "Farelo de soja", "Embarque", 15000.0, CargoCategory.GRANEL_SOLIDO),
        PortCargoCatalogItem("C06", "Fertilizantes", "Descarga", 10000.0, CargoCategory.GRANEL_SOLIDO),
        PortCargoCatalogItem("C07", "Trigo", "Descarga", 8000.0, CargoCategory.GRANEL_SOLIDO),
        PortCargoCatalogItem("C08", "Óleo diesel", "Descarga", 14000.0, CargoCategory.GRANEL_LIQUIDO),
        PortCargoCatalogItem("C09", "Etanol", "Embarque", 12000.0, CargoCategory.GRANEL_LIQUIDO),
        PortCargoCatalogItem("C10", "Óleo vegetal", "Embarque", 9000.0, CargoCategory.GRANEL_LIQUIDO),
        PortCargoCatalogItem("C11", "Produtos químicos", "Descarga", 7000.0, CargoCategory.GRANEL_LIQUIDO),
        PortCargoCatalogItem("C12", "Celulose", "Embarque", 11000.0, CargoCategory.CARGA_GERAL),
        PortCargoCatalogItem("C13", "Café ensacado", "Embarque", 4000.0, CargoCategory.CARGA_GERAL),
        PortCargoCatalogItem("C14", "Produtos siderúrgicos", "Descarga", 6000.0, CargoCategory.CARGA_GERAL),
        PortCargoCatalogItem("C15", "Veículos", "Embarque / descarga", 5000.0, CargoCategory.VEICULOS),
    )

    val vessels = (0 until 20).map { index ->
        val cargo = cargos[index % cargos.size]
        RegisteredVessel(
            imoCode = mockImo(index),
            shipName = listOf("Santos", "Atlântico", "Guarujá", "Itatinga", "Alvorada")[index % 5] + " ${index + 1}",
            vesselClass = when (cargo.category) {
                CargoCategory.CONTEINERES -> "Porta-contêineres"
                CargoCategory.GRANEL_SOLIDO -> "Graneleiro"
                CargoCategory.GRANEL_LIQUIDO -> "Navio-tanque"
                CargoCategory.CARGA_GERAL -> "Multipropósito"
                CargoCategory.VEICULOS -> "Ro-Ro"
            },
            maxDraft = 10.0 + index % 5 * 0.5,
            defaultProduct = cargo.productName,
            defaultTonnage = cargo.dailyRateTon * 2,
        )
    }

    private fun mockImo(index: Int): String {
        val base = (990100 + index).toString()
        val check = base.mapIndexed { i, c -> c.digitToInt() * (7 - i) }.sum() % 10
        return base + check
    }

    fun tides(): List<TideTable> = listOf(
        Triple("2026-11", "Novembro/2026", setOf(7, 14, 21, 28)),
        Triple("2026-06", "Junho/2026", setOf(6, 13, 20, 27)),
        Triple("2026-09", "Setembro/2026", setOf(5, 12, 19, 26)),
    ).mapIndexed { index, (id, name, blocked) ->
        TideTable(id, name, index == 0, (1..30).map { day ->
            TideDayStatus(day, if (day in blocked) 0.25 else 1.1 + 0.45 * sin(day * 0.7 + index), day in blocked)
        })
    }

    fun berths(): List<Berth> {
        val sectors = listOf("Valongo", "Paquetá", "Outeirinhos", "Macuco", "Ponta da Praia", "Margem esquerda · Guarujá")
        return (1..60).map { number ->
            val category = CargoCategory.entries[(number - 1) % 5]
            val candidates = vessels.filter { vessel -> cargos.first { it.productName == vessel.defaultProduct }.category == category }
            val schedules = (0..1).map { slot ->
                val vessel = candidates[(number + slot) % candidates.size]
                ShipSchedule("B$number-S$slot", vessel.shipName, vessel.imoCode, vessel.defaultProduct,
                    vessel.defaultTonnage, if (slot == 0) 1 else 15, if (slot == 0) 4 else 18,
                    MooringStatus.entries[(number + slot) % 3])
            }
            Berth("B$number", "Berço ${number.toString().padStart(2, '0')} · ${listOf("Santos Brasil", "BTP", "Ecoporto", "Tiplam", "Tecon", "Cais público")[(number - 1) / 10]}",
                sectors[(number - 1) / 10], 13.0 + (number % 5) * 0.3, category, schedules.toMutableStateList())
        }
    }
}
