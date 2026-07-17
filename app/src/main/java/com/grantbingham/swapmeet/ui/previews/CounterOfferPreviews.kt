package com.grantbingham.swapmeet.ui.previews

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.grantbingham.swapmeet.data.GeocodingRepository
import com.grantbingham.swapmeet.data.InMemoryListingsRepository
import com.grantbingham.swapmeet.data.StorageRepository
import com.grantbingham.swapmeet.model.Category
import com.grantbingham.swapmeet.model.Condition
import com.grantbingham.swapmeet.model.Listing
import com.grantbingham.swapmeet.model.Trade
import com.grantbingham.swapmeet.model.TradeItem
import com.grantbingham.swapmeet.model.TradeStatus
import com.grantbingham.swapmeet.ui.screens.CounterOfferScreen
import com.grantbingham.swapmeet.ui.theme.SwapMeetTheme
import com.grantbingham.swapmeet.ui.viewmodel.ListingsViewModel

@Suppress("ViewModelConstructorInComposable")
@Preview(showBackground = true)
@Composable
fun CounterOfferScreenPreview() {
    SwapMeetTheme {
        CounterOfferScreen(
            originalTrade = Trade(
                id = "trade1",
                proposerId = "user2",
                proposerName = "Alex Rivera",
                recipientId = "user1",
                recipientName = "Grant Bingham",
                offeredItems = listOf(
                    TradeItem(
                        listingId = "listing2",
                        photoUrls = emptyList(),
                        description = "Borla Exhaust System",
                    ),
                ),
                targetListingId = "listing1",
                targetListingTitle = "BC Racing Coilovers (S550 Mustang)",
                message = "Would love to trade for these!",
                status = TradeStatus.Pending,
            ),
            targetListing = Listing(
                id = "listing1",
                ownerId = "user1",
                title = "BC Racing Coilovers (S550 Mustang)",
                description = "BR Series, 30-way adjustable dampening.",
                photoUrls = emptyList(),
                condition = Condition.Good,
                category = Category.Suspension,
                rating = 4.5f,
                tradeCount = 3,
                views = 42,
                lookingFor = listOf("KW coilovers"),
                location = "Austin, TX",
            ),
            onBack = {},
            onSubmit = {},
            listingsViewModel = ListingsViewModel(InMemoryListingsRepository(), StorageRepository(), GeocodingRepository()),
        )
    }
}
