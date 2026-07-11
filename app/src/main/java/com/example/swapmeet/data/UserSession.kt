package com.example.swapmeet.data

import android.content.Context
import com.example.swapmeet.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AuthState {
    data object Loading : AuthState
    data object SignedOut : AuthState
    data class SignedIn(val user: User) : AuthState
}

object UserSession {

    private lateinit var repository: UserRepository
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    lateinit var authState: StateFlow<AuthState>
        private set

    val currentUserId: String
        get() = (authState.value as? AuthState.SignedIn)?.user?.id ?: ""

    val currentUserName: String
        get() = (authState.value as? AuthState.SignedIn)?.user?.name ?: ""

    fun init(context: Context) {
        repository = UserRepository(context.userDataStore)
        authState = repository.userFlow
            .map { user ->
                if (user != null) AuthState.SignedIn(user) else AuthState.SignedOut
            }
            .stateIn(scope, SharingStarted.Eagerly, AuthState.Loading)
    }

    fun signIn(name: String, email: String, phone: String) {
        scope.launch {
            repository.signIn(name, email, phone)
        }
    }

    fun updateProfile(name: String, email: String, phone: String) {
        scope.launch {
            repository.updateProfile(name, email, phone)
        }
    }

    fun signOut() {
        scope.launch {
            repository.signOut()
        }
    }
}
