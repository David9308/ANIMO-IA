package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmotionCalm
import com.example.ui.theme.EmotionJoy
import com.example.ui.theme.EmotionSadness
import com.example.ui.theme.EmotionStress

@Composable
fun MoodScoreGauge(
    score: Int,
    emoji: String,
    primaryEmotion: String,
    modifier: Modifier = Modifier,
    gaugeSize: Dp = 160.dp,
    strokeWidth: Dp = 12.dp
) {
    var targetProgress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(score) {
        targetProgress = (score.coerceIn(0, 100) / 100f)
    }

    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 1200),
        label = "MoodScoreProgress"
    )

    val gaugeColor = remember(score) {
        when {
            score >= 80 -> EmotionJoy
            score >= 60 -> EmotionCalm
            score >= 40 -> EmotionStress
            else -> EmotionSadness
        }
    }

    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Box(
        modifier = modifier.testTag("mood_score_gauge"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(gaugeSize)) {
            val strokePx = strokeWidth.toPx()
            val arcSize = size.width - strokePx

            // Background arc (240 degrees)
            drawArc(
                color = trackColor,
                startAngle = 150f,
                sweepAngle = 240f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Progress arc
            drawArc(
                color = gaugeColor,
                startAngle = 150f,
                sweepAngle = 240f * animatedProgress,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = emoji,
                fontSize = 36.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "$score/100",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = primaryEmotion,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = gaugeColor
            )
        }
    }
}
