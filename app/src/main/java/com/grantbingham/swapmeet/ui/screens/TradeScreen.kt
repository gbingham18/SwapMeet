package com.grantbingham.swapmeet.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.grantbingham.swapmeet.data.InMemoryTradeRepository
import com.grantbingham.swapmeet.model.Trade
import com.grantbingham.swapmeet.model.TradeStatus
import com.grantbingham.swapmeet.model.isIdentityRevealed
import com.grantbingham.swapmeet.model.offeredItemsSummary
import com.grantbingham.swapmeet.model.otherPartyDisplayName
import com.grantbingham.swapmeet.ui.previews.previewTrades
import com.grantbingham.swapmeet.ui.theme.SwapMeetTheme
import com.grantbingham.swapmeet.ui.viewmodel.TradeViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradeScreen(
    modifier: Modifier = Modifier,
    viewModel: TradeViewModel = viewModel(),
    onTradeClick: (String) -> Unit = {},
) {
    val isLoading by viewModel.isLoading.collectAsState()
    val incoming by viewModel.incomingTrades.collectAsState()
    val outgoing by viewModel.outgoingTrades.collectAsState()
    val pagerState = rememberPagerState(pageCount = { 2 })
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier.fillMaxSize(),
        content = {
            PrimaryTabRow(
                selectedTabIndex = pagerState.currentPage,
                tabs = {
                    Tab(
                        selected = pagerState.currentPage == 0,
                        onClick = { scope.launch { pagerState.animateScrollToPage(0) } },
                        text = { Text(text = "Incoming") },
                    )
                    Tab(
                        selected = pagerState.currentPage == 1,
                        onClick = { scope.launch { pagerState.animateScrollToPage(1) } },
                        text = { Text(text = "Outgoing") },
                    )
                }
            )

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                pageContent = { page ->
                    GroupedTradeList(
                        trades = if (page == 0) incoming else outgoing,
                        emptyMessage = if (page == 0) {
                            "No incoming trade offers"
                        } else {
                            "No outgoing trade offers"
                        },
                        currentUserId = viewModel.userId,
                        onTradeClick = onTradeClick,
                        isLoading = isLoading,
                    )
                }
            )
        }
    )
}

@Composable
private fun LoadingBox() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun EmptyTradesMessage(message: String) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        content = {
            Icon(
                imageVector = Icons.Default.SwapHoriz,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    )
}

/**
 * Trades grouped by the listing being asked for: on Incoming that is the
 * caller's own item other users want, on Outgoing it is the item the caller
 * wants. Every offer for the same item sits under one header so they can be
 * compared side by side.
 */
@Composable
private fun GroupedTradeList(
    trades: List<Trade>,
    emptyMessage: String,
    currentUserId: String,
    onTradeClick: (String) -> Unit,
    isLoading: Boolean = false,
) {
    if (isLoading) {
        LoadingBox()
    } else if (trades.isEmpty()) {
        EmptyTradesMessage(message = emptyMessage)
    } else {
        val groups = trades
            .groupBy { it.targetListingId }
            .values
            .sortedByDescending { group -> group.maxOf { it.createdAt } }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = {
                groups.forEach { group ->
                    item(key = "header-${group.first().targetListingId}") {
                        TradeGroupHeader(
                            title = group.first().targetListingTitle,
                            count = group.size,
                        )
                    }
                    items(group.sortedBy { it.createdAt }, key = { it.id }) { trade ->
                        TradeCard(
                            trade = trade,
                            currentUserId = currentUserId,
                            onClick = { onTradeClick(trade.id) },
                        )
                    }
                }
            }
        )
    }
}

@Composable
private fun TradeGroupHeader(
    title: String,
    count: Int,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        content = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            Text(
                text = if (count == 1) "1 offer" else "$count offers",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
    )
}

@Composable
private fun TradeCard(
    trade: Trade,
    currentUserId: String,
    onClick: () -> Unit,
) {
    val isIncoming = trade.recipientId == currentUserId
    // While the trade is anonymous the other party's name carries no
    // information, so the card leads with the offered items instead.
    val title = if (trade.isIdentityRevealed()) {
        trade.otherPartyDisplayName(currentUserId)
    } else {
        trade.offeredItemsSummary()
    }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        content = {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                content = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        content = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            TradeStatusBadge(status = trade.status)
                        }
                    )
                    Text(
                        text = when {
                            trade.parentTradeId != null && isIncoming ->
                                "Countered your offer for ${trade.targetListingTitle}"
                            trade.parentTradeId != null ->
                                "You countered their offer for ${trade.targetListingTitle}"
                            isIncoming -> "Offered for your ${trade.targetListingTitle}"
                            else -> "You offered for ${trade.targetListingTitle}"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (trade.message.isNotBlank()) {
                        Text(
                            text = trade.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            )
        }
    )
}

@Composable
fun TradeStatusBadge(status: TradeStatus) {
    val label = when (status) {
        TradeStatus.Pending -> "Pending"
        TradeStatus.Accepted -> "In discussion"
        TradeStatus.Declined -> "Declined"
        TradeStatus.Countered -> "Countered"
        TradeStatus.Cancelled -> "Cancelled"
        TradeStatus.Completed -> "Completed"
        TradeStatus.Abandoned -> "Abandoned"
    }
    val color = when (status) {
        TradeStatus.Pending -> MaterialTheme.colorScheme.primary
        TradeStatus.Accepted -> MaterialTheme.colorScheme.tertiary
        TradeStatus.Declined -> MaterialTheme.colorScheme.error
        TradeStatus.Countered -> MaterialTheme.colorScheme.secondary
        TradeStatus.Cancelled -> MaterialTheme.colorScheme.error
        TradeStatus.Completed -> MaterialTheme.colorScheme.tertiary
        TradeStatus.Abandoned -> MaterialTheme.colorScheme.error
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f)),
        content = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
        }
    )
}

@Suppress("ViewModelConstructorInComposable")
@Preview(showBackground = true)
@Composable
fun TradeScreenPreview() {
    SwapMeetTheme {
        TradeScreen(
            viewModel = TradeViewModel(
                repository = InMemoryTradeRepository(initialTrades = previewTrades),
                overrideUserId = "user1",
            ),
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TradeStatusBadgePreview() {
    SwapMeetTheme {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TradeStatusBadge(status = TradeStatus.Pending)
            TradeStatusBadge(status = TradeStatus.Accepted)
            TradeStatusBadge(status = TradeStatus.Declined)
            TradeStatusBadge(status = TradeStatus.Completed)
            TradeStatusBadge(status = TradeStatus.Abandoned)
        }
    }
}

