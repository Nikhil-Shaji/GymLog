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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gymlog.app.data.local.dao.RoutineWithExerciseCount
import com.gymlog.app.ui.components.EmptyState
import com.gymlog.app.ui.components.IosGroupedCard
import com.gymlog.app.ui.components.IosLargeTitleHeader
import com.gymlog.app.ui.components.IosPillButton
import com.gymlog.app.ui.theme.IosBlueDark
import com.gymlog.app.ui.theme.IosGreenDark
import com.gymlog.app.ui.theme.IosRedDark

@Composable
fun RoutinesScreen(
    viewModel: RoutinesViewModel,
    onCreateRoutine: () -> Unit,
    onEditRoutine: (Long) -> Unit,
    onWorkoutStarted: () -> Unit
) {
    val routines by viewModel.routines.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (routines.isEmpty()) {
            EmptyState(
                title = "No Routines Found",
                message = "Create a custom routine or template to organize your workouts.",
                icon = Icons.Default.FitnessCenter,
                actionLabel = "Create Routine",
                onActionClick = onCreateRoutine,
                modifier = Modifier.padding(padding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Apple Large Title Header with "+" Action
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    IosLargeTitleHeader(
                        title = "Routines",
                        subtitle = "${routines.size} workouts saved",
                        action = {
                            IconButton(onClick = onCreateRoutine) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Create Routine",
                                    tint = IosGreenDark,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    )
                }

                items(routines, key = { it.id }) { routine ->
                    IosRoutineCard(
                        routine = routine,
                        onCardClick = { onEditRoutine(routine.id) },
                        onStartWorkout = {
                            viewModel.startWorkoutFromRoutine(routine.id, routine.name, onWorkoutStarted)
                        },
                        onEdit = { onEditRoutine(routine.id) },
                        onDuplicate = { viewModel.duplicateRoutine(routine.id) },
                        onDelete = { viewModel.deleteRoutine(routine.id) }
                    )
                }

                item { Spacer(modifier = Modifier.height(28.dp)) }
            }
        }
    }
}

/**
 * Apple HIG Inset Grouped Routine Card.
 */
@Composable
fun IosRoutineCard(
    routine: RoutineWithExerciseCount,
    onCardClick: () -> Unit,
    onStartWorkout: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    IosGroupedCard(
        modifier = Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCardClick()
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = routine.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (routine.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = routine.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${routine.exerciseCount} exercises",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = IosBlueDark
                    )
                }

                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Options",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Edit Routine") },
                            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onEdit()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Duplicate") },
                            leadingIcon = { Icon(Icons.Default.ContentCopy, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onDuplicate()
                            }
                        )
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

            Spacer(modifier = Modifier.height(14.dp))

            // Apple Pill Start Workout Button
            IosPillButton(
                text = "Start Workout",
                icon = Icons.Default.PlayArrow,
                containerColor = IosGreenDark,
                contentColor = Color.Black,
                onClick = onStartWorkout,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
