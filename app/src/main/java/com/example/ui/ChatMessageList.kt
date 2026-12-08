package com.example.ui

import android.content.Intent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Regular
import com.adamglin.phosphoricons.regular.Check
import com.adamglin.phosphoricons.regular.Copy
import com.adamglin.phosphoricons.regular.DotsThreeVertical
import com.adamglin.phosphoricons.regular.ShareNetwork
import com.adamglin.phosphoricons.regular.SpeakerHigh
import com.adamglin.phosphoricons.regular.ThumbsDown
import com.adamglin.phosphoricons.regular.ThumbsUp
import com.example.R
import com.example.ui.theme.ReversXThemeTokens
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
internal fun ChatMessageList(
  messages: List<ChatMessage>,
  heldMessageId: String?,
  onHoldUserMessage: (ChatMessage, LayoutCoordinates) -> Unit,
  onSetFeedback: (messageId: String, feedback: ChatFeedback) -> Unit,
  modifier: Modifier = Modifier,
) {
  val listState = rememberLazyListState()
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  var speakingMessageId by remember { mutableStateOf<String?>(null) }
  var ttsReady by remember { mutableStateOf(false) }

  val mainHandler = remember { android.os.Handler(android.os.Looper.getMainLooper()) }
  val textToSpeech =
    remember(context) {
      TextToSpeech(context) { status ->
        if (status == TextToSpeech.SUCCESS) {
          mainHandler.post { ttsReady = true }
        }
      }.apply {
        setOnUtteranceProgressListener(
          object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = Unit
            override fun onDone(utteranceId: String?) {
              mainHandler.post {
                if (speakingMessageId == utteranceId) {
                  speakingMessageId = null
                }
              }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
              mainHandler.post {
                if (speakingMessageId == utteranceId) {
                  speakingMessageId = null
                }
              }
            }
          },
        )
      }
    }

  LaunchedEffect(ttsReady) {
    if (ttsReady) {
      runCatching { textToSpeech.language = Locale.getDefault() }
    }
  }

  DisposableEffect(textToSpeech) {
    onDispose {
      runCatching {
        textToSpeech.stop()
        textToSpeech.shutdown()
      }
    }
  }

  LaunchedEffect(messages.size) {
    if (messages.isNotEmpty()) {
      listState.animateScrollToItem(messages.lastIndex)
    }
  }

  val palette = ReversXThemeTokens.colors
  val fogColor = palette.background
  LazyColumn(
    state = listState,
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 74.dp, bottom = 18.dp),
    modifier =
      modifier
        .fillMaxSize()
        .drawWithContent {
          drawContent()
          val fadeThresholdPx = 28.dp.toPx()
          val topFogHeightPx = 88.dp.toPx()
          val bottomFogHeightPx = 28.dp.toPx()

          val firstIndex = listState.firstVisibleItemIndex
          val firstOffset = listState.firstVisibleItemScrollOffset.toFloat()
          val topAlpha =
            if (firstIndex > 0) {
              1f
            } else {
              (firstOffset / fadeThresholdPx).coerceIn(0f, 1f)
            }
          if (topAlpha > 0f) {
            drawRect(
              brush =
                Brush.verticalGradient(
                  0.0f to fogColor.copy(alpha = topAlpha),
                  0.52f to fogColor.copy(alpha = 0.88f * topAlpha),
                  0.80f to fogColor.copy(alpha = 0.36f * topAlpha),
                  1.0f to Color.Transparent,
                  startY = 0f,
                  endY = topFogHeightPx,
                ),
              size = Size(size.width, topFogHeightPx),
            )
          }

          val layoutInfo = listState.layoutInfo
          val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()
          val hiddenBottomPx =
            when {
              lastVisible == null -> 0f
              lastVisible.index < layoutInfo.totalItemsCount - 1 -> fadeThresholdPx
              else ->
                ((lastVisible.offset + lastVisible.size) - layoutInfo.viewportEndOffset)
                  .toFloat()
                  .coerceAtLeast(0f)
            }
          val bottomAlpha = (hiddenBottomPx / fadeThresholdPx).coerceIn(0f, 1f)
          if (bottomAlpha > 0f) {
            val startY = size.height - bottomFogHeightPx
            drawRect(
              brush =
                Brush.verticalGradient(
                  0.0f to Color.Transparent,
                  0.35f to fogColor.copy(alpha = 0.36f * bottomAlpha),
                  0.75f to fogColor.copy(alpha = 0.85f * bottomAlpha),
                  1.0f to fogColor.copy(alpha = bottomAlpha),
                  startY = startY,
                  endY = size.height,
                ),
              topLeft = Offset(0f, startY),
              size = Size(size.width, bottomFogHeightPx),
            )
          }
        }
        .testTag("chat_message_list"),
  ) {
    items(
      items = messages,
      key = { it.id },
    ) { message ->
      if (message.isFromUser) {
        UserMessageBubbleRow(
          message = message,
          isHeld = heldMessageId == message.id,
          onLongPress = { coords -> onHoldUserMessage(message, coords) },
        )
        Spacer(modifier = Modifier.height(20.dp))
      } else {
        AiResponseBlock(
          message = message,
          isSpeaking = speakingMessageId == message.id,
          onCopyClick = {
            clipboardManager.setText(AnnotatedString(message.text))
          },
          onThumbUpClick = {
            val next =
              if (message.feedback == ChatFeedback.LIKED) ChatFeedback.NONE else ChatFeedback.LIKED
            onSetFeedback(message.id, next)
          },
          onThumbDownClick = {
            val next =
              if (message.feedback == ChatFeedback.DISLIKED) ChatFeedback.NONE
              else ChatFeedback.DISLIKED
            onSetFeedback(message.id, next)
          },
          onSpeakClick = {
            if (speakingMessageId == message.id) {
              runCatching { textToSpeech.stop() }
              speakingMessageId = null
            } else if (ttsReady) {
              speakingMessageId = message.id
              runCatching {
                textToSpeech.speak(message.text, TextToSpeech.QUEUE_FLUSH, null, message.id)
              }.onFailure { speakingMessageId = null }
            }
          },
          onShareClick = {
            val shareIntent =
              Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message.text)
              }
            runCatching {
              context.startActivity(Intent.createChooser(shareIntent, null))
            }
          },
        )
        Spacer(modifier = Modifier.height(26.dp))
      }
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun UserMessageBubbleRow(
  message: ChatMessage,
  isHeld: Boolean,
  onLongPress: (LayoutCoordinates) -> Unit,
) {
  val haptics = LocalHapticFeedback.current
  var bubbleCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.End,
  ) {
    UserMessageBubbleSurface(
      message = message,
      modifier =
        Modifier.widthIn(max = 310.dp)
          .alpha(if (isHeld) 0f else 1f)
          .onGloballyPositioned { bubbleCoords = it }
          .clip(RoundedCornerShape(22.dp))
          .combinedClickable(
            onClick = {},
            onLongClick = {
              haptics.performHapticFeedback(HapticFeedbackType.LongPress)
              bubbleCoords?.takeIf { it.isAttached }?.let(onLongPress)
            },
          )
          .testTag("chat_user_message_bubble"),
    )
  }
}

