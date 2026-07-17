package com.grantbingham.swapmeet.ui.previews

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.grantbingham.swapmeet.model.Category
import com.grantbingham.swapmeet.model.Condition
import com.grantbingham.swapmeet.model.Listing
import com.grantbingham.swapmeet.ui.screens.CreateListingScreen
import com.grantbingham.swapmeet.ui.theme.SwapMeetTheme

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CreateListingScreenPreview() {
    SwapMeetTheme {
        CreateListingScreen(
            onBack = {},
            onSave = {},
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun EditListingScreenPreview() {
    SwapMeetTheme {
        CreateListingScreen(
            onBack = {},
            onSave = {},
            existingListing = Listing(
                id = "1",
                ownerId = "user1",
                ownerName = "Grant Bingham",
                title = "BC Racing Coilovers (S550 Mustang)",
                description = "BR Series, 30-way adjustable dampening. 8k miles on them. Includes camber plates.",
                photoUrls = emptyList(),
                condition = Condition.Good,
                category = Category.Suspension,
                rating = 4.5f,
                tradeCount = 3,
                views = 42,
                lookingFor = listOf("KW coilovers", "Air suspension kit"),
                location = "Austin, TX",
            ),
        )
    }
}
