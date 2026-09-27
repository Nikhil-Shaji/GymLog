package com.gymlog.app.ui.screens.routines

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import com.gymlog.app.domain.search.ExerciseSearch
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gymlog.app.data.local.entities.ExerciseEntity
import com.gymlog.app.domain.model.MuscleGroup
import com.gymlog.app.ui.components.EmptyState
import com.gymlog.app.ui.components.IosGroupedCard
import com.gymlog.app.ui.components.IosPillButton
import com.gymlog.app.ui.components.IosSearchBar
import com.gymlog.app.ui.components.bodydiagram.BodyMuscleDiagramCard
import com.gymlog.app.ui.components.LoadingState
import com.gymlog.app.ui.components.SafeIntegerInputField
import com.gymlog.app.ui.theme.IosBlueDark
import com.gymlog.app.ui.theme.IosGreenDark
import com.gymlog.app.ui.theme.IosRedDark

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineEditScreen(
    viewModel: RoutineEditViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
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
                        // Cancel
                        TextButton(onClick = onBack) {
                            Text(
                                text = "Cancel",
                                style = MaterialTheme.typography.titleSmall,
                                color = IosBlueDark
                            )
                        }

                        // Title
                        Text(
                            text = if (uiState.routineId == 0L) "New Routine" else "Edit Routine",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        // Save
                        TextButton(
                            onClick = { viewModel.saveRoutine(onBack) },
                            enabled = uiState.name.isNotBlank()
                        ) {
                            Text(
                                text = "Save",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (uiState.name.isNotBlank()) IosBlueDark else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            )
                        }
                    }

                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        }
    ) { padding ->
        if (uiState.isLoading) {
            LoadingState(message = "Loading routine...")
        } else {
            val exerciseMap = remember(uiState.availableExercises) {
                uiState.availableExercises.associateBy { it.id }
            }
            val aggregatedPrimary = remember(uiState.exercises, exerciseMap) {
                uiState.exercises.flatMap { ex ->
                    exerciseMap[ex.exerciseId]?.primaryMuscleRegions() ?: emptyList()
                }.toSet()
            }
            val aggregatedSecondary = remember(uiState.exercises, exerciseMap, aggregatedPrimary) {
                uiState.exercises.flatMap { ex ->
                    exerciseMap[ex.exerciseId]?.secondaryMuscleRegions() ?: emptyList()
                }.filter { it !in aggregatedPrimary }.toSet()
            }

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

                    // Section 1: Routine Info (Inset Grouped)
                    item {
                        Column {
                            Text(
                                text = "ROUTINE DETAILS",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                letterSpacing = 0.5.sp,
                                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
                            )

                            IosGroupedCard {
                                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                                    Text(
                                        text = "NAME",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    BasicTextField(
                                        value = uiState.name,
                                        onValueChange = { viewModel.onNameChange(it) },
                                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                                        cursorBrush = SolidColor(IosBlueDark),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        decorationBox = { inner ->
                                            if (uiState.name.isEmpty()) {
                                                Text(
                                                    text = "e.g. Push Day A",
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                                )
                                            }
                                            inner()
                                        }
                                    )
                                }

                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 16.dp),
                                    thickness = 0.5.dp,
                                    color = MaterialTheme.colorScheme.outline
                                )

                                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                                    Text(
                                        text = "DESCRIPTION (OPTIONAL)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    BasicTextField(
                                        value = uiState.description,
                                        onValueChange = { viewModel.onDescriptionChange(it) },
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                                        cursorBrush = SolidColor(IosBlueDark),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        decorationBox = { inner ->
                                            if (uiState.description.isEmpty()) {
                                                Text(
                                                    text = "e.g. Chest, Shoulders & Triceps focus",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                                )
                                            }
                                            inner()
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Section 2: Exercises Header
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "EXERCISES (${uiState.exercises.size})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                letterSpacing = 0.5.sp
                            )
                            TextButton(onClick = { showAddExerciseSheet = true }) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = IosBlueDark, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add", color = IosBlueDark, style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    }

                    if (uiState.exercises.isEmpty()) {
                        item {
                            EmptyState(
                                title = "No Exercises Added",
                                message = "Tap 'Add' to choose exercises for this routine.",
                                icon = Icons.Default.FitnessCenter,
                                actionLabel = "Add Exercise",
                                onActionClick = { showAddExerciseSheet = true }
                            )
                        }
                    } else {
                        itemsIndexed(uiState.exercises, key = { index, item -> "${item.exerciseId}_$index" }) { index, ex ->
                            RoutineExerciseItemCard(
                                index = index,
                                exercise = ex,
                                totalCount = uiState.exercises.size,
                                onMoveUp = { viewModel.moveExerciseUp(index) },
                                onMoveDown = { viewModel.moveExerciseDown(index) },
                                onRemove = { viewModel.removeExercise(index) },
                                onUpdateDetails = { sets, minReps, maxReps, rest ->
                                    viewModel.updateExerciseDetails(index, sets, minReps, maxReps, rest)
                                }
                            )
                        }

                        if (aggregatedPrimary.isNotEmpty() || aggregatedSecondary.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(8.dp))
                                BodyMuscleDiagramCard(
                                    primaryMuscles = aggregatedPrimary,
                                    secondaryMuscles = aggregatedSecondary,
                                    title = "ROUTINE MUSCLE COVERAGE"
                                )
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(40.dp)) }
                }
            }
        }
    }

    if (showAddExerciseSheet) {
        AddExerciseBottomSheet(
            exercises = uiState.availableExercises,
            onDismiss = { showAddExerciseSheet = false },
            onSelectExercise = { ex ->
                viewModel.addExercise(ex)
                showAddExerciseSheet = false
            }
        )
    }
}

