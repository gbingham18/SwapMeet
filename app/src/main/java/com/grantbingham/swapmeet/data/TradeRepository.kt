package com.grantbingham.swapmeet.data

import com.grantbingham.swapmeet.model.Trade
import com.grantbingham.swapmeet.model.TradeItem
import com.grantbingham.swapmeet.model.TradeStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

interface TradeRepository {
    fun getIncomingTrades(userId: String): Flow<List<Trade>>
    fun getOutgoingTrades(userId: String): Flow<List<Trade>>
    fun getArchivedTrades(userId: String): Flow<List<Trade>>
    fun getTradeById(id: String): Trade?
    suspend fun addTrade(trade: Trade)
    suspend fun updateTradeStatus(tradeId: String, status: TradeStatus)
}

class InMemoryTradeRepository : TradeRepository {

    private val _trades = MutableStateFlow(sampleTrades)

    private val activeStatuses = setOf(TradeStatus.Pending, TradeStatus.Accepted, TradeStatus.Countered)
    private val terminalStatuses = setOf(TradeStatus.Declined, TradeStatus.Completed, TradeStatus.Abandoned)

    override fun getIncomingTrades(userId: String): Flow<List<Trade>> =
        _trades.asStateFlow().map { trades ->
            trades.filter { it.recipientId == userId && it.status in activeStatuses }
        }

    override fun getOutgoingTrades(userId: String): Flow<List<Trade>> =
        _trades.asStateFlow().map { trades ->
            trades.filter { it.proposerId == userId && it.status in activeStatuses }
        }

    override fun getArchivedTrades(userId: String): Flow<List<Trade>> =
        _trades.asStateFlow().map { trades ->
            trades.filter {
                (it.proposerId == userId || it.recipientId == userId) &&
                    it.status in terminalStatuses
            }
        }

    override fun getTradeById(id: String): Trade? =
        _trades.value.find { it.id == id }

    override suspend fun addTrade(trade: Trade) {
        _trades.value = _trades.value + trade
    }

    override suspend fun updateTradeStatus(tradeId: String, status: TradeStatus) {
        _trades.value = _trades.value.map { trade ->
            if (trade.id == tradeId) trade.copy(status = status) else trade
        }
    }
}

private val sampleTrades = listOf(
    Trade(
        id = "t1",
        proposerId = "user2",
        proposerName = "Alex Rivera",
        recipientId = "user1",
        recipientName = "Grant Bingham",
        offeredItems = listOf(
            TradeItem(listingId = "b1", photoUrls = emptyList(), description = ""),
        ),
        targetListingId = "1",
        targetListingTitle = "BC Racing Coilovers (S550 Mustang)",
        message = "I'll trade my LS3 for your coilovers plus cash on your end?",
        status = TradeStatus.Pending,
    ),
    Trade(
        id = "t2",
        proposerId = "user4",
        proposerName = "Sam Chen",
        recipientId = "user1",
        recipientName = "Grant Bingham",
        offeredItems = listOf(
            TradeItem(listingId = "b3", photoUrls = emptyList(), description = ""),
        ),
        targetListingId = "2",
        targetListingTitle = "Borla S-Type Cat-Back Exhaust",
        message = "T56 Magnum for your Borla exhaust? Straight trade.",
        status = TradeStatus.Pending,
    ),
    Trade(
        id = "t3",
        proposerId = "user1",
        proposerName = "Grant Bingham",
        recipientId = "user3",
        recipientName = "Jordan Lee",
        offeredItems = listOf(
            TradeItem(listingId = "3", photoUrls = emptyList(), description = ""),
        ),
        targetListingId = "b2",
        targetListingTitle = "Recaro Sportster CS Seats (Pair)",
        message = "Interested in your Recaros. My Forgestars are in great shape, no curb rash.",
        status = TradeStatus.Pending,
    ),
    Trade(
        id = "t4",
        proposerId = "user2",
        proposerName = "Alex Rivera",
        recipientId = "user1",
        recipientName = "Grant Bingham",
        offeredItems = listOf(
            TradeItem(listingId = "b4", photoUrls = emptyList(), description = ""),
        ),
        targetListingId = "3",
        targetListingTitle = "Forgestar F14 Wheels 19x10",
        message = "Trade my Brembo kit for your wheels?",
        status = TradeStatus.Declined,
    ),
)
