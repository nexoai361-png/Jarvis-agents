package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Regular
import com.adamglin.phosphoricons.regular.ArrowLeft
import com.adamglin.phosphoricons.regular.Brain
import com.adamglin.phosphoricons.regular.CaretDown
import com.adamglin.phosphoricons.regular.Key
import com.adamglin.phosphoricons.regular.Palette
import com.adamglin.phosphoricons.regular.Pencil
import com.adamglin.phosphoricons.regular.SlidersHorizontal
import com.adamglin.phosphoricons.regular.X
import com.example.R
import com.example.ui.theme.ReversXThemeTokens

private enum class SettingsSubPage {
  MAIN,
  GENERAL,
  BYOK,
  APPEARANCE,
}

private val AvatarGreenColor = Color(0xFF3E7B27)

@Composable
internal fun SettingsScreen(
  onDismiss: () -> Unit,
  onUpgradePlusClick: () -> Unit,
) {
  val palette = ReversXThemeTokens.colors
  var currentPage by remember { mutableStateOf(SettingsSubPage.MAIN) }
  var hapticsEnabled by remember { mutableStateOf(true) }
  var startTempChat by remember { mutableStateOf(false) }
  var byokProviderStates by remember {
    mutableStateOf<Map<ByokProvider, ByokProviderState>>(
      ByokProvider.entries.associateWith { ByokProviderState(baseUrl = it.defaultBaseUrl) },
    )
  }
  var selectedByokProvider by remember { mutableStateOf<ByokProvider?>(null) }
  var nextByokKeyId by remember { mutableStateOf(1L) }

  val handleBack: () -> Unit = {
    if (currentPage == SettingsSubPage.BYOK && selectedByokProvider != null) {
      selectedByokProvider = null
    } else if (currentPage != SettingsSubPage.MAIN) {
      currentPage = SettingsSubPage.MAIN
    } else {
      onDismiss()
    }
  }

  BackHandler(onBack = handleBack)

  val closeDesc =
    stringResource(
      if (currentPage == SettingsSubPage.MAIN) R.string.cd_settings else R.string.settings_back,
    )

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(palette.settingsContainer)
        .statusBarsPadding()
        .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
        .testTag("settings_full_screen"),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 600.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        val isByokPage = currentPage == SettingsSubPage.BYOK
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .size(44.dp)
              .clip(CircleShape)
              .then(if (isByokPage) Modifier.background(palette.byokBackCircle) else Modifier)
              .clickable(role = Role.Button, onClick = handleBack)
              .semantics { contentDescription = closeDesc }
              .testTag("settings_top_back_or_close_button"),
        ) {
          Icon(
            imageVector =
              if (currentPage == SettingsSubPage.MAIN) PhosphorIcons.Regular.X
              else PhosphorIcons.Regular.ArrowLeft,
            contentDescription = null,
            tint = palette.settingsTextPrimary,
            modifier = Modifier.size(20.dp),
          )
        }
        if (!isByokPage) {
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text =
              when (currentPage) {
                SettingsSubPage.MAIN -> stringResource(R.string.cd_settings)
                SettingsSubPage.GENERAL -> stringResource(R.string.settings_general)
                else -> stringResource(R.string.settings_appearance)
              },
            style = MaterialTheme.typography.titleLarge.copy(
              fontSize = 19.sp,
              fontWeight = FontWeight.SemiBold,
            ),
            color = palette.settingsTextPrimary,
          )
        }
      }

      val settingsScrollState = rememberScrollState()
      val containerBg = palette.settingsContainer
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .weight(1f)
            .drawWithContent {
              drawContent()
              val fadeThresholdPx = 18.dp.toPx()
              val fogHeightPx = 22.dp.toPx()
              val scrollY = settingsScrollState.value.toFloat()
              val maxScroll = settingsScrollState.maxValue.toFloat()

              val topAlpha = (scrollY / fadeThresholdPx).coerceIn(0f, 1f)
              if (topAlpha > 0f) {
                drawRect(
                  brush =
                    Brush.verticalGradient(
                      0.0f to containerBg.copy(alpha = topAlpha),
                      0.55f to containerBg.copy(alpha = 0.70f * topAlpha),
                      1.0f to Color.Transparent,
                      startY = 0f,
                      endY = fogHeightPx,
                    ),
                  size = Size(size.width, fogHeightPx),
                )
              }

              val bottomAlpha = ((maxScroll - scrollY) / fadeThresholdPx).coerceIn(0f, 1f)
              if (bottomAlpha > 0f) {
                val startY = size.height - fogHeightPx
                drawRect(
                  brush =
                    Brush.verticalGradient(
                      0.0f to Color.Transparent,
                      0.45f to containerBg.copy(alpha = 0.70f * bottomAlpha),
                      1.0f to containerBg.copy(alpha = bottomAlpha),
                      startY = startY,
                      endY = size.height,
                    ),
                  topLeft = Offset(0f, startY),
                  size = Size(size.width, fogHeightPx),
                )
              }
            }
            .verticalScroll(settingsScrollState)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        when (currentPage) {
          SettingsSubPage.MAIN -> {
            SettingsProfileHeaderCard()

            SettingsSectionHeadline(
              title = stringResource(R.string.settings_section_account),
            )
            SettingsSinglePillButton(
              onClick = onUpgradePlusClick,
              testTag = "settings_upgrade_plus_button",
            )

            SettingsSectionHeadline(
              title = stringResource(R.string.settings_section_ai_memory),
            )
            Surface(
              shape = RoundedCornerShape(24.dp),
              color = palette.settingsCard,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.fillMaxWidth()) {
                SettingsGroupRow(
                  icon = PhosphorIcons.Regular.Brain,
                  label = stringResource(R.string.settings_memory),
                  testTag = "settings_memory_button",
                  onClick = {},
                )
                HorizontalDivider(
                  color = palette.settingsDivider,
                  thickness = 0.8.dp,
                )
                SettingsGroupRow(
                  icon = PhosphorIcons.Regular.Key,
                  label = stringResource(R.string.settings_byok),
                  testTag = "settings_byok_button",
                  onClick = {
                    selectedByokProvider = null
                    currentPage = SettingsSubPage.BYOK
                  },
                )
              }
            }

            SettingsSectionHeadline(
              title = stringResource(R.string.settings_section_preferences),
            )
            Surface(
              shape = RoundedCornerShape(24.dp),
              color = palette.settingsCard,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.fillMaxWidth()) {
                SettingsGroupRow(
                  icon = PhosphorIcons.Regular.SlidersHorizontal,
                  label = stringResource(R.string.settings_general),
                  testTag = "settings_general_button",
                  onClick = { currentPage = SettingsSubPage.GENERAL },
                )
                HorizontalDivider(
                  color = palette.settingsDivider,
                  thickness = 0.8.dp,
                )
                SettingsGroupRow(
                  icon = PhosphorIcons.Regular.Palette,
                  label = stringResource(R.string.settings_appearance),
                  testTag = "settings_appearance_button",
                  onClick = { currentPage = SettingsSubPage.APPEARANCE },
                )
              }
            }
          }

          SettingsSubPage.GENERAL -> {
            Surface(
              shape = RoundedCornerShape(24.dp),
              color = palette.settingsCard,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.fillMaxWidth()) {
                SettingsToggleRow(
                  label = stringResource(R.string.settings_general_haptics),
                  checked = hapticsEnabled,
                  onCheckedChange = { hapticsEnabled = it },
                )
                HorizontalDivider(color = palette.settingsDivider, thickness = 0.8.dp)
                SettingsToggleRow(
                  label = stringResource(R.string.settings_general_temp_default),
                  checked = startTempChat,
                  onCheckedChange = { startTempChat = it },
                )
              }
            }
          }

          SettingsSubPage.BYOK -> {
            ByokSettingsContent(
              providerStates = byokProviderStates,
              selectedProvider = selectedByokProvider,
              onSelectProvider = { provider ->
                selectedByokProvider = provider
              },
              onBaseUrlChange = { provider, newUrl ->
                val current = byokProviderStates[provider] ?: ByokProviderState(provider.defaultBaseUrl)
                byokProviderStates = byokProviderStates + (provider to current.copy(baseUrl = newUrl))
              },
              onAddKey = { provider, keyName, keyValue ->
                val current = byokProviderStates[provider] ?: ByokProviderState(provider.defaultBaseUrl)
                val entry = ByokApiKeyEntry(id = nextByokKeyId, name = keyName, value = keyValue)
                nextByokKeyId += 1L
                byokProviderStates =
                  byokProviderStates + (provider to current.copy(keys = current.keys + entry))
              },
              onRemoveKey = { provider, keyId ->
                val current = byokProviderStates[provider] ?: return@ByokSettingsContent
                byokProviderStates =
                  byokProviderStates +
                    (provider to current.copy(keys = current.keys.filterNot { it.id == keyId }))
              },
            )
          }

          SettingsSubPage.APPEARANCE -> {
            AppearanceSettingsContent()
          }
        }
      }
    }
  }
}

