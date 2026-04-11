package com.arkhomes.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val ArkLightColorScheme =
        lightColorScheme(
                primary = ArkSlate900,
                onPrimary = White,
                primaryContainer = ArkSlate800,
                onPrimaryContainer = White,
                secondary = ArkGold500,
                onSecondary = ArkSlate900,
                secondaryContainer = ArkGold100,
                onSecondaryContainer = ArkSlate900,
                background = White,
                onBackground = ArkSlate900,
                surface = ArkSlate50,
                onSurface = ArkSlate900,
                surfaceVariant = ArkSlate100,
                onSurfaceVariant = ArkSlate700,
                outline = ArkSlate400,
                error = ArkError,
                onError = White,
        )

private val ArkDarkColorScheme =
        darkColorScheme(
                primary = ArkSlate100,
                onPrimary = ArkSlate900,
                primaryContainer = ArkSlate800,
                onPrimaryContainer = ArkSlate100,
                secondary = ArkGold400,
                onSecondary = ArkSlate900,
                secondaryContainer = ArkSlate700,
                onSecondaryContainer = ArkGold300,
                background = ArkSlate900,
                onBackground = ArkSlate50,
                surface = ArkSlate800,
                onSurface = ArkSlate50,
                surfaceVariant = ArkSlate700,
                onSurfaceVariant = ArkSlate400,
                outline = ArkSlate600,
                error = ArkError,
                onError = White,
        )

@Composable
fun ArkHomesTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colorScheme = if (darkTheme) ArkDarkColorScheme else ArkLightColorScheme

    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
