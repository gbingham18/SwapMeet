package com.grantbingham.swapmeet.ui.previews

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.grantbingham.swapmeet.ui.screens.SignInScreen
import com.grantbingham.swapmeet.ui.theme.SwapMeetTheme

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SignInScreenPreview() {
    SwapMeetTheme {
        SignInScreen()
    }
}
