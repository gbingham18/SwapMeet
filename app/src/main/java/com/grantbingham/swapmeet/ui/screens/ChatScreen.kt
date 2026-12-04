package com.grantbingham.swapmeet.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.grantbingham.swapmeet.data.StorageRepository
import com.grantbingham.swapmeet.data.UserSession
import com.grantbingham.swapmeet.model.Message
import com.grantbingham.swapmeet.model.MessageType
import com.grantbingham.swapmeet.model.Trade
import com.grantbingham.swapmeet.model.TradeStatus
import com.grantbingham.swapmeet.ui.previews.previewChatMessages
import com.grantbingham.swapmeet.ui.theme.SwapMeetTheme
import com.grantbingham.swapmeet.ui.viewmodel.MessageViewModel
import kotlinx.coroutines.flow.StateFlow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    trade: Trade,
    messagesFlow: StateFlow<List<Message>>,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onComplete: () -> Unit,
    onAbandon: () -> Unit,
    onRate: (String, Float) -> Unit,
    modifier: Modifier = Modifier,
    onSendAttachment: (Uri) -> Unit = {},
    onShareContact: () -> Unit = {},
    isSendingAttachment: Boolean = false,
    attachmentFailed: Boolean = false,
    onErrorShown: () -> Unit = {},
) {
    val context = LocalContext.current
    val messages by messagesFlow.collectAsState()
    val currentUserId = UserSession.currentUserId
    val isRecipient = trade.recipientId == currentUserId
    val otherPartyName = if (isRecipient) trade.proposerName else trade.recipientName

    var messageText by rememberSaveable { mutableStateOf("") }
    var showMenu by remember { mutableStateOf(false) }
    var showAttachMenu by remember { mutableStateOf(false) }
    var attachmentError by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    val mediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                // Same limits as listing videos: length is what users are told,
                // file size is the backstop.
                val isVideo = context.contentResolver.getType(uri)?.startsWith("video/") == true
                if (isVideo && StorageRepository.isVideoTooLong(context, uri)) {
                    attachmentError =
                        "Videos must be ${StorageRepository.MAX_VIDEO_SECONDS} seconds or shorter."
                } else if (
                    isVideo &&
                    StorageRepository.mediaSizeBytes(context, uri) > StorageRepository.MAX_VIDEO_BYTES
                ) {
                    attachmentError =
                        "That video's quality is too high to upload. Try recording at a lower resolution."
                } else {
                    onSendAttachment(uri)
                }
            }
        },
    )

    LaunchedEffect(attachmentError) {
        val error = attachmentError
        if (error != null) {
            snackbarHostState.showSnackbar(message = error)
            attachmentError = null
        }
    }

    LaunchedEffect(attachmentFailed) {
        if (attachmentFailed) {
            snackbarHostState.showSnackbar(
                message = "Couldn't send that. Check your connection and try again.",
            )
            onErrorShown()
        }
    }
    var showCompleteDialog by remember { mutableStateOf(false) }
    var showAbandonDialog by remember { mutableStateOf(false) }
    var showRatingDialog by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    if (showCompleteDialog) {
        AlertDialog(
            onDismissRequest = { showCompleteDialog = false },
            title = { Text(text = "Complete Trade") },
            text = { Text(text = "Mark this trade as complete? This means the exchange happened successfully.") },
            confirmButton = {
                TextButton(onClick = {
                    showCompleteDialog = false
                    showRatingDialog = true
                }) {
                    Text(text = "Complete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCompleteDialog = false }) {
                    Text(text = "Cancel")
                }
            },
        )
    }

    if (showRatingDialog) {
        val otherUserId = if (isRecipient) trade.proposerId else trade.recipientId
        RatingDialog(
            otherUserName = otherPartyName,
            onRate = { rating ->
                onRate(otherUserId, rating)
                showRatingDialog = false
                onComplete()
            },
            onDismiss = {
                showRatingDialog = false
                onComplete()
            },
        )
    }

    if (showAbandonDialog) {
        AlertDialog(
            onDismissRequest = { showAbandonDialog = false },
            title = { Text(text = "Abandon Trade") },
            text = { Text(text = "Are you sure you want to abandon this trade?") },
            confirmButton = {
                TextButton(onClick = {
                    showAbandonDialog = false
                    onAbandon()
                }) {
                    Text(text = "Abandon")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAbandonDialog = false }) {
                    Text(text = "Cancel")
                }
            },
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(text = otherPartyName)
                        Text(
                            text = trade.targetListingTitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
                actions = {
                    if (trade.status == TradeStatus.Accepted) {
                        Box {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "More options",
                                )
                            }
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false },
                            ) {
                                DropdownMenuItem(
                                    text = { Text(text = "Complete Trade") },
                                    onClick = {
                                        showMenu = false
                                        showCompleteDialog = true
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text(text = "Abandon Trade") },
                                    onClick = {
                                        showMenu = false
                                        showAbandonDialog = true
                                    },
                                )
                            }
                        }
                    }
                },
            )
        },
        modifier = modifier,
        content = { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding(),
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp),
                ) {
                    items(messages) { message ->
                        val isMine = message.senderId == currentUserId
                        ChatBubble(
                            message = message,
                            isMine = isMine,
                        )
                    }
                }

                if (trade.status == TradeStatus.Accepted) {
                    if (isSendingAttachment) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                    Surface(
                        tonalElevation = 3.dp,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 4.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Box(
                                content = {
                                    IconButton(
                                        onClick = { showAttachMenu = true },
                                        enabled = !isSendingAttachment,
                                        content = {
                                            Icon(
                                                imageVector = Icons.Default.Add,
                                                contentDescription = "Add photo, video or contact",
                                            )
                                        }
                                    )
                                    DropdownMenu(
                                        expanded = showAttachMenu,
                                        onDismissRequest = { showAttachMenu = false },
                                        content = {
                                            DropdownMenuItem(
                                                text = { Text(text = "Photo") },
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = Icons.Default.Image,
                                                        contentDescription = null,
                                                    )
                                                },
                                                onClick = {
                                                    showAttachMenu = false
                                                    mediaPickerLauncher.launch(
                                                        PickVisualMediaRequest(
                                                            ActivityResultContracts.PickVisualMedia.ImageOnly,
                                                        )
                                                    )
                                                },
                                            )
                                            DropdownMenuItem(
                                                text = { Text(text = "Video") },
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = Icons.Default.Videocam,
                                                        contentDescription = null,
                                                    )
                                                },
                                                onClick = {
                                                    showAttachMenu = false
                                                    mediaPickerLauncher.launch(
                                                        PickVisualMediaRequest(
                                                            ActivityResultContracts.PickVisualMedia.VideoOnly,
                                                        )
                                                    )
                                                },
                                            )
                                            DropdownMenuItem(
                                                text = { Text(text = "Share my contact info") },
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = Icons.Default.Person,
                                                        contentDescription = null,
                                                    )
                                                },
                                                onClick = {
                                                    showAttachMenu = false
                                                    onShareContact()
                                                },
                                            )
                                        }
                                    )
                                }
                            )
                            OutlinedTextField(
                                value = messageText,
                                onValueChange = { messageText = it },
                                placeholder = { Text(text = "Type a message...") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(
                                onClick = {
                                    if (messageText.isNotBlank()) {
                                        onSendMessage(messageText.trim())
                                        messageText = ""
                                    }
                                },
                                enabled = messageText.isNotBlank(),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Send",
                                )
                            }
                        }
                    }
                }
            }
        }
    )
}

