package com.grantbingham.swapmeet.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.grantbingham.swapmeet.ui.screens.BrowseScreen
import com.grantbingham.swapmeet.ui.screens.ChatScreen
import com.grantbingham.swapmeet.ui.screens.CounterOfferScreen
import com.grantbingham.swapmeet.ui.screens.CreateListingScreen
import com.grantbingham.swapmeet.ui.screens.ListingDetailScreen
import com.grantbingham.swapmeet.ui.screens.ListingsScreen
import com.grantbingham.swapmeet.ui.screens.ProfileScreen
import com.grantbingham.swapmeet.ui.screens.ProposeTradeScreen
import com.grantbingham.swapmeet.ui.screens.TradeDetailContent
import com.grantbingham.swapmeet.ui.screens.TradeDetailScreen
import com.grantbingham.swapmeet.ui.screens.TradeScreen
import com.grantbingham.swapmeet.ui.viewmodel.BrowseViewModel
import com.grantbingham.swapmeet.ui.viewmodel.ListingsViewModel
import com.grantbingham.swapmeet.ui.viewmodel.MessageViewModel
import com.grantbingham.swapmeet.ui.viewmodel.TradeViewModel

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
            val context = LocalContext.current
            val isSaving by listingsViewModel.isSaving.collectAsState()
            var saveFailed by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                listingsViewModel.saveComplete.collect { success ->
                    if (success) {
                        navController.popBackStack()
                    } else {
                        saveFailed = true
                    }
                }
            }

            CreateListingScreen(
                onBack = { navController.popBackStack() },
                onSave = { listing ->
                    listingsViewModel.addListing(context, listing)
                },
                isSaving = isSaving,
                saveFailed = saveFailed,
                onErrorShown = { saveFailed = false },
            )
        }
        composable<EditListingRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<EditListingRoute>()
            val listing = listingsViewModel.getListingById(route.listingId)
            if (listing != null) {
                val context = LocalContext.current
                val isSaving by listingsViewModel.isSaving.collectAsState()
                val previousPhotoUrls = listing.photoUrls
                var saveFailed by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    listingsViewModel.saveComplete.collect { success ->
                        if (success) {
                            navController.popBackStack()
                        } else {
                            saveFailed = true
                        }
                    }
                }

                CreateListingScreen(
                    onBack = { navController.popBackStack() },
                    onSave = { updated ->
                        listingsViewModel.updateListing(context, updated, previousPhotoUrls)
                    },
                    existingListing = listing,
                    isSaving = isSaving,
                    saveFailed = saveFailed,
                    onErrorShown = { saveFailed = false },
                )
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }
        composable<ListingDetailRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<ListingDetailRoute>()
            val listing = listingsViewModel.getListingById(route.listingId)
                ?: browseViewModel.getListingById(route.listingId)
            if (listing != null) {
                val isOwn = listing.ownerId == com.grantbingham.swapmeet.data.UserSession.currentUserId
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
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }
        composable<TradeRoute> {
            TradeScreen(
                viewModel = tradeViewModel,
                onTradeClick = { tradeId ->
                    navController.navigate(TradeDetailRoute(tradeId))
                },
                // The Incoming tab shows the oldest queued trade in full detail
                // rather than a list of summary cards, reusing the detail route's
                // listing resolution and actions.
                incomingDetail = { trade ->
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
                    val isRecipient = trade.recipientId ==
                        com.grantbingham.swapmeet.data.UserSession.currentUserId
                    TradeDetailContent(
                        trade = trade,
                        targetListing = targetListing,
                        resolvedListings = resolvedListings,
                        onAccept = {
                            tradeViewModel.acceptTrade(trade.id)
                            navController.navigate(ChatRoute(trade.id))
                        },
                        onDecline = { tradeViewModel.declineTrade(trade.id) },
                        onComplete = { tradeViewModel.completeTrade(trade.id) },
                        onAbandon = { tradeViewModel.abandonTrade(trade.id) },
                        onRate = { userId, rating ->
                            tradeViewModel.rateUser(userId, rating)
                        },
                        onOpenChat = { navController.navigate(ChatRoute(trade.id)) },
                        onCounter = if (
                            isRecipient &&
                            trade.status == com.grantbingham.swapmeet.model.TradeStatus.Pending &&
                            trade.parentTradeId == null
                        ) {
                            { navController.navigate(CounterOfferRoute(trade.id)) }
                        } else {
                            null
                        },
                    )
                },
            )
        }
        composable<ProposeTradeRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<ProposeTradeRoute>()
            val targetListing = browseViewModel.getListingById(route.listingId)
            if (targetListing != null) {
                val context = LocalContext.current
                val isSubmitting by tradeViewModel.isSubmitting.collectAsState()
                var submitFailed by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    tradeViewModel.submitComplete.collect { success ->
                        if (success) {
                            navController.popBackStack()
                        } else {
                            submitFailed = true
                        }
                    }
                }

                ProposeTradeScreen(
                    targetListing = targetListing,
                    listingsViewModel = listingsViewModel,
                    onBack = { navController.popBackStack() },
                    onSubmit = { trade ->
                        tradeViewModel.addTrade(context, trade)
                    },
                    isSubmitting = isSubmitting,
                    submitFailed = submitFailed,
                    onErrorShown = { submitFailed = false },
                )
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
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
                val isRecipient = trade.recipientId == com.grantbingham.swapmeet.data.UserSession.currentUserId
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
                    onRate = { userId, rating ->
                        tradeViewModel.rateUser(userId, rating)
                    },
                    onOpenChat = {
                        navController.navigate(ChatRoute(trade.id))
                    },
                    // A counter can only be countered by accept/decline: one round,
                    // so the Counter action is hidden on trades that are themselves counters.
                    onCounter = if (
                        isRecipient &&
                        trade.status == com.grantbingham.swapmeet.model.TradeStatus.Pending &&
                        trade.parentTradeId == null
                    ) {
                        { navController.navigate(CounterOfferRoute(trade.id)) }
                    } else {
                        null
                    },
                )
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }
        composable<CounterOfferRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<CounterOfferRoute>()
            val originalTrade = tradeViewModel.getTradeById(route.tradeId)
            if (originalTrade != null) {
                val context = LocalContext.current
                val isSubmitting by tradeViewModel.isSubmitting.collectAsState()
                val targetListing = listingsViewModel.getListingById(originalTrade.targetListingId)
                    ?: browseViewModel.getListingById(originalTrade.targetListingId)
                val resolvedListings = originalTrade.offeredItems
                    .mapNotNull { item -> item.listingId }
                    .distinct()
                    .mapNotNull { id ->
                        val listing = listingsViewModel.getListingById(id)
                            ?: browseViewModel.getListingById(id)
                        if (listing != null) id to listing else null
                    }
                    .toMap()

                var submitFailed by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    tradeViewModel.submitComplete.collect { success ->
                        if (success) {
                            navController.popBackStack()
                        } else {
                            submitFailed = true
                        }
                    }
                }

                CounterOfferScreen(
                    originalTrade = originalTrade,
                    targetListing = targetListing,
                    resolvedListings = resolvedListings,
                    onBack = { navController.popBackStack() },
                    onSubmit = { counterTrade ->
                        tradeViewModel.counterTrade(context, counterTrade, originalTrade.id)
                    },
                    isSubmitting = isSubmitting,
                    submitFailed = submitFailed,
                    onErrorShown = { submitFailed = false },
                )
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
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
                    onRate = { userId, rating ->
                        tradeViewModel.rateUser(userId, rating)
                    },
                )
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }
    }
}
