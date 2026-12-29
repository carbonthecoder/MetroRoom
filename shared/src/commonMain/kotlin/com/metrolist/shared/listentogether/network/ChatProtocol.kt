package com.metrolist.shared.listentogether.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChatReactionEntry(
    val emoji: String,
    @SerialName("user_ids") val userIds: List<String> = emptyList(),
)

@Serializable
data class ChatSendPayload(
    @SerialName("client_msg_id") val clientMsgId: String = "",
    val text: String = "",
    @SerialName("reply_to_id") val replyToId: String = "",
    @SerialName("media_id") val mediaId: String = "",
    @SerialName("media_url") val mediaUrl: String = "",
    @SerialName("media_mime") val mediaMime: String = "",
    @SerialName("media_width") val mediaWidth: Int = 0,
    @SerialName("media_height") val mediaHeight: Int = 0,
    @SerialName("media_kind") val mediaKind: String = "",
    @SerialName("gif_url") val gifUrl: String = "",
    @SerialName("track_id") val trackId: String = "",
    @SerialName("track_title") val trackTitle: String = "",
    @SerialName("track_position_ms") val trackPositionMs: Long = 0L,
)

@Serializable
data class ChatMessagePayload(
    @SerialName("message_id") val messageId: String,
    @SerialName("client_msg_id") val clientMsgId: String = "",
    @SerialName("user_id") val userId: String = "",
    val username: String = "",
    @SerialName("timestamp_ms") val timestampMs: Long = 0L,
    val text: String = "",
    @SerialName("reply_to_id") val replyToId: String = "",
    @SerialName("media_id") val mediaId: String = "",
    @SerialName("media_url") val mediaUrl: String = "",
    @SerialName("media_mime") val mediaMime: String = "",
    @SerialName("media_width") val mediaWidth: Int = 0,
    @SerialName("media_height") val mediaHeight: Int = 0,
    @SerialName("media_kind") val mediaKind: String = "",
    @SerialName("gif_url") val gifUrl: String = "",
    @SerialName("track_id") val trackId: String = "",
    @SerialName("track_title") val trackTitle: String = "",
    @SerialName("track_position_ms") val trackPositionMs: Long = 0L,
    val reactions: List<ChatReactionEntry> = emptyList(),
    val deleted: Boolean = false,
    @SerialName("is_system") val isSystem: Boolean = false,
)

@Serializable
data class ChatHistoryPayload(
    val messages: List<ChatMessagePayload> = emptyList(),
    @SerialName("chat_enabled") val chatEnabled: Boolean = true,
    @SerialName("muted_user_ids") val mutedUserIds: List<String> = emptyList(),
    @SerialName("media_token") val mediaToken: String = "",
    @SerialName("media_enabled") val mediaEnabled: Boolean = false,
    @SerialName("gifs_enabled") val gifsEnabled: Boolean = false,
)

@Serializable
data class ChatReactPayload(
    @SerialName("message_id") val messageId: String,
    val emoji: String,
    val add: Boolean = true,
)

@Serializable
data class ChatReactionEventPayload(
    @SerialName("message_id") val messageId: String,
    val emoji: String,
    @SerialName("user_id") val userId: String,
    val add: Boolean = true,
)

@Serializable
data class ChatDeletePayload(
    @SerialName("message_id") val messageId: String,
)

@Serializable
data class ChatDeletedPayload(
    @SerialName("message_id") val messageId: String,
    @SerialName("deleted_by") val deletedBy: String = "",
)

@Serializable
data class ChatMutePayload(
    @SerialName("user_id") val userId: String,
    val muted: Boolean = true,
)

@Serializable
data class ChatTogglePayload(
    val enabled: Boolean = true,
)

@Serializable
data class ChatModerationPayload(
    @SerialName("chat_enabled") val chatEnabled: Boolean = true,
    @SerialName("muted_user_ids") val mutedUserIds: List<String> = emptyList(),
    @SerialName("target_user_id") val targetUserId: String = "",
    val muted: Boolean = false,
    @SerialName("by_user_id") val byUserId: String = "",
)

@Serializable
data class FloatingReactionPayload(
    val emoji: String,
    @SerialName("track_id") val trackId: String = "",
)

@Serializable
data class FloatingReactionEventPayload(
    val emoji: String,
    @SerialName("user_id") val userId: String = "",
    val username: String = "",
    @SerialName("track_id") val trackId: String = "",
    @SerialName("timestamp_ms") val timestampMs: Long = 0L,
)
