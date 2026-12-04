package com.grantbingham.swapmeet.data

import android.content.Context
import android.net.Uri
import com.grantbingham.swapmeet.MainActivity
import com.grantbingham.swapmeet.model.User
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class UserRepository {

    private val auth = FirebaseAuth.getInstance()
    private val usersCollection = FirebaseFirestore.getInstance().collection("users")
    private val storageRepository = StorageRepository()

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState

    init {
        auth.addAuthStateListener { firebaseAuth ->
            val firebaseUser = firebaseAuth.currentUser
            if (firebaseUser == null) {
                _authState.value = AuthState.SignedOut
            } else {
                usersCollection.document(firebaseUser.uid).get()
                    .addOnSuccessListener { doc ->
                        val user = User(
                            id = firebaseUser.uid,
                            name = doc.getString("name") ?: "",
                            email = firebaseUser.email ?: "",
                            phone = doc.getString("phone") ?: "",
                            rating = doc.getDouble("rating")?.toFloat() ?: 0f,
                            totalRatings = doc.getLong("totalRatings")?.toInt() ?: 0,
                            tradeCount = doc.getLong("tradeCount")?.toInt() ?: 0,
                            photoUrl = doc.getString("photoUrl"),
                        )
                        _authState.value = AuthState.SignedIn(user)
                    }
                    .addOnFailureListener {
                        _authState.value = AuthState.SignedOut
                    }
            }
        }
    }

    suspend fun signUp(name: String, email: String, phone: String, password: String): Result<User> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid ?: throw Exception("Sign up failed")
            val user = User(id = uid, name = name, email = email, phone = phone)
            usersCollection.document(uid).set(
                hashMapOf(
                    "name" to name,
                    "email" to email,
                    "phone" to phone,
                    "rating" to 0f,
                    "totalRatings" to 0,
                )
            ).await()
            _authState.value = AuthState.SignedIn(user)
            saveFcmToken(uid)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signIn(email: String, password: String): Result<User> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid ?: throw Exception("Sign in failed")
            val doc = usersCollection.document(uid).get().await()
            val user = User(
                id = uid,
                name = doc.getString("name") ?: "",
                email = email,
                phone = doc.getString("phone") ?: "",
                rating = doc.getDouble("rating")?.toFloat() ?: 0f,
                totalRatings = doc.getLong("totalRatings")?.toInt() ?: 0,
                tradeCount = doc.getLong("tradeCount")?.toInt() ?: 0,
                photoUrl = doc.getString("photoUrl"),
            )
            _authState.value = AuthState.SignedIn(user)
            saveFcmToken(uid)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun saveFcmToken(uid: String) {
        val pending = MainActivity.pendingFcmToken
        if (pending != null) {
            MainActivity.pendingFcmToken = null
            usersCollection.document(uid).update("fcmToken", pending)
        } else {
            FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                usersCollection.document(uid).update("fcmToken", token)
            }
        }
    }

    suspend fun updateProfile(name: String, email: String, phone: String) {
        val uid = auth.currentUser?.uid ?: return
        usersCollection.document(uid).update(
            mapOf<String, Any>(
                "name" to name,
                "email" to email,
                "phone" to phone,
            )
        ).await()
        val current = _authState.value
        if (current is AuthState.SignedIn) {
            _authState.value = AuthState.SignedIn(
                current.user.copy(name = name, email = email, phone = phone)
            )
        }
    }

    suspend fun updateFcmToken(token: String) {
        val uid = auth.currentUser?.uid ?: return
        usersCollection.document(uid).update("fcmToken", token).await()
    }

    suspend fun updatePhotoUrl(context: Context, photoUri: Uri) {
        val uid = auth.currentUser?.uid ?: return
        val current = _authState.value
        val oldPhotoUrl = (current as? AuthState.SignedIn)?.user?.photoUrl
        val downloadUrl = storageRepository.uploadImage(context, photoUri, "avatars")
        usersCollection.document(uid).update("photoUrl", downloadUrl).await()
        if (oldPhotoUrl != null) {
            storageRepository.deleteImage(oldPhotoUrl)
        }
        if (current is AuthState.SignedIn) {
            _authState.value = AuthState.SignedIn(
                current.user.copy(photoUrl = downloadUrl)
            )
        }
    }

    suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        return try {
            auth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit> {
        return try {
            val user = auth.currentUser ?: throw Exception("Not signed in")
            val email = user.email ?: throw Exception("No email on this account")
            // Firebase requires a recent sign-in before allowing a password
            // change, so verify the current password via reauthentication first.
            val credential = EmailAuthProvider.getCredential(email, currentPassword)
            user.reauthenticate(credential).await()
            user.updatePassword(newPassword).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Another user's public stats (rating, completed trades), read live so a
    // listing always shows its owner's current numbers.
    suspend fun getUserStats(userId: String): User? {
        return try {
            val doc = usersCollection.document(userId).get().await()
            if (!doc.exists()) return null
            User(
                id = userId,
                name = doc.getString("name") ?: "",
                email = "",
                phone = "",
                rating = doc.getDouble("rating")?.toFloat() ?: 0f,
                totalRatings = doc.getLong("totalRatings")?.toInt() ?: 0,
                tradeCount = doc.getLong("tradeCount")?.toInt() ?: 0,
            )
        } catch (e: Exception) {
            null
        }
    }

    suspend fun rateUser(userId: String, newRating: Float) {
        val doc = usersCollection.document(userId).get().await()
        val currentRating = doc.getDouble("rating")?.toFloat() ?: 0f
        val totalRatings = doc.getLong("totalRatings")?.toInt() ?: 0
        val updatedTotal = totalRatings + 1
        val updatedRating = (currentRating * totalRatings + newRating) / updatedTotal
        usersCollection.document(userId).update(
            mapOf(
                "rating" to updatedRating,
                "totalRatings" to updatedTotal,
            )
        ).await()
    }

    suspend fun signOut() {
        // Clear this device's token from the user's doc BEFORE revoking auth, so
        // future pushes for this account no longer target this device. Must run
        // while still authenticated or Firestore rules will reject the write.
        val uid = auth.currentUser?.uid
        if (uid != null) {
            try {
                usersCollection.document(uid).update("fcmToken", null).await()
            } catch (e: Exception) {
                // Best effort — sign out regardless of whether the clear succeeded.
            }
        }
        auth.signOut()
    }
}
