package com.snovibox.astroxplore.features.groups.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.snovibox.astroxplore.core.ui.components.AstroLoadingSize
import com.snovibox.astroxplore.core.ui.components.AstroM3LoadingIndicator
import com.snovibox.astroxplore.core.util.CalendarSyncUtils
import com.snovibox.astroxplore.core.util.MeetingFrequency
import com.snovibox.astroxplore.core.util.QrCodeUtils
import com.snovibox.astroxplore.features.groups.model.*
import com.snovibox.astroxplore.features.groups.ui.components.*
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupDetailsScreen(
    groupId: String,
    onNavigateBack: () -> Unit,
    onPaperClick: (String) -> Unit,
    viewModel: GroupDetailsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val group by viewModel.currentGroup.collectAsState()
    val members by viewModel.members.collectAsState()
    val pendingRequests by viewModel.pendingRequests.collectAsState()
    val presentations by viewModel.presentations.collectAsState()
    val sessionReviews by viewModel.sessionReviews.collectAsState()
    val kpiStats by viewModel.kpiStats.collectAsState()
    val currentUserRole by viewModel.currentUserRole.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()
    val syncStatus by viewModel.syncStatus.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val currentUserId = viewModel.currentUserId
    val userAvatarId by viewModel.userAvatarId.collectAsState()
    val context = LocalContext.current

    var selectedTabIndex by remember { mutableIntStateOf(0) }

    var showManagementSheet by remember { mutableStateOf(false) }
    var showClubPatchPicker by remember { mutableStateOf(false) }
    var showSettingsScreen by remember { mutableStateOf(false) }
    var showAddPaperSheet by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var archivePassword by remember { mutableStateOf("") }
    var showScheduleSheet by remember { mutableStateOf(false) }
    var showReviewSheet by remember { mutableStateOf(false) }
    var showCalendarSyncSheet by remember { mutableStateOf(false) }
    var syncPresentationTarget by remember { mutableStateOf<PresentationModel?>(null) }
    var selectedBibcodeForSchedule by remember { mutableStateOf<String?>(null) }
    var selectedTitleForSchedule by remember { mutableStateOf<String?>(null) }
    var scheduleInitialDate by remember { mutableStateOf<LocalDate?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val inviteToken by viewModel.inviteToken.collectAsState()

    BackHandler {
        when {
            showClubPatchPicker -> showClubPatchPicker = false
            showCalendarSyncSheet -> {
                showCalendarSyncSheet = false
                syncPresentationTarget = null
            }
            showManagementSheet -> showManagementSheet = false
            showSettingsScreen -> showSettingsScreen = false
            showAddPaperSheet -> showAddPaperSheet = false
            showDeleteDialog -> showDeleteDialog = false
            showScheduleSheet -> {
                showScheduleSheet = false
                scheduleInitialDate = null
            }
            showReviewSheet -> showReviewSheet = false
            inviteToken != null -> viewModel.dismissInvite()
            selectedTabIndex != 0 -> selectedTabIndex = 0
            else -> onNavigateBack()
        }
    }

    LaunchedEffect(groupId) {
        viewModel.loadGroupData(groupId)
    }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }

    val papersList = (uiState as? GroupDetailsUiState.Success)?.groupPapers ?: emptyList()

    if (showSettingsScreen && group != null) {
        GroupSettingsScreen(
            group = group!!,
            members = members,
            pendingRequests = pendingRequests,
            currentUserRole = currentUserRole,
            currentUserId = currentUserId,
            isOnline = isOnline,
            onNavigateBack = { showSettingsScreen = false },
            onUpdateGroup = { n, d, f, s, l, onSuccess ->
                viewModel.updateGroup(n, d, f, s, l) {
                    onSuccess()
                }
            },
            onApproveJoinRequest = { reqId, userId -> viewModel.approveJoinRequest(reqId, userId) },
            onDeclineJoinRequest = { reqId -> viewModel.declineJoinRequest(reqId) },
            onPromoteMember = { userId -> viewModel.updateMemberRole(userId, "admin") },
            onDemoteMember = { userId -> viewModel.updateMemberRole(userId, "member") },
            onKickMember = { userId -> viewModel.kickMember(userId) },
            onLeaveGroup = {
                viewModel.leaveGroup {
                    showSettingsScreen = false
                    onNavigateBack()
                }
            },
            onDissolveGroup = { showDeleteDialog = true }
        )

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = {
                    archivePassword = ""
                    showDeleteDialog = false
                },
                title = { Text("Dissolve Journal Club?") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("This dissolves the journal club and removes it permanently from active member listings. Enter confirmation password.")
                        OutlinedTextField(
                            value = archivePassword,
                            onValueChange = { archivePassword = it },
                            label = { Text("Confirm password") },
                            singleLine = true,
                            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (archivePassword.isNotBlank()) {
                                viewModel.archiveGroupWithPassword(archivePassword) {
                                    archivePassword = ""
                                    showDeleteDialog = false
                                    showSettingsScreen = false
                                    onNavigateBack()
                                }
                            }
                        },
                        enabled = archivePassword.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Dissolve Club")
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        archivePassword = ""
                        showDeleteDialog = false
                    }) {
                        Text("Cancel")
                    }
                }
            )
        }
        return
    }

    val nextPresentation = remember(presentations) {
        presentations
            .filter {
                try {
                    LocalDateTime.parse(it.scheduledAt).isAfter(LocalDateTime.now().minusHours(2))
                } catch (_: Exception) { true }
            }
            .minByOrNull {
                try {
                    LocalDateTime.parse(it.scheduledAt)
                } catch (_: Exception) {
                    LocalDateTime.MAX
                }
            } ?: presentations.firstOrNull()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            GroupHeroHeader(
                group = group,
                currentUserRole = currentUserRole,
                currentUserId = currentUserId,
                syncStatus = syncStatus,
                nextPresentation = nextPresentation,
                pendingRequestsCount = if (currentUserRole == "admin") pendingRequests.size else 0,
                onNavigateBack = onNavigateBack,
                onInviteClick = viewModel::createInvite,
                onEditClick = { showManagementSheet = true },
                onSyncCalendarClick = {
                    syncPresentationTarget = nextPresentation
                    showCalendarSyncSheet = true
                },
                onRsvpNextPresentation = { presentation ->
                    presentation.id?.let { viewModel.checkInSession(it) }
                },
                onClubPatchClick = {
                    if (currentUserRole == "admin" || group?.ownerId == currentUserId || group?.ownerId?.startsWith("local_") == true) {
                        showClubPatchPicker = true
                    }
                },
                onRefreshClick = { viewModel.refreshGroupData() }
            )
        },
        floatingActionButton = {
            val votingPapers = papersList.filter { it.inVoting }
            when (selectedTabIndex) {
                0 -> {
                    ExtendedFloatingActionButton(
                        onClick = { showAddPaperSheet = true },
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        text = { Text("Add Preprint", fontWeight = FontWeight.Bold) },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                }
                1 -> {
                    if (votingPapers.isEmpty()) {
                        ExtendedFloatingActionButton(
                            onClick = { selectedTabIndex = 0 },
                            icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null) },
                            text = { Text("Nominate from Shelf", fontWeight = FontWeight.Bold) },
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                2 -> {
                    ExtendedFloatingActionButton(
                        onClick = {
                            val first = papersList.firstOrNull()
                            selectedBibcodeForSchedule = first?.bibcode ?: "2024ApJ...001...01A"
                            selectedTitleForSchedule = first?.title ?: "Astrophysics Preprint"
                            scheduleInitialDate = null
                            showScheduleSheet = true
                        },
                        icon = { Icon(Icons.Default.Event, contentDescription = null) },
                        text = { Text("Schedule Talk", fontWeight = FontWeight.Bold) },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                }
                3 -> {
                    ExtendedFloatingActionButton(
                        onClick = { showReviewSheet = true },
                        icon = { Icon(Icons.Default.RateReview, contentDescription = null) },
                        text = { Text("Add Notes", fontWeight = FontWeight.Bold) },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { viewModel.refreshGroupData() },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                val votingPapers = papersList.filter { it.inVoting }

                // Clean Single-Level Tab Navigation (No nested segmented rows!)
                GroupSegmentedNavBar(
                    selectedIndex = selectedTabIndex,
                    onTabSelected = { selectedTabIndex = it },
                    shelfCount = papersList.size,
                    votingCount = votingPapers.size,
                    seminarsCount = presentations.size,
                    reviewsCount = sessionReviews.size
                )

                // Single-Level Workflow Hubs
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                ) {
                    when (selectedTabIndex) {
                        // Tab 0: Shelf Backlog
                        0 -> {
                            ShelfTab(
                                uiState = uiState,
                                presentations = presentations,
                                onPaperClick = onPaperClick,
                                onAddPaperClick = { showAddPaperSheet = true },
                                onNominateToVoteClick = { paperId, currentInVoting ->
                                    viewModel.nominatePaperForVoting(paperId, !currentInVoting)
                                },
                                onScheduleClick = { bibcode, title ->
                                    selectedBibcodeForSchedule = bibcode
                                    selectedTitleForSchedule = title
                                    scheduleInitialDate = null
                                    showScheduleSheet = true
                                }
                            )
                        }

                        // Tab 1: Consensus Ballot
                        1 -> {
                            when (val state = uiState) {
                                is GroupDetailsUiState.Success -> {
                                    ConsensusVoting(
                                        papers = votingPapers,
                                        onVote = { viewModel.voteForPaper(it) },
                                        onUnvote = { viewModel.unvoteForPaper(it) },
                                        onPaperClick = onPaperClick,
                                        onNominateForTalk = { nominated ->
                                            selectedBibcodeForSchedule = nominated.bibcode
                                            selectedTitleForSchedule = nominated.title
                                            scheduleInitialDate = null
                                            showScheduleSheet = true
                                        },
                                        onGoToShelfClick = { selectedTabIndex = 0 }
                                    )
                                }
                                is GroupDetailsUiState.Loading -> {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        AstroM3LoadingIndicator(
                                            size = AstroLoadingSize.LARGE,
                                            label = "Loading consensus ballot..."
                                        )
                                    }
                                }
                                is GroupDetailsUiState.Error -> {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(state.message, color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }

                        // Tab 2: Seminars Timeline & Schedule
                        2 -> {
                            SessionsTab(
                                presentations = presentations,
                                reviews = sessionReviews,
                                onScheduleClick = {
                                    val first = papersList.firstOrNull()
                                    selectedBibcodeForSchedule = first?.bibcode ?: "2024ApJ...001...01A"
                                    selectedTitleForSchedule = first?.title ?: "Astrophysics Preprint"
                                    scheduleInitialDate = null
                                    showScheduleSheet = true
                                },
                                onAddReviewClick = { showReviewSheet = true },
                                onCheckIn = { presentationId -> viewModel.checkInSession(presentationId) },
                                onPaperClick = onPaperClick,
                                onSyncCalendar = { presentation ->
                                    syncPresentationTarget = presentation
                                    showCalendarSyncSheet = true
                                }
                            )
                        }

                        // Tab 3: Peer Reviews & Notes
                        3 -> {
                            ReviewsTab(
                                reviews = sessionReviews,
                                onAddReviewClick = { showReviewSheet = true },
                                onPaperClick = onPaperClick
                            )
                        }
                    }
                }
            }
        }
    }

    // Modal Club Cockpit & Administration Sheet
    if (showManagementSheet && group != null) {
        ClubManagementSheet(
            group = group!!,
            members = members,
            pendingRequests = pendingRequests,
            kpiStats = kpiStats,
            currentUserRole = currentUserRole,
            currentUserId = currentUserId,
            isOnline = isOnline,
            userAvatarId = userAvatarId,
            onClubPatchClick = { showClubPatchPicker = true },
            onDismiss = { showManagementSheet = false },
            onApproveJoinRequest = { reqId, userId -> viewModel.approveJoinRequest(reqId, userId) },
            onDeclineJoinRequest = { reqId -> viewModel.declineJoinRequest(reqId) },
            onPromoteMember = { userId -> viewModel.updateMemberRole(userId, "admin") },
            onDemoteMember = { userId -> viewModel.updateMemberRole(userId, "member") },
            onKickMember = { userId -> viewModel.kickMember(userId) },
            onEditGroupClick = {
                showManagementSheet = false
                showSettingsScreen = true
            },
            onLeaveGroup = {
                viewModel.leaveGroup {
                    showManagementSheet = false
                    onNavigateBack()
                }
            },
            onDissolveGroup = {
                showManagementSheet = false
                showDeleteDialog = true
            },
            onShareInvite = {
                try {
                    val sendIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "Join our ${group?.name ?: "Astrophysics"} Journal Club on AstroXplore with code: ${group?.displayId}"
                        )
                        type = "text/plain"
                    }
                    val chooser = Intent.createChooser(sendIntent, "Share Journal Club Invite")
                    chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(chooser)
                } catch (e: Exception) {
                    android.util.Log.e("ClubManagement", "Failed to share invite", e)
                }
            },
            onCopyInviteCode = {
                try {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    clipboard?.setPrimaryClip(ClipData.newPlainText("Club Code", group?.displayId ?: ""))
                } catch (e: Exception) {
                    android.util.Log.e("ClubManagement", "Failed to copy invite code", e)
                }
            }
        )
    }

    if (inviteToken != null && group != null) {
        GroupInviteDialog(
            inviteToken = inviteToken!!,
            name = group!!.name,
            displayId = group!!.displayId,
            onDismiss = viewModel::dismissInvite
        )
    }

    if (showAddPaperSheet) {
        AddPaperToShelfSheet(
            onDismiss = { showAddPaperSheet = false },
            onAdd = { bibcode, title, authors, year ->
                viewModel.addPaperToShelf(bibcode, title, authors, year)
                showAddPaperSheet = false
            }
        )
    }

    if (showScheduleSheet && selectedBibcodeForSchedule != null) {
        SchedulePresentationSheet(
            bibcode = selectedBibcodeForSchedule!!,
            paperTitle = selectedTitleForSchedule,
            initialDate = scheduleInitialDate,
            onDismiss = {
                showScheduleSheet = false
                scheduleInitialDate = null
            },
            onSchedule = { dateTime, loc, autoSyncCalendar, frequency, duration, oneDayRem, oneHourRem ->
                viewModel.schedulePresentation(selectedBibcodeForSchedule!!, selectedTitleForSchedule, dateTime, loc)
                showScheduleSheet = false
                scheduleInitialDate = null
                if (autoSyncCalendar && group != null) {
                    val fakePresentation = PresentationModel(
                        groupId = group!!.id,
                        presenterId = currentUserId ?: "user",
                        bibcode = selectedBibcodeForSchedule!!,
                        paperTitle = selectedTitleForSchedule,
                        scheduledAt = dateTime.toString(),
                        meetingLocation = loc
                    )
                    try {
                        val intent = CalendarSyncUtils.buildCalendarIntent(
                            group = group!!,
                            presentation = fakePresentation,
                            startTime = dateTime.atZone(ZoneId.systemDefault()),
                            frequency = frequency,
                            durationMinutes = duration,
                            enableOneDayReminder = oneDayRem,
                            enableOneHourReminder = oneHourRem
                        )
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        )
    }

    if (showCalendarSyncSheet && group != null) {
        CalendarSyncBottomSheet(
            group = group!!,
            presentation = syncPresentationTarget,
            onDismiss = {
                showCalendarSyncSheet = false
                syncPresentationTarget = null
            }
        )
    }

    if (showReviewSheet) {
        AddSessionReviewSheet(
            papers = papersList,
            onDismiss = { showReviewSheet = false },
            onSubmit = { bibcode, pTitle, notes, rating ->
                viewModel.addSessionReview(bibcode, pTitle, notes, rating)
                showReviewSheet = false
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = {
                archivePassword = ""
                showDeleteDialog = false
            },
            title = { Text("Dissolve Journal Club?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("This dissolves the journal club and removes it permanently from active member listings. Enter confirmation password.")
                    OutlinedTextField(
                        value = archivePassword,
                        onValueChange = { archivePassword = it },
                        label = { Text("Confirm password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (archivePassword.isNotBlank()) {
                            viewModel.archiveGroupWithPassword(archivePassword) {
                                archivePassword = ""
                                showDeleteDialog = false
                                onNavigateBack()
                            }
                        }
                    },
                    enabled = archivePassword.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Dissolve Club")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    archivePassword = ""
                    showDeleteDialog = false
                }) { Text("Cancel") }
            }
        )
    }



    if (showClubPatchPicker && group != null) {
        val currentAvatar = remember(group?.focusArea) {
            com.snovibox.astroxplore.features.groups.model.AstroClubIconRepository.parseClubAvatar(group?.focusArea)
        }
        ClubAvatarCustomizerSheet(
            currentAvatar = currentAvatar,
            onDismiss = { showClubPatchPicker = false },
            onSaveAvatar = { newIcon, newColorHex ->
                viewModel.updateClubAvatar(newIcon, newColorHex)
                showClubPatchPicker = false
            }
        )
    }
}

private fun syncGroupToCalendar(context: Context, group: GroupModel) {
    val intent = Intent(Intent.ACTION_INSERT).apply {
        data = android.provider.CalendarContract.Events.CONTENT_URI
        putExtra(android.provider.CalendarContract.Events.TITLE, "Journal Club: ${group.name}")
        putExtra(
            android.provider.CalendarContract.Events.DESCRIPTION,
            "Journal Club session.\nSchedule: ${group.meetingSchedule}\nFocus Area: ${group.focusArea ?: "Astrophysics"}"
        )
        putExtra(android.provider.CalendarContract.Events.EVENT_LOCATION, group.meetingLocation)
        putExtra(android.provider.CalendarContract.EXTRA_EVENT_BEGIN_TIME, System.currentTimeMillis() + 86400000L)
        putExtra(android.provider.CalendarContract.EXTRA_EVENT_END_TIME, System.currentTimeMillis() + 86400000L + 7200000L)
    }
    try {
        context.startActivity(intent)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

@Composable
fun ShelfTab(
    uiState: GroupDetailsUiState,
    presentations: List<PresentationModel> = emptyList(),
    onPaperClick: (String) -> Unit,
    onAddPaperClick: () -> Unit,
    onNominateToVoteClick: (String, Boolean) -> Unit,
    onScheduleClick: (String, String?) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        when (uiState) {
            is GroupDetailsUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    AstroM3LoadingIndicator(
                        size = AstroLoadingSize.LARGE,
                        label = "Loading curated shelf..."
                    )
                }
            }
            is GroupDetailsUiState.Success -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Club Paper Shelf ()",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "Preprint reading backlog. Nominate papers to the voting ballot for consensus.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = onAddPaperClick,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add Preprint", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (uiState.groupPapers.isEmpty()) {
                        item {
                            EmptyShelfCard(onAddClick = onAddPaperClick)
                        }
                    } else {
                        items(uiState.groupPapers, key = { it.id ?: it.bibcode }) { paper ->
                            val isScheduled = presentations.any { it.bibcode == paper.bibcode }
                            ShelfPaperCard(
                                paper = paper,
                                isScheduled = isScheduled,
                                onReadClick = { onPaperClick(paper.bibcode) },
                                onNominateToVoteClick = {
                                    val paperId = paper.id ?: return@ShelfPaperCard
                                    onNominateToVoteClick(paperId, paper.inVoting)
                                },
                                onScheduleClick = { onScheduleClick(paper.bibcode, paper.title) }
                            )
                        }
                    }
                }
            }
            is GroupDetailsUiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(uiState.message, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun ShelfPaperCard(
    paper: GroupPaperModel,
    isScheduled: Boolean,
    onReadClick: () -> Unit,
    onNominateToVoteClick: () -> Unit,
    onScheduleClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Bibcode + Status Badges + Vote Count
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = paper.bibcode,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    // Status Badge: Scheduled / In Voting Ballot / On Shelf
                    when {
                        isScheduled -> {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Outlined.Event,
                                        contentDescription = null,
                                        modifier = Modifier.size(11.dp),
                                        tint = MaterialTheme.colorScheme.tertiary
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Scheduled Seminar",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                            }
                        }
                        paper.inVoting -> {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.HowToVote,
                                        contentDescription = null,
                                        modifier = Modifier.size(11.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "In Voting Ballot",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                        else -> {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.MenuBook,
                                        contentDescription = null,
                                        modifier = Modifier.size(11.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "On Shelf",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                if (paper.inVoting || paper.voteCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.ThumbUp,
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = " Votes",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = paper.title ?: "Preprint ",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (!paper.authors.isNullOrBlank() || !paper.year.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = listOfNotNull(paper.authors, paper.year).joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Primary Card Actions: Read Abstract, Nominate to Voting Ballot, Schedule Seminar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onReadClick,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Read Abstract", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (paper.inVoting) {
                        FilledTonalButton(
                            onClick = onNominateToVoteClick,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("In Ballot", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = onNominateToVoteClick,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.HowToVote, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Nominate to Vote", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    OutlinedButton(
                        onClick = onScheduleClick,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Outlined.Event, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isScheduled) "Reschedule" else "Schedule", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyShelfCard(onAddClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        )
    ) {
        Column(
            modifier = Modifier
                .padding(28.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Text(
                "Club Reading Shelf is Empty",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Curate astronomy and astrophysics preprints to build your journal club's backlog. Members can nominate preprints from this shelf to open consensus voting.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Button(
                onClick = onAddClick,
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add First Preprint to Shelf")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ShelfTabPreview() {
    MaterialTheme {
        ShelfTab(
            uiState = GroupDetailsUiState.Success(
                papers = emptyList(),
                groupPapers = listOf(
                    GroupPaperModel(
                        id = "1",
                        groupId = "g1",
                        bibcode = "2024arXiv240101234K",
                        addedBy = "u1",
                        voteCount = 5,
                        inVoting = true,
                        title = "JWST Observations of Early Universe Galaxies at z > 10",
                        authors = "K. Adams, M. Alvarez, S. Chen",
                        year = "2024"
                    ),
                    GroupPaperModel(
                        id = "2",
                        groupId = "g1",
                        bibcode = "2024ApJ...960...45S",
                        addedBy = "u2",
                        voteCount = 0,
                        inVoting = false,
                        title = "Atmospheric Characterization of a Sub-Neptune Exoplanet with NIRSpec",
                        authors = "J. Smith, R. Taylor",
                        year = "2024"
                    )
                ),
                presentations = listOf(
                    PresentationModel(
                        id = "p1",
                        groupId = "g1",
                        bibcode = "2024arXiv240101234K",
                        presenterId = "u1",
                        scheduledAt = "2024-11-15T16:00:00"
                    )
                )
            ),
            presentations = listOf(
                PresentationModel(
                    id = "p1",
                    groupId = "g1",
                    bibcode = "2024arXiv240101234K",
                    presenterId = "u1",
                    scheduledAt = "2024-11-15T16:00:00"
                )
            ),
            onPaperClick = {},
            onAddPaperClick = {},
            onNominateToVoteClick = { _, _ -> },
            onScheduleClick = { _, _ -> }
        )
    }
}
@Composable
fun ReviewsTab(
    reviews: List<SessionReviewModel>,
    onAddReviewClick: () -> Unit,
    onPaperClick: (String) -> Unit
) {
    val averageRating = if (reviews.isEmpty()) 0.0 else reviews.map { it.rating }.average()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Expressive Debate & Review Summary Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Club Debate & Peer Reviews",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Permanent academic repository of seminar critique notes, methodology conclusions, and rating consensus.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (reviews.isEmpty()) "–" else String.format(java.util.Locale.US, "%.1f", averageRating),
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onTertiary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFFFD54F),
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Discussion Notes (${reviews.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Takeaways from previous journal club preprints",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                FilledTonalButton(
                    onClick = onAddReviewClick,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.RateReview, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Notes", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (reviews.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier
                            .padding(28.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            modifier = Modifier.size(60.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.RateReview,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                        Text(
                            "No Peer Review Notes Yet",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Record consensus conclusions, method assumptions, and critique ratings after journal club sessions.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onAddReviewClick,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add First Review Note")
                        }
                    }
                }
            }
        } else {
            items(reviews, key = { it.id ?: "${it.bibcode}_${it.createdAt}" }) { review ->
                ExpressiveReviewCard(review = review)
            }
        }
    }
}

@Composable
fun SessionsTab(
    presentations: List<PresentationModel>,
    reviews: List<SessionReviewModel>,
    onScheduleClick: () -> Unit,
    onAddReviewClick: () -> Unit,
    onCheckIn: (String) -> Unit,
    onPaperClick: (String) -> Unit,
    onSyncCalendar: (PresentationModel?) -> Unit = {}
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Scheduled Sessions Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        "Presentation Timeline",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Upcoming seminars and discussion archives",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FilledTonalButton(
                    onClick = { onSyncCalendar(null) },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Outlined.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Sync", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (presentations.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.EventAvailable,
                            contentDescription = null,
                            modifier = Modifier.size(36.dp),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                        )
                        Text(
                            "No Seminars Scheduled",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Schedule the next paper discussion to invite members and set up speaker slides.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(presentations, key = { it.id ?: it.bibcode }) { presentation ->
                TimelinePresentationCard(
                    presentation = presentation,
                    onCheckIn = { onCheckIn(presentation.id ?: "") },
                    onPaperClick = { onPaperClick(presentation.bibcode) },
                    onSyncCalendar = { onSyncCalendar(presentation) }
                )
            }
        }

        // Session Reviews Section
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        "Peer Review & Discussion Recaps",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Ratings, takeaways, and constructive commentary",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FilledTonalButton(
                    onClick = onAddReviewClick,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.RateReview, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Notes", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (reviews.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "No Peer Review Notes Yet",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "After discussing a preprint, record consensus conclusions, rating, and discussion notes.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(reviews, key = { it.id ?: it.notes }) { review ->
                ExpressiveReviewCard(review = review)
            }
        }
    }
}

@Composable
fun TimelinePresentationCard(
    presentation: PresentationModel,
    onCheckIn: () -> Unit,
    onPaperClick: () -> Unit,
    onSyncCalendar: () -> Unit = {}
) {
    var checkedIn by remember(presentation.isCheckedIn) { mutableStateOf(presentation.isCheckedIn) }
    var showRosterSheet by remember { mutableStateOf(false) }

    val formattedDate = try {
        LocalDateTime.parse(presentation.scheduledAt).format(DateTimeFormatter.ofPattern("EEE, MMM dd • HH:mm 'UTC'"))
    } catch (_: Exception) {
        presentation.scheduledAt
    }

    val totalAttending = presentation.attendeeCount + if (checkedIn && !presentation.isCheckedIn) 1 else 0

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.AccessTime,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = formattedDate,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                // Interactive Attendee Avatar Stack & Roster Badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .clickable { showRosterSheet = true }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    val avatarInitials = listOf("JS", "MV", "SR", "AL")
                    Box(modifier = Modifier.width((14 * 2 + 22).dp).height(22.dp)) {
                        avatarInitials.take(3).forEachIndexed { index, init ->
                            Surface(
                                shape = CircleShape,
                                color = when (index) {
                                    0 -> MaterialTheme.colorScheme.primaryContainer
                                    1 -> MaterialTheme.colorScheme.tertiaryContainer
                                    else -> MaterialTheme.colorScheme.secondaryContainer
                                },
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surface),
                                modifier = Modifier
                                    .size(22.dp)
                                    .offset(x = (index * 13).dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = init,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$totalAttending Attending",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "View RSVP Roster",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = presentation.paperTitle ?: "Paper: ${presentation.bibcode}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Presenter: ${presentation.presenterName ?: "Club Member"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = presentation.meetingLocation ?: "Virtual Seminar Room",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onPaperClick,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Preprint", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }

                FilledTonalButton(
                    onClick = onSyncCalendar,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.CalendarMonth, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Sync", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }

                FilledTonalButton(
                    onClick = {
                        checkedIn = !checkedIn
                        if (checkedIn) onCheckIn()
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = if (checkedIn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceColorAtElevation(4.dp),
                        contentColor = if (checkedIn) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1.1f)
                ) {
                    Icon(
                        imageVector = if (checkedIn) Icons.Default.CheckCircle else Icons.Default.AddCircleOutline,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        if (checkedIn) "Attending" else "RSVP",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    if (showRosterSheet) {
        AttendeeRosterSheet(
            presentation = presentation,
            isCurrentUserAttending = checkedIn,
            onToggleRsvp = {
                checkedIn = !checkedIn
                if (checkedIn) onCheckIn()
            },
            onDismiss = { showRosterSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendeeRosterSheet(
    presentation: PresentationModel,
    isCurrentUserAttending: Boolean,
    onToggleRsvp: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Seminar Discussion Roster",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = presentation.paperTitle ?: "Paper: ${presentation.bibcode}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            // Attendee Summary & RSVP Status Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isCurrentUserAttending)
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    else
                        MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isCurrentUserAttending) "You are Attending" else "Join Discussion Roster",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${presentation.attendeeCount + if (isCurrentUserAttending && !presentation.isCheckedIn) 1 else 0} scholars participating in live seminar",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    FilledTonalButton(
                        onClick = onToggleRsvp,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = if (isCurrentUserAttending)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (isCurrentUserAttending)
                                MaterialTheme.colorScheme.onPrimary
                            else
                                MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        Icon(
                            imageVector = if (isCurrentUserAttending) Icons.Default.Check else Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isCurrentUserAttending) "RSVP'd" else "RSVP")
                    }
                }
            }

            Text(
                text = "Confirmed Participants",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            val primaryColor = MaterialTheme.colorScheme.primary
            val secondaryColor = MaterialTheme.colorScheme.secondary
            val tertiaryColor = MaterialTheme.colorScheme.tertiary

            val sampleRoster = remember(presentation, isCurrentUserAttending, primaryColor, secondaryColor, tertiaryColor) {
                buildList {
                    add(
                        Triple(
                            presentation.presenterName ?: "Club Presenter",
                            "Lead Presenter",
                            primaryColor
                        )
                    )
                    if (isCurrentUserAttending) {
                        add(Triple("You (Current Scholar)", "Attending Member", secondaryColor))
                    }
                    add(Triple("Dr. M. K. Vance", "Cosmologist / Senior Member", tertiaryColor))
                    add(Triple("Prof. S. Robertson", "Astrophysics Faculty", primaryColor))
                    add(Triple("A. Lin", "Graduate Fellow", secondaryColor))
                }
            }

            sampleRoster.forEach { (name, role, tintColor) ->
                val initials = name.split(" ")
                    .mapNotNull { it.firstOrNull()?.toString() }
                    .take(2)
                    .joinToString("")
                    .uppercase()

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = tintColor.copy(alpha = 0.18f),
                            border = BorderStroke(1.5.dp, tintColor),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = initials,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = role,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        ) {
                            Text(
                                text = "Confirmed",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExpressiveReviewCard(review: SessionReviewModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = review.bibcode,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    repeat(5) { starIndex ->
                        Icon(
                            imageVector = if (starIndex < review.rating) Icons.Default.Star else Icons.Outlined.Star,
                            contentDescription = null,
                            tint = if (starIndex < review.rating) Color(0xFFFFB300) else MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            if (!review.paperTitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = review.paperTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = review.notes,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "By ${review.reviewerName ?: "Club Member"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = review.createdAt ?: "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun KpiTab(
    kpis: GroupKpiModel?,
    isOnline: Boolean,
    onRefresh: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 80.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Club Velocity & Analytics", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Participation telemetry and discussion milestones", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onRefresh) {
                Icon(Icons.Default.Refresh, contentDescription = "Refresh KPIs")
            }
        }

        val metrics = kpis ?: GroupKpiModel(totalPapers = 4, totalVotes = 22, totalPresentations = 3, totalMembers = 5, totalReviews = 3)

        // Highlight Metric Banner
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(54.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${metrics.participationScore}%",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("Consensus Engagement Score", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                    Text("High member consensus and attendance engagement across recent preprint reviews.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KpiMetricCard(
                title = "Papers Discussed",
                value = metrics.totalPapers.toString(),
                icon = Icons.AutoMirrored.Filled.MenuBook,
                modifier = Modifier.weight(1f)
            )
            KpiMetricCard(
                title = "Consensus Votes",
                value = metrics.totalVotes.toString(),
                icon = Icons.Default.ThumbUp,
                modifier = Modifier.weight(1f)
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KpiMetricCard(
                title = "Talks Scheduled",
                value = metrics.totalPresentations.toString(),
                icon = Icons.Default.Event,
                modifier = Modifier.weight(1f)
            )
            KpiMetricCard(
                title = "Active Researchers",
                value = metrics.totalMembers.toString(),
                icon = Icons.Default.People,
                modifier = Modifier.weight(1f)
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KpiMetricCard(
                title = "Meeting Streak",
                value = "${metrics.meetingStreak} Weeks",
                icon = Icons.Default.LocalFireDepartment,
                modifier = Modifier.weight(1f)
            )
            KpiMetricCard(
                title = "Review Notes",
                value = metrics.totalReviews.toString(),
                icon = Icons.Default.RateReview,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun KpiMetricCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Icon(
                    icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun AdminTab(
    group: GroupModel?,
    currentUserId: String?,
    currentUserRole: String,
    members: List<GroupMemberModel>,
    pendingRequests: List<GroupJoinRequestModel> = emptyList(),
    onApproveJoinRequest: (String, String) -> Unit = { _, _ -> },
    onDeclineJoinRequest: (String) -> Unit = {},
    onLeave: () -> Unit,
    onDelete: () -> Unit,
    onKick: (String) -> Unit,
    onPromote: (String) -> Unit,
    onDemote: (String) -> Unit,
    onEditClick: () -> Unit,
    onShareInvite: () -> Unit
) {
    val isAdmin = currentUserRole == "admin" || group?.ownerId == currentUserId || group?.ownerId?.startsWith("local_") == true

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Club Administration & Settings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        // Invite & Share Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Club Invite Code", fontWeight = FontWeight.Bold)
                            Text("Share with colleagues to join this club", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        FilledTonalButton(onClick = onShareInvite, shape = RoundedCornerShape(10.dp)) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.background,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = group?.displayId ?: "ASTRO-CLUB",
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            val context = LocalContext.current
                            TextButton(onClick = {
                                val clipboard = context.getSystemService(ClipboardManager::class.java)
                                clipboard?.setPrimaryClip(ClipData.newPlainText("Club Code", group?.displayId ?: ""))
                            }) {
                                Text("Copy Code", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        if (isAdmin && pendingRequests.isNotEmpty()) {
            item {
                Text("Pending Join Requests (${pendingRequests.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
            }

            items(pendingRequests) { request ->
                PendingRequestItem(
                    request = request,
                    onApprove = { onApproveJoinRequest(request.id ?: "", request.userId) },
                    onDecline = { onDeclineJoinRequest(request.id ?: "") }
                )
            }
        }

        if (isAdmin) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Edit Club Metadata", fontWeight = FontWeight.Bold)
                            Text("Update focus area, cadence, and seminar venue", style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = onEditClick) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit")
                        }
                    }
                }
            }
        }

        item {
            Text("Member Roster (${members.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        if (members.isEmpty()) {
            item {
                Text("No roster available.", style = MaterialTheme.typography.bodySmall)
            }
        } else {
            items(members) { member ->
                MemberRosterItem(
                    member = member,
                    isCurrentMemberOwner = member.userId == group?.ownerId,
                    isCurrentUserAdmin = isAdmin,
                    isSelf = member.userId == currentUserId,
                    onKick = { onKick(member.userId) },
                    onPromote = { onPromote(member.userId) },
                    onDemote = { onDemote(member.userId) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
            if (group?.ownerId == currentUserId || group?.ownerId?.startsWith("local_") == true) {
                Button(
                    onClick = onDelete,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.DeleteForever, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Dissolve Journal Club", fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = onLeave,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Leave Journal Club", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun PendingRequestItem(
    request: GroupJoinRequestModel,
    onApprove: () -> Unit,
    onDecline: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.HourglassTop,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = request.userName ?: "Applicant Scholar",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Requested to join",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onApprove) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Accept", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onDecline) {
                    Icon(Icons.Default.Cancel, contentDescription = "Decline", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun MemberRosterItem(
    member: GroupMemberModel,
    isCurrentMemberOwner: Boolean,
    isCurrentUserAdmin: Boolean,
    isSelf: Boolean,
    onKick: () -> Unit,
    onPromote: () -> Unit,
    onDemote: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = member.userName ?: if (isSelf) "You" else "Researcher",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = when {
                        isCurrentMemberOwner -> "Founder / Admin"
                        member.role == "admin" -> "Admin"
                        member.role == "moderator" -> "Moderator"
                        else -> "Member"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (isCurrentUserAdmin && !isSelf && !isCurrentMemberOwner) {
                if (member.role == "admin") {
                    TextButton(onClick = onDemote) { Text("Demote", style = MaterialTheme.typography.labelSmall) }
                } else {
                    TextButton(onClick = onPromote) { Text("Promote", style = MaterialTheme.typography.labelSmall) }
                }
                IconButton(onClick = onKick) {
                    Icon(Icons.Default.PersonRemove, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun GroupInviteDialog(
    inviteToken: String,
    name: String,
    displayId: String,
    onDismiss: () -> Unit
) {
    val qrBitmap = remember(inviteToken) { QrCodeUtils.generateQrCode(inviteToken) }
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(name, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(), fontWeight = FontWeight.Bold) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                if (qrBitmap != null) {
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "Club invitation QR code",
                        modifier = Modifier.size(180.dp).clip(RoundedCornerShape(16.dp))
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Club Code: $displayId",
                    fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                SelectionContainer {
                    Text(
                        text = inviteToken,
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(ClipboardManager::class.java)
                            clipboard?.setPrimaryClip(ClipData.newPlainText("Club Code", displayId))
                        },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Copy Code")
                    }
                    Button(
                        onClick = {
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, "Join our $name Journal Club with code: $displayId")
                                type = "text/plain"
                            }
                            context.startActivity(Intent.createChooser(sendIntent, null))
                        },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Share")
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, shape = RoundedCornerShape(10.dp)) { Text("Done") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditGroupSheet(
    group: GroupModel,
    isOnline: Boolean = true,
    onDismiss: () -> Unit,
    onUpdate: (String, String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(group.name) }
    var description by remember { mutableStateOf(group.description ?: "") }
    var focusArea by remember { mutableStateOf(group.focusArea ?: "") }
    var schedule by remember { mutableStateOf(group.meetingSchedule) }
    var location by remember { mutableStateOf(group.meetingLocation) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Edit Club Details", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)

            if (!isOnline) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.CloudOff, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Text(
                            "You are currently offline. Updating club details requires an active internet connection.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Club Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = focusArea, onValueChange = { focusArea = it }, label = { Text("Focus Area") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = schedule, onValueChange = { schedule = it }, label = { Text("Meeting Schedule") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Meeting Venue or Link") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), minLines = 3)

            Button(
                onClick = { onUpdate(name, description, focusArea, schedule, location) },
                enabled = name.isNotBlank() && isOnline,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(if (isOnline) "Update Settings" else "Offline (Online Required)", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPaperToShelfSheet(
    onDismiss: () -> Unit,
    onAdd: (bibcode: String, title: String, authors: String, year: String) -> Unit
) {
    var bibcode by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var authors by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("2024") }

    val presetPapers = listOf(
        Triple("2024arXiv240105234G", "Discovery of an earth-sized exoplanet in the habitable zone of an M dwarf", "Gillon, M. et al."),
        Triple("2024Natur.626...89A", "High-energy gamma-ray flare from a supermassive black hole jet", "Aharonian, F. et al."),
        Triple("2024ApJ...961..102R", "NIRSpec observation of interstellar dust attenuation at cosmic dawn", "Robertson, B. et al.")
    )

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Add Paper to Shelf", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
            Text("Add an astrophysics preprint to the journal club reading queue.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Text("Quick Presets:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            presetPapers.forEach { (b, t, a) ->
                SuggestionChip(
                    onClick = {
                        bibcode = b
                        title = t
                        authors = a
                        year = "2024"
                    },
                    label = { Text(t.take(38) + "...", fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = bibcode,
                onValueChange = { bibcode = it },
                label = { Text("Bibcode or arXiv ID *") },
                placeholder = { Text("e.g. 2024ApJ...960...12W") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Paper Title *") },
                placeholder = { Text("e.g. Spectroscopic verification of galaxies at cosmic dawn") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = authors,
                    onValueChange = { authors = it },
                    label = { Text("Authors") },
                    placeholder = { Text("e.g. Smith, J. et al.") },
                    modifier = Modifier.weight(2f)
                )
                OutlinedTextField(
                    value = year,
                    onValueChange = { year = it },
                    label = { Text("Year") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Button(
                onClick = { onAdd(bibcode.trim(), title.trim(), authors.trim(), year.trim()) },
                enabled = bibcode.isNotBlank() && title.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Add to Club Shelf", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSessionReviewSheet(
    papers: List<GroupPaperModel>,
    onDismiss: () -> Unit,
    onSubmit: (bibcode: String, paperTitle: String?, notes: String, rating: Int) -> Unit
) {
    var selectedPaper by remember { mutableStateOf(papers.firstOrNull()) }
    var notes by remember { mutableStateOf("") }
    var rating by remember { mutableIntStateOf(5) }
    var selectedTag by remember { mutableStateOf("Groundbreaking Methodology") }

    val feedbackTags = listOf(
        "Groundbreaking Methodology",
        "Novel Spectral Analysis",
        "Needs Citation Follow-up",
        "Recommended for Thesis"
    )

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Record Session Review", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
            Text("Summarize consensus conclusions, rating, and discussion takeaways.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            if (papers.isNotEmpty()) {
                Text("Paper Discussed:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                papers.take(4).forEach { paper ->
                    FilterChip(
                        selected = selectedPaper?.bibcode == paper.bibcode,
                        onClick = { selectedPaper = paper },
                        label = { Text((paper.title ?: paper.bibcode).take(36) + "...", fontSize = 12.sp) }
                    )
                }
            }

            Text("Discussion Rating:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (1..5).forEach { star ->
                    IconButton(onClick = { rating = star }) {
                        Icon(
                            imageVector = if (star <= rating) Icons.Default.Star else Icons.Outlined.Star,
                            contentDescription = null,
                            tint = if (star <= rating) Color(0xFFFFB300) else MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }

            Text("Key Takeaway Tag:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                feedbackTags.take(2).forEach { tag ->
                    FilterChip(
                        selected = selectedTag == tag,
                        onClick = { selectedTag = tag },
                        label = { Text(tag, fontSize = 11.sp) }
                    )
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Key Findings, Consensus & Notes *") },
                placeholder = { Text("What did the journal club conclude about the methodology, systematic errors, or astrophysical implications?") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4
            )

            Button(
                onClick = {
                    val bib = selectedPaper?.bibcode ?: "2024ApJ...001...01A"
                    val pTitle = selectedPaper?.title ?: "Seminar Paper"
                    val finalNotes = "[$selectedTag] $notes"
                    onSubmit(bib, pTitle, finalNotes, rating)
                },
                enabled = notes.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Save Session Review", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchedulePresentationSheet(
    bibcode: String,
    paperTitle: String?,
    initialDate: LocalDate? = null,
    onDismiss: () -> Unit,
    onSchedule: (LocalDateTime, String, Boolean, MeetingFrequency, Int, Boolean, Boolean) -> Unit
) {
    val initialMillis = remember(initialDate) {
        initialDate?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
            ?: (System.currentTimeMillis() + 2 * 24 * 60 * 60 * 1000L)
    }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialMillis
    )
    var selectedHour by remember { mutableIntStateOf(17) }
    var selectedMinute by remember { mutableIntStateOf(0) }
    var selectedDuration by remember { mutableIntStateOf(60) }
    var selectedFrequency by remember { mutableStateOf(MeetingFrequency.ONE_TIME) }
    var enableOneDayReminder by remember { mutableStateOf(true) }
    var enableOneHourReminder by remember { mutableStateOf(true) }
    var autoSyncCalendar by remember { mutableStateOf(true) }
    var location by remember { mutableStateOf("Google Meet: meet.google.com/ast-jnl-club") }

    val presetTimes = listOf(
        Pair(10, 0),
        Pair(14, 0),
        Pair(16, 0),
        Pair(17, 0),
        Pair(18, 0),
        Pair(20, 0)
    )

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Schedule Seminar Talk", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
            Text(
                text = paperTitle ?: "Paper: $bibcode",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            // Date Picker Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(
                        text = "Select Seminar Date",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                    DatePicker(
                        state = datePickerState,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Time Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Meeting Time (UTC)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = String.format("%02d:%02d UTC", selectedHour, selectedMinute),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presetTimes.forEach { (h, m) ->
                        val isSelected = selectedHour == h && selectedMinute == m
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedHour = h
                                selectedMinute = m
                            },
                            label = { Text(String.format("%02d:%02d", h, m), fontSize = 12.sp) }
                        )
                    }
                }
            }

            // Duration Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Seminar Duration",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        45 to "45 min",
                        60 to "60 min",
                        90 to "90 min",
                        120 to "2 hours"
                    ).forEach { (mins, label) ->
                        val isSelected = selectedDuration == mins
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedDuration = mins },
                            label = {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        )
                    }
                }
            }

            // Recurrence Frequency
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Seminar Cadence / Recurrence",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MeetingFrequency.entries.forEach { freq ->
                        val isSelected = selectedFrequency == freq
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedFrequency = freq },
                            label = {
                                Text(
                                    text = when (freq) {
                                        MeetingFrequency.ONE_TIME -> "One-time"
                                        MeetingFrequency.WEEKLY -> "Weekly"
                                        MeetingFrequency.BIWEEKLY -> "Bi-weekly"
                                        MeetingFrequency.MONTHLY -> "Monthly"
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Meeting Venue or Video Call Link") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Auto-sync calendar & reminder alarms toggle
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarMonth,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Column {
                                Text("Sync to Calendar", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                Text("Prompt device calendar after scheduling", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(
                            checked = autoSyncCalendar,
                            onCheckedChange = { autoSyncCalendar = it }
                        )
                    }

                    if (autoSyncCalendar) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("1 Day Before Alarm (24h)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            Switch(
                                checked = enableOneDayReminder,
                                onCheckedChange = { enableOneDayReminder = it }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("1 Hour Before Alarm (60m)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            Switch(
                                checked = enableOneHourReminder,
                                onCheckedChange = { enableOneHourReminder = it }
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val selectedDateMillis = datePickerState.selectedDateMillis ?: System.currentTimeMillis()
                    val selectedDate = java.time.Instant.ofEpochMilli(selectedDateMillis)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()
                    val selectedDateTime = LocalDateTime.of(selectedDate, LocalTime.of(selectedHour, selectedMinute))
                    onSchedule(
                        selectedDateTime,
                        location.trim(),
                        autoSyncCalendar,
                        selectedFrequency,
                        selectedDuration,
                        enableOneDayReminder,
                        enableOneHourReminder
                    )
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.EventAvailable, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Confirm Seminar Schedule", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
