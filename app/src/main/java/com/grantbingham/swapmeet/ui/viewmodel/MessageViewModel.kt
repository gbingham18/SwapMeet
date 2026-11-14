package com.grantbingham.swapmeet.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grantbingham.swapmeet.data.FirestoreMessageRepository
import com.grantbingham.swapmeet.data.MessageRepository
import com.grantbingham.swapmeet.data.StorageRepository
import com.grantbingham.swapmeet.data.UserSession
import com.grantbingham.swapmeet.model.Message
import com.grantbingham.swapmeet.model.MessageType
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class MessageViewModel(
    private val repository: MessageRepository = FirestoreMessageRepository(),
    private val storageRepository: StorageRepository = StorageRepository(),
) : ViewModel() {

    // True while a photo or video is uploading, so the chat can show progress.
    private val _isSendingAttachment = MutableStateFlow(false)
    val isSendingAttachment: StateFlow<Boolean> = _isSendingAttachment

    // Emits once each time a photo or video fails to send.
    private val _attachmentFailed = MutableSharedFlow<Unit>()
    val attachmentFailed: SharedFlow<Unit> = _attachmentFailed

    fun getMessages(tradeId: String): StateFlow<List<Message>> =
        repository.getMessages(tradeId)
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private fun newMessage(tradeId: String, text: String = ""): Message = Message(
        id = UUID.randomUUID().toString(),
        tradeId = tradeId,
        senderId = UserSession.currentUserId,
        senderName = UserSession.currentUserName,
        text = text,
        timestamp = System.currentTimeMillis(),
    )

    fun sendMessage(tradeId: String, text: String) {
        viewModelScope.launch {
            repository.sendMessage(newMessage(tradeId, text))
        }
    }

    // Uploads a picked photo or video, then posts it as a message.
    fun sendAttachment(context: Context, tradeId: String, uri: Uri) {
        viewModelScope.launch {
            _isSendingAttachment.value = true
            try {
                val isVideo = context.contentResolver.getType(uri)?.startsWith("video/") == true
                val url = storageRepository.uploadImage(context, uri, "chats/$tradeId")
                repository.sendMessage(
                    newMessage(tradeId).copy(
                        type = if (isVideo) MessageType.Video else MessageType.Photo,
                        mediaUrl = url,
                    )
                )
            } catch (_: Exception) {
                _attachmentFailed.emit(Unit)
            } finally {
                _isSendingAttachment.value = false
            }
        }
    }

    // Posts the signed-in user's own name, phone and email as a contact card.
    fun sendContact(tradeId: String) {
        val user = UserSession.currentUser ?: return
        viewModelScope.launch {
            repository.sendMessage(
                newMessage(tradeId).copy(
                    type = MessageType.Contact,
                    contactName = user.name,
                    contactPhone = user.phone,
                    contactEmail = user.email,
                )
            )
        }
    }
}
