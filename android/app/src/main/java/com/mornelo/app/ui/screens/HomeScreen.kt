package com.mornelo.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mornelo.app.bridge.Alarm
import com.mornelo.app.bridge.MorneloState
import com.mornelo.app.bridge.NextAlarmInfo
import com.mornelo.app.ui.components.AlarmCard
import com.mornelo.app.ui.components.NextAlarmHeroCard
import com.mornelo.app.ui.theme.LocalMorneloPalette
import kotlinx.coroutines.delay
import java.util.Calendar

@Composable
fun HomeScreen(
    state: MorneloState,
    nextAlarm: NextAlarmInfo?,
    onToggleAlarm: (Long, Boolean) -> Unit,
    onEditAlarm: (Alarm) -> Unit,
    onCreateAlarm: () -> Unit
) {
    val p = LocalMorneloPalette.current
    val hourNow = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when (hourNow) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..21 -> "Good evening"
        else -> "Sleep well"
    }
    val nextAlarmObj = nextAlarm?.let { info -> state.alarms.find { it.id == info.alarmId } }
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(40L)
        visible = true
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 160.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(top = 8.dp)) {
                Text(
                    text = "MORNELO",
                    style = MaterialTheme.typography.labelMedium,
                    color = p.peach,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.headlineMedium,
                    color = p.textPrimary
                )
            }
        }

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
                    onClick = {
                        if (nextAlarmObj != null) onEditAlarm(nextAlarmObj) else onCreateAlarm()
                    }
                )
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
                    text = if (activeCount == 0) "None active" else "$activeCount active",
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
                    onClick = { onEditAlarm(alarm) }
                )
            }
        }
    }
}
