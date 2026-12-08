package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.ReversXScreen
import com.example.ui.theme.AppFontManager
import com.example.ui.theme.AppThemeManager
import com.example.ui.theme.ReversXTheme
import com.example.ui.theme.isDarkThemeActive

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    AppFontManager.ensureInitialized(applicationContext)
    AppThemeManager.ensureInitialized(applicationContext)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
    )
    setContent {
      val fontState by AppFontManager.state.collectAsStateWithLifecycle()
      val themeMode by AppThemeManager.themeMode.collectAsStateWithLifecycle()
      val isDark = isDarkThemeActive(themeMode)

      LaunchedEffect(isDark) {
        val barStyle =
          if (isDark) {
            SystemBarStyle.dark(Color.TRANSPARENT)
          } else {
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
          }
        enableEdgeToEdge(
          statusBarStyle = barStyle,
          navigationBarStyle = barStyle,
        )
      }

      ReversXTheme(
        appFontFamily = fontState.activeFontFamily,
        themeMode = themeMode,
      ) {
        ReversXScreen()
      }
    }
  }
}
