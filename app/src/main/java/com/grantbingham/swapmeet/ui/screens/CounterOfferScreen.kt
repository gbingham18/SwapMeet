package com.grantbingham.swapmeet.ui.screens

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.grantbingham.swapmeet.data.UserSession
import com.grantbingham.swapmeet.model.Listing
import com.grantbingham.swapmeet.model.Trade
import com.grantbingham.swapmeet.model.TradeStatus
import com.grantbingham.swapmeet.ui.previews.previewCoiloverListing
import com.grantbingham.swapmeet.ui.previews.previewPendingTrade
import com.grantbingham.swapmeet.ui.previews.previewResolvedListings
import com.grantbingham.swapmeet.ui.theme.SwapMeetTheme
import java.util.UUID

// A counter offer never changes the deal itself: the target listing and the
// proposer's offered items carry over untouched. The counter only attaches the
// recipient's ask ("what else do you want?") and flips whose turn it is, so
// there is exactly one live offer per negotiation (eBay-style).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CounterOfferScreen(
    originalTrade: Trade,
    targetListing: Listing?,
    onBack: () -> Unit,
    onSubmit: (Trade) -> Unit,
    modifier: Modifier = Modifier,
    resolvedListings: Map<String, Listing> = emptyMap(),
    isSubmitting: Boolean = false,
    submitFailed: Boolean = false,
    onErrorShown: () -> Unit = {},
) {
    var message by rememberSaveable { mutableStateOf("") }
    val isValid = message.isNotBlank()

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
                            onSubmit(
                                originalTrade.copy(
                                    id = UUID.randomUUID().toString(),
                                    proposerId = UserSession.currentUserId,
                                    proposerName = UserSession.currentUserName,
                                    recipientId = originalTrade.proposerId,
                                    recipientName = originalTrade.proposerName,
                                    message = message,
                                    status = TradeStatus.Pending,
                                    parentTradeId = originalTrade.id,
                                )
                            )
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
                                        text = "The offer stays the same. Tell them what else you want, then they can accept or decline.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                }
                            )
                        }
                    )

                    Text(
                        text = "Your item",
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
                        text = "Their offer",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    originalTrade.offeredItems.forEach { item ->
                        val listing = item.listingId?.let { resolvedListings[it] }
                        val title = listing?.title
                            ?: item.description.ifBlank { "Unlisted item" }
                        val photoUrl = item.photoUrls.firstOrNull()
                            ?: listing?.photoUrls?.firstOrNull()
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            content = {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    content = {
                                        if (photoUrl != null) {
                                            AsyncImage(
                                                model = Uri.parse(photoUrl),
                                                contentDescription = title,
                                                modifier = Modifier
                                                    .size(56.dp)
                                                    .clip(RoundedCornerShape(8.dp)),
                                                contentScale = ContentScale.Crop,
                                            )
                                        }
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.titleSmall,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                )
                            }
                        )
                    }

                    HorizontalDivider()

                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text(text = "What else do you want?") },
                        minLines = 3,
                        enabled = !isSubmitting,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            )
        }
    )
}

@Preview(showBackground = true)
@Composable
fun CounterOfferScreenPreview() {
    SwapMeetTheme {
        CounterOfferScreen(
            originalTrade = previewPendingTrade,
            targetListing = previewCoiloverListing,
            resolvedListings = previewResolvedListings,
            onBack = {},
            onSubmit = {},
        )
    }
}