@Composable
private fun SettingsProfileHeaderCard() {
  val palette = ReversXThemeTokens.colors
  Surface(
    shape = RoundedCornerShape(28.dp),
    color = palette.settingsCard,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(modifier = Modifier.size(50.dp)) {
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier.size(46.dp)
              .align(Alignment.Center)
              .clip(CircleShape)
              .background(AvatarGreenColor),
        ) {
          Text(
            text = stringResource(R.string.settings_profile_initial),
            style = MaterialTheme.typography.titleLarge.copy(
              fontSize = 22.sp,
              fontWeight = FontWeight.Normal,
            ),
            color = Color.White,
          )
        }
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier.size(20.dp)
              .align(Alignment.BottomEnd)
              .clip(CircleShape)
              .background(palette.settingsBadge)
              .border(BorderStroke(1.5.dp, palette.settingsCard), CircleShape),
        ) {
          Icon(
            imageVector = PhosphorIcons.Regular.Pencil,
            contentDescription = null,
            tint = palette.settingsTextPrimary,
            modifier = Modifier.size(10.dp),
          )
        }
      }

      Spacer(modifier = Modifier.width(14.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(R.string.settings_profile_name),
          style = MaterialTheme.typography.titleMedium.copy(
            fontSize = 17.sp,
            fontWeight = FontWeight.Medium,
          ),
          color = palette.settingsTextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(1.dp))
        Text(
          text = stringResource(R.string.settings_profile_email),
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
          color = palette.settingsTextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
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
}

@Composable
private fun SettingsSinglePillButton(
  onClick: () -> Unit,
  testTag: String,
) {
  val palette = ReversXThemeTokens.colors
  Surface(
    shape = RoundedCornerShape(28.dp),
    color = palette.settingsCard,
    modifier =
      Modifier.fillMaxWidth()
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(28.dp))
        .clickable(role = Role.Button, onClick = onClick)
        .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      SparkleIcon(
        color = palette.settingsIconTint,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(14.dp))
      Text(
        text = stringResource(R.string.settings_upgrade_plus),
        style = MaterialTheme.typography.bodyLarge.copy(
          fontSize = 15.5.sp,
          fontWeight = FontWeight.Medium,
        ),
        color = palette.settingsTextPrimary,
      )
    }
  }
}

