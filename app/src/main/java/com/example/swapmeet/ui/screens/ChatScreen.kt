package com.example.swapmeet.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.swapmeet.data.UserSession
import com.example.swapmeet.model.Message
import com.example.swapmeet.model.Trade
import com.example.swapmeet.model.TradeStatus
import com.example.swapmeet.ui.theme.SwapMeetTheme
import com.example.swapmeet.ui.viewmodel.MessageViewModel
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
    modifier: Modifier = Modifier,
) {
    val messages by messagesFlow.collectAsState()
    val currentUserId = UserSession.currentUserId
    val isRecipient = trade.recipientId == currentUserId
    val otherPartyName = if (isRecipient) trade.proposerName else trade.recipientName

    var messageText by rememberSaveable { mutableStateOf("") }
    var showMenu by remember { mutableStateOf(false) }
    var showCompleteDialog by remember { mutableStateOf(false) }
    var showAbandonDialog by remember { mutableStateOf(false) }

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
                    onComplete()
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
private fun ChatBubble(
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
            Text(
                text = message.text,
                style = MaterialTheme.typography.bodyMedium,
                color = textColor,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ChatBubblePreview() {
    SwapMeetTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ChatBubble(
                message = Message(
                    id = "1",
                    tradeId = "t1",
                    senderId = "other",
                    senderName = "Alex Rivera",
                    text = "Hey, when can you meet for the trade?",
                    timestamp = 0L,
                ),
                isMine = false,
            )
            ChatBubble(
                message = Message(
                    id = "2",
                    tradeId = "t1",
                    senderId = "me",
                    senderName = "Grant",
                    text = "I'm free this Saturday afternoon",
                    timestamp = 0L,
                ),
                isMine = true,
            )
            ChatBubble(
                message = Message(
                    id = "3",
                    tradeId = "t1",
                    senderId = "other",
                    senderName = "Alex Rivera",
                    text = "Perfect, how about 2pm at the AutoZone on Lamar?",
                    timestamp = 0L,
                ),
                isMine = false,
            )
            ChatBubble(
                message = Message(
                    id = "4",
                    tradeId = "t1",
                    senderId = "me",
                    senderName = "Grant",
                    text = "Works for me. I'll bring the coilovers in the original box. See you then!",
                    timestamp = 0L,
                ),
                isMine = true,
            )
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
