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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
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
    val doneCount = recentDays.count { it.completed }
    val weekProgress = if (recentDays.isNotEmpty()) doneCount.toFloat() / recentDays.size.toFloat() else 0f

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
                    fontSize = 11.sp,
                    letterSpacing = 1.6.sp,
                    color = p.mint,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(3.dp))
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Last 7 Days", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(p.peachSoft)
                            .border(0.8.dp, p.peach.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "$doneCount / ${recentDays.size} mornings",
                            style = MaterialTheme.typography.labelMedium,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = p.peach,
                            maxLines = 1
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { weekProgress },
                    color = p.peach,
                    trackColor = p.pill,
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier.fillMaxWidth().height(6.dp)
                )
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    recentDays.forEach { dot ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (dot.completed) p.peach else p.pill)
                                    .border(
                                        0.9.dp,
                                        if (dot.completed) p.peach else p.glassBorderTop.copy(alpha = 0.22f),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (dot.completed) {
                                    Icon(
                                        imageVector = Icons.Rounded.WbSunny,
                                        contentDescription = "Completed",
                                        tint = p.onPeach,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(p.textMuted.copy(alpha = 0.6f))
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = dot.isoDate.takeLast(2),
                                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                color = if (dot.completed) p.textPrimary else p.textMuted,
                                fontSize = 11.sp,
                                fontWeight = if (dot.completed) FontWeight.Bold else FontWeight.Medium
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
                    "Pair a 30-second fade-in with one quick math warm-up. Your brain wakes smoothly without the harsh jolt—making snoozing way less tempting.",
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
    GlassCard(
        modifier = modifier,
        cornerRadius = 24
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = p.textMuted, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum"
                ),
                color = tint
            )
            Text(unit, style = MaterialTheme.typography.labelMedium, color = p.textSecondary, fontSize = 11.sp)
        }
    }
}