@Composable
private fun SettingsGroupRow(
  icon: ImageVector,
  label: String,
  testTag: String,
  onClick: () -> Unit,
) {
  val palette = ReversXThemeTokens.colors
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .minimumInteractiveComponentSize()
        .clickable(role = Role.Button, onClick = onClick)
        .padding(horizontal = 18.dp, vertical = 15.dp)
        .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = palette.settingsIconTint,
      modifier = Modifier.size(20.dp),
    )
    Spacer(modifier = Modifier.width(14.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.bodyLarge.copy(
        fontSize = 15.5.sp,
        fontWeight = FontWeight.Medium,
      ),
      color = palette.settingsTextPrimary,
    )
  }
}

@Composable
private fun SettingsToggleRow(
  label: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  val palette = ReversXThemeTokens.colors
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clickable { onCheckedChange(!checked) }
        .padding(horizontal = 18.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
      color = palette.settingsTextPrimary,
      modifier = Modifier.weight(1f),
    )
    Switch(checked = checked, onCheckedChange = onCheckedChange)
  }
}

@Composable
private fun SettingsSectionHeadline(title: String) {
  val palette = ReversXThemeTokens.colors
  Text(
    text = title,
    style = MaterialTheme.typography.labelLarge.copy(
      fontSize = 13.5.sp,
      fontWeight = FontWeight.Medium,
    ),
    color = palette.settingsTextSecondary,
    modifier = Modifier.padding(start = 12.dp, top = 4.dp),
  )
}
