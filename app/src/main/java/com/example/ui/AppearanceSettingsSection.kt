package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Regular
import com.adamglin.phosphoricons.regular.Check
import com.adamglin.phosphoricons.regular.Plus
import com.adamglin.phosphoricons.regular.TextAa
import com.adamglin.phosphoricons.regular.Trash
import com.example.R
import com.example.ui.theme.AppFontManager

private val AppearanceCardSurface = Color(0xFF121316)
private val AppearanceBadgeSurface = Color(0xFF28292E)
private val AppearanceDivider = Color(0xFF26272C)
private val AppearanceTextPrimary = Color(0xFFECECEE)
private val AppearanceTextSecondary = Color(0xFFC2C3C8)
private val AppearanceIconTint = Color(0xFFE3E4E8)
private val AppearanceErrorText = Color(0xFFFF6B6B)

@Composable
internal fun AppearanceSettingsContent(
  amoledBlack: Boolean,
  onAmoledBlackChange: (Boolean) -> Unit,
) {
  val context = LocalContext.current
  LaunchedEffect(context) {
    AppFontManager.ensureInitialized(context)
  }

  val fontState by AppFontManager.state.collectAsStateWithLifecycle()
  val invalidFontMessage = stringResource(R.string.settings_appearance_font_invalid)
  val failedFontMessage = stringResource(R.string.settings_appearance_font_failed)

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
    // AMOLED Toggle Card
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = AppearanceCardSurface,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clickable { onAmoledBlackChange(!amoledBlack) }
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = stringResource(R.string.settings_appearance_amoled),
          style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
          color = AppearanceTextPrimary,
          modifier = Modifier.weight(1f),
        )
        Switch(checked = amoledBlack, onCheckedChange = onAmoledBlackChange)
      }
    }

    // Font Option Card
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = AppearanceCardSurface,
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
            tint = AppearanceIconTint,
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
              color = AppearanceTextPrimary,
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
              text =
                fontState.activeFontDisplayName
                  ?: stringResource(R.string.settings_appearance_system_font),
              style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
              color = AppearanceTextSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Surface(
            shape = RoundedCornerShape(50),
            color = AppearanceBadgeSurface,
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
                tint = AppearanceTextPrimary,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = stringResource(R.string.settings_appearance_add_font),
                style = MaterialTheme.typography.labelLarge.copy(
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Medium,
                ),
                color = AppearanceTextPrimary,
              )
            }
          }
        }

        HorizontalDivider(color = AppearanceDivider, thickness = 0.8.dp)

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
            color = AppearanceTextPrimary,
            modifier = Modifier.weight(1f),
          )
          if (isSystemSelected) {
            Icon(
              imageVector = PhosphorIcons.Regular.Check,
              contentDescription = null,
              tint = AppearanceTextPrimary,
              modifier = Modifier.size(18.dp),
            )
          }
        }

        val deleteFontDesc = stringResource(R.string.settings_appearance_cd_delete_font)
        fontState.importedFonts.forEach { option ->
          HorizontalDivider(color = AppearanceDivider, thickness = 0.8.dp)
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
                color = AppearanceTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Spacer(modifier = Modifier.height(1.dp))
              Text(
                text = option.originalFileName,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                color = AppearanceTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            if (isSelected) {
              Icon(
                imageVector = PhosphorIcons.Regular.Check,
                contentDescription = null,
                tint = AppearanceTextPrimary,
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
                tint = AppearanceTextSecondary,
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
