package com.hydrotrack.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.hydrotrack.app.data.repository.HydroTrackRepository
import com.hydrotrack.app.ui.calculator.CalculatorScreen
import com.hydrotrack.app.ui.dashboard.DashboardScreen
import com.hydrotrack.app.ui.dashboard.DashboardViewModel
import com.hydrotrack.app.ui.detail.BatchDetailScreen
import com.hydrotrack.app.ui.detail.BatchDetailViewModel
import com.hydrotrack.app.ui.editor.BatchEditorScreen
import com.hydrotrack.app.ui.editor.BatchEditorViewModel
import com.hydrotrack.app.ui.schedule.ScheduleScreen
import com.hydrotrack.app.ui.schedule.ScheduleViewModel
import com.hydrotrack.app.ui.settings.SettingsScreen
import com.hydrotrack.app.ui.settings.SettingsViewModel

private sealed class BottomTab(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    data object Dashboard : BottomTab("dashboard", "Batches", Icons.Filled.Dashboard)
    data object Schedule : BottomTab("schedule", "Schedule", Icons.Filled.Checklist)
    data object Calculator : BottomTab("calculator", "Mix Calc", Icons.Filled.Calculate)
    data object Settings : BottomTab("settings", "Settings", Icons.Filled.Settings)
}

private object Routes {
    const val BATCH_DETAIL = "batch_detail/{batchId}"
    const val BATCH_EDITOR = "batch_editor?batchId={batchId}"

    fun batchDetail(batchId: Long) = "batch_detail/$batchId"
    fun batchEditor(batchId: Long? = null) =
        if (batchId == null) "batch_editor" else "batch_editor?batchId=$batchId"
}

@Composable
fun HydroTrackApp(repository: HydroTrackRepository) {
    val navController = rememberNavController()
    val tabs = listOf(
        BottomTab.Dashboard,
        BottomTab.Schedule,
        BottomTab.Calculator,
        BottomTab.Settings
    )
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = tabs.any { tab ->
        currentDestination?.hierarchy?.any { it.route == tab.route } == true
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomTab.Dashboard.route,
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            composable(BottomTab.Dashboard.route) {
                val vm: DashboardViewModel = viewModel(
                    factory = DashboardViewModel.factory(repository)
                )
                DashboardScreen(
                    viewModel = vm,
                    onAddBatchClick = { navController.navigate(Routes.batchEditor()) },
                    onBatchClick = { batchId -> navController.navigate(Routes.batchDetail(batchId)) }
                )
            }

            composable(BottomTab.Schedule.route) {
                val vm: ScheduleViewModel = viewModel(
                    factory = ScheduleViewModel.factory(repository)
                )
                ScheduleScreen(
                    viewModel = vm,
                    onBatchClick = { batchId -> navController.navigate(Routes.batchDetail(batchId)) }
                )
            }

            composable(BottomTab.Calculator.route) {
                val vm: com.hydrotrack.app.ui.calculator.CalculatorViewModel = viewModel(
                    factory = com.hydrotrack.app.ui.calculator.CalculatorViewModel.factory(repository)
                )
                CalculatorScreen(viewModel = vm)
            }

            composable(BottomTab.Settings.route) {
                val vm: SettingsViewModel = viewModel(
                    factory = SettingsViewModel.factory(repository)
                )
                SettingsScreen(viewModel = vm)
            }

            composable(
                route = Routes.BATCH_DETAIL,
                arguments = listOf(navArgument("batchId") { type = NavType.LongType })
            ) { entry ->
                val batchId = entry.arguments?.getLong("batchId") ?: return@composable
                val vm: BatchDetailViewModel = viewModel(
                    factory = BatchDetailViewModel.factory(repository, batchId)
                )
                BatchDetailScreen(
                    viewModel = vm,
                    onNavigateBack = { navController.popBackStack() },
                    onEditBatch = { id -> navController.navigate(Routes.batchEditor(id)) },
                    onBatchDeleted = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.BATCH_EDITOR,
                arguments = listOf(
                    navArgument("batchId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) { entry ->
                val rawId = entry.arguments?.getLong("batchId") ?: -1L
                val batchId = rawId.takeIf { it > 0L }
                val vm: BatchEditorViewModel = viewModel(
                    factory = BatchEditorViewModel.factory(repository, batchId)
                )
                BatchEditorScreen(
                    viewModel = vm,
                    onNavigateBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() },
                    onDeleted = {
                        navController.popBackStack(BottomTab.Dashboard.route, inclusive = false)
                    }
                )
            }
        }
    }
}
