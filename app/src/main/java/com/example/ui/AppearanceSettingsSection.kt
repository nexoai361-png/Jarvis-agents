package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Regular
import com.adamglin.phosphoricons.regular.CaretDown
import com.adamglin.phosphoricons.regular.Check
import com.adamglin.phosphoricons.regular.Plus
import com.adamglin.phosphoricons.regular.Sun
import com.adamglin.phosphoricons.regular.TextAa
import com.adamglin.phosphoricons.regular.Trash
import com.example.R
import com.example.ui.theme.AppFontManager
import com.example.ui.theme.AppThemeManager
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.ReversXThemeTokens

private val AppearanceErrorText = Color(0xFFFF6B6B)

@Composable
internal fun AppearanceSettingsContent() {
  val context = LocalContext.current
  LaunchedEffect(context) {
    AppFontManager.ensureInitialized(context)
    AppThemeManager.ensureInitialized(context)
  }

  val palette = ReversXThemeTokens.colors
  val fontState by AppFontManager.state.collectAsStateWithLifecycle()
  val themeMode by AppThemeManager.themeMode.collectAsStateWithLifecycle()
  val invalidFontMessage = stringResource(R.string.settings_appearance_font_invalid)
  val failedFontMessage = stringResource(R.string.settings_appearance_font_failed)

  var isThemeModalVisible by remember { mutableStateOf(false) }

  val fontPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) {
        AppFontManager.importFontFromUri(
          context = context,
          uri = uri,
          invalidFormatMessage = invalidFontMessage,
          failedLoadMessage = failedFontMessage,
        )
      }
    }

  Column(
    modifier = Modifier.fillMaxWidth().testTag("appearance_settings_content"),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Theme Selector Trigger Card
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = palette.settingsCard,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(24.dp))
            .clickable(role = Role.Button) {
              isThemeModalVisible = true
            }
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .testTag("appearance_theme_dropdown_trigger"),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = PhosphorIcons.Regular.Sun,
          contentDescription = null,
          tint = palette.settingsIconTint,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.settings_appearance_theme),
            style = MaterialTheme.typography.bodyLarge.copy(
              fontSize = 15.5.sp,
              fontWeight = FontWeight.Medium,
            ),
            color = palette.settingsTextPrimary,
          )
          Spacer(modifier = Modifier.height(1.dp))
          Text(
            text = themeModeLabel(themeMode),
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
            color = palette.settingsTextSecondary,
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier.width(24.dp)
              .height(32.dp)
              .clip(RoundedCornerShape(50))
              .background(palette.settingsBadge),
        ) {
          Icon(
            imageVector = PhosphorIcons.Regular.CaretDown,
            contentDescription = null,
            tint = palette.settingsTextPrimary,
            modifier = Modifier.size(13.dp),
          )
        }
      }
    }

    if (isThemeModalVisible) {
      ThemeFloatingModal(
        selectedMode = themeMode,
        onSelectMode = { mode ->
          AppThemeManager.setThemeMode(context, mode)
          isThemeModalVisible = false
        },
        onDismiss = { isThemeModalVisible = false },
      )
    }

    // Font Option Card
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = palette.settingsCard,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .padding(start = 18.dp, end = 14.dp, top = 14.dp, bottom = 14.dp)
              .testTag("appearance_font_header_row"),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = PhosphorIcons.Regular.TextAa,
            contentDescription = null,
            tint = palette.settingsIconTint,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(14.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.settings_appearance_font_title),
              style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Medium,
              ),
              color = palette.settingsTextPrimary,
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
              text =
                fontState.activeFontDisplayName
                  ?: stringResource(R.string.settings_appearance_system_font),
              style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
              color = palette.settingsTextSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Surface(
            shape = RoundedCornerShape(50),
            color = palette.settingsBadge,
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(50))
                .clickable(role = Role.Button) {
                  AppFontManager.clearError()
                  fontPickerLauncher.launch(arrayOf("*/*"))
                }
                .testTag("appearance_add_font_button"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Icon(
                imageVector = PhosphorIcons.Regular.Plus,
                contentDescription = null,
                tint = palette.settingsTextPrimary,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = stringResource(R.string.settings_appearance_add_font),
                style = MaterialTheme.typography.labelLarge.copy(
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Medium,
                ),
                color = palette.settingsTextPrimary,
              )
            }
          }
        }

        HorizontalDivider(color = palette.settingsDivider, thickness = 0.8.dp)

        val isSystemSelected = fontState.activeFontFileName == null
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .minimumInteractiveComponentSize()
              .clickable(role = Role.RadioButton) {
                AppFontManager.selectSystemDefault(context)
              }
              .padding(horizontal = 18.dp, vertical = 14.dp)
              .testTag("appearance_font_system_default"),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.settings_appearance_system_font),
            style = MaterialTheme.typography.bodyLarge.copy(
              fontFamily = FontFamily.Default,
              fontSize = 15.sp,
              fontWeight = if (isSystemSelected) FontWeight.SemiBold else FontWeight.Normal,
            ),
            color = palette.settingsTextPrimary,
            modifier = Modifier.weight(1f),
          )
          if (isSystemSelected) {
            Icon(
              imageVector = PhosphorIcons.Regular.Check,
              contentDescription = null,
              tint = palette.settingsTextPrimary,
              modifier = Modifier.size(18.dp),
            )
          }
        }

        val deleteFontDesc = stringResource(R.string.settings_appearance_cd_delete_font)
        fontState.importedFonts.forEach { option ->
          HorizontalDivider(color = palette.settingsDivider, thickness = 0.8.dp)
          val isSelected = fontState.activeFontFileName == option.storedFileName
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clickable(role = Role.RadioButton) {
                  AppFontManager.selectCustomFont(context, option.storedFileName)
                }
                .padding(start = 18.dp, end = 8.dp, top = 10.dp, bottom = 10.dp)
                .testTag("appearance_font_item_${option.storedFileName}"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = option.displayName,
                style = MaterialTheme.typography.bodyLarge.copy(
                  fontFamily = option.fontFamily,
                  fontSize = 15.sp,
                  fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                ),
                color = palette.settingsTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Spacer(modifier = Modifier.height(1.dp))
              Text(
                text = option.originalFileName,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                color = palette.settingsTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            if (isSelected) {
              Icon(
                imageVector = PhosphorIcons.Regular.Check,
                contentDescription = null,
                tint = palette.settingsTextPrimary,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
            }
            Box(
              contentAlignment = Alignment.Center,
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .size(36.dp)
                  .clip(CircleShape)
                  .clickable(role = Role.Button) {
                    AppFontManager.deleteCustomFont(context, option.storedFileName)
                  }
                  .semantics { contentDescription = deleteFontDesc }
                  .testTag("appearance_delete_font_${option.storedFileName}"),
            ) {
              Icon(
                imageVector = PhosphorIcons.Regular.Trash,
                contentDescription = null,
                tint = palette.settingsTextSecondary,
                modifier = Modifier.size(16.dp),
              )
            }
          }
        }
      }
    }

    fontState.errorMessage?.let { errorMsg ->
      Text(
        text = errorMsg,
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
        color = AppearanceErrorText,
        modifier = Modifier.padding(horizontal = 6.dp).testTag("appearance_font_error"),
      )
    }
  }
}

