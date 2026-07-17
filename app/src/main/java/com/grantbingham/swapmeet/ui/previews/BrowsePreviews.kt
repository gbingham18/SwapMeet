package com.grantbingham.swapmeet.ui.previews

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.grantbingham.swapmeet.data.InMemoryListingsRepository
import com.grantbingham.swapmeet.ui.screens.BrowseScreen
import com.grantbingham.swapmeet.ui.theme.SwapMeetTheme
import com.grantbingham.swapmeet.ui.viewmodel.BrowseViewModel

@Suppress("ViewModelConstructorInComposable")
@Preview(showBackground = true)
@Composable
fun BrowseScreenPreview() {
    SwapMeetTheme {
        BrowseScreen(
            viewModel = BrowseViewModel(InMemoryListingsRepository()),
        )
    }
}
