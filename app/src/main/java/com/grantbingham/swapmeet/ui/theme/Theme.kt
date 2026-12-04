package com.grantbingham.swapmeet.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Navy80,
    secondary = NavyGrey80,
    tertiary = Amber80,
    onPrimary = Color(0xFF0A1F36),
    primaryContainer = Color(0xFF253D58),
    onPrimaryContainer = Navy80,
    secondaryContainer = Color(0xFF3A4455),
    onSecondaryContainer = NavyGrey80,
    tertiaryContainer = Color(0xFF5C3D00),
    onTertiaryContainer = Amber80,
)

private val LightColorScheme = lightColorScheme(
    primary = Navy40,
    secondary = NavyGrey40,
    tertiary = Amber40,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E3F8),
    onPrimaryContainer = Color(0xFF0A1F36),
    secondaryContainer = Color(0xFFDADFE8),
    onSecondaryContainer = Color(0xFF1E2A38),
    tertiaryContainer = Color(0xFFFFECCC),
    onTertiaryContainer = Color(0xFF4A2F00),
    surface = Color(0xFFFAFAFC),
    onSurface = Color(0xFF1A1C1E),
    surfaceVariant = Color(0xFFE0E3EA),
    onSurfaceVariant = Color(0xFF44474E),
)

@Composable
fun SwapMeetTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
