package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SleepLog
import com.example.data.model.SleepRating
import com.example.ui.components.LogSleepDialog
import com.example.ui.components.SleepQualityScoreGauge
import com.example.ui.components.SleepStageBreakdownCard
import com.example.ui.components.WeeklySleepTrendChart
import com.example.ui.theme.*
import com.example.ui.viewmodel.FitnessViewModel

@Composable
fun SleepScreen(
    viewModel: FitnessViewModel,
    modifier: Modifier = Modifier
) {
    val sleepLogs by viewModel.sleepLogs.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    var showLogSleepDialog by remember { mutableStateOf(false) }

    val latestLog = sleepLogs.firstOrNull()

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
                        text = "Sleep & Recovery",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Sleep stage architecture & circadian rhythm",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = { showLogSleepDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SleepViolet),
                    modifier = Modifier.testTag("log_sleep_main_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Log Sleep")
                }
            }
        }

        if (latestLog != null) {
            // Quality Score Gauge
            item {
                SleepQualityScoreGauge(
                    score = latestLog.qualityScore,
                    ratingTitle = latestLog.rating.title
                )
            }

            // Sleep Stage Architecture
            item {
                SleepStageBreakdownCard(sleepLog = latestLog)
            }
        }

        // 7-Day Trend Chart
        item {
            WeeklySleepTrendChart(
                sleepLogs = sleepLogs,
                targetHours = userProfile.targetSleepHours
            )
        }

        // Sleep Hygiene & Insights Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(EmeraldMint.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Insights",
                                tint = EmeraldMint,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Smart Recovery Insights",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    SleepInsightItem(
                        icon = Icons.Default.CheckCircle,
                        color = EmeraldMint,
                        text = "Your deep sleep proportion averaged 23%, optimal for cellular repair and post-workout muscle protein synthesis."
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    SleepInsightItem(
                        icon = Icons.Default.AccessTime,
                        color = ElectricCyan,
                        text = "Bedtime consistency remained within 25 minutes across the last 5 days, maintaining circadian rhythm stability."
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    SleepInsightItem(
                        icon = Icons.Default.Favorite,
                        color = SleepViolet,
                        text = "Resting heart rate during deep REM sleep averaged 56 BPM, indicating excellent cardiovascular relaxation."
                    )
                }
            }
        }

        // Sleep History List
        item {
            Text(
                text = "Recent Sleep Sessions",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(sleepLogs) { log ->
            SleepHistoryCard(
                sleepLog = log,
                onDelete = { viewModel.deleteSleepLog(log) }
            )
        }

        item {
            Spacer(modifier = Modifier.height(60.dp))
        }
    }

    if (showLogSleepDialog) {
        LogSleepDialog(
            onDismiss = { showLogSleepDialog = false },
            onSaveSleep = { bed, wake, total, deep, rem, light, awake, notes ->
                viewModel.logSleep(bed, wake, total, deep, rem, light, awake, notes)
            }
        )
    }
}

@Composable
private fun SleepInsightItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    text: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
            .padding(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SleepHistoryCard(
    sleepLog: SleepLog,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = sleepLog.date,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = SleepViolet.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "${sleepLog.qualityScore} score",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = SleepVioletLight,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${sleepLog.bedtimeFormatted} - ${sleepLog.wakeTimeFormatted} • ${sleepLog.totalMinutes / 60}h ${sleepLog.totalMinutes % 60}m",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (sleepLog.notes.isNotBlank()) {
                    Text(
                        text = sleepLog.notes,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        maxLines = 1
                    )
                }
            }

            IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
