package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Regular
import com.adamglin.phosphoricons.regular.Eye
import com.adamglin.phosphoricons.regular.EyeSlash
import com.adamglin.phosphoricons.regular.Key
import com.adamglin.phosphoricons.regular.Plus
import com.adamglin.phosphoricons.regular.Trash
import com.example.R
import com.example.ui.theme.ReversXThemeTokens

internal enum class ByokProvider(
  val displayName: String,
  val defaultBaseUrl: String,
) {
  GOOGLE("Google", "https://generativelanguage.googleapis.com/v1beta"),
  OPENAI("OpenAI", "https://api.openai.com/v1"),
  ANTHROPIC("Anthropic", "https://api.anthropic.com/v1"),
  DEEPSEEK("DeepSeek", "https://api.deepseek.com/v1"),
  QWEN("Qwen", "https://dashscope.aliyuncs.com/compatible-mode/v1"),
  GROQ("Groq", "https://api.groq.com/openai/v1"),
  OLLAMA("Ollama", "http://localhost:11434/v1"),
  OPEN_ROUTER("Open Router", "https://openrouter.ai/api/v1"),
  OPENCODE_GO("OpenCode Go", "https://opencode.ai/zen/v1"),
}

internal data class ByokApiKeyEntry(
  val id: Long,
  val name: String,
  val value: String,
)

internal data class ByokProviderState(
  val baseUrl: String,
  val keys: List<ByokApiKeyEntry> = emptyList(),
)

@Composable
internal fun ByokSettingsContent(
  providerStates: Map<ByokProvider, ByokProviderState>,
  selectedProvider: ByokProvider?,
  onSelectProvider: (ByokProvider) -> Unit,
  onBaseUrlChange: (ByokProvider, String) -> Unit,
  onAddKey: (ByokProvider, String, String) -> Unit,
  onRemoveKey: (ByokProvider, Long) -> Unit,
) {
  if (selectedProvider == null) {
    ByokProvidersListView(
      providerStates = providerStates,
      onProviderClick = onSelectProvider,
    )
  } else {
    val state = providerStates[selectedProvider] ?: ByokProviderState(selectedProvider.defaultBaseUrl)
    ByokProviderDetailView(
      provider = selectedProvider,
      providerState = state,
      onBaseUrlChange = { url -> onBaseUrlChange(selectedProvider, url) },
      onAddKey = { name, key -> onAddKey(selectedProvider, name, key) },
      onRemoveKey = { keyId -> onRemoveKey(selectedProvider, keyId) },
    )
  }
}

