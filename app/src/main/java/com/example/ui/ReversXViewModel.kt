package com.example.ui

import androidx.lifecycle.ViewModel
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class ChatFeedback {
  NONE,
  LIKED,
  DISLIKED,
}

data class ChatMessage(
  val id: String = UUID.randomUUID().toString(),
  val text: String,
  val isFromUser: Boolean,
  val attachmentLabel: String? = null,
  val feedback: ChatFeedback = ChatFeedback.NONE,
)

data class ChatHistoryItem(
  val id: String,
  val title: String,
  val timestampLabel: String,
  val isPinned: Boolean = false,
)

enum class VoiceVisualStyle {
  AURORA,
  JARVIS,
  EQUALIZER,
}

data class ReversXUiState(
  val inputText: String = "",
  val isTemporaryChat: Boolean = false,
  val isVoiceModeActive: Boolean = false,
  val isVoiceMuted: Boolean = false,
  val isVoiceListening: Boolean = false,
  val voiceTranscript: String = "",
  val voiceAmplitude: Float = 0f,
  val voiceVisualStyle: VoiceVisualStyle = VoiceVisualStyle.EQUALIZER,
  val isPlusSheetVisible: Boolean = false,
  val isSettingsOpen: Boolean = false,
  val isAttachmentMenuExpanded: Boolean = false,
  val attachedItemLabel: String? = null,
  val isAttachmentPhoto: Boolean = false,
  val sidebarSearchQuery: String = "",
  val chatHistory: List<ChatHistoryItem> = emptyList(),
  val conversations: Map<String, List<ChatMessage>> = emptyMap(),
  val activeMessages: List<ChatMessage> = emptyList(),
  val activeChatId: String? = null,
  val editingMessageId: String? = null,
)

class ReversXViewModel : ViewModel() {
  private val _uiState = MutableStateFlow(ReversXUiState())
  val uiState: StateFlow<ReversXUiState> = _uiState.asStateFlow()

  fun onInputChanged(newText: String) {
    _uiState.update { it.copy(inputText = newText) }
  }

  fun onQuickActionSelected(prefix: String) {
    _uiState.update { it.copy(inputText = prefix) }
  }

  fun onToggleTemporaryChat() {
    _uiState.update { state ->
      val nextTemp = !state.isTemporaryChat
      state.copy(
        isTemporaryChat = nextTemp,
        activeChatId = null,
        activeMessages = emptyList(),
        editingMessageId = null,
      )
    }
  }

  fun onOpenVoiceMode() {
    _uiState.update {
      it.copy(
        isVoiceModeActive = true,
        isVoiceMuted = false,
        voiceTranscript = "",
        voiceAmplitude = 0f,
      )
    }
  }

  fun onCloseVoiceMode() {
    _uiState.update {
      it.copy(
        isVoiceModeActive = false,
        isVoiceListening = false,
        voiceAmplitude = 0f,
      )
    }
  }

  fun onToggleVoiceMute() {
    _uiState.update {
      val nextMuted = !it.isVoiceMuted
      it.copy(
        isVoiceMuted = nextMuted,
        isVoiceListening = if (nextMuted) false else it.isVoiceListening,
        voiceAmplitude = if (nextMuted) 0f else it.voiceAmplitude,
      )
    }
  }

  fun onSelectVoiceVisualStyle(style: VoiceVisualStyle) {
    _uiState.update { it.copy(voiceVisualStyle = style) }
  }

  fun onVoiceListeningChanged(listening: Boolean) {
    _uiState.update {
      it.copy(
        isVoiceListening = listening,
        voiceAmplitude = if (listening) it.voiceAmplitude else 0f,
      )
    }
  }

  fun onVoiceAmplitudeChanged(amplitude: Float) {
    _uiState.update { it.copy(voiceAmplitude = amplitude.coerceIn(0f, 1f)) }
  }

  fun onVoiceTranscriptChanged(transcript: String) {
    _uiState.update { it.copy(voiceTranscript = transcript) }
  }

