package com.grantbingham.swapmeet.ui.previews

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.grantbingham.swapmeet.model.Category
import com.grantbingham.swapmeet.model.Condition
import com.grantbingham.swapmeet.model.Listing
import com.grantbingham.swapmeet.model.Trade
import com.grantbingham.swapmeet.model.TradeItem
import com.grantbingham.swapmeet.model.TradeStatus
import com.grantbingham.swapmeet.ui.screens.TradeDetailScreen
import com.grantbingham.swapmeet.ui.theme.SwapMeetTheme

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
            onRate = { _, _ -> },
            currentUserId = "user1",
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun TradeDetailCounterPreview() {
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
            onRate = { _, _ -> },
            onCounter = {},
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
            onRate = { _, _ -> },
            onOpenChat = {},
            currentUserId = "user1",
        )
    }
}
