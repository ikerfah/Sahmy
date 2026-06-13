package com.ikerfah.sahmy.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SahmyLightColors = lightColorScheme(
    primary = Emerald600,
    onPrimary = SurfaceWhite,
    primaryContainer = Emerald50,
    onPrimaryContainer = Emerald600,
    secondary = Teal600,
    onSecondary = SurfaceWhite,
    secondaryContainer = Teal50,
    onSecondaryContainer = Teal600,
    background = Slate50,
    onBackground = Slate900,
    surface = SurfaceWhite,
    onSurface = Slate900,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate500,
    outline = Slate300,
    outlineVariant = Slate100,
    error = StatusRed,
    onError = SurfaceWhite,
)

@Composable
fun SahmyTheme(
    content: @Composable () -> Unit
) {
    // Light theme only — clean, trustworthy fintech feel.
    MaterialTheme(
        colorScheme = SahmyLightColors,
        typography = Typography,
        content = content
    )
}