@Composable
internal fun UserMessageBubbleSurface(
  message: ChatMessage,
  modifier: Modifier = Modifier,
) {
  val palette = ReversXThemeTokens.colors
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = palette.userBubble,
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      if (!message.attachmentLabel.isNullOrBlank()) {
        Text(
          text = message.attachmentLabel,
          style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
          color = palette.actionIconMuted,
        )
      }
      Text(
        text = message.text,
        style =
          MaterialTheme.typography.bodyLarge.copy(
            fontSize = 15.5.sp,
            lineHeight = 22.sp,
          ),
        color = palette.chatText,
      )
    }
  }
}

@Composable
private fun AiResponseBlock(
  message: ChatMessage,
  isSpeaking: Boolean,
  onCopyClick: () -> Unit,
  onThumbUpClick: () -> Unit,
  onThumbDownClick: () -> Unit,
  onSpeakClick: () -> Unit,
  onShareClick: () -> Unit,
) {
  val palette = ReversXThemeTokens.colors
  var justCopied by remember(message.id) { mutableStateOf(false) }
  var isMoreExpanded by remember(message.id) { mutableStateOf(false) }

  LaunchedEffect(justCopied) {
    if (justCopied) {
      delay(1500)
      justCopied = false
    }
  }

  Column(
    modifier = Modifier.fillMaxWidth().testTag("chat_ai_response_block"),
  ) {
    Text(
      text = message.text,
      style =
        MaterialTheme.typography.bodyLarge.copy(
          fontSize = 15.5.sp,
          lineHeight = 23.sp,
        ),
      color = palette.chatText,
      modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
    )

    Spacer(modifier = Modifier.height(10.dp))

    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      AiActionIconButton(
        icon = if (justCopied) PhosphorIcons.Regular.Check else PhosphorIcons.Regular.Copy,
        contentDesc = stringResource(R.string.cd_chat_copy),
        tint = if (justCopied) palette.actionIconActive else palette.actionIconMuted,
        testTag = "chat_action_copy",
        onClick = {
          onCopyClick()
          justCopied = true
        },
      )
      AiActionIconButton(
        icon = PhosphorIcons.Regular.ThumbsUp,
        contentDesc = stringResource(R.string.cd_chat_thumbs_up),
        tint =
          if (message.feedback == ChatFeedback.LIKED) palette.actionIconActive
          else palette.actionIconMuted,
        testTag = "chat_action_thumbs_up",
        onClick = onThumbUpClick,
      )
      AiActionIconButton(
        icon = PhosphorIcons.Regular.ThumbsDown,
        contentDesc = stringResource(R.string.cd_chat_thumbs_down),
        tint =
          if (message.feedback == ChatFeedback.DISLIKED) palette.actionIconActive
          else palette.actionIconMuted,
        testTag = "chat_action_thumbs_down",
        onClick = onThumbDownClick,
      )
      AiActionIconButton(
        icon = PhosphorIcons.Regular.SpeakerHigh,
        contentDesc = stringResource(R.string.cd_chat_speak),
        tint = if (isSpeaking) palette.actionIconActive else palette.actionIconMuted,
        testTag = "chat_action_speak",
        onClick = onSpeakClick,
      )
      AiActionIconButton(
        icon = PhosphorIcons.Regular.ShareNetwork,
        contentDesc = stringResource(R.string.cd_chat_share),
        tint = palette.actionIconMuted,
        testTag = "chat_action_share",
        onClick = onShareClick,
      )

      Box {
        AiActionIconButton(
          icon = PhosphorIcons.Regular.DotsThreeVertical,
          contentDesc = stringResource(R.string.cd_chat_more),
          tint = palette.actionIconMuted,
          testTag = "chat_action_more",
          onClick = { isMoreExpanded = true },
        )

        DropdownMenu(
          expanded = isMoreExpanded,
          onDismissRequest = { isMoreExpanded = false },
          shape = RoundedCornerShape(14.dp),
          containerColor = palette.menuSurface,
          border = BorderStroke(0.8.dp, palette.menuBorder),
        ) {
          DropdownMenuItem(
            text = {
              Text(
                text =
                  stringResource(
                    if (justCopied) R.string.chat_action_copied else R.string.chat_action_copy,
                  ),
                color = palette.chatText,
              )
            },
            onClick = {
              isMoreExpanded = false
              onCopyClick()
              justCopied = true
            },
          )
          DropdownMenuItem(
            text = {
              Text(
                text = stringResource(R.string.chat_action_share),
                color = palette.chatText,
              )
            },
            onClick = {
              isMoreExpanded = false
              onShareClick()
            },
          )
        }
      }
    }
  }
}

@Composable
private fun AiActionIconButton(
  icon: ImageVector,
  contentDesc: String,
  tint: Color,
  testTag: String,
  onClick: () -> Unit,
) {
  Box(
    contentAlignment = Alignment.Center,
    modifier =
      Modifier.size(32.dp)
        .clip(CircleShape)
        .clickable(role = Role.Button, onClick = onClick)
        .semantics { contentDescription = contentDesc }
        .testTag(testTag),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = tint,
      modifier = Modifier.size(18.dp),
    )
  }
}
