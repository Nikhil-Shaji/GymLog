package com.gymlog.app.ui.screens.exercises

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Unarchive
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gymlog.app.data.local.entities.ExerciseEntity
import com.gymlog.app.domain.model.Equipment
import com.gymlog.app.domain.model.MuscleGroup
import com.gymlog.app.ui.components.EmptyState
import com.gymlog.app.ui.components.IosGroupedCard
import com.gymlog.app.ui.components.IosLargeTitleHeader
import com.gymlog.app.ui.components.IosPillButton
import com.gymlog.app.ui.components.IosSearchBar
import com.gymlog.app.ui.components.LoadingState
import com.gymlog.app.ui.components.SafeIntegerInputField
import com.gymlog.app.ui.theme.IosBlueDark
import com.gymlog.app.ui.theme.IosGreenDark
import com.gymlog.app.ui.theme.IosRedDark

@Composable
fun ExercisesScreen(
    viewModel: ExercisesViewModel,
    onExerciseClick: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingExercise by remember { mutableStateOf<ExerciseEntity?>(null) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Apple Large Title Header with Action Buttons
            Spacer(modifier = Modifier.height(12.dp))
            IosLargeTitleHeader(
                title = "Exercises",
                subtitle = "${uiState.exercises.size} movements available",
                action = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { viewModel.toggleShowArchived() }) {
                            Icon(
                                imageVector = if (uiState.showArchived) Icons.Default.Unarchive else Icons.Default.Archive,
                                contentDescription = "Toggle Archived",
                                tint = if (uiState.showArchived) IosBlueDark else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { showAddDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add Exercise",
                                tint = IosGreenDark,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            )

            // Apple HIG Search Bar
            IosSearchBar(
                query = uiState.searchQuery,
                onQueryChange = { viewModel.onSearchQueryChange(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            )

            // Muscle Group Filters (Apple HIG Pills)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IosFilterPill(
                    label = "All",
                    isSelected = uiState.selectedMuscleGroup == null,
                    onClick = { viewModel.onMuscleGroupSelect(null) }
                )
                MuscleGroup.entries.forEach { group ->
                    IosFilterPill(
                        label = group.displayName,
                        isSelected = uiState.selectedMuscleGroup == group,
                        onClick = {
                            viewModel.onMuscleGroupSelect(if (uiState.selectedMuscleGroup == group) null else group)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (uiState.isLoading) {
                LoadingState(message = "Loading exercises...")
            } else if (uiState.exercises.isEmpty()) {
                if (uiState.fallbackMatchCount > 0 && uiState.selectedMuscleGroup != null) {
                    CategoryFallbackBanner(
                        categoryName = uiState.selectedMuscleGroup!!.displayName,
                        matchCount = uiState.fallbackMatchCount,
                        onClearCategory = { viewModel.onMuscleGroupSelect(null) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item { Spacer(modifier = Modifier.height(2.dp)) }

                    // Render exercises as an Inset Grouped list
                    item {
                        IosGroupedCard {
                            uiState.exercises.forEachIndexed { index, exercise ->
                                ExerciseIosListRow(
                                    exercise = exercise,
                                    showDivider = index < uiState.exercises.size - 1,
                                    onClick = { onExerciseClick(exercise.id) },
                                    onEdit = { editingExercise = exercise },
                                    onToggleArchive = { viewModel.toggleArchive(exercise) },
                                    onDelete = { viewModel.deleteCustomExercise(exercise.id) }
                                )
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(28.dp)) }
                }
            }
        }
    }

    if (showAddDialog) {
        IosExerciseDialog(
            title = "New Custom Exercise",
            initialName = "",
            initialMuscle = MuscleGroup.CHEST,
            initialEquipment = Equipment.BARBELL,
            initialRestSeconds = 90,
            onDismiss = { showAddDialog = false },
            onConfirm = { name, muscle, equipment, rest ->
                viewModel.addCustomExercise(name, muscle, equipment, rest)
                showAddDialog = false
            }
        )
    }

    editingExercise?.let { exercise ->
        IosExerciseDialog(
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

/**
 * Apple-HIG styled callout banner displayed when an active category filter returns 0 results
 * but the search query matches exercises in other categories.
 */
@Composable
fun CategoryFallbackBanner(
    categoryName: String,
    matchCount: Int,
    onClearCategory: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 1.dp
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = IosBlueDark,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "0 results in $categoryName \u2014 $matchCount found in All Exercises",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            TextButton(
                onClick = onClearCategory,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Show All",
                    style = MaterialTheme.typography.labelLarge,
                    color = IosBlueDark,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Apple HIG Filter Pill.
 */
@Composable
fun IosFilterPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = Modifier
            .height(32.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isSelected) IosGreenDark else MaterialTheme.colorScheme.outlineVariant
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * Row in the Inset Grouped Exercise List.
 */
@Composable
fun ExerciseIosListRow(
    exercise: ExerciseEntity,
    showDivider: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onToggleArchive: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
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
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = if (exercise.isArchived) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = MuscleGroup.fromString(exercise.muscleGroup).displayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = IosBlueDark
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    )
                    Text(
                        text = Equipment.fromString(exercise.equipment).displayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (exercise.isCustom) {
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                        Text(
                            text = "Custom",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = IosGreenDark
                        )
                    }
                }
            }

            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Options",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(20.dp)
                    )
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
                            text = { Text("Delete", color = IosRedDark) },
                            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = IosRedDark) },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            }
                        )
                    }
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.size(18.dp)
            )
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
 * Apple HIG Custom Exercise Create / Edit Modal Dialog.
 */
@Composable
fun IosExerciseDialog(
    title: String,
    initialName: String,
    initialMuscle: MuscleGroup,
    initialEquipment: Equipment,
    initialRestSeconds: Int,
    onDismiss: () -> Unit,
    onConfirm: (name: String, muscle: MuscleGroup, equipment: Equipment, rest: Int) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var selectedMuscle by remember { mutableStateOf(initialMuscle) }
    var selectedEquipment by remember { mutableStateOf(initialEquipment) }
    var restSecondsText by remember { mutableStateOf(initialRestSeconds.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(16.dp),
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Name Input
                Text(
                    text = "EXERCISE NAME",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.5.sp
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                ) {
                    BasicTextField(
                        value = name,
                        onValueChange = { name = it },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                        cursorBrush = SolidColor(IosBlueDark),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        decorationBox = { inner ->
                            if (name.isEmpty()) {
                                Text(
                                    "e.g. Incline Dumbbell Press",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                )
                            }
                            inner()
                        }
                    )
                }

                // Muscle Group
                Text(
                    text = "TARGET MUSCLE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.5.sp
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MuscleGroup.entries.forEach { group ->
                        IosFilterPill(
                            label = group.displayName,
                            isSelected = selectedMuscle == group,
                            onClick = { selectedMuscle = group }
                        )
                    }
                }

                // Equipment
                Text(
                    text = "EQUIPMENT",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.5.sp
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Equipment.entries.forEach { eq ->
                        IosFilterPill(
                            label = eq.displayName,
                            isSelected = selectedEquipment == eq,
                            onClick = { selectedEquipment = eq }
                        )
                    }
                }

                // Rest Timer (Seconds)
                Text(
                    text = "REST DURATION (SECONDS)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.5.sp
                )
                SafeIntegerInputField(
                    value = restSecondsText,
                    onValueChange = { restSecondsText = it },
                    placeholder = "90",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank()) {
                        val rest = restSecondsText.toIntOrNull() ?: 90
                        onConfirm(name.trim(), selectedMuscle, selectedEquipment, rest)
                    }
                },
                enabled = name.isNotBlank()
            ) {
                Text(
                    text = "Save",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (name.isNotBlank()) IosBlueDark else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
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
