package com.portodesantos.lineup

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.portodesantos.lineup.data.model.ShipSchedule
import com.portodesantos.lineup.data.model.TruckSchedule
import com.portodesantos.lineup.data.remote.BackendConfig
import com.portodesantos.lineup.ui.navigation.AppDrawer
import com.portodesantos.lineup.ui.navigation.Screen
import com.portodesantos.lineup.ui.screens.HighwayAppointmentsScreen
import com.portodesantos.lineup.ui.screens.HighwayCargosScreen
import com.portodesantos.lineup.ui.screens.HighwayDocksScreen
import com.portodesantos.lineup.ui.screens.HighwayGanttScreen
import com.portodesantos.lineup.ui.screens.HighwaySectorsScreen
import com.portodesantos.lineup.ui.screens.HighwayTrucksScreen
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
import com.portodesantos.lineup.ui.screens.TruckAppointmentDialog
import com.portodesantos.lineup.ui.screens.WagonsManagementModal
import com.portodesantos.lineup.ui.theme.PortoDeSantosTheme
import com.portodesantos.lineup.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

/**
 * Activity principal do aplicativo "Gêmeo Digital do Porto de Santos (APS • FIPS)".
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        BackendConfig.init(applicationContext)
        setContent {
            PortoDeSantosTheme {
                PortoDeSantosApp()
            }
        }
    }
}

private data class ShipDialogState(
    val berthId: String?,
    val editingSchedule: ShipSchedule?
)

private data class TruckDialogState(
    val lineId: String?,
    val initialDay: Int,
    val initialStartSlot: Int?,
    val editingSchedule: TruckSchedule?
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
    var shipDialogState by remember { mutableStateOf<ShipDialogState?>(null) }
    var truckDialogState by remember { mutableStateOf<TruckDialogState?>(null) }
    var showGlobalWagonsModal by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.syncConfigFromStorage()
    }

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
        },
        onOpenWagonsModal = {
            scope.launch { drawerState.close() }
            showGlobalWagonsModal = true
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = currentScreen.title,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Porto de Santos • ${currentScreen.groupName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                contentDescription = "Abrir menu"
                            )
                        }
                    },
                    actions = {
                        if (viewModel.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier
                                    .padding(end = 12.dp)
                                    .size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            IconButton(onClick = { viewModel.loadAllData() }) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = "Sincronizar com backend",
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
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
                    // =========================================================
                    // MÓDULO PORTOS (RF001–RF009)
                    // =========================================================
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
                            shipDialogState = ShipDialogState(
                                berthId = viewModel.pagedBerths.firstOrNull()?.id
                                    ?: viewModel.berths.firstOrNull()?.id,
                                editingSchedule = null
                            )
                        },
                        onShipTap = { berthId, schedule ->
                            shipDialogState = ShipDialogState(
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
                            shipDialogState = ShipDialogState(
                                berthId = viewModel.berths.firstOrNull()?.id,
                                editingSchedule = null
                            )
                        },
                        onArrivalClick = { berthId, schedule ->
                            shipDialogState = ShipDialogState(
                                berthId = berthId,
                                editingSchedule = schedule
                            )
                        }
                    )

                    // =========================================================
                    // MÓDULO FERROVIA (RF010–RF016)
                    // =========================================================
                    Screen.RailPera -> RailPeraScreen(
                        peraSlots = viewModel.peraSlots,
                        selectedHour = viewModel.selectedPeraHour,
                        onSelectHour = viewModel::setPeraHour,
                        onStepHour = viewModel::stepPeraHour,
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

                    // =========================================================
                    // MÓDULO RODOVIA (RF017–RF022)
                    // =========================================================
                    Screen.HighwayGantt -> HighwayGanttScreen(
                        pagedLines = viewModel.pagedHighwayLines,
                        totalDocksCount = viewModel.highwayLines.size,
                        totalAppointmentsCount = viewModel.totalHighwayAppointments,
                        dayAppointmentsCount = viewModel.dayHighwayAppointmentsCount,
                        selectedDay = viewModel.selectedHighwayDay,
                        currentPage = viewModel.highwayPage,
                        totalPages = viewModel.highwayTotalPages,
                        searchQuery = viewModel.highwaySearchQuery,
                        onSearchQueryChange = viewModel::updateHighwaySearchQuery,
                        onSelectDay = viewModel::selectHighwayDay,
                        onPreviousPage = viewModel::previousHighwayPage,
                        onNextPage = viewModel::nextHighwayPage,
                        onAddClick = { lineId, startSlot ->
                            truckDialogState = TruckDialogState(
                                lineId = lineId ?: viewModel.highwayLines.firstOrNull()?.id,
                                initialDay = viewModel.selectedHighwayDay,
                                initialStartSlot = startSlot,
                                editingSchedule = null
                            )
                        },
                        onTruckTap = { lineId, schedule ->
                            truckDialogState = TruckDialogState(
                                lineId = lineId,
                                initialDay = schedule.day,
                                initialStartSlot = schedule.startSlot,
                                editingSchedule = schedule
                            )
                        }
                    )

                    Screen.HighwayDocks -> HighwayDocksScreen(
                        lines = viewModel.highwayLines
                    )

                    Screen.HighwaySectors -> HighwaySectorsScreen(
                        sectors = viewModel.highwaySectors
                    )

                    Screen.HighwayTrucks -> HighwayTrucksScreen(
                        trucks = viewModel.registeredTrucks,
                        onSaveTruck = viewModel::addOrUpdateRegisteredTruck,
                        onDeleteTruck = viewModel::deleteRegisteredTruck
                    )

                    Screen.HighwayCargos -> HighwayCargosScreen(
                        cargos = viewModel.highwayCargos,
                        onSaveCargo = viewModel::addOrUpdateHighwayCargo,
                        onDeleteCargo = viewModel::deleteHighwayCargo
                    )

                    Screen.HighwayAppointments -> HighwayAppointmentsScreen(
                        appointments = viewModel.allHighwayAppointments,
                        onAddClick = {
                            truckDialogState = TruckDialogState(
                                lineId = viewModel.highwayLines.firstOrNull()?.id,
                                initialDay = viewModel.selectedHighwayDay,
                                initialStartSlot = 32,
                                editingSchedule = null
                            )
                        },
                        onAppointmentClick = { lineId, schedule ->
                            truckDialogState = TruckDialogState(
                                lineId = lineId,
                                initialDay = schedule.day,
                                initialStartSlot = schedule.startSlot,
                                editingSchedule = schedule
                            )
                        }
                    )

                    // =========================================================
                    // SISTEMA / CONFIGURAÇÕES (RF002)
                    // =========================================================
                    Screen.Settings -> SettingsScreen(
                        apiBaseUrl = viewModel.apiBaseUrl,
                        useRemoteApi = viewModel.useRemoteApi,
                        apiStatus = viewModel.apiStatus,
                        apiLastLatencyMs = viewModel.apiLastLatencyMs,
                        apiLastTestDetail = viewModel.apiLastTestDetail,
                        totalBerths = viewModel.berths.size,
                        totalCargos = viewModel.cargoCatalog.size,
                        totalVessels = viewModel.vesselCatalog.size,
                        totalLocomotives = viewModel.locomotives.size,
                        totalHighwayDocks = viewModel.highwayLines.size,
                        totalHighwayAppointments = viewModel.totalHighwayAppointments,
                        activeTideMonth = viewModel.activeTide.monthKey,
                        onApiBaseUrlChange = viewModel::updateApiBaseUrl,
                        onApplyPreset = viewModel::applyApiPreset,
                        onToggleRemoteApi = viewModel::toggleRemoteApi,
                        onTestConnection = viewModel::testApiConnection,
                        onResetDefaultUrl = viewModel::resetDefaultApiUrl
                    )
                }
            }
        }
    }

    shipDialogState?.let { activeDialog ->
        ShipMooringDialog(
            berths = viewModel.berths,
            vesselCatalog = viewModel.vesselCatalog,
            cargoCatalog = viewModel.cargoCatalog,
            initialBerthId = activeDialog.berthId,
            editingSchedule = activeDialog.editingSchedule,
            onValidate = viewModel::validateSchedule,
            onDismiss = { shipDialogState = null },
            onSave = { targetBerthId, schedule, originalBerthId ->
                val success = viewModel.addOrUpdateShip(targetBerthId, schedule, originalBerthId)
                if (success) {
                    shipDialogState = null
                }
            },
            onDelete = { berthId, shipId ->
                viewModel.deleteShip(berthId, shipId)
                shipDialogState = null
            }
        )
    }

    truckDialogState?.let { activeTruckDialog ->
        TruckAppointmentDialog(
            lines = viewModel.highwayLines,
            registeredTrucks = viewModel.registeredTrucks,
            cargos = viewModel.highwayCargos,
            initialLineId = activeTruckDialog.lineId,
            initialDay = activeTruckDialog.initialDay,
            initialStartSlot = activeTruckDialog.initialStartSlot,
            editingSchedule = activeTruckDialog.editingSchedule,
            onValidate = viewModel::validateTruckSchedule,
            onDismiss = { truckDialogState = null },
            onSave = { targetLineId, schedule, originalLineId ->
                val success = viewModel.addOrUpdateTruck(targetLineId, schedule, originalLineId)
                if (success) {
                    truckDialogState = null
                }
            },
            onDelete = { lineId, truckId ->
                viewModel.deleteTruck(lineId, truckId)
                truckDialogState = null
            }
        )
    }

    if (showGlobalWagonsModal) {
        WagonsManagementModal(
            wagons = viewModel.wagons,
            filterLocomotiveId = null,
            filterLocomotivePrefix = null,
            locomotives = viewModel.locomotives,
            onSaveWagon = viewModel::addOrUpdateWagon,
            onDeleteWagon = viewModel::deleteWagon,
            onDismiss = { showGlobalWagonsModal = false }
        )
    }
}