@Composable
private fun ByokProvidersListView(
  providerStates: Map<ByokProvider, ByokProviderState>,
  onProviderClick: (ByokProvider) -> Unit,
) {
  val palette = ReversXThemeTokens.colors
  val providers = ByokProvider.entries

  Column(
    modifier = Modifier.fillMaxWidth().testTag("byok_settings_content"),
  ) {
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = stringResource(R.string.byok_providers_title),
      style = MaterialTheme.typography.headlineLarge.copy(
        fontSize = 31.sp,
        fontWeight = FontWeight.Normal,
      ),
      color = palette.settingsTextPrimary,
      modifier = Modifier.padding(horizontal = 4.dp),
    )

    Spacer(modifier = Modifier.height(26.dp))

    Text(
      text = stringResource(R.string.byok_builtin_providers_label),
      style = MaterialTheme.typography.labelLarge.copy(
        fontSize = 13.5.sp,
        fontWeight = FontWeight.Medium,
      ),
      color = palette.byokPeachAccent,
      modifier = Modifier.padding(start = 14.dp, bottom = 10.dp),
    )

    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      providers.forEachIndexed { index, provider ->
        val keysCount = providerStates[provider]?.keys?.size ?: 0
        val isConfigured = keysCount > 0
        val shape =
          when (index) {
            0 -> RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
            providers.lastIndex -> RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 24.dp, bottomEnd = 24.dp)
            else -> RoundedCornerShape(6.dp)
          }

        Surface(
          shape = shape,
          color = palette.byokCard,
          modifier =
            Modifier.fillMaxWidth()
              .minimumInteractiveComponentSize()
              .clip(shape)
              .clickable(role = Role.Button) { onProviderClick(provider) }
              .testTag("byok_provider_row_${provider.name.lowercase()}"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier.size(28.dp),
            ) {
              ByokProviderBrandIcon(
                provider = provider,
                tint = if (isConfigured) palette.byokPeachAccent else palette.byokMutedIcon,
                modifier = Modifier.size(24.dp),
              )
            }
            Spacer(modifier = Modifier.width(18.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = provider.displayName,
                style = MaterialTheme.typography.bodyLarge.copy(
                  fontSize = 16.5.sp,
                  fontWeight = FontWeight.Normal,
                ),
                color = palette.settingsTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text =
                  if (isConfigured) {
                    stringResource(R.string.byok_api_keys_count, keysCount)
                  } else {
                    stringResource(R.string.byok_not_configured)
                  },
                style = MaterialTheme.typography.bodyMedium.copy(
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Normal,
                ),
                color = palette.settingsTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(18.dp))
  }
}

@Composable
private fun ByokProviderDetailView(
  provider: ByokProvider,
  providerState: ByokProviderState,
  onBaseUrlChange: (String) -> Unit,
  onAddKey: (String, String) -> Unit,
  onRemoveKey: (Long) -> Unit,
) {
  val palette = ReversXThemeTokens.colors
  var isAddKeyModalVisible by remember(provider) { mutableStateOf(false) }

  Column(
    modifier = Modifier.fillMaxWidth().testTag("byok_provider_detail_${provider.name.lowercase()}"),
  ) {
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = provider.displayName,
      style = MaterialTheme.typography.headlineLarge.copy(
        fontSize = 31.sp,
        fontWeight = FontWeight.Normal,
      ),
      color = palette.settingsTextPrimary,
      modifier = Modifier.padding(horizontal = 4.dp),
    )

    Spacer(modifier = Modifier.height(26.dp))

    Text(
      text = stringResource(R.string.byok_base_url_section),
      style = MaterialTheme.typography.labelLarge.copy(
        fontSize = 13.5.sp,
        fontWeight = FontWeight.Medium,
      ),
      color = palette.byokPeachAccent,
      modifier = Modifier.padding(start = 14.dp, bottom = 10.dp),
    )

    Surface(
      shape = RoundedCornerShape(24.dp),
      color = palette.byokCard,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 18.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          ByokLinkIcon(
            tint = palette.byokPeachAccent,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(16.dp))
          Text(
            text = stringResource(R.string.byok_base_url_section),
            style = MaterialTheme.typography.bodyLarge.copy(
              fontSize = 16.5.sp,
              fontWeight = FontWeight.Normal,
            ),
            color = palette.settingsTextPrimary,
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Box(
          contentAlignment = Alignment.CenterStart,
          modifier =
            Modifier.fillMaxWidth()
              .padding(start = 36.dp)
              .border(BorderStroke(1.dp, palette.byokFieldBorder), RoundedCornerShape(16.dp))
              .padding(horizontal = 16.dp, vertical = 16.dp),
        ) {
          if (providerState.baseUrl.isEmpty()) {
            Text(
              text = provider.defaultBaseUrl,
              style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.5.sp),
              color = palette.settingsTextSecondary.copy(alpha = 0.65f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          BasicTextField(
            value = providerState.baseUrl,
            onValueChange = onBaseUrlChange,
            singleLine = true,
            textStyle =
              MaterialTheme.typography.bodyLarge.copy(
                fontSize = 14.5.sp,
                color = palette.settingsTextPrimary,
              ),
            cursorBrush = SolidColor(palette.byokPeachAccent),
            modifier = Modifier.fillMaxWidth().testTag("byok_detail_baseurl_input"),
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(24.dp))

    Text(
      text = stringResource(R.string.byok_api_keys_section),
      style = MaterialTheme.typography.labelLarge.copy(
        fontSize = 13.5.sp,
        fontWeight = FontWeight.Medium,
      ),
      color = palette.byokPeachAccent,
      modifier = Modifier.padding(start = 14.dp, bottom = 10.dp),
    )

    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      if (providerState.keys.isEmpty()) {
        Surface(
          shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 6.dp, bottomEnd = 6.dp),
          color = palette.byokCard,
          modifier = Modifier.fillMaxWidth().testTag("byok_empty_keys_row"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = PhosphorIcons.Regular.Key,
              contentDescription = null,
              tint = palette.byokMutedIcon,
              modifier = Modifier.size(21.dp),
            )
            Spacer(modifier = Modifier.width(14.dp))
            Text(
              text = stringResource(R.string.byok_no_keys_for_provider, provider.displayName),
              style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Normal,
              ),
              color = palette.settingsTextSecondary,
            )
          }
        }
      } else {
        val deleteDesc = stringResource(R.string.byok_cd_delete_key)
        providerState.keys.forEachIndexed { index, keyEntry ->
          val itemShape =
            if (index == 0) {
              RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
            } else {
              RoundedCornerShape(6.dp)
            }
          Surface(
            shape = itemShape,
            color = palette.byokCard,
            modifier = Modifier.fillMaxWidth().testTag("byok_key_item_${keyEntry.id}"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = PhosphorIcons.Regular.Key,
                contentDescription = null,
                tint = palette.byokPeachAccent,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(14.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = keyEntry.name,
                  style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Medium,
                  ),
                  color = palette.settingsTextPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = stringResource(R.string.byok_masked_key_value),
                  style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 13.5.sp,
                    letterSpacing = 1.5.sp,
                  ),
                  color = palette.settingsTextSecondary,
                  maxLines = 1,
                )
              }
              Box(
                contentAlignment = Alignment.Center,
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button) { onRemoveKey(keyEntry.id) }
                    .semantics { contentDescription = deleteDesc }
                    .testTag("byok_delete_key_${keyEntry.id}"),
              ) {
                Icon(
                  imageVector = PhosphorIcons.Regular.Trash,
                  contentDescription = null,
                  tint = palette.settingsTextSecondary,
                  modifier = Modifier.size(17.dp),
                )
              }
            }
          }
        }
      }

      Surface(
        shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 24.dp, bottomEnd = 24.dp),
        color = palette.byokCard,
        modifier =
          Modifier.fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 24.dp, bottomEnd = 24.dp))
            .clickable(role = Role.Button) { isAddKeyModalVisible = true }
            .testTag("byok_add_new_key_button"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 20.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
        ) {
          Icon(
            imageVector = PhosphorIcons.Regular.Plus,
            contentDescription = null,
            tint = palette.byokPeachAccent,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = stringResource(R.string.byok_add_new_key),
            style = MaterialTheme.typography.bodyLarge.copy(
              fontSize = 15.5.sp,
              fontWeight = FontWeight.Medium,
            ),
            color = palette.byokPeachAccent,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(18.dp))
  }

  if (isAddKeyModalVisible) {
    val defaultKeyName = stringResource(R.string.byok_default_key_name, providerState.keys.size + 1)
    AddApiKeyModal(
      provider = provider,
      onCancel = { isAddKeyModalVisible = false },
      onAdd = { name, key ->
        val finalName = name.trim().ifEmpty { defaultKeyName }
        onAddKey(finalName, key.trim())
        isAddKeyModalVisible = false
      },
    )
  }
}

