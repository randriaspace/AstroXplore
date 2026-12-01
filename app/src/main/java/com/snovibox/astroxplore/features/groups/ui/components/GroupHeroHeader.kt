package com.snovibox.astroxplore.features.groups.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snovibox.astroxplore.core.ui.avatars.ScientistAvatarImage
import com.snovibox.astroxplore.features.groups.model.GroupModel
import com.snovibox.astroxplore.features.groups.model.PresentationModel
import com.snovibox.astroxplore.features.groups.ui.SyncStatus
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun GroupHeroHeader(
    group: GroupModel?,
    currentUserRole: String,
    currentUserId: String?,
    syncStatus: SyncStatus = SyncStatus.ONLINE_SYNCED,
    nextPresentation: PresentationModel? = null,
    pendingRequestsCount: Int = 0,
    onNavigateBack: () -> Unit,
    onInviteClick: () -> Unit,
    onEditClick: () -> Unit,
    onSyncCalendarClick: () -> Unit,
    onClubPatchClick: () -> Unit = {},
    onRsvpNextPresentation: (PresentationModel) -> Unit = {},
    onRefreshClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isOwnerOrAdmin = currentUserRole == "admin" || 
            group?.ownerId == currentUserId || 
            group?.ownerId?.startsWith("local_") == true

    // Pulsing animation for the live session status indicator
    val infiniteTransition = rememberInfiniteTransition(label = "pulseTransition")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                // Top Action Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconButton(
                            onClick = onNavigateBack,
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    CircleShape
                                )
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                modifier = Modifier.size(20.dp),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // Expressive Live Connection Status Pill (M3 Color Harmonized)
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = when (syncStatus) {
                                SyncStatus.ONLINE_SYNCED -> MaterialTheme.colorScheme.surfaceContainerHigh
                                SyncStatus.SYNCING -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                                SyncStatus.OFFLINE_CACHE -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            },
                            border = BorderStroke(
                                1.dp,
                                when (syncStatus) {
                                    SyncStatus.ONLINE_SYNCED -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                    SyncStatus.SYNCING -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)
                                    SyncStatus.OFFLINE_CACHE -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                }
                            ),
                            modifier = Modifier.clickable(onClick = onRefreshClick)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(
                                            when (syncStatus) {
                                                SyncStatus.ONLINE_SYNCED -> MaterialTheme.colorScheme.primary.copy(alpha = pulseAlpha)
                                                SyncStatus.SYNCING -> MaterialTheme.colorScheme.secondary.copy(alpha = pulseAlpha)
                                                SyncStatus.OFFLINE_CACHE -> MaterialTheme.colorScheme.outline
                                            },
                                            CircleShape
                                        )
                                )
                                Text(
                                    text = when (syncStatus) {
                                        SyncStatus.ONLINE_SYNCED -> "Online Synced"
                                        SyncStatus.SYNCING -> "Syncing..."
                                        SyncStatus.OFFLINE_CACHE -> "Local Cache"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = when (syncStatus) {
                                        SyncStatus.ONLINE_SYNCED -> MaterialTheme.colorScheme.primary
                                        SyncStatus.SYNCING -> MaterialTheme.colorScheme.onSecondaryContainer
                                        SyncStatus.OFFLINE_CACHE -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onInviteClick,
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    CircleShape
                                )
                        ) {
                            Icon(
                                Icons.Default.QrCode,
                                contentDescription = "Club Invite QR",
                                modifier = Modifier.size(20.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Club Cockpit / Management Action Button
                        Box {
                            IconButton(
                                onClick = onEditClick,
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        CircleShape
                                    )
                            ) {
                                Icon(
                                    if (isOwnerOrAdmin) Icons.Default.AdminPanelSettings else Icons.Default.Groups,
                                    contentDescription = "Club Cockpit & Members",
                                    modifier = Modifier.size(20.dp),
                                    tint = if (isOwnerOrAdmin) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }

                            if (pendingRequestsCount > 0 && isOwnerOrAdmin) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .align(Alignment.TopEnd)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = pendingRequestsCount.toString(),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onError
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                val cleanFocus = AstroClubThemes.cleanFocusArea(group?.focusArea)
                val clubAvatar = remember(group?.focusArea) {
                    com.snovibox.astroxplore.features.groups.model.AstroClubIconRepository.parseClubAvatar(group?.focusArea)
                }

                // Group Identity & Focus Area
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    // Journal Club Astronomy Emblem with 1-Tap Admin Customizer
                    AstroClubAvatarBadge(
                        avatar = clubAvatar,
                        size = 56.dp,
                        showEditBadge = isOwnerOrAdmin,
                        onClick = if (isOwnerOrAdmin) onClubPatchClick else null
                    )

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = group?.name ?: "Astrophysics Journal Club",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Focus Area Badge (M3 Harmonized)
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = cleanFocus,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Member Count Badge
                            Surface(
                                onClick = onEditClick,
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.People,
                                        contentDescription = null,
                                        modifier = Modifier.size(12.dp),
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${group?.memberCount ?: 1} Members",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }

                            // Member Role Badge
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
                            ) {
                                Text(
                                    text = currentUserRole.replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Next Seminar Spotlight Banner or Recurring Schedule Pill
                if (nextPresentation != null) {
                    val formattedCountdown = remember(nextPresentation.scheduledAt) {
                        try {
                            val scheduled = LocalDateTime.parse(nextPresentation.scheduledAt)
                            val now = LocalDateTime.now()
                            val duration = java.time.Duration.between(now, scheduled)
                            when {
                                duration.isNegative -> "Seminar Live / Recent"
                                duration.toDays() > 0 -> "In ${duration.toDays()}d ${duration.toHours() % 24}h"
                                duration.toHours() > 0 -> "In ${duration.toHours()}h ${duration.toMinutes() % 60}m"
                                else -> "In ${duration.toMinutes()} mins"
                            }
                        } catch (_: Exception) {
                            nextPresentation.scheduledAt
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(18.dp)
                            ),
                        color = MaterialTheme.colorScheme.surfaceColorAtElevation(3.dp),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    // Pulsing Live Dot
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(
                                                MaterialTheme.colorScheme.primary.copy(alpha = pulseAlpha),
                                                CircleShape
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "NEXT SEMINAR SPOTLIGHT",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.primary,
                                        letterSpacing = 0.5.sp
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)
                                ) {
                                    Text(
                                        text = formattedCountdown,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = nextPresentation.paperTitle ?: "Preprint ${nextPresentation.bibcode}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Speaker: ${nextPresentation.presenterName ?: "Club Scholar"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (!nextPresentation.meetingLocation.isNullOrBlank()) {
                                    Text(
                                        text = "• ${nextPresentation.meetingLocation}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // 1-Tap RSVP Button
                                FilledTonalButton(
                                    onClick = { onRsvpNextPresentation(nextPresentation) },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = if (nextPresentation.isCheckedIn)
                                            MaterialTheme.colorScheme.primary
                                        else
                                            MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = if (nextPresentation.isCheckedIn)
                                            MaterialTheme.colorScheme.onPrimary
                                        else
                                            MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                ) {
                                    Icon(
                                        imageVector = if (nextPresentation.isCheckedIn) Icons.Default.Check else Icons.Default.People,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (nextPresentation.isCheckedIn) "RSVP'd (${nextPresentation.attendeeCount + 1})"
                                        else "RSVP (${nextPresentation.attendeeCount})",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                // Sync Calendar Action Button
                                OutlinedButton(
                                    onClick = onSyncCalendarClick,
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.CalendarMonth,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Sync Device",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                } else if (group != null && (group.meetingSchedule.isNotBlank() || group.meetingLocation.isNotBlank())) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable(onClick = onSyncCalendarClick),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Pulsing Live Dot
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(
                                            MaterialTheme.colorScheme.primary.copy(alpha = pulseAlpha),
                                            CircleShape
                                        )
                                )

                                Spacer(modifier = Modifier.width(10.dp))

                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "NEXT SESSION",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.primary,
                                            letterSpacing = 0.5.sp
                                        )
                                    }
                                    Text(
                                        text = group.meetingSchedule.ifBlank { "Weekly Seminar" },
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (group.meetingLocation.isNotBlank()) {
                                        Text(
                                            text = group.meetingLocation,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // Sync Calendar Action Button
                            FilledTonalButton(
                                onClick = onSyncCalendarClick,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            ) {
                                Icon(
                                    Icons.Outlined.CalendarMonth,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Sync",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GroupHeroHeaderPreview() {
    MaterialTheme {
        GroupHeroHeader(
            group = GroupModel(
                name = "JWST Deep Field Journal Club",
                focusArea = "Observational Cosmology",
                memberCount = 8,
                meetingSchedule = "Wednesdays at 15:00 UTC",
                meetingLocation = "Seminar Hall 3B & Zoom"
            ),
            currentUserRole = "admin",
            currentUserId = "user_123",
            syncStatus = SyncStatus.ONLINE_SYNCED,
            onNavigateBack = {},
            onInviteClick = {},
            onEditClick = {},
            onSyncCalendarClick = {},
            onRefreshClick = {}
        )
    }
}
