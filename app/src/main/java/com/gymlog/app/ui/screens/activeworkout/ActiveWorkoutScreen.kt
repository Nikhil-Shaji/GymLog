package com.gymlog.app.ui.screens.activeworkout

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gymlog.app.data.local.entities.SetLogEntity
import com.gymlog.app.data.repository.FinishedWorkoutSummary
import com.gymlog.app.domain.calculations.TimerMath
import com.gymlog.app.domain.calculations.UnitConverter
import com.gymlog.app.domain.model.WeightUnit
import com.gymlog.app.ui.components.EmptyState
import com.gymlog.app.ui.components.IosFloatingRestTimer
import com.gymlog.app.ui.components.IosGroupedCard
import com.gymlog.app.ui.components.IosNumericInputCell
import com.gymlog.app.ui.components.IosPillButton
import com.gymlog.app.ui.components.IosSetCheckmark
import com.gymlog.app.ui.components.LoadingState
import com.gymlog.app.ui.screens.routines.AddExerciseBottomSheet
import com.gymlog.app.ui.theme.IosBlueDark
import com.gymlog.app.ui.theme.IosGreenDark
import com.gymlog.app.ui.theme.IosOrangeDark
import com.gymlog.app.ui.theme.IosRedDark

@Composable
fun ActiveWorkoutScreen(
    viewModel: ActiveWorkoutViewModel,
    onFinishOrDiscard: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var showDiscardDialog by remember { mutableStateOf(false) }
    var showAddExerciseSheet by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            // Apple Modal Style Navigation Header
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 0.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Discard / Cancel Button
                        TextButton(
                            onClick = { showDiscardDialog = true }
                        ) {
                            Text(
                                text = "Discard",
                                style = MaterialTheme.typography.titleSmall,
                                color = IosRedDark
                            )
                        }

                        // Center: Session title & Live Duration
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = uiState.session?.name ?: "Workout",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Text(
                                text = TimerMath.formatDuration(uiState.workoutDurationMillis),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = IosGreenDark
                            )
                        }

                        // Finish Pill Button
                        Box(
                            modifier = Modifier
                                .height(34.dp)
                                .clip(RoundedCornerShape(17.dp))
                                .background(IosGreenDark)
                                .clickable { viewModel.finishWorkout() }
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Finish",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                    }

                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        },
        bottomBar = {
            // Apple Live Activity Style Floating Rest Timer
            if (uiState.restTimerState.isRunning) {
                IosFloatingRestTimer(
                    remainingSeconds = uiState.restTimerState.remainingSeconds,
                    onAdd15 = { viewModel.addRestTime(context, 15) },
                    onSub15 = { viewModel.addRestTime(context, -15) },
                    onSkip = { viewModel.skipRestTimer(context) }
                )
            }
        }
    ) { padding ->
        if (uiState.isLoading) {
            LoadingState(message = "Loading workout...")
        } else if (uiState.session == null) {
            EmptyState(
                title = "No Active Workout",
                message = "Start a workout from Home or Routines to begin logging.",
                actionLabel = "Go Back",
                onActionClick = onFinishOrDiscard,
                modifier = Modifier.padding(padding)
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item { Spacer(modifier = Modifier.height(4.dp)) }

                    // Workout Session Notes (iOS Inset Input)
                    item {
                        IosWorkoutNoteInput(
                            note = uiState.session?.note ?: "",
                            onNoteChange = { viewModel.updateNote(it) }
                        )
                    }

                    // Exercises in workout
                    items(uiState.exercisesWithSets, key = { it.exerciseDetails.sessionExerciseId }) { item ->
                        ExerciseWorkoutIosCard(
                            item = item,
                            unit = uiState.weightUnit,
                            context = context,
                            onSetChange = { setId, weightText, repsText, isDone ->
                                viewModel.onSetFieldChange(
                                    setId,
                                    weightText,
                                    repsText,
                                    null,
                                    isDone,
                                    context,
                                    item.exerciseDetails.defaultRestSeconds
                                )
                            },
                            onAddSet = {
                                viewModel.addSet(
                                    item.exerciseDetails.sessionExerciseId,
                                    item.sets,
                                    item.exerciseDetails.defaultRestSeconds
                                )
                            },
                            onRemoveSet = { setId ->
                                viewModel.removeSet(setId)
                            },
                            onRemoveExercise = {
                                viewModel.removeExercise(item.exerciseDetails.sessionExerciseId)
                            }
                        )
                    }

                    // Add Exercise Action Pill Button
                    item {
                        IosPillButton(
                            text = "Add Exercise",
                            icon = Icons.Default.Add,
                            containerColor = MaterialTheme.colorScheme.outlineVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            onClick = { showAddExerciseSheet = true },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item { Spacer(modifier = Modifier.height(88.dp)) }
                }
            }
        }
    }

    if (showAddExerciseSheet) {
        AddExerciseBottomSheet(
            exercises = uiState.availableExercises,
            onDismiss = { showAddExerciseSheet = false },
            onSelectExercise = { ex ->
                viewModel.addExercise(ex.id)
                showAddExerciseSheet = false
            }
        )
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            shape = RoundedCornerShape(16.dp),
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            title = {
                Text(
                    text = "Discard Workout?",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to discard this in-progress workout? All logged sets will be deleted.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        viewModel.discardWorkout(onFinishOrDiscard)
                    }
                ) {
                    Text(
                        text = "Discard",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = IosRedDark
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text(
                        text = "Cancel",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )
    }

    uiState.finishSummary?.let { summary ->
        IosWorkoutSummaryDialog(
            summary = summary,
            unit = uiState.weightUnit,
            onDismiss = {
                viewModel.dismissFinishSummary(onFinishOrDiscard)
            }
        )
    }
}

/**
 * Apple Inset Note Input Field.
 */
@Composable
private fun IosWorkoutNoteInput(
    note: String,
    onNoteChange: (String) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        BasicTextField(
            value = note,
            onValueChange = onNoteChange,
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurface
            ),
            cursorBrush = SolidColor(IosBlueDark),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            decorationBox = { innerTextField ->
                if (note.isEmpty()) {
                    Text(
                        text = "Workout Notes (optional)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
                innerTextField()
            }
        )
    }
}

/**
 * Apple HIG Inset Grouped Exercise Card.
 */
@Composable
fun ExerciseWorkoutIosCard(
    item: ExerciseWithSets,
    unit: WeightUnit,
    context: Context,
    onSetChange: (setId: Long, weightText: String, repsText: String, isDone: Boolean) -> Unit,
    onAddSet: () -> Unit,
    onRemoveSet: (Long) -> Unit,
    onRemoveExercise: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    IosGroupedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Header: Exercise Title, Muscle / Rest info, Options
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.exerciseDetails.exerciseName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${item.exerciseDetails.muscleGroup} • Rest ${item.exerciseDetails.defaultRestSeconds}s",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(
                            Icons.Default.MoreVert,
                            contentDescription = "Options",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Remove Exercise", color = IosRedDark) },
                            leadingIcon = {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = IosRedDark)
                            },
                            onClick = {
                                menuExpanded = false
                                onRemoveExercise()
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Set Table Columns Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SET",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(36.dp),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "PREVIOUS",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1.2f),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = unit.symbol.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1.2f),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "REPS",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1.0f),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "✓",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(44.dp),
                    textAlign = TextAlign.Center
                )
            }

            // Set Rows
            item.sets.forEachIndexed { index, setLog ->
                val prevSet = item.prevSessionSets.getOrNull(index)
                val prevHint = if (prevSet != null && prevSet.weightKg > 0) {
                    val prevDisplay = UnitConverter.kgToDisplay(prevSet.weightKg, unit)
                    "${prevDisplay.toInt()} × ${prevSet.reps}"
                } else if (prevSet != null) {
                    "${prevSet.reps} reps"
                } else {
                    "-"
                }

                IosSetRow(
                    setNumber = index + 1,
                    setLog = setLog,
                    previousHint = prevHint,
                    unit = unit,
                    onUpdate = { wText, rText, done ->
                        onSetChange(setLog.id, wText, rText, done)
                    },
                    onDelete = { onRemoveSet(setLog.id) }
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Add Set Action
            TextButton(
                onClick = onAddSet,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = IosBlueDark,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Add Set",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = IosBlueDark
                )
            }
        }
    }
}

