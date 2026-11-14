package com.grantbingham.swapmeet.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.grantbingham.swapmeet.model.User
import com.grantbingham.swapmeet.ui.screens.BrowseScreen
import com.grantbingham.swapmeet.ui.screens.ChatScreen
import com.grantbingham.swapmeet.ui.screens.CreateListingScreen
import com.grantbingham.swapmeet.ui.screens.ListingDetailScreen
import com.grantbingham.swapmeet.ui.screens.ListingsScreen
import com.grantbingham.swapmeet.ui.screens.ProfileScreen
import com.grantbingham.swapmeet.ui.screens.ProposeTradeScreen
import com.grantbingham.swapmeet.ui.screens.TermsScreen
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
        startDestination = BrowseRoute,
        modifier = modifier,
    ) {
        composable<ProfileRoute> {
            ProfileScreen(
                onShowTerms = { navController.navigate(TermsRoute) },
            )
        }
        composable<TermsRoute> {
            TermsScreen(
                onBack = { navController.popBackStack() },
            )
        }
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
                val ownerStats by produceState<User?>(initialValue = null, key1 = listing.ownerId) {
                    value = com.grantbingham.swapmeet.data.UserSession.getUserStats(listing.ownerId)
                }
                // Count one view per visit by someone other than the owner. The
                // saved flag keeps it from counting again when the viewer comes
                // back from the Propose Trade screen.
                var viewRecorded by rememberSaveable { mutableStateOf(false) }
                LaunchedEffect(listing.id) {
                    if (!isOwn && !viewRecorded) {
                        viewRecorded = true
                        listingsViewModel.recordView(listing.id)
                    }
                }
                ListingDetailScreen(
                    listing = listing,
                    ownerStats = ownerStats,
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
                    // "Message" is the only way forward on an offer: it moves the
                    // trade into discussion (stored as Accepted) and opens the chat.
                    onMessage = {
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
                    onCancel = if (
                        !isRecipient &&
                        trade.status == com.grantbingham.swapmeet.model.TradeStatus.Pending
                    ) {
                        {
                            tradeViewModel.cancelTrade(trade.id)
                            navController.popBackStack()
                        }
                    } else {
                        null
                    },
                )
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }
        composable<ChatRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<ChatRoute>()
            val trade = tradeViewModel.getTradeById(route.tradeId)
            if (trade != null) {
                val context = LocalContext.current
                val isSendingAttachment by messageViewModel.isSendingAttachment.collectAsState()
                var attachmentFailed by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    messageViewModel.attachmentFailed.collect { attachmentFailed = true }
                }

                ChatScreen(
                    trade = trade,
                    onSendAttachment = { uri ->
                        messageViewModel.sendAttachment(context, route.tradeId, uri)
                    },
                    onShareContact = { messageViewModel.sendContact(route.tradeId) },
                    isSendingAttachment = isSendingAttachment,
                    attachmentFailed = attachmentFailed,
                    onErrorShown = { attachmentFailed = false },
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
