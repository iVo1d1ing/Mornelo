package com.mornelo.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mornelo.app.bridge.SoundPreset
import com.mornelo.app.ui.components.GlassCard
import com.mornelo.app.ui.theme.LocalMorneloPalette
import kotlinx.coroutines.delay

@Composable
fun SleepScreen(
    activeSound: SoundPreset?,
    onStartSound: (SoundPreset) -> Unit,
    onStopSound: () -> Unit
) {
    val p = LocalMorneloPalette.current
    var totalSeconds by remember { mutableIntStateOf(20 * 60) }
    var remainingSeconds by remember { mutableIntStateOf(20 * 60) }
    var timerRunning by remember { mutableStateOf(false) }

    LaunchedEffect(timerRunning, remainingSeconds) {
        if (timerRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
            if (remainingSeconds == 0) {
                timerRunning = false
                onStopSound()
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 26.dp, bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "WIND DOWN",
                    style = MaterialTheme.typography.labelMedium,
                    color = p.lavender,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Sleep Timer",
                    style = MaterialTheme.typography.headlineMedium,
                    color = p.textPrimary
                )
            }
        }

        item {
            GlassCard(cornerRadius = 32) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val progress = if (totalSeconds > 0) remainingSeconds.toFloat() / totalSeconds.toFloat() else 0f
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(184.dp)) {
                        Canvas(modifier = Modifier.size(184.dp)) {
                            drawArc(
                                color = p.pill,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = p.lavender,
                                startAngle = -90f,
                                sweepAngle = 360f * progress,
                                useCenter = false,
                                style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            val m = remainingSeconds / 60
                            val s = remainingSeconds % 60
                            Text(
                                text = "%02d:%02d".format(m, s),
                                style = MaterialTheme.typography.displayLarge.copy(fontSize = 36.sp),
                                color = p.textPrimary
                            )
                            Text(
                                text = if (timerRunning) "Drifting off..." else "Ready",
                                style = MaterialTheme.typography.labelMedium,
                                color = p.textMuted
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(10, 20, 30, 45).forEach { mins ->
                            val selected = totalSeconds == mins * 60 && !timerRunning
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (selected) p.lavender.copy(alpha = 0.2f) else p.pill)
                                    .border(
                                        1.dp,
                                        if (selected) p.lavender else p.glassBorderTop.copy(alpha = 0.25f),
                                        RoundedCornerShape(999.dp)
                                    )
                                    .clickable {
                                        timerRunning = false
                                        totalSeconds = mins * 60
                                        remainingSeconds = mins * 60
                                    }
                                    .padding(horizontal = 14.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = "${mins}m",
                                    color = if (selected) p.lavender else p.textSecondary,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = {
                            if (timerRunning) {
                                timerRunning = false
                                onStopSound()
                            } else {
                                if (remainingSeconds == 0) remainingSeconds = totalSeconds
                                if (activeSound == null) onStartSound(SoundPreset.LOFI_GLOW)
                                timerRunning = true
                            }
                        },
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (timerRunning) p.pill else p.lavender,
                            contentColor = if (timerRunning) p.textPrimary else p.onPeach
                        ),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text(
                            text = if (timerRunning) "Stop timer" else "Start calming timer",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Ambient Chimes",
                style = MaterialTheme.typography.titleMedium,
                color = p.textPrimary,
                modifier = Modifier.padding(top = 4.dp, start = 4.dp)
            )
        }

        items(SoundPreset.entries) { preset ->
            val playing = activeSound == preset
            GlassCard(
                cornerRadius = 22,
                onClick = { if (playing) onStopSound() else onStartSound(preset) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(preset.displayName, style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                        Text(preset.subtitle, style = MaterialTheme.typography.bodyMedium, color = p.textMuted)
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (playing) p.peach else p.pill),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (playing) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                            contentDescription = if (playing) "Stop" else "Play",
                            tint = if (playing) p.onPeach else p.textPrimary
                        )
                    }
                }
            }
        }
    }
}
