package com.rakuten.eventgate.shared.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val RakutenColorScheme = lightColorScheme(
    primary = RakutenPrimary,
    onPrimary = RakutenOnPrimary,
    surface = RakutenSurface,
    onSurface = RakutenOnSurface,
    onSurfaceVariant = RakutenOnSurfaceVariant,
    outline = RakutenOutline,
)

@Composable
fun EventGateTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RakutenColorScheme,
        typography = EventGateTypography,
        content = content,
    )
}
