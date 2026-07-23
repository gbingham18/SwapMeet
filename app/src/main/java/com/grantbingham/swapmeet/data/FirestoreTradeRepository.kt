package com.grantbingham.swapmeet.data

import com.grantbingham.swapmeet.model.Trade
import com.grantbingham.swapmeet.model.TradeItem
import com.grantbingham.swapmeet.model.TradeStatus
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map

class FirestoreTradeRepository : TradeRepository {

    private val collection = FirebaseFirestore.getInstance().collection("trades")

    @Volatile
    private var cache: List<Trade> = emptyList()

    // Countered offers are excluded everywhere: a counter supersedes its parent,
    // so only the head of a negotiation chain appears in the lists.
    private val activeStatuses = setOf(TradeStatus.Pending, TradeStatus.Accepted)
    private val terminalStatuses = setOf(TradeStatus.Declined, TradeStatus.Completed, TradeStatus.Abandoned)

    private fun allUserTrades(userId: String): Flow<List<Trade>> = callbackFlow {
        val registration = collection.whereArrayContains("participants", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val trades = snapshot?.documents?.mapNotNull { it.toTrade() } ?: emptyList()
                cache = trades
                trySend(trades)
            }
        awaitClose { registration.remove() }
    }

    override fun getIncomingTrades(userId: String): Flow<List<Trade>> =
        allUserTrades(userId).map { trades ->
            trades.filter { it.recipientId == userId && it.status in activeStatuses }
        }

    override fun getOutgoingTrades(userId: String): Flow<List<Trade>> =
        allUserTrades(userId).map { trades ->
            trades.filter { it.proposerId == userId && it.status in activeStatuses }
        }

    override fun getArchivedTrades(userId: String): Flow<List<Trade>> =
        allUserTrades(userId).map { trades ->
            trades.filter {
                (it.proposerId == userId || it.recipientId == userId) && it.status in terminalStatuses
            }
        }

    override fun getTradeById(id: String): Trade? = cache.find { it.id == id }

    override suspend fun addTrade(trade: Trade) {
        collection.document(trade.id).set(trade.toFirestoreMap()).await()
    }

    override suspend fun updateTradeStatus(tradeId: String, status: TradeStatus) {
        collection.document(tradeId).update("status", status.name).await()
    }
}

@Suppress("UNCHECKED_CAST")
private fun DocumentSnapshot.toTrade(): Trade? {
    return try {
        val offeredItemsList = get("offeredItems") as? List<Map<String, Any?>> ?: emptyList()
        val offeredItems = offeredItemsList.map { map ->
            TradeItem(
                listingId = map["listingId"] as? String,
                photoUrls = map["photoUrls"] as? List<String> ?: emptyList(),
                description = map["description"] as? String ?: "",
            )
        }
        Trade(
            id = id,
            proposerId = getString("proposerId") ?: return null,
            proposerName = getString("proposerName") ?: "",
            recipientId = getString("recipientId") ?: return null,
            recipientName = getString("recipientName") ?: "",
            offeredItems = offeredItems,
            targetListingId = getString("targetListingId") ?: "",
            targetListingTitle = getString("targetListingTitle") ?: "",
            message = getString("message") ?: "",
            status = getString("status")?.let { TradeStatus.valueOf(it) } ?: TradeStatus.Pending,
            parentTradeId = getString("parentTradeId"),
            createdAt = getLong("createdAt") ?: 0L,
        )
    } catch (e: Exception) {
        null
    }
}

private fun Trade.toFirestoreMap(): Map<String, Any?> = hashMapOf(
    "proposerId" to proposerId,
    "proposerName" to proposerName,
    "recipientId" to recipientId,
    "recipientName" to recipientName,
    "offeredItems" to offeredItems.map { item ->
        hashMapOf(
            "listingId" to item.listingId,
            "photoUrls" to item.photoUrls,
            "description" to item.description,
        )
    },
    "targetListingId" to targetListingId,
    "targetListingTitle" to targetListingTitle,
    "message" to message,
    "status" to status.name,
    "parentTradeId" to parentTradeId,
    "createdAt" to createdAt,
    "participants" to listOf(proposerId, recipientId),
)
