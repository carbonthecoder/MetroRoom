@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalFoundationApi::class)

package com.metrolist.shared.ui.listentogether.chat

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.cancel
import com.metrolist.shared.generated.resources.metroroom_chat_deleted
import com.metrolist.shared.generated.resources.metroroom_chat_disabled_banner
import com.metrolist.shared.generated.resources.metroroom_chat_empty
import com.metrolist.shared.generated.resources.metroroom_chat_gif_label
import com.metrolist.shared.generated.resources.metroroom_chat_gif_search_hint
import com.metrolist.shared.generated.resources.metroroom_chat_gif_title
import com.metrolist.shared.generated.resources.metroroom_chat_gifs_unconfigured
import com.metrolist.shared.generated.resources.metroroom_chat_input_hint
import com.metrolist.shared.generated.resources.metroroom_chat_media_audio
import com.metrolist.shared.generated.resources.metroroom_chat_media_video
import com.metrolist.shared.generated.resources.metroroom_chat_mute_user
import com.metrolist.shared.generated.resources.metroroom_chat_muted_banner
import com.metrolist.shared.generated.resources.metroroom_chat_reply
import com.metrolist.shared.generated.resources.metroroom_chat_send
import com.metrolist.shared.generated.resources.metroroom_chat_share_timestamp
import com.metrolist.shared.generated.resources.metroroom_chat_sticker_label
import com.metrolist.shared.generated.resources.metroroom_chat_stickers_search_hint
import com.metrolist.shared.generated.resources.metroroom_chat_tab
import com.metrolist.shared.generated.resources.metroroom_chat_tab_emoji
import com.metrolist.shared.generated.resources.metroroom_chat_tab_gifs
import com.metrolist.shared.generated.resources.metroroom_chat_tab_room
import com.metrolist.shared.generated.resources.metroroom_chat_tab_stickers
import com.metrolist.shared.generated.resources.metroroom_chat_toggle_off
import com.metrolist.shared.generated.resources.metroroom_chat_toggle_on
import com.metrolist.shared.generated.resources.metroroom_chat_unmute_user
import com.metrolist.shared.generated.resources.metroroom_chat_upload_error
import com.metrolist.shared.generated.resources.metroroom_chat_uploading
import com.metrolist.shared.generated.resources.metroroom_chat_wipe_notice
import com.metrolist.shared.generated.resources.remove
import com.metrolist.shared.listentogether.chat.ChatController
import com.metrolist.shared.listentogether.chat.ChatMessage
import com.metrolist.shared.listentogether.chat.FloatingReactionItem
import com.metrolist.shared.listentogether.chat.GifSearchItem
import com.metrolist.shared.listentogether.chat.RoomPowerUps
import com.metrolist.shared.ui.icons.MetrolistIcons
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

@Composable
fun RoomChatToggleBar(
    chatSelected: Boolean,
    unreadCount: Int,
    onSelectRoom: () -> Unit,
    onSelectChat: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(50))
                .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        TogglePill(
            selected = !chatSelected,
            label = stringResource(Res.string.metroroom_chat_tab_room),
            badgeCount = 0,
            onClick = onSelectRoom,
            modifier = Modifier.weight(1f),
        )
        TogglePill(
            selected = chatSelected,
            label = stringResource(Res.string.metroroom_chat_tab),
            badgeCount = unreadCount,
            onClick = onSelectChat,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun TogglePill(
    selected: Boolean,
    label: String,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow
    val fg = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        modifier = modifier.clip(RoundedCornerShape(50)).clickable(onClick = onClick),
        color = bg,
        shape = RoundedCornerShape(50),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                color = fg,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            )
            if (badgeCount > 0 && !selected) {
                Spacer(Modifier.width(6.dp))
                Badge(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Text(if (badgeCount > 99) "99+" else badgeCount.toString())
                }
            }
        }
    }
}

