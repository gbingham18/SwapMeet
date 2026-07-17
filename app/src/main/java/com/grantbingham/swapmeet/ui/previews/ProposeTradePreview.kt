package com.grantbingham.swapmeet.ui.previews

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.grantbingham.swapmeet.data.GeocodingRepository
import com.grantbingham.swapmeet.data.InMemoryListingsRepository
import com.grantbingham.swapmeet.data.StorageRepository
import com.grantbingham.swapmeet.model.Category
import com.grantbingham.swapmeet.model.Condition
import com.grantbingham.swapmeet.model.Listing
import com.grantbingham.swapmeet.ui.screens.ProposeTradeScreen
import com.grantbingham.swapmeet.ui.theme.SwapMeetTheme
import com.grantbingham.swapmeet.ui.viewmodel.ListingsViewModel

@Suppress("ViewModelConstructorInComposable")
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ProposeTradeScreenPreview() {
    SwapMeetTheme {
        ProposeTradeScreen(
            listingsViewModel = ListingsViewModel(InMemoryListingsRepository(), StorageRepository(), GeocodingRepository()),
            targetListing = Listing(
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
            onBack = {},
            onSubmit = {},
        )
    }
}
