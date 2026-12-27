package com.mornelo.app

import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.heightIn
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import com.mornelo.app.alarm.AlarmRingingService
import com.mornelo.app.alarm.AlarmScheduler
import com.mornelo.app.alarm.MorneloStorage
import com.mornelo.app.bridge.Alarm
import com.mornelo.app.bridge.MissionKind
import com.mornelo.app.bridge.MorneloCoreBridge
import com.mornelo.app.ui.components.AuroraGlassBackdrop
import com.mornelo.app.ui.components.BackdropStyle
import com.mornelo.app.ui.components.iosPressScale
import com.mornelo.app.update.AppUpdater
import com.mornelo.app.ui.theme.AppearancePrefs
import com.mornelo.app.ui.theme.LocalMorneloPalette
import com.mornelo.app.ui.theme.LocalUiStyleConfig
import com.mornelo.app.ui.theme.MorneloTheme
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.sqrt

class AlarmRingingActivity : ComponentActivity() {
    private val ringNonce = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        setContent {
            val nonce by ringNonce
            val activeIntent = intent
            val alarmId = remember(nonce) { activeIntent.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L) }
            val snoozesRemaining = remember(nonce) { activeIntent.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_REMAINING, 3) }
            val isTest = remember(nonce) { activeIntent.getBooleanExtra(AlarmScheduler.EXTRA_IS_TEST, false) }

            val state = remember(nonce) { MorneloStorage.load(this) }
            val alarm = remember(nonce) {
                state.alarms.find { it.id == alarmId } ?: Alarm(
                    id = -1L,
                    label = if (isTest) "Test wake-up" else "Morning sunrise",
                    mission = MissionKind.MATH_EASY
                )
            }
            val challenge = remember(nonce) {
                MorneloCoreBridge.createMission(alarm.mission, System.currentTimeMillis() xor alarm.id)
            }
            val backdropStyle = remember(nonce) {
                BackdropStyle.fromKey(AppUpdater.loadBackdropStyle(this))
            }
            val uiStyle = remember(nonce) {
                AppearancePrefs.load(this)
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
                RingingScreen(
                    label = alarm.label.ifBlank { "Morning sunrise" },
                    backdropStyle = backdropStyle,
                    use24Hour = false,
                    challengeKind = challenge.kind,
                    prompt = challenge.prompt,
                    targetCount = challenge.targetCount,
                    snoozesRemaining = snoozesRemaining,
                    snoozeMinutes = alarm.snoozeMinutes,
                    onValidate = { answer -> MorneloCoreBridge.checkMission(challenge, answer) },
                    onDismiss = {
                        if (!isTest) {
                            val updated = MorneloCoreBridge.recordWakeup(state)
                            MorneloStorage.save(this, updated)
                            if (uiStyle.wakeUpCheckEnabled && alarm.id > 0L) {
                                AlarmScheduler.scheduleWakeupCheck(this, alarm.id, alarm.label)
                                Toast.makeText(this, "Wake-up check in 5 min", Toast.LENGTH_SHORT).show()
                            }
                        }
                        AlarmRingingService.stop(this)
                        finish()
                    },
                    onSnooze = {
                        if (!isTest && snoozesRemaining > 0) {
                            AlarmScheduler.scheduleSnooze(this, alarm.id, alarm.snoozeMinutes, snoozesRemaining - 1)
                        }
                        AlarmRingingService.stop(this)
                        finish()
                    }
                )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        ringNonce.intValue++
    }
}

