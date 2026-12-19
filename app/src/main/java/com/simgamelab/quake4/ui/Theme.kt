package com.simgamelab.quake4.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object QuakeColors {
    val Navy = Color(0xFF050A14)
    val Black = Color(0xFF000000)
    val Cyan = Color(0xFF22D3EE)
    val TextPrimary = Color(0xFFE6F1F5)
    val TextMuted = Color(0xFF8FA3AD)
    val Error = Color(0xFFFF8A80)
}

private val QuakeDarkScheme = darkColorScheme(
    primary = QuakeColors.Cyan,
    onPrimary = QuakeColors.Navy,
    background = QuakeColors.Navy,
    onBackground = QuakeColors.TextPrimary,
    surface = QuakeColors.Navy,
    onSurface = QuakeColors.TextPrimary,
    error = QuakeColors.Error,
)

@Composable
fun Quake4Theme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = QuakeDarkScheme, content = content)
}
