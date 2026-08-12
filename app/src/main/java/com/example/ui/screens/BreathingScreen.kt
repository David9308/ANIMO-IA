package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

enum class BreathingPhase(val label: String, val instruction: String, val scale: Float) {
    INHALE("Inhala...", "Llena tus pulmones de aire lentamente", 1.0f),
    HOLD_IN("Mantén el aire", "Siente la calma en tu pecho", 1.0f),
    EXHALE("Exhala suavemente", "Mantiene la relajación y suelta la tensión", 0.5f),
    HOLD_OUT("Mantén vacío", "Disfruta de la quietud", 0.5f)
}

@Composable
fun BreathingScreen(
    modifier: Modifier = Modifier
) {
    var isRunning by remember { mutableStateOf(false) }
    var currentPhase by remember { mutableStateOf(BreathingPhase.INHALE) }
    var phaseSecondsRemaining by remember { mutableIntStateOf(4) }
    var completedCycles by remember { mutableIntStateOf(0) }

    LaunchedEffect(isRunning, currentPhase) {
        if (isRunning) {
            while (isRunning) {
                delay(1000L)
                if (phaseSecondsRemaining > 1) {
                    phaseSecondsRemaining--
                } else {
                    // Transition phase
                    val nextPhase = when (currentPhase) {
                        BreathingPhase.INHALE -> BreathingPhase.HOLD_IN
                        BreathingPhase.HOLD_IN -> BreathingPhase.EXHALE
                        BreathingPhase.EXHALE -> BreathingPhase.HOLD_OUT
                        BreathingPhase.HOLD_OUT -> {
                            completedCycles++
                            BreathingPhase.INHALE
                        }
                    }
                    currentPhase = nextPhase
                    phaseSecondsRemaining = 4
                }
            }
        }
    }

    val targetCircleScale = when {
        !isRunning -> 0.75f
        currentPhase == BreathingPhase.INHALE -> 1.0f
        currentPhase == BreathingPhase.HOLD_IN -> 1.0f
        currentPhase == BreathingPhase.EXHALE -> 0.55f
        else -> 0.55f
    }

    val animatedScale by animateFloatAsState(
        targetValue = targetCircleScale,
        animationSpec = tween(durationMillis = 3800, easing = FastOutSlowInEasing),
        label = "BreathingScaleAnimation"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .testTag("breathing_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Respiración Guiada 4-4-4-4",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Equilibra tu sistema nervioso y reduce el estrés acumulado.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Animated Breathing Circle
        Box(
            modifier = Modifier
                .size(260.dp),
            contentAlignment = Alignment.Center
        ) {
            // Outer pulse circle
            Box(
                modifier = Modifier
                    .size((260 * animatedScale).dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f),
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)
                            )
                        )
                    )
            )

            // Inner focus core
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                shadowElevation = 6.dp,
                modifier = Modifier.size((160 * animatedScale).dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isRunning) "$phaseSecondsRemaining" else "🧘",
                            fontSize = if (isRunning) 42.sp else 38.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        if (isRunning) {
                            Text(
                                text = "seg",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Instruction Text
        Text(
            text = if (isRunning) currentPhase.label else "Listo para comenzar",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (isRunning) currentPhase.instruction else "Presiona Iniciar para sincronizar tu ritmo de respiración",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Cycle Counter Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ciclos Completados: ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "$completedCycles",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = {
                    isRunning = !isRunning
                    if (isRunning && phaseSecondsRemaining == 0) {
                        phaseSecondsRemaining = 4
                        currentPhase = BreathingPhase.INHALE
                    }
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(2f)
                    .height(54.dp)
                    .testTag("toggle_breathing_btn")
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isRunning) "Pausar" else "Iniciar Ejercicio",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            OutlinedButton(
                onClick = {
                    isRunning = false
                    currentPhase = BreathingPhase.INHALE
                    phaseSecondsRemaining = 4
                    completedCycles = 0
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .testTag("reset_breathing_btn")
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Reiniciar")
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}
