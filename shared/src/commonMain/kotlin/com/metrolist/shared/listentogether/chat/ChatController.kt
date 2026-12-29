package com.metrolist.shared.listentogether.chat

import com.metrolist.shared.listentogether.network.ChatDeletePayload
import com.metrolist.shared.listentogether.network.ChatDeletedPayload
import com.metrolist.shared.listentogether.network.ChatHistoryPayload
import com.metrolist.shared.listentogether.network.ChatMessagePayload
import com.metrolist.shared.listentogether.network.ChatModerationPayload
import com.metrolist.shared.listentogether.network.ChatMutePayload
import com.metrolist.shared.listentogether.network.ChatReactPayload
import com.metrolist.shared.listentogether.network.ChatReactionEventPayload
import com.metrolist.shared.listentogether.network.ChatSendPayload
import com.metrolist.shared.listentogether.network.ChatTogglePayload
import com.metrolist.shared.listentogether.network.FloatingReactionEventPayload
import com.metrolist.shared.listentogether.network.FloatingReactionPayload
import com.metrolist.shared.listentogether.network.MessageTypes
import com.metrolist.shared.listentogether.network.ProtocolFeatures
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds

/**
 * Isolated controller for MetroRoom Listen Together chat, reactions, GIFs, and ephemeral media.
 * Kept separate from ListenTogetherManager so upstream Metrolist merges stay minimal.
 */
