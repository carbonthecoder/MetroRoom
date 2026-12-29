package com.metrolist.shared.listentogether.chat

import androidx.compose.runtime.Immutable

@Immutable
data class ChatReaction(
    val emoji: String,
    val userIds: List<String>,
)

@Immutable
data class ChatMessage(
    val messageId: String,
    val clientMsgId: String = "",
    val userId: String = "",
    val username: String = "",
    val timestampMs: Long = 0L,
    val text: String = "",
    val replyToId: String = "",
    val mediaId: String = "",
    val mediaUrl: String = "",
    val mediaMime: String = "",
    val mediaWidth: Int = 0,
    val mediaHeight: Int = 0,
    val mediaKind: String = "",
    val gifUrl: String = "",
    val trackId: String = "",
    val trackTitle: String = "",
    val trackPositionMs: Long = 0L,
    val reactions: List<ChatReaction> = emptyList(),
    val deleted: Boolean = false,
    val isSystem: Boolean = false,
) {
    val hasMedia: Boolean get() = !deleted && (mediaUrl.isNotBlank() || gifUrl.isNotBlank())
    val hasTrackStamp: Boolean get() = !deleted && trackId.isNotBlank()
}

@Immutable
data class FloatingReactionItem(
    val id: Long,
    val emoji: String,
    val username: String,
    val timestampMs: Long,
)

@Immutable
data class GifSearchItem(
    val id: String,
    val title: String,
    val url: String,
    val previewUrl: String,
    val width: Int,
    val height: Int,
)

@Immutable
data class UploadedChatMedia(
    val mediaId: String,
    val url: String,
    val mime: String,
    val kind: String,
    val sizeBytes: Long,
)

@Immutable
data class ChatUiState(
    val chatSupported: Boolean = false,
    val mediaSupported: Boolean = false,
    val gifsEnabled: Boolean = false,
    val chatEnabled: Boolean = true,
    val mutedUserIds: Set<String> = emptySet(),
    val messages: List<ChatMessage> = emptyList(),
    val unreadCount: Int = 0,
    val chatVisible: Boolean = false,
    val uploadingMedia: Boolean = false,
    val uploadError: String? = null,
    val floatingReactions: List<FloatingReactionItem> = emptyList(),
    val mediaToken: String = "",
) {
    fun isUserMuted(userId: String): Boolean = userId in mutedUserIds
}
