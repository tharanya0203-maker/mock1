package com.foodprep.app.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.foodprep.app.di.AppContainer
import com.foodprep.app.domain.model.FoodCategory
import com.foodprep.app.ui.components.MaxContentWidth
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
import com.foodprep.app.ui.theme.Fresh100

@Composable
fun FoodPrepNavHost(
    appContainer: AppContainer,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // One-shot deep-link filter state passed from Home Dashboard to Pantry
    var pendingPantryCategory by remember { mutableStateOf<FoodCategory?>(null) }
    var pendingOpenWaterTab by remember { mutableStateOf(false) }
    var hasPendingCategory by remember { mutableStateOf(false) }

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
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            FoodPrepBottomBar(
                currentRoute = currentRoute,
                onSelect = navigateToDestination
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = FoodPrepDestination.DASHBOARD.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = {
                val fromIdx = routeIndex(initialState.destination.route)
                val toIdx = routeIndex(targetState.destination.route)
                val dir = if (toIdx >= fromIdx) 1 else -1
                fadeIn(animationSpec = tween(220)) +
                    slideInHorizontally(animationSpec = tween(240)) { (it * 0.06f * dir).toInt() }
            },
            exitTransition = {
                val fromIdx = routeIndex(initialState.destination.route)
                val toIdx = routeIndex(targetState.destination.route)
                val dir = if (toIdx >= fromIdx) -1 else 1
                fadeOut(animationSpec = tween(180)) +
                    slideOutHorizontally(animationSpec = tween(220)) { (it * 0.05f * dir).toInt() }
            },
            popEnterTransition = { fadeIn(animationSpec = tween(220)) },
            popExitTransition = { fadeOut(animationSpec = tween(180)) }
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
                    onSearchChange = vm::updateSearch,
                    onToggleFavorite = vm::toggleFavorite,
                    onAdjustFoodQty = vm::adjustFoodQuantity,
                    onOpenPantry = {
                        pendingOpenWaterTab = false
                        pendingPantryCategory = null
                        hasPendingCategory = true
                        navigateToDestination(FoodPrepDestination.PANTRY)
                    },
                    onOpenPantryCategory = { category ->
                        pendingOpenWaterTab = false
                        pendingPantryCategory = category
                        hasPendingCategory = true
                        navigateToDestination(FoodPrepDestination.PANTRY)
                    },
                    onOpenWaterReserve = {
                        pendingOpenWaterTab = true
                        hasPendingCategory = false
                        navigateToDestination(FoodPrepDestination.PANTRY)
                    },
                    onOpenCalculator = { navigateToDestination(FoodPrepDestination.CALCULATOR) },
                    onOpenChecklist = { navigateToDestination(FoodPrepDestination.CHECKLIST) },
                    onOpenGuides = { navigateToDestination(FoodPrepDestination.GUIDES) }
                )
            }

            composable(FoodPrepDestination.PANTRY.route) {
                val vm: PantryViewModel = viewModel(
                    factory = PantryViewModel.factory(appContainer.repository)
                )
                LaunchedEffect(pendingOpenWaterTab, hasPendingCategory, pendingPantryCategory) {
                    if (pendingOpenWaterTab) {
                        vm.openWaterTab()
                        pendingOpenWaterTab = false
                    } else if (hasPendingCategory) {
                        vm.openFoodCategory(pendingPantryCategory)
                        hasPendingCategory = false
                        pendingPantryCategory = null
                    }
                }
                val uiState by vm.uiState.collectAsStateWithLifecycle()
                PantryScreen(
                    uiState = uiState,
                    onSelectTab = vm::selectTab,
                    onSearchChange = vm::updateSearch,
                    onSelectCategory = vm::selectCategory,
                    onUpsertFood = vm::upsertFoodItem,
                    onAdjustFoodQty = vm::adjustFoodQuantity,
                    onToggleFavorite = vm::toggleFavorite,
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

@Composable
private fun FoodPrepBottomBar(
    currentRoute: String?,
    onSelect: (FoodPrepDestination) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = MaxContentWidth)
                .fillMaxWidth()
                .shadow(elevation = 8.dp, shape = RoundedCornerShape(26.dp), ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FoodPrepDestination.entries.forEach { destination ->
                    val selected = currentRoute == destination.route
                    val pillColor by animateColorAsState(
                        targetValue = if (selected) Fresh100 else MaterialTheme.colorScheme.surface,
                        animationSpec = tween(220),
                        label = "navPillBg"
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = tween(200),
                        label = "navContentColor"
                    )
                    val iconSize by animateDpAsState(
                        targetValue = if (selected) 22.dp else 20.dp,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "navIconSize"
                    )
                    val interactionSource = remember { MutableInteractionSource() }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = { onSelect(destination) }
                            )
                            .padding(vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(pillColor)
                                .padding(horizontal = 14.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = destination.icon,
                                contentDescription = stringResource(destination.labelRes),
                                tint = contentColor,
                                modifier = Modifier.size(iconSize)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(destination.labelRes),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

private fun routeIndex(route: String?): Int {
    return FoodPrepDestination.entries.indexOfFirst { it.route == route }.coerceAtLeast(0)
}
