package com.metrolist.shared.listentogether.chat

/**
 * Lightweight control markers carried over the existing ephemeral room chat channel so
 * Pin Message and Vote-to-Skip sync across Android, Linux, and Windows immediately
 * without requiring breaking protocol changes on existing room servers.
 */
object RoomPowerUps {
    private const val PIN_PREFIX = "[[metroroom:pin:"
    private const val UNPIN_MARKER = "[[metroroom:unpin]]"
    private const val VOTE_SKIP_PREFIX = "[[metroroom:voteskip:"
    private const val SUFFIX = "]]"

    fun pinMarker(messageId: String): String = "$PIN_PREFIX$messageId$SUFFIX"

    fun unpinMarker(): String = UNPIN_MARKER

    fun voteSkipMarker(trackId: String): String = "$VOTE_SKIP_PREFIX$trackId$SUFFIX"

    fun isControlMessage(message: ChatMessage): Boolean {
        if (message.deleted || message.hasMedia) return false
        val t = message.text.trim()
        return t == UNPIN_MARKER ||
            (t.startsWith(PIN_PREFIX) && t.endsWith(SUFFIX)) ||
            (t.startsWith(VOTE_SKIP_PREFIX) && t.endsWith(SUFFIX))
    }

    data class DerivedRoomState(
        val visibleMessages: List<ChatMessage>,
        val pinnedMessage: ChatMessage?,
        val voteSkipUserIds: Set<String>,
        val votesNeeded: Int,
    )

    fun derive(
        messages: List<ChatMessage>,
        currentTrackId: String?,
        memberCount: Int,
    ): DerivedRoomState {
        val visible = ArrayList<ChatMessage>(messages.size)
        val byId = HashMap<String, ChatMessage>(messages.size)
        var pinnedId: String? = null
        val skipVoters = LinkedHashSet<String>()
        val track = currentTrackId.orEmpty()

        for (msg in messages) {
            val t = msg.text.trim()
            if (!msg.deleted && !msg.hasMedia) {
                when {
                    t == UNPIN_MARKER -> {
                        pinnedId = null
                        continue
                    }

                    t.startsWith(PIN_PREFIX) && t.endsWith(SUFFIX) -> {
                        pinnedId = t.removePrefix(PIN_PREFIX).removeSuffix(SUFFIX).takeIf(String::isNotBlank)
                        continue
                    }

                    t.startsWith(VOTE_SKIP_PREFIX) && t.endsWith(SUFFIX) -> {
                        val votedTrack = t.removePrefix(VOTE_SKIP_PREFIX).removeSuffix(SUFFIX)
                        if (track.isNotBlank() && votedTrack == track && msg.userId.isNotBlank()) {
                            skipVoters += msg.userId
                        }
                        continue
                    }
                }
            }
            visible += msg
            byId[msg.messageId] = msg
        }

        val pinned = pinnedId?.let(byId::get)?.takeIf { !it.deleted }
        val needed = if (memberCount <= 1) 1 else (memberCount / 2) + 1
        return DerivedRoomState(
            visibleMessages = visible,
            pinnedMessage = pinned,
            voteSkipUserIds = skipVoters,
            votesNeeded = needed,
        )
    }
}