/**
 * Clean Apple-style Set Row with Haptic Checkmark and compact inputs.
 */
@Composable
fun IosSetRow(
    setNumber: Int,
    setLog: SetLogEntity,
    previousHint: String,
    unit: WeightUnit,
    onUpdate: (weightText: String, repsText: String, isDone: Boolean) -> Unit,
    onDelete: () -> Unit
) {
    var weightText by remember(setLog.weightKg, unit) {
        mutableStateOf(UnitConverter.formatWeightValueOnly(setLog.weightKg, unit))
    }
    var repsText by remember(setLog.reps) {
        mutableStateOf(if (setLog.reps > 0) setLog.reps.toString() else "")
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Set number badge
        Text(
            text = "$setNumber",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(36.dp),
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface
        )

        // Previous session hint
        Text(
            text = previousHint,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.weight(1.2f),
            textAlign = TextAlign.Center
        )

        // Weight Input (iOS compact numeric cell)
        IosNumericInputCell(
            value = weightText,
            onValueChange = {
                weightText = it
                onUpdate(weightText, repsText, setLog.isDone)
            },
            placeholder = "0",
            isDecimal = true,
            modifier = Modifier
                .weight(1.2f)
                .padding(horizontal = 4.dp)
        )

        // Reps Input (iOS compact numeric cell)
        IosNumericInputCell(
            value = repsText,
            onValueChange = {
                repsText = it
                onUpdate(weightText, repsText, setLog.isDone)
            },
            placeholder = "0",
            isDecimal = false,
            modifier = Modifier
                .weight(1.0f)
                .padding(horizontal = 4.dp)
        )

        // Apple HIG Checkmark with Haptic Feedback
        Box(
            modifier = Modifier.width(44.dp),
            contentAlignment = Alignment.Center
        ) {
            IosSetCheckmark(
                checked = setLog.isDone,
                onCheckedChange = { checked ->
                    onUpdate(weightText, repsText, checked)
                }
            )
        }
    }
}

/**
 * Apple Fitness Style Workout Complete Summary Dialog.
 */
@Composable
fun IosWorkoutSummaryDialog(
    summary: FinishedWorkoutSummary,
    unit: WeightUnit,
    onDismiss: () -> Unit
) {
    val displayVolume = UnitConverter.kgToDisplay(summary.totalVolumeKg, unit)

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(IosOrangeDark.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = IosOrangeDark,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Workout Complete",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IosSummaryStatRow("Duration", TimerMath.formatDuration(summary.durationMillis))
                IosSummaryStatRow("Total Volume", "${displayVolume.toInt()} ${unit.symbol}")
                IosSummaryStatRow("Sets Completed", "${summary.completedSets} / ${summary.totalSets}")
                if (summary.prCount > 0) {
                    IosSummaryStatRow("New Records (PRs)", "${summary.prCount} 🏆")
                }
            }
        },
        confirmButton = {
            IosPillButton(
                text = "Done",
                containerColor = IosGreenDark,
                contentColor = Color.Black,
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
        }
    )
}

@Composable
fun IosSummaryStatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
