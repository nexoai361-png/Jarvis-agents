package com.example.ui.theme

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import java.io.File
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject

@Immutable
data class ImportedFontOption(
  val storedFileName: String,
  val displayName: String,
  val originalFileName: String,
  val fontFamily: FontFamily,
)

@Immutable
data class AppFontState(
  val activeFontFileName: String? = null,
  val importedFonts: List<ImportedFontOption> = emptyList(),
  val activeFontFamily: FontFamily = FontFamily.Default,
  val errorMessage: String? = null,
) {
  val activeFontDisplayName: String?
    get() = importedFonts.firstOrNull { it.storedFileName == activeFontFileName }?.displayName
}

object AppFontManager {
  private const val PREFS_NAME = "reversx_appearance_prefs"
  private const val KEY_ACTIVE_FONT = "active_font_file"
  private const val KEY_IMPORTED_FONTS = "imported_fonts_json"
  private const val FONTS_DIR_NAME = "custom_fonts"
  private const val MAX_FONT_BYTES = 20 * 1024 * 1024

  private var isInitialized = false
  private val _state = MutableStateFlow(AppFontState())
  val state: StateFlow<AppFontState> = _state.asStateFlow()

  @Synchronized
  fun ensureInitialized(context: Context) {
    if (isInitialized) return
    isInitialized = true
    val appContext = context.applicationContext
    val fontsDir = File(appContext.filesDir, FONTS_DIR_NAME).apply { mkdirs() }
    val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val savedActive = prefs.getString(KEY_ACTIVE_FONT, null)
    val savedListJson = prefs.getString(KEY_IMPORTED_FONTS, null)

    val loadedFonts = mutableListOf<ImportedFontOption>()
    if (!savedListJson.isNullOrBlank()) {
      runCatching {
        val array = JSONArray(savedListJson)
        for (i in 0 until array.length()) {
          val obj = array.optJSONObject(i) ?: continue
          val stored = obj.optString("storedFileName")
          val display = obj.optString("displayName")
          val original = obj.optString("originalFileName")
          if (stored.isNotBlank()) {
            val file = File(fontsDir, stored)
            if (file.isFile) {
              buildComposeFontFamily(file)?.let { family ->
                loadedFonts.add(
                  ImportedFontOption(
                    storedFileName = stored,
                    displayName = display.ifBlank { cleanDisplayName(original.ifBlank { stored }) },
                    originalFileName = original.ifBlank { stored },
                    fontFamily = family,
                  ),
                )
              }
            }
          }
        }
      }
    }

    val activeOption = loadedFonts.firstOrNull { it.storedFileName == savedActive }
    _state.value =
      AppFontState(
        activeFontFileName = activeOption?.storedFileName,
        importedFonts = loadedFonts,
        activeFontFamily = activeOption?.fontFamily ?: FontFamily.Default,
      )
  }

  fun importFontFromUri(
    context: Context,
    uri: Uri,
    invalidFormatMessage: String,
    failedLoadMessage: String,
  ) {
    val appContext = context.applicationContext
    ensureInitialized(appContext)
    val fontsDir = File(appContext.filesDir, FONTS_DIR_NAME).apply { mkdirs() }

    val originalName = resolveFileName(appContext, uri) ?: "CustomFont.ttf"
    val lowerName = originalName.lowercase(Locale.ROOT)
    val hasFontExt = lowerName.endsWith(".ttf") || lowerName.endsWith(".otf")

    val bytes =
      runCatching {
        appContext.contentResolver.openInputStream(uri)?.use { input ->
          val buffer = ByteArray(8192)
          val out = java.io.ByteArrayOutputStream()
          var total = 0
          while (true) {
            val read = input.read(buffer)
            if (read <= 0) break
            total += read
            if (total > MAX_FONT_BYTES) {
              throw IllegalArgumentException("Font file too large")
            }
            out.write(buffer, 0, read)
          }
          out.toByteArray()
        }
      }.getOrNull()

    if (bytes == null || bytes.size < 12) {
      _state.update { it.copy(errorMessage = failedLoadMessage) }
      return
    }

    if (!hasFontExt && !hasSfntHeader(bytes)) {
      _state.update { it.copy(errorMessage = invalidFormatMessage) }
      return
    }

    val ext = if (lowerName.endsWith(".otf")) "otf" else "ttf"
    val sanitizedBase =
      originalName
        .substringBeforeLast('.')
        .replace(Regex("[^A-Za-z0-9._-]"), "_")
        .trim('_')
        .ifBlank { "CustomFont" }
    val storedFileName = "${System.currentTimeMillis()}_${sanitizedBase}.$ext"
    val destFile = File(fontsDir, storedFileName)

    val writeSucceeded =
      runCatching {
        destFile.writeBytes(bytes)
        true
      }.getOrDefault(false)

    if (!writeSucceeded) {
      destFile.delete()
      _state.update { it.copy(errorMessage = failedLoadMessage) }
      return
    }

    val fontFamily = buildComposeFontFamily(destFile)
    if (fontFamily == null) {
      destFile.delete()
      _state.update { it.copy(errorMessage = invalidFormatMessage) }
      return
    }

    val displayName = cleanDisplayName(originalName)
    val newOption =
      ImportedFontOption(
        storedFileName = storedFileName,
        displayName = displayName,
        originalFileName = originalName,
        fontFamily = fontFamily,
      )

    _state.update { current ->
      val updatedList = listOf(newOption) + current.importedFonts
      persist(appContext, storedFileName, updatedList)
      current.copy(
        activeFontFileName = storedFileName,
        importedFonts = updatedList,
        activeFontFamily = fontFamily,
        errorMessage = null,
      )
    }
  }

