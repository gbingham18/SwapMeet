package com.example.swapmeet.ui.screens

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.swapmeet.R
import com.example.swapmeet.model.Category
import com.example.swapmeet.model.Condition
import com.example.swapmeet.model.Listing
import com.example.swapmeet.ui.theme.SwapMeetTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListingDetailScreen(
    listing: Listing,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onProposeTrade: (() -> Unit)? = null,
    onEdit: (() -> Unit)? = null,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = listing.title) },
                navigationIcon = {
                    IconButton(onClick = onBack, content = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    })
                },
                actions = {
                    if (onEdit != null) {
                        IconButton(onClick = onEdit) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit listing",
                            )
                        }
                    }
                },
            )
        },
        bottomBar = {
            if (onProposeTrade != null) {
                Surface(
                    tonalElevation = 3.dp,
                    content = {
                        Button(
                            onClick = onProposeTrade,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            content = {
                                Icon(
                                    imageVector = Icons.Default.SwapHoriz,
                                    contentDescription = null,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = "Propose Trade")
                            }
                        )
                    }
                )
            }
        },
        modifier = modifier,
        content = { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState()),
            ) {
                PhotoCarousel(photoUrls = listing.photoUrls)

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = listing.title,
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.weight(1f),
                        )
                        ConditionBadge(condition = listing.condition)
                    }

                    StatsRow(
                        rating = listing.rating,
                        tradeCount = listing.tradeCount,
                        views = listing.views,
                    )

                    HorizontalDivider()

                    Text(
                        text = "Description",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = listing.description,
                        style = MaterialTheme.typography.bodyMedium,
                    )

                    HorizontalDivider()

                    LookingForSection(lookingFor = listing.lookingFor)

                    HorizontalDivider()

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = listing.location,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    )
}

@Composable
private fun PhotoCarousel(photoUrls: List<String>) {
    if (photoUrls.isEmpty()) {
        Image(
            painter = painterResource(R.drawable.ic_listing_placeholder),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp),
            contentScale = ContentScale.Crop,
        )
    } else {
        val pagerState = rememberPagerState(pageCount = { photoUrls.size })
        Box(content = {
            HorizontalPager(state = pagerState, pageContent = { page ->
                AsyncImage(
                    model = Uri.parse(photoUrls[page]),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp),
                    contentScale = ContentScale.Crop,
                )
            })
            if (photoUrls.size > 1) {
                Text(
                    text = "${pagerState.currentPage + 1} / ${photoUrls.size}",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp),
                )
            }
        })
    }
}

@Composable
private fun StatsRow(rating: Float, tradeCount: Int, views: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        StatItem(
            icon = { Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(20.dp)) },
            value = String.format("%.1f", rating),
            label = "Rating",
        )
        StatItem(
            icon = { Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(20.dp)) },
            value = tradeCount.toString(),
            label = "Trades",
        )
        StatItem(
            icon = { Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(20.dp)) },
            value = views.toString(),
            label = "Views",
        )
    }
}

@Composable
private fun StatItem(icon: @Composable () -> Unit, value: String, label: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        icon()
        Text(text = value, style = MaterialTheme.typography.titleMedium)
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LookingForSection(lookingFor: List<String>) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "Looking to trade for",
            style = MaterialTheme.typography.titleMedium,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            lookingFor.forEach { item ->
                AssistChip(
                    onClick = {},
                    label = { Text(text = item) },
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ListingDetailScreenPreview() {
    SwapMeetTheme {
        ListingDetailScreen(
            listing = Listing(
                id = "1",
                ownerId = "user1",
                title = "BC Racing Coilovers (S550 Mustang)",
                description = "BR Series, 30-way adjustable dampening. 8k miles on them. Includes camber plates. Perfect for street/track use.",
                photoUrls = emptyList(),
                condition = Condition.Good,
                category = Category.Suspension,
                rating = 4.5f,
                tradeCount = 3,
                views = 42,
                lookingFor = listOf("KW coilovers", "Air suspension kit", "Lowering springs"),
                location = "Austin, TX",
            ),
            onBack = {},
            onProposeTrade = {},
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ListingDetailOwnPreview() {
    SwapMeetTheme {
        ListingDetailScreen(
            listing = Listing(
                id = "1",
                ownerId = "user1",
                title = "BC Racing Coilovers (S550 Mustang)",
                description = "BR Series, 30-way adjustable dampening. 8k miles on them. Includes camber plates. Perfect for street/track use.",
                photoUrls = emptyList(),
                condition = Condition.Good,
                category = Category.Suspension,
                rating = 4.5f,
                tradeCount = 3,
                views = 42,
                lookingFor = listOf("KW coilovers", "Air suspension kit", "Lowering springs"),
                location = "Austin, TX",
            ),
            onBack = {},
            onEdit = {},
        )
    }
}
