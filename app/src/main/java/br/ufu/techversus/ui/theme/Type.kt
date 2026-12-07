package br.ufu.techversus.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Escala tipográfica do protótipo (fonte única Inter, hierarquia por peso e tamanho). */
fun techVersusTypography(family: FontFamily = InterFontFamily): Typography {
    fun style(size: Int, weight: FontWeight, lineHeight: Int, letterSpacing: Double = 0.0) = TextStyle(
        fontFamily = family,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        letterSpacing = letterSpacing.sp,
    )
    return Typography(
        displayLarge = style(57, FontWeight.Bold, 64),
        displayMedium = style(52, FontWeight.Bold, 56, -1.0),
        displaySmall = style(36, FontWeight.Bold, 44),
        headlineLarge = style(32, FontWeight.SemiBold, 40),
        headlineMedium = style(28, FontWeight.SemiBold, 36),
        headlineSmall = style(24, FontWeight.SemiBold, 32),
        titleLarge = style(20, FontWeight.SemiBold, 28),
        titleMedium = style(16, FontWeight.SemiBold, 22),
        titleSmall = style(14, FontWeight.SemiBold, 20),
        bodyLarge = style(16, FontWeight.Normal, 24),
        bodyMedium = style(14, FontWeight.Normal, 20),
        bodySmall = style(13, FontWeight.Normal, 18),
        labelLarge = style(14, FontWeight.Medium, 20),
        labelMedium = style(12, FontWeight.Medium, 16),
        labelSmall = style(11, FontWeight.Normal, 14),
    )
}