@Composable
fun ListenTogetherChatPanel(
    chatController: ChatController,
    currentUserId: String,
    isHost: Boolean,
    currentTrackId: String?,
    currentTrackTitle: String?,
    currentTrackPositionMs: Long,
    bottomInset: Dp,
    memberCount: Int = 1,
    onVoteSkipPassed: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val chatState by chatController.state.collectAsState()
    val listState = rememberLazyListState()
    var inputText by remember { mutableStateOf("") }
    var replyTarget by remember { mutableStateOf<ChatMessage?>(null) }
    var showEmojiPicker by remember { mutableStateOf(false) }
    var pickerTab by remember { mutableStateOf(0) } // 0 = Emoji, 1 = GIFs, 2 = Stickers
    var reactingMessageId by remember { mutableStateOf<String?>(null) }
    var skippedTrackId by remember { mutableStateOf<String?>(null) }

    val derived =
        remember(chatState.messages, currentTrackId, memberCount) {
            RoomPowerUps.derive(chatState.messages, currentTrackId, memberCount)
        }
    val visibleMessages = derived.visibleMessages
    val hasVotedSkip = currentUserId in derived.voteSkipUserIds
    val skipVoteCount = derived.voteSkipUserIds.size
    val skipVotesNeeded = derived.votesNeeded
    val approvalChoice = derived.userApprovalChoice(currentUserId)
    val approveCount = derived.approveUserIds.size
    val denyCount = derived.denyUserIds.size
    val approvalStatus = derived.approvalStatus

    LaunchedEffect(currentTrackId, skipVoteCount, skipVotesNeeded, isHost) {
        val trackId = currentTrackId.orEmpty()
        if (trackId.isNotBlank() && skipVoteCount >= skipVotesNeeded && skippedTrackId != trackId) {
            skippedTrackId = trackId
            if (isHost) {
                onVoteSkipPassed()
            }
        }
    }

    val canSend = chatState.chatEnabled || isHost
    val isMuted = chatState.isUserMuted(currentUserId) && !isHost
    val inputBlocked = !canSend || isMuted

    val pickMedia =
        rememberChatMediaPicker { picked ->
            if (picked != null) {
                chatController.uploadAndSendMedia(
                    bytes = picked.bytes,
                    mimeType = picked.mimeType,
                    caption = inputText,
                    replyToId = replyTarget?.messageId.orEmpty(),
                )
                inputText = ""
                replyTarget = null
            }
        }

    LaunchedEffect(visibleMessages.size) {
        if (visibleMessages.isNotEmpty()) {
            listState.animateScrollToItem(visibleMessages.lastIndex)
        }
    }

    val messageLookup = remember(visibleMessages) { visibleMessages.associateBy(ChatMessage::messageId) }

    Column(
        modifier = modifier.fillMaxSize().imePadding(),
    ) {
        // Subtle ephemeral privacy & host chat toggle strip.
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(Res.string.metroroom_chat_wipe_notice),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (isHost) {
                TextButton(
                    onClick = { chatController.setChatEnabled(!chatState.chatEnabled) },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                ) {
                    Text(
                        text =
                            if (chatState.chatEnabled) {
                                stringResource(Res.string.metroroom_chat_toggle_off)
                            } else {
                                stringResource(Res.string.metroroom_chat_toggle_on)
                            },
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        }

        // Distinct track voting controls (Skip Vote vs Approval Vote) + quick reactions.
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (!currentTrackId.isNullOrBlank()) {
                // 1. SKIP VOTE (amber/cyan toggle with undo).
                Surface(
                    shape = RoundedCornerShape(50),
                    color =
                        if (hasVotedSkip) {
                            Color(0xFF92400E).copy(alpha = 0.85f)
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                    modifier =
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(enabled = !inputBlocked) {
                                chatController.sendText(
                                    text =
                                        if (hasVotedSkip) {
                                            RoomPowerUps.unvoteSkipMarker(currentTrackId)
                                        } else {
                                            RoomPowerUps.voteSkipMarker(currentTrackId)
                                        },
                                )
                            },
                ) {
                    Text(
                        text =
                            if (hasVotedSkip) {
                                "⏭ Voted Skip $skipVoteCount/$skipVotesNeeded"
                            } else {
                                "⏭ Skip $skipVoteCount/$skipVotesNeeded"
                            },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (hasVotedSkip) Color(0xFFFEF3C7) else MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    )
                }

                // 2. APPROVAL VOTE (distinct Approve / Deny pill + status).
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 3.dp),
                    ) {
                        val approveSelected = approvalChoice == RoomPowerUps.ApprovalChoice.APPROVE
                        val denySelected = approvalChoice == RoomPowerUps.ApprovalChoice.DENY
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (approveSelected) Color(0xFF065F46) else Color.Transparent,
                            modifier =
                                Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable(enabled = !inputBlocked) {
                                        chatController.sendText(
                                            text =
                                                if (approveSelected) {
                                                    RoomPowerUps.clearApprovalVoteMarker(currentTrackId)
                                                } else {
                                                    RoomPowerUps.approveMarker(currentTrackId)
                                                },
                                        )
                                    },
                        ) {
                            Text(
                                text = "👍 $approveCount",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (approveSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (approveSelected) Color(0xFFD1FAE5) else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (denySelected) Color(0xFF9F1239) else Color.Transparent,
                            modifier =
                                Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable(enabled = !inputBlocked) {
                                        chatController.sendText(
                                            text =
                                                if (denySelected) {
                                                    RoomPowerUps.clearApprovalVoteMarker(currentTrackId)
                                                } else {
                                                    RoomPowerUps.denyMarker(currentTrackId)
                                                },
                                        )
                                    },
                        ) {
                            Text(
                                text = "👎 $denyCount",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (denySelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (denySelected) Color(0xFFFFE4E6) else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
            EmojiCatalog.quickReactions.forEach { emoji ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier =
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { chatController.sendFloatingReaction(emoji, currentTrackId.orEmpty()) },
                ) {
                    Text(
                        text = emoji,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
        if (!currentTrackId.isNullOrBlank() && (approveCount > 0 || denyCount > 0 || skipVoteCount > 0)) {
            val statusText =
                when {
                    skipVoteCount >= skipVotesNeeded -> "Skip vote passed — jumping to next track"
                    approvalStatus == RoomPowerUps.ApprovalStatus.APPROVED -> "Track approved by room ($approveCount/$skipVotesNeeded)"
                    approvalStatus == RoomPowerUps.ApprovalStatus.DENIED -> "Track flagged by room ($denyCount/$skipVotesNeeded)"
                    else -> "Votes: Skip $skipVoteCount/$skipVotesNeeded · Approve $approveCount · Deny $denyCount"
                }
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
            )
        }

        if (chatState.uploadingMedia) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp))
            Text(
                text = stringResource(Res.string.metroroom_chat_uploading),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
            )
        }
        if (chatState.uploadError != null) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(Res.string.metroroom_chat_upload_error),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                )
                IconButton(onClick = chatController::clearUploadError, modifier = Modifier.size(24.dp)) {
                    Icon(MetrolistIcons.Outlined.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }

        // Pinned message banner.
        AnimatedVisibility(visible = derived.pinnedMessage != null, enter = fadeIn(), exit = fadeOut()) {
            derived.pinnedMessage?.let { pinned ->
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(text = "📌", fontSize = 14.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Pinned · ${pinned.username}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                            Text(
                                text = pinned.text.ifBlank { pinned.mediaKind.ifBlank { "Message" } },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (isHost || pinned.userId == currentUserId) {
                            IconButton(
                                onClick = { chatController.sendText(text = RoomPowerUps.unpinMarker()) },
                                modifier = Modifier.size(26.dp),
                            ) {
                                Icon(
                                    MetrolistIcons.Outlined.Close,
                                    contentDescription = "Unpin",
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Message feed.
        if (visibleMessages.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(Res.string.metroroom_chat_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(visibleMessages, key = ChatMessage::messageId) { msg ->
                    val isPinned = derived.pinnedMessage?.messageId == msg.messageId
                    ChatMessageBubble(
                        message = msg,
                        replyPreview = messageLookup[msg.replyToId],
                        isMine = msg.userId == currentUserId,
                        isHost = isHost,
                        isPinned = isPinned,
                        isSenderMuted = chatState.isUserMuted(msg.userId),
                        currentUserId = currentUserId,
                        mediaUrlResolver = chatController::resolveMediaUrl,
                        onReply = { replyTarget = msg },
                        onPin = {
                            val marker = if (isPinned) RoomPowerUps.unpinMarker() else RoomPowerUps.pinMarker(msg.messageId)
                            chatController.sendText(text = marker)
                        },
                        onReact = { emoji -> chatController.toggleReaction(msg.messageId, emoji, currentUserId) },
                        onOpenReactionPicker = { reactingMessageId = msg.messageId },
                        onDelete = { chatController.deleteMessage(msg.messageId) },
                        onToggleMute = { chatController.setUserMuted(msg.userId, !chatState.isUserMuted(msg.userId)) },
                    )
                }
            }
        }

        // Moderation status banners.
        if (!chatState.chatEnabled && !isHost) {
            StatusBanner(stringResource(Res.string.metroroom_chat_disabled_banner))
        } else if (isMuted) {
            StatusBanner(stringResource(Res.string.metroroom_chat_muted_banner))
        }

        // Reply preview bar.
        AnimatedVisibility(visible = replyTarget != null, enter = fadeIn(), exit = fadeOut()) {
            replyTarget?.let { target ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = target.username,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = target.text.ifBlank { target.mediaKind },
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(onClick = { replyTarget = null }, modifier = Modifier.size(28.dp)) {
                            Icon(MetrolistIcons.Outlined.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // Discord-style unified drawer: Emoji | GIFs | Stickers.
        AnimatedVisibility(visible = showEmojiPicker) {
            ExpressionPickerDrawer(
                selectedTab = if (reactingMessageId != null) 0 else pickerTab,
                onSelectTab = {
                    reactingMessageId = null
                    pickerTab = it
                },
                gifsEnabled = chatState.gifsEnabled,
                searchGifs = chatController::searchGifs,
                searchStickers = chatController::searchStickers,
                onSelectEmoji = { emoji ->
                    val target = reactingMessageId
                    if (target != null) {
                        chatController.toggleReaction(target, emoji, currentUserId)
                        reactingMessageId = null
                        showEmojiPicker = false
                    } else {
                        inputText += emoji
                    }
                },
                onSelectGif = { gif ->
                    chatController.sendGif(gif, replyTarget?.messageId.orEmpty())
                    replyTarget = null
                    showEmojiPicker = false
                },
                onSelectKlipySticker = { sticker ->
                    chatController.sendKlipySticker(sticker, replyTarget?.messageId.orEmpty())
                    replyTarget = null
                    showEmojiPicker = false
                },
                onSelectBuiltInSticker = { sticker ->
                    chatController.sendBuiltInSticker(
                        EmojiCatalog.formatBuiltInStickerToken(sticker.id),
                        replyTarget?.messageId.orEmpty(),
                    )
                    replyTarget = null
                    showEmojiPicker = false
                },
                onClose = {
                    showEmojiPicker = false
                    reactingMessageId = null
                },
            )
        }

        // Composer bar.
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(28.dp),
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 12.dp + bottomInset),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = {
                        reactingMessageId = null
                        if (showEmojiPicker && pickerTab == 0) {
                            showEmojiPicker = false
                        } else {
                            pickerTab = 0
                            showEmojiPicker = true
                        }
                    },
                    enabled = !inputBlocked,
                    modifier = Modifier.size(36.dp),
                ) {
                    Text("😊", fontSize = 18.sp)
                }
                TextButton(
                    onClick = {
                        reactingMessageId = null
                        if (showEmojiPicker && pickerTab == 1) {
                            showEmojiPicker = false
                        } else {
                            pickerTab = 1
                            showEmojiPicker = true
                        }
                    },
                    enabled = !inputBlocked,
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                ) {
                    Text(
                        stringResource(Res.string.metroroom_chat_gif_label),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                IconButton(
                    onClick = {
                        reactingMessageId = null
                        if (showEmojiPicker && pickerTab == 2) {
                            showEmojiPicker = false
                        } else {
                            pickerTab = 2
                            showEmojiPicker = true
                        }
                    },
                    enabled = !inputBlocked,
                    modifier = Modifier.size(34.dp),
                ) {
                    Text("✨", fontSize = 16.sp)
                }
                if (chatState.mediaSupported) {
                    IconButton(
                        onClick = pickMedia,
                        enabled = !inputBlocked && !chatState.uploadingMedia,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(MetrolistIcons.Outlined.Image, contentDescription = null, modifier = Modifier.size(20.dp))
                    }
                }
                if (!currentTrackId.isNullOrBlank()) {
                    IconButton(
                        onClick = {
                            chatController.sendText(
                                text = inputText,
                                replyToId = replyTarget?.messageId.orEmpty(),
                                trackId = currentTrackId,
                                trackTitle = currentTrackTitle.orEmpty(),
                                trackPositionMs = currentTrackPositionMs,
                            )
                            inputText = ""
                            replyTarget = null
                        },
                        enabled = !inputBlocked,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            MetrolistIcons.Outlined.MusicNote,
                            contentDescription = stringResource(Res.string.metroroom_chat_share_timestamp),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Box(modifier = Modifier.weight(1f).padding(horizontal = 6.dp, vertical = 8.dp)) {
                    if (inputText.isEmpty()) {
                        Text(
                            text = stringResource(Res.string.metroroom_chat_input_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    BasicTextField(
                        value = inputText,
                        onValueChange = { if (it.length <= 500) inputText = it },
                        enabled = !inputBlocked,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        maxLines = 4,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions =
                            KeyboardActions(
                                onSend = {
                                    if (inputText.isNotBlank() && !inputBlocked) {
                                        chatController.sendText(inputText, replyTarget?.messageId.orEmpty())
                                        inputText = ""
                                        replyTarget = null
                                        showEmojiPicker = false
                                    }
                                },
                            ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                IconButton(
                    onClick = {
                        chatController.sendText(inputText, replyTarget?.messageId.orEmpty())
                        inputText = ""
                        replyTarget = null
                        showEmojiPicker = false
                    },
                    enabled = inputText.isNotBlank() && !inputBlocked,
                    shapes = IconButtonDefaults.shapes(),
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        MetrolistIcons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = stringResource(Res.string.metroroom_chat_send),
                    )
                }
            }
        }
    }

    // Keep reaction picker synchronized with inline emoji drawer.
    LaunchedEffect(reactingMessageId) {
        if (reactingMessageId != null) {
            pickerTab = 0
            showEmojiPicker = true
        }
    }
}

@Composable
private fun StatusBanner(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun ChatMessageBubble(
    message: ChatMessage,
    replyPreview: ChatMessage?,
    isMine: Boolean,
    isHost: Boolean,
    isPinned: Boolean = false,
    isSenderMuted: Boolean,
    currentUserId: String,
    mediaUrlResolver: (String) -> String,
    onReply: () -> Unit,
    onPin: () -> Unit = {},
    onReact: (String) -> Unit,
    onOpenReactionPicker: () -> Unit,
    onDelete: () -> Unit,
    onToggleMute: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val alignment = if (isMine) Alignment.End else Alignment.Start
    val builtInSticker = remember(message.text, message.deleted) {
        if (message.deleted) null else EmojiCatalog.parseBuiltInSticker(message.text)
    }
    val isStickerBubble = builtInSticker != null || (!message.deleted && message.mediaKind == "sticker")
    val bubbleColor =
        when {
            isStickerBubble -> Color.Transparent
            message.deleted -> MaterialTheme.colorScheme.surfaceContainerLow
            isMine -> MaterialTheme.colorScheme.primaryContainer
            else -> MaterialTheme.colorScheme.surfaceContainerHigh
        }
    val textColor =
        when {
            message.deleted -> MaterialTheme.colorScheme.onSurfaceVariant
            isMine -> MaterialTheme.colorScheme.onPrimaryContainer
            else -> MaterialTheme.colorScheme.onSurface
        }

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = alignment) {
        Box {
            Surface(
                color = bubbleColor,
                shape =
                    RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = if (isMine) 18.dp else 4.dp,
                        bottomEnd = if (isMine) 4.dp else 18.dp,
                    ),
                modifier =
                    Modifier
                        .widthIn(max = 310.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .combinedClickable(
                            onClick = { if (!message.deleted) menuOpen = true },
                            onLongClick = { if (!message.deleted) menuOpen = true },
                        ),
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    if (!isMine && message.username.isNotBlank()) {
                        Text(
                            text = message.username,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    if (replyPreview != null && !message.deleted) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        ) {
                            Text(
                                text = "${replyPreview.username}: ${replyPreview.text.ifBlank { replyPreview.mediaKind }}",
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                    if (message.deleted) {
                        Text(
                            text = stringResource(Res.string.metroroom_chat_deleted),
                            style = MaterialTheme.typography.bodySmall,
                            fontStyle = FontStyle.Italic,
                            color = textColor,
                        )
                    } else if (builtInSticker != null) {
                        Column(
                            horizontalAlignment = if (isMine) Alignment.End else Alignment.Start,
                            modifier = Modifier.padding(vertical = 2.dp),
                        ) {
                            Text(
                                text = builtInSticker.emoji,
                                fontSize = 64.sp,
                                modifier = Modifier.padding(horizontal = 4.dp),
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(50),
                            ) {
                                Text(
                                    text = builtInSticker.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                                )
                            }
                        }
                    } else {
                        if (message.hasTrackStamp) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.padding(bottom = if (message.text.isNotBlank()) 4.dp else 0.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        MetrolistIcons.Outlined.MusicNote,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                    Text(
                                        text = "${message.trackTitle} • ${formatTimestamp(message.trackPositionMs)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                        if (message.hasMedia) {
                            val targetUrl =
                                if (message.gifUrl.isNotBlank()) {
                                    message.gifUrl
                                } else {
                                    mediaUrlResolver(message.mediaUrl)
                                }
                            if (message.mediaKind == "video" || message.mediaKind == "audio") {
                                Row(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                            .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        if (message.mediaKind == "audio") MetrolistIcons.Outlined.MusicNote else MetrolistIcons.Outlined.PlayArrow,
                                        contentDescription = null,
                                    )
                                    Text(
                                        text =
                                            if (message.mediaKind == "audio") {
                                                stringResource(Res.string.metroroom_chat_media_audio)
                                            } else {
                                                stringResource(Res.string.metroroom_chat_media_video)
                                            },
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            } else if (targetUrl.isNotBlank()) {
                                val ratio =
                                    if (message.mediaWidth > 0 && message.mediaHeight > 0) {
                                        (message.mediaWidth.toFloat() / message.mediaHeight.toFloat()).coerceIn(0.6f, 2.2f)
                                    } else {
                                        1.33f
                                    }
                                val context = LocalPlatformContext.current
                                // Memory-only caching for ephemeral room media so files don't linger on disk.
                                val request =
                                    remember(targetUrl, message.gifUrl.isBlank()) {
                                        ImageRequest
                                            .Builder(context)
                                            .data(targetUrl)
                                            .apply {
                                                if (message.gifUrl.isBlank()) {
                                                    diskCachePolicy(CachePolicy.DISABLED)
                                                }
                                            }.build()
                                    }
                                AsyncImage(
                                    model = request,
                                    contentDescription = message.mediaKind,
                                    contentScale = if (message.mediaKind == "sticker") ContentScale.Fit else ContentScale.Crop,
                                    modifier =
                                        if (message.mediaKind == "sticker") {
                                            Modifier.size(148.dp)
                                        } else {
                                            Modifier
                                                .fillMaxWidth()
                                                .aspectRatio(ratio)
                                                .heightIn(max = 220.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                        },
                                )
                            }
                            if (message.text.isNotBlank()) Spacer(Modifier.height(4.dp))
                        }
                        if (message.text.isNotBlank()) {
                            Text(
                                text = message.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = textColor,
                            )
                        }
                    }
                }
            }

            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    EmojiCatalog.quickReactions.forEach { emoji ->
                        Text(
                            text = emoji,
                            fontSize = 18.sp,
                            modifier =
                                Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        onReact(emoji)
                                        menuOpen = false
                                    }.padding(4.dp),
                        )
                    }
                    Text(
                        text = "+",
                        style = MaterialTheme.typography.titleMedium,
                        modifier =
                            Modifier
                                .clip(CircleShape)
                                .clickable {
                                    menuOpen = false
                                    onOpenReactionPicker()
                                }.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
                DropdownMenuItem(
                    text = { Text(stringResource(Res.string.metroroom_chat_reply)) },
                    onClick = {
                        menuOpen = false
                        onReply()
                    },
                )
                DropdownMenuItem(
                    text = { Text(if (isPinned) "Unpin message" else "Pin message") },
                    onClick = {
                        menuOpen = false
                        onPin()
                    },
                )
                if (isMine || isHost) {
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.remove)) },
                        leadingIcon = { Icon(MetrolistIcons.Outlined.Delete, contentDescription = null) },
                        onClick = {
                            menuOpen = false
                            onDelete()
                        },
                    )
                }
                if (isHost && !isMine && message.userId.isNotBlank()) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                if (isSenderMuted) {
                                    stringResource(Res.string.metroroom_chat_unmute_user)
                                } else {
                                    stringResource(Res.string.metroroom_chat_mute_user)
                                },
                            )
                        },
                        leadingIcon = { Icon(MetrolistIcons.AutoMirrored.Outlined.VolumeOff, contentDescription = null) },
                        onClick = {
                            menuOpen = false
                            onToggleMute()
                        },
                    )
                }
            }
        }

        if (message.reactions.isNotEmpty() && !message.deleted) {
            Row(
                modifier = Modifier.padding(top = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                message.reactions.forEach { reaction ->
                    val reactedByMe = currentUserId in reaction.userIds
                    Surface(
                        color = if (reactedByMe) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.clip(RoundedCornerShape(50)).clickable { onReact(reaction.emoji) },
                    ) {
                        Text(
                            text = "${reaction.emoji} ${reaction.userIds.size}",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpressionPickerDrawer(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    gifsEnabled: Boolean,
    searchGifs: suspend (String) -> List<GifSearchItem>,
    searchStickers: suspend (String) -> List<GifSearchItem>,
    onSelectEmoji: (String) -> Unit,
    onSelectGif: (GifSearchItem) -> Unit,
    onSelectKlipySticker: (GifSearchItem) -> Unit,
    onSelectBuiltInSticker: (StickerPackItem) -> Unit,
    onClose: () -> Unit,
) {
    var selectedCategory by remember { mutableStateOf(0) }
    var searchQuery by remember(selectedTab) { mutableStateOf("") }
    var remoteResults by remember(selectedTab) { mutableStateOf<List<GifSearchItem>>(emptyList()) }
    var loading by remember(selectedTab) { mutableStateOf(false) }

    LaunchedEffect(selectedTab, searchQuery, gifsEnabled) {
        if (!gifsEnabled || selectedTab == 0) {
            remoteResults = emptyList()
            loading = false
            return@LaunchedEffect
        }
        loading = true
        if (searchQuery.isNotBlank()) delay(280)
        remoteResults = if (selectedTab == 1) searchGifs(searchQuery) else searchStickers(searchQuery)
        loading = false
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        modifier = Modifier.fillMaxWidth().height(265.dp),
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = selectedTab == 0,
                        onClick = { onSelectTab(0) },
                        label = { Text(stringResource(Res.string.metroroom_chat_tab_emoji), style = MaterialTheme.typography.labelSmall) },
                    )
                    FilterChip(
                        selected = selectedTab == 1,
                        onClick = { onSelectTab(1) },
                        label = { Text(stringResource(Res.string.metroroom_chat_tab_gifs), style = MaterialTheme.typography.labelSmall) },
                    )
                    FilterChip(
                        selected = selectedTab == 2,
                        onClick = { onSelectTab(2) },
                        label = { Text(stringResource(Res.string.metroroom_chat_tab_stickers), style = MaterialTheme.typography.labelSmall) },
                    )
                }
                IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                    Icon(MetrolistIcons.Outlined.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }

            when (selectedTab) {
                0 -> {
                    val (_, emojis) = EmojiCatalog.categories[selectedCategory]
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(bottom = 4.dp)) {
                        EmojiCatalog.categories.forEachIndexed { idx, (label, _) ->
                            FilterChip(
                                selected = idx == selectedCategory,
                                onClick = { selectedCategory = idx },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            )
                        }
                    }
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 40.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(emojis) { emoji ->
                            Box(
                                modifier =
                                    Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .clickable { onSelectEmoji(emoji) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(emoji, fontSize = 22.sp)
                            }
                        }
                    }
                }

                1 -> {
                    if (!gifsEnabled) {
                        Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = stringResource(Res.string.metroroom_chat_gifs_unconfigured),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text(stringResource(Res.string.metroroom_chat_gif_search_hint)) },
                            leadingIcon = { Icon(MetrolistIcons.Outlined.Search, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                        )
                        if (loading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            items(remoteResults, key = { it.id.ifBlank { it.url } }) { gif ->
                                AsyncImage(
                                    model = gif.previewUrl,
                                    contentDescription = gif.title,
                                    contentScale = ContentScale.Crop,
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(1.4f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onSelectGif(gif) },
                                )
                            }
                        }
                    }
                }

                else -> {
                    if (gifsEnabled) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text(stringResource(Res.string.metroroom_chat_stickers_search_hint)) },
                            leadingIcon = { Icon(MetrolistIcons.Outlined.Search, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                        )
                        if (loading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 76.dp),
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        items(EmojiCatalog.builtInStickers, key = { "builtin_${it.id}" }) { sticker ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(14.dp),
                                modifier =
                                    Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onSelectBuiltInSticker(sticker) },
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                ) {
                                    Text(sticker.emoji, fontSize = 30.sp)
                                    Text(
                                        text = sticker.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                        items(remoteResults, key = { "klipy_${it.id.ifBlank { it.url }}" }) { sticker ->
                            AsyncImage(
                                model = sticker.previewUrl,
                                contentDescription = sticker.title,
                                contentScale = ContentScale.Fit,
                                modifier =
                                    Modifier
                                        .size(76.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onSelectKlipySticker(sticker) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FloatingReactionsOverlay(
    reactions: List<FloatingReactionItem>,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        reactions.forEachIndexed { index, item ->
            FloatingEmojiBubble(
                item = item,
                laneOffset = ((index % 5) - 2) * 36,
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 28.dp, bottom = 96.dp),
            )
        }
    }
}

@Composable
private fun FloatingEmojiBubble(
    item: FloatingReactionItem,
    laneOffset: Int,
    modifier: Modifier = Modifier,
) {
    val progress = remember(item.id) { Animatable(0f) }
    LaunchedEffect(item.id) {
        progress.animateTo(1f, animationSpec = tween(durationMillis = 2_400, easing = FastOutSlowInEasing))
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier =
            modifier
                .offset {
                    IntOffset(
                        x = laneOffset,
                        y = (-progress.value * 260f).roundToInt(),
                    )
                }.alpha((1f - progress.value).coerceIn(0f, 1f)),
    ) {
        Text(text = item.emoji, fontSize = 30.sp)
        if (item.username.isNotBlank()) {
            Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f), shape = RoundedCornerShape(50)) {
                Text(
                    text = item.username,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                )
            }
        }
    }
}

private fun formatTimestamp(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return "$min:${sec.toString().padStart(2, '0')}"
}
