package com.portodesantos.lineup.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Anchor
import androidx.compose.material.icons.filled.DirectionsBoat
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Waves
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Rotas de navegação do Módulo Marítimo (Lineup de Navios).
 */
sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    data object Lineup : Screen("lineup", "Lineup de Navios", Icons.Filled.Timeline)
    data object Berths : Screen("berths", "Berços (60)", Icons.Filled.Anchor)
    data object Cargos : Screen("cargos", "Catálogo de Cargas", Icons.Filled.Inventory2)
    data object Ships : Screen("ships", "Navios & IMOs", Icons.Filled.DirectionsBoat)
    data object Tides : Screen("tides", "Tábua de Marés", Icons.Filled.Waves)
    data object Arrivals : Screen("arrivals", "Lista de Atracações", Icons.Filled.ListAlt)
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
    }
}
