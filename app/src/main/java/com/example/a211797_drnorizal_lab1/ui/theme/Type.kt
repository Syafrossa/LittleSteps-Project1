
package com.example.a211797_drnorizal_lab1.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

// =====================================
// LITTLESTEPS FONT
// =====================================

private val LittleStepsFont = FontFamily.Default

// Material 3 default typography
private val baseline = Typography()

// =====================================
// LITTLESTEPS CUSTOM TYPOGRAPHY
// =====================================

val AppTypography = Typography(

    displayLarge = baseline.displayLarge.copy(
        fontFamily = LittleStepsFont
    ),

    displayMedium = baseline.displayMedium.copy(
        fontFamily = LittleStepsFont
    ),

    displaySmall = baseline.displaySmall.copy(
        fontFamily = LittleStepsFont
    ),

    headlineLarge = baseline.headlineLarge.copy(
        fontFamily = LittleStepsFont,
        fontWeight = FontWeight.Bold
    ),

    headlineMedium = baseline.headlineMedium.copy(
        fontFamily = LittleStepsFont,
        fontWeight = FontWeight.Bold
    ),

    headlineSmall = baseline.headlineSmall.copy(
        fontFamily = LittleStepsFont,
        fontWeight = FontWeight.Bold
    ),

    titleLarge = baseline.titleLarge.copy(
        fontFamily = LittleStepsFont,
        fontWeight = FontWeight.Bold
    ),

    titleMedium = baseline.titleMedium.copy(
        fontFamily = LittleStepsFont,
        fontWeight = FontWeight.SemiBold
    ),

    titleSmall = baseline.titleSmall.copy(
        fontFamily = LittleStepsFont,
        fontWeight = FontWeight.SemiBold
    ),

    bodyLarge = baseline.bodyLarge.copy(
        fontFamily = LittleStepsFont
    ),

    bodyMedium = baseline.bodyMedium.copy(
        fontFamily = LittleStepsFont
    ),

    bodySmall = baseline.bodySmall.copy(
        fontFamily = LittleStepsFont
    ),

    labelLarge = baseline.labelLarge.copy(
        fontFamily = LittleStepsFont,
        fontWeight = FontWeight.Bold
    ),

    labelMedium = baseline.labelMedium.copy(
        fontFamily = LittleStepsFont
    ),

    labelSmall = baseline.labelSmall.copy(
        fontFamily = LittleStepsFont
    )
)
