package com.portodesantos.lineup.data.local

import com.portodesantos.lineup.data.model.AmvPosition
import com.portodesantos.lineup.data.model.LocomotiveStatus
import com.portodesantos.lineup.data.model.RailAmvSwitch
import com.portodesantos.lineup.data.model.RailArrival
import com.portodesantos.lineup.data.model.RailArrivalStatus
import com.portodesantos.lineup.data.model.RailAxisOrYard
import com.portodesantos.lineup.data.model.RailFacilityStatus
import com.portodesantos.lineup.data.model.RailLocomotive
import com.portodesantos.lineup.data.model.RailMoega
import com.portodesantos.lineup.data.model.RailPeraSlot
import com.portodesantos.lineup.data.model.RailTrainStatus
import com.portodesantos.lineup.data.model.RailWagon
import com.portodesantos.lineup.data.model.WagonInspectionStatus

/**
 * Dados mockados realistas do Módulo Ferroviário (FIPS / Serra / Pátios / Moegas)
 * do Porto de Santos para operação offline.
 */
object SantosRailDefaultData {

    fun getPeraSlots(): List<RailPeraSlot> = listOf(
        RailPeraSlot("PERA-01", "COMP-SOJ-101", "MRS-7104", "MRS Logística", "Soja em Grão", 80, "06:00 - 09:30", 0.22f, RailTrainStatus.DESCARREGANDO),
        RailPeraSlot("PERA-02", "COMP-ACU-204", "RUMO-9820", "Rumo", "Açúcar VHP", 72, "09:45 - 13:00", 0.52f, RailTrainStatus.EM_PERA),
        RailPeraSlot("PERA-03", "COMP-CEL-309", "MRS-7218", "MRS Logística", "Celulose Branqueada", 64, "13:30 - 16:45", 0.78f, RailTrainStatus.PROGRAMADO),
        RailPeraSlot("PERA-04", "COMP-MIL-412", "RUMO-9905", "Rumo", "Milho a Granel", 84, "17:00 - 20:30", 0.92f, RailTrainStatus.PROGRAMADO),
        RailPeraSlot("PERA-05", "COMP-FER-088", "VLI-8410", "VLI", "Fertilizantes (NPK)", 56, "02:00 - 05:30", 0.08f, RailTrainStatus.CONCLUIDO)
    )

    fun getMoegas(): List<RailMoega> = listOf(
        RailMoega("MOE-01", "Moega Subterrânea TGG-01", "Margem Direita - Ponta da Praia", "Soja / Milho", 2400, 82, RailFacilityStatus.OPERANDO),
        RailMoega("MOE-02", "Moega Subterrânea TEAG-02", "Margem Direita - Ponta da Praia", "Soja / Farelo", 2100, 45, RailFacilityStatus.DISPONIVEL),
        RailMoega("MOE-03", "Moega Subterrânea T-12A", "Margem Direita - Macuco", "Açúcar VHP", 1800, 91, RailFacilityStatus.CONGESTIONADO),
        RailMoega("MOE-04", "Moega Subterrânea TIPLAM-01", "Margem Esquerda - Canal Piaçaguera", "Fertilizantes / Enxofre", 1950, 0, RailFacilityStatus.MANUTENCAO),
        RailMoega("MOE-05", "Moega Subterrânea CON-02", "Margem Esquerda - Conceiçãozinho", "Milho / Soja", 2200, 60, RailFacilityStatus.OPERANDO)
    )

    fun getAmvSwitches(): List<RailAmvSwitch> = listOf(
        RailAmvSwitch("AMV-01", "AMV-101A", "Entrada Pera FIPS - Ponta da Praia", "Moega Subterrânea TGG-01", AmvPosition.DESVIO_MOEGA),
        RailAmvSwitch("AMV-02", "AMV-102B", "Bifurcação Macuco / Saboó", "Moega Subterrânea TEAG-02", AmvPosition.VIA_PRINCIPAL),
        RailAmvSwitch("AMV-03", "AMV-204A", "Ramal T-12A Açúcar", "Moega Subterrânea T-12A", AmvPosition.DESVIO_MOEGA),
        RailAmvSwitch("AMV-04", "AMV-301C", "Acesso Margem Esquerda / TIPLAM", "Moega Subterrânea TIPLAM-01", AmvPosition.VIA_PRINCIPAL, isLocked = true),
        RailAmvSwitch("AMV-05", "AMV-405A", "Ramal Conceiçãozinho Norte", "Moega Subterrânea CON-02", AmvPosition.DESVIO_MOEGA)
    )

