package com.gymlog.app.ui.screens.routines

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gymlog.app.data.local.entities.ExerciseEntity
import com.gymlog.app.domain.model.MuscleGroup
import com.gymlog.app.ui.components.EmptyState
import com.gymlog.app.ui.components.LoadingState
import com.gymlog.app.ui.components.SafeIntegerInputField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineEditScreen(
    viewModel: RoutineEditViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var showAddExerciseSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (uiState.routineId == 0L) "Create Routine" else "Edit Routine") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.saveRoutine(onBack) },
                        enabled = uiState.name.isNotBlank()
                    ) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = "Save Routine",
                            tint = if (uiState.name.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        if (uiState.isLoading) {
            LoadingState(message = "Loading routine...")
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = uiState.name,
                            onValueChange = { viewModel.onNameChange(it) },
                            label = { Text("Routine Name *") },
                            placeholder = { Text("e.g. Push Day, Upper Body") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = uiState.description,
                            onValueChange = { viewModel.onDescriptionChange(it) },
                            label = { Text("Description (Optional)") },
                            placeholder = { Text("e.g. Focus on chest, shoulders & triceps") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Exercises (${uiState.exercises.size})",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Button(
                                onClick = { showAddExerciseSheet = true },
                                modifier = Modifier.height(40.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add")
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

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${index + 1}. ${exercise.exerciseName}",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )

                // Reorder and Delete buttons
                IconButton(
                    onClick = onMoveUp,
                    enabled = index > 0,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        Icons.Default.ArrowUpward,
                        contentDescription = "Move Up",
                        tint = if (index > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                    )
                }
                IconButton(
                    onClick = onMoveDown,
                    enabled = index < totalCount - 1,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        Icons.Default.ArrowDownward,
                        contentDescription = "Move Down",
                        tint = if (index < totalCount - 1) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                    )
                }
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Remove",
                        tint = MaterialTheme.colorScheme.error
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
                    label = "Min Reps",
                    modifier = Modifier.weight(1f)
                )
                SafeIntegerInputField(
                    value = maxRepsStr,
                    onValueChange = {
                        maxRepsStr = it
                        val maxR = it.toIntOrNull() ?: 12
                        onUpdateDetails(setsStr.toIntOrNull() ?: 3, minRepsStr.toIntOrNull() ?: 8, maxR, restStr.toIntOrNull() ?: 90)
                    },
                    label = "Max Reps",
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
        searchQuery.isBlank() || it.name.contains(searchQuery, ignoreCase = true)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .imePadding()
        ) {
            Text(
                text = "Select Exercise",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search exercises...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(350.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filtered, key = { it.id }) { ex ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectExercise(ex) },
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = ex.name,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = MuscleGroup.fromString(ex.muscleGroup).displayName,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
