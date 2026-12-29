package com.metrolist.shared.listentogether.chat

/**
 * Lightweight control markers carried over the existing ephemeral room chat channel so
 * Pin Message, Skip Vote (with undo), and Approval Vote (approve / reject tally) sync
 * across Android, Linux, and Windows immediately without breaking live room servers.
 *
 * Reads both legacy `metroroom:` and new `aux:` marker prefixes for seamless compatibility.
 */
object RoomPowerUps {
    private const val PIN_PREFIX_LEGACY = "[[metroroom:pin:"
    private const val PIN_PREFIX = "[[aux:pin:"
    private const val UNPIN_MARKER_LEGACY = "[[metroroom:unpin]]"
    private const val UNPIN_MARKER = "[[aux:unpin]]"
    private const val VOTE_SKIP_PREFIX_LEGACY = "[[metroroom:voteskip:"
    private const val VOTE_SKIP_PREFIX = "[[aux:voteskip:"
    private const val UNVOTE_SKIP_PREFIX = "[[aux:unvoteskip:"
    private const val VOTE_APPROVE_PREFIX = "[[aux:approve:"
    private const val VOTE_DENY_PREFIX = "[[aux:deny:"
    private const val UNVOTE_APPROVAL_PREFIX = "[[aux:clearvote:"
    private const val SUFFIX = "]]"

    enum class ApprovalChoice {
        NONE,
        APPROVE,
        DENY,
    }

    enum class ApprovalStatus {
        PENDING,
        APPROVED,
        DENIED,
    }

    fun pinMarker(messageId: String): String = "$PIN_PREFIX$messageId$SUFFIX"

    fun unpinMarker(): String = UNPIN_MARKER

    fun voteSkipMarker(trackId: String): String = "$VOTE_SKIP_PREFIX$trackId$SUFFIX"

    fun unvoteSkipMarker(trackId: String): String = "$UNVOTE_SKIP_PREFIX$trackId$SUFFIX"

    fun approveMarker(trackId: String): String = "$VOTE_APPROVE_PREFIX$trackId$SUFFIX"

    fun denyMarker(trackId: String): String = "$VOTE_DENY_PREFIX$trackId$SUFFIX"

    fun clearApprovalVoteMarker(trackId: String): String = "$UNVOTE_APPROVAL_PREFIX$trackId$SUFFIX"

    private fun extractPayload(
        trimmed: String,
        vararg prefixes: String,
    ): String? {
        if (!trimmed.endsWith(SUFFIX)) return null
        for (prefix in prefixes) {
            if (trimmed.startsWith(prefix)) {
                return trimmed.removePrefix(prefix).removeSuffix(SUFFIX)
            }
        }
        return null
    }

    fun isControlMessage(message: ChatMessage): Boolean {
        if (message.deleted || message.hasMedia) return false
        val t = message.text.trim()
        return t == UNPIN_MARKER ||
            t == UNPIN_MARKER_LEGACY ||
            extractPayload(
                t,
                PIN_PREFIX,
                PIN_PREFIX_LEGACY,
                VOTE_SKIP_PREFIX,
                VOTE_SKIP_PREFIX_LEGACY,
                UNVOTE_SKIP_PREFIX,
                VOTE_APPROVE_PREFIX,
                VOTE_DENY_PREFIX,
                UNVOTE_APPROVAL_PREFIX,
            ) != null
    }

    data class DerivedRoomState(
        val visibleMessages: List<ChatMessage>,
        val pinnedMessage: ChatMessage?,
        val voteSkipUserIds: Set<String>,
        val approveUserIds: Set<String>,
        val denyUserIds: Set<String>,
        val votesNeeded: Int,
        val approvalStatus: ApprovalStatus,
    ) {
        fun userApprovalChoice(userId: String): ApprovalChoice =
            when {
                userId in approveUserIds -> ApprovalChoice.APPROVE
                userId in denyUserIds -> ApprovalChoice.DENY
                else -> ApprovalChoice.NONE
            }
    }

    fun derive(
        messages: List<ChatMessage>,
        currentTrackId: String?,
        memberCount: Int,
    ): DerivedRoomState {
        val visible = ArrayList<ChatMessage>(messages.size)
        val byId = HashMap<String, ChatMessage>(messages.size)
        var pinnedId: String? = null
        val skipVoters = LinkedHashSet<String>()
        val approveVoters = LinkedHashSet<String>()
        val denyVoters = LinkedHashSet<String>()
        val track = currentTrackId.orEmpty()

        for (msg in messages) {
            val t = msg.text.trim()
            if (!msg.deleted && !msg.hasMedia) {
                if (t == UNPIN_MARKER || t == UNPIN_MARKER_LEGACY) {
                    pinnedId = null
                    continue
                }
                extractPayload(t, PIN_PREFIX, PIN_PREFIX_LEGACY)?.let { id ->
                    pinnedId = id.takeIf(String::isNotBlank)
                    continue
                }
                extractPayload(t, VOTE_SKIP_PREFIX, VOTE_SKIP_PREFIX_LEGACY)?.let { votedTrack ->
                    if (track.isNotBlank() && votedTrack == track && msg.userId.isNotBlank()) {
                        skipVoters += msg.userId
                    }
                    continue
                }
                extractPayload(t, UNVOTE_SKIP_PREFIX)?.let { votedTrack ->
                    if (track.isNotBlank() && votedTrack == track && msg.userId.isNotBlank()) {
                        skipVoters -= msg.userId
                    }
                    continue
                }
                extractPayload(t, VOTE_APPROVE_PREFIX)?.let { votedTrack ->
                    if (track.isNotBlank() && votedTrack == track && msg.userId.isNotBlank()) {
                        denyVoters -= msg.userId
                        approveVoters += msg.userId
                    }
                    continue
                }
                extractPayload(t, VOTE_DENY_PREFIX)?.let { votedTrack ->
                    if (track.isNotBlank() && votedTrack == track && msg.userId.isNotBlank()) {
                        approveVoters -= msg.userId
                        denyVoters += msg.userId
                    }
                    continue
                }
                extractPayload(t, UNVOTE_APPROVAL_PREFIX)?.let { votedTrack ->
                    if (track.isNotBlank() && votedTrack == track && msg.userId.isNotBlank()) {
                        approveVoters -= msg.userId
                        denyVoters -= msg.userId
                    }
                    continue
                }
            }
            visible += msg
            byId[msg.messageId] = msg
        }

        val pinned = pinnedId?.let(byId::get)?.takeIf { !it.deleted }
        val needed = if (memberCount <= 1) 1 else (memberCount / 2) + 1
        val status =
            when {
                approveVoters.size >= needed -> ApprovalStatus.APPROVED
                denyVoters.size >= needed -> ApprovalStatus.DENIED
                else -> ApprovalStatus.PENDING
            }
        return DerivedRoomState(
            visibleMessages = visible,
            pinnedMessage = pinned,
            voteSkipUserIds = skipVoters,
            approveUserIds = approveVoters,
            denyUserIds = denyVoters,
            votesNeeded = needed,
            approvalStatus = status,
        )
    }
}
