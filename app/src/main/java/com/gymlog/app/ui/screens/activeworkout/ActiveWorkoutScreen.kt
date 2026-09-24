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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gymlog.app.data.local.entities.SetLogEntity
import com.gymlog.app.data.repository.FinishedWorkoutSummary
import com.gymlog.app.domain.calculations.TimerMath
import com.gymlog.app.domain.calculations.UnitConverter
import com.gymlog.app.domain.model.WeightUnit
import com.gymlog.app.ui.components.EmptyState
import com.gymlog.app.ui.components.LoadingState
import com.gymlog.app.ui.components.SafeDecimalInputField
import com.gymlog.app.ui.components.SafeIntegerInputField
import com.gymlog.app.ui.screens.routines.AddExerciseBottomSheet

@OptIn(ExperimentalMaterial3Api::class)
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
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = uiState.session?.name ?: "Active Workout",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = TimerMath.formatDuration(uiState.workoutDurationMillis),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                actions = {
                    TextButton(onClick = { showDiscardDialog = true }) {
                        Text("Discard", color = MaterialTheme.colorScheme.error)
                    }
                    Button(
                        onClick = { viewModel.finishWorkout() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text("Finish")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            // Rest Timer Sticky Overlay if active
            if (uiState.restTimerState.isRunning) {
                RestTimerBottomBar(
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
                        .padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item { Spacer(modifier = Modifier.height(4.dp)) }

                    // Workout Session Notes
                    item {
                        OutlinedTextField(
                            value = uiState.session?.note ?: "",
                            onValueChange = { viewModel.updateNote(it) },
                            label = { Text("Workout Notes (optional)") },
                            placeholder = { Text("e.g. Felt great today, increased bench press weight") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Exercises in workout
                    items(uiState.exercisesWithSets, key = { it.exerciseDetails.sessionExerciseId }) { item ->
                        ExerciseWorkoutCard(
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

                    // Add Exercise on the fly
                    item {
                        OutlinedButton(
                            onClick = { showAddExerciseSheet = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Add Exercise to Workout")
                        }
                    }

                    item { Spacer(modifier = Modifier.height(80.dp)) }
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
            title = { Text("Discard Workout?") },
            text = { Text("Are you sure you want to discard this in-progress workout? All logged sets will be deleted.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        viewModel.discardWorkout(onFinishOrDiscard)
                    }
                ) {
                    Text("Discard", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    uiState.finishSummary?.let { summary ->
        WorkoutSummaryDialog(
            summary = summary,
            unit = uiState.weightUnit,
            onDismiss = {
                viewModel.dismissFinishSummary(onFinishOrDiscard)
            }
        )
    }
}

@Composable
fun ExerciseWorkoutCard(
    item: ExerciseWithSets,
    unit: WeightUnit,
    context: Context,
    onSetChange: (setId: Long, weightText: String, repsText: String, isDone: Boolean) -> Unit,
    onAddSet: () -> Unit,
    onRemoveSet: (Long) -> Unit,
    onRemoveExercise: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.exerciseDetails.exerciseName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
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
                        Icon(Icons.Default.MoreVert, contentDescription = "Exercise Options")
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Remove Exercise", color = MaterialTheme.colorScheme.error) },
                            leadingIcon = {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            },
                            onClick = {
                                menuExpanded = false
                                onRemoveExercise()
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Set Rows Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("SET", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(36.dp), textAlign = TextAlign.Center)
                Text("PREVIOUS", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1.2f), textAlign = TextAlign.Center)
                Text(unit.symbol.uppercase(), style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1.2f), textAlign = TextAlign.Center)
                Text("REPS", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1.0f), textAlign = TextAlign.Center)
                Text("DONE", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(52.dp), textAlign = TextAlign.Center)
            }

            // Set Rows
            item.sets.forEachIndexed { index, setLog ->
                val prevSet = item.prevSessionSets.getOrNull(index)
                val prevHint = if (prevSet != null && prevSet.weightKg > 0) {
                    val prevDisplay = UnitConverter.kgToDisplay(prevSet.weightKg, unit)
                    "${prevDisplay.toInt()}x${prevSet.reps}"
                } else if (prevSet != null) {
                    "${prevSet.reps} reps"
                } else {
                    "-"
                }

                SetLogRow(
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

            Spacer(modifier = Modifier.height(8.dp))

            // Add Set Button
            TextButton(
                onClick = onAddSet,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Set")
            }
        }
    }
}

@Composable
fun SetLogRow(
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
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(36.dp),
            textAlign = TextAlign.Center
        )

        // Previous session hint
        Text(
            text = previousHint,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1.2f),
            textAlign = TextAlign.Center
        )

        // Weight Input
        SafeDecimalInputField(
            value = weightText,
            onValueChange = {
                weightText = it
                onUpdate(weightText, repsText, setLog.isDone)
            },
            placeholder = "0",
            modifier = Modifier
                .weight(1.2f)
                .padding(horizontal = 4.dp)
        )

        // Reps Input
        SafeIntegerInputField(
            value = repsText,
            onValueChange = {
                repsText = it
                onUpdate(weightText, repsText, setLog.isDone)
            },
            placeholder = "0",
            modifier = Modifier
                .weight(1.0f)
                .padding(horizontal = 4.dp)
        )

        // Checkbox with min 48dp touch target
        Box(
            modifier = Modifier.size(52.dp),
            contentAlignment = Alignment.Center
        ) {
            Checkbox(
                checked = setLog.isDone,
                onCheckedChange = { checked ->
                    onUpdate(weightText, repsText, checked)
                },
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.primary,
                    checkmarkColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    }
}

@Composable
fun RestTimerBottomBar(
    remainingSeconds: Int,
    onAdd15: () -> Unit,
    onSub15: () -> Unit,
    onSkip: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.primaryContainer,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Timer,
                    contentDescription = "Timer",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Rest: ${TimerMath.formatMMSS(remainingSeconds)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onSub15,
                    modifier = Modifier.height(36.dp)
                ) {
                    Text("-15s")
                }
                OutlinedButton(
                    onClick = onAdd15,
                    modifier = Modifier.height(36.dp)
                ) {
                    Text("+15s")
                }
                Button(
                    onClick = onSkip,
                    modifier = Modifier.height(36.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Skip")
                }
            }
        }
    }
}

@Composable
fun WorkoutSummaryDialog(
    summary: FinishedWorkoutSummary,
    unit: WeightUnit,
    onDismiss: () -> Unit
) {
    val displayVolume = UnitConverter.kgToDisplay(summary.totalVolumeKg, unit)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text("Workout Complete!")
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryStatRow("Duration", TimerMath.formatDuration(summary.durationMillis))
                SummaryStatRow("Total Volume", "${displayVolume.toInt()} ${unit.symbol}")
                SummaryStatRow("Sets Completed", "${summary.completedSets} / ${summary.totalSets}")
                if (summary.prCount > 0) {
                    SummaryStatRow("New Records (PRs)", "${summary.prCount} 🏆")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Great Job!")
            }
        }
    )
}

@Composable
fun SummaryStatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}
