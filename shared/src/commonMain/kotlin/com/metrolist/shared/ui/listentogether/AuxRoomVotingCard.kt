package com.metrolist.shared.ui.listentogether

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.listentogether.chat.RoomPowerUps

/**
 * Clean minimal dual-voting panel for Rooms:
 *  - Skip Vote (majority progress bar + toggle button)
 *  - Approval Vote (distinct Approve / Reject buttons + status)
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
    val votedSkip = currentUserId in derived.voteSkipUserIds
    val skipCount = derived.voteSkipUserIds.size
    val needed = derived.votesNeeded.coerceAtLeast(1)
    val skipProgress = (skipCount.toFloat() / needed).coerceIn(0f, 1f)

    val approvalChoice = derived.userApprovalChoice(currentUserId)
    val approveCount = derived.approveUserIds.size
    val denyCount = derived.denyUserIds.size
    val statusText =
        when (derived.approvalStatus) {
            RoomPowerUps.ApprovalStatus.APPROVED -> "Approved"
            RoomPowerUps.ApprovalStatus.DENIED -> "Rejected"
            RoomPowerUps.ApprovalStatus.PENDING -> "Pending"
        }
    val statusDot =
        when (derived.approvalStatus) {
            RoomPowerUps.ApprovalStatus.APPROVED -> Color(0xFF22C55E)
            RoomPowerUps.ApprovalStatus.DENIED -> Color(0xFFEF4444)
            RoomPowerUps.ApprovalStatus.PENDING -> Color(0xFF71717A)
        }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp)),
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // 1. Skip Vote
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Skip vote", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                        Text(
                            "$skipCount of $needed to skip",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (votedSkip) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier =
                            Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                                .clickable(enabled = !inputBlocked && trackId.isNotBlank()) { onToggleSkipVote(votedSkip) },
                    ) {
                        Text(
                            text = if (votedSkip) "Remove vote" else "Vote skip",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (votedSkip) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { skipProgress },
                    modifier = Modifier.fillMaxWidth().height(2.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.outlineVariant,
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // 2. Approval Vote
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Track approval", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                        Box(Modifier.size(6.dp).clip(CircleShape).background(statusDot))
                    }
                    Text(statusText, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                val approveSelected = approvalChoice == RoomPowerUps.ApprovalChoice.APPROVE
                val denySelected = approvalChoice == RoomPowerUps.ApprovalChoice.DENY
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (approveSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier =
                        Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                            .clickable(enabled = !inputBlocked && trackId.isNotBlank()) {
                                onSetApprovalVote(
                                    if (approveSelected) RoomPowerUps.ApprovalChoice.NONE else RoomPowerUps.ApprovalChoice.APPROVE,
                                )
                            },
                ) {
                    Text(
                        text = "Approve $approveCount",
                        fontSize = 12.sp,
                        fontWeight = if (approveSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (approveSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (denySelected) Color(0xFF3F1D23) else MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier =
                        Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .border(
                                1.dp,
                                if (denySelected) Color(0xFF7F1D1D) else MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(8.dp),
                            ).clickable(enabled = !inputBlocked && trackId.isNotBlank()) {
                                onSetApprovalVote(
                                    if (denySelected) RoomPowerUps.ApprovalChoice.NONE else RoomPowerUps.ApprovalChoice.DENY,
                                )
                            },
                ) {
                    Text(
                        text = "Reject $denyCount",
                        fontSize = 12.sp,
                        fontWeight = if (denySelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (denySelected) Color(0xFFFCA5A5) else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    )
                }
            }
        }
    }
}
