package com.example.swapmeet.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.swapmeet.SwapMeetApp
import com.example.swapmeet.data.AuthState
import com.example.swapmeet.data.UserSession
import com.example.swapmeet.ui.screens.SignInScreen

@Composable
fun AuthGate() {
    val authState by UserSession.authState.collectAsState()

    when (authState) {
        is AuthState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
                content = { CircularProgressIndicator() },
            )
        }
        is AuthState.SignedOut -> SignInScreen()
        is AuthState.SignedIn -> SwapMeetApp()
    }
}
