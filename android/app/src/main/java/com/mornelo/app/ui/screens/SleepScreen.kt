package com.mornelo.app.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mornelo.app.bridge.SoundPreset
import com.mornelo.app.bridge.to12Hour
import com.mornelo.app.ui.components.GlassCard
import com.mornelo.app.ui.components.iosPressScale
import com.mornelo.app.ui.theme.LocalMorneloPalette
import com.mornelo.app.ui.theme.LocalUiStyleConfig
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun SleepScreen(
    activeSound: SoundPreset?,
    nextAlarmTime: Pair<Int, Int>? = null,
    onStartSound: (SoundPreset) -> Unit,
    onStopSound: () -> Unit
) {
    val p = LocalMorneloPalette.current
    val cfg = LocalUiStyleConfig.current
    var totalSeconds by remember { mutableIntStateOf(20 * 60) }
    var remainingSeconds by remember { mutableIntStateOf(20 * 60) }
    var timerRunning by remember { mutableStateOf(false) }
    var wakeMinutesOfDay by remember(nextAlarmTime) {
        mutableIntStateOf(nextAlarmTime?.let { (h, m) -> h * 60 + m } ?: (7 * 60))
    }

    val isPlaying = timerRunning || activeSound != null
    val spinAngle by if (isPlaying && cfg.fluidAnimations) {
        val transition = rememberInfiniteTransition(label = "vinylSpin")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "vinylAngle"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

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
                    fontSize = 11.sp,
                    letterSpacing = 1.6.sp,
                    color = p.lavender,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(3.dp))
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
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val progress = if (totalSeconds > 0) remainingSeconds.toFloat() / totalSeconds.toFloat() else 0f
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(214.dp)) {
                        Canvas(modifier = Modifier.size(214.dp)) {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val outerR = size.minDimension / 2f - 10.dp.toPx()

                            // Soft ambient disc halo (Mochy-inspired vinyl/turntable glow)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        p.lavender.copy(alpha = if (isPlaying) 0.24f else 0.12f),
                                        Color.Transparent
                                    ),
                                    center = center,
                                    radius = size.minDimension * 0.52f
                                )
                            )

                            // Vinyl disc base & spinning groove ticks
                            drawCircle(
                                color = if (p.isDark) Color(0xFF0A0B14).copy(alpha = 0.72f) else p.pill.copy(alpha = 0.65f),
                                radius = outerR - 8.dp.toPx(),
                                center = center
                            )
                            rotate(degrees = spinAngle, pivot = center) {
                                listOf(0.84f, 0.76f, 0.68f, 0.60f).forEachIndexed { idx, factor ->
                                    val r = (outerR - 8.dp.toPx()) * factor
                                    drawCircle(
                                        color = p.glassBorderTop.copy(alpha = if (idx % 2 == 0) 0.13f else 0.06f),
                                        radius = r,
                                        center = center,
                                        style = Stroke(width = 1.dp.toPx())
                                    )
                                }
                                drawArc(
                                    color = p.lavender.copy(alpha = if (isPlaying) 0.42f else 0.16f),
                                    startAngle = -35f,
                                    sweepAngle = 48f,
                                    useCenter = false,
                                    topLeft = Offset(center.x - (outerR - 22.dp.toPx()), center.y - (outerR - 22.dp.toPx())),
                                    size = Size((outerR - 22.dp.toPx()) * 2f, (outerR - 22.dp.toPx()) * 2f),
                                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = p.peach.copy(alpha = if (isPlaying) 0.34f else 0.12f),
                                    startAngle = 145f,
                                    sweepAngle = 48f,
                                    useCenter = false,
                                    topLeft = Offset(center.x - (outerR - 22.dp.toPx()), center.y - (outerR - 22.dp.toPx())),
                                    size = Size((outerR - 22.dp.toPx()) * 2f, (outerR - 22.dp.toPx()) * 2f),
                                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }

                            // Outer timer progress track
                            drawArc(
                                color = p.pill.copy(alpha = 0.75f),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                brush = Brush.sweepGradient(listOf(p.lavender, p.peach, p.lavender)),
                                startAngle = -90f,
                                sweepAngle = 360f * progress,
                                useCenter = false,
                                style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            val m = remainingSeconds / 60
                            val s = remainingSeconds % 60
                            Text(
                                text = "%02d:%02d".format(m, s),
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = 38.sp,
                                    letterSpacing = (-1.4).sp
                                ),
                                color = p.textPrimary
                            )
                            Text(
                                text = when {
                                    timerRunning -> "Playing · ${activeSound?.displayName ?: "Ambient"}"
                                    activeSound != null -> activeSound.displayName
                                    else -> "Ready to drift off"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isPlaying) p.lavender else p.textMuted,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(10, 20, 30, 45).forEach { mins ->
                            val selected = totalSeconds == mins * 60 && !timerRunning
                            val pillIx = remember { MutableInteractionSource() }
                            Box(
                                modifier = Modifier
                                    .iosPressScale(pillIx, 0.92f)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (selected) p.lavender.copy(alpha = 0.22f) else p.pill)
                                    .border(
                                        0.9.dp,
                                        if (selected) p.lavender else p.glassBorderTop.copy(alpha = 0.22f),
                                        RoundedCornerShape(999.dp)
                                    )
                                    .clickable(interactionSource = pillIx, indication = null) {
                                        timerRunning = false
                                        totalSeconds = mins * 60
                                        remainingSeconds = mins * 60
                                    }
                                    .padding(horizontal = 15.dp, vertical = 7.dp)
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

                    val ctaIx = remember { MutableInteractionSource() }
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
                        interactionSource = ctaIx,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (timerRunning) p.pill else p.lavender,
                            contentColor = if (timerRunning) p.textPrimary else p.onPeach
                        ),
                        modifier = Modifier.fillMaxWidth().height(50.dp).iosPressScale(ctaIx, 0.96f)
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
            SleepCycleCard(
                wakeMinutesOfDay = wakeMinutesOfDay,
                onAdjustWake = { delta ->
                    wakeMinutesOfDay = ((wakeMinutesOfDay + delta) % 1440 + 1440) % 1440
                }
            )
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            preset.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (playing) p.peach else p.textPrimary
                        )
                        Text(preset.subtitle, style = MaterialTheme.typography.bodyMedium, color = p.textMuted)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (playing) {
                            MiniEqualizer(color = p.peach, animate = cfg.fluidAnimations)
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
}

@Composable
private fun SleepCycleCard(
    wakeMinutesOfDay: Int,
    onAdjustWake: (Int) -> Unit
) {
    val p = LocalMorneloPalette.current
    val formatAmPm: (Int) -> String = { minsRaw ->
        val norm = ((minsRaw % 1440) + 1440) % 1440
        val (h12, isPm) = to12Hour(norm / 60)
        "%d:%02d %s".format(h12, norm % 60, if (isPm) "PM" else "AM")
    }

    GlassCard(cornerRadius = 28) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bedtime,
                    contentDescription = null,
                    tint = p.lavender,
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text("Sleep Cycle Calculator", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                    Text("90m cycles + 15m to fall asleep", style = MaterialTheme.typography.labelMedium, color = p.textMuted, fontSize = 11.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(p.pill.copy(alpha = 0.72f))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Wake up at", style = MaterialTheme.typography.labelMedium, color = p.textSecondary)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val minusIx = remember { MutableInteractionSource() }
                val plusIx = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .iosPressScale(minusIx, 0.88f)
                        .clip(CircleShape)
                        .background(p.glassSurface)
                        .clickable(interactionSource = minusIx, indication = null) { onAdjustWake(-30) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = "-30m", tint = p.textPrimary, modifier = Modifier.size(16.dp))
                }
                Text(
                    text = formatAmPm(wakeMinutesOfDay),
                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                    color = p.peach,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .iosPressScale(plusIx, 0.88f)
                        .clip(CircleShape)
                        .background(p.glassSurface)
                        .clickable(interactionSource = plusIx, indication = null) { onAdjustWake(30) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "+30m", tint = p.textPrimary, modifier = Modifier.size(16.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                Triple(6, "9h · 6 cyc", false),
                Triple(5, "7.5h · Best", true),
                Triple(4, "6h · 4 cyc", false)
            ).forEach { (cycles, caption, highlight) ->
                val bedtime = wakeMinutesOfDay - (cycles * 90 + 15)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (highlight) p.peachSoft else p.pill.copy(alpha = 0.55f))
                        .border(
                            0.85.dp,
                            if (highlight) p.peach.copy(alpha = 0.5f) else p.glassBorderTop.copy(alpha = 0.18f),
                            RoundedCornerShape(18.dp)
                        )
                        .padding(vertical = 10.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = formatAmPm(bedtime),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFeatureSettings = "tnum",
                            fontWeight = FontWeight.ExtraBold
                        ),
                        fontSize = 12.5.sp,
                        color = if (highlight) p.peach else p.textPrimary,
                        maxLines = 1,
                        softWrap = false
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = caption,
                        style = MaterialTheme.typography.labelMedium,
                        fontSize = 10.sp,
                        color = if (highlight) p.peach.copy(alpha = 0.85f) else p.textMuted,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniEqualizer(color: Color, animate: Boolean) {
    val phase by if (animate) {
        val transition = rememberInfiniteTransition(label = "eq")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "eqPhase"
        )
    } else {
        remember { mutableFloatStateOf(0.8f) }
    }
    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier.height(18.dp)
    ) {
        listOf(0f, 1.4f, 2.7f).forEach { offset ->
            val h = 6f + 11f * ((sin(phase + offset) + 1f) * 0.5f)
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(h.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(color)
            )
        }
    }
}
