package com.example.swapmeet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.swapmeet.data.UserSession
import com.example.swapmeet.ui.AuthGate
import com.example.swapmeet.ui.theme.SwapMeetTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        UserSession.init(applicationContext)
        enableEdgeToEdge()
        setContent {
            SwapMeetTheme {
                AuthGate()
            }
        }
    }
}
