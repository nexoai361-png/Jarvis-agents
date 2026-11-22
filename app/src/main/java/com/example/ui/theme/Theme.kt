package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontFamily

private val ReversXDarkColorScheme =
  darkColorScheme(
    primary = PlusIconAccent,
    onPrimary = PureBlack,
    secondary = VoiceGradientEnd,
    onSecondary = PureBlack,
    background = PureBlack,
    onBackground = TextPrimary,
    surface = SurfaceElevated,
    onSurface = TextPrimary,
    surfaceVariant = SurfacePill,
    onSurfaceVariant = TextSecondary,
    outline = SurfaceOutline,
  )

@Composable
fun ReversXTheme(
  appFontFamily: FontFamily = FontFamily.Default,
  content: @Composable () -> Unit,
) {
  val typography = remember(appFontFamily) { buildTypography(appFontFamily) }
  MaterialTheme(
    colorScheme = ReversXDarkColorScheme,
    typography = typography,
    content = content,
  )
}
