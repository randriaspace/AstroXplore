package com.snovibox.astroxplore.features.groups.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snovibox.astroxplore.features.groups.model.PresentationModel
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

@Composable
fun GroupCalendar(
    presentations: List<PresentationModel>,
    onScheduleClick: (LocalDate?) -> Unit,
    onPaperClick: (String) -> Unit,
    onSyncCalendar: (PresentationModel?) -> Unit,
    onRsvpClick: (PresentationModel) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var currentYearMonth by remember { mutableStateOf(YearMonth.now()) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }

    // Map presentations by LocalDate
    val presentationsByDate = remember(presentations) {
        val map = mutableMapOf<LocalDate, MutableList<PresentationModel>>()
        presentations.forEach { pres ->
            val dt = parsePresentationDateTime(pres.scheduledAt)
            if (dt != null) {
                map.getOrPut(dt.toLocalDate()) { mutableListOf() }.add(pres)
            }
        }
        map
    }

    // Identify next upcoming session
    val nextUpcomingPresentation = remember(presentations) {
        val now = LocalDateTime.now()
        presentations
            .mapNotNull { pres ->
                val dt = parsePresentationDateTime(pres.scheduledAt)
                if (dt != null && (dt.isAfter(now) || dt.isEqual(now))) dt to pres else null
            }
            .minByOrNull { it.first }?.second
    }

    val selectedDayPresentations = presentationsByDate[selectedDate] ?: emptyList()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Next Upcoming Session Hero Banner (if any)
        if (nextUpcomingPresentation != null) {
            item {
                NextSessionHeroCard(
                    presentation = nextUpcomingPresentation,
                    onSelectDate = {
                        parsePresentationDateTime(nextUpcomingPresentation.scheduledAt)?.let {
                            selectedDate = it.toLocalDate()
                            currentYearMonth = YearMonth.from(it.toLocalDate())
                        }
                    },
                    onPaperClick = onPaperClick,
                    onSyncCalendar = onSyncCalendar
                )
            }
        }

        // 2. Monthly Calendar Card (Month Navigation + Weekday labels + Day Grid)
        item {
            MonthlyCalendarCard(
                currentYearMonth = currentYearMonth,
                selectedDate = selectedDate,
                presentationsByDate = presentationsByDate,
                onMonthChanged = { currentYearMonth = it },
                onDateSelected = { date ->
                    selectedDate = date
                    currentYearMonth = YearMonth.from(date)
                },
                onResetToday = {
                    val today = LocalDate.now()
                    selectedDate = today
                    currentYearMonth = YearMonth.now()
                }
            )
        }

        // 3. Selected Day Agenda Header & Controls
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = formatAgendaDateHeader(selectedDate),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (selectedDayPresentations.isNotEmpty()) {
                            "${selectedDayPresentations.size} scheduled session${if (selectedDayPresentations.size > 1) "s" else ""}"
                        } else {
                            "No sessions scheduled for this date"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                FilledTonalButton(
                    onClick = { onScheduleClick(selectedDate) },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        Icons.Default.AddCircleOutline,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Schedule", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // 4. Presentations on Selected Date (or Empty State)
        if (selectedDayPresentations.isEmpty()) {
            item {
                SelectedDayEmptyCard(
                    selectedDate = selectedDate,
                    onScheduleClick = { onScheduleClick(selectedDate) }
                )
            }
        } else {
            items(selectedDayPresentations, key = { it.id ?: "${it.bibcode}_${it.scheduledAt}" }) { presentation ->
                DayAgendaPresentationCard(
                    presentation = presentation,
                    onPaperClick = onPaperClick,
                    onSyncCalendar = onSyncCalendar,
                    onRsvpClick = onRsvpClick
                )
            }
        }

        // 5. Monthly Stats & Sync Tip
        item {
            MonthlyOverviewStatsCard(
                yearMonth = currentYearMonth,
                monthSessionCount = presentations.count { pres ->
                    parsePresentationDateTime(pres.scheduledAt)?.let {
                        YearMonth.from(it) == currentYearMonth
                    } ?: false
                },
                onSyncAllMonth = {
                    onSyncCalendar(null)
                }
            )
        }
    }
}

@Composable
private fun NextSessionHeroCard(
    presentation: PresentationModel,
    onSelectDate: () -> Unit,
    onPaperClick: (String) -> Unit,
    onSyncCalendar: (PresentationModel?) -> Unit
) {
    val scheduledTime = parsePresentationDateTime(presentation.scheduledAt)
    val formattedTime = scheduledTime?.format(DateTimeFormatter.ofPattern("EEE, MMM d • h:mm a")) ?: presentation.scheduledAt
    val countdownText = scheduledTime?.let { getCountdownText(it) } ?: "Upcoming"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "NEXT SEMINAR • $countdownText",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }

                FilledTonalIconButton(
                    onClick = onSelectDate,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.Today,
                        contentDescription = "Jump to Date",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Text(
                text = presentation.paperTitle ?: "Discussion on ${presentation.bibcode}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = presentation.bibcode,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Text(
                    text = "•  $formattedTime",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { onPaperClick(presentation.bibcode) },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Read Paper", style = MaterialTheme.typography.labelMedium)
                }

                OutlinedButton(
                    onClick = { onSyncCalendar(presentation) },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        Icons.Default.CalendarToday,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sync Phone", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun MonthlyCalendarCard(
    currentYearMonth: YearMonth,
    selectedDate: LocalDate,
    presentationsByDate: Map<LocalDate, List<PresentationModel>>,
    onMonthChanged: (YearMonth) -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    onResetToday: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Month Navigation Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = currentYearMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val sessionsInMonth = presentationsByDate.filterKeys { YearMonth.from(it) == currentYearMonth }.values.flatten().size
                    Text(
                        text = "$sessionsInMonth seminar${if (sessionsInMonth == 1) "" else "s"} this month",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilledTonalButton(
                        onClick = onResetToday,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text("Today", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }

                    IconButton(
                        onClick = { onMonthChanged(currentYearMonth.minusMonths(1)) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Previous Month",
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = { onMonthChanged(currentYearMonth.plusMonths(1)) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Next Month",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            // Day of Week Initials Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                val daysOfWeek = listOf(
                    DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.TUESDAY,
                    DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY
                )
                daysOfWeek.forEach { dayOfWeek ->
                    Text(
                        text = dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(2).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 7x5 or 7x6 Calendar Grid
            val firstDayOfMonth = currentYearMonth.atDay(1)
            val firstDayOfWeekIndex = firstDayOfMonth.dayOfWeek.value % 7 // Sunday = 0
            val daysInMonth = currentYearMonth.lengthOfMonth()
            val prevMonth = currentYearMonth.minusMonths(1)
            val daysInPrevMonth = prevMonth.lengthOfMonth()

            val totalSlots = ((firstDayOfWeekIndex + daysInMonth + 6) / 7) * 7
            val today = LocalDate.now()

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (week in 0 until (totalSlots / 7)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        for (dayCol in 0..6) {
                            val slotIndex = week * 7 + dayCol
                            val dayNumber: Int
                            val cellDate: LocalDate
                            val isCurrentMonth: Boolean

                            if (slotIndex < firstDayOfWeekIndex) {
                                // Previous month trailing days
                                dayNumber = daysInPrevMonth - (firstDayOfWeekIndex - slotIndex - 1)
                                cellDate = prevMonth.atDay(dayNumber)
                                isCurrentMonth = false
                            } else if (slotIndex >= firstDayOfWeekIndex + daysInMonth) {
                                // Next month leading days
                                dayNumber = slotIndex - (firstDayOfWeekIndex + daysInMonth) + 1
                                cellDate = currentYearMonth.plusMonths(1).atDay(dayNumber)
                                isCurrentMonth = false
                            } else {
                                // Current month days
                                dayNumber = slotIndex - firstDayOfWeekIndex + 1
                                cellDate = currentYearMonth.atDay(dayNumber)
                                isCurrentMonth = true
                            }

                            val isSelected = cellDate == selectedDate
                            val isToday = cellDate == today
                            val sessionsOnDate = presentationsByDate[cellDate] ?: emptyList()

                            CalendarDayCell(
                                dayNumber = dayNumber,
                                isCurrentMonth = isCurrentMonth,
                                isSelected = isSelected,
                                isToday = isToday,
                                sessionCount = sessionsOnDate.size,
                                onClick = { onDateSelected(cellDate) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    dayNumber: Int,
    isCurrentMonth: Boolean,
    isSelected: Boolean,
    isToday: Boolean,
    sessionCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor by animateColorAsState(
        targetValue = when {
            isSelected -> MaterialTheme.colorScheme.primary
            isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            else -> Color.Transparent
        },
        label = "cellBackground"
    )

    val contentColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        !isCurrentMonth -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
        isToday -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurface
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .then(
                if (isToday && !isSelected) {
                    Modifier.border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                } else Modifier
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = dayNumber.toString(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                color = contentColor
            )

            // Presentation indicator dot / pill
            if (sessionCount > 0) {
                Spacer(modifier = Modifier.height(2.dp))
                if (sessionCount == 1) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.primary
                            )
                    )
                } else {
                    Surface(
                        shape = CircleShape,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.3f)
                        else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(12.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = sessionCount.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(7.dp))
            }
        }
    }
}

@Composable
private fun DayAgendaPresentationCard(
    presentation: PresentationModel,
    onPaperClick: (String) -> Unit,
    onSyncCalendar: (PresentationModel?) -> Unit,
    onRsvpClick: (PresentationModel) -> Unit
) {
    val scheduledTime = parsePresentationDateTime(presentation.scheduledAt)
    val timeLabel = scheduledTime?.format(DateTimeFormatter.ofPattern("h:mm a")) ?: "5:00 PM"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Time & Duration Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.AccessTime,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = timeLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "60 min",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                ) {
                    Text(
                        text = presentation.bibcode,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Paper Title
            Text(
                text = presentation.paperTitle ?: "Preprint Presentation",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            // Presenter info row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val presenterInitial = (presentation.presenterName?.take(1)
                    ?: presentation.presenterId.take(1)).uppercase()

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = presenterInitial,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Text(
                    text = "Presenter: ${presentation.presenterName ?: "Club Member"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Venue/Link if available
            if (!presentation.meetingLocation.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = presentation.meetingLocation!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { onPaperClick(presentation.bibcode) },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Read Paper", style = MaterialTheme.typography.labelMedium)
                }

                FilledTonalButton(
                    onClick = { onSyncCalendar(presentation) },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        Icons.Default.CalendarToday,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sync", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun SelectedDayEmptyCard(
    selectedDate: LocalDate,
    onScheduleClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.EventAvailable,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Text(
                text = "Open Schedule for ${selectedDate.format(DateTimeFormatter.ofPattern("MMM d"))}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "No discussion or presentation is planned for this day yet. You can schedule a preprint review or open Q&A session.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Button(
                onClick = onScheduleClick,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Schedule Seminar on This Date", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun MonthlyOverviewStatsCard(
    yearMonth: YearMonth,
    monthSessionCount: Int,
    onSyncAllMonth: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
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
                    text = "Sync Full Recurring Series",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Add all $monthSessionCount journal club sessions to your phone calendar in one tap.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            FilledTonalIconButton(
                onClick = onSyncAllMonth,
                modifier = Modifier.size(42.dp)
            ) {
                Icon(
                    Icons.Default.SyncAlt,
                    contentDescription = "Sync All Sessions",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

// Helpers
fun parsePresentationDateTime(scheduledAt: String?): LocalDateTime? {
    if (scheduledAt.isNullOrBlank()) return null
    return try {
        LocalDateTime.parse(scheduledAt)
    } catch (_: Exception) {
        try {
            ZonedDateTime.parse(scheduledAt).toLocalDateTime()
        } catch (_: Exception) {
            null
        }
    }
}

private fun formatAgendaDateHeader(date: LocalDate): String {
    val today = LocalDate.now()
    return when (date) {
        today -> "Today • ${date.format(DateTimeFormatter.ofPattern("MMMM d"))}"
        today.plusDays(1) -> "Tomorrow • ${date.format(DateTimeFormatter.ofPattern("MMMM d"))}"
        today.minusDays(1) -> "Yesterday • ${date.format(DateTimeFormatter.ofPattern("MMMM d"))}"
        else -> date.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy"))
    }
}

private fun getCountdownText(targetTime: LocalDateTime): String {
    val now = LocalDateTime.now()
    val days = ChronoUnit.DAYS.between(now.toLocalDate(), targetTime.toLocalDate())
    return when {
        days == 0L -> "Today"
        days == 1L -> "Tomorrow"
        days in 2..30 -> "In $days days"
        days < 0L -> "Past"
        else -> "In ${days / 7} weeks"
    }
}
