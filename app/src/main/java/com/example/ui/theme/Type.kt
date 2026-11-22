package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val SourceCodeProFontFamily = FontFamily(
  Font(R.font.source_code_pro, FontWeight.Normal),
  Font(R.font.source_code_pro, FontWeight.Medium),
  Font(R.font.source_code_pro, FontWeight.SemiBold),
)

private val DefaultTypography = Typography()

fun buildTypography(fontFamily: FontFamily): Typography =
  Typography(
    displayLarge = DefaultTypography.displayLarge.copy(fontFamily = fontFamily),
    displayMedium = DefaultTypography.displayMedium.copy(fontFamily = fontFamily),
    displaySmall = DefaultTypography.displaySmall.copy(fontFamily = fontFamily),
    headlineLarge = DefaultTypography.headlineLarge.copy(fontFamily = fontFamily),
    headlineMedium = DefaultTypography.headlineMedium.copy(fontFamily = fontFamily),
    headlineSmall = DefaultTypography.headlineSmall.copy(fontFamily = fontFamily),
    titleLarge =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.2).sp,
      ),
    titleMedium =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.1).sp,
      ),
    titleSmall = DefaultTypography.titleSmall.copy(fontFamily = fontFamily),
    bodyLarge =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp,
      ),
    bodyMedium =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
      ),
    bodySmall = DefaultTypography.bodySmall.copy(fontFamily = fontFamily),
    labelLarge =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp,
      ),
    labelMedium =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
      ),
    labelSmall =
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.8.sp,
      ),
  )

val Typography = buildTypography(FontFamily.Default)
