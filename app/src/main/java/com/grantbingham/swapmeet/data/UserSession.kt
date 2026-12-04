package com.grantbingham.swapmeet.data

import android.content.Context
import android.net.Uri
import com.grantbingham.swapmeet.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface AuthState {
    data object Loading : AuthState
    data object SignedOut : AuthState
    data class SignedIn(val user: User) : AuthState
}

object UserSession {

    private val repository = UserRepository()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val authState: StateFlow<AuthState> = repository.authState

    val currentUserId: String
        get() = (authState.value as? AuthState.SignedIn)?.user?.id ?: ""

    val currentUserName: String
        get() = (authState.value as? AuthState.SignedIn)?.user?.name ?: ""

    suspend fun signUp(name: String, email: String, phone: String, password: String): Result<User> =
        repository.signUp(name, email, phone, password)

    suspend fun signIn(email: String, password: String): Result<User> =
        repository.signIn(email, password)

    suspend fun updateProfile(name: String, email: String, phone: String): Result<Unit> {
        return try {
            repository.updateProfile(name, email, phone)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun updateFcmToken(token: String) {
        scope.launch {
            repository.updateFcmToken(token)
        }
    }

    suspend fun updatePhotoUrl(context: Context, photoUri: Uri) {
        repository.updatePhotoUrl(context, photoUri)
    }

    suspend fun sendPasswordResetEmail(email: String): Result<Unit> =
        repository.sendPasswordResetEmail(email)

    suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit> =
        repository.changePassword(currentPassword, newPassword)

    val currentUser: User?
        get() = (authState.value as? AuthState.SignedIn)?.user

    suspend fun getUserStats(userId: String): User? = repository.getUserStats(userId)

    fun rateUser(userId: String, rating: Float) {
        scope.launch {
            repository.rateUser(userId, rating)
        }
    }

    fun signOut() {
        scope.launch {
            repository.signOut()
        }
    }
}