@Composable
fun RoutineExerciseItemCard(
    index: Int,
    exercise: EditableRoutineExercise,
    totalCount: Int,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit,
    onUpdateDetails: (sets: Int, minReps: Int, maxReps: Int, restSecs: Int) -> Unit
) {
    var setsStr by remember(exercise.targetSets) { mutableStateOf(exercise.targetSets.toString()) }
    var minRepsStr by remember(exercise.targetRepMin) { mutableStateOf(exercise.targetRepMin.toString()) }
    var maxRepsStr by remember(exercise.targetRepMax) { mutableStateOf(exercise.targetRepMax.toString()) }
    var restStr by remember(exercise.defaultRestSeconds) { mutableStateOf(exercise.defaultRestSeconds.toString()) }

    IosGroupedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${index + 1}. ${exercise.exerciseName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                // Reorder and Delete buttons
                IconButton(
                    onClick = onMoveUp,
                    enabled = index > 0,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.ArrowUpward,
                        contentDescription = "Move Up",
                        tint = if (index > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onMoveDown,
                    enabled = index < totalCount - 1,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.ArrowDownward,
                        contentDescription = "Move Down",
                        tint = if (index < totalCount - 1) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Remove",
                        tint = IosRedDark,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Inputs for Target Sets, Rep Range, Rest
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SafeIntegerInputField(
                    value = setsStr,
                    onValueChange = {
                        setsStr = it
                        val sets = it.toIntOrNull() ?: 3
                        onUpdateDetails(sets, minRepsStr.toIntOrNull() ?: 8, maxRepsStr.toIntOrNull() ?: 12, restStr.toIntOrNull() ?: 90)
                    },
                    label = "Sets",
                    modifier = Modifier.weight(1f)
                )
                SafeIntegerInputField(
                    value = minRepsStr,
                    onValueChange = {
                        minRepsStr = it
                        val minR = it.toIntOrNull() ?: 8
                        onUpdateDetails(setsStr.toIntOrNull() ?: 3, minR, maxRepsStr.toIntOrNull() ?: 12, restStr.toIntOrNull() ?: 90)
                    },
                    label = "Min",
                    modifier = Modifier.weight(1f)
                )
                SafeIntegerInputField(
                    value = maxRepsStr,
                    onValueChange = {
                        maxRepsStr = it
                        val maxR = it.toIntOrNull() ?: 12
                        onUpdateDetails(setsStr.toIntOrNull() ?: 3, minRepsStr.toIntOrNull() ?: 8, maxR, restStr.toIntOrNull() ?: 90)
                    },
                    label = "Max",
                    modifier = Modifier.weight(1f)
                )
                SafeIntegerInputField(
                    value = restStr,
                    onValueChange = {
                        restStr = it
                        val rest = it.toIntOrNull() ?: 90
                        onUpdateDetails(setsStr.toIntOrNull() ?: 3, minRepsStr.toIntOrNull() ?: 8, maxRepsStr.toIntOrNull() ?: 12, rest)
                    },
                    label = "Rest (s)",
                    modifier = Modifier.weight(1.2f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExerciseBottomSheet(
    exercises: List<ExerciseEntity>,
    onDismiss: () -> Unit,
    onSelectExercise: (ExerciseEntity) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filtered = exercises.filter {
        ExerciseSearch.matches(it.name, searchQuery)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .imePadding()
        ) {
            Text(
                text = "Select Exercise",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))
            IosSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it }
            )
            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(350.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.id }) { ex ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectExercise(ex) },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = ex.name,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = MuscleGroup.fromString(ex.muscleGroup).displayName,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = IosBlueDark
                            )
                        }
                    }
                }
            }
        }
    }
}
