package com.foodprep.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.foodprep.app.di.AppContainer
import com.foodprep.app.ui.screens.calculator.CalculatorScreen
import com.foodprep.app.ui.screens.calculator.CalculatorViewModel
import com.foodprep.app.ui.screens.checklist.ChecklistScreen
import com.foodprep.app.ui.screens.checklist.ChecklistViewModel
import com.foodprep.app.ui.screens.dashboard.DashboardScreen
import com.foodprep.app.ui.screens.dashboard.DashboardViewModel
import com.foodprep.app.ui.screens.guides.GuidesScreen
import com.foodprep.app.ui.screens.guides.GuidesViewModel
import com.foodprep.app.ui.screens.pantry.PantryScreen
import com.foodprep.app.ui.screens.pantry.PantryViewModel

@Composable
fun FoodPrepNavHost(
    appContainer: AppContainer,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val navigateToDestination: (FoodPrepDestination) -> Unit = { dest ->
        navController.navigate(dest.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar {
                FoodPrepDestination.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = currentRoute == destination.route,
                        onClick = { navigateToDestination(destination) },
                        icon = {
                            Icon(
                                imageVector = destination.icon,
                                contentDescription = stringResource(destination.labelRes)
                            )
                        },
                        label = { Text(stringResource(destination.labelRes)) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = FoodPrepDestination.DASHBOARD.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(FoodPrepDestination.DASHBOARD.route) {
                val vm: DashboardViewModel = viewModel(
                    factory = DashboardViewModel.factory(
                        repository = appContainer.repository,
                        calculateReadiness = appContainer.calculateReadinessUseCase
                    )
                )
                val uiState by vm.uiState.collectAsStateWithLifecycle()
                DashboardScreen(
                    uiState = uiState,
                    onOpenPantry = { navigateToDestination(FoodPrepDestination.PANTRY) },
                    onOpenCalculator = { navigateToDestination(FoodPrepDestination.CALCULATOR) },
                    onOpenChecklist = { navigateToDestination(FoodPrepDestination.CHECKLIST) }
                )
            }

            composable(FoodPrepDestination.PANTRY.route) {
                val vm: PantryViewModel = viewModel(
                    factory = PantryViewModel.factory(appContainer.repository)
                )
                val uiState by vm.uiState.collectAsStateWithLifecycle()
                PantryScreen(
                    uiState = uiState,
                    onSelectTab = vm::selectTab,
                    onSearchChange = vm::updateSearch,
                    onSelectCategory = vm::selectCategory,
                    onUpsertFood = vm::upsertFoodItem,
                    onAdjustFoodQty = vm::adjustFoodQuantity,
                    onDeleteFood = vm::deleteFoodItem,
                    onUpsertWater = vm::upsertWaterSupply,
                    onMarkWaterRotated = vm::markWaterRotated,
                    onDeleteWater = vm::deleteWaterSupply
                )
            }

            composable(FoodPrepDestination.CALCULATOR.route) {
                val vm: CalculatorViewModel = viewModel(
                    factory = CalculatorViewModel.factory(
                        repository = appContainer.repository,
                        calculateSupplyPlan = appContainer.calculateSupplyPlanUseCase
                    )
                )
                val uiState by vm.uiState.collectAsStateWithLifecycle()
                CalculatorScreen(
                    uiState = uiState,
                    onUpdateProfile = vm::updateProfile,
                    onAddToPantry = vm::addRecommendationToPantry,
                    onClearFeedback = vm::clearFeedback
                )
            }

            composable(FoodPrepDestination.CHECKLIST.route) {
                val vm: ChecklistViewModel = viewModel(
                    factory = ChecklistViewModel.factory(appContainer.repository)
                )
                val uiState by vm.uiState.collectAsStateWithLifecycle()
                ChecklistScreen(
                    uiState = uiState,
                    onSelectCategory = vm::selectCategory,
                    onToggleItem = vm::toggleItem,
                    onAddCustomItem = vm::addCustomItem,
                    onDeleteItem = vm::deleteItem,
                    onResetDefaults = vm::resetDefaults
                )
            }

            composable(FoodPrepDestination.GUIDES.route) {
                val vm: GuidesViewModel = viewModel(
                    factory = GuidesViewModel.factory(appContainer.repository)
                )
                val uiState by vm.uiState.collectAsStateWithLifecycle()
                GuidesScreen(
                    uiState = uiState,
                    onSearchChange = vm::updateSearch,
                    onSelectCategory = vm::selectCategory
                )
            }
        }
    }
}
