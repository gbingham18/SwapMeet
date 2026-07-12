package com.example.swapmeet.ui.screens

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
import com.example.swapmeet.R
import com.example.swapmeet.model.Category
import com.example.swapmeet.model.Condition
import com.example.swapmeet.model.Listing
import com.example.swapmeet.model.Trade
import com.example.swapmeet.model.TradeItem
import com.example.swapmeet.model.TradeStatus
import com.example.swapmeet.ui.theme.SwapMeetTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradeDetailScreen(
    trade: Trade,
    targetListing: Listing?,
    resolvedListings: Map<String, Listing>,
    onBack: () -> Unit,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    onComplete: () -> Unit,
    onAbandon: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenChat: (() -> Unit)? = null,
    currentUserId: String = com.example.swapmeet.data.UserSession.currentUserId,
) {
    val isRecipient = trade.recipientId == currentUserId

    var showCompleteDialog by remember { mutableStateOf(false) }
    var showAbandonDialog by remember { mutableStateOf(false) }

    if (showCompleteDialog) {
        AlertDialog(
            onDismissRequest = { showCompleteDialog = false },
            title = { Text(text = "Complete Trade") },
            text = { Text(text = "Mark this trade as complete? This means the exchange happened successfully.") },
            confirmButton = {
                TextButton(onClick = {
                    showCompleteDialog = false
                    onComplete()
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
        bottomBar = {
            when (trade.status) {
                TradeStatus.Pending -> {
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
                                        Button(
                                            onClick = onAccept,
                                            modifier = Modifier.weight(1f),
                                            content = { Text(text = "Accept") }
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
        },
        modifier = modifier,
        content = { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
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
                                text = if (isRecipient) "From ${trade.proposerName}" else "To ${trade.recipientName}",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            TradeStatusBadge(status = trade.status)
                        }
                    )

                    HorizontalDivider()

                    Text(
                        text = if (isRecipient) "Wants your" else "You want",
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
                        text = if (isRecipient) "Offering" else "Your offer",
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

                    if (trade.message.isNotBlank()) {
                        HorizontalDivider()
                        Text(
                            text = "Message",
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
            trade = Trade(
                id = "t1",
                proposerId = "user2",
                proposerName = "Alex Rivera",
                recipientId = "user1",
                recipientName = "Grant Bingham",
                offeredItems = listOf(
                    TradeItem(listingId = "b1", photoUrls = emptyList(), description = ""),
                ),
                targetListingId = "1",
                targetListingTitle = "BC Racing Coilovers (S550 Mustang)",
                message = "I'll trade my LS3 for your coilovers plus cash on your end?",
                status = TradeStatus.Pending,
            ),
            targetListing = Listing(
                id = "1",
                ownerId = "user1",
                title = "BC Racing Coilovers (S550 Mustang)",
                description = "BR Series, 30-way adjustable dampening. 8k miles on them.",
                photoUrls = emptyList(),
                condition = Condition.Good,
                category = Category.Suspension,
                rating = 4.5f,
                tradeCount = 3,
                views = 42,
                lookingFor = listOf("KW coilovers", "Air suspension kit"),
                location = "Austin, TX",
            ),
            resolvedListings = mapOf(
                "b1" to Listing(
                    id = "b1",
                    ownerId = "user2",
                    title = "LS3 6.2L V8 Crate Engine",
                    description = "Pulled from a 2010 Camaro SS. 45k miles, runs strong.",
                    photoUrls = emptyList(),
                    condition = Condition.Good,
                    category = Category.Engine,
                    rating = 4.7f,
                    tradeCount = 2,
                    views = 63,
                    lookingFor = listOf("LT1 engine", "Built 350"),
                    location = "Denver, CO",
                ),
            ),
            onBack = {},
            onAccept = {},
            onDecline = {},
            onComplete = {},
            onAbandon = {},
            currentUserId = "user1",
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun TradeDetailAcceptedPreview() {
    SwapMeetTheme {
        TradeDetailScreen(
            trade = Trade(
                id = "t1",
                proposerId = "user2",
                proposerName = "Alex Rivera",
                recipientId = "user1",
                recipientName = "Grant Bingham",
                offeredItems = listOf(
                    TradeItem(listingId = "b1", photoUrls = emptyList(), description = ""),
                ),
                targetListingId = "1",
                targetListingTitle = "BC Racing Coilovers (S550 Mustang)",
                message = "I'll trade my LS3 for your coilovers plus cash on your end?",
                status = TradeStatus.Accepted,
            ),
            targetListing = Listing(
                id = "1",
                ownerId = "user1",
                title = "BC Racing Coilovers (S550 Mustang)",
                description = "BR Series, 30-way adjustable dampening. 8k miles on them.",
                photoUrls = emptyList(),
                condition = Condition.Good,
                category = Category.Suspension,
                rating = 4.5f,
                tradeCount = 3,
                views = 42,
                lookingFor = listOf("KW coilovers", "Air suspension kit"),
                location = "Austin, TX",
            ),
            resolvedListings = mapOf(
                "b1" to Listing(
                    id = "b1",
                    ownerId = "user2",
                    title = "LS3 6.2L V8 Crate Engine",
                    description = "Pulled from a 2010 Camaro SS. 45k miles, runs strong.",
                    photoUrls = emptyList(),
                    condition = Condition.Good,
                    category = Category.Engine,
                    rating = 4.7f,
                    tradeCount = 2,
                    views = 63,
                    lookingFor = listOf("LT1 engine", "Built 350"),
                    location = "Denver, CO",
                ),
            ),
            onBack = {},
            onAccept = {},
            onDecline = {},
            onComplete = {},
            onAbandon = {},
            onOpenChat = {},
            currentUserId = "user1",
        )
    }
}
