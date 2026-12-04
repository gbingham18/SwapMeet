package com.grantbingham.swapmeet.ui.screens

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.grantbingham.swapmeet.R
import com.grantbingham.swapmeet.model.Condition
import com.grantbingham.swapmeet.model.Listing
import com.grantbingham.swapmeet.model.Trade
import com.grantbingham.swapmeet.model.TradeItem
import com.grantbingham.swapmeet.model.TradeStatus
import com.grantbingham.swapmeet.model.cashLabel
import com.grantbingham.swapmeet.model.otherPartyDisplayName
import com.grantbingham.swapmeet.ui.previews.previewCoiloverListing
import com.grantbingham.swapmeet.ui.previews.previewPendingTrade
import com.grantbingham.swapmeet.ui.previews.previewResolvedListings
import com.grantbingham.swapmeet.ui.theme.SwapMeetTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradeDetailScreen(
    trade: Trade,
    targetListing: Listing?,
    resolvedListings: Map<String, Listing>,
    onBack: () -> Unit,
    onMessage: () -> Unit,
    onDecline: () -> Unit,
    onComplete: () -> Unit,
    onAbandon: () -> Unit,
    onRate: (String, Float) -> Unit,
    modifier: Modifier = Modifier,
    onOpenChat: (() -> Unit)? = null,
    onCancel: (() -> Unit)? = null,
    currentUserId: String = com.grantbingham.swapmeet.data.UserSession.currentUserId,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Trade Details") },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        content = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                            )
                        }
                    )
                },
            )
        },
        modifier = modifier,
        content = { innerPadding ->
            TradeDetailContent(
                trade = trade,
                targetListing = targetListing,
                resolvedListings = resolvedListings,
                onMessage = onMessage,
                onDecline = onDecline,
                onComplete = onComplete,
                onAbandon = onAbandon,
                onRate = onRate,
                onOpenChat = onOpenChat,
                onCancel = onCancel,
                currentUserId = currentUserId,
                modifier = Modifier.padding(innerPadding),
            )
        }
    )
}

