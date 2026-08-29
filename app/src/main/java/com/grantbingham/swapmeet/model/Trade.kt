package com.grantbingham.swapmeet.model

import kotlinx.serialization.Serializable

@Serializable
enum class TradeStatus {
    Pending,
    Accepted,
    Declined,
    Countered,
    Cancelled,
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
    val parentTradeId: String? = null,
    val createdAt: Long = 0L,
)

/**
 * Identities stay hidden while a trade is being negotiated: the other party's
 * name (and profile) is only revealed once the trade has been accepted.
 */
fun Trade.isIdentityRevealed(): Boolean =
    status == TradeStatus.Accepted ||
        status == TradeStatus.Completed ||
        status == TradeStatus.Abandoned

fun Trade.otherPartyDisplayName(currentUserId: String): String {
    val name = if (recipientId == currentUserId) proposerName else recipientName
    return if (isIdentityRevealed()) name else "Anonymous trader"
}

/**
 * One-line summary of the offered items, used to headline a trade card while
 * the proposer's identity is still hidden.
 */
fun Trade.offeredItemsSummary(): String {
    val first = offeredItems.firstOrNull()?.description?.takeIf { it.isNotBlank() }
        ?: return if (offeredItems.size == 1) "1 item" else "${offeredItems.size} items"
    val rest = offeredItems.size - 1
    return if (rest > 0) "$first + $rest more" else first
}
