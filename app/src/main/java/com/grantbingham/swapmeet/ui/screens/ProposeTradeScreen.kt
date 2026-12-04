package com.grantbingham.swapmeet.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.grantbingham.swapmeet.model.Condition
import com.grantbingham.swapmeet.model.Listing
import com.grantbingham.swapmeet.model.Trade
import com.grantbingham.swapmeet.model.TradeItem
import com.grantbingham.swapmeet.model.TradeStatus
import com.grantbingham.swapmeet.data.GeocodingRepository
import com.grantbingham.swapmeet.data.InMemoryListingsRepository
import com.grantbingham.swapmeet.data.StorageRepository
import com.grantbingham.swapmeet.data.UserSession
import com.grantbingham.swapmeet.ui.previews.previewEngineListing
import com.grantbingham.swapmeet.ui.previews.previewUserListings
import com.grantbingham.swapmeet.ui.theme.SwapMeetTheme
import com.grantbingham.swapmeet.ui.viewmodel.ListingsViewModel
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProposeTradeScreen(
    targetListing: Listing,
    onBack: () -> Unit,
    onSubmit: (Trade) -> Unit,
    modifier: Modifier = Modifier,
    listingsViewModel: ListingsViewModel = viewModel(),
    isSubmitting: Boolean = false,
    submitFailed: Boolean = false,
    onErrorShown: () -> Unit = {},
) {
    val userListings by listingsViewModel.listings.collectAsState()
    var selectedIds by rememberSaveable { mutableStateOf(listOf<String>()) }
    var message by rememberSaveable { mutableStateOf("") }
    var unlistedPhotoUri by rememberSaveable { mutableStateOf<String?>(null) }
    var cashInput by rememberSaveable { mutableStateOf("") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> uri?.let { unlistedPhotoUri = it.toString() } },
    )

    val hasUnlistedItem = unlistedPhotoUri != null
    val cashAmount = cashInput.toIntOrNull() ?: 0
    // Cash on its own is a valid offer: no items required.
    val isValid = selectedIds.isNotEmpty() || hasUnlistedItem || cashAmount > 0

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(submitFailed) {
        if (submitFailed) {
            snackbarHostState.showSnackbar(
                message = "Couldn't send your trade offer. Check your connection and try again.",
            )
            onErrorShown()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(text = "Propose Trade") },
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
            Surface(
                tonalElevation = 3.dp,
                content = {
                    Button(
                        onClick = {
                            val items = mutableListOf<TradeItem>()
                            selectedIds.forEach { id ->
                                items.add(
                                    TradeItem(
                                        listingId = id,
                                        photoUrls = emptyList(),
                                        description = "",
                                    )
                                )
                            }
                            if (hasUnlistedItem) {
                                items.add(
                                    TradeItem(
                                        listingId = null,
                                        photoUrls = listOfNotNull(unlistedPhotoUri),
                                        description = "",
                                    )
                                )
                            }
                            val trade = Trade(
                                id = UUID.randomUUID().toString(),
                                proposerId = UserSession.currentUserId,
                                proposerName = UserSession.currentUserName,
                                recipientId = targetListing.ownerId,
                                recipientName = targetListing.ownerName,
                                offeredItems = items,
                                targetListingId = targetListing.id,
                                targetListingTitle = targetListing.title,
                                message = message,
                                status = TradeStatus.Pending,
                                cashAmount = cashAmount,
                            )
                            onSubmit(trade)
                        },
                        enabled = isValid && !isSubmitting,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        content = {
                            if (isSubmitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.SwapHoriz,
                                    contentDescription = null,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = "Submit Offer")
                            }
                        }
                    )
                }
            )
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
                    Text(
                        text = "Trading for",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        content = {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                content = {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        content = {
                                            Text(
                                                text = targetListing.title,
                                                style = MaterialTheme.typography.titleSmall,
                                            )
                                            Text(
                                                text = targetListing.location,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    )
                                    ConditionBadge(condition = targetListing.condition)
                                }
                            )
                        }
                    )

                    HorizontalDivider()

                    Text(
                        text = "Select items to offer",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    userListings.forEach { listing ->
                        SelectableListingCard(
                            listing = listing,
                            selected = listing.id in selectedIds,
                            onToggle = {
                                selectedIds = if (listing.id in selectedIds) {
                                    selectedIds - listing.id
                                } else {
                                    selectedIds + listing.id
                                }
                            },
                        )
                    }

                    HorizontalDivider()

                    Text(
                        text = "Add unlisted item",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "Offer something that isn't in your listings",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly,
                                    )
                                )
                            },
                        contentAlignment = Alignment.Center,
                        content = {
                            if (unlistedPhotoUri != null) {
                                AsyncImage(
                                    model = Uri.parse(unlistedPhotoUri),
                                    contentDescription = "Unlisted item photo",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop,
                                )
                                IconButton(
                                    onClick = { unlistedPhotoUri = null },
                                    modifier = Modifier.align(Alignment.TopEnd),
                                    content = {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Remove photo",
                                        )
                                    }
                                )
                            } else {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    content = {
                                        Icon(
                                            imageVector = Icons.Default.AddPhotoAlternate,
                                            contentDescription = null,
                                            modifier = Modifier.size(32.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Text(
                                            text = "Add Photo",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                )
                            }
                        }
                    )

                    HorizontalDivider()

                    Text(
                        text = "Add cash",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "Offer money with your items, or on its own. You settle up in person.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = cashInput,
                        onValueChange = { input ->
                            cashInput = input.filter { it.isDigit() }.trimStart('0').take(7)
                        },
                        label = { Text(text = "Amount (optional)") },
                        prefix = { Text(text = "$") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    HorizontalDivider()

                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text(text = "Message (optional)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            )
        }
    )
}

@Composable
private fun SelectableListingCard(
    listing: Listing,
    selected: Boolean,
    onToggle: () -> Unit,
) {
    Card(
        onClick = onToggle,
        modifier = Modifier.fillMaxWidth(),
        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
        content = {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = {
                    Checkbox(
                        checked = selected,
                        onCheckedChange = { onToggle() },
                    )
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

@Suppress("ViewModelConstructorInComposable")
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ProposeTradeScreenPreview() {
    SwapMeetTheme {
        ProposeTradeScreen(
            listingsViewModel = ListingsViewModel(
                InMemoryListingsRepository(initialListings = previewUserListings),
                StorageRepository(),
                GeocodingRepository(),
            ),
            targetListing = previewEngineListing,
            onBack = {},
            onSubmit = {},
        )
    }
}

