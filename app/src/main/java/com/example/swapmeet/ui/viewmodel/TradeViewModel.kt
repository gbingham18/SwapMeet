package com.example.swapmeet.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.swapmeet.data.FirestoreTradeRepository
import com.example.swapmeet.data.TradeRepository
import com.example.swapmeet.data.UserSession
import com.example.swapmeet.model.Trade
import com.example.swapmeet.model.TradeStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TradeViewModel(
    private val repository: TradeRepository = FirestoreTradeRepository(),
    val userId: String = UserSession.currentUserId,
) : ViewModel() {

    val incomingTrades: StateFlow<List<Trade>> = repository.getIncomingTrades(userId)
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val outgoingTrades: StateFlow<List<Trade>> = repository.getOutgoingTrades(userId)
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val archivedTrades: StateFlow<List<Trade>> = repository.getArchivedTrades(userId)
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun getTradeById(id: String): Trade? = repository.getTradeById(id)

    fun addTrade(trade: Trade) {
        viewModelScope.launch {
            repository.addTrade(trade)
        }
    }

    fun acceptTrade(tradeId: String) {
        viewModelScope.launch {
            repository.updateTradeStatus(tradeId, TradeStatus.Accepted)
        }
    }

    fun declineTrade(tradeId: String) {
        viewModelScope.launch {
            repository.updateTradeStatus(tradeId, TradeStatus.Declined)
        }
    }

    fun completeTrade(tradeId: String) {
        viewModelScope.launch {
            repository.updateTradeStatus(tradeId, TradeStatus.Completed)
        }
    }

    fun abandonTrade(tradeId: String) {
        viewModelScope.launch {
            repository.updateTradeStatus(tradeId, TradeStatus.Abandoned)
        }
    }
}
