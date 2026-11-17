package com.portodesantos.lineup

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.viewmodel.compose.viewModel
import com.portodesantos.lineup.ui.navigation.*
import com.portodesantos.lineup.ui.screens.*
import com.portodesantos.lineup.ui.theme.SantosPortTheme
import com.portodesantos.lineup.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SantosPortTheme { SantosPortApp() } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SantosPortApp(vm: MainViewModel = viewModel()) {
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val notify: (String) -> Unit = { message -> scope.launch { snackbar.currentSnackbarData?.dismiss(); snackbar.showSnackbar(message) }; Unit }
    val selectTide: (String) -> Unit = { id -> vm.selectTide(id)?.let(notify) }
    BackHandler(enabled = drawer.isOpen || vm.screen != Screen.Lineup) {
        if (drawer.isOpen) scope.launch { drawer.close() } else vm.navigate(Screen.Lineup)
    }
    AppDrawer(drawer, vm.screen, { destination ->
        vm.navigate(destination); scope.launch { drawer.close() }
    }) {
        Scaffold(
            topBar = {
                TopAppBar(title = { Text(vm.screen.title) }, navigationIcon = {
                    IconButton(onClick = { scope.launch { drawer.open() } }, modifier = Modifier.semantics { contentDescription = "Abrir menu de navegação" }) { Text("☰") }
                })
            }, snackbarHost = { SnackbarHost(snackbar) },
        ) { padding ->
            Surface(Modifier.padding(padding), color = MaterialTheme.colorScheme.background) {
                when (vm.screen) {
                    Screen.Lineup -> LineupScreen(
                        vm.currentBerths, vm.filteredBerths.size, vm.berths.size, vm.filteredSchedules.size, vm.totalTonnage,
                        vm.tideTables, vm.activeTide, vm.search, vm.category, vm.page, vm.pageCount,
                        vm::updateSearch, vm::updateCategory, vm::goToPage, selectTide, { vm.openEditor() }, vm::openEditor,
                        vm::moveOrResizeShip, notify, vm.cargoCatalog,
                    )
                    Screen.Berths -> PortBerthsScreen(vm.berths, { vm.openEditor(it) })
                    Screen.Cargos -> PortCargosScreen(vm.cargoCatalog)
                    Screen.Ships -> PortShipsScreen(vm.vesselCatalog)
                    Screen.Tides -> PortTidesScreen(vm.tideTables, vm.activeTide, selectTide)
                    Screen.Arrivals -> PortArrivalsScreen(vm.arrivals, vm::openEditor)
                    Screen.Settings -> SettingsScreen()
                }
            }
        }
    }
    vm.editor?.let { editor ->
        key(editor.berthId, editor.schedule?.id) {
            ShipMooringDialog(editor, vm.berths, vm.vesselCatalog, vm.cargoCatalog,
                vm::closeEditor, vm::addOrUpdateShip, vm::deleteShip)
        }
    }
}