  fun onSendVoicePromptToChat(
    timestampLabel: String,
    aiReplyText: String = "What can I help with?",
  ) {
    _uiState.update { state ->
      val trimmed = state.voiceTranscript.trim()
      if (trimmed.isEmpty()) {
        return@update state.copy(
          isVoiceModeActive = false,
          isVoiceListening = false,
          voiceAmplitude = 0f,
        )
      }
      val userMessage = ChatMessage(text = trimmed, isFromUser = true)
      val aiMessage = ChatMessage(text = aiReplyText, isFromUser = false)
      val newPair = listOf(userMessage, aiMessage)

      if (state.isTemporaryChat) {
        return@update state.copy(
          inputText = "",
          voiceTranscript = "",
          isVoiceModeActive = false,
          isVoiceListening = false,
          voiceAmplitude = 0f,
          activeMessages = state.activeMessages + newPair,
        )
      }

      val targetChatId = state.activeChatId ?: UUID.randomUUID().toString()
      val updatedHistory =
        if (state.activeChatId == null) {
          val newItem =
            ChatHistoryItem(
              id = targetChatId,
              title = trimmed,
              timestampLabel = timestampLabel,
            )
          val pinned = state.chatHistory.filter { it.isPinned }
          val unpinned = state.chatHistory.filterNot { it.isPinned }
          pinned + listOf(newItem) + unpinned
        } else {
          state.chatHistory
        }
      val updatedThread = state.conversations[targetChatId].orEmpty() + newPair
      state.copy(
        inputText = "",
        voiceTranscript = "",
        isVoiceModeActive = false,
        isVoiceListening = false,
        voiceAmplitude = 0f,
        chatHistory = updatedHistory,
        conversations = state.conversations + (targetChatId to updatedThread),
        activeMessages = updatedThread,
        activeChatId = targetChatId,
      )
    }
  }

  fun onSetPlusSheetVisible(visible: Boolean) {
    _uiState.update { it.copy(isPlusSheetVisible = visible) }
  }

  fun onSetSettingsOpen(open: Boolean) {
    _uiState.update { it.copy(isSettingsOpen = open) }
  }

  fun onSetAttachmentMenuExpanded(expanded: Boolean) {
    _uiState.update { it.copy(isAttachmentMenuExpanded = expanded) }
  }

  fun onAttachItem(label: String, isPhoto: Boolean) {
    _uiState.update {
      it.copy(
        attachedItemLabel = label,
        isAttachmentPhoto = isPhoto,
        isAttachmentMenuExpanded = false,
      )
    }
  }

  fun onClearAttachment() {
    _uiState.update { it.copy(attachedItemLabel = null, isAttachmentPhoto = false) }
  }

  fun onSidebarSearchChanged(query: String) {
    _uiState.update { it.copy(sidebarSearchQuery = query) }
  }

  fun onSelectChat(chatId: String) {
    _uiState.update { state ->
      state.copy(
        activeChatId = chatId,
        activeMessages = state.conversations[chatId].orEmpty(),
        isTemporaryChat = false,
        editingMessageId = null,
      )
    }
  }

  fun onDeleteChat(chatId: String) {
    _uiState.update { state ->
      val isDeletingActive = state.activeChatId == chatId
      state.copy(
        chatHistory = state.chatHistory.filterNot { it.id == chatId },
        conversations = state.conversations - chatId,
        activeChatId = if (isDeletingActive) null else state.activeChatId,
        activeMessages = if (isDeletingActive) emptyList() else state.activeMessages,
        editingMessageId = if (isDeletingActive) null else state.editingMessageId,
      )
    }
  }

  fun onRenameChat(chatId: String, newTitle: String) {
    val trimmed = newTitle.trim()
    if (trimmed.isEmpty()) return
    _uiState.update { state ->
      state.copy(
        chatHistory =
          state.chatHistory.map { item ->
            if (item.id == chatId) item.copy(title = trimmed) else item
          },
      )
    }
  }