class ChatController(
    private val scope: CoroutineScope,
    private val httpClientProvider: () -> HttpClient,
    private val serverUrlProvider: () -> String,
    private val sendPacket: (msgType: String, payload: Any) -> Unit,
    private val wallClockMs: () -> Long,
) {
    private val _state = MutableStateFlow(ChatUiState())
    val state: StateFlow<ChatUiState> = _state.asStateFlow()

    private val json = Json { ignoreUnknownKeys = true }
    private var nextFloatingId = 1L

    fun onServerFeatures(features: List<String>) {
        _state.update {
            it.copy(
                chatSupported = ProtocolFeatures.CHAT in features,
                mediaSupported = ProtocolFeatures.MEDIA in features,
            )
        }
    }

    fun reset() {
        _state.value = ChatUiState()
    }

    fun setChatVisible(visible: Boolean) {
        _state.update {
            it.copy(
                chatVisible = visible,
                unreadCount = if (visible) 0 else it.unreadCount,
            )
        }
    }

    fun onHistory(payload: ChatHistoryPayload) {
        _state.update {
            it.copy(
                messages = payload.messages.map(::fromPayload),
                chatEnabled = payload.chatEnabled,
                mutedUserIds = payload.mutedUserIds.toSet(),
                mediaToken = payload.mediaToken,
                mediaSupported = it.mediaSupported && payload.mediaEnabled,
                gifsEnabled = payload.gifsEnabled,
                unreadCount = if (it.chatVisible) 0 else it.unreadCount,
            )
        }
    }

    fun onMessage(payload: ChatMessagePayload) {
        val message = fromPayload(payload)
        _state.update { current ->
            val exists = current.messages.any { it.messageId == message.messageId }
            val updated =
                if (exists) {
                    current.messages.map { if (it.messageId == message.messageId) message else it }
                } else {
                    (current.messages + message).takeLast(MAX_LOCAL_MESSAGES)
                }
            val addUnread =
                !exists &&
                    !current.chatVisible &&
                    !message.isSystem &&
                    !RoomPowerUps.isControlMessage(message)
            current.copy(
                messages = updated,
                unreadCount = if (addUnread) current.unreadCount + 1 else current.unreadCount,
            )
        }
    }

    fun onReactionEvent(payload: ChatReactionEventPayload) {
        _state.update { current ->
            val updated =
                current.messages.map { msg ->
                    if (msg.messageId != payload.messageId || msg.deleted) {
                        msg
                    } else {
                        val existing = msg.reactions.toMutableList()
                        val idx = existing.indexOfFirst { it.emoji == payload.emoji }
                        if (payload.add) {
                            if (idx >= 0) {
                                val entry = existing[idx]
                                if (payload.userId !in entry.userIds) {
                                    existing[idx] = entry.copy(userIds = entry.userIds + payload.userId)
                                }
                            } else {
                                existing += ChatReaction(payload.emoji, listOf(payload.userId))
                            }
                        } else if (idx >= 0) {
                            val remaining = existing[idx].userIds.filterNot { it == payload.userId }
                            if (remaining.isEmpty()) existing.removeAt(idx) else existing[idx] = existing[idx].copy(userIds = remaining)
                        }
                        msg.copy(reactions = existing)
                    }
                }
            current.copy(messages = updated)
        }
    }

    fun onDeleted(payload: ChatDeletedPayload) {
        _state.update { current ->
            current.copy(
                messages =
                    current.messages.map { msg ->
                        if (msg.messageId == payload.messageId) {
                            msg.copy(
                                deleted = true,
                                text = "",
                                mediaId = "",
                                mediaUrl = "",
                                gifUrl = "",
                                reactions = emptyList(),
                            )
                        } else {
                            msg
                        }
                    },
            )
        }
    }

    fun onModeration(payload: ChatModerationPayload) {
        _state.update {
            it.copy(
                chatEnabled = payload.chatEnabled,
                mutedUserIds = payload.mutedUserIds.toSet(),
            )
        }
    }

    fun onFloatingReaction(payload: FloatingReactionEventPayload) {
        val id = nextFloatingId++
        val item = FloatingReactionItem(id, payload.emoji, payload.username, payload.timestampMs)
        _state.update { it.copy(floatingReactions = (it.floatingReactions + item).takeLast(12)) }
        scope.launch {
            delay(FLOATING_LIFETIME_MS.milliseconds)
            _state.update { current ->
                current.copy(floatingReactions = current.floatingReactions.filterNot { it.id == id })
            }
        }
    }

    fun sendText(
        text: String,
        replyToId: String = "",
        trackId: String = "",
        trackTitle: String = "",
        trackPositionMs: Long = 0L,
    ) {
        val cleaned = text.trim()
        if (cleaned.isEmpty() && trackId.isBlank()) return
        sendPacket(
            MessageTypes.CHAT_SEND,
            ChatSendPayload(
                clientMsgId = randomClientMsgId(),
                text = cleaned.take(MAX_TEXT_CHARS),
                replyToId = replyToId,
                trackId = trackId,
                trackTitle = trackTitle,
                trackPositionMs = trackPositionMs.coerceAtLeast(0L),
            ),
        )
    }

    fun sendGif(
        gif: GifSearchItem,
        replyToId: String = "",
    ) {
        if (!isAllowedGifUrl(gif.url)) return
        sendPacket(
            MessageTypes.CHAT_SEND,
            ChatSendPayload(
                clientMsgId = randomClientMsgId(),
                replyToId = replyToId,
                gifUrl = gif.url,
                mediaWidth = gif.width,
                mediaHeight = gif.height,
                mediaKind = "gif",
            ),
        )
    }

    fun sendKlipySticker(
        sticker: GifSearchItem,
        replyToId: String = "",
    ) {
        if (!isAllowedGifUrl(sticker.url)) return
        sendPacket(
            MessageTypes.CHAT_SEND,
            ChatSendPayload(
                clientMsgId = randomClientMsgId(),
                replyToId = replyToId,
                gifUrl = sticker.url,
                mediaWidth = sticker.width,
                mediaHeight = sticker.height,
                mediaKind = "sticker",
            ),
        )
    }

    fun sendBuiltInSticker(
        token: String,
        replyToId: String = "",
    ) {
        if (token.isBlank()) return
        sendPacket(
            MessageTypes.CHAT_SEND,
            ChatSendPayload(
                clientMsgId = randomClientMsgId(),
                text = token,
                replyToId = replyToId,
            ),
        )
    }

    fun uploadAndSendMedia(
        bytes: ByteArray,
        mimeType: String,
        caption: String = "",
        replyToId: String = "",
    ) {
        val current = _state.value
        val baseUrl = httpBaseUrlFromWs(serverUrlProvider())
        if (baseUrl.isBlank() || current.mediaToken.isBlank()) {
            _state.update { it.copy(uploadError = "media_unavailable") }
            return
        }
        if (bytes.isEmpty() || bytes.size > MAX_UPLOAD_BYTES) {
            _state.update { it.copy(uploadError = "file_too_large") }
            return
        }
        scope.launch {
            _state.update { it.copy(uploadingMedia = true, uploadError = null) }
            try {
                val response =
                    httpClientProvider().post("$baseUrl/media/upload") {
                        header("Authorization", "Bearer ${current.mediaToken}")
                        contentType(runCatching { ContentType.parse(mimeType) }.getOrDefault(ContentType.Application.OctetStream))
                        setBody(bytes)
                    }
                val body = response.bodyAsText()
                if (!response.status.isSuccess()) {
                    val code = runCatching { json.parseToJsonElement(body).jsonObject["error"]?.jsonPrimitive?.content }.getOrNull()
                    _state.update { it.copy(uploadingMedia = false, uploadError = code ?: "upload_failed") }
                    return@launch
                }
                val obj = json.parseToJsonElement(body).jsonObject
                val mediaId = obj["media_id"]?.jsonPrimitive?.content.orEmpty()
                val kind = obj["kind"]?.jsonPrimitive?.content.orEmpty()
                val url = obj["url"]?.jsonPrimitive?.content.orEmpty()
                val mime = obj["mime"]?.jsonPrimitive?.content.orEmpty()
                if (mediaId.isBlank()) {
                    _state.update { it.copy(uploadingMedia = false, uploadError = "upload_failed") }
                    return@launch
                }
                _state.update { it.copy(uploadingMedia = false, uploadError = null) }
                sendPacket(
                    MessageTypes.CHAT_SEND,
                    ChatSendPayload(
                        clientMsgId = randomClientMsgId(),
                        text = caption.trim().take(MAX_TEXT_CHARS),
                        replyToId = replyToId,
                        mediaId = mediaId,
                        mediaUrl = url,
                        mediaMime = mime,
                        mediaKind = kind,
                    ),
                )
            } catch (_: Exception) {
                _state.update { it.copy(uploadingMedia = false, uploadError = "upload_failed") }
            }
        }
    }

    fun clearUploadError() {
        _state.update { it.copy(uploadError = null) }
    }

    suspend fun searchGifs(query: String): List<GifSearchItem> = searchKlipy("gifs", query)

    suspend fun searchStickers(query: String): List<GifSearchItem> = searchKlipy("stickers", query)

    private suspend fun searchKlipy(
        segment: String,
        query: String,
    ): List<GifSearchItem> {
        val current = _state.value
        val baseUrl = httpBaseUrlFromWs(serverUrlProvider())
        if (baseUrl.isBlank() || current.mediaToken.isBlank() || !current.gifsEnabled) return emptyList()
        return runCatching {
            val trimmed = query.trim()
            val endpoint = if (trimmed.isEmpty()) "$baseUrl/api/$segment/trending" else "$baseUrl/api/$segment/search"
            val response =
                httpClientProvider().get(endpoint) {
                    header("Authorization", "Bearer ${current.mediaToken}")
                    if (trimmed.isNotEmpty()) parameter("q", trimmed)
                }
            if (!response.status.isSuccess()) return emptyList()
            val obj = json.parseToJsonElement(response.bodyAsText()).jsonObject
            obj["results"]?.jsonArray.orEmpty().mapNotNull { el ->
                val item = el.jsonObject
                val url = item["url"]?.jsonPrimitive?.content.orEmpty()
                if (!isAllowedGifUrl(url)) return@mapNotNull null
                val preview = item["preview_url"]?.jsonPrimitive?.content?.takeIf(::isAllowedGifUrl) ?: url
                GifSearchItem(
                    id = item["id"]?.jsonPrimitive?.content.orEmpty(),
                    title = item["title"]?.jsonPrimitive?.content.orEmpty(),
                    url = url,
                    previewUrl = preview,
                    width = item["width"]?.jsonPrimitive?.intOrNull ?: 0,
                    height = item["height"]?.jsonPrimitive?.intOrNull ?: 0,
                )
            }
        }.getOrDefault(emptyList())
    }

    fun resolveMediaUrl(relativePath: String): String {
        val current = _state.value
        val baseUrl = httpBaseUrlFromWs(serverUrlProvider())
        if (baseUrl.isBlank() || relativePath.isBlank() || current.mediaToken.isBlank()) return ""
        val path = if (relativePath.startsWith("/")) relativePath else "/$relativePath"
        return "$baseUrl$path?token=${current.mediaToken}"
    }

    fun toggleReaction(
        messageId: String,
        emoji: String,
        currentUserId: String,
    ) {
        val msg = _state.value.messages.firstOrNull { it.messageId == messageId } ?: return
        val alreadyReacted = msg.reactions.any { it.emoji == emoji && currentUserId in it.userIds }
        sendPacket(MessageTypes.CHAT_REACT, ChatReactPayload(messageId, emoji, add = !alreadyReacted))
    }

    fun deleteMessage(messageId: String) {
        sendPacket(MessageTypes.CHAT_DELETE, ChatDeletePayload(messageId))
    }

    fun setUserMuted(
        userId: String,
        muted: Boolean,
    ) {
        sendPacket(MessageTypes.CHAT_MUTE, ChatMutePayload(userId, muted))
    }

    fun setChatEnabled(enabled: Boolean) {
        sendPacket(MessageTypes.CHAT_TOGGLE, ChatTogglePayload(enabled))
    }

    fun sendFloatingReaction(
        emoji: String,
        trackId: String = "",
    ) {
        sendPacket(MessageTypes.FLOATING_REACTION, FloatingReactionPayload(emoji, trackId))
    }

    private fun randomClientMsgId(): String = "c_${wallClockMs()}_${Random.nextInt(1000, 9999)}"

    private fun isAllowedGifUrl(url: String): Boolean {
        if (!url.startsWith("https://", ignoreCase = true)) return false
        val host =
            url
                .substring(8)
                .substringBefore('/')
                .substringBefore('?')
                .substringBefore('#')
                .substringBefore(':')
                .lowercase()
        return ALLOWED_GIF_HOSTS.any { allowed ->
            host == allowed || host.endsWith(".$allowed")
        }
    }

    private fun httpBaseUrlFromWs(wsUrl: String): String {
        val trimmed = wsUrl.trim()
        val withHttpScheme =
            when {
                trimmed.startsWith("wss://", ignoreCase = true) -> "https://" + trimmed.substring(6)
                trimmed.startsWith("ws://", ignoreCase = true) -> "http://" + trimmed.substring(5)
                else -> return ""
            }
        val withoutQuery = withHttpScheme.substringBefore('?').substringBefore('#')
        val schemeEnd = withoutQuery.indexOf("://") + 3
        val pathStart = withoutQuery.indexOf('/', startIndex = schemeEnd)
        return if (pathStart >= 0) withoutQuery.substring(0, pathStart) else withoutQuery
    }

    private fun fromPayload(p: ChatMessagePayload): ChatMessage =
        ChatMessage(
            messageId = p.messageId,
            clientMsgId = p.clientMsgId,
            userId = p.userId,
            username = p.username,
            timestampMs = p.timestampMs,
            text = p.text,
            replyToId = p.replyToId,
            mediaId = p.mediaId,
            mediaUrl = p.mediaUrl,
            mediaMime = p.mediaMime,
            mediaWidth = p.mediaWidth,
            mediaHeight = p.mediaHeight,
            mediaKind = p.mediaKind,
            gifUrl = p.gifUrl,
            trackId = p.trackId,
            trackTitle = p.trackTitle,
            trackPositionMs = p.trackPositionMs,
            reactions = p.reactions.map { ChatReaction(it.emoji, it.userIds) },
            deleted = p.deleted,
            isSystem = p.isSystem,
        )

    private companion object {
        const val MAX_LOCAL_MESSAGES = 100
        const val MAX_TEXT_CHARS = 500
        const val MAX_UPLOAD_BYTES = 10 * 1024 * 1024
        const val FLOATING_LIFETIME_MS = 2_800L
        val ALLOWED_GIF_HOSTS = listOf("klipy.com", "giphy.com", "giphyusercontent.com")
    }
}
