package com.mornelo.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.mornelo.app.alarm.AlarmRingingService
import com.mornelo.app.alarm.AlarmScheduler
import com.mornelo.app.alarm.MorneloStorage
import com.mornelo.app.alarm.SoundPlayer
import com.mornelo.app.bridge.Alarm
import com.mornelo.app.bridge.MorneloCoreBridge
import com.mornelo.app.bridge.SoundPreset
import com.mornelo.app.ui.components.FloatingPillNav
import com.mornelo.app.ui.components.MorneloTab
import com.mornelo.app.ui.screens.AlarmEditorSheet
import com.mornelo.app.ui.screens.HomeScreen
import com.mornelo.app.ui.screens.SettingsScreen
import com.mornelo.app.ui.screens.SleepScreen
import com.mornelo.app.ui.screens.StatsScreen
import com.mornelo.app.ui.theme.LocalMorneloPalette
import com.mornelo.app.ui.theme.MorneloTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val requestNotifications =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        val soundPlayer = SoundPlayer(this)

        setContent {
            var state by remember { mutableStateOf(MorneloStorage.load(this)) }
            var selectedTab by remember { mutableStateOf(MorneloTab.ALARMS) }
            var editingAlarm by remember { mutableStateOf<Alarm?>(null) }
            var ambientSound by remember { mutableStateOf<SoundPreset?>(null) }
            var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

            LaunchedEffect(Unit) {
                AlarmScheduler.rescheduleAll(this@MainActivity)
                while (true) {
                    delay(15_000L)
                    nowMs = System.currentTimeMillis()
                }
            }

            DisposableEffect(Unit) {
                onDispose { soundPlayer.stop() }
            }

            val nextAlarm = remember(state, nowMs) {
                MorneloCoreBridge.findNextAlarm(state, nowMs)
            }
            val recentDays = remember(state, nowMs) {
                MorneloCoreBridge.recent7Days(state, nowMs)
            }

            MorneloTheme(darkTheme = state.settings.darkTheme) {
                val p = LocalMorneloPalette.current
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(p.background)
                ) {
                    AmbientBackdropGlow(topGlow = p.glowTop, sideGlow = p.glowSide)

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                    ) {
                        when (selectedTab) {
                            MorneloTab.ALARMS -> HomeScreen(
                                state = state,
                                nextAlarm = nextAlarm,
                                onToggleAlarm = { id, enabled ->
                                    state = MorneloStorage.toggleAlarm(this@MainActivity, state, id, enabled)
                                    nowMs = System.currentTimeMillis()
                                },
                                onEditAlarm = { alarm -> editingAlarm = alarm },
                                onCreateAlarm = {
                                    editingAlarm = Alarm(
                                        id = 0L,
                                        snoozeMinutes = state.settings.defaultSnoozeMinutes,
                                        fadeInSeconds = state.settings.defaultFadeInSeconds
                                    )
                                }
                            )

                            MorneloTab.SLEEP -> SleepScreen(
                                activeSound = ambientSound,
                                onStartSound = { preset ->
                                    ambientSound = preset
                                    soundPlayer.playLooping(preset, fadeInSeconds = 2, alarmStream = false)
                                },
                                onStopSound = {
                                    ambientSound = null
                                    soundPlayer.stop()
                                }
                            )

                            MorneloTab.RHYTHM -> StatsScreen(
                                streak = state.streak,
                                recentDays = recentDays
                            )

                            MorneloTab.SETTINGS -> SettingsScreen(
                                settings = state.settings,
                                onUpdateSettings = { next ->
                                    state = state.copy(settings = next)
                                    MorneloStorage.save(this@MainActivity, state)
                                },
                                onTestAlarm = {
                                    val testIntent = Intent(this@MainActivity, AlarmRingingService::class.java).apply {
                                        putExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L)
                                        putExtra(AlarmScheduler.EXTRA_SNOOZE_REMAINING, 2)
                                        putExtra(AlarmScheduler.EXTRA_IS_TEST, true)
                                    }
                                    ContextCompat.startForegroundService(this@MainActivity, testIntent)
                                }
                            )
                        }

                        if (selectedTab == MorneloTab.ALARMS) {
                            ExtendedFloatingActionButton(
                                onClick = {
                                    editingAlarm = Alarm(
                                        id = 0L,
                                        snoozeMinutes = state.settings.defaultSnoozeMinutes,
                                        fadeInSeconds = state.settings.defaultFadeInSeconds
                                    )
                                },
                                shape = RoundedCornerShape(999.dp),
                                containerColor = p.peach,
                                contentColor = p.onPeach,
                                icon = { Icon(Icons.Rounded.Add, contentDescription = "New alarm") },
                                text = { Text("New", fontWeight = FontWeight.Bold) },
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .navigationBarsPadding()
                                    .padding(end = 22.dp, bottom = 92.dp)
                            )
                        }

                        FloatingPillNav(
                            selectedTab = selectedTab,
                            onSelect = { selectedTab = it },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(bottom = 16.dp)
                        )
                    }

                    editingAlarm?.let { target ->
                        AlarmEditorSheet(
                            initial = target,
                            onDismiss = {
                                soundPlayer.stop()
                                editingAlarm = null
                            },
                            onPreviewSound = { preset -> soundPlayer.playPreview(preset) },
                            onSave = { updated ->
                                soundPlayer.stop()
                                state = MorneloStorage.upsertAlarm(this@MainActivity, state, updated)
                                nowMs = System.currentTimeMillis()
                                editingAlarm = null
                            },
                            onDelete = if (target.id != 0L) {
                                { id ->
                                    soundPlayer.stop()
                                    state = MorneloStorage.deleteAlarm(this@MainActivity, state, id)
                                    nowMs = System.currentTimeMillis()
                                    editingAlarm = null
                                }
                            } else null
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AmbientBackdropGlow(topGlow: Color, sideGlow: Color) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(topGlow, Color.Transparent),
                center = Offset(size.width * 0.85f, size.height * 0.08f),
                radius = size.width * 0.85f
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(sideGlow, Color.Transparent),
                center = Offset(size.width * 0.1f, size.height * 0.36f),
                radius = size.width * 0.7f
            )
        )
    }
}
