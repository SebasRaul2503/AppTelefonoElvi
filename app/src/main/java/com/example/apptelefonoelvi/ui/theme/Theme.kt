package com.example.apptelefonoelvi.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val HighContrastLightScheme = lightColorScheme(
    primary = CallGreen,
    onPrimary = OnCallGreen,
    secondary = AccentBlue,
    onSecondary = OnAccentBlue,
    background = BackgroundWhite,
    onBackground = TextBlack,
    surface = BackgroundWhite,
    onSurface = TextBlack,
    surfaceVariant = SurfaceLight,
    onSurfaceVariant = TextBlack,
    outline = DividerGray,
)

/**
 * Fixed high-contrast light theme. Dark mode and Material You dynamic colors
 * are intentionally disabled — elderly low-vision users benefit most from a
 * stable, predictable black-on-white palette with a strong green call action.
 */
@Composable
fun AppTelefonoElviTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = HighContrastLightScheme,
        typography = Typography,
        content = content
    )
}
