package com.gymlog.app.ui.navigation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.gymlog.app.di.AppContainer
import com.gymlog.app.ui.screens.activeworkout.ActiveWorkoutScreen
import com.gymlog.app.ui.screens.activeworkout.ActiveWorkoutViewModel
import com.gymlog.app.ui.screens.bodymetrics.BodyMetricsScreen
import com.gymlog.app.ui.screens.bodymetrics.BodyMetricsViewModel
import com.gymlog.app.ui.screens.exercises.ExercisesScreen
import com.gymlog.app.ui.screens.exercises.ExercisesViewModel
import com.gymlog.app.ui.screens.history.HistoryScreen
import com.gymlog.app.ui.screens.history.HistoryViewModel
import com.gymlog.app.ui.screens.history.WorkoutDetailScreen
import com.gymlog.app.ui.screens.history.WorkoutDetailViewModel
import com.gymlog.app.ui.screens.home.HomeScreen
import com.gymlog.app.ui.screens.home.HomeViewModel
import com.gymlog.app.ui.screens.progress.ExerciseProgressScreen
import com.gymlog.app.ui.screens.progress.ExerciseProgressViewModel
import com.gymlog.app.ui.screens.routines.RoutineEditScreen
import com.gymlog.app.ui.screens.routines.RoutineEditViewModel
import com.gymlog.app.ui.screens.routines.RoutinesScreen
import com.gymlog.app.ui.screens.routines.RoutinesViewModel
import com.gymlog.app.ui.screens.settings.SettingsScreen
import com.gymlog.app.ui.screens.settings.SettingsViewModel

data class BottomNavItem(
    val title: String,
    val route: String,
    val icon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem("Home", Screen.Home.route, Icons.Default.Home),
    BottomNavItem("Routines", Screen.Routines.route, Icons.AutoMirrored.Filled.ListAlt),
    BottomNavItem("History", Screen.History.route, Icons.Default.CalendarMonth),
    BottomNavItem("Exercises", Screen.Exercises.route, Icons.Default.FitnessCenter),
    BottomNavItem("Settings", Screen.Settings.route, Icons.Default.Settings)
)

