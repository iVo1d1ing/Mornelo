package com.mornelo.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mornelo.app.alarm.ActiveRing
import com.mornelo.app.alarm.AlarmScheduler
import com.mornelo.app.bridge.Alarm
import com.mornelo.app.bridge.MorneloState
import com.mornelo.app.bridge.NextAlarmInfo
import com.mornelo.app.ui.components.AlarmCard
import com.mornelo.app.ui.components.NextAlarmHeroCard
import com.mornelo.app.ui.components.iosPressScale
import com.mornelo.app.ui.theme.LocalMorneloPalette
import com.mornelo.app.ui.theme.LocalUiStyleConfig
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: MorneloState,
    nextAlarm: NextAlarmInfo?,
    activeRing: ActiveRing?,
    onOpenRinging: () -> Unit,
    onToggleAlarm: (Long, Boolean) -> Unit,
    onEditAlarm: (Alarm) -> Unit,
    onDeleteAlarm: (Long) -> Unit
) {
    val p = LocalMorneloPalette.current
    val cfg = LocalUiStyleConfig.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptic = LocalHapticFeedback.current
    var liveClockText by remember { mutableStateOf("") }
    var needsExact by remember { mutableStateOf(!AlarmScheduler.canScheduleExact(context)) }
    var needsFullScreen by remember { mutableStateOf(!AlarmScheduler.canUseFullScreenIntent(context)) }
    var permBannerDismissed by remember { mutableStateOf(false) }

    // Re-check alarm permissions whenever the user returns from Android Settings.
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                needsExact = !AlarmScheduler.canScheduleExact(context)
                needsFullScreen = !AlarmScheduler.canUseFullScreenIntent(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val hourNow = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when (hourNow) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..21 -> "Good evening"
        else -> "Sleep well"
    }
    val nextAlarmObj = nextAlarm?.let { info -> state.alarms.find { it.id == info.alarmId } }
    var visible by remember { mutableStateOf(false) }
    var actionTarget by remember { mutableStateOf<Alarm?>(null) }

    LaunchedEffect(Unit) {
        delay(40L)
        visible = true
    }

    LaunchedEffect(state.settings.use24Hour, cfg.showLiveClock) {
        if (!cfg.showLiveClock) return@LaunchedEffect
        val fmt = SimpleDateFormat(if (state.settings.use24Hour) "HH:mm" else "h:mm a", Locale.getDefault())
        while (true) {
            liveClockText = fmt.format(Date())
            delay(15_000L)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 160.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "MORNELO",
                        style = MaterialTheme.typography.labelMedium,
                        fontSize = 11.sp,
                        letterSpacing = 1.6.sp,
                        color = p.peach,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.headlineMedium,
                        color = p.textPrimary
                    )
                }
                if (cfg.showLiveClock && liveClockText.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(p.glassSurface.copy(alpha = 0.78f))
                            .border(0.8.dp, p.glassBorderTop.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(p.peach)
                        )
                        Text(
                            text = liveClockText,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFeatureSettings = "tnum",
                                fontWeight = FontWeight.Bold
                            ),
                            color = p.textPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        if (activeRing != null) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(p.peach.copy(alpha = 0.20f))
                        .border(1.5.dp, p.peach.copy(alpha = 0.65f), RoundedCornerShape(24.dp))
                        .clickable(onClick = onOpenRinging)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = p.peach,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${activeRing.label} is ringing",
                            style = MaterialTheme.typography.titleMedium,
                            color = p.textPrimary
                        )
                        Text(
                            text = if (activeRing.hasMission) "Tap to solve & turn off" else "Tap to open alarm screen",
                            style = MaterialTheme.typography.bodyMedium,
                            color = p.textSecondary
                        )
                    }
                    Button(
                        onClick = onOpenRinging,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = p.peach, contentColor = p.onPeach)
                    ) {
                        Text("Open", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (activeRing == null && !permBannerDismissed && (needsExact || needsFullScreen)) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(p.butter.copy(alpha = 0.14f))
                        .border(1.dp, p.butter.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = p.butter,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Allow alarm permissions",
                                style = MaterialTheme.typography.titleMedium,
                                color = p.butter
                            )
                        }
                        TextButton(onClick = { permBannerDismissed = true }) {
                            Text("Later", color = p.textSecondary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Text(
                        text = "Android needs exact alarm & full-screen permission so Mornelo rings reliably on time.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.textSecondary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (needsExact) {
                            Button(
                                onClick = { AlarmScheduler.openExactAlarmSettings(context) },
                                shape = RoundedCornerShape(999.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = p.butter, contentColor = p.onPeach)
                            ) {
                                Text("Allow exact", fontWeight = FontWeight.Bold)
                            }
                        }
                        if (needsFullScreen) {
                            Button(
                                onClick = { AlarmScheduler.openFullScreenIntentSettings(context) },
                                shape = RoundedCornerShape(999.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = p.peach, contentColor = p.onPeach)
                            ) {
                                Text("Allow full-screen", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        if (nextAlarm != null && nextAlarmObj != null) {
            item {
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(spring(stiffness = Spring.StiffnessLow)) +
                        slideInVertically(spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessLow)) { 36 }
                ) {
                    NextAlarmHeroCard(
                        nextAlarm = nextAlarm,
                        alarm = nextAlarmObj,
                        use24Hour = state.settings.use24Hour,
                        streakDays = state.streak.currentStreak,
                        onClick = null
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp, start = 4.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Your Alarms",
                    style = MaterialTheme.typography.titleMedium,
                    color = p.textPrimary
                )
                val activeCount = state.alarms.count { it.enabled }
                Text(
                    text = if (activeCount == 0) "Hold to edit or delete" else "$activeCount active · hold for options",
                    style = MaterialTheme.typography.labelMedium,
                    color = p.textMuted
                )
            }
        }

        itemsIndexed(items = state.alarms, key = { _, alarm -> alarm.id }) { index, alarm ->
            var rowVisible by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                delay((index.coerceAtMost(6) * 55L) + 60L)
                rowVisible = true
            }
            AnimatedVisibility(
                visible = rowVisible,
                enter = fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
                    slideInVertically(
                        spring(dampingRatio = 0.76f, stiffness = Spring.StiffnessMediumLow)
                    ) { 44 }
            ) {
                AlarmCard(
                    alarm = alarm,
                    use24Hour = state.settings.use24Hour,
                    onToggle = { enabled -> onToggleAlarm(alarm.id, enabled) },
                    onClick = { onEditAlarm(alarm) },
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        actionTarget = alarm
                    }
                )
            }
        }
    }

    actionTarget?.let { target ->
        val (digits, period) = target.displayTime(state.settings.use24Hour)
        ModalBottomSheet(
            onDismissRequest = { actionTarget = null },
            containerColor = p.backgroundElevated,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 26.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Mini alarm preview header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(p.glassSurface)
                        .border(1.dp, p.glassBorderTop.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = digits,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 30.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = p.textPrimary
                        )
                        if (period.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = period,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = p.peach,
                                modifier = Modifier.padding(bottom = 5.dp)
                            )
                        }
                    }
                    Text(
                        text = "${target.label.ifBlank { "Alarm" }} · ${target.repeatSummary()}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.textSecondary
                    )
                }

                GlassActionRow(
                    icon = Icons.Rounded.Edit,
                    title = "Edit alarm",
                    subtitle = "Change time, sound, repeat days, or mission",
                    tint = p.peach,
                    onClick = {
                        actionTarget = null
                        onEditAlarm(target)
                    }
                )

                GlassActionRow(
                    icon = Icons.Rounded.DeleteOutline,
                    title = "Delete alarm",
                    subtitle = "Remove and cancel scheduled alert",
                    tint = p.rose,
                    onClick = {
                        actionTarget = null
                        onDeleteAlarm(target.id)
                    }
                )

                TextButton(
                    onClick = { actionTarget = null },
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Text("Cancel", color = p.textSecondary, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun GlassActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit
) {
    val p = LocalMorneloPalette.current
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(22.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .iosPressScale(interaction, 0.96f)
            .clip(shape)
            .background(tint.copy(alpha = if (p.isDark) 0.12f else 0.10f))
            .border(1.dp, tint.copy(alpha = 0.28f), shape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(tint.copy(alpha = 0.20f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = tint)
            Text(subtitle, style = MaterialTheme.typography.labelMedium, color = p.textSecondary)
        }
    }
}
