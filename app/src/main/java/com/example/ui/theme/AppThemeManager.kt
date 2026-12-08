package com.example.ui.theme

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppThemeMode(val storageValue: String) {
  DARK("dark"),
  LIGHT("light"),
  SYSTEM("system"),
  ;

  companion object {
    fun fromStorageValue(raw: String?): AppThemeMode =
      entries.firstOrNull { it.storageValue == raw } ?: DARK
  }
}

object AppThemeManager {
  private const val PREFS_NAME = "reversx_appearance_prefs"
  private const val KEY_THEME_MODE = "theme_mode"

  private var isInitialized = false
  private val _themeMode = MutableStateFlow(AppThemeMode.DARK)
  val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

  @Synchronized
  fun ensureInitialized(context: Context) {
    if (isInitialized) return
    isInitialized = true
    val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    _themeMode.value = AppThemeMode.fromStorageValue(prefs.getString(KEY_THEME_MODE, null))
  }

  fun setThemeMode(context: Context, mode: AppThemeMode) {
    val appContext = context.applicationContext
    ensureInitialized(appContext)
    _themeMode.value = mode
    appContext
      .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .putString(KEY_THEME_MODE, mode.storageValue)
      .apply()
  }
}
