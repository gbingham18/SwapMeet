package com.example.swapmeet.data

import com.example.swapmeet.model.User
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

    fun updateProfile(name: String, email: String, phone: String) {
        scope.launch {
            repository.updateProfile(name, email, phone)
        }
    }

    fun signOut() {
        repository.signOut()
    }
}
