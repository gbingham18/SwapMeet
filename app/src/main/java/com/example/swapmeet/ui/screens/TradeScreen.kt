package com.example.swapmeet.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Card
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
import com.example.swapmeet.model.Trade
import com.example.swapmeet.model.TradeStatus
import com.example.swapmeet.data.InMemoryTradeRepository
import com.example.swapmeet.ui.theme.SwapMeetTheme
import com.example.swapmeet.ui.viewmodel.TradeViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradeScreen(
    modifier: Modifier = Modifier,
    viewModel: TradeViewModel = viewModel(),
    onTradeClick: (String) -> Unit = {},
) {
    val incoming by viewModel.incomingTrades.collectAsState()
    val outgoing by viewModel.outgoingTrades.collectAsState()
    val archived by viewModel.archivedTrades.collectAsState()
    val pagerState = rememberPagerState(pageCount = { 3 })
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
                    Tab(
                        selected = pagerState.currentPage == 2,
                        onClick = { scope.launch { pagerState.animateScrollToPage(2) } },
                        text = { Text(text = "Archive") },
                    )
                }
            )

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                pageContent = { page ->
                    val trades = when (page) {
                        0 -> incoming
                        1 -> outgoing
                        else -> archived
                    }
                    val emptyMessage = when (page) {
                        0 -> "No incoming trade offers"
                        1 -> "No outgoing trade offers"
                        else -> "No archived trades"
                    }
                    TradeList(
                        trades = trades,
                        emptyMessage = emptyMessage,
                        currentUserId = viewModel.userId,
                        onTradeClick = onTradeClick,
                    )
                }
            )
        }
    )
}

@Composable
private fun TradeList(
    trades: List<Trade>,
    emptyMessage: String,
    currentUserId: String,
    onTradeClick: (String) -> Unit,
) {
    if (trades.isEmpty()) {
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
                    text = emptyMessage,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        )
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = {
                items(trades) { trade ->
                    TradeCard(
                        trade = trade,
                        currentUserId = currentUserId,
                        onClick = { onTradeClick(trade.id) },
                    )
                }
            }
        )
    }
}

@Composable
private fun TradeCard(
    trade: Trade,
    currentUserId: String,
    onClick: () -> Unit,
) {
    val isIncoming = trade.recipientId == currentUserId
    val otherPartyName = if (isIncoming) trade.proposerName else trade.recipientName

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
                                text = otherPartyName,
                                style = MaterialTheme.typography.titleMedium,
                            )
                            TradeStatusBadge(status = trade.status)
                        }
                    )
                    Text(
                        text = if (isIncoming) {
                            "Wants your ${trade.targetListingTitle}"
                        } else {
                            "You offered for ${trade.targetListingTitle}"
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
        TradeStatus.Accepted -> "Accepted"
        TradeStatus.Declined -> "Declined"
        TradeStatus.Completed -> "Completed"
        TradeStatus.Abandoned -> "Abandoned"
    }
    val color = when (status) {
        TradeStatus.Pending -> MaterialTheme.colorScheme.primary
        TradeStatus.Accepted -> MaterialTheme.colorScheme.tertiary
        TradeStatus.Declined -> MaterialTheme.colorScheme.error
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

@Preview(showBackground = true)
@Composable
fun TradeScreenPreview() {
    SwapMeetTheme {
        TradeScreen(
            viewModel = TradeViewModel(
                repository = InMemoryTradeRepository(),
                userId = "user1",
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
