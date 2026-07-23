package com.grantbingham.swapmeet.data

import com.grantbingham.swapmeet.model.Trade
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

class InMemoryTradeRepository(
    initialTrades: List<Trade> = emptyList(),
) : TradeRepository {

    private val _trades = MutableStateFlow(initialTrades)

    private val activeStatuses = setOf(TradeStatus.Pending, TradeStatus.Accepted)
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
