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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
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

// The tab that owns the screen currently showing. Browse is the start
// destination and sits under every other tab's screens, so it is only the
// current tab when no other tab root is on the back stack.
private fun NavController.currentTabRoute(): Any {
    // The bottom bar is composed before NavHost has set the graph, and the
    // back stack can't be queried until then.
    if (currentBackStackEntry == null) return BrowseRoute
    return topLevelRoutes
        .map(transform = { it.route })
        .lastOrNull(predicate = { it != BrowseRoute && isOnBackStack(it) })
        ?: BrowseRoute
}

// getBackStackEntry throws when the route isn't on the back stack; there is
// no public query that returns null instead.
private fun NavController.isOnBackStack(route: Any): Boolean {
    return try {
        getBackStackEntry(route)
        true
    } catch (_: IllegalArgumentException) {
        false
    }
}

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
                // Keyed on the current entry so the highlighted tab is worked
                // out again after every navigation.
                val currentTabRoute = remember(
                    navBackStackEntry,
                    calculation = { navController.currentTabRoute() },
                )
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
                        selected = topLevelRoute.route == currentTabRoute,
                        onClick = {
                            if (topLevelRoute.route == navController.currentTabRoute()) {
                                // Tapping the tab you're already in goes back to
                                // its root, closing any detail screens.
                                navController.popBackStack(
                                    route = topLevelRoute.route,
                                    inclusive = false,
                                )
                            } else {
                                // Switching tabs saves the screens stacked on the
                                // tab being left and restores the ones on the tab
                                // being opened, so an open chat is still open
                                // when you come back to Trade.
                                navController.navigate(
                                    route = topLevelRoute.route,
                                    builder = {
                                        popUpTo(
                                            id = navController.graph.startDestinationId,
                                            popUpToBuilder = { saveState = true },
                                        )
                                        launchSingleTop = true
                                        restoreState = true
                                    },
                                )
                            }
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
