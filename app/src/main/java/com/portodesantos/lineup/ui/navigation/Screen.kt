package com.portodesantos.lineup.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.Anchor
import androidx.compose.material.icons.filled.DirectionsBoat
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Loop
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Train
import androidx.compose.material.icons.filled.ViewTimeline
import androidx.compose.material.icons.filled.ViewWeek
import androidx.compose.material.icons.filled.Waves
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Rotas de navegação dos 3 modais (PORTOS, FERROVIA, RODOVIA) + SISTEMA (RF001).
 */
sealed class Screen(
    val route: String,
    val title: String,
    val groupName: String,
    val icon: ImageVector
) {
    // Módulo PORTOS (RF001-RF009)
    data object Lineup : Screen("lineup", "Lineup de Navios", "PORTOS", Icons.Filled.Timeline)
    data object Berths : Screen("berths", "Berços (60)", "PORTOS", Icons.Filled.Anchor)
    data object Cargos : Screen("cargos", "Catálogo de Cargas", "PORTOS", Icons.Filled.Inventory2)
    data object Ships : Screen("ships", "Navios & IMOs", "PORTOS", Icons.Filled.DirectionsBoat)
    data object Tides : Screen("tides", "Tábua de Marés", "PORTOS", Icons.Filled.Waves)
    data object Arrivals : Screen("arrivals", "Lista de Atracações", "PORTOS", Icons.Filled.ListAlt)

    // Módulo FERROVIA (RF010-RF016)
    data object RailPera : Screen("rail_pera", "Pera Ferroviária FIPS", "FERROVIA", Icons.Filled.Loop)
    data object RailBranches : Screen("rail_branches", "Moegas & Chaves AMV", "FERROVIA", Icons.Filled.AltRoute)
    data object RailAxes : Screen("rail_axes", "Eixos & Pátios", "FERROVIA", Icons.Filled.ViewWeek)
    data object RailLocomotives : Screen("rail_locomotives", "Locomotivas & Vagões", "FERROVIA", Icons.Filled.Train)
    data object RailAllocation : Screen("rail_allocation", "Alocação de Vagões", "FERROVIA", Icons.Filled.SwapHoriz)
    data object RailArrivals : Screen("rail_arrivals", "Chegada de Locomotivas", "FERROVIA", Icons.Filled.Schedule)

    // Módulo RODOVIA (RF017-RF022)
    data object HighwayGantt : Screen("highway_gantt", "Gantt Rodoviário (180)", "RODOVIA", Icons.Filled.ViewTimeline)
    data object HighwayDocks : Screen("highway_docks", "Docas / Gates (180)", "RODOVIA", Icons.Filled.GridView)
    data object HighwaySectors : Screen("highway_sectors", "Setores & Ecopátio", "RODOVIA", Icons.Filled.Map)
    data object HighwayTrucks : Screen("highway_trucks", "Caminhões & Frotas", "RODOVIA", Icons.Filled.LocalShipping)
    data object HighwayCargos : Screen("highway_cargos", "Cargas Rodoviárias", "RODOVIA", Icons.Filled.Inventory2)
    data object HighwayAppointments : Screen("highway_appointments", "Agendamentos Rodoviários", "RODOVIA", Icons.Filled.EventNote)

    data object Settings : Screen("settings", "Configurações", "SISTEMA", Icons.Filled.Settings)

    companion object {
        val portItems: List<Screen> = listOf(
            Lineup,
            Berths,
            Cargos,
            Ships,
            Tides,
            Arrivals
        )

        val railItems: List<Screen> = listOf(
            RailPera,
            RailBranches,
            RailAxes,
            RailLocomotives,
            RailAllocation,
            RailArrivals
        )

        val highwayItems: List<Screen> = listOf(
            HighwayGantt,
            HighwayDocks,
            HighwaySectors,
            HighwayTrucks,
            HighwayCargos,
            HighwayAppointments
        )
    }
}