@Composable
private fun ThemeFloatingModal(
  selectedMode: AppThemeMode,
  onSelectMode: (AppThemeMode) -> Unit,
  onDismiss: () -> Unit,
) {
  val palette = ReversXThemeTokens.colors

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = palette.background,
      border = BorderStroke(0.8.dp, palette.settingsDropdownBorder),
      shadowElevation = 24.dp,
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 28.dp)
          .widthIn(max = 340.dp)
          .testTag("appearance_theme_floating_modal"),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .padding(start = 24.dp, end = 24.dp, top = 22.dp, bottom = 14.dp),
      ) {
        Text(
          text = stringResource(R.string.settings_appearance_theme),
          style = MaterialTheme.typography.titleMedium.copy(
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
          ),
          color = palette.settingsTextPrimary,
        )

        Spacer(modifier = Modifier.height(14.dp))

        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          AppThemeMode.entries.forEach { mode ->
            val selected = mode == selectedMode
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(12.dp))
                  .clickable(role = Role.RadioButton) { onSelectMode(mode) }
                  .padding(horizontal = 4.dp, vertical = 12.dp)
                  .testTag("appearance_theme_${mode.storageValue}"),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              RadioButton(
                selected = selected,
                onClick = null,
                colors =
                  RadioButtonDefaults.colors(
                    selectedColor = palette.modalAccent,
                    unselectedColor = palette.settingsTextSecondary,
                  ),
              )
              Spacer(modifier = Modifier.width(20.dp))
              Text(
                text = themeModeLabel(mode),
                style = MaterialTheme.typography.bodyLarge.copy(
                  fontSize = 17.sp,
                  fontWeight = FontWeight.Normal,
                ),
                color = palette.settingsTextPrimary,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
        ) {
          TextButton(
            onClick = onDismiss,
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .testTag("appearance_theme_modal_cancel"),
          ) {
            Text(
              text = stringResource(R.string.dialog_cancel),
              style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
              ),
              color = palette.modalAccent,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun themeModeLabel(mode: AppThemeMode): String =
  when (mode) {
    AppThemeMode.DARK -> stringResource(R.string.settings_theme_dark)
    AppThemeMode.LIGHT -> stringResource(R.string.settings_theme_light)
    AppThemeMode.SYSTEM -> stringResource(R.string.settings_theme_system)
  }

