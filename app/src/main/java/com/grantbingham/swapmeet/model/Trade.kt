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
    // Whole dollars offered alongside (or instead of) items. This is only a
    // stated offer: the app never moves money.
    val cashAmount: Int = 0,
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

fun Trade.cashLabel(): String = "$" + "%,d".format(cashAmount)

/**
 * One-line summary of what is on offer (items and/or cash), used to headline
 * a trade card while the proposer's identity is still hidden.
 */
fun Trade.offeredItemsSummary(): String {
    val itemsPart = when {
        offeredItems.isEmpty() -> null
        else -> {
            val first = offeredItems.first().description.takeIf { it.isNotBlank() }
            val rest = offeredItems.size - 1
            when {
                first == null && offeredItems.size == 1 -> "1 item"
                first == null -> "${offeredItems.size} items"
                rest > 0 -> "$first + $rest more"
                else -> first
            }
        }
    }
    val cashPart = if (cashAmount > 0) "${cashLabel()} cash" else null
    return listOfNotNull(itemsPart, cashPart).joinToString(" + ").ifEmpty { "No items" }
}
