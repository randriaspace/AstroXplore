package com.snovibox.astroxplore.features.groups.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snovibox.astroxplore.core.ui.avatars.ScientistAvatarImage
import com.snovibox.astroxplore.core.ui.avatars.ScientistFacePack
import com.snovibox.astroxplore.features.groups.model.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClubManagementSheet(
    group: GroupModel,
    members: List<GroupMemberModel>,
    pendingRequests: List<GroupJoinRequestModel>,
    kpiStats: GroupKpiModel?,
    currentUserRole: String,
    currentUserId: String?,
    isOnline: Boolean,
    userAvatarId: String = "sagan",
    onDismiss: () -> Unit,
    onApproveJoinRequest: (String, String) -> Unit,
    onDeclineJoinRequest: (String) -> Unit,
    onPromoteMember: (String) -> Unit,
    onDemoteMember: (String) -> Unit,
    onKickMember: (String) -> Unit,
    onEditGroupClick: () -> Unit,
    onLeaveGroup: () -> Unit,
    onDissolveGroup: () -> Unit,
    onShareInvite: () -> Unit,
    onCopyInviteCode: () -> Unit,
    onClubPatchClick: () -> Unit = {},
    onUserAvatarClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isAdmin = currentUserRole == "admin" || group.ownerId == currentUserId || group.ownerId.startsWith("local_")
    val clubAvatar = remember(group.focusArea) {
        com.snovibox.astroxplore.features.groups.model.AstroClubIconRepository.parseClubAvatar(group.focusArea)
    }

    var selectedSection by remember { mutableIntStateOf(0) } // 0: Roster & Requests, 1: KPIs & Settings

    val safeMembers = remember(members) {
        val seen = mutableSetOf<String>()
        members.filter { member ->
            val key = member.userId.ifBlank { member.id ?: "" }
            if (key.isNotBlank()) seen.add(key)
            else seen.add(member.hashCode().toString())
        }
    }

    val safeRequests = remember(pendingRequests) {
        val seen = mutableSetOf<String>()
        pendingRequests.filter { req ->
            val key = req.id ?: req.userId
            if (key.isNotBlank()) seen.add(key) else false
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        modifier = modifier
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            val contentHeight = maxHeight * 0.88f
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(contentHeight)
            ) {
                // Sheet Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AstroClubAvatarBadge(
                            avatar = clubAvatar,
                            size = 46.dp,
                            showEditBadge = isAdmin,
                            onClick = if (isAdmin) onClubPatchClick else null
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = group.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Club Cockpit & Administration",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Navigation Toggle: Members & Requests vs Analytics & Settings
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = selectedSection == 0,
                        onClick = { selectedSection = 0 },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.People, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (safeRequests.isNotEmpty() && isAdmin) "Members (${safeMembers.size}) • ${safeRequests.size} req"
                                else "Members (${safeMembers.size})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    SegmentedButton(
                        selected = selectedSection == 1,
                        onClick = { selectedSection = 1 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Analytics & Settings",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Section Content
                if (selectedSection == 0) {
                    // Section 0: Members, Invite Code & Pending Requests
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(bottom = 32.dp)
                    ) {
                    // Invite Code Banner
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Club Invite Code", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                        Text("Share with astronomers to join", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    FilledTonalButton(
                                        onClick = onShareInvite,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Share", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = group.displayId,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 16.sp,
                                            color = MaterialTheme.colorScheme.primary,
                                            letterSpacing = 1.sp
                                        )

                                        TextButton(onClick = onCopyInviteCode) {
                                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Copy Code", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Pending Requests (if any and admin)
                    if (isAdmin && safeRequests.isNotEmpty()) {
                        item {
                            Text(
                                text = "Pending Join Requests (${safeRequests.size})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }

                        items(safeRequests, key = { it.id ?: it.userId }) { request ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = request.userName ?: "Scholar ${request.userId.take(6)}",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Text(
                                            text = "Requested to join",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        IconButton(
                                            onClick = { onDeclineJoinRequest(request.id ?: "") },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(Icons.Default.Close, contentDescription = "Decline", tint = MaterialTheme.colorScheme.error)
                                        }

                                        FilledTonalIconButton(
                                            onClick = { onApproveJoinRequest(request.id ?: "", request.userId) },
                                            modifier = Modifier.size(36.dp),
                                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                                containerColor = MaterialTheme.colorScheme.primary
                                            )
                                        ) {
                                            Icon(Icons.Default.Check, contentDescription = "Approve", tint = MaterialTheme.colorScheme.onPrimary)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Member Directory
                    item {
                        Text(
                            text = "Member Roster (${safeMembers.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    items(safeMembers, key = { it.userId.ifBlank { it.id ?: it.hashCode().toString() } }) { member ->
                        val isOwner = member.userId == group.ownerId
                        val isSelf = member.userId == currentUserId

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val memberAvatarId = if (isSelf) {
                                        userAvatarId
                                    } else {
                                        val idx = kotlin.math.abs(member.userId.hashCode()) % ScientistFacePack.avatars.size
                                        ScientistFacePack.avatars[idx].id
                                    }
                                    ScientistAvatarImage(
                                        avatarId = memberAvatarId,
                                        size = 38.dp,
                                        onClick = if (isSelf) onUserAvatarClick else null
                                    )

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = member.userName ?: "Scholar ${member.userId.take(6)}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (isSelf) {
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    "(You)",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = when {
                                                isOwner -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                                member.role == "admin" -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)
                                                else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                            }
                                        ) {
                                            Text(
                                                text = when {
                                                    isOwner -> "Founder"
                                                    member.role == "admin" -> "Admin"
                                                    else -> "Member"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = when {
                                                    isOwner -> MaterialTheme.colorScheme.primary
                                                    member.role == "admin" -> MaterialTheme.colorScheme.tertiary
                                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }

                                // Admin moderation actions (promote, demote, kick)
                                if (isAdmin && !isSelf && !isOwner) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        if (member.role == "member") {
                                            TextButton(
                                                onClick = { onPromoteMember(member.userId) },
                                                contentPadding = PaddingValues(horizontal = 8.dp)
                                            ) {
                                                Text("Make Admin", fontSize = 11.sp)
                                            }
                                        } else {
                                            TextButton(
                                                onClick = { onDemoteMember(member.userId) },
                                                contentPadding = PaddingValues(horizontal = 8.dp)
                                            ) {
                                                Text("Demote", fontSize = 11.sp)
                                            }
                                        }

                                        IconButton(
                                            onClick = { onKickMember(member.userId) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.RemoveCircleOutline,
                                                contentDescription = "Remove",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Section 1: Analytics, Club Metadata & Settings
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {
                    val metrics = kpiStats ?: GroupKpiModel(
                        totalPapers = 4,
                        totalVotes = 18,
                        totalPresentations = 3,
                        totalMembers = members.size,
                        totalReviews = 3
                    )

                    // Streak & Participation Score Banner
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(50.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${metrics.participationScore}%",
                                            color = Color.White,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 15.sp
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text("Consensus Engagement", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                    Text("Active participation across discussions and consensus voting.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                            }
                        }
                    }

                    // Key Metric Grid
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Papers Curated", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("${metrics.totalPapers}", fontWeight = FontWeight.Black, style = MaterialTheme.typography.headlineSmall)
                                }
                            }
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Votes Cast", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("${metrics.totalVotes}", fontWeight = FontWeight.Black, style = MaterialTheme.typography.headlineSmall)
                                }
                            }
                        }
                    }

                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Meeting Streak", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("${metrics.meetingStreak} Weeks", fontWeight = FontWeight.Black, style = MaterialTheme.typography.headlineSmall)
                                }
                            }
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Seminars Held", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("${metrics.totalPresentations}", fontWeight = FontWeight.Black, style = MaterialTheme.typography.headlineSmall)
                                }
                            }
                        }
                    }

                    // Administrative Controls
                    if (isAdmin) {
                        item {
                            Text("Club Administration", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }

                        item {
                            val clubAvatar = remember(group.focusArea) {
                                com.snovibox.astroxplore.features.groups.model.AstroClubIconRepository.parseClubAvatar(group.focusArea)
                            }
                            Card(
                                onClick = onClubPatchClick,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        AstroClubAvatarBadge(
                                            avatar = clubAvatar,
                                            size = 44.dp
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text("Journal Club Avatar", fontWeight = FontWeight.Bold)
                                            Text(
                                                "${clubAvatar.displayName} • ${com.snovibox.astroxplore.features.groups.model.AstroClubIconRepository.getColorName(clubAvatar.bgHex)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    FilledTonalButton(
                                        onClick = onClubPatchClick,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("Customize", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }

                        item {
                            Card(
                                onClick = onEditGroupClick,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text("Edit Club Metadata", fontWeight = FontWeight.Bold)
                                            Text("Update cadence, focus area & location", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    // Leave or Dissolve Club
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        if (group.ownerId == currentUserId || group.ownerId.startsWith("local_")) {
                            OutlinedButton(
                                onClick = onDissolveGroup,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Dissolve Journal Club", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            OutlinedButton(
                                onClick = onLeaveGroup,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Leave Journal Club", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
}
