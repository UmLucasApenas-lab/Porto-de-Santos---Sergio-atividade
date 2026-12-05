package com.portodesantos.lineup

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.portodesantos.lineup.data.model.ShipSchedule
import com.portodesantos.lineup.ui.navigation.AppDrawer
import com.portodesantos.lineup.ui.navigation.Screen
import com.portodesantos.lineup.ui.screens.LineupScreen
import com.portodesantos.lineup.ui.screens.PortArrivalsScreen
import com.portodesantos.lineup.ui.screens.PortBerthsScreen
import com.portodesantos.lineup.ui.screens.PortCargosScreen
import com.portodesantos.lineup.ui.screens.PortShipsScreen
import com.portodesantos.lineup.ui.screens.PortTidesScreen
import com.portodesantos.lineup.ui.screens.RailAllocationScreen
import com.portodesantos.lineup.ui.screens.RailArrivalsScreen
import com.portodesantos.lineup.ui.screens.RailAxesScreen
import com.portodesantos.lineup.ui.screens.RailBranchesScreen
import com.portodesantos.lineup.ui.screens.RailLocomotivesScreen
import com.portodesantos.lineup.ui.screens.RailPeraScreen
import com.portodesantos.lineup.ui.screens.SettingsScreen
import com.portodesantos.lineup.ui.screens.ShipMooringDialog
import com.portodesantos.lineup.ui.theme.PortoDeSantosTheme
import com.portodesantos.lineup.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

