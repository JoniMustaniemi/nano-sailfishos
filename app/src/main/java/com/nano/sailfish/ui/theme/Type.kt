package com.nano.sailfish.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.unit.sp

private val Default = Typography()

val CompactTypography = Typography(
    displayLarge = Default.displayLarge,
    displayMedium = Default.displayMedium,
    displaySmall = Default.displaySmall,
    headlineLarge = Default.headlineLarge,
    headlineMedium = Default.headlineMedium,
    headlineSmall = Default.headlineSmall.copy(fontSize = 18.sp, lineHeight = 24.sp),
    titleLarge = Default.titleLarge.copy(fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = Default.titleMedium.copy(fontSize = 16.sp, lineHeight = 22.sp),
    titleSmall = Default.titleSmall.copy(fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = Default.bodyLarge.copy(fontSize = 15.sp, lineHeight = 21.sp),
    bodyMedium = Default.bodyMedium.copy(fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = Default.bodySmall.copy(fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = Default.labelLarge.copy(fontSize = 13.sp),
    labelMedium = Default.labelMedium.copy(fontSize = 12.sp),
    labelSmall = Default.labelSmall.copy(fontSize = 11.sp),
)