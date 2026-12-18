package com.nano.sailfish.ui.layout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Commodore Callback 8020 inner panel is 480×640 px (portrait).
 * Density on device may differ; treat short/narrow screens as compact.
 */
object Callback8020 {
    const val DISPLAY_WIDTH_PX = 480
    const val DISPLAY_HEIGHT_PX = 640
}

val LocalCompactLayout = staticCompositionLocalOf { false }

@Composable
fun isCompactPhone(): Boolean {
    val config = LocalConfiguration.current
    return config.screenHeightDp <= 640 || config.screenWidthDp <= 400
}

object NanoSpacing {
    val screenHorizontal: Dp
        @Composable get() = if (LocalCompactLayout.current) 8.dp else 16.dp

    val screenVertical: Dp
        @Composable get() = if (LocalCompactLayout.current) 8.dp else 16.dp

    val chatComposer: Dp
        @Composable get() = if (LocalCompactLayout.current) 4.dp else 8.dp
}