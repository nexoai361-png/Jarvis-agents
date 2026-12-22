package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

@Immutable
data class ReversXPalette(
  val isDark: Boolean,
  val background: Color,
  val composerSurface: Color,
  val composerBorder: Color,
  val composerPlusActive: Color,
  val plusSheetContainer: Color,
  val plusTileSurface: Color,
  val plusSheetDivider: Color,
  val settingsContainer: Color,
  val settingsCard: Color,
  val settingsBadge: Color,
  val settingsDivider: Color,
  val settingsTextPrimary: Color,
  val settingsTextSecondary: Color,
  val settingsIconTint: Color,
  val settingsDropdownBorder: Color,
  val userBubble: Color,
  val chatText: Color,
  val actionIconMuted: Color,
  val actionIconActive: Color,
  val menuSurface: Color,
  val menuBorder: Color,
  val holdDropdownSurface: Color,
  val holdDropdownBorder: Color,
  val sidebarBackground: Color,
  val sidebarRightBorder: Color,
  val sidebarSearchSurface: Color,
  val sidebarActiveItem: Color,
  val sidebarDialogSurface: Color,
  val accentText: Color,
  val tempActiveSurface: Color,
  val dragHandleColor: Color,
  val modalAccent: Color,
  val byokCard: Color,
  val byokModalSurface: Color,
  val byokPeachAccent: Color,
  val byokMutedIcon: Color,
  val byokFieldBorder: Color,
  val byokBackCircle: Color,
)

private val DarkPalette =
  ReversXPalette(
    isDark = true,
    background = Color(0xFF000000),
    composerSurface = Color(0xFF212121),
    composerBorder = Color(0xFF2F2F32),
    composerPlusActive = Color(0xFF333336),
    plusSheetContainer = Color(0xFF000000),
    plusTileSurface = Color(0xFF212121),
    plusSheetDivider = Color(0xFF212121),
    settingsContainer = Color(0xFF000000),
    settingsCard = Color(0xFF212121),
    settingsBadge = Color(0xFF2F2F32),
    settingsDivider = Color(0xFF303034),
    settingsTextPrimary = Color(0xFFFFFFFF),
    settingsTextSecondary = Color(0xFF9E9EA2),
    settingsIconTint = Color(0xFFF2F2F2),
    settingsDropdownBorder = Color(0xFF343438),
    userBubble = Color(0xFF2F2F32),
    chatText = Color(0xFFF3F3F5),
    actionIconMuted = Color(0xFFB5B5BC),
    actionIconActive = Color(0xFFFFFFFF),
    menuSurface = Color(0xFF121316),
    menuBorder = Color(0xFF26272C),
    holdDropdownSurface = Color(0xFF1A1A20),
    holdDropdownBorder = Color(0xFF2D2D36),
    sidebarBackground = Color(0xFF000000),
    sidebarRightBorder = Color(0xFF28282C),
    sidebarSearchSurface = Color(0xFF19191D),
    sidebarActiveItem = Color(0xFF202026),
    sidebarDialogSurface = Color(0xFF1B1B1B),
    accentText = PlusAccent,
    tempActiveSurface = TempActiveSurface,
    dragHandleColor = Color(0xFF4A4A4E),
    modalAccent = Color(0xFF6B9BF8),
    byokCard = Color(0xFF0C0A0A),
    byokModalSurface = Color(0xFF1B1F1C),
    byokPeachAccent = Color(0xFFF3B7AF),
    byokMutedIcon = Color(0xFF726E6E),
    byokFieldBorder = Color(0xFF8C928D),
    byokBackCircle = Color(0xFF181414),
  )

private val LightPalette =
  ReversXPalette(
    isDark = false,
    background = Color(0xFFFFFFFF),
    composerSurface = Color(0xFFF2F2F5),
    composerBorder = Color(0xFFE0E0E6),
    composerPlusActive = Color(0xFFE2E2EA),
    plusSheetContainer = Color(0xFFFFFFFF),
    plusTileSurface = Color(0xFFF2F2F5),
    plusSheetDivider = Color(0xFFE8E8EE),
    settingsContainer = Color(0xFFFFFFFF),
    settingsCard = Color(0xFFF3F3F5),
    settingsBadge = Color(0xFFE4E4E9),
    settingsDivider = Color(0xFFE2E2E8),
    settingsTextPrimary = Color(0xFF111114),
    settingsTextSecondary = Color(0xFF6B6B74),
    settingsIconTint = Color(0xFF1A1A1E),
    settingsDropdownBorder = Color(0xFFDADAE0),
    userBubble = Color(0xFFE9E9EE),
    chatText = Color(0xFF141418),
    actionIconMuted = Color(0xFF686872),
    actionIconActive = Color(0xFF111114),
    menuSurface = Color(0xFFFFFFFF),
    menuBorder = Color(0xFFE0E0E6),
    holdDropdownSurface = Color(0xFFFFFFFF),
    holdDropdownBorder = Color(0xFFE0E0E6),
    sidebarBackground = Color(0xFFFFFFFF),
    sidebarRightBorder = Color(0xFFE4E4E8),
    sidebarSearchSurface = Color(0xFFF2F2F5),
    sidebarActiveItem = Color(0xFFEAEAEE),
    sidebarDialogSurface = Color(0xFFFFFFFF),
    accentText = Color(0xFF4F46E5),
    tempActiveSurface = Color(0xFFE8E9FC),
    dragHandleColor = Color(0xFFC8C8D0),
    modalAccent = Color(0xFF3367D6),
    byokCard = Color(0xFFF5F3F3),
    byokModalSurface = Color(0xFFFFFFFF),
    byokPeachAccent = Color(0xFFB34B3E),
    byokMutedIcon = Color(0xFF7C7878),
    byokFieldBorder = Color(0xFFB8B4B4),
    byokBackCircle = Color(0xFFECEAEA),
  )

private val LocalReversXPalette = staticCompositionLocalOf { DarkPalette }

object ReversXThemeTokens {
  val colors: ReversXPalette
    @Composable
    @ReadOnlyComposable
    get() = LocalReversXPalette.current
}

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

private val ReversXLightColorScheme =
  lightColorScheme(
    primary = Color(0xFF4F46E5),
    onPrimary = Color.White,
    secondary = Color(0xFF7C3AED),
    onSecondary = Color.White,
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF111114),
    surface = Color(0xFFF4F4F6),
    onSurface = Color(0xFF111114),
    surfaceVariant = Color(0xFFF2F2F5),
    onSurfaceVariant = Color(0xFF6B6B74),
    outline = Color(0xFFE2E2E8),
  )

@Composable
fun isDarkThemeActive(themeMode: AppThemeMode): Boolean =
  when (themeMode) {
    AppThemeMode.DARK -> true
    AppThemeMode.LIGHT -> false
    AppThemeMode.SYSTEM -> isSystemInDarkTheme()
  }

@Composable
fun ReversXTheme(
  appFontFamily: FontFamily = FontFamily.Default,
  themeMode: AppThemeMode = AppThemeMode.DARK,
  content: @Composable () -> Unit,
) {
  val isDark = isDarkThemeActive(themeMode)
  val colorScheme = if (isDark) ReversXDarkColorScheme else ReversXLightColorScheme
  val palette = if (isDark) DarkPalette else LightPalette
  val typography = remember(appFontFamily) { buildTypography(appFontFamily) }

  CompositionLocalProvider(LocalReversXPalette provides palette) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = typography,
      content = content,
    )
  }
}
