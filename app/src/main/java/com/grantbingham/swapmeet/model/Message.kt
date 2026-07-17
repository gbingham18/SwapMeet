package com.grantbingham.swapmeet.model

import kotlinx.serialization.Serializable

@Serializable
data class Message(
    val id: String,
    val tradeId: String,
    val senderId: String,
    val senderName: String,
    val text: String,
    val timestamp: Long,
)