/**
 * Activity principal do aplicativo "Gêmeo Digital do Porto de Santos (APS)".
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PortoDeSantosTheme {
                PortoDeSantosApp()
            }
        }
    }
}

private data class DialogState(
    val berthId: String?,
    val editingSchedule: ShipSchedule?
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortoDeSantosApp(
    viewModel: MainViewModel = viewModel()
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var currentScreen by remember { mutableStateOf<Screen>(Screen.Lineup) }
    var dialogState by remember { mutableStateOf<DialogState?>(null) }

    val feedback = viewModel.feedbackMessage
    LaunchedEffect(feedback) {
        if (feedback != null) {
            snackbarHostState.showSnackbar(feedback)
            viewModel.consumeFeedbackMessage()
        }
    }

    AppDrawer(
        drawerState = drawerState,
        currentScreen = currentScreen,
        apiStatus = viewModel.apiStatus,
        apiBaseUrl = viewModel.apiBaseUrl,
        apiLatencyMs = viewModel.apiLastLatencyMs,
        onNavigate = { destination ->
            currentScreen = destination
            scope.launch { drawerState.close() }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(currentScreen.title) },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                contentDescription = "Abrir menu"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                        navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                when (currentScreen) {
                    Screen.Lineup -> LineupScreen(
                        pagedBerths = viewModel.pagedBerths,
                        filteredBerthsCount = viewModel.filteredBerthsCount,
                        totalBerthsCount = viewModel.totalBerthsCount,
                        filteredShipsCount = viewModel.filteredShipsCount,
                        filteredTotalTonnage = viewModel.filteredTotalTonnage,
                        tideTables = viewModel.tideTables,
                        activeTide = viewModel.activeTide,
                        searchQuery = viewModel.searchQuery,
                        selectedCategory = viewModel.selectedCategory,
                        currentPage = viewModel.currentPage,
                        totalPages = viewModel.totalPages,
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onSelectCategory = viewModel::selectCategory,
                        onSelectTideTable = viewModel::selectTideTable,
                        onPreviousPage = viewModel::previousPage,
                        onNextPage = viewModel::nextPage,
                        onGoToPage = viewModel::goToPage,
                        onAddShipClick = {
                            dialogState = DialogState(
                                berthId = viewModel.pagedBerths.firstOrNull()?.id
                                    ?: viewModel.berths.firstOrNull()?.id,
                                editingSchedule = null
                            )
                        },
                        onShipTap = { berthId, schedule ->
                            dialogState = DialogState(
                                berthId = berthId,
                                editingSchedule = schedule
                            )
                        },
                        onMoveOrResizeShip = viewModel::moveOrResizeShip,
                        onValidatePreview = viewModel::validateSchedule
                    )

                    Screen.Berths -> PortBerthsScreen(
                        berths = viewModel.berths,
                        onSaveBerth = viewModel::addOrUpdateBerth,
                        onDeleteBerth = viewModel::deleteBerth
                    )

                    Screen.Cargos -> PortCargosScreen(
                        cargoCatalog = viewModel.cargoCatalog,
                        onSaveCargo = viewModel::addOrUpdateCargo,
                        onDeleteCargo = viewModel::deleteCargo
                    )

                    Screen.Ships -> PortShipsScreen(
                        vesselCatalog = viewModel.vesselCatalog,
                        onSaveVessel = viewModel::addOrUpdateVessel,
                        onDeleteVessel = viewModel::deleteVessel
                    )

                    Screen.Tides -> PortTidesScreen(
                        tideTables = viewModel.tideTables,
                        activeTide = viewModel.activeTide,
                        onSelectTideTable = viewModel::selectTideTable
                    )

                    Screen.Arrivals -> PortArrivalsScreen(
                        arrivals = viewModel.allArrivals,
                        onAddShipClick = {
                            dialogState = DialogState(
                                berthId = viewModel.berths.firstOrNull()?.id,
                                editingSchedule = null
                            )
                        },
                        onArrivalClick = { berthId, schedule ->
                            dialogState = DialogState(
                                berthId = berthId,
                                editingSchedule = schedule
                            )
                        }
                    )

                    Screen.RailPera -> RailPeraScreen(
                        peraSlots = viewModel.peraSlots,
                        onAdvanceStatus = viewModel::advancePeraSlotStatus,
                        onAddPeraSlot = viewModel::addPeraSlot
                    )

                    Screen.RailBranches -> RailBranchesScreen(
                        moegas = viewModel.moegas,
                        amvSwitches = viewModel.amvSwitches,
                        onToggleAmv = viewModel::toggleAmvSwitch,
                        onCycleMoegaStatus = viewModel::cycleMoegaStatus
                    )

                    Screen.RailAxes -> RailAxesScreen(
                        axesAndYards = viewModel.axesAndYards,
                        onUpdateOccupiedTracks = viewModel::updateAxisOccupiedTracks
                    )

                    Screen.RailLocomotives -> RailLocomotivesScreen(
                        locomotives = viewModel.locomotives,
                        wagons = viewModel.wagons,
                        onSaveLocomotive = viewModel::addOrUpdateLocomotive,
                        onDeleteLocomotive = viewModel::deleteLocomotive,
                        onSaveWagon = viewModel::addOrUpdateWagon,
                        onDeleteWagon = viewModel::deleteWagon
                    )

                    Screen.RailAllocation -> RailAllocationScreen(
                        locomotives = viewModel.locomotives,
                        wagons = viewModel.wagons,
                        onToggleWagonAllocation = viewModel::toggleWagonAllocation
                    )

                    Screen.RailArrivals -> RailArrivalsScreen(
                        railArrivals = viewModel.railArrivals,
                        onSaveRailArrival = viewModel::addOrUpdateRailArrival,
                        onDeleteRailArrival = viewModel::deleteRailArrival
                    )

                    Screen.Settings -> SettingsScreen(
                        apiBaseUrl = viewModel.apiBaseUrl,
                        useRemoteApi = viewModel.useRemoteApi,
                        apiStatus = viewModel.apiStatus,
                        apiLastLatencyMs = viewModel.apiLastLatencyMs,
                        apiLastTestDetail = viewModel.apiLastTestDetail,
                        totalBerths = viewModel.berths.size,
                        totalCargos = viewModel.cargoCatalog.size,
                        totalVessels = viewModel.vesselCatalog.size,
                        activeTideMonth = viewModel.activeTide.monthKey,
                        onApiBaseUrlChange = viewModel::updateApiBaseUrl,
                        onToggleRemoteApi = viewModel::toggleRemoteApi,
                        onTestConnection = viewModel::testApiConnection,
                        onResetDefaultUrl = viewModel::resetDefaultApiUrl
                    )
                }
            }
        }
    }

    dialogState?.let { activeDialog ->
        ShipMooringDialog(
            berths = viewModel.berths,
            vesselCatalog = viewModel.vesselCatalog,
            cargoCatalog = viewModel.cargoCatalog,
            initialBerthId = activeDialog.berthId,
            editingSchedule = activeDialog.editingSchedule,
            onValidate = viewModel::validateSchedule,
            onDismiss = { dialogState = null },
            onSave = { targetBerthId, schedule, originalBerthId ->
                val success = viewModel.addOrUpdateShip(targetBerthId, schedule, originalBerthId)
                if (success) {
                    dialogState = null
                }
            },
            onDelete = { berthId, shipId ->
                viewModel.deleteShip(berthId, shipId)
                dialogState = null
            }
        )
    }
}
