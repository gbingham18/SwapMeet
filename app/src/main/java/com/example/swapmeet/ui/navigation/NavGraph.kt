package com.example.swapmeet.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.swapmeet.ui.screens.BrowseScreen
import com.example.swapmeet.ui.screens.ChatScreen
import com.example.swapmeet.ui.screens.CreateListingScreen
import com.example.swapmeet.ui.screens.ListingDetailScreen
import com.example.swapmeet.ui.screens.ListingsScreen
import com.example.swapmeet.ui.screens.ProfileScreen
import com.example.swapmeet.ui.screens.ProposeTradeScreen
import com.example.swapmeet.ui.screens.TradeDetailScreen
import com.example.swapmeet.ui.screens.TradeScreen
import com.example.swapmeet.ui.viewmodel.BrowseViewModel
import com.example.swapmeet.ui.viewmodel.ListingsViewModel
import com.example.swapmeet.ui.viewmodel.MessageViewModel
import com.example.swapmeet.ui.viewmodel.TradeViewModel

@Composable
fun SwapMeetNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    listingsViewModel: ListingsViewModel = viewModel(),
    browseViewModel: BrowseViewModel = viewModel(),
    tradeViewModel: TradeViewModel = viewModel(),
    messageViewModel: MessageViewModel = viewModel(),
) {
    NavHost(
        navController = navController,
        startDestination = ProfileRoute,
        modifier = modifier,
    ) {
        composable<ProfileRoute> { ProfileScreen() }
        composable<BrowseRoute> {
            BrowseScreen(
                viewModel = browseViewModel,
                onListingClick = { listingId ->
                    navController.navigate(ListingDetailRoute(listingId))
                },
            )
        }
        composable<ListingsRoute> {
            ListingsScreen(
                viewModel = listingsViewModel,
                onListingClick = { listingId ->
                    navController.navigate(ListingDetailRoute(listingId))
                },
                onCreateClick = {
                    navController.navigate(CreateListingRoute)
                },
            )
        }
        composable<CreateListingRoute> {
            CreateListingScreen(
                onBack = { navController.popBackStack() },
                onSave = { listing ->
                    listingsViewModel.addListing(listing)
                    navController.popBackStack()
                },
            )
        }
        composable<EditListingRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<EditListingRoute>()
            val listing = listingsViewModel.getListingById(route.listingId)
            if (listing != null) {
                CreateListingScreen(
                    onBack = { navController.popBackStack() },
                    onSave = { updated ->
                        listingsViewModel.updateListing(updated)
                        navController.popBackStack()
                    },
                    existingListing = listing,
                )
            }
        }
        composable<ListingDetailRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<ListingDetailRoute>()
            val listing = listingsViewModel.getListingById(route.listingId)
                ?: browseViewModel.getListingById(route.listingId)
            if (listing != null) {
                val isOwn = listing.ownerId == com.example.swapmeet.data.UserSession.currentUserId
                ListingDetailScreen(
                    listing = listing,
                    onBack = { navController.popBackStack() },
                    onProposeTrade = if (!isOwn) {
                        { navController.navigate(ProposeTradeRoute(listing.id)) }
                    } else {
                        null
                    },
                    onEdit = if (isOwn) {
                        { navController.navigate(EditListingRoute(listing.id)) }
                    } else {
                        null
                    },
                )
            }
        }
        composable<TradeRoute> {
            TradeScreen(
                viewModel = tradeViewModel,
                onTradeClick = { tradeId ->
                    navController.navigate(TradeDetailRoute(tradeId))
                },
            )
        }
        composable<ProposeTradeRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<ProposeTradeRoute>()
            val targetListing = browseViewModel.getListingById(route.listingId)
            if (targetListing != null) {
                ProposeTradeScreen(
                    targetListing = targetListing,
                    listingsViewModel = listingsViewModel,
                    onBack = { navController.popBackStack() },
                    onSubmit = { trade ->
                        tradeViewModel.addTrade(trade)
                        navController.popBackStack()
                    },
                )
            }
        }
        composable<TradeDetailRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<TradeDetailRoute>()
            val trade = tradeViewModel.getTradeById(route.tradeId)
            if (trade != null) {
                val targetListing = listingsViewModel.getListingById(trade.targetListingId)
                    ?: browseViewModel.getListingById(trade.targetListingId)
                val resolvedListings = trade.offeredItems
                    .mapNotNull { item -> item.listingId }
                    .distinct()
                    .mapNotNull { id ->
                        val listing = listingsViewModel.getListingById(id)
                            ?: browseViewModel.getListingById(id)
                        if (listing != null) id to listing else null
                    }
                    .toMap()
                TradeDetailScreen(
                    trade = trade,
                    targetListing = targetListing,
                    resolvedListings = resolvedListings,
                    onBack = { navController.popBackStack() },
                    onAccept = {
                        tradeViewModel.acceptTrade(trade.id)
                        navController.popBackStack()
                        navController.navigate(ChatRoute(trade.id))
                    },
                    onDecline = {
                        tradeViewModel.declineTrade(trade.id)
                        navController.popBackStack()
                    },
                    onComplete = {
                        tradeViewModel.completeTrade(trade.id)
                        navController.popBackStack()
                    },
                    onAbandon = {
                        tradeViewModel.abandonTrade(trade.id)
                        navController.popBackStack()
                    },
                    onOpenChat = {
                        navController.navigate(ChatRoute(trade.id))
                    },
                )
            }
        }
        composable<ChatRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<ChatRoute>()
            val trade = tradeViewModel.getTradeById(route.tradeId)
            if (trade != null) {
                ChatScreen(
                    trade = trade,
                    messagesFlow = messageViewModel.getMessages(route.tradeId),
                    onBack = { navController.popBackStack() },
                    onSendMessage = { text ->
                        messageViewModel.sendMessage(route.tradeId, text)
                    },
                    onComplete = {
                        tradeViewModel.completeTrade(trade.id)
                        navController.popBackStack()
                    },
                    onAbandon = {
                        tradeViewModel.abandonTrade(trade.id)
                        navController.popBackStack()
                    },
                )
            }
        }
    }
}
