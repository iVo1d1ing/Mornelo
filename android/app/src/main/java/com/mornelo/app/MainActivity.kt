package com.mornelo.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.mornelo.app.bridge.UpdateCheckResult
import com.mornelo.app.ui.components.AuroraGlassBackdrop
import com.mornelo.app.ui.components.BackdropStyle
import com.mornelo.app.ui.components.FloatingPillNav
import com.mornelo.app.ui.components.MorneloTab
import com.mornelo.app.ui.components.UpdatePromptSheet
import com.mornelo.app.ui.components.iosPressScale
import com.mornelo.app.update.AppUpdater
import com.mornelo.app.ui.screens.AlarmEditorSheet
import com.mornelo.app.ui.screens.HomeScreen
import com.mornelo.app.ui.screens.SettingsScreen
import com.mornelo.app.ui.screens.SleepScreen
import com.mornelo.app.ui.screens.StatsScreen
import com.mornelo.app.ui.theme.AppearancePrefs
import com.mornelo.app.ui.theme.LocalMorneloPalette
import com.mornelo.app.ui.theme.LocalUiStyleConfig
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
            var availableUpdate by remember { mutableStateOf<UpdateCheckResult?>(null) }
            var showUpdatePrompt by remember { mutableStateOf(false) }
            var backdropStyle by remember {
                mutableStateOf(BackdropStyle.fromKey(AppUpdater.loadBackdropStyle(this@MainActivity)))
            }
            var uiStyle by remember {
                mutableStateOf(AppearancePrefs.load(this@MainActivity))
            }

            LaunchedEffect(Unit) {
                AlarmScheduler.rescheduleAll(this@MainActivity)
                AppUpdater.cleanupCache(this@MainActivity)
                if (AppUpdater.isAutoCheckEnabled(this@MainActivity)) {
                    delay(1200L)
                    val res = AppUpdater.checkForUpdates(this@MainActivity)
                    if (res.status == "update_available") {
                        availableUpdate = res
                        if (AppUpdater.getSkippedTag(this@MainActivity) != res.latestTag) {
                            showUpdatePrompt = true
                        }
                    }
                }
            }

            LaunchedEffect(Unit) {
                while (true) {
                    delay(15_000L)
                    nowMs = System.currentTimeMillis()
                }
            }

            DisposableEffect(Unit) {
                onDispose { soundPlayer.stop() }
            }

            val activeRing by AlarmRingingService.activeRing.collectAsState()
            val nextAlarm = remember(state, nowMs) {
                MorneloCoreBridge.findNextAlarm(state, nowMs)
            }
            val recentDays = remember(state, nowMs) {
                MorneloCoreBridge.recent7Days(state, nowMs)
            }

            LaunchedEffect(state.settings.themeStyle.isDark) {
                val style = if (state.settings.themeStyle.isDark) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            MorneloTheme(themeStyle = state.settings.themeStyle, accentTint = uiStyle.accentTint) {
                CompositionLocalProvider(LocalUiStyleConfig provides uiStyle) {
                val p = LocalMorneloPalette.current
                Box(modifier = Modifier.fillMaxSize()) {
                    AuroraGlassBackdrop(style = backdropStyle)

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                    ) {
                        AnimatedContent(
                            targetState = selectedTab,
                            transitionSpec = {
                                val forward = targetState.ordinal >= initialState.ordinal
                                val enter = fadeIn(tween(220)) +
                                    scaleIn(initialScale = 0.97f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) +
                                    slideInHorizontally(spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)) { w ->
                                        if (forward) w / 16 else -w / 16
                                    }
                                val exit = fadeOut(tween(150)) +
                                    slideOutHorizontally(tween(180)) { w ->
                                        if (forward) -w / 18 else w / 18
                                    }
                                enter togetherWith exit
                            },
                            label = "tabTransition"
                        ) { tab ->
                            when (tab) {
                                MorneloTab.ALARMS -> HomeScreen(
                                    state = state,
                                    nextAlarm = nextAlarm,
                                    activeRing = activeRing,
                                    onOpenRinging = { AlarmRingingService.openRingingScreen(this@MainActivity) },
                                    onToggleAlarm = { id, enabled ->
                                        state = MorneloStorage.toggleAlarm(this@MainActivity, state, id, enabled)
                                        nowMs = System.currentTimeMillis()
                                        if (enabled) {
                                            val next = MorneloCoreBridge.findNextAlarm(state, nowMs)
                                            val msg = next?.let { "Alarm set · ${it.dayLabel} ${it.countdownText}" } ?: "Alarm turned on"
                                            Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    onEditAlarm = { alarm -> editingAlarm = alarm },
                                    onDeleteAlarm = { id ->
                                        state = MorneloStorage.deleteAlarm(this@MainActivity, state, id)
                                        nowMs = System.currentTimeMillis()
                                    }
                                )

                                MorneloTab.SLEEP -> SleepScreen(
                                    activeSound = ambientSound,
                                    nextAlarmTime = nextAlarm?.let { info ->
                                        state.alarms.find { it.id == info.alarmId }?.let { it.hour to it.minute }
                                    },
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
                                    backdropStyle = backdropStyle,
                                    uiStyle = uiStyle,
                                    onSelectBackdrop = { style ->
                                        backdropStyle = style
                                        AppUpdater.saveBackdropStyle(this@MainActivity, style.key)
                                    },
                                    onUpdateUiStyle = { nextStyle ->
                                        uiStyle = nextStyle
                                        AppearancePrefs.save(this@MainActivity, nextStyle)
                                    },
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
                        }

                        if (selectedTab == MorneloTab.ALARMS) {
                            val fabIx = remember { MutableInteractionSource() }
                            ExtendedFloatingActionButton(
                                onClick = {
                                    editingAlarm = Alarm(
                                        id = 0L,
                                        snoozeMinutes = state.settings.defaultSnoozeMinutes,
                                        fadeInSeconds = state.settings.defaultFadeInSeconds
                                    )
                                },
                                interactionSource = fabIx,
                                shape = RoundedCornerShape(999.dp),
                                containerColor = p.peach,
                                contentColor = p.onPeach,
                                icon = { Icon(Icons.Rounded.Add, contentDescription = "New alarm") },
                                text = { Text("New", fontWeight = FontWeight.Bold) },
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .navigationBarsPadding()
                                    .padding(end = 22.dp, bottom = 92.dp)
                                    .iosPressScale(fabIx, 0.92f)
                            )
                        }

                        FloatingPillNav(
                            selectedTab = selectedTab,
                            onSelect = { selectedTab = it },
                            showUpdateBadge = availableUpdate != null,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(bottom = 16.dp)
                        )
                    }

                    if (showUpdatePrompt) {
                        availableUpdate?.let { update ->
                            UpdatePromptSheet(
                                update = update,
                                onLeaveIt = {
                                    AppUpdater.skipTag(this@MainActivity, update.latestTag)
                                    showUpdatePrompt = false
                                },
                                onDismissSheet = { showUpdatePrompt = false }
                            )
                        }
                    }

                    editingAlarm?.let { target ->
                        AlarmEditorSheet(
                            initial = target,
                            initialUse24Hour = false,
                            onDismiss = {
                                soundPlayer.stop()
                                editingAlarm = null
                            },
                            onPreviewSound = { preset, customUri -> soundPlayer.playPreview(preset, customUri) },
                            onStopPreview = { soundPlayer.stop() },
                            onAutoSave = { updated ->
                                state = MorneloStorage.upsertAlarm(this@MainActivity, state, updated)
                                nowMs = System.currentTimeMillis()
                            },
                            onSave = { updated ->
                                soundPlayer.stop()
                                state = MorneloStorage.upsertAlarm(this@MainActivity, state, updated)
                                nowMs = System.currentTimeMillis()
                                editingAlarm = null
                                val next = MorneloCoreBridge.findNextAlarm(state, nowMs)
                                val msg = next?.let { "Alarm set · ${it.dayLabel} ${it.countdownText}" } ?: "Alarm saved"
                                Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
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

    override fun onResume() {
        super.onResume()
        if (AlarmRingingService.activeRing.value != null) {
            AlarmRingingService.openRingingScreen(this)
        }
    }
}