  fun onTogglePinChat(chatId: String) {
    _uiState.update { state ->
      val updated =
        state.chatHistory.map { item ->
          if (item.id == chatId) item.copy(isPinned = !item.isPinned) else item
        }
      val pinned = updated.filter { it.isPinned }
      val unpinned = updated.filterNot { it.isPinned }
      state.copy(chatHistory = pinned + unpinned)
    }
  }

  fun onNewChat() {
    _uiState.update {
      it.copy(
        inputText = "",
        attachedItemLabel = null,
        isAttachmentPhoto = false,
        activeChatId = null,
        activeMessages = emptyList(),
        editingMessageId = null,
        isVoiceModeActive = false,
        isVoiceListening = false,
      )
    }
  }

  fun onStartEditMessage(message: ChatMessage) {
    if (!message.isFromUser) return
    _uiState.update {
      it.copy(
        inputText = message.text,
        editingMessageId = message.id,
      )
    }
  }

  fun onCancelEditMessage() {
    _uiState.update {
      it.copy(
        inputText = "",
        editingMessageId = null,
      )
    }
  }

  fun onSetMessageFeedback(messageId: String, feedback: ChatFeedback) {
    _uiState.update { state ->
      val updatedActive =
        state.activeMessages.map { msg ->
          if (msg.id == messageId) msg.copy(feedback = feedback) else msg
        }
      val activeId = state.activeChatId
      val updatedConversations =
        if (activeId != null) {
          state.conversations + (activeId to updatedActive)
        } else {
          state.conversations
        }
      state.copy(
        activeMessages = updatedActive,
        conversations = updatedConversations,
      )
    }
  }

  fun onSubmitInput(
    timestampLabel: String,
    aiReplyText: String = "What can I help with?",
  ) {
    _uiState.update { state ->
      val trimmed = state.inputText.trim()
      if (trimmed.isEmpty()) {
        return@update state
      }
      val editingId = state.editingMessageId
      if (editingId != null && state.activeMessages.any { it.id == editingId && it.isFromUser }) {
        val updatedActive =
          state.activeMessages.map { msg ->
            if (msg.id == editingId) msg.copy(text = trimmed) else msg
          }
        val activeId = state.activeChatId
        val firstUserId = updatedActive.firstOrNull { it.isFromUser }?.id
        val updatedHistory =
          if (activeId != null && firstUserId == editingId) {
            state.chatHistory.map { item ->
              if (item.id == activeId) item.copy(title = trimmed) else item
            }
          } else {
            state.chatHistory
          }
        val updatedConversations =
          if (activeId != null) {
            state.conversations + (activeId to updatedActive)
          } else {
            state.conversations
          }
        return@update state.copy(
          inputText = "",
          editingMessageId = null,
          chatHistory = updatedHistory,
          conversations = updatedConversations,
          activeMessages = updatedActive,
        )
      }
      val userMessage =
        ChatMessage(
          text = trimmed,
          isFromUser = true,
          attachmentLabel = state.attachedItemLabel,
        )
      val aiMessage = ChatMessage(text = aiReplyText, isFromUser = false)
      val newPair = listOf(userMessage, aiMessage)

      if (state.isTemporaryChat) {
        return@update state.copy(
          inputText = "",
          attachedItemLabel = null,
          isAttachmentPhoto = false,
          activeMessages = state.activeMessages + newPair,
        )
      }

      val targetChatId = state.activeChatId ?: UUID.randomUUID().toString()
      val updatedHistory =
        if (state.activeChatId == null) {
          val newItem =
            ChatHistoryItem(
              id = targetChatId,
              title = trimmed,
              timestampLabel = timestampLabel,
            )
          val pinned = state.chatHistory.filter { it.isPinned }
          val unpinned = state.chatHistory.filterNot { it.isPinned }
          pinned + listOf(newItem) + unpinned
        } else {
          state.chatHistory
        }
      val updatedThread = state.conversations[targetChatId].orEmpty() + newPair
      state.copy(
        inputText = "",
        attachedItemLabel = null,
        isAttachmentPhoto = false,
        chatHistory = updatedHistory,
        conversations = state.conversations + (targetChatId to updatedThread),
        activeMessages = updatedThread,
        activeChatId = targetChatId,
      )
    }
  }
}
