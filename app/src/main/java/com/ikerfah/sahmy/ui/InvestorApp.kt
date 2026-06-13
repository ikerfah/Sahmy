package com.ikerfah.sahmy.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ikerfah.sahmy.ui.screens.DealDetailScreen
import com.ikerfah.sahmy.ui.screens.DealRoomScreen
import com.ikerfah.sahmy.ui.screens.MarketplaceScreen
import com.ikerfah.sahmy.ui.screens.MyInvestmentsScreen

private enum class Tab(val route: String, val label: String, val icon: ImageVector) {
    Marketplace("marketplace", "Marketplace", Icons.Filled.Storefront),
    Investments("investments", "My investments", Icons.Filled.AccountBalanceWallet),
}

@Composable
fun InvestorApp(vm: InvestorViewModel = viewModel()) {
    val navController = rememberNavController()
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(uiState.toast) {
        uiState.toast?.let {
            snackbar.showSnackbar(it)
            vm.consumeToast()
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in Tab.entries.map { it.route }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    Tab.entries.forEach { tab ->
                        val selected = backStackEntry?.destination?.hierarchy?.any {
                            it.route == tab.route
                        } == true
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
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            ),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(navController = navController, startDestination = Tab.Marketplace.route) {
            composable(Tab.Marketplace.route) {
                MarketplaceScreen(
                    deals = uiState.marketplace,
                    busy = uiState.busy,
                    onOpenDeal = { navController.navigate("deal/$it") },
                    onRetry = { vm.retry() },
                    contentPadding = innerPadding,
                )
            }
            composable(Tab.Investments.route) {
                MyInvestmentsScreen(
                    deals = uiState.myInvestments,
                    onOpenRoom = { navController.navigate("room/$it") },
                    contentPadding = innerPadding,
                )
            }
            composable("deal/{dealId}") { entry ->
                val dealId = entry.arguments?.getString("dealId").orEmpty()
                val deal by vm.dealFlow(dealId).collectAsStateWithLifecycle()
                deal?.let { d ->
                    DealDetailScreen(
                        deal = d,
                        busy = uiState.busy,
                        onBack = { navController.popBackStack() },
                        onFund = {
                            vm.fund(dealId)
                            navController.navigate("room/$dealId") {
                                popUpTo(Tab.Marketplace.route)
                            }
                        },
                    )
                }
            }
            composable("room/{dealId}") { entry ->
                val dealId = entry.arguments?.getString("dealId").orEmpty()
                val deal by vm.dealFlow(dealId).collectAsStateWithLifecycle()
                deal?.let { d ->
                    DealRoomScreen(
                        deal = d,
                        busy = uiState.busy,
                        onBack = { navController.popBackStack() },
                        onConfirmReceipt = { vm.confirmReceipt(dealId) },
                        onSimulateSme = { vm.simulateSmeTransfer(dealId) },
                        onRelease = { vm.releaseFunds(dealId) },
                        onDispute = { vm.raiseDispute(dealId) },
                    )
                }
            }
        }
    }
}
