package com.grantbingham.swapmeet.ui.screens

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.grantbingham.swapmeet.R
import com.grantbingham.swapmeet.data.GeocodingRepository
import com.grantbingham.swapmeet.data.InMemoryListingsRepository
import com.grantbingham.swapmeet.data.StorageRepository
import com.grantbingham.swapmeet.model.Condition
import com.grantbingham.swapmeet.model.Listing
import com.grantbingham.swapmeet.ui.previews.previewCoiloverListing
import com.grantbingham.swapmeet.ui.previews.previewBrowseListings
import com.grantbingham.swapmeet.ui.theme.SwapMeetTheme
import com.grantbingham.swapmeet.ui.viewmodel.ListingsViewModel

@Composable
fun ListingsScreen(
    modifier: Modifier = Modifier,
    viewModel: ListingsViewModel = viewModel(),
    onListingClick: (String) -> Unit = {},
    onCreateClick: () -> Unit = {},
) {
    val isLoading by viewModel.isLoading.collectAsState()
    val listings by viewModel.listings.collectAsState()
    var listingToDelete by remember { mutableStateOf<Listing?>(null) }

    if (listingToDelete != null) {
        AlertDialog(
            onDismissRequest = { listingToDelete = null },
            title = { Text(text = "Delete Listing") },
            text = { Text(text = "Are you sure you want to delete \"${listingToDelete!!.title}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.removeListing(listingToDelete!!.id)
                    listingToDelete = null
                }) {
                    Text(text = "Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { listingToDelete = null }) {
                    Text(text = "Cancel")
                }
            },
        )
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onCreateClick) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Create listing",
                )
            }
        },
        modifier = modifier,
        content = { innerPadding ->
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            } else if (listings.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "No listings yet",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                        Text(
                            text = "Tap + to create your first listing",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        top = 16.dp,
                        end = 16.dp,
                        bottom = innerPadding.calculateBottomPadding() + 16.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(listings) { listing ->
                        ListingCard(
                            listing = listing,
                            onClick = { onListingClick(listing.id) },
                            onDelete = { listingToDelete = listing },
                        )
                    }
                }
            }
        }
    )
}

@Composable
fun ListingCard(
    listing: Listing,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    onDelete: (() -> Unit)? = null,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        content = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                content = {
                    if (listing.photoUrls.isNotEmpty()) {
                        val pagerState = rememberPagerState(
                            pageCount = { listing.photoUrls.size },
                        )
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize(),
                            pageContent = { page ->
                                AsyncImage(
                                    model = Uri.parse(listing.photoUrls[page]),
                                    contentDescription = "${listing.title} photo ${page + 1}",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop,
                                )
                            },
                        )
                        if (listing.photoUrls.size > 1) {
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                content = {
                                    repeat(listing.photoUrls.size) { index ->
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .background(
                                                    color = if (pagerState.currentPage == index) {
                                                        Color.White
                                                    } else {
                                                        Color.White.copy(alpha = 0.5f)
                                                    },
                                                    shape = CircleShape,
                                                ),
                                        )
                                    }
                                }
                            )
                        }
                    } else {
                        Image(
                            painter = painterResource(R.drawable.ic_listing_placeholder),
                            contentDescription = listing.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                        )
                    }

                    if (onDelete != null) {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.align(Alignment.TopEnd),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete listing",
                                tint = Color.White,
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomStart)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.7f),
                                    ),
                                )
                            )
                            .padding(12.dp),
                        content = {
                            Column(
                                content = {
                                    Text(
                                        text = listing.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        content = {
                                            Icon(
                                                imageVector = Icons.Default.LocationOn,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp),
                                                tint = Color.White.copy(alpha = 0.8f),
                                            )
                                            Text(
                                                text = listing.location,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White.copy(alpha = 0.8f),
                                            )
                                        }
                                    )
                                }
                            )
                        }
                    )
                }
            )
        }
    )
}

@Composable
fun ConditionBadge(condition: Condition) {
    val label = when (condition) {
        Condition.New -> "New"
        Condition.LikeNew -> "Like New"
        Condition.Good -> "Good"
        Condition.Fair -> "Fair"
        Condition.Poor -> "Poor"
    }

    Card(
        shape = RoundedCornerShape(4.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}

@Suppress("ViewModelConstructorInComposable")
@Preview(showBackground = true)
@Composable
fun ListingsScreenPreview() {
    SwapMeetTheme {
        ListingsScreen(
            viewModel = ListingsViewModel(
                InMemoryListingsRepository(initialListings = previewBrowseListings),
                StorageRepository(),
                GeocodingRepository(),
            ),
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ListingCardPreview() {
    SwapMeetTheme {
        ListingCard(
            listing = previewCoiloverListing,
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

