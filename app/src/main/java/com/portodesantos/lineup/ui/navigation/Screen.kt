package com.portodesantos.lineup.ui.navigation

sealed class Screen(val title: String, val mark: String) {
    data object Lineup : Screen("Lineup de navios", "▥")
    data object Berths : Screen("Berços", "⚓")
    data object Cargos : Screen("Cargas", "▦")
    data object Ships : Screen("Navios", "◈")
    data object Tides : Screen("Tábuas de maré", "≈")
    data object Arrivals : Screen("Atracações", "≡")
    data object Settings : Screen("Configurações", "⚙")

    companion object {
        val portScreens get() = listOf(Lineup, Berths, Cargos, Ships, Tides, Arrivals)
    }
}