@Composable
internal fun ChatBubble(
    message: Message,
    isMine: Boolean,
) {
    val alignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart
    val bubbleColor = if (isMine) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val textColor = if (isMine) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val shape = if (isMine) {
        RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp)
    } else {
        RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp)
    }

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = alignment,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .background(bubbleColor, shape)
                .padding(12.dp),
        ) {
            if (!isMine) {
                Text(
                    text = message.senderName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            when (message.type) {
                MessageType.Photo -> ChatPhoto(url = message.mediaUrl)
                MessageType.Video -> ChatVideo(url = message.mediaUrl)
                MessageType.Contact -> ChatContactCard(message = message, textColor = textColor)
                MessageType.Text -> Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor,
                )
            }
        }
    }
}

private val chatMediaShape = RoundedCornerShape(8.dp)

@Composable
private fun ChatPhoto(url: String?) {
    var showFull by remember { mutableStateOf(false) }
    AsyncImage(
        model = url,
        contentDescription = "Photo",
        modifier = Modifier
            .size(220.dp)
            .clip(chatMediaShape)
            .clickable { showFull = true },
        contentScale = ContentScale.Crop,
    )
    if (showFull) {
        // Tap the thumbnail to see the whole, uncropped photo; tap again to close.
        Dialog(
            onDismissRequest = { showFull = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
            content = {
                AsyncImage(
                    model = url,
                    contentDescription = "Photo",
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                        .clickable { showFull = false },
                    contentScale = ContentScale.Fit,
                )
            }
        )
    }
}

@Composable
private fun ChatVideo(url: String?) {
    // The player is only created on tap, so a chat full of videos doesn't
    // start buffering all of them at once.
    var playRequested by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .size(220.dp)
            .clip(chatMediaShape)
            .background(Color.Black),
        contentAlignment = Alignment.Center,
        content = {
            if (playRequested && url != null) {
                InlineVideoPlayer(url = url)
            } else {
                AsyncImage(
                    model = url,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { playRequested = true },
                    contentScale = ContentScale.Crop,
                )
                Icon(
                    imageVector = Icons.Default.PlayCircle,
                    contentDescription = "Play video",
                    modifier = Modifier.size(56.dp),
                    tint = Color.White.copy(alpha = 0.9f),
                )
            }
        }
    )
}

@Composable
private fun ChatContactCard(message: Message, textColor: Color) {
    Column(
        verticalArrangement = Arrangement.spacedBy(2.dp),
        content = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                content = {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = textColor,
                    )
                    Text(
                        text = message.contactName.ifBlank { message.senderName },
                        style = MaterialTheme.typography.titleSmall,
                        color = textColor,
                    )
                }
            )
            // Selectable so the other trader can copy the number or address.
            SelectionContainer(
                content = {
                    Column(
                        content = {
                            if (message.contactPhone.isNotBlank()) {
                                Text(
                                    text = message.contactPhone,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = textColor,
                                )
                            }
                            if (message.contactEmail.isNotBlank()) {
                                Text(
                                    text = message.contactEmail,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = textColor,
                                )
                            }
                        }
                    )
                }
            )
        }
    )
}

@Preview(showBackground = true)
@Composable
fun ChatBubblePreview() {
    SwapMeetTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            previewChatMessages.forEach { message ->
                ChatBubble(
                    message = message,
                    isMine = message.senderId == "me",
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ChatInputBarPreview() {
    SwapMeetTheme {
        Surface(
            tonalElevation = 3.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = "Sounds good, see you there",
                    onValueChange = {},
                    placeholder = { Text(text = "Type a message...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = {}) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                    )
                }
            }
        }
    }
}

