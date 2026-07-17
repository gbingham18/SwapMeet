package com.grantbingham.swapmeet.ui.previews

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.grantbingham.swapmeet.model.Message
import com.grantbingham.swapmeet.ui.screens.ChatBubble
import com.grantbingham.swapmeet.ui.theme.SwapMeetTheme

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
