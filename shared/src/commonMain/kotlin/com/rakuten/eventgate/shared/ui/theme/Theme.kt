package com.rakuten.eventgate.shared.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val RakutenLightColorScheme = lightColorScheme(
    primary = RakutenPrimary,
    onPrimary = RakutenOnPrimary,
    surface = RakutenSurface,
    onSurface = RakutenOnSurface,
    onSurfaceVariant = RakutenOnSurfaceVariant,
    outline = RakutenOutline,
)

private val RakutenDarkColorScheme = darkColorScheme(
    primary = RakutenDarkPrimary,
    onPrimary = RakutenDarkOnPrimary,
    surface = RakutenDarkSurface,
    onSurface = RakutenDarkOnSurface,
    onSurfaceVariant = RakutenDarkOnSurfaceVariant,
    outline = RakutenDarkOutline,
)

@Composable
fun EventGateTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) RakutenDarkColorScheme else RakutenLightColorScheme,
        typography = EventGateTypography,
        content = content,
    )
}
