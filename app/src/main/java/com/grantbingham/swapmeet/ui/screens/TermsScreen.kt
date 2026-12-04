package com.grantbingham.swapmeet.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.grantbingham.swapmeet.ui.theme.SwapMeetTheme

// Draft terms for the beta. Replace with reviewed legal copy before launch.
private val termsSections = listOf(
    "1. Acceptance of Terms" to
        "By creating an account or using SwapMeet, you agree to these Terms & " +
        "Conditions. If you do not agree, do not use the app.",
    "2. What SwapMeet Is" to
        "SwapMeet is a platform for listing items and arranging trades with other " +
        "users. SwapMeet is not a party to any trade, does not own or inspect the " +
        "items listed, and makes no guarantees about their condition, authenticity, " +
        "or value.",
    "3. Your Account" to
        "You are responsible for the accuracy of the information on your account and " +
        "for keeping your password secure. You must be at least 18 years old to use " +
        "SwapMeet.",
    "4. Listings and Trades" to
        "You may only list items you own and have the right to trade. Trades are " +
        "agreements between users: once both parties accept, completing the exchange — " +
        "including when, where, and how to meet — is your responsibility. Meet in safe, " +
        "public places and inspect items before completing a trade.",
    "5. Prohibited Items and Conduct" to
        "Do not list illegal, stolen, counterfeit, or hazardous items, and do not use " +
        "SwapMeet to harass, defraud, or spam other users. We may remove listings or " +
        "suspend accounts that violate these rules.",
    "6. Privacy" to
        "Your name and profile are only shared with another user after you both agree " +
        "to a trade. Contact information you add to your profile is visible to users " +
        "you trade with.",
    "7. Disclaimer and Liability" to
        "SwapMeet is provided \"as is\" without warranties of any kind. To the fullest " +
        "extent permitted by law, SwapMeet and its operator are not liable for any " +
        "loss, damage, or dispute arising from trades or use of the app.",
    "8. Changes" to
        "We may update these terms from time to time. Continued use of the app after " +
        "changes take effect constitutes acceptance of the updated terms.",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TermsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Terms & Conditions") },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        content = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                            )
                        }
                    )
                },
            )
        },
        modifier = modifier,
        content = { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                content = {
                    Text(
                        text = "Last updated: August 26, 2026",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    termsSections.forEach { (title, body) ->
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            content = {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = body,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        )
                    }
                }
            )
        }
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun TermsScreenPreview() {
    SwapMeetTheme {
        TermsScreen(onBack = {})
    }
}
