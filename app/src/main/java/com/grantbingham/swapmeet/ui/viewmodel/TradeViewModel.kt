package com.grantbingham.swapmeet.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grantbingham.swapmeet.data.FirestoreTradeRepository
import com.grantbingham.swapmeet.data.StorageRepository
import com.grantbingham.swapmeet.data.TradeRepository
import com.grantbingham.swapmeet.data.UserSession
import com.grantbingham.swapmeet.model.Trade
import com.grantbingham.swapmeet.model.TradeStatus
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TradeViewModel(
    private val repository: TradeRepository = FirestoreTradeRepository(),
    private val storageRepository: StorageRepository = StorageRepository(),
    val userId: String = UserSession.currentUserId,
) : ViewModel() {

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    val incomingTrades: StateFlow<List<Trade>> = repository.getIncomingTrades(userId)
        .onEach { _isLoading.value = false }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val outgoingTrades: StateFlow<List<Trade>> = repository.getOutgoingTrades(userId)
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val archivedTrades: StateFlow<List<Trade>> = repository.getArchivedTrades(userId)
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting

    private val _submitComplete = MutableSharedFlow<Boolean>()
    val submitComplete: SharedFlow<Boolean> = _submitComplete

    fun getTradeById(id: String): Trade? = repository.getTradeById(id)

    fun addTrade(context: Context, trade: Trade) {
        viewModelScope.launch {
            _isSubmitting.value = true
            try {
                val path = "trades/${trade.id}"
                val updatedItems = trade.offeredItems.map { item ->
                    val uploadedUrls = storageRepository.uploadImages(
                        context, item.photoUrls, path,
                    )
                    item.copy(photoUrls = uploadedUrls)
                }
                repository.addTrade(trade.copy(
                    offeredItems = updatedItems,
                    createdAt = System.currentTimeMillis(),
                ))
                _submitComplete.emit(true)
            } catch (_: Exception) {
                _submitComplete.emit(false)
            } finally {
                _isSubmitting.value = false
            }
        }
    }

    fun counterTrade(context: Context, counterOffer: Trade, originalTradeId: String) {
        viewModelScope.launch {
            _isSubmitting.value = true
            try {
                val path = "trades/${counterOffer.id}"
                val updatedItems = counterOffer.offeredItems.map { item ->
                    val uploadedUrls = storageRepository.uploadImages(
                        context, item.photoUrls, path,
                    )
                    item.copy(photoUrls = uploadedUrls)
                }
                repository.addTrade(counterOffer.copy(
                    offeredItems = updatedItems,
                    createdAt = System.currentTimeMillis(),
                ))
                repository.updateTradeStatus(originalTradeId, TradeStatus.Countered)
                _submitComplete.emit(true)
            } catch (_: Exception) {
                _submitComplete.emit(false)
            } finally {
                _isSubmitting.value = false
            }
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

    fun rateUser(userId: String, rating: Float) {
        UserSession.rateUser(userId, rating)
    }
}
