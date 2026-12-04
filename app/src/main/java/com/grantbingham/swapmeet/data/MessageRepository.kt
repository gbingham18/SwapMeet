package com.grantbingham.swapmeet.data

import com.grantbingham.swapmeet.model.Message
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

interface MessageRepository {
    fun getMessages(tradeId: String): Flow<List<Message>>
    suspend fun sendMessage(message: Message)
}

class InMemoryMessageRepository : MessageRepository {

    private val _messages = MutableStateFlow<List<Message>>(emptyList())

    override fun getMessages(tradeId: String): Flow<List<Message>> =
        _messages.map { messages ->
            messages.filter { it.tradeId == tradeId }.sortedBy { it.timestamp }
        }

    override suspend fun sendMessage(message: Message) {
        _messages.value = _messages.value + message
    }
}
