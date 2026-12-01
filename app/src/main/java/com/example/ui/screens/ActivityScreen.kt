package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PreloadedData
import com.example.ui.components.BadgesGrid
import com.example.ui.components.HourlyStepsBarChart
import com.example.ui.components.InteractiveWaterCard
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.NeonOrange
import com.example.ui.theme.SleepViolet
import com.example.ui.viewmodel.FitnessViewModel

@Composable
fun ActivityScreen(
    viewModel: FitnessViewModel,
    modifier: Modifier = Modifier
) {
    val todayActivity by viewModel.todayActivity.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val hourlySteps by viewModel.hourlySteps.collectAsState()
    val isLivePedometerActive by viewModel.isLivePedometerActive.collectAsState()

    val stepProgress = (todayActivity.steps.toFloat() / userProfile.targetSteps.coerceAtLeast(1)).coerceIn(0f, 1f)
    val animatedStepProgress by animateFloatAsState(targetValue = stepProgress, label = "stepProgress")

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Daily Activity & Steps",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Continuous motion telemetry & hydration",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                FilledTonalButton(
                    onClick = { viewModel.simulateManualSteps(500) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("manual_step_add_btn")
                ) {
                    Icon(Icons.Default.DirectionsWalk, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("+500", fontSize = 12.sp)
                }
            }
        }

        // Big Steps Dial Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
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
                                text = if (isLivePedometerActive) "Real-time Pedometer Active" else "Sensor Paused",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = "Goal: ${userProfile.targetSteps}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ElectricCyan
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "${todayActivity.steps}",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 48.sp,
                            letterSpacing = 1.sp
                        ),
                        color = ElectricCyan
                    )

                    Text(
                        text = "${(stepProgress * 100).toInt()}% of daily target completed",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Progress bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedStepProgress)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(ElectricCyan)
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // 3 Metric Grid Items
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ActivityPillItem(
                            icon = Icons.Default.Straighten,
                            value = String.format("%.2f km", todayActivity.distanceKm),
                            label = "Distance",
                            color = ElectricCyan
                        )
                        ActivityPillItem(
                            icon = Icons.Default.Timer,
                            value = "${todayActivity.activeMinutes} mins",
                            label = "Active Time",
                            color = EmeraldMint
                        )
                        ActivityPillItem(
                            icon = Icons.Default.LocalFireDepartment,
                            value = "${todayActivity.caloriesBurned} kcal",
                            label = "Burned",
                            color = NeonOrange
                        )
                    }
                }
            }
        }

        // Hourly Steps Chart
        item {
            HourlyStepsBarChart(hourlyData = hourlySteps)
        }

        // Hydration Card
        item {
            InteractiveWaterCard(
                currentMl = todayActivity.waterMl,
                targetMl = userProfile.targetWaterMl,
                onAddWater = { viewModel.addWater(it) },
                onResetWater = { viewModel.resetWater() }
            )
        }

        // Badges & Milestones Grid
        item {
            BadgesGrid(badges = PreloadedData.activityBadges)
        }

        item {
            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}

@Composable
private fun ActivityPillItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
