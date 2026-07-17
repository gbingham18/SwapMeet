package com.grantbingham.swapmeet.ui.previews

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.grantbingham.swapmeet.data.InMemoryListingsRepository
import com.grantbingham.swapmeet.data.GeocodingRepository
import com.grantbingham.swapmeet.data.StorageRepository
import com.grantbingham.swapmeet.model.Category
import com.grantbingham.swapmeet.model.Condition
import com.grantbingham.swapmeet.model.Listing
import com.grantbingham.swapmeet.ui.screens.ListingCard
import com.grantbingham.swapmeet.ui.screens.ListingsScreen
import com.grantbingham.swapmeet.ui.theme.SwapMeetTheme
import com.grantbingham.swapmeet.ui.viewmodel.ListingsViewModel

@Suppress("ViewModelConstructorInComposable")
@Preview(showBackground = true)
@Composable
fun ListingsScreenPreview() {
    SwapMeetTheme {
        ListingsScreen(
            viewModel = ListingsViewModel(InMemoryListingsRepository(), StorageRepository(), GeocodingRepository()),
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ListingCardPreview() {
    SwapMeetTheme {
        ListingCard(
            listing = Listing(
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
            onDelete = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DeleteListingDialogPreview() {
    SwapMeetTheme {
        AlertDialog(
            onDismissRequest = {},
            title = { Text(text = "Delete Listing") },
            text = { Text(text = "Are you sure you want to delete \"BC Racing Coilovers (S550 Mustang)\"?") },
            confirmButton = {
                TextButton(onClick = {}) {
                    Text(text = "Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = {}) {
                    Text(text = "Cancel")
                }
            },
        )
    }
}