  fun selectSystemDefault(context: Context) {
    val appContext = context.applicationContext
    ensureInitialized(appContext)
    _state.update { current ->
      persist(appContext, null, current.importedFonts)
      current.copy(
        activeFontFileName = null,
        activeFontFamily = FontFamily.Default,
        errorMessage = null,
      )
    }
  }

  fun selectCustomFont(context: Context, storedFileName: String) {
    val appContext = context.applicationContext
    ensureInitialized(appContext)
    _state.update { current ->
      val match = current.importedFonts.firstOrNull { it.storedFileName == storedFileName }
        ?: return@update current
      persist(appContext, match.storedFileName, current.importedFonts)
      current.copy(
        activeFontFileName = match.storedFileName,
        activeFontFamily = match.fontFamily,
        errorMessage = null,
      )
    }
  }

  fun deleteCustomFont(context: Context, storedFileName: String) {
    val appContext = context.applicationContext
    ensureInitialized(appContext)
    val fontsDir = File(appContext.filesDir, FONTS_DIR_NAME)
    runCatching { File(fontsDir, storedFileName).delete() }

    _state.update { current ->
      val updatedList = current.importedFonts.filterNot { it.storedFileName == storedFileName }
      val nextActive =
        if (current.activeFontFileName == storedFileName) {
          null
        } else {
          current.activeFontFileName
        }
      val nextFamily =
        updatedList.firstOrNull { it.storedFileName == nextActive }?.fontFamily
          ?: FontFamily.Default
      persist(appContext, nextActive, updatedList)
      current.copy(
        activeFontFileName = nextActive,
        importedFonts = updatedList,
        activeFontFamily = nextFamily,
        errorMessage = null,
      )
    }
  }

  fun clearError() {
    _state.update { it.copy(errorMessage = null) }
  }

  private fun persist(
    context: Context,
    activeFileName: String?,
    fonts: List<ImportedFontOption>,
  ) {
    val array = JSONArray()
    fonts.forEach { font ->
      val obj =
        JSONObject().apply {
          put("storedFileName", font.storedFileName)
          put("displayName", font.displayName)
          put("originalFileName", font.originalFileName)
        }
      array.put(obj)
    }
    context
      .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .putString(KEY_ACTIVE_FONT, activeFileName)
      .putString(KEY_IMPORTED_FONTS, array.toString())
      .apply()
  }

  private fun buildComposeFontFamily(file: File): FontFamily? {
    val isValidTypeface =
      runCatching {
        Typeface.createFromFile(file)
        true
      }.getOrDefault(false)
    if (!isValidTypeface) return null

    return runCatching {
      FontFamily(
        Font(file = file, weight = FontWeight.Light),
        Font(file = file, weight = FontWeight.Normal),
        Font(file = file, weight = FontWeight.Medium),
        Font(file = file, weight = FontWeight.SemiBold),
        Font(file = file, weight = FontWeight.Bold),
      )
    }.getOrNull()
  }

  private fun hasSfntHeader(bytes: ByteArray): Boolean {
    if (bytes.size < 4) return false
    val b0 = bytes[0].toInt() and 0xFF
    val b1 = bytes[1].toInt() and 0xFF
    val b2 = bytes[2].toInt() and 0xFF
    val b3 = bytes[3].toInt() and 0xFF
    val isTrueType = b0 == 0x00 && b1 == 0x01 && b2 == 0x00 && b3 == 0x00
    val tag = String(bytes, 0, 4, Charsets.US_ASCII)
    return isTrueType || tag == "OTTO" || tag == "true" || tag == "typ1" || tag == "ttcf"
  }

  private fun cleanDisplayName(fileName: String): String {
    val base = fileName.substringAfterLast('/').substringBeforeLast('.')
    return base.replace('_', ' ').trim().ifBlank { fileName }
  }

  private fun resolveFileName(context: Context, uri: Uri): String? {
    return runCatching {
      context.contentResolver
        .query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
        ?.use { cursor ->
          if (cursor.moveToFirst()) {
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0) cursor.getString(idx) else null
          } else {
            null
          }
        }
    }.getOrNull()
      ?: uri.lastPathSegment?.substringAfterLast('/')
  }
}
