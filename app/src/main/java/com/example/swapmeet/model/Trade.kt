package com.example.swapmeet.model

import kotlinx.serialization.Serializable

@Serializable
enum class TradeStatus {
    Pending,
    Accepted,
    Declined,
    Completed,
    Abandoned,
}

@Serializable
data class TradeItem(
    val listingId: String?,
    val photoUrls: List<String>,
    val description: String,
)

@Serializable
data class Trade(
    val id: String,
    val proposerId: String,
    val proposerName: String,
    val recipientId: String,
    val recipientName: String,
    val offeredItems: List<TradeItem>,
    val targetListingId: String,
    val targetListingTitle: String,
    val message: String,
    val status: TradeStatus,
)
