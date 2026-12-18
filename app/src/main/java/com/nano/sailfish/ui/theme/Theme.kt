package com.nano.sailfish.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import com.nano.sailfish.ui.layout.LocalCompactLayout
import com.nano.sailfish.ui.layout.isCompactPhone

private val GreenDark = Color(0xFF1B5E4B)
private val GreenLight = Color(0xFFE8F5F0)

private val LightColors = lightColorScheme(
    primary = GreenDark,
    onPrimary = Color.White,
    primaryContainer = GreenLight,
    onPrimaryContainer = GreenDark,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7FD4B6),
    onPrimary = Color(0xFF003826),
    primaryContainer = Color(0xFF005138),
)

@Composable
fun NanoSailfishTheme(content: @Composable () -> Unit) {
    val compact = isCompactPhone()
    val colors = if (isSystemInDarkTheme()) DarkColors else LightColors
    val typography: Typography = if (compact) CompactTypography else Typography()

    CompositionLocalProvider(LocalCompactLayout provides compact) {
        MaterialTheme(
            colorScheme = colors,
            typography = typography,
            content = content,
        )
    }
}