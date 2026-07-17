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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.grantbingham.swapmeet.data.UserSession
import com.grantbingham.swapmeet.model.Listing
import com.grantbingham.swapmeet.model.Trade
import com.grantbingham.swapmeet.model.TradeItem
import com.grantbingham.swapmeet.model.TradeStatus
import com.grantbingham.swapmeet.ui.viewmodel.ListingsViewModel
import com.grantbingham.swapmeet.model.Category
import com.grantbingham.swapmeet.model.Condition
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CounterOfferScreen(
    originalTrade: Trade,
    targetListing: Listing?,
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
    var unlistedDescription by rememberSaveable { mutableStateOf("") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> uri?.let { unlistedPhotoUri = it.toString() } },
    )

    val hasUnlistedItem = unlistedPhotoUri != null || unlistedDescription.isNotBlank()
    val isValid = selectedIds.isNotEmpty() || hasUnlistedItem

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(submitFailed) {
        if (submitFailed) {
            snackbarHostState.showSnackbar(
                message = "Couldn't send your counter offer. Check your connection and try again.",
            )
            onErrorShown()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(text = "Counter Offer") },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        enabled = !isSubmitting,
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
                                        description = unlistedDescription,
                                    )
                                )
                            }
                            val counterTrade = Trade(
                                id = UUID.randomUUID().toString(),
                                proposerId = UserSession.currentUserId,
                                proposerName = UserSession.currentUserName,
                                recipientId = originalTrade.proposerId,
                                recipientName = originalTrade.proposerName,
                                offeredItems = items,
                                targetListingId = originalTrade.targetListingId,
                                targetListingTitle = originalTrade.targetListingTitle,
                                message = message,
                                status = TradeStatus.Pending,
                                parentTradeId = originalTrade.id,
                            )
                            onSubmit(counterTrade)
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
                                Text(text = "Send Counter Offer")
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
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        content = {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                content = {
                                    Text(
                                        text = "Countering ${originalTrade.proposerName}'s offer",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                    Text(
                                        text = "Select what you'd like to offer instead",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                }
                            )
                        }
                    )

                    Text(
                        text = "Original item",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    if (targetListing != null) {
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
                    } else {
                        Text(
                            text = originalTrade.targetListingTitle,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }

                    HorizontalDivider()

                    Text(
                        text = "Select items to offer",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    userListings.forEach { listing ->
                        Card(
                            onClick = {
                                selectedIds = if (listing.id in selectedIds) {
                                    selectedIds - listing.id
                                } else {
                                    selectedIds + listing.id
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            border = if (listing.id in selectedIds) {
                                BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                            } else {
                                null
                            },
                            content = {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    content = {
                                        Checkbox(
                                            checked = listing.id in selectedIds,
                                            onCheckedChange = {
                                                selectedIds = if (listing.id in selectedIds) {
                                                    selectedIds - listing.id
                                                } else {
                                                    selectedIds + listing.id
                                                }
                                            },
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
                    OutlinedTextField(
                        value = unlistedDescription,
                        onValueChange = { unlistedDescription = it },
                        label = { Text(text = "Brief description") },
                        singleLine = true,
                        enabled = !isSubmitting,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    HorizontalDivider()

                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text(text = "Message (what else do you want?)") },
                        minLines = 2,
                        enabled = !isSubmitting,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            )
        }
    )
}