@Composable
fun GymLogNavHost(
    navController: NavHostController,
    container: AppContainer,
    modifier: Modifier = Modifier
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val isTopLevelDestination = bottomNavItems.any { it.route == currentRoute }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            if (isTopLevelDestination) {
                IosTabBar(
                    items = bottomNavItems,
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        if (currentRoute != route) {
                            navController.navigate(route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Home.route) {
                val vm: HomeViewModel = viewModel(
                    factory = HomeViewModel.provideFactory(
                        container.workoutRepository,
                        container.scheduleRepository,
                        container.routineRepository
                    )
                )
                HomeScreen(
                    viewModel = vm,
                    onResumeWorkout = { navController.navigate(Screen.ActiveWorkout.route) },
                    onWorkoutStarted = { navController.navigate(Screen.ActiveWorkout.route) },
                    onNavigateToRoutines = { navController.navigate(Screen.Routines.route) }
                )
            }

            composable(Screen.Routines.route) {
                val vm: RoutinesViewModel = viewModel(
                    factory = RoutinesViewModel.provideFactory(
                        container.routineRepository,
                        container.workoutRepository
                    )
                )
                RoutinesScreen(
                    viewModel = vm,
                    onCreateRoutine = { navController.navigate(Screen.RoutineEdit.createRoute(0L)) },
                    onEditRoutine = { routineId -> navController.navigate(Screen.RoutineEdit.createRoute(routineId)) },
                    onWorkoutStarted = { navController.navigate(Screen.ActiveWorkout.route) }
                )
            }

            composable(
                route = Screen.RoutineEdit.route,
                arguments = listOf(navArgument("routineId") { type = NavType.LongType })
            ) { backStackEntry ->
                val routineId = backStackEntry.arguments?.getLong("routineId") ?: 0L
                val vm: RoutineEditViewModel = viewModel(
                    factory = RoutineEditViewModel.provideFactory(
                        routineId,
                        container.routineRepository,
                        container.exerciseRepository
                    )
                )
                RoutineEditScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.ActiveWorkout.route) {
                val vm: ActiveWorkoutViewModel = viewModel(
                    factory = ActiveWorkoutViewModel.provideFactory(
                        container.workoutRepository,
                        container.exerciseRepository,
                        container.settingsRepository
                    )
                )
                ActiveWorkoutScreen(
                    viewModel = vm,
                    onFinishOrDiscard = { navController.popBackStack() }
                )
            }

            composable(Screen.History.route) {
                val vm: HistoryViewModel = viewModel(
                    factory = HistoryViewModel.provideFactory(
                        container.workoutRepository,
                        container.settingsRepository
                    )
                )
                HistoryScreen(
                    viewModel = vm,
                    onSessionClick = { sessionId ->
                        navController.navigate(Screen.WorkoutDetail.createRoute(sessionId))
                    }
                )
            }

            composable(
                route = Screen.WorkoutDetail.route,
                arguments = listOf(navArgument("sessionId") { type = NavType.LongType })
            ) { backStackEntry ->
                val sessionId = backStackEntry.arguments?.getLong("sessionId") ?: 0L
                val vm: WorkoutDetailViewModel = viewModel(
                    factory = WorkoutDetailViewModel.provideFactory(
                        sessionId,
                        container.workoutRepository,
                        container.settingsRepository
                    )
                )
                WorkoutDetailScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Exercises.route) {
                val vm: ExercisesViewModel = viewModel(
                    factory = ExercisesViewModel.provideFactory(container.exerciseRepository)
                )
                ExercisesScreen(
                    viewModel = vm,
                    onExerciseClick = { exerciseId ->
                        navController.navigate(Screen.ExerciseProgress.createRoute(exerciseId))
                    }
                )
            }

            composable(
                route = Screen.ExerciseProgress.route,
                arguments = listOf(navArgument("exerciseId") { type = NavType.LongType })
            ) { backStackEntry ->
                val exerciseId = backStackEntry.arguments?.getLong("exerciseId") ?: 0L
                val vm: ExerciseProgressViewModel = viewModel(
                    factory = ExerciseProgressViewModel.provideFactory(
                        exerciseId,
                        container.exerciseRepository,
                        container.workoutRepository,
                        container.settingsRepository
                    )
                )
                ExerciseProgressScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.BodyMetrics.route) {
                val vm: BodyMetricsViewModel = viewModel(
                    factory = BodyMetricsViewModel.provideFactory(
                        container.bodyMetricRepository,
                        container.settingsRepository
                    )
                )
                BodyMetricsScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Settings.route) {
                val vm: SettingsViewModel = viewModel(
                    factory = SettingsViewModel.provideFactory(
                        container.settingsRepository,
                        container.database
                    )
                )
                SettingsScreen(
                    viewModel = vm,
                    onNavigateToBodyMetrics = { navController.navigate(Screen.BodyMetrics.route) },
                    onNavigateToSpike3D = { navController.navigate(Screen.Spike3D.route) }
                )
            }

            composable(Screen.Spike3D.route) {
                com.gymlog.app.ui.screens.spike3d.Spike3DMuscleMapScreen(
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
fun IosTabBar(
    items: List<BottomNavItem>,
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Subtle Apple-style 0.5dp top separator
            androidx.compose.material3.HorizontalDivider(
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outline
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val selected = currentRoute == item.route
                    val activeColor = MaterialTheme.colorScheme.primary
                    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {
                                    if (!selected) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onNavigate(item.route)
                                    }
                                }
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.title,
                            tint = if (selected) activeColor else inactiveColor,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) activeColor else inactiveColor
                        )
                    }
                }
            }
        }
    }
}

