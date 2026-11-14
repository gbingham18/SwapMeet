package com.grantbingham.swapmeet.model

import kotlinx.serialization.Serializable

@Serializable
enum class MessageType {
    Text,
    Photo,
    Video,
    Contact,
}

@Serializable
data class Message(
    val id: String,
    val tradeId: String,
    val senderId: String,
    val senderName: String,
    val text: String,
    val timestamp: Long,
    val type: MessageType = MessageType.Text,
    // Download URL of the photo or video, for those message types.
    val mediaUrl: String? = null,
    // The sender's details, for a Contact message. Copied in at send time so
    // the card keeps showing what was shared even if the profile changes later.
    val contactName: String = "",
    val contactPhone: String = "",
    val contactEmail: String = "",
)