@Composable
private fun RingingScreen(
    label: String,
    backdropStyle: BackdropStyle,
    use24Hour: Boolean,
    challengeKind: MissionKind,
    prompt: String,
    targetCount: Int,
    snoozesRemaining: Int,
    snoozeMinutes: Int,
    onValidate: (String) -> Boolean,
    onDismiss: () -> Unit,
    onSnooze: () -> Unit
) {
    val p = LocalMorneloPalette.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var clockDigits by remember { mutableStateOf("") }
    var clockPeriod by remember { mutableStateOf("") }
    var input by remember { mutableStateOf("") }
    var wrongHint by remember { mutableStateOf(false) }
    var backBlockedHint by remember { mutableStateOf(false) }
    var shakes by remember { mutableIntStateOf(0) }

    // Prevent accidental Back presses/gestures from hiding the ringing alarm.
    BackHandler(enabled = true) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        backBlockedHint = true
    }

    LaunchedEffect(backBlockedHint) {
        if (backBlockedHint) {
            delay(3000L)
            backBlockedHint = false
        }
    }

    val transition = rememberInfiniteTransition(label = "haloPulse")
    val outerPulse by transition.animateFloat(
        initialValue = 0.90f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "outerHalo"
    )
    val innerPulse by transition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "innerHalo"
    )

    LaunchedEffect(use24Hour) {
        val digitFmt = SimpleDateFormat(if (use24Hour) "HH:mm" else "h:mm", Locale.getDefault())
        val periodFmt = SimpleDateFormat("a", Locale.getDefault())
        while (true) {
            val now = Date()
            clockDigits = digitFmt.format(now)
            clockPeriod = if (use24Hour) "" else periodFmt.format(now).uppercase(Locale.getDefault())
            delay(1000L)
        }
    }

    if (challengeKind == MissionKind.SHAKE) {
        DisposableEffect(Unit) {
            val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
            val accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            var lastShake = 0L
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val x = event.values[0]
                    val y = event.values[1]
                    val z = event.values[2]
                    val gForce = sqrt((x * x + y * y + z * z).toDouble()) / SensorManager.GRAVITY_EARTH
                    val now = System.currentTimeMillis()
                    if (gForce > 2.0 && now - lastShake > 300L) {
                        lastShake = now
                        shakes++
                        if (onValidate(shakes.toString())) {
                            onDismiss()
                        }
                    }
                }
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            accel?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
            onDispose { sensorManager.unregisterListener(listener) }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AuroraGlassBackdrop(style = backdropStyle)

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            val minViewportHeight = maxHeight
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = minViewportHeight)
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically)
            ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "MORNELO",
                    style = MaterialTheme.typography.labelMedium,
                    color = p.peach,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleLarge,
                    color = p.textPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = clockDigits,
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 68.sp),
                        color = p.textPrimary
                    )
                    if (clockPeriod.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = clockPeriod,
                            style = MaterialTheme.typography.titleLarge,
                            color = p.peach,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }
                }
            }

            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(236.dp)
                        .scale(outerPulse)
                        .clip(CircleShape)
                        .background(p.lavender.copy(alpha = 0.14f))
                        .border(1.dp, p.glassBorderTop.copy(alpha = 0.25f), CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(192.dp)
                        .scale(innerPulse)
                        .clip(CircleShape)
                        .background(p.peach.copy(alpha = 0.18f))
                )
                Image(
                    painter = painterResource(id = R.drawable.mornelo_mascot),
                    contentDescription = "Mornelo mascot",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(148.dp)
                        .clip(RoundedCornerShape(42.dp))
                        .border(2.5.dp, p.glassBorderTop.copy(alpha = 0.75f), RoundedCornerShape(42.dp))
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(30.dp))
                    .background(p.glassSurface)
                    .border(1.dp, p.glassBorderTop.copy(alpha = 0.45f), RoundedCornerShape(30.dp))
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val btnIx = remember { MutableInteractionSource() }
                when (challengeKind) {
                    MissionKind.NONE -> {
                        SlideToWakeBar(onUnlocked = onDismiss)
                    }

                    MissionKind.SHAKE -> {
                        Text(
                            text = "$shakes / $targetCount shakes",
                            style = MaterialTheme.typography.headlineMedium,
                            color = p.butter
                        )
                        Text(
                            text = prompt,
                            style = MaterialTheme.typography.bodyMedium,
                            color = p.textSecondary
                        )
                    }

                    MissionKind.MATH_EASY, MissionKind.MATH_MEDIUM, MissionKind.TYPING -> {
                        val isMath = challengeKind == MissionKind.MATH_EASY || challengeKind == MissionKind.MATH_MEDIUM
                        val submit: () -> Unit = {
                            if (onValidate(input)) onDismiss() else wrongHint = true
                        }
                        Text(
                            text = prompt,
                            style = MaterialTheme.typography.titleLarge,
                            color = p.butter,
                            textAlign = TextAlign.Center
                        )
                        OutlinedTextField(
                            value = input,
                            onValueChange = {
                                input = it
                                wrongHint = false
                            },
                            singleLine = true,
                            isError = wrongHint,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = if (isMath) KeyboardType.Number else KeyboardType.Text,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { submit() }),
                            placeholder = {
                                Text(
                                    if (challengeKind == MissionKind.TYPING) "Type the phrase above" else "Enter your answer"
                                )
                            },
                            shape = RoundedCornerShape(20.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = p.peach,
                                unfocusedBorderColor = p.glassBorderTop.copy(alpha = 0.25f),
                                focusedTextColor = p.textPrimary,
                                unfocusedTextColor = p.textPrimary,
                                cursorColor = p.peach
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (wrongHint) {
                            Text(
                                "Almost! Try again to wake up.",
                                style = MaterialTheme.typography.labelMedium,
                                color = p.rose
                            )
                        }
                        Button(
                            onClick = submit,
                            interactionSource = btnIx,
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = p.peach, contentColor = p.onPeach),
                            modifier = Modifier.fillMaxWidth().height(54.dp).iosPressScale(btnIx, 0.95f)
                        ) {
                            Text("Check & wake up", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }

                if (backBlockedHint) {
                    Text(
                        text = if (challengeKind == MissionKind.NONE) {
                            "Slide to wake or tap Snooze to turn off the alarm."
                        } else {
                            "Finish the wake-up mission to turn off the alarm."
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = p.butter,
                        textAlign = TextAlign.Center
                    )
                }

                if (snoozesRemaining > 0) {
                    TextButton(onClick = onSnooze) {
                        Text(
                            text = "Snooze ${snoozeMinutes}m ($snoozesRemaining left)",
                            color = p.textSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun SlideToWakeBar(onUnlocked: () -> Unit) {
    val p = LocalMorneloPalette.current
    val cfg = LocalUiStyleConfig.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    val thumbSizeDp = 54.dp
    val padDp = 5.dp
    var trackWidthPx by remember { mutableIntStateOf(0) }
    val thumbSizePx = with(density) { thumbSizeDp.toPx() }
    val padPx = with(density) { padDp.toPx() }
    val maxOffsetPx = (trackWidthPx - thumbSizePx - padPx * 2f).coerceAtLeast(1f)
    val offsetX = remember { Animatable(0f) }
    var unlocked by remember { mutableStateOf(false) }

    val shimmerTransition = rememberInfiniteTransition(label = "slideShimmer")
    val shimmerPhase = if (cfg.fluidAnimations) {
        shimmerTransition.animateFloat(
            initialValue = 0f,
            targetValue = 3f,
            animationSpec = infiniteRepeatable(
                animation = tween(1600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "chevronPhase"
        ).value
    } else {
        1.5f
    }

    val progress = (offsetX.value / maxOffsetPx).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .onSizeChanged { trackWidthPx = it.width }
            .clip(RoundedCornerShape(999.dp))
            .background(p.pill.copy(alpha = 0.85f))
            .border(1.dp, p.glassBorderTop.copy(alpha = 0.40f), RoundedCornerShape(999.dp)),
        contentAlignment = Alignment.CenterStart
    ) {
        if (progress > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = (progress * 0.85f + 0.15f).coerceAtMost(1f))
                    .height(64.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(p.peach.copy(alpha = 0.16f + progress * 0.24f))
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(start = 34.dp)
                .alpha((1f - progress * 1.4f).coerceIn(0f, 1f)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "Slide to wake",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = p.textPrimary.copy(alpha = 0.85f)
            )
            Spacer(modifier = Modifier.width(6.dp))
            repeat(3) { idx ->
                val dist = kotlin.math.abs(shimmerPhase - idx)
                val alpha = (1f - dist * 0.55f).coerceIn(0.22f, 1f)
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = p.peach.copy(alpha = alpha),
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .padding(start = padDp)
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .size(thumbSizeDp)
                .clip(CircleShape)
                .background(p.peach)
                .border(1.2.dp, androidx.compose.ui.graphics.Color.White.copy(alpha = 0.55f), CircleShape)
                .pointerInput(maxOffsetPx, unlocked) {
                    if (unlocked) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (offsetX.value >= maxOffsetPx * 0.82f) {
                                unlocked = true
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                scope.launch {
                                    offsetX.animateTo(
                                        maxOffsetPx,
                                        spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessHigh)
                                    )
                                    onUnlocked()
                                }
                            } else {
                                scope.launch {
                                    offsetX.animateTo(
                                        0f,
                                        spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow)
                                    )
                                }
                            }
                        },
                        onDragCancel = {
                            scope.launch {
                                offsetX.animateTo(
                                    0f,
                                    spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow)
                                )
                            }
                        }
                    ) { change, dragAmount ->
                        change.consume()
                        val next = (offsetX.value + dragAmount).coerceIn(0f, maxOffsetPx)
                        scope.launch { offsetX.snapTo(next) }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Slide to wake",
                tint = p.onPeach,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}
