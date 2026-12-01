package com.example.ui.navigation

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.LiveWorkoutOverlay
import com.example.ui.screens.*
import com.example.ui.theme.NeonOrange
import com.example.ui.viewmodel.FitnessViewModel

enum class FitnessDestination(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    TODAY("Today", Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "nav_tab_today"),
    CALORIES("Nutrition", Icons.Filled.Restaurant, Icons.Outlined.Restaurant, "nav_tab_nutrition"),
    WORKOUTS("Workouts", Icons.Filled.FitnessCenter, Icons.Outlined.FitnessCenter, "nav_tab_workouts"),
    ACTIVITY("Activity", Icons.Filled.DirectionsRun, Icons.Outlined.DirectionsRun, "nav_tab_activity"),
    SLEEP("Sleep", Icons.Filled.Bedtime, Icons.Outlined.Bedtime, "nav_tab_sleep")
}

@Composable
fun FitnessApp(
    viewModel: FitnessViewModel
) {
    var currentDestination by remember { mutableStateOf(FitnessDestination.TODAY) }
    val liveWorkoutState by viewModel.liveWorkout.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            bottomBar = {
                NavigationBar(
                    modifier = Modifier.navigationBarsPadding(),
                    tonalElevation = 6.dp
                ) {
                    FitnessDestination.entries.forEach { destination ->
                        val isSelected = currentDestination == destination
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { currentDestination = destination },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) destination.selectedIcon else destination.unselectedIcon,
                                    contentDescription = destination.title
                                )
                            },
                            label = {
                                Text(
                                    text = destination.title,
                                    fontSize = 11.sp
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = NeonOrange,
                                indicatorColor = NeonOrange.copy(alpha = 0.15f)
                            ),
                            modifier = Modifier.testTag(destination.testTag)
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .statusBarsPadding()
            ) {
                when (currentDestination) {
                    FitnessDestination.TODAY -> DashboardScreen(
                        viewModel = viewModel,
                        onNavigateToNutrition = { currentDestination = FitnessDestination.CALORIES },
                        onNavigateToWorkouts = { currentDestination = FitnessDestination.WORKOUTS },
                        onNavigateToActivity = { currentDestination = FitnessDestination.ACTIVITY },
                        onNavigateToSleep = { currentDestination = FitnessDestination.SLEEP }
                    )
                    FitnessDestination.CALORIES -> CaloriesScreen(viewModel = viewModel)
                    FitnessDestination.WORKOUTS -> WorkoutsScreen(viewModel = viewModel)
                    FitnessDestination.ACTIVITY -> ActivityScreen(viewModel = viewModel)
                    FitnessDestination.SLEEP -> SleepScreen(viewModel = viewModel)
                }
            }
        }

        // Real-Time Active Workout Fullscreen Overlay
        AnimatedVisibility(
            visible = liveWorkoutState.isActive,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            LiveWorkoutOverlay(
                state = liveWorkoutState,
                onPause = { viewModel.pauseWorkout() },
                onResume = { viewModel.resumeWorkout() },
                onFinish = { notes -> viewModel.finishWorkout(notes) },
                onDiscard = { viewModel.discardWorkout() },
                onToggleSet = { exIdx, setIdx -> viewModel.toggleSetCompletion(exIdx, setIdx) },
                onAddSet = { exIdx, reps, weight -> viewModel.addSetToExercise(exIdx, reps, weight) },
                onAddExercise = { name -> viewModel.addExerciseToLiveWorkout(name) },
                onSkipRestTimer = { viewModel.skipRestTimer() }
            )
        }
    }
}
