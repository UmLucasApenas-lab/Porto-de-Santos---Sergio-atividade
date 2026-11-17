package com.portodesantos.lineup.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AppDrawer(
    drawerState: DrawerState,
    current: Screen,
    onNavigate: (Screen) -> Unit,
    content: @Composable () -> Unit,
) {
    ModalNavigationDrawer(drawerState = drawerState, drawerContent = {
        ModalDrawerSheet {
            Column(Modifier.padding(24.dp)) {
                Text("PORTO DE SANTOS", style = MaterialTheme.typography.titleLarge)
                Text("Gêmeo Digital · APS", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(16.dp))
                SuggestionChip(onClick = {}, label = { Text("● Modo Local / Mock") })
                Text("PORTOS", Modifier.padding(top = 24.dp), style = MaterialTheme.typography.labelMedium)
            }
            Screen.portScreens.forEach { screen ->
                NavigationDrawerItem(
                    label = { Text(screen.title) }, icon = { Text(screen.mark) },
                    selected = current == screen, onClick = { onNavigate(screen) },
                    modifier = Modifier.padding(horizontal = 12.dp),
                )
            }
            Spacer(Modifier.weight(1f))
            NavigationDrawerItem(label = { Text(Screen.Settings.title) }, icon = { Text("⚙") },
                selected = current == Screen.Settings, onClick = { onNavigate(Screen.Settings) },
                modifier = Modifier.padding(12.dp))
        }
    }, content = content)
}
