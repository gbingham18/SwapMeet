package com.grantbingham.swapmeet.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.grantbingham.swapmeet.SwapMeetApp
import com.grantbingham.swapmeet.data.AuthState
import com.grantbingham.swapmeet.data.UserSession
import com.grantbingham.swapmeet.ui.screens.SignInScreen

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
