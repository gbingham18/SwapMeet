package com.example.swapmeet.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.swapmeet.data.FirestoreMessageRepository
import com.example.swapmeet.data.MessageRepository
import com.example.swapmeet.data.UserSession
import com.example.swapmeet.model.Message
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class MessageViewModel(
    private val repository: MessageRepository = FirestoreMessageRepository(),
) : ViewModel() {

    fun getMessages(tradeId: String): StateFlow<List<Message>> =
        repository.getMessages(tradeId)
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun sendMessage(tradeId: String, text: String) {
        viewModelScope.launch {
            val message = Message(
                id = UUID.randomUUID().toString(),
                tradeId = tradeId,
                senderId = UserSession.currentUserId,
                senderName = UserSession.currentUserName,
                text = text,
                timestamp = System.currentTimeMillis(),
            )
            repository.sendMessage(message)
        }
    }
}
