package com.gymlog.app.ui.screens.activeworkout

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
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
import com.gymlog.app.ui.components.PlateCalculatorBottomSheet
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
    var plateCalcTargetWeightKg by remember { mutableStateOf<Double?>(null) }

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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Undo Affordance Banner (~3.5s Snackbar-style)
                AnimatedVisibility(
                    visible = uiState.undoState != null,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
                    uiState.undoState?.let { undo ->
                        IosUndoBanner(
                            message = "${undo.exerciseName} Set ${undo.setNumber} logged",
                            onUndo = { viewModel.undoLastCompletedSet(context) },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }
                }

                // Apple Live Activity Style Floating Rest Timer
                if (uiState.restTimerState.isRunning) {
                    IosFloatingRestTimer(
                        remainingSeconds = uiState.restTimerState.remainingSeconds,
                        isOvertime = uiState.restTimerState.isOvertime,
                        overtimeSeconds = uiState.restTimerState.overtimeSeconds,
                        onAdd15 = { viewModel.addRestTime(context, 15) },
                        onSub15 = { viewModel.addRestTime(context, -15) },
                        onSkip = { viewModel.skipRestTimer(context) }
                    )
                }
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
                            onSetChange = { setId, setNumber, exerciseName, weightText, repsText, isDone ->
                                viewModel.onSetFieldChange(
                                    setId,
                                    setNumber,
                                    exerciseName,
                                    weightText,
                                    repsText,
                                    null,
                                    isDone,
                                    context,
                                    item.exerciseDetails.defaultRestSeconds
                                )
                            },
                            onSetTypeChange = { setId, setType ->
                                viewModel.updateSetType(setId, setType)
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
                            },
                            onOpenPlateCalculator = { targetKg ->
                                plateCalcTargetWeightKg = targetKg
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

    if (plateCalcTargetWeightKg != null) {
        PlateCalculatorBottomSheet(
            targetWeightKg = plateCalcTargetWeightKg!!,
            barWeightKg = uiState.barWeightKg,
            availablePlatesKg = uiState.availablePlatesKg,
            unit = uiState.weightUnit,
            onDismiss = { plateCalcTargetWeightKg = null }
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
    onSetChange: (setId: Long, setNumber: Int, exerciseName: String, weightText: String, repsText: String, isDone: Boolean) -> Unit,
    onSetTypeChange: (setId: Long, setType: String) -> Unit,
    onAddSet: () -> Unit,
    onRemoveSet: (Long) -> Unit,
    onRemoveExercise: () -> Unit,
    onOpenPlateCalculator: ((Double) -> Unit)? = null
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

            // Partition previous session sets by warm-up vs working/drop/failure sets
            val prevWarmups = item.prevSessionSets.filter { it.setType == "WARMUP" }
            val prevWorkings = item.prevSessionSets.filter { it.setType != "WARMUP" }

            var warmupCounter = 0
            var workingCounter = 0
            val setBadges = item.sets.map { setLog ->
                when (setLog.setType) {
                    "WARMUP" -> {
                        warmupCounter++
                        "W"
                    }
                    "DROP" -> {
                        workingCounter++
                        "D"
                    }
                    "FAILURE" -> {
                        workingCounter++
                        "F"
                    }
                    else -> {
                        workingCounter++
                        "$workingCounter"
                    }
                }
            }

            var currentWarmupIndex = 0
            var currentWorkingIndex = 0

            // Set Rows
            item.sets.forEachIndexed { index, setLog ->
                val isWarmup = setLog.setType == "WARMUP"
                val prevSet = if (isWarmup) {
                    val idx = currentWarmupIndex++
                    prevWarmups.getOrNull(idx) ?: prevWarmups.lastOrNull()
                } else {
                    val idx = currentWorkingIndex++
                    prevWorkings.getOrNull(idx) ?: prevWorkings.lastOrNull()
                }

                val prevHint = if (prevSet != null && prevSet.weightKg > 0) {
                    val prevDisplay = UnitConverter.kgToDisplay(prevSet.weightKg, unit)
                    "${prevDisplay.toInt()} × ${prevSet.reps}"
                } else if (prevSet != null) {
                    "${prevSet.reps} reps"
                } else {
                    "-"
                }

                val ghostWeight = if (prevSet != null && prevSet.weightKg > 0.0) {
                    UnitConverter.formatWeightValueOnly(prevSet.weightKg, unit)
                } else {
                    ""
                }
                val ghostReps = if (prevSet != null && prevSet.reps > 0) {
                    prevSet.reps.toString()
                } else {
                    ""
                }

                IosSetRow(
                    displayBadge = setBadges[index],
                    setType = setLog.setType,
                    setNumber = index + 1,
                    exerciseName = item.exerciseDetails.exerciseName,
                    setLog = setLog,
                    previousHint = prevHint,
                    ghostWeight = ghostWeight,
                    ghostReps = ghostReps,
                    unit = unit,
                    onUpdate = { wText, rText, done ->
                        onSetChange(setLog.id, index + 1, item.exerciseDetails.exerciseName, wText, rText, done)
                    },
                    onSetTypeChange = { newType ->
                        onSetTypeChange(setLog.id, newType)
                    },
                    onDelete = { onRemoveSet(setLog.id) },
                    onOpenPlateCalculator = onOpenPlateCalculator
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
 * Clean Apple-style Set Row with interactive set type tagging, ghost placeholder hints, and one-tap autofill.
 */
@Composable
fun IosSetRow(
    displayBadge: String,
    setType: String,
    setNumber: Int,
    exerciseName: String,
    setLog: SetLogEntity,
    previousHint: String,
    ghostWeight: String,
    ghostReps: String,
    unit: WeightUnit,
    onUpdate: (weightText: String, repsText: String, isDone: Boolean) -> Unit,
    onSetTypeChange: (String) -> Unit,
    onDelete: () -> Unit,
    onOpenPlateCalculator: ((Double) -> Unit)? = null
) {
    var weightText by remember(setLog.id, setLog.weightKg, unit) {
        mutableStateOf(UnitConverter.formatWeightValueOnly(setLog.weightKg, unit))
    }
    var repsText by remember(setLog.id, setLog.reps) {
        mutableStateOf(if (setLog.reps > 0) setLog.reps.toString() else "")
    }
    var showTypeMenu by remember { mutableStateOf(false) }

    val (badgeBg, badgeTextCol) = when (setType) {
        "WARMUP" -> Pair(
            Color(0xFFFF9800).copy(alpha = 0.18f),
            Color(0xFFFF9800)
        )
        "DROP" -> Pair(
            Color(0xFFAB47BC).copy(alpha = 0.18f),
            Color(0xFFBA68C8)
        )
        "FAILURE" -> Pair(
            Color(0xFFEF5350).copy(alpha = 0.18f),
            Color(0xFFE57373)
        )
        else -> Pair(
            Color.Transparent,
            MaterialTheme.colorScheme.onSurface
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Interactive Set badge with Dropdown
        Box(
            modifier = Modifier.width(36.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                onClick = { showTypeMenu = true },
                shape = RoundedCornerShape(8.dp),
                color = badgeBg,
                modifier = Modifier.size(28.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = displayBadge,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = badgeTextCol
                    )
                }
            }

            DropdownMenu(
                expanded = showTypeMenu,
                onDismissRequest = { showTypeMenu = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Normal Working Set") },
                    leadingIcon = {
                        Text("1", fontWeight = FontWeight.Bold, modifier = Modifier.width(24.dp), textAlign = TextAlign.Center)
                    },
                    onClick = {
                        onSetTypeChange("WORKING")
                        showTypeMenu = false
                    }
                )
                DropdownMenuItem(
                    text = { Text("Warm-up (W)") },
                    leadingIcon = {
                        Text("W", fontWeight = FontWeight.Bold, color = Color(0xFFFF9800), modifier = Modifier.width(24.dp), textAlign = TextAlign.Center)
                    },
                    onClick = {
                        onSetTypeChange("WARMUP")
                        showTypeMenu = false
                    }
                )
                DropdownMenuItem(
                    text = { Text("Drop Set (D)") },
                    leadingIcon = {
                        Text("D", fontWeight = FontWeight.Bold, color = Color(0xFFBA68C8), modifier = Modifier.width(24.dp), textAlign = TextAlign.Center)
                    },
                    onClick = {
                        onSetTypeChange("DROP")
                        showTypeMenu = false
                    }
                )
                DropdownMenuItem(
                    text = { Text("To Failure (F)") },
                    leadingIcon = {
                        Text("F", fontWeight = FontWeight.Bold, color = Color(0xFFE57373), modifier = Modifier.width(24.dp), textAlign = TextAlign.Center)
                    },
                    onClick = {
                        onSetTypeChange("FAILURE")
                        showTypeMenu = false
                    }
                )
                HorizontalDivider()
                DropdownMenuItem(
                    text = { Text("Delete Set", color = IosRedDark) },
                    leadingIcon = {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = IosRedDark, modifier = Modifier.size(20.dp))
                    },
                    onClick = {
                        showTypeMenu = false
                        onDelete()
                    }
                )
            }
        }

        // Previous session hint
        Text(
            text = previousHint,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.weight(1.2f),
            textAlign = TextAlign.Center
        )

        // Weight Input (iOS compact numeric cell with ghost placeholder and plate calculator affordance)
        IosNumericInputCell(
            value = weightText,
            onValueChange = {
                weightText = it
                onUpdate(weightText, repsText, setLog.isDone)
            },
            placeholder = ghostWeight,
            isDecimal = true,
            trailingIcon = Icons.Default.FitnessCenter,
            onTrailingIconClick = onOpenPlateCalculator?.let { openCalc ->
                {
                    val enteredWeight = UnitConverter.parseInputWeight(weightText)
                    val targetKg = when {
                        enteredWeight != null && enteredWeight > 0.0 -> {
                            UnitConverter.displayToKg(enteredWeight, unit)
                        }
                        ghostWeight.isNotBlank() && UnitConverter.parseInputWeight(ghostWeight) != null -> {
                            UnitConverter.displayToKg(UnitConverter.parseInputWeight(ghostWeight)!!, unit)
                        }
                        else -> 0.0
                    }
                    openCalc(targetKg)
                }
            },
            modifier = Modifier
                .weight(1.2f)
                .padding(horizontal = 4.dp)
                .alpha(if (setType == "WARMUP") 0.85f else 1.0f)
        )

        // Reps Input (iOS compact numeric cell with ghost placeholder)
        IosNumericInputCell(
            value = repsText,
            onValueChange = {
                repsText = it
                onUpdate(weightText, repsText, setLog.isDone)
            },
            placeholder = ghostReps,
            isDecimal = false,
            modifier = Modifier
                .weight(1.0f)
                .padding(horizontal = 4.dp)
                .alpha(if (setType == "WARMUP") 0.85f else 1.0f)
        )

        // Apple HIG Checkmark with Haptic Feedback & One-Tap Autofill
        Box(
            modifier = Modifier.width(44.dp),
            contentAlignment = Alignment.Center
        ) {
            IosSetCheckmark(
                checked = setLog.isDone,
                onCheckedChange = { checked ->
                    if (checked) {
                        // Autofill only into genuinely empty fields; do NOT overwrite already typed values
                        val filledWeight = if (weightText.isBlank() && ghostWeight.isNotBlank()) ghostWeight else weightText
                        val filledReps = if (repsText.isBlank() && ghostReps.isNotBlank()) ghostReps else repsText

                        if (filledWeight != weightText) {
                            weightText = filledWeight
                        }
                        if (filledReps != repsText) {
                            repsText = filledReps
                        }
                        onUpdate(filledWeight, filledReps, true)
                    } else {
                        onUpdate(weightText, repsText, false)
                    }
                }
            )
        }
    }
}

/**
 * Apple-style floating Undo Banner shown for ~3.5 seconds after completing a set.
 */
@Composable
fun IosUndoBanner(
    message: String,
    onUndo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    Surface(
        modifier = modifier
            .shadow(12.dp, shape = RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF2C2C2E).copy(alpha = 0.96f),
        border = BorderStroke(0.5.dp, Color(0xFF48484A))
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(IosGreenDark.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = IosGreenDark,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Undo",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = IosOrangeDark,
                modifier = Modifier
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onUndo()
                        }
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp)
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