    fun getAxesAndYards(): List<RailAxisOrYard> = listOf(
        RailAxisOrYard("AX-01", "Eixo Cremalheira (Raiz da Serra)", "Eixo da Serra", "MRS Logística", 3, 4, "Sistema Cremalheira • Declive 10%", RailFacilityStatus.OPERANDO),
        RailAxisOrYard("AX-02", "Eixo Mairinque - Santos (Serra)", "Eixo da Serra", "Rumo", 5, 6, "Adesão Simples • Bitola Larga/Mista", RailFacilityStatus.OPERANDO),
        RailAxisOrYard("AX-03", "Pátio de Triagem Piaçaguera", "Pátio de Triagem", "MRS / Rumo", 14, 16, "Triagem Principal Baixada", RailFacilityStatus.CONGESTIONADO),
        RailAxisOrYard("AX-04", "Pátio de Triagem Perequê", "Pátio de Triagem", "Rumo / VLI", 7, 10, "Acesso Margem Esquerda", RailFacilityStatus.OPERANDO),
        RailAxisOrYard("AX-05", "Pátio de Triagem Saboó", "Pátio de Triagem", "FIPS", 6, 12, "Distribuição Margem Direita", RailFacilityStatus.DISPONIVEL),
        RailAxisOrYard("AX-06", "Pátio Conceiçãozinho", "Pátio de Triagem", "FIPS", 4, 8, "Espera Pera Margem Esquerda", RailFacilityStatus.DISPONIVEL)
    )

    fun getLocomotives(): List<RailLocomotive> = listOf(
        RailLocomotive("LOC-01", "MRS-7104", "GE AC44i", "MRS Logística", 4400, LocomotiveStatus.ATIVA),
        RailLocomotive("LOC-02", "RUMO-9820", "EMD SD70ACe", "Rumo", 4300, LocomotiveStatus.ATIVA),
        RailLocomotive("LOC-03", "MRS-7218", "GE C44EMi", "MRS Logística", 4400, LocomotiveStatus.ATIVA),
        RailLocomotive("LOC-04", "RUMO-9905", "GE ES43BBi", "Rumo", 4300, LocomotiveStatus.RESERVA),
        RailLocomotive("LOC-05", "VLI-8410", "EMD GT46MAC", "VLI", 4000, LocomotiveStatus.ATIVA),
        RailLocomotive("LOC-06", "MRS-5201", "Stadler Locomotiva Cremalheira", "MRS Logística", 5000, LocomotiveStatus.MANUTENCAO)
    )

    fun getWagons(): List<RailWagon> = listOf(
        RailWagon("WAG-01", "HPT-441021", "Hopper Fechado", 95.0, WagonInspectionStatus.APROVADO, "28/11/2026", "LOC-01"),
        RailWagon("WAG-02", "HPT-441022", "Hopper Fechado", 95.0, WagonInspectionStatus.APROVADO, "28/11/2026", "LOC-01"),
        RailWagon("WAG-03", "HPT-441023", "Hopper Fechado", 95.0, WagonInspectionStatus.APROVADO, "29/11/2026", "LOC-02"),
        RailWagon("WAG-04", "GDT-512008", "Gôndola", 90.0, WagonInspectionStatus.PENDENTE, "15/11/2026", null),
        RailWagon("WAG-05", "PCT-603110", "Prancha Contêiner", 78.0, WagonInspectionStatus.APROVADO, "01/12/2026", "LOC-03"),
        RailWagon("WAG-06", "TNQ-719004", "Tanque", 82.0, WagonInspectionStatus.RETIDO, "10/11/2026", null),
        RailWagon("WAG-07", "HPT-441099", "Hopper Fechado", 95.0, WagonInspectionStatus.APROVADO, "02/12/2026", null),
        RailWagon("WAG-08", "PCT-603115", "Prancha Contêiner", 78.0, WagonInspectionStatus.APROVADO, "03/12/2026", null)
    )

    fun getRailArrivals(): List<RailArrival> = listOf(
        RailArrival("RAR-01", "COMP-SOJ-101", "MRS-7104", "Eixo Cremalheira (Raiz da Serra)", "Moega Subterrânea TGG-01", "Soja em Grão", 80, 7600.0, "06:00", RailArrivalStatus.DESCARREGANDO),
        RailArrival("RAR-02", "COMP-ACU-204", "RUMO-9820", "Eixo Mairinque - Santos (Serra)", "Moega Subterrânea T-12A", "Açúcar VHP", 72, 6480.0, "09:45", RailArrivalStatus.PATIO),
        RailArrival("RAR-03", "COMP-CEL-309", "MRS-7218", "Pátio de Triagem Piaçaguera", "Pátio de Triagem Saboó", "Celulose Branqueada", 64, 5120.0, "13:30", RailArrivalStatus.EM_TRANSITO),
        RailArrival("RAR-04", "COMP-MIL-412", "RUMO-9905", "Eixo Mairinque - Santos (Serra)", "Moega Subterrânea CON-02", "Milho a Granel", 84, 7980.0, "17:00", RailArrivalStatus.EM_TRANSITO),
        RailArrival("RAR-05", "COMP-FER-088", "VLI-8410", "Pátio de Triagem Perequê", "Moega Subterrânea TIPLAM-01", "Fertilizantes (NPK)", 56, 5040.0, "02:00", RailArrivalStatus.CONCLUIDO)
    )
}
