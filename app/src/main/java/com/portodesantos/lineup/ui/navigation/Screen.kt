package com.portodesantos.lineup.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.Anchor
import androidx.compose.material.icons.filled.DirectionsBoat
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Loop
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Train
import androidx.compose.material.icons.filled.ViewWeek
import androidx.compose.material.icons.filled.Waves
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Rotas de navegação dos Módulos Portuário (PORTOS) e Ferroviário (FERROVIA).
 */
sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    // Módulo PORTOS (RF001-RF009)
    data object Lineup : Screen("lineup", "Lineup de Navios", Icons.Filled.Timeline)
    data object Berths : Screen("berths", "Berços (60)", Icons.Filled.Anchor)
    data object Cargos : Screen("cargos", "Catálogo de Cargas", Icons.Filled.Inventory2)
    data object Ships : Screen("ships", "Navios & IMOs", Icons.Filled.DirectionsBoat)
    data object Tides : Screen("tides", "Tábua de Marés", Icons.Filled.Waves)
    data object Arrivals : Screen("arrivals", "Lista de Atracações", Icons.Filled.ListAlt)

    // Módulo FERROVIA (RF010-RF016)
    data object RailPera : Screen("rail_pera", "Pera Ferroviária FIPS", Icons.Filled.Loop)
    data object RailBranches : Screen("rail_branches", "Moegas & Chaves AMV", Icons.Filled.AltRoute)
    data object RailAxes : Screen("rail_axes", "Eixos & Pátios", Icons.Filled.ViewWeek)
    data object RailLocomotives : Screen("rail_locomotives", "Locomotivas & Vagões", Icons.Filled.Train)
    data object RailAllocation : Screen("rail_allocation", "Alocação de Vagões", Icons.Filled.SwapHoriz)
    data object RailArrivals : Screen("rail_arrivals", "Chegada de Locomotivas", Icons.Filled.Schedule)

    data object Settings : Screen("settings", "Configurações", Icons.Filled.Settings)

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
    }
}