/**
 * The full trade detail body (scrollable content plus the status-dependent action
 * bar), without any app bar. Rendered inside [TradeDetailScreen]'s Scaffold.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradeDetailContent(
    trade: Trade,
    targetListing: Listing?,
    resolvedListings: Map<String, Listing>,
    onMessage: () -> Unit,
    onDecline: () -> Unit,
    onComplete: () -> Unit,
    onAbandon: () -> Unit,
    onRate: (String, Float) -> Unit,
    modifier: Modifier = Modifier,
    onOpenChat: (() -> Unit)? = null,
    onCancel: (() -> Unit)? = null,
    currentUserId: String = com.grantbingham.swapmeet.data.UserSession.currentUserId,
) {
    val isRecipient = trade.recipientId == currentUserId
    val otherPartyName = trade.otherPartyDisplayName(currentUserId)

    // In a counter the proposer/recipient roles are flipped but the goods are
    // not: the target still belongs to the counter's proposer (they own the
    // listing being asked for) and the offered items to its recipient (the
    // original proposer). Labels key off ownership, not role.
    val isCounter = trade.parentTradeId != null
    val targetLabel = when {
        isCounter && isRecipient -> "Their item"
        isCounter -> "Your item"
        isRecipient -> "Wants your"
        else -> "You want"
    }
    val offerLabel = when {
        isCounter && isRecipient -> "Your offer"
        isCounter -> "Their offer"
        isRecipient -> "Offering"
        else -> "Your offer"
    }
    val messageLabel = when {
        isCounter && isRecipient -> "What they want"
        isCounter -> "What you asked for"
        else -> "Message"
    }

    var showCompleteDialog by remember { mutableStateOf(false) }
    var showAbandonDialog by remember { mutableStateOf(false) }
    var showRatingDialog by remember { mutableStateOf(false) }
    var showCancelDialog by remember { mutableStateOf(false) }

    if (showCancelDialog && onCancel != null) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text(text = "Cancel Trade") },
            text = { Text(text = "Cancel this trade offer? The other trader will no longer be able to respond to it.") },
            confirmButton = {
                TextButton(onClick = {
                    showCancelDialog = false
                    onCancel()
                }) {
                    Text(text = "Cancel Trade")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) {
                    Text(text = "Keep Offer")
                }
            },
        )
    }

    if (showCompleteDialog) {
        AlertDialog(
            onDismissRequest = { showCompleteDialog = false },
            title = { Text(text = "Complete Trade") },
            text = { Text(text = "Mark this trade as complete? This means the exchange happened successfully.") },
            confirmButton = {
                TextButton(onClick = {
                    showCompleteDialog = false
                    showRatingDialog = true
                }) {
                    Text(text = "Complete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCompleteDialog = false }) {
                    Text(text = "Cancel")
                }
            },
        )
    }

    if (showRatingDialog) {
        val otherUserId = if (isRecipient) trade.proposerId else trade.recipientId
        val otherUserName = if (isRecipient) trade.proposerName else trade.recipientName
        RatingDialog(
            otherUserName = otherUserName,
            onRate = { rating ->
                onRate(otherUserId, rating)
                showRatingDialog = false
                onComplete()
            },
            onDismiss = {
                showRatingDialog = false
                onComplete()
            },
        )
    }

    if (showAbandonDialog) {
        AlertDialog(
            onDismissRequest = { showAbandonDialog = false },
            title = { Text(text = "Abandon Trade") },
            text = { Text(text = "Are you sure you want to abandon this trade?") },
            confirmButton = {
                TextButton(onClick = {
                    showAbandonDialog = false
                    onAbandon()
                }) {
                    Text(text = "Abandon")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAbandonDialog = false }) {
                    Text(text = "Cancel")
                }
            },
        )
    }

    Column(
        modifier = modifier.fillMaxSize(),
        content = {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                content = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        content = {
                            Text(
                                text = if (isRecipient) "From $otherPartyName" else "To $otherPartyName",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            TradeStatusBadge(status = trade.status)
                        }
                    )

                    if (trade.parentTradeId != null) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            ),
                            content = {
                                Text(
                                    text = if (isRecipient) {
                                        "Your offer was countered"
                                    } else {
                                        "You countered — waiting for a response"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                        )
                    }

                    HorizontalDivider()

                    Text(
                        text = targetLabel,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    if (targetListing != null) {
                        CompactListingCard(listing = targetListing)
                    } else {
                        Text(
                            text = trade.targetListingTitle,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }

                    HorizontalDivider()

                    Text(
                        text = offerLabel,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    trade.offeredItems.forEach { item ->
                        if (item.listingId != null) {
                            val listing = resolvedListings[item.listingId]
                            if (listing != null) {
                                CompactListingCard(listing = listing)
                            }
                        } else {
                            UnlistedItemCard(item = item)
                        }
                    }
                    if (trade.cashAmount > 0) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            content = {
                                Text(
                                    text = "${trade.cashLabel()} cash",
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        )
                    }

                    if (trade.message.isNotBlank()) {
                        HorizontalDivider()
                        Text(
                            text = messageLabel,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            content = {
                                Text(
                                    text = trade.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        )
                    }
                }
            )

            when (trade.status) {
                TradeStatus.Pending -> {
                    if (!isRecipient && onCancel != null) {
                        Surface(
                            tonalElevation = 3.dp,
                            content = {
                                OutlinedButton(
                                    onClick = { showCancelDialog = true },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    content = { Text(text = "Cancel Trade") }
                                )
                            }
                        )
                    }
                    if (isRecipient) {
                        Surface(
                            tonalElevation = 3.dp,
                            content = {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    content = {
                                        OutlinedButton(
                                            onClick = onDecline,
                                            modifier = Modifier.weight(1f),
                                            content = { Text(text = "Decline") }
                                        )
                                        // No accept or counter step: the recipient
                                        // either declines or opens a chat, and the
                                        // deal is worked out there.
                                        Button(
                                            onClick = onMessage,
                                            modifier = Modifier.weight(1f),
                                            content = {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.Chat,
                                                    contentDescription = null,
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(text = "Message")
                                            }
                                        )
                                    }
                                )
                            }
                        )
                    }
                }
                TradeStatus.Accepted -> {
                    Surface(
                        tonalElevation = 3.dp,
                        content = {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                if (onOpenChat != null) {
                                    Button(
                                        onClick = onOpenChat,
                                        modifier = Modifier.fillMaxWidth(),
                                        content = {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                                contentDescription = null,
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(text = "Open Chat")
                                        }
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    content = {
                                        OutlinedButton(
                                            onClick = { showAbandonDialog = true },
                                            modifier = Modifier.weight(1f),
                                            content = { Text(text = "Abandon") }
                                        )
                                        Button(
                                            onClick = { showCompleteDialog = true },
                                            modifier = Modifier.weight(1f),
                                            content = { Text(text = "Complete Trade") }
                                        )
                                    }
                                )
                            }
                        }
                    )
                }
                else -> {}
            }
        }
    )
}

@Composable
private fun CompactListingCard(listing: Listing) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        content = {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = {
                    if (listing.photoUrls.isNotEmpty()) {
                        AsyncImage(
                            model = Uri.parse(listing.photoUrls.first()),
                            contentDescription = listing.title,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop,
                        )
                    } else {
                        Image(
                            painter = painterResource(R.drawable.ic_listing_placeholder),
                            contentDescription = listing.title,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop,
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        content = {
                            Text(
                                text = listing.title,
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = listing.location,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    )
                    ConditionBadge(condition = listing.condition)
                }
            )
        }
    )
}

@Composable
private fun UnlistedItemCard(item: TradeItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        content = {
            Column(
                content = {
                    if (item.photoUrls.isNotEmpty()) {
                        AsyncImage(
                            model = Uri.parse(item.photoUrls.first()),
                            contentDescription = "Unlisted item",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            contentScale = ContentScale.Crop,
                        )
                    }
                    if (item.description.isNotBlank()) {
                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            )
        }
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun TradeDetailPendingPreview() {
    SwapMeetTheme {
        TradeDetailScreen(
            trade = previewPendingTrade,
            targetListing = previewCoiloverListing,
            resolvedListings = previewResolvedListings,
            onBack = {},
            onMessage = {},
            onDecline = {},
            onComplete = {},
            onAbandon = {},
            onRate = { _, _ -> },
            currentUserId = "user1",
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun TradeDetailAcceptedPreview() {
    SwapMeetTheme {
        TradeDetailScreen(
            trade = previewPendingTrade.copy(status = TradeStatus.Accepted),
            targetListing = previewCoiloverListing,
            resolvedListings = previewResolvedListings,
            onBack = {},
            onMessage = {},
            onDecline = {},
            onComplete = {},
            onAbandon = {},
            onRate = { _, _ -> },
            onOpenChat = {},
            currentUserId = "user1",
        )
    }
}

