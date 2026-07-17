package com.grantbingham.swapmeet.data

import com.grantbingham.swapmeet.model.Message
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class FirestoreMessageRepository : MessageRepository {

    private val db = FirebaseFirestore.getInstance()

    override fun getMessages(tradeId: String): Flow<List<Message>> = callbackFlow {
        val registration = db.collection("trades").document(tradeId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val messages = snapshot?.documents?.mapNotNull { it.toMessage(tradeId) } ?: emptyList()
                trySend(messages)
            }
        awaitClose { registration.remove() }
    }

    override suspend fun sendMessage(message: Message) {
        db.collection("trades").document(message.tradeId)
            .collection("messages")
            .document(message.id)
            .set(message.toFirestoreMap())
            .await()
    }
}

private fun DocumentSnapshot.toMessage(tradeId: String): Message? {
    return try {
        Message(
            id = id,
            tradeId = tradeId,
            senderId = getString("senderId") ?: return null,
            senderName = getString("senderName") ?: "",
            text = getString("text") ?: "",
            timestamp = getLong("timestamp") ?: 0L,
        )
    } catch (e: Exception) {
        null
    }
}

private fun Message.toFirestoreMap(): Map<String, Any?> = hashMapOf(
    "senderId" to senderId,
    "senderName" to senderName,
    "text" to text,
    "timestamp" to timestamp,
)
