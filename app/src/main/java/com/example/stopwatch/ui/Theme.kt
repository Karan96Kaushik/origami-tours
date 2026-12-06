package com.example.stopwatch.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Ink = Color(0xFF173B35)
private val Paper = Color(0xFFF5F1E7)
private val Coral = Color(0xFFE56B4A)
private val MutedInk = Color(0xFF66736B)

private val OrigamiColors = lightColorScheme(
    primary = Ink,
    onPrimary = Color.White,
    secondary = Coral,
    onSecondary = Color.White,
    background = Paper,
    onBackground = Ink,
    surface = Color(0xFFFFFEFA),
    onSurface = Ink,
    onSurfaceVariant = MutedInk,
    outlineVariant = Color(0xFFD8D5C9)
)

@Composable
fun OrigamiTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = OrigamiColors,
        content = content
    )
}
