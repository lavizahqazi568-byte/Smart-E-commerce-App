package com.lavizah.shop.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LavizahLightColorScheme = lightColorScheme(
    primary = LavizahRose,
    onPrimary = LavizahWhite,
    primaryContainer = LavizahRoseSoft,
    onPrimaryContainer = LavizahRoseDark,
    secondary = LavizahPlum,
    onSecondary = LavizahWhite,
    secondaryContainer = LavizahPlumSoft,
    onSecondaryContainer = LavizahPlum,
    tertiary = LavizahBlack,
    onTertiary = LavizahWhite,
    background = LavizahWhite,
    onBackground = LavizahBlack,
    surface = LavizahWhite,
    onSurface = LavizahBlack,
    surfaceVariant = LavizahSage,
    onSurfaceVariant = LavizahCharcoal,
    outline = LavizahBorder,
    outlineVariant = LavizahSurfaceMuted,
    error = LavizahError,
    onError = LavizahWhite
)

@Composable
fun LavizahTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LavizahLightColorScheme,
        typography = LavizahTypography,
        content = content
    )
}
