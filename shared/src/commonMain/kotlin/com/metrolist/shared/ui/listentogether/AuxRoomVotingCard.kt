package com.metrolist.shared.ui.listentogether

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.listentogether.chat.RoomPowerUps

/**
 * Distinct, clear dual-voting card for Live Rooms:
 *  - **Skip Vote** (amber/slate): democratic threshold to skip the currently playing track (with undo).
 *  - **Approval Vote** (emerald/rose): distinct vote on whether this track earns room approval.
 */
@Composable
internal fun AuxRoomVotingCard(
    trackId: String,
    currentUserId: String,
    derived: RoomPowerUps.DerivedRoomState,
    inputBlocked: Boolean,
    onToggleSkipVote: (alreadyVotedSkip: Boolean) -> Unit,
    onSetApprovalVote: (RoomPowerUps.ApprovalChoice) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val votedSkip = currentUserId in derived.voteSkipUserIds
    val skipCount = derived.voteSkipUserIds.size
    val needed = derived.votesNeeded.coerceAtLeast(1)
    val skipProgress = (skipCount.toFloat() / needed).coerceIn(0f, 1f)

    val approvalChoice = derived.userApprovalChoice(currentUserId)
    val approveCount = derived.approveUserIds.size
    val denyCount = derived.denyUserIds.size
    val statusBadge =
        when (derived.approvalStatus) {
            RoomPowerUps.ApprovalStatus.APPROVED -> "Approved" to Color(0xFF10B981)
            RoomPowerUps.ApprovalStatus.DENIED -> "Needs review" to Color(0xFFF43F5E)
            RoomPowerUps.ApprovalStatus.PENDING -> "Pending" to colors.onSurfaceVariant
        }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.surfaceContainer,
        modifier =
            modifier
                .fillMaxWidth()
                .border(1.dp, colors.outlineVariant, RoundedCornerShape(18.dp)),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "// room voting",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = colors.primary,
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = statusBadge.second.copy(alpha = 0.16f),
                ) {
                    Text(
                        text = statusBadge.first,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = statusBadge.second,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                    )
                }
            }

            // 1. SKIP VOTE
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "Skip Vote",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "$skipCount of $needed votes to skip",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color =
                            if (votedSkip) {
                                Color(0xFF92400E).copy(alpha = 0.85f)
                            } else {
                                colors.surfaceContainerHighest
                            },
                        modifier =
                            Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(enabled = !inputBlocked && trackId.isNotBlank()) {
                                    onToggleSkipVote(votedSkip)
                                },
                    ) {
                        Text(
                            text = if (votedSkip) "Undo Skip" else "Vote Skip",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (votedSkip) Color(0xFFFEF3C7) else colors.onSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { skipProgress },
                    modifier = Modifier.fillMaxWidth(),
                    color = if (votedSkip) Color(0xFFF59E0B) else colors.primary,
                    trackColor = colors.outlineVariant.copy(alpha = 0.45f),
                )
            }

            // 2. APPROVAL VOTE (clearly separated from Skip Vote)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Approval Vote",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Keep this track in rotation?",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                val approveSelected = approvalChoice == RoomPowerUps.ApprovalChoice.APPROVE
                val denySelected = approvalChoice == RoomPowerUps.ApprovalChoice.DENY
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (approveSelected) Color(0xFF065F46) else colors.surfaceContainerHighest,
                    modifier =
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(enabled = !inputBlocked && trackId.isNotBlank()) {
                                onSetApprovalVote(
                                    if (approveSelected) {
                                        RoomPowerUps.ApprovalChoice.NONE
                                    } else {
                                        RoomPowerUps.ApprovalChoice.APPROVE
                                    },
                                )
                            },
                ) {
                    Text(
                        text = "👍 Approve $approveCount",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (approveSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (approveSelected) Color(0xFFD1FAE5) else colors.onSurface,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (denySelected) Color(0xFF9F1239) else colors.surfaceContainerHighest,
                    modifier =
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(enabled = !inputBlocked && trackId.isNotBlank()) {
                                onSetApprovalVote(
                                    if (denySelected) {
                                        RoomPowerUps.ApprovalChoice.NONE
                                    } else {
                                        RoomPowerUps.ApprovalChoice.DENY
                                    },
                                )
                            },
                ) {
                    Text(
                        text = "👎 $denyCount",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (denySelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (denySelected) Color(0xFFFFE4E6) else colors.onSurface,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                    )
                }
            }
        }
    }
}
