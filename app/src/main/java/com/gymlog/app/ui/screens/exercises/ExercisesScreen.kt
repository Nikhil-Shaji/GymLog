package com.gymlog.app.ui.screens.exercises

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gymlog.app.data.local.entities.ExerciseEntity
import com.gymlog.app.domain.model.Equipment
import com.gymlog.app.domain.model.MuscleGroup
import com.gymlog.app.ui.components.EmptyState
import com.gymlog.app.ui.components.LoadingState
import com.gymlog.app.ui.components.SafeIntegerInputField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExercisesScreen(
    viewModel: ExercisesViewModel,
    onExerciseClick: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingExercise by remember { mutableStateOf<ExerciseEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Exercise Library") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                actions = {
                    IconButton(onClick = { viewModel.toggleShowArchived() }) {
                        Icon(
                            imageVector = if (uiState.showArchived) Icons.Default.Unarchive else Icons.Default.Archive,
                            contentDescription = "Toggle Archived",
                            tint = if (uiState.showArchived) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Custom Exercise")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Search Input
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.onSearchQueryChange(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Search exercises...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true
            )

            // Muscle Group Filters
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.selectedMuscleGroup == null,
                    onClick = { viewModel.onMuscleGroupSelect(null) },
                    label = { Text("All") }
                )
                MuscleGroup.entries.forEach { group ->
                    FilterChip(
                        selected = uiState.selectedMuscleGroup == group,
                        onClick = {
                            viewModel.onMuscleGroupSelect(if (uiState.selectedMuscleGroup == group) null else group)
                        },
                        label = { Text(group.displayName) }
                    )
                }
            }

            if (uiState.isLoading) {
                LoadingState(message = "Loading exercises...")
            } else if (uiState.exercises.isEmpty()) {
                EmptyState(
                    title = "No Exercises Found",
                    message = if (uiState.searchQuery.isNotBlank() || uiState.selectedMuscleGroup != null)
                        "Try clearing search or filters."
                    else
                        "Tap the + button to add a custom exercise.",
                    icon = Icons.Default.FitnessCenter,
                    actionLabel = if (uiState.searchQuery.isNotBlank() || uiState.selectedMuscleGroup != null) "Clear Filters" else null,
                    onActionClick = {
                        viewModel.onSearchQueryChange("")
                        viewModel.onMuscleGroupSelect(null)
                    }
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item { Spacer(modifier = Modifier.height(4.dp)) }
                    items(uiState.exercises, key = { it.id }) { exercise ->
                        ExerciseItemCard(
                            exercise = exercise,
                            onClick = { onExerciseClick(exercise.id) },
                            onEdit = { editingExercise = exercise },
                            onToggleArchive = { viewModel.toggleArchive(exercise) },
                            onDelete = { viewModel.deleteCustomExercise(exercise.id) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) } // FAB clearance
                }
            }
        }
    }

    if (showAddDialog) {
        ExerciseDialog(
            title = "Add Custom Exercise",
            initialName = "",
            initialMuscle = MuscleGroup.CHEST,
            initialEquipment = Equipment.DUMBBELL,
            initialRestSeconds = 90,
            onDismiss = { showAddDialog = false },
            onConfirm = { name, muscle, equipment, rest ->
                viewModel.addCustomExercise(name, muscle, equipment, rest)
                showAddDialog = false
            }
        )
    }

    editingExercise?.let { exercise ->
        ExerciseDialog(
            title = "Edit Exercise",
            initialName = exercise.name,
            initialMuscle = MuscleGroup.fromString(exercise.muscleGroup),
            initialEquipment = Equipment.fromString(exercise.equipment),
            initialRestSeconds = exercise.defaultRestSeconds,
            onDismiss = { editingExercise = null },
            onConfirm = { name, muscle, equipment, rest ->
                viewModel.updateExercise(
                    exercise.copy(
                        name = name,
                        muscleGroup = muscle.name,
                        equipment = equipment.name,
                        defaultRestSeconds = rest
                    )
                )
                editingExercise = null
            }
        )
    }
}

@Composable
fun ExerciseItemCard(
    exercise: ExerciseEntity,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onToggleArchive: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (exercise.isArchived) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = MuscleGroup.fromString(exercise.muscleGroup).displayName,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = Equipment.fromString(exercise.equipment).displayName,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (exercise.isCustom) {
                        Text(
                            text = "Custom",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (exercise.isArchived) {
                        Text(
                            text = "Archived",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Options")
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    if (exercise.isCustom) {
                        DropdownMenuItem(
                            text = { Text("Edit") },
                            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onEdit()
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text(if (exercise.isArchived) "Unarchive" else "Archive") },
                        leadingIcon = {
                            Icon(
                                if (exercise.isArchived) Icons.Default.Unarchive else Icons.Default.Archive,
                                contentDescription = null
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onToggleArchive()
                        }
                    )
                    if (exercise.isCustom) {
                        DropdownMenuItem(
                            text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                            leadingIcon = {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExerciseDialog(
    title: String,
    initialName: String,
    initialMuscle: MuscleGroup,
    initialEquipment: Equipment,
    initialRestSeconds: Int,
    onDismiss: () -> Unit,
    onConfirm: (name: String, muscle: MuscleGroup, equipment: Equipment, restSeconds: Int) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var selectedMuscle by remember { mutableStateOf(initialMuscle) }
    var selectedEquipment by remember { mutableStateOf(initialEquipment) }
    var restSecondsStr by remember { mutableStateOf(initialRestSeconds.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Exercise Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text("Muscle Group", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    MuscleGroup.entries.forEach { group ->
                        FilterChip(
                            selected = selectedMuscle == group,
                            onClick = { selectedMuscle = group },
                            label = { Text(group.displayName) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text("Equipment", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Equipment.entries.forEach { eq ->
                        FilterChip(
                            selected = selectedEquipment == eq,
                            onClick = { selectedEquipment = eq },
                            label = { Text(eq.displayName) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                SafeIntegerInputField(
                    value = restSecondsStr,
                    onValueChange = { restSecondsStr = it },
                    label = "Default Rest (seconds)",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val rest = restSecondsStr.toIntOrNull() ?: 90
                    if (name.isNotBlank()) {
                        onConfirm(name.trim(), selectedMuscle, selectedEquipment, rest)
                    }
                },
                enabled = name.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
