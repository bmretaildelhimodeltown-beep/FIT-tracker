package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.FitnessViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: FitnessViewModel,
    onNavigateToNutrition: () -> Unit,
    onNavigateToWorkouts: () -> Unit,
    onNavigateToActivity: () -> Unit,
    onNavigateToSleep: () -> Unit,
    modifier: Modifier = Modifier
) {
    val todayMeals by viewModel.todayMeals.collectAsState()
    val todayActivity by viewModel.todayActivity.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val sleepLogs by viewModel.sleepLogs.collectAsState()
    val hourlySteps by viewModel.hourlySteps.collectAsState()
    val isLivePedometerActive by viewModel.isLivePedometerActive.collectAsState()

    var showAddMealDialog by remember { mutableStateOf(false) }
    var showLogSleepDialog by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }

    val totalCaloriesEaten = todayMeals.sumOf { it.calories }
    val totalProteinEaten = todayMeals.sumOf { it.proteinGrams.toDouble() }.toFloat()
    val totalCarbsEaten = todayMeals.sumOf { it.carbsGrams.toDouble() }.toFloat()
    val totalFatEaten = todayMeals.sumOf { it.fatGrams.toDouble() }.toFloat()

    val calorieProgress = totalCaloriesEaten.toFloat() / userProfile.targetCalories.coerceAtLeast(1)
    val stepsProgress = todayActivity.steps.toFloat() / userProfile.targetSteps.coerceAtLeast(1)
    val activeProgress = todayActivity.activeMinutes.toFloat() / userProfile.targetActiveMinutes.coerceAtLeast(1)
    val waterProgress = todayActivity.waterMl.toFloat() / userProfile.targetWaterMl.coerceAtLeast(1)

    val lastSleep = sleepLogs.firstOrNull()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            // User Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Hello, ${userProfile.name} 👋",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Today's Fitness & Recovery Overview",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = { showProfileDialog = true },
                    modifier = Modifier.testTag("dashboard_profile_btn")
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Profile & Goals",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Concentric Metric Rings Hero Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ConcentricActivityRings(
                            calorieProgress = calorieProgress,
                            stepsProgress = stepsProgress,
                            activeMinutesProgress = activeProgress,
                            waterProgress = waterProgress,
                            centerValue = "${todayActivity.steps}",
                            centerLabel = "Steps Today",
                            size = 150.dp,
                            strokeWidth = 9.dp
                        )

                        Spacer(modifier = Modifier.width(14.dp))

                        // Ring Legend Details
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RingLegendRow(
                                title = "Calories",
                                value = "$totalCaloriesEaten / ${userProfile.targetCalories} kcal",
                                color = NeonOrange,
                                onClick = onNavigateToNutrition
                            )
                            RingLegendRow(
                                title = "Steps",
                                value = "${todayActivity.steps} / ${userProfile.targetSteps}",
                                color = ElectricCyan,
                                onClick = onNavigateToActivity
                            )
                            RingLegendRow(
                                title = "Active Time",
                                value = "${todayActivity.activeMinutes} / ${userProfile.targetActiveMinutes}m",
                                color = EmeraldMint,
                                onClick = onNavigateToWorkouts
                            )
                            RingLegendRow(
                                title = "Water",
                                value = "${todayActivity.waterMl} / ${userProfile.targetWaterMl}ml",
                                color = SleepViolet,
                                onClick = onNavigateToActivity
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Live Pedometer Ticker Indicator
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (isLivePedometerActive) ElectricCyan else Color.Gray)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isLivePedometerActive) "Real-time step sensor active" else "Step sensor paused",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            TextButton(
                                onClick = { viewModel.toggleLivePedometer() },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) {
                                Text(
                                    text = if (isLivePedometerActive) "Pause" else "Resume",
                                    fontSize = 11.sp,
                                    color = ElectricCyan
                                )
                            }
                        }
                    }
                }
            }
        }

        // Live Workout Quick Launch Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToWorkouts() },
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    NeonOrange.copy(alpha = 0.15f),
                                    Color.Transparent
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(NeonOrange),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FitnessCenter,
                                    contentDescription = "Workout",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = "Start Live Workout",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Real-time HR & Calorie tracking",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = "Go",
                            tint = NeonOrange
                        )
                    }
                }
            }
        }

        // Macronutrient Split Mini-Card
        item {
            MacroBreakdownCard(
                currentProtein = totalProteinEaten,
                targetProtein = userProfile.targetProteinGrams,
                currentCarbs = totalCarbsEaten,
                targetCarbs = userProfile.targetCarbsGrams,
                currentFat = totalFatEaten,
                targetFat = userProfile.targetFatGrams,
                modifier = Modifier.clickable { onNavigateToNutrition() }
            )
        }

        // Sleep Snapshot
        if (lastSleep != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToSleep() },
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    )
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(SleepViolet.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Bedtime,
                                        contentDescription = "Sleep",
                                        tint = SleepViolet,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Last Night's Sleep",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${lastSleep.totalMinutes / 60}h ${lastSleep.totalMinutes % 60}m • ${lastSleep.rating.title}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Surface(
                                color = SleepViolet.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "${lastSleep.qualityScore} Score",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = SleepVioletLight,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Hourly Steps Chart Preview
        item {
            HourlyStepsBarChart(
                hourlyData = hourlySteps,
                modifier = Modifier.clickable { onNavigateToActivity() }
            )
        }

        item {
            Spacer(modifier = Modifier.height(60.dp))
        }
    }

    if (showProfileDialog) {
        EditProfileGoalsDialog(
            profile = userProfile,
            onDismiss = { showProfileDialog = false },
            onSaveProfile = { name, age, weight, height, cal, p, c, f, st, wat, act, slp ->
                viewModel.updateProfile(name, age, weight, height, cal, p, c, f, st, wat, act, slp)
            }
        )
    }
}

@Composable
private fun RingLegendRow(
    title: String,
    value: String,
    color: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
