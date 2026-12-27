package com.mornelo.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mornelo.app.bridge.DayDot
import com.mornelo.app.bridge.StreakState
import com.mornelo.app.ui.components.GlassCard
import com.mornelo.app.ui.theme.LocalMorneloPalette

@Composable
fun StatsScreen(
    streak: StreakState,
    recentDays: List<DayDot>
) {
    val p = LocalMorneloPalette.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 26.dp, bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "MORNING RHYTHM",
                    style = MaterialTheme.typography.labelMedium,
                    color = p.mint,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Your Streaks",
                    style = MaterialTheme.typography.headlineMedium,
                    color = p.textPrimary
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatPillCard(
                    modifier = Modifier.weight(1f),
                    label = "Current",
                    value = "${streak.currentStreak}",
                    unit = "days",
                    tint = p.peach
                )
                StatPillCard(
                    modifier = Modifier.weight(1f),
                    label = "Best",
                    value = "${streak.bestStreak}",
                    unit = "days",
                    tint = p.butter
                )
                StatPillCard(
                    modifier = Modifier.weight(1f),
                    label = "Total",
                    value = "${streak.totalWakeups}",
                    unit = "wakes",
                    tint = p.mint
                )
            }
        }

        item {
            GlassCard(cornerRadius = 28) {
                Text("Last 7 Days", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Each glowing dot marks an on-time morning wake-up tracked by Mornelo's Rust core.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = p.textMuted
                )
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    recentDays.forEach { dot ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (dot.completed) p.peach else p.pill)
                                    .border(
                                        1.dp,
                                        if (dot.completed) p.peach else p.glassBorderTop.copy(alpha = 0.25f),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (dot.completed) "☀" else "·",
                                    color = if (dot.completed) p.onPeach else p.textMuted,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = dot.isoDate.takeLast(2),
                                style = MaterialTheme.typography.labelMedium,
                                color = p.textMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        item {
            GlassCard(cornerRadius = 26) {
                Text("Gentle Morning Tip", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Keep a 30-second fade-in paired with one easy math warm-up. Your brain wakes up smoothly without the harsh jolt—making snoozing way less tempting.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = p.textSecondary
                )
            }
        }
    }
}

@Composable
private fun StatPillCard(
    modifier: Modifier,
    label: String,
    value: String,
    unit: String,
    tint: Color
) {
    val p = LocalMorneloPalette.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(p.glassSurface)
            .border(1.dp, p.glassBorderTop.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
            .padding(vertical = 18.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = p.textMuted)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            value,
            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 30.sp, fontFeatureSettings = "tnum"),
            color = tint
        )
        Text(unit, style = MaterialTheme.typography.labelMedium, color = p.textSecondary, fontSize = 11.sp)
    }
}
