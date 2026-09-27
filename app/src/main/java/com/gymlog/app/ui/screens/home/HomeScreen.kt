package com.gymlog.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gymlog.app.data.local.dao.ScheduleWithRoutine
import com.gymlog.app.data.local.entities.RoutineEntity
import com.gymlog.app.ui.components.IosGroupedCard
import com.gymlog.app.ui.components.IosLargeTitleHeader
import com.gymlog.app.ui.components.IosPillButton
import com.gymlog.app.ui.components.LoadingState
import com.gymlog.app.ui.theme.IosBlueDark
import com.gymlog.app.ui.theme.IosGreenDark
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onResumeWorkout: () -> Unit,
    onWorkoutStarted: () -> Unit,
    onNavigateToRoutines: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedDayForSchedule by remember { mutableStateOf<ScheduleWithRoutine?>(null) }

    val todayFormatted = remember {
        LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d"))
    }

    val dailyQuote = remember(todayFormatted) {
        com.gymlog.app.domain.model.DailyQuotes.getDailyQuote()
    }

    val headerTitle = if (!uiState.userName.isNullOrBlank()) {
        "Welcome back, ${uiState.userName}"
    } else {
        "GymLog"
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (uiState.isLoading) {
            LoadingState(message = "Loading gym dashboard...")
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Apple Large Title Header
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    IosLargeTitleHeader(
                        title = headerTitle,
                        subtitle = todayFormatted,
                        caption = if (uiState.showDailyQuote) dailyQuote else null
                    )
                }

                // 2. In-Progress Workout Live Activity Banner
                uiState.activeSession?.let { session ->
                    item {
                        IosLiveActivityWorkoutCard(
                            sessionName = session.name,
                            onResume = onResumeWorkout
                        )
                    }
                }

                // 3. Today's Routine Hero Card
                item {
                    TodayRoutineIosCard(
                        schedule = uiState.todaySchedule,
                        onStartWorkout = { routineId, name ->
                            viewModel.startWorkout(routineId, name, onWorkoutStarted)
                        },
                        onNavigateToRoutines = onNavigateToRoutines
                    )
                }

                // 4. Quick Action: Empty Workout
                item {
                    QuickActionCard(
                        title = "Empty Workout",
                        subtitle = "Start an empty session and log freely",
                        icon = Icons.Default.Add,
                        accentColor = IosBlueDark,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            viewModel.startWorkout(null, "Quick Workout", onWorkoutStarted)
                        }
                    )
                }

                // 5. Weekly Schedule Header
                item {
                    Column(modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)) {
                        Text(
                            text = "WEEKLY SCHEDULE",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                // 6. Inset Grouped Weekly Schedule Card (Apple HIG grouped list)
                item {
                    IosGroupedCard {
                        uiState.weekSchedule.forEachIndexed { index, entry ->
                            val isToday = entry.dayOfWeek == uiState.todayDayOfWeek
                            val showDivider = index < uiState.weekSchedule.size - 1

                            IosScheduleDayRow(
                                entry = entry,
                                isToday = isToday,
                                showDivider = showDivider,
                                onClick = { selectedDayForSchedule = entry }
                            )
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(28.dp)) }
            }
        }
    }

    selectedDayForSchedule?.let { entry ->
        IosAssignRoutineDialog(
            entry = entry,
            availableRoutines = uiState.availableRoutines,
            onDismiss = { selectedDayForSchedule = null },
            onSelect = { routineId ->
                viewModel.assignRoutineToDay(entry.dayOfWeek, routineId)
                selectedDayForSchedule = null
            }
        )
    }
}

/**
 * Apple Live Activity Card for In-Progress Workout.
 */
@Composable
fun IosLiveActivityWorkoutCard(
    sessionName: String,
    onResume: () -> Unit
) {
    IosGroupedCard(
        backgroundColor = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(IosGreenDark)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "WORKOUT IN PROGRESS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = IosGreenDark,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = sessionName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(14.dp))
            IosPillButton(
                text = "Resume Workout",
                icon = Icons.Default.PlayArrow,
                containerColor = IosGreenDark,
                contentColor = Color.Black,
                onClick = onResume,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Apple HIG Today Routine Hero Card.
 */
@Composable
fun TodayRoutineIosCard(
    schedule: ScheduleWithRoutine?,
    onStartWorkout: (Long?, String) -> Unit,
    onNavigateToRoutines: () -> Unit
) {
    val routineName = schedule?.routineName
    val isRestDay = routineName == null

    IosGroupedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = "TODAY'S PLAN",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (isRestDay) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(IosBlueDark.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Bed,
                            contentDescription = null,
                            tint = IosBlueDark,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Rest Day",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Recovery & muscle repair",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                IosPillButton(
                    text = "Choose Workout Anyway",
                    containerColor = MaterialTheme.colorScheme.outlineVariant,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    onClick = onNavigateToRoutines,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(IosGreenDark.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.FitnessCenter,
                            contentDescription = null,
                            tint = IosGreenDark,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = routineName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Scheduled Routine",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                IosPillButton(
                    text = "Start Workout",
                    icon = Icons.Default.PlayArrow,
                    containerColor = IosGreenDark,
                    contentColor = Color.Black,
                    onClick = { onStartWorkout(schedule.routineId, routineName) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                IosPillButton(
                    text = "Choose Workout Anyway",
                    containerColor = MaterialTheme.colorScheme.outlineVariant,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    onClick = onNavigateToRoutines,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * Quick Action Card in iOS Inset style.
 */
@Composable
fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            ),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Row in the Weekly Schedule Inset Grouped Table.
 */
@Composable
fun IosScheduleDayRow(
    entry: ScheduleWithRoutine,
    isToday: Boolean,
    showDivider: Boolean,
    onClick: () -> Unit
) {
    val dayName = DayOfWeek.of(entry.dayOfWeek).getDisplayName(TextStyle.FULL, Locale.getDefault())
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = dayName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                    color = if (isToday) IosGreenDark else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.width(110.dp)
                )
                if (isToday) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(IosGreenDark.copy(alpha = 0.2f))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "TODAY",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = IosGreenDark
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = entry.routineName ?: "Rest Day",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (entry.routineName != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 16.dp),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}

/**
 * Apple-style Routine Assignment Dialog.
 */
@Composable
fun IosAssignRoutineDialog(
    entry: ScheduleWithRoutine,
    availableRoutines: List<RoutineEntity>,
    onDismiss: () -> Unit,
    onSelect: (Long?) -> Unit
) {
    val dayName = DayOfWeek.of(entry.dayOfWeek).getDisplayName(TextStyle.FULL, Locale.getDefault())
    var selectedRoutineId by remember { mutableStateOf(entry.routineId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(16.dp),
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        title = {
            Text(
                text = "Schedule for $dayName",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Option: Rest Day
                IosDialogOptionRow(
                    label = "Rest Day",
                    isSelected = selectedRoutineId == null,
                    onClick = { selectedRoutineId = null }
                )

                availableRoutines.forEach { routine ->
                    IosDialogOptionRow(
                        label = routine.name,
                        isSelected = selectedRoutineId == routine.id,
                        onClick = { selectedRoutineId = routine.id }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSelect(selectedRoutineId) }
            ) {
                Text(
                    text = "Done",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = IosBlueDark
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancel",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    )
}

@Composable
private fun IosDialogOptionRow(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
        )
        if (isSelected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Selected",
                tint = IosBlueDark,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
