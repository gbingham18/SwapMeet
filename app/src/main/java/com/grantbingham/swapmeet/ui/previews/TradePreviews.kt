package com.grantbingham.swapmeet.ui.previews

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.grantbingham.swapmeet.data.InMemoryTradeRepository
import com.grantbingham.swapmeet.model.TradeStatus
import com.grantbingham.swapmeet.ui.screens.TradeScreen
import com.grantbingham.swapmeet.ui.screens.TradeStatusBadge
import com.grantbingham.swapmeet.ui.theme.SwapMeetTheme
import com.grantbingham.swapmeet.ui.viewmodel.TradeViewModel

@Suppress("ViewModelConstructorInComposable")
@Preview(showBackground = true)
@Composable
fun TradeScreenPreview() {
    SwapMeetTheme {
        TradeScreen(
            viewModel = TradeViewModel(
                repository = InMemoryTradeRepository(),
                userId = "user1",
            ),
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TradeStatusBadgePreview() {
    SwapMeetTheme {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TradeStatusBadge(status = TradeStatus.Pending)
            TradeStatusBadge(status = TradeStatus.Accepted)
            TradeStatusBadge(status = TradeStatus.Declined)
            TradeStatusBadge(status = TradeStatus.Completed)
            TradeStatusBadge(status = TradeStatus.Abandoned)
        }
    }
}