@Composable
private fun AddApiKeyModal(
  provider: ByokProvider,
  onCancel: () -> Unit,
  onAdd: (String, String) -> Unit,
) {
  val palette = ReversXThemeTokens.colors
  var keyName by remember { mutableStateOf("") }
  var apiKey by remember { mutableStateOf("") }
  var isKeyVisible by remember { mutableStateOf(false) }
  val canAdd = apiKey.isNotBlank()
  val toggleDesc = stringResource(R.string.byok_cd_toggle_key)

  Dialog(
    onDismissRequest = onCancel,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(28.dp),
      color = palette.byokModalSurface,
      border = if (palette.isDark) BorderStroke(0.5.dp, Color(0xFF2B2F2C)) else BorderStroke(0.8.dp, palette.settingsDropdownBorder),
      shadowElevation = 24.dp,
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 24.dp)
          .widthIn(max = 360.dp)
          .testTag("byok_add_key_modal"),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 16.dp),
      ) {
        Text(
          text = stringResource(R.string.byok_add_api_key_title),
          style = MaterialTheme.typography.headlineSmall.copy(
            fontSize = 23.sp,
            fontWeight = FontWeight.Normal,
          ),
          color = palette.settingsTextPrimary,
        )

        Spacer(modifier = Modifier.height(22.dp))

        Box(
          contentAlignment = Alignment.CenterStart,
          modifier =
            Modifier.fillMaxWidth()
              .border(BorderStroke(1.dp, palette.byokFieldBorder), RoundedCornerShape(16.dp))
              .padding(horizontal = 16.dp, vertical = 17.dp),
        ) {
          if (keyName.isEmpty()) {
            Text(
              text = stringResource(R.string.byok_key_name_placeholder),
              style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp),
              color = palette.settingsTextSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          BasicTextField(
            value = keyName,
            onValueChange = { keyName = it },
            singleLine = true,
            textStyle =
              MaterialTheme.typography.bodyLarge.copy(
                fontSize = 15.5.sp,
                color = palette.settingsTextPrimary,
              ),
            cursorBrush = SolidColor(palette.byokPeachAccent),
            modifier = Modifier.fillMaxWidth().testTag("byok_modal_key_name_input"),
          )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier =
            Modifier.fillMaxWidth()
              .border(BorderStroke(1.dp, palette.byokFieldBorder), RoundedCornerShape(16.dp))
              .padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        ) {
          Box(
            contentAlignment = Alignment.CenterStart,
            modifier = Modifier.weight(1f).padding(vertical = 13.dp),
          ) {
            if (apiKey.isEmpty()) {
              Text(
                text = stringResource(R.string.byok_provider_key_placeholder, provider.displayName),
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp),
                color = palette.settingsTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            BasicTextField(
              value = apiKey,
              onValueChange = { apiKey = it },
              singleLine = true,
              visualTransformation =
                if (isKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
              textStyle =
                MaterialTheme.typography.bodyLarge.copy(
                  fontSize = 15.5.sp,
                  color = palette.settingsTextPrimary,
                ),
              cursorBrush = SolidColor(palette.byokPeachAccent),
              modifier = Modifier.fillMaxWidth().testTag("byok_modal_api_key_input"),
            )
          }
          Box(
            contentAlignment = Alignment.Center,
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .size(44.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button) { isKeyVisible = !isKeyVisible }
                .semantics { contentDescription = toggleDesc }
                .testTag("byok_modal_toggle_visibility"),
          ) {
            Icon(
              imageVector =
                if (isKeyVisible) PhosphorIcons.Regular.EyeSlash else PhosphorIcons.Regular.Eye,
              contentDescription = null,
              tint = palette.settingsTextPrimary,
              modifier = Modifier.size(20.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          TextButton(
            onClick = onCancel,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("byok_modal_cancel_button"),
          ) {
            Text(
              text = stringResource(R.string.dialog_cancel),
              style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
              ),
              color = palette.byokPeachAccent,
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          TextButton(
            onClick = { if (canAdd) onAdd(keyName, apiKey) },
            enabled = canAdd,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("byok_modal_add_button"),
          ) {
            Text(
              text = stringResource(R.string.byok_action_add),
              style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
              ),
              color = if (canAdd) palette.byokPeachAccent else palette.byokPeachAccent.copy(alpha = 0.4f),
            )
          }
        }
      }
    }
  }
}
