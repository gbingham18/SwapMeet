package com.grantbingham.swapmeet

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.grantbingham.swapmeet.ui.navigation.BrowseRoute
import com.grantbingham.swapmeet.ui.navigation.ListingsRoute
import com.grantbingham.swapmeet.ui.navigation.ProfileRoute
import com.grantbingham.swapmeet.ui.navigation.SwapMeetNavGraph
import com.grantbingham.swapmeet.ui.navigation.TradeRoute
import com.grantbingham.swapmeet.ui.screens.ProfileScreen
import com.grantbingham.swapmeet.ui.theme.SwapMeetTheme
import com.grantbingham.swapmeet.ui.viewmodel.TradeViewModel

data class TopLevelRoute(
    val label: String,
    val route: Any,
    val icon: ImageVector,
)

val topLevelRoutes = listOf(
    TopLevelRoute("Browse", BrowseRoute, Icons.Default.Search),
    TopLevelRoute("Listings", ListingsRoute, Icons.Default.List),
    TopLevelRoute("Trade", TradeRoute, Icons.Default.SwapHoriz),
    TopLevelRoute("Profile", ProfileRoute, Icons.Default.Person),
)

@Composable
fun SwapMeetApp() {
    val navController = rememberNavController()
    val tradeViewModel: TradeViewModel = viewModel()
    val incomingTrades by tradeViewModel.incomingTrades.collectAsState()
    val pendingCount = incomingTrades.size

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                topLevelRoutes.forEach { topLevelRoute ->
                    val isTradeTab = topLevelRoute.route == TradeRoute
                    NavigationBarItem(
                        icon = {
                            if (isTradeTab && pendingCount > 0) {
                                BadgedBox(
                                    badge = {
                                        Badge { Text(text = pendingCount.toString()) }
                                    },
                                    content = {
                                        Icon(topLevelRoute.icon, contentDescription = topLevelRoute.label)
                                    }
                                )
                            } else {
                                Icon(topLevelRoute.icon, contentDescription = topLevelRoute.label)
                            }
                        },
                        label = { Text(topLevelRoute.label) },
                        selected = currentDestination?.hasRoute(topLevelRoute.route::class) == true,
                        onClick = {
                            navController.navigate(topLevelRoute.route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                            // restoreState brings back any detail screens that were
                            // stacked on this tab; a tab tap should always land on
                            // the tab's root, so pop anything above it.
                            navController.popBackStack(
                                route = topLevelRoute.route,
                                inclusive = false,
                            )
                        }
                    )
                }
            }
        },
        content = { innerPadding ->
            SwapMeetNavGraph(
                navController = navController,
                // The app draws edge-to-edge, so the window no longer resizes for
                // the keyboard on its own. imePadding shrinks every screen above
                // the keyboard; consuming the bottom bar's share first stops that
                // height being counted twice.
                modifier = Modifier
                    .padding(innerPadding)
                    .consumeWindowInsets(
                        PaddingValues(bottom = innerPadding.calculateBottomPadding()),
                    )
                    .imePadding(),
                tradeViewModel = tradeViewModel,
            )
        }
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SwapMeetAppPreview() {
    SwapMeetTheme {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    topLevelRoutes.forEachIndexed { index, topLevelRoute ->
                        NavigationBarItem(
                            icon = { Icon(topLevelRoute.icon, contentDescription = topLevelRoute.label) },
                            label = { Text(topLevelRoute.label) },
                            selected = index == 0,
                            onClick = {}
                        )
                    }
                }
            },
            content = { innerPadding ->
                ProfileScreen(modifier = Modifier.padding(innerPadding))
            }
        )
    }
}
