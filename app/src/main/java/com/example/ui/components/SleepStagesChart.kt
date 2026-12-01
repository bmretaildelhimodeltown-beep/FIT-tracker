package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SleepLog
import com.example.ui.theme.*

@Composable
fun SleepStageBreakdownCard(
    sleepLog: SleepLog,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Sleep Stage Architecture",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${sleepLog.bedtimeFormatted} → ${sleepLog.wakeTimeFormatted}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Total hours
                val totalH = sleepLog.totalMinutes / 60
                val totalM = sleepLog.totalMinutes % 60
                Surface(
                    color = SleepViolet.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "${totalH}h ${totalM}m",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = SleepVioletLight,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Segmented Bar
            val total = sleepLog.totalMinutes.coerceAtLeast(1)
            val deepFraction = (sleepLog.deepMinutes.toFloat() / total).coerceIn(0.05f, 0.9f)
            val remFraction = (sleepLog.remMinutes.toFloat() / total).coerceIn(0.05f, 0.9f)
            val lightFraction = (sleepLog.lightMinutes.toFloat() / total).coerceIn(0.05f, 0.9f)
            val awakeFraction = (sleepLog.awakeMinutes.toFloat() / total).coerceIn(0.02f, 0.5f)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                Box(modifier = Modifier.weight(deepFraction).fillMaxHeight().background(DeepSleepColor))
                Box(modifier = Modifier.weight(remFraction).fillMaxHeight().background(RemSleepColor))
                Box(modifier = Modifier.weight(lightFraction).fillMaxHeight().background(LightSleepColor))
                Box(modifier = Modifier.weight(awakeFraction).fillMaxHeight().background(AwakeSleepColor))
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 4 Grid stage metrics
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StageMetricItem(
                    title = "Deep Sleep",
                    durationMins = sleepLog.deepMinutes,
                    totalMins = total,
                    color = DeepSleepColor,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                StageMetricItem(
                    title = "REM Sleep",
                    durationMins = sleepLog.remMinutes,
                    totalMins = total,
                    color = RemSleepColor,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                StageMetricItem(
                    title = "Light Sleep",
                    durationMins = sleepLog.lightMinutes,
                    totalMins = total,
                    color = LightSleepColor,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                StageMetricItem(
                    title = "Awake",
                    durationMins = sleepLog.awakeMinutes,
                    totalMins = total,
                    color = AwakeSleepColor,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun StageMetricItem(
    title: String,
    durationMins: Int,
    totalMins: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    val h = durationMins / 60
    val m = durationMins % 60
    val timeStr = if (h > 0) "${h}h ${m}m" else "${m}m"
    val pct = if (totalMins > 0) ((durationMins.toFloat() / totalMins) * 100).toInt() else 0

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
            .padding(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = timeStr,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )

        Text(
            text = "$pct%",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = color
        )
    }
}

@Composable
fun SleepQualityScoreGauge(
    score: Int,
    ratingTitle: String,
    modifier: Modifier = Modifier
) {
    val animatedScore by animateFloatAsState(
        targetValue = score / 100f,
        label = "sleepScore"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Radial Score Ring
            Box(
                modifier = Modifier.size(80.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 8.dp.toPx()
                    drawArc(
                        color = SleepViolet.copy(alpha = 0.2f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = SleepViolet,
                        startAngle = -90f,
                        sweepAngle = animatedScore * 360f,
                        useCenter = false,
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$score",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "/100",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Sleep Quality Score",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = ratingTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = SleepVioletLight
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Optimal recovery time reached with deep sleep cycles restorative for muscle and nervous system.",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun WeeklySleepTrendChart(
    sleepLogs: List<SleepLog>,
    targetHours: Float = 8f,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "7-Day Sleep Duration Trend",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Goal: ${targetHours.toInt()}h",
                    style = MaterialTheme.typography.labelSmall,
                    color = SleepVioletLight
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Trend Bars
            val displayLogs = sleepLogs.take(7).reversed()
            val maxDisplayMinutes = 600f // 10 hrs max scale

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                if (displayLogs.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No sleep history logged yet", style = MaterialTheme.typography.bodySmall)
                    }
                } else {
                    displayLogs.forEachIndexed { index, log ->
                        val durationH = log.totalMinutes / 60f
                        val heightFraction = (log.totalMinutes.toFloat() / maxDisplayMinutes).coerceIn(0.1f, 1f)

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = String.format("%.1f", durationH),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = if (durationH >= targetHours) EmeraldMint else MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Box(
                                modifier = Modifier
                                    .width(18.dp)
                                    .fillMaxHeight(heightFraction)
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                    .background(
                                        if (durationH >= targetHours) SleepViolet else SleepViolet.copy(alpha = 0.5f)
                                    )
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = log.date.takeLast(2), // day number
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
