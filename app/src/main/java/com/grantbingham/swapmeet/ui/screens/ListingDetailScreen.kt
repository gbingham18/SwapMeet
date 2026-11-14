package com.grantbingham.swapmeet.ui.screens

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.PlayCircle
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil3.compose.AsyncImage
import com.grantbingham.swapmeet.R
import com.grantbingham.swapmeet.model.Condition
import com.grantbingham.swapmeet.model.Listing
import com.grantbingham.swapmeet.model.User
import com.grantbingham.swapmeet.ui.previews.previewCoiloverListing
import com.grantbingham.swapmeet.ui.theme.SwapMeetTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListingDetailScreen(
    listing: Listing,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onProposeTrade: (() -> Unit)? = null,
    onEdit: (() -> Unit)? = null,
    // The owner's live rating and completed-trade count. Null while loading
    // (or in previews), when the copies stored on the listing are shown.
    ownerStats: User? = null,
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
                        rating = ownerStats?.rating ?: listing.rating,
                        tradeCount = ownerStats?.tradeCount ?: listing.tradeCount,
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
                val url = photoUrls[page]
                if (isVideoUrl(url)) {
                    VideoPage(
                        url = url,
                        isCurrentPage = pagerState.currentPage == page,
                    )
                } else {
                    AsyncImage(
                        model = Uri.parse(url),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp),
                        contentScale = ContentScale.Crop,
                    )
                }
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

// Uploaded media are keyed by file extension in the storage path, which
// survives in the download URL ahead of the query string.
private val videoExtensions = setOf("mp4", "webm", "mov", "3gp", "mkv")

private fun isVideoUrl(url: String): Boolean {
    val path = Uri.parse(url).lastPathSegment ?: url.substringBefore('?')
    return path.substringAfterLast('.', "").lowercase() in videoExtensions
}

@Composable
private fun VideoPage(url: String, isCurrentPage: Boolean) {
    var playRequested by remember { mutableStateOf(false) }

    // The pager keeps neighboring pages composed, so without this the audio
    // would keep playing after the user swipes to another photo.
    LaunchedEffect(isCurrentPage) {
        if (!isCurrentPage) playRequested = false
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp),
        contentAlignment = Alignment.Center,
        content = {
            if (playRequested) {
                InlineVideoPlayer(url = url)
            } else {
                AsyncImage(
                    model = Uri.parse(url),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { playRequested = true },
                    contentScale = ContentScale.Crop,
                )
                Icon(
                    imageVector = Icons.Default.PlayCircle,
                    contentDescription = "Play video",
                    modifier = Modifier.size(64.dp),
                    tint = Color.White.copy(alpha = 0.9f),
                )
            }
        },
    )
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
internal fun InlineVideoPlayer(url: String) {
    val context = LocalContext.current
    val exoPlayer = remember(url) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(url))
            prepare()
            playWhenReady = true
        }
    }
    DisposableEffect(exoPlayer) {
        onDispose { exoPlayer.release() }
    }
    AndroidView(
        factory = { viewContext ->
            PlayerView(viewContext).apply { player = exoPlayer }
        },
        modifier = Modifier.fillMaxSize(),
    )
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
            listing = previewCoiloverListing,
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
            listing = previewCoiloverListing,
            onBack = {},
            onEdit = {},
        )
    }
}

