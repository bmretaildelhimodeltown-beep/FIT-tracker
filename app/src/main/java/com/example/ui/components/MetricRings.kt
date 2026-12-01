package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.NeonOrange
import com.example.ui.theme.SleepViolet

@Composable
fun ConcentricActivityRings(
    calorieProgress: Float, // 0..1+
    stepsProgress: Float,
    activeMinutesProgress: Float,
    waterProgress: Float,
    centerValue: String,
    centerLabel: String,
    modifier: Modifier = Modifier,
    size: Dp = 190.dp,
    strokeWidth: Dp = 11.dp
) {
    val animatedCalories by animateFloatAsState(
        targetValue = calorieProgress.coerceIn(0f, 1.5f),
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "cals"
    )
    val animatedSteps by animateFloatAsState(
        targetValue = stepsProgress.coerceIn(0f, 1.5f),
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "steps"
    )
    val animatedActive by animateFloatAsState(
        targetValue = activeMinutesProgress.coerceIn(0f, 1.5f),
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "active"
    )
    val animatedWater by animateFloatAsState(
        targetValue = waterProgress.coerceIn(0f, 1.5f),
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "water"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val spacingPx = 4.dp.toPx()
            val startAngle = -90f

            // Outer Ring: Calories (Neon Orange)
            val r1 = (size.toPx() - strokePx) / 2f
            val r1Size = Size(r1 * 2, r1 * 2)
            val r1TopLeft = Offset((size.toPx() - r1 * 2) / 2, (size.toPx() - r1 * 2) / 2)

            drawArc(
                color = NeonOrange.copy(alpha = 0.2f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = r1TopLeft,
                size = r1Size,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                color = NeonOrange,
                startAngle = startAngle,
                sweepAngle = (animatedCalories * 360f).coerceAtMost(360f),
                useCenter = false,
                topLeft = r1TopLeft,
                size = r1Size,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // 2nd Ring: Steps (Electric Cyan)
            val r2 = r1 - strokePx - spacingPx
            val r2Size = Size(r2 * 2, r2 * 2)
            val r2TopLeft = Offset((size.toPx() - r2 * 2) / 2, (size.toPx() - r2 * 2) / 2)

            drawArc(
                color = ElectricCyan.copy(alpha = 0.2f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = r2TopLeft,
                size = r2Size,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                color = ElectricCyan,
                startAngle = startAngle,
                sweepAngle = (animatedSteps * 360f).coerceAtMost(360f),
                useCenter = false,
                topLeft = r2TopLeft,
                size = r2Size,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // 3rd Ring: Active Minutes (Emerald Mint)
            val r3 = r2 - strokePx - spacingPx
            val r3Size = Size(r3 * 2, r3 * 2)
            val r3TopLeft = Offset((size.toPx() - r3 * 2) / 2, (size.toPx() - r3 * 2) / 2)

            drawArc(
                color = EmeraldMint.copy(alpha = 0.2f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = r3TopLeft,
                size = r3Size,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                color = EmeraldMint,
                startAngle = startAngle,
                sweepAngle = (animatedActive * 360f).coerceAtMost(360f),
                useCenter = false,
                topLeft = r3TopLeft,
                size = r3Size,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // 4th Innermost Ring: Water (Sleep Violet / Indigo)
            val r4 = r3 - strokePx - spacingPx
            val r4Size = Size(r4 * 2, r4 * 2)
            val r4TopLeft = Offset((size.toPx() - r4 * 2) / 2, (size.toPx() - r4 * 2) / 2)

            drawArc(
                color = SleepViolet.copy(alpha = 0.2f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = r4TopLeft,
                size = r4Size,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                color = SleepViolet,
                startAngle = startAngle,
                sweepAngle = (animatedWater * 360f).coerceAtMost(360f),
                useCenter = false,
                topLeft = r4TopLeft,
                size = r4Size,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            Text(
                text = centerValue,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = centerLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
